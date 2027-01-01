package eu.algites.tool.codegen.defs.model.impl;

@eu.algites.lib.data.dataobject.AIaDataObject()
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigElementListChildVariantMap4_1.class})
public final class AIcgdElementListChildVariantMap4_1 extends eu.algites.tool.codegen.defs.model.impl.AIcgdElementListChild_1<AIcgdElementListChildVariantMap4_1, AIcgdElementListChildVariantMap4_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdElementListChildVariantMap4_1<eu.algites.tool.codegen.defs.model.impl.intf.AIigdMap_1<?>> {
    private final ROP readOnlyProxy = new ROP(this);
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    public AIcgdElementListChildVariantMap4_1() { super(); }
    public AIcgdElementListChildVariantMap4_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdMap_1<?> getMap() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdMap_1<?>) get_EffectiveField("Map"); }
    @Override public void setMap(eu.algites.tool.codegen.defs.model.impl.intf.AIigdMap_1<?> aMap) { set_RawField("Map", aMap); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdMap_1<?> _getRaw_Map() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdMap_1<?>) get_RawField("Map"); }
    @Override public boolean _isPresent_Map() { return isPresent_Field("Map"); }
    @Override public void _unset_Map() { unset_Field("Map"); }
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdElementListChildVariantMap4_1> implements eu.algites.tool.codegen.defs.model.AIigElementListChildVariantMap4_1 {
        private ROP(AIcgdElementListChildVariantMap4_1 aOwner) { super(aOwner); }
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigMap_1 getMap() { return (eu.algites.tool.codegen.defs.model.AIigMap_1) getReadOnlyEffectiveField("Map"); }
    }
}
