package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.defs.impl.standard.model.*;
import eu.algites.tool.codegen.defs.model.*;
import eu.algites.tool.codegen.common.AIcCodegenNamingProfileResolver;
import eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1;
import java.util.List;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Regression guard against lossy JSONDEFS/YAMLDEFS/XMLDEFS source ingestion. */
public final class AItcDefsCodegenCanonicalLosslessTest {
    /**
     * Creates the minimum explicit Common naming profile for simple schema cases.
     * @return resolved naming profile
     */
    private static AIcCodegenNamingProfileResolver.Profile profile() {
        return new AIcCodegenNamingProfileResolver.Profile("test",
                Map.of("standard_getter", "unused", "standard_setter", "unused"),
                Map.of(), Map.of(), Map.of(), 1, Map.of());
    }

    /** Rejects validation rules absent from the current seven-kind contract. */
    @Test
    public void AIcJsonConstraintsMustNotBeSilentlyDiscarded() {
        for (var locKind : List.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS)) {
            var locFrontend = new AIcDefsCodegenCanonicalSchemaFrontend(profile());
            var locScalar = (AIcDefsCanonicalResolutionTerminalTypeNode) locFrontend.loadJsonOrYaml(
                    Map.of("type", "string", "minLength", 3, "pattern", "^[A-Z]+$"),
                    "facets.schema", locKind).structure();
            Assert.assertEquals(locScalar.minLength(), 3);
            Assert.assertEquals(locScalar.pattern(), "^[A-Z]+$");
            var locNumber = (AIcDefsCanonicalResolutionTerminalTypeNode) locFrontend.loadJsonOrYaml(
                    Map.of("type", "integer", "minimum", 0, "multipleOf", 2),
                    "number.schema", locKind).structure();
            Assert.assertEquals(locNumber.minimum(), "0");
            Assert.assertEquals(locNumber.multipleOf(), "2");
            for (var locKeyword : List.of("minimum", "multipleOf", "uniqueItems", "minProperties")) {
                Assert.expectThrows(UnsupportedOperationException.class, () -> locFrontend.loadJsonOrYaml(
                        Map.of("type", "string", locKeyword, locKeyword.equals("uniqueItems") ? true : 1),
                        "invalid.schema", locKind));
            }
        }
    }

    /** XSD list and wildcard semantics require explicit support. */
    @Test
    public void AIcUnsupportedXsdIsNotRewrittenToAny() {
        for (var fragment : List.of(
                "<xs:simpleType name='Tokens'><xs:list itemType='xs:string'/></xs:simpleType>",
                "<xs:complexType name='Any'><xs:sequence><xs:any/></xs:sequence></xs:complexType>",
                "<xs:complexType name='N'><xs:sequence><xs:element name='A' nillable='true' maxOccurs='unbounded' type='xs:string'/></xs:sequence></xs:complexType>")) {
            String xml = "<xs:schema xmlns:xs='http://www.w3.org/2001/XMLSchema'>"
                    + fragment + "</xs:schema>";
            boolean rejected = false;
            try {
                new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { }).process(List.of(
                        new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.XMLDEFS,
                                "invalid.xsd", xml)));
            } catch (IllegalArgumentException | UnsupportedOperationException expected) {
                rejected = true;
            }
            if (!rejected) Assert.fail("Unsupported XSD input cannot be widened to ANY");
        }
    }
    /** Document metadata conjuncts retain content inheritance without modifying the wire schema. */
    @Test
    public void AIcDocumentMetadataAllOfInheritance() {
        var locProfile = new AIcCodegenNamingProfileResolver.Profile("test",
                Map.of("standard_getter", "unused", "standard_setter", "unused"),
                Map.of("synthetic_property_type", "test-content"), Map.of(), Map.of("data_source_schema_url", "$schema"), 1,
                Map.of("test-content", Map.of("Segments", List.of(
                        Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "ownerType", "Regexp", ".+")),
                        Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "identifier", "Convention", "upper_camel_case_1"))))));
        var locFrontend = new AIcDefsCodegenCanonicalSchemaFrontend(locProfile);
        for (var locKind : List.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS)) {
            Map<String, Object> locMetadata = Map.of("type", "object", "properties",
                    Map.of("$schema", Map.of("type", "string")));
            Map<String, Object> locReference = Map.of("$ref", "#/$defs/Content");
            for (var locParts : List.of(List.of(locMetadata, locReference), List.of(locReference, locMetadata))) {
                Map<String, Object> locSource = Map.of("$defs", Map.of("Content",
                        Map.of("type", "object", "properties", Map.of("value", Map.of("type", "string")))),
                        "allOf", locParts, "unevaluatedProperties", false);
                var locTypes = locFrontend.loadJsonOrYamlTypes(locSource, "document.json", locKind);
                Assert.assertTrue(locTypes.get(0).structure() instanceof AIcDefsCanonicalElementList);
                Assert.assertTrue(((AIcDefsCanonicalElementList) locTypes.get(0).structure()).children().isEmpty());
                Assert.assertEquals(locTypes.get(0).inheritedFromTypes(), List.of("#/$defs/Content"));
                Assert.assertEquals(((AIcDefsCanonicalElementList) locTypes.get(1).structure()).children().size(), 1);
                Assert.assertEquals(locTypes.get(1).name(), "DocumentContent");
                Assert.assertEquals(locSource.get("allOf"), locParts);
                Map<String, Object> locNamed = Map.of("$defs", Map.of(
                        "Content", Map.of("type", "object", "properties",
                                Map.of("value", Map.of("type", "string"))),
                        "DocumentValueType", Map.of("$anchor", "EmbeddedContent",
                                "allOf", List.of(locReference), "unevaluatedProperties", false)),
                        "allOf", locParts, "unevaluatedProperties", false);
                var locNamedTypes = locFrontend.loadJsonOrYamlTypes(locNamed, "document.json", locKind);
                var locEmbedded = locNamedTypes.stream()
                        .filter(aType -> aType.name().equals("DocumentValueType")).findFirst().orElseThrow();
                Assert.assertEquals(locEmbedded.inheritedFromTypes(), List.of("#/$defs/Content"));
                Assert.assertTrue(((AIcDefsCanonicalElementList) locEmbedded.structure()).children().isEmpty());
            }
            for (Map<String, Object> locBad : List.<Map<String, Object>>of(
                    Map.of("type", "object", "properties", Map.of("business", Map.of("type", "string"))),
                    Map.of("type", "object", "properties", Map.of("$schema", Map.of("type", "string")),
                           "additionalProperties", false))) {
                Assert.expectThrows(UnsupportedOperationException.class, () -> locFrontend.loadJsonOrYaml(
                        Map.of("$defs", Map.of("Content", Map.of("type", "object")),
                               "allOf", List.of(locBad, locReference)), "document.json", locKind));
            }
            Assert.expectThrows(UnsupportedOperationException.class, () -> locFrontend.loadJsonOrYaml(
                    Map.of("$defs", Map.of("Content", Map.of("type", "string")),
                           "allOf", List.of(locMetadata, locReference)), "document.json", locKind));
        }
    }

    /** Nullability is independent of field presence, and propagated by all frontends. */
    @Test
    public void AIcNullableFields() {
        var frontend = new AIcDefsCodegenCanonicalSchemaFrontend(profile());
        for (var kind : List.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS)) {
            var properties = new java.util.LinkedHashMap<String,Object>();
            properties.put("nullable", Map.of("type", List.of("string", "null")));
            properties.put("strict", Map.of("type", "string"));
            properties.put("optional", Map.of("type", List.of("integer", "null")));
            properties.put("alternative", Map.of("anyOf", List.of(Map.of("type", "string"), Map.of("type", "null"))));
            properties.put("intersection", Map.of("allOf", List.of(Map.of("type", List.of("string", "null")), Map.of("type", "string"))));
            properties.put("negated", Map.of("type", List.of("string", "null"), "not", Map.of("type", "null")));
            properties.put("unknown", Map.of("type", List.of("string", "null"), "not", Map.of("$ref", "missing")));
            var root = frontend.loadJsonOrYaml(Map.of("type", "object", "properties", properties,
                    "required", List.of("nullable", "strict")), "schema.json", kind);
            var fields = ((AIcDefsCanonicalElementList) root.structure()).children();
            Assert.assertTrue(((AIcDefsCanonicalElement)fields.get(0)).isNullAllowed());
            Assert.assertFalse(((AIcDefsCanonicalElement)fields.get(1)).isNullAllowed());
            Assert.assertTrue(((AIcDefsCanonicalElement)fields.get(2)).isNullAllowed());
            Assert.assertTrue(((AIcDefsCanonicalElement)fields.get(3)).isNullAllowed());
            Assert.assertFalse(((AIcDefsCanonicalElement)fields.get(4)).isNullAllowed());
            Assert.assertFalse(((AIcDefsCanonicalElement)fields.get(5)).isNullAllowed());
            Assert.assertTrue(((AIcDefsCanonicalElement)fields.get(6)).isNullAllowed());
            Assert.assertEquals(((AIcDefsCanonicalElement)fields.get(0)).minItemCount(), 1);
            Assert.assertEquals(((AIcDefsCanonicalElement)fields.get(2)).minItemCount(), 0);
        }
        var root = frontend.loadXsd("<xs:schema xmlns:xs='http://www.w3.org/2001/XMLSchema'>"
                + "<xs:complexType name='Doc'><xs:sequence>"
                + "<xs:element name='A' type='xs:string' nillable='true'/>"
                + "<xs:element name='B' type='xs:string' nillable='0' minOccurs='0'/>"
                + "</xs:sequence></xs:complexType></xs:schema>", "source.xsd").get(0);
        var fields = ((AIcDefsCanonicalElementList) root.structure()).children();
        Assert.assertTrue(((AIcDefsCanonicalElement)fields.get(0)).isNullAllowed());
        Assert.assertFalse(((AIcDefsCanonicalElement)fields.get(1)).isNullAllowed());
    }
}
