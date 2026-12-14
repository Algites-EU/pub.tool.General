package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.common.AIcCodegenNamingProfileResolver;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElement;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElementList;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalList;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalType;
import eu.algites.tool.codegen.defs.model.AIngComposition_1;
import java.util.List;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** An explicit XML wrapper is a list alias, not a DataObject. */
public final class AItcDefsCodegenXsdCollectionWrapperTest {
    @Test
    public void wrapperProjectsToBoundedList() {
        var locSegment = Map.<String, Object>of("NameFragmentsSegmentValue", Map.of(
                "Kind", "identifier", "Convention", "upper_camel_case_1"));
        var locComposition = Map.<String, Object>of("Segments", List.of(locSegment));
        var locFrontend = new AIcDefsCodegenCanonicalSchemaFrontend(
                new AIcCodegenNamingProfileResolver.Profile("test", Map.of(),
                        Map.of("synthetic_choice_variant_type", "compose"), Map.of(),
                        Map.of(), 1, Map.of("compose", locComposition)));
        var locXsd = """
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
                  xmlns:d="https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/tool/codegen/defs/xmlmetadef/annotations/collection-annotations_1.xmlmetadef.xsd">
                  <xs:complexType name="Ids"><xs:annotation><xs:appinfo>
                    <d:x-algites-defscodegen-collection-wrapper>true</d:x-algites-defscodegen-collection-wrapper>
                  </xs:appinfo></xs:annotation><xs:sequence>
                    <xs:element name="Item" type="xs:string" minOccurs="0" maxOccurs="3"/>
                  </xs:sequence></xs:complexType>
                </xs:schema>
                """;
        var locType = locFrontend.loadXsd(locXsd, "wrapper.xsd").get(0);
        var locList = (AIcDefsCanonicalList) locType.structure();
        Assert.assertEquals(locList.minItemCount(), 0);
        Assert.assertEquals(locList.maxItemCount(), 3);
        Assert.assertEquals(locList.xmlWire().localName(), "Item");
        Assert.assertEquals(locList.xmlWire().namespaceUri(), "");
        var locOrdinary = locFrontend.loadXsd(
                locXsd.replace(">true</d:", ">false</d:"), "ordinary.xsd").get(0);
        Assert.assertTrue(locOrdinary.structure() instanceof AIcDefsCanonicalElementList);
        Assert.expectThrows(IllegalArgumentException.class, () -> locFrontend.loadXsd(
                locXsd.replace(">true</d:", "><d:unknown/>true</d:"), "nested-marker.xsd"));
        Assert.expectThrows(IllegalArgumentException.class, () -> locFrontend.loadXsd(
                locXsd.replace("</xs:sequence>", "<xs:element name='Other' type='xs:string'/></xs:sequence>"),
                "invalid.xsd"));
    }
}
