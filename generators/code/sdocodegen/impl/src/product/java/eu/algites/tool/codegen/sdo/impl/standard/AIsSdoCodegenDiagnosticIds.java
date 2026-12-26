// Generated from diagnostic catalogs; do not edit.
package eu.algites.tool.codegen.sdo.impl.standard;

import eu.algites.lib.diagnostic.AInDiagnosticSeverity;

public final class AIsSdoCodegenDiagnosticIds {
    private AIsSdoCodegenDiagnosticIds() {}

    public static final class Fatal {
        private Fatal() {}
        public static final String F00001__MISSING_PACKAGED_CODEGEN_DEFAULTS = "ALG-CDG-SDO-" + AInDiagnosticSeverity.FATAL.getCode() + "-00001";
        public static final String F00002__SYNTHETIC_SDO_CONSTRUCTOR_LACKS_SUPER_INITIALIZATION = "ALG-CDG-SDO-" + AInDiagnosticSeverity.FATAL.getCode() + "-00002";
        public static final String F00003__MISSING_PACKAGED_CODEGEN_SETTINGS = "ALG-CDG-SDO-" + AInDiagnosticSeverity.FATAL.getCode() + "-00003";
        public static final String F00004__JAVA_SDO_CODEGEN_REQUIRES_A_JDK = "ALG-CDG-SDO-" + AInDiagnosticSeverity.FATAL.getCode() + "-00004";
        public static final String F00005__JAVA_SOURCE_BASED_SDO_CODEGEN_REQUIRES_A_JDK_JAVAX = "ALG-CDG-SDO-" + AInDiagnosticSeverity.FATAL.getCode() + "-00005";
        public static final String F00006__CANNOT_CLOSE_JAVA_CONTRACT_CLASSPATH = "ALG-CDG-SDO-" + AInDiagnosticSeverity.FATAL.getCode() + "-00006";
    }

