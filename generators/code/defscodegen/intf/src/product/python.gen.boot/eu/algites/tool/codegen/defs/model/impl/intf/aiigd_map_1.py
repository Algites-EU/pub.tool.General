"""Generated mutable contract for AIigMap_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_source_bindings_1 import AIigSourceBindings_1
    from eu.algites.tool.codegen.defs.model.aiig_structure_1 import AIigStructure_1
    from eu.algites.tool.codegen.defs.model.aing_map_kind_1 import AIngMapKind_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_source_bindings_1 import AIigdSourceBindings_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_structure_1 import AIigdStructure_1
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.defs.model.aiig_map_1 import AIigMap_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject

TSourceBindings = TypeVar('TSourceBindings', bound='AIigdSourceBindings_1')


@AIcdDataObject(title='', description='Ordinary or integrated property map', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Map', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Map', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='Map', schema_location='')
class AIigdMap_1(AIigMap_1, AIiTypedSmartDataObject, Generic[TSourceBindings], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigMap_1, '__field_labels__', {}),
        'Name': AIaFieldLabel(label='Name', roleCode='field.name', labels=()),
        'MapKind': AIaFieldLabel(label='Map kind', roleCode='field.name', labels=()),
        'KeyType': AIaFieldLabel(label='Key type', roleCode='field.name', labels=()),
        'ValueType': AIaFieldLabel(label='Value type', roleCode='field.name', labels=()),
        'SourceBindings': AIaFieldLabel(label='Source bindings', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def setName(self, a_value: str) -> None: ...

    @abstractmethod
    def _getRaw_Name(self) -> str: ...

    @abstractmethod
    def _isPresent_Name(self) -> bool: ...

    @abstractmethod
    def _unset_Name(self) -> None: ...

    @abstractmethod
    def _setEmpty_Name(self) -> None: ...

    @abstractmethod
    def _isEmpty_Name(self) -> bool: ...

    @abstractmethod
    def setMapKind(self, a_value: AIngMapKind_1) -> None: ...

    @abstractmethod
    def _getRaw_MapKind(self) -> AIngMapKind_1: ...

    @abstractmethod
    def _isPresent_MapKind(self) -> bool: ...

    @abstractmethod
    def _unset_MapKind(self) -> None: ...

    @abstractmethod
    def setKeyType(self, a_value: AIigdStructure_1) -> None: ...

    @abstractmethod
    def _getRaw_KeyType(self) -> AIigdStructure_1: ...

    @abstractmethod
    def _isPresent_KeyType(self) -> bool: ...

    @abstractmethod
    def _unset_KeyType(self) -> None: ...

    @abstractmethod
    def setValueType(self, a_value: AIigdStructure_1) -> None: ...

    @abstractmethod
    def _getRaw_ValueType(self) -> AIigdStructure_1: ...

    @abstractmethod
    def _isPresent_ValueType(self) -> bool: ...

    @abstractmethod
    def _unset_ValueType(self) -> None: ...

    @abstractmethod
    def getSourceBindings(self) -> TSourceBindings: ...

    @abstractmethod
    def setSourceBindings(self, a_value: TSourceBindings) -> None: ...

    @abstractmethod
    def _getRaw_SourceBindings(self) -> TSourceBindings: ...

    @abstractmethod
    def _isPresent_SourceBindings(self) -> bool: ...

    @abstractmethod
    def _unset_SourceBindings(self) -> None: ...
