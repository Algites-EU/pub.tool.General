package eu.algites.tool.codegen.sdo.impl.standard;

import eu.algites.lib.naming.convention.AIiNameComponentValue;

import eu.algites.tool.codegen.sdo.impl.standard.AIsSdoCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.common.AIxCodegenValidationException;


import eu.algites.tool.codegen.sdo.AIcdGeneratedSdoSource;
import eu.algites.tool.codegen.sdo.AIcdSdoGenerationResult;
import eu.algites.tool.codegen.sdo.AIiSdoCodegenService;
import eu.algites.lib.data.dataobject.AIaDataObjectField;
import eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy;
import eu.algites.lib.data.dataobject.AIaDataObjectFieldDefault;
import eu.algites.lib.data.dataobject.binding.xml.AIiXmlDataObjectNamespace;
import eu.algites.lib.factory.cpdiscovery.AIaCategoryProviderFactoryDefinition;
import eu.algites.lib.common.object.props.labels.AIaFieldLabel;
import eu.algites.lib.data.dataobject.AIiDataObject;
import eu.algites.lib.data.smartdataobject.AIiSmartDataObject;
import eu.algites.lib.naming.convention.AIiNameConventionCatalog;
import java.lang.reflect.Method;
import static eu.algites.tool.codegen.sdo.impl.standard.AIsContractReflection.*;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import eu.algites.lib.data.dataobject.AIaDataObject;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.ArrayList;
import java.util.Objects;

/** Generate mutable contracts and concrete SmartDataObjects from annotated read-only DataObject contracts. */
public final class AIcSdoCodegenService implements AIiSdoCodegenService {
    /**
     * Effective semantic field used by SDO generation. The value getter may be
     * covariantly specialized by a format projection whose method intentionally
     * has no {@link AIaDataObjectField}. The original getter remains the sole
     * source for format-neutral restrictions, labels, and defaults.
     *
     * @param method most-specific getter to implement, including XML projections
     * @param field schema-neutral field definition
     * @param dataMethod original method declaring the schema-neutral field
     */
    private record AIcdGetter(Method method, AIaDataObjectField field, Method dataMethod,
                               AInFieldSetterInheritancePolicy effectivePolicy) {
        private AIcdGetter(Method method, AIaDataObjectField field) {
            this(method, field, method, null);
        }
        private AIcdGetter withPolicy(AInFieldSetterInheritancePolicy policy) {
            return new AIcdGetter(method, field, dataMethod, policy);
        }
    }

    private final String commonNameConventionId;
    private final String sdoNameConventionId;
    private final AIiNameConventionCatalog<?> commonNamingCatalog;
    private final AIiNameConventionCatalog<?> sdoNamingCatalog;
    private final String inputNameConventionId;
    private final String mutableNameConventionId;
    private final String concreteNameConventionId;
    private String nestedInputNameConventionId;
    private String nestedMutableNameConventionId;
    private String nestedConcreteNameConventionId;
    private final String implementationBaseClass;
    private final String readOnlyProxyBaseClass;

    /** Creates a generator using the built-in writable and read-only SDO bases. */
    public AIcSdoCodegenService(String aInputNameConventionId,
            String aMutableNameConventionId, String aConcreteNameConventionId, String aCommonNameConventionId, AIiNameConventionCatalog<?> aCommonNamingCatalog,
            String aSdoNameConventionId, AIiNameConventionCatalog<?> aSdoNamingCatalog) {
        this(aInputNameConventionId, aMutableNameConventionId, aConcreteNameConventionId, aCommonNameConventionId, aCommonNamingCatalog,
                aSdoNameConventionId, aSdoNamingCatalog,
                "eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject",
                "eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy");
    }

    /**
     * Creates a generator with alternative SDO base classes.
     * Custom bases must extend the corresponding built-in runtime and preserve
     * its generic and constructor contracts. Generation validates ancestry using
     * the input contract class loader; compilation checks the generic and constructor contracts.
     * @param aInputNameConventionId convention for read-only contract names
     * @param aMutableNameConventionId convention for generated mutable interface names
     * @param aConcreteNameConventionId convention for generated implementation names
     * @param aCommonNameConventionId convention for common accessor names
     * @param aCommonNamingCatalog catalog defining common accessor names
     * @param aSdoNameConventionId convention for SDO-specific names
     * @param aSdoNamingCatalog catalog defining SDO-specific names
     * @param aImplementationBase fully qualified writable base type
     * @param aReadOnlyProxyBase fully qualified read-only proxy base type
     */
    public AIcSdoCodegenService(String aInputNameConventionId, String aMutableNameConventionId,
            String aConcreteNameConventionId, String aCommonNameConventionId, AIiNameConventionCatalog<?> aCommonNamingCatalog,
            String aSdoNameConventionId, AIiNameConventionCatalog<?> aSdoNamingCatalog, String aImplementationBase, String aReadOnlyProxyBase) {
        commonNameConventionId = Objects.requireNonNull(aCommonNameConventionId);
        commonNamingCatalog = Objects.requireNonNull(aCommonNamingCatalog);
        sdoNameConventionId = Objects.requireNonNull(aSdoNameConventionId);
        sdoNamingCatalog = Objects.requireNonNull(aSdoNamingCatalog);
        inputNameConventionId = Objects.requireNonNull(aInputNameConventionId);
        mutableNameConventionId = Objects.requireNonNull(aMutableNameConventionId);
        concreteNameConventionId = Objects.requireNonNull(aConcreteNameConventionId);
        implementationBaseClass = requireJavaTypeName(aImplementationBase);
        readOnlyProxyBaseClass = requireJavaTypeName(aReadOnlyProxyBase);
    }

    /** Select the independent nested read-only, mutable and concrete naming conventions. */
    public AIcSdoCodegenService withNestedNamingConventions(String aInput, String aMutable, String aConcrete) {
        nestedInputNameConventionId = aInput;
        nestedMutableNameConventionId = aMutable;
        nestedConcreteNameConventionId = aConcrete;
        return this;
    }

    private static void validateBase(String aName, Class<?> aExpected, ClassLoader aLoader) {
        Class<?> locType = null;
        ClassNotFoundException locOriginalMissing = null;
        String locBinaryName = aName;
        while (locType == null) {
            try {
                locType = Class.forName(locBinaryName, false, aLoader);
            } catch (ClassNotFoundException locMissing) {
                if (locOriginalMissing == null) locOriginalMissing = locMissing;
                int locDot = locBinaryName.lastIndexOf('.');
                if (locDot < 0) break;
                locBinaryName = locBinaryName.substring(0, locDot) + "$"
                        + locBinaryName.substring(locDot + 1);
            } catch (LinkageError locFailure) {
                throw baseLoadingFailure(aName, locFailure);
            }
        }
        if (locType == null)
            throw AIsCatalogDiagnostics.validation(
                    AIsSdoCodegenDiagnosticIds.Error.E00183__CONFIGURED_SDO_BASE_CLASS_NOT_FOUND,
                    new String[]{aName}, null, null, locOriginalMissing);
        Class<?> locExpected;
        try {
            locExpected = Class.forName(aExpected.getName(), false, locType.getClassLoader());
        } catch (ClassNotFoundException locMissing) {
            throw AIsCatalogDiagnostics.validation(
                    AIsSdoCodegenDiagnosticIds.Error.E00184__REQUIRED_SDO_BASE_CLASS_NOT_FOUND,
                    new String[]{aExpected.getName()}, null, null, locMissing);
        } catch (LinkageError locFailure) {
            throw baseLoadingFailure(aExpected.getName(), locFailure);
        }
        if (!locExpected.isAssignableFrom(locType))
            throw AIsCatalogDiagnostics.validation(
                    AIsSdoCodegenDiagnosticIds.Error.E00055__CONFIGURED_SDO_BASE_MUST_EXTEND,
                    new String[]{aName, aExpected.getPackageName(), aExpected.getSimpleName()});
    }

    private static RuntimeException baseLoadingFailure(String aName, LinkageError aCause) {
        return AIsCatalogDiagnostics.validation(
                AIsSdoCodegenDiagnosticIds.Error.E00185__CONFIGURED_SDO_BASE_CLASS_LOADING_FAILED,
                new String[]{aName, aCause.toString()}, null, null, aCause);
    }

