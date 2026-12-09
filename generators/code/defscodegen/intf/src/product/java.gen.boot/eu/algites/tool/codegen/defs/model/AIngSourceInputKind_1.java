package eu.algites.tool.codegen.defs.model;

/**
 * Schema language provenance
 *
 * <p>Canonical identity: eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceInputKind; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/SourceInputKind; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/SourceInputKind; version: 1.</p>
 * <p>Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}SourceInputKind; version: 1.</p>
 */
public enum AIngSourceInputKind_1 implements eu.algites.lib.common.enums.AIiEnumItem<String> {
    /** Exact wire value XMLDEFS. */
    XMLDEFS(CONST.ENUM_ITEM_CODE___XMLDEFS),
    /** Exact wire value YAMLDEFS. */
    YAMLDEFS(CONST.ENUM_ITEM_CODE___YAMLDEFS),
    /** Exact wire value JSONDEFS. */
    JSONDEFS(CONST.ENUM_ITEM_CODE___JSONDEFS);

    /** Compile-time constants for exact schema wire codes. */
    public interface CONST {
        String ENUM_ITEM_CODE___XMLDEFS = "XMLDEFS";
        String ENUM_ITEM_CODE___YAMLDEFS = "YAMLDEFS";
        String ENUM_ITEM_CODE___JSONDEFS = "JSONDEFS";
    }

    private final String wireCode;

    /** @param aWireCode original typed schema code */
    AIngSourceInputKind_1(String aWireCode) { wireCode = aWireCode; }

    /** @return the exact typed schema wire value */
    public String code() { return wireCode; }
}
