"""Generated SmartDataObject implementation for AIigElementListChildVariantList3_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_collection_node_1 import AIigCollectionNode_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_collection_node_1 import AIigdCollectionNode_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_element_list_child_variant_list3_1 import AIigdElementListChildVariantList3_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_element_list_child_variant_list3_1 import AIigElementListChildVariantList3_1
from eu.algites.tool.codegen.defs.model.impl.aicgd_element_list_child_1 import AIcgdElementListChild_1
from typing import final


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigElementListChildVariantList3_1,))
@final
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIcgdElementListChildVariantList3_1(AIcgdElementListChild_1, AIigdElementListChildVariantList3_1['AIigdCollectionNode_1']):
    """Generated implementation of all effective contract fields."""

    def getList(self) -> AIigdCollectionNode_1:
        return self.get_EffectiveField('List')

    def setList(self, a_value: AIigdCollectionNode_1) -> None:
        self.set_RawField('List', a_value)

    def _getRaw_List(self) -> AIigdCollectionNode_1:
        return self.get_RawField('List')

    def _isPresent_List(self) -> bool:
        return self.isPresent_Field('List')

    def _unset_List(self) -> None:
        self.unset_Field('List')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdElementListChildVariantList3_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigElementListChildVariantList3_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getList(self) -> AIigCollectionNode_1:
            """Return a non-mutating read-only view of List."""
            return self._getReadOnlyEffectiveField('List')
