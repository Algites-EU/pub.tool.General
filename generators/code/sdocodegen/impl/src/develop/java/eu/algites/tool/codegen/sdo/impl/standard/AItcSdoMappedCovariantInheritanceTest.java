package eu.algites.tool.codegen.sdo.impl.standard;

import eu.algites.lib.naming.convention.AIiNameComponentValue;
import eu.algites.lib.common.list.AIiMultiMappedList;
import eu.algites.lib.data.dataobject.AIaDataObjectField;
import eu.algites.lib.data.dataobject.AIaDataObjectListKeyDefinition;
import eu.algites.lib.data.dataobject.AIiDataObject;
import eu.algites.lib.data.dataobject.AIaDataObject;
import eu.algites.lib.naming.convention.AIiNameConventionCatalog;
import eu.algites.tool.codegen.sdo.AIcdSdoGenerationResult;
import eu.algites.tool.codegen.common.AIxCodegenValidationException;
import eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.tools.ToolProvider;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Verify generic setter inheritance when a neutral descendant refines a
 * {@link List} into an indexed {@link AIiMultiMappedList}.
 *
 * <p>The regression is about generated source <em>compilation</em>, not merely
 * successful generation: the concrete getter must implement both the read-only
 * derived interface and the generic writable parent contract.
 *
 * @author linhart1
 */
public final class AItcSdoMappedCovariantInheritanceTest {
    /** Schema-neutral value read contract. */
    @AIaDataObject
    public interface AIigMappedBaseRule_1 extends AIiDataObject { }

    /** Neutral value-contract descendant refining the common rule. */
    @AIaDataObject
    public interface AIigMappedRule_1 extends AIigMappedBaseRule_1 { }

    /** Schema-neutral list; its mutable counterpart requires a type parameter. */
    @AIaDataObject
    public interface AIigMappedParent_1 extends AIiDataObject {
        /** @return all rules in schema order */
        @AIaDataObjectField()
        List<? extends AIigMappedBaseRule_1> getRuleList();
    }

    /** Neutral indexed collection refining the inherited list getter. */
    @AIaDataObject
    public interface AIigMappedChild_1 extends AIigMappedParent_1 {
        /** @return the same rules, with typed named indexes */
        @AIaDataObjectListKeyDefinition(name = "ByRuleName", fields = {"name"}, required = true)
        AIiMultiMappedList<? extends AIigMappedRule_1> getRuleList();
    }

    /** A direct nested DataObject uses the scalar generic-parameter naming role. */
    @AIaDataObject
    public interface AIigObjectHolder_1 extends AIiDataObject {
        /** @return one nested contract */
        @AIaDataObjectField()
        AIigMappedBaseRule_1 getConfiguration();
    }

    /** Verify scalar and list-item naming remain separate without a list setter. */
    @Test
    public void testGenericFieldParameterNaming() {
        var result = new AIcSdoCodegenService("regression", "regression", "regression", "regression", new Names("AIig"), "regression", new Names("AIcgd")).generate(
                AIigObjectHolder_1.class, "g", new Names("AIig"),
                new Names("AIigd"), new Names("AIcgd"), "impl.intf", "impl");
        String source = result.mutableInterface().source();
        Assert.assertTrue(source.contains("TConfiguration extends "), source);
        Assert.assertTrue(source.contains("setConfiguration(TConfiguration"), source);
        Assert.assertFalse(source.contains("TConfigurationItem"), source);
    }

    /** Plain bounded collection; the collection itself is never a DataObject. */
    @AIaDataObject
    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(
            schemaId = "regression.bounded", schemaVersion = 1)
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(
            schemaId = "regression.bounded.yaml", schemaVersion = 1)
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(
            namespace = "urn:regression", namespaceLocalName = "BoundedHolder")
    public interface AIigBoundedHolder_1 extends AIiDataObject {
        /** @return bounded values, initially empty and without a setter */
        @AIaDataObjectField(minItemCount = 1)
        eu.algites.lib.common.list.AIiBoundedList<? extends String> getTypesList();
    }

