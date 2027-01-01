package eu.algites.tool.codegen.defs.impl.cli;

import eu.algites.lib.naming.convention.AIiNameConventionCatalog;
import eu.algites.lib.naming.convention.AIcdNameConventionProviderResolutionContext;
import eu.algites.lib.naming.convention.AIiNameConventionCatalogProviderFactory;
import eu.algites.lib.factory.cpdiscovery.AIsCategoryProviderDiscovery;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.Map;
import javax.tools.ToolProvider;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.SchemaKey;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Java/Python paired contract index regressions: neither technology may choose
 * a mutable SDO or the generic contract instead of the derived XML Defs type.
 *
 * @author linhart1
 */
public final class AItcDefsCodegenExternalContractIndexTest {
    static AIcDefsCodegenExternalContractIndex.NativeNaming naming() throws IOException {
        var locJava = namingCatalog("java", "algites", null);
        var locPython = namingCatalog("python", "algites", null);
        var locSchema = eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenSchemaIdentity.standardCatalog();
        return new AIcDefsCodegenExternalContractIndex.NativeNaming(
                Map.of("java", locJava, "python", locPython),
                Map.of("java", Map.of("common_interface", "algites-java-gen-intf-versioned-type-name_1",
                        "business_parent", "algites-java-intf-type-name_1", "enum", "algites-java-gen-enum-versioned-type-name_1",
                        "nested_interface", "algites-java-gen-intf-nested-type-name_1",
                        "nested_enum", "algites-java-gen-enum-nested-type-name_1"),
                        "python", Map.of("common_interface", "algites-python-gen-intf-versioned-type-name_1",
                                "business_parent", "algites-python-intf-type-name_1", "enum", "algites-python-gen-enum-versioned-type-name_1")),
                Set.of("jsondefs", "yamldefs", "xmldefs"),
                (aNamespace, aLocation) -> eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenSchemaIdentity.extractDeclared(
                        aNamespace.isEmpty() ? aLocation : aNamespace, aLocation, locSchema, "standard-schema-identity_1"));
    }

    @Test
    public void testMalformedSourceDiagnosticNamesActualFile() throws Exception {
        Path locRoot = Files.createTempDirectory("defs-invalid-contract-");
        Path locValid = locRoot.resolve("AValid.java");
        Path locBroken = locRoot.resolve("ZBroken.java");
        Files.writeString(locValid, "package demo; interface AValid {}");
        Files.writeString(locBroken, "package demo;\n\ninterface ZBroken<T {}");
        IOException locException = Assert.expectThrows(IOException.class,
                () -> AIcDefsCodegenExternalContractIndex.resolve(List.of(locRoot), null, naming()));
        Assert.assertTrue(locException.getMessage().contains(locBroken + ":3:"),
                locException.getMessage());
        Assert.assertFalse(locException.getMessage().contains(locValid.toString()),
                locException.getMessage());
    }

