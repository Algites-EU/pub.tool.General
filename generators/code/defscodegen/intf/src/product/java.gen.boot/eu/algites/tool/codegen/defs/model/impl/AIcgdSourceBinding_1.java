package eu.algites.tool.codegen.defs.model.impl;

/** Generated mutable implementation of AIigSourceBinding_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "Exact source binding", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBinding", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBinding", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "SourceBinding")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigSourceBinding_1.class})
public class AIcgdSourceBinding_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdSourceBinding_1, AIcgdSourceBinding_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBinding_1<java.lang.String> {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdSourceBinding_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdSourceBinding_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public eu.algites.lib.common.list.AIiBoundedList<java.lang.String> getReferenceIdentitiesList() { return (eu.algites.lib.common.list.AIiBoundedList<java.lang.String>) get_OrCreateCollectionField("ReferenceIdentitiesList", false); }
    @Override public eu.algites.lib.common.list.AIiBoundedList<java.lang.String> _getRaw_ReferenceIdentitiesList() { return (eu.algites.lib.common.list.AIiBoundedList<java.lang.String>) get_RawField("ReferenceIdentitiesList"); }
    @Override public boolean _isPresent_ReferenceIdentitiesList() { return isPresent_Field("ReferenceIdentitiesList"); }
    @Override public void _unset_ReferenceIdentitiesList() { unset_Field("ReferenceIdentitiesList"); }
    @Override public java.lang.String getRepresentationKind() { return (java.lang.String) get_EffectiveField("RepresentationKind"); }
    @Override public void setRepresentationKind(java.lang.String aRepresentationKind) { set_RawField("RepresentationKind", aRepresentationKind); }
    @Override public java.lang.String _getRaw_RepresentationKind() { return (java.lang.String) get_RawField("RepresentationKind"); }
    @Override public boolean _isPresent_RepresentationKind() { return isPresent_Field("RepresentationKind"); }
    @Override public void _unset_RepresentationKind() { unset_Field("RepresentationKind"); }
    @Override public void _setEmpty_RepresentationKind() { set_EmptyField("RepresentationKind"); }
    @Override public boolean _isEmpty_RepresentationKind() { return isEmpty_Field("RepresentationKind"); }
    @Override public java.lang.String getSchemaId() { return (java.lang.String) get_EffectiveField("SchemaId"); }
    @Override public void setSchemaId(java.lang.String aSchemaId) { set_RawField("SchemaId", aSchemaId); }
    @Override public java.lang.String _getRaw_SchemaId() { return (java.lang.String) get_RawField("SchemaId"); }
    @Override public boolean _isPresent_SchemaId() { return isPresent_Field("SchemaId"); }
    @Override public void _unset_SchemaId() { unset_Field("SchemaId"); }
    @Override public void _setEmpty_SchemaId() { set_EmptyField("SchemaId"); }
    @Override public boolean _isEmpty_SchemaId() { return isEmpty_Field("SchemaId"); }
    @Override public java.lang.String getSourcePointer() { return (java.lang.String) get_EffectiveField("SourcePointer"); }
    @Override public void setSourcePointer(java.lang.String aSourcePointer) { set_RawField("SourcePointer", aSourcePointer); }
    @Override public java.lang.String _getRaw_SourcePointer() { return (java.lang.String) get_RawField("SourcePointer"); }
    @Override public boolean _isPresent_SourcePointer() { return isPresent_Field("SourcePointer"); }
    @Override public void _unset_SourcePointer() { unset_Field("SourcePointer"); }
    @Override public void _setEmpty_SourcePointer() { set_EmptyField("SourcePointer"); }
    @Override public boolean _isEmpty_SourcePointer() { return isEmpty_Field("SourcePointer"); }
    @Override public java.lang.String getSourceResource() { return (java.lang.String) get_EffectiveField("SourceResource"); }
    @Override public void setSourceResource(java.lang.String aSourceResource) { set_RawField("SourceResource", aSourceResource); }
    @Override public java.lang.String _getRaw_SourceResource() { return (java.lang.String) get_RawField("SourceResource"); }
    @Override public boolean _isPresent_SourceResource() { return isPresent_Field("SourceResource"); }
    @Override public void _unset_SourceResource() { unset_Field("SourceResource"); }
    @Override public void _setEmpty_SourceResource() { set_EmptyField("SourceResource"); }
    @Override public boolean _isEmpty_SourceResource() { return isEmpty_Field("SourceResource"); }
    /** Live, non-writable projection of AIigSourceBinding_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdSourceBinding_1> implements eu.algites.tool.codegen.defs.model.AIigSourceBinding_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdSourceBinding_1 aOwner) { super(aOwner); }
        /** Read ReferenceIdentitiesList without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.lib.common.list.AIiBoundedList<? extends java.lang.String> getReferenceIdentitiesList() { return (eu.algites.lib.common.list.AIiBoundedList<? extends java.lang.String>) getReadOnlyCollectionField("ReferenceIdentitiesList", false); }
        /** Read RepresentationKind without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.String getRepresentationKind() { return (java.lang.String) getReadOnlyEffectiveField("RepresentationKind"); }
        /** Read SchemaId without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.String getSchemaId() { return (java.lang.String) getReadOnlyEffectiveField("SchemaId"); }
        /** Read SourcePointer without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.String getSourcePointer() { return (java.lang.String) getReadOnlyEffectiveField("SourcePointer"); }
        /** Read SourceResource without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.String getSourceResource() { return (java.lang.String) getReadOnlyEffectiveField("SourceResource"); }
    }
}
