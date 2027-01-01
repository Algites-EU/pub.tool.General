"""Generated SmartDataObject implementation for AIigTypeReferenceVariantSourceReference1_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_source_type_reference_1 import AIigSourceTypeReference_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_source_type_reference_1 import AIigdSourceTypeReference_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_type_reference_variant_source_reference1_1 import AIigdTypeReferenceVariantSourceReference1_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_type_reference_variant_source_reference1_1 import AIigTypeReferenceVariantSourceReference1_1
from eu.algites.tool.codegen.defs.model.impl.aicgd_type_reference_1 import AIcgdTypeReference_1
from typing import final


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigTypeReferenceVariantSourceReference1_1,))
@final
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIcgdTypeReferenceVariantSourceReference1_1(AIcgdTypeReference_1, AIigdTypeReferenceVariantSourceReference1_1['AIigdSourceTypeReference_1']):
    """Generated implementation of all effective contract fields."""

    def getSourceReference(self) -> AIigdSourceTypeReference_1:
        return self.get_EffectiveField('SourceReference')

    def setSourceReference(self, a_value: AIigdSourceTypeReference_1) -> None:
        self.set_RawField('SourceReference', a_value)

    def _getRaw_SourceReference(self) -> AIigdSourceTypeReference_1:
        return self.get_RawField('SourceReference')

    def _isPresent_SourceReference(self) -> bool:
        return self.isPresent_Field('SourceReference')

    def _unset_SourceReference(self) -> None:
        self.unset_Field('SourceReference')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdTypeReferenceVariantSourceReference1_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigTypeReferenceVariantSourceReference1_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getSourceReference(self) -> AIigSourceTypeReference_1:
            """Return a non-mutating read-only view of SourceReference."""
            return self._getReadOnlyEffectiveField('SourceReference')
