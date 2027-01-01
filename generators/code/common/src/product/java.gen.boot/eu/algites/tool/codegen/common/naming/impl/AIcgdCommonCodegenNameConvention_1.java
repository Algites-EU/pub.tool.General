package eu.algites.tool.codegen.common.naming.impl;

/** Generated mutable implementation of AIigCommonCodegenNameConvention_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "CommonCodegenNameConvention", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.common.naming.codegen-common-naming-conventions#/$defs/CommonCodegenNameConvention", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.common.naming.codegen-common-naming-conventions#/$defs/CommonCodegenNameConvention", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd", namespaceLocalName = "CommonCodegenNameConvention")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.common.naming.AIigCommonCodegenNameConvention_1.class})
public class AIcgdCommonCodegenNameConvention_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdCommonCodegenNameConvention_1, AIcgdCommonCodegenNameConvention_1.ROP> implements eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConvention_1<eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConventionPropertySchemaMetadataNaming_1<?>, eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConventionPropertyStructureNaming_1<?>> {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdCommonCodegenNameConvention_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdCommonCodegenNameConvention_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public java.lang.Long getIndexesStartingFrom() { return (java.lang.Long) get_EffectiveField("IndexesStartingFrom"); }
    @Override public void setIndexesStartingFrom(java.lang.Long aIndexesStartingFrom) { set_RawField("IndexesStartingFrom", aIndexesStartingFrom); }
    @Override public java.lang.Long _getRaw_IndexesStartingFrom() { return (java.lang.Long) get_RawField("IndexesStartingFrom"); }
    @Override public boolean _isPresent_IndexesStartingFrom() { return isPresent_Field("IndexesStartingFrom"); }
    @Override public void _unset_IndexesStartingFrom() { unset_Field("IndexesStartingFrom"); }
    @Override public java.lang.String getName() { return (java.lang.String) get_EffectiveField("Name"); }
    @Override public void setName(java.lang.String aName) { set_RawField("Name", aName); }
    @Override public java.lang.String _getRaw_Name() { return (java.lang.String) get_RawField("Name"); }
    @Override public boolean _isPresent_Name() { return isPresent_Field("Name"); }
    @Override public void _unset_Name() { unset_Field("Name"); }
    @Override public void _setEmpty_Name() { set_EmptyField("Name"); }
    @Override public boolean _isEmpty_Name() { return isEmpty_Field("Name"); }
    @Override public eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConventionPropertySchemaMetadataNaming_1<?> getSchemaMetadataNaming() { return (eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConventionPropertySchemaMetadataNaming_1<?>) get_EffectiveField("SchemaMetadataNaming"); }
    @Override public void setSchemaMetadataNaming(eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConventionPropertySchemaMetadataNaming_1<?> aSchemaMetadataNaming) { set_RawField("SchemaMetadataNaming", aSchemaMetadataNaming); }
    @Override public eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConventionPropertySchemaMetadataNaming_1<?> _getRaw_SchemaMetadataNaming() { return (eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConventionPropertySchemaMetadataNaming_1<?>) get_RawField("SchemaMetadataNaming"); }
    @Override public boolean _isPresent_SchemaMetadataNaming() { return isPresent_Field("SchemaMetadataNaming"); }
    @Override public void _unset_SchemaMetadataNaming() { unset_Field("SchemaMetadataNaming"); }
    @Override public eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConventionPropertyStructureNaming_1<?> getStructureNaming() { return (eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConventionPropertyStructureNaming_1<?>) get_EffectiveField("StructureNaming"); }
    @Override public void setStructureNaming(eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConventionPropertyStructureNaming_1<?> aStructureNaming) { set_RawField("StructureNaming", aStructureNaming); }
    @Override public eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConventionPropertyStructureNaming_1<?> _getRaw_StructureNaming() { return (eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConventionPropertyStructureNaming_1<?>) get_RawField("StructureNaming"); }
    @Override public boolean _isPresent_StructureNaming() { return isPresent_Field("StructureNaming"); }
    @Override public void _unset_StructureNaming() { unset_Field("StructureNaming"); }
    /** Live, non-writable projection of AIigCommonCodegenNameConvention_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdCommonCodegenNameConvention_1> implements eu.algites.tool.codegen.common.naming.AIigCommonCodegenNameConvention_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdCommonCodegenNameConvention_1 aOwner) { super(aOwner); }
        /** Read IndexesStartingFrom without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.Long getIndexesStartingFrom() { return (java.lang.Long) getReadOnlyEffectiveField("IndexesStartingFrom"); }
        /** Read Name without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.String getName() { return (java.lang.String) getReadOnlyEffectiveField("Name"); }
        /** Read SchemaMetadataNaming without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.common.naming.AIigCommonCodegenNameConventionPropertySchemaMetadataNaming_1 getSchemaMetadataNaming() { return (eu.algites.tool.codegen.common.naming.AIigCommonCodegenNameConventionPropertySchemaMetadataNaming_1) getReadOnlyEffectiveField("SchemaMetadataNaming"); }
        /** Read StructureNaming without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.common.naming.AIigCommonCodegenNameConventionPropertyStructureNaming_1 getStructureNaming() { return (eu.algites.tool.codegen.common.naming.AIigCommonCodegenNameConventionPropertyStructureNaming_1) getReadOnlyEffectiveField("StructureNaming"); }
    }
}
