package eu.algites.tool.codegen.defs.impl;

/** Generated mutable implementation of AIigFieldBindingType_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "Maps a schema resource and JSON pointer to an optional generated field binding.", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.defs.schema-field-bindings#/$defs/FieldBindingType", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.defs.schema-field-bindings#/$defs/FieldBindingType", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/schema-field-bindings_1.xsd", namespaceLocalName = "FieldBindingType")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.AIigFieldBindingType_1.class})
public class AIcgdFieldBindingType_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdFieldBindingType_1, AIcgdFieldBindingType_1.ROP> implements eu.algites.tool.codegen.defs.impl.intf.AIigdFieldBindingType_1 {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdFieldBindingType_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdFieldBindingType_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public java.lang.Boolean getCommonOneOfFields() { return (java.lang.Boolean) get_EffectiveField("CommonOneOfFields"); }
    @Override public void setCommonOneOfFields(java.lang.Boolean aCommonOneOfFields) { set_RawField("CommonOneOfFields", aCommonOneOfFields); }
    @Override public java.lang.Boolean _getRaw_CommonOneOfFields() { return (java.lang.Boolean) get_RawField("CommonOneOfFields"); }
    @Override public boolean _isPresent_CommonOneOfFields() { return isPresent_Field("CommonOneOfFields"); }
    @Override public void _unset_CommonOneOfFields() { unset_Field("CommonOneOfFields"); }
    @Override public java.lang.String getName() { return (java.lang.String) get_EffectiveField("Name"); }
    @Override public void setName(java.lang.String aName) { set_RawField("Name", aName); }
    @Override public java.lang.String _getRaw_Name() { return (java.lang.String) get_RawField("Name"); }
    @Override public boolean _isPresent_Name() { return isPresent_Field("Name"); }
    @Override public void _unset_Name() { unset_Field("Name"); }
    @Override public void _setEmpty_Name() { set_EmptyField("Name"); }
    @Override public boolean _isEmpty_Name() { return isEmpty_Field("Name"); }
    @Override public java.lang.String getPointer() { return (java.lang.String) get_EffectiveField("Pointer"); }
    @Override public void setPointer(java.lang.String aPointer) { set_RawField("Pointer", aPointer); }
    @Override public java.lang.String _getRaw_Pointer() { return (java.lang.String) get_RawField("Pointer"); }
    @Override public boolean _isPresent_Pointer() { return isPresent_Field("Pointer"); }
    @Override public void _unset_Pointer() { unset_Field("Pointer"); }
    @Override public void _setEmpty_Pointer() { set_EmptyField("Pointer"); }
    @Override public boolean _isEmpty_Pointer() { return isEmpty_Field("Pointer"); }
    @Override public java.lang.String getSchema() { return (java.lang.String) get_EffectiveField("Schema"); }
    @Override public void setSchema(java.lang.String aSchema) { set_RawField("Schema", aSchema); }
    @Override public java.lang.String _getRaw_Schema() { return (java.lang.String) get_RawField("Schema"); }
    @Override public boolean _isPresent_Schema() { return isPresent_Field("Schema"); }
    @Override public void _unset_Schema() { unset_Field("Schema"); }
    @Override public void _setEmpty_Schema() { set_EmptyField("Schema"); }
    @Override public boolean _isEmpty_Schema() { return isEmpty_Field("Schema"); }
    /** Live, non-writable projection of AIigFieldBindingType_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdFieldBindingType_1> implements eu.algites.tool.codegen.defs.AIigFieldBindingType_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdFieldBindingType_1 aOwner) { super(aOwner); }
        /** Read CommonOneOfFields without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.Boolean getCommonOneOfFields() { return (java.lang.Boolean) getReadOnlyEffectiveField("CommonOneOfFields"); }
        /** Read Name without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.String getName() { return (java.lang.String) getReadOnlyEffectiveField("Name"); }
        /** Read Pointer without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.String getPointer() { return (java.lang.String) getReadOnlyEffectiveField("Pointer"); }
        /** Read Schema without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.String getSchema() { return (java.lang.String) getReadOnlyEffectiveField("Schema"); }
    }
}
