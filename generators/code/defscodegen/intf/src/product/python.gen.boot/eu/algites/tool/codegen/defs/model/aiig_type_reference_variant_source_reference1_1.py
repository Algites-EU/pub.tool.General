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
from .aiig_type_reference_1 import AIigTypeReference_1


@AIcdDataObject()
class AIigTypeReferenceVariantSourceReference1_1(AIigTypeReference_1, abstract=True):
    """Exclusive canonical object variant"""
    class CONST:
        SEMANTIC_FIELD_NAME___SOURCE_REFERENCE = 'SourceReference'

    __xml_choice_component_names__ = ('source_reference',)
    __data_object_type_imports__ = {'AIigSourceTypeReference_1': 'eu.algites.tool.codegen.defs.model.aiig_source_type_reference_1:AIigSourceTypeReference_1'}
    __xml_choice_first_qnames__ = ('{https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}source_reference',)

    @AIaDataObjectFieldJsonSchema(data_field_name='source_reference')
    @AIaDataObjectFieldYamlSchema(data_field_name='source_reference')
    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='source_reference', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(order=0, presence=AInFieldPresenceKind.REQUIRED, allows_null=False)
    @abstractmethod
    def getSourceReference(self) -> AIigSourceTypeReference_1: ...