    @Test
    public void testNestedJavaSourceContracts() throws Exception {
        Path locRoot = Files.createTempDirectory("defs-nested-java-contracts-");
        Path locSource = locRoot.resolve("src/product/java.gen/demo/AIigCompany_2.java");
        Files.createDirectories(locSource.getParent());
        Files.writeString(locSource, """
                package demo;
                import eu.algites.lib.data.dataobject.AIiDataObject;
                import eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject;
                @AIaDataObject()
                @AIaDataObjectJsonSchema(schemaId="demo.company", schemaVersion=2, schemaUrl="https://example.org/company")
                public interface AIigCompany_2 extends AIiDataObject {
                    @AIaDataObject()
                    interface AIigAddress extends AIiDataObject {
                        @AIaDataObject()
                        @AIaDataObjectJsonSchema(schemaId="demo.company#/properties/address/properties/location",
                            schemaVersion=2, schemaUrl="https://example.org/company")
                        interface AIigLocation extends AIiDataObject {}
                        enum AIngMode { ONE }
                        sealed interface AIigChoice permits AIigText, AIigNumber {}
                        @AIaDataObject() non-sealed interface AIigText extends AIigChoice {}
                        @AIaDataObject() non-sealed interface AIigNumber extends AIigChoice {}
                        sealed interface AIigCommonChoice permits AIigCommonText {}
                        @AIaDataObject() non-sealed interface AIigCommonText extends AIigCommonChoice {}
                        interface AIigHelper {}
                        @AIaDataObject()
                        interface AIigWritable extends AIigLocation, AIiTypedSmartDataObject {}
                    }
                    @AIaDataObject()
                    interface AIigOffice extends AIiDataObject {
                        @AIaDataObject()
                        interface AIigLocation extends AIiDataObject {}
                    }
                }
                """);
        var locSchema = new SchemaKey(null, List.of("demo"), "company", "2");
        Map<TypeKey, String> locExpected = new java.util.LinkedHashMap<>(Map.of(
                new TypeKey(locSchema, List.of(), "Company"), "AIigCompany_2",
                new TypeKey(locSchema, List.of("Company"), "Address"), "AIigCompany_2.AIigAddress",
                new TypeKey(locSchema, List.of("Company", "Address"), "Location"), "AIigCompany_2.AIigAddress.AIigLocation",
                new TypeKey(locSchema, List.of("Company", "Office"), "Location"), "AIigCompany_2.AIigOffice.AIigLocation",
                new TypeKey(locSchema, List.of("Company", "Address"), "Mode"), "AIigCompany_2.AIigAddress.AIngMode",
                new TypeKey(locSchema, List.of("Company", "Address"), "Choice"), "AIigCompany_2.AIigAddress.AIigChoice",
                new TypeKey(locSchema, List.of("Company", "Address"), "Text"), "AIigCompany_2.AIigAddress.AIigText",
                new TypeKey(locSchema, List.of("Company", "Address"), "Number"), "AIigCompany_2.AIigAddress.AIigNumber",
                new TypeKey(locSchema, List.of("Company"), "Office"), "AIigCompany_2.AIigOffice"));
        locExpected.put(new TypeKey(locSchema, List.of("Company", "Address"), "CommonChoice"), "AIigCompany_2.AIigAddress.AIigCommonChoice");
        locExpected.put(new TypeKey(locSchema, List.of("Company", "Address"), "CommonText"), "AIigCompany_2.AIigAddress.AIigCommonText");
        var locResult = AIcDefsCodegenExternalContractIndex.resolveStructured(List.of(locRoot), null, naming());
        Assert.assertEquals(locResult.keySet(), locExpected.keySet());
        for (var locEntry : locExpected.entrySet()) {
            var locContract = locResult.get(locEntry.getKey());
            Assert.assertEquals(locContract.identity(), locEntry.getKey());
            Assert.assertEquals(locContract.javaType(), "demo." + locEntry.getValue());
        }
        var locAliases = AIcDefsCodegenExternalContractIndex.resolve(List.of(locRoot),
                Set.of("https://example.org/company#/properties/address/properties/location"), naming());
        Assert.assertEquals(locAliases.get("https://example.org/company#/properties/address/properties/location").javaType(),
                "demo.AIigCompany_2.AIigAddress.AIigLocation");
        Path locClasses = locRoot.resolve("classes");
        Files.createDirectories(locClasses);
        Path locAnnotations = locSource.resolveSibling("FixtureAnnotations.java");
        Files.writeString(locAnnotations, """
                package demo;
                import java.lang.annotation.*;
                @Retention(RetentionPolicy.RUNTIME) @interface AIaDataObject {}
                @Retention(RetentionPolicy.RUNTIME) @interface AIaDataObjectJsonSchema {
                    String schemaId(); int schemaVersion(); String schemaUrl();
                }
                """);
        Path locDataObject = locRoot.resolve("fixtures/eu/algites/lib/data/dataobject/AIiDataObject.java");
        Path locSmartObject = locRoot.resolve("fixtures/eu/algites/lib/data/smartdataobject/AIiTypedSmartDataObject.java");
        Files.createDirectories(locDataObject.getParent());
        Files.createDirectories(locSmartObject.getParent());
        Files.writeString(locDataObject, "package eu.algites.lib.data.dataobject; public interface AIiDataObject {}");
        Files.writeString(locSmartObject, "package eu.algites.lib.data.smartdataobject; public interface AIiTypedSmartDataObject {}");
        var locCompiler = ToolProvider.getSystemJavaCompiler();
        Assert.assertNotNull(locCompiler);
        Assert.assertEquals(locCompiler.run(null, null, null, "-d", locClasses.toString(),
                locSource.toString(), locAnnotations.toString(), locDataObject.toString(), locSmartObject.toString()), 0);
        var locCompiled = AIcDefsCodegenExternalContractIndex.resolveStructured(List.of(locClasses), null, naming());
        Assert.assertEquals(locCompiled, locResult);
        Assert.assertEquals(AIcDefsCodegenExternalContractIndex.resolve(List.of(locClasses),
                locAliases.keySet(), naming()), locAliases);
        var locVariant = AIcDefsCodegenCompiledContractReader.readAll(
                locClasses.resolve("demo/AIigCompany_2$AIigAddress$AIigText.class"), naming());
        Assert.assertTrue(locVariant.stream().anyMatch(aContract ->
                aContract.symbol().equals("demo.AIigCompany_2.AIigAddress.AIigText")
                && aContract.parents().equals(Set.of("demo.AIigCompany_2.AIigAddress.AIigChoice"))));

    }

