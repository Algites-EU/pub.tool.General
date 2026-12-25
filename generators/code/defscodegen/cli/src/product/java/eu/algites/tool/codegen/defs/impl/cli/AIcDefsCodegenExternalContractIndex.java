package eu.algites.tool.codegen.defs.impl.cli;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.SchemaKey;
import static eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.registerSchema;
import eu.algites.tool.codegen.defs.impl.cli.AIcDefsCodegenCompiledContractReader.Contract;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.stream.Collectors;

/**
 * Resolves existing, read-only Java and Python Defs contracts by their schema
 * identity and declared inheritance, independent of naming-profile prefixes.
 *
 * <p>Every XML/JSON/YAML identity of a unified read-only DataObject is indexed
 * onto that same contract. Temporary ABI seeds or packaging copies do not
 * override current generated sources. Independent competing source contracts
 * remain validation errors. Writable SDO interfaces are never candidates.</p>
 *
 * @author linhart1
 */
public final class AIcDefsCodegenExternalContractIndex {
    /** Maximum individual generated-source size accepted during indexing. */
    private static final long MAX_SOURCE_BYTES = 2_000_000;
    /** Extract the public Java interface, irrespective of naming convention. */
    private static final Pattern JAVA_TYPE = Pattern.compile("\\bpublic\\s+interface\\s+(\\w+)");
    /** Match the package in a generated Java source file. */
    private static final Pattern JAVA_PACKAGE = Pattern.compile("(?m)^package\\s+([\\w.]+)\\s*;");
    /** Recognize format-schema annotations, including deprecated equivalents.
     * Generic AIaDataObject is declared on the common interface instead. */
    private static final Pattern JAVA_ANNOTATION = Pattern.compile(
            "@(?:[\\w.]+\\.)?(?:AIaDataObjectJsonSchema|AIaDataObjectYamlSchema|"
            + "AIaDataObjectXmlSchema|AIaDataObject)\\s*\\(");
    /** Extract XML TYPE metadata from the Java interface annotation. */
    private static final Pattern JAVA_XML_TYPE = Pattern.compile("\\bdefinitionKind\\s*=\\s*[\\w.]+\\.(TYPE|ELEMENT)\\b");
    /** Extract Python metadata-bearing classes, not module-level helper functions. */
    private static final Pattern PY_CLASS = Pattern.compile("(?m)^class\\s+(\\w+)(?:\\s*\\(([^:]*?)\\))?\\s*:", Pattern.DOTALL);
    /** Extract Python absolute imports to resolve inheritance across modules. */
    private static final Pattern PY_IMPORT = Pattern.compile("(?m)^from\\s+([\\w.]+)\\s+import\\s+(\\w+)(?:\\s+as\\s+(\\w+))?");
    /** Extract the Java URL representing a JSONDEFS/YAMLDEFS root contract. */
    private static final Pattern JAVA_URL = Pattern.compile("\\bschemaUrl\\s*=\\s*\"(https://[^\"\\s]+)\"");
    /** Extract the XML namespace independently from generic DataObject metadata. */
    private static final Pattern JAVA_XML_NAMESPACE = Pattern.compile("\\bnamespace\\s*=\\s*\"([^\"]*)\"");
    /** Extract the XML type's local name from Java annotations. */
    private static final Pattern JAVA_XML_NAME = Pattern.compile("\\bnamespaceLocalName\\s*=\\s*\"([^\"]+)\"");
    /** Extract the JSONDEFS/YAMLDEFS schema URL from Python metadata. */
    private static final Pattern PY_URL = Pattern.compile("\\bschema_url\\s*=\\s*['\"](https://[^'\"\\s]+)['\"]");
    /** Extract Python XML namespace metadata, not a generic schema ID. */
    private static final Pattern PY_XML_NAMESPACE = Pattern.compile("\\bnamespace\\s*=\\s*['\"]([^'\"]*)['\"]");
    /** Extract an XML type's local name from Python metadata. */
    private static final Pattern PY_XML_NAME = Pattern.compile("\\bnamespace_local_name\\s*=\\s*['\"]([^'\"]+)['\"]");
    // Stable framework API identities, not names of generated types.
    static final Set<String> JAVA_SDO_BASES = Set.of(
            "eu.algites.lib.data.smartdataobject.AIiSmartDataObject",
            "eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject");
    private static final Set<String> PY_SDO_BASES = Set.of(
            "eu.algites.lib.data.smartdataobject.aii_smart_data_object.AIiSmartDataObject",
            "eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object.AIiTypedSmartDataObject",
            "eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object.AIcSmartDataObject",
            "eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object.AIcTypedSmartDataObject",
            "eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy.AIcSmartDataObjectProxy");
    private static final Set<String> PY_ENUM_BASES = Set.of("enum.Enum", "enum.IntEnum", "enum.StrEnum");

