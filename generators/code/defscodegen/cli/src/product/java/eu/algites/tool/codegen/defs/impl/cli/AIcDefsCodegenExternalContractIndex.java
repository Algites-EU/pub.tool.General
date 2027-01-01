package eu.algites.tool.codegen.defs.impl.cli;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.SchemaKey;
import static eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.registerSchema;
import eu.algites.tool.codegen.defs.impl.cli.AIcDefsCodegenCompiledContractReader.Contract;

import eu.algites.lib.naming.convention.AIiNameComponentValue;
import eu.algites.lib.naming.convention.AIiNameConventionCatalog;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.ParameterizedTypeTree;
import com.sun.source.tree.AnnotatedTypeTree;
import com.sun.source.tree.AssignmentTree;
import com.sun.source.tree.LiteralTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.util.JavacTask;
import javax.lang.model.element.Modifier;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.ToolProvider;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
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
import java.util.stream.Stream;

/**
 * Resolves existing, read-only Java Defs contracts by their schema
 * identity and declared inheritance, independent of naming-profile prefixes.
 *
 * <p>Every XML/JSON/YAML identity of a unified read-only DataObject is indexed
 * onto that same contract. All explicitly supplied candidates are peers.
 * Independent competing source contracts
 * remain validation errors. Writable SDO interfaces are never candidates.</p>
 *
 * @author linhart1
 */
