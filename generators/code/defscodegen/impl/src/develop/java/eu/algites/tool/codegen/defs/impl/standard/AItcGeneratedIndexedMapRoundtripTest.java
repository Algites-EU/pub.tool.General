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
import org.testng.annotations.DataProvider;

/** End-to-end Java generation and typed binding of the shared reference fixture. */
public final class AItcGeneratedIndexedMapRoundtripTest {
    private static final String RESOURCE = "/eu/algites/tool/codegen/testdata/indexedmaps/";
    private static final String PACKAGE = "example.indexedmapphase10";

    @DataProvider
    public Object[][] scenarios() {
        var locCases = new ArrayList<Object[]>();
        for (String locCase : List.of("scalar", "integer", "number", "boolean", "enumkey", "namedenum", "inlineenum", "namedobject", "inlineobject", "variant", "variantscalar", "list", "set", "nested"))
            for (String locKind : List.of("jsondefs", "yamldefs"))
                locCases.add(new Object[]{locCase, locKind});
        locCases.add(new Object[]{"xml", "xmldefs"});
        return locCases.toArray(Object[][]::new);
    }

    @Test(dataProvider = "scenarios")
    public void generatedIndexedMapRoundtrip(String aCase, String aKind) throws Exception {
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
            for (String locKind : List.of(aKind)) {
                String locSingular = locKind.substring(0, locKind.length() - 1);
                String locFile = "indexed-map_1." + (locKind.equals("xmldefs") ? "xsd" : locSingular + ".schema.json");
                Path locTarget = locProduct.resolve(locKind).resolve(PACKAGE.replace('.', '/')).resolve(locFile);
                Files.createDirectories(locTarget.getParent());
                Files.writeString(locTarget, resource(RESOURCE + aCase + "/" + locFile));
                locArgs.add("--defs-input-paths:" + locKind + "=" + locRoot.relativize(locProduct.resolve(locKind)));
                locArgs.add("--input-schema-naming-convention:" + locKind + "=algites-" + locSingular + "-schema-versioned-file-name_1");
                locArgs.add("--naming-conventions-file:" + locKind + "=classpath:algites-" + locSingular + "-name-conventions.yml");
                if (locKind.equals("xmldefs")) {
                    locXsd = locTarget;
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
            try (var locLoader = new URLClassLoader(new URL[]{locClasses.toUri().toURL()}, getClass().getClassLoader())) {
                var locBuilder = AIcSmartDataObjectBindingRegistry.builder();
                for (String locImplementation : locImplementations)
                    locBuilder.register(locLoader.loadClass(locImplementation).asSubclass(AIcSmartDataObject.class));
                var locRegistry = locBuilder.build();
                var locContract = locLoader.loadClass(PACKAGE + ".AIigIndexedMap_1").asSubclass(AIiDataObject.class);
                var locMapper = new ObjectMapper();
                String locJson = resource(RESOURCE + aCase + "/data.json");
                Map<?, ?> locExpected = locMapper.readValue(locJson, Map.class);
                if (aKind.equals("xmldefs")) {
                    var locProvider = new AIcXmlFormatBindingProvider();
                    var locObject = locProvider.createUnmarshaller().unmarshal(
                            resource(RESOURCE + aCase + "/data.xml"), locContract, locRegistry);
                    Assert.assertEquals(normalize(AIsSmartDataObjectDataTree.toData(locObject, locRegistry)), normalize(locExpected));
                    String locEncoded = locProvider.createMarshaller().marshal(locObject, locRegistry);
                    SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI).newSchema(locXsd.toFile())
                            .newValidator().validate(new StreamSource(new StringReader(locEncoded)));
                    var locDecoded = locProvider.createUnmarshaller().unmarshal(locEncoded, locContract, locRegistry);
                    Assert.assertEquals(normalize(AIsSmartDataObjectDataTree.toData(locDecoded, locRegistry)), normalize(locExpected));
                    return;
                }
                // Both providers must preserve natural object-map shape.
                for (var locProvider : List.<AIiSmartDataObjectFormatBindingProvider>of(
                        new AIcJsonFormatBindingProvider(), new AIcYamlFormatBindingProvider())) {
                    for (String locInput : List.of(locProvider instanceof AIcYamlFormatBindingProvider
                            ? resource(RESOURCE + aCase + "/data.yml") : locJson, "{\"Entries\":{}}")) {
                        var locExpectedInput = new ObjectMapper(new com.fasterxml.jackson.dataformat.yaml.YAMLFactory()).readValue(locInput, Map.class);
                        var locObject = locProvider.createUnmarshaller().unmarshal(locInput, locContract, locRegistry);
                        Assert.assertTrue(locContract.isInstance(locObject));
                        var locEntries = (eu.algites.lib.common.list.AIiMultiMappedList<?>)
                                locContract.getMethod("getEntriesList").invoke(locObject);
                        Assert.assertEquals(locEntries.size(), ((Map<?, ?>) locExpectedInput.get("Entries")).size());
                        for (var locEntry : locEntries) {
                            var locKey = locEntry.getClass().getMethod("_getKey").invoke(locEntry);
                            Assert.assertSame(locEntries.getOneKeyMap().get(locKey).get(0), locEntry);
                            if (aCase.equals("nested")) {
                                var inner = (eu.algites.lib.common.list.AIiMultiMappedList<?>)
                                        locEntry.getClass().getMethod("_getValue").invoke(locEntry);
                                for (var entry : inner)
                                    Assert.assertSame(inner.getOneKeyMap().get(entry.getClass().getMethod("_getKey").invoke(entry)).get(0), entry);
                            } else if (aCase.equals("list")) {
                                var value = (eu.algites.lib.common.list.AIiBoundedList<?>)
                                        locEntry.getClass().getMethod("_getValue").invoke(locEntry);
                                Assert.assertEquals(value.getMaxSize(), Integer.valueOf(3));
                            } else if (aCase.equals("set")) {
                                var value = (eu.algites.lib.common.set.AIiBoundedSet<?>)
                                        locEntry.getClass().getMethod("_getValue").invoke(locEntry);
                                Assert.assertEquals(value.getMaxSize(), Integer.valueOf(2));
                            }
                        }
                        String locEncoded = locProvider.createMarshaller().marshal(locObject, locRegistry);
                        var locWire = new ObjectMapper(new com.fasterxml.jackson.dataformat.yaml.YAMLFactory())
                                .readValue(locEncoded, Map.class);
                        Assert.assertEquals(normalize(locWire), normalize(locExpectedInput));
                        var locDecoded = locProvider.createUnmarshaller().unmarshal(locEncoded, locContract, locRegistry);
                        Assert.assertEquals(normalize(new ObjectMapper(new com.fasterxml.jackson.dataformat.yaml.YAMLFactory())
                                .readValue(locProvider.createMarshaller().marshal(locDecoded, locRegistry), Map.class)), normalize(locExpectedInput));
                    }
                    if (aCase.equals("list") || aCase.equals("set")) {
                        String invalid = aCase.equals("list") ? "{\"Entries\":{\"invalid\":[1,2,3,4]}}"
                                : "{\"Entries\":{\"invalid\":[\"one\",\"one\"]}}";
                        Assert.expectThrows(IllegalArgumentException.class,
                                () -> locProvider.createUnmarshaller().unmarshal(invalid, locContract, locRegistry));
                    }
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
            return new java.math.BigDecimal(locNumber.toString()).stripTrailingZeros();
        if (aValue instanceof Map<?, ?> locMap) {
            var locResult = new java.util.LinkedHashMap<Object, Object>();
            locMap.forEach((aKey, aItem) -> locResult.put(aKey, normalize(aItem)));
            return locResult;
        }
        if (aValue instanceof List<?> locList) return locList.stream().map(AItcGeneratedIndexedMapRoundtripTest::normalize).toList();
        return aValue;
    }

    private static String resource(String aName) throws Exception {
        try (var locStream = AItcGeneratedIndexedMapRoundtripTest.class.getResourceAsStream(aName)) {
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
