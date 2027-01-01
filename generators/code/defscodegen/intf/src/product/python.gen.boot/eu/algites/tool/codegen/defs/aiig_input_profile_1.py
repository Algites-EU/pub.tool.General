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

if TYPE_CHECKING:
    from .aing_source_kind_type_1 import AIngSourceKindType_1


from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
@AIcdDataObject(description='Root document configuring one input-definition family.')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.input-profile', schema_version=1, schema_url='https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/input-profile_1.jsondef.schema.json')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.input-profile', schema_version=1, schema_url='https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/input-profile_1.yamldef.schema.json')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.ELEMENT, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/input-profile_1.xsd', namespace_local_name='InputProfile')
class AIigInputProfile_1(AIiDataObject, metaclass=AIcAbstractInterfaceMeta, abstract=True):
    """Root document configuring one input-definition family."""


    __data_object_type_imports__ = {'AIngSourceKindType_1': 'eu.algites.tool.codegen.defs.aing_source_kind_type_1:AIngSourceKindType_1'}


    __xml_scalar_type_imports__ = {'SourceKind': 'eu.algites.tool.codegen.defs.aing_source_kind_type_1:AIngSourceKindType_1'}

    class CONST:
        """Stable key IDs and field names for this DataObject."""
        SEMANTIC_FIELD_NAME___SOURCE_KIND = 'SourceKind'
        SEMANTIC_FIELD_NAME___NAMING_PROFILE = 'NamingProfile'
        SEMANTIC_FIELD_NAME___REQUIRE_CANONICAL_IDENTITY = 'RequireCanonicalIdentity'
        SEMANTIC_FIELD_NAME___REQUIRE_DEFINITION_VERSION = 'RequireDefinitionVersion'

    @AIaDataObjectFieldJsonSchema(data_field_name='SourceKind')
    @AIaDataObjectFieldYamlSchema(data_field_name='SourceKind')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/input-profile_1.xsd', namespace_local_name='SourceKind', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, order=0, min_item_count=1, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getSourceKind(self) -> AIngSourceKindType_1:
        """Return Selects the source-definition family handled by the frontend. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='NamingProfile')
    @AIaDataObjectFieldYamlSchema(data_field_name='NamingProfile')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/input-profile_1.xsd', namespace_local_name='NamingProfile', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=str, order=1, min_item_count=0, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getNamingProfile(self) -> str:
        """Return Names the naming profile applied while interpreting and generating identifiers. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='RequireCanonicalIdentity')
    @AIaDataObjectFieldYamlSchema(data_field_name='RequireCanonicalIdentity')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/input-profile_1.xsd', namespace_local_name='RequireCanonicalIdentity', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=bool, order=2, min_item_count=0, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getRequireCanonicalIdentity(self) -> bool:
        """Return Requires every loaded definition to expose a canonical identity. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='RequireDefinitionVersion')
    @AIaDataObjectFieldYamlSchema(data_field_name='RequireDefinitionVersion')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/input-profile_1.xsd', namespace_local_name='RequireDefinitionVersion', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=bool, order=3, min_item_count=0, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getRequireDefinitionVersion(self) -> bool:
        """Return Requires every loaded definition to expose a semantic version. (optional, cardinality 0..1)."""
        raise NotImplementedError

