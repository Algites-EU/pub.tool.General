"""Generated SmartDataObject implementation for AIigTypeContentVariantStructure1_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_structure_1 import AIigStructure_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_structure_1 import AIigdStructure_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_type_content_variant_structure1_1 import AIigdTypeContentVariantStructure1_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_type_content_variant_structure1_1 import AIigTypeContentVariantStructure1_1
from eu.algites.tool.codegen.defs.model.impl.aicgd_type_content_1 import AIcgdTypeContent_1
from typing import final


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigTypeContentVariantStructure1_1,))
@final
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIcgdTypeContentVariantStructure1_1(AIcgdTypeContent_1, AIigdTypeContentVariantStructure1_1):
    """Generated implementation of all effective contract fields."""

    def getStructure(self) -> AIigStructure_1:
        return self.get_EffectiveField('Structure')

    def setStructure(self, a_value: AIigdStructure_1) -> None:
        self.set_RawField('Structure', a_value)

    def _getRaw_Structure(self) -> AIigdStructure_1:
        return self.get_RawField('Structure')

    def _isPresent_Structure(self) -> bool:
        return self.isPresent_Field('Structure')

    def _unset_Structure(self) -> None:
        self.unset_Field('Structure')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdTypeContentVariantStructure1_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigTypeContentVariantStructure1_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getStructure(self) -> AIigStructure_1:
            """Return a non-mutating read-only view of Structure."""
            return self._getReadOnlyEffectiveField('Structure')
