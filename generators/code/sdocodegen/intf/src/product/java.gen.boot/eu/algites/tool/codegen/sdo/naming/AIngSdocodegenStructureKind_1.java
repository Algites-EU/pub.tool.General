package eu.algites.tool.codegen.sdo.naming;

/**
 * Strictly typed naming role vocabulary for the sdo domain. Roles in other domains are forbidden.
 *
 * <p>Canonical identity: eu.algites.tool.codegen.sdo.naming.sdocodegen-structure-kind; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-structure-kind_1.jsondef.schema.json; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-structure-kind_1.yamldef.schema.json; version: 1.</p>
 * <p>Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-structure-kind_1.xsd}SdocodegenStructureKind; version: 1.</p>
 */
public enum AIngSdocodegenStructureKind_1 implements eu.algites.lib.common.enums.AIiEnumItem<String> {
    /** Exact wire value raw_getter. */
    RAW_GETTER(CONST.ENUM_ITEM_CODE___RAW_GETTER),
    /** Exact wire value raw_presence_checker_method. */
    RAW_PRESENCE_CHECKER_METHOD(CONST.ENUM_ITEM_CODE___RAW_PRESENCE_CHECKER_METHOD),
    /** Exact wire value raw_unsetter. */
    RAW_UNSETTER(CONST.ENUM_ITEM_CODE___RAW_UNSETTER),
    /** Exact wire value raw_empty_setter. */
    RAW_EMPTY_SETTER(CONST.ENUM_ITEM_CODE___RAW_EMPTY_SETTER),
    /** Exact wire value raw_empty_checker_method. */
    RAW_EMPTY_CHECKER_METHOD(CONST.ENUM_ITEM_CODE___RAW_EMPTY_CHECKER_METHOD),
    /** Exact wire value read_only_proxy_class. */
    READ_ONLY_PROXY_CLASS(CONST.ENUM_ITEM_CODE___READ_ONLY_PROXY_CLASS),
    /** Exact wire value generic_field_type_parameter_name. */
    GENERIC_FIELD_TYPE_PARAMETER_NAME(CONST.ENUM_ITEM_CODE___GENERIC_FIELD_TYPE_PARAMETER_NAME),
    /** Exact wire value generic_list_item_type_parameter_name. */
    GENERIC_LIST_ITEM_TYPE_PARAMETER_NAME(CONST.ENUM_ITEM_CODE___GENERIC_LIST_ITEM_TYPE_PARAMETER_NAME);

    /** Compile-time constants for exact schema wire codes. */
    public interface CONST {
        String ENUM_ITEM_CODE___RAW_GETTER = "raw_getter";
        String ENUM_ITEM_CODE___RAW_PRESENCE_CHECKER_METHOD = "raw_presence_checker_method";
        String ENUM_ITEM_CODE___RAW_UNSETTER = "raw_unsetter";
        String ENUM_ITEM_CODE___RAW_EMPTY_SETTER = "raw_empty_setter";
        String ENUM_ITEM_CODE___RAW_EMPTY_CHECKER_METHOD = "raw_empty_checker_method";
        String ENUM_ITEM_CODE___READ_ONLY_PROXY_CLASS = "read_only_proxy_class";
        String ENUM_ITEM_CODE___GENERIC_FIELD_TYPE_PARAMETER_NAME = "generic_field_type_parameter_name";
        String ENUM_ITEM_CODE___GENERIC_LIST_ITEM_TYPE_PARAMETER_NAME = "generic_list_item_type_parameter_name";
    }

    private final String wireCode;

    /** @param aWireCode original typed schema code */
    AIngSdocodegenStructureKind_1(String aWireCode) { wireCode = aWireCode; }

    /** @return the exact typed schema wire value */
    public String code() { return wireCode; }
}
