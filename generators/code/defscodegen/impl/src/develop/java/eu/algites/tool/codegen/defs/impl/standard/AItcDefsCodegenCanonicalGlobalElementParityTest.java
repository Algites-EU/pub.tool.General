package eu.algites.tool.codegen.defs.impl.standard;

import static eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.declarationKeys;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.SchemaKey;
import eu.algites.tool.codegen.common.AIcCodegenNamingProfileResolver;
import eu.algites.tool.codegen.defs.impl.standard.model.*;
import eu.algites.tool.codegen.defs.model.*;
import java.util.List;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Native Java frontend/emitter parity for top-level XML ELEMENT declarations.
 * Python's Defs CLI and the Java frontend must represent XSD element-scoped
 * identity constraints identically without altering a shared named TYPE.
 */
public final class AItcDefsCodegenCanonicalGlobalElementParityTest {
    private static AIcCodegenNamingProfileResolver.Profile profile() {
        return new AIcCodegenNamingProfileResolver.Profile("test", Map.of(), Map.of(),
                Map.of(), Map.of(), 1, Map.of());
    }

    private static final String KEYED_ROOT = """
        <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
            xmlns:t="urn:profiles" targetNamespace="urn:profiles"
            elementFormDefault="qualified" attributeFormDefault="unqualified">
          <xs:complexType name="ProfileType">
            <xs:attribute name="Id" type="xs:string" use="required"/>
          </xs:complexType>
          <xs:complexType name="ProfilesType"><xs:sequence>
            <xs:element name="Profile" type="t:ProfileType" minOccurs="0"
                maxOccurs="unbounded"/>
          </xs:sequence></xs:complexType>
          <xs:element name="CredentialProfiles" type="t:ProfilesType">
            <xs:key name="UniqueProfileId">
              <xs:selector xpath="t:Profile"/><xs:field xpath="@Id"/>
            </xs:key>
          </xs:element>
        </xs:schema>
        """;

