package eu.algites.tool.codegen.common.naming.impl;

/** Generated mutable implementation of AIigGeneratedDataObjectMethodSchemaMetadataNamingRule_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "GeneratedDataObjectMethodSchemaMetadataNamingRule", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.common.naming.data-object-naming-conventions#/$defs/GeneratedDataObjectMethodSchemaMetadataNamingRule", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.common.naming.data-object-naming-conventions#/$defs/GeneratedDataObjectMethodSchemaMetadataNamingRule", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd", namespaceLocalName = "GeneratedDataObjectMethodSchemaMetadataNamingRule")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.common.naming.AIigGeneratedDataObjectMethodSchemaMetadataNamingRule_1.class})
public class AIcgdGeneratedDataObjectMethodSchemaMetadataNamingRule_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdGeneratedDataObjectMethodSchemaMetadataNamingRule_1, AIcgdGeneratedDataObjectMethodSchemaMetadataNamingRule_1.ROP> implements eu.algites.tool.codegen.common.naming.impl.intf.AIigdGeneratedDataObjectMethodSchemaMetadataNamingRule_1 {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdGeneratedDataObjectMethodSchemaMetadataNamingRule_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdGeneratedDataObjectMethodSchemaMetadataNamingRule_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public eu.algites.tool.codegen.common.naming.AIngGeneratedDataobjectSchemaMetadataKind_1 getStructuralRoleId() { return (eu.algites.tool.codegen.common.naming.AIngGeneratedDataobjectSchemaMetadataKind_1) get_EffectiveField("StructuralRoleId"); }
    @Override public void setStructuralRoleId(eu.algites.tool.codegen.common.naming.AIngGeneratedDataobjectSchemaMetadataKind_1 aStructuralRoleId) { set_RawField("StructuralRoleId", aStructuralRoleId); }
    @Override public eu.algites.tool.codegen.common.naming.AIngGeneratedDataobjectSchemaMetadataKind_1 _getRaw_StructuralRoleId() { return (eu.algites.tool.codegen.common.naming.AIngGeneratedDataobjectSchemaMetadataKind_1) get_RawField("StructuralRoleId"); }
    @Override public boolean _isPresent_StructuralRoleId() { return isPresent_Field("StructuralRoleId"); }
    @Override public void _unset_StructuralRoleId() { unset_Field("StructuralRoleId"); }
    @Override public java.lang.String getValue() { return (java.lang.String) get_EffectiveField("Value"); }
    @Override public void setValue(java.lang.String aValue) { set_RawField("Value", aValue); }
    @Override public java.lang.String _getRaw_Value() { return (java.lang.String) get_RawField("Value"); }
    @Override public boolean _isPresent_Value() { return isPresent_Field("Value"); }
    @Override public void _unset_Value() { unset_Field("Value"); }
    @Override public void _setEmpty_Value() { set_EmptyField("Value"); }
    @Override public boolean _isEmpty_Value() { return isEmpty_Field("Value"); }
    /** Live, non-writable projection of AIigGeneratedDataObjectMethodSchemaMetadataNamingRule_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdGeneratedDataObjectMethodSchemaMetadataNamingRule_1> implements eu.algites.tool.codegen.common.naming.AIigGeneratedDataObjectMethodSchemaMetadataNamingRule_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdGeneratedDataObjectMethodSchemaMetadataNamingRule_1 aOwner) { super(aOwner); }
        /** Read StructuralRoleId without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.common.naming.AIngGeneratedDataobjectSchemaMetadataKind_1 getStructuralRoleId() { return (eu.algites.tool.codegen.common.naming.AIngGeneratedDataobjectSchemaMetadataKind_1) getReadOnlyEffectiveField("StructuralRoleId"); }
        /** Read Value without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.String getValue() { return (java.lang.String) getReadOnlyEffectiveField("Value"); }
    }
}
