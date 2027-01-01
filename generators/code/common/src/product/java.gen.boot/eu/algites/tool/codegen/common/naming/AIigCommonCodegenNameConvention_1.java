package eu.algites.tool.codegen.common.naming;

/**
 * Contract for CommonCodegenNameConvention.
 *
 * <p>Canonical identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd}CommonCodegenNameConvention; version: 1.</p>
 */
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.common.naming.codegen-common-naming-conventions#/$defs/CommonCodegenNameConvention", schemaVersion = 1)
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.common.naming.codegen-common-naming-conventions#/$defs/CommonCodegenNameConvention", schemaVersion = 1)
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd", namespaceLocalName = "CommonCodegenNameConvention")
@eu.algites.lib.data.dataobject.AIaDataObject(description = "CommonCodegenNameConvention")
public interface AIigCommonCodegenNameConvention_1 extends eu.algites.lib.data.dataobject.AIiDataObject {
    /** Canonical key IDs and field names for this DataObject. */
    interface CONST {
        /** Source identifier StructureNaming. */
        String FIELD_NAME___STRUCTURE_NAMING = "StructureNaming";
        /** Source identifier IndexesStartingFrom. */
        String FIELD_NAME___INDEXES_STARTING_FROM = "IndexesStartingFrom";
        /** Source identifier SchemaMetadataNaming. */
        String FIELD_NAME___SCHEMA_METADATA_NAMING = "SchemaMetadataNaming";
        /** Source identifier name. */
        String FIELD_NAME___NAME = "name";
        /** Source identifier UniqueStructureRoles. */
        String KEY_ID___UNIQUE_STRUCTURE_ROLES = "UniqueStructureRoles";
        /** Source identifier StructuralRoleId. */
        String FIELD_NAME___STRUCTURAL_ROLE_ID = "StructuralRoleId";
    }

    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "StructureNaming")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "StructureNaming")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "StructureNaming", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectListKeyDefinition(name = CONST.KEY_ID___UNIQUE_STRUCTURE_ROLES, selector = "Rule", fields = {CONST.FIELD_NAME___STRUCTURAL_ROLE_ID}, required = true)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 0, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = false)
    /** Value of schema field StructureNaming. Field is required; cardinality 1..1.
     * @return field value in its canonical representation
     */
    AIigCommonCodegenNameConventionPropertyStructureNaming_1 getStructureNaming();

    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "IndexesStartingFrom")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "IndexesStartingFrom")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "IndexesStartingFrom", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 1, minItemCount = 0, maxItemCount = 1, isEmptyAllowed = false)
    /** Value of schema field IndexesStartingFrom. Field is optional; cardinality 0..1.
     * @return field value in its canonical representation
     */
    Long getIndexesStartingFrom();

    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "SchemaMetadataNaming")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "SchemaMetadataNaming")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "SchemaMetadataNaming", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 2, minItemCount = 0, maxItemCount = 1, isEmptyAllowed = false)
    /** Value of schema field SchemaMetadataNaming. Field is optional; cardinality 0..1.
     * @return field value in its canonical representation
     */
    AIigCommonCodegenNameConventionPropertySchemaMetadataNaming_1 getSchemaMetadataNaming();

    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "name")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "name")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "name", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ATTRIBUTE)
    @eu.algites.lib.data.dataobject.AIaDataObjectFieldStringConstraints(minLength = 1)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 3, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = true)
    /** Value of schema field name. Field is required; cardinality 1..1.
     * @return field value in its canonical representation
     */
    String getName();

}
