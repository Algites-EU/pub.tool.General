package eu.algites.tool.codegen.defs.model.impl.intf;

@eu.algites.lib.data.dataobject.AIaDataObject()
public non-sealed interface AIigdElementListChildVariantElementList2_1<TElementList extends eu.algites.tool.codegen.defs.model.impl.intf.AIigdElementList_1<?>> extends eu.algites.tool.codegen.defs.model.AIigElementListChildVariantElementList2_1, eu.algites.tool.codegen.defs.model.impl.intf.AIigdElementListChild_1, eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject {
    @Override TElementList getElementList();
    void setElementList(TElementList aElementList);
    TElementList _getRaw_ElementList();
    boolean _isPresent_ElementList();
    void _unset_ElementList();
}
