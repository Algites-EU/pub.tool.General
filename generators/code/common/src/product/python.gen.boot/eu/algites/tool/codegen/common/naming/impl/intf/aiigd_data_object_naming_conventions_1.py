"""Generated mutable contract for AIigDataObjectNamingConventions_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.techbase.scalar.aic_uri import AIcUri
    from eu.algites.lib.naming.convention.aiig_identifier_conventions_1 import AIigIdentifierConventions_1
    from eu.algites.lib.naming.convention.aiig_name_compositions_1 import AIigNameCompositions_1
    from eu.algites.lib.naming.convention.aiig_name_fragments_1 import AIigNameFragments_1
    from eu.algites.lib.naming.convention.aiig_version_conventions_1 import AIigVersionConventions_1
    from eu.algites.lib.naming.convention.impl.intf.aiigd_identifier_conventions_1 import AIigdIdentifierConventions_1
    from eu.algites.lib.naming.convention.impl.intf.aiigd_name_compositions_1 import AIigdNameCompositions_1
    from eu.algites.lib.naming.convention.impl.intf.aiigd_name_fragments_1 import AIigdNameFragments_1
    from eu.algites.lib.naming.convention.impl.intf.aiigd_version_conventions_1 import AIigdVersionConventions_1
    from eu.algites.tool.codegen.common.naming.aiig_data_object_naming_conventions_property_generated_data_object_method_name_conventions_1 import AIigDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1
    from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_data_object_naming_conventions_property_generated_data_object_method_name_conventions_1 import AIigdDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1
from eu.algites.lib.data.dataobject.xmldefs.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.xmldefs.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.yamldefs.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.jsondefs.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.common.naming.aiig_data_object_naming_conventions_1 import AIigDataObjectNamingConventions_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject
from eu.algites.lib.naming.convention.impl.intf.aiigd_common_naming_conventions_1 import AIigdCommonNamingConventions_1

TIdentifierConventions = TypeVar('TIdentifierConventions', bound='AIigdIdentifierConventions_1')
TVersionConventions = TypeVar('TVersionConventions', bound='AIigdVersionConventions_1')
TNameFragments = TypeVar('TNameFragments', bound='AIigdNameFragments_1')
TNameCompositions = TypeVar('TNameCompositions', bound='AIigdNameCompositions_1')
TGeneratedDataObjectMethodNameConventions = TypeVar('TGeneratedDataObjectMethodNameConventions', bound='AIigdDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1')


@AIcdDataObject(title='', description='DataObjectNamingConventions', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.common.naming.data-object-naming-conventions', schema_version=1, schema_url='https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.jsondef.schema.json', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.common.naming.data-object-naming-conventions', schema_version=1, schema_url='https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.yamldef.schema.json', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd', namespace_local_name='DataObjectNamingConventions', schema_location='')
class AIigdDataObjectNamingConventions_1(AIigDataObjectNamingConventions_1, AIigdCommonNamingConventions_1[TIdentifierConventions, TVersionConventions, TNameFragments, TNameCompositions], AIiTypedSmartDataObject, Generic[TIdentifierConventions, TVersionConventions, TNameFragments, TNameCompositions, TGeneratedDataObjectMethodNameConventions], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigDataObjectNamingConventions_1, '__field_labels__', {}),
        'StandardConventionsFile': AIaFieldLabel(label='Standard conventions file', roleCode='field.name', labels=()),
        'IdentifierConventions': AIaFieldLabel(label='Identifier conventions', roleCode='field.name', labels=()),
        'VersionConventions': AIaFieldLabel(label='Version conventions', roleCode='field.name', labels=()),
        'NameFragments': AIaFieldLabel(label='Name fragments', roleCode='field.name', labels=()),
        'NameCompositions': AIaFieldLabel(label='Name compositions', roleCode='field.name', labels=()),
        'GeneratedDataObjectMethodNameConventions': AIaFieldLabel(label='Generated data object method name conventions', roleCode='field.name', labels=()),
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
    def getIdentifierConventions(self) -> TIdentifierConventions: ...

    @abstractmethod
    def setIdentifierConventions(self, a_value: TIdentifierConventions) -> None: ...

    @abstractmethod
    def _getRaw_IdentifierConventions(self) -> TIdentifierConventions: ...

    @abstractmethod
    def _isPresent_IdentifierConventions(self) -> bool: ...

    @abstractmethod
    def _unset_IdentifierConventions(self) -> None: ...

    @abstractmethod
    def getVersionConventions(self) -> TVersionConventions: ...

    @abstractmethod
    def setVersionConventions(self, a_value: TVersionConventions) -> None: ...

    @abstractmethod
    def _getRaw_VersionConventions(self) -> TVersionConventions: ...

    @abstractmethod
    def _isPresent_VersionConventions(self) -> bool: ...

    @abstractmethod
    def _unset_VersionConventions(self) -> None: ...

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
    def getGeneratedDataObjectMethodNameConventions(self) -> TGeneratedDataObjectMethodNameConventions: ...

    @abstractmethod
    def setGeneratedDataObjectMethodNameConventions(self, a_value: TGeneratedDataObjectMethodNameConventions) -> None: ...

    @abstractmethod
    def _getRaw_GeneratedDataObjectMethodNameConventions(self) -> TGeneratedDataObjectMethodNameConventions: ...

    @abstractmethod
    def _isPresent_GeneratedDataObjectMethodNameConventions(self) -> bool: ...

    @abstractmethod
    def _unset_GeneratedDataObjectMethodNameConventions(self) -> None: ...
