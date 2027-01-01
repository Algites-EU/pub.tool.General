"""Generated SmartDataObject implementation for AIigStructureVariantEnum7_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_enum_1 import AIigEnum_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_enum_1 import AIigdEnum_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_structure_variant_enum7_1 import AIigdStructureVariantEnum7_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_structure_variant_enum7_1 import AIigStructureVariantEnum7_1
from eu.algites.tool.codegen.defs.model.impl.aicgd_structure_1 import AIcgdStructure_1
from typing import final


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigStructureVariantEnum7_1,))
@final
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIcgdStructureVariantEnum7_1(AIcgdStructure_1, AIigdStructureVariantEnum7_1['AIigdEnum_1']):
    """Generated implementation of all effective contract fields."""

    def getEnum(self) -> AIigdEnum_1:
        return self.get_EffectiveField('Enum')

    def setEnum(self, a_value: AIigdEnum_1) -> None:
        self.set_RawField('Enum', a_value)

    def _getRaw_Enum(self) -> AIigdEnum_1:
        return self.get_RawField('Enum')

    def _isPresent_Enum(self) -> bool:
        return self.isPresent_Field('Enum')

    def _unset_Enum(self) -> None:
        self.unset_Field('Enum')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdStructureVariantEnum7_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigStructureVariantEnum7_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getEnum(self) -> AIigEnum_1:
            """Return a non-mutating read-only view of Enum."""
            return self._getReadOnlyEffectiveField('Enum')
