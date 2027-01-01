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
from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_named_value_kind import AInXmlNamedValueKind

if TYPE_CHECKING:
    from .aiig_generated_data_object_method_structure_naming_rule_1 import AIigGeneratedDataObjectMethodStructureNamingRule_1


from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
@AIcdDataObject(description='GeneratedDataObjectMethodNameConventionPropertyStructureNaming')
@AIaDataObjectJsonSchema(schema_id='generators/code/common/src/product/jsondefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.jsondef.schema.json#/$defs/GeneratedDataObjectMethodNameConvention/properties/StructureNaming#synthetic:synthetic_property_type', schema_version=1)
@AIaDataObjectYamlSchema(schema_id='generators/code/common/src/product/yamldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.yamldef.schema.json#/$defs/GeneratedDataObjectMethodNameConvention/properties/StructureNaming#synthetic:synthetic_property_type', schema_version=1)
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='', namespace_local_name='generators/code/common/src/product/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd/schema/GeneratedDataObjectMethodNameConvention/sequence/sequence/0#synthetic:synthetic_property_type')
class AIigGeneratedDataObjectMethodNameConventionPropertyStructureNaming_1(AIiDataObject, abstract=True):
    """Contract for GeneratedDataObjectMethodNameConventionPropertyStructureNaming."""


    __data_object_type_imports__ = {'AIigGeneratedDataObjectMethodStructureNamingRule_1': 'eu.algites.tool.codegen.common.naming.aiig_generated_data_object_method_structure_naming_rule_1:AIigGeneratedDataObjectMethodStructureNamingRule_1'}


    __xml_repeated_fields__ = ('RuleList',)

    class CONST:
        """Stable key IDs and field names for this DataObject."""
        FIELD_NAME___RULE = 'Rule'

    @AIaDataObjectFieldJsonSchema(data_field_name='Rule')
    @AIaDataObjectFieldYamlSchema(data_field_name='Rule')
    @AIaDataObjectFieldXmlSchema(namespace='', namespace_local_name='Rule', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=AIiMultiMappedList, order=0, min_item_count=0, max_item_count=-1, is_empty_allowed=False)
    @abstractmethod
    def getRuleList(self) -> AIiMultiMappedList[AIigGeneratedDataObjectMethodStructureNamingRule_1]:
        """Return Canonical field Rule. (optional, cardinality 0..-1)."""
        raise NotImplementedError

