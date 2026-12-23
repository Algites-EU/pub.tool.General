package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.lib.naming.convention.AIiNameComponentValue;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.defs.impl.standard.model.*;
import eu.algites.tool.codegen.defs.model.*;
import eu.algites.tool.codegen.common.AIcCodegenNamingProfileResolver;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalEnum;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalType;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.BiFunction;
import java.util.Locale;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenSemanticIdentity.*;

/**
 * Java-native end-to-end canonical Defs compiler service for supported contract
 * structures. It coordinates typed schema frontends, source/identity merge,
 * reference linking, generated-schema validation and native Java/Python source
 * rendering without invoking any {@code defs.old} classes.
 *
 * <p>Each language uses its own explicitly selected Common+Defs naming profile,
 * including imported source-code naming compositions. The resulting canonical
 * graph may have target-specific synthetic type names, but the source identity,
 * structure and validation remain the same. The caller is responsible for
 * writing the returned sources to owned generated-source directories.</p>
 */
public final class AIcDefsCodegenCanonicalCompiler {
    /** Java-specific selected naming profile with resolved standard catalog fragments. */
    private final AIcCodegenNamingProfileResolver.Profile javaNaming;
    /** Python-specific selected naming profile with resolved standard catalog fragments. */
    private final AIcCodegenNamingProfileResolver.Profile pythonNaming;
    /** Mandatory canonical contract validator, supplied by the host JSON Schema runtime. */
    private final Consumer<Map<String, Object>> contractValidator;
    /** Java target class/interface/enum output naming composition IDs. */
    private final Map<String, String> javaCompositions;
    /** Python target class/module/enum output naming composition IDs. */
    private final Map<String, String> pythonCompositions;
    /** Exact versions by logical identity or explicit wildcard version. */
    private final Map<String, String> versions;
    /** Configured package for the compilation units. */
    private final String packageName;
    private Set<String> targetLanguages = Set.of("java", "python");

    /** Restrict compilation to explicitly requested technologies. */
    public AIcDefsCodegenCanonicalCompiler withTargetLanguages(Set<String> aLanguages) {
        targetLanguages = Set.copyOf(aLanguages);
        return this;
    }

    private IdentityKind identityKind = IdentityKind.SCHEMA_NAMESPACE_ID_OR_FOLDER_PATH;
    private ConflictKind conflictKind = ConflictKind.SEMANTIC_NAME_SIMPLE_NUMBER_POSTFIX;
    private DisambiguationKind disambiguationKind = DisambiguationKind.ON_CONFLICT;

    public AIcDefsCodegenCanonicalCompiler withSemanticNaming(IdentityKind aIdentity,
            ConflictKind aConflict, DisambiguationKind aDisambiguation) {
        identityKind = Objects.requireNonNull(aIdentity);
        conflictKind = Objects.requireNonNull(aConflict);
        disambiguationKind = Objects.requireNonNull(aDisambiguation);
        return this;
    }


