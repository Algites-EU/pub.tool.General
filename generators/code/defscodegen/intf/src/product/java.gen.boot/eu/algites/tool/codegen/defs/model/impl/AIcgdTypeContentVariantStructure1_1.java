package eu.algites.tool.codegen.defs.model.impl;

@eu.algites.lib.data.dataobject.AIaDataObject()
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigTypeContentVariantStructure1_1.class})
public final class AIcgdTypeContentVariantStructure1_1 extends eu.algites.tool.codegen.defs.model.impl.AIcgdTypeContent_1<AIcgdTypeContentVariantStructure1_1, AIcgdTypeContentVariantStructure1_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeContentVariantStructure1_1 {
    private final ROP readOnlyProxy = new ROP(this);
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    public AIcgdTypeContentVariantStructure1_1() { super(); }
    public AIcgdTypeContentVariantStructure1_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigStructure_1 getStructure() { return (eu.algites.tool.codegen.defs.model.AIigStructure_1) get_EffectiveField("Structure"); }
    @Override public void setStructure(eu.algites.tool.codegen.defs.model.impl.intf.AIigdStructure_1 aStructure) { set_RawField("Structure", aStructure); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdStructure_1 _getRaw_Structure() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdStructure_1) get_RawField("Structure"); }
    @Override public boolean _isPresent_Structure() { return isPresent_Field("Structure"); }
    @Override public void _unset_Structure() { unset_Field("Structure"); }
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdTypeContentVariantStructure1_1> implements eu.algites.tool.codegen.defs.model.AIigTypeContentVariantStructure1_1 {
        private ROP(AIcgdTypeContentVariantStructure1_1 aOwner) { super(aOwner); }
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigStructure_1 getStructure() { return (eu.algites.tool.codegen.defs.model.AIigStructure_1) getReadOnlyEffectiveField("Structure"); }
    }
}
