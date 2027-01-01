package eu.algites.tool.codegen.defs.model.impl;

@eu.algites.lib.data.dataobject.AIaDataObject()
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigElementListChildVariantElement1_1.class})
public final class AIcgdElementListChildVariantElement1_1 extends eu.algites.tool.codegen.defs.model.impl.AIcgdElementListChild_1<AIcgdElementListChildVariantElement1_1, AIcgdElementListChildVariantElement1_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdElementListChildVariantElement1_1<eu.algites.tool.codegen.defs.model.impl.intf.AIigdElement_1<?, ?, ?>> {
    private final ROP readOnlyProxy = new ROP(this);
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    public AIcgdElementListChildVariantElement1_1() { super(); }
    public AIcgdElementListChildVariantElement1_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdElement_1<?, ?, ?> getElement() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdElement_1<?, ?, ?>) get_EffectiveField("Element"); }
    @Override public void setElement(eu.algites.tool.codegen.defs.model.impl.intf.AIigdElement_1<?, ?, ?> aElement) { set_RawField("Element", aElement); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdElement_1<?, ?, ?> _getRaw_Element() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdElement_1<?, ?, ?>) get_RawField("Element"); }
    @Override public boolean _isPresent_Element() { return isPresent_Field("Element"); }
    @Override public void _unset_Element() { unset_Field("Element"); }
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdElementListChildVariantElement1_1> implements eu.algites.tool.codegen.defs.model.AIigElementListChildVariantElement1_1 {
        private ROP(AIcgdElementListChildVariantElement1_1 aOwner) { super(aOwner); }
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigElement_1 getElement() { return (eu.algites.tool.codegen.defs.model.AIigElement_1) getReadOnlyEffectiveField("Element"); }
    }
}
