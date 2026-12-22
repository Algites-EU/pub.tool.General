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

/** An explicit XML wrapper is a list alias, not a DataObject. */
public final class AItcDefsCodegenXsdCollectionWrapperTest {
    @Test
    public void wrapperProjectsToBoundedList() {
        var locSegment = Map.<String, Object>of("NameFragmentsSegmentValue", Map.of(
                "Kind", "variable", "Name", "identifier", "Convention", "upper_camel_case_1"));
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
        var locList = (AIcDefsCanonicalCollectionNode) locType.structure();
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
    @DataProvider
    public Object[][] itemForms() {
        return new Object[][] {{"qualified", "urn:sample"}, {"unqualified", ""}};
    }

    /** The wrapper and its repeated items retain independent XML names and bounds. */
    @Test(dataProvider = "itemForms")
    public void explicitWrapperRetainsBothWireNames(String aForm, String aItemNamespace) {
        var locFrontend = new AIcDefsCodegenCanonicalSchemaFrontend(
                new AIcCodegenNamingProfileResolver.Profile("test", Map.of(), Map.of(), Map.of(), Map.of(), 1, Map.of()));
        var locXsd = """
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
                  xmlns:d="https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/tool/codegen/defs/xmlmetadef/annotations/collection-annotations_1.xmlmetadef.xsd"
                  targetNamespace="urn:sample" elementFormDefault="qualified">
                  <xs:complexType name="Selection"><xs:sequence>
                    <xs:element name="Ids" minOccurs="0"><xs:complexType>
                      <xs:annotation><xs:appinfo><d:x-algites-defscodegen-collection-wrapper>true</d:x-algites-defscodegen-collection-wrapper></xs:appinfo></xs:annotation>
                      <xs:sequence><xs:element name="Item" type="xs:string" form="%s" minOccurs="1" maxOccurs="3"/></xs:sequence>
                    </xs:complexType></xs:element>
                  </xs:sequence></xs:complexType>
                </xs:schema>
                """.formatted(aForm);
        var locType = locFrontend.loadXsd(locXsd, "wrapper.xsd").stream()
                .filter(aType -> aType.name().equals("Selection")).findFirst().orElseThrow();
        var locGroup = (AIcDefsCanonicalElementList) locType.structure();
        var locWrapper = (AIcDefsCanonicalElement) locGroup.children().get(0);
        var locCollection = (AIcDefsCanonicalCollectionNode) locWrapper.structure();
        Assert.assertEquals(locWrapper.name(), "Ids");
        Assert.assertEquals(locWrapper.xmlWire().localName(), "Ids");
        Assert.assertEquals(locWrapper.xmlWire().namespaceUri(), "urn:sample");
        Assert.assertEquals(locWrapper.minItemCount(), 0);
        Assert.assertEquals(locWrapper.maxItemCount(), 1);
        Assert.assertEquals(locCollection.xmlWire().localName(), "Item");
        Assert.assertEquals(locCollection.xmlWire().namespaceUri(), aItemNamespace);
        Assert.assertEquals(locCollection.minItemCount(), 1);
        Assert.assertEquals(locCollection.maxItemCount(), 3);
    }

    @DataProvider
    public Object[][] uniquenessAnnotations() {
        return new Object[][] {{false}, {true}};
    }

    @Test(dataProvider = "uniquenessAnnotations")
    public void transparentWrapperScalarUnique(boolean annotated) {
        var frontend = new AIcDefsCodegenCanonicalSchemaFrontend(
                new AIcCodegenNamingProfileResolver.Profile("test", Map.of(), Map.of(), Map.of(), Map.of(), 1, Map.of()));
        var marker = annotated ? "<xs:annotation><xs:appinfo><d:x-algites-defscodegen-collection-unique-items>true</d:x-algites-defscodegen-collection-unique-items></xs:appinfo></xs:annotation>" : "";
        var xsd = """
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
                  xmlns:d="https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/tool/codegen/defs/xmlmetadef/annotations/collection-annotations_1.xmlmetadef.xsd"
                  xmlns:t="urn:sample" targetNamespace="urn:sample" elementFormDefault="qualified">
                  <xs:complexType name="Selection"><xs:sequence><xs:element name="Ids"><xs:complexType>
                    <xs:annotation><xs:appinfo><d:x-algites-defscodegen-collection-wrapper>true</d:x-algites-defscodegen-collection-wrapper></xs:appinfo></xs:annotation>
                    <xs:sequence><xs:element name="Item" type="xs:string" minOccurs="0" maxOccurs="3">%s</xs:element></xs:sequence>
                  </xs:complexType><xs:unique name="UniqueItems"><xs:selector xpath="t:Item"/><xs:field xpath="."/></xs:unique>
                  </xs:element></xs:sequence></xs:complexType>
                </xs:schema>
                """.formatted(marker);
        var group = (AIcDefsCanonicalElementList) frontend.loadXsd(xsd, "unique-wrapper.xsd").get(0).structure();
        var collection = (AIcDefsCanonicalCollectionNode) ((AIcDefsCanonicalElement) group.children().get(0)).structure();
        Assert.assertTrue(collection.uniqueItems());
        Assert.assertTrue(collection.keyDefinitions().isEmpty());
        Assert.assertEquals(collection.minItemCount(), 0);
        Assert.assertEquals(collection.maxItemCount(), 3);
        Assert.assertEquals(collection.xmlWire().localName(), "Item");
        Assert.assertEquals(collection.xmlWire().namespaceUri(), "urn:sample");
        Assert.expectThrows(UnsupportedOperationException.class, () -> frontend.loadXsd(xsd.replace("xpath=\"t:Item\"", "xpath=\"t:Wrong\""), "wrong.xsd"));
    }
    @Test
    public void inheritedKeyField() {
        var frontend = new AIcDefsCodegenCanonicalSchemaFrontend(
                new AIcCodegenNamingProfileResolver.Profile("test", Map.of(), Map.of(), Map.of(), Map.of(), 1, Map.of()));
        var xsd = """
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" xmlns:t="urn:sample" targetNamespace="urn:sample" elementFormDefault="qualified">
                  <xs:complexType name="Base"><xs:sequence><xs:element name="Id" type="xs:string"/></xs:sequence></xs:complexType>
                  <xs:complexType name="Middle"><xs:complexContent><xs:extension base="t:Base"/></xs:complexContent></xs:complexType>
                  <xs:complexType name="Child"><xs:complexContent><xs:extension base="t:Middle"/></xs:complexContent></xs:complexType>
                  <xs:complexType name="Selection"><xs:sequence><xs:element name="Items"><xs:complexType>
                    <xs:annotation><xs:appinfo><d:x-algites-defscodegen-collection-wrapper xmlns:d="https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/tool/codegen/defs/xmlmetadef/annotations/collection-annotations_1.xmlmetadef.xsd">true</d:x-algites-defscodegen-collection-wrapper></xs:appinfo></xs:annotation>
                    <xs:sequence><xs:element name="Item" type="t:Child" maxOccurs="unbounded"/></xs:sequence>
                  </xs:complexType><xs:key name="ById"><xs:selector xpath="t:Item"/><xs:field xpath="t:Id"/></xs:key></xs:element></xs:sequence></xs:complexType>
                </xs:schema>
                """;
        var selection = frontend.loadXsd(xsd, "inherited.xsd").stream().filter(t -> t.name().equals("Selection")).findFirst().orElseThrow();
        var group = (AIcDefsCanonicalElementList) selection.structure();
        var collection = (AIcDefsCanonicalCollectionNode) ((AIcDefsCanonicalElement) group.children().get(0)).structure();
        Assert.assertEquals(collection.keyDefinitions().get(0).fields(), List.of("Id"));
        var error = Assert.expectThrows(IllegalArgumentException.class, () -> frontend.loadXsd(xsd.replace("xpath=\"t:Id\"", "xpath=\"t:Missing\""), "inherited.xsd"));
        Assert.assertTrue(error.getMessage().contains("ALG-CDG-DEFS-ERR-00349"));
    }
}
