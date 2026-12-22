package eu.algites.tool.codegen.defs.model;

/**
 * Canonical terminal type resolution kind
 *
 * <p>Canonical identity: eu.algites.tool.codegen.defs.model.canonical-model#/$defs/ResolutionTerminalTypeNodeKind; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/ResolutionTerminalTypeNodeKind; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/ResolutionTerminalTypeNodeKind; version: 1.</p>
 * <p>Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}ResolutionTerminalTypeNodeKind; version: 1.</p>
 */
public enum AIngResolutionTerminalTypeNodeKind_1 implements eu.algites.lib.common.enums.AIiEnumItem<String> {
    /** Exact wire value UNKNOWN. */
    UNKNOWN(CONST.ENUM_ITEM_CODE___UNKNOWN),
    /** Exact wire value VARIANT_OBJECT. */
    VARIANT_OBJECT(CONST.ENUM_ITEM_CODE___VARIANT_OBJECT),
    /** Exact wire value VARIANT_SCALAR. */
    VARIANT_SCALAR(CONST.ENUM_ITEM_CODE___VARIANT_SCALAR),
    /** Exact wire value VARIANT_VALUE. */
    VARIANT_VALUE(CONST.ENUM_ITEM_CODE___VARIANT_VALUE),
    /** Exact wire value STRING. */
    STRING(CONST.ENUM_ITEM_CODE___STRING),
    /** Exact wire value URI. */
    URI(CONST.ENUM_ITEM_CODE___URI),
    /** Exact wire value INTEGER. */
    INTEGER(CONST.ENUM_ITEM_CODE___INTEGER),
    /** Exact wire value NUMBER. */
    NUMBER(CONST.ENUM_ITEM_CODE___NUMBER),
    /** Exact wire value BOOLEAN. */
    BOOLEAN(CONST.ENUM_ITEM_CODE___BOOLEAN),
    /** Exact wire value NULL. */
    NULL(CONST.ENUM_ITEM_CODE___NULL);

    /** Compile-time constants for exact schema wire codes. */
    public interface CONST {
        String ENUM_ITEM_CODE___UNKNOWN = "UNKNOWN";
        String ENUM_ITEM_CODE___VARIANT_OBJECT = "VARIANT_OBJECT";
        String ENUM_ITEM_CODE___VARIANT_SCALAR = "VARIANT_SCALAR";
        String ENUM_ITEM_CODE___VARIANT_VALUE = "VARIANT_VALUE";
        String ENUM_ITEM_CODE___STRING = "STRING";
        String ENUM_ITEM_CODE___URI = "URI";
        String ENUM_ITEM_CODE___INTEGER = "INTEGER";
        String ENUM_ITEM_CODE___NUMBER = "NUMBER";
        String ENUM_ITEM_CODE___BOOLEAN = "BOOLEAN";
        String ENUM_ITEM_CODE___NULL = "NULL";
    }

    private final String wireCode;

    /** @param aWireCode original typed schema code */
    AIngResolutionTerminalTypeNodeKind_1(String aWireCode) { wireCode = aWireCode; }

    /** @return the exact typed schema wire value */
    public String code() { return wireCode; }
}
