package eu.algites.tool.codegen.defs.model.impl.intf;

@eu.algites.lib.data.dataobject.AIaDataObject()
public non-sealed interface AIigdElementListChildVariantMap4_1<TMap extends eu.algites.tool.codegen.defs.model.impl.intf.AIigdMap_1<?>> extends eu.algites.tool.codegen.defs.model.AIigElementListChildVariantMap4_1, eu.algites.tool.codegen.defs.model.impl.intf.AIigdElementListChild_1, eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject {
    @Override TMap getMap();
    void setMap(TMap aMap);
    TMap _getRaw_Map();
    boolean _isPresent_Map();
    void _unset_Map();
}
