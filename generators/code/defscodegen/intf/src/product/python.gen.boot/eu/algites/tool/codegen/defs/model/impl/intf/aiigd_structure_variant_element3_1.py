"""Generated mutable contract for AIigStructureVariantElement3_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_element_1 import AIigElement_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_element_1 import AIigdElement_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.defs.model.aiig_structure_variant_element3_1 import AIigStructureVariantElement3_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_structure_1 import AIigdStructure_1

TElement = TypeVar('TElement', bound='AIigdElement_1')


@AIcdDataObject(title='', description='', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIigdStructureVariantElement3_1(AIigStructureVariantElement3_1, AIigdStructure_1, AIiTypedSmartDataObject, Generic[TElement], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigStructureVariantElement3_1, '__field_labels__', {}),
        'Element': AIaFieldLabel(label='Element', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def getElement(self) -> TElement: ...

    @abstractmethod
    def setElement(self, a_value: TElement) -> None: ...

    @abstractmethod
    def _getRaw_Element(self) -> TElement: ...

    @abstractmethod
    def _isPresent_Element(self) -> bool: ...

    @abstractmethod
    def _unset_Element(self) -> None: ...
