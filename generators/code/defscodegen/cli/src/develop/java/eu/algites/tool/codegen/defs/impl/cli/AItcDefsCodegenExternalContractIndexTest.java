package eu.algites.tool.codegen.defs.impl.cli;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.Map;
import javax.tools.ToolProvider;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Java/Python paired contract index regressions: neither technology may choose
 * a mutable SDO or the generic contract instead of the derived XML Defs type.
 *
 * @author linhart1
 */
public final class AItcDefsCodegenExternalContractIndexTest {
    @Test
    public void testStructuredContractPairsDistinctSourceAliases() throws Exception {
        Path root = Files.createTempDirectory("defs-structured-contract-");
        Path java = root.resolve("java.gen/demo");
        Path python = root.resolve("python.gen/demo");
        Files.createDirectories(java);
        Files.createDirectories(python);
        String json = "https://example.org/jsondef";
        String yaml = "https://example.org/yamldef";
        Files.writeString(java.resolve("Read.java"), """
                package demo;
                @AIaDataObject(description="Contract (read-only)", schemaPathPrefix="public", schemaPathComponents={"domain","sub"},
                    schemaName="Schema", schemaIdentityVersion="2", typePathComponents={"Outer"}, typeName="Read")
                @AIaDataObjectJsonSchema(schemaId="demo", schemaUrl="%s")
                public interface Read {}
                """.formatted(json));
        String source = """
                class Read:
                    __data_object__ = AIcdDataObject(schema_path_prefix="public", schema_path_components=("domain","sub"),
                        schema_name="Schema", schema_identity_version="2", type_path_components=("Outer",), type_name="Read")
                    __yaml_schema__ = AIaDataObjectYamlSchema(schema_id="demo", schema_url="%s")
                """.formatted(yaml);
        Files.writeString(python.resolve("read.py"), source);
        var key = new eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey(
                new eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(
                        "public", List.of("domain", "sub"), "Schema", "2"), List.of("Outer"), "Read");
        var expected = new AIcDefsCodegenExternalContractIndex.ContractSymbols("demo.Read", "demo.read", "Read", key);
        Assert.assertEquals(AIcDefsCodegenExternalContractIndex.resolve(List.of(root), Set.of(json, yaml)),
                Map.of(json, expected, yaml, expected));
        Assert.assertEquals(AIcDefsCodegenExternalContractIndex.resolveStructured(List.of(root), Set.of(key)),
                Map.of(key, expected));
        Files.writeString(python.resolve("other.py"), source.replace("schema_identity_version=\"2\"", "schema_identity_version=\"3\""));
        Assert.expectThrows(IllegalArgumentException.class,
                () -> AIcDefsCodegenExternalContractIndex.resolve(List.of(root), Set.of(yaml)));
        Files.writeString(python.resolve("private.py"), source.replace("schema_path_prefix=\"public\"", "schema_path_prefix=\"private\""));
        var matches = AIcDefsCodegenExternalContractIndex.resolveStructuredIgnoringSchemaPathPrefix(
                List.of(root), Set.of(key));
        Assert.assertEquals(matches.size(), 2);
        Assert.assertEquals(matches.keySet().stream().map(k -> k.schemaIdentity().schemaPathPrefix())
                .collect(Collectors.toSet()), Set.of("public", "private"));
        Assert.assertTrue(matches.keySet().stream().allMatch(k -> k.schemaIdentity().schemaVersion().equals("2")));
    }

