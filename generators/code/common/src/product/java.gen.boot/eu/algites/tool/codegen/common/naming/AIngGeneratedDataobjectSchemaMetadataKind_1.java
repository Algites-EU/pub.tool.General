package eu.algites.tool.codegen.common.naming;

/**
 * Six schema-header and instance-document metadata field-name roles for Defs and SDO code generation. Method names are modeled separately.
 *
 * <p>Canonical identity: eu.algites.tool.codegen.common.naming.generated-dataobject-schema-metadata-kind; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/common/naming/generated-dataobject-schema-metadata-kind_1.jsondef.schema.json; version: 1.</p>
 * <p>Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/common/naming/generated-dataobject-schema-metadata-kind_1.yamldef.schema.json; version: 1.</p>
 * <p>Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/generated-dataobject-schema-metadata-kind_1.xsd}GeneratedDataobjectSchemaMetadataKind; version: 1.</p>
 */
public enum AIngGeneratedDataobjectSchemaMetadataKind_1 implements eu.algites.lib.common.enums.AIiEnumItem<String> {
    /** Exact wire value schema_source_schema_url. */
    SCHEMA_SOURCE_SCHEMA_URL(CONST.ENUM_ITEM_CODE___SCHEMA_SOURCE_SCHEMA_URL),
    /** Exact wire value schema_source_schema_identifier. */
    SCHEMA_SOURCE_SCHEMA_IDENTIFIER(CONST.ENUM_ITEM_CODE___SCHEMA_SOURCE_SCHEMA_IDENTIFIER),
    /** Exact wire value schema_source_schema_version. */
    SCHEMA_SOURCE_SCHEMA_VERSION(CONST.ENUM_ITEM_CODE___SCHEMA_SOURCE_SCHEMA_VERSION),
    /** Exact wire value data_source_schema_url. */
    DATA_SOURCE_SCHEMA_URL(CONST.ENUM_ITEM_CODE___DATA_SOURCE_SCHEMA_URL),
    /** Exact wire value data_source_schema_identifier. */
    DATA_SOURCE_SCHEMA_IDENTIFIER(CONST.ENUM_ITEM_CODE___DATA_SOURCE_SCHEMA_IDENTIFIER),
    /** Exact wire value data_source_schema_version. */
    DATA_SOURCE_SCHEMA_VERSION(CONST.ENUM_ITEM_CODE___DATA_SOURCE_SCHEMA_VERSION);

    /** Compile-time constants for exact schema wire codes. */
    public interface CONST {
        String ENUM_ITEM_CODE___SCHEMA_SOURCE_SCHEMA_URL = "schema_source_schema_url";
        String ENUM_ITEM_CODE___SCHEMA_SOURCE_SCHEMA_IDENTIFIER = "schema_source_schema_identifier";
        String ENUM_ITEM_CODE___SCHEMA_SOURCE_SCHEMA_VERSION = "schema_source_schema_version";
        String ENUM_ITEM_CODE___DATA_SOURCE_SCHEMA_URL = "data_source_schema_url";
        String ENUM_ITEM_CODE___DATA_SOURCE_SCHEMA_IDENTIFIER = "data_source_schema_identifier";
        String ENUM_ITEM_CODE___DATA_SOURCE_SCHEMA_VERSION = "data_source_schema_version";
    }

    private final String wireCode;

    /** @param aWireCode original typed schema code */
    AIngGeneratedDataobjectSchemaMetadataKind_1(String aWireCode) { wireCode = aWireCode; }

    /** @return the exact typed schema wire value */
    public String code() { return wireCode; }
}
