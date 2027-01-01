package eu.algites.tool.codegen.sdo.naming.impl;

/** Generated mutable implementation of AIigSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "SdocodegenNamingConventionsPropertySdoCodegenNameConventions", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "generators/code/sdocodegen/intf/src/product/jsondefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.jsondef.schema.json#/properties/SdoCodegenNameConventions#synthetic:synthetic_property_type", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "generators/code/sdocodegen/intf/src/product/yamldefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.yamldef.schema.json#/properties/SdoCodegenNameConventions#synthetic:synthetic_property_type", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.sdo.naming.AIigSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1.class})
public class AIcgdSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1, AIcgdSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1.ROP> implements eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1<eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdocodegenNamingConventionsPropertyNameConventions_1<?>> {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdocodegenNamingConventionsPropertyNameConventions_1<?> getNameConventions() { return (eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdocodegenNamingConventionsPropertyNameConventions_1<?>) get_EffectiveField("NameConventions"); }
    @Override public void setNameConventions(eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdocodegenNamingConventionsPropertyNameConventions_1<?> aNameConventions) { set_RawField("NameConventions", aNameConventions); }
    @Override public eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdocodegenNamingConventionsPropertyNameConventions_1<?> _getRaw_NameConventions() { return (eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdocodegenNamingConventionsPropertyNameConventions_1<?>) get_RawField("NameConventions"); }
    @Override public boolean _isPresent_NameConventions() { return isPresent_Field("NameConventions"); }
    @Override public void _unset_NameConventions() { unset_Field("NameConventions"); }
    /** Live, non-writable projection of AIigSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1> implements eu.algites.tool.codegen.sdo.naming.AIigSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1 aOwner) { super(aOwner); }
        /** Read NameConventions without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.sdo.naming.AIigSdocodegenNamingConventionsPropertyNameConventions_1 getNameConventions() { return (eu.algites.tool.codegen.sdo.naming.AIigSdocodegenNamingConventionsPropertyNameConventions_1) getReadOnlyEffectiveField("NameConventions"); }
    }
}
