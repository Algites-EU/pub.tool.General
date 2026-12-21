package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.common.AIcCodegenNamingProfileResolver;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElement;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElementList;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalType;
import eu.algites.tool.codegen.defs.model.AIngComposition_1;
import eu.algites.tool.codegen.defs.model.AIngElementKind_1;
import eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1;
import eu.algites.tool.codegen.defs.model.AIngTypeOrigin_1;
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
            Assert.assertEquals(locGroupType.origin(), AIngTypeOrigin_1.DECLARED);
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
            var list = (eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalCollectionNode) field;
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
}
