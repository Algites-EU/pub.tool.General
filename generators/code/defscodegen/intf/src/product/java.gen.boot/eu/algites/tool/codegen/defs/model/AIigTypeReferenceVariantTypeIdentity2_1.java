package eu.algites.tool.codegen.defs.model;

/**
 * Contract for TypeReferenceVariantTypeIdentity2.
 *
 * <p>Canonical identity: generators/code/defscodegen/intf/src/product/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd/schema/TypeReference/choice/choice/1#synthetic:synthetic_choice_variant_type; version: 1.</p>
 */
@eu.algites.lib.data.dataobject.AIaDataObject()
public non-sealed interface AIigTypeReferenceVariantTypeIdentity2_1 extends AIigTypeReference_1 {
    interface CONST {
        String SEMANTIC_FIELD_NAME___TYPE_IDENTITY = "TypeIdentity";
    }

    /**
     * Return the possible first XML QNames of this variant.
     * @return immutable set of expanded names without synthetic wrappers
     */
    public static java.util.Set<String> xmlFirstQNames() {
        return java.util.Set.of("{https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}type_identity");
    }


    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "type_identity")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "type_identity")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "type_identity", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(order = 0, presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false)
    /** @return Value of type_identity (required) */
    public AIigTypeIdentity_1 getTypeIdentity();
}