    /**
     * Verify inheritance-aware selection of a representation-specific contract
     * in both languages, without relying on a naming profile's class prefix.
     *
     * @throws Exception if test data cannot be created or source indexing fails
     */
    @Test
    public void testDerivedReadOnlySelectedInBothTechnologies() throws Exception {
        Path root = Files.createTempDirectory("defs-typed-parent-");
        String uri = "https://example.org/contracts/shared_1.xsd";
        String id = "{" + uri + "}SharedType";
        Path java = root.resolve("sample/src/product/java.gen/demo");
        Path python = root.resolve("sample/src/product/python.gen/demo");
        Files.createDirectories(java);
        Files.createDirectories(python);
        javaSource(java, "GenericInterface", uri, "", false);
        javaSource(java, "XmlInterface", uri, "demo.GenericInterface", false);
        javaSource(java, "MutableInterface", uri,
                "demo.XmlInterface, eu.algites.lib.data.smartdataobject.AIiSmartDataObject", true);
        javaSource(java, "TypedMutableInterface", uri,
                "demo.XmlInterface, eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject", false);
        pythonSource(python, "generic_interface", "GenericInterface", uri, "object", false);
        Files.writeString(python.resolve("xml_interface.py"),
                "from demo.generic_interface import GenericInterface\n"
                + pythonDefinition("XmlInterface", uri, "GenericInterface", false));
        Files.writeString(python.resolve("mutable_interface.py"),
                "from demo.xml_interface import XmlInterface\n"
                + "from eu.algites.lib.data.smartdataobject.aii_smart_data_object import AIiSmartDataObject as Writable\n"
                + pythonDefinition("MutableInterface", uri, "XmlInterface, Writable", true));
        Files.writeString(python.resolve("typed_mutable_interface.py"),
                "from demo.xml_interface import XmlInterface\n"
                + "from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject as Writable\n"
                + pythonDefinition("TypedMutableInterface", uri, "XmlInterface, Writable", false));
        var result = AIcDefsCodegenExternalContractIndex.resolve(List.of(root));
        Assert.assertEquals(result.get(id).javaType(), "demo.XmlInterface");
        Assert.assertEquals(result.get(id).pythonModule(), "demo.xml_interface");
        Assert.assertEquals(result.get(id).pythonType(), "XmlInterface");
    }

    /**
     * Independently reject ambiguous unrelated Java and Python contracts.
     *
     * @throws Exception if test data cannot be created or source indexing fails
     */
    @Test
    public void testUnrelatedContractsRemainAmbiguousForEachTechnology() throws Exception {
        Path root = Files.createTempDirectory("defs-unrelated-contracts-");
        String uri = "https://example.org/contracts/shared_1.xsd";
        Path java = root.resolve("sample/src/product/java.gen/demo");
        Path python = root.resolve("sample/src/product/python.gen/demo");
        Files.createDirectories(java);
        Files.createDirectories(python);
        javaSource(java, "FirstContract", uri, "", false);
        javaSource(java, "SecondContract", uri, "", false);
        try {
            AIcDefsCodegenExternalContractIndex.resolve(List.of(root));
            Assert.fail("Unrelated Java contracts were silently merged");
        } catch (IllegalArgumentException expected) {
            Assert.assertTrue(expected.getMessage().contains("unrelated candidates"));
            Assert.assertTrue(expected.getMessage().contains("java"));
        }
        Files.delete(java.resolve("FirstContract.java"));
        Files.delete(java.resolve("SecondContract.java"));
        pythonSource(python, "first_contract", "FirstContract", uri, "object", false);
        pythonSource(python, "second_contract", "SecondContract", uri, "object", false);
        try {
            AIcDefsCodegenExternalContractIndex.resolve(List.of(root));
            Assert.fail("Unrelated Python contracts were silently merged");
        } catch (IllegalArgumentException expected) {
            Assert.assertTrue(expected.getMessage().contains("unrelated candidates"));
            Assert.assertTrue(expected.getMessage().contains("python"));
        }
    }

    /**
     * An unrelated Security artifact with duplicate type projections cannot
     * block a naming artifact that does not reference that Security type.
     * Required duplicates remain errors instead of being resolved arbitrarily.
     *
     * @throws Exception if test files cannot be written or indexed
     */
    @Test
    public void testUnreferencedSecurityDuplicatesAreNotValidated() throws Exception {
        Path root = Files.createTempDirectory("defs-security-irrelevant-");
        Path java = root.resolve("security/src/product/java.gen/demo");
        Files.createDirectories(java);
        String security = "https://example.org/security/credential-profiles_1.xsd";
        String naming = "https://example.org/naming/common_1.xsd";
        javaSource(java, "GeneralSecurity", security, "", false);
        javaSource(java, "XmlSecurity", security, "", false);
        javaSource(java, "NamingParent", naming, "", false);
        String parentId = "{" + naming + "}SharedType";
        var onlyRequired = AIcDefsCodegenExternalContractIndex.resolve(
                List.of(root), Set.of(parentId));
        Assert.assertEquals(onlyRequired.size(), 1);
        Assert.assertEquals(onlyRequired.get(parentId).javaType(), "demo.NamingParent");
        try {
            AIcDefsCodegenExternalContractIndex.resolve(List.of(root),
                    Set.of("{" + security + "}SharedType"));
            Assert.fail("Referenced unrelated Security contracts must remain ambiguous");
        } catch (IllegalArgumentException expected) {
            Assert.assertTrue(expected.getMessage().contains("unrelated candidates"));
        }
    }

