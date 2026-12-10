package eu.algites.tool.codegen.defs.naming;

/**
 * Strictly typed naming role vocabulary for the defs domain. Roles in other domains are forbidden.
 *
 * <p>Canonical identity: eu.algites.tool.codegen.defs.naming.defscodegen-structure-kind; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/naming/defscodegen-structure-kind_1.jsondef.schema.json; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/naming/defscodegen-structure-kind_1.yamldef.schema.json; version: 1.</p>
 * <p>Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/naming/defscodegen-structure-kind_1.xsd}DefscodegenStructureKind; version: 1.</p>
 */
public enum AIngDefscodegenStructureKind_1 implements eu.algites.lib.common.enums.AIiEnumItem<String> {
    /** Exact wire value synthetic_property_type. */
    SYNTHETIC_PROPERTY_TYPE(CONST.ENUM_ITEM_CODE___SYNTHETIC_PROPERTY_TYPE),
    /** Exact wire value synthetic_inline_enum_type. */
    SYNTHETIC_INLINE_ENUM_TYPE(CONST.ENUM_ITEM_CODE___SYNTHETIC_INLINE_ENUM_TYPE),
    /** Exact wire value synthetic_collection_item_type. */
    SYNTHETIC_COLLECTION_ITEM_TYPE(CONST.ENUM_ITEM_CODE___SYNTHETIC_COLLECTION_ITEM_TYPE),
    /** Exact wire value synthetic_map_value_type. */
    SYNTHETIC_MAP_VALUE_TYPE(CONST.ENUM_ITEM_CODE___SYNTHETIC_MAP_VALUE_TYPE),
    /** Exact wire value synthetic_positional_item_type. */
    SYNTHETIC_POSITIONAL_ITEM_TYPE(CONST.ENUM_ITEM_CODE___SYNTHETIC_POSITIONAL_ITEM_TYPE),
    /** Exact wire value synthetic_choice_variant_type. */
    SYNTHETIC_CHOICE_VARIANT_TYPE(CONST.ENUM_ITEM_CODE___SYNTHETIC_CHOICE_VARIANT_TYPE),
    /** Exact wire value synthetic_group_type. */
    SYNTHETIC_GROUP_TYPE(CONST.ENUM_ITEM_CODE___SYNTHETIC_GROUP_TYPE),
    /** Exact wire value string_enum_item. */
    STRING_ENUM_ITEM(CONST.ENUM_ITEM_CODE___STRING_ENUM_ITEM),
    /** Exact wire value non_string_enum_item. */
    NON_STRING_ENUM_ITEM(CONST.ENUM_ITEM_CODE___NON_STRING_ENUM_ITEM);

    /** Compile-time constants for exact schema wire codes. */
    public interface CONST {
        String ENUM_ITEM_CODE___SYNTHETIC_PROPERTY_TYPE = "synthetic_property_type";
        String ENUM_ITEM_CODE___SYNTHETIC_INLINE_ENUM_TYPE = "synthetic_inline_enum_type";
        String ENUM_ITEM_CODE___SYNTHETIC_COLLECTION_ITEM_TYPE = "synthetic_collection_item_type";
        String ENUM_ITEM_CODE___SYNTHETIC_MAP_VALUE_TYPE = "synthetic_map_value_type";
        String ENUM_ITEM_CODE___SYNTHETIC_POSITIONAL_ITEM_TYPE = "synthetic_positional_item_type";
        String ENUM_ITEM_CODE___SYNTHETIC_CHOICE_VARIANT_TYPE = "synthetic_choice_variant_type";
        String ENUM_ITEM_CODE___SYNTHETIC_GROUP_TYPE = "synthetic_group_type";
        String ENUM_ITEM_CODE___STRING_ENUM_ITEM = "string_enum_item";
        String ENUM_ITEM_CODE___NON_STRING_ENUM_ITEM = "non_string_enum_item";
    }

    private final String wireCode;

    /** @param aWireCode original typed schema code */
    AIngDefscodegenStructureKind_1(String aWireCode) { wireCode = aWireCode; }

    /** @return the exact typed schema wire value */
    public String code() { return wireCode; }
}
