"""Generated SmartDataObject implementation for AIigStructureVariantType1_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_type_1 import AIigType_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_type_1 import AIigdType_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_structure_variant_type1_1 import AIigdStructureVariantType1_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_structure_variant_type1_1 import AIigStructureVariantType1_1
from eu.algites.tool.codegen.defs.model.impl.aicgd_structure_1 import AIcgdStructure_1
from typing import final


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigStructureVariantType1_1,))
@final
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIcgdStructureVariantType1_1(AIcgdStructure_1, AIigdStructureVariantType1_1['AIigdType_1']):
    """Generated implementation of all effective contract fields."""

    def getType(self) -> AIigdType_1:
        return self.get_EffectiveField('Type')

    def setType(self, a_value: AIigdType_1) -> None:
        self.set_RawField('Type', a_value)

    def _getRaw_Type(self) -> AIigdType_1:
        return self.get_RawField('Type')

    def _isPresent_Type(self) -> bool:
        return self.isPresent_Field('Type')

    def _unset_Type(self) -> None:
        self.unset_Field('Type')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdStructureVariantType1_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigStructureVariantType1_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getType(self) -> AIigType_1:
            """Return a non-mutating read-only view of Type."""
            return self._getReadOnlyEffectiveField('Type')
