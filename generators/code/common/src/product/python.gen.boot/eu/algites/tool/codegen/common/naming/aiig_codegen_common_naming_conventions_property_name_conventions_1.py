from __future__ import annotations
from typing import Any

from abc import ABC, abstractmethod
from typing import TYPE_CHECKING
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_named_value_kind import AInXmlNamedValueKind
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_field_json_schema import AIaDataObjectFieldJsonSchema
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_field_yaml_schema import AIaDataObjectFieldYamlSchema
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema
from eu.algites.lib.data.dataobject.ain_field_presence_kind import AInFieldPresenceKind
from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList

if TYPE_CHECKING:
    from .aiig_common_codegen_name_convention_1 import AIigCommonCodegenNameConvention_1


from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
@AIcdDataObject(description='CodegenCommonNamingConventionsPropertyNameConventions')
@AIaDataObjectJsonSchema(schema_id='generators/code/common/src/product/jsondefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.jsondef.schema.json#/properties/CommonCodegenNameConventions/properties/NameConventions#synthetic:synthetic_property_type', schema_version=1)
@AIaDataObjectYamlSchema(schema_id='generators/code/common/src/product/yamldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.yamldef.schema.json#/properties/CommonCodegenNameConventions/properties/NameConventions#synthetic:synthetic_property_type', schema_version=1)
class AIigCodegenCommonNamingConventionsPropertyNameConventions_1(AIiDataObject, abstract=True):
    """Contract for CodegenCommonNamingConventionsPropertyNameConventions."""


    __data_object_type_imports__ = {'AIigCommonCodegenNameConvention_1': 'eu.algites.tool.codegen.common.naming.aiig_common_codegen_name_convention_1:AIigCommonCodegenNameConvention_1'}

    class CONST:
        """Stable key IDs and field names for this DataObject."""
        FIELD_NAME___NAME_CONVENTION = 'NameConvention'
        KEY_ID___UNIQUE_PROFILE_IDS = 'UniqueProfileIds'
        FIELD_NAME___NAME = 'name'

    __key_definitions__ = {
        'NameConvention': ((CONST.KEY_ID___UNIQUE_PROFILE_IDS, (CONST.FIELD_NAME___NAME,), True),),
    }

    @AIaDataObjectFieldJsonSchema(data_field_name='NameConvention')
    @AIaDataObjectFieldYamlSchema(data_field_name='NameConvention')
    @AIaDataObjectFieldXmlSchema(namespace='', namespace_local_name='NameConvention', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=AIiMultiMappedList, order=0, min_item_count=0, max_item_count=-1, is_empty_allowed=False)
    @abstractmethod
    def getNameConventionList(self) -> AIiMultiMappedList[AIigCommonCodegenNameConvention_1]:
        """Return Canonical field NameConvention. (optional, cardinality 0..-1)."""
        raise NotImplementedError

