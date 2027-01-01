package eu.algites.tool.codegen.sdo.naming;

/**
 * New sdo naming profiles; other-domain roles forbidden.
 *
 * <p>Canonical identity: eu.algites.tool.codegen.sdo.naming.sdocodegen-naming-conventions; version: 1.</p>
 */
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.sdo.naming.sdocodegen-naming-conventions", schemaVersion = 1, schemaUrl = "https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.jsondef.schema.json")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.sdo.naming.sdocodegen-naming-conventions", schemaVersion = 1, schemaUrl = "https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.yamldef.schema.json")
@eu.algites.lib.data.dataobject.AIaDataObject(description = "New sdo naming profiles; other-domain roles forbidden.")
public interface AIigSdocodegenNamingConventions_1 extends eu.algites.lib.naming.convention.AIigCommonNamingConventions_1 {
    /** Canonical key IDs and field names for this DataObject. */
    interface CONST {
        /** Source identifier SdoCodegenNameConventions. */
        String FIELD_NAME___SDO_CODEGEN_NAME_CONVENTIONS = "SdoCodegenNameConventions";
    }

    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "SdoCodegenNameConventions")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "SdoCodegenNameConventions")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "SdoCodegenNameConventions", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 0, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = false)
    /** Value of schema field SdoCodegenNameConventions. Field is required; cardinality 1..1.
     * @return field value in its canonical representation
     */
    AIigSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1 getSdoCodegenNameConventions();

}
