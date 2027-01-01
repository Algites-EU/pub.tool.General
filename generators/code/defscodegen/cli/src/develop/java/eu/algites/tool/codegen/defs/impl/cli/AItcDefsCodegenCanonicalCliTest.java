package eu.algites.tool.codegen.defs.impl.cli;

import eu.algites.lib.naming.convention.AIiNameConventionCatalog;
import eu.algites.lib.naming.convention.AIcdNameConventionProviderResolutionContext;
import eu.algites.lib.naming.convention.AIiNameConventionCatalogProviderFactory;
import eu.algites.lib.factory.cpdiscovery.AIsCategoryProviderDiscovery;

import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Regression checks for the independent Java native Defs CLI argument contract.
 * The Python CLI uses the same qualified settings and check option spelling.
 *
 * @author linhart1
 */
public final class AItcDefsCodegenCanonicalCliTest {
    /** Rejects an invocation without an output technology. */
    @Test
    public void testCanonicalSchemaFromClasspath() throws Exception {
        Path locBatch = Files.createTempDirectory("defs-schema-resource-");
        Path locSchema = AIcDefsCodegenStandardCli.canonicalSchema(locBatch);
        Assert.assertEquals(locSchema.getParent(), locBatch);
        try (var locResource = AIcDefsCodegenStandardCli.class.getClassLoader().getResourceAsStream(
                "eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json")) {
            Assert.assertNotNull(locResource);
            Assert.assertEquals(Files.readAllBytes(locSchema), locResource.readAllBytes());
        }
    }

    @Test
    public void AIcJavaCanonicalCliRequiresOutputTechnology() throws Exception {
        try {
            AIcDefsCodegenCanonicalCli.run(List.of());
            Assert.fail("Missing output technology was accepted");
        } catch (IllegalArgumentException expected) {
            Assert.assertTrue(expected.getMessage().contains("ALG-CDG-DEFS-ERR-00485"));
        }
    }

    /** Rejects an old or misspelled parameter rather than silently interpreting it. */
    @Test
    public void AIcJavaCanonicalCliRejectsUnknownArguments() throws Exception {
        try {
            AIcDefsCodegenCanonicalCli.run(List.of("--unexpected"));
            Assert.fail("Unknown CLI parameter was accepted");
        } catch (IllegalArgumentException expected) {
            Assert.assertTrue(expected.getMessage().contains("--unexpected"));
        }
    }

    /** Reject foreign output and dependency selectors before touching generated output. */
    @Test
    public void nativeOnlyJavaCli() throws Exception {
        Path locRepository = Files.createTempDirectory("defs-java-isolation-");
        try {
            for (String locOption : List.of(
                    "--dointf-output-dir:python=artifact/src/product/python.gen",
                    "--technology-dointf-output-dir:java=artifact/src/product/java.gen",
                    "--defs-dependency-paths:python=missing",
                    "--defs-dependency-artifacts:python=missing",
                    "--defs-input-paths:python=missing",
                    "--defs-input-artifacts:python=missing",
                    "--defs-input-paths=missing",
                    "--schema-input-dir:xmldefs=missing")) {
                try {
                    AIcDefsCodegenCanonicalCli.run(List.of("--repository-root=" + locRepository,
                            "--dointf-output-dir=artifact/src/product/java.gen", locOption));
                    Assert.fail("Foreign technology option was accepted: " + locOption);
                } catch (IllegalArgumentException locFailure) {
                    Assert.assertTrue(locFailure.getMessage().contains("ALG-CDG-DEFS-ERR-00491"), locFailure.getMessage());
                }
                Assert.assertFalse(Files.exists(locRepository.resolve("artifact")));
            }
        } finally {
            Files.delete(locRepository);
        }
    }

