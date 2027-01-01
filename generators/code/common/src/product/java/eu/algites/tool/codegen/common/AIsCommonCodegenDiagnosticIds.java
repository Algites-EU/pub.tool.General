// Generated from diagnostic catalogs; do not edit.
package eu.algites.tool.codegen.common;

import eu.algites.lib.diagnostic.AInDiagnosticSeverity;

public final class AIsCommonCodegenDiagnosticIds {
    private AIsCommonCodegenDiagnosticIds() {}

    public static final class Fatal {
        private Fatal() {}
        public static final String F00001__VALIDATION_HINT_MUST_NOT_BE_BLANK = "ALG-CDG-CMN-" + AInDiagnosticSeverity.FATAL.getCode() + "-00001";
        public static final String F00002__DIAGNOSTIC_SEVERITY_MUST_BE_AN_AINCODEGENDIAGNOSTICSEVERITY = "ALG-CDG-CMN-" + AInDiagnosticSeverity.FATAL.getCode() + "-00002";
        public static final String F00003__DIAGNOSTIC_MESSAGE_MUST_NOT_BE_BLANK = "ALG-CDG-CMN-" + AInDiagnosticSeverity.FATAL.getCode() + "-00003";
        public static final String F00004__ERROR_DIAGNOSTICS_REQUIRE_AN_ACTIONABLE_HINT = "ALG-CDG-CMN-" + AInDiagnosticSeverity.FATAL.getCode() + "-00004";
        public static final String F00005__EXPECTED_A_SYNTHETIC_DEFS_ROLE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.FATAL.getCode() + "-00005";
        public static final String F00006__BATCH_ERROR_REQUIRES_AT_LEAST_ONE_ISSUE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.FATAL.getCode() + "-00006";
        public static final String F00007__CODEGEN_PUBLISH_ROLLBACK_INCOMPLETE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.FATAL.getCode() + "-00007";
        public static final String F00008__EXPECTED_A_SYNTHETIC_DEFS_TYPE_ROLE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.FATAL.getCode() + "-00008";
        public static final String F00009__CODEGEN_ROLLBACK_INCOMPLETE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.FATAL.getCode() + "-00009";
        public static final String F00010__AN_EMPTY_VALIDATION_REPORT_IS_NOT_A_FAILURE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.FATAL.getCode() + "-00010";
        public static final String F00011__GENERATED_TYPE_IDENTITY_IS_MISSING = "ALG-CDG-CMN-" + AInDiagnosticSeverity.FATAL.getCode() + "-00011";
    }