    /**
     * Preserve the bounded collection interface and all independent schema
     * annotations in both emitted types, without synthesizing a list setter.
     */
    @Test
    public void testBoundedGetterAndSchemaMetadataSurviveSdoGeneration() {
        var result = new AIcSdoCodegenService("regression", "regression", "regression", "regression", new Names("AIig"), "regression", new Names("AIcgd")).generate(
                AIigBoundedHolder_1.class, "g", new Names("AIig"),
                new Names("AIigd"), new Names("AIcgd"), "impl.intf", "impl");
        String writable = result.mutableInterface().source();
        String concrete = result.implementation().source();
        Assert.assertTrue(writable.contains("AIiBoundedList<TTypesListItem>"), writable);
        Assert.assertTrue(concrete.contains("AIiBoundedList<java.lang.String> getTypesList()"), concrete);
        Assert.assertTrue(concrete.contains("AIiBoundedList<java.lang.String> get_TypesList()"), concrete);
        for (String code : List.of(writable, concrete)) {
            Assert.assertTrue(code.contains("AIaDataObjectJsonSchema"), code);
            Assert.assertTrue(code.contains("AIaDataObjectYamlSchema"), code);
            Assert.assertTrue(code.contains("AIaDataObjectXmlSchema"), code);
            Assert.assertFalse(code.contains("void setTypesList("), code);
            Assert.assertFalse(code.contains("AIiMultiMappedListForwarding"), code);
            Assert.assertFalse(code.contains("AIaJsonDataObject"), code);
            Assert.assertFalse(code.contains("AIaYamlDataObject"), code);
        }
    }

    /** A sealed-choice-like marker without DataObject semantics or SDO output. */
    public interface AIigNameFragmentsSegmentChoice_1 { }

    /** Legacy-compatible helper with DO ancestry but no own/inherited SDO annotation. */
    public interface AIigNameFragmentsSegmentValueContent_1 extends AIiDataObject { }

    /** An ordinary DataObject referencing two auxiliary types without writable counterparts. */
    @AIaDataObject
    public interface AIigChoiceContainer_1 extends AIiDataObject {
        /** @return zero or more immutable choice values */
        @AIaDataObjectField()
        List<? extends AIigNameFragmentsSegmentChoice_1> getSegmentsList();

        /** @return an unannotated helper that must retain its read-only name */
        @AIaDataObjectField()
        AIigNameFragmentsSegmentValueContent_1 getContent();
    }

    /**
     * An auxiliary Java choice and an unannotated DataObject helper cannot acquire
     * a phantom AIigd type merely because their names fit the selected profile.
     * The complete generated SDO pair must compile against the original helpers.
     *
     * @throws IOException if temporary regression files cannot be written
     */
    @Test
    public void testAuxiliaryChoiceTypesKeepReadOnlyReferences() throws IOException {
        var locService = new AIcSdoCodegenService("regression", "regression", "regression", "regression", new Names("AIig"), "regression", new Names("AIcgd"));
        Assert.assertFalse(AIcSdoCodegenService.isSdoInput(AIigNameFragmentsSegmentChoice_1.class));
        Assert.assertFalse(AIcSdoCodegenService.isSdoInput(AIigNameFragmentsSegmentValueContent_1.class));
        var locResult = locService.generate(AIigChoiceContainer_1.class, "g",
                new Names("AIig"), new Names("AIigd"), new Names("AIcgd"),
                "impl.intf", "impl");
        String locMutable = locResult.mutableInterface().source();
        String locConcrete = locResult.implementation().source();
        String locReadChoice = AIigNameFragmentsSegmentChoice_1.class.getCanonicalName();
        String locReadContent = AIigNameFragmentsSegmentValueContent_1.class.getCanonicalName();
        /* Even when a hand-authored read-only helper declares plain List,
         * the writable contract must return AIiBoundedList and must never
         * introduce a collection setter or phantom SDO choice type. */
        Assert.assertTrue(locMutable.contains("AIiBoundedList<TSegmentsListItem> getSegmentsList()"), locMutable);
        Assert.assertTrue(locConcrete.contains("AIiBoundedList<" + locReadChoice + "> getSegmentsList()"), locConcrete);
        for (String locSource : List.of(locMutable, locConcrete)) {
            Assert.assertFalse(locSource.contains("void setSegmentsList("), locSource);
            Assert.assertTrue(locSource.contains(locReadChoice), locSource);
            Assert.assertTrue(locSource.contains(locReadContent), locSource);
            Assert.assertFalse(locSource.contains("AIigdNameFragmentsSegmentChoice_1"), locSource);
            Assert.assertFalse(locSource.contains("AIigdNameFragmentsSegmentValueContent_1"), locSource);
        }
        Path locTemp = Files.createTempDirectory("sdo-unannotated-choice-");
        try {
            List<Path> locFiles = new ArrayList<>();
            for (var locSource : List.of(locResult.mutableInterface(), locResult.implementation())) {
                Path locFile = locTemp.resolve(locSource.relativePath());
                Files.createDirectories(locFile.getParent());
                Files.writeString(locFile, locSource.source());
                locFiles.add(locFile);
            }
            Path locClasses = locTemp.resolve("classes");
            Files.createDirectories(locClasses);
            var locArguments = new ArrayList<String>(List.of("-proc:none", "-encoding", "UTF-8",
                    "-classpath", System.getProperty("java.class.path"),
                    "-d", locClasses.toString()));
            locArguments.addAll(locFiles.stream().map(Path::toString).toList());
            Assert.assertEquals(ToolProvider.getSystemJavaCompiler().run(null, null, null,
                    locArguments.toArray(String[]::new)), 0,
                    "SDO sources referencing immutable choice/helper types must compile");
        } finally {
            try (var locFiles = Files.walk(locTemp)) {
                for (Path locPath : locFiles.sorted(Comparator.reverseOrder()).toList())
                    Files.deleteIfExists(locPath);
            }
        }
    }

