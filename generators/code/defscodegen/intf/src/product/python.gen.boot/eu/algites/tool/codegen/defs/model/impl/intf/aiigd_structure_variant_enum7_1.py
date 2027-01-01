"""Generated mutable contract for AIigStructureVariantEnum7_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_enum_1 import AIigEnum_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_enum_1 import AIigdEnum_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.defs.model.aiig_structure_variant_enum7_1 import AIigStructureVariantEnum7_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_structure_1 import AIigdStructure_1

TEnum = TypeVar('TEnum', bound='AIigdEnum_1')


@AIcdDataObject(title='', description='', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIigdStructureVariantEnum7_1(AIigStructureVariantEnum7_1, AIigdStructure_1, AIiTypedSmartDataObject, Generic[TEnum], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigStructureVariantEnum7_1, '__field_labels__', {}),
        'Enum': AIaFieldLabel(label='Enum', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def getEnum(self) -> TEnum: ...

    @abstractmethod
    def setEnum(self, a_value: TEnum) -> None: ...

    @abstractmethod
    def _getRaw_Enum(self) -> TEnum: ...

    @abstractmethod
    def _isPresent_Enum(self) -> bool: ...

    @abstractmethod
    def _unset_Enum(self) -> None: ...