    /**
     * A conflict between two copies of an unrelated symbol cannot block an
     * independent artifact. Requiring that symbol reports both source files.
     *
     * @throws Exception if test files cannot be written or indexed
     */
    @Test
    public void testIdenticalSymbolUnrelatedDuplicatesFilteredBeforeValidation() throws Exception {
        Path root = Files.createTempDirectory("defs-qname-lazy-validation-");
        for (String role : List.of("first", "second")) {
            Path directory = root.resolve(role + "/src/product/java.gen/demo");
            Files.createDirectories(directory);
            javaSource(directory, "AIigFieldBindingType_1", "urn:unrelated",
                    role.equals("first") ? "demo.ParentOne" : "demo.ParentTwo", false);
        }
        Path needed = root.resolve("needed/src/product/java.gen/demo");
        Files.createDirectories(needed);
        javaSource(needed, "NeededParent", "urn:needed", "", false);
        Assert.assertEquals(AIcDefsCodegenExternalContractIndex.resolve(List.of(root), Set.of()).size(), 0);
        var selected = AIcDefsCodegenExternalContractIndex.resolve(
                List.of(root), Set.of("{urn:needed}SharedType"));
        Assert.assertEquals(selected.get("{urn:needed}SharedType").javaType(), "demo.NeededParent");
        try {
            AIcDefsCodegenExternalContractIndex.resolve(
                    List.of(root), Set.of("{urn:unrelated}SharedType"));
            Assert.fail("A referenced duplicate must not be silently accepted");
        } catch (IllegalArgumentException expected) {
            Assert.assertTrue(expected.getMessage().contains("ParentOne"));
            Assert.assertTrue(expected.getMessage().contains("ParentTwo"));
            Assert.assertTrue(expected.getMessage().contains("AIigFieldBindingType_1.java"));
        }
    }

    /**
     * Verify arbitrary naming conventions are accepted for root JSONDEFS types.
     * This includes Python classes with no explicit base-class parentheses.
     *
     * @throws Exception if test data cannot be created or source indexing fails
     */
    @Test
    public void testCustomNamingAndPythonNoBaseParentheses() throws Exception {
        Path root = Files.createTempDirectory("defs-custom-naming-");
        Path java = root.resolve("src/product/java.gen/demo");
        Path python = root.resolve("src/product/python.gen/demo");
        Files.createDirectories(java);
        Files.createDirectories(python);
        String url = "https://example.org/schema/demo.json";
        Files.writeString(java.resolve("CustomInterface.java"),
                "package demo;\n@AIaDataObject(schemaName=\"" + uri + "\", schemaIdentityVersion=\"1\", typeName=\"SharedType\")\n"
                + "@AIaDataObjectJsonSchema(schemaId=\"demo\", schemaUrl=\"" + url + "\")\n"
                + "public interface CustomInterface {}\n");
        Files.writeString(python.resolve("custom_module.py"),
                "@AIaDataObjectJsonSchema(schema_id='demo', schema_url='" + url + "')\n"
                + "class CompletelyDifferentName:\n    pass\n");
        var result = AIcDefsCodegenExternalContractIndex.resolve(List.of(root));
        Assert.assertEquals(result.get(url).javaType(), "demo.CustomInterface");
        Assert.assertEquals(result.get(url).pythonModule(), "demo.custom_module");
        Assert.assertEquals(result.get(url).pythonType(), "CompletelyDifferentName");
    }

