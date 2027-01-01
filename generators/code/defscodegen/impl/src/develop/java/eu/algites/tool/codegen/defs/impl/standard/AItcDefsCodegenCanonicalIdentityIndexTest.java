package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.defs.impl.standard.model.*;
import eu.algites.tool.codegen.defs.model.*;
import java.util.*;
import org.testng.Assert;
import org.testng.annotations.Test;
import static eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.*;

public final class AItcDefsCodegenCanonicalIdentityIndexTest {
    private static AIcDefsCanonicalType root(String aResource, String aAlias) {
        var locBindings = Map.of(AIngSourceInputKind_1.JSONDEFS,
                List.of(new AIcDefsCanonicalSourceBinding(aResource, "#", "root")));
        var locChildren = new ArrayList<AIiDefsCanonicalStructure>();
        for (int i = 1; i <= 2; i++) {
            var locChild = new AIcDefsCanonicalType(aAlias + "#/choice" + i + "#synthetic:synthetic_choice_variant_type",
                    "GeneratedChoice" + i, AIngDefinitionOrigin_1.SYNTHETIC, List.of("Root", "Choice"), List.of(),
                    new AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1.STRING, ""),
                    AIngResolutionState_1.RESOLVED, locBindings);
            locChildren.add(new AIcDefsCanonicalElement("Member" + i, locChild, List.of(), locBindings));
        }
        return new AIcDefsCanonicalType(aAlias, "Root", AIngDefinitionOrigin_1.NATIVE_DECLARATION, List.of(), List.of(),
                new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE, locChildren),
                AIngResolutionState_1.RESOLVED, locBindings);
    }

    @Test
    public void exactAndPrefixIndependentResolution() {
        var locPublic = new SchemaKey("public", List.of("example"), "model", "2");
        var locPrivate = new SchemaKey("private", List.of("example"), "model", "2");
        var locOld = new SchemaKey("public", List.of("example"), "model", "1");
        var locRoots = List.of(root("public.json", "public"), root("old.json", "old"));
        var locKeys = declarationKeys(locRoots, Map.of("public.json", locPublic, "old.json", locOld));
        var locResolver = new AIcDefsCodegenCanonicalModelResolver(locRoots, null, locKeys);
        var locKey = new TypeKey(locPublic, List.of(), "Root");
        Assert.assertSame(locResolver.resolveType(locKey).orElseThrow(), locRoots.get(0));
        var locUnknown = new SchemaKey(null, List.of("example"), "model", "2");
        Assert.assertEquals(locPublic, locPrivate);
        Assert.assertEquals(locPublic.hashCode(), locUnknown.hashCode());
        Assert.assertSame(locResolver.resolveType(new TypeKey(locUnknown, List.of(), "Root")).orElseThrow(), locRoots.get(0));
        Assert.expectThrows(IllegalArgumentException.class,
                () -> locResolver.resolveType(new TypeKey(locPrivate, List.of(), "Root")));
        Assert.assertSame(locResolver.resolveType(new TypeKey(locOld, List.of(), "Root")).orElseThrow(), locRoots.get(1));
        for (int i = 1; i <= 2; i++) {
            var locExpected = ((AIcDefsCanonicalElement)((AIcDefsCanonicalElementList)locRoots.get(0).structure()).children().get(i-1)).structure();
            Assert.assertSame(locResolver.resolveType(new TypeKey(locPublic, List.of("Root"), "GeneratedChoice" + i)).orElseThrow(), locExpected);
        }
    }

    @Test
    public void nestedPathsPreserveLocalNamesAtEveryLevel() {
        var locSchema = new SchemaKey(null, List.of("example"), "model", "1");
        var locBindings = Map.of(AIngSourceInputKind_1.JSONDEFS,
                List.of(new AIcDefsCanonicalSourceBinding("model.json", "#", "root")));
        AIcDefsCanonicalType locNested = new AIcDefsCanonicalType("leaf", "PropertyStreetLocation",
                AIngDefinitionOrigin_1.SYNTHETIC, List.of("StreetLocation"), List.of(),
                new AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1.STRING, ""),
                AIngResolutionState_1.RESOLVED, locBindings);
        for (String locName : List.of("PropertyAddress", "PropertyAddress", "Company")) {
            locNested = new AIcDefsCanonicalType(locName + "/" + locNested.identity(), locName,
                    AIngDefinitionOrigin_1.SYNTHETIC, List.of(locName), List.of(),
                    new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE,
                            List.of(new AIcDefsCanonicalElement("member", locNested, List.of(), locBindings))),
                    AIngResolutionState_1.RESOLVED, locBindings);
        }
        var locKeys = declarationKeys(List.of(locNested), Map.of("model.json", locSchema));
        Assert.assertEquals(locKeys.get("leaf"),
                new TypeKey(locSchema, List.of("Company", "PropertyAddress", "PropertyAddress"), "PropertyStreetLocation"));
    }

    @Test
    public void prefixCompletionIsIndependentOfOrder() {
        var locUnknown = new SchemaKey(null, List.of("example"), "model", null);
        var locKnown = new SchemaKey("public", List.of("example"), "model", null);
        var locConflict = new SchemaKey("private", List.of("example"), "model", null);
        for (var locKeys : List.of(List.of(locUnknown, locKnown), List.of(locKnown, locUnknown))) {
            var locSchemas = new LinkedHashMap<SchemaKey,SchemaKey>();
            locKeys.forEach(aKey -> registerSchema(locSchemas, aKey));
            Assert.assertEquals(locSchemas.keySet().iterator().next().schemaPathPrefix(), "public");
            Assert.expectThrows(IllegalArgumentException.class, () -> registerSchema(locSchemas, locConflict));
        }
    }

    @Test
    public void unversionedIsNotVersionOne() {
        var locUnversioned = new SchemaKey(null, List.of(), "model", null);
        var locVersioned = new SchemaKey(null, List.of(), "model", "1");
        var locRoots = List.of(root("u.json", "u"), root("v.json", "v"));
        var locIndex = new AIcDefsCodegenCanonicalIdentityIndex(locRoots,
                declarationKeys(locRoots, Map.of("u.json", locUnversioned, "v.json", locVersioned)));
        Assert.assertSame(locIndex.resolveType(new TypeKey(locUnversioned, List.of(), "Root")).orElseThrow(), locRoots.get(0));
        Assert.assertSame(locIndex.resolveType(new TypeKey(locVersioned, List.of(), "Root")).orElseThrow(), locRoots.get(locRoots.size() - 1));
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void duplicateIdentityIsRejected() {
        var locSchema = new SchemaKey(null, List.of(), "model", null);
        declarationKeys(List.of(root("a.json", "a"), root("b.json", "b")),
                Map.of("a.json", locSchema, "b.json", locSchema));
    }
    @Test
    public void structuredPayloadUsesIdentityForRecursionAndInheritance() {
        var locSchema = new SchemaKey("private", List.of("eu", "example"), "model", "2");
        var locBindings = Map.of(AIngSourceInputKind_1.JSONDEFS,
                List.of(new AIcDefsCanonicalSourceBinding("model.json", "#/$defs/Node", "type")));
        var locBase = new AIcDefsCanonicalType("source-base", "Base", AIngDefinitionOrigin_1.NATIVE_DECLARATION,
                List.of(), List.of(), new AIcDefsCanonicalResolutionTerminalTypeNode(
                        AIngResolutionTerminalTypeNodeKind_1.STRING, ""),
                AIngResolutionState_1.RESOLVED, locBindings);
        var locEdge = new AIcDefsCanonicalType("source-node", "OutputName", AIngDefinitionOrigin_1.NATIVE_DECLARATION,
                List.of(), List.of(), null, AIngResolutionState_1.RESOLVED, locBindings, "source-node");
        var locNode = new AIcDefsCanonicalType("source-node", "OutputName", AIngDefinitionOrigin_1.NATIVE_DECLARATION,
                List.of(), List.of("source-base"), new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE,
                        List.of(new AIcDefsCanonicalElement("next", locEdge, List.of(), locBindings))),
                AIngResolutionState_1.RESOLVED, locBindings);
        var locKeys = Map.of("source-base", new TypeKey(locSchema, List.of(), "Base"),
                "source-node", new TypeKey(locSchema, List.of(), "Node"));
        var locTypes = (List<?>) AIcDefsCodegenCanonicalContractPayload.emit(List.of(locBase,locNode),locKeys).get("types");
        var locFirst = (Map<?,?>) locTypes.get(0);
        var locSecond = (Map<?,?>) locTypes.get(1);
        var locIdentity = (Map<?,?>) locSecond.get("identity");
        Assert.assertEquals(locIdentity.get("type_name"), "Node");
        Assert.assertFalse(locSecond.containsKey("name"));
        Assert.assertFalse(locSecond.containsKey("path_segments"));
        Assert.assertFalse(locSecond.containsKey("schema_version"));
        Assert.assertEquals(locSecond.get("inherited_from_types"), List.of(Map.of("type_identity",locFirst.get("identity"))));
        Map<?,?> locContent = (Map<?,?>) locSecond.get("content");
        Map<?,?> locGroup = (Map<?,?>) ((Map<?,?>)locContent.get("structure")).get("ElementList");
        Map<?,?> locElement = (Map<?,?>) ((Map<?,?>)((List<?>)locGroup.get("children")).get(0)).get("Element");
        Map<?,?> locReference = (Map<?,?>) ((Map<?,?>)locElement.get("structure")).get("Type");
        Assert.assertFalse(locReference.containsKey("identity"));
        Assert.assertEquals(locReference.get("content"), Map.of("reference",Map.of("type_identity",locIdentity)));
    }

    @Test
    public void structuredKeysPreserveComponentBoundariesAndSnapshotPaths() {
        var locPath = new ArrayList<>(List.of("eu", "example"));
        var locTypePath = new ArrayList<>(List.of("Outer", "Inner"));
        var locSchema = new SchemaKey(null, locPath, "model", "1.0");
        var locKey = new TypeKey(locSchema, locTypePath, "Node");
        var locIndex = new HashMap<TypeKey, String>();
        locIndex.put(locKey, "declaration");
        locPath.clear();
        locTypePath.clear();
        Assert.assertEquals(locIndex.get(new TypeKey(new SchemaKey("public",
                List.of("eu", "example"), "model", "1.0"), List.of("Outer", "Inner"), "Node")), "declaration");
        Assert.assertFalse(locIndex.containsKey(new TypeKey(new SchemaKey(null,
                List.of("eu.example"), "model", "1.0"), List.of("Outer", "Inner"), "Node")));
        Assert.assertFalse(locIndex.containsKey(new TypeKey(locSchema, List.of("Outer.Inner"), "Node")));
        Assert.assertFalse(locIndex.containsKey(new TypeKey(new SchemaKey(null,
                List.of("eu", "example"), "model", "1"), List.of("Outer", "Inner"), "Node")));
    }

}
