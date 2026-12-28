package eu.algites.tool.codegen.common.naming.impl.intf;

/** Generated mutable contract derived from AIigGeneratedDataObjectMethodSchemaMetadataNamingRule_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "GeneratedDataObjectMethodSchemaMetadataNamingRule", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.jsondefs.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.common.naming.data-object-naming-conventions#/$defs/GeneratedDataObjectMethodSchemaMetadataNamingRule", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.yamldefs.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.common.naming.data-object-naming-conventions#/$defs/GeneratedDataObjectMethodSchemaMetadataNamingRule", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd", namespaceLocalName = "GeneratedDataObjectMethodSchemaMetadataNamingRule")
public interface AIigdGeneratedDataObjectMethodSchemaMetadataNamingRule_1 extends eu.algites.tool.codegen.common.naming.AIigGeneratedDataObjectMethodSchemaMetadataNamingRule_1, eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject {
    /** Typed writable access to field Kind under the published setter policy. */
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "kind", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 1, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = false, setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
        @eu.algites.lib.common.object.props.labels.AIaFieldLabel(label = "Kind")
    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "kind", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ATTRIBUTE, embedded = false, collectionItemElementName = "", collectionItemElementNamespace = "")
            @Override eu.algites.tool.codegen.common.naming.AIngGeneratedDataobjectSchemaMetadataKind_1 getKind();
    void setKind(eu.algites.tool.codegen.common.naming.AIngGeneratedDataobjectSchemaMetadataKind_1 aKind);
    eu.algites.tool.codegen.common.naming.AIngGeneratedDataobjectSchemaMetadataKind_1 _getRaw_Kind();
    boolean _isPresent_Kind();
    void _unset_Kind();
    /** Typed writable access to field Value under the published setter policy. */
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "Value", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 0, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = true, setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
        @eu.algites.lib.common.object.props.labels.AIaFieldLabel(label = "Value")
    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "Value", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT, embedded = false, collectionItemElementName = "", collectionItemElementNamespace = "")
            @Override java.lang.String getValue();
    void setValue(java.lang.String aValue);
    java.lang.String _getRaw_Value();
    boolean _isPresent_Value();
    void _unset_Value();
    void _setEmpty_Value();
    boolean _isEmpty_Value();
}
