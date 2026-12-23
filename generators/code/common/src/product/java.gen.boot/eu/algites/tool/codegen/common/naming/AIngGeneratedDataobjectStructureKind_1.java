package eu.algites.tool.codegen.common.naming;

/**
 * Roles for field-specific methods shared between Defs and SDO generators. The synthetic key and value getters are configurable literal method names, not composition references; neither becomes a serialized field of a JSON/YAML value.
 *
 * <p>Canonical identity: eu.algites.tool.codegen.common.naming.generated-dataobject-structure-kind; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/common/naming/generated-dataobject-structure-kind_1.jsondef.schema.json; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/common/naming/generated-dataobject-structure-kind_1.yamldef.schema.json; version: 1.</p>
 * <p>Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/generated-dataobject-structure-kind_1.xsd}GeneratedDataobjectStructureKind; version: 1.</p>
 */
public enum AIngGeneratedDataobjectStructureKind_1 implements eu.algites.lib.common.enums.AIiEnumItem<String> {
    /** Exact wire value standard_getter. */
    STANDARD_GETTER(CONST.ENUM_ITEM_CODE___STANDARD_GETTER),
    /** Exact wire value list_getter. */
    LIST_GETTER(CONST.ENUM_ITEM_CODE___LIST_GETTER),
    /** Exact wire value set_getter. */
    SET_GETTER(CONST.ENUM_ITEM_CODE___SET_GETTER),
    /** Exact wire value standard_setter. */
    STANDARD_SETTER(CONST.ENUM_ITEM_CODE___STANDARD_SETTER),
    /** Exact wire value raw_getter. */
    RAW_GETTER(CONST.ENUM_ITEM_CODE___RAW_GETTER),
    /** Exact wire value raw_presence_checker_method. */
    RAW_PRESENCE_CHECKER_METHOD(CONST.ENUM_ITEM_CODE___RAW_PRESENCE_CHECKER_METHOD),
    /** Exact wire value raw_unsetter. */
    RAW_UNSETTER(CONST.ENUM_ITEM_CODE___RAW_UNSETTER),
    /** Exact wire value multi_mapped_list_key_synthetic_getter. */
    MULTI_MAPPED_LIST_KEY_SYNTHETIC_GETTER(CONST.ENUM_ITEM_CODE___MULTI_MAPPED_LIST_KEY_SYNTHETIC_GETTER),
    /** Exact wire value multi_mapped_list_value_synthetic_getter. */
    MULTI_MAPPED_LIST_VALUE_SYNTHETIC_GETTER(CONST.ENUM_ITEM_CODE___MULTI_MAPPED_LIST_VALUE_SYNTHETIC_GETTER),
    /** Exact wire value raw_empty_setter. */
    RAW_EMPTY_SETTER(CONST.ENUM_ITEM_CODE___RAW_EMPTY_SETTER),
    /** Exact wire value raw_empty_checker_method. */
    RAW_EMPTY_CHECKER_METHOD(CONST.ENUM_ITEM_CODE___RAW_EMPTY_CHECKER_METHOD);

    /** Compile-time constants for exact schema wire codes. */
    public interface CONST {
        String ENUM_ITEM_CODE___STANDARD_GETTER = "standard_getter";
        String ENUM_ITEM_CODE___LIST_GETTER = "list_getter";
        String ENUM_ITEM_CODE___SET_GETTER = "set_getter";
        String ENUM_ITEM_CODE___STANDARD_SETTER = "standard_setter";
        String ENUM_ITEM_CODE___RAW_GETTER = "raw_getter";
        String ENUM_ITEM_CODE___RAW_PRESENCE_CHECKER_METHOD = "raw_presence_checker_method";
        String ENUM_ITEM_CODE___RAW_UNSETTER = "raw_unsetter";
        String ENUM_ITEM_CODE___MULTI_MAPPED_LIST_KEY_SYNTHETIC_GETTER = "multi_mapped_list_key_synthetic_getter";
        String ENUM_ITEM_CODE___MULTI_MAPPED_LIST_VALUE_SYNTHETIC_GETTER = "multi_mapped_list_value_synthetic_getter";
        String ENUM_ITEM_CODE___RAW_EMPTY_SETTER = "raw_empty_setter";
        String ENUM_ITEM_CODE___RAW_EMPTY_CHECKER_METHOD = "raw_empty_checker_method";
    }

    private final String wireCode;

    /** @param aWireCode original typed schema code */
    AIngGeneratedDataobjectStructureKind_1(String aWireCode) { wireCode = aWireCode; }

    /** @return the exact typed schema wire value */
    public String code() { return wireCode; }
}
