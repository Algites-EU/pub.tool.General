package eu.algites.tool.codegen.defs.model;

/**
 * XML node kind
 *
 * <p>Canonical identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/XmlWireNameValueKind; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/XmlWireNameValueKind; version: 1.</p>
 */
public enum AIngXmlWireNameValueKind_1 implements eu.algites.lib.common.enums.AIiEnumItem<String> {
    /** Exact wire value ELEMENT. */
    ELEMENT(CONST.ENUM_ITEM_CODE___ELEMENT),
    /** Exact wire value ATTRIBUTE. */
    ATTRIBUTE(CONST.ENUM_ITEM_CODE___ATTRIBUTE);

    /** Compile-time constants for exact schema wire codes. */
    public interface CONST {
        String ENUM_ITEM_CODE___ELEMENT = "ELEMENT";
        String ENUM_ITEM_CODE___ATTRIBUTE = "ATTRIBUTE";
    }

    private final String wireCode;

    /** @param aWireCode original typed schema code */
    AIngXmlWireNameValueKind_1(String aWireCode) { wireCode = aWireCode; }

    /** @return the exact typed schema wire value */
    public String code() { return wireCode; }
}