    @Test
    public void testRootChoiceContractsAcrossFiles() throws Exception {
        Path locRoot = Files.createTempDirectory("defs-root-choice-");
        Path locPackage = locRoot.resolve("src/product/java.gen/demo");
        Files.createDirectories(locPackage);
        Path locChoice = locPackage.resolve("AIigChoice_2.java");
        Path locVariant = locPackage.resolve("AIigText_2.java");
        Files.writeString(locChoice, "package demo; @interface AIaDataObject {} public sealed interface AIigChoice_2 permits AIigText_2 {}");
        Files.writeString(locVariant, "package demo; @AIaDataObject public non-sealed interface AIigText_2 extends AIigChoice_2 {}");
        var locSource = AIcDefsCodegenExternalContractIndex.resolveStructured(List.of(locRoot), null, naming());
        for (String locName : List.of("Choice", "Text")) {
            var locKey = new TypeKey(new SchemaKey(null, List.of("demo"),
                    locName.toLowerCase(java.util.Locale.ROOT), "2"), List.of(), locName);
            Assert.assertEquals(locSource.get(locKey).javaType(), "demo.AIig" + locName + "_2");
        }
        Path locClasses = locRoot.resolve("classes");
        Files.createDirectories(locClasses);
        Assert.assertEquals(ToolProvider.getSystemJavaCompiler().run(null, null, null,
                "-d", locClasses.toString(), locChoice.toString(), locVariant.toString()), 0);
        Assert.assertEquals(AIcDefsCodegenExternalContractIndex.resolveStructured(List.of(locClasses), null, naming()), locSource);
    }

    @Test
    public void testJavaOnlyExternalRootContract() throws Exception {
        Path locRoot = Files.createTempDirectory("defs-java-only-contract-");
        Path locSource = locRoot.resolve("src/product/java.gen/demo");
        Files.createDirectories(locSource);
        String locUri = "https://example.org/contracts/customer";
        Files.writeString(locSource.resolve("AIigCustomer_2.java"), """
                package demo;
                @AIaDataObject(schemaPathPrefix="public")
                @AIaDataObjectJsonSchema(schemaId="demo.customer", schemaVersion=2, schemaUrl="%s")
                public interface AIigCustomer_2 {}
                """.formatted(locUri));
        var locContracts = AIcDefsCodegenCanonicalCli.existingContracts(
                List.of(locRoot), Set.of(locUri), naming());
        var locContract = locContracts.get(locUri);
        Assert.assertNotNull(locContract);
        Assert.assertEquals(locContract.javaType(), "demo.AIigCustomer_2");
        Assert.assertNotNull(locContract.identity());
    }

