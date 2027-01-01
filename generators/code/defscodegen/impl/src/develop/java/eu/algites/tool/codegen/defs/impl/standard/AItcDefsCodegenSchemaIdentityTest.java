package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.lib.naming.convention.AIiNameConventionCatalog;
import eu.algites.lib.naming.convention.AIcdNameConventionProviderResolutionContext;
import eu.algites.lib.naming.convention.AIiNameConventionCatalogProviderFactory;
import eu.algites.lib.factory.cpdiscovery.AIsCategoryProviderDiscovery;

import static eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.declarationKeys;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey;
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
                var locCatalog = namingCatalog(locStem + "s", "algites", null);
                Assert.assertEquals(AIcDefsCodegenSchemaIdentity.extract(locKind, locContent, "example", locCatalog,
                        "algites-" + locStem + "-schema-versioned-identity_1"),
                        new SchemaKey(locDomain, List.of("eu", "algites"), "example", "2"));
                var locFrontend = new AIcDefsCodegenCanonicalSchemaFrontend(locNaming);
                @SuppressWarnings("unchecked")
                var locRoot = locXml ? locFrontend.loadXsd((String) locContent, "example.xsd").get(0)
                        : locFrontend.loadJsonOrYaml((Map<String,Object>) locContent, "example.json", locKind);
                Assert.assertEquals(locRoot.sourceBindings().get(locKind).get(0).schemaId(), locId);
                var locPayload = AIcDefsCodegenCanonicalContractPayload.emit(List.of(locRoot), declarationKeys(List.of(locRoot), Map.of(locXml ? "example.xsd" : "example.json", new SchemaKey(locDomain, List.of("eu", "algites"), "example", "2"))));
                Assert.assertTrue(locPayload.toString().contains("schema_id=" + locId));
            }
        }
    }

    @Test
    public void algitesLocationConventionRejectsLocalAndAcceptsPublishedSources() throws Exception {
        for (var locKind : AIngSourceInputKind_1.values()) {
            String locFamily = locKind.name().toLowerCase(java.util.Locale.ROOT);
            String locStem = locFamily.substring(0, locFamily.length() - 1);
            boolean locXml = locKind == AIngSourceInputKind_1.XMLDEFS;
            String locSuffix = locXml ? ".xsd" : "." + locStem + ".schema.json";
            String locLocal = "artifact/src/product/" + locFamily + "/eu/example/model_2" + locSuffix;
            String locPublished = "https://defs.dev.algites.eu/api/" + locFamily + "/eu/example/model_2" + locSuffix;
            Object locContent = locXml ? "<schema/>" : Map.of();
            var locCatalog = namingCatalog(locStem + "s", "algites", null);
            String locProfile = "algites-" + locStem + "-schema-versioned-source-location-identity_1";
            Assert.expectThrows(IllegalArgumentException.class, () -> AIcDefsCodegenSchemaIdentity.extract(
                    locKind, locContent, locLocal, locCatalog, null, locLocal, locProfile));
            var locPublishedKey = AIcDefsCodegenSchemaIdentity.extract(locKind, locContent, locLocal,
                    locCatalog, null, locPublished, locProfile);
            Assert.assertEquals(locPublishedKey, new SchemaKey("defs.dev.algites.eu", List.of("eu", "example"), "model", "2"));
            Assert.assertEquals(locPublishedKey.schemaPathPrefix(), "defs.dev.algites.eu");
        }
    }

    @Test
    public void identifierPriorityAndLocationFallback() {
        String locProfile = AIcDefsCodegenSchemaIdentity.STANDARD_PROFILE;
        String locLocation = "https://example.org/a/model_2";
        for (var locKind : AIngSourceInputKind_1.values()) {
            boolean locXml = locKind == AIngSourceInputKind_1.XMLDEFS;
            Object locContent = locXml ? "<schema targetNamespace='urn:a:model'/>" : Map.of("$id", "urn:a:model");
            Object locAbsent = locXml ? "<schema/>" : Map.of();
            Assert.assertNull(AIcDefsCodegenSchemaIdentity.extract(locKind, locContent,
                    "source", null, locProfile, locLocation, locProfile).schemaVersion());
            Assert.assertEquals(AIcDefsCodegenSchemaIdentity.extract(locKind, locAbsent,
                    "source", null, locProfile, locLocation, locProfile).schemaVersion(), "2");
            Assert.assertEquals(AIcDefsCodegenSchemaIdentity.extract(locKind, locContent,
                    "source", null, null, locLocation, locProfile).schemaVersion(), "2");
        }
    }

    @Test
    public void xmlMetadataLocationIsIndependentOfIdentifierAndRetrieval() {
        String locNamespace = "https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/lib/common/defs/vocabulary_1.xmlmetadef.xsd";
        String locUrl = "https://example.org/a/model_2";
        String locMarker = "<m:x-algites-schema-source-location>" + locUrl + "</m:x-algites-schema-source-location>";
        String locStart = "<xs:schema xmlns:xs='http://www.w3.org/2001/XMLSchema' xmlns:m='" + locNamespace
                + "' targetNamespace='urn:a:model'>";
        String locXml = locStart + "<xs:annotation><xs:appinfo>" + locMarker + "</xs:appinfo></xs:annotation></xs:schema>";
        String locNested = locStart + "<xs:complexType name='Example'><xs:annotation><xs:appinfo>"
                + locMarker + "</xs:appinfo></xs:annotation></xs:complexType></xs:schema>";
        String locProfile = AIcDefsCodegenSchemaIdentity.STANDARD_PROFILE;
        Assert.assertEquals(AIcDefsCodegenSchemaIdentity.declaredSchemaId(AIngSourceInputKind_1.XMLDEFS, locXml), "urn:a:model");
        Assert.assertEquals(AIcDefsCodegenSchemaIdentity.declaredXmlSchemaSourceLocation(locXml), locUrl);
        Assert.assertNull(AIcDefsCodegenSchemaIdentity.declaredXmlSchemaSourceLocation(locNested));
        Assert.assertNull(AIcDefsCodegenSchemaIdentity.declaredXmlSchemaSourceLocation(locXml.replace(locNamespace, "urn:other")));
        Assert.assertEquals(AIcDefsCodegenSchemaIdentity.extract(AIngSourceInputKind_1.XMLDEFS, locXml,
                "local.xsd", null, null, "https://mirror.example.org/model_9", locProfile).schemaVersion(), "2");
        Assert.assertNull(AIcDefsCodegenSchemaIdentity.extract(AIngSourceInputKind_1.XMLDEFS, locXml,
                "local.xsd", null, locProfile, locUrl, locProfile).schemaVersion());
        for (String locInvalid : List.of(locXml.replace(locMarker, locMarker + locMarker),
                locXml.replace(locUrl, "relative.xsd"), locXml.replace(locUrl, locUrl + "#type"),
                locXml.replace(locUrl, "<m:nested/>"))) {
            Assert.expectThrows(IllegalArgumentException.class, () -> AIcDefsCodegenSchemaIdentity.declaredXmlSchemaSourceLocation(locInvalid));
        }
    }

    @Test
    public void jsonAndYamlMetadataLocationIsIndependentOfIdentifier() {
        String locProfile = AIcDefsCodegenSchemaIdentity.STANDARD_PROFILE;
        String locUrl = "https://example.org/a/model_2";
        for (var locKind : List.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS)) {
            var locContent = Map.of("$id", "urn:a:model", "x-algites-schema-source-location", locUrl, "type", "string");
            Assert.assertEquals(AIcDefsCodegenSchemaIdentity.declaredSchemaSourceLocation(locKind, locContent), locUrl);
            Assert.assertEquals(AIcDefsCodegenSchemaIdentity.extract(locKind, locContent, "local.json",
                    null, null, "https://mirror.example.org/model_9", locProfile).schemaVersion(), "2");
            Assert.assertNull(AIcDefsCodegenSchemaIdentity.extract(locKind, locContent, "local.json",
                    null, locProfile, locUrl, locProfile).schemaVersion());
            Assert.assertTrue(AIcDefsCodegenCanonicalSchemaFrontend.isPlainScalarSchema(
                    new java.util.LinkedHashMap<String,Object>(locContent)));
            for (Object locInvalid : List.of("relative.json", locUrl + "#type", 42, "")) {
                Assert.expectThrows(IllegalArgumentException.class, () -> AIcDefsCodegenSchemaIdentity.declaredSchemaSourceLocation(
                        locKind, Map.of("x-algites-schema-source-location", locInvalid)));
            }
        }
    }

    private static AIcdDefsCodegenSourceDocument document(AIngSourceInputKind_1 aKind,
            String aResource, String aUri, SchemaKey aKey, String aType) {
        return new AIcdDefsCodegenSourceDocument(aKind,aResource,
                Map.of("$id",aUri,"type","object","required",List.of("Value"),
                        "properties",Map.of("Value",Map.of("type",aType))),
                "Example","",aKey);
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
                + "</xs:sequence></xs:complexType></xs:schema>","","",key);
        for (var docs : List.of(List.of(a,b,c),List.of(c,b,a))) {
            var result = pipeline().process(docs);
            Assert.assertEquals(result.types().size(),1);
            var root = result.types().get(0);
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
                    doc.rootName(),doc.semanticFolderPath(),doc.schemaIdentityKey());
        }).toList();
        Assert.expectThrows(IllegalArgumentException.class, () -> pipeline().process(docs));
        var locUnknown = new AIcdDefsCodegenSourceDocument(b.kind(), b.resource(), b.content(),
                b.rootName(), b.semanticFolderPath(),
                new SchemaKey(null, List.of("eu"), "example", null));
        for (var locDocs : List.of(List.of(a, locUnknown, c), List.of(locUnknown, a, c))) {
            var locResult = pipeline().process(locDocs);
            Assert.assertEquals(locResult.types().size(), 2);
            Assert.assertTrue(locResult.identityKeys().values().stream()
                    .allMatch(aKey -> "public".equals(aKey.schemaIdentity().schemaPathPrefix())));
        }
    }

    @Test
    public void structuredMergerLinksRecursiveReferencesWithDifferentPointers() {
        var key = new SchemaKey("public",List.of("eu"),"example","2");
        var a = new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.JSONDEFS,"a.json",
                Map.of("$id","urn:a","$defs",Map.of("Node",Map.of("type","object","properties",
                        Map.of("next",Map.of("$ref","#/$defs/Node"))))),"","",key);
        var b = new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.YAMLDEFS,"b.yaml",
                Map.of("$id","urn:b","definitions",Map.of("Node",Map.of("type","object","properties",
                        Map.of("next",Map.of("$ref","#/definitions/Node"))))),"","",key);
        for (var docs : List.of(List.of(a,b),List.of(b,a))) {
            var result = pipeline().process(docs);
            Assert.assertEquals(result.types().size(),1);
            var root = result.types().get(0);
            var group = (eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElementList)root.structure();
            var element = (eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElement)group.children().get(0);
            var reference = (eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalType)element.structure();
            Assert.assertEquals(reference.targetIdentity(),root.identity());
            var locKey = new AIcDefsCodegenCanonicalIdentityIndex.TypeKey(key,List.of(),"Node");
            Assert.assertEquals(root.canonicalIdentity(),locKey);
            Assert.assertEquals(reference.canonicalTargetIdentity(),locKey);
            Assert.assertEquals(root.sourceBindings().size(),2);
        }
    }
    @Test
    public void selectedContractProjectionsPreserveCompleteIdentity() {
        var key = new AIcDefsCodegenCanonicalIdentityIndex.TypeKey(
                new SchemaKey("public", List.of("domain", "sub"), "Schema", "2"),
                List.of("Outer"), "Read");
        var java = new AIcDefsCodegenCanonicalSourceEmitter.Names("demo.Read", "", "", key);
        var locDuplicate = new AIcDefsCodegenCanonicalSourceEmitter.Names("demo.Read", "", "", key);
        var merged = AIcDefsCodegenCanonicalCompiler.mergeSelectedContract("source-alias", java, locDuplicate);
        Assert.assertEquals(merged.javaType(), "demo.Read");
        Assert.assertSame(merged.identity(), key);
        var differentKey = new AIcDefsCodegenCanonicalIdentityIndex.TypeKey(
                new SchemaKey("private", List.of("domain", "sub"), "Schema", "2"),
                List.of("Outer"), "Read");
        var conflicting = new AIcDefsCodegenCanonicalSourceEmitter.Names("demo.Read", "", "", differentKey);
        Assert.expectThrows(IllegalArgumentException.class, () ->
                AIcDefsCodegenCanonicalCompiler.mergeSelectedContract("source-alias", java, conflicting));
    }
    @Test
    public void externalSymbolUsesExactCanonicalIdentity() {
        var key = new AIcDefsCodegenCanonicalIdentityIndex.TypeKey(
                new SchemaKey("public", List.of("domain"), "parent", "2"), List.of(), "Parent");
        var other = new AIcDefsCodegenCanonicalIdentityIndex.TypeKey(
                new SchemaKey("private", List.of("domain"), "parent", "2"), List.of(), "Parent");
        var producer = new AIcDefsCodegenCanonicalSourceEmitter.Names("producer.Read", "", "", key);
        var wrong = new AIcDefsCodegenCanonicalSourceEmitter.Names("other.Read", "", "", other);
        var contracts = Map.of("urn:producer", producer, "urn:consumer", wrong);
        Assert.expectThrows(IllegalArgumentException.class, () ->
                AIcDefsCodegenCanonicalSourceEmitter.resolveExternalContract(contracts, "urn:consumer", key));
        Assert.expectThrows(IllegalArgumentException.class, () ->
                AIcDefsCodegenCanonicalSourceEmitter.resolveExternalContract(Map.of("urn:consumer", wrong), "urn:consumer", key));
    }
    @Test
    public void legacyIdentityMetadataCannotChangeDeclarationOrVersion() throws Exception {
        var locKind = AIngSourceInputKind_1.JSONDEFS;
        var locSource = Map.<String,Object>of("$id", "https://example.org/model_2",
                "x-algites-schema-id", "obsolete", "x-algites-schema-version", 99,
                "$defs", Map.of("Node", Map.of("type", "object", "x-algites-schema-id", "wrong",
                        "properties", Map.of("next", Map.of("$ref", "#/$defs/Node")))));
        var locDocument = new AIcdDefsCodegenSourceDocument(locKind, "local.json", locSource, "", "", null);
        Assert.assertEquals(locDocument.effectiveSchemaIdentity().schemaVersion(), "2");
        var locKey = locDocument.effectiveSchemaIdentity();
        Assert.assertEquals(locKey.schemaVersion(), "2");
        Assert.assertEquals(locKey.schemaName(), "model");
    }

    /** Resolves the explicitly selected test provider, including a custom source if supplied. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static AIiNameConventionCatalog<?> namingCatalog(String aCategory, String aProvider,
            AIcdNameConventionProviderResolutionContext aContext) {
        return (AIiNameConventionCatalog<?>) AIsCategoryProviderDiscovery.getRegistry().getInstance(
                (Class) AIiNameConventionCatalogProviderFactory.class, aCategory, aProvider, aContext);
    }
}