    /**
     * Compile a published-style contract into binary .class files and resolve
     * XML TYPE metadata and read-only inheritance without Java source files.
     * This is the Java counterpart to the Python JAR dependency regression.
     *
     * @throws Exception on fixture creation, compilation or indexing failure
     */
    @Test
    public void testCompiledJavaContractsWithoutSourceTree() throws Exception {
        var compiler = ToolProvider.getSystemJavaCompiler();
        Assert.assertNotNull(compiler, "A full JDK is needed for binary-contract testing");
        Path workspace = Files.createTempDirectory("defs-compiled-parent-");
        Path sources = workspace.resolve("fixture-sources");
        Path binaries = workspace.resolve("binary-dependency");
        Files.createDirectories(binaries);
        Map<String, String> units = Map.of(
            "annotations/AIaDataObject.java",
                "package annotations; import java.lang.annotation.*; "
                + "@Retention(RetentionPolicy.RUNTIME) public @interface AIaDataObject { "
                + "String schemaPathPrefix() default \"\"; String[] schemaPathComponents() default {}; "
                + "String schemaName() default \"\"; String schemaIdentityVersion() default \"\"; "
                + "String[] typePathComponents() default {}; String typeName() default \"\"; }",
            "annotations/Kind.java",
                "package annotations; public enum Kind { TYPE, ELEMENT }",
            "annotations/AIaDataObjectXmlSchema.java",
                "package annotations; import java.lang.annotation.*; "
                + "@Retention(RetentionPolicy.RUNTIME) public @interface AIaDataObjectXmlSchema { "
                + "Kind definitionKind(); String namespace(); String namespaceLocalName(); }",
            "example/contracts/ReadOnlyCommon.java",
                "package example.contracts; @annotations.AIaDataObject() "
                + "public interface ReadOnlyCommon {}",
            "example/contracts/XmlReadOnly.java",
                "package example.contracts; @annotations.AIaDataObject(schemaPathPrefix=\"public\", "
                + "schemaPathComponents={\"domain\"}, schemaName=\"sample\", schemaIdentityVersion=\"2\", "
                + "typePathComponents={\"Outer\"}, typeName=\"SharedType\") "
                + "@annotations.AIaDataObjectXmlSchema(definitionKind=annotations.Kind.TYPE, "
                + "namespace=\"urn:published\", namespaceLocalName=\"SharedType\") "
                + "public interface XmlReadOnly extends ReadOnlyCommon { void setBusinessOperation(); }",
            "eu/algites/lib/data/smartdataobject/AIiTypedSmartDataObject.java",
                "package eu.algites.lib.data.smartdataobject; public interface AIiTypedSmartDataObject {}",
            "example/contracts/MutableSdo.java",
                "package example.contracts; @annotations.AIaDataObject() "
                + "@annotations.AIaDataObjectXmlSchema(definitionKind=annotations.Kind.TYPE, "
                + "namespace=\"urn:published\", namespaceLocalName=\"SharedType\") "
                + "public interface MutableSdo extends XmlReadOnly, eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject { "
                + "void setName(String value); }"
        );
        List<String> arguments = new ArrayList<>(List.of("-d", binaries.toString()));
        for (var entry : units.entrySet()) {
            Path source = sources.resolve(entry.getKey());
            Files.createDirectories(source.getParent());
            Files.writeString(source, entry.getValue());
            arguments.add(source.toString());
        }
        Assert.assertEquals(compiler.run(null, null, null,
                arguments.toArray(String[]::new)), 0, "Java fixture compilation");
        var index = AIcDefsCodegenExternalContractIndex.resolve(
                List.of(binaries), Set.of("{urn:published}SharedType"));
        Assert.assertEquals(index.size(), 1);
        Assert.assertEquals(index.get("{urn:published}SharedType").javaType(),
                "example.contracts.XmlReadOnly");
        Assert.assertNull(index.get("{urn:published}SharedType").pythonType());
        var identity = index.get("{urn:published}SharedType").identity();
        Assert.assertEquals(identity.schemaIdentity().schemaPathPrefix(), "public");
        Assert.assertEquals(identity.schemaIdentity().schemaPathComponents(), List.of("domain"));
        Assert.assertEquals(identity.schemaIdentity().schemaName(), "sample");
        Assert.assertEquals(identity.schemaIdentity().schemaVersion(), "2");
        Assert.assertEquals(identity.typePathComponents(), List.of("Outer"));
        Assert.assertEquals(identity.typeName(), "SharedType");
    }

