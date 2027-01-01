package eu.algites.tool.codegen.common.naming.impl.intf;

/** Generated mutable contract derived from AIigCommonCodegenNameConventionsTypePropertyCommonCodegenNameConventions_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "CommonCodegenNameConventionsTypePropertyCommonCodegenNameConventions", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "", namespaceLocalName = "generators/code/common/src/product/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd/schema/CommonCodegenNameConventionsType/complexContent/extension/sequence/sequence/0#synthetic:synthetic_property_type")
public interface AIigdCommonCodegenNameConventionsTypePropertyCommonCodegenNameConventions_1<TNameConventions extends eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConventionsTypePropertyNameConventions_1<?>> extends eu.algites.tool.codegen.common.naming.AIigCommonCodegenNameConventionsTypePropertyCommonCodegenNameConventions_1, eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject {
    /** Typed writable access to field NameConventions under the published setter policy. */
    @eu.algites.lib.data.dataobject.binding.json.AIaDataObjectFieldJsonSchema(dataFieldName = "NameConventions")
    @eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectFieldYamlSchema(dataFieldName = "NameConventions")
    @eu.algites.lib.data.dataobject.AIaDataObjectField(presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 0, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = false, setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
        @eu.algites.lib.common.object.props.labels.AIaFieldLabel(label = "Name conventions")
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectFieldXmlSchema(namespace = "", namespaceLocalName = "NameConventions", valueKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlNamedValueKind.ELEMENT, embedded = false, collectionItemElementName = "", collectionItemElementNamespace = "")
    @eu.algites.lib.data.dataobject.AIaDataObjectListKeyDefinition(name = "UniqueProfileIds", selector = "NameConvention", fields = {"name"}, required = true)
            @Override TNameConventions getNameConventions();
    void setNameConventions(TNameConventions aNameConventions);
    TNameConventions _getRaw_NameConventions();
    boolean _isPresent_NameConventions();
    void _unset_NameConventions();
}
