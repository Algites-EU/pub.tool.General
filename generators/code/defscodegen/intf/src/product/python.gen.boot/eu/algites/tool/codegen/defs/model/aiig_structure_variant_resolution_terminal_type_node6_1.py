from __future__ import annotations
from typing import Any

from eu.algites.lib.data.dataobject.xmldefs.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema
from eu.algites.lib.data.dataobject.xmldefs.ain_xml_named_value_kind import AInXmlNamedValueKind
from dataclasses import dataclass
from typing import final
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
from eu.algites.lib.data.dataobject.jsondefs.aia_data_object_field_json_schema import AIaDataObjectFieldJsonSchema
from eu.algites.lib.data.dataobject.yamldefs.aia_data_object_field_yaml_schema import AIaDataObjectFieldYamlSchema
from eu.algites.lib.data.dataobject.xmldefs.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema
from eu.algites.lib.data.dataobject.ain_field_presence_kind import AInFieldPresenceKind
from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList
from eu.algites.lib.common.set.aii_bounded_set import AIiBoundedSet
from eu.algites.lib.common.set.aii_multi_mapped_set import AIiMultiMappedSet
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from .aiig_structure_1 import AIigStructure_1


@final
@dataclass(frozen=True)
class AIigStructureVariantResolutionTerminalTypeNode6_1(AIigStructure_1, abstract=False):
    """Exclusive canonical object variant"""
    __xml_choice_component_names__ = ('ResolutionTerminalTypeNode',)
    __data_object_type_imports__ = {'AIigResolutionTerminalTypeNode_1': 'eu.algites.tool.codegen.defs.model.aiig_resolution_terminal_type_node_1:AIigResolutionTerminalTypeNode_1'}
    __xml_choice_first_qnames__ = ('{https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}ResolutionTerminalTypeNode',)
    field1: AIigResolutionTerminalTypeNode_1

    def __post_init__(self) -> None:
        """Validate required fields of this exact alternative."""
        if self.field1 is None:
            raise ValueError('ResolutionTerminalTypeNode' + " is required")

    @AIaDataObjectFieldXmlSchema(namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='ResolutionTerminalTypeNode', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(dataFieldName='ResolutionTerminalTypeNode', order=0, presence=AInFieldPresenceKind.REQUIRED, allows_null=False)
    def getResolutionTerminalTypeNode(self) -> AIigResolutionTerminalTypeNode_1:
        """Return field ResolutionTerminalTypeNode."""
        return self.field1
