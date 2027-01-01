"""Generated mutable contract for AIigGeneratedDataObjectMethodNameConventionPropertyStructureNaming_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList
    from eu.algites.tool.codegen.common.naming.aiig_generated_data_object_method_structure_naming_rule_1 import AIigGeneratedDataObjectMethodStructureNamingRule_1
    from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_generated_data_object_method_structure_naming_rule_1 import AIigdGeneratedDataObjectMethodStructureNamingRule_1
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.common.naming.aiig_generated_data_object_method_name_convention_property_structure_naming_1 import AIigGeneratedDataObjectMethodNameConventionPropertyStructureNaming_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject

TRuleListItem = TypeVar('TRuleListItem', bound='AIigdGeneratedDataObjectMethodStructureNamingRule_1')


@AIcdDataObject(title='', description='GeneratedDataObjectMethodNameConventionPropertyStructureNaming', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='generators/code/common/src/product/jsondefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.jsondef.schema.json#/$defs/GeneratedDataObjectMethodNameConvention/properties/StructureNaming#synthetic:synthetic_property_type', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='generators/code/common/src/product/yamldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.yamldef.schema.json#/$defs/GeneratedDataObjectMethodNameConvention/properties/StructureNaming#synthetic:synthetic_property_type', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='', namespace_local_name='generators/code/common/src/product/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd/schema/GeneratedDataObjectMethodNameConvention/sequence/sequence/0#synthetic:synthetic_property_type', schema_location='')
class AIigdGeneratedDataObjectMethodNameConventionPropertyStructureNaming_1(AIigGeneratedDataObjectMethodNameConventionPropertyStructureNaming_1, AIiTypedSmartDataObject, Generic[TRuleListItem], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigGeneratedDataObjectMethodNameConventionPropertyStructureNaming_1, '__field_labels__', {}),
        'RuleList': AIaFieldLabel(label='Rule list', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def getRuleList(self) -> AIiMultiMappedList[TRuleListItem]: ...

    @abstractmethod
    def _getRaw_RuleList(self) -> AIiMultiMappedList[TRuleListItem]: ...

    @abstractmethod
    def _isPresent_RuleList(self) -> bool: ...

    @abstractmethod
    def _unset_RuleList(self) -> None: ...
