package eu.algites.tool.codegen.defs.model.impl;

@eu.algites.lib.data.dataobject.AIaDataObject()
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigTypeReferenceVariantSourceReference1_1.class})
public final class AIcgdTypeReferenceVariantSourceReference1_1 extends eu.algites.tool.codegen.defs.model.impl.AIcgdTypeReference_1<AIcgdTypeReferenceVariantSourceReference1_1, AIcgdTypeReferenceVariantSourceReference1_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeReferenceVariantSourceReference1_1<eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceTypeReference_1> {
    private final ROP readOnlyProxy = new ROP(this);
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    public AIcgdTypeReferenceVariantSourceReference1_1() { super(); }
    public AIcgdTypeReferenceVariantSourceReference1_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceTypeReference_1 getSourceReference() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceTypeReference_1) get_EffectiveField("SourceReference"); }
    @Override public void setSourceReference(eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceTypeReference_1 aSourceReference) { set_RawField("SourceReference", aSourceReference); }
    @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceTypeReference_1 _getRaw_SourceReference() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceTypeReference_1) get_RawField("SourceReference"); }
    @Override public boolean _isPresent_SourceReference() { return isPresent_Field("SourceReference"); }
    @Override public void _unset_SourceReference() { unset_Field("SourceReference"); }
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdTypeReferenceVariantSourceReference1_1> implements eu.algites.tool.codegen.defs.model.AIigTypeReferenceVariantSourceReference1_1 {
        private ROP(AIcgdTypeReferenceVariantSourceReference1_1 aOwner) { super(aOwner); }
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigSourceTypeReference_1 getSourceReference() { return (eu.algites.tool.codegen.defs.model.AIigSourceTypeReference_1) getReadOnlyEffectiveField("SourceReference"); }
    }
}
