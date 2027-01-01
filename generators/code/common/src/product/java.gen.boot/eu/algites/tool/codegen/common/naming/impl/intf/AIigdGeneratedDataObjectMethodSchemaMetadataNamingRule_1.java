package eu.algites.tool.codegen.common.naming.impl.intf;

/** Generated mutable contract derived from AIigGeneratedDataObjectMethodSchemaMetadataNamingRule_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "GeneratedDataObjectMethodSchemaMetadataNamingRule", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.common.naming.data-object-naming-conventions#/$defs/GeneratedDataObjectMethodSchemaMetadataNamingRule", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.common.naming.data-object-naming-conventions#/$defs/GeneratedDataObjectMethodSchemaMetadataNamingRule", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd", namespaceLocalName = "GeneratedDataObjectMethodSchemaMetadataNamingRule")
public interface AIigdGeneratedDataObjectMethodSchemaMetadataNamingRule_1 extends eu.algites.tool.codegen.common.naming.AIigGeneratedDataObjectMethodSchemaMetadataNamingRule_1, eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject {
    /** Typed writable access to field StructuralRoleId under the published setter policy. */
    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "StructuralRoleId")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "StructuralRoleId")
    @eu.algites.lib.data.dataobject.AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 1, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = false, setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
        @eu.algites.lib.common.object.props.labels.AIaFieldLabel(label = "StructuralRoleId")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "StructuralRoleId", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ATTRIBUTE, embedded = false, collectionItemElementName = "", collectionItemElementNamespace = "")
            @Override eu.algites.tool.codegen.common.naming.AIngGeneratedDataobjectSchemaMetadataKind_1 getStructuralRoleId();
    void setStructuralRoleId(eu.algites.tool.codegen.common.naming.AIngGeneratedDataobjectSchemaMetadataKind_1 aStructuralRoleId);
    eu.algites.tool.codegen.common.naming.AIngGeneratedDataobjectSchemaMetadataKind_1 _getRaw_StructuralRoleId();
    boolean _isPresent_StructuralRoleId();
    void _unset_StructuralRoleId();
    /** Typed writable access to field Value under the published setter policy. */
    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "Value")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "Value")
    @eu.algites.lib.data.dataobject.AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 0, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = true, setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
        @eu.algites.lib.common.object.props.labels.AIaFieldLabel(label = "Value")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "Value", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT, embedded = false, collectionItemElementName = "", collectionItemElementNamespace = "")
            @Override java.lang.String getValue();
    void setValue(java.lang.String aValue);
    java.lang.String _getRaw_Value();
    boolean _isPresent_Value();
    void _unset_Value();
    void _setEmpty_Value();
    boolean _isEmpty_Value();
}
