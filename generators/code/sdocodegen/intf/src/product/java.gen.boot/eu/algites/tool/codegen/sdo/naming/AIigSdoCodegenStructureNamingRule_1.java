package eu.algites.tool.codegen.sdo.naming;

/**
 * Contract for SdoCodegenStructureNamingRule.
 *
 * <p>Canonical identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.xsd}SdoCodegenStructureNamingRule; version: 1.</p>
 */
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.sdo.naming.sdocodegen-naming-conventions#/$defs/SdoCodegenStructureNamingRule", schemaVersion = 1)
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.sdo.naming.sdocodegen-naming-conventions#/$defs/SdoCodegenStructureNamingRule", schemaVersion = 1)
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.xsd", namespaceLocalName = "SdoCodegenStructureNamingRule")
@eu.algites.lib.data.dataobject.AIaDataObject(description = "SdoCodegenStructureNamingRule")
public interface AIigSdoCodegenStructureNamingRule_1 extends eu.algites.lib.data.dataobject.AIiDataObject {
    /** Canonical key IDs and field names for this DataObject. */
    interface CONST {
        /** Source identifier Value. */
        String FIELD_NAME___VALUE = "Value";
        /** Source identifier StructuralRoleId. */
        String FIELD_NAME___STRUCTURAL_ROLE_ID = "StructuralRoleId";
    }

    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "Value")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "Value")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "Value", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 0, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = true)
    /** Value of schema field Value. Field is required; cardinality 1..1.
     * @return field value in its canonical representation
     */
    String getValue();

    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "StructuralRoleId")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "StructuralRoleId")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "StructuralRoleId", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ATTRIBUTE)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 1, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = false)
    /** Value of schema field StructuralRoleId. Field is required; cardinality 1..1.
     * @return field value in its canonical representation
     */
    AIngSdocodegenStructureKind_1 getStructuralRoleId();

}
