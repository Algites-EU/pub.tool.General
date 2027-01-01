package eu.algites.tool.codegen.defs.model.impl.intf;

@eu.algites.lib.data.dataobject.AIaDataObject()
public non-sealed interface AIigdStructureVariantEnum7_1<TEnum extends eu.algites.tool.codegen.defs.model.impl.intf.AIigdEnum_1<?>> extends eu.algites.tool.codegen.defs.model.AIigStructureVariantEnum7_1, eu.algites.tool.codegen.defs.model.impl.intf.AIigdStructure_1, eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject {
    @Override TEnum getEnum();
    void setEnum(TEnum aEnum);
    TEnum _getRaw_Enum();
    boolean _isPresent_Enum();
    void _unset_Enum();
}
