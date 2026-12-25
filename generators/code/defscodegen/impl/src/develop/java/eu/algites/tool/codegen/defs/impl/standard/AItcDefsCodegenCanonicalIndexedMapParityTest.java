package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.defs.impl.standard.model.*;
import eu.algites.tool.codegen.defs.model.*;
import eu.algites.tool.codegen.common.AIcCodegenNamingProfileResolver;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElementList;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalCollectionNode;
import eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Native Java JSONDEFS/YAMLDEFS indexed-map parity regression. These scenarios
 * are identical to the Python native frontend's homogeneous-map rules.
 *
 * @author linhart1
 */
public final class AItcDefsCodegenCanonicalIndexedMapParityTest {
    /**
     * Create minimal explicitly selected naming rules for synthetic types.
     * @return catalog-backed naming profile with no implicit language prefixes
     */
    private static AIcCodegenNamingProfileResolver.Profile profile() {
        var fragment = Map.<String, Object>of("NameFragmentsSegmentValue", Map.of(
                "Kind", "variable", "Name", "identifier", "Convention", "upper_camel"));
        var composition = Map.<String, Object>of("Segments", List.of(fragment));
        return new AIcCodegenNamingProfileResolver.Profile("test", Map.of(),
                Map.of("synthetic_collection_item_type", "compose", "synthetic_property_type", "compose", "synthetic_inline_enum_type", "compose", "synthetic_map_value_type", "compose"), Map.of(), Map.of(), 1,
                Map.of("compose", composition));
    }

    /**
     * Construct an indexed map whose explicit names share the same value schema.
     * @param differing whether one explicit property's schema is different
     * @return JSON Schema root
     */
    private static Map<String, Object> schema(boolean differing) {
        Map<String, Object> value = Map.of("type", "string");
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("type", "object");
        map.put("x-algites-defscodegen-key", Map.of("id", "UniqueStructureRoles", "field-name", "kind"));
        map.put("propertyNames", Map.of("type", "string"));
        map.put("additionalProperties", value);
        map.put("properties", Map.of("standard_getter", differing
                ? Map.of("type", "integer") : value, "raw_getter", value));
        return Map.of("$id", "urn:parity", "title", "Naming", "type", "object",
                "properties", Map.of("StructureNaming", map));
    }

    /** Accept homogeneous explicit properties as one key-indexed collection. */
    @Test
    public void homogeneousExplicitPropertiesProduceSameKeyedList() {
        for (var kind : List.of(AIngSourceInputKind_1.JSONDEFS,
                AIngSourceInputKind_1.YAMLDEFS)) {
            var frontend = new AIcDefsCodegenCanonicalSchemaFrontend(profile());
            var original = schema(false);
            var withProperties = frontend.loadJsonOrYaml(original, "schema.json", kind);
            @SuppressWarnings("unchecked")
            Map<String, Object> altered = new LinkedHashMap<>(original);
            @SuppressWarnings("unchecked")
            var wrapper = new LinkedHashMap<String, Object>((Map<String, Object>) original.get("properties"));
            @SuppressWarnings("unchecked")
            var indexed = new LinkedHashMap<String, Object>((Map<String, Object>) wrapper.get("StructureNaming"));
            indexed.remove("properties");
            wrapper.put("StructureNaming", indexed);
            altered.put("properties", wrapper);
            Assert.assertEquals(frontend.loadJsonOrYaml(altered, "schema.json", kind), withProperties);
            var group = (AIcDefsCanonicalElementList) withProperties.structure();
            var indexedList = (AIcDefsCanonicalCollectionNode) ((AIcDefsCanonicalElement) group.children().get(0)).structure();
            Assert.assertEquals(indexedList.keyDefinitions().get(0).identifier(), "UniqueStructureRoles");
            Assert.assertEquals(indexedList.keyDefinitions().get(0).fields(), List.of("kind"));
        }
    }

