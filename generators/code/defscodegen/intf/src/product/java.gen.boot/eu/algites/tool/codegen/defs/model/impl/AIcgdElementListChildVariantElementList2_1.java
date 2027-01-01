package eu.algites.tool.codegen.defs.model.impl;

@eu.algites.lib.data.dataobject.AIaDataObject()
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigElementListChildVariantElementList2_1.class})
public final class AIcgdElementListChildVariantElementList2_1 extends eu.algites.tool.codegen.defs.model.impl.AIcgdElementListChild_1<AIcgdElementListChildVariantElementList2_1, AIcgdElementListChildVariantElementList2_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdElementListChildVariantElementList2_1<eu.algites.tool.codegen.defs.model.impl.intf.AIigdElementList_1<?>> {
    private final ROP readOnlyProxy = new ROP(this);
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    public AIcgdElementListChildVariantElementList2_1() { super(); }
    public AIcgdElementListChildVariantElementList2_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdElementList_1<?> getElementList() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdElementList_1<?>) get_EffectiveField("ElementList"); }
    @Override public void setElementList(eu.algites.tool.codegen.defs.model.impl.intf.AIigdElementList_1<?> aElementList) { set_RawField("ElementList", aElementList); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdElementList_1<?> _getRaw_ElementList() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdElementList_1<?>) get_RawField("ElementList"); }
    @Override public boolean _isPresent_ElementList() { return isPresent_Field("ElementList"); }
    @Override public void _unset_ElementList() { unset_Field("ElementList"); }
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdElementListChildVariantElementList2_1> implements eu.algites.tool.codegen.defs.model.AIigElementListChildVariantElementList2_1 {
        private ROP(AIcgdElementListChildVariantElementList2_1 aOwner) { super(aOwner); }
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigElementList_1 getElementList() { return (eu.algites.tool.codegen.defs.model.AIigElementList_1) getReadOnlyEffectiveField("ElementList"); }
    }
}
