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

if TYPE_CHECKING:
    from .aiig_codegen_common_naming_conventions_property_name_conventions_1 import AIigCodegenCommonNamingConventionsPropertyNameConventions_1


from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
@AIcdDataObject(description='CodegenCommonNamingConventionsPropertyCommonCodegenNameConventions')
@AIaDataObjectJsonSchema(schema_id='generators/code/common/src/product/jsondefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.jsondef.schema.json#/properties/CommonCodegenNameConventions#synthetic:synthetic_property_type', schema_version=1)
@AIaDataObjectYamlSchema(schema_id='generators/code/common/src/product/yamldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.yamldef.schema.json#/properties/CommonCodegenNameConventions#synthetic:synthetic_property_type', schema_version=1)
class AIigCodegenCommonNamingConventionsPropertyCommonCodegenNameConventions_1(AIiDataObject, abstract=True):
    """Contract for CodegenCommonNamingConventionsPropertyCommonCodegenNameConventions."""


    __data_object_type_imports__ = {'AIigCodegenCommonNamingConventionsPropertyNameConventions_1': 'eu.algites.tool.codegen.common.naming.aiig_codegen_common_naming_conventions_property_name_conventions_1:AIigCodegenCommonNamingConventionsPropertyNameConventions_1'}

    class CONST:
        """Stable key IDs and field names for this DataObject."""
        FIELD_NAME___NAME_CONVENTIONS = 'NameConventions'

    @AIaDataObjectFieldJsonSchema(data_field_name='NameConventions')
    @AIaDataObjectFieldYamlSchema(data_field_name='NameConventions')
    @AIaDataObjectFieldXmlSchema(namespace='', namespace_local_name='NameConventions', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, order=0, min_item_count=1, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getNameConventions(self) -> AIigCodegenCommonNamingConventionsPropertyNameConventions_1:
        """Return Canonical field NameConventions. (required, cardinality 1..1)."""
        raise NotImplementedError

