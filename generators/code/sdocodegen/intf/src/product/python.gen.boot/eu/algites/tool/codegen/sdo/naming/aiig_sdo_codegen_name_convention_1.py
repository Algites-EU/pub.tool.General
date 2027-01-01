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
    from .aiig_sdo_codegen_name_convention_property_structure_naming_1 import AIigSdoCodegenNameConventionPropertyStructureNaming_1


from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
@AIcdDataObject(description='SdoCodegenNameConvention')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.sdo.naming.sdocodegen-naming-conventions#/$defs/SdoCodegenNameConvention', schema_version=1)
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.sdo.naming.sdocodegen-naming-conventions#/$defs/SdoCodegenNameConvention', schema_version=1)
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.xsd', namespace_local_name='SdoCodegenNameConvention')
class AIigSdoCodegenNameConvention_1(AIiDataObject, abstract=True):
    """Contract for SdoCodegenNameConvention."""


    __data_object_type_imports__ = {'AIigSdoCodegenNameConventionPropertyStructureNaming_1': 'eu.algites.tool.codegen.sdo.naming.aiig_sdo_codegen_name_convention_property_structure_naming_1:AIigSdoCodegenNameConventionPropertyStructureNaming_1'}


    class CONST:
        """Stable key IDs and field names for this DataObject."""
        FIELD_NAME___COMMON_NAMING_CONVENTION = 'CommonNamingConvention'
        FIELD_NAME___STRUCTURE_NAMING = 'StructureNaming'
        FIELD_NAME___NAME = 'name'
        KEY_ID___UNIQUE_STRUCTURE_ROLES = 'UniqueStructureRoles'
        FIELD_NAME___STRUCTURAL_ROLE_ID = 'StructuralRoleId'

    __scoped_key_definitions__ = {
        'StructureNaming': (
            ('Rule', 'UniqueStructureRoles', ('StructuralRoleId',), True),
        ),
    }

    @AIaDataObjectFieldJsonSchema(data_field_name='CommonNamingConvention')
    @AIaDataObjectFieldYamlSchema(data_field_name='CommonNamingConvention')
    @AIaDataObjectFieldXmlSchema(namespace='', namespace_local_name='CommonNamingConvention', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, expected_type=str, order=0, min_item_count=1, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getCommonNamingConvention(self) -> str:
        """Return Canonical field CommonNamingConvention. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='StructureNaming')
    @AIaDataObjectFieldYamlSchema(data_field_name='StructureNaming')
    @AIaDataObjectFieldXmlSchema(namespace='', namespace_local_name='StructureNaming', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, order=1, min_item_count=1, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getStructureNaming(self) -> AIigSdoCodegenNameConventionPropertyStructureNaming_1:
        """Return Canonical field StructureNaming. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='name')
    @AIaDataObjectFieldYamlSchema(data_field_name='name')
    @AIaDataObjectFieldStringConstraints(min_length=1)
    @AIaDataObjectFieldXmlSchema(namespace='', namespace_local_name='name', value_kind=AInXmlNamedValueKind.ATTRIBUTE)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, expected_type=str, order=2, min_item_count=1, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getName(self) -> str:
        """Return Canonical field name. (required, cardinality 1..1)."""
        raise NotImplementedError

