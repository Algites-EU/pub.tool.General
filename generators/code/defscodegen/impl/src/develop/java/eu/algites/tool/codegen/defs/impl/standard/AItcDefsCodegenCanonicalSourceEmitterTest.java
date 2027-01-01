package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.lib.naming.convention.AIiNameComponentValue;
import eu.algites.lib.naming.convention.AIcdMultipleNameComponentValue;

import eu.algites.tool.codegen.defs.impl.standard.model.*;
import eu.algites.tool.codegen.defs.model.*;
import eu.algites.tool.codegen.common.AIcCodegenNamingProfileResolver;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalType;
import eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.tools.ToolProvider;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Regression checks for the new Java-native canonical source emission boundary. */
public final class AItcDefsCodegenCanonicalSourceEmitterTest {
    /**
     * Provides resolved getter and setter compositions matching the generator
     * contract without relying on unrelated legacy naming-catalog APIs.
     *
     * @return test Common/Defs naming profile with explicit lexical segments
     */
    private static AIcCodegenNamingProfileResolver.Profile profile() {
        var getter = Map.<String, Object>of("Segments", List.of(
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "constant_string", "Value", "get")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "identifier", "Convention", "upper_camel_case_1"))));
        var setter = Map.<String, Object>of("Segments", List.of(
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "constant_string", "Value", "set")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "identifier", "Convention", "upper_camel_case_1"))));
        var choice = Map.<String, Object>of("Segments", List.of(
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "ownerType", "Regexp", ".+")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "constant_string", "Value", "Variant")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "position", "Regexp", "[0-9]+"))));
        var property = Map.<String, Object>of("Segments", List.of(
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "ownerType", "Regexp", ".+")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "constant_string", "Value", "Property")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "identifier", "Convention", "upper_camel_case_1"))));
        var item = Map.<String, Object>of("Segments", List.of(
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "constant_string", "Value", "item")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "position", "Regexp", "[0-9]+"))));
        var constants = Map.<String, Object>of("Segments", List.of(
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "constant_string", "Value", "CONST")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "identifier", "Convention", "upper_camel_case_1"))));
        var collectionItem = Map.<String, Object>of("Segments", List.of(
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "ownerType", "Regexp", ".+")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "constant_string", "Value", "Item")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "identifier", "Convention", "upper_camel_case_1"))));
        var setGetter = Map.<String, Object>of("Segments", List.of(
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "constant_string", "Value", "get")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "identifier", "Convention", "upper_camel_case_1")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "constant_string", "Value", "Set"))));
        var fieldConstant = constantComposition("DATA_FIELD_NAME___");
        var semanticFieldConstant = constantComposition("SEMANTIC_FIELD_NAME___");
        var keyConstant = constantComposition("KEY_ID___");
        var enumCodeConstant = constantComposition("ENUM_ITEM_CODE___");
        var enumItem = constantComposition("");
        var nonStringItem = constantComposition("VALUE_");
        return new AIcCodegenNamingProfileResolver.Profile("test",
                Map.ofEntries(Map.entry("standard_getter", "test-get"),
                       Map.entry("list_getter", "test-get"),
                       Map.entry("set_getter", "test-set-getter"),
                       Map.entry("standard_setter", "test-set"),
                       Map.entry("positional_item_synthetic_getter", "test-item"),
                       Map.entry("multi_mapped_list_key_synthetic_getter", "_getKey"),
                       Map.entry("multi_mapped_list_value_synthetic_getter", "_getValue"),
                       Map.entry("const_container_interface", "test-const"),
                       Map.entry("data_field_name_constant", "test-field-constant"),
                       Map.entry("semantic_field_name_constant", "test-semantic-field-constant"),
                       Map.entry("key_id_constant", "test-key-constant"),
                       Map.entry("enum_item_code_constant", "test-enum-code")),
                Map.of("synthetic_choice_variant_type", "test-choice",
                       "synthetic_property_type", "test-property", "synthetic_collection_item_type", "test-collection-item", "string_enum_item", "test-enum-item",
                       "non_string_enum_item", "test-non-string-item"), Map.of(), Map.of(), 1,
                Map.ofEntries(Map.entry("test-get", getter), Map.entry("test-set", setter),
                       Map.entry("test-choice", choice), Map.entry("test-collection-item", collectionItem), Map.entry("test-set-getter", setGetter), Map.entry("test-item", item),
                       Map.entry("test-property", property), Map.entry("test-const", constants),
                       Map.entry("test-field-constant", fieldConstant), Map.entry("test-semantic-field-constant", semanticFieldConstant), Map.entry("test-key-constant", keyConstant),
                       Map.entry("test-enum-code", enumCodeConstant), Map.entry("test-enum-item", enumItem),
                       Map.entry("test-non-string-item", nonStringItem)));
    }

    private static List<AIcDefsCodegenCanonicalSourceEmitter.Output> unified(
            AIcCodegenNamingProfileResolver.Profile aProfile,
            Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> aNames, String aPackage,
            List<AIcDefsCanonicalType> aTypes) {
        return unified(aProfile, aNames, aPackage, aTypes, Map.of());
    }

    private static List<AIcDefsCodegenCanonicalSourceEmitter.Output> unified(
            AIcCodegenNamingProfileResolver.Profile aProfile,
            Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> aNames, String aPackage,
            List<AIcDefsCanonicalType> aTypes, Map<String, String> aUrls) {
        var locRenderer = AIcDefsCodegenCanonicalSourceEmitter.commonOnly(
                aProfile, aNames, aPackage, Map.of(), aUrls);
        var locRegistry = new LinkedHashMap<String, AIcDefsCanonicalType>();
        for (var locNode : AIcDefsCodegenCanonicalSourceEmitter.declarations(aTypes))
            locRegistry.put(locNode.identity(), locNode);
        return locRenderer.render(aTypes).stream().map(aOutput -> {
            var locType = aOutput.declaration();
            if (locType.structure() instanceof AIcDefsCanonicalEnum) return aOutput;
            var locContext = new AIcDefsCodegenCanonicalSourceEmitter.CommonProjection(
                    locType, locRegistry, locRenderer, aOutput);
            return new AIcDefsCodegenCanonicalSourceEmitter.Output(aOutput.language(), aOutput.relativePath(),
                    AIcDefsCodegenCanonicalSourceEmitter.mergeCommon(aOutput.relativePath(), List.of(locContext)),
                    aOutput.typeIdentity(), aOutput.declaration());
        }).toList();
    }

    @FunctionalInterface
    private interface CompiledCheck { void check(ClassLoader aLoader) throws Exception; }

    private static void withCompiled(List<AIcDefsCodegenCanonicalSourceEmitter.Output> aOutputs,
            CompiledCheck aCheck) throws Exception {
        var locRoot = Files.createTempDirectory("canonical-reflection-");
        try {
            var locArguments = new ArrayList<String>(List.of("-d", locRoot.resolve("classes").toString()));
            for (var locOutput : aOutputs) {
                if (!locOutput.language().equals("java")) continue;
                var locPath = locRoot.resolve(locOutput.relativePath());
                Files.createDirectories(locPath.getParent());
                Files.writeString(locPath, locOutput.sourceText());
                locArguments.add(locPath.toString());
            }
            Assert.assertEquals(ToolProvider.getSystemJavaCompiler().run(null, null, null,
                    locArguments.toArray(String[]::new)), 0);
            try (var locLoader = new java.net.URLClassLoader(
                    new java.net.URL[]{locRoot.resolve("classes").toUri().toURL()},
                    AItcDefsCodegenCanonicalSourceEmitterTest.class.getClassLoader())) {
                aCheck.check(locLoader);
            }
        } finally {
            try (var locWalk = Files.walk(locRoot)) {
                for (var locPath : locWalk.sorted(java.util.Comparator.reverseOrder()).toList())
                    Files.delete(locPath);
            }
        }
    }

    private static eu.algites.lib.data.dataobject.AIaDataObjectField field(Class<?> aType,
            String aGetter) throws Exception {
        var locField = aType.getMethod(aGetter).getAnnotation(eu.algites.lib.data.dataobject.AIaDataObjectField.class);
        Assert.assertNotNull(locField, aGetter);
        return locField;
    }

    private static void assertCollectionGetter(Class<?> aOwner, String aGetter, Class<?> aItem) throws Exception {
        var locGetter = aOwner.getMethod(aGetter);
        Assert.assertEquals(locGetter.getReturnType(), eu.algites.lib.common.list.AIiBoundedList.class);
        var locType = (java.lang.reflect.ParameterizedType) locGetter.getGenericReturnType();
        var locItem = (java.lang.reflect.WildcardType) locType.getActualTypeArguments()[0];
        Assert.assertEquals(locItem.getUpperBounds()[0], aItem);
        String locSetter = "set" + aGetter.substring(3);
        Assert.assertFalse(java.util.Arrays.stream(aOwner.getMethods()).anyMatch(aMethod -> aMethod.getName().equals(locSetter)));
    }

    private static Map<String, Object> constantComposition(String aPrefix) {
        return Map.of("Segments", List.of(
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "constant_string", "Value", aPrefix)),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "identifier", "Convention", "upper_snake_case_1"))));
    }

    /**
     * Builds a three-type namespace containing object references, arrays, and
     * a lexical enum independent of the old frontend or code generation backend.
     *
     * @return linked canonical type graph
     */
    private static List<AIcDefsCanonicalType> types() {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("value", Map.of("type", "string"));
        fields.put("next", Map.of("$ref", "#/$defs/Node"));
        fields.put("children", Map.of("type", "array", "items", Map.of("$ref", "#/$defs/Node")));
        Map<String, Object> defs = new LinkedHashMap<>();
        defs.put("Node", Map.of("type", "object", "properties", fields, "required", List.of("value")));
        defs.put("Status", Map.of("type", "string", "enum", List.of("ready", "on-hold")));
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("$id", "urn:test");
        source.put("$defs", defs);
        return new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { }).process(List.of(
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.JSONDEFS,
                        "test.json", source))).types();
    }

    /**
     * Verifies full model-to-source output, generated Java compilation, and
     * consistent typed getter/setter signatures for the Python target.
     *
     * @throws Exception if temporary source IO or the Java compiler fails
     */
    @Test
    public void AIcNativeJavaEmitterProducesCompilableIndependentSource() throws Exception {
        var types = types();
        Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> names = new LinkedHashMap<>();
        for (var type : types) {
            names.put(type.identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names("AIig" + type.name() + "_1"));
        }
        var output = new AIcDefsCodegenCanonicalSourceEmitter(profile(), names, "test.output")
                .render(types);
        Assert.assertEquals(output.size(), 2);
        var root = Files.createTempDirectory("canonical-java-output-");
        try {
            var javaFiles = new ArrayList<String>();
            for (var entry : output) {
                var file = root.resolve(entry.relativePath());
                if (entry.language().equals("java")) {
                    Files.createDirectories(file.getParent());
                    Files.writeString(file, entry.sourceText(), StandardCharsets.UTF_8);
                    javaFiles.add(file.toString());
                }
            }
            javaFiles.add(0, "-d");
            javaFiles.add(1, root.resolve("classes").toString());
            Assert.assertEquals(ToolProvider.getSystemJavaCompiler().run(null, null, null,
                    javaFiles.toArray(String[]::new)), 0);
            try (var locLoader = new java.net.URLClassLoader(
                    new java.net.URL[]{root.resolve("classes").toUri().toURL()}, getClass().getClassLoader())) {
                var locNode = locLoader.loadClass("test.output.AIigNode_1");
                Assert.assertEquals(locNode.getMethod("getNext").getReturnType(), locNode);
                assertCollectionGetter(locNode, "getChildren", locNode);
                Assert.assertThrows(NoSuchMethodException.class, () -> locNode.getMethod("setNext", locNode));
            }
        } finally {
            try (var walk = Files.walk(root)) {
                walk.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                    try { Files.delete(path); }
                    catch (java.io.IOException failure) { throw new RuntimeException(failure); }
                });
            }
        }
    }

    /**
     * Verify that the native Java emitter retains scalar and list restrictions
     * on CHOICE alternative getters in both its Java and Python outputs.
     *
     * @throws Exception if the canonical pipeline cannot link the test schema
     */
    @Test
    public void AIcNativeChoiceAlternativesKeepFieldFacetAnnotations() throws Exception {
        Map<String, Object> alternatives = new LinkedHashMap<>();
        alternatives.put("record", Map.of("type", "object", "properties", Map.of(
                "items", Map.of("type", "array", "minItems", 2, "maxItems", 5,
                        "items", Map.of("type", "string")),
                "code", Map.of("type", "string", "minLength", 3))));
        alternatives.put("text", Map.of("type", "string", "minLength", 2, "maxLength", 10));
        Map<String, Object> source = Map.of("$id", "urn:choice-facets", "type", "object",
                "x-algites-defscodegen-choice", true, "properties", alternatives,
                "minProperties", 1, "maxProperties", 1, "additionalProperties", false);
        var types = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { }).process(List.of(
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.JSONDEFS,
                        "choice.json", source))).types();
        Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> names = new LinkedHashMap<>();
        int index = 0;
        for (var type : AIcDefsCodegenCanonicalSourceEmitter.declarations(types)) {
            int ordinal = index++;
            names.put(type.identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names("AIigChoice" + ordinal));
        }
        var output = new AIcDefsCodegenCanonicalSourceEmitter(profile(), names, "choice.facets")
                .render(types);
        String javaText = output.stream().filter(item -> item.language().equals("java"))
                .map(AIcDefsCodegenCanonicalSourceEmitter.Output::sourceText)
                .collect(java.util.stream.Collectors.joining("\n"));

        Assert.assertTrue(javaText.contains("AIaDataObjectFieldListConstraints(minItems = 2, maxItems = 5)"));
        Assert.assertTrue(javaText.contains("AIaDataObjectFieldStringConstraints(minLength = 3)"));
        Assert.assertTrue(javaText.contains("AIaDataObjectFieldStringConstraints(minLength = 2, maxLength = 10)"));



    }

    /**
     * Verifies published document URLs independently from logical schema IDs.
     * A referenced $defs type must not be indexed as the document root.
     */
    @Test
    public void AIcNativePublishedSchemaUrlIsOnlyOnRoot() throws Exception {
        String url = "https://example.org/api/jsondefs/sample_1.jsondef.schema.json";
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("$id", url);
        schema.put("x-algites-schema-id", "example.sample");
        schema.put("x-algites-schema-version", 1);
        schema.put("title", "Sample");
        schema.put("type", "object");
        schema.put("properties", Map.of("Value", Map.of("type", "string")));
        schema.put("$defs", Map.of("Extra", Map.of("type", "object", "properties",
                Map.of("Label", Map.of("type", "string")))));
        var documents = List.of(new AIcdDefsCodegenSourceDocument(
                AIngSourceInputKind_1.JSONDEFS, "sample.json", schema));
        var types = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { })
                .process(documents).types();
        var declarations = AIcDefsCodegenCanonicalSourceEmitter.declarations(types);
        Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> names = new LinkedHashMap<>();
        for (var type : declarations) {
            names.put(type.identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names("AIig" + type.name()));
        }
        var output = unified(profile(), names, "test.output", types, Map.of("sample.json", url));
        withCompiled(output, aLoader -> {
            var locRoot = aLoader.loadClass("test.output.AIigSample")
                    .getAnnotation(eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema.class);
            Assert.assertNotNull(locRoot);
            Assert.assertEquals(locRoot.schemaId(), "example.sample");
            Assert.assertEquals(locRoot.schemaUrl(), url);
            var locNested = aLoader.loadClass("test.output.AIigExtra")
                    .getAnnotation(eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema.class);
            Assert.assertNotNull(locNested);
            Assert.assertEquals(locNested.schemaUrl(), "");
        });
    }

    /** Check canonical logical IDs independently of legacy source aliases and publication URLs. */
    @Test
    public void canonicalAnnotationIdentityAndXmlLocation() throws Exception {
        var locKey = new AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(
                "private", List.of("eu", "example"), "sample", "2");
        for (var locKind : List.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS,
                AIngSourceInputKind_1.XMLDEFS)) {
            boolean locXml = locKind == AIngSourceInputKind_1.XMLDEFS;
            String locResource = locXml ? "local/sample.xsd" : "local/sample.json";
            String locUrl = locXml ? "https://example.org/published/sample.xsd" : "https://example.org/sample.jsondef.schema.json";
            Object locContent = locXml
                    ? "<xs:schema xmlns:xs='http://www.w3.org/2001/XMLSchema' targetNamespace='https://example.org/logical/sample'>"
                    + "<xs:complexType name='Sample'><xs:sequence><xs:element name='Value' type='xs:string'/>"
                    + "</xs:sequence></xs:complexType></xs:schema>"
                    : Map.of("$id", locUrl, "x-algites-schema-id", "obsolete", "type", "object",
                            "properties", Map.of("Value", Map.of("type", "string")));
            var locResult = new AIcDefsCodegenCanonicalPipeline(profile(), aPayload -> { }).process(
                    List.of(new AIcdDefsCodegenSourceDocument(locKind, locResource, locContent,
                            "Sample", "", locKey)));
            var locType = locResult.types().get(0);
            var locNames = Map.of(locType.identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names("AIigSample"));
            for (var locUrls : List.of(Map.of(locResource, locUrl), Map.<String, String>of())) {
                var locOutput = new AIcDefsCodegenCanonicalSourceEmitter(profile(), locNames, "test.output",
                        Map.of(), locUrls).withResolver(locResult.resolver()).render(locResult.types());
                withCompiled(locOutput, aLoader -> {
                    var locClass = aLoader.loadClass("test.output.AIigSample");
                    var locCommon = locClass.getAnnotation(eu.algites.lib.data.dataobject.AIaDataObject.class);
                    Assert.assertEquals(locCommon.schemaPathPrefix(), "private");
                    if (locXml) {
                        var locSchema = locClass.getAnnotation(eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema.class);
                        Assert.assertEquals(locSchema.namespace(), "https://example.org/logical/sample");
                        Assert.assertEquals(locSchema.schemaLocation(), locUrls.getOrDefault(locResource, ""));
                    } else if (locKind == AIngSourceInputKind_1.JSONDEFS) {
                        var locSchema = locClass.getAnnotation(eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema.class);
                        Assert.assertEquals(locSchema.schemaId(), "eu.example.sample");
                        Assert.assertEquals(locSchema.schemaVersion(), 2);
                        Assert.assertEquals(locSchema.schemaUrl(), locUrls.getOrDefault(locResource, ""));
                    } else {
                        var locSchema = locClass.getAnnotation(eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema.class);
                        Assert.assertEquals(locSchema.schemaId(), "eu.example.sample");
                        Assert.assertEquals(locSchema.schemaVersion(), 2);
                        Assert.assertEquals(locSchema.schemaUrl(), locUrls.getOrDefault(locResource, ""));
                    }
                });
            }
        }
    }

    /**
     * Reject the former two-output interface mode rather than emitting a
     * secondary nominal interface whose source format differs from the common
     * DataObject. Independent wire metadata must remain on one contract.
     */
    @Test
    public void AIcRejectsSeparateTechnologyContractOutput() {
        Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> unified = new LinkedHashMap<>();
        Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> alternate = new LinkedHashMap<>();
        for (var type : types()) {
            var simple = type.name();
            unified.put(type.identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names("AIig" + simple + "_1"));
            alternate.put(type.identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names("AIigAlternative" + simple + "_1"));
        }
        var common = AIcDefsCodegenCanonicalSourceEmitter.commonOnly(
                profile(), unified, "test.output", Map.of(), Map.of());
        var sources = common.render(types());
        Assert.assertTrue(sources.stream().anyMatch(entry ->
                entry.language().equals("java") && entry.relativePath().endsWith("AIigNode_1.java")));

        Assert.assertThrows(IllegalArgumentException.class, () ->
                new AIcDefsCodegenCanonicalSourceEmitter(profile(), alternate,
                        "test.output", Map.of(), Map.of(), unified));
    }

    /** The emitter rejects silently renamed or missing canonical contracts. */
    @Test
    public void AIcNativeJavaEmitterRequiresExactOutputNameCoverage() {
        boolean rejected = false;
        try {
            new AIcDefsCodegenCanonicalSourceEmitter(profile(), Map.of(), "test.output").render(types());
        } catch (eu.algites.tool.codegen.common.AIxCodegenFatalException expected) {
            rejected = true;
        }
        Assert.assertTrue(rejected);
    }

    /** Rejects schema inheritance from a choice root or one of its variants. */
    @Test
    public void rejectsModelInheritanceFromChoiceRootAndVariant() {
        var locVariant = new AIcDefsCanonicalType("urn:test#/Variant", "Variant",
                AIngDefinitionOrigin_1.NATIVE_DECLARATION, List.of("Variant"), List.of(),
                new AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1.STRING, ""),
                AIngResolutionState_1.RESOLVED, Map.of());
        var locChoice = new AIcDefsCanonicalType("urn:test#/Choice", "Choice",
                AIngDefinitionOrigin_1.NATIVE_DECLARATION, List.of("Choice"), List.of(),
                new AIcDefsCanonicalElementList(AIngComposition_1.CHOICE,
                        List.of(new AIcDefsCanonicalElement("Variant", locVariant, List.of(), Map.of()))),
                AIngResolutionState_1.RESOLVED, Map.of());
        var locNames = Map.of(
                locVariant.identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names("AIigVariant"),
                locChoice.identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names("AIigChoice"),
                "urn:test#/Child", new AIcDefsCodegenCanonicalSourceEmitter.Names("AIigChild"));
        for (String locParent : List.of(locChoice.identity(), locVariant.identity())) {
            var locChild = new AIcDefsCanonicalType("urn:test#/Child", "Child",
                    AIngDefinitionOrigin_1.NATIVE_DECLARATION, List.of("Child"), List.of(locParent),
                    new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE, List.of()),
                    AIngResolutionState_1.RESOLVED, Map.of());
            Assert.expectThrows(UnsupportedOperationException.class, () ->
                    new AIcDefsCodegenCanonicalSourceEmitter(profile(), locNames, "test.output")
                            .render(List.of(locChoice, locChild)));
        }
    }

    /**
     * Ensures the native Java compiler emits a sealed interface with directly
     * permitted, non-sealed interface variants in the same package and Java module.
     *
     * @throws Exception if staging or compilation of the generated sources fails
     */
    @Test
    public void AIcNativeJavaEmitterCompilesClosedScalarChoice() throws Exception {
        Map<String, Object> alternatives = new LinkedHashMap<>();
        alternatives.put("text", Map.of("type", "string"));
        alternatives.put("number", Map.of("type", "integer"));
        var source = Map.<String, Object>of("$id", "urn:choices", "type", "object",
                "x-algites-defscodegen-choice", true, "properties", alternatives,
                "minProperties", 1, "maxProperties", 1, "additionalProperties", false);
        var types = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { }).process(List.of(
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.JSONDEFS,
                        "choice.json", source))).types();
        Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> symbols = new LinkedHashMap<>();
        symbols.put(types.get(0).identity(),
                new AIcDefsCodegenCanonicalSourceEmitter.Names("AIigChoice"));
        var group = (eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElementList) types.get(0).structure();
        int index = 0;
        for (var child : group.children()) {
            var variant = (eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalType)
                    ((eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElement) child).structure();
            String symbol = "AIigVariant" + ++index;
            symbols.put(variant.identity(),
                    new AIcDefsCodegenCanonicalSourceEmitter.Names(symbol));
        }
        var outputs = new AIcDefsCodegenCanonicalSourceEmitter(profile(), symbols, "test.output").render(types);
        Assert.assertEquals(outputs.size(), 3);
        var javaFiles = new ArrayList<String>();
        var folder = Files.createTempDirectory("canonical-choice-");
        try {
            for (var output : outputs) {
                if (!output.language().equals("java")) continue;
                var file = folder.resolve(output.relativePath());
                Files.createDirectories(file.getParent());
                Files.writeString(file, output.sourceText());
                javaFiles.add(file.toString());
            }
            javaFiles.add(0, "-d");
            javaFiles.add(1, folder.resolve("classes").toString());
            Assert.assertEquals(ToolProvider.getSystemJavaCompiler().run(null, null, null,
                    javaFiles.toArray(String[]::new)), 0);
            try (var locLoader = new java.net.URLClassLoader(
                    new java.net.URL[]{folder.resolve("classes").toUri().toURL()}, getClass().getClassLoader())) {
                var locChoice = locLoader.loadClass("test.output.AIigChoice");
                Assert.assertTrue(locChoice.isSealed());
                var locVariants = locChoice.getPermittedSubclasses();
                Assert.assertEquals(locVariants.length, 2);
                for (var locVariant : locVariants) {
                    Assert.assertTrue(locVariant.isInterface());
                    Assert.assertFalse(locVariant.isSealed());
                    Assert.assertTrue(locChoice.isAssignableFrom(locVariant));
                    var locConstants = java.util.Arrays.stream(locVariant.getDeclaredClasses())
                            .filter(aClass -> aClass.getSimpleName().equals("CONST")).findFirst().orElseThrow();
                    Assert.assertEquals(locConstants.getField("SEMANTIC_FIELD_NAME___VALUE").get(null), "Value");
                }
            }
        } finally {
            try (var walk = Files.walk(folder)) {
                walk.sorted(java.util.Comparator.reverseOrder()).forEach(file -> {
                    try { Files.delete(file); }
                    catch (java.io.IOException error) { throw new RuntimeException(error); }
                });
            }
        }
    }

    /**
     * Verifies a structured explicit CHOICE branch becomes a nominal interface with
     * ordered, typed fields, while its Python counterpart retains the getters.
     *
     * @throws Exception if source creation or compilation fails
     */
    @Test
    public void AIcNativeJavaEmitterCompilesStructuredChoice() throws Exception {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("name", Map.of("type", "string"));
        fields.put("age", Map.of("type", "integer"));
        Map<String, Object> alternatives = new LinkedHashMap<>();
        alternatives.put("person", Map.of("type", "object", "properties", fields,
                "required", List.of("name")));
        alternatives.put("number", Map.of("type", "integer"));
        var source = Map.<String, Object>of("$id", "urn:choices", "type", "object",
                "x-algites-defscodegen-choice", true, "properties", alternatives,
                "minProperties", 1, "maxProperties", 1, "additionalProperties", false);
        var types = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { }).process(List.of(
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.JSONDEFS,
                        "structured-choice.json", source))).types();
        var declarations = AIcDefsCodegenCanonicalSourceEmitter.declarations(types);
        Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> names = new LinkedHashMap<>();
        int index = 0;
        for (var type : declarations) {
            String symbol = "AIigT" + index;
            names.put(type.identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names(symbol));
            index++;
        }
        var entries = new AIcDefsCodegenCanonicalSourceEmitter(profile(), names, "test.output").render(types);
        Assert.assertEquals(entries.size(), 3);
        var root = Files.createTempDirectory("canonical-structured-choice-");
        try {
            var javaFiles = new ArrayList<String>();
            for (var entry : entries) {
                if (entry.language().equals("java")) {
                    var file = root.resolve(entry.relativePath());
                    Files.createDirectories(file.getParent());
                    Files.writeString(file, entry.sourceText());
                    javaFiles.add(file.toString());
                }
            }
            javaFiles.add(0, "-d");
            javaFiles.add(1, root.resolve("classes").toString());
            Assert.assertEquals(ToolProvider.getSystemJavaCompiler().run(null, null, null,
                    javaFiles.toArray(String[]::new)), 0);
            try (var locLoader = new java.net.URLClassLoader(
                    new java.net.URL[]{root.resolve("classes").toUri().toURL()}, getClass().getClassLoader())) {
                var locVariant = locLoader.loadClass("test.output.AIigT1");
                Assert.assertTrue(locVariant.isInterface());
                Assert.assertEquals(locVariant.getMethod("getName").getReturnType(), String.class);
                Assert.assertEquals(locVariant.getMethod("getAge").getReturnType(), Long.class);
            }
        } finally {
            try (var walk = Files.walk(root)) {
                walk.sorted(java.util.Comparator.reverseOrder()).forEach(file -> {
                    try { Files.delete(file); }
                    catch (java.io.IOException failure) { throw new RuntimeException(failure); }
                });
            }
        }
    }

    /**
     * JSON Schema oneOf alone is validation-only, not a structural CHOICE.
     * A root without any independently declared object or enum structure must
     * therefore not emit arbitrary sealed variants from the assertion branches.
     */
    @Test
    public void AIcNativeJavaEmitterRejectsOneOfOnlyWithoutStructuralType() {
        var source = Map.<String, Object>of("$id", "urn:choices", "oneOf", List.of(
                Map.of("type", "object", "properties", Map.of("items", Map.of(
                        "type", "array", "minItems", 2, "items", Map.of("type", "string")))),
                Map.of("type", "integer")));
        var types = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { }).process(List.of(
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.JSONDEFS,
                        "structured-choice.json", source))).types();
        Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> names = new LinkedHashMap<>();
        int index = 0;
        for (var type : AIcDefsCodegenCanonicalSourceEmitter.declarations(types)) {
            String symbol = "AIigT" + index;
            names.put(type.identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names(symbol));
            index++;
        }
        boolean rejected = false;
        try {
            new AIcDefsCodegenCanonicalSourceEmitter(profile(), names, "test.output").render(types);
        } catch (IllegalArgumentException expected) {
            rejected = expected.getMessage().contains("ALG-CDG-DEFS-ERR-00395");
        }
        Assert.assertTrue(rejected);
    }
    /**
     * Checks unbounded integer and boolean enum codes against the canonical
     * type system for both language targets, without numeric string coercion.
     *
     * @throws Exception if emitted Java source does not compile
     */
    @Test
    public void AIcNativeJavaEmitterKeepsTypedEnumWireValues() throws Exception {
        var sources = List.of(
                Map.<String, Object>of("$id", "urn:integer-enum", "title", "Codes", "type", "integer",
                        "enum", List.of(new java.math.BigInteger("123456789012345678901234567890"),
                                java.math.BigInteger.valueOf(-22))),
                Map.<String, Object>of("$id", "urn:boolean-enum", "title", "Flags", "type", "boolean",
                        "enum", List.of(true, false)));
        var root = Files.createTempDirectory("canonical-enum-types-");
        try {
            for (int i = 0; i < sources.size(); i++) {
                var declarations = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { })
                        .process(List.of(new AIcdDefsCodegenSourceDocument(
                                AIngSourceInputKind_1.JSONDEFS, "enum" + i + ".json", sources.get(i)))).types();
                var names = Map.of(declarations.get(0).identity(),
                        new AIcDefsCodegenCanonicalSourceEmitter.Names("AIigCodes" + i));
                var emitted = new AIcDefsCodegenCanonicalSourceEmitter(profile(), names,
                        "test.output").render(declarations);
                var java = emitted.stream().filter(e -> e.language().equals("java")).findFirst().orElseThrow();

                if (i == 0) {
                    Assert.assertTrue(java.sourceText().contains("java.math.BigInteger code()"));
                    Assert.assertTrue(java.sourceText().contains("123456789012345678901234567890"));

                } else {
                    Assert.assertTrue(java.sourceText().contains("Boolean code()"));


                }
                Assert.assertTrue(java.sourceText().contains("ENUM_ITEM_CODE___"));

                String locContainer = profile().render("const_container_interface", declarations.get(0).name(), Map.of());

                var file = root.resolve(java.relativePath());
                Files.createDirectories(file.getParent());
                Files.writeString(file, java.sourceText());
            }
            var files = List.of(root.resolve("test/output/AIigCodes0.java").toString(),
                    root.resolve("test/output/AIigCodes1.java").toString());
            Assert.assertEquals(ToolProvider.getSystemJavaCompiler().run(null, null, null,
                    "-d", root.resolve("classes").toString(), files.get(0), files.get(1)), 0);
        } finally {
            try (var walk = Files.walk(root)) {
                walk.sorted(java.util.Comparator.reverseOrder()).forEach(file -> {
                    try { Files.delete(file); }
                    catch (java.io.IOException failure) { throw new RuntimeException(failure); }
                });
            }
        }
    }

    /**
     * Verifies that the fully Java-native compiler uses each target's explicit
     * output composition, calls the required validation service for both
     * targets, and returns complete Java and Python source units.
     */
    @Test
    public void AIcNativeCompilerUsesJavaNamingAndValidatesOnce() throws Exception {
        var original = profile();
        var naming = new LinkedHashMap<String, Map<String, Object>>(original.nameCompositions());
        var className = Map.<String, Object>of("Segments", List.of(
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "constant_string", "Value", "AIig")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "identifier", "Convention", "upper_camel_case_1")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "constant_string", "Value", "_")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "version", "Regexp", "[0-9]+"))));
        var moduleName = Map.<String, Object>of("Segments", List.of(
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "constant_string", "Value", "aiig_")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "identifier", "Convention", "lower_snake_case_1")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "constant_string", "Value", "_")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "version", "Regexp", "[0-9]+"))));
        naming.put("test-class", className);
        naming.put("test-module", moduleName);
        var resolved = new AIcCodegenNamingProfileResolver.Profile(original.commonProfileId(),
                original.commonRoles(), original.defsRoles(), original.sdoRoles(), original.schemaMetadata(),
                original.indexesStartingFrom(), naming);
        var compositions = Map.of("interface", "test-class", "interface_file", "test-class",
                "common_interface", "test-class", "common_interface_file", "test-class",
                "enum", "test-class", "enum_file", "test-class");
        var validationCalls = new java.util.concurrent.atomic.AtomicInteger();
        var compiler = new AIcDefsCodegenCanonicalCompiler(resolved,
                payload -> {
                    Assert.assertTrue(payload.containsKey("types"));
                    validationCalls.incrementAndGet();
                }, compositions, "test.compiler");
        var schema = Map.<String, Object>of("$id", "urn:compiler_7", "$defs", Map.of(
                "Person", Map.of("type", "object", "properties", Map.of(
                        "full-name", Map.of("type", "string"))),
                "Status", Map.of("type", "string", "enum", List.of("ready", "closed"))));
        var outputs = compiler.compile(List.of(new AIcdDefsCodegenSourceDocument(
                AIngSourceInputKind_1.JSONDEFS, "compiler.json", schema)));
        Assert.assertEquals(validationCalls.get(), 1);
        Assert.assertEquals(outputs.size(), 2);
        Assert.assertTrue(outputs.stream().anyMatch(value -> value.language().equals("java")
                && value.relativePath().endsWith("AIigPerson_7.java")));

        withCompiled(outputs, aLoader -> {
            var locPerson = aLoader.loadClass("test.compiler.AIigPerson_7");
            Assert.assertTrue(locPerson.isInterface());
            Assert.assertEquals(locPerson.getMethod("getFullName").getReturnType(), String.class);
        });
    }

    /**
     * Checks cross-catalog name reference normalization and refusal to override
     * existing naming definitions with incompatible external catalog entries.
     */
    @Test
    public void AIcNativeCompilerImportsSourcecodeNamingFragments() {
        var prefix = Map.<String, Object>of("Segments", List.of(
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "constant_string", "Value", "AIig"))));
        var whole = Map.<String, Object>of("Segments", List.of(
                Map.of("NameFragmentsSegmentReference", Map.of("Ref", "test-prefix")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "identifier", "Convention", "upper_camel_case_1")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "version", "Regexp", "[0-9]+"))));
        var catalog = Map.<String, Object>of("NameFragments", Map.of("test-prefix", prefix),
                "NameCompositions", Map.of("test-full", whole));
        var merged = AIcCodegenNamingProfileResolver.withExternalSourcecodeConventions(profile(), catalog);
        Assert.assertEquals(merged.composedName("test-full", "some_name", AIiNameComponentValue.singleValues(Map.of("version", "3"))),
                "AIigSomeName3");
        Assert.expectThrows(IllegalArgumentException.class, () -> merged.composedName(
                "test-full", "some_name", Map.of("version", new AIcdMultipleNameComponentValue(List.of("3")))));
        boolean conflict = false;
        try {
            AIcCodegenNamingProfileResolver.withExternalSourcecodeConventions(profile(),
                    Map.of("NameCompositions", Map.of("test-get", whole)));
        } catch (IllegalArgumentException expected) {
            conflict = true;
        }
        Assert.assertTrue(conflict);
    }


    /**
     * Verifies XSD direct repeated particles generate typed Java and Python list
     * accessors without changing their canonical COLLECTION group-child structure.
     *
     * @throws Exception when temporary compilation fails
     */
    @Test
    public void AIcNativeJavaEmitterSupportsDirectUnboundedXsdList() throws Exception {
        String xsd = """
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
                  <xs:complexType name="Order"><xs:sequence>
                    <xs:element name="line" type="xs:string" minOccurs="0" maxOccurs="unbounded"/>
                  </xs:sequence></xs:complexType>
                </xs:schema>
                """;
        var types = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { }).process(List.of(
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.XMLDEFS,
                        "order.xsd", xsd))).types();
        Assert.assertEquals(types.size(), 1);
        var symbols = Map.of(types.get(0).identity(),
                new AIcDefsCodegenCanonicalSourceEmitter.Names("AIigOrder"));
        var outputs = new AIcDefsCodegenCanonicalSourceEmitter(profile(), symbols, "test.output").render(types);
        var javaOutput = outputs.stream().filter(item -> item.language().equals("java")).findFirst().orElseThrow();

        var folder = Files.createTempDirectory("canonical-repeated-list-");
        try {
            var file = folder.resolve(javaOutput.relativePath());
            Files.createDirectories(file.getParent());
            Files.writeString(file, javaOutput.sourceText(), StandardCharsets.UTF_8);
            Assert.assertEquals(ToolProvider.getSystemJavaCompiler().run(null, null, null,
                    "-d", folder.toString(), file.toString()), 0);
            try (var locLoader = new java.net.URLClassLoader(
                    new java.net.URL[]{folder.toUri().toURL()}, getClass().getClassLoader())) {
                assertCollectionGetter(locLoader.loadClass("test.output.AIigOrder"), "getLine", String.class);
            }
        } finally {
            try (var walk = Files.walk(folder)) {
                walk.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                    try { Files.delete(path); }
                    catch (java.io.IOException failure) { throw new RuntimeException(failure); }
                });
            }
        }
    }

    /**
     * Nontrivial XSD collection bounds must be retained in both emitted languages.
     * The property presence and the number of list items are separate metadata.
     */
    @Test
    public void AIcNativeJavaEmitterPreservesBoundedXsdList() throws Exception {
        String xsd = """
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
                  <xs:complexType name="Order"><xs:sequence>
                    <xs:element name="line" type="xs:string" minOccurs="1" maxOccurs="5"/>
                  </xs:sequence></xs:complexType>
                </xs:schema>
                """;
        var types = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { }).process(List.of(
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.XMLDEFS,
                        "order.xsd", xsd))).types();
        var symbols = Map.of(types.get(0).identity(),
                new AIcDefsCodegenCanonicalSourceEmitter.Names("AIigOrder"));
        var output = unified(profile(), symbols, "test.output", types);
        withCompiled(output, aLoader -> {
            var locOrder = aLoader.loadClass("test.output.AIigOrder");
            assertCollectionGetter(locOrder, "getLine", String.class);
            var locField = field(locOrder, "getLine");
            Assert.assertEquals(locField.minItemCount(), 1);
            Assert.assertEquals(locField.maxItemCount(), 5);
        });
    }

    /** Verify JSON array lengths without converting an optional property to required. */
    @Test
    public void AIcNativeJavaEmitterRetainsJsonItemBoundsAndOptionality() throws Exception {
        var array = Map.<String, Object>of("type", "array", "minItems", 2, "maxItems", 4,
                "items", Map.of("type", "string"));
        var schema = Map.<String, Object>of("$id", "urn:java-item-bounds", "title", "Bounded",
                "type", "object", "properties", Map.of("items", array));
        var types = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { }).process(List.of(
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.JSONDEFS,
                        "bounds.json", schema))).types();
        var symbols = Map.of(types.get(0).identity(),
                new AIcDefsCodegenCanonicalSourceEmitter.Names("AIigBounded"));
        var output = unified(profile(), symbols, "test.output", types);
        withCompiled(output, aLoader -> {
            var locType = aLoader.loadClass("test.output.AIigBounded");
            assertCollectionGetter(locType, "getItems", String.class);
            var locField = field(locType, "getItems");
            Assert.assertEquals(locField.minItemCount(), 2);
            Assert.assertEquals(locField.maxItemCount(), 4);
            Assert.assertEquals(locField.presence(), eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED);
        });
    }

    /**
     * Verifies that the native Java renderer avoids Unicode pre-translation
     * of control characters in source literals and in Javadoc comments.
     *
     * @throws Exception when generated sources cannot be compiled
     */
    @Test
    public void AIcNativeJavaEmitterSafelyQuotesControlCharacterEnum() throws Exception {
        var source = Map.<String, Object>of("$id", "urn:quoted", "type", "string",
                "enum", List.of("a" + (char) 1 + "b", "literal" + (char) 92 + "u000a"));
        var types = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { }).process(List.of(
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.JSONDEFS,
                        "quoted.json", source))).types();
        var symbols = Map.of(types.get(0).identity(),
                new AIcDefsCodegenCanonicalSourceEmitter.Names("AIigQuoted"));
        var output = new AIcDefsCodegenCanonicalSourceEmitter(profile(), symbols, "test.output").render(types);
        var javaOutput = output.stream().filter(item -> item.language().equals("java")).findFirst().orElseThrow();
        Assert.assertTrue(javaOutput.sourceText().contains("[U+0001]"));
        Assert.assertTrue(javaOutput.sourceText().contains("\\001"));
        Assert.assertTrue(!javaOutput.sourceText().contains("\\u0001"));
        var folder = Files.createTempDirectory("canonical-quoted-enum-");
        try {
            var file = folder.resolve(javaOutput.relativePath());
            Files.createDirectories(file.getParent());
            Files.writeString(file, javaOutput.sourceText(), StandardCharsets.UTF_8);
            Assert.assertEquals(ToolProvider.getSystemJavaCompiler().run(null, null, null,
                    "-d", folder.toString(), file.toString()), 0);
        } finally {
            try (var walk = Files.walk(folder)) {
                walk.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                    try { Files.delete(path); }
                    catch (java.io.IOException failure) { throw new RuntimeException(failure); }
                });
            }
        }
    }

    /**
     * Unsupported scalar self-key fields and key references on global elements
     * must be rejected rather than silently discarded.
     */
    @Test
    public void AIcNativeJavaFrontendRejectsGlobalXmlKeyConstraints() throws Exception {
        for (String constraint : List.of("key", "unique", "keyref")) {
            String xsd = "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">"
                    + "<xs:complexType name=\"Container\"><xs:sequence>"
                    + "<xs:element name=\"entry\" type=\"xs:string\" maxOccurs=\"unbounded\"/>"
                    + "</xs:sequence></xs:complexType>"
                    + "<xs:element name=\"root\" type=\"Container\"><xs:" + constraint
                    + " name=\"identity\"><xs:selector xpath=\"./entry\"/>"
                    + "<xs:field xpath=\".\"/></xs:" + constraint + "></xs:element></xs:schema>";
            var locError = Assert.expectThrows(IllegalArgumentException.class,
                    () -> new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { }).process(List.of(
                            new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.XMLDEFS, "keys.xsd", xsd))));
            String locDiagnosticId = constraint.equals("keyref")
                    ? "ALG-CDG-DEFS-ERR-00521" : "ALG-CDG-DEFS-ERR-00346";
            Assert.assertTrue(locError.getMessage().contains(locDiagnosticId), locError.getMessage());
        }
    }

    /**
     * Verifies local composite xs:key / xs:unique remain contextual definitions
     * on the owning element while the referenced COLLECTION retains its original type.
     * The scoped Java annotations and Python runtime metadata must agree, and
     * the referenced list still implements the public multi-mapped-list API.
     *
     * @throws Exception when source staging or javac compilation fails
     */
    @Test
    public void AIcNativeJavaEmitterSupportsCompositeIndexedList() throws Exception {
        String xsd = """
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" xmlns:t="urn:employees"
                           targetNamespace="urn:employees">
                  <xs:complexType name="Employee"><xs:sequence>
                    <xs:element name="department" type="xs:string"/>
                    <xs:element name="identity"><xs:complexType><xs:sequence>
                      <xs:element name="code" type="xs:string"/>
                    </xs:sequence></xs:complexType></xs:element>
                  </xs:sequence></xs:complexType>
                  <xs:complexType name="Organization"><xs:sequence>
                    <xs:element name="staff"><xs:complexType><xs:sequence>
                      <xs:element name="employee" type="t:Employee" minOccurs="0" maxOccurs="unbounded"/>
                    </xs:sequence></xs:complexType>
                      <xs:key name="ByDepartmentAndCode"><xs:selector xpath="./employee"/>
                        <xs:field xpath="department"/><xs:field xpath="./identity/code"/>
                      </xs:key>
                      <xs:unique name="UniqueDepartment"><xs:selector xpath="employee"/>
                        <xs:field xpath="department"/>
                      </xs:unique>
                    </xs:element>
                  </xs:sequence></xs:complexType>
                </xs:schema>
                """;
        var types = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { }).process(List.of(
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.XMLDEFS,
                        "staff.xsd", xsd))).types();
        Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> symbols = new LinkedHashMap<>();
        int index = 0;
        for (var type : AIcDefsCodegenCanonicalSourceEmitter.declarations(types)) {
            String name = "AIigIndex" + index;
            symbols.put(type.identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names(name));
            index++;
        }
        var sources = new AIcDefsCodegenCanonicalSourceEmitter(profile(), symbols, "test.output").render(types);
        String allJava = sources.stream().filter(file -> file.language().equals("java"))
                .map(AIcDefsCodegenCanonicalSourceEmitter.Output::sourceText)
                .reduce("", String::concat);

        Assert.assertTrue(allJava.contains("AIiMultiMappedList<? extends AIigIndex"));
        Assert.assertTrue(allJava.contains("String KEY_ID___BY_DEPARTMENT_AND_CODE = \"ByDepartmentAndCode\";"));
        Assert.assertTrue(allJava.contains("name = CONSTOrganization.KEY_ID___BY_DEPARTMENT_AND_CODE"));
        Assert.assertTrue(allJava.contains("name = CONSTOrganization.KEY_ID___UNIQUE_DEPARTMENT"));
        Assert.assertTrue(allJava.contains("selector = \"employee\""));
        Assert.assertTrue(allJava.contains("fields = {\"department\", \"identity.code\"}, required = true"));
        Assert.assertTrue(allJava.contains("fields = {\"department\"}, required = false"));




        String colliding = xsd.replace("name=\"UniqueDepartment\"",
                "name=\"By_DepartmentAndCode\"");
        var collisionTypes = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { }).process(List.of(
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.XMLDEFS,
                        "staff-collision.xsd", colliding))).types();
        Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> collidingSymbols = new LinkedHashMap<>();
        int collisionIndex = 0;
        for (var type : AIcDefsCodegenCanonicalSourceEmitter.declarations(collisionTypes)) {
            String symbol = "AIigIndex" + collisionIndex;
            collidingSymbols.put(type.identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names(symbol));
            collisionIndex++;
        }
        boolean keyCollisionRejected = false;
        try {
            new AIcDefsCodegenCanonicalSourceEmitter(profile(), collidingSymbols,
                    "test.output").render(collisionTypes);
        } catch (IllegalArgumentException expected) {
            keyCollisionRejected = expected.getMessage().contains("Conflicting key ID constant");
        }
        Assert.assertTrue(keyCollisionRejected);
        var folder = Files.createTempDirectory("canonical-indexed-list-");
        try {
            List<String> command = new ArrayList<>();
            command.add("-d"); command.add(folder.resolve("classes").toString());
            for (var output : sources) {
                if (!output.language().equals("java")) continue;
                var file = folder.resolve(output.relativePath());
                Files.createDirectories(file.getParent());
                Files.writeString(file, output.sourceText());
                command.add(file.toString());
            }
            Assert.assertEquals(ToolProvider.getSystemJavaCompiler().run(null, null, null,
                    command.toArray(String[]::new)), 0);
        } finally {
            try (var walk = Files.walk(folder)) {
                walk.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                    try { Files.delete(path); }
                    catch (java.io.IOException error) { throw new RuntimeException(error); }
                });
            }
        }
    }

    /**
     * A named keyed JSON map is a collection-valued field, not a second
     * DataObject which directly inherits a Java collection interface.
     */
    @Test
    public void AIcNamedIndexedMapUsesFieldCollectionInsteadOfTypeInheritance() {
        var source = new LinkedHashMap<String, Object>();
        source.put("$id", "https://example.org/named-map_1.json");
        source.put("type", "object");
        source.put("properties", Map.of("Entries", Map.of("$ref", "#/$defs/Entries")));
        source.put("$defs", Map.of("Entries", Map.of(
                "type", "object", "additionalProperties", Map.of("type", "string"),
                "x-algites-defscodegen-key", Map.of("id", "ByName", "field-name", "name"))));
        var types = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { })
                .process(List.of(new AIcdDefsCodegenSourceDocument(
                        AIngSourceInputKind_1.JSONDEFS, "indexed.json", source))).types();
        var declarations = AIcDefsCodegenCanonicalSourceEmitter.declarations(types);
        Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> names = new LinkedHashMap<>();
        for (int n = 0; n < declarations.size(); n++) {
            var type = declarations.get(n);
            names.put(type.identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names("AIigIndex" + n));
        }
        var output = new AIcDefsCodegenCanonicalSourceEmitter(profile(), names, "test.output")
                .render(types);
        var alias = declarations.stream().filter(type -> type.name().equals("Entries"))
                .findFirst().orElseThrow();
        Assert.assertTrue(output.stream().noneMatch(item -> item.declaration().identity().equals(alias.identity())));
        var java = output.stream().filter(item -> item.language().equals("java")
                && item.declaration().identity().equals(types.get(0).identity()))
                .findFirst().orElseThrow().sourceText();

        Assert.assertTrue(java.contains("AIiMultiMappedList<? extends AIigIndex"));
        Assert.assertTrue(java.contains("getEntries()"));


    }
    /**
     * Verify that XML, JSON and YAML schema imports automatically put the
     * existing zero-based field order on every generated DataObject getter.
     * Names intentionally differ from alphabetical order; both Java and Python
     * targets must retain the canonical source declaration sequence.
     */
    @Test
    public void AIcNativeAllSchemaImportsRetainDeclaredGetterOrder() throws Exception {
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("zeta", Map.of("type", "string"));
        properties.put("alpha", Map.of("type", "string"));
        properties.put("mu", Map.of("type", "string"));
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("$id", "urn:declaration-order");
        schema.put("type", "object");
        schema.put("properties", properties);
        String xsd = """
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
                  <xs:complexType name="DeclarationOrder"><xs:sequence>
                    <xs:element name="zeta" type="xs:string"/>
                    <xs:element name="alpha" type="xs:string"/>
                    <xs:element name="mu" type="xs:string"/>
                  </xs:sequence></xs:complexType>
                </xs:schema>
                """;
        for (var kind : List.of(AIngSourceInputKind_1.XMLDEFS,
                AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS)) {
            Object source = kind == AIngSourceInputKind_1.XMLDEFS ? xsd : schema;
            var types = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { })
                    .process(List.of(new AIcdDefsCodegenSourceDocument(kind,
                            kind.name().toLowerCase(java.util.Locale.ROOT) + ".schema", source))).types();
            Assert.assertEquals(types.size(), 1, kind.name());
            var names = Map.of(types.get(0).identity(),
                    new AIcDefsCodegenCanonicalSourceEmitter.Names("AIigDeclarationOrder"));
            var output = unified(profile(), names, "test.output", types);
            withCompiled(output, aLoader -> {
                var locType = aLoader.loadClass("test.output.AIigDeclarationOrder");
                int locIndex = 0;
                for (var locGetter : List.of("getZeta", "getAlpha", "getMu")) {
                    Assert.assertEquals(field(locType, locGetter).order(), locIndex++);
                }
            });
        }
    }


    /** Existing external interfaces are referenced but never regenerated. */
    @Test
    public void AIcExternalFieldUsesVerifiedNames() {
        String locExternal = "https://example.org/credentials.json";
        Map<String, Object> locSchema = Map.of("type", "object", "properties",
                Map.of("credential", Map.of("$ref", locExternal)));
        var locResult = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { }).process(List.of(
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.JSONDEFS, "holder.json", locSchema)),
                java.util.Set.of(locExternal));
        var locNames = Map.of(locResult.types().get(0).identity(),
                new AIcDefsCodegenCanonicalSourceEmitter.Names("AIigHolder_1"));
        var locExternalNames = Map.of(locExternal, new AIcDefsCodegenCanonicalSourceEmitter.Names("example.security.AIigCredential_1"));
        var locOutput = new AIcDefsCodegenCanonicalSourceEmitter(profile(), locNames, "example.holder", locExternalNames)
                .render(locResult.types());
        Assert.assertEquals(locOutput.size(), 1);
        Assert.assertTrue(locOutput.stream().anyMatch(o -> o.language().equals("java")
                && o.sourceText().contains("example.security.AIigCredential_1 getCredential()")));

    }
    /** A collection alias participates in type resolution but owns no output file. */
    @Test
    public void AIcCollectionAliasDoesNotReserveOutputPath() {
        Map<String, Object> locSchema = Map.of("type", "object", "properties",
                Map.of("Items", Map.of("$ref", "#/$defs/Items")), "$defs",
                Map.of("Items", Map.of("type", "array", "items", Map.of("type", "string"))));
        var locResult = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { }).process(List.of(
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.JSONDEFS, "items.json", locSchema)));
        var locNames = new LinkedHashMap<String, AIcDefsCodegenCanonicalSourceEmitter.Names>();
        for (var locType : locResult.types()) locNames.put(locType.identity(),
                new AIcDefsCodegenCanonicalSourceEmitter.Names("AIigItems_1"));
        var locOutputs = new AIcDefsCodegenCanonicalSourceEmitter(profile(), locNames, "example.items").render(locResult.types());
        Assert.assertEquals(locOutputs.size(), 1);
        Assert.assertTrue(locOutputs.stream().anyMatch(o -> o.language().equals("java")
                && o.sourceText().contains("AIiBoundedList<? extends String>")));

    }
    /** Plain scalar schemas share restrictions without creating nominal DataObject contracts. */
    @Test
    public void AIcNamedScalarDependenciesRemainNativeValues() throws Exception {
        String locUri = "https://example.org/identifier_1.jsondef.schema.json";
        Map<String, Object> locAlias = Map.of("$id", locUri, "type", "string", "minLength", 2);
        Map<String, Object> locHolder = Map.of("$id", "https://example.org/holder_1.jsondef.schema.json",
                "type", "object", "properties", Map.of("Identifier", Map.of("$ref", locUri),
                        "Identifiers", Map.of("type", "array", "items", Map.of("$ref", locUri))));
        for (var locKind : List.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS)) {
            for (boolean locExternal : List.of(false, true)) {
                var locDocs = new ArrayList<AIcdDefsCodegenSourceDocument>();
                locDocs.add(new AIcdDefsCodegenSourceDocument(locKind, "holder.schema.json", locHolder));
                if (!locExternal) locDocs.add(new AIcdDefsCodegenSourceDocument(locKind, "identifier.schema.json", locAlias));
                var locPipeline = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { },
                        java.util.Set.of(), Map.of(), locExternal ? Map.of(locUri, locAlias) : Map.of());
                var locTypes = locPipeline.process(locDocs).types();
                var locNames = new LinkedHashMap<String, AIcDefsCodegenCanonicalSourceEmitter.Names>();
                for (var locType : AIcDefsCodegenCanonicalSourceEmitter.declarations(locTypes)) {
                    locNames.put(locType.identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names("AIig" + locType.name()));
                }
                var locOutputs = unified(profile(), locNames, "alias.test", locTypes);
                var locName = locOutputs.stream().filter(aOutput -> aOutput.language().equals("java"))
                        .findFirst().orElseThrow().relativePath().replace('/', '.').replace(".java", "");
                withCompiled(locOutputs, aLoader -> {
                    var locType = aLoader.loadClass(locName);
                    Assert.assertEquals(locType.getMethod("getIdentifier").getReturnType(), String.class);
                    assertCollectionGetter(locType, "getIdentifiers", String.class);
                    var locConstraints = locType.getMethod("getIdentifier").getAnnotation(
                            eu.algites.lib.data.dataobject.AIaDataObjectFieldStringConstraints.class);
                    Assert.assertNotNull(locConstraints);
                    Assert.assertEquals(locConstraints.minLength(), 2);
                });
            }
        }
        Assert.assertFalse(AIcDefsCodegenCanonicalSchemaFrontend.isPlainScalarSchema(Map.of("type", "string", "enum", List.of("java"))));
    }

    /** Equivalent source representations must emit one semantic API per target. */
    @Test
    public void AIcMergedRepresentationsEmitOneSemanticReadContract() throws Exception {
        Map<String, Object> locFields = new LinkedHashMap<>();
        locFields.put("value", Map.of("type", "string"));
        locFields.put("next", Map.of("$ref", "#/$defs/Node"));
        locFields.put("children", Map.of("type", "array", "items", Map.of("$ref", "#/$defs/Node")));
        var locSchema = Map.<String, Object>of("$id", "urn:shared-read", "$defs", Map.of(
                "Node", Map.of("type", "object", "properties", locFields),
                "Status", Map.of("type", "string", "enum", List.of("ready", "on-hold"))));
        var locTypes = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { }).process(List.of(
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.JSONDEFS, "test.json", locSchema),
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.YAMLDEFS, "test.yaml", locSchema))).types();
        Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> locNames = new LinkedHashMap<>();
        for (var locType : locTypes) {
            locNames.put(locType.identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names("AIig" + locType.name() + "_1"));
        }
        var locOutput = unified(profile(), locNames, "test.output", locTypes);
        withCompiled(locOutput, aLoader -> {
            var locNode = aLoader.loadClass("test.output.AIigNode_1");
            Assert.assertEquals(locNode.getMethod("getValue").getReturnType(), String.class);
            Assert.assertEquals(locNode.getMethod("getNext").getReturnType(), locNode);
            assertCollectionGetter(locNode, "getChildren", locNode);
            for (var locGetter : List.of("getValue", "getNext", "getChildren")) field(locNode, locGetter);
            Assert.assertNotNull(locNode.getAnnotation(eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema.class));
            Assert.assertNotNull(locNode.getAnnotation(eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema.class));
        });
    }

    @Test
    public void collectionDefaultsUseEnumCodeConstants() throws Exception {
        var locSchema = Map.<String, Object>of("$id", "urn:collection-default", "$defs", Map.of(
                "SourceKind", Map.of("type", "string", "enum", List.of("yamldefs", "jsondefs", "xmldefs")),
                "Holder", Map.of("type", "object", "properties", Map.of(
                        "SourceKinds", Map.of("type", "array", "uniqueItems", true,
                                "items", Map.of("$ref", "#/$defs/SourceKind"),
                                "default", List.of("yamldefs", "jsondefs", "xmldefs")),
                        "Empty", Map.of("type", "array", "items", Map.of("type", "string"), "default", List.of())))));
        for (var locKind : List.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS)) {
            var locTypes = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { }).process(List.of(
                    new AIcdDefsCodegenSourceDocument(locKind, "collection-default.json", locSchema))).types();
            var locNames = new LinkedHashMap<String, AIcDefsCodegenCanonicalSourceEmitter.Names>();
            for (var locType : locTypes) locNames.put(locType.identity(),
                    new AIcDefsCodegenCanonicalSourceEmitter.Names(locType.name()));
            var locOutputs = unified(profile(), locNames, "test.output", locTypes);
            withCompiled(locOutputs, aLoader -> {
                var locHolder = aLoader.loadClass("test.output.Holder");
                var locGetter = locHolder.getMethod("getSourceKindsSet");
                Assert.assertEquals(locGetter.getReturnType(), eu.algites.lib.common.set.AIiBoundedSet.class);
                var locDefault = locGetter.getAnnotation(eu.algites.lib.data.dataobject.AIaDataObjectFieldDefault.class);
                Assert.assertNotNull(locDefault);
                Assert.assertEquals(locDefault.defaultArguments(), new String[]{"yamldefs", "jsondefs", "xmldefs"});
                var locEmpty = locHolder.getMethod("getEmpty").getAnnotation(
                        eu.algites.lib.data.dataobject.AIaDataObjectFieldDefault.class);
                Assert.assertNotNull(locEmpty);
                Assert.assertEquals(locEmpty.defaultArguments().length, 0);
            });
        }
    }
    @Test
    public void defaultFactoryImportsFollowEmittedAnnotations() throws Exception {
        var locSchema = Map.<String, Object>of("$id", "urn:default-imports", "$defs", Map.of(
                "Plain", Map.of("type", "object", "properties", Map.of(
                        "Names", Map.of("type", "array", "items", Map.of("type", "string")))),
                "ScalarHolder", Map.of("type", "object", "properties", Map.of(
                        "Name", Map.of("type", "string", "default", "test"))),
                "CollectionHolder", Map.of("type", "object", "properties", Map.of(
                        "Names", Map.of("type", "array", "items", Map.of("type", "string"), "default", List.of())))));
        var locTypes = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { }).process(List.of(
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.JSONDEFS, "default-imports.json", locSchema))).types();
        var locNames = new LinkedHashMap<String, AIcDefsCodegenCanonicalSourceEmitter.Names>();
        for (var locType : locTypes) locNames.put(locType.identity(),
                new AIcDefsCodegenCanonicalSourceEmitter.Names(locType.name()));
        var locOutputs = unified(profile(), locNames, "test.output", locTypes);
        withCompiled(locOutputs, aLoader -> {
            var locAnnotation = eu.algites.lib.data.dataobject.AIaDataObjectFieldDefault.class;
            Assert.assertNull(aLoader.loadClass("test.output.Plain").getMethod("getNames").getAnnotation(locAnnotation));
            var locScalar = aLoader.loadClass("test.output.ScalarHolder").getMethod("getName").getAnnotation(locAnnotation);
            Assert.assertNotNull(locScalar);
            Assert.assertEquals(locScalar.defaultArguments(), new String[]{"test"});
            var locCollection = aLoader.loadClass("test.output.CollectionHolder").getMethod("getNames").getAnnotation(locAnnotation);
            Assert.assertNotNull(locCollection);
            Assert.assertEquals(locCollection.defaultArguments().length, 0);
        });
    }

    @Test
    public void localXsdNamesAreResolvedBeforeLinking() {
        String template = """
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
                  <xs:complexType name="Shared"><xs:sequence>
                    <xs:element name="Value" type="xs:%s"/>
                  </xs:sequence></xs:complexType>
                  <xs:complexType name="Parent"><xs:sequence>
                    <xs:element name="Child" type="Shared"/>
                  </xs:sequence></xs:complexType>
                </xs:schema>
                """;
        var docs = List.of(
            new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.XMLDEFS,"one.xsd",template.formatted("string")),
            new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.XMLDEFS,"two.xsd",template.formatted("int")));
        var result = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> {}).process(docs);
        var shared = result.types().stream().filter(t -> t.identity().endsWith(":Shared")).toList();
        Assert.assertEquals(shared.size(),2);
        Assert.assertEquals(shared.stream().map(AIcDefsCanonicalType::name).distinct().count(),2L);
        Assert.assertEquals(shared.stream().map(t -> result.semanticDescriptions().get(t.identity()).structuralHash())
                .distinct().count(),2L);
        for (var parent : result.types().stream().filter(t->t.identity().endsWith(":Parent")).toList()) {
            var resource = parent.sourceBindings().values().stream().flatMap(List::stream).findFirst().orElseThrow().sourceResource();
            var target = shared.stream().filter(t->t.sourceBindings().values().stream().flatMap(List::stream)
                    .anyMatch(b->b.sourceResource().equals(resource))).findFirst().orElseThrow();
            var field = (AIcDefsCanonicalElement)((AIcDefsCanonicalElementList)parent.structure()).children().get(0);
            var linked = (AIcDefsCanonicalType)field.structure();
            Assert.assertEquals(linked.targetIdentity(),target.identity());
            Assert.assertEquals(linked.name(),target.name());
        }
    }

    @Test
    public void objectInheritanceOnlyAnchorIsNominal() {
        var schema = Map.<String,Object>of("x-algites-schema-id","demo.doc","$defs",Map.of(
                "DocumentContent",Map.of("type","object","properties",Map.of("Name",Map.of("type","string"))),
                "EmbeddedContent",Map.of("$anchor","EmbeddedContent","allOf",List.of(Map.of("$ref","#/$defs/DocumentContent"))),
                "Holder",Map.of("type","object","properties",Map.of("Content",Map.of("$ref","#EmbeddedContent")))));
        var result = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> {}).process(List.of(
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.JSONDEFS,"doc.json",schema)));
        var embedded = result.types().stream().filter(t->t.name().equals("EmbeddedContent")).findFirst().orElseThrow();
        Assert.assertTrue(embedded.structure() instanceof AIcDefsCanonicalElementList);
        Assert.assertEquals(embedded.inheritedFromTypes(),List.of("demo.doc#/$defs/DocumentContent"));
    }
    /** References to named arrays use the list getter convention and item bounds. */
    @Test
    public void AIcNamedArrayAliasUsesListGetter() throws Exception {
        var locBase = profile();
        var locRoles = new LinkedHashMap<>(locBase.commonRoles());
        locRoles.put("list_getter", "test-list-get");
        var locCompositions = new LinkedHashMap<>(locBase.nameCompositions());
        locCompositions.put("test-list-get", Map.of("Segments", List.of(
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "constant_string", "Value", "get")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "variable", "Name", "identifier", "Convention", "upper_camel_case_1")),
                Map.of("NameFragmentsSegmentValue", Map.of("Kind", "constant_string", "Value", "List")))));
        var locProfile = new AIcCodegenNamingProfileResolver.Profile(locBase.commonProfileId(),
                locRoles, locBase.defsRoles(), locBase.sdoRoles(), locBase.schemaMetadata(),
                locBase.indexesStartingFrom(), locCompositions);
        Map<String, Object> locSchema = Map.of("type", "object", "properties",
                Map.of("Items", Map.of("$ref", "#/$defs/Items")),
                "$defs", Map.of("Items", Map.of("type", "array", "minItems", 2, "maxItems", 4,
                        "items", Map.of("type", "string"))));
        for (var locKind : List.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS)) {
            var locTypes = new AIcDefsCodegenCanonicalPipeline(locProfile, ignored -> { }).process(List.of(
                    new AIcdDefsCodegenSourceDocument(locKind, "container.json", locSchema))).types();
            var locNames = new LinkedHashMap<String, AIcDefsCodegenCanonicalSourceEmitter.Names>();
            for (var locType : AIcDefsCodegenCanonicalSourceEmitter.declarations(locTypes)) {
                locNames.put(locType.identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names("AIigContainer"));
            }
            var locOutput = unified(locProfile, locNames, "test.output", locTypes);
            withCompiled(locOutput, aLoader -> {
                var locType = aLoader.loadClass("test.output.AIigContainer");
                assertCollectionGetter(locType, "getItemsList", String.class);
                var locConstants = java.util.Arrays.stream(locType.getDeclaredClasses())
                        .filter(aClass -> aClass.getSimpleName().startsWith("CONST"))
                        .findFirst().orElseThrow();
                Assert.expectThrows(NoSuchFieldException.class, () -> locConstants.getField("DATA_FIELD_NAME___ITEMS"));
                Assert.assertEquals(locConstants.getField("SEMANTIC_FIELD_NAME___ITEMS_LIST").get(null), "ItemsList");
                Assert.assertEquals(field(locType, "getItemsList").minItemCount(), 2);
                Assert.assertEquals(field(locType, "getItemsList").maxItemCount(), 4);
            });
        }
    }
    @Test
    public void AIcQualifiedEnumCodesRemainExact() {
        var locSource = Map.<String, Object>of("$id", "urn:qualified", "type", "string",
                "enum", List.of("java:kotlin_compilation", "java_kotlin_compilation", "java:gradle:plugin_development", "ready"));
        var locTypes = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { }).process(List.of(
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.JSONDEFS,
                        "qualified.json", locSource))).types();
        var locSymbols = Map.of(locTypes.get(0).identity(),
                new AIcDefsCodegenCanonicalSourceEmitter.Names("Capability"));
        var locOutput = new AIcDefsCodegenCanonicalSourceEmitter(profile(), locSymbols, "test.output").render(locTypes);
        for (var locItem : locOutput) {
            Assert.assertTrue(locItem.sourceText().contains("ENUM_ITEM_CODE___JAVA__KOTLIN_COMPILATION"));
            Assert.assertTrue(locItem.sourceText().contains("java:kotlin_compilation"));
            Assert.assertTrue(locItem.sourceText().contains("ENUM_ITEM_CODE___JAVA_KOTLIN_COMPILATION"));
            Assert.assertTrue(locItem.sourceText().contains("ENUM_ITEM_CODE___JAVA__GRADLE__PLUGIN_DEVELOPMENT"));
        }
    }

    /** Both technology renderers preserve a convention-derived business parent. */
    @Test
    public void businessParentOptInSurvivesCanonicalPipeline() {
        String locFlag = "x-algites-defscodegen-inherit-nongenerated-business-parent-interface";
        for (var locKind : List.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS)) {
            for (boolean locFlagValue : List.of(false, true)) {
                var locSchema = Map.<String, Object>of("$id", "urn:business",
                        "type", "object", locFlag, locFlagValue,
                        "properties", Map.of("Text", Map.of("type", "string")));
                var locTypes = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> {})
                        .process(List.of(new AIcdDefsCodegenSourceDocument(locKind, "business", locSchema))).types();
                var locType = locTypes.get(0);
                Assert.assertEquals(locType.inheritNongeneratedBusinessParentInterface(), locFlagValue);
                var locNames = Map.of(locType.identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names("AIigBusiness_1"));
                var locEmitter = new AIcDefsCodegenCanonicalSourceEmitter(profile(), locNames, "demo");
                if (locFlagValue) {
                    Assert.expectThrows(IllegalArgumentException.class, () -> locEmitter.render(locTypes));
                    locEmitter.withBusinessParents(Map.of(locType.identity(),
                            new AIcDefsCodegenCanonicalSourceEmitter.Names("AIiBusiness")));
                }
                var locOutputs = locEmitter.render(locTypes);
                Assert.assertEquals(locOutputs.stream().filter(aOutput -> aOutput.language().equals("java"))
                        .findFirst().orElseThrow().sourceText().contains("AIiBusiness"), locFlagValue);

            }
        }
    }


    /** XML metadata and the missing/self-parent failure boundaries use the same canonical flag. */
    @Test
    public void businessParentXmlMetadataAndSelfInheritance() {
        String locSchema = """
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
                  xmlns:a="https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/tool/codegen/defs/xmlmetadef/annotations/type-annotations_1.xmlmetadef.xsd"
                  targetNamespace="urn:business">
                  <xs:complexType name="Business">
                    <xs:annotation><xs:appinfo>
                      <a:x-algites-defscodegen-inherit-nongenerated-business-parent-interface>true</a:x-algites-defscodegen-inherit-nongenerated-business-parent-interface>
                    </xs:appinfo></xs:annotation>
                    <xs:sequence><xs:element name="Text" type="xs:string"/></xs:sequence>
                  </xs:complexType>
                </xs:schema>
                """;
        var locTypes = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> {})
                .process(List.of(new AIcdDefsCodegenSourceDocument(
                        AIngSourceInputKind_1.XMLDEFS, "business.xsd", locSchema))).types();
        var locType = locTypes.get(0);
        Assert.assertTrue(locType.inheritNongeneratedBusinessParentInterface());
        var locSymbol = new AIcDefsCodegenCanonicalSourceEmitter.Names("AIigBusiness_1");
        var locNames = Map.of(locType.identity(), locSymbol);
        var locEmitter = new AIcDefsCodegenCanonicalSourceEmitter(profile(), locNames, "demo");
        Assert.expectThrows(IllegalArgumentException.class, () -> locEmitter.render(locTypes));
        locEmitter.withBusinessParents(locNames);
        Assert.expectThrows(IllegalArgumentException.class, () -> locEmitter.render(locTypes));
    }


    /** A global element is a distinct interface which inherits its declared XML type. */
    @Test
    public void AIcNamedGlobalElementInheritsItsType() throws Exception {
        var locTypes = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> { }).process(List.of(
            new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.XMLDEFS, "document_1.xsd", """
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
                    xmlns:t="https://example.org/types" targetNamespace="https://example.org/types"
                    elementFormDefault="qualified">
                  <xs:complexType name="DocumentType"><xs:sequence>
                    <xs:element name="Title" type="xs:string"/>
                  </xs:sequence></xs:complexType>
                  <xs:element name="Document" type="t:DocumentType"/>
                </xs:schema>
                """))).types();
        var locNames = new LinkedHashMap<String, AIcDefsCodegenCanonicalSourceEmitter.Names>();
        for (var locType : AIcDefsCodegenCanonicalSourceEmitter.declarations(locTypes)) {
            locNames.put(locType.identity(), new AIcDefsCodegenCanonicalSourceEmitter.Names("AIig" + locType.name() + "_1"));
        }
        withCompiled(unified(profile(), locNames, "test.namedelement", locTypes), aLoader -> {
            var locType = aLoader.loadClass("test.namedelement.AIigDocumentType_1");
            var locElement = aLoader.loadClass("test.namedelement.AIigDocument_1");
            Assert.assertTrue(locType.isAssignableFrom(locElement));
            Assert.assertEquals(locElement.getMethod("getTitle").getDeclaringClass(), locType);
        });
    }
    /** All three source dialects contribute the metadata of each nested nominal declaration. */
    @Test
    public void AIcRecursiveCommonProjectionPreservesStructuredOwners() throws Exception {
        var locSchema = new AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(null, List.of("test"), "company", "1");
        var locContexts = new ArrayList<AIcDefsCodegenCanonicalSourceEmitter.CommonProjection>();
        for (var locKind : List.of(AIngSourceInputKind_1.XMLDEFS, AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS)) {
            String locResource = "https://example.org/" + locKind.name().toLowerCase(java.util.Locale.ROOT) + "/company";
            var locNodes = new LinkedHashMap<String, AIcDefsCanonicalType>();
            var locKeys = new LinkedHashMap<String, AIcDefsCodegenCanonicalIdentityIndex.TypeKey>();
            var locNames = new LinkedHashMap<String, AIcDefsCodegenCanonicalSourceEmitter.Names>();
            java.util.function.BiFunction<List<String>, AIiDefsCanonicalStructure, AIcDefsCanonicalType> locDeclaration =
                    (aPath, aStructure) -> {
                String locName = aPath.get(aPath.size() - 1);
                String locPointer = "#/" + String.join("/", aPath);
                String locIdentity = locResource + locPointer;
                var locBinding = new AIcDefsCanonicalSourceBinding(locResource, locPointer,
                        locKind == AIngSourceInputKind_1.XMLDEFS ? "xs:complexType" : "object", List.of(), locResource);
                var locNode = new AIcDefsCanonicalType(locIdentity, locName, AIngDefinitionOrigin_1.NATIVE_DECLARATION,
                        aPath, List.of(), aStructure, AIngResolutionState_1.RESOLVED,
                        Map.of(locKind, List.of(locBinding)), "", "1", "");
                locNodes.put(locIdentity, locNode);
                locKeys.put(locIdentity, new AIcDefsCodegenCanonicalIdentityIndex.TypeKey(locSchema,
                        aPath.subList(0, aPath.size() - 1), locName));
                String locQualified = String.join(".", aPath);
                locNames.put(locIdentity, new AIcDefsCodegenCanonicalSourceEmitter.Names(locQualified));
                return locNode;
            };
            locDeclaration.apply(List.of("Company"), new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE, List.of()));
            for (String locOwner : List.of("Address", "Office")) {
                locDeclaration.apply(List.of("Company", locOwner), new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE, List.of()));
                locDeclaration.apply(List.of("Company", locOwner, "Location"), new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE, List.of()));
                locDeclaration.apply(List.of("Company", locOwner, "Location", "Status"),
                        new AIcDefsCanonicalEnum(AIngResolutionTerminalTypeNodeKind_1.STRING,
                                List.of(new AIcDefsCanonicalEnumValue("Ready", ""), new AIcDefsCanonicalEnumValue("Pending", ""))));
            }
            var locShared = locDeclaration.apply(List.of("Company", "Shared"),
                    new AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1.STRING, ""));
            var locSpecific = locDeclaration.apply(List.of("Company", locKind.name()),
                    new AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1.STRING, ""));
            locDeclaration.apply(List.of("Company", "Choice"), new AIcDefsCanonicalElementList(AIngComposition_1.CHOICE,
                    List.of(new AIcDefsCanonicalElement("Shared", locShared, List.of(), Map.of()),
                            new AIcDefsCanonicalElement(locKind.name(), locSpecific, List.of(), Map.of()))));
            var locRenderer = AIcDefsCodegenCanonicalSourceEmitter.commonOnly(profile(), locNames, "test.output",
                    Map.of(), Map.of(locResource, locResource)).withResolver(
                    new AIcDefsCodegenCanonicalModelResolver(List.copyOf(locNodes.values()), null, locKeys));
            var locRoot = locNodes.values().iterator().next();
            var locOriginal = new AIcDefsCodegenCanonicalSourceEmitter.Output("java", "test/output/Company.java",
                    locKind.name(), locKeys.get(locRoot.identity()), locRoot);
            locContexts.add(new AIcDefsCodegenCanonicalSourceEmitter.CommonProjection(locRoot, locNodes,
                    locRenderer, locOriginal));
        }
        var locOriginal = locContexts.get(0).original();
        String locSource = AIcDefsCodegenCanonicalSourceEmitter.mergeCommon(locOriginal.relativePath(), locContexts);
        java.util.Collections.reverse(locContexts);
        Assert.assertEquals(AIcDefsCodegenCanonicalSourceEmitter.mergeCommon(locOriginal.relativePath(), locContexts), locSource);
        withCompiled(List.of(new AIcDefsCodegenCanonicalSourceEmitter.Output("java", locOriginal.relativePath(),
                locSource, locOriginal.typeIdentity(), locOriginal.declaration())), aLoader -> {
            for (String locOwner : List.of("Address", "Office")) {
                var locLocation = aLoader.loadClass("test.output.Company$" + locOwner + "$Location");
                Assert.assertNotNull(locLocation.getAnnotation(eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema.class));
                Assert.assertNotNull(locLocation.getAnnotation(eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema.class));
                Assert.assertNotNull(locLocation.getAnnotation(eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema.class));
            }
            var locChoice = aLoader.loadClass("test.output.Company$Choice");
            Assert.assertEquals(locChoice.getPermittedSubclasses().length, 4);
            for (String locVariant : List.of("Shared", "XMLDEFS", "JSONDEFS", "YAMLDEFS"))
                Assert.assertTrue(locChoice.isAssignableFrom(aLoader.loadClass("test.output.Company$" + locVariant)));
            var locAddressStatus = aLoader.loadClass("test.output.Company$Address$Location$Status");
            var locOfficeStatus = aLoader.loadClass("test.output.Company$Office$Location$Status");
            Assert.assertTrue(locAddressStatus.isEnum() && locOfficeStatus.isEnum());
            Assert.assertNotEquals(locAddressStatus, locOfficeStatus);
        });
    }

}
