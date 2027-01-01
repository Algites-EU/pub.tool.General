"""Generated SmartDataObject implementation for AIigTypeContentVariantReference2_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_type_reference_1 import AIigTypeReference_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_type_reference_1 import AIigdTypeReference_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_type_content_variant_reference2_1 import AIigdTypeContentVariantReference2_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_type_content_variant_reference2_1 import AIigTypeContentVariantReference2_1
from eu.algites.tool.codegen.defs.model.impl.aicgd_type_content_1 import AIcgdTypeContent_1
from typing import final


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigTypeContentVariantReference2_1,))
@final
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIcgdTypeContentVariantReference2_1(AIcgdTypeContent_1, AIigdTypeContentVariantReference2_1):
    """Generated implementation of all effective contract fields."""

    def getReference(self) -> AIigTypeReference_1:
        return self.get_EffectiveField('Reference')

    def setReference(self, a_value: AIigdTypeReference_1) -> None:
        self.set_RawField('Reference', a_value)

    def _getRaw_Reference(self) -> AIigdTypeReference_1:
        return self.get_RawField('Reference')

    def _isPresent_Reference(self) -> bool:
        return self.isPresent_Field('Reference')

    def _unset_Reference(self) -> None:
        self.unset_Field('Reference')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdTypeContentVariantReference2_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigTypeContentVariantReference2_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getReference(self) -> AIigTypeReference_1:
            """Return a non-mutating read-only view of Reference."""
            return self._getReadOnlyEffectiveField('Reference')
