"""Generated SmartDataObject implementation for AIigTypeReferenceVariantTypeIdentity2_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_type_identity_1 import AIigTypeIdentity_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_type_identity_1 import AIigdTypeIdentity_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_type_reference_variant_type_identity2_1 import AIigdTypeReferenceVariantTypeIdentity2_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_type_reference_variant_type_identity2_1 import AIigTypeReferenceVariantTypeIdentity2_1
from eu.algites.tool.codegen.defs.model.impl.aicgd_type_reference_1 import AIcgdTypeReference_1
from typing import final


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigTypeReferenceVariantTypeIdentity2_1,))
@final
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIcgdTypeReferenceVariantTypeIdentity2_1(AIcgdTypeReference_1, AIigdTypeReferenceVariantTypeIdentity2_1['AIigdTypeIdentity_1']):
    """Generated implementation of all effective contract fields."""

    def getTypeIdentity(self) -> AIigdTypeIdentity_1:
        return self.get_EffectiveField('TypeIdentity')

    def setTypeIdentity(self, a_value: AIigdTypeIdentity_1) -> None:
        self.set_RawField('TypeIdentity', a_value)

    def _getRaw_TypeIdentity(self) -> AIigdTypeIdentity_1:
        return self.get_RawField('TypeIdentity')

    def _isPresent_TypeIdentity(self) -> bool:
        return self.isPresent_Field('TypeIdentity')

    def _unset_TypeIdentity(self) -> None:
        self.unset_Field('TypeIdentity')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdTypeReferenceVariantTypeIdentity2_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigTypeReferenceVariantTypeIdentity2_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getTypeIdentity(self) -> AIigTypeIdentity_1:
            """Return a non-mutating read-only view of TypeIdentity."""
            return self._getReadOnlyEffectiveField('TypeIdentity')
