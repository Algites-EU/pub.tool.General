package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.common.AIcCodegenNamingProfileResolver;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElement;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElementList;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalType;
import eu.algites.tool.codegen.defs.model.AIngComposition_1;
import eu.algites.tool.codegen.defs.model.AIngElementKind_1;
import eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1;
import eu.algites.tool.codegen.defs.model.AIngDefinitionOrigin_1;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Tests explicit, transparent sibling CHOICE groups in JSONDEFS and YAMLDEFS. */
public final class AItcDefsCodegenEmbeddedJsonChoiceTest {
    private static final String CHOICE = "x-algites-defscodegen-choice";

    private static AIcDefsCodegenCanonicalSchemaFrontend frontend() {
        var locSegment = Map.<String, Object>of("NameFragmentsSegmentValue", Map.of(
                "Kind", "variable", "Name", "identifier", "Convention", "upper_camel"));
        var locComposition = Map.<String, Object>of("Segments", List.of(locSegment));
        return new AIcDefsCodegenCanonicalSchemaFrontend(
                new AIcCodegenNamingProfileResolver.Profile("test", Map.of(),
                        Map.of("synthetic_property_type", "compose", "synthetic_group_type", "compose",
                                "synthetic_choice_variant_type", "compose"), Map.of(),
                        Map.of("data_source_schema_url", "$schema"), 1,
                        Map.of("compose", locComposition)));
    }

    private static Map<String, Object> schema(Object aMarker) {
        var locProperties = new LinkedHashMap<String, Object>();
        locProperties.put("Version", Map.of("type", "string"));
        locProperties.put("TechnologyKinds", Map.of("type", "object", "properties",
                Map.of("Value", Map.of("type", "string"))));
        locProperties.put("TechnologyKindIds", Map.of("type", "array", "items", Map.of("type", "string")));
        locProperties.put("Extra", Map.of("type", "integer"));
        return new LinkedHashMap<>(Map.of("type", "object", "properties", locProperties,
                CHOICE, aMarker));
    }

