"""Generated mutable contract for AIigStructureVariantMap5_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_map_1 import AIigMap_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_map_1 import AIigdMap_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.defs.model.aiig_structure_variant_map5_1 import AIigStructureVariantMap5_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_structure_1 import AIigdStructure_1

TMap = TypeVar('TMap', bound='AIigdMap_1')


@AIcdDataObject(title='', description='', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIigdStructureVariantMap5_1(AIigStructureVariantMap5_1, AIigdStructure_1, AIiTypedSmartDataObject, Generic[TMap], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigStructureVariantMap5_1, '__field_labels__', {}),
        'Map': AIaFieldLabel(label='Map', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def getMap(self) -> TMap: ...

    @abstractmethod
    def setMap(self, a_value: TMap) -> None: ...

    @abstractmethod
    def _getRaw_Map(self) -> TMap: ...

    @abstractmethod
    def _isPresent_Map(self) -> bool: ...

    @abstractmethod
    def _unset_Map(self) -> None: ...
