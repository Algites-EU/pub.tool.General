"""Generated SmartDataObject implementation for AIigDefsCodegenNameConventionsTypePropertyNameConventions_1."""
from __future__ import annotations
from eu.algites.tool.codegen.defs.naming.aiig_defs_codegen_name_convention_1 import AIigDefsCodegenNameConvention_1
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList
    from eu.algites.tool.codegen.defs.naming.impl.intf.aiigd_defs_codegen_name_convention_1 import AIigdDefsCodegenNameConvention_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.tool.codegen.defs.naming.impl.intf.aiigd_defs_codegen_name_conventions_type_property_name_conventions_1 import AIigdDefsCodegenNameConventionsTypePropertyNameConventions_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.naming.aiig_defs_codegen_name_conventions_type_property_name_conventions_1 import AIigDefsCodegenNameConventionsTypePropertyNameConventions_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigDefsCodegenNameConventionsTypePropertyNameConventions_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIcgdDefsCodegenNameConventionsTypePropertyNameConventions_1(AIcTypedSmartDataObject, AIigdDefsCodegenNameConventionsTypePropertyNameConventions_1['AIigdDefsCodegenNameConvention_1']):
    """Generated implementation; inherited fields use parent behavior."""

    def getNameConventionList(self) -> AIiMultiMappedList[AIigdDefsCodegenNameConvention_1]:
        return self.get_OrCreateCollectionField('NameConventionList', True)

    def _getRaw_NameConventionList(self) -> AIiMultiMappedList[AIigdDefsCodegenNameConvention_1]:
        return self.get_RawField('NameConventionList')

    def _isPresent_NameConventionList(self) -> bool:
        return self.isPresent_Field('NameConventionList')

    def _unset_NameConventionList(self) -> None:
        self.unset_Field('NameConventionList')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdDefsCodegenNameConventionsTypePropertyNameConventions_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigDefsCodegenNameConventionsTypePropertyNameConventions_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getNameConventionList(self) -> AIiMultiMappedList[AIigDefsCodegenNameConvention_1]:
            """Return a non-mutating read-only view of NameConventionList."""
            return self._getReadOnlyCollectionField('NameConventionList', True)