    /** Namespace aliases must resolve to the same canonical field. */
    @Test
    public void AIcQualifiedKeyFieldUsesCanonicalName() {
        String locSchema = KEYED_ROOT.replace("xmlns:t=\"urn:profiles\"", "xmlns:t=\"urn:profiles\" xmlns:alias=\"urn:profiles\"")
                .replace("<xs:attribute name=\"Id\" type=\"xs:string\" use=\"required\"/>",
                        "<xs:sequence><xs:element name=\"Id\" type=\"xs:string\"/></xs:sequence>")
                .replace("xpath=\"@Id\"", "xpath=\"alias:Id\"");
        var locTypes = new AIcDefsCodegenCanonicalSchemaFrontend(profile()).loadXsd(locSchema, "profiles.xsd", new AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(null, java.util.List.of(), "test", "1"));
        var locList = (AIcDefsCanonicalCollectionNode) ((AIcDefsCanonicalElement) ((AIcDefsCanonicalElementList) locTypes.get(2).structure()).children().get(0)).structure();
        Assert.assertEquals(locList.keyDefinitions().get(0).fields(), List.of("Id"));
        Assert.expectThrows(IllegalArgumentException.class, () -> new AIcDefsCodegenCanonicalSchemaFrontend(profile())
                .loadXsd(locSchema.replace("xmlns:alias=\"urn:profiles\"", "xmlns:alias=\"urn:wrong\""), "profiles.xsd", new AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(null, java.util.List.of(), "test", "1"));
        var linked = AIcDefsCodegenCanonicalModelLinker.link(locRoots, aPayload -> {}, java.util.Set.of(), Map.of(), Map.of(), declarationKeys(locRoots, Map.of("profiles.xsd", new SchemaKey(null, List.of(), "test", "1"))));
    }

    @Test
    public void AIcGlobalElementCarriesIndexedListKeyWithoutMutatingNamedType() {
        var types = new AIcDefsCodegenCanonicalSchemaFrontend(profile())
                .loadXsd(KEYED_ROOT, "profiles.xsd", new AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(null, java.util.List.of(), "test", "1"));
        Assert.assertEquals(types.size(), 3);
        var named = types.get(1);
        var root = types.get(2);
        Assert.assertEquals(root.name(), "CredentialProfiles");
        Assert.assertEquals(root.sourceBindings().get(AIngSourceInputKind_1.XMLDEFS)
                .get(0).representationKind(), "xs:element");
        var locRootField = (AIcDefsCanonicalElement) ((AIcDefsCanonicalElementList) root.structure()).children().get(0);
        var rootList = (AIcDefsCanonicalCollectionNode) locRootField.structure();
        var namedList = (AIcDefsCanonicalCollectionNode) ((AIcDefsCanonicalElement) ((AIcDefsCanonicalElementList)
                named.structure()).children().get(0)).structure();
        Assert.assertEquals(rootList.name(), "Profile");
        Assert.assertTrue(namedList.keyDefinitions().isEmpty(),
                "A global-element key must not mutate the reused named TYPE");
        Assert.assertEquals(rootList.keyDefinitions().size(), 1);
        Assert.assertEquals(rootList.keyDefinitions().get(0).identifier(), "UniqueProfileId");
        Assert.assertEquals(rootList.keyDefinitions().get(0).selector(), "Profile");
        Assert.assertEquals(rootList.keyDefinitions().get(0).fields(), List.of("@Id"));
        Assert.assertEquals(locRootField.xmlWire().namespaceUri(), "urn:profiles");
    }

    @Test
    public void AIcGlobalElementAndNamedTypeUseDistinctXsdSymbolSpaces() {
        var types = new AIcDefsCodegenCanonicalSchemaFrontend(profile()).loadXsd("""
            <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
                xmlns:t="urn:profiles" targetNamespace="urn:profiles">
              <xs:complexType name="Shared"/>
              <xs:element name="Shared" type="t:Shared"/>
            </xs:schema>
            """, "shared.xsd", new AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(null, java.util.List.of(), "test", "1"));
        Assert.assertEquals(types.size(), 2);
        Assert.assertEquals(types.get(0).identity(), "{urn:profiles}Shared");
        Assert.assertEquals(types.get(1).identity(), "{urn:profiles}Shared#element");
        Assert.assertEquals(types.get(1).name(), "SharedElement");
        var element = types.get(1);
        Assert.assertEquals(element.inheritedFromTypes(), List.of(types.get(0).identity()));
        var renderer = new AIcDefsCodegenCanonicalSourceEmitter(profile(), Map.of(
                types.get(0).identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names(
                        "AIigShared_1", "AIigShared_1", "aiig_shared_1"),
                element.identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names(
                        "AIigSharedElement_1", "AIigSharedElement_1", "aiig_shared_element_1")),
                "parity.test");
        var generated = renderer.render(types);
        Assert.assertEquals(generated.size(), 4);
        for (var output : generated.stream().filter(aOutput -> aOutput.sourceText().contains("AInXmlObjectDefinitionKind.ELEMENT")).toList()) {
            Assert.assertTrue(output.sourceText().contains("AInXmlObjectDefinitionKind.ELEMENT"),
                    output.language());
            Assert.assertTrue(output.sourceText().contains("Shared"), output.language());
            Assert.assertTrue(output.sourceText().contains("urn:profiles"), output.language());
        }
    }

    @Test
    public void AIcSelectorPrefixMustResolveToTheActualXmlElementNamespace() {
        var frontend = new AIcDefsCodegenCanonicalSchemaFrontend(profile());
        Assert.expectThrows(IllegalArgumentException.class, () -> frontend.loadXsd(
                KEYED_ROOT.replace("t:Profile\"", "missing:Profile\""),
                "missing-prefix.xsd", new AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(null, java.util.List.of(), "test", "1")));
        Assert.expectThrows(UnsupportedOperationException.class, () -> frontend.loadXsd(
                KEYED_ROOT.replace("t:Profile\"", "t:Profile[@Id]\""),
                "unsupported-xpath.xsd", new AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(null, java.util.List.of(), "test", "1")));
    }

    @Test
    public void AIcJsonYamlExplicitRootContractNameMatchesPythonFrontend() {
        var frontend = new AIcDefsCodegenCanonicalSchemaFrontend(profile());
        for (var kind : List.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS)) {
            var root = frontend.loadJsonOrYaml(Map.of("type", "object",
                    "x-algites-defscodegen-root-type-name", "CredentialDocument"),
                    "credentials.schema", kind, "", new AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(null, java.util.List.of(), "test", "1"));
            Assert.assertEquals(root.name(), "CredentialDocument");
            Assert.expectThrows(IllegalArgumentException.class, () -> frontend.loadJsonOrYaml(
                    Map.of("type", "object", "x-algites-defscodegen-root-type-name", "invalid-name!"),
                    "credentials.schema", kind, "", new AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(null, java.util.List.of(), "test", "1")));
        }
    }

