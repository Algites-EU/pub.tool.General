package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.defs.impl.standard.model.*;
import eu.algites.tool.codegen.defs.model.*;
import eu.algites.tool.codegen.common.AIcCodegenNamingProfileResolver;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalType;
import eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1;
import java.util.ArrayList;
import static eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenSemanticIdentity.*;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Coordinates the native Java canonical Defs compiler frontends, provenance-safe
 * merging, reference linking, schema-contract validation, and final normalization.
 * The old generator is intentionally not called or imported by this pipeline.
 */
public final class AIcDefsCodegenCanonicalPipeline {
    /** Source-schema parser configured by the explicit Common+Defs naming profile. */
    private final AIcDefsCodegenCanonicalSchemaFrontend frontend;
    /** Required validator supplied by the compiler's JSON Schema implementation. */
    private final Consumer<Map<String, Object>> validateContract;
    private final AIcCodegenNamingProfileResolver.Profile naming;
    private final java.util.Set<String> importedXsdTypes;
    private final Map<String,String> importedXsdDocuments;
    private final Map<String,Map<String,Object>> externalScalarSchemas;
    private final List<AIcdDefsCodegenSourceDocument> dependencyDocuments;

    /**
     * Creates a new native compiler pipeline whose callback checks the actual
     * generated canonical-model schema before normalization takes place.
     *
     * @param naming validated Common/Defs synthetic-type naming profile
     * @param validateContract mandatory schema validation callback; errors propagate
     * @throws NullPointerException when naming or validation callback is missing
     */
    public AIcDefsCodegenCanonicalPipeline(AIcCodegenNamingProfileResolver.Profile naming,
            Consumer<Map<String, Object>> validateContract) {
        this(naming, validateContract, java.util.Set.of());
    }

    /**
     * Prepare a native schema frontend with externally verified XSD QName names.
     * @param naming selected Common and Defs naming profile
     * @param validateContract canonical-model validation callback
     * @param importedXsdTypes QNames returned by a trusted schema resolver
     * @throws NullPointerException on missing parameters
     */
    public AIcDefsCodegenCanonicalPipeline(AIcCodegenNamingProfileResolver.Profile naming,
            Consumer<Map<String, Object>> validateContract, java.util.Set<String> importedXsdTypes) {
        this(naming, validateContract, importedXsdTypes, Map.of());
    }

    /**
     * Initialize a canonical pipeline with verified imported XSD documents.
     * @param naming resolved naming profile
     * @param validateContract contract validator
     * @param importedXsdTypes imported type identities
     * @param importedXsdDocuments source URI to verified XSD text
     */
    public AIcDefsCodegenCanonicalPipeline(AIcCodegenNamingProfileResolver.Profile naming,
            Consumer<Map<String, Object>> validateContract, java.util.Set<String> importedXsdTypes,
            Map<String, String> importedXsdDocuments) {
        this(naming, validateContract, importedXsdTypes, importedXsdDocuments, Map.of());
    }

    /** Construct a pipeline with lookup-only JSON/YAML scalar dependencies. */
    public AIcDefsCodegenCanonicalPipeline(AIcCodegenNamingProfileResolver.Profile naming,
            Consumer<Map<String, Object>> validateContract, java.util.Set<String> importedXsdTypes,
            Map<String, String> importedXsdDocuments, Map<String, Map<String, Object>> aExternalScalarSchemas) {
        this(naming, validateContract, importedXsdTypes, importedXsdDocuments, aExternalScalarSchemas, List.of());
    }

    /** Separate lookup-only source dependencies from sources selected for generation. */
    public AIcDefsCodegenCanonicalPipeline(AIcCodegenNamingProfileResolver.Profile naming,
            Consumer<Map<String, Object>> validateContract, java.util.Set<String> importedXsdTypes,
            Map<String, String> importedXsdDocuments, Map<String, Map<String, Object>> aExternalScalarSchemas,
            List<AIcdDefsCodegenSourceDocument> dependencyDocuments) {
        this(naming, validateContract, importedXsdTypes, importedXsdDocuments, aExternalScalarSchemas, dependencyDocuments, false);
    }

    private final boolean ignoreUnsupportedSchemaKeywords;

