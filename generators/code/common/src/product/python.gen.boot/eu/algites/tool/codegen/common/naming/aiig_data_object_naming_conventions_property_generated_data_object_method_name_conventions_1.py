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
    from .aiig_data_object_naming_conventions_property_name_conventions_1 import AIigDataObjectNamingConventionsPropertyNameConventions_1


from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
@AIcdDataObject(description='DataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions')
@AIaDataObjectJsonSchema(schema_id='generators/code/common/src/product/jsondefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.jsondef.schema.json#/properties/GeneratedDataObjectMethodNameConventions#synthetic:synthetic_property_type', schema_version=1)
@AIaDataObjectYamlSchema(schema_id='generators/code/common/src/product/yamldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.yamldef.schema.json#/properties/GeneratedDataObjectMethodNameConventions#synthetic:synthetic_property_type', schema_version=1)
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='', namespace_local_name='generators/code/common/src/product/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd/schema/DataObjectNamingConventions/complexContent/extension/sequence/sequence/0#synthetic:synthetic_property_type')
class AIigDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1(AIiDataObject, abstract=True):
    """Contract for DataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions."""


    __data_object_type_imports__ = {'AIigDataObjectNamingConventionsPropertyNameConventions_1': 'eu.algites.tool.codegen.common.naming.aiig_data_object_naming_conventions_property_name_conventions_1:AIigDataObjectNamingConventionsPropertyNameConventions_1'}


    class CONST:
        """Stable key IDs and field names for this DataObject."""
        FIELD_NAME___NAME_CONVENTIONS = 'NameConventions'
        KEY_ID___UNIQUE_METHOD_NAMING_PROFILES = 'UniqueMethodNamingProfiles'
        FIELD_NAME___NAME = 'name'

    __scoped_key_definitions__ = {
        'NameConventions': (
            ('NameConvention', 'UniqueMethodNamingProfiles', ('name',), True),
        ),
    }

    @AIaDataObjectFieldJsonSchema(data_field_name='NameConventions')
    @AIaDataObjectFieldYamlSchema(data_field_name='NameConventions')
    @AIaDataObjectFieldXmlSchema(namespace='', namespace_local_name='NameConventions', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, order=0, min_item_count=1, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getNameConventions(self) -> AIigDataObjectNamingConventionsPropertyNameConventions_1:
        """Return Canonical field NameConventions. (required, cardinality 1..1)."""
        raise NotImplementedError

