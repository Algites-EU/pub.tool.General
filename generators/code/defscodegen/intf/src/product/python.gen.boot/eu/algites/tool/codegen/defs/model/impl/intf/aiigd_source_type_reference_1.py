"""Generated mutable contract for AIigSourceTypeReference_1."""
from __future__ import annotations
from abc import abstractmethod
from eu.algites.tool.codegen.defs.model.aiig_source_type_reference_1 import AIigSourceTypeReference_1
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aing_source_input_kind_1 import AIngSourceInputKind_1
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject


@AIcdDataObject(title='', description='Unresolved source-format reference scoped to the document and location where it occurs.', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER, schema_path_prefix='defs.dev.algites.eu')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceTypeReference', schema_version=1, schema_url='https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/SourceTypeReference', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceTypeReference', schema_version=1, schema_url='https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/SourceTypeReference', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='SourceTypeReference', schema_location='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd')
class AIigdSourceTypeReference_1(AIigSourceTypeReference_1, AIiTypedSmartDataObject, abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigSourceTypeReference_1, '__field_labels__', {}),
        'SourceKind': AIaFieldLabel(label='Source kind', roleCode='field.name', labels=()),
        'SourceResource': AIaFieldLabel(label='Source resource', roleCode='field.name', labels=()),
        'SourcePointer': AIaFieldLabel(label='Source pointer', roleCode='field.name', labels=()),
        'ReferenceIdentity': AIaFieldLabel(label='Reference identity', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def setSourceKind(self, a_value: AIngSourceInputKind_1) -> None: ...

    @abstractmethod
    def _getRaw_SourceKind(self) -> AIngSourceInputKind_1: ...

    @abstractmethod
    def _isPresent_SourceKind(self) -> bool: ...

    @abstractmethod
    def _unset_SourceKind(self) -> None: ...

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
    def setReferenceIdentity(self, a_value: str) -> None: ...

    @abstractmethod
    def _getRaw_ReferenceIdentity(self) -> str: ...

    @abstractmethod
    def _isPresent_ReferenceIdentity(self) -> bool: ...

    @abstractmethod
    def _unset_ReferenceIdentity(self) -> None: ...

    @abstractmethod
    def _setEmpty_ReferenceIdentity(self) -> None: ...

    @abstractmethod
    def _isEmpty_ReferenceIdentity(self) -> bool: ...
