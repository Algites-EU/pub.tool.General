package eu.algites.tool.codegen.defs.model;

/**
 * Contract for XmlWireNameValueKind.
 *
 * <p>Canonical identity: generators/code/defscodegen/intf/src/product/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/XmlWireName/properties/value_kind#synthetic:synthetic_inline_enum_type; version: 1.</p>
 * <p>Equivalent schema identity: generators/code/defscodegen/intf/src/product/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd/schema/XmlWireName/sequence/sequence/2#synthetic:synthetic_inline_enum_type; version: 1.</p>
 * <p>Equivalent schema identity: generators/code/defscodegen/intf/src/product/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/XmlWireName/properties/value_kind#synthetic:synthetic_inline_enum_type; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/XmlWireName/properties/value_kind; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/XmlWireName/properties/value_kind; version: 1.</p>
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
