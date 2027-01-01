"""Generated mutable contract for AIigTypeIdentity_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
    from eu.algites.tool.codegen.defs.model.aiig_schema_identity_1 import AIigSchemaIdentity_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_schema_identity_1 import AIigdSchemaIdentity_1
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.defs.model.aiig_type_identity_1 import AIigTypeIdentity_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject

TSchemaIdentity = TypeVar('TSchemaIdentity', bound='AIigdSchemaIdentity_1')


@AIcdDataObject(title='', description='Format-independent type identity.', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER, schema_path_prefix='defs.dev.algites.eu')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/TypeIdentity', schema_version=1, schema_url='https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/TypeIdentity', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/TypeIdentity', schema_version=1, schema_url='https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/TypeIdentity', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='TypeIdentity', schema_location='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd')
class AIigdTypeIdentity_1(AIigTypeIdentity_1, AIiTypedSmartDataObject, Generic[TSchemaIdentity], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigTypeIdentity_1, '__field_labels__', {}),
        'SchemaIdentity': AIaFieldLabel(label='Schema identity', roleCode='field.name', labels=()),
        'TypePathComponentsList': AIaFieldLabel(label='Type path components list', roleCode='field.name', labels=()),
        'TypeName': AIaFieldLabel(label='Type name', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def getSchemaIdentity(self) -> TSchemaIdentity: ...

    @abstractmethod
    def setSchemaIdentity(self, a_value: TSchemaIdentity) -> None: ...

    @abstractmethod
    def _getRaw_SchemaIdentity(self) -> TSchemaIdentity: ...

    @abstractmethod
    def _isPresent_SchemaIdentity(self) -> bool: ...

    @abstractmethod
    def _unset_SchemaIdentity(self) -> None: ...

    @abstractmethod
    def _getRaw_TypePathComponentsList(self) -> AIiBoundedList[str]: ...

    @abstractmethod
    def _isPresent_TypePathComponentsList(self) -> bool: ...

    @abstractmethod
    def _unset_TypePathComponentsList(self) -> None: ...

    @abstractmethod
    def setTypeName(self, a_value: str) -> None: ...

    @abstractmethod
    def _getRaw_TypeName(self) -> str: ...

    @abstractmethod
    def _isPresent_TypeName(self) -> bool: ...

    @abstractmethod
    def _unset_TypeName(self) -> None: ...

    @abstractmethod
    def _setEmpty_TypeName(self) -> None: ...

    @abstractmethod
    def _isEmpty_TypeName(self) -> bool: ...
