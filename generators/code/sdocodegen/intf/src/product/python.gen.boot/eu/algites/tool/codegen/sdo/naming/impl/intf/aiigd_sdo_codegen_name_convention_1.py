"""Generated mutable contract for AIigSdoCodegenNameConvention_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.sdo.naming.aiig_sdo_codegen_name_convention_property_structure_naming_1 import AIigSdoCodegenNameConventionPropertyStructureNaming_1
    from eu.algites.tool.codegen.sdo.naming.impl.intf.aiigd_sdo_codegen_name_convention_property_structure_naming_1 import AIigdSdoCodegenNameConventionPropertyStructureNaming_1
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.sdo.naming.aiig_sdo_codegen_name_convention_1 import AIigSdoCodegenNameConvention_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject

TStructureNaming = TypeVar('TStructureNaming', bound='AIigdSdoCodegenNameConventionPropertyStructureNaming_1')


@AIcdDataObject(title='', description='SdoCodegenNameConvention', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.sdo.naming.sdocodegen-naming-conventions#/$defs/SdoCodegenNameConvention', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.sdo.naming.sdocodegen-naming-conventions#/$defs/SdoCodegenNameConvention', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.xsd', namespace_local_name='SdoCodegenNameConvention', schema_location='')
class AIigdSdoCodegenNameConvention_1(AIigSdoCodegenNameConvention_1, AIiTypedSmartDataObject, Generic[TStructureNaming], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigSdoCodegenNameConvention_1, '__field_labels__', {}),
        'CommonNamingConvention': AIaFieldLabel(label='Common naming convention', roleCode='field.name', labels=()),
        'StructureNaming': AIaFieldLabel(label='Structure naming', roleCode='field.name', labels=()),
        'Name': AIaFieldLabel(label='Name', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def setCommonNamingConvention(self, a_value: str) -> None: ...

    @abstractmethod
    def _getRaw_CommonNamingConvention(self) -> str: ...

    @abstractmethod
    def _isPresent_CommonNamingConvention(self) -> bool: ...

    @abstractmethod
    def _unset_CommonNamingConvention(self) -> None: ...

    @abstractmethod
    def _setEmpty_CommonNamingConvention(self) -> None: ...

    @abstractmethod
    def _isEmpty_CommonNamingConvention(self) -> bool: ...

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
