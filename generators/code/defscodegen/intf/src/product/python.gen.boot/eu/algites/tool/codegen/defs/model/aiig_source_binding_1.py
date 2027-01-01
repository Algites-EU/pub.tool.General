from __future__ import annotations
from typing import Any

from abc import ABC, abstractmethod
from typing import TYPE_CHECKING
from eu.algites.lib.common.techbase.aic_abstract_interface_meta import AIcAbstractInterfaceMeta
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_field_json_schema import AIaDataObjectFieldJsonSchema
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_field_yaml_schema import AIaDataObjectFieldYamlSchema
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema
from eu.algites.lib.data.dataobject.ain_field_presence_kind import AInFieldPresenceKind
from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_named_value_kind import AInXmlNamedValueKind


from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
@AIcdDataObject(description='Exact source binding', schema_path_prefix='defs.dev.algites.eu')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBinding', schema_version=1, schema_url='https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/SourceBinding')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBinding', schema_version=1, schema_url='https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/SourceBinding')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='SourceBinding', schema_location='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd')
class AIigSourceBinding_1(AIiDataObject, metaclass=AIcAbstractInterfaceMeta, abstract=True):
    """Exact source binding"""



    __xml_repeated_fields__ = ('ReferenceIdentitiesList',)

    class CONST:
        """Stable key IDs and field names for this DataObject."""
        SEMANTIC_FIELD_NAME___SOURCE_RESOURCE = 'SourceResource'
        SEMANTIC_FIELD_NAME___SCHEMA_ID = 'SchemaId'
        SEMANTIC_FIELD_NAME___SOURCE_POINTER = 'SourcePointer'
        SEMANTIC_FIELD_NAME___REPRESENTATION_KIND = 'RepresentationKind'
        SEMANTIC_FIELD_NAME___REFERENCE_IDENTITIES_LIST = 'ReferenceIdentitiesList'

    @AIaDataObjectFieldJsonSchema(data_field_name='source_resource')
    @AIaDataObjectFieldYamlSchema(data_field_name='source_resource')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='source_resource', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, expected_type=str, order=0, min_item_count=1, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getSourceResource(self) -> str:
        """Return Canonical field source_resource. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='schema_id')
    @AIaDataObjectFieldYamlSchema(data_field_name='schema_id')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='schema_id', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=str, order=1, min_item_count=0, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getSchemaId(self) -> str:
        """Return Canonical field schema_id. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='source_pointer')
    @AIaDataObjectFieldYamlSchema(data_field_name='source_pointer')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='source_pointer', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, expected_type=str, order=2, min_item_count=1, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getSourcePointer(self) -> str:
        """Return Canonical field source_pointer. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='representation_kind')
    @AIaDataObjectFieldYamlSchema(data_field_name='representation_kind')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='representation_kind', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, expected_type=str, order=3, min_item_count=1, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getRepresentationKind(self) -> str:
        """Return Canonical field representation_kind. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='reference_identities')
    @AIaDataObjectFieldYamlSchema(data_field_name='reference_identities')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='reference_identities', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=AIiBoundedList, order=4, min_item_count=0, max_item_count=-1, is_empty_allowed=False)
    @abstractmethod
    def getReferenceIdentitiesList(self) -> AIiBoundedList[str]:
        """Return Canonical field reference_identities. (optional, cardinality 0..1)."""
        raise NotImplementedError
