package eu.algites.tool.codegen.common.naming.impl.intf;

/** Generated mutable contract derived from AIigGeneratedDataObjectMethodNameConventionPropertySchemaMetadataNaming_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "GeneratedDataObjectMethodNameConventionPropertySchemaMetadataNaming", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "generators/code/common/src/product/jsondefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.jsondef.schema.json#/$defs/GeneratedDataObjectMethodNameConvention/properties/SchemaMetadataNaming#synthetic:synthetic_property_type", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "generators/code/common/src/product/yamldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.yamldef.schema.json#/$defs/GeneratedDataObjectMethodNameConvention/properties/SchemaMetadataNaming#synthetic:synthetic_property_type", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "", namespaceLocalName = "generators/code/common/src/product/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd/schema/GeneratedDataObjectMethodNameConvention/sequence/sequence/1#synthetic:synthetic_property_type")
public interface AIigdGeneratedDataObjectMethodNameConventionPropertySchemaMetadataNaming_1<TRuleListItem extends eu.algites.tool.codegen.common.naming.impl.intf.AIigdGeneratedDataObjectMethodSchemaMetadataNamingRule_1> extends eu.algites.tool.codegen.common.naming.AIigGeneratedDataObjectMethodNameConventionPropertySchemaMetadataNaming_1, eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject {
    /** Typed writable access to field RuleList under the published setter policy. */
    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "Rule")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "Rule")
    @eu.algites.lib.data.dataobject.AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 0, minItemCount = 0, maxItemCount = -1, isEmptyAllowed = false, setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
        @eu.algites.lib.common.object.props.labels.AIaFieldLabel(label = "Rule list")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "Rule", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT, embedded = false, collectionItemElementName = "", collectionItemElementNamespace = "")
            @Override eu.algites.lib.common.list.AIiMultiMappedList<TRuleListItem> getRuleList();
    eu.algites.lib.common.list.AIiMultiMappedList<TRuleListItem> _getRaw_RuleList();
    boolean _isPresent_RuleList();
    void _unset_RuleList();
}
