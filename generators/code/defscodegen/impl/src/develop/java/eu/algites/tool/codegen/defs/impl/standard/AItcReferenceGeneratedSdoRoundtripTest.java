package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.lib.naming.convention.AIiNameConventionCatalog;
import eu.algites.lib.naming.convention.AIcdNameConventionProviderResolutionContext;
import eu.algites.lib.naming.convention.AIiNameConventionCatalogProviderFactory;
import eu.algites.lib.factory.cpdiscovery.AIsCategoryProviderDiscovery;

import com.fasterxml.jackson.databind.ObjectMapper;
import eu.algites.lib.data.dataobject.AIiDataObject;
import eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObject;
import eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectBindingRegistry;
import eu.algites.lib.data.smartdataobject.impl.common.AIiSmartDataObjectFormatBindingProvider;
import eu.algites.lib.data.smartdataobject.impl.common.AIsSmartDataObjectDataTree;
import eu.algites.lib.data.smartdataobject.impl.format.json.AIcJsonFormatBindingProvider;
import eu.algites.lib.data.smartdataobject.impl.format.yaml.AIcYamlFormatBindingProvider;
import eu.algites.lib.data.smartdataobject.impl.format.xml.AIcXmlFormatBindingProvider;
import eu.algites.tool.codegen.defs.impl.cli.AIcDefsCodegenCanonicalCli;
import eu.algites.tool.codegen.sdo.impl.standard.AIcSdoCodegenService;
import java.io.StringReader;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import javax.tools.ToolProvider;
import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.SchemaFactory;
import org.testng.Assert;
import org.testng.annotations.Test;

/** End-to-end Java generation and typed binding of the shared reference fixture. */
public final class AItcReferenceGeneratedSdoRoundtripTest {
    private static final String RESOURCE = "/eu/algites/tool/codegen/testdata/";
    private static final String WIRE = "/eu/algites/lib/data/smartdataobject/impl/format/xml/variant-value_1.xsd";
    private static final String PACKAGE = "example.referencephase10";