    /**
     * New schema metadata annotations must work without the generic annotation
     * on representation-specific contracts, including direct Python sources.
     *
     * @throws Exception if generated fixture files cannot be indexed
     */
    @Test
    public void testModernSchemaPackagesWithoutRepeatedGenericAnnotation() throws Exception {
        Path root = Files.createTempDirectory("defs-modern-schema-source-");
        Path java = root.resolve("src/product/java.gen/demo");
        Path python = root.resolve("src/product/python.gen/demo");
        Files.createDirectories(java);
        Files.createDirectories(python);
        String url = "https://example.org/jsondefs/common_1.jsondef.schema.json";
        Files.writeString(java.resolve("JsonSpecific.java"),
                "package demo;\n"
                + "@eu.algites.lib.data.dataobject.jsondefs.AIaDataObjectJsonSchema("
                + "schemaId=\"common\",schemaUrl=\"" + url + "\")\n"
                + "public interface JsonSpecific {}\n");
        Files.writeString(java.resolve("XmlSpecific.java"),
                "package demo;\n"
                + "@eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectXmlSchema("
                + "definitionKind=K.TYPE, namespace=\"urn:modern\", "
                + "namespaceLocalName=\"Common\")\n"
                + "public interface XmlSpecific {}\n");
        Files.writeString(python.resolve("json_specific.py"),
                "@AIaDataObjectJsonSchema(\n"
                + "    schema_id='common', schema_url='" + url + "')\nclass JsonSpecific:\n    pass\n");
        Files.writeString(python.resolve("xml_specific.py"),
                "@AIaDataObjectXmlSchema("
                + "definition_kind=K.TYPE, namespace='urn:modern', namespace_local_name='Common')\nclass XmlSpecific:\n    pass\n");
        var result = AIcDefsCodegenExternalContractIndex.resolve(List.of(root));
        Assert.assertEquals(result.get(url).javaType(), "demo.JsonSpecific");
        Assert.assertEquals(result.get(url).pythonType(), "JsonSpecific");
        Assert.assertEquals(result.get("{urn:modern}Common").javaType(), "demo.XmlSpecific");
        Assert.assertEquals(result.get("{urn:modern}Common").pythonType(), "XmlSpecific");
    }

    /**
     * Real binary annotations in their new packages need no AIaDataObject.
     *
     * @throws Exception on fixture creation, compilation or indexing failure
     */
    @Test
    public void testModernCompiledSchemaPackagesWithoutGenericAnnotation() throws Exception {
        var compiler = ToolProvider.getSystemJavaCompiler();
        Assert.assertNotNull(compiler);
        Path root = Files.createTempDirectory("defs-modern-schema-binary-");
        Path src = root.resolve("src"), classes = root.resolve("classes");
        Files.createDirectories(src); Files.createDirectories(classes);
        Map<String, String> units = Map.of(
                "demo/Kind.java", "package demo; public enum Kind { TYPE, ELEMENT }",
                "demo/AIaDataObjectJsonSchema.java", "package demo; import java.lang.annotation.*; "
                    + "@Retention(RetentionPolicy.RUNTIME) public @interface AIaDataObjectJsonSchema "
                    + "{ String schemaId(); String schemaUrl(); }",
                "demo/AIaDataObjectXmlSchema.java", "package demo; import java.lang.annotation.*; "
                    + "@Retention(RetentionPolicy.RUNTIME) public @interface AIaDataObjectXmlSchema "
                    + "{ Kind definitionKind(); String namespace(); String namespaceLocalName(); }",
                "demo/JsonSpecific.java", "package demo; "
                    + "@AIaDataObjectJsonSchema(schemaId=\"common\", "
                    + "schemaUrl=\"https://example.org/common_1.json\") "
                    + "public interface JsonSpecific {}",
                "demo/XmlSpecific.java", "package demo; "
                    + "@AIaDataObjectXmlSchema(definitionKind=Kind.TYPE, namespace=\"urn:modern\", "
                    + "namespaceLocalName=\"Common\") public interface XmlSpecific {}");
        List<String> command = new ArrayList<>(List.of("-d", classes.toString()));
        for (var entry : units.entrySet()) {
            Path file = src.resolve(entry.getKey());
            Files.createDirectories(file.getParent());
            Files.writeString(file, entry.getValue());
            command.add(file.toString());
        }
        Assert.assertEquals(compiler.run(null, null, null, command.toArray(String[]::new)), 0);
        var result = AIcDefsCodegenExternalContractIndex.resolve(List.of(classes));
        Assert.assertEquals(result.get("https://example.org/common_1.json").javaType(), "demo.JsonSpecific");
        Assert.assertEquals(result.get("{urn:modern}Common").javaType(), "demo.XmlSpecific");
    }

