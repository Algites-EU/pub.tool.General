from __future__ import annotations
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
    from .aing_generated_dataobject_schema_metadata_kind_1 import AIngGeneratedDataobjectSchemaMetadataKind_1


from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
@AIcdDataObject(description='GeneratedDataObjectMethodSchemaMetadataNamingRule')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.common.naming.data-object-naming-conventions#/$defs/GeneratedDataObjectMethodSchemaMetadataNamingRule', schema_version=1)
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.common.naming.data-object-naming-conventions#/$defs/GeneratedDataObjectMethodSchemaMetadataNamingRule', schema_version=1)
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd', namespace_local_name='GeneratedDataObjectMethodSchemaMetadataNamingRule')
class AIigGeneratedDataObjectMethodSchemaMetadataNamingRule_1(AIiDataObject, abstract=True):
    """Contract for GeneratedDataObjectMethodSchemaMetadataNamingRule."""


    __data_object_type_imports__ = {'AIngGeneratedDataobjectSchemaMetadataKind_1': 'eu.algites.tool.codegen.common.naming.aing_generated_dataobject_schema_metadata_kind_1:AIngGeneratedDataobjectSchemaMetadataKind_1'}


    __xml_scalar_type_imports__ = {'StructuralRoleId': 'eu.algites.tool.codegen.common.naming.aing_generated_dataobject_schema_metadata_kind_1:AIngGeneratedDataobjectSchemaMetadataKind_1'}

    class CONST:
        """Stable key IDs and field names for this DataObject."""
        FIELD_NAME___VALUE = 'Value'
        FIELD_NAME___STRUCTURAL_ROLE_ID = 'StructuralRoleId'

    @AIaDataObjectFieldJsonSchema(data_field_name='Value')
    @AIaDataObjectFieldYamlSchema(data_field_name='Value')
    @AIaDataObjectFieldXmlSchema(namespace='', namespace_local_name='Value', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, expected_type=str, order=0, min_item_count=1, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getValue(self) -> str:
        """Return Canonical field Value. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='StructuralRoleId')
    @AIaDataObjectFieldYamlSchema(data_field_name='StructuralRoleId')
    @AIaDataObjectFieldXmlSchema(namespace='', namespace_local_name='StructuralRoleId', value_kind=AInXmlNamedValueKind.ATTRIBUTE)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, order=1, min_item_count=1, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getStructuralRoleId(self) -> AIngGeneratedDataobjectSchemaMetadataKind_1:
        """Return Canonical field StructuralRoleId. (required, cardinality 1..1)."""
        raise NotImplementedError

