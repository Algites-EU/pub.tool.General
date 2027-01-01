from __future__ import annotations
from abc import abstractmethod
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from typing import Any

from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_named_value_kind import AInXmlNamedValueKind
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_field_json_schema import AIaDataObjectFieldJsonSchema
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_field_yaml_schema import AIaDataObjectFieldYamlSchema
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema
from eu.algites.lib.data.dataobject.ain_field_presence_kind import AInFieldPresenceKind
from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList
from eu.algites.lib.common.set.aii_bounded_set import AIiBoundedSet
from eu.algites.lib.common.set.aii_multi_mapped_set import AIiMultiMappedSet
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from .aiig_element_list_child_1 import AIigElementListChild_1


@AIcdDataObject()
class AIigElementListChildVariantList3_1(AIigElementListChild_1, abstract=True):
    """Exclusive canonical object variant"""
    class CONST:
        SEMANTIC_FIELD_NAME___LIST = 'List'

    __xml_choice_component_names__ = ('List',)
    __data_object_type_imports__ = {'AIigCollectionNode_1': 'eu.algites.tool.codegen.defs.model.aiig_collection_node_1:AIigCollectionNode_1'}
    __xml_choice_first_qnames__ = ('{https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}List',)

    @AIaDataObjectFieldJsonSchema(data_field_name='List')
    @AIaDataObjectFieldYamlSchema(data_field_name='List')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='List', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(order=0, presence=AInFieldPresenceKind.REQUIRED, allows_null=False)
    @abstractmethod
    def getList(self) -> AIigCollectionNode_1: ...