    @Test
    public void generatedReferenceRoundtrips() throws Exception {
        Path locRoot = Files.createTempDirectory("reference-java-sdo-");
        try {
            Path locCanonical = Path.of("generators/code/defscodegen/intf/src/product/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json");
            Path locCheckout = Path.of("").toAbsolutePath();
            while (locCheckout != null && !Files.isRegularFile(locCheckout.resolve(locCanonical)))
                locCheckout = locCheckout.getParent();
            Assert.assertNotNull(locCheckout, "Missing canonical schema checkout");
            Files.createDirectories(locRoot.resolve(locCanonical).getParent());
            Files.copy(locCheckout.resolve(locCanonical), locRoot.resolve(locCanonical));
            Path locProduct = Files.createDirectories(locRoot.resolve("artifact/src/product"));
            Files.createFile(locRoot.resolve("artifact/modustro-artifact.yml"));
            var locArgs = new ArrayList<String>(List.of("--repository-root=" + locRoot));
            Path locXsd = null;
            for (String locKind : List.of("jsondefs", "yamldefs", "xmldefs")) {
                String locSingular = locKind.substring(0, locKind.length() - 1);
                String locFile = "codegen-reference_1." + (locKind.equals("xmldefs") ? "xsd" : locSingular + ".schema.json");
                Path locTarget = locProduct.resolve(locKind).resolve(PACKAGE.replace('.', '/')).resolve(locFile);
                Files.createDirectories(locTarget.getParent());
                Files.writeString(locTarget, resource(RESOURCE + locFile));
                locArgs.add("--defs-input-paths:" + locKind + "=" + locRoot.relativize(locProduct.resolve(locKind)));
                locArgs.add("--input-schema-naming-convention:" + locKind + "=algites-" + locSingular + "-schema-versioned-file-name_1");
                locArgs.add("--naming-conventions-file:" + locKind + "=classpath:algites-" + locSingular + "-name-conventions.yml");
                if (locKind.equals("xmldefs")) {
                    locXsd = locTarget;
                    Files.writeString(locTarget.resolveSibling("variant-value_1.xsd"), resource(WIRE));
                }
            }
            for (String locLanguage : List.of("java")) {
                locArgs.add("--dointf-naming-convention:" + locLanguage + "=algites-" + locLanguage + "-gen-intf-versioned-file-name_1");
                locArgs.add("--output-enum-technology-naming-convention:" + locLanguage + "=algites-" + locLanguage + "-gen-enum-versioned-file-name_1");
                locArgs.add("--common-codegen-naming-convention:" + locLanguage + "=algites-" + locLanguage + "-codegen-common_1");
                locArgs.add("--defs-codegen-naming-convention:" + locLanguage + "=algites-" + locLanguage + "-defscodegen-standard_1");
                locArgs.add("--naming-conventions-file:" + locLanguage + "=classpath:algites-" + locLanguage + "-name-conventions.yml");
                locArgs.add("--naming-conventions-file:codegen_common_" + locLanguage + "=classpath:algites-" + locLanguage + "-common-codegen-conventions.yml");
                locArgs.add("--naming-conventions-file:codegen_defs_" + locLanguage + "=classpath:algites-" + locLanguage + "-defs-codegen-conventions.yml");
                locArgs.add("--defs-dependency-paths=artifact");
                locArgs.add("--dointf-output-dir=artifact/src/product/" + locLanguage + ".gen");
            }
            Assert.assertEquals(AIcDefsCodegenCanonicalCli.run(locArgs), 0);
            Path locRead = locProduct.resolve("java.gen");
            Path locSdo = Files.createDirectories(locRoot.resolve("sdo"));
            Path locClasses = Files.createDirectories(locRoot.resolve("classes"));
            compile(locRead, locClasses);
            var locNames = namingCatalog("java", "algites", null);
            var locCommon = namingCatalog("java:commoncodegen", "algites", null);
            var locSdo = namingCatalog("java:sdocodegen", "algites", null);
            var locService = new AIcSdoCodegenService("algites-java-gen-intf-versioned-file-name_1", "algites-java-gen-data-intf-versioned-file-name_1", "algites-java-gen-data-class-versioned-file-name_1", "algites-java-codegen-common_1", locCommon, "algites-java-sdocodegen-standard_1", locSdo);
            var locImplementations = new ArrayList<String>();
            try (var locLoader = new URLClassLoader(new URL[]{locClasses.toUri().toURL()}, getClass().getClassLoader())) {
                for (Path locSource : sources(locRead)) {
                    Class<?> locContract = locLoader.loadClass(className(locRead, locSource));
                    if (!AIcSdoCodegenService.isSdoInput(locContract)) continue;
                    var locResult = locService.generate(locContract, "d",
                            locNames,
                            locNames,
                            locNames, "", "");
                    for (var locGenerated : List.of(locResult.mutableInterface(), locResult.implementation())) {
                        Path locTarget = locSdo.resolve(locGenerated.relativePath());
                        Files.createDirectories(locTarget.getParent());
                        Files.writeString(locTarget, locGenerated.source());
                    }
                    locImplementations.add(className(locSdo, locSdo.resolve(locResult.implementation().relativePath())));
                }
            }
            Assert.assertFalse(locImplementations.isEmpty(), "No SDO implementations generated");
            compile(locSdo, locClasses);
            // Compile the graph assertions against the actual generated read-only contract.
            Path locGraphSources = Files.createDirectories(locRoot.resolve("graph-assertions"));
            Files.writeString(locGraphSources.resolve("AIsGeneratedReferenceGraphAssertions.java"),
                    resource("/eu/algites/tool/codegen/defs/impl/standard/AIsGeneratedReferenceGraphAssertions.java"));
            compile(locGraphSources, locClasses);
            try (var locLoader = new URLClassLoader(new URL[]{locClasses.toUri().toURL()}, getClass().getClassLoader())) {
                var locBuilder = AIcSmartDataObjectBindingRegistry.builder();
                for (String locImplementation : locImplementations)
                    locBuilder.register(locLoader.loadClass(locImplementation).asSubclass(AIcSmartDataObject.class));
                var locRegistry = locBuilder.build();
                var locContract = locLoader.loadClass(PACKAGE + ".AIigCodegenReference_1").asSubclass(AIiDataObject.class);
                var locSchemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
                locSchemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
                locSchemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "file");
                var locSchema = locSchemaFactory.newSchema(locXsd.toFile());
                Object locExpected = normalize(new ObjectMapper().readValue(resource(RESOURCE + "reference.json"), Map.class));
                List<AIiSmartDataObjectFormatBindingProvider> locProviders = List.of(
                        new AIcJsonFormatBindingProvider(), new AIcYamlFormatBindingProvider(), new AIcXmlFormatBindingProvider());
                List<String> locDocuments = List.of("reference.json", "reference.yml", "reference.xml");
                for (int locIndex = 0; locIndex < locProviders.size(); locIndex++) {
                    var locProvider = locProviders.get(locIndex);
                    var locObject = locProvider.createUnmarshaller().unmarshal(resource(RESOURCE + locDocuments.get(locIndex)), locContract, locRegistry);
                    Assert.assertTrue(locContract.isInstance(locObject));
                    Assert.assertEquals(locContract.getMethod("getName").invoke(locObject), "Reference example");
                    var locTree = AIsSmartDataObjectDataTree.toData(locObject, locRegistry);
                    Assert.assertEquals(normalize(locTree), locExpected, locProvider.getFormatId());
                    String locEncoded = locProvider.createMarshaller().marshal(locObject, locRegistry);
                    if (locProvider instanceof AIcXmlFormatBindingProvider) {
                        locSchema.newValidator().validate(new StreamSource(new StringReader(locEncoded)));
                        var locFactory = javax.xml.parsers.DocumentBuilderFactory.newInstance();
                        locFactory.setNamespaceAware(true);
                        locFactory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
                        var locXml = locFactory.newDocumentBuilder().parse(
                                new org.xml.sax.InputSource(new StringReader(locEncoded)));
                        var locRootElement = locXml.getDocumentElement();
                        var locElements = new ArrayList<org.w3c.dom.Element>();
                        for (var locNode = locRootElement.getFirstChild(); locNode != null; locNode = locNode.getNextSibling())
                            if (locNode instanceof org.w3c.dom.Element locElement) locElements.add(locElement);
                        Assert.assertEquals(locElements.subList(0, 4).stream()
                                .map(org.w3c.dom.Element::getLocalName).toList(),
                                List.of("Name", "Revision", "Ratio", "Active"));
                        locRootElement.insertBefore(locElements.get(1), locElements.get(0));
                        Assert.expectThrows(org.xml.sax.SAXException.class, () -> locSchema.newValidator()
                                .validate(new javax.xml.transform.dom.DOMSource(locXml)));
                    }
                    var locDecoded = locProvider.createUnmarshaller().unmarshal(locEncoded, locContract, locRegistry);
                    Assert.assertEquals(normalize(AIsSmartDataObjectDataTree.toData(locDecoded, locRegistry)), locExpected, locProvider.getFormatId());
                }
                String locExchange = System.getenv("ALGITES_INTEROP_DIR");
                String locPhase = System.getenv("ALGITES_INTEROP_PHASE");
                if (locExchange != null) {
                    Assert.assertTrue("produce".equals(locPhase) || "consume".equals(locPhase));
                    Path locDirectory = Path.of(locExchange);
                    Files.createDirectories(locDirectory);
                    String locFixture = resource(RESOURCE + "reference-interop.json");
                    Object locInteropExpected = normalize(new ObjectMapper().readValue(locFixture, Map.class));
                    var locSeed = locProviders.get(0).createUnmarshaller().unmarshal(locFixture, locContract, locRegistry);
                    Assert.assertEquals(normalize(AIsSmartDataObjectDataTree.toData(locSeed, locRegistry)), locInteropExpected);
                    for (int locInput = 0; locInput < 3; locInput++) {
                        if ("produce".equals(locPhase)) {
                            Files.writeString(locDirectory.resolve("java-" + locDocuments.get(locInput)),
                                    locProviders.get(locInput).createMarshaller().marshal(locSeed, locRegistry));
                            continue;
                        }
                        for (String locProducer : List.of("java", "python")) {
                            String locIncoming = Files.readString(locDirectory.resolve(locProducer + "-" + locDocuments.get(locInput)));
                            if (locInput == 2) locSchema.newValidator().validate(new StreamSource(new StringReader(locIncoming)));
                            var locIncomingObject = locProviders.get(locInput).createUnmarshaller().unmarshal(locIncoming, locContract, locRegistry);
                            Assert.assertEquals(normalize(AIsSmartDataObjectDataTree.toData(locIncomingObject, locRegistry)), locInteropExpected);
                            for (int locOutput = 0; locOutput < 3; locOutput++) {
                                String locEncoded = locProviders.get(locOutput).createMarshaller().marshal(locIncomingObject, locRegistry);
                                if (locOutput == 2) locSchema.newValidator().validate(new StreamSource(new StringReader(locEncoded)));
                                var locDecoded = locProviders.get(locOutput).createUnmarshaller().unmarshal(locEncoded, locContract, locRegistry);
                                Assert.assertEquals(normalize(AIsSmartDataObjectDataTree.toData(locDecoded, locRegistry)), locInteropExpected);
                                Files.writeString(locDirectory.resolve(locProducer + "-" + locInput + "-java-" + locDocuments.get(locOutput)), locEncoded);
                            }
                        }
                    }
                }
                var locGraph = new AIcJsonFormatBindingProvider().createUnmarshaller().unmarshal(
                        resource(RESOURCE + "reference.json"), locContract, locRegistry);
                @SuppressWarnings("unchecked")
                Map<String, ?> locGraphData = new ObjectMapper().readValue(resource(RESOURCE + "reference.json"), Map.class);
                try {
                    locLoader.loadClass("eu.algites.tool.codegen.defs.impl.standard.AIsGeneratedReferenceGraphAssertions")
                            .getMethod("verify", AIcSmartDataObject.class, Map.class, AIcSmartDataObjectBindingRegistry.class)
                            .invoke(null, locGraph, locGraphData, locRegistry);
                } catch (java.lang.reflect.InvocationTargetException aError) {
                    if (aError.getCause() instanceof Exception locException) throw locException;
                    if (aError.getCause() instanceof Error locError) throw locError;
                    throw aError;
                }
            }
        } finally {
            try (var locWalk = Files.walk(locRoot)) {
                for (Path locPath : locWalk.sorted(Comparator.reverseOrder()).toList()) Files.delete(locPath);
            }
        }
    }

    /** Compare numeric values independently of the parser's Java number class. */
    private static Object normalize(Object aValue) {
        if (aValue instanceof Number locNumber)
            return List.of(locNumber instanceof Byte || locNumber instanceof Short || locNumber instanceof Integer
                    || locNumber instanceof Long || locNumber instanceof java.math.BigInteger ? "integer" : "decimal",
                    new java.math.BigDecimal(locNumber.toString()).stripTrailingZeros());
        if (aValue instanceof Map<?, ?> locMap) {
            var locResult = new java.util.LinkedHashMap<Object, Object>();
            locMap.forEach((aKey, aItem) -> locResult.put(aKey, normalize(aItem)));
            return locResult;
        }
        if (aValue instanceof List<?> locList) return List.of("list", locList.stream().map(AItcReferenceGeneratedSdoRoundtripTest::normalize).toList());
        return aValue;
    }

    private static String resource(String aName) throws Exception {
        try (var locStream = AItcReferenceGeneratedSdoRoundtripTest.class.getResourceAsStream(aName)) {
            Assert.assertNotNull(locStream, "Missing packaged resource: " + aName);
            return new String(locStream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static List<Path> sources(Path aRoot) throws Exception {
        try (var locWalk = Files.walk(aRoot)) {
            return locWalk.filter(aPath -> aPath.toString().endsWith(".java")).sorted().toList();
        }
    }

    private static String className(Path aRoot, Path aSource) {
        String locRelative = aRoot.relativize(aSource).toString();
        return locRelative.substring(0, locRelative.length() - 5).replace(java.io.File.separatorChar, '.');
    }

    private static void compile(Path aSource, Path aClasses) throws Exception {
        var locCompiler = ToolProvider.getSystemJavaCompiler();
        Assert.assertNotNull(locCompiler, "A JDK is required for generated-source tests");
        var locArguments = new ArrayList<String>(List.of("-proc:none", "-encoding", "UTF-8", "-classpath",
                System.getProperty("java.class.path") + java.io.File.pathSeparator + aClasses, "-d", aClasses.toString()));
        var locSources = sources(aSource);
        Assert.assertFalse(locSources.isEmpty(), "No Java sources in " + aSource);
        locArguments.addAll(locSources.stream().map(Path::toString).toList());
        Assert.assertEquals(locCompiler.run(null, null, null, locArguments.toArray(String[]::new)), 0, "Generated Java compilation failed");
    }

    /** Resolves the explicitly selected test provider, including a custom source if supplied. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static AIiNameConventionCatalog<?> namingCatalog(String aCategory, String aProvider,
            AIcdNameConventionProviderResolutionContext aContext) {
        return (AIiNameConventionCatalog<?>) AIsCategoryProviderDiscovery.getRegistry().getInstance(
                (Class) AIiNameConventionCatalogProviderFactory.class, aCategory, aProvider, aContext);
    }
}
