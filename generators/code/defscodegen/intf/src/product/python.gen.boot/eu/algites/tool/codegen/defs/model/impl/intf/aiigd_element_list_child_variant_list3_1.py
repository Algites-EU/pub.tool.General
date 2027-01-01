"""Generated mutable contract for AIigElementListChildVariantList3_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_collection_node_1 import AIigCollectionNode_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_collection_node_1 import AIigdCollectionNode_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.defs.model.aiig_element_list_child_variant_list3_1 import AIigElementListChildVariantList3_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_element_list_child_1 import AIigdElementListChild_1

TList = TypeVar('TList', bound='AIigdCollectionNode_1')


@AIcdDataObject(title='', description='', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIigdElementListChildVariantList3_1(AIigElementListChildVariantList3_1, AIigdElementListChild_1, AIiTypedSmartDataObject, Generic[TList], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigElementListChildVariantList3_1, '__field_labels__', {}),
        'List': AIaFieldLabel(label='List', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def getList(self) -> TList: ...

    @abstractmethod
    def setList(self, a_value: TList) -> None: ...

    @abstractmethod
    def _getRaw_List(self) -> TList: ...

    @abstractmethod
    def _isPresent_List(self) -> bool: ...

    @abstractmethod
    def _unset_List(self) -> None: ...
