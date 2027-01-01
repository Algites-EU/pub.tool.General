package eu.algites.tool.codegen.common.naming;

/**
 * Contract for DataObjectNamingConventionsPropertyNameConventions.
 *
 * <p>Canonical identity: generators/code/common/src/product/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd/schema/DataObjectNamingConventions/complexContent/extension/sequence/sequence/0/sequence/sequence/0#synthetic:synthetic_property_type; version: 1.</p>
 */
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "generators/code/common/src/product/jsondefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.jsondef.schema.json#/properties/GeneratedDataObjectMethodNameConventions/properties/NameConventions#synthetic:synthetic_property_type", schemaVersion = 1)
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "generators/code/common/src/product/yamldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.yamldef.schema.json#/properties/GeneratedDataObjectMethodNameConventions/properties/NameConventions#synthetic:synthetic_property_type", schemaVersion = 1)
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "", namespaceLocalName = "generators/code/common/src/product/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd/schema/DataObjectNamingConventions/complexContent/extension/sequence/sequence/0/sequence/sequence/0#synthetic:synthetic_property_type")
@eu.algites.lib.data.dataobject.AIaDataObject(description = "DataObjectNamingConventionsPropertyNameConventions")
public interface AIigDataObjectNamingConventionsPropertyNameConventions_1 extends eu.algites.lib.data.dataobject.AIiDataObject {
    /** Canonical key IDs and field names for this DataObject. */
    interface CONST {
        /** Source identifier NameConvention. */
        String FIELD_NAME___NAME_CONVENTION = "NameConvention";
    }

    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "NameConvention")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "NameConvention")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "NameConvention", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 0, minItemCount = 0, maxItemCount = -1)
    /** Value of schema field NameConvention. Field is optional; cardinality 0..-1.
     * @return field value in its canonical representation
     */
    eu.algites.lib.common.list.AIiMultiMappedList<? extends AIigGeneratedDataObjectMethodNameConvention_1> getNameConventionList();

}
