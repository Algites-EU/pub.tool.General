package eu.algites.tool.codegen.defs.model.impl;

/** Generated mutable implementation of AIigSchemaIdentity_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "Format-independent schema identity.", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SchemaIdentity", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SchemaIdentity", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "SchemaIdentity")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigSchemaIdentity_1.class})
public class AIcgdSchemaIdentity_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdSchemaIdentity_1, AIcgdSchemaIdentity_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdSchemaIdentity_1<java.lang.String> {
    private final ROP readOnlyProxy = new ROP(this);
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    public AIcgdSchemaIdentity_1() { super(); }
    public AIcgdSchemaIdentity_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public java.lang.String getSchemaPathPrefix() { return (java.lang.String) get_EffectiveField("SchemaPathPrefix"); }
    @Override public void setSchemaPathPrefix(java.lang.String aSchemaPathPrefix) { set_RawField("SchemaPathPrefix", aSchemaPathPrefix); }
    @Override public java.lang.String _getRaw_SchemaPathPrefix() { return (java.lang.String) get_RawField("SchemaPathPrefix"); }
    @Override public boolean _isPresent_SchemaPathPrefix() { return isPresent_Field("SchemaPathPrefix"); }
    @Override public void _unset_SchemaPathPrefix() { unset_Field("SchemaPathPrefix"); }
    @Override public void _setEmpty_SchemaPathPrefix() { set_EmptyField("SchemaPathPrefix"); }
    @Override public boolean _isEmpty_SchemaPathPrefix() { return isEmpty_Field("SchemaPathPrefix"); }
    @Override public eu.algites.lib.common.list.AIiBoundedList<java.lang.String> getSchemaPathComponentsList() { return (eu.algites.lib.common.list.AIiBoundedList<java.lang.String>) get_OrCreateCollectionField("SchemaPathComponentsList", false); }
    @Override public eu.algites.lib.common.list.AIiBoundedList<java.lang.String> _getRaw_SchemaPathComponentsList() { return (eu.algites.lib.common.list.AIiBoundedList<java.lang.String>) get_RawField("SchemaPathComponentsList"); }
    @Override public boolean _isPresent_SchemaPathComponentsList() { return isPresent_Field("SchemaPathComponentsList"); }
    @Override public void _unset_SchemaPathComponentsList() { unset_Field("SchemaPathComponentsList"); }
    @Override public java.lang.String getSchemaName() { return (java.lang.String) get_EffectiveField("SchemaName"); }
    @Override public void setSchemaName(java.lang.String aSchemaName) { set_RawField("SchemaName", aSchemaName); }
    @Override public java.lang.String _getRaw_SchemaName() { return (java.lang.String) get_RawField("SchemaName"); }
    @Override public boolean _isPresent_SchemaName() { return isPresent_Field("SchemaName"); }
    @Override public void _unset_SchemaName() { unset_Field("SchemaName"); }
    @Override public void _setEmpty_SchemaName() { set_EmptyField("SchemaName"); }
    @Override public boolean _isEmpty_SchemaName() { return isEmpty_Field("SchemaName"); }
    @Override public java.lang.String getSchemaVersion() { return (java.lang.String) get_EffectiveField("SchemaVersion"); }
    @Override public void setSchemaVersion(java.lang.String aSchemaVersion) { set_RawField("SchemaVersion", aSchemaVersion); }
    @Override public java.lang.String _getRaw_SchemaVersion() { return (java.lang.String) get_RawField("SchemaVersion"); }
    @Override public boolean _isPresent_SchemaVersion() { return isPresent_Field("SchemaVersion"); }
    @Override public void _unset_SchemaVersion() { unset_Field("SchemaVersion"); }
    @Override public void _setEmpty_SchemaVersion() { set_EmptyField("SchemaVersion"); }
    @Override public boolean _isEmpty_SchemaVersion() { return isEmpty_Field("SchemaVersion"); }
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdSchemaIdentity_1> implements eu.algites.tool.codegen.defs.model.AIigSchemaIdentity_1 {
        private ROP(AIcgdSchemaIdentity_1 aOwner) { super(aOwner); }
        @Override @SuppressWarnings("unchecked") public java.lang.String getSchemaPathPrefix() { return (java.lang.String) getReadOnlyEffectiveField("SchemaPathPrefix"); }
        @Override @SuppressWarnings("unchecked") public eu.algites.lib.common.list.AIiBoundedList<? extends java.lang.String> getSchemaPathComponentsList() { return (eu.algites.lib.common.list.AIiBoundedList<? extends java.lang.String>) getReadOnlyCollectionField("SchemaPathComponentsList", false); }
        @Override @SuppressWarnings("unchecked") public java.lang.String getSchemaName() { return (java.lang.String) getReadOnlyEffectiveField("SchemaName"); }
        @Override @SuppressWarnings("unchecked") public java.lang.String getSchemaVersion() { return (java.lang.String) getReadOnlyEffectiveField("SchemaVersion"); }
    }
}
