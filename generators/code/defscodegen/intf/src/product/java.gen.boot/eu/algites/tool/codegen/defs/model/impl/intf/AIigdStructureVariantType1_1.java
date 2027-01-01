package eu.algites.tool.codegen.defs.model.impl.intf;

@eu.algites.lib.data.dataobject.AIaDataObject()
public non-sealed interface AIigdStructureVariantType1_1<TType extends eu.algites.tool.codegen.defs.model.impl.intf.AIigdType_1<?, ?>> extends eu.algites.tool.codegen.defs.model.AIigStructureVariantType1_1, eu.algites.tool.codegen.defs.model.impl.intf.AIigdStructure_1, eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject {
    @Override TType getType();
    void setType(TType aType);
    TType _getRaw_Type();
    boolean _isPresent_Type();
    void _unset_Type();
}
