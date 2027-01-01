"""Generated SmartDataObject implementation for AIigGeneratedDataObjectMethodSchemaMetadataNamingRule_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.common.naming.aing_generated_dataobject_schema_metadata_kind_1 import AIngGeneratedDataobjectSchemaMetadataKind_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_generated_data_object_method_schema_metadata_naming_rule_1 import AIigdGeneratedDataObjectMethodSchemaMetadataNamingRule_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.common.naming.aiig_generated_data_object_method_schema_metadata_naming_rule_1 import AIigGeneratedDataObjectMethodSchemaMetadataNamingRule_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigGeneratedDataObjectMethodSchemaMetadataNamingRule_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.common.naming.data-object-naming-conventions#/$defs/GeneratedDataObjectMethodSchemaMetadataNamingRule', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.common.naming.data-object-naming-conventions#/$defs/GeneratedDataObjectMethodSchemaMetadataNamingRule', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd', namespace_local_name='GeneratedDataObjectMethodSchemaMetadataNamingRule', schema_location='')
class AIcgdGeneratedDataObjectMethodSchemaMetadataNamingRule_1(AIcTypedSmartDataObject, AIigdGeneratedDataObjectMethodSchemaMetadataNamingRule_1):
    """Generated implementation of all effective contract fields."""

    def getValue(self) -> str:
        return self.get_EffectiveField('Value')

    def setValue(self, a_value: str) -> None:
        self.set_RawField('Value', a_value)

    def _getRaw_Value(self) -> str:
        return self.get_RawField('Value')

    def _isPresent_Value(self) -> bool:
        return self.isPresent_Field('Value')

    def _unset_Value(self) -> None:
        self.unset_Field('Value')

    def _setEmpty_Value(self) -> None:
        self.set_EmptyField('Value')

    def _isEmpty_Value(self) -> bool:
        return self.isEmpty_Field('Value')

    def getStructuralRoleId(self) -> AIngGeneratedDataobjectSchemaMetadataKind_1:
        return self.get_EffectiveField('StructuralRoleId')

    def setStructuralRoleId(self, a_value: AIngGeneratedDataobjectSchemaMetadataKind_1) -> None:
        self.set_RawField('StructuralRoleId', a_value)

    def _getRaw_StructuralRoleId(self) -> AIngGeneratedDataobjectSchemaMetadataKind_1:
        return self.get_RawField('StructuralRoleId')

    def _isPresent_StructuralRoleId(self) -> bool:
        return self.isPresent_Field('StructuralRoleId')

    def _unset_StructuralRoleId(self) -> None:
        self.unset_Field('StructuralRoleId')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdGeneratedDataObjectMethodSchemaMetadataNamingRule_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigGeneratedDataObjectMethodSchemaMetadataNamingRule_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getValue(self) -> str:
            """Return a non-mutating read-only view of Value."""
            return self._getReadOnlyEffectiveField('Value')

        def getStructuralRoleId(self) -> AIngGeneratedDataobjectSchemaMetadataKind_1:
            """Return a non-mutating read-only view of StructuralRoleId."""
            return self._getReadOnlyEffectiveField('StructuralRoleId')