    /** Stateless utility; never instantiated. */
    private AIcDefsCodegenExternalContractIndex() { }

    /**
     * Fully-qualified symbols of one technology pair for an external schema.
     * Missing technology symbols remain null until both sides can be verified.
     *
     * @param javaType Java interface's fully-qualified binary source name
     * @param pythonModule absolute Python module path
     * @param pythonType Python read-only class name
     */
    public record ContractSymbols(String javaType, String pythonModule, String pythonType, TypeKey identity) {
        public ContractSymbols(String javaType, String pythonModule, String pythonType) {
            this(javaType, pythonModule, pythonType, null);
        }
    }

    /**
     * Index contracts from declared dependency source checkouts, without executing
     * source files or fetching arbitrary additional paths.
     *
     * @param roots configured local checkouts containing generated read-only contracts
     * @return schema identities mapped to unambiguous Java/Python source symbols
     * @throws IOException if a generated source file cannot be read
     * @throws IllegalArgumentException on unrelated duplicate contracts or conflicting symbols
     */
    public static Map<String, ContractSymbols> resolve(List<Path> roots) throws IOException {
        return resolve(roots, null);
    }

    /**
     * Resolve only contracts directly referenced by the current generation batch.
     * Other checkouts may contain unrelated, even ambiguous, schema projections;
     * their validation must not block an independent artifact's generation.
     *
     * @param roots declared local dependency checkouts
     * @param requiredIdentities exact referenced schema or qualified XML type IDs;
     *        null requests a complete index for standalone diagnostics
     * @return resolved source symbols for the requested identities
     * @throws IOException on unreadable input
     * @throws IllegalArgumentException on conflicting required contracts
     */
    public static Map<String, ContractSymbols> resolve(List<Path> roots,
            Set<String> requiredIdentities) throws IOException {
        Map<String, Set<TypeKey>> locAliases = new LinkedHashMap<>();
        var locIndexed = resolveKeys(roots, null, requiredIdentities, locAliases);
        Map<String, ContractSymbols> locResult = new LinkedHashMap<>();
        for (String locAlias : locAliases.keySet()) {
            if (requiredIdentities != null && !requiredIdentities.contains(locAlias)) continue;
            var locKeys = locAliases.get(locAlias);
            if (locKeys.size() != 1)
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                        AIsDefsCodegenDiagnosticIds.Error.E00604__CONFLICTING_CANONICAL_IDENTITY, locAlias + ": " + locKeys));
            var locSymbols = locIndexed.get(locKeys.iterator().next());
            if (locSymbols != null) locResult.put(locAlias, locSymbols);
        }
        return Map.copyOf(locResult);
    }

    /** Resolve canonical identities directly, without deriving a schema alias. */
    public static Map<TypeKey, ContractSymbols> resolveStructured(List<Path> aRoots, Set<TypeKey> aRequired)
            throws IOException {
        return resolveKeys(aRoots, aRequired, null, new LinkedHashMap<>());
    }

    private static Map<TypeKey, ContractSymbols> resolveKeys(List<Path> roots, Set<TypeKey> aRequired,
            Set<String> aRequiredAliases,
            Map<String, Set<TypeKey>> aliases) throws IOException {
        if (aRequired != null && aRequired.isEmpty() || aRequiredAliases != null && aRequiredAliases.isEmpty())
            return Map.of();
        var locSchemas = new LinkedHashMap<SchemaKey,SchemaKey>();
        Map<TypeKey, Map<String, Set<String>>> java = new LinkedHashMap<>();
        Map<TypeKey, Map<String, Set<String>>> python = new LinkedHashMap<>();
        Map<TypeKey, Map<String, Path>> javaOrigins = new LinkedHashMap<>();
        Map<TypeKey, Map<String, Path>> pythonOrigins = new LinkedHashMap<>();
        for (Path root : roots) {
            if (!Files.isDirectory(root)) continue;
            try (Stream<Path> stream = Files.walk(root)) {
                for (Path file : stream.filter(Files::isRegularFile).sorted().toList()) {
                    if (Files.isSymbolicLink(file)) continue;
                    Path relative = root.relativize(file);
                    String path = file.toString().replace('\\', '/');
                    String relativePath = relative.toString().replace('\\', '/');
                    boolean ignored = false;
                    for (Path component : relative) {
                        if (Set.of(".git", ".gradle", ".tox", ".venv", "__pycache__", "build", "dist",
                                "target", "node_modules").contains(component.toString())) {
                            ignored = true;
                            break;
                        }
                    }
                    if (ignored) continue;
                    if (file.getFileName().toString().endsWith(".class")) {
                        for (var compiled : AIcDefsCodegenCompiledContractReader.readAll(file)) {
                            recordCandidate(java, javaOrigins, aliases, locSchemas,
                                    compiled, file);
                        }
                        continue;
                    }
                    if (Files.size(file) > MAX_SOURCE_BYTES) continue;
                    boolean isJava = path.endsWith(".java")
                            && (path.contains("/java.gen/") || path.contains("/java.gen.boot/"));
                    boolean publishedPython = Pattern.compile("(?:^|/)(?:site-packages|purelib|platlib)/")
                            .matcher(relativePath).find()
                            || (!Files.isDirectory(root.resolve("devops"))
                                && !Files.exists(root.resolve("modustro-artifact.yml"))
                                && !Pattern.compile("(?:^|/)src/(?:product|develop)/python/").matcher(relativePath).find());
                    boolean isPython = path.endsWith(".py") && (path.contains("/python.gen/")
                            || path.contains("/python.gen.boot/") || publishedPython);
                    if (!isJava && !isPython) continue;
                    String content = Files.readString(file);
                    if (isJava) scanJava(content, file, java, javaOrigins, aliases, locSchemas);
                    else scanPython(content, file, root, python, pythonOrigins, aliases, locSchemas);
                }
            }
        }
        Map<TypeKey, ContractSymbols> result = new LinkedHashMap<>();
        Set<TypeKey> locQueries = new LinkedHashSet<>();
        if (aRequiredAliases != null) {
            for (String locAlias : aRequiredAliases) {
                var locKeys = aliases.getOrDefault(locAlias, Set.of());
                if (locKeys.size() > 1)
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                            AIsDefsCodegenDiagnosticIds.Error.E00604__CONFLICTING_CANONICAL_IDENTITY, locAlias + ": " + locKeys));
                locQueries.addAll(locKeys);
            }
        } else if (aRequired == null) {
            locQueries.addAll(java.keySet());
            locQueries.addAll(python.keySet());
        } else locQueries.addAll(aRequired);
        for (TypeKey locQuery : locQueries) {
            var locSchema = locSchemas.containsKey(locQuery.schemaIdentity())
                    ? registerSchema(locSchemas, locQuery.schemaIdentity()) : locQuery.schemaIdentity();
            var identity = new TypeKey(locSchema, locQuery.typePathComponents(), locQuery.typeName());
            if (!java.containsKey(identity) && !python.containsKey(identity)) continue;
            String javaSymbol = mostDerived(identity, "java", java.get(identity), javaOrigins.get(identity));
            String pythonSymbol = mostDerived(identity, "python", python.get(identity), pythonOrigins.get(identity));
            String pythonModule = null, pythonType = null;
            if (pythonSymbol != null) {
                int dot = pythonSymbol.lastIndexOf('.');
                if (dot < 1) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00483__INVALID_PYTHON_CONTRACT, String.valueOf(pythonSymbol)));
                pythonModule = pythonSymbol.substring(0, dot);
                pythonType = pythonSymbol.substring(dot + 1);
            }
            result.put(identity, new ContractSymbols(javaSymbol, pythonModule, pythonType, identity));
        }
        return Map.copyOf(result);
    }

    private static void scanJava(String source, Path file,
            Map<TypeKey, Map<String, Set<String>>> index,
            Map<TypeKey, Map<String, Path>> origins, Map<String, Set<TypeKey>> aliases,
            Map<SchemaKey,SchemaKey> aSchemas) {
        Matcher locEnum = Pattern.compile("\\bpublic\\s+enum\\s+(\\w+)").matcher(source);
        Matcher locPackage = JAVA_PACKAGE.matcher(source);
        if (locEnum.find() && locPackage.find()) {
            for (TypeKey locKey : structuredIdentities(source.substring(0, locEnum.start()), true))
                recordCandidate(index, origins, aliases, aSchemas, new Contract(null, locKey,
                        locPackage.group(1) + "." + locEnum.group(1), Set.of()), file);
            return;
        }
        if (file.toString().contains("java.gen.boot") || !JAVA_ANNOTATION.matcher(source).find()) return;
        Matcher packageMatch = JAVA_PACKAGE.matcher(source), typeMatch = JAVA_TYPE.matcher(source);
        if (!packageMatch.find() || !typeMatch.find()) return;
        int brace = source.indexOf('{', typeMatch.end());
        if (brace < 0) return;
        String header = source.substring(typeMatch.end(), brace);
        String metadata = source.substring(0, typeMatch.start());
        TypeKey key = structuredIdentity(metadata, true);
        Set<String> identities = schemaIdentities(metadata, true);
        if (identities.isEmpty() && key == null) return;
        if (identities.isEmpty()) identities = java.util.Collections.singleton(null);
        String pack = packageMatch.group(1);
        Map<String, String> imports = new HashMap<>();
        Matcher importMatch = Pattern.compile("(?m)^import\\s+([\\w.]+)\\s*;").matcher(source);
        while (importMatch.find()) {
            String imported = importMatch.group(1);
            imports.put(imported.substring(imported.lastIndexOf('.') + 1), imported);
        }
        Set<String> parents = new HashSet<>();
        Matcher extendsMatch = Pattern.compile("\\bextends\\s+(.+)", Pattern.DOTALL).matcher(withoutGenericArguments(header));
        if (extendsMatch.find()) {
            String flat = withoutGenericArguments(extendsMatch.group(1));
            for (String part : flat.split(",")) {
                String base = part.trim();
                if (base.isEmpty()) continue;
                base = base.split("\\s+", 2)[0];
                parents.add(base.contains(".") ? base : imports.getOrDefault(base, pack + "." + base));
            }
        }
        if (!java.util.Collections.disjoint(parents, JAVA_SDO_BASES)) return;
        for (String identity : identities) {
            recordCandidate(index, origins, aliases, aSchemas, new Contract(identity, key,
                    pack + "." + typeMatch.group(1), Set.copyOf(parents)), file);
        }
    }

    /**
     * Inspect Python read-only DataObject classes and their directly declared bases.
     * @param source complete generated module text
     * @param file source path within a python.gen tree
     * @param index candidate identity map receiving the declaration
     */
    private static void scanPython(String source, Path file, Path root,
            Map<TypeKey, Map<String, Set<String>>> index,
            Map<TypeKey, Map<String, Path>> origins, Map<String, Set<TypeKey>> aliases,
            Map<SchemaKey,SchemaKey> aSchemas) {
        String path = file.toString().replace('\\', '/');
        boolean boot = path.contains("/python.gen.boot/");
        int marker = path.lastIndexOf(boot ? "/python.gen.boot/" : "/python.gen/");
        String module = marker >= 0
                ? path.substring(marker + (boot ? "/python.gen.boot/" : "/python.gen/").length())
                : root.relativize(file).toString().replace('\\', '/')
                    .replaceFirst("^(?:.*?/)?(?:site-packages|purelib|platlib)/", "");
        module = module.replace('/', '.').replaceAll("\\.py$", "");
        Map<String, String> imports = new HashMap<>();
        Matcher importMatch = PY_IMPORT.matcher(source);
        while (importMatch.find()) {
            String alias = importMatch.group(3) == null ? importMatch.group(2) : importMatch.group(3);
            String imported = importMatch.group(1);
            if (imported.startsWith(".")) {
                int level = 0;
                while (level < imported.length() && imported.charAt(level) == '.') level++;
                String[] parts = module.split("\\.");
                if (level >= parts.length) continue;
                String prefix = String.join(".", java.util.Arrays.copyOf(parts, parts.length - level));
                imported = prefix + (level == imported.length() ? "" : "." + imported.substring(level));
            }
            imports.put(alias, imported + "." + importMatch.group(2));
        }
        Matcher modules = Pattern.compile("(?m)^import\\s+([\\w.]+)(?:\\s+as\\s+(\\w+))?").matcher(source);
        while (modules.find()) {
            String imported = modules.group(1);
            String alias = modules.group(2);
            String first = imported.split("\\.")[0];
            imports.put(alias == null ? first : alias, alias == null ? first : imported);
        }
        Matcher typeMatch = PY_CLASS.matcher(source);
        List<int[]> declarations = new ArrayList<>();
        while (typeMatch.find()) declarations.add(new int[]{typeMatch.start(), typeMatch.end()});
        for (int i = 0; i < declarations.size(); i++) {
            int start = declarations.get(i)[0];
            int end = i + 1 < declarations.size() ? declarations.get(i + 1)[0] : source.length();
            String block = source.substring(start, end);
            Matcher declaration = PY_CLASS.matcher(block);
            if (!declaration.find()) continue;
            Set<String> parents = new HashSet<>();
            for (String raw : withoutGenericArguments(declaration.group(2) == null ? "" : declaration.group(2)).split(",")) {
                String base = raw.trim();
                if (base.isEmpty() || base.contains("=")) continue; // metaclass and other class keywords
                int dot = base.indexOf('.');
                String first = dot < 0 ? base : base.substring(0, dot);
                parents.add(imports.getOrDefault(first, module + "." + first)
                        + (dot < 0 ? "" : base.substring(dot)));
            }
            Set<String> identities;
            TypeKey key = null;
            if (!java.util.Collections.disjoint(parents, PY_ENUM_BASES)) {
                for (TypeKey locKey : structuredIdentities(block, false))
                    recordCandidate(index, origins, aliases, aSchemas, new Contract(null, locKey,
                            module + "." + declaration.group(1), Set.of()), file);
                continue;
            } else {
                if (boot || !java.util.Collections.disjoint(parents, PY_SDO_BASES)) continue;
                // Schema decorators are attached to this declaration,
                // including line-wrapped decorator arguments.
                Matcher attached = Pattern.compile("(?m)(?:^@[^\\r\\n]+(?:\\R(?:[ \\t]+[^\\r\\n]*|\\)[ \\t]*))*\\R)+\\z")
                        .matcher(source.substring(0, start));
                String decorators = attached.find() ? attached.group() : "";
                Matcher decorator = Pattern.compile("(?m)^@([\\w.]+)\\s*\\(").matcher(decorators);
                StringBuffer resolved = new StringBuffer();
                boolean implementation = false;
                while (decorator.find()) {
                    String name = imports.getOrDefault(decorator.group(1), decorator.group(1));
                    if (name.equals("eu.algites.lib.data.smartdataobject.impl.common."
                            + "aia_smart_data_object_implementation_binding.AIaSmartDataObjectImplementationBinding"))
                        implementation = true;
                    decorator.appendReplacement(resolved, Matcher.quoteReplacement("@" + name + "("));
                }
                if (implementation) continue;
                decorator.appendTail(resolved);
                String body = block.split("(?m)^@", 2)[0];
                String metadata = resolved + body;
                identities = schemaIdentities(metadata, false);
                key = structuredIdentity(metadata, false);
                if (identities.isEmpty() && key != null) identities = java.util.Collections.singleton(null);
            }
            for (String identity : identities)
                recordCandidate(index, origins, aliases, aSchemas, new Contract(identity, key,
                        module + "." + declaration.group(1), Set.copyOf(parents)), file);
        }
    }

    /**
     * Collect independent format-specific schema identities from one unified
     * read-only declaration. No equality is required between XML, JSON and YAML
     * IDs or versions. Each source format retains independent metadata.
     *
     * @param source one Java compilation unit or Python class source block
     * @param java true for Java annotation syntax, false for Python decorator syntax
     * @return unique qualified XML type and JSON/YAML public URLs
     */
    private static TypeKey structuredIdentity(String aSource, boolean aJavaSyntax) {
        return structuredIdentities(aSource, aJavaSyntax).stream().findFirst().orElse(null);
    }

    private static Set<TypeKey> structuredIdentities(String aSource, boolean aJavaSyntax) {
        Set<TypeKey> locIdentities = new LinkedHashSet<>();
        String locLiteral = "(?:\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*')";
        Matcher locAnnotation = Pattern.compile("(?:@|=\\s*|[,(]\\s*)(?:[\\w.]+\\.)?(?:AIaDataObject|AIcdDataObject)\\s*\\(").matcher(aSource);
        while (locAnnotation.find()) {
            /* Match only the arguments of this annotation, respecting quoted strings and nested tuples. */
            int locStart = locAnnotation.end(), locEnd = locStart, locDepth = 1;
            char locQuote = 0;
            for (; locEnd < aSource.length(); locEnd++) {
                char locCharacter = aSource.charAt(locEnd);
                if (locQuote != 0) {
                    if (locCharacter == '\\') locEnd++;
                    else if (locCharacter == locQuote) locQuote = 0;
                } else if (locCharacter == '\'' || locCharacter == '"') locQuote = locCharacter;
                else if (locCharacter == '(') locDepth++;
                else if (locCharacter == ')' && --locDepth == 0) break;
            }
            String locArguments = aSource.substring(locStart, locEnd);
            Map<String, Object> locValues = new LinkedHashMap<>();
            for (String locName : List.of("schemaPathPrefix", "schemaPathComponents", "schemaName",
                    "schemaIdentityVersion", "typePathComponents", "typeName")) {
                String locField = aJavaSyntax ? locName : locName.replaceAll("([A-Z])", "_$1").toLowerCase(java.util.Locale.ROOT);
                Matcher locFound = Pattern.compile("\\b" + locField + "\\s*=\\s*(" + locLiteral
                        + "|[({\\[]\\s*(?:" + locLiteral + "\\s*,?\\s*)*[)}\\]])").matcher(locArguments);
                if (!locFound.find()) continue;
                String locValue = locFound.group(1);
                Matcher locStrings = Pattern.compile(locLiteral).matcher(locValue);
                List<String> locParts = new ArrayList<>();
                while (locStrings.find()) {
                    String locToken = locStrings.group();
                    locParts.add(locToken.substring(1, locToken.length() - 1).translateEscapes());
                }
                locValues.put(locName, locName.endsWith("Components") ? locParts : locParts.get(0));
            }
            TypeKey locIdentity = TypeKey.fromMetadata(locValues);
            if (locIdentity != null) locIdentities.add(locIdentity);
        }
        return locIdentities;
    }

    private static Set<String> schemaIdentities(String source, boolean java) {
        Map<String, String> attributes = new LinkedHashMap<>();
        Pattern annotation = Pattern.compile("(?:@|=\\s*)(?:[\\w.]+\\.)?(AIaDataObjectJsonSchema|AIaDataObjectYamlSchema|"
                + "AIaDataObjectXmlSchema)\\s*\\(([^)]*)\\)");
        Matcher matches = annotation.matcher(source);
        while (matches.find()) attributes.put(matches.group(1), matches.group(2));
        String xml = attributes.get("AIaDataObjectXmlSchema");
        String json = attributes.get("AIaDataObjectJsonSchema");
        String yaml = attributes.get("AIaDataObjectYamlSchema");
        Set<String> result = new HashSet<>();
        Matcher locXmlKind = xml == null ? null : (java ? JAVA_XML_TYPE : Pattern.compile(
                "\\bdefinition_kind\\s*=\\s*[\\w.]+\\.(TYPE|ELEMENT)\\b")).matcher(xml);
        if (locXmlKind != null && locXmlKind.find()) {
            Matcher namespace = (java ? JAVA_XML_NAMESPACE : PY_XML_NAMESPACE).matcher(xml);
            Matcher name = (java ? JAVA_XML_NAME : PY_XML_NAME).matcher(xml);
            if (namespace.find() && name.find()) {
                String locQName = (namespace.group(1).isEmpty() ? "" : "{" + namespace.group(1) + "}") + name.group(1);
                result.add("ELEMENT".equals(locXmlKind.group(1)) ? "xml:element:" + locQName
                        : "{" + namespace.group(1) + "}" + name.group(1));
            }
        }
        for (String metadata : new String[] {json, yaml}) {
            if (metadata == null) continue;
            Matcher uri = (java ? JAVA_URL : PY_URL).matcher(metadata);
            if (uri.find()) result.add(uri.group(1));
        }
        return result;
    }

    /**
     * Remove nested generic arguments so comma separators represent parent types.
     * @param source Java/Python base-type declaration
     * @return declaration without generic argument groups
     */
    private static String withoutGenericArguments(String source) {
        StringBuilder result = new StringBuilder();
        int depth = 0;
        for (int i = 0; i < source.length(); i++) {
            char item = source.charAt(i);
            if (item == '<' || item == '[') { depth++; continue; }
            if (item == '>' || item == ']') { if (depth > 0) depth--; continue; }
            if (depth == 0) result.append(item);
        }
        return result.toString();
    }

    /**
     * Add a candidate and reject contradictory metadata for one symbol.
     * @param index schema identity candidate index
     * @param aContract complete contract, including source alias, canonical key and producer symbol
     */
    private static void recordCandidate(Map<TypeKey, Map<String, Set<String>>> index,
            Map<TypeKey, Map<String, Path>> origins, Map<String, Set<TypeKey>> aliases,
            Map<SchemaKey,SchemaKey> aSchemas, Contract aContract, Path source) {
        String alias = aContract.sourceAlias();
        TypeKey key = aContract.identity();
        String symbol = aContract.symbol();
        Set<String> parents = aContract.parents();
        // Unrelated contracts must not block the artifact being generated.
        if (key == null) return;
        registerSchema(aSchemas, key.schemaIdentity());
        TypeKey identity = key;
        if (alias != null) aliases.computeIfAbsent(alias, ignored -> new LinkedHashSet<>()).add(key);
        Map<String, Set<String>> group = index.computeIfAbsent(identity, ignored -> new LinkedHashMap<>());
        Set<String> previous = group.putIfAbsent(symbol, Set.copyOf(parents));
        Map<String, Path> locations = origins.computeIfAbsent(identity, ignored -> new LinkedHashMap<>());
        if (previous != null && !previous.equals(parents)) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00484__CONFLICTING_GENERATED_CONTRACT_PARENTS_PARENTS, String.valueOf(identity), String.valueOf(symbol), String.valueOf(locations.get(symbol)), String.valueOf(previous), String.valueOf(source), String.valueOf(parents)));
        }
        if (previous == null) locations.put(symbol, source);
    }

    /**
     * Select the unique interface inheriting all other same-identity candidates.
     * @param identity schema identity for diagnostics
     * @param technology technology label for diagnostics
     * @param group candidates mapped to immediate parent symbols
     * @return fully qualified selected symbol; null when no candidate exists
     */
    private static String mostDerived(TypeKey identity, String technology,
            Map<String, Set<String>> group, Map<String, Path> origins) {
        if (group == null || group.isEmpty()) return null;
        // Current generated product contracts supersede temporary compiler
        // ABI seeds, staged build/lib copies and compiled shadows of the same
        // schema identity. Genuine competing product sources stay ambiguous.
        String generatedRoot = technology.equals("java") ? "java.gen" : "python.gen";
        boolean hasSource = group.keySet().stream().anyMatch(symbol ->
                origins.get(symbol) != null
                        && origins.get(symbol).toString().replace('\\', '/').contains("/" + generatedRoot + "/"));
        if (hasSource) {
            Map<String, Set<String>> live = new LinkedHashMap<>();
            for (var entry : group.entrySet()) {
                Path origin = origins.get(entry.getKey());
                String path = origin == null ? "" : origin.toString().replace('\\', '/');
                if (path.contains("/" + generatedRoot + "/")
                        || (!path.contains(".gen.boot/") && !path.contains("/build/lib/")
                            && !path.endsWith(".class"))) {
                    live.put(entry.getKey(), entry.getValue());
                }
            }
            group = live;
        }
        List<String> winners = new ArrayList<>();
        if (group.size() == 1) return group.keySet().iterator().next();
        for (String candidate : group.keySet()) {
            Set<String> ancestors = new HashSet<>();
            var pending = new ArrayDeque<>(group.get(candidate));
            while (!pending.isEmpty()) {
                String parent = pending.pop();
                if (ancestors.add(parent)) pending.addAll(group.getOrDefault(parent, Set.of()));
            }
            if (group.keySet().stream().allMatch(other -> other.equals(candidate) || ancestors.contains(other))) {
                winners.add(candidate);
            }
        }
        if (winners.size() != 1) {
            List<String> descriptions = new ArrayList<>();
            for (String symbol : group.keySet()) {
                descriptions.add(symbol + " [" + origins.get(symbol) + "]");
            }
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00078__AMBIGUOUS_EXISTING_GENERATED_CONTRACT_UNRELATED_CANDIDATES, String.valueOf(identity), String.valueOf(technology), String.valueOf(String.join(", ", descriptions))));
        }
        return winners.get(0);
    }
}
