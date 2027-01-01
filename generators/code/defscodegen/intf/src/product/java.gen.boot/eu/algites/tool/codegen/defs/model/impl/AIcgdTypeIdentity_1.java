package eu.algites.tool.codegen.defs.model.impl;

/** Generated mutable implementation of AIigTypeIdentity_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "Format-independent type identity.", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/TypeIdentity", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/TypeIdentity", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "TypeIdentity")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigTypeIdentity_1.class})
public class AIcgdTypeIdentity_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdTypeIdentity_1, AIcgdTypeIdentity_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeIdentity_1<eu.algites.tool.codegen.defs.model.impl.intf.AIigdSchemaIdentity_1<?>, java.lang.String> {
    private final ROP readOnlyProxy = new ROP(this);
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    public AIcgdTypeIdentity_1() { super(); }
    public AIcgdTypeIdentity_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public eu.algites.tool.codegen.defs.model.impl.intf.AIigdSchemaIdentity_1<?> getSchemaIdentity() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdSchemaIdentity_1<?>) get_EffectiveField("SchemaIdentity"); }
    @Override public void setSchemaIdentity(eu.algites.tool.codegen.defs.model.impl.intf.AIigdSchemaIdentity_1<?> aSchemaIdentity) { set_RawField("SchemaIdentity", aSchemaIdentity); }
    @Override public eu.algites.tool.codegen.defs.model.impl.intf.AIigdSchemaIdentity_1<?> _getRaw_SchemaIdentity() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdSchemaIdentity_1<?>) get_RawField("SchemaIdentity"); }
    @Override public boolean _isPresent_SchemaIdentity() { return isPresent_Field("SchemaIdentity"); }
    @Override public void _unset_SchemaIdentity() { unset_Field("SchemaIdentity"); }
    @Override public eu.algites.lib.common.list.AIiBoundedList<java.lang.String> getTypePathComponentsList() { return (eu.algites.lib.common.list.AIiBoundedList<java.lang.String>) get_OrCreateCollectionField("TypePathComponentsList", false); }
    @Override public eu.algites.lib.common.list.AIiBoundedList<java.lang.String> _getRaw_TypePathComponentsList() { return (eu.algites.lib.common.list.AIiBoundedList<java.lang.String>) get_RawField("TypePathComponentsList"); }
    @Override public boolean _isPresent_TypePathComponentsList() { return isPresent_Field("TypePathComponentsList"); }
    @Override public void _unset_TypePathComponentsList() { unset_Field("TypePathComponentsList"); }
    @Override public java.lang.String getTypeName() { return (java.lang.String) get_EffectiveField("TypeName"); }
    @Override public void setTypeName(java.lang.String aTypeName) { set_RawField("TypeName", aTypeName); }
    @Override public java.lang.String _getRaw_TypeName() { return (java.lang.String) get_RawField("TypeName"); }
    @Override public boolean _isPresent_TypeName() { return isPresent_Field("TypeName"); }
    @Override public void _unset_TypeName() { unset_Field("TypeName"); }
    @Override public void _setEmpty_TypeName() { set_EmptyField("TypeName"); }
    @Override public boolean _isEmpty_TypeName() { return isEmpty_Field("TypeName"); }
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdTypeIdentity_1> implements eu.algites.tool.codegen.defs.model.AIigTypeIdentity_1 {
        private ROP(AIcgdTypeIdentity_1 aOwner) { super(aOwner); }
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigSchemaIdentity_1 getSchemaIdentity() { return (eu.algites.tool.codegen.defs.model.AIigSchemaIdentity_1) getReadOnlyEffectiveField("SchemaIdentity"); }
        @Override @SuppressWarnings("unchecked") public eu.algites.lib.common.list.AIiBoundedList<? extends java.lang.String> getTypePathComponentsList() { return (eu.algites.lib.common.list.AIiBoundedList<? extends java.lang.String>) getReadOnlyCollectionField("TypePathComponentsList", false); }
        @Override @SuppressWarnings("unchecked") public java.lang.String getTypeName() { return (java.lang.String) getReadOnlyEffectiveField("TypeName"); }
    }
}
