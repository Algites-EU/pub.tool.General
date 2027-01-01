package eu.algites.tool.codegen.common.naming;

/**
 * Contract for CommonCodegenNameConventionsType.
 *
 * <p>Canonical identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd}CommonCodegenNameConventionsType; version: 1.</p>
 */
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd", namespaceLocalName = "CommonCodegenNameConventionsType")
@eu.algites.lib.data.dataobject.AIaDataObject(description = "CommonCodegenNameConventionsType")
public interface AIigCommonCodegenNameConventionsType_1 extends eu.algites.lib.naming.convention.AIigCommonNamingConventions_1 {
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
    AIigCommonCodegenNameConventionsTypePropertyCommonCodegenNameConventions_1 getCommonCodegenNameConventions();

}
