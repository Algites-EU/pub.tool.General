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


from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
@AIcdDataObject(description='Maps a schema resource and JSON pointer to an optional generated field binding.')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.schema-field-bindings#/$defs/FieldBindingType', schema_version=1)
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.schema-field-bindings#/$defs/FieldBindingType', schema_version=1)
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/schema-field-bindings_1.xsd', namespace_local_name='FieldBindingType')
class AIigFieldBindingType_1(AIiDataObject, metaclass=AIcAbstractInterfaceMeta, abstract=True):
    """Maps a schema resource and JSON pointer to an optional generated field binding."""



    class CONST:
        """Stable key IDs and field names for this DataObject."""
        SEMANTIC_FIELD_NAME___SCHEMA = 'Schema'
        SEMANTIC_FIELD_NAME___POINTER = 'Pointer'
        SEMANTIC_FIELD_NAME___NAME = 'Name'
        SEMANTIC_FIELD_NAME___COMMON_ONE_OF_FIELDS = 'CommonOneOfFields'

    @AIaDataObjectFieldJsonSchema(data_field_name='schema')
    @AIaDataObjectFieldYamlSchema(data_field_name='schema')
    @AIaDataObjectFieldStringConstraints(min_length=1)
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/schema-field-bindings_1.xsd', namespace_local_name='schema', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, expected_type=str, order=0, min_item_count=1, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getSchema(self) -> str:
        """Return Canonical URI or path identifying the source schema. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='pointer')
    @AIaDataObjectFieldYamlSchema(data_field_name='pointer')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/schema-field-bindings_1.xsd', namespace_local_name='pointer', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=str, order=1, min_item_count=0, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getPointer(self) -> str:
        """Return Optional JSON Pointer identifying a particular position within the schema. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='name')
    @AIaDataObjectFieldYamlSchema(data_field_name='name')
    @AIaDataObjectFieldStringConstraints(min_length=1)
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/schema-field-bindings_1.xsd', namespace_local_name='name', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=str, order=2, min_item_count=0, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getName(self) -> str:
        """Return Optional override of the generated binding name. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='common_one_of_fields')
    @AIaDataObjectFieldYamlSchema(data_field_name='common_one_of_fields')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/schema-field-bindings_1.xsd', namespace_local_name='common_one_of_fields', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=bool, order=3, min_item_count=0, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getCommonOneOfFields(self) -> bool:
        """Return Whether shared fields from oneOf branches are retained in bindings. (optional, cardinality 0..1)."""
        raise NotImplementedError

