package eu.algites.tool.codegen.common.naming;

/**
 * Contract for CommonCodegenNameConventionsTypePropertyCommonCodegenNameConventions.
 *
 * <p>Canonical identity: generators/code/common/src/product/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd/schema/CommonCodegenNameConventionsType/complexContent/extension/sequence/sequence/0#synthetic:synthetic_property_type; version: 1.</p>
 */
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "", namespaceLocalName = "generators/code/common/src/product/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd/schema/CommonCodegenNameConventionsType/complexContent/extension/sequence/sequence/0#synthetic:synthetic_property_type")
@eu.algites.lib.data.dataobject.AIaDataObject(description = "CommonCodegenNameConventionsTypePropertyCommonCodegenNameConventions")
public interface AIigCommonCodegenNameConventionsTypePropertyCommonCodegenNameConventions_1 extends eu.algites.lib.data.dataobject.AIiDataObject {
    /** Canonical key IDs and field names for this DataObject. */
    interface CONST {
        /** Source identifier NameConventions. */
        String FIELD_NAME___NAME_CONVENTIONS = "NameConventions";
        /** Source identifier UniqueProfileIds. */
        String KEY_ID___UNIQUE_PROFILE_IDS = "UniqueProfileIds";
        /** Source identifier name. */
        String FIELD_NAME___NAME = "name";
    }

    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "NameConventions")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "NameConventions")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "NameConventions", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectListKeyDefinition(name = CONST.KEY_ID___UNIQUE_PROFILE_IDS, selector = "NameConvention", fields = {CONST.FIELD_NAME___NAME}, required = true)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 0, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = false)
    /** Value of schema field NameConventions. Field is required; cardinality 1..1.
     * @return field value in its canonical representation
     */
    AIigCommonCodegenNameConventionsTypePropertyNameConventions_1 getNameConventions();

}
