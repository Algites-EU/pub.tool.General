package eu.algites.tool.codegen.common.naming.impl.intf;

/** Generated mutable contract derived from AIigCommonCodegenNameConvention_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "CommonCodegenNameConvention", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.common.naming.codegen-common-naming-conventions#/$defs/CommonCodegenNameConvention", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.common.naming.codegen-common-naming-conventions#/$defs/CommonCodegenNameConvention", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd", namespaceLocalName = "CommonCodegenNameConvention")
public interface AIigdCommonCodegenNameConvention_1<TSchemaMetadataNaming extends eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConventionPropertySchemaMetadataNaming_1<?>, TStructureNaming extends eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConventionPropertyStructureNaming_1<?>> extends eu.algites.tool.codegen.common.naming.AIigCommonCodegenNameConvention_1, eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject {
    /** Typed writable access to field IndexesStartingFrom under the published setter policy. */
    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "IndexesStartingFrom")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "IndexesStartingFrom")
    @eu.algites.lib.data.dataobject.AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 1, minItemCount = 0, maxItemCount = 1, isEmptyAllowed = false, setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
        @eu.algites.lib.common.object.props.labels.AIaFieldLabel(label = "Indexes starting from")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "IndexesStartingFrom", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT, embedded = false, collectionItemElementName = "", collectionItemElementNamespace = "")
            @Override java.lang.Long getIndexesStartingFrom();
    void setIndexesStartingFrom(java.lang.Long aIndexesStartingFrom);
    java.lang.Long _getRaw_IndexesStartingFrom();
    boolean _isPresent_IndexesStartingFrom();
    void _unset_IndexesStartingFrom();
    /** Typed writable access to field Name under the published setter policy. */
    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "name")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "name")
    @eu.algites.lib.data.dataobject.AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 3, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = true, setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
    @eu.algites.lib.data.dataobject.AIaDataObjectFieldStringConstraints(minLength = 1, maxLength = -1, pattern = "")
        @eu.algites.lib.common.object.props.labels.AIaFieldLabel(label = "Name")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "name", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ATTRIBUTE, embedded = false, collectionItemElementName = "", collectionItemElementNamespace = "")
            @Override java.lang.String getName();
    void setName(java.lang.String aName);
    java.lang.String _getRaw_Name();
    boolean _isPresent_Name();
    void _unset_Name();
    void _setEmpty_Name();
    boolean _isEmpty_Name();
    /** Typed writable access to field SchemaMetadataNaming under the published setter policy. */
    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "SchemaMetadataNaming")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "SchemaMetadataNaming")
    @eu.algites.lib.data.dataobject.AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 2, minItemCount = 0, maxItemCount = 1, isEmptyAllowed = false, setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
        @eu.algites.lib.common.object.props.labels.AIaFieldLabel(label = "Schema metadata naming")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "SchemaMetadataNaming", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT, embedded = false, collectionItemElementName = "", collectionItemElementNamespace = "")
            @Override TSchemaMetadataNaming getSchemaMetadataNaming();
    void setSchemaMetadataNaming(TSchemaMetadataNaming aSchemaMetadataNaming);
    TSchemaMetadataNaming _getRaw_SchemaMetadataNaming();
    boolean _isPresent_SchemaMetadataNaming();
    void _unset_SchemaMetadataNaming();
    /** Typed writable access to field StructureNaming under the published setter policy. */
    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "StructureNaming")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "StructureNaming")
    @eu.algites.lib.data.dataobject.AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 0, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = false, setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
        @eu.algites.lib.common.object.props.labels.AIaFieldLabel(label = "Structure naming")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "StructureNaming", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT, embedded = false, collectionItemElementName = "", collectionItemElementNamespace = "")
    @eu.algites.lib.data.dataobject.AIaDataObjectListKeyDefinition(name = "UniqueStructureRoles", selector = "Rule", fields = {"StructuralRoleId"}, required = true)
            @Override TStructureNaming getStructureNaming();
    void setStructureNaming(TStructureNaming aStructureNaming);
    TStructureNaming _getRaw_StructureNaming();
    boolean _isPresent_StructureNaming();
    void _unset_StructureNaming();
}
