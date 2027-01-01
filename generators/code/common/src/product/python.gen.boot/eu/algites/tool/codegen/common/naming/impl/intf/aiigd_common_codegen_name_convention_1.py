"""Generated mutable contract for AIigCommonCodegenNameConvention_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.common.naming.aiig_common_codegen_name_convention_property_schema_metadata_naming_1 import AIigCommonCodegenNameConventionPropertySchemaMetadataNaming_1
    from eu.algites.tool.codegen.common.naming.aiig_common_codegen_name_convention_property_structure_naming_1 import AIigCommonCodegenNameConventionPropertyStructureNaming_1
    from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_common_codegen_name_convention_property_schema_metadata_naming_1 import AIigdCommonCodegenNameConventionPropertySchemaMetadataNaming_1
    from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_common_codegen_name_convention_property_structure_naming_1 import AIigdCommonCodegenNameConventionPropertyStructureNaming_1
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.common.naming.aiig_common_codegen_name_convention_1 import AIigCommonCodegenNameConvention_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject

TStructureNaming = TypeVar('TStructureNaming', bound='AIigdCommonCodegenNameConventionPropertyStructureNaming_1')
TSchemaMetadataNaming = TypeVar('TSchemaMetadataNaming', bound='AIigdCommonCodegenNameConventionPropertySchemaMetadataNaming_1')


@AIcdDataObject(title='', description='CommonCodegenNameConvention', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.common.naming.codegen-common-naming-conventions#/$defs/CommonCodegenNameConvention', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.common.naming.codegen-common-naming-conventions#/$defs/CommonCodegenNameConvention', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd', namespace_local_name='CommonCodegenNameConvention', schema_location='')
class AIigdCommonCodegenNameConvention_1(AIigCommonCodegenNameConvention_1, AIiTypedSmartDataObject, Generic[TStructureNaming, TSchemaMetadataNaming], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigCommonCodegenNameConvention_1, '__field_labels__', {}),
        'StructureNaming': AIaFieldLabel(label='Structure naming', roleCode='field.name', labels=()),
        'IndexesStartingFrom': AIaFieldLabel(label='Indexes starting from', roleCode='field.name', labels=()),
        'SchemaMetadataNaming': AIaFieldLabel(label='Schema metadata naming', roleCode='field.name', labels=()),
        'Name': AIaFieldLabel(label='Name', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def getStructureNaming(self) -> TStructureNaming: ...

    @abstractmethod
    def setStructureNaming(self, a_value: TStructureNaming) -> None: ...

    @abstractmethod
    def _getRaw_StructureNaming(self) -> TStructureNaming: ...

    @abstractmethod
    def _isPresent_StructureNaming(self) -> bool: ...

    @abstractmethod
    def _unset_StructureNaming(self) -> None: ...

    @abstractmethod
    def setIndexesStartingFrom(self, a_value: int) -> None: ...

    @abstractmethod
    def _getRaw_IndexesStartingFrom(self) -> int: ...

    @abstractmethod
    def _isPresent_IndexesStartingFrom(self) -> bool: ...

    @abstractmethod
    def _unset_IndexesStartingFrom(self) -> None: ...

    @abstractmethod
    def getSchemaMetadataNaming(self) -> TSchemaMetadataNaming: ...

    @abstractmethod
    def setSchemaMetadataNaming(self, a_value: TSchemaMetadataNaming) -> None: ...

    @abstractmethod
    def _getRaw_SchemaMetadataNaming(self) -> TSchemaMetadataNaming: ...

    @abstractmethod
    def _isPresent_SchemaMetadataNaming(self) -> bool: ...

    @abstractmethod
    def _unset_SchemaMetadataNaming(self) -> None: ...

    @abstractmethod
    def setName(self, a_value: str) -> None: ...

    @abstractmethod
    def _getRaw_Name(self) -> str: ...

    @abstractmethod
    def _isPresent_Name(self) -> bool: ...

    @abstractmethod
    def _unset_Name(self) -> None: ...

    @abstractmethod
    def _setEmpty_Name(self) -> None: ...

    @abstractmethod
    def _isEmpty_Name(self) -> bool: ...
