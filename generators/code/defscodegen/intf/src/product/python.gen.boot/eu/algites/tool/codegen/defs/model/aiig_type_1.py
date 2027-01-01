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

if TYPE_CHECKING:
    from .aiig_type_identity_1 import AIigTypeIdentity_1
    from .aing_definition_origin_1 import AIngDefinitionOrigin_1
    from .aiig_type_reference_1 import AIigTypeReference_1
    from .aiig_type_content_1 import AIigTypeContent_1
    from .aing_resolution_state_1 import AIngResolutionState_1
    from .aiig_source_bindings_1 import AIigSourceBindings_1


from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
@AIcdDataObject(description='Declared or synthetic named type', schema_path_prefix='defs.dev.algites.eu')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Type', schema_version=1, schema_url='https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/Type')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Type', schema_version=1, schema_url='https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/Type')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='Type', schema_location='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd')
class AIigType_1(AIiDataObject, metaclass=AIcAbstractInterfaceMeta, abstract=True):
    """Declared or synthetic named type"""


    __data_object_type_imports__ = {'AIngDefinitionOrigin_1': 'eu.algites.tool.codegen.defs.model.aing_definition_origin_1:AIngDefinitionOrigin_1', 'AIngResolutionState_1': 'eu.algites.tool.codegen.defs.model.aing_resolution_state_1:AIngResolutionState_1', 'AIigTypeIdentity_1': 'eu.algites.tool.codegen.defs.model.aiig_type_identity_1:AIigTypeIdentity_1', 'AIigTypeReference_1': 'eu.algites.tool.codegen.defs.model.aiig_type_reference_1:AIigTypeReference_1', 'AIigTypeContent_1': 'eu.algites.tool.codegen.defs.model.aiig_type_content_1:AIigTypeContent_1', 'AIigSourceBindings_1': 'eu.algites.tool.codegen.defs.model.aiig_source_bindings_1:AIigSourceBindings_1'}


    __xml_scalar_type_imports__ = {'origin': 'eu.algites.tool.codegen.defs.model.aing_definition_origin_1:AIngDefinitionOrigin_1', 'resolution_state': 'eu.algites.tool.codegen.defs.model.aing_resolution_state_1:AIngResolutionState_1'}

    __xml_repeated_fields__ = ('InheritedFromTypesList',)

    class CONST:
        """Stable key IDs and field names for this DataObject."""
        SEMANTIC_FIELD_NAME___IDENTITY = 'Identity'
        SEMANTIC_FIELD_NAME___ORIGIN = 'Origin'
        SEMANTIC_FIELD_NAME___DESCRIPTION = 'Description'
        SEMANTIC_FIELD_NAME___INHERITED_FROM_TYPES_LIST = 'InheritedFromTypesList'
        SEMANTIC_FIELD_NAME___CONTENT = 'Content'
        SEMANTIC_FIELD_NAME___RESOLUTION_STATE = 'ResolutionState'
        SEMANTIC_FIELD_NAME___SOURCE_BINDINGS = 'SourceBindings'
        SEMANTIC_FIELD_NAME___INHERIT_NONGENERATED_BUSINESS_PARENT_INTERFACE = 'InheritNongeneratedBusinessParentInterface'

    @AIaDataObjectFieldJsonSchema(data_field_name='identity')
    @AIaDataObjectFieldYamlSchema(data_field_name='identity')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='identity', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, order=0, min_item_count=0, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getIdentity(self) -> AIigTypeIdentity_1:
        """Return Canonical field identity. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='origin')
    @AIaDataObjectFieldYamlSchema(data_field_name='origin')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='origin', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, order=1, min_item_count=1, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getOrigin(self) -> AIngDefinitionOrigin_1:
        """Return Canonical field origin. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='description')
    @AIaDataObjectFieldYamlSchema(data_field_name='description')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='description', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=str, order=2, min_item_count=0, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getDescription(self) -> str:
        """Return Canonical field description. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='inherited_from_types')
    @AIaDataObjectFieldYamlSchema(data_field_name='inherited_from_types')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='inherited_from_types', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=AIiBoundedList, order=3, min_item_count=0, max_item_count=-1, is_empty_allowed=False)
    @abstractmethod
    def getInheritedFromTypesList(self) -> AIiBoundedList[AIigTypeReference_1]:
        """Return Canonical field inherited_from_types. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='content')
    @AIaDataObjectFieldYamlSchema(data_field_name='content')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='content', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, order=4, min_item_count=1, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getContent(self) -> AIigTypeContent_1:
        """Return Canonical field content. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='resolution_state')
    @AIaDataObjectFieldYamlSchema(data_field_name='resolution_state')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='resolution_state', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, order=5, min_item_count=1, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getResolutionState(self) -> AIngResolutionState_1:
        """Return Canonical field resolution_state. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='source_bindings')
    @AIaDataObjectFieldYamlSchema(data_field_name='source_bindings')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='source_bindings', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, order=6, min_item_count=0, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getSourceBindings(self) -> AIigSourceBindings_1:
        """Return Canonical field source_bindings. (optional, cardinality 0..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldJsonSchema(data_field_name='inherit_nongenerated_business_parent_interface')
    @AIaDataObjectFieldYamlSchema(data_field_name='inherit_nongenerated_business_parent_interface')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='inherit_nongenerated_business_parent_interface', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=bool, order=7, min_item_count=0, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getInheritNongeneratedBusinessParentInterface(self) -> bool:
        """Return Canonical field inherit_nongenerated_business_parent_interface. (optional, cardinality 0..1)."""
        raise NotImplementedError