    @Test
    public void testConfiguredNativeContractIdentity() throws Exception {
        var locJava = namingCatalog("java", "algites", null);
        var locPython = namingCatalog("python", "algites", null);
        var locNaming = new AIcDefsCodegenExternalContractIndex.NativeNaming(
                Map.of("java", locJava, "python", locPython),
                Map.of("java", Map.of("common_interface", "algites-java-gen-intf-versioned-file-name_1",
                        "business_parent", "algites-java-intf-file-name_1"),
                        "python", Map.of("common_interface", "algites-python-gen-intf-versioned-file-name_1",
                                "business_parent", "algites-python-intf-file-name_1")),
                Set.of("jsondefs"), (aNamespace, aLocation) -> null);
        Path locRoot = Files.createTempDirectory("defs-native-contract-");
        Path locJavaDir = locRoot.resolve("src/product/java.gen/demo");
        Path locPythonDir = locRoot.resolve("src/product/python.gen/demo");
        Files.createDirectories(locJavaDir);
        Files.createDirectories(locPythonDir);
        String locUri = "https://example.org/contracts/customer";
        Files.writeString(locJavaDir.resolve("AIigCustomer_2.java"), """
                package demo;
                @AIaDataObject(schemaPathPrefix="public")
                @AIaDataObjectJsonSchema(schemaId="demo.customer", schemaVersion=2, schemaUrl="%s")
                public interface AIigCustomer_2 {}
                """.formatted(locUri));
        Files.writeString(locPythonDir.resolve("aiig_customer_2.py"), """
                @AIaDataObject(schema_path_prefix="public")
                @AIaDataObjectJsonSchema(schema_id="demo.customer", schema_version=2, schema_url="%s")
                class AIigCustomer_2:
                    pass
                """.formatted(locUri));
        var locFound = AIcDefsCodegenExternalContractIndex.resolve(List.of(locRoot), Set.of(locUri), locNaming).get(locUri);
        Assert.assertNotNull(locFound);
        Assert.assertEquals(locFound.javaType(), "demo.AIigCustomer_2");
        Assert.assertEquals(locFound.identity().schemaIdentity().schemaPathComponents(), List.of("demo"));
        Assert.assertEquals(locFound.identity().schemaIdentity().schemaName(), "customer");
        Assert.assertEquals(locFound.identity().schemaIdentity().schemaVersion(), "2");
        Assert.assertEquals(locFound.identity().schemaIdentity().schemaPathPrefix(), "public");
        Assert.assertEquals(locFound.identity().typeName(), "Customer");
        Path locManualJava = locRoot.resolve("src/product/java/demo/AIiOrder.java");
        Path locManualPython = locRoot.resolve("src/product/python/demo/aii_order.py");
        Files.createDirectories(locManualJava.getParent());
        Files.createDirectories(locManualPython.getParent());
        Files.writeString(locManualJava, """
                package demo;
                import eu.algites.lib.data.dataobject.AIiDataObject;
                public interface AIiOrder extends AIiDataObject {}
                """);
        Files.writeString(locManualPython, """
                from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
                class AIiOrder(AIiDataObject, abstract=True):
                    pass
                """);
        var locManualKey = new eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey(
                new eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(
                        null, List.of("demo"), "order", null), List.of(), "Order");
        var locManual = AIcDefsCodegenExternalContractIndex.resolveStructured(List.of(locRoot), Set.of(locManualKey), locNaming).get(locManualKey);
        Assert.assertNotNull(locManual);
        Assert.assertEquals(locManual.javaType(), "demo.AIiOrder");
    }