    /** All representation identities of one contract must resolve to one symbol. */
    @Test
    public void testUnifiedSourceAndCompiledContractIdentities() throws Exception {
        String locJson = "https://example.org/jsondefs/sample_2.jsondef.schema.json";
        String locYaml = "https://example.org/yamldefs/sample_18.yamldef.schema.json";
        String locXml = "{urn:xml:other}Sample";
        var locIdentities = Set.of(locJson, locYaml, locXml);
        Path locRoot = Files.createTempDirectory("defs-unified-identities-");
        Path locJava = locRoot.resolve("src/product/java.gen/demo");
        Path locPython = locRoot.resolve("src/product/python.gen/demo");
        Files.createDirectories(locJava);
        Files.createDirectories(locPython);
        String locMetadata = "@AIaDataObjectJsonSchema(schemaId=\"urn:json:id\", schemaVersion=2, schemaUrl=\"" + locJson + "\")\n"
                + "@AIaDataObjectYamlSchema(schemaId=\"urn:yaml:id\", schemaVersion=18, schemaUrl=\"" + locYaml + "\")\n"
                + "@AIaDataObjectXmlSchema(definitionKind=Kind.TYPE, namespace=\"urn:xml:other\", namespaceLocalName=\"Sample\")\n";
        Path locSource = locJava.resolve("Sample.java");
        Files.writeString(locSource, "package demo;\n" + locMetadata + "public interface Sample {}\n");
        Files.writeString(locPython.resolve("sample.py"), "@AIaDataObjectJsonSchema(schema_id='urn:json:id', schema_url='" + locJson + "')\n"
                + "@AIaDataObjectYamlSchema(schema_id='urn:yaml:id', schema_url='" + locYaml + "')\n"
                + "@AIaDataObjectXmlSchema(definition_kind=Kind.TYPE, namespace='urn:xml:other', namespace_local_name='Sample')\nclass Sample:\n    pass\n");
        var locSourceIndex = AIcDefsCodegenExternalContractIndex.resolve(List.of(locRoot), locIdentities);
        Assert.assertEquals(locSourceIndex.keySet(), locIdentities);
        for (var locSymbol : locSourceIndex.values()) {
            Assert.assertEquals(locSymbol.javaType(), "demo.Sample");
            Assert.assertEquals(locSymbol.pythonModule(), "demo.sample");
            Assert.assertEquals(locSymbol.pythonType(), "Sample");
        }
        // Compile fixture declarations, not a standalone Java test program.
        Files.writeString(locSource, "package demo; import java.lang.annotation.*;\n"
                + "@Retention(RetentionPolicy.RUNTIME) @interface AIaDataObjectJsonSchema { String schemaId(); int schemaVersion(); String schemaUrl(); }\n"
                + "@Retention(RetentionPolicy.RUNTIME) @interface AIaDataObjectYamlSchema { String schemaId(); int schemaVersion(); String schemaUrl(); }\n"
                + "enum Kind { TYPE, ELEMENT }\n"
                + "@Retention(RetentionPolicy.RUNTIME) @interface AIaDataObjectXmlSchema { Kind definitionKind(); String namespace(); String namespaceLocalName(); }\n"
                + locMetadata + "public interface Sample {}\n");
        Path locBinary = locRoot.resolve("binary");
        Files.createDirectories(locBinary);
        var locCompiler = ToolProvider.getSystemJavaCompiler();
        Assert.assertNotNull(locCompiler, "JDK needed to produce the fixture");
        Assert.assertEquals(locCompiler.run(null, null, null, "-d", locBinary.toString(), locSource.toString()), 0);
        var locCompiledIndex = AIcDefsCodegenExternalContractIndex.resolve(List.of(locBinary), locIdentities);
        Assert.assertEquals(locCompiledIndex.keySet(), locIdentities);
        for (var locSymbol : locCompiledIndex.values())
            Assert.assertEquals(locSymbol.javaType(), "demo.Sample");
    }