    /** Generate a versioned hierarchy, compile it and recover its complete TypeKeys. */
    @Test
    public void generatedNestedContractRoundTrip() throws Exception {
        Path locTool = Path.of("").toAbsolutePath();
        Path locSuffix = Path.of("generators/code/defscodegen/intf/src/product/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json");
        while (locTool != null && !Files.isRegularFile(locTool.resolve(locSuffix))) locTool = locTool.getParent();
        Assert.assertNotNull(locTool, "Missing Defs source checkout");
        Path locRepository = Files.createTempDirectory("defs-hierarchical-roundtrip-");
        try {
            Path locSettings = locTool.resolve("generators/code/profile/algites/src/product/config/eu/algites/tool/codegen/defs/defscodegen-java.settings");
            Path locNamingRoot = locTool.resolveSibling("pub.lib.General").resolve(
                    "naming/convention/profile/algites/src/product/config/eu/algites/lib/naming/convention/sourcecode");
            String locCatalog = Files.readString(locNamingRoot.resolve("algites-java-name-conventions.yml"));
            String locProfile = "algites-java-gen-intf-nested-type-name_1";
            String locCustom = "test-java-versioned-nested-type-name_1";
            String locStart = "      - name: " + locProfile + "\n";
            int locBegin = locCatalog.indexOf(locStart);
            Assert.assertTrue(locBegin >= 0);
            int locEnd = locCatalog.indexOf("      - name:", locBegin + locStart.length());
            String locVersioned = locCatalog.substring(locBegin, locEnd)
                    .replace(locProfile, locCustom)
                    .replace("Value: algites-java-gen-intf-file-name_1",
                            "Value: algites-java-gen-intf-versioned-file-name_1");
            Path locCustomCatalog = locRepository.resolve("custom-java-name-conventions.yml");
            Files.writeString(locCustomCatalog, locCatalog.substring(0, locEnd)
                    + locVersioned + locCatalog.substring(locEnd));
            Path locStandard;
            try (var locFiles = Files.walk(locTool.resolveSibling("pub.lib.General").resolve("naming/convention"))) {
                locStandard = locFiles.filter(aPath -> aPath.getFileName().toString().equals("standard-conventions.yml")
                        && aPath.toString().contains("/src/product/config/")).findFirst().orElseThrow();
            }
            Files.copy(locStandard, locRepository.resolve("standard-conventions.yml"));

            Path locInput = locRepository.resolve("artifact/src/product/jsondefs/demo");
            Files.createDirectories(locInput);
            Files.createFile(locRepository.resolve("artifact/modustro-artifact.yml"));
            Files.writeString(locInput.resolve("company_2.jsondef.schema.json"), """
                    {"$id":"https://defs.dev.algites.eu/api/jsondefs/demo/company_2.jsondef.schema.json",
                     "type":"object","properties":{
                       "Address":{"type":"object","properties":{
                         "Location":{"type":"object","properties":{"Street":{"type":"string"}}}}},
                       "Office":{"type":"object","properties":{
                         "Location":{"type":"object","properties":{"City":{"type":"string"}}}}}}}
                    """);
            Assert.assertEquals(AIcDefsCodegenCanonicalCli.run(List.of(
                    "--settings-file=" + locSettings, "--repository-root=" + locRepository,
                    "--naming-conventions-file:sourcecode=" + locCustomCatalog,
                    "--nested-dointf-naming-convention=" + locCustom,
                    "--defs-input-paths:jsondefs=artifact/src/product/jsondefs",
                    "--dointf-output-dir=artifact/src/product/java.gen")), 0);

            Path locSources = locRepository.resolve("artifact/src/product/java.gen");
            Path locClasses = Files.createDirectory(locRepository.resolve("classes"));
            var locArgs = new java.util.ArrayList<String>(List.of("-d", locClasses.toString()));
            try (var locFiles = Files.walk(locSources)) {
                locFiles.filter(aPath -> aPath.toString().endsWith(".java"))
                        .forEach(aPath -> locArgs.add(aPath.toString()));
            }
            Assert.assertTrue(locArgs.size() > 2, "No generated Java contracts");
            Assert.assertEquals(javax.tools.ToolProvider.getSystemJavaCompiler().run(null, null, null,
                    locArgs.toArray(String[]::new)), 0);

            var locNaming = new AIcDefsCodegenExternalContractIndex.NativeNaming(
                    java.util.Map.of("java", namingCatalog("source-structure", "standard", new AIcdNameConventionProviderResolutionContext(locCustomCatalog.toUri().toURL(), null, null))),
                    java.util.Map.of("java", java.util.Map.of(
                            "common_interface", "algites-java-gen-intf-versioned-file-name_1",
                            "nested_interface", locCustom,
                            "nested_enum", "algites-java-gen-enum-nested-type-name_1",
                            "enum", "algites-java-gen-enum-versioned-file-name_1")),
                    java.util.Set.of("jsondefs"), (aNamespace, aLocation) -> null);
            var locSchema = new eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(
                    null, List.of("demo"), "company", "2");
            var locExpected = java.util.Map.of(
                    new eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey(
                            locSchema, List.of(), "Company"), "demo.AIigCompany_2",
                    new eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey(
                            locSchema, List.of("Company"), "PropertyAddress"), "demo.AIigCompany_2.AIigPropertyAddress_2",
                    new eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey(
                            locSchema, List.of("Company", "PropertyAddress"), "PropertyLocation"), "demo.AIigCompany_2.AIigPropertyAddress_2.AIigPropertyLocation_2",
                    new eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey(
                            locSchema, List.of("Company"), "PropertyOffice"), "demo.AIigCompany_2.AIigPropertyOffice_2",
                    new eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey(
                            locSchema, List.of("Company", "PropertyOffice"), "PropertyLocation"), "demo.AIigCompany_2.AIigPropertyOffice_2.AIigPropertyLocation_2");
            var locSourceIndex = AIcDefsCodegenExternalContractIndex.resolveStructured(List.of(locSources), locExpected.keySet(), locNaming);
            var locBinaryIndex = AIcDefsCodegenExternalContractIndex.resolveStructured(List.of(locClasses), locExpected.keySet(), locNaming);
            Assert.assertEquals(locSourceIndex.keySet(), locExpected.keySet());
            Assert.assertEquals(locBinaryIndex, locSourceIndex);
            for (var locEntry : locExpected.entrySet()) {
                Assert.assertEquals(locBinaryIndex.get(locEntry.getKey()).identity(), locEntry.getKey());
                Assert.assertEquals(locBinaryIndex.get(locEntry.getKey()).javaType(), locEntry.getValue());
            }
            Assert.assertFalse(Files.exists(locRepository.resolve("artifact/src/product/python.gen")));
        } finally {
            try (var locFiles = Files.walk(locRepository)) {
                for (Path locPath : locFiles.sorted(java.util.Comparator.reverseOrder()).toList()) Files.delete(locPath);
            }
        }
    }

