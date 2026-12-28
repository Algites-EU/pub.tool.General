package eu.algites.tool.codegen.defs.model;

/**
 * Seven canonical kinds
 *
 * <p>Canonical identity: eu.algites.tool.codegen.defs.model.canonical-model#/$defs/StructureKind; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/StructureKind; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/StructureKind; version: 1.</p>
 * <p>Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}StructureKind; version: 1.</p>
 */
public enum AIngStructureKind_1 implements eu.algites.lib.common.enums.AIiEnumItem<String> {
    /** Exact wire value TYPE. */
    TYPE(CONST.ENUM_ITEM_CODE___TYPE),
    /** Exact wire value ELEMENTLIST. */
    ELEMENTLIST(CONST.ENUM_ITEM_CODE___ELEMENTLIST),
    /** Exact wire value ELEMENT. */
    ELEMENT(CONST.ENUM_ITEM_CODE___ELEMENT),
    /** Exact wire value COLLECTION. */
    COLLECTION(CONST.ENUM_ITEM_CODE___COLLECTION),
    /** Exact wire value MAP. */
    MAP(CONST.ENUM_ITEM_CODE___MAP),
    /** Exact wire value SCALAR. */
    SCALAR(CONST.ENUM_ITEM_CODE___SCALAR),
    /** Exact wire value ENUM. */
    ENUM(CONST.ENUM_ITEM_CODE___ENUM);

    /** Compile-time constants for exact schema wire codes. */
    public interface CONST {
        String ENUM_ITEM_CODE___TYPE = "TYPE";
        String ENUM_ITEM_CODE___ELEMENTLIST = "ELEMENTLIST";
        String ENUM_ITEM_CODE___ELEMENT = "ELEMENT";
        String ENUM_ITEM_CODE___COLLECTION = "COLLECTION";
        String ENUM_ITEM_CODE___MAP = "MAP";
        String ENUM_ITEM_CODE___SCALAR = "SCALAR";
        String ENUM_ITEM_CODE___ENUM = "ENUM";
    }

    private final String wireCode;

    /** @param aWireCode original typed schema code */
    AIngStructureKind_1(String aWireCode) { wireCode = aWireCode; }

    /** @return the exact typed schema wire value */
    public String code() { return wireCode; }
}
