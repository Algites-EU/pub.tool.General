from __future__ import annotations
from eu.algites.lib.common.techbase.aic_abstract_interface_meta import AIcAbstractInterfaceMeta
from typing import Any

from abc import ABC, abstractmethod
from typing import TYPE_CHECKING
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
from eu.algites.lib.data.dataobject.jsondefs.aia_data_object_field_json_schema import AIaDataObjectFieldJsonSchema
from eu.algites.lib.data.dataobject.yamldefs.aia_data_object_field_yaml_schema import AIaDataObjectFieldYamlSchema
from eu.algites.lib.data.dataobject.xmldefs.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema
from eu.algites.lib.data.dataobject.ain_field_presence_kind import AInFieldPresenceKind
from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.dataobject.jsondefs.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.yamldefs.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
from eu.algites.lib.data.dataobject.xmldefs.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema
from eu.algites.lib.data.dataobject.xmldefs.ain_xml_named_value_kind import AInXmlNamedValueKind

if TYPE_CHECKING:
    from .aing_definition_origin_1 import AIngDefinitionOrigin_1
    from .aiig_type_content_1 import AIigTypeContent_1
    from .aing_resolution_state_1 import AIngResolutionState_1
    from .aiig_source_bindings_1 import AIigSourceBindings_1


from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
from eu.algites.lib.data.dataobject.xmldefs.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.xmldefs.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
@AIcdDataObject(description='Declared or synthetic named type')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Type', schema_version=1)
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Type', schema_version=1)
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='Type')
class AIigType_1(AIiDataObject, metaclass=AIcAbstractInterfaceMeta, abstract=True):
    """Declared or synthetic named type"""


    __data_object_type_imports__ = {'AIngDefinitionOrigin_1': 'eu.algites.tool.codegen.defs.model.aing_definition_origin_1:AIngDefinitionOrigin_1', 'AIngResolutionState_1': 'eu.algites.tool.codegen.defs.model.aing_resolution_state_1:AIngResolutionState_1', 'AIigTypeContent_1': 'eu.algites.tool.codegen.defs.model.aiig_type_content_1:AIigTypeContent_1', 'AIigSourceBindings_1': 'eu.algites.tool.codegen.defs.model.aiig_source_bindings_1:AIigSourceBindings_1'}


    __xml_scalar_type_imports__ = {'origin': 'eu.algites.tool.codegen.defs.model.aing_definition_origin_1:AIngDefinitionOrigin_1', 'resolution_state': 'eu.algites.tool.codegen.defs.model.aing_resolution_state_1:AIngResolutionState_1'}

    __xml_repeated_fields__ = ('PathSegmentsList', 'InheritedFromTypesList')

    class CONST:
        """Stable key IDs and field names for this DataObject."""
        DATA_FIELD_NAME___IDENTITY = 'identity'
        SEMANTIC_FIELD_NAME___IDENTITY = 'Identity'
        DATA_FIELD_NAME___NAME = 'name'
        SEMANTIC_FIELD_NAME___NAME = 'Name'
        DATA_FIELD_NAME___ORIGIN = 'origin'
        SEMANTIC_FIELD_NAME___ORIGIN = 'Origin'
        DATA_FIELD_NAME___SCHEMA_VERSION = 'schema_version'
        SEMANTIC_FIELD_NAME___SCHEMA_VERSION = 'SchemaVersion'
        DATA_FIELD_NAME___DESCRIPTION = 'description'
        SEMANTIC_FIELD_NAME___DESCRIPTION = 'Description'
        DATA_FIELD_NAME___PATH_SEGMENTS = 'path_segments'
        SEMANTIC_FIELD_NAME___PATH_SEGMENTS_LIST = 'PathSegmentsList'
        DATA_FIELD_NAME___INHERITED_FROM_TYPES = 'inherited_from_types'
        SEMANTIC_FIELD_NAME___INHERITED_FROM_TYPES_LIST = 'InheritedFromTypesList'
        DATA_FIELD_NAME___CONTENT = 'content'
        SEMANTIC_FIELD_NAME___CONTENT = 'Content'
        DATA_FIELD_NAME___RESOLUTION_STATE = 'resolution_state'
        SEMANTIC_FIELD_NAME___RESOLUTION_STATE = 'ResolutionState'
        DATA_FIELD_NAME___SOURCE_BINDINGS = 'source_bindings'
        SEMANTIC_FIELD_NAME___SOURCE_BINDINGS = 'SourceBindings'
        DATA_FIELD_NAME___INHERIT_NONGENERATED_BUSINESS_PARENT_INTERFACE = 'inherit_nongenerated_business_parent_interface'
        SEMANTIC_FIELD_NAME___INHERIT_NONGENERATED_BUSINESS_PARENT_INTERFACE = 'InheritNongeneratedBusinessParentInterface'

    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='identity', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(dataFieldName='identity', presence=AInFieldPresenceKind.REQUIRED, allows_null=False, expected_type=str, order=0, min_item_count=1, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getIdentity(self) -> str:
        """Return Canonical field identity. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='name', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(dataFieldName='name', presence=AInFieldPresenceKind.REQUIRED, allows_null=False, expected_type=str, order=1, min_item_count=1, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getName(self) -> str:
        """Return Canonical field name. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='origin', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(dataFieldName='origin', presence=AInFieldPresenceKind.REQUIRED, allows_null=False, order=2, min_item_count=1, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getOrigin(self) -> AIngDefinitionOrigin_1:
        """Return Canonical field origin. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='schema_version', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(dataFieldName='schema_version', presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=str, order=3, min_item_count=0, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getSchemaVersion(self) -> str:
        """Return Canonical field schema_version. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='description', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(dataFieldName='description', presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=str, order=4, min_item_count=0, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getDescription(self) -> str:
        """Return Canonical field description. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='path_segments', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(dataFieldName='path_segments', presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=AIiBoundedList, order=5, min_item_count=0, max_item_count=-1, is_empty_allowed=False)
    @abstractmethod
    def getPathSegmentsList(self) -> AIiBoundedList[str]:
        """Return Canonical field path_segments. (optional, cardinality 0..-1)."""
        raise NotImplementedError

    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='inherited_from_types', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(dataFieldName='inherited_from_types', presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=AIiBoundedList, order=6, min_item_count=0, max_item_count=-1, is_empty_allowed=False)
    @abstractmethod
    def getInheritedFromTypesList(self) -> AIiBoundedList[str]:
        """Return Canonical field inherited_from_types. (optional, cardinality 0..-1)."""
        raise NotImplementedError

    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='content', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(dataFieldName='content', presence=AInFieldPresenceKind.REQUIRED, allows_null=False, order=7, min_item_count=1, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getContent(self) -> AIigTypeContent_1:
        """Return Canonical field content. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='resolution_state', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(dataFieldName='resolution_state', presence=AInFieldPresenceKind.REQUIRED, allows_null=False, order=8, min_item_count=1, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getResolutionState(self) -> AIngResolutionState_1:
        """Return Canonical field resolution_state. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='source_bindings', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(dataFieldName='source_bindings', presence=AInFieldPresenceKind.ALLOWED, allows_null=False, order=9, min_item_count=0, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getSourceBindings(self) -> AIigSourceBindings_1:
        """Return Canonical field source_bindings. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='inherit_nongenerated_business_parent_interface', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(dataFieldName='inherit_nongenerated_business_parent_interface', presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=bool, order=10, min_item_count=0, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getInheritNongeneratedBusinessParentInterface(self) -> bool:
        """Return Canonical field inherit_nongenerated_business_parent_interface. (optional, cardinality 0..1)."""
        raise NotImplementedError

