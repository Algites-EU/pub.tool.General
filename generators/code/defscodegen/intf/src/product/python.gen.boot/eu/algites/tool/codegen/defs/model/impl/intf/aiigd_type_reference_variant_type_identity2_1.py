"""Generated mutable contract for AIigTypeReferenceVariantTypeIdentity2_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_type_identity_1 import AIigTypeIdentity_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_type_identity_1 import AIigdTypeIdentity_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.defs.model.aiig_type_reference_variant_type_identity2_1 import AIigTypeReferenceVariantTypeIdentity2_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_type_reference_1 import AIigdTypeReference_1

TTypeIdentity = TypeVar('TTypeIdentity', bound='AIigdTypeIdentity_1')


@AIcdDataObject(title='', description='', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIigdTypeReferenceVariantTypeIdentity2_1(AIigTypeReferenceVariantTypeIdentity2_1, AIigdTypeReference_1, AIiTypedSmartDataObject, Generic[TTypeIdentity], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigTypeReferenceVariantTypeIdentity2_1, '__field_labels__', {}),
        'TypeIdentity': AIaFieldLabel(label='Type identity', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def getTypeIdentity(self) -> TTypeIdentity: ...

    @abstractmethod
    def setTypeIdentity(self, a_value: TTypeIdentity) -> None: ...

    @abstractmethod
    def _getRaw_TypeIdentity(self) -> TTypeIdentity: ...

    @abstractmethod
    def _isPresent_TypeIdentity(self) -> bool: ...

    @abstractmethod
    def _unset_TypeIdentity(self) -> None: ...
