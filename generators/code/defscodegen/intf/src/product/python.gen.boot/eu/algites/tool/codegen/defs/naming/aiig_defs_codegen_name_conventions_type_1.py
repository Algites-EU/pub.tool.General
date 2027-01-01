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
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_named_value_kind import AInXmlNamedValueKind
from eu.algites.lib.naming.convention.aiig_common_naming_conventions_1 import AIigCommonNamingConventions_1

if TYPE_CHECKING:
    from .aiig_defs_codegen_name_conventions_type_property_defs_codegen_name_conventions_1 import AIigDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1


from eu.algites.lib.data.dataobject.aia_data_object_field_object_constraints import AIaDataObjectFieldObjectConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_list_constraints import AIaDataObjectFieldListConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_numeric_constraints import AIaDataObjectFieldNumericConstraints
from eu.algites.lib.data.dataobject.aia_data_object_field_string_constraints import AIaDataObjectFieldStringConstraints
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
@AIcdDataObject(description='DefsCodegenNameConventionsType')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/naming/defscodegen-naming-conventions_1.xsd', namespace_local_name='DefsCodegenNameConventionsType')
class AIigDefsCodegenNameConventionsType_1(AIigCommonNamingConventions_1, metaclass=AIcAbstractInterfaceMeta, abstract=True):
    """Contract for DefsCodegenNameConventionsType."""


    __data_object_type_imports__ = {'AIigDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1': 'eu.algites.tool.codegen.defs.naming.aiig_defs_codegen_name_conventions_type_property_defs_codegen_name_conventions_1:AIigDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1'}


    class CONST:
        """Stable key IDs and field names for this DataObject."""
        SEMANTIC_FIELD_NAME___DEFS_CODEGEN_NAME_CONVENTIONS = 'DefsCodegenNameConventions'

    @AIaDataObjectFieldJsonSchema(data_field_name='DefsCodegenNameConventions')
    @AIaDataObjectFieldYamlSchema(data_field_name='DefsCodegenNameConventions')
    @AIaDataObjectFieldXmlSchema(namespace='', namespace_local_name='DefsCodegenNameConventions', value_kind=AInXmlNamedValueKind.ELEMENT)
    @AIaDataObjectField(presence=AInFieldPresenceKind.REQUIRED, allows_null=False, order=0, min_item_count=1, max_item_count=1, is_empty_allowed=False)
    @abstractmethod
    def getDefsCodegenNameConventions(self) -> AIigDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1:
        """Return Canonical field DefsCodegenNameConventions. (required, cardinality 1..1)."""
        raise NotImplementedError

