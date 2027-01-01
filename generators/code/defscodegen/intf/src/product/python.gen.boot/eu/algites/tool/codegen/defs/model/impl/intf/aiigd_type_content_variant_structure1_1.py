"""Generated mutable contract for AIigTypeContentVariantStructure1_1."""
from __future__ import annotations
from abc import abstractmethod
from eu.algites.tool.codegen.defs.model.aiig_type_content_variant_structure1_1 import AIigTypeContentVariantStructure1_1
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_structure_1 import AIigStructure_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_structure_1 import AIigdStructure_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_type_content_1 import AIigdTypeContent_1


@AIcdDataObject(title='', description='', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
class AIigdTypeContentVariantStructure1_1(AIigTypeContentVariantStructure1_1, AIigdTypeContent_1, AIiTypedSmartDataObject, abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigTypeContentVariantStructure1_1, '__field_labels__', {}),
        'Structure': AIaFieldLabel(label='Structure', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def setStructure(self, a_value: AIigdStructure_1) -> None: ...

    @abstractmethod
    def _getRaw_Structure(self) -> AIigdStructure_1: ...

    @abstractmethod
    def _isPresent_Structure(self) -> bool: ...

    @abstractmethod
    def _unset_Structure(self) -> None: ...
