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
from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
from eu.algites.lib.common.set.aii_bounded_set import AIiBoundedSet
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_named_value_kind import AInXmlNamedValueKind

if TYPE_CHECKING:
    from .aing_language_type_1 import AIngLanguageType_1
    from .aiig_field_binding_type_1 import AIigFieldBindingType_1


from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
@AIcdDataObject(description='Root document selecting schemas and generation targets.')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.schema-field-bindings', schema_version=1, schema_url='https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/schema-field-bindings_1.jsondef.schema.json')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.schema-field-bindings', schema_version=1, schema_url='https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/schema-field-bindings_1.yamldef.schema.json')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.ELEMENT, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/schema-field-bindings_1.xsd', namespace_local_name='schema-field-bindings')
class AIigSchemaFieldBindings_1(AIiDataObject, metaclass=AIcAbstractInterfaceMeta, abstract=True):
    """Root document selecting schemas and generation targets."""


    __data_object_type_imports__ = {'AIngLanguageType_1': 'eu.algites.tool.codegen.defs.aing_language_type_1:AIngLanguageType_1', 'AIigFieldBindingType_1': 'eu.algites.tool.codegen.defs.aiig_field_binding_type_1:AIigFieldBindingType_1'}


    __xml_repeated_fields__ = ('LanguagesSet', 'BindingsList')

    class CONST:
        """Stable key IDs and field names for this DataObject."""
        SEMANTIC_FIELD_NAME___ARTIFACT = 'Artifact'
        SEMANTIC_FIELD_NAME___IMPLEMENTATION_ARTIFACT = 'ImplementationArtifact'
        SEMANTIC_FIELD_NAME___LANGUAGES_SET = 'LanguagesSet'
        SEMANTIC_FIELD_NAME___BINDINGS_LIST = 'BindingsList'

    @AIaDataObjectFieldJsonSchema(data_field_name='artifact')
    @AIaDataObjectFieldYamlSchema(data_field_name='artifact')
    @AIaDataObjectFieldStringConstraints(min_length=1)
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/schema-field-bindings_1.xsd', namespace_local_name='artifact', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, expected_type=str, order=0, min_item_count=1, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getArtifact(self) -> str:
        """Return Specifies the artifact associated with this definition. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='implementation_artifact')
    @AIaDataObjectFieldYamlSchema(data_field_name='implementation_artifact')
    @AIaDataObjectFieldStringConstraints(min_length=1)
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/schema-field-bindings_1.xsd', namespace_local_name='implementation_artifact', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=str, order=1, min_item_count=0, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getImplementationArtifact(self) -> str:
        """Return Specifies the implementation artifact associated with this definition. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='languages')
    @AIaDataObjectFieldYamlSchema(data_field_name='languages')
    @AIaDataObjectFieldListConstraints(min_items=1, unique_items=True)
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/schema-field-bindings_1.xsd', namespace_local_name='languages', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, expected_type=AIiBoundedSet, order=2, min_item_count=1, max_item_count=-1, is_empty_allowed=False)
    @abstractmethod
    def getLanguagesSet(self) -> AIiBoundedSet[AIngLanguageType_1]:
        """Return Canonical field languages. (required, cardinality 1..-1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='bindings')
    @AIaDataObjectFieldYamlSchema(data_field_name='bindings')
    @AIaDataObjectFieldListConstraints(min_items=1)
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/schema-field-bindings_1.xsd', namespace_local_name='bindings', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, expected_type=AIiBoundedList, order=3, min_item_count=1, max_item_count=-1, is_empty_allowed=False)
    @abstractmethod
    def getBindingsList(self) -> AIiBoundedList[AIigFieldBindingType_1]:
        """Return Canonical field bindings. (required, cardinality 1..-1)."""
        raise NotImplementedError