    /**
     * Configures one independent compiler with explicit per-language naming.
     *
     * @param javaNaming resolved Java Common+Defs/source-code naming profile
     * @param pythonNaming resolved Python Common+Defs/source-code naming profile
     * @param contractValidator schema validator applied before normalization
     * @param javaCompositions explicit Java interface/enum/file name composition IDs
     * @param pythonCompositions explicit Python interface/enum/file name composition IDs
     * @param versions explicit version tokens keyed by type identity, or {@code *}
     * @param packageName Java package shared with the target Python module hierarchy
     */
    public AIcDefsCodegenCanonicalCompiler(
            AIcCodegenNamingProfileResolver.Profile javaNaming,
            AIcCodegenNamingProfileResolver.Profile pythonNaming,
            Consumer<Map<String, Object>> contractValidator,
            Map<String, String> javaCompositions, Map<String, String> pythonCompositions,
            Map<String, String> versions, String packageName) {
        this.javaNaming = Objects.requireNonNull(javaNaming, "javaNaming");
        this.pythonNaming = Objects.requireNonNull(pythonNaming, "pythonNaming");
        this.contractValidator = Objects.requireNonNull(contractValidator, "contractValidator");
        this.javaCompositions = Map.copyOf(Objects.requireNonNull(javaCompositions, "javaCompositions"));
        this.pythonCompositions = Map.copyOf(Objects.requireNonNull(pythonCompositions, "pythonCompositions"));
        this.versions = Map.copyOf(Objects.requireNonNull(versions, "versions"));
        this.packageName = Objects.requireNonNull(packageName, "packageName");
        for (var language : List.of(javaCompositions, pythonCompositions)) {
            for (var key : List.of("interface", "interface_file", "enum", "enum_file")) {
                if (!language.containsKey(key) || language.get(key).isBlank()) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00502__MISSING_REQUIRED_OUTPUT_COMPOSITION, String.valueOf(key)));
                }
            }
        }
    }

    /**
     * Emitted units plus typed contexts for shared-interface coalescing.
     * @param outputs one shared output unit per canonical declaration and target language
     * @param shared source-neutral output name to its canonical model projection
     */
    public record Compilation(List<AIcDefsCodegenCanonicalSourceEmitter.Output> outputs,
            Map<String, AIcDefsCodegenCanonicalSourceEmitter.CommonProjection> shared) { }

    /**
     * Compiles every source twice, using target-specific naming conventions.
     * Both results are fully rendered before the method returns; on a validation
     * or code generation error, the caller receives no partial source list.
     *
     * @param documents typed schema documents in reproducible input order
     * @return unmodifiable list of fully rendered Java and Python compilation units
     * @throws IllegalArgumentException for unresolved schema references, missing
     *         names/versions or incompatible logical identities
     * @throws UnsupportedOperationException for source structures with no lossless emitter
     */
    public List<AIcDefsCodegenCanonicalSourceEmitter.Output> compile(
            List<AIcdDefsCodegenSourceDocument> documents) {
        return compile(documents, Map.of(), Set.of());
    }

    /**
     * Compile with externally resolved, already published parent interfaces.
     * External parent types are not included in emitted Java/Python sources.
     *
     * @param documents input source schemas belonging to this generation run
     * @param externalParents public parent TYPE identity to compiled output names;
     *        Java names must be qualified, Python modules absolute import paths
     * @param importedXsdTypes expanded XSD QNames verified by the schema resolver
     * @return complete Java and Python source units excluding external dependencies
     * @throws IllegalArgumentException for unresolved/missing parent contracts
     * @throws NullPointerException if a required argument is null
     */
    public List<AIcDefsCodegenCanonicalSourceEmitter.Output> compile(
            List<AIcdDefsCodegenSourceDocument> documents,
            Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> externalParents,
            Set<String> importedXsdTypes) {
        return compileWithCommon(documents, externalParents, importedXsdTypes).outputs();
    }

    /**
     * Compile while retaining canonical graphs for merging common contracts
     * generated from different representation-specific manifests.
     * @param documents source schemas
     * @param externalParents verified existing read-only type contracts
     * @param importedXsdTypes imported QName types
     * @return complete source batch and common projection context
     */
    public Compilation compileWithCommon(
            List<AIcdDefsCodegenSourceDocument> documents,
            Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> externalParents,
            Set<String> importedXsdTypes) {
        return compileWithCommon(documents, externalParents, importedXsdTypes, Map.of());
    }

    /** Compile selected definitions with verified lookup-only scalar schema dependencies. */
    public Compilation compileWithCommon(
            List<AIcdDefsCodegenSourceDocument> documents,
            Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> externalParents,
            Set<String> importedXsdTypes, Map<String, Map<String, Object>> aExternalScalarSchemas) {
        return renderPrepared(List.of(prepare(documents, externalParents, importedXsdTypes,
                aExternalScalarSchemas))).get(0);
    }

    private record Target(String language, AIcCodegenNamingProfileResolver.Profile naming,
            List<AIcDefsCanonicalType> roots, List<AIcDefsCanonicalType> declarations,
            Map<String, Description> descriptions, Map<String,Assignment> earlyAssignments,
            AIcDefsCodegenCanonicalDependencyRegistry dependencies,
            Map<String,AIcDefsCodegenCanonicalIdentityIndex.TypeKey> identityKeys,
            BiFunction<AIcDefsCanonicalType,String,AIcDefsCodegenCanonicalSourceEmitter.Names> resolveName,
            BiFunction<AIcDefsCanonicalType,String,AIcDefsCodegenCanonicalSourceEmitter.Names> resolveBusinessParent) {}
    public record Prepared(String packageName, ConflictKind conflictKind, DisambiguationKind mode,
            String dialect, Map<String,AIcDefsCodegenCanonicalSourceEmitter.Names> external,
            Map<String,String> schemaUrls, List<Target> targets) {
        /** Lookup-only canonical dependencies for a selected target naming profile. */
        public AIcDefsCodegenCanonicalDependencyRegistry dependencies(String language) {
            return targets.stream().filter(target -> target.language().equals(language))
                    .findFirst().orElseThrow().dependencies();
        }
    }

    public Prepared prepare(List<AIcdDefsCodegenSourceDocument> documents,
            Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> externalParents,
            Set<String> importedXsdTypes, Map<String, Map<String, Object>> aExternalScalarSchemas) {
        return prepare(documents, externalParents, importedXsdTypes, aExternalScalarSchemas, Map.of());
    }

    public Prepared prepare(List<AIcdDefsCodegenSourceDocument> documents,
            Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> externalParents,
            Set<String> importedXsdTypes, Map<String, Map<String, Object>> aExternalScalarSchemas,
            Map<String, String> aImportedXsdDocuments) {
        return prepare(documents, externalParents, importedXsdTypes, aExternalScalarSchemas,
                aImportedXsdDocuments, List.of());
    }

    public Prepared prepare(List<AIcdDefsCodegenSourceDocument> documents,
            Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> externalParents,
            Set<String> importedXsdTypes, Map<String, Map<String, Object>> aExternalScalarSchemas,
            Map<String, String> aImportedXsdDocuments, List<AIcdDefsCodegenSourceDocument> dependencyDocuments) {
        return prepare(documents, externalParents, importedXsdTypes, aExternalScalarSchemas,
                aImportedXsdDocuments, dependencyDocuments, Map.of());
    }

    public Prepared prepare(List<AIcdDefsCodegenSourceDocument> aDocuments,
            Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> aExternalParents,
            Set<String> aImportedXsdTypes, Map<String, Map<String, Object>> aExternalScalarSchemas,
            Map<String, String> aImportedXsdDocuments, List<AIcdDefsCodegenSourceDocument> aDependencyDocuments,
            Map<String, String> aXmlLocations) {
        Objects.requireNonNull(aDocuments, "documents");
        Objects.requireNonNull(aExternalParents, "externalParents");
        Objects.requireNonNull(aImportedXsdTypes, "importedXsdTypes");
        /* Explicit XML publication locations and JSON/YAML document URLs
         * are independent of the logical canonical schema identity. */
        Map<String, String> publishedSchemaUrls = new LinkedHashMap<>(aXmlLocations);
        for (var source : aDocuments) {
            if (source.kind() == eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1.XMLDEFS
                    || !(source.content() instanceof Map<?, ?> parsed)) continue;
            Object declared = parsed.get("$id");
            if (!(declared instanceof String url) || !url.startsWith("https://") || url.contains("#"))
                continue;
            String previous = publishedSchemaUrls.putIfAbsent(source.resource(), url);
            if (previous != null && !previous.equals(url))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00503__CONFLICTING_PUBLISHED_URL_FOR, String.valueOf(source.resource())));
        }
        Map<String, String> sourceVersions = new LinkedHashMap<>();
        for (var source : aDocuments) {
            if (!source.sourceVersion().isBlank()) {
                String previous = sourceVersions.putIfAbsent(source.resource(), source.sourceVersion());
                if (previous != null && !previous.equals(source.sourceVersion())) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00504__DIFFERENT_FILENAME_VERSIONS_FOR, String.valueOf(source.resource())));
                }
            }
        }
        List<Target> targets = new ArrayList<>();
        for (String target : List.of("java", "python")) {
            if (!targetLanguages.contains(target)) continue;
            var naming = target.equals("java") ? javaNaming : pythonNaming;
            var composition = target.equals("java") ? javaCompositions : pythonCompositions;
            var externalKeys = new LinkedHashMap<String, AIcDefsCodegenCanonicalIdentityIndex.TypeKey>();
            aExternalParents.forEach((alias, names) -> { if (names.identity() != null) externalKeys.put(alias, names.identity()); });
            var model = new AIcDefsCodegenCanonicalPipeline(naming, contractValidator,
                    aImportedXsdTypes, aImportedXsdDocuments, aExternalScalarSchemas, aDependencyDocuments).process(aDocuments, aExternalParents.keySet(),identityKind,conflictKind,disambiguationKind, externalKeys);
            var declarations = AIcDefsCodegenCanonicalSourceEmitter.declarations(model.types());
            Map<String, String> typeVersions = new LinkedHashMap<>();
            if (!composition.containsKey("common_interface") || !composition.containsKey("common_interface_file"))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00505__MISSING_REQUIRED_COMMON_OUTPUT_NAMING_CONVENTIONS_FOR, String.valueOf(target)));
            for (AIcDefsCanonicalType type : declarations) {
                var identity = model.identityKeys().get(type.identity());
                if (identity != null && identity.schemaIdentity().schemaVersion() != null
                        && type.sourceBindings().values().stream().flatMap(List::stream).anyMatch(b -> b.schemaId() != null)) {
                    typeVersions.put(type.identity(),identity.schemaIdentity().schemaVersion());
                    continue;
                }
                java.util.Set<String> sourcePaths = new java.util.LinkedHashSet<>();
                for (var bindings : type.sourceBindings().values()) {
                    for (var binding : bindings) sourcePaths.add(binding.sourceResource());
                }
                java.util.Set<String> selectedVersions = new java.util.LinkedHashSet<>();
                for (String path : sourcePaths) {
                    if (sourceVersions.containsKey(path)) selectedVersions.add(sourceVersions.get(path));
                }
                if (selectedVersions.size() > 1) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00506__DIFFERENT_INPUT_FILENAME_VERSIONS_FOR_FROM, String.valueOf(selectedVersions), String.valueOf(type.identity()), String.valueOf(sourcePaths)));
                }
                String sourceVersion = selectedVersions.isEmpty() ? "" : selectedVersions.iterator().next();
                if (!sourceVersion.isBlank() && !type.schemaVersion().isBlank()
                        && !sourceVersion.equals(type.schemaVersion())) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00507__DECLARED_SCHEMA_VERSION_DISAGREES_WITH_INPUT_FILENAME_VERSION_FOR, String.valueOf(type.schemaVersion()), String.valueOf(sourceVersion), String.valueOf(type.identity()), String.valueOf(sourcePaths)));
                }
                String version = !sourceVersion.isBlank() ? sourceVersion
                        : !type.schemaVersion().isBlank() ? type.schemaVersion()
                        : versions.getOrDefault(type.identity(), versions.get("*"));
                if (version == null || version.isBlank()) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00508__MISSING_SCHEMA_VERSION_FOR, String.valueOf(type.identity())));
                }
                typeVersions.put(type.identity(), version);
            }
            var descriptions = model.semanticDescriptions();
            Map<String,Integer> ordinals = new LinkedHashMap<>();
            for (var declaration : declarations) ordinals.put(declaration.identity(), ordinals.size());
            targets.add(new Target(target, naming, model.types(), declarations, descriptions,model.nameAssignments(),model.dependencies(),model.identityKeys(),
                    (type, suffix) -> {
                String semanticName = type.name() + suffix;
                String version = typeVersions.get(type.identity());
                String kind = type.structure() instanceof AIcDefsCanonicalEnum ? "enum" : "common_interface";
                String typeName = naming.outputName(composition.get(kind), "type_name", composition.get(kind), semanticName,
                        AIiNameComponentValue.singleValues(Map.of("version", version)));
                String moduleName = naming.outputName(composition.get(kind), "file_name_stem", composition.get(kind + "_file"), semanticName,
                        AIiNameComponentValue.singleValues(Map.of("version", version)));
                int ordinal = ordinals.get(type.identity());
                return new AIcDefsCodegenCanonicalSourceEmitter.Names(
                    target.equals("java") ? typeName : "AIxUnused" + ordinal,
                    target.equals("python") ? typeName : "AIxUnused" + ordinal,
                    target.equals("python") ? moduleName : "aix_unused_" + ordinal);
            }, (type, suffix) -> {
                if (!type.inheritNongeneratedBusinessParentInterface()) return null;
                if (!composition.containsKey("business_parent") || !composition.containsKey("business_parent_file"))
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00094__MISSING_NONGENERATED_BUSINESS_PARENT_INTF_NAMING_CONVENTION, String.valueOf(target)));
                String locSemantic = type.name() + suffix;
                var locVariables = AIiNameComponentValue.singleValues(Map.of("version", typeVersions.get(type.identity())));
                String locName = naming.outputName(composition.get("business_parent"), "type_name", composition.get("business_parent"), locSemantic, locVariables);
                String locModule = naming.outputName(composition.get("business_parent"), "file_name_stem", composition.get("business_parent_file"), locSemantic, locVariables);
                return new AIcDefsCodegenCanonicalSourceEmitter.Names(locName, locName, locModule);
            }));
        }
        return new Prepared(packageName, conflictKind, disambiguationKind,
                String.join("+", aDocuments.stream().map(d -> d.kind().name()).distinct().sorted().toList()),
                externalUsed(aExternalParents, targets), Map.copyOf(publishedSchemaUrls), List.copyOf(targets));
    }

    private static Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> externalUsed(
            Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> external, List<Target> targets) {
        var used = new java.util.LinkedHashSet<String>();
        for (var target : targets) for (var root : target.roots()) AIcDefsCodegenCanonicalModelLinker.collectReferences(root, used);
        var result = new LinkedHashMap<>(external);
        result.entrySet().removeIf(entry -> PENDING_CONTRACT.equals(entry.getValue()) && !used.contains(entry.getKey()));
        return Map.copyOf(result);
    }

    private static List<String> key(Target aTarget, AIcDefsCodegenCanonicalSourceEmitter.Names aNames) {
        return aTarget.language().equals("java")
            ? List.of(aNames.javaType().toLowerCase(Locale.ROOT), aNames.javaType().toLowerCase(Locale.ROOT))
            : List.of(aNames.pythonType().toLowerCase(Locale.ROOT), aNames.pythonModule().toLowerCase(Locale.ROOT));
    }

    /** Temporary link token, replaced by the allocated public symbol before emission. */
    public static final AIcDefsCodegenCanonicalSourceEmitter.Names PENDING_CONTRACT =
            new AIcDefsCodegenCanonicalSourceEmitter.Names("AIxPendingContract", "AIxPendingContract", "aix_pending_contract");

    private static Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> allocatedNames(
            int index, Target target, Map<CandidateKey,Assignment> assignments) {
        var names = new LinkedHashMap<String, AIcDefsCodegenCanonicalSourceEmitter.Names>();
        for (var type : target.declarations()) {
            var assignment = assignments.get(new CandidateKey(index,type.identity()));
            var symbol = target.resolveName().apply(type,assignment.postfix());
            var early = target.earlyAssignments().getOrDefault(type.identity(),Assignment.UNCHANGED);
            names.put(type.identity(),new AIcDefsCodegenCanonicalSourceEmitter.Names(
                    symbol.javaType(),symbol.pythonType(),symbol.pythonModule(),
                    early.subpackage().isEmpty()?assignment.subpackage():early.subpackage(),
                    early.representative().isEmpty()?assignment.representative():early.representative(),
                    type.sourceBindings().values().stream().flatMap(List::stream).anyMatch(b -> b.schemaId() != null)
                            ? target.identityKeys().get(type.identity()) : null));
        }
        for (var entry : new ArrayList<>(names.entrySet())) {
            var symbol=entry.getValue();
            if (!symbol.representative().isEmpty()) {
                var primary=names.get(symbol.representative());
                names.put(entry.getKey(),new AIcDefsCodegenCanonicalSourceEmitter.Names(
                        primary.javaType(),primary.pythonType(),primary.pythonModule(),
                        primary.subpackage(),symbol.representative(),symbol.identity()));
            }
        }
        return names;
    }

    /** Combine the two language projections without losing the producer's identity. */
    static AIcDefsCodegenCanonicalSourceEmitter.Names mergeSelectedContract(String aAlias,
            AIcDefsCodegenCanonicalSourceEmitter.Names aPrevious, AIcDefsCodegenCanonicalSourceEmitter.Names aCurrent) {
        return new AIcDefsCodegenCanonicalSourceEmitter.Names(
                mergeProjectionValue(aAlias, aPrevious.javaType(), aCurrent.javaType()),
                mergeProjectionValue(aAlias, aPrevious.pythonType(), aCurrent.pythonType()),
                mergeProjectionValue(aAlias, aPrevious.pythonModule(), aCurrent.pythonModule()),
                "", "", mergeProjectionValue(aAlias, aPrevious.identity(), aCurrent.identity()));
    }

    private static <T> T mergeProjectionValue(String aAlias, T aPrevious, T aCurrent) {
        if (aPrevious != null && aCurrent != null && !aPrevious.equals(aCurrent))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                    AIsDefsCodegenDiagnosticIds.Error.E00103__AMBIGUOUS_SELECTED_SCHEMA_CONTRACT, aAlias));
        return aPrevious == null ? aCurrent : aPrevious;
    }

    /** Plan across the entire invocation before rendering any source unit. */
    public static List<Compilation> renderPrepared(List<Prepared> aBatches) {
        return renderPrepared(aBatches, (alias, type) -> false);
    }

    public static List<Compilation> renderPrepared(List<Prepared> aBatches,
            java.util.function.BiPredicate<String, AIcDefsCanonicalType> registryMatch) {
        Map<String,List<Candidate>> domains = new LinkedHashMap<>();
        Map<String,Prepared> settings = new LinkedHashMap<>();
        for (int i=0; i<aBatches.size(); i++) {
            var batch = aBatches.get(i);
            for (var target : batch.targets()) {
                String domain = batch.packageName() + ":" + target.language();
                var previous = settings.putIfAbsent(domain, batch);
                if (previous != null && (previous.conflictKind()!=batch.conflictKind()
                        || previous.mode()!=batch.mode())) throw new IllegalArgumentException(
                                AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00093__CONFLICTING_SEMANTIC_NAMING_STRATEGIES_FOR, String.valueOf(domain)));
                var candidates = domains.computeIfAbsent(domain, ignored -> new ArrayList<>());
                for (var type : target.declarations()) {
                    var description = target.descriptions().get(type.identity());
                    boolean emits = !(type.structure() instanceof AIcDefsCanonicalCollectionNode)
                            && (!(type.structure() instanceof AIcDefsCanonicalResolutionTerminalTypeNode) || description.choiceMember());
                    candidates.add(new Candidate(i,batch.dialect(),type.identity(),type.name(),
                            java.util.stream.Stream.concat(key(target,target.resolveName().apply(type,"")).stream(),
                                    java.util.stream.Stream.of(target.earlyAssignments().getOrDefault(type.identity(),Assignment.UNCHANGED).subpackage())).toList(), description, emits,
                            suffix -> java.util.stream.Stream.concat(key(target,target.resolveName().apply(type,suffix)).stream(),java.util.stream.Stream.of(target.earlyAssignments().getOrDefault(type.identity(),Assignment.UNCHANGED).subpackage())).toList()));
                }
            }
        }
        Map<String,Map<CandidateKey,Assignment>> plan = new LinkedHashMap<>();
        domains.forEach((domain, candidates) -> plan.put(domain, AIcDefsCodegenSemanticIdentity.allocate(
                candidates,settings.get(domain).conflictKind(),DisambiguationKind.ON_CONFLICT)));
        // Resolve forward and cyclic references only after allocating names in every package.
        var requested = new java.util.LinkedHashSet<String>();
        for (var batch : aBatches) batch.external().forEach((alias, name) -> {
            if (PENDING_CONTRACT.equals(name)) requested.add(alias);
        });
        var symbols = new LinkedHashMap<String, AIcDefsCodegenCanonicalSourceEmitter.Names>();
        for (int i=0; i<aBatches.size(); i++) {
            var batch = aBatches.get(i);
            for (var target : batch.targets()) {
                var names = allocatedNames(i, target, plan.get(batch.packageName()+":"+target.language()));
                for (var type : target.declarations()) {
                    if (type.structure() instanceof AIcDefsCanonicalResolutionTerminalTypeNode || type.structure() instanceof AIcDefsCanonicalCollectionNode) continue;
                    for (String alias : requested) {
                        if (!registryMatch.test(alias,type)) continue;
                        var name = names.get(type.identity());
                        String pack = batch.packageName() + (name.subpackage().isEmpty() ? "" : "." + name.subpackage());
                        var projection = target.language().equals("java")
                            ? new AIcDefsCodegenCanonicalSourceEmitter.Names(pack+"."+name.javaType(),
                                    null, null, "", "", name.identity())
                            : new AIcDefsCodegenCanonicalSourceEmitter.Names(null, name.pythonType(),
                                    pack+"."+name.pythonModule(), "", "", name.identity());
                        symbols.merge(alias, projection, (previous, current) ->
                                mergeSelectedContract(alias, previous, current));
                    }
                }
            }
        }
        var resolvedContracts = new LinkedHashMap<String,AIcDefsCodegenCanonicalSourceEmitter.Names>();
        for (String alias : requested) {
            var values = symbols.get(alias);
            if (values == null) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00081__SELECTED_SCHEMA_DECLARATION_HAS_NO_EMITTED_NOMINAL_CONTRACT, String.valueOf(alias)));
            resolvedContracts.put(alias,new AIcDefsCodegenCanonicalSourceEmitter.Names(
                    Objects.requireNonNullElse(values.javaType(), "AIxUnusedExternal"),
                    Objects.requireNonNullElse(values.pythonType(), "AIxUnusedExternal"),
                    Objects.requireNonNullElse(values.pythonModule(), "aix_unused_external"),
                    "", "", values.identity()));
        }
        List<Compilation> result = new ArrayList<>();
        for (int i=0; i<aBatches.size(); i++) {
            var batch = aBatches.get(i);
            List<AIcDefsCodegenCanonicalSourceEmitter.Output> output = new ArrayList<>();
            Map<String, AIcDefsCodegenCanonicalSourceEmitter.CommonProjection> shared = new LinkedHashMap<>();
            for (var target : batch.targets()) {
                var assignments = plan.get(batch.packageName()+":"+target.language());
                var names = allocatedNames(i,target,assignments);
                Map<String,AIcDefsCanonicalType> registry = new LinkedHashMap<>();
                for (var type : target.declarations()) registry.put(type.identity(),type);
                var external = new LinkedHashMap<>(batch.external());
                external.replaceAll((alias,name) -> PENDING_CONTRACT.equals(name) ? resolvedContracts.get(alias) : name);
                var locBusinessParents = new LinkedHashMap<String, AIcDefsCodegenCanonicalSourceEmitter.Names>();
                for (var locType : target.declarations()) {
                    var locAssignment = assignments.get(new CandidateKey(i,locType.identity()));
                    var locParent = target.resolveBusinessParent().apply(locType, locAssignment.postfix());
                    if (locParent != null) locBusinessParents.put(locType.identity(), locParent);
                }
                var renderKeys = new LinkedHashMap<>(target.identityKeys());
                external.forEach((alias, contract) -> {
                    if (contract.identity() != null) renderKeys.putIfAbsent(alias, contract.identity());
                });
                var renderer=AIcDefsCodegenCanonicalSourceEmitter.commonOnly(
                        target.naming(),names,batch.packageName(),external,batch.schemaUrls())
                        .withQualifiedReferences(batch.conflictKind().name().endsWith("SUBPACKAGE"))
                        .withBusinessParents(locBusinessParents, target.language())
                        .withResolver(new AIcDefsCodegenCanonicalModelResolver(target.declarations(), target.dependencies(), renderKeys));
                for(var rendered:renderer.render(target.roots())){
                    if(!rendered.language().equals(target.language()))continue;
                    var owner=rendered.declaration();
                    if(owner==null || owner.structure() instanceof AIcDefsCanonicalCollectionNode)continue;
                    output.add(rendered);
                    if(owner.structure() instanceof AIcDefsCanonicalEnum)continue;
                    var previous=shared.putIfAbsent(rendered.relativePath(),
                            new AIcDefsCodegenCanonicalSourceEmitter.CommonProjection(
                                    owner,Map.copyOf(registry),renderer,target.language(),rendered));
                    if(previous!=null)throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00509__DUPLICATE_UNIFIED_DECLARATION, String.valueOf(rendered.relativePath())));
                }
            }
            result.add(new Compilation(List.copyOf(output),Map.copyOf(shared)));
        }
        return List.copyOf(result);
    }
}
