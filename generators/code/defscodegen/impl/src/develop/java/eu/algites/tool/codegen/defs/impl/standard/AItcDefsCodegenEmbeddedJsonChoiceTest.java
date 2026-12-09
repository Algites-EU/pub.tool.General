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
                "Kind", "identifier", "Convention", "upper_camel"));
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
}
