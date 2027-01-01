"""Generated mutable contract for AIigCodegenCommonNamingConventions_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.techbase.scalar.aic_uri import AIcUri
    from eu.algites.lib.naming.convention.aiig_variable_conventions_1 import AIigVariableConventions_1
    from eu.algites.lib.naming.convention.aiig_name_compositions_1 import AIigNameCompositions_1
    from eu.algites.lib.naming.convention.aiig_name_fragments_1 import AIigNameFragments_1
    from eu.algites.lib.naming.convention.impl.intf.aiigd_variable_conventions_1 import AIigdVariableConventions_1
    from eu.algites.lib.naming.convention.impl.intf.aiigd_name_compositions_1 import AIigdNameCompositions_1
    from eu.algites.lib.naming.convention.impl.intf.aiigd_name_fragments_1 import AIigdNameFragments_1
    from eu.algites.tool.codegen.common.naming.aiig_codegen_common_naming_conventions_property_common_codegen_name_conventions_1 import AIigCodegenCommonNamingConventionsPropertyCommonCodegenNameConventions_1
    from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_codegen_common_naming_conventions_property_common_codegen_name_conventions_1 import AIigdCodegenCommonNamingConventionsPropertyCommonCodegenNameConventions_1
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.common.naming.aiig_codegen_common_naming_conventions_1 import AIigCodegenCommonNamingConventions_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject
from eu.algites.lib.naming.convention.impl.intf.aiigd_common_naming_conventions_1 import AIigdCommonNamingConventions_1

TVariableConventions = TypeVar('TVariableConventions', bound='AIigdVariableConventions_1')
TNameFragments = TypeVar('TNameFragments', bound='AIigdNameFragments_1')
TNameCompositions = TypeVar('TNameCompositions', bound='AIigdNameCompositions_1')
TCommonCodegenNameConventions = TypeVar('TCommonCodegenNameConventions', bound='AIigdCodegenCommonNamingConventionsPropertyCommonCodegenNameConventions_1')


@AIcdDataObject(title='', description='New common naming profiles; other-domain roles forbidden.', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.common.naming.codegen-common-naming-conventions', schema_version=1, schema_url='https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.jsondef.schema.json', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.common.naming.codegen-common-naming-conventions', schema_version=1, schema_url='https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.yamldef.schema.json', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
class AIigdCodegenCommonNamingConventions_1(AIigCodegenCommonNamingConventions_1, AIigdCommonNamingConventions_1[TVariableConventions, TNameCompositions, TNameFragments], AIiTypedSmartDataObject, Generic[TVariableConventions, TNameCompositions, TNameFragments, TCommonCodegenNameConventions], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigCodegenCommonNamingConventions_1, '__field_labels__', {}),
        'StandardConventionsFile': AIaFieldLabel(label='Standard conventions file', roleCode='field.name', labels=()),
        'VariableConventions': AIaFieldLabel(label='Variable conventions', roleCode='field.name', labels=()),
        'NameFragments': AIaFieldLabel(label='Name fragments', roleCode='field.name', labels=()),
        'NameCompositions': AIaFieldLabel(label='Name compositions', roleCode='field.name', labels=()),
        'CommonCodegenNameConventions': AIaFieldLabel(label='Common codegen name conventions', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def setStandardConventionsFile(self, a_value: AIcUri) -> None: ...

    @abstractmethod
    def _getRaw_StandardConventionsFile(self) -> AIcUri: ...

    @abstractmethod
    def _isPresent_StandardConventionsFile(self) -> bool: ...

    @abstractmethod
    def _unset_StandardConventionsFile(self) -> None: ...

    @abstractmethod
    def _setEmpty_StandardConventionsFile(self) -> None: ...

    @abstractmethod
    def _isEmpty_StandardConventionsFile(self) -> bool: ...

    @abstractmethod
    def getVariableConventions(self) -> TVariableConventions: ...

    @abstractmethod
    def setVariableConventions(self, a_value: TVariableConventions) -> None: ...

    @abstractmethod
    def _getRaw_VariableConventions(self) -> TVariableConventions: ...

    @abstractmethod
    def _isPresent_VariableConventions(self) -> bool: ...

    @abstractmethod
    def _unset_VariableConventions(self) -> None: ...

    @abstractmethod
    def getNameFragments(self) -> TNameFragments: ...

    @abstractmethod
    def setNameFragments(self, a_value: TNameFragments) -> None: ...

    @abstractmethod
    def _getRaw_NameFragments(self) -> TNameFragments: ...

    @abstractmethod
    def _isPresent_NameFragments(self) -> bool: ...

    @abstractmethod
    def _unset_NameFragments(self) -> None: ...

    @abstractmethod
    def getNameCompositions(self) -> TNameCompositions: ...

    @abstractmethod
    def setNameCompositions(self, a_value: TNameCompositions) -> None: ...

    @abstractmethod
    def _getRaw_NameCompositions(self) -> TNameCompositions: ...

    @abstractmethod
    def _isPresent_NameCompositions(self) -> bool: ...

    @abstractmethod
    def _unset_NameCompositions(self) -> None: ...

    @abstractmethod
    def getCommonCodegenNameConventions(self) -> TCommonCodegenNameConventions: ...

    @abstractmethod
    def setCommonCodegenNameConventions(self, a_value: TCommonCodegenNameConventions) -> None: ...

    @abstractmethod
    def _getRaw_CommonCodegenNameConventions(self) -> TCommonCodegenNameConventions: ...

    @abstractmethod
    def _isPresent_CommonCodegenNameConventions(self) -> bool: ...

    @abstractmethod
    def _unset_CommonCodegenNameConventions(self) -> None: ...
