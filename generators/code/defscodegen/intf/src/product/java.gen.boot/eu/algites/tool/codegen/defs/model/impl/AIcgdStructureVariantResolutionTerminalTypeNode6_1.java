package eu.algites.tool.codegen.defs.model.impl;

@eu.algites.lib.data.dataobject.AIaDataObject()
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigStructureVariantResolutionTerminalTypeNode6_1.class})
public final class AIcgdStructureVariantResolutionTerminalTypeNode6_1 extends eu.algites.tool.codegen.defs.model.impl.AIcgdStructure_1<AIcgdStructureVariantResolutionTerminalTypeNode6_1, AIcgdStructureVariantResolutionTerminalTypeNode6_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdStructureVariantResolutionTerminalTypeNode6_1<eu.algites.tool.codegen.defs.model.impl.intf.AIigdResolutionTerminalTypeNode_1> {
    private final ROP readOnlyProxy = new ROP(this);
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    public AIcgdStructureVariantResolutionTerminalTypeNode6_1() { super(); }
    public AIcgdStructureVariantResolutionTerminalTypeNode6_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdResolutionTerminalTypeNode_1 getResolutionTerminalTypeNode() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdResolutionTerminalTypeNode_1) get_EffectiveField("ResolutionTerminalTypeNode"); }
    @Override public void setResolutionTerminalTypeNode(eu.algites.tool.codegen.defs.model.impl.intf.AIigdResolutionTerminalTypeNode_1 aResolutionTerminalTypeNode) { set_RawField("ResolutionTerminalTypeNode", aResolutionTerminalTypeNode); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdResolutionTerminalTypeNode_1 _getRaw_ResolutionTerminalTypeNode() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdResolutionTerminalTypeNode_1) get_RawField("ResolutionTerminalTypeNode"); }
    @Override public boolean _isPresent_ResolutionTerminalTypeNode() { return isPresent_Field("ResolutionTerminalTypeNode"); }
    @Override public void _unset_ResolutionTerminalTypeNode() { unset_Field("ResolutionTerminalTypeNode"); }
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdStructureVariantResolutionTerminalTypeNode6_1> implements eu.algites.tool.codegen.defs.model.AIigStructureVariantResolutionTerminalTypeNode6_1 {
        private ROP(AIcgdStructureVariantResolutionTerminalTypeNode6_1 aOwner) { super(aOwner); }
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigResolutionTerminalTypeNode_1 getResolutionTerminalTypeNode() { return (eu.algites.tool.codegen.defs.model.AIigResolutionTerminalTypeNode_1) getReadOnlyEffectiveField("ResolutionTerminalTypeNode"); }
    }
}
