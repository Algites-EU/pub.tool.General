package eu.algites.tool.codegen.sdo.naming.impl;

/** Generated mutable implementation of AIigSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "SdoCodegenNameConventionsTypePropertySdoCodegenNameConventions", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "", namespaceLocalName = "generators/code/sdocodegen/intf/src/product/xmldefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.xsd/schema/SdoCodegenNameConventionsType/complexContent/extension/sequence/sequence/0#synthetic:synthetic_property_type")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.sdo.naming.AIigSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1.class})
public class AIcgdSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1, AIcgdSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1.ROP> implements eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1<eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdoCodegenNameConventionsTypePropertyNameConventions_1<?>> {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdoCodegenNameConventionsTypePropertyNameConventions_1<?> getNameConventions() { return (eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdoCodegenNameConventionsTypePropertyNameConventions_1<?>) get_EffectiveField("NameConventions"); }
    @Override public void setNameConventions(eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdoCodegenNameConventionsTypePropertyNameConventions_1<?> aNameConventions) { set_RawField("NameConventions", aNameConventions); }
    @Override public eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdoCodegenNameConventionsTypePropertyNameConventions_1<?> _getRaw_NameConventions() { return (eu.algites.tool.codegen.sdo.naming.impl.intf.AIigdSdoCodegenNameConventionsTypePropertyNameConventions_1<?>) get_RawField("NameConventions"); }
    @Override public boolean _isPresent_NameConventions() { return isPresent_Field("NameConventions"); }
    @Override public void _unset_NameConventions() { unset_Field("NameConventions"); }
    /** Live, non-writable projection of AIigSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1> implements eu.algites.tool.codegen.sdo.naming.AIigSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1 aOwner) { super(aOwner); }
        /** Read NameConventions without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.sdo.naming.AIigSdoCodegenNameConventionsTypePropertyNameConventions_1 getNameConventions() { return (eu.algites.tool.codegen.sdo.naming.AIigSdoCodegenNameConventionsTypePropertyNameConventions_1) getReadOnlyEffectiveField("NameConventions"); }
    }
}
