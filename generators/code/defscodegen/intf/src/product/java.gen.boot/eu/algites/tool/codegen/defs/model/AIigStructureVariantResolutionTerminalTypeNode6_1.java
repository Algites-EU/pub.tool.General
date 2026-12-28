package eu.algites.tool.codegen.defs.model;

/**
 * Contract for StructureVariantResolutionTerminalTypeNode6.
 *
 * <p>Canonical identity: generators/code/defscodegen/intf/src/product/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd/schema/Structure/choice/choice/5#synthetic:synthetic_choice_variant_type; version: 1.</p>
 * @param field1 Schema field ResolutionTerminalTypeNode
 */
public record AIigStructureVariantResolutionTerminalTypeNode6_1(AIigResolutionTerminalTypeNode_1 field1) implements AIigStructure_1 {
    /**
     * Return the possible first XML QNames of this variant.
     * @return immutable set of expanded names without synthetic wrappers
     */
    public static java.util.Set<String> xmlFirstQNames() {
        return java.util.Set.of("{https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}ResolutionTerminalTypeNode");
    }

    /** Validate required fields on construction. */
    public AIigStructureVariantResolutionTerminalTypeNode6_1 {
        java.util.Objects.requireNonNull(field1, "ResolutionTerminalTypeNode");
    }

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "ResolutionTerminalTypeNode", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "ResolutionTerminalTypeNode", order = 0, presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false)
    /** @return Value of ResolutionTerminalTypeNode (required) */
    public AIigResolutionTerminalTypeNode_1 getResolutionTerminalTypeNode() { return field1; }
}
