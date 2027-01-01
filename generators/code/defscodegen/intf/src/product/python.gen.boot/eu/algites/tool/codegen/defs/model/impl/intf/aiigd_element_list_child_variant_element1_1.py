"""Generated mutable contract for AIigElementListChildVariantElement1_1."""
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
from eu.algites.tool.codegen.defs.model.aiig_element_list_child_variant_element1_1 import AIigElementListChildVariantElement1_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_element_list_child_1 import AIigdElementListChild_1

TElement = TypeVar('TElement', bound='AIigdElement_1')


@AIcdDataObject(title='', description='', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIigdElementListChildVariantElement1_1(AIigElementListChildVariantElement1_1, AIigdElementListChild_1, AIiTypedSmartDataObject, Generic[TElement], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigElementListChildVariantElement1_1, '__field_labels__', {}),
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
