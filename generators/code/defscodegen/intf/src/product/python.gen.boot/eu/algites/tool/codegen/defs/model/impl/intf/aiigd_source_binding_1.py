"""Generated mutable contract for AIigSourceBinding_1."""
from __future__ import annotations
from abc import abstractmethod
from eu.algites.tool.codegen.defs.model.aiig_source_binding_1 import AIigSourceBinding_1
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject


@AIcdDataObject(title='', description='Exact source binding', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER, schema_path_prefix='defs.dev.algites.eu')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBinding', schema_version=1, schema_url='https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/SourceBinding', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBinding', schema_version=1, schema_url='https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/SourceBinding', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='SourceBinding', schema_location='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd')
class AIigdSourceBinding_1(AIigSourceBinding_1, AIiTypedSmartDataObject, abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigSourceBinding_1, '__field_labels__', {}),
        'SourceResource': AIaFieldLabel(label='Source resource', roleCode='field.name', labels=()),
        'SchemaId': AIaFieldLabel(label='Schema id', roleCode='field.name', labels=()),
        'SourcePointer': AIaFieldLabel(label='Source pointer', roleCode='field.name', labels=()),
        'RepresentationKind': AIaFieldLabel(label='Representation kind', roleCode='field.name', labels=()),
        'ReferenceIdentitiesList': AIaFieldLabel(label='Reference identities list', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def setSourceResource(self, a_value: str) -> None: ...

    @abstractmethod
    def _getRaw_SourceResource(self) -> str: ...

    @abstractmethod
    def _isPresent_SourceResource(self) -> bool: ...

    @abstractmethod
    def _unset_SourceResource(self) -> None: ...

    @abstractmethod
    def _setEmpty_SourceResource(self) -> None: ...

    @abstractmethod
    def _isEmpty_SourceResource(self) -> bool: ...

    @abstractmethod
    def setSchemaId(self, a_value: str) -> None: ...

    @abstractmethod
    def _getRaw_SchemaId(self) -> str: ...

    @abstractmethod
    def _isPresent_SchemaId(self) -> bool: ...

    @abstractmethod
    def _unset_SchemaId(self) -> None: ...

    @abstractmethod
    def _setEmpty_SchemaId(self) -> None: ...

    @abstractmethod
    def _isEmpty_SchemaId(self) -> bool: ...

    @abstractmethod
    def setSourcePointer(self, a_value: str) -> None: ...

    @abstractmethod
    def _getRaw_SourcePointer(self) -> str: ...

    @abstractmethod
    def _isPresent_SourcePointer(self) -> bool: ...

    @abstractmethod
    def _unset_SourcePointer(self) -> None: ...

    @abstractmethod
    def _setEmpty_SourcePointer(self) -> None: ...

    @abstractmethod
    def _isEmpty_SourcePointer(self) -> bool: ...

    @abstractmethod
    def setRepresentationKind(self, a_value: str) -> None: ...

    @abstractmethod
    def _getRaw_RepresentationKind(self) -> str: ...

    @abstractmethod
    def _isPresent_RepresentationKind(self) -> bool: ...

    @abstractmethod
    def _unset_RepresentationKind(self) -> None: ...

    @abstractmethod
    def _setEmpty_RepresentationKind(self) -> None: ...

    @abstractmethod
    def _isEmpty_RepresentationKind(self) -> bool: ...

    @abstractmethod
    def _getRaw_ReferenceIdentitiesList(self) -> AIiBoundedList[str]: ...

    @abstractmethod
    def _isPresent_ReferenceIdentitiesList(self) -> bool: ...

    @abstractmethod
    def _unset_ReferenceIdentitiesList(self) -> None: ...
