"""Generated mutable contract for AIigSchemaIdentity_1."""
from __future__ import annotations
from abc import abstractmethod
from eu.algites.tool.codegen.defs.model.aiig_schema_identity_1 import AIigSchemaIdentity_1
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


@AIcdDataObject(title='', description='Format-independent schema identity.', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER, schema_path_prefix='defs.dev.algites.eu')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SchemaIdentity', schema_version=1, schema_url='https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/SchemaIdentity', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SchemaIdentity', schema_version=1, schema_url='https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/SchemaIdentity', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='SchemaIdentity', schema_location='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd')
class AIigdSchemaIdentity_1(AIigSchemaIdentity_1, AIiTypedSmartDataObject, abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigSchemaIdentity_1, '__field_labels__', {}),
        'SchemaPathPrefix': AIaFieldLabel(label='Schema path prefix', roleCode='field.name', labels=()),
        'SchemaPathComponentsList': AIaFieldLabel(label='Schema path components list', roleCode='field.name', labels=()),
        'SchemaName': AIaFieldLabel(label='Schema name', roleCode='field.name', labels=()),
        'SchemaVersion': AIaFieldLabel(label='Schema version', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def setSchemaPathPrefix(self, a_value: str) -> None: ...

    @abstractmethod
    def _getRaw_SchemaPathPrefix(self) -> str: ...

    @abstractmethod
    def _isPresent_SchemaPathPrefix(self) -> bool: ...

    @abstractmethod
    def _unset_SchemaPathPrefix(self) -> None: ...

    @abstractmethod
    def _setEmpty_SchemaPathPrefix(self) -> None: ...

    @abstractmethod
    def _isEmpty_SchemaPathPrefix(self) -> bool: ...

    @abstractmethod
    def _getRaw_SchemaPathComponentsList(self) -> AIiBoundedList[str]: ...

    @abstractmethod
    def _isPresent_SchemaPathComponentsList(self) -> bool: ...

    @abstractmethod
    def _unset_SchemaPathComponentsList(self) -> None: ...

    @abstractmethod
    def setSchemaName(self, a_value: str) -> None: ...

    @abstractmethod
    def _getRaw_SchemaName(self) -> str: ...

    @abstractmethod
    def _isPresent_SchemaName(self) -> bool: ...

    @abstractmethod
    def _unset_SchemaName(self) -> None: ...

    @abstractmethod
    def _setEmpty_SchemaName(self) -> None: ...

    @abstractmethod
    def _isEmpty_SchemaName(self) -> bool: ...

    @abstractmethod
    def setSchemaVersion(self, a_value: str) -> None: ...

    @abstractmethod
    def _getRaw_SchemaVersion(self) -> str: ...

    @abstractmethod
    def _isPresent_SchemaVersion(self) -> bool: ...

    @abstractmethod
    def _unset_SchemaVersion(self) -> None: ...

    @abstractmethod
    def _setEmpty_SchemaVersion(self) -> None: ...

    @abstractmethod
    def _isEmpty_SchemaVersion(self) -> bool: ...
