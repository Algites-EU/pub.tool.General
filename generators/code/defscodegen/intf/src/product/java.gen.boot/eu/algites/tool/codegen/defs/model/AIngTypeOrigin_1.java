package eu.algites.tool.codegen.defs.model;

/**
 * Declared or synthesized during schema loading
 *
 * <p>Canonical identity: eu.algites.tool.codegen.defs.model.canonical-model#/$defs/TypeOrigin; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/TypeOrigin; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/TypeOrigin; version: 1.</p>
 * <p>Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}TypeOrigin; version: 1.</p>
 */
public enum AIngTypeOrigin_1 implements eu.algites.lib.common.enums.AIiEnumItem<String> {
    /** Exact wire value DECLARED. */
    DECLARED(CONST.ENUM_ITEM_CODE___DECLARED),
    /** Exact wire value SYNTHETIC. */
    SYNTHETIC(CONST.ENUM_ITEM_CODE___SYNTHETIC);

    /** Compile-time constants for exact schema wire codes. */
    public interface CONST {
        String ENUM_ITEM_CODE___DECLARED = "DECLARED";
        String ENUM_ITEM_CODE___SYNTHETIC = "SYNTHETIC";
    }

    private final String wireCode;

    /** @param aWireCode original typed schema code */
    AIngTypeOrigin_1(String aWireCode) { wireCode = aWireCode; }

    /** @return the exact typed schema wire value */
    public String code() { return wireCode; }
}
