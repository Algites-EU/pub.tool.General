package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.lib.naming.convention.impl.standard.AIcNameConventionCatalog;
import eu.algites.tool.codegen.common.AIcCodegenNamingProfileResolver;
import eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1;
import java.util.List;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.SchemaKey;

/** Identity extraction and unchanged source provenance for all schema formats. */
public final class AItcDefsCodegenSchemaIdentityTest {
    @Test
    public void defaultIdentityInfersVersionOnlyFromIdentifier() {
        var locKind = AIngSourceInputKind_1.JSONDEFS;
        Assert.assertEquals(AIcDefsCodegenSchemaIdentity.extract(locKind,
                Map.of("$id", "https://provider-a.org/a/b/model_2", "x-algites-schema-version", 2),
                "model_2.json", null, null),
                new SchemaKey(null, List.of("provider-a.org", "a", "b"), "model", "2"));
        for (String locId : List.of("aaa", "urnicefalus.a.b"))
            Assert.assertEquals(AIcDefsCodegenSchemaIdentity.extract(locKind, Map.of("$id", locId, "x-algites-schema-version", 2), "model_2.json", null, null),
                    new SchemaKey(null, List.of(), locId, null));
        Assert.assertEquals(AIcDefsCodegenSchemaIdentity.extract(locKind, Map.of("$id", "urn:a.b:model"), "model.json", null, null),
                new SchemaKey(null, List.of("a", "b"), "model", null));
        Assert.assertEquals(AIcDefsCodegenSchemaIdentity.extract(locKind, Map.of("$id", "file:///a/b/model"), "model.json", null, null),
                new SchemaKey(null, List.of("a", "b"), "model", null));
        Assert.assertNull(AIcDefsCodegenSchemaIdentity.extract(locKind, Map.of(), "model_2.json", null, null));
    }

    @Test
    public void algitesIdentityAndOriginalBindingsForAllFormats() throws Exception {
        var locNaming = new AIcCodegenNamingProfileResolver.Profile("test",
                Map.of("standard_getter", "unused", "standard_setter", "unused"),
                Map.of(), Map.of(), Map.of(), 1, Map.of());
        for (String locDomain : List.of("defs.dev.algites.eu", "defs-priv.dev.algites.eu")) {
            for (var locKind : AIngSourceInputKind_1.values()) {
                String locFamily = locKind.name().toLowerCase(java.util.Locale.ROOT);
                String locStem = locFamily.substring(0, locFamily.length() - 1);
                boolean locXml = locKind == AIngSourceInputKind_1.XMLDEFS;
                String locId = "https://" + locDomain + "/api/" + locFamily + "/eu/algites/example_2"
                        + (locXml ? ".xsd" : "." + locStem + ".schema.json");
                Object locContent = locXml
                        ? "<xs:schema xmlns:xs='http://www.w3.org/2001/XMLSchema' targetNamespace='" + locId
                        + "'><xs:complexType name='Example'><xs:sequence><xs:element name='Value' type='xs:string'/></xs:sequence></xs:complexType></xs:schema>"
                        : Map.of("$id", locId, "type", "object", "properties", Map.of("Value", Map.of("type", "string")));
                var locCatalog = AIcNameConventionCatalog.loadResource("algites-" + locStem + "-name-conventions.yml");
                Assert.assertEquals(AIcDefsCodegenSchemaIdentity.extract(locKind, locContent, "example", locCatalog,
                        "algites-" + locStem + "-schema-versioned-identity_1"),
                        new SchemaKey(locDomain, List.of("eu", "algites"), "example", "2"));
                var locFrontend = new AIcDefsCodegenCanonicalSchemaFrontend(locNaming);
                @SuppressWarnings("unchecked")
                var locRoot = locXml ? locFrontend.loadXsd((String) locContent, "example.xsd").getFirst()
                        : locFrontend.loadJsonOrYaml((Map<String,Object>) locContent, "example.json", locKind);
                Assert.assertEquals(locRoot.sourceBindings().get(locKind).getFirst().schemaId(), locId);
                var locPayload = AIcDefsCodegenCanonicalContractPayload.emit(List.of(locRoot));
                Assert.assertTrue(locPayload.toString().contains("schema_id=" + locId));
            }
        }
    }

