"""Generated SmartDataObject implementation for AIigDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1."""
from __future__ import annotations
from eu.algites.tool.codegen.defs.naming.aiig_defs_codegen_name_conventions_type_property_name_conventions_1 import AIigDefsCodegenNameConventionsTypePropertyNameConventions_1
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.naming.impl.intf.aiigd_defs_codegen_name_conventions_type_property_name_conventions_1 import AIigdDefsCodegenNameConventionsTypePropertyNameConventions_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.tool.codegen.defs.naming.impl.intf.aiigd_defs_codegen_name_conventions_type_property_defs_codegen_name_conventions_1 import AIigdDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.naming.aiig_defs_codegen_name_conventions_type_property_defs_codegen_name_conventions_1 import AIigDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIcgdDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1(AIcTypedSmartDataObject, AIigdDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1['AIigdDefsCodegenNameConventionsTypePropertyNameConventions_1']):
    """Generated implementation; inherited fields use parent behavior."""

    def getNameConventions(self) -> AIigdDefsCodegenNameConventionsTypePropertyNameConventions_1:
        return self.get_EffectiveField('NameConventions')

    def setNameConventions(self, a_value: AIigdDefsCodegenNameConventionsTypePropertyNameConventions_1) -> None:
        self.set_RawField('NameConventions', a_value)

    def _getRaw_NameConventions(self) -> AIigdDefsCodegenNameConventionsTypePropertyNameConventions_1:
        return self.get_RawField('NameConventions')

    def _isPresent_NameConventions(self) -> bool:
        return self.isPresent_Field('NameConventions')

    def _unset_NameConventions(self) -> None:
        self.unset_Field('NameConventions')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getNameConventions(self) -> AIigDefsCodegenNameConventionsTypePropertyNameConventions_1:
            """Return a non-mutating read-only view of NameConventions."""
            return self._getReadOnlyEffectiveField('NameConventions')
