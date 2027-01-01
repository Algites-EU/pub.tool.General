"""Generated mutable contract for AIigStructureVariantType1_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_type_1 import AIigType_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_type_1 import AIigdType_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.defs.model.aiig_structure_variant_type1_1 import AIigStructureVariantType1_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_structure_1 import AIigdStructure_1

TType = TypeVar('TType', bound='AIigdType_1')


@AIcdDataObject(title='', description='', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIigdStructureVariantType1_1(AIigStructureVariantType1_1, AIigdStructure_1, AIiTypedSmartDataObject, Generic[TType], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigStructureVariantType1_1, '__field_labels__', {}),
        'Type': AIaFieldLabel(label='Type', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def getType(self) -> TType: ...

    @abstractmethod
    def setType(self, a_value: TType) -> None: ...

    @abstractmethod
    def _getRaw_Type(self) -> TType: ...

    @abstractmethod
    def _isPresent_Type(self) -> bool: ...

    @abstractmethod
    def _unset_Type(self) -> None: ...
