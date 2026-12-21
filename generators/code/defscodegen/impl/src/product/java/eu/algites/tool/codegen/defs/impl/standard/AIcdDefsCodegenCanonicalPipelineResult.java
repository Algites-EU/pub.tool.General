package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.defs.impl.standard.model.*;
import eu.algites.tool.codegen.defs.model.*;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalType;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Finalized canonical graph together with its schema-compatible generated contract
 * payload. Both fields have already passed reference linking, merge validation,
 * and unnormalized-contract schema validation in that order.
 *
 * @param types linked and normalized declarations in stable input order
 * @param payload JSON-compatible generated-contract representation for downstream codegen
 */
public record AIcdDefsCodegenCanonicalPipelineResult(List<AIcDefsCanonicalType> types,
        Map<String, Object> payload,
        Map<String,AIcDefsCodegenSemanticIdentity.Description> semanticDescriptions,
        Map<String,AIcDefsCodegenSemanticIdentity.Assignment> nameAssignments,
        AIcDefsCodegenCanonicalDependencyRegistry dependencies,
        Map<String,AIcDefsCodegenCanonicalIdentityIndex.TypeKey> identityKeys) {
    public AIcdDefsCodegenCanonicalPipelineResult(List<AIcDefsCanonicalType> aTypes,
            Map<String,Object> aPayload,
            Map<String,AIcDefsCodegenSemanticIdentity.Description> aSemanticDescriptions,
            Map<String,AIcDefsCodegenSemanticIdentity.Assignment> aNameAssignments,
            AIcDefsCodegenCanonicalDependencyRegistry aDependencies) {
        this(aTypes, aPayload, aSemanticDescriptions, aNameAssignments, aDependencies, Map.of());
    }
    public AIcdDefsCodegenCanonicalPipelineResult(List<AIcDefsCanonicalType> types,
            Map<String,Object> payload,
            Map<String,AIcDefsCodegenSemanticIdentity.Description> semanticDescriptions,
            Map<String,AIcDefsCodegenSemanticIdentity.Assignment> nameAssignments) {
        this(types, payload, semanticDescriptions, nameAssignments, null);
    }
    /**
     * Requires complete non-null results and copies the outer declaration list.
     *
     * @throws NullPointerException if types or payload is null
     */
    public AIcdDefsCodegenCanonicalPipelineResult {
        types = List.copyOf(Objects.requireNonNull(types, "types"));
        payload = Map.copyOf(Objects.requireNonNull(payload, "payload"));
        semanticDescriptions=Map.copyOf(semanticDescriptions);
        nameAssignments=Map.copyOf(nameAssignments);
        identityKeys=Map.copyOf(identityKeys);
    }
    /** Create a navigation view without modifying the generated payload. */
    public AIcDefsCodegenCanonicalModelResolver resolver() {
        return new AIcDefsCodegenCanonicalModelResolver(types, dependencies, identityKeys);
    }
}
