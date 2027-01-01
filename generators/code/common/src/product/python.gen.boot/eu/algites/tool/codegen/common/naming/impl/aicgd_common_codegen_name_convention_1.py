"""Generated SmartDataObject implementation for AIigCommonCodegenNameConvention_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.common.naming.aiig_common_codegen_name_convention_property_schema_metadata_naming_1 import AIigCommonCodegenNameConventionPropertySchemaMetadataNaming_1
    from eu.algites.tool.codegen.common.naming.aiig_common_codegen_name_convention_property_structure_naming_1 import AIigCommonCodegenNameConventionPropertyStructureNaming_1
    from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_common_codegen_name_convention_property_schema_metadata_naming_1 import AIigdCommonCodegenNameConventionPropertySchemaMetadataNaming_1
    from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_common_codegen_name_convention_property_structure_naming_1 import AIigdCommonCodegenNameConventionPropertyStructureNaming_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_common_codegen_name_convention_1 import AIigdCommonCodegenNameConvention_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.common.naming.aiig_common_codegen_name_convention_1 import AIigCommonCodegenNameConvention_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigCommonCodegenNameConvention_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.common.naming.codegen-common-naming-conventions#/$defs/CommonCodegenNameConvention', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.common.naming.codegen-common-naming-conventions#/$defs/CommonCodegenNameConvention', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd', namespace_local_name='CommonCodegenNameConvention', schema_location='')
class AIcgdCommonCodegenNameConvention_1(AIcTypedSmartDataObject, AIigdCommonCodegenNameConvention_1['AIigdCommonCodegenNameConventionPropertyStructureNaming_1', 'AIigdCommonCodegenNameConventionPropertySchemaMetadataNaming_1']):
    """Generated implementation of all effective contract fields."""

    def getStructureNaming(self) -> AIigdCommonCodegenNameConventionPropertyStructureNaming_1:
        return self.get_EffectiveField('StructureNaming')

    def setStructureNaming(self, a_value: AIigdCommonCodegenNameConventionPropertyStructureNaming_1) -> None:
        self.set_RawField('StructureNaming', a_value)

    def _getRaw_StructureNaming(self) -> AIigdCommonCodegenNameConventionPropertyStructureNaming_1:
        return self.get_RawField('StructureNaming')

    def _isPresent_StructureNaming(self) -> bool:
        return self.isPresent_Field('StructureNaming')

    def _unset_StructureNaming(self) -> None:
        self.unset_Field('StructureNaming')

    def getIndexesStartingFrom(self) -> int:
        return self.get_EffectiveField('IndexesStartingFrom')

    def setIndexesStartingFrom(self, a_value: int) -> None:
        self.set_RawField('IndexesStartingFrom', a_value)

    def _getRaw_IndexesStartingFrom(self) -> int:
        return self.get_RawField('IndexesStartingFrom')

    def _isPresent_IndexesStartingFrom(self) -> bool:
        return self.isPresent_Field('IndexesStartingFrom')

    def _unset_IndexesStartingFrom(self) -> None:
        self.unset_Field('IndexesStartingFrom')

    def getSchemaMetadataNaming(self) -> AIigdCommonCodegenNameConventionPropertySchemaMetadataNaming_1:
        return self.get_EffectiveField('SchemaMetadataNaming')

    def setSchemaMetadataNaming(self, a_value: AIigdCommonCodegenNameConventionPropertySchemaMetadataNaming_1) -> None:
        self.set_RawField('SchemaMetadataNaming', a_value)

    def _getRaw_SchemaMetadataNaming(self) -> AIigdCommonCodegenNameConventionPropertySchemaMetadataNaming_1:
        return self.get_RawField('SchemaMetadataNaming')

    def _isPresent_SchemaMetadataNaming(self) -> bool:
        return self.isPresent_Field('SchemaMetadataNaming')

    def _unset_SchemaMetadataNaming(self) -> None:
        self.unset_Field('SchemaMetadataNaming')

    def getName(self) -> str:
        return self.get_EffectiveField('Name')

    def setName(self, a_value: str) -> None:
        self.set_RawField('Name', a_value)

    def _getRaw_Name(self) -> str:
        return self.get_RawField('Name')

    def _isPresent_Name(self) -> bool:
        return self.isPresent_Field('Name')

    def _unset_Name(self) -> None:
        self.unset_Field('Name')

    def _setEmpty_Name(self) -> None:
        self.set_EmptyField('Name')

    def _isEmpty_Name(self) -> bool:
        return self.isEmpty_Field('Name')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdCommonCodegenNameConvention_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigCommonCodegenNameConvention_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getStructureNaming(self) -> AIigCommonCodegenNameConventionPropertyStructureNaming_1:
            """Return a non-mutating read-only view of StructureNaming."""
            return self._getReadOnlyEffectiveField('StructureNaming')

        def getIndexesStartingFrom(self) -> int:
            """Return a non-mutating read-only view of IndexesStartingFrom."""
            return self._getReadOnlyEffectiveField('IndexesStartingFrom')

        def getSchemaMetadataNaming(self) -> AIigCommonCodegenNameConventionPropertySchemaMetadataNaming_1:
            """Return a non-mutating read-only view of SchemaMetadataNaming."""
            return self._getReadOnlyEffectiveField('SchemaMetadataNaming')

        def getName(self) -> str:
            """Return a non-mutating read-only view of Name."""
            return self._getReadOnlyEffectiveField('Name')
