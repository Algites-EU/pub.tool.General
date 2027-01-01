"""Generated mutable contract for AIigType_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
    from eu.algites.tool.codegen.defs.model.aiig_source_bindings_1 import AIigSourceBindings_1
    from eu.algites.tool.codegen.defs.model.aiig_type_content_1 import AIigTypeContent_1
    from eu.algites.tool.codegen.defs.model.aiig_type_identity_1 import AIigTypeIdentity_1
    from eu.algites.tool.codegen.defs.model.aiig_type_reference_1 import AIigTypeReference_1
    from eu.algites.tool.codegen.defs.model.aing_definition_origin_1 import AIngDefinitionOrigin_1
    from eu.algites.tool.codegen.defs.model.aing_resolution_state_1 import AIngResolutionState_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_source_bindings_1 import AIigdSourceBindings_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_type_content_1 import AIigdTypeContent_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_type_identity_1 import AIigdTypeIdentity_1
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.defs.model.aiig_type_1 import AIigType_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject

TIdentity = TypeVar('TIdentity', bound='AIigdTypeIdentity_1')
TSourceBindings = TypeVar('TSourceBindings', bound='AIigdSourceBindings_1')


@AIcdDataObject(title='', description='Declared or synthetic named type', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER, schema_path_prefix='defs.dev.algites.eu')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Type', schema_version=1, schema_url='https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/Type', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Type', schema_version=1, schema_url='https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/Type', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='Type', schema_location='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd')
class AIigdType_1(AIigType_1, AIiTypedSmartDataObject, Generic[TIdentity, TSourceBindings], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigType_1, '__field_labels__', {}),
        'Identity': AIaFieldLabel(label='Identity', roleCode='field.name', labels=()),
        'Origin': AIaFieldLabel(label='Origin', roleCode='field.name', labels=()),
        'Description': AIaFieldLabel(label='Description', roleCode='field.name', labels=()),
        'InheritedFromTypesList': AIaFieldLabel(label='Inherited from types list', roleCode='field.name', labels=()),
        'Content': AIaFieldLabel(label='Content', roleCode='field.name', labels=()),
        'ResolutionState': AIaFieldLabel(label='Resolution state', roleCode='field.name', labels=()),
        'SourceBindings': AIaFieldLabel(label='Source bindings', roleCode='field.name', labels=()),
        'InheritNongeneratedBusinessParentInterface': AIaFieldLabel(label='Inherit nongenerated business parent interface', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def getIdentity(self) -> TIdentity: ...

    @abstractmethod
    def setIdentity(self, a_value: TIdentity) -> None: ...

    @abstractmethod
    def _getRaw_Identity(self) -> TIdentity: ...

    @abstractmethod
    def _isPresent_Identity(self) -> bool: ...

    @abstractmethod
    def _unset_Identity(self) -> None: ...

    @abstractmethod
    def setOrigin(self, a_value: AIngDefinitionOrigin_1) -> None: ...

    @abstractmethod
    def _getRaw_Origin(self) -> AIngDefinitionOrigin_1: ...

    @abstractmethod
    def _isPresent_Origin(self) -> bool: ...

    @abstractmethod
    def _unset_Origin(self) -> None: ...

    @abstractmethod
    def setDescription(self, a_value: str) -> None: ...

    @abstractmethod
    def _getRaw_Description(self) -> str: ...

    @abstractmethod
    def _isPresent_Description(self) -> bool: ...

    @abstractmethod
    def _unset_Description(self) -> None: ...

    @abstractmethod
    def _setEmpty_Description(self) -> None: ...

    @abstractmethod
    def _isEmpty_Description(self) -> bool: ...

    @abstractmethod
    def getInheritedFromTypesList(self) -> AIiBoundedList[AIigTypeReference_1]: ...

    @abstractmethod
    def _getRaw_InheritedFromTypesList(self) -> AIiBoundedList[AIigTypeReference_1]: ...

    @abstractmethod
    def _isPresent_InheritedFromTypesList(self) -> bool: ...

    @abstractmethod
    def _unset_InheritedFromTypesList(self) -> None: ...

    @abstractmethod
    def setContent(self, a_value: AIigdTypeContent_1) -> None: ...

    @abstractmethod
    def _getRaw_Content(self) -> AIigdTypeContent_1: ...

    @abstractmethod
    def _isPresent_Content(self) -> bool: ...

    @abstractmethod
    def _unset_Content(self) -> None: ...

    @abstractmethod
    def setResolutionState(self, a_value: AIngResolutionState_1) -> None: ...

    @abstractmethod
    def _getRaw_ResolutionState(self) -> AIngResolutionState_1: ...

    @abstractmethod
    def _isPresent_ResolutionState(self) -> bool: ...

    @abstractmethod
    def _unset_ResolutionState(self) -> None: ...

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

    @abstractmethod
    def setInheritNongeneratedBusinessParentInterface(self, a_value: bool) -> None: ...

    @abstractmethod
    def _getRaw_InheritNongeneratedBusinessParentInterface(self) -> bool: ...

    @abstractmethod
    def _isPresent_InheritNongeneratedBusinessParentInterface(self) -> bool: ...

    @abstractmethod
    def _unset_InheritNongeneratedBusinessParentInterface(self) -> None: ...
