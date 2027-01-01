package eu.algites.tool.codegen.defs.model;

/**
 * Contract for TypeContentVariantReference2.
 *
 * <p>Canonical identity: generators/code/defscodegen/intf/src/product/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd/schema/TypeContent/choice/choice/1#synthetic:synthetic_choice_variant_type; version: 1.</p>
 */
@eu.algites.lib.data.dataobject.AIaDataObject()
public non-sealed interface AIigTypeContentVariantReference2_1 extends AIigTypeContent_1 {
    interface CONST {
        String SEMANTIC_FIELD_NAME___REFERENCE = "Reference";
    }

    /**
     * Return the possible first XML QNames of this variant.
     * @return immutable set of expanded names without synthetic wrappers
     */
    public static java.util.Set<String> xmlFirstQNames() {
        return java.util.Set.of("{https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}reference");
    }


    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "reference")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "reference")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "reference", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(order = 0, presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false)
    /** @return Value of reference (required) */
    public AIigTypeReference_1 getReference();
}