    /** Selected foreign XML wrappers are structural lists, not generated nominal types. */
    @Test
    public void selectedXmlCollectionWrapperAcrossPackages() throws Exception {
        Path locRepository = Files.createTempDirectory("defs-wrapper-test");
        try {
            Path locRoot = locRepository.resolve("artifact/src/product/xmldefs/demo");
            Files.createDirectories(locRoot.resolve("owner"));
            Files.createFile(locRepository.resolve("artifact/modustro-artifact.yml"));
            Files.writeString(locRoot.resolve("owner/ids_1.xsd"), """
                    <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
                        xmlns:d="https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/tool/codegen/defs/xmlmetadef/annotations/collection-annotations_1.xmlmetadef.xsd"
                        xmlns:t="urn:owner" targetNamespace="urn:owner" elementFormDefault="qualified">
                      <xs:simpleType name="Id"><xs:restriction base="xs:string"><xs:minLength value="1"/></xs:restriction></xs:simpleType>
                      <xs:complexType name="Ids"><xs:annotation><xs:appinfo>
                        <d:x-algites-defscodegen-collection-wrapper>true</d:x-algites-defscodegen-collection-wrapper>
                      </xs:appinfo></xs:annotation><xs:sequence>
                        <xs:element name="Item" type="t:Id" minOccurs="1" maxOccurs="3"/>
                      </xs:sequence></xs:complexType>
                    </xs:schema>
                    """);
            Files.writeString(locRoot.resolve("model_1.xsd"), """
                    <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
                        xmlns:t="urn:owner" xmlns:c="urn:consumer" targetNamespace="urn:consumer" elementFormDefault="unqualified">
                      <xs:import namespace="urn:owner" schemaLocation="owner/ids_1.xsd"/>
                      <xs:complexType name="Ordinary"><xs:sequence>
                        <xs:element name="Value" type="xs:string"/>
                      </xs:sequence></xs:complexType>
                      <xs:complexType name="Model"><xs:sequence>
                        <xs:element name="Ids" type="t:Ids" minOccurs="0"/>
                        <xs:element name="Ordinary" type="c:Ordinary"/>
                      </xs:sequence></xs:complexType>
                    </xs:schema>
                    """);
            Assert.assertEquals(AIcDefsCodegenCanonicalCli.run(List.of(
                    "--repository-root=" + locRepository,
                    "--dointf-naming-convention=algites-java-gen-intf-versioned-file-name_1",
                    "--output-enum-technology-naming-convention=algites-java-gen-enum-versioned-file-name_1",
                    "--common-codegen-naming-convention=algites-java-codegen-common_1",
                    "--defs-codegen-naming-convention=algites-java-defscodegen-standard_1",
                    "--naming-conventions-file:sourcecode=classpath:algites-java-name-conventions.yml",
                    "--naming-conventions-file:codegen_common=classpath:algites-java-common-codegen-conventions.yml",
                    "--naming-conventions-file:codegen_defs=classpath:algites-java-defs-codegen-conventions.yml",
                    "--defs-dependency-paths=artifact/src/product/xmldefs",
                    "--input-schema-naming-convention:xmldefs=algites-xmldef-schema-versioned-file-name_1",
                    "--naming-conventions-file:xmldefs=classpath:algites-xmldef-name-conventions.yml",
                    "--defs-input-paths:xmldefs=artifact/src/product/xmldefs",
                    "--dointf-output-dir=artifact/src/product/java.gen")), 0);
            Path locOutput = locRepository.resolve("artifact/src/product");
            Path locClasses = Files.createDirectory(locRepository.resolve("classes"));
            var locArguments = new java.util.ArrayList<String>(List.of("-d", locClasses.toString()));
            try (var locSources = Files.walk(locOutput.resolve("java.gen"))) {
                locSources.filter(aPath -> aPath.toString().endsWith(".java"))
                        .forEach(aPath -> locArguments.add(aPath.toString()));
            }
            Assert.assertEquals(javax.tools.ToolProvider.getSystemJavaCompiler().run(null, null, null,
                    locArguments.toArray(String[]::new)), 0);
            try (var locLoader = new java.net.URLClassLoader(
                    new java.net.URL[]{locClasses.toUri().toURL()}, getClass().getClassLoader())) {
                var locModel = locLoader.loadClass("demo.AIigModel_1");
                var locGetter = locModel.getMethod("getIdsList");
                Assert.assertEquals(locGetter.getReturnType(), eu.algites.lib.common.list.AIiBoundedList.class);
                var locGeneric = (java.lang.reflect.ParameterizedType) locGetter.getGenericReturnType();
                var locItem = (java.lang.reflect.WildcardType) locGeneric.getActualTypeArguments()[0];
                Assert.assertEquals(locItem.getUpperBounds()[0], String.class);
                var locXml = locGetter.getAnnotation(eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema.class);
                Assert.assertNotNull(locXml);
                Assert.assertEquals(locXml.collectionItemElementName(), "Item");
                Assert.assertEquals(locXml.collectionItemElementNamespace(), "urn:owner");
                var locField = locGetter.getAnnotation(eu.algites.lib.data.dataobject.AIaDataObjectField.class);
                Assert.assertNotNull(locField);
                Assert.assertEquals(locField.minItemCount(), 1);
                Assert.assertEquals(locField.maxItemCount(), 3);
                Assert.assertEquals(locModel.getMethod("getOrdinary").getReturnType(),
                        locLoader.loadClass("demo.AIigOrdinary_1"));
            }
            try (var locFiles = Files.walk(locOutput)) {
                Assert.assertFalse(locFiles.anyMatch(aPath -> List.of("AIigIds_1.java", "aiig_ids_1.py")
                        .contains(aPath.getFileName().toString())));
            }
        } finally {
            try (var locFiles = Files.walk(locRepository)) {
                for (Path locPath : locFiles.sorted(java.util.Comparator.reverseOrder()).toList()) Files.delete(locPath);
            }
        }
    }
    /** Unanchored roots, versioned pointers and cyclic package references use the source registry. */
    @Test
    public void selectedRootRegistryAcrossPackagesAndVersions() throws Exception {
        Path locRepository = Files.createTempDirectory("defs-registry-test");
        try {
            Path locRoot = locRepository.resolve("artifact/src/product/jsondefs/demo");
            Files.createDirectories(locRoot.resolve("owner"));
            Files.createFile(locRepository.resolve("artifact/modustro-artifact.yml"));
            for (int version : List.of(1,2)) {
                Files.writeString(locRoot.resolve("owner/revision_" + version + ".jsondef.schema.json"), """
                        {"$id":"https://example.org/demo/owner/revision_%d.jsondef.schema.json",
                         "x-algites-schema-id":"demo.revision","x-algites-schema-version":%d,
                         "type":"object","properties":{"Value":{"type":"integer"},
                           "Model":{"$ref":"../model_1.jsondef.schema.json"}},
                         "$defs":{"Detail":{"type":"object","properties":{"Text":{"type":"string"}}}}}
                        """.formatted(version,version));
            }
            Files.writeString(locRoot.resolve("model_1.jsondef.schema.json"), """
                    {"$id":"https://example.org/demo/model_1.jsondef.schema.json",
                     "x-algites-schema-id":"demo.model","x-algites-schema-version":1,
                     "type":"object","properties":{
                       "First":{"$ref":"owner/revision_1.jsondef.schema.json"},
                       "Second":{"$ref":"owner/revision_2.jsondef.schema.json"},
                       "Detail":{"$ref":"owner/revision_1.jsondef.schema.json#/$defs/Detail"}}}
                    """);
            var args = List.of(
                    "--repository-root=" + locRepository,
                    "--dointf-naming-convention=algites-java-gen-intf-versioned-file-name_1",
                    "--output-enum-technology-naming-convention=algites-java-gen-enum-versioned-file-name_1",
                    "--common-codegen-naming-convention=algites-java-codegen-common_1",
                    "--defs-codegen-naming-convention=algites-java-defscodegen-standard_1",
                    "--naming-conventions-file:sourcecode=classpath:algites-java-name-conventions.yml",
                    "--naming-conventions-file:codegen_common=classpath:algites-java-common-codegen-conventions.yml",
                    "--naming-conventions-file:codegen_defs=classpath:algites-java-defs-codegen-conventions.yml",
                    "--defs-dependency-paths=artifact/src/product/jsondefs",
                    "--input-schema-naming-convention:jsondefs=algites-jsondef-schema-versioned-file-name_1",
                    "--naming-conventions-file:jsondefs=classpath:algites-jsondef-name-conventions.yml",
                    "--defs-input-paths:jsondefs=artifact/src/product/jsondefs",
                    "--dointf-output-dir=artifact/src/product/java.gen");
            Assert.assertEquals(AIcDefsCodegenCanonicalCli.run(args), 0);
            Path locOutput = locRepository.resolve("artifact/src/product");
            String java = Files.readString(locOutput.resolve("java.gen/demo/AIigModel_1.java"));
            for (String token : List.of("AIigRevision_1", "AIigRevision_2", "AIigDetail_1")) {
                Assert.assertTrue(java.contains(token), token);
            }
            Assert.assertFalse(java.contains("AIxPendingContract"));
            Files.copy(locRoot.resolve("owner/revision_1.jsondef.schema.json"),
                    locRoot.resolve("owner/duplicate_1.jsondef.schema.json"));
            try {
                AIcDefsCodegenCanonicalCli.run(args);
                Assert.fail("Duplicate document URI was accepted");
            } catch (IllegalArgumentException ex) {
                Assert.assertTrue(ex.getMessage().contains("Duplicate schema URI"), ex.getMessage());
            }
            Assert.assertEquals(Files.readString(locOutput.resolve("java.gen/demo/AIigModel_1.java")), java);
        } finally {
            try (var files = Files.walk(locRepository)) {
                for (Path path : files.sorted(java.util.Comparator.reverseOrder()).toList()) Files.delete(path);
            }
        }
    }
    @Test
    public void AIcExternalSchemaKindUsesExplicitIdentityProfile() throws Exception {
        for (String locKind : List.of("jsondefs", "yamldefs", "xmldefs")) {
            String locIdentifier = "https://example.org/model_2";
            Object locContent = locKind.equals("xmldefs")
                    ? "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\" targetNamespace=\"" + locIdentifier + "\"/>"
                    : java.util.Map.of("$id", locIdentifier);
            var locDocument = classifyDependency(locContent, java.util.Map.of(locKind,
                    java.util.Map.of("identity_from_identifier_profile", "standard-schema-identity_1")));
            Assert.assertEquals(locDocument.kind().name().toLowerCase(java.util.Locale.ROOT), locKind);
            Assert.assertEquals(locDocument.schemaIdentityKey().schemaName(), "model");
            Assert.assertEquals(locDocument.schemaIdentityKey().schemaVersion(), "2");
        }
    }

