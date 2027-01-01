package eu.algites.tool.codegen.defs.model.impl.intf;

@eu.algites.lib.data.dataobject.AIaDataObject()
public non-sealed interface AIigdElementListChildVariantList3_1<TList extends eu.algites.tool.codegen.defs.model.impl.intf.AIigdCollectionNode_1<?, ?>> extends eu.algites.tool.codegen.defs.model.AIigElementListChildVariantList3_1, eu.algites.tool.codegen.defs.model.impl.intf.AIigdElementListChild_1, eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject {
    @Override TList getList();
    void setList(TList aList);
    TList _getRaw_List();
    boolean _isPresent_List();
    void _unset_List();
}
