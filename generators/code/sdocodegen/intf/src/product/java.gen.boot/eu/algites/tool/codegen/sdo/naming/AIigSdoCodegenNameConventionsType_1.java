package eu.algites.tool.codegen.sdo.naming;

/**
 * Contract for SdoCodegenNameConventionsType.
 *
 * <p>Canonical identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.xsd}SdoCodegenNameConventionsType; version: 1.</p>
 */
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.xsd", namespaceLocalName = "SdoCodegenNameConventionsType")
@eu.algites.lib.data.dataobject.AIaDataObject(description = "SdoCodegenNameConventionsType")
public interface AIigSdoCodegenNameConventionsType_1 extends eu.algites.lib.naming.convention.AIigCommonNamingConventions_1 {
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
    AIigSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1 getSdoCodegenNameConventions();

}
