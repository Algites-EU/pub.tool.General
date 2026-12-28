package eu.algites.tool.codegen.defs.model;

/**
 * Origin of a definition or name: native declaration, custom declaration, or synthetic creation
 *
 * <p>Canonical identity: eu.algites.tool.codegen.defs.model.canonical-model#/$defs/DefinitionOrigin; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/DefinitionOrigin; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/DefinitionOrigin; version: 1.</p>
 * <p>Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}DefinitionOrigin; version: 1.</p>
 */
public enum AIngDefinitionOrigin_1 implements eu.algites.lib.common.enums.AIiEnumItem<String> {
    /** Exact wire value NATIVE_DECLARATION. */
    NATIVE_DECLARATION(CONST.ENUM_ITEM_CODE___NATIVE_DECLARATION),
    /** Exact wire value CUSTOM_DECLARATION. */
    CUSTOM_DECLARATION(CONST.ENUM_ITEM_CODE___CUSTOM_DECLARATION),
    /** Exact wire value SYNTHETIC. */
    SYNTHETIC(CONST.ENUM_ITEM_CODE___SYNTHETIC);

    /** Compile-time constants for exact schema wire codes. */
    public interface CONST {
        String ENUM_ITEM_CODE___NATIVE_DECLARATION = "NATIVE_DECLARATION";
        String ENUM_ITEM_CODE___CUSTOM_DECLARATION = "CUSTOM_DECLARATION";
        String ENUM_ITEM_CODE___SYNTHETIC = "SYNTHETIC";
    }

    private final String wireCode;

    /** @param aWireCode original typed schema code */
    AIngDefinitionOrigin_1(String aWireCode) { wireCode = aWireCode; }

    /** @return the exact typed schema wire value */
    public String code() { return wireCode; }
}