    @Test
    public void AIcExternalSchemaKindRejectsInvalidCandidates() throws Exception {
        var locProfile = java.util.Map.of("identity_from_identifier_profile", "standard-schema-identity_1");
        var locContent = java.util.Map.of("$id", "urn:example:model_2");
        assertClassificationError(locContent, java.util.Map.of(), "00757");
        assertClassificationError(locContent, java.util.Map.of("xmldefs", locProfile), "00757");
        assertClassificationError(locContent, java.util.Map.of("jsondefs", locProfile, "yamldefs", locProfile), "00758");
        assertClassificationError("<definitions xmlns=\"http://schemas.xmlsoap.org/wsdl/\"/>",
                java.util.Map.of("xmldefs", locProfile), "00759");
        assertClassificationError(List.of(), java.util.Map.of("jsondefs", locProfile), "00759");
    }

    @Test
    public void AIcExternalSchemaKindUsesOfficialLocation() throws Exception {
        var locDocument = classifyDependency(java.util.Map.of("x-algites-schema-source-location", "https://example.org/model_2"),
                java.util.Map.of("yamldefs", java.util.Map.of("identity_from_source_location_profile", "standard-schema-identity_1")));
        Assert.assertEquals(locDocument.kind().name(), "YAMLDEFS");
        Assert.assertEquals(locDocument.schemaIdentityKey().schemaVersion(), "2");
    }

