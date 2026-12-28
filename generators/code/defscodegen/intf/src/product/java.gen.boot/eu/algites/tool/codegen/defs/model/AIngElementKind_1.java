package eu.algites.tool.codegen.defs.model;

/**
 * Serialized field with a wire name (REFERENCED) or inline, unnamed structural group (EMBEDDED); independent of DefinitionOrigin.
 *
 * <p>Canonical identity: eu.algites.tool.codegen.defs.model.canonical-model#/$defs/ElementKind; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/ElementKind; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/ElementKind; version: 1.</p>
 * <p>Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}ElementKind; version: 1.</p>
 */
public enum AIngElementKind_1 implements eu.algites.lib.common.enums.AIiEnumItem<String> {
    /** Exact wire value REFERENCED. */
    REFERENCED(CONST.ENUM_ITEM_CODE___REFERENCED),
    /** Exact wire value EMBEDDED. */
    EMBEDDED(CONST.ENUM_ITEM_CODE___EMBEDDED);

    /** Compile-time constants for exact schema wire codes. */
    public interface CONST {
        String ENUM_ITEM_CODE___REFERENCED = "REFERENCED";
        String ENUM_ITEM_CODE___EMBEDDED = "EMBEDDED";
    }

    private final String wireCode;

    /** @param aWireCode original typed schema code */
    AIngElementKind_1(String aWireCode) { wireCode = aWireCode; }

    /** @return the exact typed schema wire value */
    public String code() { return wireCode; }
}
