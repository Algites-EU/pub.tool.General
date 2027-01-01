package eu.algites.tool.codegen.defs.model.impl;

@eu.algites.lib.data.dataobject.AIaDataObject()
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigTypeContentVariantReference2_1.class})
public final class AIcgdTypeContentVariantReference2_1 extends eu.algites.tool.codegen.defs.model.impl.AIcgdTypeContent_1<AIcgdTypeContentVariantReference2_1, AIcgdTypeContentVariantReference2_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeContentVariantReference2_1 {
    private final ROP readOnlyProxy = new ROP(this);
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    public AIcgdTypeContentVariantReference2_1() { super(); }
    public AIcgdTypeContentVariantReference2_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigTypeReference_1 getReference() { return (eu.algites.tool.codegen.defs.model.AIigTypeReference_1) get_EffectiveField("Reference"); }
    @Override public void setReference(eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeReference_1 aReference) { set_RawField("Reference", aReference); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeReference_1 _getRaw_Reference() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeReference_1) get_RawField("Reference"); }
    @Override public boolean _isPresent_Reference() { return isPresent_Field("Reference"); }
    @Override public void _unset_Reference() { unset_Field("Reference"); }
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdTypeContentVariantReference2_1> implements eu.algites.tool.codegen.defs.model.AIigTypeContentVariantReference2_1 {
        private ROP(AIcgdTypeContentVariantReference2_1 aOwner) { super(aOwner); }
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigTypeReference_1 getReference() { return (eu.algites.tool.codegen.defs.model.AIigTypeReference_1) getReadOnlyEffectiveField("Reference"); }
    }
}