    /** A required keyed array may be empty without losing its field metadata. */
    @Test
    public void requiredKeyedArrayPreservesFieldMetadata() {
        var locArray = Map.of("type", "array", "minItems", 0, "description", "Indexed entries",
                "x-algites-defscodegen-key", Map.of("id", "ById", "field-name", "id"),
                "items", Map.of("type", "object", "required", List.of("id"),
                        "properties", Map.of("id", Map.of("type", "string"))));
        Map<String, Object> locSchema = Map.of("type", "object", "required", List.of("entries"),
                "properties", Map.of("entries", locArray));
        for (var locKind : List.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS)) {
            var locRoot = new AIcDefsCodegenCanonicalSchemaFrontend(profile())
                    .loadJsonOrYaml(locSchema, "schema.json", locKind);
            var locField = (AIcDefsCanonicalElement) ((AIcDefsCanonicalElementList) locRoot.structure()).children().get(0);
            Assert.assertEquals(locField.minItemCount(), 1);
            Assert.assertEquals(locField.maxItemCount(), 1);
            Assert.assertEquals(locField.description(), "Indexed entries");
            Assert.assertFalse(locField.isNullAllowed());
            Assert.assertTrue(locField.sourceBindings().containsKey(locKind));
            var locCollection = (AIcDefsCanonicalCollectionNode) locField.structure();
            Assert.assertEquals(locCollection.minItemCount(), 0);
            Assert.assertEquals(locCollection.maxItemCount(), -1);
            Assert.assertEquals(locCollection.keyDefinitions().get(0).fields(), List.of("id"));
        }
    }

    /** Reject per-key structural type differences; validation-only facets are handled separately. */
    @Test
    public void differentValueConstraintsRemainUnsupported() {
        for (var kind : List.of(AIngSourceInputKind_1.JSONDEFS,
                AIngSourceInputKind_1.YAMLDEFS)) {
            try {
                new AIcDefsCodegenCanonicalSchemaFrontend(profile())
                        .loadJsonOrYaml(schema(true), "schema.json", kind);
                Assert.fail("Distinct explicit property constraint was silently discarded");
            } catch (UnsupportedOperationException expected) {
                Assert.assertTrue(expected.getMessage().contains("different structural type"));
            }
        }
    }
    /** All three source formats select the same role for anonymous types. */
    @Test
    public void AIcAnonymousTypeRoleFormatParity() {
        for (boolean locEnum : List.of(false, true)) {
            for (int locCollection : List.of(0, 1, 2)) {
                boolean locRepeated = locCollection != 0;
                boolean locUnique = locCollection == 2;
                Map<String, Object> locItem = locEnum
                        ? Map.of("type", "string", "enum", List.of("A", "B"))
                        : Map.of("type", "object", "properties", Map.of("Value", Map.of("type", "string")));
                var locSchema = Map.<String, Object>of("title", "Root", "type", "object", "properties",
                        Map.of("Entries", locRepeated ? Map.of("type", "array", "items", locItem, "uniqueItems", locUnique) : locItem));
                String locXmlItem = locEnum
                        ? "<xs:simpleType><xs:restriction base=\"xs:string\"><xs:enumeration value=\"A\"/><xs:enumeration value=\"B\"/></xs:restriction></xs:simpleType>"
                        : "<xs:complexType><xs:sequence><xs:element name=\"Value\" type=\"xs:string\"/></xs:sequence></xs:complexType>";
                String locAnnotation = locUnique ? """
                        <xs:annotation><xs:appinfo><m:x-algites-defscodegen-collection-unique-items
                        xmlns:m="https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/tool/codegen/defs/xmlmetadef/annotations/collection-annotations_1.xmlmetadef.xsd">true</m:x-algites-defscodegen-collection-unique-items></xs:appinfo></xs:annotation>
                        """ : "";
                String locXml = "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\"><xs:complexType name=\"Root\"><xs:sequence><xs:element name=\"Entries\""
                        + (locRepeated ? " maxOccurs=\"unbounded\"" : "") + ">" + locAnnotation + locXmlItem
                        + "</xs:element></xs:sequence></xs:complexType></xs:schema>";
                String locRole = locRepeated ? "synthetic_collection_item_type"
                        : locEnum ? "synthetic_inline_enum_type" : "synthetic_property_type";
                var locRoots = List.of(
                        new AIcDefsCodegenCanonicalSchemaFrontend(profile()).loadJsonOrYaml(locSchema, "root.json", AIngSourceInputKind_1.JSONDEFS),
                        new AIcDefsCodegenCanonicalSchemaFrontend(profile()).loadJsonOrYaml(locSchema, "root.yaml", AIngSourceInputKind_1.YAMLDEFS),
                        new AIcDefsCodegenCanonicalSchemaFrontend(profile()).loadXsd(locXml, "root.xsd", new AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(null, java.util.List.of(), "test", "1")).get(0));
                String locName = null;
                for (var locRoot : locRoots) {
                    var locMember = ((AIcDefsCanonicalElementList) locRoot.structure()).children().get(0);
                    if (locMember instanceof AIcDefsCanonicalElement locElement) locMember = locElement.structure();
                    if (locRepeated) {
                        var locList = (AIcDefsCanonicalCollectionNode) locMember;
                        Assert.assertEquals(locList.uniqueItems(), locUnique);
                        locMember = locList.item();
                    }
                    var locType = (AIcDefsCanonicalType) locMember;
                    Assert.assertTrue(locType.identity().contains("#synthetic:" + locRole));
                    if (locName == null) locName = locType.name();
                    else Assert.assertEquals(locType.name(), locName);
                }
            }
        }
    }
    /** Inline map values retain nominal enum types and distinct object names. */
    @Test
    public void inlineMapValuesHaveDistinctNominalTypes() {
        for (var locKind : List.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS)) {
            var locProperties = new LinkedHashMap<String, Object>();
            for (String locName : List.of("First", "Second", "States")) {
                Map<String, Object> locValue = locName.equals("States")
                        ? Map.of("type", "string", "enum", List.of("on", "off"))
                        : Map.of("type", "object", "properties", Map.of("Name", Map.of("type", "string")));
                locProperties.put(locName, Map.of("type", "object", "additionalProperties", locValue,
                        "x-algites-defscodegen-key", Map.of("id", locName + "Key", "field-name", "Key")));
            }
            var locRoot = new AIcDefsCodegenCanonicalSchemaFrontend(profile()).loadJsonOrYaml(
                    Map.of("title", "Root", "type", "object", "properties", locProperties), "root.json", locKind);
            var locValues = ((AIcDefsCanonicalElementList) locRoot.structure()).children().stream()
                    .map(aChild -> (AIcDefsCanonicalCollectionNode) ((AIcDefsCanonicalElement) aChild).structure())
                    .map(aList -> (AIcDefsCanonicalType) aList.item())
                    .map(aItem -> (AIcDefsCanonicalElementList) aItem.structure())
                    .map(aFields -> (AIcDefsCanonicalElement) aFields.children().get(1))
                    .map(aField -> (AIcDefsCanonicalType) aField.structure()).toList();
            Assert.assertNotEquals(locValues.get(0).name(), locValues.get(1).name());
            Assert.assertNotEquals(locValues.get(0).identity(), locValues.get(1).identity());
            Assert.assertTrue(locValues.get(2).structure() instanceof AIcDefsCanonicalEnum);
        }
    }
}
