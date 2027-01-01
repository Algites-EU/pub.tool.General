from __future__ import annotations
from eu.algites.lib.common.techbase.aic_abstract_interface_meta import AIcAbstractInterfaceMeta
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
    from .aiig_defscodegen_naming_conventions_property_defs_codegen_name_conventions_1 import AIigDefscodegenNamingConventionsPropertyDefsCodegenNameConventions_1


from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
@AIcdDataObject(description='New defs naming profiles; other-domain roles forbidden.')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.naming.defscodegen-naming-conventions', schema_version=1, schema_url='https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/naming/defscodegen-naming-conventions_1.jsondef.schema.json')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.naming.defscodegen-naming-conventions', schema_version=1, schema_url='https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/naming/defscodegen-naming-conventions_1.yamldef.schema.json')
class AIigDefscodegenNamingConventions_1(AIigCommonNamingConventions_1, metaclass=AIcAbstractInterfaceMeta, abstract=True):
    """New defs naming profiles; other-domain roles forbidden."""


    __data_object_type_imports__ = {'AIigDefscodegenNamingConventionsPropertyDefsCodegenNameConventions_1': 'eu.algites.tool.codegen.defs.naming.aiig_defscodegen_naming_conventions_property_defs_codegen_name_conventions_1:AIigDefscodegenNamingConventionsPropertyDefsCodegenNameConventions_1'}

    class CONST:
        """Stable key IDs and field names for this DataObject."""
        SEMANTIC_FIELD_NAME___DEFS_CODEGEN_NAME_CONVENTIONS = 'DefsCodegenNameConventions'

    @AIaDataObjectFieldJsonSchema(data_field_name='DefsCodegenNameConventions')
    @AIaDataObjectFieldYamlSchema(data_field_name='DefsCodegenNameConventions')
    @AIaDataObjectFieldXmlSchema(namespace='', namespace_local_name='DefsCodegenNameConventions', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, order=0, min_item_count=1, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getDefsCodegenNameConventions(self) -> AIigDefscodegenNamingConventionsPropertyDefsCodegenNameConventions_1:
        """Return Canonical field DefsCodegenNameConventions. (required, cardinality 1..1)."""
        raise NotImplementedError

