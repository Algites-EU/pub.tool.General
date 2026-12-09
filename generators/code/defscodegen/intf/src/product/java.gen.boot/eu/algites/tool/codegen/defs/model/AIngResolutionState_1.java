package eu.algites.tool.codegen.defs.model;

/**
 * Temporary resolution state on TYPE; only RESOLVED survives finalization
 *
 * <p>Canonical identity: eu.algites.tool.codegen.defs.model.canonical-model#/$defs/ResolutionState; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/ResolutionState; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/ResolutionState; version: 1.</p>
 * <p>Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}ResolutionState; version: 1.</p>
 */
public enum AIngResolutionState_1 implements eu.algites.lib.common.enums.AIiEnumItem<String> {
    /** Exact wire value RESOLVED. */
    RESOLVED(CONST.ENUM_ITEM_CODE___RESOLVED),
    /** Exact wire value REFERENCE. */
    REFERENCE(CONST.ENUM_ITEM_CODE___REFERENCE),
    /** Exact wire value UNDEFINED. */
    UNDEFINED(CONST.ENUM_ITEM_CODE___UNDEFINED);

    /** Compile-time constants for exact schema wire codes. */
    public interface CONST {
        String ENUM_ITEM_CODE___RESOLVED = "RESOLVED";
        String ENUM_ITEM_CODE___REFERENCE = "REFERENCE";
        String ENUM_ITEM_CODE___UNDEFINED = "UNDEFINED";
    }

    private final String wireCode;

    /** @param aWireCode original typed schema code */
    AIngResolutionState_1(String aWireCode) { wireCode = aWireCode; }

    /** @return the exact typed schema wire value */
    public String code() { return wireCode; }
}
