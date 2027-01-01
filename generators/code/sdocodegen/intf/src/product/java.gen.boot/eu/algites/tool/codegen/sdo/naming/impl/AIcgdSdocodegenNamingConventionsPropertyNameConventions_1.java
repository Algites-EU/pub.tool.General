package eu.algites.tool.codegen.sdo.naming.impl;

/** Generated mutable implementation of AIigSdocodegenNamingConventionsPropertyNameConventions_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "SdocodegenNamingConventionsPropertyNameConventions", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "generators/code/sdocodegen/intf/src/product/jsondefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.jsondef.schema.json#/properties/SdoCodegenNameConventions/properties/NameConventions#synthetic:synthetic_property_type", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "generators/code/sdocodegen/intf/src/product/yamldefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.yamldef.schema.json#/properties/SdoCodegenNameConventions/properties/NameConventions#synthetic:synthetic_property_type", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.sdo.naming.AIigSdocodegenNamingConventionsPropertyNameConventions_1.class})
public class AIcgdSdocodegenNamingConventionsPropertyNameConventions_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdSdocodegenNamingConventionsPropertyNameConventions_1, AIcgdSdocodegenNamingConventionsPropertyNameConventions_1.ROP> implements eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdocodegenNamingConventionsPropertyNameConventions_1<eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdoCodegenNameConvention_1<?>> {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdSdocodegenNamingConventionsPropertyNameConventions_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdSdocodegenNamingConventionsPropertyNameConventions_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public eu.algites.lib.common.list.AIiMultiMappedList<eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdoCodegenNameConvention_1<?>> getNameConventionList() { return (eu.algites.lib.common.list.AIiMultiMappedList<eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdoCodegenNameConvention_1<?>>) get_OrCreateCollectionField("NameConventionList", true); }
    @Override public eu.algites.lib.common.list.AIiMultiMappedList<eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdoCodegenNameConvention_1<?>> _getRaw_NameConventionList() { return (eu.algites.lib.common.list.AIiMultiMappedList<eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdoCodegenNameConvention_1<?>>) get_RawField("NameConventionList"); }
    @Override public boolean _isPresent_NameConventionList() { return isPresent_Field("NameConventionList"); }
    @Override public void _unset_NameConventionList() { unset_Field("NameConventionList"); }
    /** Live, non-writable projection of AIigSdocodegenNamingConventionsPropertyNameConventions_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdSdocodegenNamingConventionsPropertyNameConventions_1> implements eu.algites.tool.codegen.sdo.naming.AIigSdocodegenNamingConventionsPropertyNameConventions_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdSdocodegenNamingConventionsPropertyNameConventions_1 aOwner) { super(aOwner); }
        /** Read NameConventionList without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.lib.common.list.AIiMultiMappedList<? extends eu.algites.tool.codegen.sdo.naming.AIigSdoCodegenNameConvention_1> getNameConventionList() { return (eu.algites.lib.common.list.AIiMultiMappedList<? extends eu.algites.tool.codegen.sdo.naming.AIigSdoCodegenNameConvention_1>) getReadOnlyCollectionField("NameConventionList", true); }
    }
}
