package eu.algites.tool.codegen.defs.impl;

/** Generated mutable implementation of AIigInputProfileType_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "Defines how defs-codegen interprets one supported source-definition family.", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.defs.input-profile#/$defs/InputProfileType", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.defs.input-profile#/$defs/InputProfileType", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/input-profile_1.xsd", namespaceLocalName = "InputProfileType")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.AIigInputProfileType_1.class})
public class AIcgdInputProfileType_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdInputProfileType_1, AIcgdInputProfileType_1.ROP> implements eu.algites.tool.codegen.defs.impl.intf.AIigdInputProfileType_1 {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdInputProfileType_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdInputProfileType_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public java.lang.String getNamingProfile() { return (java.lang.String) get_EffectiveField("NamingProfile"); }
    @Override public void setNamingProfile(java.lang.String aNamingProfile) { set_RawField("NamingProfile", aNamingProfile); }
    @Override public java.lang.String _getRaw_NamingProfile() { return (java.lang.String) get_RawField("NamingProfile"); }
    @Override public boolean _isPresent_NamingProfile() { return isPresent_Field("NamingProfile"); }
    @Override public void _unset_NamingProfile() { unset_Field("NamingProfile"); }
    @Override public void _setEmpty_NamingProfile() { set_EmptyField("NamingProfile"); }
    @Override public boolean _isEmpty_NamingProfile() { return isEmpty_Field("NamingProfile"); }
    @Override public java.lang.Boolean getRequireCanonicalIdentity() { return (java.lang.Boolean) get_EffectiveField("RequireCanonicalIdentity"); }
    @Override public void setRequireCanonicalIdentity(java.lang.Boolean aRequireCanonicalIdentity) { set_RawField("RequireCanonicalIdentity", aRequireCanonicalIdentity); }
    @Override public java.lang.Boolean _getRaw_RequireCanonicalIdentity() { return (java.lang.Boolean) get_RawField("RequireCanonicalIdentity"); }
    @Override public boolean _isPresent_RequireCanonicalIdentity() { return isPresent_Field("RequireCanonicalIdentity"); }
    @Override public void _unset_RequireCanonicalIdentity() { unset_Field("RequireCanonicalIdentity"); }
    @Override public java.lang.Boolean getRequireDefinitionVersion() { return (java.lang.Boolean) get_EffectiveField("RequireDefinitionVersion"); }
    @Override public void setRequireDefinitionVersion(java.lang.Boolean aRequireDefinitionVersion) { set_RawField("RequireDefinitionVersion", aRequireDefinitionVersion); }
    @Override public java.lang.Boolean _getRaw_RequireDefinitionVersion() { return (java.lang.Boolean) get_RawField("RequireDefinitionVersion"); }
    @Override public boolean _isPresent_RequireDefinitionVersion() { return isPresent_Field("RequireDefinitionVersion"); }
    @Override public void _unset_RequireDefinitionVersion() { unset_Field("RequireDefinitionVersion"); }
    @Override public eu.algites.tool.codegen.defs.AIngSourceKindType_1 getSourceKind() { return (eu.algites.tool.codegen.defs.AIngSourceKindType_1) get_EffectiveField("SourceKind"); }
    @Override public void setSourceKind(eu.algites.tool.codegen.defs.AIngSourceKindType_1 aSourceKind) { set_RawField("SourceKind", aSourceKind); }
    @Override public eu.algites.tool.codegen.defs.AIngSourceKindType_1 _getRaw_SourceKind() { return (eu.algites.tool.codegen.defs.AIngSourceKindType_1) get_RawField("SourceKind"); }
    @Override public boolean _isPresent_SourceKind() { return isPresent_Field("SourceKind"); }
    @Override public void _unset_SourceKind() { unset_Field("SourceKind"); }
    /** Live, non-writable projection of AIigInputProfileType_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdInputProfileType_1> implements eu.algites.tool.codegen.defs.AIigInputProfileType_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdInputProfileType_1 aOwner) { super(aOwner); }
        /** Read NamingProfile without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.String getNamingProfile() { return (java.lang.String) getReadOnlyEffectiveField("NamingProfile"); }
        /** Read RequireCanonicalIdentity without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.Boolean getRequireCanonicalIdentity() { return (java.lang.Boolean) getReadOnlyEffectiveField("RequireCanonicalIdentity"); }
        /** Read RequireDefinitionVersion without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.Boolean getRequireDefinitionVersion() { return (java.lang.Boolean) getReadOnlyEffectiveField("RequireDefinitionVersion"); }
        /** Read SourceKind without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.AIngSourceKindType_1 getSourceKind() { return (eu.algites.tool.codegen.defs.AIngSourceKindType_1) getReadOnlyEffectiveField("SourceKind"); }
    }
}