    @Test
    public void AIcPrimarySchemaRequiresExplicitIdentityProfile() throws Exception {
        Path locRoot = Files.createTempDirectory("defs-missing-identity");
        Path locSource = locRoot.resolve("model_2.jsondef.schema.json");
        try {
            Files.writeString(locSource, "{\"$id\":\"https://example.org/model_2\"}");
            var locMethod = AIcDefsCodegenCanonicalCli.class.getDeclaredMethod("documents",
                    Path.class, java.util.Map.class, Path.class);
            locMethod.setAccessible(true);
            var locOptions = java.util.Map.of(
                    "inputs", List.of(java.util.Map.of("kind", "jsondefs", "path", locSource.getFileName().toString())),
                    "input_naming", java.util.Map.of("jsondefs", java.util.Map.of(
                            "profile", "algites-jsondef-schema-versioned-file-name_1")));
            try {
                locMethod.invoke(null, locRoot.resolve("manifest.json"), locOptions, locRoot);
                Assert.fail("Missing primary schema identity configuration was accepted");
            } catch (java.lang.reflect.InvocationTargetException aError) {
                Assert.assertTrue(aError.getCause() instanceof IllegalArgumentException);
                Assert.assertTrue(aError.getCause().getMessage().contains("ALG-CDG-DEFS-ERR-00756"),
                        aError.getCause().getMessage());
            }
        } finally {
            Files.deleteIfExists(locSource);
            Files.deleteIfExists(locRoot);
        }
    }

