"""Generated mutable contract for AIigCodegenCommonNamingConventionsPropertyCommonCodegenNameConventions_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.common.naming.aiig_codegen_common_naming_conventions_property_name_conventions_1 import AIigCodegenCommonNamingConventionsPropertyNameConventions_1
    from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_codegen_common_naming_conventions_property_name_conventions_1 import AIigdCodegenCommonNamingConventionsPropertyNameConventions_1
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.common.naming.aiig_codegen_common_naming_conventions_property_common_codegen_name_conventions_1 import AIigCodegenCommonNamingConventionsPropertyCommonCodegenNameConventions_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject

TNameConventions = TypeVar('TNameConventions', bound='AIigdCodegenCommonNamingConventionsPropertyNameConventions_1')


@AIcdDataObject(title='', description='CodegenCommonNamingConventionsPropertyCommonCodegenNameConventions', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='generators/code/common/src/product/jsondefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.jsondef.schema.json#/properties/CommonCodegenNameConventions#synthetic:synthetic_property_type', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='generators/code/common/src/product/yamldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.yamldef.schema.json#/properties/CommonCodegenNameConventions#synthetic:synthetic_property_type', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
class AIigdCodegenCommonNamingConventionsPropertyCommonCodegenNameConventions_1(AIigCodegenCommonNamingConventionsPropertyCommonCodegenNameConventions_1, AIiTypedSmartDataObject, Generic[TNameConventions], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigCodegenCommonNamingConventionsPropertyCommonCodegenNameConventions_1, '__field_labels__', {}),
        'NameConventions': AIaFieldLabel(label='Name conventions', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def getNameConventions(self) -> TNameConventions: ...

    @abstractmethod
    def setNameConventions(self, a_value: TNameConventions) -> None: ...

    @abstractmethod
    def _getRaw_NameConventions(self) -> TNameConventions: ...

    @abstractmethod
    def _isPresent_NameConventions(self) -> bool: ...

    @abstractmethod
    def _unset_NameConventions(self) -> None: ...
