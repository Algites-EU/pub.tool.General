package eu.algites.tool.codegen.defs.model.impl;

@eu.algites.lib.data.dataobject.AIaDataObject()
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigStructureVariantEnum7_1.class})
public final class AIcgdStructureVariantEnum7_1 extends eu.algites.tool.codegen.defs.model.impl.AIcgdStructure_1<AIcgdStructureVariantEnum7_1, AIcgdStructureVariantEnum7_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdStructureVariantEnum7_1<eu.algites.tool.codegen.defs.model.impl.intf.AIigdEnum_1<?>> {
    private final ROP readOnlyProxy = new ROP(this);
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    public AIcgdStructureVariantEnum7_1() { super(); }
    public AIcgdStructureVariantEnum7_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdEnum_1<?> getEnum() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdEnum_1<?>) get_EffectiveField("Enum"); }
    @Override public void setEnum(eu.algites.tool.codegen.defs.model.impl.intf.AIigdEnum_1<?> aEnum) { set_RawField("Enum", aEnum); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdEnum_1<?> _getRaw_Enum() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdEnum_1<?>) get_RawField("Enum"); }
    @Override public boolean _isPresent_Enum() { return isPresent_Field("Enum"); }
    @Override public void _unset_Enum() { unset_Field("Enum"); }
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdStructureVariantEnum7_1> implements eu.algites.tool.codegen.defs.model.AIigStructureVariantEnum7_1 {
        private ROP(AIcgdStructureVariantEnum7_1 aOwner) { super(aOwner); }
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigEnum_1 getEnum() { return (eu.algites.tool.codegen.defs.model.AIigEnum_1) getReadOnlyEffectiveField("Enum"); }
    }
}
