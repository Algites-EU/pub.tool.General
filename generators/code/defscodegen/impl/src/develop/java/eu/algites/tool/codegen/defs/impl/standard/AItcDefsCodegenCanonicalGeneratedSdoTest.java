package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.SchemaKey;
import eu.algites.tool.codegen.defs.model.AIngComposition_1;
import eu.algites.tool.codegen.defs.model.AIngResolutionState_1;
import eu.algites.tool.codegen.defs.model.AIngResolutionTerminalTypeNodeKind_1;
import eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1;
import eu.algites.tool.codegen.defs.model.AIngDefinitionOrigin_1;
import eu.algites.tool.codegen.defs.model.AIigStructureVariantElementList2_1;
import eu.algites.tool.codegen.defs.model.AIigTypeContentVariantStructure1_1;
import eu.algites.tool.codegen.defs.model.impl.AIcgdElement_1;
import eu.algites.tool.codegen.defs.model.impl.AIcgdResolutionTerminalTypeNode_1;
import eu.algites.tool.codegen.defs.model.impl.AIcgdSourceBindings_1;
import eu.algites.tool.codegen.defs.model.impl.AIcgdType_1;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElement;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElementList;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalResolutionTerminalTypeNode;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalSourceBinding;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalType;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Protects the Java canonical frontend against reintroducing a handwritten
 * canonical DTO. All readable fields must be stored in schema-generated SDOs.
 *
 * @author linhart1
 */