    public static final class Error {
        private Error() {}
        public static final String E00001__UNSUPPORTED_TECHNOLOGY = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00001";
        public static final String E00002__DUPLICATE_RESOLVED_ARTIFACT_IN_INPUT_LIST = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00002";
        public static final String E00003__EMPTY_ARTIFACT_SELECTOR_IN = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00003";
        public static final String E00004__INVALID_MODUSTRO_ARTIFACT = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00004";
        public static final String E00005__SOURCE_INPUT_IS_NOT_DECLARED_IN_THE_PREPARED_MODUSTRO = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00005";
        public static final String E00006__PYTHON_REQUIREMENT_CANNOT_SELECT_A_JAVA_ARTIFACT = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00006";
        public static final String E00007__EXPECTED_ONE_LOCAL_JAVA_ARTIFACT_FOR_FOUND = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00007";
        public static final String E00008__MAVEN_COORDINATES_CANNOT_SELECT_A_PYTHON_DISTRIBUTION = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00008";
        public static final String E00009__NO_LOCAL_PYTHON_WHEEL_SATISFIES = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00009";
        public static final String E00010__MAVEN_COORDINATES_ARE_ONLY_VALID_FOR_JAVA_INPUTS = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00010";
        public static final String E00011__EXPECTED_GROUPID_ARTIFACTID_VERSION = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00011";
        public static final String E00012__PYTHON_REQUIREMENTS_ARE_ONLY_VALID_FOR_PYTHON_INPUTS = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00012";
        public static final String E00013__ENVIRONMENT_MARKERS_URLS_AND_EXTRAS_ARE_UNSUPPORTED = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00013";
        public static final String E00014__PYTHON_DISTRIBUTION_REQUIRES_A_VERSION_SELECTOR = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00014";
        public static final String E00015__AMBIGUOUS_MODUSTRO_PYTHON_DISTRIBUTION = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00015";
        public static final String E00016__UNSUPPORTED_LEXICAL_CONVENTION_USE_THE_NAMING_CATALOG_FOR_CUSTOM = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00016";
        public static final String E00017__EMPTY_IDENTIFIER_AFTER_SPLITTING = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00017";
        public static final String E00018__EXPECTED_MAPPING = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00018";
        public static final String E00019__EXPECTED_ARRAY = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00019";
        public static final String E00020__EXPECTED_AN_EXPLICIT_RESOLVED_COMMON_NAMING_PROFILE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00020";
        public static final String E00021__SOURCE_CODE_NAMING_CATALOG_MUST_BE_A_MAPPING = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00021";
        public static final String E00022__POSITION_MUST_BE_A_NON_NEGATIVE_INTEGER = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00022";
        public static final String E00023__ROLE_IS_NOT_CONFIGURED = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00023";
        public static final String E00024__COMPOSITION_IS_EXTERNAL_OR_ABSENT_FROM_THE_LOADED_PROFILE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00024";
        public static final String E00025__UNKNOWN_OUTPUT_NAMING_COMPOSITION = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00025";
        public static final String E00026__MISSING = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00026";
        public static final String E00027__DUPLICATE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00027";
        public static final String E00028__MISSING_NAMING_PROFILE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00028";
        public static final String E00029__MUST_REFERENCE_EXISTING_COMMON_PROFILE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00029";
        public static final String E00030__UNKNOWN_OR_FOREIGN_NAMING_ROLES = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00030";
        public static final String E00031__EMPTY_NAMING_COMPOSITION_IDENTIFIER = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00031";
        public static final String E00032__INVALID_SOURCE_CODE_NAMING_CATALOG = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00032";
        public static final String E00033__EXPECTED_STRING_VALUE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00033";
        public static final String E00034__INVALID_VALUE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00034";
        public static final String E00035__COMMON_GETTER_SETTER_AND_LIST_GETTER_ROLES_ARE_REQUIRED = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00035";
        public static final String E00036__UNKNOWN_SCHEMA_METADATA_ROLE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00036";
        public static final String E00037__INDEXESSTARTINGFROM_MUST_BE_A_NON_NEGATIVE_INTEGER = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00037";
        public static final String E00038__CONFLICTING_COMPOSITION = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00038";
        public static final String E00039__INVALID_SOURCE_CODE_COMPOSITION = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00039";
        public static final String E00040__CONFLICTING_SOURCE_CODE_COMPOSITION = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00040";
        public static final String E00041__UNKNOWN_NAMING_ROLE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00041";
        public static final String E00042__CYCLIC_NAMING_COMPOSITION_REFERENCE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00042";
        public static final String E00043__UNKNOWN_REFERENCED_COMPOSITION = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00043";
        public static final String E00044__INLINE_NAMING_SEGMENT_REQUIRES_KIND_AND_CONTENT = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00044";
        public static final String E00045__INLINE_NAMING_CONTENT_REQUIRES_EXACTLY_ONE_ALTERNATIVE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00045";
        public static final String E00046__CONFIGURED_DATA_SOURCE_SCHEMA_REQUIRES_SOURCE_METADATA_MAPPING = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00046";
        public static final String E00047__INVALID_SOURCE_CODE_NAMING_SEGMENT_IN = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00047";
        public static final String E00048__NAMEREGEXP_MUST_CONTAIN_NAME_AND_REGEXP = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00048";
        public static final String E00049__UNSUPPORTED_NAMING_CONTENT_ALTERNATIVE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00049";
        public static final String E00050__INVALID_SOURCE_CODE_FRAGMENT_REFERENCE_IN = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00050";
        public static final String E00051__VARIABLE_DOES_NOT_MATCH_ITS_NAMING_RULE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00051";
        public static final String E00052__UNKNOWN_NAMING_SEGMENT_KIND = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00052";
        public static final String E00053__UNSUPPORTED_SOURCE_CODE_NAMING_SEGMENT_IN = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00053";
        public static final String E00054__EXPECTS_TRUE_OR_FALSE_RECEIVED = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00054";
        public static final String E00055__OUTPUT_OUTSIDE_REPOSITORY = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00055";
        public static final String E00056__UNKNOWN_GENERATOR = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00056";
        public static final String E00057__ARTIFACT_OUTSIDE_REPOSITORY = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00057";
        public static final String E00058__UNOWNED_OR_SYMLINKED_GENERATED_PATH = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00058";
        public static final String E00059__GENERATED_DESTINATION_IS_NOT_A_GEN_TREE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00059";
        public static final String E00060__CONFLICTING_GENERATED_CONTENT = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00060";
        public static final String E00061__INVALID_CODEGEN_OWNERSHIP_INDEX = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00061";
        public static final String E00062__INVALID_OWNED_PATH_IN = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00062";
        public static final String E00063__GENERATED_SOURCE_MODIFIED_OUTSIDE_CODEGEN_REMOVE_THE_STALE_GENERATED = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00063";
        public static final String E00064__UNSAFE_GENERATED_DESTINATION = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00064";
        public static final String E00065__MISSING_OR_OUTDATED_GENERATED_SOURCE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00065";
        public static final String E00066__REFUSING_SYMLINKED_GENERATED_SOURCE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00066";
        public static final String E00067__JAVA_ARTIFACT_SELECTORS_MUST_NOT_BE_EMPTY = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00067";
        public static final String E00068__EMPTY_JAVA_ARTIFACT_SELECTOR = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00068";
        public static final String E00069__INVALID_MODUSTRO_SELECTOR = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00069";
        public static final String E00070__EXPECTED_ONE_LOCAL_MODUSTRO_JAR_FOR_FOUND = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00070";
        public static final String E00071__EXPECTED_MAVEN_GROUP_ARTIFACT_VERSION = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00071";
        public static final String E00072__MISSING_LOCAL_MAVEN_INPUT_JAR = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00072";
        public static final String E00073__UNDECLARED_SOURCE_INPUT_ARTIFACT_ADD_IT_TO_THE_MODUSTRO = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00073";
        public static final String E00074__DUPLICATE_JAVA_ARTIFACT_SELECTOR = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00074";
        public static final String E00075__INDEXESSTARTINGFROM_MUST_BE_NON_NEGATIVE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00075";
        public static final String E00076__POSITION_MUST_NOT_BE_NEGATIVE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00076";
        public static final String E00077__UNKNOWN_OR_UNCONFIGURED_NAMING_ROLE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00077";
        public static final String E00078__CIRCULAR_COMPOSITION_REFERENCE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00078";
        public static final String E00079__MISSING_OR_EXTERNAL_COMPOSITION = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00079";
        public static final String E00080__EXPECTED_SEGMENTS_IN = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00080";
        public static final String E00081__MISSING_OR_INVALID_NAMING_VARIABLE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00081";
        public static final String E00082__MISSING_VERSION_SEGMENT = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00082";
        public static final String E00083__UNKNOWN_COMPOSITION_SEGMENT = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00083";
        public static final String E00084__COMMON_GETTER_SETTER_LIST_GETTER_COMPOSITIONS_REQUIRED = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00084";
        public static final String E00085__FOREIGN_METADATA_ROLE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00085";
        public static final String E00086__MISSING_SOURCE_METADATA_MAPPING_FOR = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00086";
        public static final String E00087__DEFS_MUST_REFERENCE_THE_SELECTED_COMMON_PROFILE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00087";
        public static final String E00088__SDO_MUST_REFERENCE_THE_SELECTED_COMMON_PROFILE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00088";
        public static final String E00089__UNKNOWN_OR_EMPTY_NAMING_ROLE_IN = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00089";
        public static final String E00090__NON_STRING_ROLE_VALUE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00090";
        public static final String E00091__MISSING_OR_INVALID = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00091";
        public static final String E00092__NON_STRING_MAP_KEY_IN = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00092";
        public static final String E00093__CONFLICTING_NAMING_COMPOSITION = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00093";
        public static final String E00094__INVALID_SOURCE_CODE_NAMING_REFERENCE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00094";
        public static final String E00095__INVALID_SOURCE_CODE_NAMING_SEGMENT = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00095";
        public static final String E00096__EMPTY_IDENTIFIER = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00096";
        public static final String E00097__UNKNOWN_LEXICAL_CONVERSION = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00097";
        public static final String E00098__EXPECTS_TRUE_OR_FALSE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00098";
        public static final String E00099__INVALID_BOOTSTRAP_RUN_ID = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00099";
        public static final String E00100__DUPLICATED_GENERATED_SOURCE_PATH = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00100";
        public static final String E00101__REFUSING_SYMLINKED_GENERATED_SOURCE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00101";
        public static final String E00102__CODEGEN_PUBLICATION_FAILED = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00102";
        public static final String E00103__UNSAFE_GENERATED_SOURCE_DESTINATION = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00103";
        public static final String E00104__SYMLINK_IN_GENERATED_SOURCE_PATH = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00104";
        public static final String E00105__EXPECTED_AN_ARRAY = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00105";
        public static final String E00106__EXPECTED_STRING_VALUE = "ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode() + "-00106";
    }

    public static final class Warning {
        private Warning() {}
    }

    public static final class Info {
        private Info() {}
        public static final String I00001__GENERATION_TIMING_EVENT = "ALG-CDG-CMN-" + AInDiagnosticSeverity.INFO.getCode() + "-00001";
    }

    public static final class Debug {
        private Debug() {}
    }

    public static final class Trace {
        private Trace() {}
        public static final String T00001__PYTHON_RUNTIME_SYS_PATH = "ALG-CDG-CMN-" + AInDiagnosticSeverity.TRACE.getCode() + "-00001";
    }
}
