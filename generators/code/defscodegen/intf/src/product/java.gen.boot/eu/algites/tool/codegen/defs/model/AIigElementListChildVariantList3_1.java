package eu.algites.tool.codegen.defs.model;

/**
 * Contract for ElementListChildVariantList3.
 *
 * <p>Canonical identity: generators/code/defscodegen/intf/src/product/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd/schema/ElementListChild/choice/choice/2#synthetic:synthetic_choice_variant_type; version: 1.</p>
 */
@eu.algites.lib.data.dataobject.AIaDataObject()
public non-sealed interface AIigElementListChildVariantList3_1 extends AIigElementListChild_1 {
    interface CONST {
        String SEMANTIC_FIELD_NAME___LIST = "List";
    }

    /**
     * Return the possible first XML QNames of this variant.
     * @return immutable set of expanded names without synthetic wrappers
     */
    public static java.util.Set<String> xmlFirstQNames() {
        return java.util.Set.of("{https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}List");
    }


    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "List")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "List")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "List", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(order = 0, presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false)
    /** @return Value of List (required) */
    public AIigCollectionNode_1 getList();
}
