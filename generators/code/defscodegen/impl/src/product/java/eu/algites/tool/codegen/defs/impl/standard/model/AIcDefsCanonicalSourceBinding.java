package eu.algites.tool.codegen.defs.impl.standard.model;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.defs.model.*;
import eu.algites.tool.codegen.defs.model.impl.*;
import java.math.*;
import java.util.*;

/**
 * SDO-backed convenience view for the schema-generated canonical model.
 * @author linhart1
 */
public final class AIcDefsCanonicalSourceBinding extends AIcgdSourceBinding_1 {
    /** Build one generated, typed source provenance entry. @param sourceResource original resource @param sourcePointer source path @param representationKind construct */
    public AIcDefsCanonicalSourceBinding(String sourceResource,String sourcePointer,String representationKind) {
        this(sourceResource, sourcePointer, representationKind, List.of());
    }
    /** Build source provenance with source-scoped reference aliases. */
    public AIcDefsCanonicalSourceBinding(String aSourceResource, String aSourcePointer,
            String aRepresentationKind, List<String> aReferenceIdentities) {
        this(aSourceResource, aSourcePointer, aRepresentationKind, aReferenceIdentities, null);
    }
    public AIcDefsCanonicalSourceBinding(String aSourceResource, String aSourcePointer,
            String aRepresentationKind, List<String> aReferenceIdentities, String aSchemaId) {
        if (aSchemaId != null) setSchemaId(aSchemaId);
        Objects.requireNonNull(aSourceResource,"sourceResource");
        if (aSourceResource.isBlank()) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00696__SOURCERESOURCE_MUST_NOT_BE_BLANK));
        setSourceResource(aSourceResource); setSourcePointer(Objects.requireNonNull(aSourcePointer,"sourcePointer"));
        setRepresentationKind(Objects.requireNonNull(aRepresentationKind,"representationKind"));
        for (String locIdentity : aReferenceIdentities) {
            if (locIdentity == null || locIdentity.isBlank())
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00151__REFERENCE_IDENTITIES_MUST_BE_NONEMPTY_STRINGS));
        }
        if (!aReferenceIdentities.isEmpty()) getReferenceIdentitiesList().addAll(aReferenceIdentities);
    }
    /** Exact source schema identifier, independent of reference aliases. */
    public static String schemaIdOf(AIigSourceBinding_1 aBinding) {
        return aBinding.getSchemaId();
    }
    public String schemaId() { return schemaIdOf(this); }
    /** @return immutable source reference aliases */
    public List<String> referenceIdentities() {
        return _isPresent_ReferenceIdentitiesList() ? List.copyOf(getReferenceIdentitiesList()) : List.of();
    }
    /** @return original source resource */ public String sourceResource(){return getSourceResource();}
    /** @return original source path */ public String sourcePointer(){return getSourcePointer();}
    /** @return source construct */ public String representationKind(){return getRepresentationKind();}
}