    /**
     * Minimal deterministic naming profile used only by this compiler regression.
     * It is intentionally independent of deployed naming resources.
     */
    private static final class Names implements AIiNameConventionCatalog<eu.algites.lib.naming.convention.AIigCommonNamingConventions_1> {
        @Override public String convertVariableValueBetweenVariableConventions(String aValue, String aSource, String aTarget) {
            if (aSource.equals(aTarget)) return aValue;
            if (!"upper_camel_case_1".equals(aSource) || !"lower_kebab_case_1".equals(aTarget))
                throw new IllegalArgumentException("Unsupported test identifier conversion: " + aSource + " -> " + aTarget);
            return aValue.replaceAll("([A-Z]+)([A-Z][a-z])", "$1-$2")
                    .replaceAll("([a-z0-9])([A-Z])", "$1-$2").toLowerCase(java.util.Locale.ROOT);
        }

        private final String prefix;

        /** @param aPrefix generated type prefix of this profile */
        private Names(String aPrefix) { prefix = aPrefix; }

        /** {@inheritDoc} */
        @Override public Set<String> getNameConventionIds() { return Set.of("regression"); }
        @Override public boolean hasStructuralRole(String aNameConventionId, String aStructuralRoleId) { return !aStructuralRoleId.startsWith("multi_mapped_list_"); }

        /** {@inheritDoc} */

        /** {@inheritDoc} */

        /** {@inheritDoc} */

        /** {@inheritDoc} */
        @Override public String evaluateVariableConventionIdInNameComposition(String aProfile, String aStructuralRole, String aVariableName) {
            return "upper_camel_case_1";
        }

        /** {@inheritDoc} */
        @Override public boolean isNameMatchingConventionForStructuralRole(String aProfile, String aStructuralRole, String aName) { return true; }

        /** {@inheritDoc} */
        @Override public Map<String, AIiNameComponentValue> extractVariableValuesFromName(String aProfile, String aStructuralRole, String aName) {
            if ("standard_getter".equals(aStructuralRole))
                return AIiNameComponentValue.singleValues(Map.of("identifier", aName.substring(3)));
            if ("type_name".equals(aStructuralRole)) {
                String locBase = aName;
                for (String locPrefix : List.of("AIigd", "AIcgd", "AIig")) {
                    if (locBase.startsWith(locPrefix)) {
                        locBase = locBase.substring(locPrefix.length());
                        break;
                    }
                }
                if (locBase.endsWith("_1")) locBase = locBase.substring(0, locBase.length() - 2);
                return AIiNameComponentValue.singleValues(Map.of("identifier", locBase, "version", "1"));
            }
            return AIiNameComponentValue.singleValues(Map.of("identifier", aName));
        }

