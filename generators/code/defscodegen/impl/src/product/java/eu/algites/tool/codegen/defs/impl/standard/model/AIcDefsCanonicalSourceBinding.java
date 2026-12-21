package eu.algites.tool.codegen.defs.impl.standard.model;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.defs.model.*;
import eu.algites.tool.codegen.defs.model.impl.*;
import java.math.*;
import java.util.*;

/**
 * SDO-backed convenience view for the schema-generated canonical model.
 * Uses generated SDO storage, with temporary compatibility for the previous ABI seed.
 * @author linhart1
 */
public final class AIcDefsCanonicalSourceBinding extends AIcgdSourceBinding_1 {
    private final String legacySchemaId;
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
        String locLegacy = null;
        if (aSchemaId != null) {
            try { AIcgdSourceBinding_1.class.getMethod("setSchemaId", String.class).invoke(this, aSchemaId); }
            catch (NoSuchMethodException aError) { locLegacy = aSchemaId; }
            catch (ReflectiveOperationException aError) { throw new IllegalStateException(aError); }
        }
        legacySchemaId = locLegacy;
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
        try { return (String) AIigSourceBinding_1.class.getMethod("getSchemaId").invoke(aBinding); }
        catch (NoSuchMethodException aError) {
            return aBinding instanceof AIcDefsCanonicalSourceBinding locBinding ? locBinding.legacySchemaId : null;
        } catch (ReflectiveOperationException aError) { throw new IllegalStateException(aError); }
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
