package eu.algites.tool.codegen.common.naming;

/**
 * New common naming profiles; other-domain roles forbidden.
 *
 * <p>Canonical identity: eu.algites.tool.codegen.common.naming.codegen-common-naming-conventions; version: 1.</p>
 */
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.common.naming.codegen-common-naming-conventions", schemaVersion = 1, schemaUrl = "https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.jsondef.schema.json")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.common.naming.codegen-common-naming-conventions", schemaVersion = 1, schemaUrl = "https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.yamldef.schema.json")
@eu.algites.lib.data.dataobject.AIaDataObject(description = "New common naming profiles; other-domain roles forbidden.")
public interface AIigCodegenCommonNamingConventions_1 extends eu.algites.lib.naming.convention.AIigCommonNamingConventions_1 {
    /** Canonical key IDs and field names for this DataObject. */
    interface CONST {
        /** Source identifier CommonCodegenNameConventions. */
        String FIELD_NAME___COMMON_CODEGEN_NAME_CONVENTIONS = "CommonCodegenNameConventions";
    }

    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "CommonCodegenNameConventions")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "CommonCodegenNameConventions")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "CommonCodegenNameConventions", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 0, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = false)
    /** Value of schema field CommonCodegenNameConventions. Field is required; cardinality 1..1.
     * @return field value in its canonical representation
     */
    AIigCodegenCommonNamingConventionsPropertyCommonCodegenNameConventions_1 getCommonCodegenNameConventions();

}
