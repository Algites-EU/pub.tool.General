package eu.algites.tool.codegen.defs.model.impl.intf;

@eu.algites.lib.data.dataobject.AIaDataObject()
public non-sealed interface AIigdTypeReferenceVariantTypeIdentity2_1<TTypeIdentity extends eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeIdentity_1<?, ?>> extends eu.algites.tool.codegen.defs.model.AIigTypeReferenceVariantTypeIdentity2_1, eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeReference_1, eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject {
    @Override TTypeIdentity getTypeIdentity();
    void setTypeIdentity(TTypeIdentity aTypeIdentity);
    TTypeIdentity _getRaw_TypeIdentity();
    boolean _isPresent_TypeIdentity();
    void _unset_TypeIdentity();
}
