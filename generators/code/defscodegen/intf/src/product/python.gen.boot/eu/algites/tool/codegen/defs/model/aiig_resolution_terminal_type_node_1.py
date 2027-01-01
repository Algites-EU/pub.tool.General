from __future__ import annotations
from eu.algites.lib.common.techbase.aic_abstract_interface_meta import AIcAbstractInterfaceMeta
from typing import Any

from abc import ABC, abstractmethod
from typing import TYPE_CHECKING
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_field_json_schema import AIaDataObjectFieldJsonSchema
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_field_yaml_schema import AIaDataObjectFieldYamlSchema
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema
from eu.algites.lib.data.dataobject.ain_field_presence_kind import AInFieldPresenceKind
from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_named_value_kind import AInXmlNamedValueKind

if TYPE_CHECKING:
    from .aing_resolution_terminal_type_node_kind_1 import AIngResolutionTerminalTypeNodeKind_1


from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
@AIcdDataObject(description='Canonical terminal type resolution node')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/ResolutionTerminalTypeNode', schema_version=1)
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/ResolutionTerminalTypeNode', schema_version=1)
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='ResolutionTerminalTypeNode')
class AIigResolutionTerminalTypeNode_1(AIiDataObject, metaclass=AIcAbstractInterfaceMeta, abstract=True):
    """Canonical terminal type resolution node"""


    __data_object_type_imports__ = {'AIngResolutionTerminalTypeNodeKind_1': 'eu.algites.tool.codegen.defs.model.aing_resolution_terminal_type_node_kind_1:AIngResolutionTerminalTypeNodeKind_1'}


    __xml_scalar_type_imports__ = {'resolution_terminal_type_node_kind': 'eu.algites.tool.codegen.defs.model.aing_resolution_terminal_type_node_kind_1:AIngResolutionTerminalTypeNodeKind_1'}

    class CONST:
        """Stable key IDs and field names for this DataObject."""
        SEMANTIC_FIELD_NAME___RESOLUTION_TERMINAL_TYPE_NODE_KIND = 'ResolutionTerminalTypeNodeKind'
        SEMANTIC_FIELD_NAME___FORMAT = 'Format'
        SEMANTIC_FIELD_NAME___MIN_LENGTH = 'MinLength'
        SEMANTIC_FIELD_NAME___MAX_LENGTH = 'MaxLength'
        SEMANTIC_FIELD_NAME___PATTERN = 'Pattern'
        SEMANTIC_FIELD_NAME___MINIMUM = 'Minimum'
        SEMANTIC_FIELD_NAME___MAXIMUM = 'Maximum'
        SEMANTIC_FIELD_NAME___EXCLUSIVE_MINIMUM = 'ExclusiveMinimum'
        SEMANTIC_FIELD_NAME___EXCLUSIVE_MAXIMUM = 'ExclusiveMaximum'
        SEMANTIC_FIELD_NAME___MULTIPLE_OF = 'MultipleOf'

    @AIaDataObjectFieldJsonSchema(data_field_name='resolution_terminal_type_node_kind')
    @AIaDataObjectFieldYamlSchema(data_field_name='resolution_terminal_type_node_kind')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='resolution_terminal_type_node_kind', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, order=0, min_item_count=1, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getResolutionTerminalTypeNodeKind(self) -> AIngResolutionTerminalTypeNodeKind_1:
        """Return Canonical field resolution_terminal_type_node_kind. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='format')
    @AIaDataObjectFieldYamlSchema(data_field_name='format')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='format', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=str, order=1, min_item_count=0, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getFormat(self) -> str:
        """Return Canonical field format. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='min_length')
    @AIaDataObjectFieldYamlSchema(data_field_name='min_length')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='min_length', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=int, order=2, min_item_count=0, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getMinLength(self) -> int:
        """Return Canonical field min_length. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='max_length')
    @AIaDataObjectFieldYamlSchema(data_field_name='max_length')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='max_length', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=int, order=3, min_item_count=0, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getMaxLength(self) -> int:
        """Return Canonical field max_length. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='pattern')
    @AIaDataObjectFieldYamlSchema(data_field_name='pattern')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='pattern', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=str, order=4, min_item_count=0, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getPattern(self) -> str:
        """Return Canonical field pattern. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='minimum')
    @AIaDataObjectFieldYamlSchema(data_field_name='minimum')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='minimum', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=str, order=5, min_item_count=0, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getMinimum(self) -> str:
        """Return Canonical field minimum. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='maximum')
    @AIaDataObjectFieldYamlSchema(data_field_name='maximum')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='maximum', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=str, order=6, min_item_count=0, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getMaximum(self) -> str:
        """Return Canonical field maximum. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='exclusive_minimum')
    @AIaDataObjectFieldYamlSchema(data_field_name='exclusive_minimum')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='exclusive_minimum', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=bool, order=7, min_item_count=0, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getExclusiveMinimum(self) -> bool:
        """Return Canonical field exclusive_minimum. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='exclusive_maximum')
    @AIaDataObjectFieldYamlSchema(data_field_name='exclusive_maximum')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='exclusive_maximum', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=bool, order=8, min_item_count=0, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getExclusiveMaximum(self) -> bool:
        """Return Canonical field exclusive_maximum. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='multiple_of')
    @AIaDataObjectFieldYamlSchema(data_field_name='multiple_of')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='multiple_of', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=str, order=9, min_item_count=0, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getMultipleOf(self) -> str:
        """Return Canonical field multiple_of. (optional, cardinality 0..1)."""
        raise NotImplementedError

