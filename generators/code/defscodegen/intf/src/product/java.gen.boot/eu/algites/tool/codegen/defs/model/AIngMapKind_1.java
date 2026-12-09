package eu.algites.tool.codegen.defs.model;

/**
 * Map participation and property-map policy
 *
 * <p>Canonical identity: eu.algites.tool.codegen.defs.model.canonical-model#/$defs/MapKind; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/MapKind; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/MapKind; version: 1.</p>
 * <p>Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}MapKind; version: 1.</p>
 */
public enum AIngMapKind_1 implements eu.algites.lib.common.enums.AIiEnumItem<String> {
    /** Exact wire value COMMON_MAP. */
    COMMON_MAP(CONST.ENUM_ITEM_CODE___COMMON_MAP),
    /** Exact wire value INTEGRATED_PROPERTY_MAP. */
    INTEGRATED_PROPERTY_MAP(CONST.ENUM_ITEM_CODE___INTEGRATED_PROPERTY_MAP);

    /** Compile-time constants for exact schema wire codes. */
    public interface CONST {
        String ENUM_ITEM_CODE___COMMON_MAP = "COMMON_MAP";
        String ENUM_ITEM_CODE___INTEGRATED_PROPERTY_MAP = "INTEGRATED_PROPERTY_MAP";
    }

    private final String wireCode;

    /** @param aWireCode original typed schema code */
    AIngMapKind_1(String aWireCode) { wireCode = aWireCode; }

    /** @return the exact typed schema wire value */
    public String code() { return wireCode; }
}
