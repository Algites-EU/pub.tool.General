package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.common.AIcCodegenNamingProfileResolver;
import eu.algites.tool.codegen.defs.impl.standard.model.*;
import eu.algites.tool.codegen.defs.model.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Regression tests for structural variant classification and XSD QName resolution. */
public final class AItcDefsCodegenVariantClassificationTest {
    private static AIcCodegenNamingProfileResolver.Profile profile() {
        var locSegment = Map.<String, Object>of("NameFragmentsSegmentValue", Map.of(
                "Kind", "variable", "Name", "identifier", "Convention", "upper_camel"));
        var locComposition = Map.<String, Object>of("Segments", List.of(locSegment));
        return new AIcCodegenNamingProfileResolver.Profile("test", Map.of(),
                Map.of("synthetic_property_type", "compose", "synthetic_inline_enum_type", "compose"),
                Map.of(), Map.of("data_source_schema_url", "$schema"), 1, Map.of("compose", locComposition));
    }

    private static AIngResolutionTerminalTypeNodeKind_1 kind(AIiDefsCanonicalStructure aStructure) {
        return ((AIcDefsCanonicalResolutionTerminalTypeNode) aStructure).resolutionTerminalTypeNodeKind();
    }

    @Test
    public void AIcDeclaredVariantTypesIgnoreValidationOnlyConstraints() {
        var locFields = Map.<String, Object>of(
                "Scalar", Map.of("type", List.of("string", "boolean"), "minLength", 3,
                        "oneOf", List.of(Map.of("type", "string"), Map.of("type", "boolean"))),
                "Value", Map.of("type", List.of("string", "number", "boolean", "null", "object", "array"),
                        "minItems", 1, "not", Map.of("type", "null")),
                "Open", Map.of("type", "object", "additionalProperties", Map.of("description", "Any value"),
                        "minProperties", 1, "allOf", List.of(Map.of("maxProperties", 4))),
                "NullableOpen", Map.of("type", List.of("null", "object"), "maxProperties", 3),
                "SingletonOpen", Map.of("type", List.of("object")),
                "Closed", Map.of("type", "object", "additionalProperties", false),
                "Fixed", Map.of("type", "object", "properties", Map.of("Name", Map.of("type", "string"))),
                "Map", Map.of("type", "object", "additionalProperties", Map.of("type", "integer")));
        for (var locSource : List.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS)) {
            var locRoot = new AIcDefsCodegenCanonicalSchemaFrontend(profile()).loadJsonOrYaml(
                    Map.of("type", "object", "properties", locFields), "variants.schema.json", locSource, "Owner", new AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(null, java.util.List.of(), "test", "1"));
            var locActual = new HashMap<String, AIiDefsCanonicalStructure>();
            for (var locChild : ((AIcDefsCanonicalElementList)locRoot.structure()).children()) {
                var locField = (AIcDefsCanonicalElement)locChild;
                locActual.put(locField.name(), locField.structure());
            }
            Assert.assertEquals(kind(locActual.get("Scalar")), AIngResolutionTerminalTypeNodeKind_1.VARIANT_SCALAR);
            Assert.assertEquals(kind(locActual.get("Value")), AIngResolutionTerminalTypeNodeKind_1.VARIANT_VALUE);
            Assert.assertEquals(kind(locActual.get("Open")), AIngResolutionTerminalTypeNodeKind_1.VARIANT_OBJECT);
            Assert.assertEquals(kind(locActual.get("NullableOpen")), AIngResolutionTerminalTypeNodeKind_1.VARIANT_OBJECT);
            Assert.assertEquals(kind(locActual.get("SingletonOpen")), AIngResolutionTerminalTypeNodeKind_1.VARIANT_OBJECT);
            Assert.assertTrue(((AIcDefsCanonicalType)locActual.get("Closed")).structure() instanceof AIcDefsCanonicalElementList);
            Assert.assertTrue(((AIcDefsCanonicalType)locActual.get("Fixed")).structure() instanceof AIcDefsCanonicalElementList);
            Assert.assertTrue(((AIcDefsCanonicalElementList)((AIcDefsCanonicalType)locActual.get("Map")).structure())
                    .children().stream().anyMatch(aPart -> aPart instanceof AIcDefsCanonicalMap));
        }
    }

    private static final String XSD = """
        <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
            xmlns:t="urn:local" xmlns:f="urn:foreign" targetNamespace="urn:local">
          <xs:simpleType name="anyType"><xs:restriction base="xs:string"/></xs:simpleType>
          <xs:simpleType name="Scalar"><xs:union memberTypes="t:anyType xs:boolean"/></xs:simpleType>
          <xs:simpleType name="Derived"><xs:restriction base="t:Scalar"><xs:pattern value=".*"/></xs:restriction></xs:simpleType>
          <xs:simpleType name="Numeric"><xs:union memberTypes="xs:int xs:decimal"/></xs:simpleType>
          <xs:complexType name="Open"><xs:sequence>
            <xs:any minOccurs="0" maxOccurs="unbounded" processContents="skip"/>
          </xs:sequence></xs:complexType>
          <xs:complexType name="Owner"><xs:sequence>
            <xs:element name="Scalar" type="t:Derived"/>
            <xs:element name="Number" type="t:Numeric"/>
            <xs:element name="Local" type="t:anyType"/>
            <xs:element name="Builtin" type="xs:anyType"/>
            <xs:element name="Foreign" type="f:anyType"/>
            <xs:element name="Open" type="t:Open"/>
            <xs:element name="RemoteOpen" type="f:Open"/>
            <xs:element name="Inline"><xs:simpleType><xs:union memberTypes="xs:string">
              <xs:simpleType><xs:restriction base="xs:string"><xs:enumeration value="a"/></xs:restriction></xs:simpleType>
            </xs:union></xs:simpleType></xs:element>
            <xs:element name="InlineDerived"><xs:simpleType><xs:restriction>
              <xs:simpleType><xs:union memberTypes="xs:string xs:boolean"/></xs:simpleType>
              <xs:pattern value=".*"/>
            </xs:restriction></xs:simpleType></xs:element>
          </xs:sequence><xs:attribute name="Attribute" type="t:Scalar"/></xs:complexType>
        </xs:schema>
        """;

    private static final String FOREIGN = """
        <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
            xmlns:f="urn:foreign" targetNamespace="urn:foreign">
          <xs:simpleType name="Base"><xs:restriction base="xs:integer"/></xs:simpleType>
          <xs:simpleType name="anyType"><xs:union memberTypes="f:Base xs:long"/></xs:simpleType>
          <xs:complexType name="Open"><xs:sequence>
            <xs:any minOccurs="0" maxOccurs="unbounded" processContents="lax"/>
          </xs:sequence></xs:complexType>
        </xs:schema>
        """;

    @Test
    public void AIcXsdUnionReferencesAndOpenObjectsRespectNamespaces() {
        var locTypes = new AIcDefsCodegenCanonicalSchemaFrontend(profile(), Set.of(),
                Map.of("foreign.xsd", FOREIGN)).loadXsd(XSD, "local.xsd", new AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(null, java.util.List.of(), "test", "1"));
        var locOwner = locTypes.stream().filter(aType -> aType.name().equals("Owner")).findFirst().orElseThrow();
        var locActual = new HashMap<String, AIngResolutionTerminalTypeNodeKind_1>();
        for (var locChild : ((AIcDefsCanonicalElementList)locOwner.structure()).children()) {
            var locField = (AIcDefsCanonicalElement)locChild;
            locActual.put(locField.name(), kind(locField.structure()));
        }
        Assert.assertEquals(locActual, Map.of(
                "Scalar", AIngResolutionTerminalTypeNodeKind_1.VARIANT_SCALAR,
                "Number", AIngResolutionTerminalTypeNodeKind_1.NUMBER,
                "Local", AIngResolutionTerminalTypeNodeKind_1.STRING,
                "Builtin", AIngResolutionTerminalTypeNodeKind_1.VARIANT_VALUE,
                "Foreign", AIngResolutionTerminalTypeNodeKind_1.INTEGER,
                "Open", AIngResolutionTerminalTypeNodeKind_1.VARIANT_OBJECT,
                "RemoteOpen", AIngResolutionTerminalTypeNodeKind_1.VARIANT_OBJECT,
                "Inline", AIngResolutionTerminalTypeNodeKind_1.STRING,
                "Attribute", AIngResolutionTerminalTypeNodeKind_1.VARIANT_SCALAR,
                "InlineDerived", AIngResolutionTerminalTypeNodeKind_1.VARIANT_SCALAR));
        Assert.assertFalse(locTypes.stream().anyMatch(aType ->
                Set.of("Scalar", "Derived", "Numeric").contains(aType.name())));
        Assert.assertEquals(kind(locTypes.stream().filter(aType -> aType.name().equals("Open")).findFirst().orElseThrow().structure()),
                AIngResolutionTerminalTypeNodeKind_1.VARIANT_OBJECT);
    }

    @Test
    public void AIcInvalidXsdUnionMembersFailClosed() {
        for (var locDeclaration : List.of(
                "<xs:simpleType name='A'><xs:union/></xs:simpleType>",
                "<xs:simpleType name='A'><xs:union memberTypes='xs:anyType'/></xs:simpleType>",
                "<xs:simpleType name='A'><xs:union memberTypes='t:A'/></xs:simpleType>",
                "<xs:simpleType name='A'><xs:union memberTypes='bad:string'/></xs:simpleType>",
                "<xs:complexType name='C'/><xs:simpleType name='A'><xs:union memberTypes='t:C'/></xs:simpleType>")) {
            Assert.expectThrows(RuntimeException.class, () ->
                    new AIcDefsCodegenCanonicalSchemaFrontend(profile()).loadXsd(
                            "<xs:schema xmlns:xs='http://www.w3.org/2001/XMLSchema' xmlns:t='urn:test' "
                                    + "targetNamespace='urn:test'>" + locDeclaration + "</xs:schema>", "invalid.xsd"));
        }
    }
    @Test
    public void AIcRestrictedOrStructuredWildcardsRemainNominal() {
        var locTypes = new AIcDefsCodegenCanonicalSchemaFrontend(profile()).loadXsd("""
            <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" targetNamespace="urn:test">
              <xs:complexType name="Restricted"><xs:sequence>
                <xs:any namespace="##other" minOccurs="0" maxOccurs="unbounded" processContents="skip"/>
              </xs:sequence></xs:complexType>
              <xs:complexType name="Named"><xs:sequence>
                <xs:element name="Name" type="xs:string"/>
                <xs:any minOccurs="0" maxOccurs="unbounded" processContents="skip"/>
              </xs:sequence></xs:complexType>
              <xs:complexType name="Attributed"><xs:sequence>
                <xs:any minOccurs="0" maxOccurs="unbounded" processContents="skip"/>
              </xs:sequence><xs:attribute name="Name" type="xs:string"/></xs:complexType>
              <xs:complexType name="AttributeWildcard"><xs:sequence>
                <xs:any minOccurs="0" maxOccurs="unbounded" processContents="skip"/>
              </xs:sequence><xs:anyAttribute namespace="urn:algites:variant-sdo:1" processContents="skip"/></xs:complexType>
            </xs:schema>
            """, "wildcards.xsd");
        Assert.assertEquals(locTypes.size(), 4);
        Assert.assertTrue(locTypes.stream().allMatch(aType -> aType.structure() instanceof AIcDefsCanonicalElementList));
    }
}
