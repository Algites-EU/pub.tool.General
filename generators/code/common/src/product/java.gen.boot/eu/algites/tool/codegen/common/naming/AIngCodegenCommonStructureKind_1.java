package eu.algites.tool.codegen.common.naming;

/**
 * Strictly typed naming role vocabulary for the common domain. Roles in other domains are forbidden.
 *
 * <p>Canonical identity: eu.algites.tool.codegen.common.naming.codegen-common-structure-kind; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/common/naming/codegen-common-structure-kind_1.jsondef.schema.json; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/common/naming/codegen-common-structure-kind_1.yamldef.schema.json; version: 1.</p>
 * <p>Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-structure-kind_1.xsd}CodegenCommonStructureKind; version: 1.</p>
 */
public enum AIngCodegenCommonStructureKind_1 implements eu.algites.lib.common.enums.AIiEnumItem<String> {
    /** Exact wire value standard_getter. */
    STANDARD_GETTER(CONST.ENUM_ITEM_CODE___STANDARD_GETTER),
    /** Exact wire value list_getter. */
    LIST_GETTER(CONST.ENUM_ITEM_CODE___LIST_GETTER),
    /** Exact wire value set_getter. */
    SET_GETTER(CONST.ENUM_ITEM_CODE___SET_GETTER),
    /** Exact wire value standard_setter. */
    STANDARD_SETTER(CONST.ENUM_ITEM_CODE___STANDARD_SETTER),
    /** Exact wire value multi_mapped_list_key_synthetic_getter. */
    MULTI_MAPPED_LIST_KEY_SYNTHETIC_GETTER(CONST.ENUM_ITEM_CODE___MULTI_MAPPED_LIST_KEY_SYNTHETIC_GETTER),
    /** Exact wire value multi_mapped_list_value_synthetic_getter. */
    MULTI_MAPPED_LIST_VALUE_SYNTHETIC_GETTER(CONST.ENUM_ITEM_CODE___MULTI_MAPPED_LIST_VALUE_SYNTHETIC_GETTER),
    /** Exact wire value positional_item_synthetic_getter. */
    POSITIONAL_ITEM_SYNTHETIC_GETTER(CONST.ENUM_ITEM_CODE___POSITIONAL_ITEM_SYNTHETIC_GETTER),
    /** Exact wire value const_container_interface. */
    CONST_CONTAINER_INTERFACE(CONST.ENUM_ITEM_CODE___CONST_CONTAINER_INTERFACE),
    /** Exact wire value data_field_name_constant. */
    DATA_FIELD_NAME_CONSTANT(CONST.ENUM_ITEM_CODE___DATA_FIELD_NAME_CONSTANT),
    /** Exact wire value semantic_field_name_constant. */
    SEMANTIC_FIELD_NAME_CONSTANT(CONST.ENUM_ITEM_CODE___SEMANTIC_FIELD_NAME_CONSTANT),
    /** Exact wire value key_id_constant. */
    KEY_ID_CONSTANT(CONST.ENUM_ITEM_CODE___KEY_ID_CONSTANT),
    /** Exact wire value enum_item_code_constant. */
    ENUM_ITEM_CODE_CONSTANT(CONST.ENUM_ITEM_CODE___ENUM_ITEM_CODE_CONSTANT);

    /** Compile-time constants for exact schema wire codes. */
    public interface CONST {
        String ENUM_ITEM_CODE___STANDARD_GETTER = "standard_getter";
        String ENUM_ITEM_CODE___LIST_GETTER = "list_getter";
        String ENUM_ITEM_CODE___SET_GETTER = "set_getter";
        String ENUM_ITEM_CODE___STANDARD_SETTER = "standard_setter";
        String ENUM_ITEM_CODE___MULTI_MAPPED_LIST_KEY_SYNTHETIC_GETTER = "multi_mapped_list_key_synthetic_getter";
        String ENUM_ITEM_CODE___MULTI_MAPPED_LIST_VALUE_SYNTHETIC_GETTER = "multi_mapped_list_value_synthetic_getter";
        String ENUM_ITEM_CODE___POSITIONAL_ITEM_SYNTHETIC_GETTER = "positional_item_synthetic_getter";
        String ENUM_ITEM_CODE___CONST_CONTAINER_INTERFACE = "const_container_interface";
        String ENUM_ITEM_CODE___DATA_FIELD_NAME_CONSTANT = "data_field_name_constant";
        String ENUM_ITEM_CODE___SEMANTIC_FIELD_NAME_CONSTANT = "semantic_field_name_constant";
        String ENUM_ITEM_CODE___KEY_ID_CONSTANT = "key_id_constant";
        String ENUM_ITEM_CODE___ENUM_ITEM_CODE_CONSTANT = "enum_item_code_constant";
    }

    private final String wireCode;

    /** @param aWireCode original typed schema code */
    AIngCodegenCommonStructureKind_1(String aWireCode) { wireCode = aWireCode; }

    /** @return the exact typed schema wire value */
    public String code() { return wireCode; }
}
