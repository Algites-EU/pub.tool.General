package eu.algites.tool.codegen.sdo.naming.impl.intf;

/** Generated mutable contract derived from AIigSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "SdocodegenNamingConventionsPropertySdoCodegenNameConventions", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "generators/code/sdocodegen/intf/src/product/jsondefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.jsondef.schema.json#/properties/SdoCodegenNameConventions#synthetic:synthetic_property_type", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "generators/code/sdocodegen/intf/src/product/yamldefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.yamldef.schema.json#/properties/SdoCodegenNameConventions#synthetic:synthetic_property_type", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
public interface AIigdSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1<TNameConventions extends eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdocodegenNamingConventionsPropertyNameConventions_1<?>> extends eu.algites.tool.codegen.sdo.naming.AIigSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1, eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject {
    /** Typed writable access to field NameConventions under the published setter policy. */
    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "NameConventions")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "NameConventions")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "NameConventions", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT, embedded = false, collectionItemElementName = "", collectionItemElementNamespace = "")
    @eu.algites.lib.data.dataobject.AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 0, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = false, setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
        @eu.algites.lib.common.object.props.labels.AIaFieldLabel(label = "Name conventions")
                @Override TNameConventions getNameConventions();
    void setNameConventions(TNameConventions aNameConventions);
    TNameConventions _getRaw_NameConventions();
    boolean _isPresent_NameConventions();
    void _unset_NameConventions();
}