    @Test
    public void testStructuredContractPairsDistinctSourceAliases() throws Exception {
        Path root = Files.createTempDirectory("defs-structured-contract-");
        Path java = root.resolve("contracts/arbitrary/demo");
        Path python = root.resolve("python.gen/demo");
        Files.createDirectories(java);
        Files.createDirectories(python);
        String json = "https://example.org/jsondef";
        String yaml = "https://example.org/yamldef";
        Files.writeString(java.resolve("Read.java"), """
                package demo;
                @AIaDataObject(description="Contract (read-only)", schemaPathPrefix="public")
                @AIaDataObjectJsonSchema(schemaId="domain.sub.Schema#/$defs/Read", schemaVersion=2, schemaUrl="%s")
                @AIaDataObjectYamlSchema(schemaId="domain.sub.Schema#/$defs/Read", schemaVersion=2, schemaUrl="%s")
                public interface Read {}
                """.formatted(json, yaml));
        String source = """
                class Read:
                    __data_object__ = AIcdDataObject(schema_path_prefix="public")
                    __yaml_schema__ = AIaDataObjectYamlSchema(schema_id="domain.sub.Schema#/$defs/Read", schema_version=2, schema_url="%s")
                """.formatted(yaml);
        Files.writeString(python.resolve("read.py"), source);
        var key = new eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey(
                new eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(
                        "public", List.of("domain", "sub"), "Schema", "2"), List.of(), "Read");
        var expected = new AIcDefsCodegenExternalContractIndex.ContractSymbols("demo.Read", key);
        Assert.assertEquals(AIcDefsCodegenExternalContractIndex.resolve(List.of(java.getParent()), Set.of(json, yaml), naming()),
                Map.of(json, expected, yaml, expected));
        Assert.assertEquals(AIcDefsCodegenExternalContractIndex.resolveStructured(List.of(java.getParent()), Set.of(key), naming()),
                Map.of(key, expected));
        Files.writeString(python.resolve("other.py"), source.replace("schema_version=2", "schema_version=3"));
        Assert.assertEquals(AIcDefsCodegenExternalContractIndex.resolve(List.of(java.getParent()), Set.of(yaml), naming()), Map.of(yaml, expected));
        Files.writeString(python.resolve("private.py"), source.replace("schema_path_prefix=\"public\"", "schema_path_prefix=\"private\""));
        Assert.assertEquals(AIcDefsCodegenExternalContractIndex.resolveStructured(List.of(java.getParent()), Set.of(key), naming()), Map.of(key, expected));
    }

    /**
     * Verify inheritance-aware selection of a representation-specific contract
     * in both languages, without relying on a naming profile's class prefix.
     *
     * @throws Exception if test data cannot be created or source indexing fails
     */
    @Test
    public void testDerivedJavaReadOnlySelectedIndependently() throws Exception {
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
        var result = AIcDefsCodegenExternalContractIndex.resolve(List.of(root), null, naming());
        Assert.assertEquals(result.get(id).javaType(), "demo.XmlInterface");
    }