    public static final class Error {
        private Error() {}
        public static final String E00001__NAMING_CATALOG_NOT_FOUND_IN_IMPORTLIB_RESOURCES_OR_AS = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00001";
        public static final String E00002__INVALID_CLASSPATH_NAMING_CATALOG_FILENAME = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00002";
        public static final String E00003__NAMING_CATALOG_NOT_FOUND_ON_PACKAGE_OR_SYS_PATH = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00003";
        public static final String E00004__MISSING_SHARED_STANDARDCONVENTIONSFILE_FOR_EXPECTED_IN_NAMING_INTF_OR = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00004";
        public static final String E00005__ONLY_ONE_SETTINGS_FILE_IS_PERMITTED = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00005";
        public static final String E00006__ONLY_OUTDATED_SDO_NAMING_PROFILE_OVERLAYS_WERE_FOUND = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00006";
        public static final String E00007__AMBIGUOUS_CODEGEN_NAMING_PROFILE_OVERLAYS = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00007";
        public static final String E00008__INVALID_SETTINGS_ARGUMENT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00008";
        public static final String E00009__NESTED_SETTINGS_FILE_IS_NOT_SUPPORTED = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00009";
        public static final String E00010__CONFLICTING_NAMING_PROFILE_SELECTION_NO_SINGLE_INSTALLED_PROFILE_MATCHES = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00010";
        public static final String E00011__CONFLICTING_NAMING_PROFILE_SELECTION_MULTIPLE_INSTALLED_FAMILIES_MATCH_THE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00011";
        public static final String E00012__MALFORMED_SETTINGS_AT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00012";
        public static final String E00013__EXPECTED_BOOLEAN_FOR = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00013";
        public static final String E00014__GENERATED_SDO_OUTPUT_ESCAPES_ROOT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00014";
        public static final String E00015__CHECK_CONFLICTS_WITH_CLEANUP_OUTPUT_FOLDER_BEFORE_GENERATION_TRUE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00015";
        public static final String E00016__CHECK_AND_CLEAN_ONLY_CANNOT_BOTH_BE_USED = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00016";
        public static final String E00017__AT_LEAST_ONE_NAMING_CONVENTIONS_FILE_ID_IS_REQUIRED = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00017";
        public static final String E00018__INVALID_SETTER_INHERITANCE_POLICY = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00018";
        public static final String E00019__BOTH_PYTHON_SDO_OUTPUT_DIRECTORIES_ARE_REQUIRED = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00019";
        public static final String E00020__SELECT_DOINTF_NAMING_CONVENTION_PYTHON_SDOINTF_NAMING_CONVENTION_PYTHON = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00020";
        public static final String E00021__NO_PYTHON_SDO_INPUTS_SELECTED_USE_SDO_INPUT_PATHS = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00021";
        public static final String E00022__SDO_OUTPUT_ROOTS_MUST_BELONG_TO_THE_SAME_ARTIFACT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00022";
        public static final String E00023__MISSING_OR_OUTDATED_GENERATED_SDO_OUTPUT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00023";
        public static final String E00024__INVALID_SDO_OPTION = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00024";
        public static final String E00025__SDO_NEEDS_COMMON_AND_SDO_NAMING_PROFILES_AND_BOTH = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00025";
        public static final String E00026__SDO_OUTPUT_ROOTS_MUST_BELONG_TO_SAME_ARTIFACT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00026";
        public static final String E00027__EXPECTED_MODULE_PATH_CLASSNAME_IN_DOINTF_INPUT_CLASSES_PYTHON = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00027";
        public static final String E00028__EXPLICIT_CLASSES_REQUIRE_A_SELECTED_SOURCE_ROOT_OR_INPUT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00028";
        public static final String E00029__SDO_DEPENDENCY_NOT_FOUND = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00029";
        public static final String E00030__NO_ELIGIBLE_DATAOBJECT_CONTRACTS_IN_SELECTED_INPUT_ARTIFACTS = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00030";
        public static final String E00031__MISSING_NAMING_PROFILE_FOR = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00031";
        public static final String E00032__EXPLICIT_PYTHON_DATAOBJECT_CONTRACTS_NOT_FOUND = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00032";
        public static final String E00033__CONFLICTING_GENERATED_SDO_PATH = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00033";
        public static final String E00034__CONFLICTING_SDO_OUTPUT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00034";
        public static final String E00035__UNSUPPORTED_PYTHON_SDO_INPUT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00035";
        public static final String E00036__INVALID_PATH_IN_WHEEL = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00036";
        public static final String E00037__UNSAFE_SDO_DEPENDENCY_ENTRY = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00037";
        public static final String E00038__MULTIPLE_DATAOBJECT_DECLARATIONS_IN = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00038";
        public static final String E00039__CLEANUP_OUTPUT_FOLDER_BEFORE_GENERATION_EXPECTS_TRUE_OR_FALSE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00039";
        public static final String E00040__UNKNOWN_OR_UNQUALIFIED_PYTHON_SDO_OPTION = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00040";
        public static final String E00041__DATAOBJECT_FIELD_ANNOTATION_IS_NOT_ON_A_GETTER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00041";
        public static final String E00042__DUPLICATE_DATAFIELDNAME = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00042";
        public static final String E00043__GETTER_NEEDS_THE_EXPLICIT_NAMING_PROFILE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00043";
        public static final String E00044__INHERITED_GETTER_CHANGED_IDENTITY = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00044";
        public static final String E00045__INHERITED_GETTER_CHANGED_DATAFIELDNAME = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00045";
        public static final String E00046__INHERITED_GETTER_CHANGED_EMBEDDING = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00046";
        public static final String E00047__INHERITED_GETTER_WIDENS_REQUIRED_PRESENCE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00047";
        public static final String E00048__INHERITED_GETTER_WIDENS_FORBIDDEN_PRESENCE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00048";
        public static final String E00049__INHERITED_GETTER_INTRODUCES_NULL = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00049";
        public static final String E00050__UNRELATED_INHERITED_CONTRACTS_DISAGREE_ON = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00050";
        public static final String E00051__XML_FIELD_METADATA_HAS_NO_INHERITED_DATAOBJECT_FIELD_ON = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00051";
        public static final String E00052__INVALID_XML_FIELD_METADATA_ON = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00052";
        public static final String E00053__AMBIGUOUS_XML_FIELD_PROJECTION_FOR_ON = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00053";
        public static final String E00054__EXPECTED_QUALIFIED_PYTHON_CLASS = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00054";
        public static final String E00055__CONFIGURED_SDO_BASE_MUST_EXTEND = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00055";
        public static final String E00056__NOT_A_DO_CONTRACT_SOURCE_ROOT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00056";
        public static final String E00057__MISSING_EXPLICIT_SDO_INPUT_MUTABLE_IMPLEMENTATION_NAMING_PROFILES = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00057";
        public static final String E00058__A_COLLECTION_IS_NOT_A_DATAOBJECT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00058";
        public static final String E00059__READ_CONTRACT_MUST_EXTEND_AIIDATAOBJECT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00059";
        public static final String E00060__SDO_INPUT_MUST_DECLARE_SCHEMA_NEUTRAL_DATA = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00060";
        public static final String E00061__INVALID_MUTABLE_IMPLEMENTATION_MARKER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00061";
        public static final String E00062__READ_CONTRACT_MUST_LIVE_IN_AN_IMPORTABLE_PACKAGE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00062";
        public static final String E00063__SDO_NAMING_PROFILE_FOR_ROLE_MUST_BE_EXPLICITLY_SELECTED = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00063";
        public static final String E00064__MISSING_READ_ONLY_PROXY_CLASS_SDO_NAMING_ROLE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00064";
        public static final String E00065__INVALID_READ_ONLY_PROXY_CLASS_IDENTIFIER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00065";
        public static final String E00066__SDO_PARAMETER_NAME_DOES_NOT_MATCH_THE_IMPLEMENTATION_NAMING = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00066";
        public static final String E00067__CONFLICTING_SDO_GENERIC_PARAMETER_NAMES = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00067";
        public static final String E00068__CONFLICTING_XML_FIELD_METADATA_FOR_ON = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00068";
        public static final String E00069__INVALID_DO_CONTRACT_SOURCE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00069";
        public static final String E00070__INVALID_DO_CONTRACT_CLASS_NAME = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00070";
        public static final String E00071__MISSING_SOURCE_GETTER_NAMING_CONVENTION_FOR = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00071";
        public static final String E00072__GETTER_NAMING_CONVENTION_LACKS_AN_IDENTIFIER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00072";
        public static final String E00073__SDO_NAMING_CATALOG_MUST_IMPLEMENT_AIINAMECONVENTIONCATALOG = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00073";
        public static final String E00074__MISSING_REQUIRED_SDO_GENERATOR_NAMING_PROFILE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00074";
        public static final String E00075__INVALID_GENERATED_SUBPACKAGE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00075";
        public static final String E00076__MISSING_SDO_GENERIC_NAMING_ROLE_FOR = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00076";
        public static final String E00077__INVALID_SDO_GENERIC_TYPE_PARAMETER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00077";
        public static final String E00078__INPUT_NAMING_CONVENTION_DOES_NOT_IDENTIFY_THE_CONTRACT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00078";
        public static final String E00079__SCHEMAVERSION_REQUIRES_EXPLICIT_METADATA_OR_A_VERSIONED_INPUT_NAMING = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00079";
        public static final String E00080__MISSING_EMPTY_STATE_NAMING_ROLES_FOR = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00080";
        public static final String E00081__CONFLICTING_OR_INVALID_SDO_METHOD_NAMES_FOR = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00081";
        public static final String E00082__SDO_SETTER_NAME_DOES_NOT_MATCH_CONCRETE_NAMING_PROFILE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00082";
        public static final String E00083__INVALID_FIELD_GETTER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00083";
        public static final String E00084__IMPORTED_DO_CONTRACT_IS_NOT_THE_REQUESTED_SOURCE_LOADED = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00084";
        public static final String E00085__NO_CONFIGURED_SDO_NAMING_CONVENTION_FOR = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00085";
        public static final String E00086__MISSING_SDO_NAMING_COMPOSITION_FOR = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00086";
        public static final String E00087__AN_INHERITED_GENERIC_SETTER_CANNOT_BECOME_FIXED = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00087";
        public static final String E00088__INVALID_SYNTHETIC_KEY_GETTER_IDENTIFIER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00088";
        public static final String E00089__INVALID_SYNTHETIC_VALUE_GETTER_IDENTIFIER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00089";
        public static final String E00090__XML_FIELD_REFERENCES_A_NON_XML_DATAOBJECT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00090";
        public static final String E00091__AN_INHERITED_GENERIC_SETTER_CANNOT_LOSE_ITS_VALUE_TYPE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00091";
        public static final String E00092__VIRTUAL_OBJECT_PROPERTY_KEY_GETTER_IS_NOT_AN_XML = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00092";
        public static final String E00093__VIRTUAL_PARENT_PROPERTY_KEY_CANNOT_BE_A_SERIALIZED_FIELD = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00093";
        public static final String E00094__VIRTUAL_MAP_VALUE_GETTER_IS_NOT_AN_XML_FIELD = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00094";
        public static final String E00095__VIRTUAL_MAP_VALUE_GETTER_CANNOT_BE_A_SERIALIZED_FIELD = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00095";
        public static final String E00096__VIRTUAL_MAP_VALUE_GETTER_REQUIRES_A_VIRTUAL_KEY_GETTER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00096";
        public static final String E00097__CANNOT_REFINE_A_FIXED_INHERITED_SETTER_PARAMETER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00097";
        public static final String E00098__AMBIGUOUS_CODEGEN_NAMING_PROFILE_OVERLAYS = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00098";
        public static final String E00099__CONFLICTING_NAMING_PROFILE_SELECTION_NO_SINGLE_INSTALLED_PROFILE_MATCHES = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00099";
        public static final String E00100__MALFORMED_SETTINGS = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00100";
        public static final String E00101__INVALID_CODEGEN_SETTING = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00101";
        public static final String E00102__NESTED_SETTINGS_FILE_IS_NOT_ALLOWED = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00102";
        public static final String E00103__INVALID_CLASSPATH_NAMING_CATALOG = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00103";
        public static final String E00104__MISSING_CLASSPATH_NAMING_CATALOG = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00104";
        public static final String E00105__MISSING_SHARED_STANDARD_NAMING_RESOURCE_REQUIRED_BY = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00105";
        public static final String E00106__EXPECTED_OPTION_QUALIFIED_BY_BUT_RECEIVED = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00106";
        public static final String E00107__INVALID_SDO_CLI_OPTION = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00107";
        public static final String E00108__EXPLICIT_DEFAULT_SETTER_POLICY_MUST_BE_CONCRETE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00108";
        public static final String E00109__EXPECTED_CLEANUP_OUTPUT_FOLDER_BEFORE_GENERATION_TRUE_FALSE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00109";
        public static final String E00110__CATALOG_OPTION_NEEDS_A_UNIQUE_QUALIFIER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00110";
        public static final String E00111__VALIDATION_POLICY_IS_NOT_TECHNOLOGY_QUALIFIED = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00111";
        public static final String E00112__UNKNOWN_SDO_CLI_ARGUMENT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00112";
        public static final String E00113__CHECK_CONFLICTS_WITH_CLEANUP_OUTPUT_FOLDER_BEFORE_GENERATION_TRUE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00113";
        public static final String E00114__CHECK_CONFLICTS_WITH_CLEAN_ONLY = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00114";
        public static final String E00115__CONFIGURE_BOTH_JAVA_SDO_OUTPUT_ROOTS = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00115";
        public static final String E00116__SDO_NEEDS_BOTH_COMMON_AND_SDO_NAMING_PROFILES_AND = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00116";
        public static final String E00117__SELECT_DOINTF_NAMING_CONVENTION_JAVA_SDOINTF_NAMING_CONVENTION_JAVA = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00117";
        public static final String E00118__SDO_OUTPUT_ROOTS_MUST_BELONG_TO_ONE_ARTIFACT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00118";
        public static final String E00119__SDO_INPUT_PATH_DOES_NOT_EXIST = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00119";
        public static final String E00120__UNABLE_TO_LOAD_JAVA_DATAOBJECT_INPUT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00120";
        public static final String E00121__SDO_NAMING_ROLES_GENERATE_DUPLICATE_OUTPUT_PATH = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00121";
        public static final String E00122__DUPLICATE_SDO_OUTPUT_PATH = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00122";
        public static final String E00123__MISSING_BINARY_DATAOBJECT_INPUT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00123";
        public static final String E00124__EXPECTED_JAR_OR_COMPILED_CLASS_DIRECTORY = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00124";
        public static final String E00125__GENERATED_OUTPUT_ESCAPES_ROOT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00125";
        public static final String E00126__OUTDATED_GENERATED_SDO_SOURCE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00126";
        public static final String E00127__EXPECTED_FULLY_QUALIFIED_JAVA_SDO_BASE_CLASS = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00127";
        public static final String E00128__DUPLICATE_READ_CONTRACT_SOURCE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00128";
        public static final String E00129__INVALID_IMPLEMENTATION_MARKER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00129";
        public static final String E00130__EXPECTED_AN_INTERFACE_EXTENDING_AIIDATAOBJECT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00130";
        public static final String E00131__MISSING_EXPLICIT_INPUT_NAMING_CONVENTION_FOR = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00131";
        public static final String E00132__INPUT_NAMING_PROFILE_HAS_NO_IDENTIFIER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00132";
        public static final String E00133__HANDWRITTEN_DATAOBJECT_REQUIRES_A_SCHEMAVERSION_OR_SELECTED_VERSIONED_NAMING = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00133";
        public static final String E00134__SETTER_INHERITANCE_POLICY_OF_CONFLICTS_WITH_PUBLISHED_PARENT_CONTRACT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00134";
        public static final String E00135__CANNOT_NARROW_A_FIXED_INHERITED_SETTER_PARAMETER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00135";
        public static final String E00136__MISSING_INHERITED_SETTER_TYPE_ARGUMENT_FOR_IN = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00136";
        public static final String E00137__MISSING_READ_ONLY_PROXY_CLASS_SDO_NAMING_ROLE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00137";
        public static final String E00138__INVALID_READ_ONLY_PROXY_IDENTIFIER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00138";
        public static final String E00139__VIRTUAL_JSON_YAML_MAP_ENTRY_KEYS_CANNOT_BE_XML = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00139";
        public static final String E00140__A_VIRTUAL_MAP_ENTRY_VALUE_GETTER_REQUIRES_A_VIRTUAL = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00140";
        public static final String E00141__MISSING_EMPTY_STATE_SDO_NAMING_ROLES_FOR = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00141";
        public static final String E00142__INVALID_GENERATED_SDO_METHOD_IDENTIFIER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00142";
        public static final String E00143__CONFLICTING_GENERATED_FIELD_METHODS_FOR = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00143";
        public static final String E00144__SDO_PARAMETER_NAME_DOES_NOT_MATCH_CONCRETE_NAMING_PROFILE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00144";
        public static final String E00145__INVALID_SYNTHETIC_MAP_KEY_ACCESSOR = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00145";
        public static final String E00146__INVALID_SYNTHETIC_MAP_VALUE_ACCESSOR = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00146";
        public static final String E00147__VIRTUAL_MAP_VALUE_GETTERS_CANNOT_BE_XML_DATAOBJECT_FIELDS = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00147";
        public static final String E00148__INVALID_OUTPUT_SUBPACKAGE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00148";
        public static final String E00149__INCOMPATIBLE_FORMAT_SPECIFIC_DATAOBJECT_GETTER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00149";
        public static final String E00150__CONFLICTING_INHERITED_FIELD = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00150";
        public static final String E00151__INCOMPATIBLE_RESTRICTED_FIELD_TYPE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00151";
        public static final String E00152__INVALID_RELAXATION_OF_FIELD_RESTRICTION = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00152";
        public static final String E00153__ANNOTATED_METHOD_IS_NOT_A_VALUE_GETTER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00153";
        public static final String E00154__TWO_ANNOTATED_GETTERS_RESOLVE_TO_THE_SAME_SEMANTIC_FIELD = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00154";
        public static final String E00155__MISSING_INPUT_GETTER_NAMING_PROFILE_FOR = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00155";
        public static final String E00156__GETTER_NAMING_CONVENTION_HAS_NO_SEMANTIC_IDENTIFIER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00156";
        public static final String E00157__INVALID_CANONICAL_FIELD_IDENTIFIER_FOR = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00157";
        public static final String E00158__CONFLICTING_INHERITED_DATAFIELDNAME_FOR = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00158";
        public static final String E00159__EMBEDDED_FIELD_CANNOT_HAVE_A_SERIALIZED_DATAFIELDNAME = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00159";
        public static final String E00160__INHERITED_GETTER_CHANGED_EMBEDDING = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00160";
        public static final String E00161__INHERITED_DATAFIELDNAME_CANNOT_BE_CHANGED_FOR_FROM_TO = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00161";
        public static final String E00162__DUPLICATE_DATAFIELDNAME_FOR_GETTERS_AND = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00162";
        public static final String E00163__MISSING_REQUIRED_INPUT_MUTABLE_CONCRETE_SDO_NAMING_PROFILES = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00163";
        public static final String E00164__MISSING_SDO_OUTPUT_NAMING_PROFILE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00164";
        public static final String E00165__FIELD_HAS_NO_GENERICALLY_TYPED_SETTER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00165";
        public static final String E00166__MISSING_SDO_GENERIC_NAMING_ROLE_FOR = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00166";
        public static final String E00167__MISSING_SDO_NAMING_COMPOSITION_FOR = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00167";
        public static final String E00168__NOT_A_SOURCE_ROOT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00168";
        public static final String E00169__NO_JAVA_CONTRACT_SOURCES = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00169";
        public static final String E00170__CANNOT_READ_DO_CONTRACT_SOURCE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00170";
        public static final String E00171__COMPILED_DO_SOURCE_HAS_NO_MATCHING_CONTRACT_CLASS = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00171";
        public static final String E00172__DUPLICATE_COMPILED_CLASS = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00172";
        public static final String E00173__NAMING_CATALOG_RESOURCE_ORIGINS_MERGE_ORDER = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00173";
        public static final String E00174__MISSING_JAVA_SDO_DEPENDENCY_CLASSPATH_ENTRY = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00174";
        public static final String E00175__SDO_INPUT_MUST_DECLARE_SCHEMA_NEUTRAL_AIADATAOBJECT = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00175";
        public static final String E00176__XML_WIRE_GETTER_HAS_NO_SEMANTIC_DATAOBJECT_FIELD = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00176";
        public static final String E00177__INCOMPATIBLE_XML_FIELD_PROJECTION_FOR = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00177";
        public static final String E00178__NO_WRITABLE_SDO_CONTRACT_EXISTS_FOR_UNANNOTATED_AUXILIARY_TYPE = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00178";
        public static final String E00179__MISSING_JAVA_SDO_DEPENDENCY_CLASSPATH_ENTRY = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00179";
        public static final String E00180__CANNOT_RESOLVE_JAVA_SDO_DEPENDENCY_CLASSPATH_ENTRY = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00180";
        public static final String E00181__CANNOT_READ_JAVA_SOURCE_TREE_OR_DEPENDENCIES = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00181";
        public static final String E00182__DO_REFLECTION_COMPILATION_FAILED = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00182";
        public static final String E00183__CONFIGURED_SDO_BASE_CLASS_NOT_FOUND = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00183";
        public static final String E00184__REQUIRED_SDO_BASE_CLASS_NOT_FOUND = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00184";
        public static final String E00185__CONFIGURED_SDO_BASE_CLASS_LOADING_FAILED = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00185";
        public static final String E00186__CONFIGURED_SDO_BASE_IS_NOT_A_CLASS = "ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode() + "-00186";
    }

    public static final class Warning {
        private Warning() {}
    }

    public static final class Info {
        private Info() {}
    }

    public static final class Debug {
        private Debug() {}
    }

    public static final class Trace {
        private Trace() {}
    }
}
