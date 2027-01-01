package eu.algites.tool.codegen.defs.model.impl;

@eu.algites.lib.data.dataobject.AIaDataObject()
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigTypeReferenceVariantTypeIdentity2_1.class})
public final class AIcgdTypeReferenceVariantTypeIdentity2_1 extends eu.algites.tool.codegen.defs.model.impl.AIcgdTypeReference_1<AIcgdTypeReferenceVariantTypeIdentity2_1, AIcgdTypeReferenceVariantTypeIdentity2_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeReferenceVariantTypeIdentity2_1<eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeIdentity_1<?, ?>> {
    private final ROP readOnlyProxy = new ROP(this);
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    public AIcgdTypeReferenceVariantTypeIdentity2_1() { super(); }
    public AIcgdTypeReferenceVariantTypeIdentity2_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeIdentity_1<?, ?> getTypeIdentity() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeIdentity_1<?, ?>) get_EffectiveField("TypeIdentity"); }
    @Override public void setTypeIdentity(eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeIdentity_1<?, ?> aTypeIdentity) { set_RawField("TypeIdentity", aTypeIdentity); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeIdentity_1<?, ?> _getRaw_TypeIdentity() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeIdentity_1<?, ?>) get_RawField("TypeIdentity"); }
    @Override public boolean _isPresent_TypeIdentity() { return isPresent_Field("TypeIdentity"); }
    @Override public void _unset_TypeIdentity() { unset_Field("TypeIdentity"); }
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdTypeReferenceVariantTypeIdentity2_1> implements eu.algites.tool.codegen.defs.model.AIigTypeReferenceVariantTypeIdentity2_1 {
        private ROP(AIcgdTypeReferenceVariantTypeIdentity2_1 aOwner) { super(aOwner); }
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigTypeIdentity_1 getTypeIdentity() { return (eu.algites.tool.codegen.defs.model.AIigTypeIdentity_1) getReadOnlyEffectiveField("TypeIdentity"); }
    }
}
