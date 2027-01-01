"""Generated mutable contract for AIigCodegenCommonNamingConventionsPropertyNameConventions_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList
    from eu.algites.tool.codegen.common.naming.aiig_common_codegen_name_convention_1 import AIigCommonCodegenNameConvention_1
    from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_common_codegen_name_convention_1 import AIigdCommonCodegenNameConvention_1
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.common.naming.aiig_codegen_common_naming_conventions_property_name_conventions_1 import AIigCodegenCommonNamingConventionsPropertyNameConventions_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject

TNameConventionListItem = TypeVar('TNameConventionListItem', bound='AIigdCommonCodegenNameConvention_1')


@AIcdDataObject(title='', description='CodegenCommonNamingConventionsPropertyNameConventions', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='generators/code/common/src/product/jsondefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.jsondef.schema.json#/properties/CommonCodegenNameConventions/properties/NameConventions#synthetic:synthetic_property_type', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='generators/code/common/src/product/yamldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.yamldef.schema.json#/properties/CommonCodegenNameConventions/properties/NameConventions#synthetic:synthetic_property_type', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
class AIigdCodegenCommonNamingConventionsPropertyNameConventions_1(AIigCodegenCommonNamingConventionsPropertyNameConventions_1, AIiTypedSmartDataObject, Generic[TNameConventionListItem], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigCodegenCommonNamingConventionsPropertyNameConventions_1, '__field_labels__', {}),
        'NameConventionList': AIaFieldLabel(label='Name convention list', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def getNameConventionList(self) -> AIiMultiMappedList[TNameConventionListItem]: ...

    @abstractmethod
    def _getRaw_NameConventionList(self) -> AIiMultiMappedList[TNameConventionListItem]: ...

    @abstractmethod
    def _isPresent_NameConventionList(self) -> bool: ...

    @abstractmethod
    def _unset_NameConventionList(self) -> None: ...
