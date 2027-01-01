"""Generated SmartDataObject implementation for AIigStructureVariantResolutionTerminalTypeNode6_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_resolution_terminal_type_node_1 import AIigResolutionTerminalTypeNode_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_resolution_terminal_type_node_1 import AIigdResolutionTerminalTypeNode_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_structure_variant_resolution_terminal_type_node6_1 import AIigdStructureVariantResolutionTerminalTypeNode6_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_structure_variant_resolution_terminal_type_node6_1 import AIigStructureVariantResolutionTerminalTypeNode6_1
from eu.algites.tool.codegen.defs.model.impl.aicgd_structure_1 import AIcgdStructure_1
from typing import final


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigStructureVariantResolutionTerminalTypeNode6_1,))
@final
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIcgdStructureVariantResolutionTerminalTypeNode6_1(AIcgdStructure_1, AIigdStructureVariantResolutionTerminalTypeNode6_1['AIigdResolutionTerminalTypeNode_1']):
    """Generated implementation of all effective contract fields."""

    def getResolutionTerminalTypeNode(self) -> AIigdResolutionTerminalTypeNode_1:
        return self.get_EffectiveField('ResolutionTerminalTypeNode')

    def setResolutionTerminalTypeNode(self, a_value: AIigdResolutionTerminalTypeNode_1) -> None:
        self.set_RawField('ResolutionTerminalTypeNode', a_value)

    def _getRaw_ResolutionTerminalTypeNode(self) -> AIigdResolutionTerminalTypeNode_1:
        return self.get_RawField('ResolutionTerminalTypeNode')

    def _isPresent_ResolutionTerminalTypeNode(self) -> bool:
        return self.isPresent_Field('ResolutionTerminalTypeNode')

    def _unset_ResolutionTerminalTypeNode(self) -> None:
        self.unset_Field('ResolutionTerminalTypeNode')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdStructureVariantResolutionTerminalTypeNode6_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigStructureVariantResolutionTerminalTypeNode6_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getResolutionTerminalTypeNode(self) -> AIigResolutionTerminalTypeNode_1:
            """Return a non-mutating read-only view of ResolutionTerminalTypeNode."""
            return self._getReadOnlyEffectiveField('ResolutionTerminalTypeNode')
