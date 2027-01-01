"""Generated mutable contract for AIigElementListChildVariantElementList2_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_element_list_1 import AIigElementList_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_element_list_1 import AIigdElementList_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.defs.model.aiig_element_list_child_variant_element_list2_1 import AIigElementListChildVariantElementList2_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_element_list_child_1 import AIigdElementListChild_1

TElementList = TypeVar('TElementList', bound='AIigdElementList_1')


@AIcdDataObject(title='', description='', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIigdElementListChildVariantElementList2_1(AIigElementListChildVariantElementList2_1, AIigdElementListChild_1, AIiTypedSmartDataObject, Generic[TElementList], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigElementListChildVariantElementList2_1, '__field_labels__', {}),
        'ElementList': AIaFieldLabel(label='Element list', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def getElementList(self) -> TElementList: ...

    @abstractmethod
    def setElementList(self, a_value: TElementList) -> None: ...

    @abstractmethod
    def _getRaw_ElementList(self) -> TElementList: ...

    @abstractmethod
    def _isPresent_ElementList(self) -> bool: ...

    @abstractmethod
    def _unset_ElementList(self) -> None: ...
