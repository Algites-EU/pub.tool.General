package eu.algites.tool.codegen.common.naming.impl;

/** Generated mutable implementation of AIigCommonCodegenNameConventionsTypePropertyNameConventions_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "CommonCodegenNameConventionsTypePropertyNameConventions", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "", namespaceLocalName = "generators/code/common/src/product/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd/schema/CommonCodegenNameConventionsType/complexContent/extension/sequence/sequence/0/sequence/sequence/0#synthetic:synthetic_property_type")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.common.naming.AIigCommonCodegenNameConventionsTypePropertyNameConventions_1.class})
public class AIcgdCommonCodegenNameConventionsTypePropertyNameConventions_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdCommonCodegenNameConventionsTypePropertyNameConventions_1, AIcgdCommonCodegenNameConventionsTypePropertyNameConventions_1.ROP> implements eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConventionsTypePropertyNameConventions_1<eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConvention_1<?, ?>> {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdCommonCodegenNameConventionsTypePropertyNameConventions_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdCommonCodegenNameConventionsTypePropertyNameConventions_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public eu.algites.lib.common.list.AIiMultiMappedList<eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConvention_1<?, ?>> getNameConventionList() { return (eu.algites.lib.common.list.AIiMultiMappedList<eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConvention_1<?, ?>>) get_OrCreateCollectionField("NameConventionList", true); }
    @Override public eu.algites.lib.common.list.AIiMultiMappedList<eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConvention_1<?, ?>> _getRaw_NameConventionList() { return (eu.algites.lib.common.list.AIiMultiMappedList<eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConvention_1<?, ?>>) get_RawField("NameConventionList"); }
    @Override public boolean _isPresent_NameConventionList() { return isPresent_Field("NameConventionList"); }
    @Override public void _unset_NameConventionList() { unset_Field("NameConventionList"); }
    /** Live, non-writable projection of AIigCommonCodegenNameConventionsTypePropertyNameConventions_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdCommonCodegenNameConventionsTypePropertyNameConventions_1> implements eu.algites.tool.codegen.common.naming.AIigCommonCodegenNameConventionsTypePropertyNameConventions_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdCommonCodegenNameConventionsTypePropertyNameConventions_1 aOwner) { super(aOwner); }
        /** Read NameConventionList without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.lib.common.list.AIiMultiMappedList<? extends eu.algites.tool.codegen.common.naming.AIigCommonCodegenNameConvention_1> getNameConventionList() { return (eu.algites.lib.common.list.AIiMultiMappedList<? extends eu.algites.tool.codegen.common.naming.AIigCommonCodegenNameConvention_1>) getReadOnlyCollectionField("NameConventionList", true); }
    }
}