public final class AItcDefsCodegenCanonicalGeneratedSdoTest {
    /**
     * Confirms that the fully typed, sealed graph consists of generated SDOs
     * and that the read-only views do not contain shadow state.
     */
    @Test
    public void AIcJavaCanonicalNodesAreGeneratedSdoObjectsWithoutShadowFields() {
        var scalar = new AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1.STRING, "");
        var element = new AIcDefsCanonicalElement("name", scalar, List.of(), Map.of());
        var group = new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE, List.of(element));
        var original = new AIcDefsCanonicalType("urn:person", "Person",
                AIngDefinitionOrigin_1.NATIVE_DECLARATION, List.of("Person"), List.of(), group,
                AIngResolutionState_1.RESOLVED, Map.of());

        Assert.assertTrue(original instanceof AIcgdType_1);
        Assert.assertTrue(element instanceof AIcgdElement_1);
        Assert.assertTrue(scalar instanceof AIcgdResolutionTerminalTypeNode_1);
        Assert.assertTrue(original.getContent() instanceof AIigTypeContentVariantStructure1_1);
        Assert.assertTrue(((AIigTypeContentVariantStructure1_1) original.getContent())
                .getStructure() instanceof AIigStructureVariantElementList2_1);
        Assert.assertEquals(original.identity(), "urn:person");
        Assert.assertEquals(original.structure(), group);
        Assert.assertEquals(((AIcDefsCanonicalElementList) original.structure()).children(), List.of(element));
        // The ABI transition permits compiler-local source aliases only, never
        // a second persistent canonical SDO field in the convenience view.
        for (var field : AIcDefsCanonicalType.class.getDeclaredFields()) {
            Assert.assertTrue(Modifier.isStatic(field.getModifiers()) || Modifier.isTransient(field.getModifiers()));
        }
        for (Class<?> view : List.of(AIcDefsCanonicalElement.class, AIcDefsCanonicalResolutionTerminalTypeNode.class)) {
            for (var field : view.getDeclaredFields()) {
                Assert.assertTrue(Modifier.isStatic(field.getModifiers()));
            }
        }
    }

    /**
     * Verifies that the source provenance uses the actual multi-mapped SDO
     * collection, not an independently stored Java map.
     */
    @Test
    public void AIcJavaCanonicalSourceBindingsAreGeneratedMultiMappedSdo() {
        var input = new AIcDefsCanonicalSourceBinding("test.json", "#/properties/name", "properties");
        var type = new AIcDefsCanonicalType("urn:person", "Person", AIngDefinitionOrigin_1.NATIVE_DECLARATION,
                List.of("Person"), List.of(),
                new AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1.STRING, ""),
                AIngResolutionState_1.RESOLVED,
                Map.of(AIngSourceInputKind_1.JSONDEFS, List.of(input)));
        Assert.assertTrue(type.getSourceBindings() instanceof AIcgdSourceBindings_1);
        Assert.assertEquals(type.sourceBindings().get(AIngSourceInputKind_1.JSONDEFS), List.of(input));
        var sourceGroup = type.getSourceBindings().getSourceBindingGroupList().get(0);
        Assert.assertEquals(sourceGroup.getInputKind(), AIngSourceInputKind_1.JSONDEFS);
        Assert.assertEquals(sourceGroup.getBindingList().size(), 1);
        Assert.assertEquals(AIcDefsCodegenCanonicalContractPayload.emit(List.of(type), Map.of(type.identity(), new TypeKey(new SchemaKey(null, List.of("test"), "person", null), List.of(), "Person")))
                .get("types") instanceof List<?>, true);
    }
    /**
     * Exercises the named TypeContent choice, covariant generated Java list
     * contracts, keyed members, bounded groups, and unresolved references.
     * A pending TYPE intentionally leaves Content absent until linking.
     */
    @Test
    public void AIcJavaCanonicalTypeContentAndCollectionContractsAreLive() {
        var scalar = new AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1.STRING, "");
        var key = new eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalKeyDefinition(
                "unique-name", ".", "#/properties/name", List.of("name"), true);
        var member = new AIcDefsCanonicalElement("name", scalar, List.of(key), Map.of());
        var list = new eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalCollectionNode(
                "entries", member, 0, -1, List.of(key));
        var group = new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE,
                List.of(member, list), 2, 5, 1, 3);
        Assert.assertEquals(group.minItemCount(), 2);
        Assert.assertEquals(group.maxItemCount(), 5);
        Assert.assertEquals(group.children().size(), 2);
        Assert.assertEquals(list.keyDefinitions().get(0).fields(), List.of("name"));

        var structured = new AIcDefsCanonicalType("urn:structured", "Structured",
                AIngDefinitionOrigin_1.NATIVE_DECLARATION, List.of("Structured"), List.of("Base"), group,
                AIngResolutionState_1.RESOLVED, Map.of());
        Assert.assertEquals(structured.structure(), group);
        Assert.assertEquals(structured.pathSegments(), List.of("Structured"));
        Assert.assertEquals(structured.inheritedFromTypes(), List.of("Base"));
        Assert.assertEquals(structured.targetIdentity(), "");
        Assert.assertEquals(structured.sourceBindings(), Map.of());

        var linked = new AIcDefsCanonicalType("urn:ref", "Reference",
                AIngDefinitionOrigin_1.NATIVE_DECLARATION, List.of(), List.of(), null,
                AIngResolutionState_1.RESOLVED, Map.of(), "urn:structured");
        Assert.assertEquals(linked.targetIdentity(), "urn:structured");
        Assert.assertNull(linked.structure());

        var pending = new AIcDefsCanonicalType("urn:pending", "Pending",
                AIngDefinitionOrigin_1.NATIVE_DECLARATION, List.of(), List.of(), null,
                AIngResolutionState_1.REFERENCE, Map.of());
        Assert.assertNull(pending.structure());
        Assert.assertEquals(pending.targetIdentity(), "");
    }

    /**
     * Ensures that an empty canonical group retains its required, explicitly
     * present {@code children} array, matching the Python canonical payload.
     */
    @Test
    public void AIcEmptyElementListAlwaysEmitsRequiredChildrenArray() {
        var group = new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE, List.of());
        var type = new AIcDefsCanonicalType("urn:empty", "Empty",
                AIngDefinitionOrigin_1.NATIVE_DECLARATION, List.of(), List.of(), group,
                AIngResolutionState_1.RESOLVED, Map.of());
        var document = AIcDefsCodegenCanonicalContractPayload.emit(List.of(type), Map.of(type.identity(), new TypeKey(new SchemaKey(null, List.of("test"), "empty", null), List.of(), "Empty")));
        var types = (List<?>) document.get("types");
        var payload = (Map<?, ?>) types.get(0);
        var content = (Map<?, ?>) payload.get("content");
        var structure = (Map<?, ?>) content.get("structure");
        var elementList = (Map<?, ?>) structure.get("ElementList");
        Assert.assertEquals(elementList.get("children"), List.of());
    }

    @Test
    public void missingDeclarationIdentityIsRejected() {
        var locType = new AIcDefsCanonicalType("missing", "Missing", AIngDefinitionOrigin_1.NATIVE_DECLARATION,
                List.of(), List.of(), new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE, List.of()),
                AIngResolutionState_1.RESOLVED, Map.of());
        var locError = Assert.expectThrows(IllegalArgumentException.class,
                () -> AIcDefsCodegenCanonicalContractPayload.emit(List.of(locType), Map.of()));
        Assert.assertTrue(locError.getMessage().contains("ALG-CDG-DEFS-ERR-00119"));
    }
}
