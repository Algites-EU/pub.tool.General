package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalResolutionTerminalTypeNode;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalSourceBinding;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalType;
import eu.algites.tool.codegen.defs.model.*;
import java.util.List;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Verify materialization against the structured canonical seed contract. */
public final class AItcDefsCodegenStructuredSeedContractTest {
    @Test
    public void structuredTypeMaterialization() {
        var locIdentity = Map.of(
                "schema_identity", Map.of(
                        "schema_path_prefix", "public",
                        "schema_path_components", List.of("eu", "example"),
                        "schema_name", "model",
                        "schema_version", "2"),
                "type_path_components", List.of("Outer"),
                "type_name", "Inner");
        var locParent = Map.of("type_identity", locIdentity);
        var locExternal = Map.of("source_reference", Map.of(
                "source_kind", "JSONDEFS",
                "source_resource", "model.json",
                "source_pointer", "#/properties/Thing",
                "reference_identity", "urn:external"));
        var locScalar = new AIcDefsCanonicalResolutionTerminalTypeNode(
                AIngResolutionTerminalTypeNodeKind_1.STRING, "");
        var locRoot = new AIcDefsCanonicalType("source", "Inner",
                AIngDefinitionOrigin_1.NATIVE_DECLARATION, List.of(),
                List.of("source", "urn:external"), locScalar,
                AIngResolutionState_1.RESOLVED, Map.of());
        locRoot.materializeTypeContract(Map.of("identity", locIdentity,
                "inherited_from_types", List.of(locParent, locExternal)));
        var locActual = locRoot.getIdentity();
        var locSchema = locActual.getSchemaIdentity();
        Assert.assertEquals(locSchema.getSchemaPathPrefix(), "public");
        Assert.assertEquals(List.copyOf(locSchema.getSchemaPathComponentsList()), List.of("eu", "example"));
        Assert.assertEquals(locSchema.getSchemaName(), "model");
        Assert.assertEquals(locSchema.getSchemaVersion(), "2");
        Assert.assertEquals(List.copyOf(locActual.getTypePathComponentsList()), List.of("Outer"));
        Assert.assertEquals(locActual.getTypeName(), "Inner");
        Assert.assertEquals(locRoot.identity(), "source");
        Assert.assertSame(locRoot.structure(), locScalar);
        var locParents = locRoot.getInheritedFromTypesList();
        var locInternal = (AIigTypeReferenceVariantTypeIdentity2_1) locParents.get(0);
        Assert.assertEquals(locInternal.getTypeIdentity().getTypeName(), "Inner");
        var locSource = ((AIigTypeReferenceVariantSourceReference1_1) locParents.get(1)).getSourceReference();
        Assert.assertEquals(locSource.getSourceKind(), AIngSourceInputKind_1.JSONDEFS);
        Assert.assertEquals(locSource.getSourceResource(), "model.json");
        Assert.assertEquals(locSource.getSourcePointer(), "#/properties/Thing");
        Assert.assertEquals(locSource.getReferenceIdentity(), "urn:external");

        for (var locReference : List.of(locParent, locExternal)) {
            String locAlias = locReference == locParent ? "source" : "urn:external";
            var locNode = new AIcDefsCanonicalType("ref", "Ref",
                    AIngDefinitionOrigin_1.NATIVE_DECLARATION, List.of(), List.of(),
                    null, AIngResolutionState_1.RESOLVED, Map.of(), locAlias);
            locNode.materializeTypeContract(Map.of(
                    "content", Map.of("reference", locReference), "inherited_from_types", List.of()));
            var locSelected = ((AIigTypeContentVariantReference2_1) locNode.getContent()).getReference();
            if (locReference == locParent)
                Assert.assertEquals(((AIigTypeReferenceVariantTypeIdentity2_1) locSelected)
                        .getTypeIdentity().getTypeName(), "Inner");
            else
                Assert.assertEquals(((AIigTypeReferenceVariantSourceReference1_1) locSelected)
                        .getSourceReference().getReferenceIdentity(), locAlias);
            Assert.assertEquals(locNode.targetIdentity(), locAlias);
            Assert.assertNull(locNode.structure());
        }
    }

    @Test
    public void sourceBindingSchemaIdUsesGeneratedField() {
        var locBinding = new AIcDefsCanonicalSourceBinding("model.json", "#", "type",
                List.of(), "urn:source");
        Assert.assertEquals(locBinding.getSchemaId(), "urn:source");
        Assert.assertEquals(locBinding.schemaId(), "urn:source");
        Assert.assertNull(new AIcDefsCanonicalSourceBinding("model.json", "#", "type").schemaId());
    }
}
