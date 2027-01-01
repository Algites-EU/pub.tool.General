"""Generated SmartDataObject implementation for AIigElementListChildVariantElement1_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_element_1 import AIigElement_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_element_1 import AIigdElement_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_element_list_child_variant_element1_1 import AIigdElementListChildVariantElement1_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_element_list_child_variant_element1_1 import AIigElementListChildVariantElement1_1
from eu.algites.tool.codegen.defs.model.impl.aicgd_element_list_child_1 import AIcgdElementListChild_1
from typing import final


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigElementListChildVariantElement1_1,))
@final
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIcgdElementListChildVariantElement1_1(AIcgdElementListChild_1, AIigdElementListChildVariantElement1_1['AIigdElement_1']):
    """Generated implementation of all effective contract fields."""

    def getElement(self) -> AIigdElement_1:
        return self.get_EffectiveField('Element')

    def setElement(self, a_value: AIigdElement_1) -> None:
        self.set_RawField('Element', a_value)

    def _getRaw_Element(self) -> AIigdElement_1:
        return self.get_RawField('Element')

    def _isPresent_Element(self) -> bool:
        return self.isPresent_Field('Element')

    def _unset_Element(self) -> None:
        self.unset_Field('Element')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdElementListChildVariantElement1_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigElementListChildVariantElement1_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getElement(self) -> AIigElement_1:
            """Return a non-mutating read-only view of Element."""
            return self._getReadOnlyEffectiveField('Element')
