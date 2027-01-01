package eu.algites.tool.codegen.defs.model;

/**
 * Contract for StructureVariantResolutionTerminalTypeNode6.
 *
 * <p>Canonical identity: generators/code/defscodegen/intf/src/product/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd/schema/Structure/choice/choice/5#synthetic:synthetic_choice_variant_type; version: 1.</p>
 */
@eu.algites.lib.data.dataobject.AIaDataObject()
public non-sealed interface AIigStructureVariantResolutionTerminalTypeNode6_1 extends AIigStructure_1 {
    interface CONST {
        String SEMANTIC_FIELD_NAME___RESOLUTION_TERMINAL_TYPE_NODE = "ResolutionTerminalTypeNode";
    }

    /**
     * Return the possible first XML QNames of this variant.
     * @return immutable set of expanded names without synthetic wrappers
     */
    public static java.util.Set<String> xmlFirstQNames() {
        return java.util.Set.of("{https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}ResolutionTerminalTypeNode");
    }


    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "ResolutionTerminalTypeNode")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "ResolutionTerminalTypeNode")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "ResolutionTerminalTypeNode", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(order = 0, presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false)
    /** @return Value of ResolutionTerminalTypeNode (required) */
    public AIigResolutionTerminalTypeNode_1 getResolutionTerminalTypeNode();
}
