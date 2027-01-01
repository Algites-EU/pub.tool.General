package eu.algites.tool.codegen.defs.model.impl.intf;

@eu.algites.lib.data.dataobject.AIaDataObject()
public non-sealed interface AIigdTypeContentVariantReference2_1 extends eu.algites.tool.codegen.defs.model.AIigTypeContentVariantReference2_1, eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeContent_1, eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject {
    void setReference(eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeReference_1 aReference);
    eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeReference_1 _getRaw_Reference();
    boolean _isPresent_Reference();
    void _unset_Reference();
}