    @Test
    public void testEnumWithConstantsAndMetaclassInCustomPackage() throws Exception {
        Path root = Files.createTempDirectory("defs-custom-enum-");
        Path java = root.resolve("java.gen/custom/vendor/Choice.java");
        Path python = root.resolve("site-packages/custom/vendor/choice_module.py");
        Files.createDirectories(java.getParent());
        Files.createDirectories(python.getParent());
        var identity = new eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey(
                new eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(
                        null, List.of(), "choice", "1"), List.of(), "Choice");
        Files.writeString(java, "package custom.vendor;\n"
                + "@AIaDataObject(schemaName=\"choice\", schemaIdentityVersion=\"1\", typeName=\"Choice\")\n"
                + "public enum Choice { ONE }");
        Files.writeString(python, "from enum import Enum as Base\nclass Constants:\n    pass\n"
                + "class DifferentName(str, Base, metaclass=CustomMeta):\n"
                + "    __data_object__ = AIcdDataObject(schema_name='choice', schema_identity_version='1', type_name='Choice')\n"
                + "    ONE = 'one'\n");
        var selected = AIcDefsCodegenExternalContractIndex.resolveStructured(List.of(root), Set.of(identity));
        Assert.assertEquals(selected.get(identity).javaType(), "custom.vendor.Choice");
        Assert.assertEquals(selected.get(identity).pythonModule(), "custom.vendor.choice_module");
        Assert.assertEquals(selected.get(identity).pythonType(), "DifferentName");
    }

    @Test
    public void testActualFrameworkRoleAndModernPythonDecorators() throws Exception {
        Path root = Files.createTempDirectory("defs-custom-role-");
        Path java = root.resolve("java.gen/demo");
        Path python = root.resolve("python.gen/vendor/smartdataobject");
        Files.createDirectories(java);
        Files.createDirectories(python);
        String identity = "https://example.org/role.json";
        String annotation = "@AIaDataObject(schemaName=\"role\", schemaIdentityVersion=\"1\", typeName=\"Read\")\n"
                + "@AIaDataObjectJsonSchema(schemaUrl=\"" + identity + "\")\n";
        Files.writeString(java.resolve("Read.java"), "package demo;\n" + annotation
                + "public interface Read<T extends Object> { void setBusinessOperation(); }");
        Files.writeString(java.resolve("Writer.java"), "package demo;\n" + annotation
                + "public interface Writer<T extends Object> extends Read<T>, "
                + "eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject {}");
        String metadata = "@AIcdDataObject(schema_name='role', schema_identity_version='1', type_name='Read')\n"
                + "@AIaDataObjectJsonSchema(schema_url='" + identity + "')\n";
        Files.writeString(python.resolve("read.py"), "from vendor.smartdataobject.business import Parent\n"
                + metadata + "class CustomName(Parent):\n    def setBusinessOperation(self): ...\n");
        Files.writeString(python.resolve("write.py"), "from .read import CustomName\n"
                + "from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject as Writable\n"
                + metadata + "class Writer(CustomName, Writable):\n    pass\n");
        Files.writeString(python.resolve("implementation.py"), "from .write import Writer\n"
                + "from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding as Binding\n"
                + "@Binding(readContracts=(CustomName,))\n" + metadata
                + "class Implementation(Writer):\n    pass\n");
        var selected = AIcDefsCodegenExternalContractIndex.resolve(List.of(root), Set.of(identity)).get(identity);
        Assert.assertEquals(selected.javaType(), "demo.Read");
        Assert.assertEquals(selected.pythonModule(), "vendor.smartdataobject.read");
        Assert.assertEquals(selected.pythonType(), "CustomName");
    }