    public AIcDefsCodegenCanonicalPipeline(AIcCodegenNamingProfileResolver.Profile aNaming,
            Consumer<Map<String, Object>> aValidateContract, java.util.Set<String> aImportedXsdTypes,
            Map<String, String> aImportedXsdDocuments, Map<String, Map<String, Object>> aExternalScalarSchemas,
            List<AIcdDefsCodegenSourceDocument> aDependencyDocuments, boolean aIgnoreUnsupported) {
        ignoreUnsupportedSchemaKeywords = aIgnoreUnsupported;
        this.naming = aNaming;
        this.importedXsdTypes = java.util.Set.copyOf(aImportedXsdTypes);
        this.importedXsdDocuments = Map.copyOf(aImportedXsdDocuments);
        this.externalScalarSchemas = Map.copyOf(aExternalScalarSchemas);
        this.dependencyDocuments = List.copyOf(aDependencyDocuments);
        this.frontend = new AIcDefsCodegenCanonicalSchemaFrontend(
                Objects.requireNonNull(aNaming, "naming"), Objects.requireNonNull(aImportedXsdTypes, "importedXsdTypes"),
                Objects.requireNonNull(aImportedXsdDocuments, "importedXsdDocuments"), aExternalScalarSchemas, aIgnoreUnsupported);
        this.validateContract = Objects.requireNonNull(aValidateContract, "validateContract");
    }

    /**
     * Processes a heterogeneous, ordered batch of source documents. Input-format
     * frontends retain their individual source bindings; equivalent logical IDs
     * are merged and validated before the graph is normalized for code generation.
     *
     * @param documents typed source documents with parsed JSON/YAML or XSD text
     * @return normalized and reference-linked graph plus a schema-compatible payload
     * @throws NullPointerException for null input
     * @throws IllegalArgumentException for empty batches, unsupported source documents,
     *         incompatible models, cyclic inheritance, or unresolved type references
     */
    public AIcdDefsCodegenCanonicalPipelineResult process(List<AIcdDefsCodegenSourceDocument> documents) {
        return process(documents, java.util.Set.of());
    }

    /**
     * Compile a batch with explicitly verified, existing parent identities.
     * @param documents schema inputs to generate, excluding reference-only parents
     * @param externalParentIds accepted parent identities, not source declarations
     * @return validated, linked canonical model without emitting external contracts
     * @throws IllegalArgumentException on missing parent references
     * @throws NullPointerException for null inputs
     */
    public AIcdDefsCodegenCanonicalPipelineResult process(List<AIcdDefsCodegenSourceDocument> documents,
            java.util.Set<String> externalParentIds) {
        return process(documents,externalParentIds,IdentityKind.SCHEMA_NAMESPACE_ID_OR_FOLDER_PATH,
                ConflictKind.SEMANTIC_NAME_SIMPLE_NUMBER_POSTFIX,DisambiguationKind.ON_CONFLICT);
    }
    public AIcdDefsCodegenCanonicalPipelineResult process(List<AIcdDefsCodegenSourceDocument> documents,
            java.util.Set<String> externalParentIds, IdentityKind identityKind, ConflictKind conflictKind,
            DisambiguationKind mode) {
        return process(documents, externalParentIds, identityKind, conflictKind, mode, Map.of());
    }

