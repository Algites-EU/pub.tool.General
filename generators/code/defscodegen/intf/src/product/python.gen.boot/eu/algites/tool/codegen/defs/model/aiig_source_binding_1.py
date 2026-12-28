from __future__ import annotations
from eu.algites.lib.common.techbase.aic_abstract_interface_meta import AIcAbstractInterfaceMeta
from typing import Any

from abc import ABC, abstractmethod
from typing import TYPE_CHECKING
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
from eu.algites.lib.data.dataobject.jsondefs.aia_data_object_field_json_schema import AIaDataObjectFieldJsonSchema
from eu.algites.lib.data.dataobject.yamldefs.aia_data_object_field_yaml_schema import AIaDataObjectFieldYamlSchema
from eu.algites.lib.data.dataobject.xmldefs.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema
from eu.algites.lib.data.dataobject.ain_field_presence_kind import AInFieldPresenceKind
from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.dataobject.jsondefs.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.yamldefs.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
from eu.algites.lib.data.dataobject.xmldefs.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema
from eu.algites.lib.data.dataobject.xmldefs.ain_xml_named_value_kind import AInXmlNamedValueKind


from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
from eu.algites.lib.data.dataobject.xmldefs.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.xmldefs.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
@AIcdDataObject(description='Exact source binding')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBinding', schema_version=1)
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBinding', schema_version=1)
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='SourceBinding')
class AIigSourceBinding_1(AIiDataObject, metaclass=AIcAbstractInterfaceMeta, abstract=True):
    """Exact source binding"""



    __xml_repeated_fields__ = ('ReferenceIdentitiesList',)

    class CONST:
        """Stable key IDs and field names for this DataObject."""
        DATA_FIELD_NAME___SOURCE_RESOURCE = 'source_resource'
        SEMANTIC_FIELD_NAME___SOURCE_RESOURCE = 'SourceResource'
        DATA_FIELD_NAME___SOURCE_POINTER = 'source_pointer'
        SEMANTIC_FIELD_NAME___SOURCE_POINTER = 'SourcePointer'
        DATA_FIELD_NAME___REPRESENTATION_KIND = 'representation_kind'
        SEMANTIC_FIELD_NAME___REPRESENTATION_KIND = 'RepresentationKind'
        DATA_FIELD_NAME___REFERENCE_IDENTITIES = 'reference_identities'
        SEMANTIC_FIELD_NAME___REFERENCE_IDENTITIES_LIST = 'ReferenceIdentitiesList'

    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='source_resource', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(dataFieldName='source_resource', presence=AInFieldPresenceKind.REQUIRED, allows_null=False, expected_type=str, order=0, min_item_count=1, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getSourceResource(self) -> str:
        """Return Canonical field source_resource. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='source_pointer', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(dataFieldName='source_pointer', presence=AInFieldPresenceKind.REQUIRED, allows_null=False, expected_type=str, order=1, min_item_count=1, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getSourcePointer(self) -> str:
        """Return Canonical field source_pointer. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='representation_kind', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(dataFieldName='representation_kind', presence=AInFieldPresenceKind.REQUIRED, allows_null=False, expected_type=str, order=2, min_item_count=1, max_item_count=1, is_empty_allowed=True)
    @abstractmethod
    def getRepresentationKind(self) -> str:
        """Return Canonical field representation_kind. (required, cardinality 1..1)."""
        raise NotImplementedError

    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='reference_identities', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(dataFieldName='reference_identities', presence=AInFieldPresenceKind.ALLOWED, allows_null=False, expected_type=AIiBoundedList, order=3, min_item_count=0, max_item_count=-1, is_empty_allowed=False)
    @abstractmethod
    def getReferenceIdentitiesList(self) -> AIiBoundedList[str]:
        """Return Canonical field reference_identities. (optional, cardinality 0..-1)."""
        raise NotImplementedError

