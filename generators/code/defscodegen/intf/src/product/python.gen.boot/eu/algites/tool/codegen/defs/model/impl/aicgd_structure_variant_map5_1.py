"""Generated SmartDataObject implementation for AIigStructureVariantMap5_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_map_1 import AIigMap_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_map_1 import AIigdMap_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_structure_variant_map5_1 import AIigdStructureVariantMap5_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_structure_variant_map5_1 import AIigStructureVariantMap5_1
from eu.algites.tool.codegen.defs.model.impl.aicgd_structure_1 import AIcgdStructure_1
from typing import final


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigStructureVariantMap5_1,))
@final
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIcgdStructureVariantMap5_1(AIcgdStructure_1, AIigdStructureVariantMap5_1['AIigdMap_1']):
    """Generated implementation of all effective contract fields."""

    def getMap(self) -> AIigdMap_1:
        return self.get_EffectiveField('Map')

    def setMap(self, a_value: AIigdMap_1) -> None:
        self.set_RawField('Map', a_value)

    def _getRaw_Map(self) -> AIigdMap_1:
        return self.get_RawField('Map')

    def _isPresent_Map(self) -> bool:
        return self.isPresent_Field('Map')

    def _unset_Map(self) -> None:
        self.unset_Field('Map')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdStructureVariantMap5_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigStructureVariantMap5_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getMap(self) -> AIigMap_1:
            """Return a non-mutating read-only view of Map."""
            return self._getReadOnlyEffectiveField('Map')
