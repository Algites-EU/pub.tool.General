package eu.algites.tool.codegen.common.naming;

/**
 * Contract for CommonCodegenNameConventionPropertySchemaMetadataNaming.
 *
 * <p>Canonical identity: generators/code/common/src/product/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd/schema/CommonCodegenNameConvention/sequence/sequence/2#synthetic:synthetic_property_type; version: 1.</p>
 */
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "generators/code/common/src/product/jsondefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.jsondef.schema.json#/$defs/CommonCodegenNameConvention/properties/SchemaMetadataNaming#synthetic:synthetic_property_type", schemaVersion = 1)
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "generators/code/common/src/product/yamldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.yamldef.schema.json#/$defs/CommonCodegenNameConvention/properties/SchemaMetadataNaming#synthetic:synthetic_property_type", schemaVersion = 1)
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "", namespaceLocalName = "generators/code/common/src/product/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd/schema/CommonCodegenNameConvention/sequence/sequence/2#synthetic:synthetic_property_type")
@eu.algites.lib.data.dataobject.AIaDataObject(description = "CommonCodegenNameConventionPropertySchemaMetadataNaming")
public interface AIigCommonCodegenNameConventionPropertySchemaMetadataNaming_1 extends eu.algites.lib.data.dataobject.AIiDataObject {
    /** Canonical key IDs and field names for this DataObject. */
    interface CONST {
        /** Source identifier Rule. */
        String FIELD_NAME___RULE = "Rule";
    }

    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "Rule")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "Rule")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "Rule", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 0, minItemCount = 0, maxItemCount = -1)
    /** Value of schema field Rule. Field is optional; cardinality 0..-1.
     * @return field value in its canonical representation
     */
    eu.algites.lib.common.list.AIiBoundedList<? extends AIigCommonCodegenSchemaMetadataNamingRule_1> getRuleList();

}
