"""Generated SmartDataObject implementation for AIigDefsCodegenNameConvention_1."""
from __future__ import annotations
from eu.algites.tool.codegen.defs.naming.aiig_defs_codegen_name_convention_property_structure_naming_1 import AIigDefsCodegenNameConventionPropertyStructureNaming_1
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.naming.impl.intf.aiigd_defs_codegen_name_convention_property_structure_naming_1 import AIigdDefsCodegenNameConventionPropertyStructureNaming_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.defs.naming.impl.intf.aiigd_defs_codegen_name_convention_1 import AIigdDefsCodegenNameConvention_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.naming.aiig_defs_codegen_name_convention_1 import AIigDefsCodegenNameConvention_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigDefsCodegenNameConvention_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.naming.defscodegen-naming-conventions#/$defs/DefsCodegenNameConvention', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.naming.defscodegen-naming-conventions#/$defs/DefsCodegenNameConvention', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
class AIcgdDefsCodegenNameConvention_1(AIcTypedSmartDataObject, AIigdDefsCodegenNameConvention_1['AIigdDefsCodegenNameConventionPropertyStructureNaming_1']):
    """Generated implementation; inherited fields use parent behavior."""

    def getCommonNamingConvention(self) -> str:
        return self.get_EffectiveField('CommonNamingConvention')

    def setCommonNamingConvention(self, a_value: object) -> None:
        self.set_RawField('CommonNamingConvention', a_value)

    def _getRaw_CommonNamingConvention(self) -> object:
        return self.get_RawField('CommonNamingConvention')

    def _isPresent_CommonNamingConvention(self) -> bool:
        return self.isPresent_Field('CommonNamingConvention')

    def _unset_CommonNamingConvention(self) -> None:
        self.unset_Field('CommonNamingConvention')

    def _setEmpty_CommonNamingConvention(self) -> None:
        self.set_EmptyField('CommonNamingConvention')

    def _isEmpty_CommonNamingConvention(self) -> bool:
        return self.isEmpty_Field('CommonNamingConvention')

    def getStructureNaming(self) -> AIigdDefsCodegenNameConventionPropertyStructureNaming_1:
        return self.get_EffectiveField('StructureNaming')

    def setStructureNaming(self, a_value: AIigdDefsCodegenNameConventionPropertyStructureNaming_1) -> None:
        self.set_RawField('StructureNaming', a_value)

    def _getRaw_StructureNaming(self) -> AIigdDefsCodegenNameConventionPropertyStructureNaming_1:
        return self.get_RawField('StructureNaming')

    def _isPresent_StructureNaming(self) -> bool:
        return self.isPresent_Field('StructureNaming')

    def _unset_StructureNaming(self) -> None:
        self.unset_Field('StructureNaming')

    def getName(self) -> str:
        return self.get_EffectiveField('Name')

    def setName(self, a_value: object) -> None:
        self.set_RawField('Name', a_value)

    def _getRaw_Name(self) -> object:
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

    def getReadOnlyProxy(self) -> "AIcgdDefsCodegenNameConvention_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigDefsCodegenNameConvention_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getCommonNamingConvention(self) -> str:
            """Return a non-mutating read-only view of CommonNamingConvention."""
            return self._getReadOnlyEffectiveField('CommonNamingConvention')

        def getStructureNaming(self) -> AIigDefsCodegenNameConventionPropertyStructureNaming_1:
            """Return a non-mutating read-only view of StructureNaming."""
            return self._getReadOnlyEffectiveField('StructureNaming')

        def getName(self) -> str:
            """Return a non-mutating read-only view of Name."""
            return self._getReadOnlyEffectiveField('Name')
