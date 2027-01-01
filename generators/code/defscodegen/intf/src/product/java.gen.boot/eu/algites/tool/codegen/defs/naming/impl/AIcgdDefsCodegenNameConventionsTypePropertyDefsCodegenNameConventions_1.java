package eu.algites.tool.codegen.defs.naming.impl;

/** Generated mutable implementation of AIigDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "DefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "", namespaceLocalName = "generators/code/defscodegen/intf/src/product/xmldefs/eu/algites/tool/codegen/defs/naming/defscodegen-naming-conventions_1.xsd/schema/DefsCodegenNameConventionsType/complexContent/extension/sequence/sequence/0#synthetic:synthetic_property_type")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.naming.AIigDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1.class})
public class AIcgdDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1, AIcgdDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1.ROP> implements eu.algites.tool.codegen.defs.naming.impl.intf.AIigdDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1<eu.algites.tool.codegen.defs.naming.impl.intf.AIigdDefsCodegenNameConventionsTypePropertyNameConventions_1<?>> {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public eu.algites.tool.codegen.defs.naming.impl.intf.AIigdDefsCodegenNameConventionsTypePropertyNameConventions_1<?> getNameConventions() { return (eu.algites.tool.codegen.defs.naming.impl.intf.AIigdDefsCodegenNameConventionsTypePropertyNameConventions_1<?>) get_EffectiveField("NameConventions"); }
    @Override public void setNameConventions(eu.algites.tool.codegen.defs.naming.impl.intf.AIigdDefsCodegenNameConventionsTypePropertyNameConventions_1<?> aNameConventions) { set_RawField("NameConventions", aNameConventions); }
    @Override public eu.algites.tool.codegen.defs.naming.impl.intf.AIigdDefsCodegenNameConventionsTypePropertyNameConventions_1<?> _getRaw_NameConventions() { return (eu.algites.tool.codegen.defs.naming.impl.intf.AIigdDefsCodegenNameConventionsTypePropertyNameConventions_1<?>) get_RawField("NameConventions"); }
    @Override public boolean _isPresent_NameConventions() { return isPresent_Field("NameConventions"); }
    @Override public void _unset_NameConventions() { unset_Field("NameConventions"); }
    /** Live, non-writable projection of AIigDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1> implements eu.algites.tool.codegen.defs.naming.AIigDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1 aOwner) { super(aOwner); }
        /** Read NameConventions without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.naming.AIigDefsCodegenNameConventionsTypePropertyNameConventions_1 getNameConventions() { return (eu.algites.tool.codegen.defs.naming.AIigDefsCodegenNameConventionsTypePropertyNameConventions_1) getReadOnlyEffectiveField("NameConventions"); }
    }
}
