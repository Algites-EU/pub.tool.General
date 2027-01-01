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
    from .aiig_common_codegen_name_convention_property_structure_naming_1 import AIigCommonCodegenNameConventionPropertyStructureNaming_1
    from .aiig_common_codegen_name_convention_property_schema_metadata_naming_1 import AIigCommonCodegenNameConventionPropertySchemaMetadataNaming_1


from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
@AIcdDataObject(description='CommonCodegenNameConvention')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.common.naming.codegen-common-naming-conventions#/$defs/CommonCodegenNameConvention', schema_version=1)
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.common.naming.codegen-common-naming-conventions#/$defs/CommonCodegenNameConvention', schema_version=1)
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd', namespace_local_name='CommonCodegenNameConvention')
class AIigCommonCodegenNameConvention_1(AIiDataObject, abstract=True):
    """Contract for CommonCodegenNameConvention."""


    __data_object_type_imports__ = {'AIigCommonCodegenNameConventionPropertyStructureNaming_1': 'eu.algites.tool.codegen.common.naming.aiig_common_codegen_name_convention_property_structure_naming_1:AIigCommonCodegenNameConventionPropertyStructureNaming_1', 'AIigCommonCodegenNameConventionPropertySchemaMetadataNaming_1': 'eu.algites.tool.codegen.common.naming.aiig_common_codegen_name_convention_property_schema_metadata_naming_1:AIigCommonCodegenNameConventionPropertySchemaMetadataNaming_1'}


    class CONST:
        """Stable key IDs and field names for this DataObject."""
        FIELD_NAME___STRUCTURE_NAMING = 'StructureNaming'
        FIELD_NAME___INDEXES_STARTING_FROM = 'IndexesStartingFrom'
        FIELD_NAME___SCHEMA_METADATA_NAMING = 'SchemaMetadataNaming'
        FIELD_NAME___NAME = 'name'
        KEY_ID___UNIQUE_STRUCTURE_ROLES = 'UniqueStructureRoles'
        FIELD_NAME___STRUCTURAL_ROLE_ID = 'StructuralRoleId'

    __scoped_key_definitions__ = {
        'StructureNaming': (
            ('Rule', 'UniqueStructureRoles', ('StructuralRoleId',), True),
        ),
    }

    @AIaDataObjectFieldJsonSchema(data_field_name='StructureNaming')
    @AIaDataObjectFieldYamlSchema(data_field_name='StructureNaming')
    @AIaDataObjectFieldXmlSchema(namespace='', namespace_local_name='StructureNaming', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, order=0, min_item_count=1, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getStructureNaming(self) -> AIigCommonCodegenNameConventionPropertyStructureNaming_1:
        """Return Canonical field StructureNaming. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='IndexesStartingFrom')
    @AIaDataObjectFieldYamlSchema(data_field_name='IndexesStartingFrom')
    @AIaDataObjectFieldXmlSchema(namespace='', namespace_local_name='IndexesStartingFrom', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=int, order=1, min_item_count=0, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getIndexesStartingFrom(self) -> int:
        """Return Canonical field IndexesStartingFrom. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='SchemaMetadataNaming')
    @AIaDataObjectFieldYamlSchema(data_field_name='SchemaMetadataNaming')
    @AIaDataObjectFieldXmlSchema(namespace='', namespace_local_name='SchemaMetadataNaming', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, order=2, min_item_count=0, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getSchemaMetadataNaming(self) -> AIigCommonCodegenNameConventionPropertySchemaMetadataNaming_1:
        """Return Canonical field SchemaMetadataNaming. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='name')
    @AIaDataObjectFieldYamlSchema(data_field_name='name')
    @AIaDataObjectFieldStringConstraints(min_length=1)
    @AIaDataObjectFieldXmlSchema(namespace='', namespace_local_name='name', value_kind=AInXmlNamedValueKind.ATTRIBUTE)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, expected_type=str, order=3, min_item_count=1, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getName(self) -> str:
        """Return Canonical field name. (required, cardinality 1..1)."""
        raise NotImplementedError