    public AIcdDefsCodegenCanonicalPipelineResult process(List<AIcdDefsCodegenSourceDocument> documents,
            java.util.Set<String> externalParentIds, IdentityKind identityKind, ConflictKind conflictKind,
            DisambiguationKind mode, Map<String, AIcDefsCodegenCanonicalIdentityIndex.TypeKey> externalKeys) {
        Objects.requireNonNull(documents, "documents");
        Objects.requireNonNull(externalParentIds, "externalParentIds");
        List<AIcDefsCanonicalType> sourceTypes = new ArrayList<>();
        Map<String, String> documentUris = new java.util.LinkedHashMap<>();
        Map<String, String> documentAliases = new java.util.LinkedHashMap<>();
        for (AIcdDefsCodegenSourceDocument document : documents) {
            if (document != null && document.content() instanceof Map<?,?>) {
                @SuppressWarnings("unchecked")
                Map<String,Object> schema = (Map<String,Object>) document.content();
                frontend.registerJsonSchema(schema, document.resource());
            }
        }
        for (AIcdDefsCodegenSourceDocument document : documents) {
            Objects.requireNonNull(document, "source document");
            try {
                if (document.kind() == AIngSourceInputKind_1.XMLDEFS) {
                    sourceTypes.addAll(frontend.loadDocument(document, schemaKey(document, identityKind)));
                } else {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> schema = (Map<String, Object>) document.content();
                    if (schema.get("$id") instanceof String uri && !uri.isBlank()) {
                        documentUris.put(document.resource(), uri);
                    }
                    var locTypes = frontend.loadDocument(document, schemaKey(document, identityKind));
                    sourceTypes.addAll(locTypes);
                    if (schema.get("$ref") instanceof String locRef && locRef.startsWith("#/$defs/")
                            && locTypes.stream().flatMap(t -> t.sourceBindings().values().stream())
                                .flatMap(List::stream).noneMatch(b -> "#".equals(b.sourcePointer()))) {
                        documentAliases.put(document.resource(), locRef);
                    }
                }
            } catch (IllegalArgumentException | ClassCastException | UnsupportedOperationException exception) {
                // Frontend messages retain their JSON Pointer or XML location;
                // prepend the originating file when processing multi-source batches.
                throw new IllegalArgumentException(document.resource() + ": "
                        + exception.getMessage(), exception);
            }
        }
        if (sourceTypes.isEmpty()) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00513__NO_CANONICAL_TYPE_DECLARATIONS_FOUND_IN_SOURCE_DOCUMENTS));
        }
        var locSchemas = new java.util.LinkedHashMap<String,AIcDefsCodegenCanonicalIdentityIndex.SchemaKey>();
        for (var locDocument : documents) {
            var locKey = schemaKey(locDocument, identityKind);
            if (locKey != null) locSchemas.put(locDocument.resource(), locKey);
        }
        var locRegisteredSchemas = new java.util.LinkedHashMap<AIcDefsCodegenCanonicalIdentityIndex.SchemaKey,AIcDefsCodegenCanonicalIdentityIndex.SchemaKey>();
        locSchemas.values().forEach(aKey -> AIcDefsCodegenCanonicalIdentityIndex.registerSchema(locRegisteredSchemas, aKey));
        for (var locDocument : dependencyDocuments) {
            var locKey = schemaKey(locDocument, identityKind);
            if (locKey != null) AIcDefsCodegenCanonicalIdentityIndex.registerSchema(locRegisteredSchemas, locKey);
        }
        externalKeys.values().forEach(aKey -> AIcDefsCodegenCanonicalIdentityIndex.registerSchema(locRegisteredSchemas, aKey.schemaIdentity()));
        locSchemas.replaceAll((aResource,aKey) -> locRegisteredSchemas.get(aKey));
        var locMerge = AIcDefsCodegenCanonicalModelMerger.mergeStructured(sourceTypes, locSchemas, documentAliases);
        var merged = locMerge.types();
        var locKeys = locMerge.keys();
        var locExplicitKeys = new java.util.LinkedHashMap<String,AIcDefsCodegenCanonicalIdentityIndex.TypeKey>();
        locKeys.forEach((alias,key) -> { if (locSchemas.containsValue(key.schemaIdentity())) locExplicitKeys.put(alias,key); });
        var plan = planCanonicalNames(merged,documents,identityKind,conflictKind,mode,locExplicitKeys);
        var allKeys = new java.util.LinkedHashMap<>(externalKeys);
        allKeys.putAll(locKeys);
        var dependencies = new AIcDefsCodegenCanonicalDependencyRegistry(naming, dependencyDocuments, documents,
                importedXsdTypes, importedXsdDocuments, externalScalarSchemas, ignoreUnsupportedSchemaKeywords).withIdentityKind(identityKind);
        var linked = AIcDefsCodegenCanonicalModelLinker.link(
                plan.types(), validateContract, externalParentIds, documentUris, documentAliases, allKeys,
                dependencies::identityKey);
        return new AIcdDefsCodegenCanonicalPipelineResult(linked,
                AIcDefsCodegenCanonicalContractPayload.emit(linked, allKeys, externalParentIds),plan.descriptions(),plan.assignments(),
                dependencies, allKeys);
    }
}
