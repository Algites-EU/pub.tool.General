package eu.algites.tool.codegen.defs.model;

/**
 * Group compositor; ALL is ordered for canonical traversal
 *
 * <p>Canonical identity: eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Composition; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/Composition; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/Composition; version: 1.</p>
 * <p>Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}Composition; version: 1.</p>
 */
public enum AIngComposition_1 implements eu.algites.lib.common.enums.AIiEnumItem<String> {
    /** Exact wire value SEQUENCE. */
    SEQUENCE(CONST.ENUM_ITEM_CODE___SEQUENCE),
    /** Exact wire value ALL. */
    ALL(CONST.ENUM_ITEM_CODE___ALL),
    /** Exact wire value CHOICE. */
    CHOICE(CONST.ENUM_ITEM_CODE___CHOICE);

    /** Compile-time constants for exact schema wire codes. */
    public interface CONST {
        String ENUM_ITEM_CODE___SEQUENCE = "SEQUENCE";
        String ENUM_ITEM_CODE___ALL = "ALL";
        String ENUM_ITEM_CODE___CHOICE = "CHOICE";
    }

    private final String wireCode;

    /** @param aWireCode original typed schema code */
    AIngComposition_1(String aWireCode) { wireCode = aWireCode; }

    /** @return the exact typed schema wire value */
    public String code() { return wireCode; }
}
