package eu.algites.tool.codegen.defs.model.impl;

@eu.algites.lib.data.dataobject.AIaDataObject()
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigElementListChildVariantList3_1.class})
public final class AIcgdElementListChildVariantList3_1 extends eu.algites.tool.codegen.defs.model.impl.AIcgdElementListChild_1<AIcgdElementListChildVariantList3_1, AIcgdElementListChildVariantList3_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdElementListChildVariantList3_1<eu.algites.tool.codegen.defs.model.impl.intf.AIigdCollectionNode_1<?, ?>> {
    private final ROP readOnlyProxy = new ROP(this);
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    public AIcgdElementListChildVariantList3_1() { super(); }
    public AIcgdElementListChildVariantList3_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdCollectionNode_1<?, ?> getList() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdCollectionNode_1<?, ?>) get_EffectiveField("List"); }
    @Override public void setList(eu.algites.tool.codegen.defs.model.impl.intf.AIigdCollectionNode_1<?, ?> aList) { set_RawField("List", aList); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdCollectionNode_1<?, ?> _getRaw_List() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdCollectionNode_1<?, ?>) get_RawField("List"); }
    @Override public boolean _isPresent_List() { return isPresent_Field("List"); }
    @Override public void _unset_List() { unset_Field("List"); }
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdElementListChildVariantList3_1> implements eu.algites.tool.codegen.defs.model.AIigElementListChildVariantList3_1 {
        private ROP(AIcgdElementListChildVariantList3_1 aOwner) { super(aOwner); }
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigCollectionNode_1 getList() { return (eu.algites.tool.codegen.defs.model.AIigCollectionNode_1) getReadOnlyEffectiveField("List"); }
    }
}
