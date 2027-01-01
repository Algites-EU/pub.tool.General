package eu.algites.tool.codegen.defs.model.impl.intf;

@eu.algites.lib.data.dataobject.AIaDataObject()
public non-sealed interface AIigdTypeReferenceVariantSourceReference1_1<TSourceReference extends eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceTypeReference_1> extends eu.algites.tool.codegen.defs.model.AIigTypeReferenceVariantSourceReference1_1, eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeReference_1, eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject {
    @Override TSourceReference getSourceReference();
    void setSourceReference(TSourceReference aSourceReference);
    TSourceReference _getRaw_SourceReference();
    boolean _isPresent_SourceReference();
    void _unset_SourceReference();
}
