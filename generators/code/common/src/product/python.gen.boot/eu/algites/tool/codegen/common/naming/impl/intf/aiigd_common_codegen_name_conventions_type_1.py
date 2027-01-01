"""Generated mutable contract for AIigCommonCodegenNameConventionsType_1."""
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
    from eu.algites.tool.codegen.common.naming.aiig_common_codegen_name_conventions_type_property_common_codegen_name_conventions_1 import AIigCommonCodegenNameConventionsTypePropertyCommonCodegenNameConventions_1
    from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_common_codegen_name_conventions_type_property_common_codegen_name_conventions_1 import AIigdCommonCodegenNameConventionsTypePropertyCommonCodegenNameConventions_1
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.common.naming.aiig_common_codegen_name_conventions_type_1 import AIigCommonCodegenNameConventionsType_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject
from eu.algites.lib.naming.convention.impl.intf.aiigd_common_naming_conventions_1 import AIigdCommonNamingConventions_1

TVariableConventions = TypeVar('TVariableConventions', bound='AIigdVariableConventions_1')
TNameFragments = TypeVar('TNameFragments', bound='AIigdNameFragments_1')
TNameCompositions = TypeVar('TNameCompositions', bound='AIigdNameCompositions_1')
TCommonCodegenNameConventions = TypeVar('TCommonCodegenNameConventions', bound='AIigdCommonCodegenNameConventionsTypePropertyCommonCodegenNameConventions_1')


@AIcdDataObject(title='', description='CommonCodegenNameConventionsType', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd', namespace_local_name='CommonCodegenNameConventionsType', schema_location='')
class AIigdCommonCodegenNameConventionsType_1(AIigCommonCodegenNameConventionsType_1, AIigdCommonNamingConventions_1[TVariableConventions, TNameCompositions, TNameFragments], AIiTypedSmartDataObject, Generic[TVariableConventions, TNameCompositions, TNameFragments, TCommonCodegenNameConventions], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigCommonCodegenNameConventionsType_1, '__field_labels__', {}),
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
