"""Generated mutable contract for AIigStructureVariantResolutionTerminalTypeNode6_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_resolution_terminal_type_node_1 import AIigResolutionTerminalTypeNode_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_resolution_terminal_type_node_1 import AIigdResolutionTerminalTypeNode_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.defs.model.aiig_structure_variant_resolution_terminal_type_node6_1 import AIigStructureVariantResolutionTerminalTypeNode6_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_structure_1 import AIigdStructure_1

TResolutionTerminalTypeNode = TypeVar('TResolutionTerminalTypeNode', bound='AIigdResolutionTerminalTypeNode_1')


@AIcdDataObject(title='', description='', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIigdStructureVariantResolutionTerminalTypeNode6_1(AIigStructureVariantResolutionTerminalTypeNode6_1, AIigdStructure_1, AIiTypedSmartDataObject, Generic[TResolutionTerminalTypeNode], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigStructureVariantResolutionTerminalTypeNode6_1, '__field_labels__', {}),
        'ResolutionTerminalTypeNode': AIaFieldLabel(label='Resolution terminal type node', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def getResolutionTerminalTypeNode(self) -> TResolutionTerminalTypeNode: ...

    @abstractmethod
    def setResolutionTerminalTypeNode(self, a_value: TResolutionTerminalTypeNode) -> None: ...

    @abstractmethod
    def _getRaw_ResolutionTerminalTypeNode(self) -> TResolutionTerminalTypeNode: ...

    @abstractmethod
    def _isPresent_ResolutionTerminalTypeNode(self) -> bool: ...

    @abstractmethod
    def _unset_ResolutionTerminalTypeNode(self) -> None: ...