    @Test
    public void siblingAlternativesAreOneOptionalEmbeddedChoice() {
        for (var locKind : List.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS)) {
            var locRoot = frontend().loadJsonOrYaml(schema(Map.of("Selection",
                    List.of("TechnologyKinds", "TechnologyKindIds"))), "artifact.schema.json", locKind);
            var locObject = (AIcDefsCanonicalElementList) locRoot.structure();
            Assert.assertEquals(locObject.composition(), AIngComposition_1.SEQUENCE);
            Assert.assertEquals(locObject.children().stream().map(locField ->
                    ((AIcDefsCanonicalElement) locField).name()).toList(), List.of("Version", "Selection", "Extra"));
            var locGroup = (AIcDefsCanonicalElement) locObject.children().get(1);
            Assert.assertEquals(locGroup.elementKind(), AIngElementKind_1.EMBEDDED);
            Assert.assertEquals(locGroup.minItemCount(), 0);
            Assert.assertEquals(locGroup.maxItemCount(), 1);
            var locGroupType = (AIcDefsCanonicalType) locGroup.structure();
            Assert.assertEquals(locGroupType.name(), "Selection");
            Assert.assertEquals(locGroupType.origin(), AIngDefinitionOrigin_1.NATIVE_DECLARATION);
            var locChoice = (AIcDefsCanonicalElementList) locGroupType.structure();
            Assert.assertEquals(locChoice.composition(), AIngComposition_1.CHOICE);
            Assert.assertEquals(locChoice.children().size(), 2);
            for (var locChild : locChoice.children()) {
                var locVariant = (AIcDefsCanonicalElement) locChild;
                var locPayload = (AIcDefsCanonicalElementList) ((AIcDefsCanonicalType) locVariant.structure()).structure();
                Assert.assertEquals(locPayload.children().size(), 1);
                var locField = (AIcDefsCanonicalElement) locPayload.children().get(0);
                Assert.assertEquals(locField.name(), locVariant.name());
                Assert.assertEquals(locField.minItemCount(), 1);
            }
        }
    }

    @Test
    public void invalidGroupsAreRejected() {
        for (Object locMarker : List.of(Map.of(), Map.of("Version", List.of("TechnologyKinds", "TechnologyKindIds")),
                Map.of("Selection", List.of("TechnologyKinds")),
                Map.of("Selection", List.of("TechnologyKinds", "TechnologyKinds")),
                Map.of("Selection", List.of("TechnologyKinds", "Missing")),
                Map.of("Selection", List.of("TechnologyKinds", "TechnologyKindIds"),
                        "Other", List.of("Version", "TechnologyKindIds")))) {
            Assert.expectThrows(IllegalArgumentException.class, () -> frontend().loadJsonOrYaml(
                    schema(locMarker), "invalid.schema.json", AIngSourceInputKind_1.JSONDEFS));
        }
    }

    @Test
    public void requiredAlternativeIsRejected() {
        var locSchema = schema(Map.of("Selection", List.of("TechnologyKinds", "TechnologyKindIds")));
        locSchema.put("required", List.of("TechnologyKinds"));
        Assert.expectThrows(IllegalArgumentException.class, () -> frontend().loadJsonOrYaml(
                locSchema, "invalid.schema.json", AIngSourceInputKind_1.JSONDEFS));
    }

    @Test
    public void groupsAreIndependent() {
        var locRoot = frontend().loadJsonOrYaml(schema(Map.of("Selection", List.of("TechnologyKinds", "TechnologyKindIds"),
                "OtherSelection", List.of("Version", "Extra"))), "artifact.schema.json", AIngSourceInputKind_1.YAMLDEFS);
        var locObject = (AIcDefsCanonicalElementList) locRoot.structure();
        Assert.assertEquals(locObject.children().stream().map(locField ->
                ((AIcDefsCanonicalElement) locField).name()).toList(), List.of("OtherSelection", "Selection"));
        Assert.assertTrue(locObject.children().stream().allMatch(locField ->
                ((AIcDefsCanonicalElement) locField).elementKind() == AIngElementKind_1.EMBEDDED));
    }
    @Test
    public void choiceCardinalityIsOnUseNotOnVariant() {
        for (int[] bounds : List.of(new int[]{0, 0}, new int[]{0, 1}, new int[]{1, 1},
                new int[]{2, 2}, new int[]{2, 5}, new int[]{0, -1}, new int[]{3, -1})) {
            int min = bounds[0], max = bounds[1];
            String xsd = """
                    <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
                      <xs:complexType name="Test"><xs:sequence>
                        <xs:choice minOccurs="%d" maxOccurs="%s">
                          <xs:element name="A" type="xs:string"/>
                          <xs:element name="B" type="xs:integer" nillable="true"/>
                        </xs:choice>
                      </xs:sequence></xs:complexType>
                    </xs:schema>
                    """.formatted(min, max == -1 ? "unbounded" : Integer.toString(max));
            var root = frontend().loadXsd(xsd, "test.xsd").get(0);
            assertChoiceBounds(root, min, max);
            for (var kind : List.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS)) {
                Map<String, Object> alternatives = new LinkedHashMap<>();
                alternatives.put("A", Map.of("type", "string"));
                alternatives.put("B", Map.of("type", List.of("integer", "null")));
                Map<String, Object> schema = new LinkedHashMap<>();
                schema.put("type", "object");
                if (max == 1) {
                    schema.put("properties", alternatives);
                    schema.put(CHOICE, Map.of("Choice1", Map.of("Alternatives", List.of("A", "B"), "MinOccurs", min)));
                } else {
                    Map<String, Object> array = new LinkedHashMap<>();
                    array.put("type", "array");
                    array.put("minItems", min);
                    if (max != -1) array.put("maxItems", max);
                    array.put("items", Map.of("type", "object", "properties", alternatives, CHOICE, true,
                            "minProperties", 1, "maxProperties", 1, "additionalProperties", false));
                    schema.put("properties", Map.of("Choice1", array));
                    if (min > 0) schema.put("required", List.of("Choice1"));
                }
                assertChoiceBounds(frontend().loadJsonOrYaml(schema, "test.schema.json", kind), min, max);
                if (max != 1 && min > 0) {
                    schema.remove("required");
                    var locOptional = frontend().loadJsonOrYaml(schema, "test.schema.json", kind);
                    var locField = (AIcDefsCanonicalElement) ((AIcDefsCanonicalElementList) locOptional.structure()).children().get(0);
                    Assert.assertEquals(locField.minItemCount(), 0);
                    Assert.assertEquals(locField.maxItemCount(), 1);
                    var locCollection = (eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalCollectionNode) locField.structure();
                    Assert.assertEquals(locCollection.minItemCount(), min);
                    Assert.assertEquals(locCollection.maxItemCount(), max);
                }
            }
        }
    }

    private static void assertChoiceBounds(AIcDefsCanonicalType root, int min, int max) {
        var field = ((AIcDefsCanonicalElementList) root.structure()).children().get(0);
        if (max == 1) {
            var element = (AIcDefsCanonicalElement) field;
            Assert.assertEquals(element.minItemCount(), min);
            Assert.assertEquals(element.maxItemCount(), max);
            assertUnitChoice((AIcDefsCanonicalType) element.structure());
        } else {
            var locElement = (AIcDefsCanonicalElement) field;
            Assert.assertEquals(locElement.minItemCount(), min > 0 ? 1 : 0);
            Assert.assertEquals(locElement.maxItemCount(), 1);
            var list = (eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalCollectionNode) locElement.structure();
            Assert.assertEquals(list.minItemCount(), min);
            Assert.assertEquals(list.maxItemCount(), max);
            assertUnitChoice((AIcDefsCanonicalType) list.item());
        }
    }


    private static void assertUnitChoice(AIcDefsCanonicalType type) {
        var choice = (AIcDefsCanonicalElementList) type.structure();
        Assert.assertEquals(choice.composition(), AIngComposition_1.CHOICE);
        Assert.assertEquals(choice.minItemCount(), 1);
        Assert.assertEquals(choice.maxItemCount(), 1);
        Assert.assertEquals(choice.children().size(), 2);
    }

    private static final String EMBEDDED = "x-algites-defscodegen-embedded-with-semantic-field-name";

    private static Map<String, Object> referenceChoiceSchema() {
        return Map.of("type", "object", "properties", Map.of("Id", Map.of("type", "string")),
                "required", List.of("Id"), "$defs", Map.of(
                        "SegmentsPayload", Map.of("type", "object", "properties", Map.of(
                                "Segments", Map.of("type", "array", "minItems", 1, "items", Map.of("type", "string"))),
                                "required", List.of("Segments")),
                        "ChoicePayload", Map.of("type", "object", "properties", Map.of(
                                "ChoiceResolutionKind", Map.of("type", "string"),
                                "Choice", Map.of("type", "array", "minItems", 2, "items", Map.of("type", "string"))),
                                "required", List.of("Choice"))),
                "oneOf", List.of(Map.of("$ref", "#/$defs/SegmentsPayload", EMBEDDED, "Segments"),
                        Map.of("$ref", "#/$defs/ChoicePayload", EMBEDDED, "Choice")),
                CHOICE, Map.of("Content", Map.of("Alternatives", List.of("Segments", "Choice"), "MinOccurs", 1)));
    }

    @Test
    public void embeddedReferenceIsCompositionNotInheritance() {
        for (var locKind : List.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS)) {
            var locRoot = frontend().loadJsonOrYaml(Map.of("type", "object", "properties", Map.of(
                    "Name", Map.of("type", "string")), "$defs", Map.of("Address", Map.of("type", "object",
                    "properties", Map.of("City", Map.of("type", "string")))), "allOf", List.of(
                    Map.of("$ref", "#/$defs/Address", EMBEDDED, "Location"))), "person.schema.json", locKind);
            Assert.assertTrue(locRoot.inheritedFromTypes().isEmpty());
            var locField = (AIcDefsCanonicalElement) ((AIcDefsCanonicalElementList) locRoot.structure()).children().get(1);
            Assert.assertEquals(locField.name(), "Location");
            Assert.assertEquals(locField.elementKind(), AIngElementKind_1.EMBEDDED);
            Assert.assertEquals(((AIcDefsCanonicalType) locField.structure()).identity(), "#/$defs/Address");
            Assert.assertEquals(locField.minItemCount(), 1);
            Assert.assertEquals(locField.maxItemCount(), 1);
        }
    }

    @Test
    public void embeddedChoiceVariantHasDirectFields() {
        for (var locKind : List.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS)) {
            var locRoot = frontend().loadJsonOrYaml(referenceChoiceSchema(), "composition.schema.json", locKind);
            var locGroup = (AIcDefsCanonicalElement) ((AIcDefsCanonicalElementList) locRoot.structure()).children().get(1);
            Assert.assertEquals(locGroup.name(), "Content");
            Assert.assertEquals(locGroup.minItemCount(), 1);
            var locChoice = (AIcDefsCanonicalElementList) ((AIcDefsCanonicalType) locGroup.structure()).structure();
            Assert.assertEquals(locChoice.composition(), AIngComposition_1.CHOICE);
            var locVariant = (AIcDefsCanonicalElement) locChoice.children().get(1);
            var locPayload = (AIcDefsCanonicalElementList) ((AIcDefsCanonicalType) locVariant.structure()).structure();
            var locFields = locPayload.children().stream().map(aField -> (AIcDefsCanonicalElement) aField)
                    .collect(java.util.stream.Collectors.toMap(AIcDefsCanonicalElement::name, aField -> aField));
            Assert.assertEquals(locFields.keySet(), java.util.Set.of("ChoiceResolutionKind", "Choice"));
            Assert.assertEquals(locFields.get("ChoiceResolutionKind").minItemCount(), 0);
            Assert.assertEquals(locFields.get("Choice").minItemCount(), 1);
        }
    }

    @Test
    public void embeddedNameMustBeAStringAndStructurallyClaimed() {
        var locSchema = new LinkedHashMap<>(referenceChoiceSchema());
        locSchema.put("oneOf", List.of(Map.of("$ref", "#/$defs/SegmentsPayload", EMBEDDED, true),
                Map.of("$ref", "#/$defs/ChoicePayload", EMBEDDED, "Choice")));
        Assert.expectThrows(IllegalArgumentException.class, () -> frontend().loadJsonOrYaml(locSchema,
                "composition.schema.json", AIngSourceInputKind_1.JSONDEFS));
        var locUnclaimed = new LinkedHashMap<>(referenceChoiceSchema());
        locUnclaimed.remove(CHOICE);
        Assert.expectThrows(IllegalArgumentException.class, () -> frontend().loadJsonOrYaml(locUnclaimed,
                "composition.schema.json", AIngSourceInputKind_1.JSONDEFS));
    }

    @Test
    public void namedXmlSequenceChoiceHasDirectFields() {
        var locNodes = frontend().loadXsd("""
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
                  <xs:group name="Choice"><xs:sequence>
                    <xs:element name="ChoiceResolutionKind" type="xs:string" minOccurs="0"/>
                    <xs:element name="Choice" type="xs:string" minOccurs="2" maxOccurs="unbounded"/>
                  </xs:sequence></xs:group>
                  <xs:group name="Content"><xs:choice>
                    <xs:element name="Segments" type="xs:string" maxOccurs="unbounded"/>
                    <xs:group ref="Choice"/>
                  </xs:choice></xs:group>
                </xs:schema>
                """, "choice.xsd");
        var locRoot = locNodes.stream().filter(aNode -> aNode.name().equals("Content")).findFirst().orElseThrow();
        var locChoice = (AIcDefsCanonicalElementList) locRoot.structure();
        var locVariant = (AIcDefsCanonicalElement) locChoice.children().get(1);
        var locFields = ((AIcDefsCanonicalElementList) ((AIcDefsCanonicalType) locVariant.structure()).structure()).children();
        var locKind = (AIcDefsCanonicalElement) locFields.get(0);
        var locOptionsField = (AIcDefsCanonicalElement) locFields.get(1);
        var locOptions = (eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalCollectionNode) locOptionsField.structure();
        Assert.assertEquals(locKind.name(), "ChoiceResolutionKind");
        Assert.assertEquals(locKind.minItemCount(), 0);
        Assert.assertEquals(locKind.maxItemCount(), 1);
        Assert.assertEquals(locOptionsField.name(), "Choice");
        Assert.assertEquals(locOptionsField.minItemCount(), 1);
        Assert.assertEquals(locOptionsField.maxItemCount(), 1);
        Assert.assertEquals(locOptions.minItemCount(), 2);
        Assert.assertEquals(locOptions.maxItemCount(), -1);
    }
}
