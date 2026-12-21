"""Generated SmartDataObject implementation for AIigCanonicalModelElement_1."""
from __future__ import annotations
from eu.algites.tool.codegen.defs.model.aiig_type_1 import AIigType_1
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_type_1 import AIigdType_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_canonical_model_element_1 import AIigdCanonicalModelElement_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_canonical_model_element_1 import AIigCanonicalModelElement_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigCanonicalModelElement_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIcgdCanonicalModelElement_1(AIcTypedSmartDataObject, AIigdCanonicalModelElement_1['AIigdType_1']):
    """Generated implementation; inherited fields use parent behavior."""

    def getTypesList(self) -> AIiBoundedList[AIigdType_1]:
        return self.get_OrCreateCollectionField('TypesList', False)

    def _getRaw_TypesList(self) -> AIiBoundedList[AIigdType_1]:
        return self.get_RawField('TypesList')

    def _isPresent_TypesList(self) -> bool:
        return self.isPresent_Field('TypesList')

    def _unset_TypesList(self) -> None:
        self.unset_Field('TypesList')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdCanonicalModelElement_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigCanonicalModelElement_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getTypesList(self) -> AIiBoundedList[AIigType_1]:
            """Return a non-mutating read-only view of TypesList."""
            return self._getReadOnlyCollectionField('TypesList', False)
