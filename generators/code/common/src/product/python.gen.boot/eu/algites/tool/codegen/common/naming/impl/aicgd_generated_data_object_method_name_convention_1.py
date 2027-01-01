"""Generated SmartDataObject implementation for AIigGeneratedDataObjectMethodNameConvention_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.common.naming.aiig_generated_data_object_method_name_convention_property_schema_metadata_naming_1 import AIigGeneratedDataObjectMethodNameConventionPropertySchemaMetadataNaming_1
    from eu.algites.tool.codegen.common.naming.aiig_generated_data_object_method_name_convention_property_structure_naming_1 import AIigGeneratedDataObjectMethodNameConventionPropertyStructureNaming_1
    from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_generated_data_object_method_name_convention_property_schema_metadata_naming_1 import AIigdGeneratedDataObjectMethodNameConventionPropertySchemaMetadataNaming_1
    from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_generated_data_object_method_name_convention_property_structure_naming_1 import AIigdGeneratedDataObjectMethodNameConventionPropertyStructureNaming_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_generated_data_object_method_name_convention_1 import AIigdGeneratedDataObjectMethodNameConvention_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.common.naming.aiig_generated_data_object_method_name_convention_1 import AIigGeneratedDataObjectMethodNameConvention_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigGeneratedDataObjectMethodNameConvention_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.common.naming.data-object-naming-conventions#/$defs/GeneratedDataObjectMethodNameConvention', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.common.naming.data-object-naming-conventions#/$defs/GeneratedDataObjectMethodNameConvention', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd', namespace_local_name='GeneratedDataObjectMethodNameConvention', schema_location='')
class AIcgdGeneratedDataObjectMethodNameConvention_1(AIcTypedSmartDataObject, AIigdGeneratedDataObjectMethodNameConvention_1['AIigdGeneratedDataObjectMethodNameConventionPropertyStructureNaming_1', 'AIigdGeneratedDataObjectMethodNameConventionPropertySchemaMetadataNaming_1']):
    """Generated implementation of all effective contract fields."""

    def getStructureNaming(self) -> AIigdGeneratedDataObjectMethodNameConventionPropertyStructureNaming_1:
        return self.get_EffectiveField('StructureNaming')

    def setStructureNaming(self, a_value: AIigdGeneratedDataObjectMethodNameConventionPropertyStructureNaming_1) -> None:
        self.set_RawField('StructureNaming', a_value)

    def _getRaw_StructureNaming(self) -> AIigdGeneratedDataObjectMethodNameConventionPropertyStructureNaming_1:
        return self.get_RawField('StructureNaming')

    def _isPresent_StructureNaming(self) -> bool:
        return self.isPresent_Field('StructureNaming')

    def _unset_StructureNaming(self) -> None:
        self.unset_Field('StructureNaming')

    def getSchemaMetadataNaming(self) -> AIigdGeneratedDataObjectMethodNameConventionPropertySchemaMetadataNaming_1:
        return self.get_EffectiveField('SchemaMetadataNaming')

    def setSchemaMetadataNaming(self, a_value: AIigdGeneratedDataObjectMethodNameConventionPropertySchemaMetadataNaming_1) -> None:
        self.set_RawField('SchemaMetadataNaming', a_value)

    def _getRaw_SchemaMetadataNaming(self) -> AIigdGeneratedDataObjectMethodNameConventionPropertySchemaMetadataNaming_1:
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

    def getReadOnlyProxy(self) -> "AIcgdGeneratedDataObjectMethodNameConvention_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigGeneratedDataObjectMethodNameConvention_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getStructureNaming(self) -> AIigGeneratedDataObjectMethodNameConventionPropertyStructureNaming_1:
            """Return a non-mutating read-only view of StructureNaming."""
            return self._getReadOnlyEffectiveField('StructureNaming')

        def getSchemaMetadataNaming(self) -> AIigGeneratedDataObjectMethodNameConventionPropertySchemaMetadataNaming_1:
            """Return a non-mutating read-only view of SchemaMetadataNaming."""
            return self._getReadOnlyEffectiveField('SchemaMetadataNaming')

        def getName(self) -> str:
            """Return a non-mutating read-only view of Name."""
            return self._getReadOnlyEffectiveField('Name')
