package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.common.AIcCodegenNamingProfileResolver;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElement;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElementList;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalCollectionNode;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalType;
import eu.algites.tool.codegen.defs.model.AIngComposition_1;
import java.util.List;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** A repeated XML particle belongs to one selected CHOICE alternative. */
public final class AItcDefsCodegenXsdChoiceCollectionAlternativeTest {
    @DataProvider
    public Object[][] bounds() {
        return new Object[][] {{"3", 3}, {"unbounded", -1}};
    }

    @Test(dataProvider = "bounds")
    public void repeatedAlternativePreservesCollectionBounds(String aMaximum, int aBound) {
        var locSegment = Map.<String, Object>of("NameFragmentsSegmentValue", Map.of(
                "Kind", "variable", "Name", "identifier", "Convention", "upper_camel"));
        var locComposition = Map.<String, Object>of("Segments", List.of(locSegment));
        var locFrontend = new AIcDefsCodegenCanonicalSchemaFrontend(
                new AIcCodegenNamingProfileResolver.Profile("test", Map.of(),
                        Map.of("synthetic_choice_variant_type", "compose"), Map.of(),
                        Map.of(), 1, Map.of("compose", locComposition)));
        var locXsd = """
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
                  <xs:complexType name="Selection"><xs:choice>
                    <xs:element name="TechnologyKindId" type="xs:string" minOccurs="1" maxOccurs="%s"/>
                    <xs:element name="Other" type="xs:string"/>
                  </xs:choice></xs:complexType>
                </xs:schema>
                """.formatted(aMaximum);
        var locRoot = locFrontend.loadXsd(locXsd, "selection.xsd").stream()
                .filter(aType -> aType.name().equals("Selection")).findFirst().orElseThrow();
        var locChoice = (AIcDefsCanonicalElementList) locRoot.structure();
        Assert.assertEquals(locChoice.composition(), AIngComposition_1.CHOICE);
        Assert.assertEquals(locChoice.children().size(), 2);
        var locSelected = (AIcDefsCanonicalElement) locChoice.children().get(0);
        Assert.assertEquals(locSelected.minItemCount(), 0);
        Assert.assertEquals(locSelected.maxItemCount(), 1);
        var locPayload = (AIcDefsCanonicalElementList) ((AIcDefsCanonicalType) locSelected.structure()).structure();
        Assert.assertEquals(locPayload.children().size(), 1);
        var locField = (AIcDefsCanonicalElement) locPayload.children().get(0);
        var locList = (AIcDefsCanonicalCollectionNode) locField.structure();
        Assert.assertEquals(locField.name(), "TechnologyKindId");
        Assert.assertEquals(locList.minItemCount(), 1);
        Assert.assertEquals(locList.maxItemCount(), aBound);
        Assert.assertEquals(locField.xmlWire().localName(), "TechnologyKindId");
        Assert.assertEquals(((AIcDefsCanonicalElement) locChoice.children().get(1)).name(), "Other");
    }

    @Test
    public void repeatedParticleInsideSelectedSequence() {
        var locSegment = Map.<String, Object>of("NameFragmentsSegmentValue", Map.of(
                "Kind", "variable", "Name", "identifier", "Convention", "upper_camel"));
        var locComposition = Map.<String, Object>of("Segments", List.of(locSegment));
        var locFrontend = new AIcDefsCodegenCanonicalSchemaFrontend(
                new AIcCodegenNamingProfileResolver.Profile("test", Map.of(),
                        Map.of("synthetic_choice_variant_type", "compose", "synthetic_group_type", "compose"),
                        Map.of(), Map.of(), 1, Map.of("compose", locComposition)));
        var locRoot = locFrontend.loadXsd("""
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
                  <xs:complexType name="Selection"><xs:choice>
                    <xs:element name="Segments" type="xs:string" maxOccurs="unbounded"/>
                    <xs:sequence><xs:element name="Strategy" type="xs:string" minOccurs="0"/>
                      <xs:element name="Choice" type="xs:string" minOccurs="2" maxOccurs="unbounded"/>
                    </xs:sequence>
                  </xs:choice></xs:complexType>
                </xs:schema>
                """, "selection.xsd").stream().filter(aType -> aType.name().equals("Selection")).findFirst().orElseThrow();
        var locChoice = (AIcDefsCanonicalElementList) locRoot.structure();
        var locSelected = (AIcDefsCanonicalElement) locChoice.children().get(1);
        var locPayload = (AIcDefsCanonicalElementList) ((AIcDefsCanonicalType) locSelected.structure()).structure();
        var locFields = locPayload;
        var locStrategy = (AIcDefsCanonicalElement) locFields.children().get(0);
        var locItemsField = (AIcDefsCanonicalElement) locFields.children().get(1);
        var locItems = (AIcDefsCanonicalCollectionNode) locItemsField.structure();
        Assert.assertEquals(locStrategy.name(), "Strategy");
        Assert.assertEquals(locStrategy.minItemCount(), 0);
        Assert.assertEquals(locItemsField.name(), "Choice");
        Assert.assertEquals(locItems.minItemCount(), 2);
        Assert.assertEquals(locItems.maxItemCount(), -1);
        Assert.assertEquals(locItemsField.xmlWire().localName(), "Choice");
    }
}