    private static eu.algites.tool.codegen.defs.impl.standard.AIcdDefsCodegenSourceDocument classifyDependency(
            Object aContent, java.util.Map<String, ?> aSettings) throws Exception {
        var locMethod = AIcDefsCodegenCanonicalCli.class.getDeclaredMethod("classifyDependency",
                String.class, Object.class, java.util.Map.class, Path.class);
        locMethod.setAccessible(true);
        return (eu.algites.tool.codegen.defs.impl.standard.AIcdDefsCodegenSourceDocument) locMethod.invoke(null,
                "cache/wrong.yamldef.schema.json", aContent, java.util.Map.of("input_naming", aSettings),
                Path.of("manifest.json").toAbsolutePath());
    }

    private static void assertClassificationError(Object aContent, java.util.Map<String, ?> aSettings,
            String aCode) throws Exception {
        try {
            classifyDependency(aContent, aSettings);
            Assert.fail("Invalid schema classification was accepted");
        } catch (java.lang.reflect.InvocationTargetException aError) {
            Assert.assertTrue(aError.getCause() instanceof IllegalArgumentException);
            Assert.assertTrue(aError.getCause().getMessage().contains("ALG-CDG-DEFS-ERR-" + aCode),
                    aError.getCause().getMessage());
        }
    }

    /** Resolves the explicitly selected test provider, including a custom source if supplied. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static AIiNameConventionCatalog<?> namingCatalog(String aCategory, String aProvider,
            AIcdNameConventionProviderResolutionContext aContext) {
        return (AIiNameConventionCatalog<?>) AIsCategoryProviderDiscovery.getRegistry().getInstance(
                (Class) AIiNameConventionCatalogProviderFactory.class, aCategory, aProvider, aContext);
    }
}
