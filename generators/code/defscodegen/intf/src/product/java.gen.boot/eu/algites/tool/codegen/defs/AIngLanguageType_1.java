package eu.algites.tool.codegen.defs;

/**
 * One supported output programming language.
 *
 * <p>Canonical identity: eu.algites.tool.codegen.defs.schema-field-bindings#/$defs/LanguageType; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/schema-field-bindings_1.jsondef.schema.json#/$defs/LanguageType; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/schema-field-bindings_1.yamldef.schema.json#/$defs/LanguageType; version: 1.</p>
 * <p>Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/schema-field-bindings_1.xsd}LanguageType; version: 1.</p>
 */
public enum AIngLanguageType_1 implements eu.algites.lib.common.enums.AIiEnumItem<String> {
    /** Selects the java option in the corresponding enumeration. Exact wire value java. */
    JAVA(CONST.ENUM_ITEM_CODE___JAVA),
    /** Selects the python option in the corresponding enumeration. Exact wire value python. */
    PYTHON(CONST.ENUM_ITEM_CODE___PYTHON);

    /** Compile-time constants for exact schema wire codes. */
    public interface CONST {
        /** Selects the java option in the corresponding enumeration. */
        String ENUM_ITEM_CODE___JAVA = "java";
        /** Selects the python option in the corresponding enumeration. */
        String ENUM_ITEM_CODE___PYTHON = "python";
    }

    private final String wireCode;

    /** @param aWireCode original typed schema code */
    AIngLanguageType_1(String aWireCode) { wireCode = aWireCode; }

    /** @return the exact typed schema wire value */
    public String code() { return wireCode; }
}
