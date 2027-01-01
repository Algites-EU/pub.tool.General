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
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.naming.convention.aiig_common_naming_conventions_1 import AIigCommonNamingConventions_1

if TYPE_CHECKING:
    from .aiig_codegen_common_naming_conventions_property_common_codegen_name_conventions_1 import AIigCodegenCommonNamingConventionsPropertyCommonCodegenNameConventions_1


from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
@AIcdDataObject(description='New common naming profiles; other-domain roles forbidden.')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.common.naming.codegen-common-naming-conventions', schema_version=1, schema_url='https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.jsondef.schema.json')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.common.naming.codegen-common-naming-conventions', schema_version=1, schema_url='https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.yamldef.schema.json')
class AIigCodegenCommonNamingConventions_1(AIigCommonNamingConventions_1, abstract=True):
    """New common naming profiles; other-domain roles forbidden."""


    __data_object_type_imports__ = {'AIigCodegenCommonNamingConventionsPropertyCommonCodegenNameConventions_1': 'eu.algites.tool.codegen.common.naming.aiig_codegen_common_naming_conventions_property_common_codegen_name_conventions_1:AIigCodegenCommonNamingConventionsPropertyCommonCodegenNameConventions_1'}

    class CONST:
        """Stable key IDs and field names for this DataObject."""
        FIELD_NAME___COMMON_CODEGEN_NAME_CONVENTIONS = 'CommonCodegenNameConventions'

    @AIaDataObjectFieldJsonSchema(data_field_name='CommonCodegenNameConventions')
    @AIaDataObjectFieldYamlSchema(data_field_name='CommonCodegenNameConventions')
    @AIaDataObjectFieldXmlSchema(namespace='', namespace_local_name='CommonCodegenNameConventions', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, order=0, min_item_count=1, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getCommonCodegenNameConventions(self) -> AIigCodegenCommonNamingConventionsPropertyCommonCodegenNameConventions_1:
        """Return Canonical field CommonCodegenNameConventions. (required, cardinality 1..1)."""
        raise NotImplementedError

