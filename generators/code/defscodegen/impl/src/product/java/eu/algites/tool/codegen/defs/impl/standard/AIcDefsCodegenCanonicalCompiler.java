package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.lib.diagnostic.AInDiagnosticSeverity;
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
    /** Mandatory canonical contract validator, supplied by the host JSON Schema runtime. */
    private final Consumer<Map<String, Object>> contractValidator;
    /** Java target class/interface/enum output naming composition IDs. */
    private final Map<String, String> javaCompositions;
    /** Configured package for the compilation units. */
    private final String packageName;

    private boolean ignoreUnsupportedSchemaKeywords;

    public AIcDefsCodegenCanonicalCompiler withIgnoreUnsupportedSchemaKeywords(boolean aIgnoreUnsupported) {
        ignoreUnsupportedSchemaKeywords = aIgnoreUnsupported;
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
     * @param aJavaNaming resolved Java Common+Defs/source-code naming profile
     * @param aContractValidator schema validator applied before normalization
     * @param aJavaCompositions explicit Java interface/enum/file name composition IDs
     * @param aPackageName Java output package
     */
    public AIcDefsCodegenCanonicalCompiler(
            AIcCodegenNamingProfileResolver.Profile aJavaNaming,
            Consumer<Map<String, Object>> aContractValidator,
            Map<String, String> aJavaCompositions,
            String aPackageName) {
        javaNaming = Objects.requireNonNull(aJavaNaming, "javaNaming");
        contractValidator = Objects.requireNonNull(aContractValidator, "contractValidator");
        javaCompositions = Map.copyOf(Objects.requireNonNull(aJavaCompositions, "javaCompositions"));
        packageName = Objects.requireNonNull(aPackageName, "packageName");
        for (var locKey : List.of("interface", "interface_file", "enum", "enum_file")) {
            if (!javaCompositions.containsKey(locKey) || javaCompositions.get(locKey).isBlank()) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00502__MISSING_REQUIRED_OUTPUT_COMPOSITION, String.valueOf(locKey)));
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
     * Compiles every source using the selected Java naming conventions.
     * All results are fully rendered before the method returns; on a validation
     * or code generation error, the caller receives no partial source list.
     *
     * @param documents typed schema documents in reproducible input order
     * @return unmodifiable list of fully rendered Java compilation units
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
     *        Java names must be qualified
     * @param importedXsdTypes expanded XSD QNames verified by the schema resolver
     * @return complete Java source units excluding external dependencies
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
        /* Publication locations are independent of schema identifiers. */
        Map<String, String> publishedSchemaUrls = new LinkedHashMap<>(aXmlLocations);
        for (var source : aDocuments) {
            String locLocation = AIcDefsCodegenSchemaIdentity.declaredSchemaSourceLocation(source.kind(), source.content());
            if (locLocation != null) publishedSchemaUrls.put(source.resource(), locLocation);
        }
        List<Target> targets = new ArrayList<>();
        {
            String target = "java";
            var naming = javaNaming;
            var composition = javaCompositions;
            var externalKeys = new LinkedHashMap<String, AIcDefsCodegenCanonicalIdentityIndex.TypeKey>();
            aExternalParents.forEach((alias, names) -> { if (names.identity() != null) externalKeys.put(alias, names.identity()); });
            var model = new AIcDefsCodegenCanonicalPipeline(naming, contractValidator,
                    aImportedXsdTypes, aImportedXsdDocuments, aExternalScalarSchemas, aDependencyDocuments, ignoreUnsupportedSchemaKeywords).process(aDocuments, aExternalParents.keySet(),identityKind,conflictKind,disambiguationKind, externalKeys);
            var declarations = AIcDefsCodegenCanonicalSourceEmitter.declarations(model.types());
            Map<String, String> typeVersions = new LinkedHashMap<>();
            if (!composition.containsKey("common_interface") || !composition.containsKey("common_interface_file"))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00505__MISSING_REQUIRED_COMMON_OUTPUT_NAMING_CONVENTIONS_FOR, String.valueOf(target)));
            for (AIcDefsCanonicalType type : declarations) {
                var identity = model.identityKeys().get(type.identity());
                if (identity == null) {
                    throw new IllegalArgumentException("Missing canonical identity for " + type.identity());
                }
                typeVersions.put(type.identity(), identity.schemaIdentity().schemaVersion());
            }
            var descriptions = model.semanticDescriptions();
            targets.add(new Target(target, naming, model.types(), declarations, descriptions,model.nameAssignments(),model.dependencies(),model.identityKeys(),
                    (type, suffix) -> {
                String semanticName = type.name() + suffix;
                String version = typeVersions.get(type.identity());
                boolean locNested = !model.identityKeys().get(type.identity()).typePathComponents().isEmpty();
                String kind = type.structure() instanceof AIcDefsCanonicalEnum ? "enum" : "common_interface";
                String locRole = locNested ? (kind.equals("enum") ? "nested_enum"
                        : "nested_interface") : kind;
                String locConvention = composition.get(locRole);
                if (locConvention == null)
                    throw new IllegalArgumentException("Missing output naming convention: " + locRole);
                String typeName = naming.outputName(locConvention, "type_name", locConvention, semanticName,
                        AIiNameComponentValue.singleValues(version == null ? Map.of() : Map.of("version", version)));
                return new AIcDefsCodegenCanonicalSourceEmitter.Names(typeName);
            }, (type, suffix) -> {
                if (!type.inheritNongeneratedBusinessParentInterface()) return null;
                if (!composition.containsKey("business_parent") || !composition.containsKey("business_parent_file"))
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00094__MISSING_NONGENERATED_BUSINESS_PARENT_INTF_NAMING_CONVENTION, String.valueOf(target)));
                String locSemantic = type.name() + suffix;
                var locVariables = AIiNameComponentValue.singleValues(typeVersions.get(type.identity()) == null ? Map.of() : Map.of("version", typeVersions.get(type.identity())));
                String locName = naming.outputName(composition.get("business_parent"), "type_name", composition.get("business_parent"), locSemantic, locVariables);
                return new AIcDefsCodegenCanonicalSourceEmitter.Names(locName);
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

    private static List<String> key(Target aTarget, AIcDefsCanonicalType aType,
            AIcDefsCodegenCanonicalSourceEmitter.Names aNames) {
        var locIdentity = aTarget.identityKeys().get(aType.identity());
        var locPath = locIdentity.typePathComponents();
        var locSchema = locIdentity.schemaIdentity();
        String locScope = locPath.isEmpty() ? "" : locSchema.schemaPathComponents() + ":"
                + locSchema.schemaName() + ":" + locSchema.schemaVersion() + ":" + locPath;
        return List.of(locScope, aNames.javaType().toLowerCase(Locale.ROOT), aNames.javaType().toLowerCase(Locale.ROOT));
    }

    /** Temporary link token, replaced by the allocated public symbol before emission. */
    public static final AIcDefsCodegenCanonicalSourceEmitter.Names PENDING_CONTRACT =
            new AIcDefsCodegenCanonicalSourceEmitter.Names("AIxPendingContract");

    private static Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> allocatedNames(
            int index, Target target, Map<CandidateKey,Assignment> assignments) {
        var names = new LinkedHashMap<String, AIcDefsCodegenCanonicalSourceEmitter.Names>();
        for (var type : target.declarations()) {
            var assignment = assignments.get(new CandidateKey(index,type.identity()));
            var symbol = target.resolveName().apply(type,assignment.postfix());
            var early = target.earlyAssignments().getOrDefault(type.identity(),Assignment.UNCHANGED);
            names.put(type.identity(),new AIcDefsCodegenCanonicalSourceEmitter.Names(
                    symbol.javaType(),
                    early.subpackage().isEmpty()?assignment.subpackage():early.subpackage(),
                    early.representative().isEmpty()?assignment.representative():early.representative(),
                    target.identityKeys().get(type.identity())));
        }
        var locOwners = new LinkedHashMap<AIcDefsCodegenCanonicalIdentityIndex.TypeKey, String>();
        target.identityKeys().forEach((aId, aKey) -> {
            if (names.containsKey(aId)) locOwners.putIfAbsent(aKey, aId);
        });
        var locOrdered = new ArrayList<>(names.keySet());
        locOrdered.sort(java.util.Comparator.comparingInt(aId -> target.identityKeys().get(aId).typePathComponents().size()));
        for (var locId : locOrdered) {
            var locKey = target.identityKeys().get(locId);
            var locPath = locKey.typePathComponents();
            if (locPath.isEmpty()) continue;
            var locOwnerKey = new AIcDefsCodegenCanonicalIdentityIndex.TypeKey(locKey.schemaIdentity(),
                    locPath.subList(0, locPath.size() - 1), locPath.get(locPath.size() - 1));
            String locOwnerId = locOwners.get(locOwnerKey);
            if (locOwnerId == null) throw new IllegalArgumentException("Missing containing type: " + locOwnerKey);
            var locOwner = names.get(locOwnerId);
            var locName = names.get(locId);
            if (!locName.subpackage().isEmpty() && !locName.subpackage().equals(locOwner.subpackage()))
                throw new IllegalArgumentException("A nested type cannot move to another package: " + locKey);
            names.put(locId, new AIcDefsCodegenCanonicalSourceEmitter.Names(
                    locOwner.javaType() + "." + locName.javaType(),
                    locOwner.subpackage(), locName.representative(), locKey));
        }
        for (var entry : new ArrayList<>(names.entrySet())) {
            var symbol=entry.getValue();
            if (!symbol.representative().isEmpty()) {
                var primary=names.get(symbol.representative());
                names.put(entry.getKey(),new AIcDefsCodegenCanonicalSourceEmitter.Names(
                        primary.javaType(),
                        primary.subpackage(),symbol.representative(),symbol.identity()));
            }
        }
        return names;
    }

    /** Merge duplicate Java contract symbols without losing the producer's identity. */
    static AIcDefsCodegenCanonicalSourceEmitter.Names mergeSelectedContract(String aAlias,
            AIcDefsCodegenCanonicalSourceEmitter.Names aPrevious, AIcDefsCodegenCanonicalSourceEmitter.Names aCurrent) {
        var locIdentity = mergeProjectionValue(aAlias, aPrevious.identity(), aCurrent.identity());
        if (aPrevious.identity() != null && aCurrent.identity() != null)
            locIdentity = AIcDefsCodegenCanonicalIdentityIndex.normalizeTypeKeys(List.of(aPrevious.identity(), aCurrent.identity())).get(0);
        return new AIcDefsCodegenCanonicalSourceEmitter.Names(
                mergeProjectionValue(aAlias, aPrevious.javaType(), aCurrent.javaType()),
                "", "", locIdentity);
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
                    if (AInDiagnosticSeverity.TRACE.isLogEnabled()) {
                        AIsCatalogDiagnostics.trace(AIsDefsCodegenDiagnosticIds.Trace.T00001__CANONICAL_TYPE_IDENTITY,
                                domain + ":" + batch.dialect(), type.identity(),
                                String.valueOf(target.identityKeys().get(type.identity())),
                                String.valueOf(description), String.valueOf(type.sourceBindings()));
                    }
                    candidates.add(new Candidate(i,batch.dialect(),type.identity(),type.name(),
                            java.util.stream.Stream.concat(key(target,type,target.resolveName().apply(type,"")).stream(),
                                    java.util.stream.Stream.of(target.earlyAssignments().getOrDefault(type.identity(),Assignment.UNCHANGED).subpackage())).toList(), description, emits,
                            suffix -> java.util.stream.Stream.concat(key(target,type,target.resolveName().apply(type,suffix)).stream(),java.util.stream.Stream.of(target.earlyAssignments().getOrDefault(type.identity(),Assignment.UNCHANGED).subpackage())).toList()));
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
                        var projection = new AIcDefsCodegenCanonicalSourceEmitter.Names(pack+"."+name.javaType(),
                                "", "", name.identity());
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
            resolvedContracts.put(alias, values);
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
                        .withBusinessParents(locBusinessParents)
                        .withResolver(new AIcDefsCodegenCanonicalModelResolver(target.declarations(), target.dependencies(), renderKeys));
                for(var rendered:renderer.render(target.roots())){
                    var owner=rendered.declaration();
                    if(owner==null || owner.structure() instanceof AIcDefsCanonicalCollectionNode)continue;
                    output.add(rendered);
                    if(owner.structure() instanceof AIcDefsCanonicalEnum)continue;
                    var previous=shared.putIfAbsent(rendered.relativePath(),
                            new AIcDefsCodegenCanonicalSourceEmitter.CommonProjection(
                                    owner,Map.copyOf(registry),renderer,rendered));
                    if(previous!=null)throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00509__DUPLICATE_UNIFIED_DECLARATION, String.valueOf(rendered.relativePath())));
                }
            }
            result.add(new Compilation(List.copyOf(output),Map.copyOf(shared)));
        }
        return List.copyOf(result);
    }
}
