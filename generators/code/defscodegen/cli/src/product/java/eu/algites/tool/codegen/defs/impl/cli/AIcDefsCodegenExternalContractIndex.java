package eu.algites.tool.codegen.defs.impl.cli;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.SchemaKey;
import static eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.registerSchema;
import eu.algites.tool.codegen.defs.impl.cli.AIcDefsCodegenCompiledContractReader.Contract;

import eu.algites.lib.naming.convention.AIiNameComponentValue;
import eu.algites.lib.naming.convention.impl.standard.AIcNameConventionCatalog;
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
    /** Extract Python metadata-bearing classes, not module-level helper functions. */
    private static final Pattern PY_CLASS = Pattern.compile("(?m)^class\\s+(\\w+)(?:\\s*\\(([^:]*?)\\))?\\s*:", Pattern.DOTALL);
    /** Extract Python absolute imports to resolve inheritance across modules. */
    private static final Pattern PY_IMPORT = Pattern.compile("(?m)^from\\s+([\\w.]+)\\s+import\\s+(\\w+)(?:\\s+as\\s+(\\w+))?");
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

    /** Naming configurations already selected by the Defs CLI. */
    public record NativeNaming(Map<String, AIcNameConventionCatalog> catalogs,
            Map<String, Map<String, String>> conventions, Set<String> formats,
            java.util.function.BiFunction<String, String, SchemaKey> xmlIdentity) {

        private TypeKey nativeType(String aLanguage, String aPackage, String aName, boolean aEnum) {
            var locCatalog = catalogs.get(aLanguage);
            var locRoles = conventions.get(aLanguage);
            if (locCatalog == null || locRoles == null) return null;
            List<TypeKey> locMatches = new ArrayList<>();
            Set<String> locProfiles = new LinkedHashSet<>();
            for (String locRole : aEnum ? List.of("enum") : List.of("common_interface", "business_parent")) {
                String locProfile = locRoles.get(locRole);
                if (locProfile == null || !locProfiles.add(locProfile) || !locCatalog.isNameValueMatchingConvention(locProfile, "type_name", aName)) continue;
                var locValues = locCatalog.extractVariableValues(locProfile, "type_name", aName);
                String locIdentifier = AIiNameComponentValue.requireSingleValue(locValues, "identifier");
                String locOrigin = locCatalog.resolveVariableConventionId(locProfile, "type_name", "identifier");
                String locType = locCatalog.convertVariableValueBetweenConventions(locIdentifier, locOrigin, "upper_camel_case_1");
                String locSchema = locCatalog.convertVariableValueBetweenConventions(locIdentifier, locOrigin, "lower_kebab_case_1");
                List<String> locPath = new ArrayList<>();
                if (java.util.Arrays.stream(aPackage.split("\\.")).anyMatch(aPart ->
                        !locCatalog.isNameValueMatchingConvention(locProfile, "package_segment_name", aPart))) continue;
                for (String locPart : aPackage.split("\\.")) {
                    var locPackage = locCatalog.extractVariableValues(locProfile, "package_segment_name", locPart);
                    locPath.add(AIiNameComponentValue.requireSingleValue(locPackage, "identifier"));
                }
                locMatches.add(new TypeKey(new SchemaKey(null, locPath, locSchema,
                        AIiNameComponentValue.singleValueOrNull(locValues, "version")), List.of(), locType));
            }
            if (locMatches.size() > 1)
                throw new IllegalArgumentException("Ambiguous native contract naming convention: " + aPackage + "." + aName);
            return locMatches.stream().findFirst().orElse(null);
        }

        /** Resolve real format annotations; only unannotated contracts use native package/type naming. */
        public List<Contract> resolve(String aLanguage, String aPackage, String aName,
                boolean aEnum, Set<String> aParents, String aSymbol, Map<String, Map<String, Object>> aAnnotations) {
            List<Contract> locResult = new ArrayList<>();
            String locPrefix = String.valueOf(aAnnotations.getOrDefault("AIaDataObject", Map.of()).getOrDefault("schemaPathPrefix", ""));
            boolean locAnnotated = false;
            for (String locFormat : List.of("jsondefs", "yamldefs", "xmldefs")) {
                String locAnnotation = switch (locFormat) {
                    case "jsondefs" -> "AIaDataObjectJsonSchema";
                    case "yamldefs" -> "AIaDataObjectYamlSchema";
                    default -> "AIaDataObjectXmlSchema";
                };
                var locFields = aAnnotations.get(locAnnotation);
                if (locFields == null) continue;
                locAnnotated = true;
                if (!formats.contains(locFormat)) continue;
                SchemaKey locSchema;
                String locType, locAlias;
                if (locFormat.equals("xmldefs")) {
                    String locNamespace = String.valueOf(locFields.getOrDefault("namespace", ""));
                    String locLocation = String.valueOf(locFields.getOrDefault("schemaLocation", ""));
                    locType = String.valueOf(locFields.getOrDefault("namespaceLocalName", ""));
                    if (locType.isBlank()) continue;
                    locSchema = xmlIdentity.apply(locNamespace, locLocation);
                    locAlias = "ELEMENT".equals(locFields.get("definitionKind"))
                            ? "xml:element:" + (locNamespace.isEmpty() ? "" : "{" + locNamespace + "}") + locType
                            : "{" + locNamespace + "}" + locType;
                } else {
                    /* schemaId is the canonical dotted logical ID emitted by DefsCodegen, not a retrieval URL. */
                    String locId = String.valueOf(locFields.getOrDefault("schemaId", ""));
                    if (locId.isBlank()) continue;
                    String[] locParts = locId.split("#", 2);
                    List<String> locPath = List.of(locParts[0].split("\\.", -1));
                    String locVersion = String.valueOf(locFields.getOrDefault("schemaVersion", "-1"));
                    locSchema = new SchemaKey(locPrefix.isBlank() ? null : locPrefix,
                            locPath.subList(0, locPath.size() - 1), locPath.getLast(),
                            locVersion.equals("-1") ? null : locVersion);
                    if (locParts.length == 2 && locParts[1].matches("/(?:\\$defs|definitions)/[^/]+")) {
                        locType = locParts[1].substring(locParts[1].lastIndexOf('/') + 1).replace("~1", "/").replace("~0", "~");
                    } else if (locParts.length == 1 || locParts[1].isEmpty()) {
                        var locNative = nativeType(aLanguage, aPackage, aName, aEnum);
                        if (locNative == null) continue;
                        locType = locNative.typeName();
                    } else continue;
                    locAlias = String.valueOf(locFields.getOrDefault("schemaUrl", ""));
                    if (locAlias.isBlank()) locAlias = null;
                }
                if (locSchema != null) locResult.add(new Contract(locAlias,
                        new TypeKey(locSchema, List.of(), locType), aSymbol, aParents));
            }
            if (!locAnnotated) {
                var locKey = nativeType(aLanguage, aPackage, aName, aEnum);
                if (locKey != null) locResult.add(new Contract(null, locKey, aSymbol, aParents));
            }
            return List.copyOf(locResult);
        }
    }

    /** Read literal fields of the actual schema annotations from a source declaration. */
    private static Map<String, Map<String, Object>> nativeAnnotations(String aSource) {
        Map<String, Map<String, Object>> locResult = new LinkedHashMap<>();
        Matcher locAnnotations = Pattern.compile("(?:@|=\\s*)(?:[\\w.]+\\.)?(AIaDataObject(?:JsonSchema|YamlSchema|XmlSchema)?|AIcdDataObject)\\s*\\(([^)]*)\\)").matcher(aSource);
        while (locAnnotations.find()) {
            Map<String, Object> locFields = new LinkedHashMap<>();
            Matcher locField = Pattern.compile("(\\w+)\\s*=\\s*(?:\"((?:\\\\.|[^\"\\\\])*)\"|'((?:\\\\.|[^'\\\\])*)'|(-?\\d+)|[\\w.]+\\.(TYPE|ELEMENT))").matcher(locAnnotations.group(2));
            while (locField.find()) {
                String locName = locField.group(1);
                String[] locParts = locName.split("_");
                locName = locParts[0];
                for (int locIndex = 1; locIndex < locParts.length; locIndex++)
                    locName += Character.toUpperCase(locParts[locIndex].charAt(0)) + locParts[locIndex].substring(1);
                for (int locGroup = 2; locGroup <= 5; locGroup++)
                    if (locField.group(locGroup) != null) {
                        locFields.put(locName, locField.group(locGroup).translateEscapes()); break;
                    }
            }
            locResult.put(locAnnotations.group(1).equals("AIcdDataObject") ? "AIaDataObject" : locAnnotations.group(1), locFields);
        }
        return locResult;
    }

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
     * @param aRoots configured local checkouts containing generated read-only contracts
     * @param aRequired requested source aliases, or null for a complete index
     * @param aNaming configured native naming resolver
     * @return schema identities mapped to unambiguous Java/Python source symbols
     * @throws IOException if a generated source file cannot be read
     * @throws IllegalArgumentException on unrelated duplicate contracts or conflicting symbols
     */
    public static Map<String, ContractSymbols> resolve(List<Path> aRoots, Set<String> aRequired,
            NativeNaming aNaming) throws IOException {
        Map<String, Set<TypeKey>> locAliases = new LinkedHashMap<>();
        var locIndexed = resolveKeys(aRoots, null, aRequired, locAliases, aNaming);
        Map<String, ContractSymbols> locResult = new LinkedHashMap<>();
        for (String locAlias : locAliases.keySet()) {
            if (aRequired != null && !aRequired.contains(locAlias)) continue;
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
    public static Map<TypeKey, ContractSymbols> resolveStructured(List<Path> aRoots, Set<TypeKey> aRequired, NativeNaming aNaming) throws IOException {
        return resolveKeys(aRoots, aRequired, null, new LinkedHashMap<>(), aNaming);
    }

    private static Map<TypeKey, ContractSymbols> resolveKeys(List<Path> roots, Set<TypeKey> aRequired,
            Set<String> aRequiredAliases,
            Map<String, Set<TypeKey>> aliases, NativeNaming aNaming) throws IOException {
        java.util.Objects.requireNonNull(aNaming);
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
                        for (var compiled : AIcDefsCodegenCompiledContractReader.readAll(file, aNaming)) {
                            recordCandidate(java, javaOrigins, aliases, locSchemas,
                                    compiled, file);
                        }
                        continue;
                    }
                    if (Files.size(file) > MAX_SOURCE_BYTES) continue;
                    boolean isJava = path.endsWith(".java")
                            && (path.contains("/java.gen/") || path.contains("/java.gen.boot/") || path.contains("/src/product/java/"));
                    boolean publishedPython = Pattern.compile("(?:^|/)(?:site-packages|purelib|platlib)/")
                            .matcher(relativePath).find()
                            || (!Files.isDirectory(root.resolve("devops"))
                                && !Files.exists(root.resolve("modustro-artifact.yml"))
                                && !Pattern.compile("(?:^|/)src/(?:product|develop)/python/").matcher(relativePath).find());
                    boolean isPython = path.endsWith(".py") && (path.contains("/python.gen/")
                            || path.contains("/python.gen.boot/") || publishedPython || path.contains("/src/product/python/"));
                    if (!isJava && !isPython) continue;
                    String content = Files.readString(file);
                    if (isJava) scanJava(content, file, java, javaOrigins, aliases, locSchemas, aNaming);
                    else scanPython(content, file, root, python, pythonOrigins, aliases, locSchemas, aNaming);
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
            Map<SchemaKey,SchemaKey> aSchemas, NativeNaming aNaming) {
        Matcher locEnum = Pattern.compile("\\bpublic\\s+enum\\s+(\\w+)").matcher(source);
        Matcher locPackage = JAVA_PACKAGE.matcher(source);
        if (locEnum.find() && locPackage.find()) {
            for (var locContract : aNaming.resolve("java", locPackage.group(1), locEnum.group(1), true,
                    Set.of(), locPackage.group(1) + "." + locEnum.group(1), nativeAnnotations(source.substring(0, locEnum.start()))))
                recordCandidate(index, origins, aliases, aSchemas, locContract, file);
            return;
        }
        if (file.toString().contains("java.gen.boot")) return;
        Matcher packageMatch = JAVA_PACKAGE.matcher(source), typeMatch = JAVA_TYPE.matcher(source);
        if (!packageMatch.find() || !typeMatch.find()) return;
        int brace = source.indexOf('{', typeMatch.end());
        if (brace < 0) return;
        String header = source.substring(typeMatch.end(), brace);
        String metadata = source.substring(0, typeMatch.start());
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
        var locAnnotations = nativeAnnotations(metadata);
        if (locAnnotations.isEmpty() && !parents.contains("eu.algites.lib.data.dataobject.AIiDataObject")) return;
        for (var locContract : aNaming.resolve("java", pack, typeMatch.group(1), false, Set.copyOf(parents),
                pack + "." + typeMatch.group(1), locAnnotations))
            recordCandidate(index, origins, aliases, aSchemas, locContract, file);
        return;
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
            Map<SchemaKey,SchemaKey> aSchemas, NativeNaming aNaming) {
        String path = file.toString().replace('\\', '/');
        boolean boot = path.contains("/python.gen.boot/");
        int marker = path.lastIndexOf(boot ? "/python.gen.boot/" : "/python.gen/");
        if (marker < 0 && path.contains("/src/product/python/")) {
            marker = path.lastIndexOf("/src/product/python/");
        }
        String module = marker >= 0
                ? path.substring(marker + (path.startsWith("/src/product/python/", marker) ? "/src/product/python/" : boot ? "/python.gen.boot/" : "/python.gen/").length())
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
            if (!java.util.Collections.disjoint(parents, PY_ENUM_BASES)) {
                if (!module.contains(".")) continue;
                for (var locContract : aNaming.resolve("python", module.substring(0, module.lastIndexOf('.')), declaration.group(1), true,
                        Set.of(), module + "." + declaration.group(1), nativeAnnotations(block)))
                    recordCandidate(index, origins, aliases, aSchemas, locContract, file);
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
                var locAnnotations = nativeAnnotations(metadata);
                if (locAnnotations.isEmpty() && !parents.contains("eu.algites.lib.data.dataobject.aii_data_object.AIiDataObject")) continue;
                if (!module.contains(".")) continue;
                for (var locContract : aNaming.resolve("python", module.substring(0, module.lastIndexOf('.')), declaration.group(1), false,
                        Set.copyOf(parents), module + "." + declaration.group(1), locAnnotations))
                    recordCandidate(index, origins, aliases, aSchemas, locContract, file);
                continue;
            }
        }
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