public final class AIcDefsCodegenExternalContractIndex {
    /** Maximum individual generated-source size accepted during indexing. */
    private static final long MAX_SOURCE_BYTES = 2_000_000;
    // Stable framework API identities, not names of generated types.
    static final Set<String> JAVA_SDO_BASES = Set.of(
            "eu.algites.lib.data.smartdataobject.AIiSmartDataObject",
            "eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject");
    /** Naming configurations already selected by the Defs CLI. */
    public record NativeNaming(Map<String, AIiNameConventionCatalog<?>> catalogs,
            Map<String, Map<String, String>> conventions, Set<String> formats,
            java.util.function.BiFunction<String, String, SchemaKey> xmlIdentity) {

        private record NativeComponent(String profile, String type, String schema, String version) {}

        private NativeComponent nativeComponent(String aLanguage, String aName, List<String> aRoles) {
            var locCatalog = catalogs.get(aLanguage);
            var locRoles = conventions.get(aLanguage);
            if (locCatalog == null || locRoles == null) return null;
            List<NativeComponent> locMatches = new ArrayList<>();
            Set<String> locProfiles = new LinkedHashSet<>();
            for (String locRole : aRoles) {
                String locProfile = locRoles.get(locRole);
                if (locProfile == null || !locProfiles.add(locProfile)
                        || !locCatalog.isNameMatchingConventionForStructuralRole(locProfile, "type_name", aName)) continue;
                var locValues = locCatalog.extractVariableValuesFromName(locProfile, "type_name", aName);
                String locIdentifier = AIiNameComponentValue.requireSingleValue(locValues, "identifier");
                String locOrigin = locCatalog.evaluateVariableConventionIdInNameComposition(locProfile, "type_name", "identifier");
                locMatches.add(new NativeComponent(locProfile,
                        locCatalog.convertVariableValueBetweenVariableConventions(locIdentifier, locOrigin, "upper_camel_case_1"),
                        locCatalog.convertVariableValueBetweenVariableConventions(locIdentifier, locOrigin, "lower_kebab_case_1"),
                        AIiNameComponentValue.singleValueOrNull(locValues, "version")));
            }
            if (locMatches.size() > 1)
                throw new IllegalArgumentException("Ambiguous native contract naming convention: " + aName);
            return locMatches.stream().findFirst().orElse(null);
        }

        private TypeKey nativeType(String aLanguage, String aPackage, String aName, boolean aEnum) {
            var locCatalog = catalogs.get(aLanguage);
            String[] locComponents = aName.split("\\.");
            var locRoot = nativeComponent(aLanguage, locComponents[0],
                    aEnum && locComponents.length == 1 ? List.of("enum") : List.of("common_interface", "business_parent"));
            if (locRoot == null) return null;
            List<String> locPath = new ArrayList<>();
            for (String locPart : aPackage.split("\\.")) {
                if (!locCatalog.isNameMatchingConventionForStructuralRole(locRoot.profile(), "package_segment_name", locPart)) return null;
                var locPackage = locCatalog.extractVariableValuesFromName(locRoot.profile(), "package_segment_name", locPart);
                locPath.add(AIiNameComponentValue.requireSingleValue(locPackage, "identifier"));
            }
            List<String> locOwners = new ArrayList<>();
            var locCurrent = locRoot;
            for (int locIndex = 1; locIndex < locComponents.length; locIndex++) {
                locOwners.add(locCurrent.type());
                locCurrent = nativeComponent(aLanguage, locComponents[locIndex],
                        aEnum && locIndex == locComponents.length - 1 ? List.of("nested_enum") : List.of("nested_interface"));
                if (locCurrent == null) return null;
                if (locCurrent.version() != null && !java.util.Objects.equals(locCurrent.version(), locRoot.version()))
                    throw new IllegalArgumentException("Nested contract version differs from root: " + aName);
            }
            return new TypeKey(new SchemaKey(null, locPath, locRoot.schema(), locRoot.version()), locOwners, locCurrent.type());
        }

        /** Resolve real format annotations; only unannotated contracts use native package/type naming. */
        public List<Contract> resolve(String aLanguage, String aPackage, String aName,
                boolean aEnum, Set<String> aParents, String aSymbol, Map<String, Map<String, Object>> aAnnotations) {
            List<Contract> locResult = new ArrayList<>();
            String locPrefix = String.valueOf(aAnnotations.getOrDefault("AIaDataObject", Map.of()).getOrDefault("schemaPathPrefix", ""));
            boolean locAnnotated = false;
            var locNativeKey = nativeType(aLanguage, aPackage, aName, aEnum);
            var locNestedPath = locNativeKey == null ? List.<String>of() : locNativeKey.typePathComponents();
            if (aName.contains(".") && locNestedPath.isEmpty()) return List.of();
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
                            locPath.subList(0, locPath.size() - 1), locPath.get(locPath.size() - 1),
                            locVersion.equals("-1") ? null : locVersion);
                    if (!locNestedPath.isEmpty()) {
                        locType = locNativeKey.typeName();
                    } else if (locParts.length == 2 && locParts[1].matches("/(?:\\$defs|definitions)/[^/]+")) {
                        locType = locParts[1].substring(locParts[1].lastIndexOf('/') + 1).replace("~1", "/").replace("~0", "~");
                    } else if (locParts.length == 1 || locParts[1].isEmpty()) {
                        var locNative = nativeType(aLanguage, aPackage, aName, aEnum);
                        if (locNative == null) continue;
                        locType = locNative.typeName();
                    } else continue;
                    locAlias = String.valueOf(locFields.getOrDefault("schemaUrl", ""));
                    if (locAlias.isBlank()) locAlias = null;
                    if (locAlias != null && !locNestedPath.isEmpty() && locParts.length == 2)
                        locAlias = locAlias.split("#", 2)[0] + "#" + locParts[1];
                }
                if (locSchema != null) locResult.add(new Contract(locAlias,
                        new TypeKey(locSchema, locNestedPath,
                                locNestedPath.isEmpty() ? locType : locNativeKey.typeName()), aSymbol, aParents));
            }
            if (!locAnnotated) {
                var locKey = nativeType(aLanguage, aPackage, aName, aEnum);
                if (locKey != null) locResult.add(new Contract(null, locKey, aSymbol, aParents));
            }
            return List.copyOf(locResult);
        }
    }

    /** Stateless utility; never instantiated. */
    private AIcDefsCodegenExternalContractIndex() { }

    /** Fully qualified Java source symbol with its complete canonical identity. */
    public record ContractSymbols(String javaType, TypeKey identity) { }

    /**
     * Index contracts from explicit native dependency roots, without executing
     * source files or fetching arbitrary additional paths.
     *
     * @param aRoots explicit native contract roots
     * @param aRequired requested source aliases, or null for a complete index
     * @param aNaming configured native naming resolver
     * @return schema identities mapped to unambiguous Java source symbols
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
        Map<TypeKey, Map<String, Path>> javaOrigins = new LinkedHashMap<>();
        for (Path locRoot : roots) {
            Map<Path, List<Path>> locSourcePackages = new LinkedHashMap<>();
            if (!Files.isDirectory(locRoot)) continue;
            try (Stream<Path> locStream = Files.walk(locRoot)) {
                for (Path locFile : locStream.filter(Files::isRegularFile).sorted().toList()) {
                    if (Files.isSymbolicLink(locFile)) continue;
                    String locName = locFile.getFileName().toString();
                    if (locName.endsWith(".class")) {
                        for (var locCompiled : AIcDefsCodegenCompiledContractReader.readAll(locFile, aNaming))
                            recordCandidate(java, javaOrigins, aliases, locSchemas, locCompiled, locFile);
                    } else if (locName.endsWith(".java") && Files.size(locFile) <= MAX_SOURCE_BYTES) {
                        locSourcePackages.computeIfAbsent(locFile.getParent(), aPath -> new ArrayList<>()).add(locFile);
                    }
                }
            }
            for (var locFiles : locSourcePackages.values())
                scanJava(locFiles, java, javaOrigins, aliases, locSchemas, aNaming);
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
        } else locQueries.addAll(aRequired);
        for (TypeKey locQuery : locQueries) {
            var locSchema = locSchemas.containsKey(locQuery.schemaIdentity())
                    ? registerSchema(locSchemas, locQuery.schemaIdentity()) : locQuery.schemaIdentity();
            var identity = new TypeKey(locSchema, locQuery.typePathComponents(), locQuery.typeName());
            if (!java.containsKey(identity)) continue;
            String locJavaSymbol = mostDerived(identity, java.get(identity), javaOrigins.get(identity));
            result.put(identity, new ContractSymbols(locJavaSymbol, identity));
        }
        return Map.copyOf(result);
    }

    private static void scanJava(List<Path> aFiles,
            Map<TypeKey, Map<String, Set<String>>> aIndex,
            Map<TypeKey, Map<String, Path>> aOrigins, Map<String, Set<TypeKey>> aAliases,
            Map<SchemaKey,SchemaKey> aSchemas, NativeNaming aNaming) throws IOException {
        var locCompiler = ToolProvider.getSystemJavaCompiler();
        if (locCompiler == null) throw new IOException("Java source contract indexing requires a JDK: " + aFiles);
        var locDiagnostics = new DiagnosticCollector<JavaFileObject>();
        try (var locManager = locCompiler.getStandardFileManager(
                locDiagnostics, Locale.ROOT, StandardCharsets.UTF_8)) {
            var locTask = (JavacTask) locCompiler.getTask(null, locManager, locDiagnostics,
                    List.of("-proc:none"), null, locManager.getJavaFileObjectsFromPaths(aFiles));
            var locUnits = new ArrayList<com.sun.source.tree.CompilationUnitTree>();
            locTask.parse().forEach(locUnits::add);
            var locError = locDiagnostics.getDiagnostics().stream()
                    .filter(aDiagnostic -> aDiagnostic.getKind() == Diagnostic.Kind.ERROR).findFirst();
            if (locError.isPresent()) {
                var locDiagnostic = locError.get();
                var locSource = locDiagnostic.getSource();
                String locLocation = locSource == null ? aFiles.toString() : Path.of(locSource.toUri()).toString();
                if (locDiagnostic.getLineNumber() != Diagnostic.NOPOS)
                    locLocation += ":" + locDiagnostic.getLineNumber();
                if (locDiagnostic.getColumnNumber() != Diagnostic.NOPOS)
                    locLocation += ":" + locDiagnostic.getColumnNumber();
                throw new IOException("Invalid Java contract source " + locLocation + ": "
                        + locDiagnostic.getMessage(Locale.ROOT));
            }
            Set<String> locProcessedPackages = new HashSet<>();
            for (var locUnit : locUnits) {
                if (locUnit.getPackageName() == null) continue;
                String locPackage = locUnit.getPackageName().toString();
                if (!locProcessedPackages.add(locPackage)) continue;
                Map<String, ClassTree> locDeclarations = new LinkedHashMap<>();
                Map<String, Path> locOrigins = new LinkedHashMap<>();
                Map<String, Map<String, String>> locDeclarationImports = new LinkedHashMap<>();
                for (var locPeer : locUnits) {
                    if (locPeer.getPackageName() == null || !locPackage.equals(locPeer.getPackageName().toString())) continue;
                    Map<String, ClassTree> locPeerDeclarations = new LinkedHashMap<>();
                    collectJavaDeclarations(locPeer.getTypeDecls(), "", locPeerDeclarations);
                    Map<String, String> locPeerImports = new HashMap<>();
                    for (var locImport : locPeer.getImports()) {
                        String locImported = locImport.getQualifiedIdentifier().toString();
                        if (!locImport.isStatic() && !locImported.endsWith(".*"))
                            locPeerImports.put(locImported.substring(locImported.lastIndexOf('.') + 1), locImported);
                    }
                    locDeclarations.putAll(locPeerDeclarations);
                    for (String locDeclared : locPeerDeclarations.keySet()) {
                        locOrigins.put(locDeclared, Path.of(locPeer.getSourceFile().toUri()));
                        locDeclarationImports.put(locDeclared, locPeerImports);
                    }
                }
                for (var locEntry : locDeclarations.entrySet()) {
                    String locName = locEntry.getKey();
                    Path locFile = locOrigins.get(locName);
                    ClassTree locDeclaration = locEntry.getValue();
                    boolean locEnum = locDeclaration.getKind() == Tree.Kind.ENUM;
                    boolean locInterface = locDeclaration.getKind() == Tree.Kind.INTERFACE;
                    if (!locEnum && !locInterface) continue;
                    if (!locName.contains(".") && !locDeclaration.getModifiers().getFlags().contains(Modifier.PUBLIC)) continue;
                    Set<String> locParents = new LinkedHashSet<>();
                    for (Tree locParent : locDeclaration.getImplementsClause())
                        locParents.add(javaParentName(locParent, locName, locPackage, locDeclarationImports.get(locName), locDeclarations));
                    if (!java.util.Collections.disjoint(locParents, JAVA_SDO_BASES)) continue;
                    var locAnnotations = javaAnnotations(locDeclaration);
                    /* A sealed CHOICE root has no DataObject annotation. Its variant interfaces do. */
                    boolean locChoice = locInterface && locDeclaration.getModifiers().getFlags().contains(Modifier.SEALED);
                    if (!locEnum && !locChoice && (!locInterface || locAnnotations.isEmpty()
                            && !locParents.contains("eu.algites.lib.data.dataobject.AIiDataObject"))) continue;
                    for (var locContract : aNaming.resolve("java", locPackage, locName, locEnum,
                            locEnum ? Set.of() : Set.copyOf(locParents), locPackage + "." + locName, locAnnotations))
                        recordCandidate(aIndex, aOrigins, aAliases, aSchemas, locContract, locFile);
                }
            }
        }
    }

    /** Collect member declarations only; method-local and anonymous classes are not contracts. */
    private static void collectJavaDeclarations(List<? extends Tree> aMembers, String aOwner,
            Map<String, ClassTree> aDeclarations) {
        for (Tree locMember : aMembers) {
            if (!(locMember instanceof ClassTree locDeclaration) || locDeclaration.getSimpleName().isEmpty()) continue;
            String locName = aOwner.isEmpty() ? locDeclaration.getSimpleName().toString()
                    : aOwner + "." + locDeclaration.getSimpleName();
            aDeclarations.put(locName, locDeclaration);
            collectJavaDeclarations(locDeclaration.getMembers(), locName, aDeclarations);
        }
    }

    /** Resolve imported outer types and member types relative to their lexical owner. */
    private static String javaParentName(Tree aParent, String aName, String aPackage,
            Map<String, String> aImports, Map<String, ClassTree> aDeclarations) {
        Tree locType = aParent;
        while (true) {
            if (locType instanceof ParameterizedTypeTree locGeneric) locType = locGeneric.getType();
            else if (locType instanceof AnnotatedTypeTree locAnnotated) locType = locAnnotated.getUnderlyingType();
            else break;
        }
        String locBase = locType.toString();
        int locDot = locBase.indexOf('.');
        String locFirst = locDot < 0 ? locBase : locBase.substring(0, locDot);
        String locSuffix = locDot < 0 ? "" : locBase.substring(locDot);
        String locOwner = aName;
        while (locOwner.contains(".")) {
            locOwner = locOwner.substring(0, locOwner.lastIndexOf('.'));
            String locCandidate = locOwner + "." + locFirst;
            if (aDeclarations.containsKey(locCandidate)) return aPackage + "." + locCandidate + locSuffix;
        }
        if (aDeclarations.containsKey(locFirst)) return aPackage + "." + locBase;
        if (aImports.containsKey(locFirst)) return aImports.get(locFirst) + locSuffix;
        return locDot < 0 ? aPackage + "." + locBase : locBase;
    }

    /** Read literal metadata attached to this declaration, never to its owner or members. */
    private static Map<String, Map<String, Object>> javaAnnotations(ClassTree aDeclaration) {
        Map<String, Map<String, Object>> locResult = new LinkedHashMap<>();
        for (var locAnnotation : aDeclaration.getModifiers().getAnnotations()) {
            String locQualified = locAnnotation.getAnnotationType().toString();
            String locName = locQualified.substring(locQualified.lastIndexOf('.') + 1);
            if (!Set.of("AIaDataObject", "AIaDataObjectJsonSchema", "AIaDataObjectYamlSchema",
                    "AIaDataObjectXmlSchema").contains(locName)) continue;
            Map<String, Object> locFields = new LinkedHashMap<>();
            for (var locArgument : locAnnotation.getArguments()) {
                if (!(locArgument instanceof AssignmentTree locAssignment)) continue;
                var locValue = locAssignment.getExpression();
                if (locValue instanceof LiteralTree locLiteral)
                    locFields.put(locAssignment.getVariable().toString(), locLiteral.getValue());
                else if (locValue instanceof MemberSelectTree locMember)
                    locFields.put(locAssignment.getVariable().toString(), locMember.getIdentifier().toString());
                else if (locValue.toString().matches("-[0-9]+"))
                    locFields.put(locAssignment.getVariable().toString(), locValue.toString());
            }
            locResult.put(locName, locFields);
        }
        return locResult;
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
     * @param group candidates mapped to immediate parent symbols
     * @return fully qualified selected symbol; null when no candidate exists
     */
    private static String mostDerived(TypeKey identity,
            Map<String, Set<String>> group, Map<String, Path> origins) {
        if (group == null || group.isEmpty()) return null;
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
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00078__AMBIGUOUS_EXISTING_GENERATED_CONTRACT_UNRELATED_CANDIDATES, String.valueOf(identity), "java", String.valueOf(String.join(", ", descriptions))));
        }
        return winners.get(0);
    }
}
