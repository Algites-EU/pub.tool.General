package eu.algites.tool.codegen.defs.model.impl;

/** Generated mutable implementation of AIigSourceTypeReference_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "Unresolved source-format reference, scoped to the document and location where it occurs.", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceTypeReference", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceTypeReference", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "SourceTypeReference")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigSourceTypeReference_1.class})
public class AIcgdSourceTypeReference_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdSourceTypeReference_1, AIcgdSourceTypeReference_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceTypeReference_1 {
    private final ROP readOnlyProxy = new ROP(this);
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    public AIcgdSourceTypeReference_1() { super(); }
    public AIcgdSourceTypeReference_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1 getSourceKind() { return (eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1) get_EffectiveField("SourceKind"); }
    @Override public void setSourceKind(eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1 aSourceKind) { set_RawField("SourceKind", aSourceKind); }
    @Override public eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1 _getRaw_SourceKind() { return (eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1) get_RawField("SourceKind"); }
    @Override public boolean _isPresent_SourceKind() { return isPresent_Field("SourceKind"); }
    @Override public void _unset_SourceKind() { unset_Field("SourceKind"); }
    @Override public java.lang.String getSourceResource() { return (java.lang.String) get_EffectiveField("SourceResource"); }
    @Override public void setSourceResource(java.lang.String aSourceResource) { set_RawField("SourceResource", aSourceResource); }
    @Override public java.lang.String _getRaw_SourceResource() { return (java.lang.String) get_RawField("SourceResource"); }
    @Override public boolean _isPresent_SourceResource() { return isPresent_Field("SourceResource"); }
    @Override public void _unset_SourceResource() { unset_Field("SourceResource"); }
    @Override public void _setEmpty_SourceResource() { set_EmptyField("SourceResource"); }
    @Override public boolean _isEmpty_SourceResource() { return isEmpty_Field("SourceResource"); }
    @Override public java.lang.String getSourcePointer() { return (java.lang.String) get_EffectiveField("SourcePointer"); }
    @Override public void setSourcePointer(java.lang.String aSourcePointer) { set_RawField("SourcePointer", aSourcePointer); }
    @Override public java.lang.String _getRaw_SourcePointer() { return (java.lang.String) get_RawField("SourcePointer"); }
    @Override public boolean _isPresent_SourcePointer() { return isPresent_Field("SourcePointer"); }
    @Override public void _unset_SourcePointer() { unset_Field("SourcePointer"); }
    @Override public void _setEmpty_SourcePointer() { set_EmptyField("SourcePointer"); }
    @Override public boolean _isEmpty_SourcePointer() { return isEmpty_Field("SourcePointer"); }
    @Override public java.lang.String getReferenceIdentity() { return (java.lang.String) get_EffectiveField("ReferenceIdentity"); }
    @Override public void setReferenceIdentity(java.lang.String aReferenceIdentity) { set_RawField("ReferenceIdentity", aReferenceIdentity); }
    @Override public java.lang.String _getRaw_ReferenceIdentity() { return (java.lang.String) get_RawField("ReferenceIdentity"); }
    @Override public boolean _isPresent_ReferenceIdentity() { return isPresent_Field("ReferenceIdentity"); }
    @Override public void _unset_ReferenceIdentity() { unset_Field("ReferenceIdentity"); }
    @Override public void _setEmpty_ReferenceIdentity() { set_EmptyField("ReferenceIdentity"); }
    @Override public boolean _isEmpty_ReferenceIdentity() { return isEmpty_Field("ReferenceIdentity"); }
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdSourceTypeReference_1> implements eu.algites.tool.codegen.defs.model.AIigSourceTypeReference_1 {
        private ROP(AIcgdSourceTypeReference_1 aOwner) { super(aOwner); }
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1 getSourceKind() { return (eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1) getReadOnlyEffectiveField("SourceKind"); }
        @Override @SuppressWarnings("unchecked") public java.lang.String getSourceResource() { return (java.lang.String) getReadOnlyEffectiveField("SourceResource"); }
        @Override @SuppressWarnings("unchecked") public java.lang.String getSourcePointer() { return (java.lang.String) getReadOnlyEffectiveField("SourcePointer"); }
        @Override @SuppressWarnings("unchecked") public java.lang.String getReferenceIdentity() { return (java.lang.String) getReadOnlyEffectiveField("ReferenceIdentity"); }
    }
}
