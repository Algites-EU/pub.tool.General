package eu.algites.tool.codegen.defs.model.impl.intf;

@eu.algites.lib.data.dataobject.AIaDataObject()
public non-sealed interface AIigdElementListChildVariantElement1_1<TElement extends eu.algites.tool.codegen.defs.model.impl.intf.AIigdElement_1<?, ?, ?>> extends eu.algites.tool.codegen.defs.model.AIigElementListChildVariantElement1_1, eu.algites.tool.codegen.defs.model.impl.intf.AIigdElementListChild_1, eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject {
    @Override TElement getElement();
    void setElement(TElement aElement);
    TElement _getRaw_Element();
    boolean _isPresent_Element();
    void _unset_Element();
}
