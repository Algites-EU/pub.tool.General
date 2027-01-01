package eu.algites.tool.codegen.defs.model.impl;

@eu.algites.lib.data.dataobject.AIaDataObject()
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigStructureVariantType1_1.class})
public final class AIcgdStructureVariantType1_1 extends eu.algites.tool.codegen.defs.model.impl.AIcgdStructure_1<AIcgdStructureVariantType1_1, AIcgdStructureVariantType1_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdStructureVariantType1_1<eu.algites.tool.codegen.defs.model.impl.intf.AIigdType_1<?, ?>> {
    private final ROP readOnlyProxy = new ROP(this);
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    public AIcgdStructureVariantType1_1() { super(); }
    public AIcgdStructureVariantType1_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdType_1<?, ?> getType() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdType_1<?, ?>) get_EffectiveField("Type"); }
    @Override public void setType(eu.algites.tool.codegen.defs.model.impl.intf.AIigdType_1<?, ?> aType) { set_RawField("Type", aType); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdType_1<?, ?> _getRaw_Type() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdType_1<?, ?>) get_RawField("Type"); }
    @Override public boolean _isPresent_Type() { return isPresent_Field("Type"); }
    @Override public void _unset_Type() { unset_Field("Type"); }
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdStructureVariantType1_1> implements eu.algites.tool.codegen.defs.model.AIigStructureVariantType1_1 {
        private ROP(AIcgdStructureVariantType1_1 aOwner) { super(aOwner); }
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigType_1 getType() { return (eu.algites.tool.codegen.defs.model.AIigType_1) getReadOnlyEffectiveField("Type"); }
    }
}
