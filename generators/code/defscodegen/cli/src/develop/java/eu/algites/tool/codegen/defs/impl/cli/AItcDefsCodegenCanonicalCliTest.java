package eu.algites.tool.codegen.defs.impl.cli;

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

    /** Selected foreign XML wrappers are structural lists, not generated nominal types. */
    @Test
    public void selectedXmlCollectionWrapperAcrossPackages() throws Exception {
        Path locTool = Path.of("").toAbsolutePath();
        Path locSuffix = Path.of("generators/code/defscodegen/intf/src/product/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json");
        while (locTool != null && !Files.isRegularFile(locTool.resolve(locSuffix))) locTool = locTool.getParent();
        Assert.assertNotNull(locTool, "Missing Defs source checkout");
        Path locRepository = Files.createTempDirectory("defs-wrapper-test");
        try {
            Path locSchema = locRepository.resolve(locSuffix);
            Files.createDirectories(locSchema.getParent());
            Files.copy(locTool.resolve(locSuffix), locSchema);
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
                    "--dointf-naming-convention:java=algites-java-gen-intf-versioned-file-name_1",
                    "--output-enum-technology-naming-convention:java=algites-java-gen-enum-versioned-file-name_1",
                    "--common-codegen-naming-convention:java=algites-java-codegen-common_1",
                    "--defs-codegen-naming-convention:java=algites-java-defscodegen-standard_1",
                    "--naming-conventions-file:java=classpath:algites-java-name-conventions.yml",
                    "--naming-conventions-file:codegen_common_java=classpath:algites-java-common-codegen-conventions.yml",
                    "--naming-conventions-file:codegen_defs_java=classpath:algites-java-defs-codegen-conventions.yml",
                    "--dointf-naming-convention:python=algites-python-gen-intf-versioned-file-name_1",
                    "--output-enum-technology-naming-convention:python=algites-python-gen-enum-versioned-file-name_1",
                    "--common-codegen-naming-convention:python=algites-python-codegen-common_1",
                    "--defs-codegen-naming-convention:python=algites-python-defscodegen-standard_1",
                    "--naming-conventions-file:python=classpath:algites-python-name-conventions.yml",
                    "--naming-conventions-file:codegen_common_python=classpath:algites-python-common-codegen-conventions.yml",
                    "--naming-conventions-file:codegen_defs_python=classpath:algites-python-defs-codegen-conventions.yml",
                    "--defs-dependency-paths:java=artifact", "--defs-dependency-paths:python=artifact",
                    "--input-schema-naming-convention:xmldefs=algites-xmldef-schema-versioned-file-name_1",
                    "--naming-conventions-file:xmldefs=classpath:algites-xmldef-name-conventions.yml",
                    "--defs-input-paths:java=artifact/src/product/xmldefs",
                    "--defs-input-paths:python=artifact/src/product/xmldefs",
                    "--technology-dointf-output-dir:java=artifact/src/product/java.gen",
                    "--technology-dointf-output-dir:python=artifact/src/product/python.gen")), 0);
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
                var locXml = locGetter.getAnnotation(eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema.class);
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
            Assert.assertTrue(Files.isRegularFile(locOutput.resolve("python.gen/demo/aiig_model_1.py")));
            Assert.assertTrue(Files.isRegularFile(locOutput.resolve("python.gen/demo/aiig_ordinary_1.py")));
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
        Path locTool = Path.of("").toAbsolutePath();
        Path locSuffix = Path.of("generators/code/defscodegen/intf/src/product/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json");
        while (locTool != null && !Files.isRegularFile(locTool.resolve(locSuffix))) locTool = locTool.getParent();
        Assert.assertNotNull(locTool, "Missing Defs source checkout");
        Path locRepository = Files.createTempDirectory("defs-registry-test");
        try {
            Path locSchema = locRepository.resolve(locSuffix);
            Files.createDirectories(locSchema.getParent());
            Files.copy(locTool.resolve(locSuffix), locSchema);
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
                    "--dointf-naming-convention:java=algites-java-gen-intf-versioned-file-name_1",
                    "--output-enum-technology-naming-convention:java=algites-java-gen-enum-versioned-file-name_1",
                    "--common-codegen-naming-convention:java=algites-java-codegen-common_1",
                    "--defs-codegen-naming-convention:java=algites-java-defscodegen-standard_1",
                    "--naming-conventions-file:java=classpath:algites-java-name-conventions.yml",
                    "--naming-conventions-file:codegen_common_java=classpath:algites-java-common-codegen-conventions.yml",
                    "--naming-conventions-file:codegen_defs_java=classpath:algites-java-defs-codegen-conventions.yml",
                    "--dointf-naming-convention:python=algites-python-gen-intf-versioned-file-name_1",
                    "--output-enum-technology-naming-convention:python=algites-python-gen-enum-versioned-file-name_1",
                    "--common-codegen-naming-convention:python=algites-python-codegen-common_1",
                    "--defs-codegen-naming-convention:python=algites-python-defscodegen-standard_1",
                    "--naming-conventions-file:python=classpath:algites-python-name-conventions.yml",
                    "--naming-conventions-file:codegen_common_python=classpath:algites-python-common-codegen-conventions.yml",
                    "--naming-conventions-file:codegen_defs_python=classpath:algites-python-defs-codegen-conventions.yml",
                    "--defs-dependency-paths:java=artifact", "--defs-dependency-paths:python=artifact",
                    "--input-schema-naming-convention:jsondefs=algites-jsondef-schema-versioned-file-name_1",
                    "--naming-conventions-file:jsondefs=classpath:algites-jsondef-name-conventions.yml",
                    "--defs-input-paths:java=artifact/src/product/jsondefs",
                    "--defs-input-paths:python=artifact/src/product/jsondefs",
                    "--technology-dointf-output-dir:java=artifact/src/product/java.gen",
                    "--technology-dointf-output-dir:python=artifact/src/product/python.gen");
            Assert.assertEquals(AIcDefsCodegenCanonicalCli.run(args), 0);
            Path locOutput = locRepository.resolve("artifact/src/product");
            String java = Files.readString(locOutput.resolve("java.gen/demo/AIigModel_1.java"));
            String python = Files.readString(locOutput.resolve("python.gen/demo/aiig_model_1.py"));
            for (String token : List.of("AIigRevision_1", "AIigRevision_2", "AIigDetail_1")) {
                Assert.assertTrue(java.contains(token), token);
                Assert.assertTrue(python.contains(token), token);
            }
            Assert.assertTrue(Files.readString(locOutput.resolve("python.gen/demo/owner/aiig_revision_1.py")).contains("AIigModel_1"));
            Assert.assertFalse(java.contains("AIxPendingContract") || python.contains("AIxPendingContract"));
            Files.copy(locRoot.resolve("owner/revision_1.jsondef.schema.json"),
                    locRoot.resolve("owner/duplicate_1.jsondef.schema.json"));
            try {
                AIcDefsCodegenCanonicalCli.run(args);
                Assert.fail("Duplicate document URI was accepted");
            } catch (IllegalArgumentException ex) {
                Assert.assertTrue(ex.getMessage().contains("Duplicate schema URI"), ex.getMessage());
            }
            Assert.assertEquals(Files.readString(locOutput.resolve("python.gen/demo/aiig_model_1.py")), python);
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
}
