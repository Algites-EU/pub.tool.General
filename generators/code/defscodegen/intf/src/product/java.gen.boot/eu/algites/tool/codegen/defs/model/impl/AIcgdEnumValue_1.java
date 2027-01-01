package eu.algites.tool.codegen.defs.model.impl;

/** Generated mutable implementation of AIigEnumValue_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "Canonical enumeration value", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/EnumValue", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/EnumValue", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "EnumValue")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigEnumValue_1.class})
public class AIcgdEnumValue_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdEnumValue_1, AIcgdEnumValue_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdEnumValue_1 {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdEnumValue_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdEnumValue_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public java.lang.String getDescription() { return (java.lang.String) get_EffectiveField("Description"); }
    @Override public void setDescription(java.lang.String aDescription) { set_RawField("Description", aDescription); }
    @Override public java.lang.String _getRaw_Description() { return (java.lang.String) get_RawField("Description"); }
    @Override public boolean _isPresent_Description() { return isPresent_Field("Description"); }
    @Override public void _unset_Description() { unset_Field("Description"); }
    @Override public void _setEmpty_Description() { set_EmptyField("Description"); }
    @Override public boolean _isEmpty_Description() { return isEmpty_Field("Description"); }
    @Override public java.lang.String getDisplayName() { return (java.lang.String) get_EffectiveField("DisplayName"); }
    @Override public void setDisplayName(java.lang.String aDisplayName) { set_RawField("DisplayName", aDisplayName); }
    @Override public java.lang.String _getRaw_DisplayName() { return (java.lang.String) get_RawField("DisplayName"); }
    @Override public boolean _isPresent_DisplayName() { return isPresent_Field("DisplayName"); }
    @Override public void _unset_DisplayName() { unset_Field("DisplayName"); }
    @Override public void _setEmpty_DisplayName() { set_EmptyField("DisplayName"); }
    @Override public boolean _isEmpty_DisplayName() { return isEmpty_Field("DisplayName"); }
    @Override public java.lang.String getWireValue() { return (java.lang.String) get_EffectiveField("WireValue"); }
    @Override public void setWireValue(java.lang.String aWireValue) { set_RawField("WireValue", aWireValue); }
    @Override public java.lang.String _getRaw_WireValue() { return (java.lang.String) get_RawField("WireValue"); }
    @Override public boolean _isPresent_WireValue() { return isPresent_Field("WireValue"); }
    @Override public void _unset_WireValue() { unset_Field("WireValue"); }
    @Override public void _setEmpty_WireValue() { set_EmptyField("WireValue"); }
    @Override public boolean _isEmpty_WireValue() { return isEmpty_Field("WireValue"); }
    /** Live, non-writable projection of AIigEnumValue_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdEnumValue_1> implements eu.algites.tool.codegen.defs.model.AIigEnumValue_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdEnumValue_1 aOwner) { super(aOwner); }
        /** Read Description without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.String getDescription() { return (java.lang.String) getReadOnlyEffectiveField("Description"); }
        /** Read DisplayName without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.String getDisplayName() { return (java.lang.String) getReadOnlyEffectiveField("DisplayName"); }
        /** Read WireValue without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.String getWireValue() { return (java.lang.String) getReadOnlyEffectiveField("WireValue"); }
    }
}