    /**
     * Independently reject ambiguous unrelated Java and Python contracts.
     *
     * @throws Exception if test data cannot be created or source indexing fails
     */
    @Test
    public void testUnrelatedJavaContractsRemainAmbiguousAndPythonIgnored() throws Exception {
        Path root = Files.createTempDirectory("defs-unrelated-contracts-");
        String uri = "https://example.org/contracts/shared_1.xsd";
        Path java = root.resolve("sample/src/product/java.gen/demo");
        Path python = root.resolve("sample/src/product/python.gen/demo");
        Files.createDirectories(java);
        Files.createDirectories(python);
        javaSource(java, "FirstContract", uri, "", false);
        javaSource(java, "SecondContract", uri, "", false);
        try {
            AIcDefsCodegenExternalContractIndex.resolve(List.of(root), null, naming());
            Assert.fail("Unrelated Java contracts were silently merged");
        } catch (IllegalArgumentException expected) {
            Assert.assertTrue(expected.getMessage().contains("unrelated candidates"));
            Assert.assertTrue(expected.getMessage().contains("java"));
        }
        Files.delete(java.resolve("FirstContract.java"));
        Files.delete(java.resolve("SecondContract.java"));
        pythonSource(python, "first_contract", "FirstContract", uri, "object", false);
        pythonSource(python, "second_contract", "SecondContract", uri, "object", false);
        Files.writeString(python.resolve("invalid.py"), "not Python source !");
        Assert.assertTrue(AIcDefsCodegenExternalContractIndex.resolveStructured(List.of(root), null, naming()).isEmpty());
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
                List.of(root), Set.of(parentId), naming());
        Assert.assertEquals(onlyRequired.size(), 1);
        Assert.assertEquals(onlyRequired.get(parentId).javaType(), "demo.NamingParent");
        try {
            AIcDefsCodegenExternalContractIndex.resolve(List.of(root),
                    Set.of("{" + security + "}SharedType"), naming());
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
        Assert.assertEquals(AIcDefsCodegenExternalContractIndex.resolve(List.of(root), Set.of(), naming()).size(), 0);
        var selected = AIcDefsCodegenExternalContractIndex.resolve(
                List.of(root), Set.of("{urn:needed}SharedType"), naming());
        Assert.assertEquals(selected.get("{urn:needed}SharedType").javaType(), "demo.NeededParent");
        try {
            AIcDefsCodegenExternalContractIndex.resolve(
                    List.of(root), Set.of("{urn:unrelated}SharedType"), naming());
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
    public void testCustomJavaNaming() throws Exception {
        Path root = Files.createTempDirectory("defs-custom-naming-");
        Path java = root.resolve("src/product/java.gen/demo");
        Path python = root.resolve("src/product/python.gen/demo");
        Files.createDirectories(java);
        Files.createDirectories(python);
        String url = "https://example.org/schema/demo.json";
        Files.writeString(java.resolve("CustomInterface.java"),
                "package demo;\n@AIaDataObject()\n"
                + "@AIaDataObjectJsonSchema(schemaId=\"demo#/$defs/SharedType\", schemaUrl=\"" + url + "\")\n"
                + "public interface CustomInterface {}\n");
        Files.writeString(python.resolve("custom_module.py"),
                "@AIaDataObjectJsonSchema(schema_id='demo#/$defs/SharedType', schema_url='" + url + "')\n"
                + "class CompletelyDifferentName:\n    pass\n");
        var result = AIcDefsCodegenExternalContractIndex.resolve(List.of(root), null, naming());
        Assert.assertEquals(result.get(url).javaType(), "demo.CustomInterface");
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
                + "String schemaPathPrefix() default \"\"; "
                + "}",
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
                "package example.contracts; @annotations.AIaDataObject(schemaPathPrefix=\"public\") "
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
                List.of(binaries), Set.of("{urn:published}SharedType"), naming());
        Assert.assertEquals(index.size(), 1);
        Assert.assertEquals(index.get("{urn:published}SharedType").javaType(),
                "example.contracts.XmlReadOnly");
        var identity = index.get("{urn:published}SharedType").identity();
        Assert.assertNull(identity.schemaIdentity().schemaPathPrefix());
        Assert.assertEquals(identity.schemaIdentity().schemaPathComponents(), List.of());
        Assert.assertEquals(identity.schemaIdentity().schemaName(), "published");
        Assert.assertNull(identity.schemaIdentity().schemaVersion());
        Assert.assertEquals(identity.typePathComponents(), List.of());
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
                + "@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema("
                + "schemaId=\"common#/$defs/Common\",schemaUrl=\"" + url + "\")\n"
                + "public interface JsonSpecific {}\n");
        Files.writeString(java.resolve("XmlSpecific.java"),
                "package demo;\n"
                + "@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema("
                + "definitionKind=K.TYPE, namespace=\"urn:modern\", "
                + "namespaceLocalName=\"Common\")\n"
                + "public interface XmlSpecific {}\n");
        Files.writeString(python.resolve("json_specific.py"),
                "@AIaDataObjectJsonSchema(\n"
                + "    schema_id='common#/$defs/Common', schema_url='" + url + "')\nclass JsonSpecific:\n    pass\n");
        Files.writeString(python.resolve("xml_specific.py"),
                "@AIaDataObjectXmlSchema("
                + "definition_kind=K.TYPE, namespace='urn:modern', namespace_local_name='Common')\nclass XmlSpecific:\n    pass\n");
        var result = AIcDefsCodegenExternalContractIndex.resolve(List.of(root), null, naming());
        Assert.assertEquals(result.get(url).javaType(), "demo.JsonSpecific");
        Assert.assertEquals(result.get("{urn:modern}Common").javaType(), "demo.XmlSpecific");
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
                    + "@AIaDataObjectJsonSchema(schemaId=\"common#/$defs/Common\", "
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
        var result = AIcDefsCodegenExternalContractIndex.resolve(List.of(classes), null, naming());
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
        String locMetadata = "@AIaDataObjectJsonSchema(schemaId=\"domain.sample#/$defs/Sample\", schemaVersion=2, schemaUrl=\"" + locJson + "\")\n"
                + "@AIaDataObjectYamlSchema(schemaId=\"domain.sample#/$defs/Sample\", schemaVersion=18, schemaUrl=\"" + locYaml + "\")\n"
                + "@AIaDataObjectXmlSchema(definitionKind=Kind.TYPE, namespace=\"urn:xml:other\", namespaceLocalName=\"Sample\")\n";
        Path locSource = locJava.resolve("Sample.java");
        Files.writeString(locSource, "package demo;\n" + locMetadata + "public interface Sample {}\n");
        Files.writeString(locPython.resolve("sample.py"), "@AIaDataObjectJsonSchema(schema_id='domain.sample#/$defs/Sample', schema_version=2, schema_url='" + locJson + "')\n"
                + "@AIaDataObjectYamlSchema(schema_id='domain.sample#/$defs/Sample', schema_version=18, schema_url='" + locYaml + "')\n"
                + "@AIaDataObjectXmlSchema(definition_kind=Kind.TYPE, namespace='urn:xml:other', namespace_local_name='Sample')\nclass Sample:\n    pass\n");
        var locSourceIndex = AIcDefsCodegenExternalContractIndex.resolve(List.of(locRoot), locIdentities, naming());
        Assert.assertEquals(locSourceIndex.keySet(), locIdentities);
        for (var locSymbol : locSourceIndex.values()) {
            Assert.assertEquals(locSymbol.javaType(), "demo.Sample");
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
        var locCompiledIndex = AIcDefsCodegenExternalContractIndex.resolve(List.of(locBinary), locIdentities, naming());
        Assert.assertEquals(locCompiledIndex.keySet(), locIdentities);
        for (var locSymbol : locCompiledIndex.values())
            Assert.assertEquals(locSymbol.javaType(), "demo.Sample");
    }

    @Test
    public void testEnumInCustomPackage() throws Exception {
        Path root = Files.createTempDirectory("defs-custom-enum-");
        Path java = root.resolve("arbitrary/contracts/custom/vendor/AIngChoice_1.java");
        Path python = root.resolve("site-packages/custom/vendor/choice_module.py");
        Files.createDirectories(java.getParent());
        Files.createDirectories(python.getParent());
        var identity = new eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey(
                new eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(
                        null, List.of("custom", "vendor"), "choice", "1"), List.of(), "Choice");
        Files.writeString(java, "package custom.vendor;\n"
                + "@AIaDataObject()\n"
                + "public enum AIngChoice_1 { ONE }");
        Files.writeString(python, "from enum import Enum as Base\nclass Constants:\n    pass\n"
                + "class AIngChoice_1(str, Base, metaclass=CustomMeta):\n"
                + "    ONE = 'one'\n");
        var selected = AIcDefsCodegenExternalContractIndex.resolveStructured(List.of(root), Set.of(identity), naming());
        Assert.assertEquals(selected.get(identity).javaType(), "custom.vendor.AIngChoice_1");
    }

    @Test
    public void testActualJavaFrameworkRole() throws Exception {
        Path root = Files.createTempDirectory("defs-custom-role-");
        Path java = root.resolve("java.gen/demo");
        Path python = root.resolve("python.gen/vendor/smartdataobject");
        Files.createDirectories(java);
        Files.createDirectories(python);
        String identity = "https://example.org/role.json";
        String annotation = "@AIaDataObject()\n"
                + "@AIaDataObjectJsonSchema(schemaId=\"role#/$defs/Read\", schemaVersion=1, schemaUrl=\"" + identity + "\")\n";
        Files.writeString(java.resolve("Read.java"), "package demo;\n" + annotation
                + "public interface Read<T extends Object> { void setBusinessOperation(); }");
        Files.writeString(java.resolve("Writer.java"), "package demo;\n" + annotation
                + "public interface Writer<T extends Object> extends Read<T>, "
                + "eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject {}");
        String metadata = "@AIcdDataObject()\n"
                + "@AIaDataObjectJsonSchema(schema_id='role#/$defs/Read', schema_version=1, schema_url='" + identity + "')\n";
        Files.writeString(python.resolve("read.py"), "from vendor.smartdataobject.business import Parent\n"
                + metadata + "class CustomName(Parent):\n    def setBusinessOperation(self): ...\n");
        Files.writeString(python.resolve("write.py"), "from .read import CustomName\n"
                + "from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject as Writable\n"
                + metadata + "class Writer(CustomName, Writable):\n    pass\n");
        Files.writeString(python.resolve("implementation.py"), "from .write import Writer\n"
                + "from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding as Binding\n"
                + "@Binding(readContracts=(CustomName,))\n" + metadata
                + "class Implementation(Writer):\n    pass\n");
        var selected = AIcDefsCodegenExternalContractIndex.resolve(List.of(root), Set.of(identity), naming()).get(identity);
        Assert.assertEquals(selected.javaType(), "demo.Read");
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
                "package demo;\n@AIaDataObject()\n"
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
        return "@AIcdDataObject()\n"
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
                    "package demo;\n@AIaDataObject()\n"
                    + "@AIaDataObjectXmlSchema(definitionKind=Kind." + locKind
                    + ", namespace=\"urn:example\", namespaceLocalName=\"Sample\")\npublic interface "
                    + locName + " {}\n");
            Files.writeString(locPython.resolve(locName.toLowerCase(java.util.Locale.ROOT) + ".py"),
                    "@AIcdDataObject()\n"
                    + "@AIaDataObjectXmlSchema(definition_kind=Kind."
                    + locKind + ", namespace='urn:example', namespace_local_name='Sample')\nclass " + locName + ":\n    pass\n");
        }
        var locResult = AIcDefsCodegenExternalContractIndex.resolve(List.of(locRoot), null, naming());
        Assert.assertEquals(locResult.get("{urn:example}Sample").javaType(), "demo.SampleTYPE");
        Assert.assertEquals(locResult.get("xml:element:{urn:example}Sample").javaType(), "demo.SampleELEMENT");
    }

    /** Resolves the explicitly selected test provider, including a custom source if supplied. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static AIiNameConventionCatalog<?> namingCatalog(String aCategory, String aProvider,
            AIcdNameConventionProviderResolutionContext aContext) {
        return (AIiNameConventionCatalog<?>) AIsCategoryProviderDiscovery.getRegistry().getInstance(
                (Class) AIiNameConventionCatalogProviderFactory.class, aCategory, aProvider, aContext);
    }
}