    /**
     * A root reference to an explicitly named local definition is a JSON Schema
     * validation alias, not an additional generated contract.
     */
    @Test
    public void AIcDirectNamedRootAliasProducesOnlyItsNamedDefinition() {
        var schema = Map.<String, Object>of(
                "$ref", "#/$defs/CredentialDocument",
                "x-algites-schema-id", "eu.algites.lib.security.credentials.core.credential-document",
                "$defs", Map.of("CredentialDocument", Map.of("type", "object",
                        "properties", Map.of("Profile", Map.of("type", "array",
                                "items", Map.of("type", "string"))))));
        var frontend = new AIcDefsCodegenCanonicalSchemaFrontend(profile());
        for (var kind : List.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS)) {
            var types = frontend.loadJsonOrYamlTypes(schema,
                    "credential-document_1.schema.json", kind, "CredentialDocument", new AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(null, java.util.List.of(), "test", "1"));
            Assert.assertEquals(types.size(), 1);
            Assert.assertEquals(types.get(0).name(), "CredentialDocument");
            Assert.assertEquals(types.get(0).sourceBindings().get(kind).get(0).representationKind(),
                    "$defs");
        }
    }

    /** Naming rules used only for a complete root/list emission parity test. */
    private static AIcCodegenNamingProfileResolver.Profile emissionProfile() {
        var identifier = Map.<String, Object>of("NameFragmentsSegmentValue",
                Map.of("Kind", "variable", "Name", "identifier", "Convention", "upper_camel_case_1"));
        var get = Map.<String, Object>of("NameFragmentsSegmentValue",
                Map.of("Kind", "constant_string", "Value", "get"));
        var set = Map.<String, Object>of("NameFragmentsSegmentValue",
                Map.of("Kind", "constant_string", "Value", "set"));
        var list = Map.<String, Object>of("NameFragmentsSegmentValue",
                Map.of("Kind", "constant_string", "Value", "List"));
        var constant = Map.<String, Object>of("NameFragmentsSegmentValue",
                Map.of("Kind", "constant_string", "Value", "Const"));
        return new AIcCodegenNamingProfileResolver.Profile("test",
                Map.of("standard_getter", "get", "list_getter", "get-list",
                        "standard_setter", "set", "const_container_interface", "const",
                        "data_field_name_constant", "field-constant", "semantic_field_name_constant", "semantic-field-constant", "key_id_constant", "key-constant"),
                Map.of(), Map.of(), Map.of(), 1,
                Map.of("get", Map.of("Segments", List.of(get, identifier)),
                        "get-list", Map.of("Segments", List.of(get, identifier, list)),
                        "set", Map.of("Segments", List.of(set, identifier)),
                        "const", Map.of("Segments", List.of(constant, identifier)),
                        "field-constant", constantComposition("DATA_FIELD_NAME___"),
                        "semantic-field-constant", constantComposition("SEMANTIC_FIELD_NAME___"),
                        "key-constant", constantComposition("KEY_ID___")));
    }

    private static Map<String, Object> constantComposition(String aPrefix) {
        return Map.of("Segments", List.of(
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "constant_string", "Value", aPrefix)),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "identifier", "Convention", "upper_snake_case_1"))));
    }

    /**
     * A global key must survive real model linking and complete Java/Python
     * source emission, including the canonical List getter naming convention.
     */
    @Test
    public void AIcIndexedGlobalElementEmitsTypedGetterAndKeyInBothLanguages() {
        var naming = emissionProfile();
        var locRoots = new AIcDefsCodegenCanonicalSchemaFrontend(naming)
                        .loadXsd(KEYED_ROOT, "profiles.xsd", new AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(null, java.util.List.of(), "test", "1")));
        Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> names =
                new java.util.LinkedHashMap<>();
        for (var type : linked) {
            var javaName = "AIig" + type.name() + "_1";
            names.put(type.identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names(
                    javaName, javaName, "aiig_" + type.name().toLowerCase(java.util.Locale.ROOT) + "_1"));
        }
        var outputs = new AIcDefsCodegenCanonicalSourceEmitter(naming, names, "parity.test")
                .render(linked);
        for (var language : List.of("java", "python")) {
            var root = outputs.stream().filter(item -> item.language().equals(language)
                    && item.declaration().identity().equals(linked.get(2).identity()))
                    .findFirst().orElseThrow();
            Assert.assertTrue(root.sourceText().contains("AInXmlObjectDefinitionKind.ELEMENT"), language);
            Assert.assertTrue(root.sourceText().contains("getProfileList"), language);
            Assert.assertTrue(root.sourceText().contains("UniqueProfileId"), language);
        }
    }

    @Test
    public void externalElementRefPreservesQNameAndOccurrence() {
        String locXsd = """
            <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
                xmlns:s="urn:security" targetNamespace="urn:builder">
              <xs:import namespace="urn:security" schemaLocation="https://example.org/security.xsd"/>
              <xs:complexType name="Holder"><xs:sequence>
                <xs:element ref="s:CredentialProfiles" minOccurs="0"/>
              </xs:sequence></xs:complexType>
            </xs:schema>
            """;
        String locIdentity = "xml:element:{urn:security}CredentialProfiles";
        var locTypes = new AIcDefsCodegenCanonicalSchemaFrontend(profile(), java.util.Set.of(locIdentity))
                .loadXsd(locXsd, "holder.xsd", new AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(null, java.util.List.of(), "test", "1"));
        var locOccurrence = (AIcDefsCanonicalElement) ((AIcDefsCanonicalElementList)
                locTypes.get(0).structure()).children().get(0);
        Assert.assertEquals(((AIcDefsCanonicalType) locOccurrence.structure()).identity(), locIdentity);
        Assert.assertEquals(locOccurrence.xmlWire().namespaceUri(), "urn:security");
        Assert.assertEquals(locOccurrence.minItemCount(), 0);
        Assert.expectThrows(IllegalArgumentException.class, () ->
                new AIcDefsCodegenCanonicalSchemaFrontend(profile()).loadXsd(locXsd, "holder.xsd", new AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(null, java.util.List.of(), "test", "1")));
    }
}
