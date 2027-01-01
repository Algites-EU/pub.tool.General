"""Generated mutable contract for AIigCommonCodegenNameConventionPropertySchemaMetadataNaming_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
    from eu.algites.tool.codegen.common.naming.aiig_common_codegen_schema_metadata_naming_rule_1 import AIigCommonCodegenSchemaMetadataNamingRule_1
    from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_common_codegen_schema_metadata_naming_rule_1 import AIigdCommonCodegenSchemaMetadataNamingRule_1
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.common.naming.aiig_common_codegen_name_convention_property_schema_metadata_naming_1 import AIigCommonCodegenNameConventionPropertySchemaMetadataNaming_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject

TRuleListItem = TypeVar('TRuleListItem', bound='AIigdCommonCodegenSchemaMetadataNamingRule_1')


@AIcdDataObject(title='', description='CommonCodegenNameConventionPropertySchemaMetadataNaming', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='generators/code/common/src/product/jsondefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.jsondef.schema.json#/$defs/CommonCodegenNameConvention/properties/SchemaMetadataNaming#synthetic:synthetic_property_type', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='generators/code/common/src/product/yamldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.yamldef.schema.json#/$defs/CommonCodegenNameConvention/properties/SchemaMetadataNaming#synthetic:synthetic_property_type', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='', namespace_local_name='generators/code/common/src/product/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd/schema/CommonCodegenNameConvention/sequence/sequence/2#synthetic:synthetic_property_type', schema_location='')
class AIigdCommonCodegenNameConventionPropertySchemaMetadataNaming_1(AIigCommonCodegenNameConventionPropertySchemaMetadataNaming_1, AIiTypedSmartDataObject, Generic[TRuleListItem], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigCommonCodegenNameConventionPropertySchemaMetadataNaming_1, '__field_labels__', {}),
        'RuleList': AIaFieldLabel(label='Rule list', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def getRuleList(self) -> AIiBoundedList[TRuleListItem]: ...

    @abstractmethod
    def _getRaw_RuleList(self) -> AIiBoundedList[TRuleListItem]: ...

    @abstractmethod
    def _isPresent_RuleList(self) -> bool: ...

    @abstractmethod
    def _unset_RuleList(self) -> None: ...
