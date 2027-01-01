package eu.algites.tool.codegen.defs.model.impl;

@eu.algites.lib.data.dataobject.AIaDataObject()
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigStructureVariantList4_1.class})
public final class AIcgdStructureVariantList4_1 extends eu.algites.tool.codegen.defs.model.impl.AIcgdStructure_1<AIcgdStructureVariantList4_1, AIcgdStructureVariantList4_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdStructureVariantList4_1<eu.algites.tool.codegen.defs.model.impl.intf.AIigdCollectionNode_1<?, ?>> {
    private final ROP readOnlyProxy = new ROP(this);
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    public AIcgdStructureVariantList4_1() { super(); }
    public AIcgdStructureVariantList4_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdCollectionNode_1<?, ?> getList() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdCollectionNode_1<?, ?>) get_EffectiveField("List"); }
    @Override public void setList(eu.algites.tool.codegen.defs.model.impl.intf.AIigdCollectionNode_1<?, ?> aList) { set_RawField("List", aList); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdCollectionNode_1<?, ?> _getRaw_List() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdCollectionNode_1<?, ?>) get_RawField("List"); }
    @Override public boolean _isPresent_List() { return isPresent_Field("List"); }
    @Override public void _unset_List() { unset_Field("List"); }
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdStructureVariantList4_1> implements eu.algites.tool.codegen.defs.model.AIigStructureVariantList4_1 {
        private ROP(AIcgdStructureVariantList4_1 aOwner) { super(aOwner); }
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigCollectionNode_1 getList() { return (eu.algites.tool.codegen.defs.model.AIigCollectionNode_1) getReadOnlyEffectiveField("List"); }
    }
}