    private static AIcdDefsCodegenSourceDocument document(AIngSourceInputKind_1 aKind,
            String aResource, String aUri, SchemaKey aKey, String aType) {
        return new AIcdDefsCodegenSourceDocument(aKind,aResource,
                Map.of("$id",aUri,"type","object","required",List.of("Value"),
                        "properties",Map.of("Value",Map.of("type",aType))),
                "Example","","",aKey);
    }

    private static AIcDefsCodegenCanonicalPipeline pipeline() {
        var naming = new AIcCodegenNamingProfileResolver.Profile("test",
                Map.of("standard_getter","unused","standard_setter","unused"),
                Map.of(),Map.of(),Map.of(),1,Map.of());
        return new AIcDefsCodegenCanonicalPipeline(naming, payload -> {});
    }

    @Test
    public void structuredMergerPreservesAllRepresentationsAndRejectsConflicts() {
        var key = new SchemaKey("public",List.of("eu"),"example","2");
        var a = document(AIngSourceInputKind_1.JSONDEFS,"a.json","urn:a",key,"string");
        var b = document(AIngSourceInputKind_1.YAMLDEFS,"b.yaml","urn:b",key,"string");
        var c = new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.XMLDEFS,"c.xsd",
                "<xs:schema xmlns:xs='http://www.w3.org/2001/XMLSchema' targetNamespace='urn:c'>"
                + "<xs:complexType name='Example'><xs:sequence><xs:element name='Value' type='xs:string'/>"
                + "</xs:sequence></xs:complexType></xs:schema>","","","",key);
        for (var docs : List.of(List.of(a,b,c),List.of(c,b,a))) {
            var result = pipeline().process(docs);
            Assert.assertEquals(result.types().size(),1);
            var root = result.types().getFirst();
            Assert.assertEquals(root.sourceBindings().size(),3);
            Assert.assertEquals(result.identityKeys().get(root.identity()).schemaIdentity(),key);
        }
        try {
            pipeline().process(List.of(a,document(AIngSourceInputKind_1.YAMLDEFS,"b.yaml","urn:b",key,"integer")));
            Assert.fail("Conflicting canonical structures must not merge");
        } catch (IllegalArgumentException ex) {
            Assert.assertTrue(ex.getMessage().contains("a.json") && ex.getMessage().contains("b.yaml"));
        }
    }

    @Test
    public void structuredMergerSeparatesPrefixesAndVersions() {
        var a = document(AIngSourceInputKind_1.JSONDEFS,"a.json","urn:a",
                new SchemaKey("public",List.of("eu"),"example",null),"string");
        var b = document(AIngSourceInputKind_1.YAMLDEFS,"b.yaml","urn:b",
                new SchemaKey("private",List.of("eu"),"example",null),"string");
        var c = document(AIngSourceInputKind_1.YAMLDEFS,"c.yaml","urn:c",
                new SchemaKey("public",List.of("eu"),"example","1"),"string");
        var docs = java.util.stream.Stream.of(a,b,c).map(doc -> {
            var content = new java.util.LinkedHashMap<Object,Object>((Map<?,?>)doc.content());
            content.put("x-algites-schema-id","same");
            return new AIcdDefsCodegenSourceDocument(doc.kind(),doc.resource(),content,
                    doc.rootName(),doc.sourceVersion(),doc.semanticFolderPath(),doc.schemaIdentityKey());
        }).toList();
        var result = pipeline().process(docs);
        Assert.assertEquals(result.types().size(),3);
        Assert.assertEquals(result.types().stream().map(t -> t.identity()).distinct().count(),3L);
        var key = result.identityKeys().values().stream().filter(k -> k.schemaIdentity().equals(a.schemaIdentityKey())).findFirst().orElseThrow();
        Assert.assertEquals(result.resolver().resolveTypesIgnoringSchemaPathPrefix(key).size(),2);
    }

    @Test
    public void structuredMergerLinksRecursiveReferencesWithDifferentPointers() {
        var key = new SchemaKey("public",List.of("eu"),"example","2");
        var a = new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.JSONDEFS,"a.json",
                Map.of("$id","urn:a","$defs",Map.of("Node",Map.of("type","object","properties",
                        Map.of("next",Map.of("$ref","#/$defs/Node"))))),"","","",key);
        var b = new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.YAMLDEFS,"b.yaml",
                Map.of("$id","urn:b","definitions",Map.of("Node",Map.of("type","object","properties",
                        Map.of("next",Map.of("$ref","#/definitions/Node"))))),"","","",key);
        for (var docs : List.of(List.of(a,b),List.of(b,a))) {
            var result = pipeline().process(docs);
            Assert.assertEquals(result.types().size(),1);
            var root = result.types().getFirst();
            var group = (eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElementList)root.structure();
            var element = (eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElement)group.children().getFirst();
            var reference = (eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalType)element.structure();
            Assert.assertEquals(reference.targetIdentity(),root.identity());
            Assert.assertEquals(root.sourceBindings().size(),2);
        }
    }
    @Test
    public void selectedContractProjectionsPreserveCompleteIdentity() {
        var key = new AIcDefsCodegenCanonicalIdentityIndex.TypeKey(
                new SchemaKey("public", List.of("domain", "sub"), "Schema", "2"),
                List.of("Outer"), "Read");
        var java = new AIcDefsCodegenCanonicalSourceEmitter.Names(
                "demo.Read", null, null, "", "", key);
        var python = new AIcDefsCodegenCanonicalSourceEmitter.Names(
                null, "Read", "demo.read", "", "", key);
        var merged = AIcDefsCodegenCanonicalCompiler.mergeSelectedContract("source-alias", java, python);
        Assert.assertEquals(merged.javaType(), "demo.Read");
        Assert.assertEquals(merged.pythonType(), "Read");
        Assert.assertEquals(merged.pythonModule(), "demo.read");
        Assert.assertSame(merged.identity(), key);
        var differentKey = new AIcDefsCodegenCanonicalIdentityIndex.TypeKey(
                new SchemaKey("private", List.of("domain", "sub"), "Schema", "2"),
                List.of("Outer"), "Read");
        var conflicting = new AIcDefsCodegenCanonicalSourceEmitter.Names(
                null, "Read", "demo.read", "", "", differentKey);
        Assert.expectThrows(IllegalArgumentException.class, () ->
                AIcDefsCodegenCanonicalCompiler.mergeSelectedContract("source-alias", java, conflicting));
    }
    @Test
    public void externalSymbolUsesExactCanonicalIdentity() {
        var key = new AIcDefsCodegenCanonicalIdentityIndex.TypeKey(
                new SchemaKey("public", List.of("domain"), "parent", "2"), List.of(), "Parent");
        var other = new AIcDefsCodegenCanonicalIdentityIndex.TypeKey(
                new SchemaKey("private", List.of("domain"), "parent", "2"), List.of(), "Parent");
        var producer = new AIcDefsCodegenCanonicalSourceEmitter.Names(
                "producer.Read", "Read", "producer.read", "", "", key);
        var wrong = new AIcDefsCodegenCanonicalSourceEmitter.Names(
                "other.Read", "Read", "other.read", "", "", other);
        var contracts = Map.of("urn:producer", producer, "urn:consumer", wrong);
        Assert.assertSame(AIcDefsCodegenCanonicalSourceEmitter.resolveExternalContract(
                contracts, "urn:consumer", key), producer);
        Assert.assertNull(AIcDefsCodegenCanonicalSourceEmitter.resolveExternalContract(
                Map.of("urn:consumer", wrong), "urn:consumer", key));
    }
}
