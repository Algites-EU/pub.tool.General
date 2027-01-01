package eu.algites.tool.codegen.defs.naming.impl;

/** Generated mutable implementation of AIigDefsCodegenNameConvention_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "DefsCodegenNameConvention", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.defs.naming.defscodegen-naming-conventions#/$defs/DefsCodegenNameConvention", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.defs.naming.defscodegen-naming-conventions#/$defs/DefsCodegenNameConvention", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/naming/defscodegen-naming-conventions_1.xsd", namespaceLocalName = "DefsCodegenNameConvention")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.naming.AIigDefsCodegenNameConvention_1.class})
public class AIcgdDefsCodegenNameConvention_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdDefsCodegenNameConvention_1, AIcgdDefsCodegenNameConvention_1.ROP> implements eu.algites.tool.codegen.defs.naming.impl.intf.AIigdDefsCodegenNameConvention_1<eu.algites.tool.codegen.defs.naming.impl.intf.AIigdDefsCodegenNameConventionPropertyStructureNaming_1<?>> {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdDefsCodegenNameConvention_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdDefsCodegenNameConvention_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public java.lang.String getCommonNamingConvention() { return (java.lang.String) get_EffectiveField("CommonNamingConvention"); }
    @Override public void setCommonNamingConvention(java.lang.String aCommonNamingConvention) { set_RawField("CommonNamingConvention", aCommonNamingConvention); }
    @Override public java.lang.String _getRaw_CommonNamingConvention() { return (java.lang.String) get_RawField("CommonNamingConvention"); }
    @Override public boolean _isPresent_CommonNamingConvention() { return isPresent_Field("CommonNamingConvention"); }
    @Override public void _unset_CommonNamingConvention() { unset_Field("CommonNamingConvention"); }
    @Override public void _setEmpty_CommonNamingConvention() { set_EmptyField("CommonNamingConvention"); }
    @Override public boolean _isEmpty_CommonNamingConvention() { return isEmpty_Field("CommonNamingConvention"); }
    @Override public java.lang.String getName() { return (java.lang.String) get_EffectiveField("Name"); }
    @Override public void setName(java.lang.String aName) { set_RawField("Name", aName); }
    @Override public java.lang.String _getRaw_Name() { return (java.lang.String) get_RawField("Name"); }
    @Override public boolean _isPresent_Name() { return isPresent_Field("Name"); }
    @Override public void _unset_Name() { unset_Field("Name"); }
    @Override public void _setEmpty_Name() { set_EmptyField("Name"); }
    @Override public boolean _isEmpty_Name() { return isEmpty_Field("Name"); }
    @Override public eu.algites.tool.codegen.defs.naming.impl.intf.AIigdDefsCodegenNameConventionPropertyStructureNaming_1<?> getStructureNaming() { return (eu.algites.tool.codegen.defs.naming.impl.intf.AIigdDefsCodegenNameConventionPropertyStructureNaming_1<?>) get_EffectiveField("StructureNaming"); }
    @Override public void setStructureNaming(eu.algites.tool.codegen.defs.naming.impl.intf.AIigdDefsCodegenNameConventionPropertyStructureNaming_1<?> aStructureNaming) { set_RawField("StructureNaming", aStructureNaming); }
    @Override public eu.algites.tool.codegen.defs.naming.impl.intf.AIigdDefsCodegenNameConventionPropertyStructureNaming_1<?> _getRaw_StructureNaming() { return (eu.algites.tool.codegen.defs.naming.impl.intf.AIigdDefsCodegenNameConventionPropertyStructureNaming_1<?>) get_RawField("StructureNaming"); }
    @Override public boolean _isPresent_StructureNaming() { return isPresent_Field("StructureNaming"); }
    @Override public void _unset_StructureNaming() { unset_Field("StructureNaming"); }
    /** Live, non-writable projection of AIigDefsCodegenNameConvention_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdDefsCodegenNameConvention_1> implements eu.algites.tool.codegen.defs.naming.AIigDefsCodegenNameConvention_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdDefsCodegenNameConvention_1 aOwner) { super(aOwner); }
        /** Read CommonNamingConvention without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.String getCommonNamingConvention() { return (java.lang.String) getReadOnlyEffectiveField("CommonNamingConvention"); }
        /** Read Name without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.String getName() { return (java.lang.String) getReadOnlyEffectiveField("Name"); }
        /** Read StructureNaming without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.naming.AIigDefsCodegenNameConventionPropertyStructureNaming_1 getStructureNaming() { return (eu.algites.tool.codegen.defs.naming.AIigDefsCodegenNameConventionPropertyStructureNaming_1) getReadOnlyEffectiveField("StructureNaming"); }
    }
}