    private static String requireJavaTypeName(String name) {
        if (name == null || !name.matches("[a-zA-Z_$][a-zA-Z0-9_$]*(\\.[a-zA-Z_$][a-zA-Z0-9_$]*)+"))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsSdoCodegenDiagnosticIds.Error.E00127__EXPECTED_FULLY_QUALIFIED_JAVA_SDO_BASE_CLASS, String.valueOf(name)));
        return name;
    }

    /** {@inheritDoc} */
    @Override
    public AIcdSdoGenerationResult generate(Class<?> aReadContract, String aImplementationMarker) {
        return generate(aReadContract, aImplementationMarker, null, null, null);
    }

    /** {@inheritDoc} */
    @Override
    public Map<Path, AIcdSdoGenerationResult> generateFromSources(Path aSourceRoot,
            List<Path> aContractSources, String aImplementationMarker, List<Path> aDependencyClassPath) {
        return generateFromSources(aSourceRoot, aContractSources, aImplementationMarker,
                aDependencyClassPath, null, null, null);
    }

    /**
     * Compiles generated read contracts in memory and delegates all metadata and
     * inheritance handling to the existing reflection-based generation path.
     */
    public Map<Path, AIcdSdoGenerationResult> generateFromSources(Path aSourceRoot,
            List<Path> aContractSources, String aImplementationMarker, List<Path> aDependencyClassPath,
            AIiNameConventionCatalog<?> aInputNames, AIiNameConventionCatalog<?> aMutableNames,
            AIiNameConventionCatalog<?> aConcreteNames) {
        return generateFromSources(aSourceRoot, aContractSources, aImplementationMarker,
                aDependencyClassPath, aInputNames, aMutableNames, aConcreteNames, "", "");
    }

    /**
     * Generates SDOs from an annotated Java source tree.
     *
     * <p>Source filenames are not used to identify a contract. Reflection over
     * the compiled type determines its DataObject role, so manually authored
     * interfaces can use a naming profile entirely unlike Algites defaults.
     *
     * @param aSourceRoot source root containing Java packages
     * @param aContractSources candidate interface sources, irrespective of their names
     * @param aImplementationMarker implementation marker retained for API compatibility
     * @param aDependencyClassPath dependencies needed to compile and inspect the sources
     * @param aInputNames naming catalog for input roles
     * @param aMutableNames naming catalog for SDO interfaces
     * @param aConcreteNames naming catalog for SDO implementations
     * @param aMutableSubpackage generated interface package suffix
     * @param aConcreteSubpackage generated implementation package suffix
     * @return generated pairs indexed by their canonical source paths
     */
    public Map<Path, AIcdSdoGenerationResult> generateFromSources(Path aSourceRoot,
            List<Path> aContractSources, String aImplementationMarker, List<Path> aDependencyClassPath,
            AIiNameConventionCatalog<?> aInputNames, AIiNameConventionCatalog<?> aMutableNames,
            AIiNameConventionCatalog<?> aConcreteNames,
            String aMutableSubpackage, String aConcreteSubpackage) {
        Objects.requireNonNull(aContractSources, "contract sources");
        if (aContractSources.isEmpty()) return Map.of();
        try (var locCompiled = AIcSdoContractSourceLoader.compile(aSourceRoot, aDependencyClassPath)) {
            Map<Path, AIcdSdoGenerationResult> locResults = new LinkedHashMap<>();
            for (Path locSource : aContractSources) {
                Path locCanonical = locCompiled.validate(locSource);
                Class<?> locClass = locCompiled.load(locCanonical);
                // The neutral annotation may be declared on this interface or
                // inherited from another neutral read-only DataObject. Pure
                // marker interfaces and schema-only projections do not
                // become independent writable SDO inputs.
                if (!isSdoInput(locClass)) continue;
                if (locResults.putIfAbsent(locCanonical, generate(locClass, aImplementationMarker,
                        aInputNames, aMutableNames, aConcreteNames,
                        aMutableSubpackage, aConcreteSubpackage)) != null)
                    throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00128__DUPLICATE_READ_CONTRACT_SOURCE, new String[]{String.valueOf(locCanonical)});
            }
            return Map.copyOf(locResults);
        }
    }

    /** Generates SDO classes using the selected YAML naming catalogs for each of the three roles. */
    public AIcdSdoGenerationResult generate(Class<?> aReadContract, String aImplementationMarker,
            AIiNameConventionCatalog<?> aInputNames, AIiNameConventionCatalog<?> aMutableNames,
            AIiNameConventionCatalog<?> aConcreteNames) {
        return generate(aReadContract, aImplementationMarker, aInputNames, aMutableNames,
                aConcreteNames, "", "");
    }

    /**
     * Generates one SDO pair in optionally distinct Java packages.
     *
     * @param aReadContract a reflected public DataObject contract
     * @param aImplementationMarker optional legacy naming marker
     * @param aInputNames input catalog containing the selected name convention
     * @param aMutableNames output mutable-interface catalog containing the selected name convention
     * @param aConcreteNames output implementation catalog containing the selected name convention
     * @param aMutableSubpackage package suffix for mutable interfaces
     * @param aConcreteSubpackage package suffix for implementations
     * @return pair of generated sources with exact output paths
     */
    public AIcdSdoGenerationResult generate(Class<?> aReadContract, String aImplementationMarker,
            AIiNameConventionCatalog<?> aInputNames, AIiNameConventionCatalog<?> aMutableNames,
            AIiNameConventionCatalog<?> aConcreteNames,
            String aMutableSubpackage, String aConcreteSubpackage) {
        if (contractOwner(aReadContract) != null)
            throw new IllegalArgumentException("Select the root DataObject contract: " + aReadContract.getName());
        return generateTree(aReadContract, aImplementationMarker, aInputNames, aMutableNames, aConcreteNames,
                aMutableSubpackage, aConcreteSubpackage);
    }

    private AIcdSdoGenerationResult generateTree(Class<?> aReadContract, String aImplementationMarker,
            AIiNameConventionCatalog<?> aInputNames, AIiNameConventionCatalog<?> aMutableNames,
            AIiNameConventionCatalog<?> aConcreteNames, String aMutableSubpackage, String aConcreteSubpackage) {
        var locResult = generateOne(aReadContract, aImplementationMarker, aInputNames, aMutableNames, aConcreteNames,
                aMutableSubpackage, aConcreteSubpackage);
        var locMutable = new StringBuilder(locResult.mutableInterface().source());
        var locConcrete = new StringBuilder(locResult.implementation().source());
        for (Class<?> locChild : Arrays.stream(aReadContract.getDeclaredClasses())
                .filter(AIcSdoCodegenService::isSdoInput).sorted(java.util.Comparator.comparing(Class::getName)).toList()) {
            var locChildResult = generateTree(locChild, aImplementationMarker, aInputNames, aMutableNames, aConcreteNames,
                    aMutableSubpackage, aConcreteSubpackage);
            appendNested(locMutable, locChildResult.mutableInterface().source(), false);
            appendNested(locConcrete, locChildResult.implementation().source(), true);
        }
        return new AIcdSdoGenerationResult(withSource(locResult.mutableInterface(), locMutable.toString()),
                withSource(locResult.implementation(), locConcrete.toString()));
    }

    private static AIcdGeneratedSdoSource withSource(AIcdGeneratedSdoSource aOriginal, String aSource) {
        return new AIcdGeneratedSdoSource(aOriginal.typeName(), aOriginal.relativePath(), aSource,
                aOriginal.namespace(), aOriginal.moduleName(), aOriginal.fullyQualifiedTypeName(),
                aOriginal.typeRole(), aOriginal.sourceDefinitionId(), aOriginal.sourceDefinitionVersion());
    }

    private static void appendNested(StringBuilder aOwner, String aSource, boolean aConcrete) {
        String locBody = aSource.substring(aSource.indexOf("\n\n") + 2);
        if (aConcrete) locBody = locBody.replaceFirst("(?m)^public (class |final class |abstract sealed class )", "public static $1");
        aOwner.insert(aOwner.lastIndexOf("}"), "\n" + locBody.indent(4));
    }

    private AIcdSdoGenerationResult generateOne(Class<?> aReadContract, String aImplementationMarker,
            AIiNameConventionCatalog<?> aInputNames, AIiNameConventionCatalog<?> aMutableNames,
            AIiNameConventionCatalog<?> aConcreteNames, String aMutableSubpackage, String aConcreteSubpackage) {
        if (aInputNames == null || aMutableNames == null || aConcreteNames == null)
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00057__MISSING_EXPLICIT_SDO_INPUT_MUTABLE_IMPLEMENTATION_NAMING_PROFILES, new String[]{});
        Objects.requireNonNull(aReadContract, "read contract");
        validateBase(implementationBaseClass,
                eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject.class,
                aReadContract.getClassLoader());
        validateBase(readOnlyProxyBaseClass,
                eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy.class,
                aReadContract.getClassLoader());
        String locMarker = Objects.requireNonNull(aImplementationMarker, "marker");
        if (!locMarker.matches("[a-z][a-z0-9]*")) {
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00129__INVALID_IMPLEMENTATION_MARKER, new String[]{String.valueOf(locMarker)});
        }
        if ((isContractAssignable(eu.algites.lib.common.list.AIiBoundedList.class, aReadContract) || isContractAssignable(eu.algites.lib.common.set.AIiBoundedSet.class, aReadContract)))
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00058__A_COLLECTION_IS_NOT_A_DATAOBJECT, new String[]{String.valueOf(aReadContract)});
        if (!aReadContract.isInterface() || !isContractAssignable(AIiDataObject.class, aReadContract)
                || !isReadContract(aReadContract)) {
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00130__EXPECTED_AN_INTERFACE_EXTENDING_AIIDATAOBJECT, new String[]{String.valueOf(aReadContract)});
        }
        // Recognize the shared annotation on this interface or on any of its
        // read-only DataObject ancestors. A separate XML/JSON/YAML projection
        // is never an independent SDO input merely because it inherits one.
        if (!isSdoInput(aReadContract)) {
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00175__SDO_INPUT_MUST_DECLARE_SCHEMA_NEUTRAL_AIADATAOBJECT, new String[]{String.valueOf(aReadContract.getName())});
        }
        var locParents = Arrays.stream(aReadContract.getInterfaces())
                .filter(AIcSdoCodegenService::isSdoInput).toList();
        LinkedHashMap<String, AIcdGetter> locAll = inheritedFields(aReadContract, aInputNames);
        // Join the schema-neutral structural fields and the XML-only wire
        // projections once, before producing methods or nested-type metadata.
        // The SDO runtime consumes the resulting generated descriptors: it must
        // not rediscover XML child types from unrelated inherited getters.
        if (hasXmlSchema(aReadContract))
            applyXmlFieldProjections(aReadContract, locAll, aInputNames);
        Map<String, String> locEffectiveDataNames = effectiveDataNames(aReadContract, aInputNames);
        /* Mutable interfaces keep the complete read-only hierarchy, but generated
         * concrete SDO implementations never inherit other generated implementations.
         * Each implementation derives directly from the shared SmartDataObject
         * runtime and must therefore emit accessors for every inherited field.
         */
        LinkedHashMap<String, AIcdGetter> locOwn = locAll;
        String locPackage = aReadContract.getPackageName();
        String locMutablePackage = appendedPackage(locPackage, aMutableSubpackage);
        String locConcretePackage = appendedPackage(locPackage, aConcreteSubpackage);
        String locMutableConvention = outputConvention(aReadContract, true);
        String locConcreteConvention = outputConvention(aReadContract, false);
        AIaDataObject locSourceAnnotation = commonDataObjectMetadata(aReadContract);
        var locJsonAnnotation = getDeclaredAnnotation(aReadContract, eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema.class);
        var locYamlAnnotation = getDeclaredAnnotation(aReadContract, eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema.class);
        String locSchemaId = locJsonAnnotation != null ? locJsonAnnotation.schemaId()
                : locYamlAnnotation != null ? locYamlAnnotation.schemaId() : "";
        int locSchemaVersion = locJsonAnnotation != null ? locJsonAnnotation.schemaVersion()
                : locYamlAnnotation != null ? locYamlAnnotation.schemaVersion() : -1;
        String locSourceConvention = inputConvention(aReadContract);
        if (locSourceConvention == null || locSourceConvention.isBlank())
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00131__MISSING_EXPLICIT_INPUT_NAMING_CONVENTION_FOR, new String[]{aReadContract.getName()});
        Map<String, AIiNameComponentValue> locParsedNames = inputValues(aReadContract, aInputNames);
        if (locSchemaId.isBlank()) {
            String locIdentifier = AIiNameComponentValue.singleValueOrNull(locParsedNames, "identifier");
            if (locIdentifier == null || locIdentifier.isBlank())
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00132__INPUT_NAMING_PROFILE_HAS_NO_IDENTIFIER, new String[]{String.valueOf(locSourceConvention)});
            locSchemaId = locPackage + "." + aInputNames.convertVariableValueBetweenVariableConventions(
                    locIdentifier, aInputNames.evaluateVariableConventionIdInNameComposition(locSourceConvention, "type_name", "identifier"),
                    "lower_kebab_case_1");
        }
        if (locSchemaVersion < 0) {
            String locVersion = AIiNameComponentValue.singleValueOrNull(locParsedNames, "version");
            if (locVersion == null || !locVersion.matches("[1-9][0-9]*"))
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00133__HANDWRITTEN_DATAOBJECT_REQUIRES_A_SCHEMAVERSION_OR_SELECTED_VERSIONED_NAMING, new String[]{String.valueOf(aReadContract)});
            locSchemaVersion = Integer.parseInt(locVersion);
        }
        String locAnnotationLiteral = "@eu.algites.lib.data.dataobject.AIaDataObject("
                + "title = \"" + escape(locSourceAnnotation == null ? "" : locSourceAnnotation.title())
                + "\", description = \"" + escape(locSourceAnnotation == null ? "" : locSourceAnnotation.description())
                + "\", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy."
                + (locSourceAnnotation == null || locSourceAnnotation.setterInheritancePolicy()
                    == AInFieldSetterInheritancePolicy.DEFAULT
                        ? defaultSetterPolicy().name()
                        : locSourceAnnotation.setterInheritancePolicy().name())
                + schemaPathPrefixAnnotation(locSourceAnnotation) + ")\n";
        String locConcreteAnnotationLiteral = locAnnotationLiteral;
        // The source-technology annotation, not AIaDataObject, owns schema identifiers.
        String locFormatAnnotationLiteral = formatTypeAnnotation(locJsonAnnotation, locYamlAnnotation);
        String locXmlAnnotationLiteral = xmlTypeAnnotation(aReadContract);
        String locSmartAnnotationLiteral = smartTypeAnnotation(
                getDeclaredAnnotation(aReadContract, eu.algites.lib.data.smartdataobject.AIaSmartDataObject.class));
        String locMutableQualified = typeName(aReadContract, locMarker, true, aInputNames, aMutableNames, aConcreteNames);
        String locConcreteQualified = typeName(aReadContract, locMarker, false, aInputNames, aMutableNames, aConcreteNames);
        String locMutable = locMutableQualified.substring(locMutableQualified.lastIndexOf('.') + 1);
        String locConcrete = locConcreteQualified.substring(locConcreteQualified.lastIndexOf('.') + 1);
        if (isChoiceRoot(aReadContract)) {
            var locVariants = Arrays.asList(aReadContract.getPermittedSubclasses());
            String locMutablePermits = String.join(", ", locVariants.stream().map(aVariant ->
                    qualifiedName(aVariant, typeName(aVariant, locMarker, true, aInputNames,
                            aMutableNames, aConcreteNames), aMutableSubpackage)).toList());
            String locConcretePermits = String.join(", ", locVariants.stream().map(aVariant ->
                    qualifiedName(aVariant, typeName(aVariant, locMarker, false, aInputNames,
                            aMutableNames, aConcreteNames), aConcreteSubpackage)).toList());
            String locMutableSource = "package " + locMutablePackage + ";\n\n"
                    + "public sealed interface " + locMutable + " permits " + locMutablePermits + " {\n}\n";
            String locConcreteSource = "package " + locConcretePackage + ";\n\n"
                    + "public abstract sealed class " + locConcrete
                    + "<SELF extends " + implementationBaseClass + "<SELF, ROP>, ROP extends "
                    + readOnlyProxyBaseClass + "<SELF>> extends " + implementationBaseClass
                    + "<SELF, ROP> permits " + locConcretePermits + " {\n"
                    + "    protected " + locConcrete + "() { super(); }\n"
                    + "    protected " + locConcrete
                    + "(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }\n}\n";
            return new AIcdSdoGenerationResult(
                    new AIcdGeneratedSdoSource(locMutable, locMutablePackage.replace('.', '/') + "/"
                            + fileName(locMutableQualified.split("\\.")[0], true, aMutableNames, aConcreteNames),
                            locMutableSource, locMutablePackage, locMutablePackage, locMutablePackage + "." + locMutableQualified,
                            "MUTABLE_INTERFACE_TYPE", locSchemaId, locSchemaVersion),
                    new AIcdGeneratedSdoSource(locConcrete, locConcretePackage.replace('.', '/') + "/"
                            + fileName(locConcreteQualified.split("\\.")[0], false, aMutableNames, aConcreteNames),
                            locConcreteSource, locConcretePackage, locConcretePackage, locConcretePackage + "." + locConcreteQualified,
                            "SMART_DATA_OBJECT_TYPE", locSchemaId, locSchemaVersion));
        }
        Class<?> locChoiceRoot = choiceRootOfVariant(aReadContract);
        LinkedHashMap<String, AIcdGetter> locInherited = new LinkedHashMap<>();
        for (Class<?> locAncestor : locParents)
            merge(locInherited, inheritedFields(locAncestor, aInputNames));
        List<AIcdGetter> locAncestorDeclarations = inheritedDeclarations(aReadContract, aInputNames);
        LinkedHashMap<String, String> locTypeVariables = new LinkedHashMap<>();
        LinkedHashMap<String, String> locFieldPolicies = new LinkedHashMap<>();
        for (var locEntry : locAll.entrySet()) {
            String locFieldName = locEntry.getKey();
            AIcdGetter locDefinition = locEntry.getValue();
            AInFieldSetterInheritancePolicy locPolicy = setterPolicy(locDefinition);
            AIcdGetter locInheritedField = locInherited.get(locFieldName);
            if (locInheritedField != null) {
                AInFieldSetterInheritancePolicy locParentPolicy = setterPolicy(locInheritedField);
                if (locParentPolicy == AInFieldSetterInheritancePolicy.INHERIT_AS_FIXED_PARAMETER
                        && !locInheritedField.method().getGenericReturnType().getTypeName().equals(
                                locDefinition.method().getGenericReturnType().getTypeName()))
                    throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00135__CANNOT_NARROW_A_FIXED_INHERITED_SETTER_PARAMETER, new String[]{String.valueOf(locFieldName)});
            }
            locFieldPolicies.put(locFieldName, locPolicy.name());
            if (locPolicy == AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER
                    && supportsGenericSetterValue(locDefinition.method()))
                locTypeVariables.put(locFieldName, genericTypeParameterName(
                        locDefinition.method(), locFieldName, aMutableNames));
        }
        // A list field named X and a scalar field named XItem may otherwise
        // produce the same type variable. Never emit an ambiguous declaration.
        if (new LinkedHashSet<>(locTypeVariables.values()).size() != locTypeVariables.size())
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00067__CONFLICTING_SDO_GENERIC_PARAMETER_NAMES, new String[]{String.valueOf(locTypeVariables)});
        List<String> locTypeBounds = new ArrayList<>();
        for (var locEntry : locTypeVariables.entrySet()) {
            AIcdGetter locDefinition = locAll.get(locEntry.getKey());
            locTypeBounds.add(locEntry.getValue() + " extends " + genericSetterElementBound(
                    locDefinition.method(), locMarker, aInputNames, aMutableNames,
                    aConcreteNames, aMutableSubpackage));
        }
        String locGenericDeclaration = locTypeBounds.isEmpty() ? "" : "<" + String.join(", ", locTypeBounds) + ">";
        List<String> locParentDeclarations = new ArrayList<>();
        for (Class<?> locAncestor : locParents) {
            List<String> locParentArguments = new ArrayList<>();
            for (var locAncestorField : inheritedFields(locAncestor, aInputNames).entrySet()) {
                if (setterPolicy(locAncestorField.getValue()) != AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER
                        || !supportsGenericSetterValue(locAncestorField.getValue().method())) continue;
                String locVariable = locTypeVariables.get(locAncestorField.getKey());
                if (locVariable == null) {
                    AIcdGetter locFixed = locAll.get(locAncestorField.getKey());
                    if (locFixed == null || setterPolicy(locFixed) != AInFieldSetterInheritancePolicy.INHERIT_AS_FIXED_PARAMETER)
                        throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00136__MISSING_INHERITED_SETTER_TYPE_ARGUMENT_FOR_IN, new String[]{String.valueOf(locAncestorField.getKey()), String.valueOf(aReadContract)});
                    locVariable = genericSetterElementBound(locFixed.method(), locMarker,
                            aInputNames, aMutableNames, aConcreteNames, aMutableSubpackage);
                }
                locParentArguments.add(locVariable);
            }
            String locParentType = qualifiedName(locAncestor, typeName(locAncestor, locMarker, true,
                    aInputNames, aMutableNames, aConcreteNames), aMutableSubpackage);
            locParentDeclarations.add(locParentType + (locParentArguments.isEmpty() ? ""
                    : "<" + String.join(", ", locParentArguments) + ">"));
        }
        String locMutableParents = locParentDeclarations.stream()
                .reduce("", (aLeft, aRight) -> aLeft + ", " + aRight);
        String locProxyProfile = sdoNameConventionId;
        if (!sdoNamingCatalog.hasStructuralRole(sdoNameConventionId, "read_only_proxy_class"))
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00137__MISSING_READ_ONLY_PROXY_CLASS_SDO_NAMING_ROLE, new String[]{});
        String locProxyName = sdoNamingCatalog.composeNameFromVariableValues(locProxyProfile, "read_only_proxy_class",
                AIiNameComponentValue.singleValues(Map.of("identifier", locConcrete)), java.util.Collections.singletonMap("identifier", "upper_camel_case_1"));
        if (!javax.lang.model.SourceVersion.isIdentifier(locProxyName)
                || javax.lang.model.SourceVersion.isKeyword(locProxyName))
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00138__INVALID_READ_ONLY_PROXY_IDENTIFIER, new String[]{String.valueOf(locProxyName)});
        String locConcreteParent = locChoiceRoot == null ? implementationBaseClass
                : qualifiedName(locChoiceRoot, typeName(locChoiceRoot, locMarker, false, aInputNames,
                        aMutableNames, aConcreteNames), aConcreteSubpackage);
        String locConcreteArguments = locTypeVariables.isEmpty() ? "" : "<" + String.join(", ",
                locTypeVariables.keySet().stream().map(aName -> {
                    return genericSetterElementBound(locAll.get(aName).method(),
                            locMarker, aInputNames, aMutableNames,
                            aConcreteNames, aMutableSubpackage);
                }).toList()) + ">";
        StringBuilder locInterface = new StringBuilder("package " + locMutablePackage + ";\n\n"
                + "/** Generated mutable contract derived from " + aReadContract.getSimpleName() + ". */\n"
                + locAnnotationLiteral
                + locFormatAnnotationLiteral
                + locXmlAnnotationLiteral
                + locSmartAnnotationLiteral
                + (locChoiceRoot == null ? "public interface " : "public non-sealed interface ") + locMutable + locGenericDeclaration + " extends " + aReadContract.getCanonicalName()
                + locMutableParents
                + ", " + mutableBase(aReadContract) + " {\n");
        StringBuilder locImplementation = new StringBuilder("package " + locConcretePackage + ";\n\n"
                + "/** Generated mutable implementation of " + aReadContract.getSimpleName() + ". */\n"
                + locConcreteAnnotationLiteral
                + locFormatAnnotationLiteral
                + locXmlAnnotationLiteral
                + "@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding("
                + "readContracts = {" + aReadContract.getCanonicalName() + ".class})\n"
                + (locChoiceRoot == null ? "public class " : "public final class ") + locConcrete + " extends " + locConcreteParent
                + "<" + locConcrete + ", " + locConcrete + "." + locProxyName + ">"
                + " implements " + locMutablePackage + "." + locMutableQualified + locConcreteArguments
                + " {\n"
                + "    /** One stable read-only proxy belonging to this mutable SDO. */\n"
                + "    private final " + locProxyName + " readOnlyProxy = new " + locProxyName + "(this);\n"
                + "    /** Return this instance's live read-only projection, preserving identity across cycles.\n"
                + "     * @return the same non-null proxy on every invocation\n"
                + "     */\n"
                + "    @Override public final " + locProxyName + " getReadOnlyProxy() { return readOnlyProxy; }\n"
                + "    /** Create an object whose raw fields are initially absent. */\n"
                + "    public " + locConcrete + "() { super(); }\n"
                + "    /** Reconstruct an identity-preserving typed SmartDataObject graph. */\n"
                + "    public " + locConcrete
                + "(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }\n");
        String locSyntheticKeyName = commonNamingCatalog.hasStructuralRole(commonNameConventionId, "multi_mapped_list_key_synthetic_getter")
                ? commonNamingCatalog.composeNameFromVariableValues(commonNameConventionId, "multi_mapped_list_key_synthetic_getter", Map.of()) : "";
        if (!locSyntheticKeyName.isEmpty() && !locSyntheticKeyName.matches("[A-Za-z_][A-Za-z0-9_]*"))
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00145__INVALID_SYNTHETIC_MAP_KEY_ACCESSOR,
                    new String[]{locSyntheticKeyName});
        Method locSyntheticKeyGetter = syntheticGetter(aReadContract, locSyntheticKeyName);
        String locKeyType = locSyntheticKeyGetter == null ? null : locSyntheticKeyGetter.getGenericReturnType().getTypeName().replace('$', '.');
        if (locSyntheticKeyGetter != null) {
            if (hasXmlSchema(aReadContract))
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00139__VIRTUAL_JSON_YAML_MAP_ENTRY_KEYS_CANNOT_BE_XML, new String[]{String.valueOf(aReadContract.getName())});
            locImplementation.append("    /** Actual parent JSON/YAML object property name; never an embedded field. */\n")
                    .append("    private ").append(locKeyType).append(" parentPropertyKey;\n")
                    .append("    /** Construct an entry with its parent object's property name.\n")
                    .append("     * @param aPropertyKey nonempty name of the parent object property\n")
                    .append("     * @throws IllegalArgumentException if the key is absent\n")
                    .append("     */\n")
                    .append("    public ").append(locConcrete).append("(").append(locKeyType).append(" aPropertyKey) {\n")
                    .append("        super();\n")
                    .append("        this.parentPropertyKey = requireParentPropertyKey(aPropertyKey);\n")
                    .append("    }\n")
                    .append("    /** Construct an entry populated from an identity-preserving field graph.\n")
                    .append("     * @param aMapping typed field graph\n")
                    .append("     * @param aPropertyKey actual parent property key\n")
                    .append("     */\n")
                    .append("    public ").append(locConcrete)
                    .append("(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping, ").append(locKeyType).append(" aPropertyKey) {\n")
                    .append("        super(aMapping);\n")
                    .append("        this.parentPropertyKey = requireParentPropertyKey(aPropertyKey);\n")
                    .append("    }\n")
                    .append("    /** Require a nonempty external parent property name.\n")
                    .append("     * @param aKey candidate property name\n")
                    .append("     * @return the validated key\n")
                    .append("     */\n")
                    .append("    private static ").append(locKeyType).append(" requireParentPropertyKey(").append(locKeyType).append(" aKey) {\n")
                    .append("        if (aKey == null" + (locKeyType.equals("java.lang.String") ? " || aKey.isEmpty()" : "") + ")\n")
                    .append("            throw new IllegalArgumentException(\"Missing JSON/YAML parent property key\");\n")
                    .append("        return aKey;\n")
                    .append("    }\n")
                    .append("    /** Return the actual external key, not a synthesized object field.\n")
                    .append("     * @return the containing property name\n")
                    .append("     * @throws IllegalStateException if the entry has no containing map key\n")
                    .append("     */\n")
                    .append("    @eu.algites.lib.data.smartdataobject.impl.common.AIaSdoSyntheticMapAccessor(eu.algites.lib.data.smartdataobject.impl.common.AIaSdoSyntheticMapAccessor.Role.KEY)\n")
                    .append("    @Override public ").append(locKeyType).append(" ").append(locSyntheticKeyName).append("() {\n")
                    .append("        if (parentPropertyKey == null)\n")
                    .append("            throw new IllegalStateException(\"Map entry has no parent property key\");\n")
                    .append("        return parentPropertyKey;\n")
                    .append("    }\n");
        }
        String locSyntheticValueName = commonNamingCatalog.hasStructuralRole(commonNameConventionId, "multi_mapped_list_value_synthetic_getter")
                ? commonNamingCatalog.composeNameFromVariableValues(commonNameConventionId, "multi_mapped_list_value_synthetic_getter", Map.of()) : "";
        if (!locSyntheticValueName.isEmpty() && !locSyntheticValueName.matches("[A-Za-z_][A-Za-z0-9_]*"))
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00146__INVALID_SYNTHETIC_MAP_VALUE_ACCESSOR,
                    new String[]{locSyntheticValueName});
        Method locSyntheticValueGetter = syntheticValueGetter(aReadContract, locSyntheticValueName);
        if (locSyntheticValueGetter != null) {
            if (locSyntheticKeyGetter == null)
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00140__A_VIRTUAL_MAP_ENTRY_VALUE_GETTER_REQUIRES_A_VIRTUAL, new String[]{String.valueOf(aReadContract.getName())});
            String locValueType = locSyntheticValueGetter.getGenericReturnType().getTypeName();
            locImplementation.append("    /** Virtual map-entry value, never an embedded serialized field. */\n")
                    .append("    private ").append(locValueType).append(" parentPropertyValue;\n")
                    .append("    /** Construct an entry retaining both its external property key and its typed value.\n")
                    .append("     * @param aPropertyKey nonempty property name\n")
                    .append("     * @param aPropertyValue non-null typed property value\n")
                    .append("     * @throws NullPointerException if the value is absent\n")
                    .append("     */\n")
                    .append("    public ").append(locConcrete).append("(").append(locKeyType).append(" aPropertyKey, ")
                    .append(locValueType).append(" aPropertyValue) {\n")
                    .append("        this(aPropertyKey);\n")
                    .append("        this.parentPropertyValue = java.util.Objects.requireNonNull(aPropertyValue, \"property value\");\n")
                    .append("    }\n")
                    .append("    /** Reconstruct a virtual map entry from a typed field graph.\n")
                    .append("     * @param aMapping original field values\n")
                    .append("     * @param aPropertyKey nonempty parent property key\n")
                    .append("     * @param aPropertyValue non-null typed property value\n")
                    .append("     */\n")
                    .append("    public ").append(locConcrete)
                    .append("(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping, ").append(locKeyType).append(" aPropertyKey, ")
                    .append(locValueType).append(" aPropertyValue) {\n")
                    .append("        this(aMapping, aPropertyKey);\n")
                    .append("        this.parentPropertyValue = java.util.Objects.requireNonNull(aPropertyValue, \"property value\");\n")
                    .append("    }\n")
                    .append("    /** Return the synthetic property value without serializing a duplicate field.\n")
                    .append("     * @return the exact typed value associated with the containing key\n")
                    .append("     * @throws IllegalStateException if the value has not been supplied\n")
                    .append("     */\n")
                    .append("    @eu.algites.lib.data.smartdataobject.impl.common.AIaSdoSyntheticMapAccessor(eu.algites.lib.data.smartdataobject.impl.common.AIaSdoSyntheticMapAccessor.Role.VALUE)\n")
                    .append("    @Override public ").append(locValueType).append(" ")
                    .append(locSyntheticValueName).append("() {\n")
                    .append("        if (parentPropertyValue == null)\n")
                    .append("            throw new IllegalStateException(\"Map entry has no virtual property value\");\n")
                    .append("        return parentPropertyValue;\n")
                    .append("    }\n");
        }
        for (var locField : locOwn.values()) {
            Method locGetter = locField.method();
            String locName = semanticFieldId(locField.method(), aInputNames);
            String locType = mutableValueType(locGetter, locMarker, aInputNames, aMutableNames,
                    aConcreteNames, aMutableSubpackage);
            String locVariable = locTypeVariables.get(locName);
            // The concrete class specializes its interface's TItem to an exact
            // element type; its list getter must be just as writable.
            if (locVariable != null && java.util.Collection.class.isAssignableFrom(locGetter.getReturnType()))
                locType = genericMutableValueType(locGetter, genericSetterElementBound(
                        locGetter, locMarker, aInputNames, aMutableNames,
                        aConcreteNames, aMutableSubpackage));
            String locInterfaceType = locVariable == null ? locType
                    : genericMutableValueType(locGetter, locVariable);
            boolean locChoiceProperty = isChoiceRoot(locGetter.getReturnType());
            String locStandardType = locChoiceProperty ? locGetter.getGenericReturnType().getTypeName().replace('$', '.') : locType;
            String locStandardBoxed = boxed(locGetter.getReturnType(), locStandardType);

            String locSuffix = Character.toUpperCase(locName.charAt(0)) + locName.substring(1);
            AIiNameConventionCatalog<?> locAccessorCatalog = Objects.requireNonNull(aMutableNames, "mutable naming profile");
            String locSetterProfile = locMutableConvention;
            String locIdentifierConvention = "upper_camel_case_1";
            String locSetterName = commonNamingCatalog.composeNameFromVariableValues(commonNameConventionId, "standard_setter",
                    AIiNameComponentValue.singleValues(Map.of("identifier", locName)), java.util.Collections.singletonMap("identifier", locIdentifierConvention));
            String locMethodProfile = sdoNameConventionId;
            String locRawGetter = !sdoNamingCatalog.hasStructuralRole(sdoNameConventionId, "raw_getter") ? null
                    : sdoNamingCatalog.composeNameFromVariableValues(locMethodProfile, "raw_getter",
                            AIiNameComponentValue.singleValues(Map.of("identifier", locName)), java.util.Collections.singletonMap("identifier", locIdentifierConvention));
            String locPresenceChecker = !sdoNamingCatalog.hasStructuralRole(sdoNameConventionId, "raw_presence_checker_method") ? null
                    : sdoNamingCatalog.composeNameFromVariableValues(locMethodProfile, "raw_presence_checker_method",
                            AIiNameComponentValue.singleValues(Map.of("identifier", locName)), java.util.Collections.singletonMap("identifier", locIdentifierConvention));
            String locUnsetter = !sdoNamingCatalog.hasStructuralRole(sdoNameConventionId, "raw_unsetter") ? null
                    : sdoNamingCatalog.composeNameFromVariableValues(locMethodProfile, "raw_unsetter",
                            AIiNameComponentValue.singleValues(Map.of("identifier", locName)), java.util.Collections.singletonMap("identifier", locIdentifierConvention));
            boolean locCollection = java.util.Collection.class.isAssignableFrom(locGetter.getReturnType());
            boolean locMapped = isContractAssignable(eu.algites.lib.common.list.AIiMultiMappedList.class, locGetter.getReturnType()) || isContractAssignable(eu.algites.lib.common.set.AIiMultiMappedSet.class, locGetter.getReturnType());
            String locEmptySetter = !locField.field().isEmptyAllowed() ? null
                    : !sdoNamingCatalog.hasStructuralRole(sdoNameConventionId, "raw_empty_setter")
                    ? null : sdoNamingCatalog.composeNameFromVariableValues(locMethodProfile, "raw_empty_setter",
                            AIiNameComponentValue.singleValues(Map.of("identifier", locName)), java.util.Collections.singletonMap("identifier", locIdentifierConvention));
            String locEmptyChecker = !locField.field().isEmptyAllowed() ? null
                    : !sdoNamingCatalog.hasStructuralRole(sdoNameConventionId, "raw_empty_checker_method")
                    ? null : sdoNamingCatalog.composeNameFromVariableValues(locMethodProfile, "raw_empty_checker_method",
                            AIiNameComponentValue.singleValues(Map.of("identifier", locName)), java.util.Collections.singletonMap("identifier", locIdentifierConvention));
            if (locField.field().isEmptyAllowed() && (locEmptySetter == null || locEmptyChecker == null))
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00141__MISSING_EMPTY_STATE_SDO_NAMING_ROLES_FOR, new String[]{String.valueOf(locName)});
            var locGeneratedNames = new java.util.ArrayList<String>();
            if (!locCollection) locGeneratedNames.add(locSetterName);
            for (String locGenerated : new String[] {locRawGetter, locPresenceChecker, locUnsetter,
                    locEmptySetter, locEmptyChecker}) {
                if (locGenerated == null) continue;
                if (!javax.lang.model.SourceVersion.isIdentifier(locGenerated)
                        || javax.lang.model.SourceVersion.isKeyword(locGenerated))
                    throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00142__INVALID_GENERATED_SDO_METHOD_IDENTIFIER, new String[]{String.valueOf(locGenerated)});
                locGeneratedNames.add(locGenerated);
            }
            if (new java.util.HashSet<>(locGeneratedNames).size() != locGeneratedNames.size()
                    || locGeneratedNames.contains(locGetter.getName()))
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00143__CONFLICTING_GENERATED_FIELD_METHODS_FOR, new String[]{String.valueOf(locName)});
            if (!commonNamingCatalog.isNameMatchingConventionForStructuralRole(
                    commonNameConventionId, "standard_setter", locSetterName))
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00082__SDO_SETTER_NAME_DOES_NOT_MATCH_CONCRETE_NAMING_PROFILE, new String[]{String.valueOf(locSetterName)});
            String locParameter = locAccessorCatalog.composeNameFromVariableValues(locSetterProfile, "method_parameter_name",
                    AIiNameComponentValue.singleValues(Map.of("identifier", locName)), java.util.Collections.singletonMap("identifier", locIdentifierConvention));
            if (aConcreteNames != null && !aConcreteNames.isNameMatchingConventionForStructuralRole(
                    locConcreteConvention, "method_parameter_name", locParameter))
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00144__SDO_PARAMETER_NAME_DOES_NOT_MATCH_CONCRETE_NAMING_PROFILE, new String[]{String.valueOf(locParameter)});
            String locLiteral = "\"" + escape(locName) + "\"";
            String locBoxed = boxed(locGetter.getReturnType(), locType);
            if (!locChoiceProperty) {
            locInterface.append("    /** Typed writable access to field ")
                    .append(locName).append(" under the published setter policy. */\n");
            locInterface.append("    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = \"")
                    .append(escape(locEffectiveDataNames.get(locName))).append("\"")
                    .append(", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.")
                    .append(locField.field().presence().name()).append(", allowsNull = ")
                    .append(locField.field().allowsNull())
                    .append(", order = ").append(locField.field().order())
                    .append(", minItemCount = ").append(locField.field().minItemCount())
                    .append(", maxItemCount = ").append(locField.field().maxItemCount())
                    .append(", isEmptyAllowed = ").append(locField.field().isEmptyAllowed())
                    .append(", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.")
                    .append(locFieldPolicies.get(locName));
            if (!locField.field().variantSchemaIdField().isEmpty())
                locInterface.append(", variantSchemaIdField = \"").append(escape(locField.field().variantSchemaIdField()))
                        .append("\", variantSchemaVersionField = \"").append(escape(locField.field().variantSchemaVersionField())).append("\"");
            locInterface.append(")\n");
            locInterface.append("    ").append(fieldConstraintsAnnotations(locField.dataMethod()));
            locInterface.append("    ").append(fieldLabelAnnotation(locField.dataMethod(), locName));
            locInterface.append("    ").append(xmlFieldAnnotation(locGetter));
            var locJson = getDeclaredAnnotation(locField.dataMethod(), eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema.class);
            var locYaml = getDeclaredAnnotation(locField.dataMethod(), eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema.class);
            if (locJson != null) locInterface.append("    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(embedded = ").append(locJson.embedded()).append(")\n");
            if (locYaml != null) locInterface.append("    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(embedded = ").append(locYaml.embedded()).append(")\n");
            for (var locKey : getAnnotationsByType(locField.dataMethod(), eu.algites.lib.data.dataobject.AIaDataObjectListKeyDefinition.class)) {
                String locPaths = java.util.Arrays.stream(locKey.fields())
                        .map(aPath -> "\"" + escape(aPath) + "\"")
                        .collect(java.util.stream.Collectors.joining(", "));
                locInterface.append("    @eu.algites.lib.data.dataobject.AIaDataObjectListKeyDefinition(name = \"")
                        .append(escape(locKey.name())).append("\", selector = \"")
                        .append(escape(locKey.selector())).append("\", fields = {")
                        .append(locPaths).append("}, required = ").append(locKey.required()).append(")\n");
            }
            locInterface.append("    ").append(defaultValueAnnotation(locField.dataMethod()));
            locInterface.append("    ").append(smartFieldAnnotation(locField.dataMethod()));
            locInterface.append("    @Override ").append(locInterfaceType).append(' ')
                    .append(locGetter.getName()).append("();\n");
            }
            if (!locCollection) locInterface.append("    void ").append(locSetterName).append('(')
                    .append(locInterfaceType).append(' ').append(locParameter).append(");\n");
            if (locRawGetter != null)
                locInterface.append("    ").append(locInterfaceType).append(' ').append(locRawGetter).append("();\n");
            if (locPresenceChecker != null)
                locInterface.append("    boolean ").append(locPresenceChecker).append("();\n");
            if (locUnsetter != null)
                locInterface.append("    void ").append(locUnsetter).append("();\n");
            if (locEmptySetter != null)
                locInterface.append("    void ").append(locEmptySetter).append("();\n");
            if (locEmptyChecker != null)
                locInterface.append("    boolean ").append(locEmptyChecker).append("();\n");
            locImplementation.append("    @Override public ").append(locStandardType).append(' ').append(locGetter.getName())
                    .append("() { return (").append(locStandardBoxed).append(") ");
            locImplementation.append(locCollection ? "get_OrCreateCollectionField(" : "get_EffectiveField(")
                    .append(locLiteral).append(locCollection ? ", " + locMapped : "");
            locImplementation.append("); }\n");
            if (!locCollection) locImplementation.append("    @Override public void ")
                    .append(locSetterName).append('(').append(locType).append(' ')
                    .append(locParameter).append(") { set_RawField(").append(locLiteral).append(", ")
                    .append(locParameter).append("); }\n");
            /* A representation-specific getter may narrow a common Object (or
             * another non-generic value) getter. The common mutable interface
             * then has a concrete setter such as setVersionConventions(Object),
             * which overloading with the narrow setter does not implement.
             * Generate the inherited signature explicitly; raw-field validation
             * remains the responsibility of the SmartDataObject runtime.
             * Generic parent setters need no source bridge: javac handles their
             * erased signatures from the specialized type arguments.
             */
            Set<String> locEmittedSignatures = new LinkedHashSet<>();
            locEmittedSignatures.add(locSetterName + "(" + locType + ")");
            for (AIcdGetter locAncestorField : locAncestorDeclarations) {
                if (locCollection) continue;
                Method locAncestorGetter = locAncestorField.method();
                if (!locName.equals(semanticFieldId(locAncestorGetter, aInputNames))) continue;
                if (setterPolicy(locAncestorField) == AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER
                        && supportsGenericSetterValue(locAncestorGetter)) continue;
                String locInheritedType = mutableValueType(locAncestorGetter, locMarker,
                        aInputNames, aMutableNames, aConcreteNames, aMutableSubpackage);
                String locInheritedSetter = commonNamingCatalog.composeNameFromVariableValues(commonNameConventionId,
                        "standard_setter", AIiNameComponentValue.singleValues(Map.of("identifier", locName)), java.util.Collections.singletonMap("identifier", locIdentifierConvention));
                String locSignature = locInheritedSetter + "(" + locInheritedType + ")";
                if (!locEmittedSignatures.add(locSignature)) continue;
                locImplementation.append("    /** Implement the non-generic setter inherited from ")
                        .append(locAncestorGetter.getDeclaringClass().getSimpleName())
                        .append(". */\n")
                        .append("    @Override public void ").append(locInheritedSetter)
                        .append('(').append(locInheritedType).append(' ')
                        .append(locParameter).append(") { set_RawField(")
                        .append(locLiteral).append(", ").append(locParameter)
                        .append("); }\n");
            }
            if (locRawGetter != null)
                locImplementation.append("    @Override public ").append(locType).append(' ').append(locRawGetter)
                        .append("() { return (").append(locBoxed).append(") get_RawField(")
                        .append(locLiteral).append("); }\n");
            if (locPresenceChecker != null)
                locImplementation.append("    @Override public boolean ").append(locPresenceChecker)
                        .append("() { return isPresent_Field(").append(locLiteral).append("); }\n");
            if (locUnsetter != null)
                locImplementation.append("    @Override public void ").append(locUnsetter)
                        .append("() { unset_Field(").append(locLiteral).append("); }\n");
            if (locEmptySetter != null)
                locImplementation.append("    @Override public void ").append(locEmptySetter)
                        .append("() { set_EmptyField(").append(locLiteral).append("); }\n");
            if (locEmptyChecker != null)
                locImplementation.append("    @Override public boolean ").append(locEmptyChecker)
                        .append("() { return isEmpty_Field(").append(locLiteral).append("); }\n");
        }
        locInterface.append("}\n");
        /* The static nested class shares its mutable implementation's source file;
         * unlike a separate generated top-level type it is always addressable as
         * Concrete.ROP (or the name from the selected naming convention).
         * Each getter obtains raw/effective data without exporting a writable
         * reference; container values are projected via SDO read-only wrappers.
         */
        locImplementation.append("    /** Live, non-writable projection of ")
                .append(aReadContract.getSimpleName()).append(". Nested SDO values are returned as their own")
                .append(" stable read-only proxies. */\n")
                .append("    public static final class ").append(locProxyName)
                .append(" extends ").append(readOnlyProxyBaseClass).append("<")
                .append(locConcrete).append("> implements ").append(aReadContract.getCanonicalName())
                .append(" {\n")
                .append("        /** Hold only the owning SDO reference; never inspect incomplete constructor state.\n")
                .append("         * @param aOwner non-null mutable SDO owning this proxy\n")
                .append("         */\n")
                .append("        private ").append(locProxyName).append('(').append(locConcrete)
                .append(" aOwner) { super(aOwner); }\n");
        for (var locReadEntry : locOwn.entrySet()) {
            Method locReadMethod = locReadEntry.getValue().method();
            String locReadName = semanticFieldId(locReadMethod, aInputNames);
            String locReadType = locReadMethod.getGenericReturnType().getTypeName().replace('$', '.');
            boolean locReadList = java.util.Collection.class.isAssignableFrom(locReadMethod.getReturnType());
            boolean locReadMapped = isContractAssignable(eu.algites.lib.common.list.AIiMultiMappedList.class, locReadMethod.getReturnType()) || isContractAssignable(eu.algites.lib.common.set.AIiMultiMappedSet.class, locReadMethod.getReturnType());
            locImplementation.append("        /** Read ").append(locReadName)
                    .append(" without exposing mutable SDOs or materializing unset fields.\n")
                    .append("         * @return read-only view of the schema field\n")
                    .append("         */\n")
                    .append("        @Override @SuppressWarnings(\"unchecked\") public ")
                    .append(locReadType).append(' ').append(locReadMethod.getName())
                    .append("() { return (").append(locReadType).append(") ")
                    .append(locReadList ? "getReadOnlyCollectionField(" : "getReadOnlyEffectiveField(")
                    .append('"').append(escape(locReadName)).append('"');
            if (locReadList) locImplementation.append(", ").append(locReadMapped);
            locImplementation.append("); }\n");
        }
        if (locSyntheticKeyGetter != null) {
            locImplementation.append("        /** Return the non-modifiable synthetic map-entry key.\n")
                    .append("         * @return original property identifier\n")
                    .append("         */\n")
                    .append("        @Override public ")
                    .append(locSyntheticKeyGetter.getGenericReturnType().getTypeName().replace('$', '.'))
                    .append(' ').append(locSyntheticKeyGetter.getName())
                    .append("() { return getProxiedObject().")
                    .append(locSyntheticKeyGetter.getName()).append("(); }\n");
        }
        if (locSyntheticValueGetter != null) {
            String locReadType = locSyntheticValueGetter.getGenericReturnType().getTypeName().replace('$', '.');
            locImplementation.append("        /** Return the read-only synthetic map-entry value.\n")
                    .append("         * @return value projected to a read-only SDO if applicable\n")
                    .append("         */\n")
                    .append("        @Override @SuppressWarnings(\"unchecked\") public ")
                    .append(locReadType).append(' ').append(locSyntheticValueGetter.getName())
                    .append("() { return (").append(locReadType)
                    .append(") eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObject.readOnlyValue(")
                    .append("getProxiedObject().").append(locSyntheticValueGetter.getName()).append("()); }\n");
        }
        locImplementation.append("    }\n");
        if (locSyntheticKeyGetter != null || locSyntheticValueGetter != null) {
            locImplementation.append("    /** Preserve generated synthetic map-entry state in clones.\n")
                    .append("     * @param aClone target of identical concrete runtime class\n")
                    .append("     * @param aContext shared deep-clone context or null for shallow\n")
                    .append("     */\n")
                    .append("    @Override @SuppressWarnings(\"unchecked\") protected void copyAdditionalCloneStateTo(\n")
                    .append("            eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObject aClone,\n")
                    .append("            eu.algites.lib.common.object.cloning.AIiDeepCloneContext aContext) {\n")
                    .append("        super.copyAdditionalCloneStateTo(aClone, aContext);\n")
                    .append("        ").append(locConcrete).append(" target = (").append(locConcrete)
                    .append(") aClone;\n");
            if (locSyntheticKeyGetter != null)
                locImplementation.append("        target.parentPropertyKey = this.parentPropertyKey;\n");
            if (locSyntheticValueGetter != null)
                locImplementation.append("        target.parentPropertyValue = (")
                        .append(locSyntheticValueGetter.getGenericReturnType().getTypeName().replace('$', '.'))
                        .append(") (aContext == null ? this.parentPropertyValue : ")
                        .append("deepCloneValue(this.parentPropertyValue, aContext));\n");
            locImplementation.append("    }\n");
        }
        locImplementation.append("}\n");
        String locMutablePath = locMutablePackage.replace('.', '/') + "/";
        String locConcretePath = locConcretePackage.replace('.', '/') + "/";
        String locSourceId = locSchemaId;
        Integer locSourceVersion = locSchemaVersion;
        return new AIcdSdoGenerationResult(
                new AIcdGeneratedSdoSource(locMutable, locMutablePath
                        + fileName(locMutableQualified.split("\\.")[0], true, aMutableNames, aConcreteNames), locInterface.toString(),
                        locMutablePackage, locMutablePackage, locMutablePackage + "." + locMutableQualified,
                        "MUTABLE_INTERFACE_TYPE", locSourceId, locSourceVersion),
                new AIcdGeneratedSdoSource(locConcrete, locConcretePath
                        + fileName(locConcreteQualified.split("\\.")[0], false, aMutableNames, aConcreteNames), locImplementation.toString(),
                        locConcretePackage, locConcretePackage, locConcretePackage + "." + locConcreteQualified,
                        "SMART_DATA_OBJECT_TYPE", locSourceId, locSourceVersion));
    }

    /** Preserve explicit read-contract field labels, including custom resolvers and rendering axes. */
    private static String fieldLabelAnnotation(Method aGetter, String aName) {
        AIaFieldLabel locLabel = getAnnotation(aGetter, AIaFieldLabel.class);
        if (locLabel == null) {
            String locTitle = defaultFieldTitle(aName);
            return "@eu.algites.lib.common.object.props.labels.AIaFieldLabel(label = \""
                    + escape(locTitle) + "\")\n";
        }
        StringBuilder locResult = new StringBuilder("@eu.algites.lib.common.object.props.labels.AIaFieldLabel(");
        locResult.append("label = \"").append(escape(locLabel.label())).append("\"");
        locResult.append(", roleCode = \"").append(escape(locLabel.roleCode())).append("\"");
        locResult.append(", purpose = ").append(locLabel.purpose().getClass().getCanonicalName())
                .append('.').append(locLabel.purpose().name());
        locResult.append(", purposeCode = \"").append(escape(locLabel.purposeCode())).append("\"");
        locResult.append(", format = ").append(locLabel.format().getClass().getCanonicalName())
                .append('.').append(locLabel.format().name());
        locResult.append(", formatCode = \"").append(escape(locLabel.formatCode())).append("\"");
        locResult.append(", localeCode = \"").append(escape(locLabel.localeCode())).append("\"");
        appendResolver(locResult, "labelResolver", locLabel.labelResolver());
        appendResolver(locResult, "purposeResolver", locLabel.purposeResolver());
        appendResolver(locResult, "formatResolver", locLabel.formatResolver());
        appendResolver(locResult, "localeResolver", locLabel.localeResolver());
        if (locLabel.labels().length > 0) {
            locResult.append(", labels = {");
            for (int locIndex = 0; locIndex < locLabel.labels().length; locIndex++) {
                if (locIndex > 0) locResult.append(", ");
                AIaFieldLabel.Entry locEntry = locLabel.labels()[locIndex];
                locResult.append("@eu.algites.lib.common.object.props.labels.AIaFieldLabel.Entry(")
                        .append("label = \"").append(escape(locEntry.label())).append("\"")
                        .append(", roleCode = \"").append(escape(locEntry.roleCode())).append("\"")
                        .append(", purpose = ").append(locEntry.purpose().getClass().getCanonicalName())
                        .append('.').append(locEntry.purpose().name())
                        .append(", purposeCode = \"").append(escape(locEntry.purposeCode())).append("\"")
                        .append(", format = ").append(locEntry.format().getClass().getCanonicalName())
                        .append('.').append(locEntry.format().name())
                        .append(", formatCode = \"").append(escape(locEntry.formatCode())).append("\"")
                        .append(", localeCode = \"").append(escape(locEntry.localeCode())).append("\")");
            }
            locResult.append('}');
        }
        return locResult.append(")\n").toString();
    }

    /** Derive a sentence-case default label while preserving uppercase abbreviations. */
    private static String defaultFieldTitle(String aName) {
        String locSplit = aName.replaceAll("([A-Z]+)([A-Z][a-z])", "$1 $2")
                .replaceAll("([a-z0-9])([A-Z])", "$1 $2")
                .replace('_', ' ').replace('-', ' ').trim();
        StringBuilder locResult = new StringBuilder();
        for (String locWord : locSplit.split("\\s+")) {
            if (locWord.isBlank()) continue;
            if (!locResult.isEmpty()) locResult.append(' ');
            if (locWord.length() > 1 && locWord.equals(locWord.toUpperCase(java.util.Locale.ROOT))) {
                locResult.append(locWord);
            } else {
                String locLower = locWord.toLowerCase(java.util.Locale.ROOT);
                locResult.append(locResult.isEmpty()
                        ? Character.toUpperCase(locLower.charAt(0)) + locLower.substring(1) : locLower);
            }
        }
        return locResult.isEmpty() ? aName : locResult.toString();
    }

    /**
     * Preserve explicit discovery selections without instantiating providers by reflection.
     * The factoryInterface names the specialized factory SPI, not a concrete resolver.
     */
    private static void appendResolver(StringBuilder aTarget, String aName,
            AIaCategoryProviderFactoryDefinition aResolver) {
        aTarget.append(", ").append(aName)
                .append(" = @eu.algites.lib.factory.cpdiscovery.AIaCategoryProviderFactoryDefinition(factoryInterface = ")
                .append(aResolver.factoryInterface().getCanonicalName()).append(".class")
                .append(", factoryCategory = \"").append(escape(aResolver.factoryCategory())).append("\"")
                .append(", factoryProviderId = \"").append(escape(aResolver.factoryProviderId())).append("\")");
    }

    /**
     * Find the virtual parent-map key accessor, which is not a schema field.
     *
     * @param aReadContract source type defining (or inheriting) the accessor
     * @param aMethodName configured accessor name from the method naming catalog
     * @return accessor or null when this is not a keyed map entry
     * @throws IllegalArgumentException if the accessor has an invalid declaration
     */
    private static Method syntheticGetter(Class<?> aReadContract, String aMethodName) {
        if (aMethodName == null || aMethodName.isBlank()) return null;
        Method locMethod;
        try {
            locMethod = aReadContract.getMethod(aMethodName);
        } catch (NoSuchMethodException locMissing) {
            return null;
        }
        if (locMethod.getParameterCount() != 0 || (locMethod.getReturnType() != String.class && !locMethod.getReturnType().isEnum())
                || getAnnotation(locMethod, AIaDataObjectField.class) != null)
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00145__INVALID_SYNTHETIC_MAP_KEY_ACCESSOR, new String[]{String.valueOf(locMethod)});
        return locMethod;
    }

    /**
     * Locate the typed synthetic getter of a JSON/YAML additional-property entry.
     * This getter has no data-field annotation, because it represents the value
     * associated with a parent map key rather than a nested serialized field.
     *
     * @param aReadContract declared read-only contract
     * @param aMethodName resolved Common naming convention for the value getter
     * @return reflected method or null if the contract does not contain one
     * @throws AIxCodegenValidationException for malformed virtual getters
     */
    private static Method syntheticValueGetter(Class<?> aReadContract, String aMethodName) {
        if (aMethodName == null || aMethodName.isBlank()) return null;
        Method locMethod;
        try {
            locMethod = aReadContract.getMethod(aMethodName);
        } catch (NoSuchMethodException locMissing) {
            return null;
        }
        if (locMethod.getParameterCount() != 0 || locMethod.getReturnType() == void.class
                || locMethod.getReturnType().isPrimitive()
                || getAnnotation(locMethod, AIaDataObjectField.class) != null)
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00146__INVALID_SYNTHETIC_MAP_VALUE_ACCESSOR, new String[]{String.valueOf(locMethod)});
        if (hasXmlSchema(aReadContract))
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00147__VIRTUAL_MAP_VALUE_GETTERS_CANNOT_BE_XML_DATAOBJECT_FIELDS, new String[]{String.valueOf(aReadContract.getName())});
        return locMethod;
    }

    /** Return the single format-neutral marker for every mutable SDO contract. */
    private static String mutableBase(Class<?> aRead) {
        return "eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject";
    }

    /**
     * Preserve the source read contract's optional effective-read behavior on its
     * generated writable interface. Runtime metadata resolves the most-derived
     * annotated getter, so the policy must accompany the generated declaration.
     *
     * @param aMetadata explicit source-level SmartDataObject policy or {@code null}
     * @return the annotation source, or an empty string when there is no override
     */
    private static String smartTypeAnnotation(
            eu.algites.lib.data.smartdataobject.AIaSmartDataObject aMetadata) {
        if (aMetadata == null) return "";
        return "@eu.algites.lib.data.smartdataobject.AIaSmartDataObject(allowNonPresentRead = "
                + aMetadata.allowNonPresentRead() + ")\n";
    }

    /**
     * Preserve an explicit getter-level override, including {@code false}, so
     * the generated mutable getter does not inherit a more permissive type default.
     *
     * @param aGetter original annotated read-only getter
     * @return the Java annotation source, or an empty string when unspecified
     */
    private static String smartFieldAnnotation(Method aGetter) {
        var locMetadata = getDeclaredAnnotation(aGetter, eu.algites.lib.data.smartdataobject.AIaSmartDataObjectField.class);
        if (locMetadata == null) return "";
        return "@eu.algites.lib.data.smartdataobject.AIaSmartDataObjectField(allowNonPresentRead = "
                + locMetadata.allowNonPresentRead() + ")\n";
    }

    /** Carry the XML QName and type/element distinction onto the mutable contract. */
    /**
     * Copy the exact format-local identity and enabled wire metadata of a read contract.
     *
     * @param json optional JSON Schema annotation
     * @param yaml optional YAML Schema annotation
     * @return complete annotation source or empty string when neither is declared
     */
    private static String formatTypeAnnotation(
            eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema json,
            eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema yaml) {
        var result = new StringBuilder();
        if (json != null) result.append(schemaAnnotation("binding.json.AIaDataObjectJsonSchema",
                json.schemaId(), json.schemaVersion(), json.schemaUrl(),
                json.dataSourceSchemaUrlField(), json.dataSourceSchemaIdentifierField(),
                json.dataSourceSchemaVersionField()));
        if (yaml != null) result.append(schemaAnnotation("binding.yaml.AIaDataObjectYamlSchema",
                yaml.schemaId(), yaml.schemaVersion(), yaml.schemaUrl(),
                yaml.dataSourceSchemaUrlField(), yaml.dataSourceSchemaIdentifierField(),
                yaml.dataSourceSchemaVersionField()));
        return result.toString();
    }

    /** Serialize one format-local schema descriptor without merging JSON and YAML. */
    private static String schemaAnnotation(String qualified, String id, int version, String url,
            String urlField, String idField, String versionField) {
        return "@eu.algites.lib.data.dataobject." + qualified
                + "(schemaId = \"" + escape(id) + "\", schemaVersion = " + version
                + ", schemaUrl = \"" + escape(url)
                + "\", dataSourceSchemaUrlField = \"" + escape(urlField)
                + "\", dataSourceSchemaIdentifierField = \"" + escape(idField)
                + "\", dataSourceSchemaVersionField = \"" + escape(versionField) + "\")\n";
    }

    /** Preserve the schema path prefix without copying DefsCodegen type identity metadata. */
    private static String schemaPathPrefixAnnotation(AIaDataObject aMetadata) {
        if (aMetadata == null || aMetadata.schemaPathPrefix().isEmpty()) return "";
        return ", schemaPathPrefix = \"" + escape(aMetadata.schemaPathPrefix()) + "\"";
    }

    /** Preserve one XML schema annotation without legacy duplicates. */
    private static String xmlTypeAnnotation(Class<?> readContract) {
        var schema = getDeclaredAnnotation(readContract, eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema.class);
        if (schema == null) return "";
        return "@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema("
                + "definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind."
                + schema.definitionKind().name() + ", namespace = \"" + escape(schema.namespace())
                + "\", namespaceLocalName = \"" + escape(schema.namespaceLocalName())
                + "\", schemaLocation = \"" + escape(schema.schemaLocation()) + "\")\n";
    }

    /** Does the contract declare XML Schema metadata? This is not DataObject inheritance. */
    private static boolean hasXmlSchema(Class<?> type) {
        return getDeclaredAnnotation(type, eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema.class) != null;
    }

    /** True only when a getter explicitly declares an XML Schema field projection. */
    private static boolean isXmlWireField(Method getter) {
        return isAnnotationPresent(getter, eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema.class);
    }

    /** Copy XML wire metadata without a duplicate legacy annotation. */
    private static String xmlFieldAnnotation(Method getter) {
        var field = getDeclaredAnnotation(getter, eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema.class);
        if (field == null) return "";
        return "@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema("
                + "namespace = \"" + escape(field.namespace())
                + "\", namespaceLocalName = \"" + escape(field.namespaceLocalName())
                + "\", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind."
                + field.valueKind().name() + ", embedded = " + field.embedded()
                + ", collectionItemElementName = \"" + escape(field.collectionItemElementName())
                + "\", collectionItemElementNamespace = \"" + escape(field.collectionItemElementNamespace()) + "\")\n";
    }

    /**
     * Carry every supported schema-independent typed restriction onto the mutable getter.
     * @param getter original read-only annotated getter
     * @return complete Java annotation source, possibly empty
     */
    private static String fieldConstraintsAnnotations(Method getter) {
        var text = new StringBuilder();
        var str = getDeclaredAnnotation(getter, eu.algites.lib.data.dataobject.AIaDataObjectFieldStringConstraints.class);
        if (str != null) text.append("@eu.algites.lib.data.dataobject.AIaDataObjectFieldStringConstraints(minLength = ")
                .append(str.minLength()).append(", maxLength = ").append(str.maxLength())
                .append(", pattern = \"").append(escape(str.pattern())).append("\")\n    ");
        var num = getDeclaredAnnotation(getter, eu.algites.lib.data.dataobject.AIaDataObjectFieldNumericConstraints.class);
        if (num != null) text.append("@eu.algites.lib.data.dataobject.AIaDataObjectFieldNumericConstraints(minimum = \"")
                .append(escape(num.minimum())).append("\", maximum = \"").append(escape(num.maximum()))
                .append("\", exclusiveMinimum = ").append(num.exclusiveMinimum())
                .append(", exclusiveMaximum = ").append(num.exclusiveMaximum())
                .append(", multipleOf = \"").append(escape(num.multipleOf())).append("\")\n    ");
        var list = getDeclaredAnnotation(getter, eu.algites.lib.data.dataobject.AIaDataObjectFieldListConstraints.class);
        if (list != null) text.append("@eu.algites.lib.data.dataobject.AIaDataObjectFieldListConstraints(minItems = ")
                .append(list.minItems()).append(", maxItems = ").append(list.maxItems())
                .append(", uniqueItems = ").append(list.uniqueItems()).append(")\n    ");
        var obj = getDeclaredAnnotation(getter, eu.algites.lib.data.dataobject.AIaDataObjectFieldObjectConstraints.class);
        if (obj != null) text.append("@eu.algites.lib.data.dataobject.AIaDataObjectFieldObjectConstraints(minProperties = ")
                .append(obj.minProperties()).append(", maxProperties = ").append(obj.maxProperties())
                .append(")\n    ");
        return text.toString();
    }

    /** Retain a field default factory selection on the mutable getter. */
    private static String defaultValueAnnotation(Method aGetter) {
        AIaDataObjectFieldDefault declared = getDeclaredAnnotation(aGetter, AIaDataObjectFieldDefault.class);
        if (declared == null) return "";
        AIaCategoryProviderFactoryDefinition selection = declared.defaultValueFactory();
        String arguments = java.util.Arrays.stream(declared.defaultArguments())
                .map(value -> "\"" + escape(value) + "\"")
                .collect(java.util.stream.Collectors.joining(", "));
        return "@eu.algites.lib.data.dataobject.AIaDataObjectFieldDefault(" 
                + "kind = eu.algites.lib.data.dataobject.AInDataObjectFieldDefaultKind." + declared.kind().name()
                + ", defaultValueFactory = @eu.algites.lib.factory.cpdiscovery.AIaCategoryProviderFactoryDefinition("
                + "factoryInterface = " + selection.factoryInterface().getCanonicalName() + ".class"
                + ", factoryCategory = \"" + escape(selection.factoryCategory()) + "\""
                + ", factoryProviderId = \"" + escape(selection.factoryProviderId()) + "\")"
                + ", defaultArguments = {" + arguments + "})\n";
    }


    /**
     * Merge explicit XML wire projections into inherited semantic field metadata.
     *
     * <p>A generated XML contract overrides a getter from its common ancestor
     * with an XML-mapped, covariant getter but deliberately does not repeat
     * {@link AIaDataObjectField}. Looking only at annotated common getters
     * loses both the QName and the specialized XML DataObject return type.
     * The most-specific declared XML getter is therefore selected by semantic
     * identity, while neutral field restrictions remain on the parent method.
     * An unannotated inherited getter is never turned into an XML element by
     * guessing its name or return type.
     *
     * @param contract XML read-only DataObject contract to generate
     * @param fields effective inherited semantic fields, updated in place
     * @param names the configured input naming catalog
     */
    private void applyXmlFieldProjections(Class<?> contract,
            LinkedHashMap<String, AIcdGetter> fields, AIiNameConventionCatalog<?> names) {
        for (Class<?> parent : contract.getInterfaces()) {
            if (isContractAssignable(AIiDataObject.class, parent))
                applyXmlFieldProjections(parent, fields, names);
        }
        for (Method xmlGetter : Arrays.stream(contract.getDeclaredMethods())
                .filter(getter -> !getter.isBridge() && !getter.isSynthetic())
                .sorted(Comparator.comparing(Method::getName)).toList()) {
            if (!isXmlWireField(xmlGetter)) continue;
            String fieldName = semanticFieldId(xmlGetter, names);
            AIcdGetter inherited = fields.get(fieldName);
            if (inherited == null)
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00176__XML_WIRE_GETTER_HAS_NO_SEMANTIC_DATAOBJECT_FIELD, new String[]{String.valueOf(xmlGetter), String.valueOf(contract.getName())});
            Method original = inherited.dataMethod();
            if (!original.getName().equals(xmlGetter.getName())
                    || xmlGetter.getParameterCount() != 0
                    || !original.getReturnType().isAssignableFrom(xmlGetter.getReturnType()))
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00177__INCOMPATIBLE_XML_FIELD_PROJECTION_FOR, new String[]{String.valueOf(xmlGetter), String.valueOf(original)});
            // Reject contradictory modern and legacy XML annotations even if
            // this field does not refer to a nested DataObject.
            xmlFieldAnnotation(xmlGetter);
            fields.put(fieldName, new AIcdGetter(xmlGetter, inherited.field(), original, setterPolicy(inherited)));
        }
    }

    /**
     * Determines whether an interface is a usable read-only DataObject contract.
     *
     * <p>The predicate is shared with binary-artifact discovery in the SDO CLI.
     * Mutable SmartDataObject interfaces are not read-only generation inputs,
     * even when they also extend {@link AIiDataObject}. This includes both
     * the framework markers and user-defined mutable descendants.
     * A marker such as a generated XML namespace interface may indirectly extend
     * {@link AIiDataObject}, but does not describe a DataObject to instantiate.
     * In particular, an unannotated {@link AIiXmlDataObjectNamespace} descendant
     * is excluded, while an annotated XML definition implementing the same
     * namespace marker remains eligible. Handwritten DataObject interfaces are
     * not required to carry an {@link AIaDataObject} annotation.
     *
     * @param aClass candidate type obtained from compiled artifacts or source loading;
     *               must not be {@code null}
     * @return {@code true} only for an eligible non-framework read-only contract
     */
    public static boolean isReadContract(Class<?> aClass) {
        return aClass.isInterface() && !isContractAssignable(eu.algites.lib.common.list.AIiBoundedList.class, aClass) && !isContractAssignable(eu.algites.lib.common.set.AIiBoundedSet.class, aClass)
                && !aClass.getPackageName().startsWith("eu.algites.lib.data.dataobject")
                && isContractAssignable(AIiDataObject.class, aClass)
                && !isContractAssignable(AIiSmartDataObject.class, aClass)
                && !(isContractAssignable(AIiXmlDataObjectNamespace.class, aClass)
                    && getDeclaredAnnotation(aClass, AIaDataObject.class) == null);
    }

    /**
     * Determine whether a source type is a schema-neutral SDO generation input.
     *
     * <p>Eligibility requires a directly declared schema-neutral annotation.
     * An inherited annotation alone does not select a descendant for generation.
     * Names and naming profiles never establish eligibility.
     *
     * @param aClass candidate class to inspect
     * @return whether this class can be generated as an independent SDO
     */
    public static boolean isSdoInput(Class<?> aClass) {
        return isReadContract(aClass)
                && (getDeclaredAnnotation(aClass, AIaDataObject.class) != null || isChoiceRoot(aClass));
    }

    /** A closed schema choice has explicitly permitted read-only variant interfaces. */
    private static boolean isChoiceRoot(Class<?> aType) {
        return aType.isInterface() && aType.isSealed()
                && isContractAssignable(AIiDataObject.class, aType)
                && aType.getPermittedSubclasses().length > 0
                && Arrays.stream(aType.getPermittedSubclasses()).allMatch(Class::isInterface);
    }

    private static Class<?> choiceRootOfVariant(Class<?> aType) {
        return Arrays.stream(aType.getInterfaces()).filter(AIcSdoCodegenService::isChoiceRoot)
                .filter(aRoot -> Arrays.asList(aRoot.getPermittedSubclasses()).contains(aType))
                .findFirst().orElse(null);
    }

    /** Read the schema-neutral annotation from the common read-only ancestor. */
    private static AIaDataObject commonDataObjectMetadata(Class<?> aType) {
        AIaDataObject direct = getDeclaredAnnotation(aType, AIaDataObject.class);
        if (direct != null) return direct;
        for (Class<?> parent : aType.getInterfaces()) {
            if (!isContractAssignable(AIiDataObject.class, parent)) continue;
            AIaDataObject inherited = commonDataObjectMetadata(parent);
            if (inherited != null) return inherited;
        }
        return null;
    }


    /** Appends only valid explicit package suffixes to the original contract package. */
    private static String appendedPackage(String aPackage, String aSubpackage) {
        if (aSubpackage == null || aSubpackage.isBlank()) return aPackage;
        if (!aSubpackage.matches("[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)*"))
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00148__INVALID_OUTPUT_SUBPACKAGE, new String[]{String.valueOf(aSubpackage)});
        return aPackage + "." + aSubpackage;
    }

    /**
     * Preserve technology-specific covariant getters with neutral field metadata.
     *
     * <p>JSON/YAML read-only projections intentionally inherit their schema-neutral
     * {@link AIaDataObjectField} annotations rather than copying them onto every
     * specialization. In particular, a getter returning {@code List<? extends
     * FormatItem>} has the same erased return type as its neutral ancestor but
     * must retain the narrower element type when producing a writable SDO.
     * Selecting only annotated methods silently widens generated setters and
     * causes unrelated inherited getters in the common and specialized APIs.
     *
     * @param aType read-only contract declaring specialized methods
     * @param aFields effective inherited semantic fields to update in place
     * @throws AIxCodegenValidationException for an incompatible override
     */
    private static void applyNonXmlCovariantGetters(Class<?> aType,
            LinkedHashMap<String, AIcdGetter> aFields) {
        for (Method locMethod : Arrays.stream(aType.getDeclaredMethods())
                .filter(aMethod -> !aMethod.isBridge() && !aMethod.isSynthetic()
                        && aMethod.getParameterCount() == 0
                        && getDeclaredAnnotation(aMethod, AIaDataObjectField.class) == null)
                .sorted(Comparator.comparing(Method::getName)).toList()) {
            for (var locEntry : aFields.entrySet()) {
                AIcdGetter locInherited = locEntry.getValue();
                if (!locMethod.getName().equals(locInherited.method().getName())) continue;
                if (!locInherited.method().getReturnType().isAssignableFrom(locMethod.getReturnType()))
                    throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00149__INCOMPATIBLE_FORMAT_SPECIFIC_DATAOBJECT_GETTER, new String[]{String.valueOf(locMethod)});
                // The format field is a refinement of the neutral source field;
                // its original annotation continues to govern cardinality etc.
                locEntry.setValue(new AIcdGetter(
                        locMethod, locInherited.field(), locInherited.dataMethod(), setterPolicy(locInherited)));
                break;
            }
        }
    }

    /** Collect the complete inherited contract tree, detecting incompatible redeclarations. */
    private LinkedHashMap<String, AIcdGetter> inheritedFields(Class<?> aType,
            AIiNameConventionCatalog<?> aInputNames) {
        var locResult = new LinkedHashMap<String, AIcdGetter>();
        for (Class<?> locParent : aType.getInterfaces()) {
            if (!isContractAssignable(AIiDataObject.class, locParent)) continue;
            merge(locResult, inheritedFields(locParent, aInputNames));
        }
        mergeOverrides(locResult, fields(aType.getDeclaredMethods(), aInputNames));
        applyNonXmlCovariantGetters(aType, locResult);
        locResult.entrySet().removeIf(e -> reservedSchemaField(aType, e.getValue().field().dataFieldName()));
        return locResult;
    }

    /** Check only explicitly selected instance-schema metadata names on this format. */
    private static boolean reservedSchemaField(Class<?> aContract, String aFieldName) {
        if (aFieldName == null || aFieldName.isBlank()) return false;
        var json = getDeclaredAnnotation(aContract, eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema.class);
        var yaml = getDeclaredAnnotation(aContract, eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema.class);
        return isReservedSchemaMetadata(json == null ? "" : json.dataSourceSchemaUrlField(),
                json == null ? "" : json.dataSourceSchemaIdentifierField(),
                json == null ? "" : json.dataSourceSchemaVersionField(), aFieldName)
                || isReservedSchemaMetadata(yaml == null ? "" : yaml.dataSourceSchemaUrlField(),
                yaml == null ? "" : yaml.dataSourceSchemaIdentifierField(),
                yaml == null ? "" : yaml.dataSourceSchemaVersionField(), aFieldName);
    }

    /** Identify enabled metadata fields for one independent source schema. */
    private static boolean isReservedSchemaMetadata(String url, String id, String version, String name) {
        return !url.isBlank() && name.equals(url) || !id.isBlank() && name.equals(id)
                || !version.isBlank() && name.equals(version);
    }

    /**
     * Enumerate every original ancestor field declaration, including declarations
     * hidden by covariant getters in intermediate interfaces. The resulting list
     * is used only to preserve non-generic inherited setter signatures.
     *
     * @param aType the most-derived read-only DataObject contract
     * @param aInputNames the naming catalog used to identify declared fields
     * @return ancestor fields in deterministic depth-first declaration order
     */
    private List<AIcdGetter> inheritedDeclarations(Class<?> aType,
            AIiNameConventionCatalog<?> aInputNames) {
        List<AIcdGetter> locFields = new ArrayList<>();
        for (Class<?> locParent : aType.getInterfaces()) {
            if (!isReadContract(locParent)) continue;
            var locEffective = inheritedFields(locParent, aInputNames);
            for (var locDeclared : fields(locParent.getDeclaredMethods(), aInputNames).entrySet()) {
                AIcdGetter locField = locDeclared.getValue();
                AIcdGetter locResolved = locEffective.get(locDeclared.getKey());
                locFields.add(locResolved == null ? locField : locField.withPolicy(setterPolicy(locResolved)));
            }
            locFields.addAll(inheritedDeclarations(locParent, aInputNames));
        }
        return locFields;
    }

    private static void merge(LinkedHashMap<String, AIcdGetter> aResult,
                              LinkedHashMap<String, AIcdGetter> aIncoming) {
        aIncoming.forEach((aName, aField) -> {
            AIcdGetter locPrevious = aResult.putIfAbsent(aName, aField);
            if (locPrevious != null &&
                    (!locPrevious.method().getGenericReturnType().equals(aField.method().getGenericReturnType())
                    || !sameFieldExceptSetterPolicy(locPrevious.field(), aField.field()))) {
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00150__CONFLICTING_INHERITED_FIELD, new String[]{String.valueOf(aName)});
            }
            if (locPrevious != null && setterPolicy(aField) == AInFieldSetterInheritancePolicy.INHERIT_AS_FIXED_PARAMETER)
                aResult.put(aName, locPrevious.withPolicy(AInFieldSetterInheritancePolicy.INHERIT_AS_FIXED_PARAMETER));
        });
    }

    /** Keep every field-annotation compatibility check except the separately merged policy. */
    private static boolean sameFieldExceptSetterPolicy(AIaDataObjectField aLeft, AIaDataObjectField aRight) {
        if (aLeft.equals(aRight)) return true;
        for (Method member : AIaDataObjectField.class.getDeclaredMethods()) {
            if (member.getName().equals("setterInheritancePolicy")) continue;
            try {
                if (!java.util.Objects.deepEquals(member.invoke(aLeft), member.invoke(aRight))) return false;
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot compare DataObject field annotations", e);
            }
        }
        return true;
    }

    /** Child declarations may narrow presence/nullability without erasing parent conflicts. */
    private static void mergeOverrides(LinkedHashMap<String, AIcdGetter> aResult,
                                        LinkedHashMap<String, AIcdGetter> aOverrides) {
        aOverrides.forEach((aName, aField) -> {
            AIcdGetter locParent = aResult.get(aName);
            if (locParent != null) {
                if (!locParent.method().getReturnType().isAssignableFrom(aField.method().getReturnType()))
                    throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00151__INCOMPATIBLE_RESTRICTED_FIELD_TYPE, new String[]{String.valueOf(aName)});
                var locBefore = locParent.field();
                var locAfter = aField.field();
                if (locBefore.presence() == eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED
                        && locAfter.presence() != eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED
                        || locBefore.presence() == eu.algites.lib.data.dataobject.AInFieldPresenceKind.FORBIDDEN
                        && locAfter.presence() != eu.algites.lib.data.dataobject.AInFieldPresenceKind.FORBIDDEN
                        || !locBefore.allowsNull() && locAfter.allowsNull())
                    throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00152__INVALID_RELAXATION_OF_FIELD_RESTRICTION, new String[]{String.valueOf(aName)});
            }
            AInFieldSetterInheritancePolicy locPolicy = setterPolicy(aField);
            if (locParent != null) {
                locPolicy = setterPolicy(locParent);
                AInFieldSetterInheritancePolicy locExplicit = aField.field().setterInheritancePolicy();
                if (locExplicit != AInFieldSetterInheritancePolicy.DEFAULT && locExplicit != locPolicy)
                    throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00134__SETTER_INHERITANCE_POLICY_OF_CONFLICTS_WITH_PUBLISHED_PARENT_CONTRACT, new String[]{String.valueOf(aName), String.valueOf(locParent.method().getDeclaringClass())});
                if (locPolicy == AInFieldSetterInheritancePolicy.INHERIT_AS_FIXED_PARAMETER
                        && !locParent.method().getGenericReturnType().equals(aField.method().getGenericReturnType()))
                    throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00135__CANNOT_NARROW_A_FIXED_INHERITED_SETTER_PARAMETER, new String[]{String.valueOf(aName)});
            }
            aResult.put(aName, aField.withPolicy(locPolicy));
        });
    }

    private LinkedHashMap<String, AIcdGetter> fields(Method[] aMethods,
            AIiNameConventionCatalog<?> aInputNames) {
        var locResult = new LinkedHashMap<String, AIcdGetter>();
        Arrays.stream(aMethods).sorted(Comparator.comparing(Method::getName)).forEach(aMethod -> {
            if (aMethod.isBridge() || aMethod.isSynthetic()) return;
            AIaDataObjectField locAnnotation = getDeclaredAnnotation(aMethod, AIaDataObjectField.class);
            if (locAnnotation == null) return;
            // Format schema metadata belongs to the selected format contract, not to
            // AIaDataObject on the declaring common interface. The caller filters
            // configured instance-metadata fields in the most-derived context.
            if (aMethod.getParameterCount() != 0 || Modifier.isStatic(aMethod.getModifiers())
                    || aMethod.getReturnType() == void.class) {
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00153__ANNOTATED_METHOD_IS_NOT_A_VALUE_GETTER, new String[]{String.valueOf(aMethod)});
            }
            AIcdGetter locPrevious = locResult.putIfAbsent(semanticFieldId(aMethod, aInputNames), new AIcdGetter(aMethod, locAnnotation));
            if (locPrevious != null) {
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00154__TWO_ANNOTATED_GETTERS_RESOLVE_TO_THE_SAME_SEMANTIC_FIELD, new String[]{String.valueOf(semanticFieldId(aMethod, aInputNames)), String.valueOf(locPrevious.method().getName()), String.valueOf(aMethod.getName())});
            }
        });
        return locResult;
    }

    /**
     * Resolve a field's canonical internal identifier exclusively from its getter and
     * its explicitly selected input naming convention. Wire field names are opaque.
     *
     * @param aGetter annotated read-only getter
     * @param aInputNames complete input naming catalog
     * @return normalized UpperCamelCase semantic identifier
     */
    private String semanticFieldId(Method aGetter, AIiNameConventionCatalog<?> aInputNames) {
        Class<?> locOwner = aGetter.getDeclaringClass();
        AIaDataObject locMetadata = getDeclaredAnnotation(locOwner, AIaDataObject.class);
        AIiNameConventionCatalog<?> locCatalog = commonNamingCatalog;
        String locProfile = inputNameConventionId;
        if (locProfile == null || locProfile.isBlank())
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00155__MISSING_INPUT_GETTER_NAMING_PROFILE_FOR, new String[]{String.valueOf(locOwner.getName())});
        String locIdentifier = AIiNameComponentValue.singleValueOrNull(
                locCatalog.extractVariableValuesFromName(commonNameConventionId, "standard_getter", aGetter.getName()), "identifier");
        if (locIdentifier == null || locIdentifier.isBlank())
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00156__GETTER_NAMING_CONVENTION_HAS_NO_SEMANTIC_IDENTIFIER, new String[]{String.valueOf(aGetter)});
        String locSourceConvention = locCatalog.evaluateVariableConventionIdInNameComposition(commonNameConventionId, "standard_getter", "identifier");
        String locCanonical = "upper_camel_case_1".equals(locSourceConvention)
                ? locIdentifier : locCatalog.convertVariableValueBetweenVariableConventions(
                        locIdentifier, locSourceConvention, "upper_camel_case_1");
        if (!locCanonical.matches("[A-Z][A-Za-z0-9]*"))
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00157__INVALID_CANONICAL_FIELD_IDENTIFIER_FOR, new String[]{String.valueOf(aGetter), String.valueOf(locCanonical)});
        return locCanonical;
    }

    /**
     * Resolve external data names and check uniqueness over the effective inherited contract.
     * A missing annotation value inherits the parent's explicit wire name, or defaults
     * to the canonical semantic identifier for a newly introduced field.
     *
     * @param aType selected read-only contract
     * @param aInputNames input naming catalog
     * @return semantic identifier to canonical data name
     */
    private Map<String, String> effectiveDataNames(Class<?> aType, AIiNameConventionCatalog<?> aInputNames) {
        LinkedHashMap<String, String> locNames = new LinkedHashMap<>();
        for (Class<?> locParent : aType.getInterfaces()) {
            if (!isContractAssignable(AIiDataObject.class, locParent)) continue;
            effectiveDataNames(locParent, aInputNames).forEach((aSemantic, aData) -> {
                String locExisting = locNames.putIfAbsent(aSemantic, aData);
                if (locExisting != null && !locExisting.equals(aData))
                    throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00158__CONFLICTING_INHERITED_DATAFIELDNAME_FOR, new String[]{String.valueOf(aSemantic)});
            });
        }
        for (var locEntry : fields(aType.getDeclaredMethods(), aInputNames).entrySet()) {
            String locSemantic = locEntry.getKey();
            String locExplicit = locEntry.getValue().field().dataFieldName();
            String locPrevious = locNames.get(locSemantic);
            if (locPrevious != null && !locExplicit.isBlank() && !locPrevious.equals(locExplicit))
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00161__INHERITED_DATAFIELDNAME_CANNOT_BE_CHANGED_FOR_FROM_TO, new String[]{String.valueOf(locSemantic), String.valueOf(locPrevious), String.valueOf(locExplicit)});
            locNames.put(locSemantic, locExplicit.isBlank()
                    ? locPrevious == null ? locSemantic : locPrevious : locExplicit);
        }
        Map<String, String> locOwners = new LinkedHashMap<>();
        locNames.forEach((aSemantic, aData) -> {
            String locPrevious = locOwners.putIfAbsent(aData, aSemantic);
            if (locPrevious != null && !locPrevious.equals(aSemantic))
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00162__DUPLICATE_DATAFIELDNAME_FOR_GETTERS_AND, new String[]{String.valueOf(aData), String.valueOf(locPrevious), String.valueOf(aSemantic)});
        });
        return locNames;
    }

    private String typeName(Class<?> aContract, String aMarker, boolean aMutable,
            AIiNameConventionCatalog<?> aInput, AIiNameConventionCatalog<?> aMutableCatalog,
            AIiNameConventionCatalog<?> aConcreteCatalog) {
        if (aInput == null || aMutableCatalog == null || aConcreteCatalog == null)
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00163__MISSING_REQUIRED_INPUT_MUTABLE_CONCRETE_SDO_NAMING_PROFILES, new String[]{});
        String locSourceConventionId = inputConvention(aContract);
        var locVars = inputValues(aContract, aInput);
        AIiNameConventionCatalog<?> locTarget = aMutable ? aMutableCatalog : aConcreteCatalog;
        String locTargetConventionId = outputConvention(aContract, aMutable);
        String locLocal = locTarget.composeNameFromVariableValues(locTargetConventionId, "type_name", locVars,
                java.util.Collections.singletonMap("identifier", aInput.evaluateVariableConventionIdInNameComposition(locSourceConventionId, "type_name", "identifier")));
        Class<?> locOwner = contractOwner(aContract);
        if (locOwner == null) return locLocal;
        return typeName(locOwner, aMarker, aMutable, aInput, aMutableCatalog, aConcreteCatalog) + "." + locLocal;
    }

    private static Class<?> contractOwner(Class<?> aContract) {
        Class<?> locOwner = aContract.getDeclaringClass();
        return locOwner != null && isSdoInput(locOwner) ? locOwner : null;
    }

    private String inputConvention(Class<?> aContract) {
        String locConvention = contractOwner(aContract) == null ? inputNameConventionId : nestedInputNameConventionId;
        if (locConvention == null) throw new IllegalArgumentException("Missing nested input naming convention: " + aContract.getName());
        return locConvention;
    }

    private String outputConvention(Class<?> aContract, boolean aMutable) {
        String locConvention = contractOwner(aContract) == null
                ? (aMutable ? mutableNameConventionId : concreteNameConventionId)
                : (aMutable ? nestedMutableNameConventionId : nestedConcreteNameConventionId);
        if (locConvention == null) throw new IllegalArgumentException("Missing nested output naming convention: " + aContract.getName());
        return locConvention;
    }

    private Map<String, AIiNameComponentValue> inputValues(Class<?> aContract, AIiNameConventionCatalog<?> aCatalog) {
        var locValues = new LinkedHashMap<>(aCatalog.extractVariableValuesFromName(inputConvention(aContract),
                "type_name", aContract.getSimpleName()));
        Class<?> locRoot = aContract;
        while (contractOwner(locRoot) != null) locRoot = contractOwner(locRoot);
        if (locRoot != aContract) {
            var locRootValues = aCatalog.extractVariableValuesFromName(inputNameConventionId, "type_name", locRoot.getSimpleName());
            var locVersion = locRootValues.get("version");
            if (locVersion != null) locValues.putIfAbsent("version", locVersion);
        }
        return locValues;
    }

    private String fileName(String aType, boolean aMutable,
            AIiNameConventionCatalog<?> aMutableCatalog, AIiNameConventionCatalog<?> aConcreteCatalog) {
        AIiNameConventionCatalog<?> locTarget = aMutable ? aMutableCatalog : aConcreteCatalog;
        if (locTarget == null) throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00164__MISSING_SDO_OUTPUT_NAMING_PROFILE, new String[]{});
        String locConventionId = aMutable ? mutableNameConventionId : concreteNameConventionId;
        var locVars = locTarget.extractVariableValuesFromName(locConventionId, "type_name", aType);
        String locConvention = locTarget.evaluateVariableConventionIdInNameComposition(locConventionId, "type_name", "identifier");
        return locTarget.composeNameFromVariableValues(locConventionId, "file_name_stem", locVars, java.util.Collections.singletonMap("identifier", locConvention))
                + locTarget.composeNameFromVariableValues(locConventionId, "file_name_suffix", locVars, java.util.Collections.singletonMap("identifier", locConvention));
    }

    /** Determine the effective published setter inheritance policy of a reflected field. */
    private static AInFieldSetterInheritancePolicy setterPolicy(AIcdGetter aField) {
        if (aField.effectivePolicy() != null) return aField.effectivePolicy();
        AInFieldSetterInheritancePolicy locPolicy = aField.field().setterInheritancePolicy();
        if (locPolicy != AInFieldSetterInheritancePolicy.DEFAULT) return locPolicy;
        AIaDataObject locOwner = getDeclaredAnnotation(aField.dataMethod().getDeclaringClass(), AIaDataObject.class);
        if (locOwner != null && locOwner.setterInheritancePolicy() != AInFieldSetterInheritancePolicy.DEFAULT)
            return locOwner.setterInheritancePolicy();
        return defaultSetterPolicy();
    }

    /**
     * Return the concrete default policy of an unannotated handwritten contract.
     *
     * @return the configured invocation default, or generic inheritance policy
     */
    private static AInFieldSetterInheritancePolicy defaultSetterPolicy() {
        return AInFieldSetterInheritancePolicy.valueOf(System.getProperty(
                "algites.sdocodegen.setterInheritancePolicy",
                AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER.name()));
    }

    /**
     * List setters participate in type-safe generic inheritance even when the
     * source list contains a scalar such as String, an enum, or an unknown Object.
     * Otherwise a broad parent setter such as setLanguages(List<?>) clashes by
     * erasure with a specialized child setter setLanguages(List<? extends String>).
     * Indexed {@code AIiMultiMappedList} projections must participate as well:
     * JSON/YAML/XML may covariantly narrow a common {@code List} getter to an
     * indexed list, and the inherited mutable type parameter must survive.
     * Non-collection nested DataObjects also need a type variable, as before.
     *
     * @param aGetter the read-only getter
     * @return true if its setter supports a generic value parameter
     */
    private static boolean supportsGenericSetterValue(Method aGetter) {
        return !isChoiceRoot(aGetter.getReturnType()) && (isSdoInput(aGetter.getReturnType())
                || referencedContract(aGetter) != null
                || java.util.Collection.class.isAssignableFrom(aGetter.getReturnType()));
    }

    /**
     * Determine the value bound shared by the interface getter and setter.
     * Only eligible, annotated nested DataObjects use their generated mutable interface;
     * auxiliary union/choice interfaces retain their original read-only type. A scalar
     * collection uses the element's own Java type rather than the raw collection.
     * This permits a shared List<?> read contract to be specialized by JSON,
     * YAML, or XML into a List of a stricter element type.
     *
     * @param aGetter read-only getter providing the element type
     * @param aMarker legacy implementation marker
     * @param aInput input naming catalog
     * @param aMutableNames mutable naming catalog
     * @param aConcreteNames implementation naming catalog
     * @param aMutableSubpackage generated mutable package suffix
     * @return full Java type name forming the upper bound and implementation argument
     */
    private String genericSetterElementBound(Method aGetter, String aMarker,
            AIiNameConventionCatalog<?> aInput, AIiNameConventionCatalog<?> aMutableNames,
            AIiNameConventionCatalog<?> aConcreteNames, String aMutableSubpackage) {
        Class<?> locNested = referencedContract(aGetter);
        if (locNested != null)
            return qualifiedMutableValueName(locNested, aMarker, aInput,
                    aMutableNames, aConcreteNames, aMutableSubpackage);
        if (java.util.Collection.class.isAssignableFrom(aGetter.getReturnType())) {
            Type locType = aGetter.getGenericReturnType();
            if (locType instanceof ParameterizedType locList) {
                Type locItem = locList.getActualTypeArguments()[0];
                if (locItem instanceof WildcardType locWildcard) {
                    Type[] locUpper = locWildcard.getUpperBounds();
                    if (locUpper.length == 1) locItem = locUpper[0];
                    else return "java.lang.Object";
                }
                if (locItem instanceof Class<?> locItemClass && isContractType(eu.algites.lib.data.dataobject.AIiVariantDataObject.class, locItemClass))
                    return "eu.algites.lib.data.smartdataobject.AIiVariantSmartDataObject";
                return locItem.getTypeName().replace('$', '.');
            }
            return "java.lang.Object";
        }
        throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00165__FIELD_HAS_NO_GENERICALLY_TYPED_SETTER, new String[]{String.valueOf(aGetter)});
    }

    /**
     * Name a generic field parameter using the SDO-specific naming profile.
     * The collection parameter describes an item, not the collection itself.
     * Both roles are mandatory when the generic setter-inheritance policy is used.
     */
    private String genericTypeParameterName(Method aGetter, String aFieldName,
            AIiNameConventionCatalog<?> aMutableNames) {
        String locRole = java.util.Collection.class.isAssignableFrom(aGetter.getReturnType())
                ? "generic_list_item_type_parameter_name" : "generic_field_type_parameter_name";
        if (!sdoNamingCatalog.hasStructuralRole(sdoNameConventionId, locRole))
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00166__MISSING_SDO_GENERIC_NAMING_ROLE_FOR, new String[]{String.valueOf(locRole), String.valueOf(aFieldName)});
        final String locName;
        try {
            locName = sdoNamingCatalog.composeNameFromVariableValues(sdoNameConventionId, locRole,
                    AIiNameComponentValue.singleValues(Map.of("identifier", aFieldName)), java.util.Collections.singletonMap("identifier", "upper_camel_case_1"));
        } catch (IllegalArgumentException locError) {
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00167__MISSING_SDO_NAMING_COMPOSITION_FOR, new String[]{String.valueOf(locRole), String.valueOf(aFieldName), String.valueOf(locError.getMessage())});
        }
        if (!javax.lang.model.SourceVersion.isIdentifier(locName)
                || javax.lang.model.SourceVersion.isKeyword(locName))
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00077__INVALID_SDO_GENERIC_TYPE_PARAMETER, new String[]{String.valueOf(locName)});
        return locName;
    }

    /**
     * Express a mutable getter and setter through the same interface-level variable.
     *
     * <p>A read-only {@code List<? extends ReadItem>} getter can be refined by a
     * writable {@code AIiBoundedList<TItem>} or {@code AIiMultiMappedList<TItem>}
     * getter. The exact element parameter admits type-safe add/set without
     * changing the covariant read-only contract.
     *
     * @param aGetter effective read-only getter
     * @param aVariable mutable interface type parameter for its field
     * @return writable getter type retaining the read-only collection kind
     */
    private static String genericMutableValueType(Method aGetter, String aVariable) {
        if (isSdoInput(aGetter.getReturnType())) return aVariable;
        if (isContractAssignable(eu.algites.lib.common.set.AIiMultiMappedSet.class, aGetter.getReturnType()))
            return "eu.algites.lib.common.set.AIiMultiMappedSet<" + aVariable + ">";
        if (isContractAssignable(eu.algites.lib.common.set.AIiBoundedSet.class, aGetter.getReturnType()))
            return "eu.algites.lib.common.set.AIiBoundedSet<" + aVariable + ">";
        if (isContractAssignable(eu.algites.lib.common.list.AIiMultiMappedList.class, aGetter.getReturnType()))
            return "eu.algites.lib.common.list.AIiMultiMappedList<" + aVariable + ">";
        if (java.util.Collection.class.isAssignableFrom(aGetter.getReturnType()))
            return "eu.algites.lib.common.list.AIiBoundedList<" + aVariable + ">";
        return aVariable;
    }

    /**
     * Discovers an eligible SDO contract referenced by one field, including a list element.
     *
     * <p>Only schema-neutral annotated DataObjects (or eligible descendants) may be
     * converted into generated writable references. XML choice markers and other
     * auxiliary interfaces remain typed read-only references even when they have
     * DataObject ancestry for compatibility. They have no generated AIigd type.
     *
     * @param aGetter the annotated getter in the read-only schema contract
     * @return the referenced read contract, or {@code null} for scalar fields
     */
    private static Class<?> referencedContract(Method aGetter) {
        Class<?> locRaw = aGetter.getReturnType();
        if (isSdoInput(locRaw)) return locRaw;
        if (java.util.Collection.class.isAssignableFrom(locRaw) &&
                aGetter.getGenericReturnType() instanceof ParameterizedType locList) {
            Type locItem = locList.getActualTypeArguments()[0];
            if (locItem instanceof Class<?> locClass && isSdoInput(locClass) && !isChoiceRoot(locClass)) return locClass;
            if (locItem instanceof WildcardType locWildcard && locWildcard.getLowerBounds().length == 0) {
                for (Type locBound : locWildcard.getUpperBounds()) {
                    if (locBound instanceof Class<?> locClass && isSdoInput(locClass) && !isChoiceRoot(locClass)) return locClass;
                }
            }
        }
        return null;
    }

    /**
     * A fixed mutable field uses the exact element type of its list. The read
     * contract may expose a covariant {@code ? extends Item}, but forwarding
     * that wildcard to a mutable getter makes add/set unusable. Fixed fields
     * cannot narrow their inherited element type, so no owner-level type
     * variable is necessary to make the mutable projection writable.
     */
    private String mutableValueType(Method aGetter, String aMarker,
            AIiNameConventionCatalog<?> aInput, AIiNameConventionCatalog<?> aMutableNames,
            AIiNameConventionCatalog<?> aConcreteNames, String aMutableSubpackage) {
        Class<?> locReturn = aGetter.getReturnType();
        if (isContractType(eu.algites.lib.data.dataobject.AIiVariantDataObject.class, locReturn))
            return "eu.algites.lib.data.smartdataobject.AIiVariantSmartDataObject";
        if (isSdoInput(locReturn)) {
            return qualifiedMutableValueName(locReturn, aMarker,
                    aInput, aMutableNames, aConcreteNames, aMutableSubpackage);
        }
        if (java.util.Collection.class.isAssignableFrom(locReturn)) {
            boolean locMapped = isContractAssignable(eu.algites.lib.common.list.AIiMultiMappedList.class, locReturn);
            String locCollectionType = isContractAssignable(eu.algites.lib.common.set.AIiMultiMappedSet.class, locReturn)
                    ? "eu.algites.lib.common.set.AIiMultiMappedSet"
                    : isContractAssignable(eu.algites.lib.common.set.AIiBoundedSet.class, locReturn)
                    ? "eu.algites.lib.common.set.AIiBoundedSet"
                    : locMapped
                    ? "eu.algites.lib.common.list.AIiMultiMappedList"
                    : "eu.algites.lib.common.list.AIiBoundedList";
            Class<?> locNested = referencedContract(aGetter);
            String locElementType = locNested == null
                    ? fixedListElementType(aGetter)
                    : qualifiedMutableValueName(locNested, aMarker,
                            aInput, aMutableNames, aConcreteNames, aMutableSubpackage);
            if (locElementType.equals("eu.algites.lib.data.dataobject.AIiVariantDataObject"))
                locElementType = "eu.algites.lib.data.smartdataobject.AIiVariantSmartDataObject";
            return locCollectionType + "<" + locElementType + ">";
        }
        return aGetter.getGenericReturnType().getTypeName().replace('$', '.');
    }

    /**
     * Resolve the single concrete element type of a fixed writable collection.
     * A wildcard in the read contract describes what can be read, not what a
     * mutable SDO list should accept. Keep wildcards nested inside a generic
     * element type (for example {@code AIigdItem<?>}) unchanged.
     */
    private static String fixedListElementType(Method aGetter) {
        Type locType = aGetter.getGenericReturnType();
        if (!(locType instanceof ParameterizedType locList))
            return "java.lang.Object";
        Type locItem = locList.getActualTypeArguments()[0];
        if (locItem instanceof WildcardType locWildcard) {
            Type[] locLower = locWildcard.getLowerBounds();
            Type[] locUpper = locWildcard.getUpperBounds();
            locItem = locLower.length == 1 ? locLower[0]
                    : locUpper.length == 1 ? locUpper[0] : Object.class;
        }
        return locItem.getTypeName().replace('$', '.');
    }

    /**
     * Qualify a mutable referenced contract with wildcard type arguments when the
     * referenced writable interface is itself generic. This avoids exposing a raw
     * generated interface in the public bound of another generated type variable.
     */
    private String qualifiedMutableValueName(Class<?> aRead, String aMarker,
            AIiNameConventionCatalog<?> aInput, AIiNameConventionCatalog<?> aMutableNames,
            AIiNameConventionCatalog<?> aConcreteNames, String aSubpackage) {
        // A writable name exists only for an eligible, annotated DataObject.
        // XML choice interfaces and other auxiliary read-only types must retain
        // their original Java type; naming a hypothetical AIigd type would leave
        // the generated source uncompilable.
        if (!isSdoInput(aRead))
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00178__NO_WRITABLE_SDO_CONTRACT_EXISTS_FOR_UNANNOTATED_AUXILIARY_TYPE, new String[]{String.valueOf(aRead.getName())});
        String locName = qualifiedName(aRead, typeName(aRead, aMarker, true,
                aInput, aMutableNames, aConcreteNames), aSubpackage);
        long locCount = inheritedFields(aRead, aInput).values().stream()
                .filter(aField -> setterPolicy(aField)
                        == AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER
                        && supportsGenericSetterValue(aField.method())).count();
        if (locCount == 0) return locName;
        return locName + "<" + String.join(", ", java.util.Collections.nCopies((int) locCount, "?")) + ">";
    }

    private static String qualifiedName(Class<?> aParent, String aReplacement, String aSubpackage) {
        return appendedPackage(aParent.getPackageName(), aSubpackage) + "." + aReplacement;
    }
    /**
     * Encode arbitrary annotation metadata as the contents of a Java string literal.
     *
     * <p>Descriptions may contain newlines, tabs, quotation marks and other control
     * characters. Escaping just quotation marks and backslashes would emit malformed
     * source code for valid multiline descriptions. The octal form is used for the
     * remaining ASCII controls so that Unicode-escape preprocessing cannot introduce
     * a physical line terminator before Java parses the generated string literal.
     *
     * @param aValue metadata value to render, never {@code null}
     * @return escaped Java string literal contents, without surrounding quotation marks
     */
    private static String escape(String aValue) {
        StringBuilder locResult = new StringBuilder(aValue.length());
        for (int locIndex = 0; locIndex < aValue.length(); locIndex++) {
            char locCharacter = aValue.charAt(locIndex);
            switch (locCharacter) {
                case '\\' -> locResult.append("\\\\");
                case '"' -> locResult.append("\\\"");
                case '\n' -> locResult.append("\\n");
                case '\r' -> locResult.append("\\r");
                case '\t' -> locResult.append("\\t");
                case '\b' -> locResult.append("\\b");
                case '\f' -> locResult.append("\\f");
                default -> {
                    if (locCharacter < 0x20 || locCharacter == 0x7f) {
                        locResult.append('\\');
                        locResult.append((char) ('0' + ((locCharacter >>> 6) & 7)));
                        locResult.append((char) ('0' + ((locCharacter >>> 3) & 7)));
                        locResult.append((char) ('0' + (locCharacter & 7)));
                    } else {
                        locResult.append(locCharacter);
                    }
                }
            }
        }
        return locResult.toString();
    }
    private static String boxed(Class<?> aClass, String aType) {
        if (!aClass.isPrimitive()) return aType;
        return Map.of(int.class, "Integer", long.class, "Long", boolean.class, "Boolean",
                double.class, "Double", float.class, "Float", short.class, "Short",
                byte.class, "Byte", char.class, "Character").get(aClass);
    }
}
