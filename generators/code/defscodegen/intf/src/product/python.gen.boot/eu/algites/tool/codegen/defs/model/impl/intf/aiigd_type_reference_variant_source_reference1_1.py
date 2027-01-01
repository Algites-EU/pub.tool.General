"""Generated mutable contract for AIigTypeReferenceVariantSourceReference1_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_source_type_reference_1 import AIigSourceTypeReference_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_source_type_reference_1 import AIigdSourceTypeReference_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.defs.model.aiig_type_reference_variant_source_reference1_1 import AIigTypeReferenceVariantSourceReference1_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_type_reference_1 import AIigdTypeReference_1

TSourceReference = TypeVar('TSourceReference', bound='AIigdSourceTypeReference_1')


@AIcdDataObject(title='', description='', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIigdTypeReferenceVariantSourceReference1_1(AIigTypeReferenceVariantSourceReference1_1, AIigdTypeReference_1, AIiTypedSmartDataObject, Generic[TSourceReference], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigTypeReferenceVariantSourceReference1_1, '__field_labels__', {}),
        'SourceReference': AIaFieldLabel(label='Source reference', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def getSourceReference(self) -> TSourceReference: ...

    @abstractmethod
    def setSourceReference(self, a_value: TSourceReference) -> None: ...

    @abstractmethod
    def _getRaw_SourceReference(self) -> TSourceReference: ...

    @abstractmethod
    def _isPresent_SourceReference(self) -> bool: ...

    @abstractmethod
    def _unset_SourceReference(self) -> None: ...