    /**
     * Create a generated-looking annotated Java interface.
     * @param directory Java generated-source package directory
     * @param name test interface name
     * @param uri XSD namespace/schema URL
     * @param parent optional comma-separated interface parents
     * @param writable whether to add the mutable SDO method
     * @throws IOException on filesystem errors
     */
    private static void javaSource(Path directory, String name, String uri,
            String parent, boolean writable) throws IOException {
        Files.writeString(directory.resolve(name + ".java"),
                "package demo;\n@AIaDataObject(schemaName=\"" + uri + "\", schemaIdentityVersion=\"1\", typeName=\"SharedType\")\n"
                + "@AIaDataObjectXmlSchema(definitionKind=K.TYPE, namespace=\"" + uri
                + "\", namespaceLocalName=\"SharedType\")\n"
                + "public interface " + name + (parent.isEmpty() ? "" : " extends " + parent)
                + " {" + (writable ? "void setName(String value);" : "") + "}\n");
    }

    /**
     * Create an annotated Python generated-source class.
     * @param directory Python generated module directory
     * @param stem Python module stem
     * @param name Python class name
     * @param uri XSD namespace/schema URL
     * @param parent Python base class
     * @param writable whether to add the mutable SDO method
     * @throws IOException on filesystem errors
     */
    private static void pythonSource(Path directory, String stem, String name,
            String uri, String parent, boolean writable) throws IOException {
        Files.writeString(directory.resolve(stem + ".py"),
                pythonDefinition(name, uri, parent, writable));
    }

    /**
     * Build a Python annotated DataObject declaration.
     * @param name generated class name
     * @param uri XSD namespace/schema URL
     * @param parent Python base class
     * @param writable whether the class exposes writable setters
     * @return valid generated-style Python class source
     */
    private static String pythonDefinition(String name, String uri, String parent, boolean writable) {
        return "@AIcdDataObject(schema_name='" + uri + "', schema_identity_version='1', type_name='SharedType')\n"
                + "@AIaDataObjectXmlSchema(definition_kind=K.TYPE, namespace='"
                + uri + "', namespace_local_name='SharedType')\n"
                + "class " + name + "(" + parent + "):\n"
                + (writable ? "    def setName(self, value): ...\n" : "    pass\n");
    }
    @Test
    public void testElementAndTypeOccupyDistinctSymbolSpaces() throws Exception {
        Path locRoot = Files.createTempDirectory("defs-element-contract-");
        Path locJava = locRoot.resolve("src/product/java.gen/demo");
        Path locPython = locRoot.resolve("src/product/python.gen/demo");
        Files.createDirectories(locJava);
        Files.createDirectories(locPython);
        for (String locKind : List.of("TYPE", "ELEMENT")) {
            String locName = "Sample" + locKind;
            Files.writeString(locJava.resolve(locName + ".java"),
                    "package demo;\n@AIaDataObject(schemaName=\"sample\", schemaIdentityVersion=\"1\", typeName=\"" + locName + "\")\n"
                    + "@AIaDataObjectXmlSchema(definitionKind=Kind." + locKind
                    + ", namespace=\"urn:example\", namespaceLocalName=\"Sample\")\npublic interface "
                    + locName + " {}\n");
            Files.writeString(locPython.resolve(locName.toLowerCase(java.util.Locale.ROOT) + ".py"),
                    "@AIcdDataObject(schema_name='sample', schema_identity_version='1', type_name='" + locName + "')\n"
                    + "@AIaDataObjectXmlSchema(definition_kind=Kind."
                    + locKind + ", namespace='urn:example', namespace_local_name='Sample')\nclass " + locName + ":\n    pass\n");
        }
        var locResult = AIcDefsCodegenExternalContractIndex.resolve(List.of(locRoot));
        Assert.assertEquals(locResult.get("{urn:example}Sample").javaType(), "demo.SampleTYPE");
        Assert.assertEquals(locResult.get("xml:element:{urn:example}Sample").javaType(), "demo.SampleELEMENT");
        Assert.assertEquals(locResult.get("xml:element:{urn:example}Sample").pythonType(), "SampleELEMENT");
    }
}
