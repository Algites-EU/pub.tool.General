"""Generated mutable contract for AIigElementList_1."""
from __future__ import annotations
from abc import abstractmethod
from eu.algites.tool.codegen.defs.model.aiig_element_list_1 import AIigElementList_1
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
    from eu.algites.tool.codegen.defs.model.aiig_element_list_child_1 import AIigElementListChild_1
    from eu.algites.tool.codegen.defs.model.aing_composition_1 import AIngComposition_1
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject


@AIcdDataObject(title='', description='Ordered composition of structural children', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/ElementList', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/ElementList', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='ElementList', schema_location='')
class AIigdElementList_1(AIigElementList_1, AIiTypedSmartDataObject, abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigElementList_1, '__field_labels__', {}),
        'Composition': AIaFieldLabel(label='Composition', roleCode='field.name', labels=()),
        'ChildrenList': AIaFieldLabel(label='Children list', roleCode='field.name', labels=()),
        'MinItemCount': AIaFieldLabel(label='Min item count', roleCode='field.name', labels=()),
        'MaxItemCount': AIaFieldLabel(label='Max item count', roleCode='field.name', labels=()),
        'MinProperties': AIaFieldLabel(label='Min properties', roleCode='field.name', labels=()),
        'MaxProperties': AIaFieldLabel(label='Max properties', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def setComposition(self, a_value: AIngComposition_1) -> None: ...

    @abstractmethod
    def _getRaw_Composition(self) -> AIngComposition_1: ...

    @abstractmethod
    def _isPresent_Composition(self) -> bool: ...

    @abstractmethod
    def _unset_Composition(self) -> None: ...

    @abstractmethod
    def getChildrenList(self) -> AIiBoundedList[AIigElementListChild_1]: ...

    @abstractmethod
    def _getRaw_ChildrenList(self) -> AIiBoundedList[AIigElementListChild_1]: ...

    @abstractmethod
    def _isPresent_ChildrenList(self) -> bool: ...

    @abstractmethod
    def _unset_ChildrenList(self) -> None: ...

    @abstractmethod
    def setMinItemCount(self, a_value: int) -> None: ...

    @abstractmethod
    def _getRaw_MinItemCount(self) -> int: ...

    @abstractmethod
    def _isPresent_MinItemCount(self) -> bool: ...

    @abstractmethod
    def _unset_MinItemCount(self) -> None: ...

    @abstractmethod
    def setMaxItemCount(self, a_value: int) -> None: ...

    @abstractmethod
    def _getRaw_MaxItemCount(self) -> int: ...

    @abstractmethod
    def _isPresent_MaxItemCount(self) -> bool: ...

    @abstractmethod
    def _unset_MaxItemCount(self) -> None: ...

    @abstractmethod
    def setMinProperties(self, a_value: int) -> None: ...

    @abstractmethod
    def _getRaw_MinProperties(self) -> int: ...

    @abstractmethod
    def _isPresent_MinProperties(self) -> bool: ...

    @abstractmethod
    def _unset_MinProperties(self) -> None: ...

    @abstractmethod
    def setMaxProperties(self, a_value: int) -> None: ...

    @abstractmethod
    def _getRaw_MaxProperties(self) -> int: ...

    @abstractmethod
    def _isPresent_MaxProperties(self) -> bool: ...

    @abstractmethod
    def _unset_MaxProperties(self) -> None: ...
