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
from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_named_value_kind import AInXmlNamedValueKind

if TYPE_CHECKING:
    from .aing_element_kind_1 import AIngElementKind_1
    from .aiig_structure_1 import AIigStructure_1
    from .aiig_xml_wire_name_1 import AIigXmlWireName_1
    from .aiig_key_definition_1 import AIigKeyDefinition_1
    from .aiig_source_bindings_1 import AIigSourceBindings_1


from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
@AIcdDataObject(description='Member of an ELEMENTLIST: referenced serialized member or unnamed embedded structural group.')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Element', schema_version=1)
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Element', schema_version=1)
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='Element')
class AIigElement_1(AIiDataObject, metaclass=AIcAbstractInterfaceMeta, abstract=True):
    """Member of an ELEMENTLIST: referenced serialized member or unnamed embedded structural group."""


    __data_object_type_imports__ = {'AIngElementKind_1': 'eu.algites.tool.codegen.defs.model.aing_element_kind_1:AIngElementKind_1', 'AIigKeyDefinition_1': 'eu.algites.tool.codegen.defs.model.aiig_key_definition_1:AIigKeyDefinition_1', 'AIigStructure_1': 'eu.algites.tool.codegen.defs.model.aiig_structure_1:AIigStructure_1', 'AIigXmlWireName_1': 'eu.algites.tool.codegen.defs.model.aiig_xml_wire_name_1:AIigXmlWireName_1', 'AIigSourceBindings_1': 'eu.algites.tool.codegen.defs.model.aiig_source_bindings_1:AIigSourceBindings_1'}


    __xml_scalar_type_imports__ = {'element_kind': 'eu.algites.tool.codegen.defs.model.aing_element_kind_1:AIngElementKind_1'}

    __xml_repeated_fields__ = ('KeyDefinitionsList',)

    class CONST:
        """Stable key IDs and field names for this DataObject."""
        SEMANTIC_FIELD_NAME___ELEMENT_KIND = 'ElementKind'
        SEMANTIC_FIELD_NAME___NAME = 'Name'
        SEMANTIC_FIELD_NAME___STRUCTURE = 'Structure'
        SEMANTIC_FIELD_NAME___DESCRIPTION = 'Description'
        SEMANTIC_FIELD_NAME___XML_WIRE = 'XmlWire'
        SEMANTIC_FIELD_NAME___KEY_DEFINITIONS_LIST = 'KeyDefinitionsList'
        SEMANTIC_FIELD_NAME___SOURCE_BINDINGS = 'SourceBindings'
        SEMANTIC_FIELD_NAME___MIN_ITEM_COUNT = 'MinItemCount'
        SEMANTIC_FIELD_NAME___MAX_ITEM_COUNT = 'MaxItemCount'
        SEMANTIC_FIELD_NAME___DEFAULT_KIND = 'DefaultKind'
        SEMANTIC_FIELD_NAME___DEFAULT_VALUE = 'DefaultValue'
        SEMANTIC_FIELD_NAME___IS_EMPTY_ALLOWED = 'IsEmptyAllowed'
        SEMANTIC_FIELD_NAME___IS_NULL_ALLOWED = 'IsNullAllowed'

    @AIaDataObjectFieldJsonSchema(data_field_name='element_kind')
    @AIaDataObjectFieldYamlSchema(data_field_name='element_kind')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='element_kind', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, order=0, min_item_count=1, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getElementKind(self) -> AIngElementKind_1:
        """Return Canonical field element_kind. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='name')
    @AIaDataObjectFieldYamlSchema(data_field_name='name')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='name', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, expected_type=str, order=1, min_item_count=1, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getName(self) -> str:
        """Return Canonical field name. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='structure')
    @AIaDataObjectFieldYamlSchema(data_field_name='structure')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='structure', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, order=2, min_item_count=1, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getStructure(self) -> AIigStructure_1:
        """Return Canonical field structure. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='description')
    @AIaDataObjectFieldYamlSchema(data_field_name='description')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='description', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=str, order=3, min_item_count=0, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getDescription(self) -> str:
        """Return Canonical field description. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='xml_wire')
    @AIaDataObjectFieldYamlSchema(data_field_name='xml_wire')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='xml_wire', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, order=4, min_item_count=0, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getXmlWire(self) -> AIigXmlWireName_1:
        """Return Canonical field xml_wire. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='key_definitions')
    @AIaDataObjectFieldYamlSchema(data_field_name='key_definitions')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='key_definitions', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=AIiBoundedList, order=5, min_item_count=0, max_item_count=-1, is_empty_allowed=False)
    @abstractmethod
    def getKeyDefinitionsList(self) -> AIiBoundedList[AIigKeyDefinition_1]:
        """Return Canonical field key_definitions. (optional, cardinality 0..-1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='source_bindings')
    @AIaDataObjectFieldYamlSchema(data_field_name='source_bindings')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='source_bindings', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, order=6, min_item_count=0, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getSourceBindings(self) -> AIigSourceBindings_1:
        """Return Canonical field source_bindings. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='min_item_count')
    @AIaDataObjectFieldYamlSchema(data_field_name='min_item_count')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='min_item_count', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, expected_type=int, order=7, min_item_count=1, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getMinItemCount(self) -> int:
        """Return Canonical field min_item_count. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='max_item_count')
    @AIaDataObjectFieldYamlSchema(data_field_name='max_item_count')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='max_item_count', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, expected_type=int, order=8, min_item_count=1, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getMaxItemCount(self) -> int:
        """Return Canonical field max_item_count. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='default_kind')
    @AIaDataObjectFieldYamlSchema(data_field_name='default_kind')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='default_kind', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=str, order=9, min_item_count=0, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getDefaultKind(self) -> str:
        """Return Canonical field default_kind. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='default_value')
    @AIaDataObjectFieldYamlSchema(data_field_name='default_value')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='default_value', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=str, order=10, min_item_count=0, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getDefaultValue(self) -> str:
        """Return Canonical field default_value. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='is_empty_allowed')
    @AIaDataObjectFieldYamlSchema(data_field_name='is_empty_allowed')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='is_empty_allowed', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=bool, order=11, min_item_count=0, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getIsEmptyAllowed(self) -> bool:
        """Return Canonical field is_empty_allowed. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='is_null_allowed')
    @AIaDataObjectFieldYamlSchema(data_field_name='is_null_allowed')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='is_null_allowed', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=bool, order=12, min_item_count=0, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getIsNullAllowed(self) -> bool:
        """Return Canonical field is_null_allowed. (optional, cardinality 0..1)."""
        raise NotImplementedError

