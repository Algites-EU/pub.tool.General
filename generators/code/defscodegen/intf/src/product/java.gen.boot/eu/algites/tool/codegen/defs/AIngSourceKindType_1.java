package eu.algites.tool.codegen.defs;

/**
 * Selects the source-definition family handled by the frontend.
 *
 * <p>Canonical identity: eu.algites.tool.codegen.defs.input-profile#/$defs/SourceKindType; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/input-profile_1.jsondef.schema.json#/$defs/SourceKindType; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/input-profile_1.yamldef.schema.json#/$defs/SourceKindType; version: 1.</p>
 * <p>Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/input-profile_1.xsd}SourceKindType; version: 1.</p>
 */
public enum AIngSourceKindType_1 implements eu.algites.lib.common.enums.AIiEnumItem<String> {
    /** Selects the yamldefs option in the corresponding enumeration. Exact wire value yamldefs. */
    YAMLDEFS(CONST.ENUM_ITEM_CODE___YAMLDEFS),
    /** Selects the jsondefs option in the corresponding enumeration. Exact wire value jsondefs. */
    JSONDEFS(CONST.ENUM_ITEM_CODE___JSONDEFS),
    /** Selects the xmldefs option in the corresponding enumeration. Exact wire value xmldefs. */
    XMLDEFS(CONST.ENUM_ITEM_CODE___XMLDEFS);

    /** Compile-time constants for exact schema wire codes. */
    public interface CONST {
        /** Selects the yamldefs option in the corresponding enumeration. */
        String ENUM_ITEM_CODE___YAMLDEFS = "yamldefs";
        /** Selects the jsondefs option in the corresponding enumeration. */
        String ENUM_ITEM_CODE___JSONDEFS = "jsondefs";
        /** Selects the xmldefs option in the corresponding enumeration. */
        String ENUM_ITEM_CODE___XMLDEFS = "xmldefs";
    }

    private final String wireCode;

    /** @param aWireCode original typed schema code */
    AIngSourceKindType_1(String aWireCode) { wireCode = aWireCode; }

    /** @return the exact typed schema wire value */
    public String code() { return wireCode; }
}