        /** {@inheritDoc} */
        @Override public String composeNameFromVariableValues(String aProfile, String aStructuralRole,
                Map<String, AIiNameComponentValue> aValues, Map<String,String> aSourceConvention) {
            String locName = java.util.Objects.requireNonNullElse(
                    AIiNameComponentValue.singleValueOrNull(aValues, "identifier"), "");
            return switch (aStructuralRole) {
                case "type_name", "file_name_stem" -> prefix + locName + "_1";
                case "file_name_suffix" -> ".java";
                case "standard_setter" -> "set" + locName;
                case "method_parameter_name" -> "a" + locName;
                case "read_only_proxy_class" -> "ROP";
                case "raw_getter" -> "get_" + locName;
                case "raw_presence_checker_method" -> "isPresent_" + locName;
                case "raw_unsetter" -> "unset_" + locName;
                case "raw_empty_setter" -> "setEmpty_" + locName;
                case "raw_empty_checker_method" -> "isEmpty_" + locName;
                case "generic_field_type_parameter_name" -> "T" + locName;
                case "generic_list_item_type_parameter_name" -> "T" + locName + "Item";
                default -> "get" + locName;
            };
        }
    }

    /** Schema-neutral parent with an optional semantic property. */
    @eu.algites.lib.data.dataobject.AIaDataObject
    public interface AIigUnifiedBase_1 extends AIiDataObject {
        /** @return optional identifier conventions */
        @AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED)
        String getIdentifierConventions();
    }

    /** The same contract refined by XML and JSON metadata on a single type. */
    @eu.algites.lib.data.dataobject.AIaDataObject
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(
            namespace = "urn:unified", namespaceLocalName = "UnifiedDerived",
            definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE)
    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(
            schemaId = "urn:unified", schemaVersion = 1)
    public interface AIigUnifiedDerived_1 extends AIigUnifiedBase_1 {
        /** @return required identifier conventions */
        @Override
        @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName="IdentifierConventions")
        @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName="IdentifierConventions")
        @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(
                namespaceLocalName = "IdentifierConventions",
                valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT)
        @AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED)
        String getIdentifierConventions();
    }

    /**
     * The unified read-only contract must generate one SDO pair without old
     * format-specific parents, even when the child narrows an inherited field.
     */
    @Test
    public void testUnifiedReadContractWithModernFormatMetadata() {
        var result = new AIcSdoCodegenService("regression", "regression", "regression", "regression", new Names("AIig"), "regression", new Names("AIcgd")).generate(
                AIigUnifiedDerived_1.class, "g", new Names("AIig"),
                new Names("AIigd"), new Names("AIcgd"), "impl.intf", "impl");
        String concrete = result.implementation().source();
        Assert.assertTrue(concrete.contains("impl.common.AIcTypedSmartDataObject"), concrete);
        Assert.assertTrue(concrete.contains("AIaSmartDataObjectImplementationBinding"), concrete);
        Assert.assertTrue(!concrete.contains("xmlNestedTypes()"), concrete);
        Assert.assertTrue(!concrete.contains("AIcXmlSmartDataObject"), concrete);
        Assert.assertTrue(!concrete.contains("AIcJsonSmartDataObject"), concrete);
        Assert.assertTrue(result.mutableInterface().source().contains("IdentifierConventions"), "Missing inherited getter");
    }

    /**
     * Generate both sides of an inherited mapped getter, and compile the
     * generated interfaces <em>and</em> implementations together.
     *
     * @throws IOException if the temporary source/output directory is inaccessible
     */
    @Test
    public void testMappedCovariantGetterAndGenericParentCompile() throws IOException {
        var locService = new AIcSdoCodegenService("regression", "regression", "regression", "regression", new Names("AIig"), "regression", new Names("AIcgd"));
        var locInput = new Names("AIig");
        var locMutable = new Names("AIigd");
        var locConcrete = new Names("AIcgd");
        Path locTemp = Files.createTempDirectory("sdo-mapped-covariance-");
        try {
            List<Path> locFiles = new ArrayList<>();
            for (Class<?> locRead : List.of(AIigMappedBaseRule_1.class,
                    AIigMappedRule_1.class, AIigMappedParent_1.class,
                    AIigMappedChild_1.class)) {
                AIcdSdoGenerationResult locResult = locService.generate(
                        locRead, "g", locInput, locMutable, locConcrete, "impl.intf", "impl");
                String locNewSdo = locResult.implementation().source();
                String locNewMutable = locResult.mutableInterface().source();
                Assert.assertTrue(locNewSdo.contains(
                        "extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject"),
                        "Concrete SDO must extend the shared format-independent runtime: " + locNewSdo);
                Assert.assertTrue(locNewSdo.contains(
                        "@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding("),
                        "Concrete implementation must explicitly bind its read contract: " + locNewSdo);
                Assert.assertTrue(locNewSdo.contains("readContracts = {" + locRead.getCanonicalName() + ".class}"),
                        "The binding cannot depend on naming-convention inference: " + locNewSdo);
                Assert.assertTrue(locNewMutable.contains(
                        "eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject"),
                        "Mutable SDO must use the common contract marker: " + locNewMutable);
                Assert.assertTrue(!locNewSdo.contains("xmlNestedTypes()")
                        && !locNewSdo.contains("impl.jsondefs.AIcJsonSmartDataObject")
                        && !locNewSdo.contains("impl.xmldefs.AIcXmlSmartDataObject")
                        && !locNewSdo.contains("impl.yamldefs.AIcYamlSmartDataObject"),
                        "New SDO source cannot link the legacy per-format runtime: " + locNewSdo);
                if (locRead == AIigMappedParent_1.class) {
                    Assert.assertTrue(locNewMutable.contains("AIaDataObjectField"),
                            "New SDO annotations must not emit the deprecated fieldName: " + locNewMutable);
                }
                for (var locSource : List.of(locResult.mutableInterface(), locResult.implementation())) {
                    Path locFile = locTemp.resolve(locSource.relativePath());
                    Files.createDirectories(locFile.getParent());
                    Files.writeString(locFile, locSource.source());
                    locFiles.add(locFile);
                }
                if (locRead == AIigMappedChild_1.class) {
                    String locInterface = locResult.mutableInterface().source();
                    String locImplementation = locResult.implementation().source();
                    Assert.assertTrue(locInterface.contains(
                            "AIiMultiMappedList<TRuleListItem>"), locInterface);
                    Assert.assertTrue(locInterface.contains("<TRuleListItem>"), locInterface);
                    Assert.assertTrue(locImplementation.contains(
                            "AIiMultiMappedList<"), locImplementation);
                    Assert.assertTrue(locImplementation.contains(
                            "AIiMultiMappedList<eu.algites.tool.codegen.sdo.impl.standard.impl.intf."
                            + "AIigdMappedRule_1> getRuleList()"),
                            "Concrete generic list getter must accept add/set: " + locImplementation);
                }
            }
            // Compile actual mutations through the concrete non-generic generated
            // type. This is the user-facing property that wildcard list getters
            // previously prevented.
            Path locCallsite = locTemp.resolve("SdoListMutationUsage.java");
            Files.writeString(locCallsite, """
                    import eu.algites.tool.codegen.sdo.impl.standard.impl.AIcgdMappedChild_1;
                    import eu.algites.tool.codegen.sdo.impl.standard.impl.AIcgdMappedRule_1;
                    final class SdoListMutationUsage {
                        static void apply() {
                            var holder = new AIcgdMappedChild_1();
                            var entry = new AIcgdMappedRule_1();
                            holder.getRuleList().add(entry);
                            holder.getRuleList().set(0, entry);
                        }
                    }
                    """);
            locFiles.add(locCallsite);
            var locCompiler = ToolProvider.getSystemJavaCompiler();
            Assert.assertNotNull(locCompiler, "A JDK compiler is required for generated-source regression");
            Path locClasses = locTemp.resolve("classes");
            Files.createDirectories(locClasses);
            List<String> locArgs = new ArrayList<>(List.of("-encoding", "UTF-8", "-classpath",
                    System.getProperty("java.class.path"), "-d", locClasses.toString()));
            locArgs.addAll(locFiles.stream().map(Path::toString).toList());
            int locStatus = locCompiler.run(null, null, null, locArgs.toArray(String[]::new));
            Assert.assertEquals(locStatus, 0, "Generated mapped-list inheritance must compile");
        } finally {
            try (var locFiles = Files.walk(locTemp)) {
                for (Path locPath : locFiles.sorted(Comparator.reverseOrder()).toList())
                    Files.deleteIfExists(locPath);
            }
        }
    }
    /** A fixed-profile collection item used by both list kinds. */
    @AIaDataObject
    public interface AIigFixedEntry_1 extends AIiDataObject {
        /** @return unique item name */
        @AIaDataObjectField()
        String getName();
    }

    /** In FIXED mode collection item types must be writable without type parameters. */
    @AIaDataObject(setterInheritancePolicy = AInFieldSetterInheritancePolicy.INHERIT_AS_FIXED_PARAMETER)
    public interface AIigFixedHolder_1 extends AIiDataObject {
        /** @return one embedded object */
        @AIaDataObjectField()
        AIigFixedEntry_1 getEntry();

        /** @return indexed, mutable collection of entries */
        @AIaDataObjectField()
        @AIaDataObjectListKeyDefinition(name = "ByName", fields = {"Name"}, required = true)
        AIiMultiMappedList<? extends AIigFixedEntry_1> getEntryList();

        /** @return ordinary bounded list of values */
        @AIaDataObjectField()
        eu.algites.lib.common.list.AIiBoundedList<? extends String> getLabelsList();

        /** @return ordinary bounded list of nested DataObjects */
        @AIaDataObjectField()
        List<? extends AIigFixedEntry_1> getExtraEntriesList();
    }

    /** Inherits the fixed parent collection setters while introducing a new field. */
    @AIaDataObject
    public interface AIigFixedChild_1 extends AIigFixedHolder_1 {
        /** @return optional freeform description */
        @AIaDataObjectField()
        String getDescription();
    }

    @AIaDataObject
    public interface AIigFixedIntermediate_1 extends AIigFixedChild_1 {
        @Override
        @AIaDataObjectField()
        AIigFixedEntry_1 getEntry();
    }

    @AIaDataObject(setterInheritancePolicy = AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
    public interface AIigGenericBranch_1 extends AIiDataObject {
        @AIaDataObjectField(setterInheritancePolicy = AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
        AIigFixedEntry_1 getEntry();

        @AIaDataObjectField()
        AIigFixedEntry_1 getOther();
    }

    @AIaDataObject
    public interface AIigJoinedPolicy_1 extends AIigFixedIntermediate_1, AIigGenericBranch_1 { }

    @AIaDataObject
    public interface AIigJoinedReversePolicy_1 extends AIigGenericBranch_1, AIigFixedIntermediate_1 { }

    @AIaDataObject
    public interface AIigPolicyGrandchild_1 extends AIigJoinedPolicy_1 {
        @Override
        @AIaDataObjectField()
        AIigFixedEntry_1 getEntry();
    }

    /** Eligible nested DataObject with a more specific type. */
    @AIaDataObject
    public interface AIigFixedSpecialEntry_1 extends AIigFixedEntry_1 { }

    /** A child attempting to violate its parent's fixed nested-field contract. */
    @AIaDataObject
    public interface AIigFixedInvalidChild_1 extends AIigFixedHolder_1 {
        /** @return an illegal narrowing of a fixed setter */
        @Override
        @AIaDataObjectField()
        AIigFixedSpecialEntry_1 getEntry();
    }

    /** A child must not narrow a fixed inherited collection item type either. */
    @AIaDataObject
    public interface AIigFixedInvalidListChild_1 extends AIigFixedHolder_1 {
        /** @return illegally narrowed collection */
        @Override
        @AIaDataObjectField()
        AIiMultiMappedList<? extends AIigFixedSpecialEntry_1> getEntryList();
    }

    /**
     * Generate complete fixed SDO hierarchies and actually compile client
     * calls to setEntry, add and set on both MultiMappedList and BoundedList.
     * The test must succeed without raw types, unchecked casts or generated
     * generic type arguments on the fixed holder interfaces.
     *
     * @throws IOException if the generated sources cannot be written
     */
    @Test
    public void testFixedCollectionsAndSettersCompileWithMutableCalls() throws IOException {
        var locService = new AIcSdoCodegenService("regression", "regression", "regression", "regression", new Names("AIig"), "regression", new Names("AIcgd"));
        var locInput = new Names("AIig");
        var locMutable = new Names("AIigd");
        var locConcrete = new Names("AIcgd");
        Path locTemp = Files.createTempDirectory("sdo-fixed-writable-lists-");
        try {
            List<Path> locFiles = new ArrayList<>();
            for (Class<?> locRead : List.of(AIigFixedEntry_1.class,
                    AIigFixedHolder_1.class, AIigFixedChild_1.class,
                    AIigFixedIntermediate_1.class, AIigGenericBranch_1.class,
                    AIigJoinedPolicy_1.class, AIigJoinedReversePolicy_1.class,
                    AIigPolicyGrandchild_1.class)) {
                AIcdSdoGenerationResult locResult = locService.generate(
                        locRead, "g", locInput, locMutable, locConcrete, "impl.intf", "impl");
                String locWritable = locResult.mutableInterface().source();
                String locImplementation = locResult.implementation().source();
                if (locRead == AIigFixedHolder_1.class) {
                    Assert.assertTrue(locWritable.contains("public interface AIigdFixedHolder_1 extends "),
                            "FIXED must not introduce type parameters on the enclosing interface: " + locWritable);
                    Assert.assertTrue(locWritable.contains("AIiMultiMappedList<"
                            + "eu.algites.tool.codegen.sdo.impl.standard.impl.intf.AIigdFixedEntry_1> getEntryList()"),
                            locWritable);
                    Assert.assertTrue(locWritable.contains("AIiBoundedList<java.lang.String> getLabelsList()"),
                            locWritable);
                    Assert.assertTrue(locWritable.contains("AIiBoundedList<"
                            + "eu.algites.tool.codegen.sdo.impl.standard.impl.intf.AIigdFixedEntry_1> getExtraEntriesList()"),
                            locWritable);
                    Assert.assertTrue(locWritable.contains("void setEntry("), locWritable);
                    Assert.assertFalse(locWritable.contains("AIiMultiMappedList<? extends"), locWritable);
                    Assert.assertFalse(locWritable.contains("AIiBoundedList<? extends"), locWritable);
                    Assert.assertTrue(locImplementation.contains("AIiMultiMappedList<"
                            + "eu.algites.tool.codegen.sdo.impl.standard.impl.intf.AIigdFixedEntry_1> getEntryList()"),
                            locImplementation);
                    // The read-only proxy retains the original covariant signature.
                    Assert.assertTrue(locImplementation.contains("AIiMultiMappedList<? extends "
                            + AIigFixedEntry_1.class.getCanonicalName() + "> getEntryList()"),
                            locImplementation);
                    Assert.assertFalse(locWritable.contains("void setEntryList("), locWritable);
                    Assert.assertFalse(locImplementation.contains("void setEntryList("), locImplementation);
                }
                for (var locSource : List.of(locResult.mutableInterface(), locResult.implementation())) {
                    Path locFile = locTemp.resolve(locSource.relativePath());
                    Files.createDirectories(locFile.getParent());
                    Files.writeString(locFile, locSource.source());
                    locFiles.add(locFile);
                }
            }
            Path locCallsite = locTemp.resolve("FixedSdoMutationUsage.java");
            Files.writeString(locCallsite, """
                    import eu.algites.tool.codegen.sdo.impl.standard.impl.AIcgdFixedEntry_1;
                    import eu.algites.tool.codegen.sdo.impl.standard.impl.AIcgdFixedHolder_1;
                    import eu.algites.tool.codegen.sdo.impl.standard.impl.AIcgdFixedChild_1;
                    import eu.algites.tool.codegen.sdo.impl.standard.impl.intf.AIigdFixedHolder_1;
                    import eu.algites.tool.codegen.sdo.impl.standard.impl.intf.AIigdFixedChild_1;
                    final class FixedSdoMutationUsage {
                        static void apply() {
                            var entry = new AIcgdFixedEntry_1();
                            var concrete = new AIcgdFixedHolder_1();
                            concrete.setEntry(entry);
                            concrete.getEntryList().add(entry);
                            concrete.getEntryList().set(0, entry);
                            concrete.getLabelsList().add("first");
                            concrete.getLabelsList().set(0, "second");
                            concrete.getExtraEntriesList().add(entry);
                            concrete.getExtraEntriesList().set(0, entry);
                            AIigdFixedHolder_1 writable = concrete;
                            writable.setEntry(entry);
                            writable.getEntryList().add(entry);
                            writable.getEntryList().set(0, entry);
                            writable.getLabelsList().add("label");
                            writable.getLabelsList().set(0, "updated");
                            writable.getExtraEntriesList().add(entry);
                            writable.getExtraEntriesList().set(0, entry);
                            AIigdFixedChild_1 child = new AIcgdFixedChild_1();
                            child.getEntryList().add(entry);
                            child.getEntryList().set(0, entry);
                            child.getLabelsList().add("inherited");
                            var joined = new eu.algites.tool.codegen.sdo.impl.standard.impl.AIcgdJoinedPolicy_1();
                            joined.setEntry(entry);
                            joined.setOther(entry);
                            var reversed = new eu.algites.tool.codegen.sdo.impl.standard.impl.AIcgdJoinedReversePolicy_1();
                            reversed.setEntry(entry);
                            reversed.setOther(entry);
                            var grandchild = new eu.algites.tool.codegen.sdo.impl.standard.impl.AIcgdPolicyGrandchild_1();
                            grandchild.setEntry(entry);
                            grandchild.setOther(entry);
                        }
                    }
                    """);
            var locCompiler = ToolProvider.getSystemJavaCompiler();
            Assert.assertNotNull(locCompiler, "A JDK compiler is required for generated-source regression");
            Path locClasses = locTemp.resolve("classes");
            Files.createDirectories(locClasses);
            // Generated SDO accessors cast generic values from the runtime's
            // Object-returning collection accessor, which may itself warn.
            // Compile the generated hierarchy first, then separately compile
            // its client with -Werror to prohibit unchecked/raw API usage.
            List<String> locArgs = new ArrayList<>(List.of("-proc:none", "-encoding", "UTF-8",
                    "-classpath", System.getProperty("java.class.path"),
                    "-d", locClasses.toString()));
            locArgs.addAll(locFiles.stream().map(Path::toString).toList());
            int locStatus = locCompiler.run(null, null, null, locArgs.toArray(String[]::new));
            Assert.assertEquals(locStatus, 0, "Generated fixed SDO hierarchy must compile");

            String locCallsiteClasspath = locClasses + java.io.File.pathSeparator
                    + System.getProperty("java.class.path");
            locStatus = locCompiler.run(null, null, null, "-proc:none", "-encoding", "UTF-8",
                    "-Xlint:rawtypes", "-Xlint:unchecked", "-Werror", "-classpath",
                    locCallsiteClasspath, "-d", locClasses.toString(), locCallsite.toString());
            Assert.assertEquals(locStatus, 0,
                    "Fixed SDO add/set calls through writable contracts must compile without raw/unchecked warnings");
        } finally {
            try (var locFiles = Files.walk(locTemp)) {
                for (Path locPath : locFiles.sorted(Comparator.reverseOrder()).toList())
                    Files.deleteIfExists(locPath);
            }
        }
    }

    /** A child cannot use a narrower nested SDO type with a fixed inherited setter. */
    @Test
    public void testFixedInheritedFieldRejectsNarrowing() {
        var locService = new AIcSdoCodegenService("regression", "regression", "regression", "regression", new Names("AIig"), "regression", new Names("AIcgd"));
        Assert.expectThrows(AIxCodegenValidationException.class, () ->
                locService.generate(AIigFixedInvalidChild_1.class, "g",
                        new Names("AIig"), new Names("AIigd"), new Names("AIcgd"),
                        "impl.intf", "impl"));
        Assert.expectThrows(AIxCodegenValidationException.class, () ->
                locService.generate(AIigFixedInvalidListChild_1.class, "g",
                        new Names("AIig"), new Names("AIigd"), new Names("AIcgd"),
                        "impl.intf", "impl"));
    }

}
