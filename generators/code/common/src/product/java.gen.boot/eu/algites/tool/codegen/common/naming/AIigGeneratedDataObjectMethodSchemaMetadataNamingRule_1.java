package eu.algites.tool.codegen.common.naming;

/**
 * Contract for GeneratedDataObjectMethodSchemaMetadataNamingRule.
 *
 * <p>Canonical identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd}GeneratedDataObjectMethodSchemaMetadataNamingRule; version: 1.</p>
 */
@eu.algites.lib.data.dataobject.jsondefs.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.common.naming.data-object-naming-conventions#/$defs/GeneratedDataObjectMethodSchemaMetadataNamingRule", schemaVersion = 1)
@eu.algites.lib.data.dataobject.yamldefs.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.common.naming.data-object-naming-conventions#/$defs/GeneratedDataObjectMethodSchemaMetadataNamingRule", schemaVersion = 1)
@eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd", namespaceLocalName = "GeneratedDataObjectMethodSchemaMetadataNamingRule")
@eu.algites.lib.data.dataobject.AIaDataObject(description = "GeneratedDataObjectMethodSchemaMetadataNamingRule")
public interface AIigGeneratedDataObjectMethodSchemaMetadataNamingRule_1 extends eu.algites.lib.data.dataobject.AIiDataObject {
    /** Canonical key IDs and field names for this DataObject. */
    interface CONST {
        /** Source identifier Value. */
        String FIELD_NAME___VALUE = "Value";
        /** Source identifier kind. */
        String FIELD_NAME___KIND = "kind";
    }

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "Value", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "Value", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 0, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = true)
    /** Value of schema field Value. Field is required; cardinality 1..1.
     * @return field value in its canonical representation
     */
    String getValue();

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "kind", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ATTRIBUTE)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "kind", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 1, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = false)
    /** Value of schema field kind. Field is required; cardinality 1..1.
     * @return field value in its canonical representation
     */
    AIngGeneratedDataobjectSchemaMetadataKind_1 getKind();

}
