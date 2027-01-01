"""Generated SmartDataObject implementation for AIigDefsCodegenStructureNamingRule_1."""
from __future__ import annotations
from eu.algites.tool.codegen.defs.naming.aing_defscodegen_structure_kind_1 import AIngDefscodegenStructureKind_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.defs.naming.impl.intf.aiigd_defs_codegen_structure_naming_rule_1 import AIigdDefsCodegenStructureNamingRule_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.naming.aiig_defs_codegen_structure_naming_rule_1 import AIigDefsCodegenStructureNamingRule_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigDefsCodegenStructureNamingRule_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.naming.defscodegen-naming-conventions#/$defs/DefsCodegenStructureNamingRule', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.naming.defscodegen-naming-conventions#/$defs/DefsCodegenStructureNamingRule', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
class AIcgdDefsCodegenStructureNamingRule_1(AIcTypedSmartDataObject, AIigdDefsCodegenStructureNamingRule_1):
    """Generated implementation; inherited fields use parent behavior."""

    def getValue(self) -> str:
        return self.get_EffectiveField('Value')

    def setValue(self, a_value: object) -> None:
        self.set_RawField('Value', a_value)

    def _getRaw_Value(self) -> object:
        return self.get_RawField('Value')

    def _isPresent_Value(self) -> bool:
        return self.isPresent_Field('Value')

    def _unset_Value(self) -> None:
        self.unset_Field('Value')

    def _setEmpty_Value(self) -> None:
        self.set_EmptyField('Value')

    def _isEmpty_Value(self) -> bool:
        return self.isEmpty_Field('Value')

    def getStructuralRoleId(self) -> AIngDefscodegenStructureKind_1:
        return self.get_EffectiveField('StructuralRoleId')

    def setStructuralRoleId(self, a_value: object) -> None:
        self.set_RawField('StructuralRoleId', a_value)

    def _getRaw_StructuralRoleId(self) -> object:
        return self.get_RawField('StructuralRoleId')

    def _isPresent_StructuralRoleId(self) -> bool:
        return self.isPresent_Field('StructuralRoleId')

    def _unset_StructuralRoleId(self) -> None:
        self.unset_Field('StructuralRoleId')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdDefsCodegenStructureNamingRule_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigDefsCodegenStructureNamingRule_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getValue(self) -> str:
            """Return a non-mutating read-only view of Value."""
            return self._getReadOnlyEffectiveField('Value')

        def getStructuralRoleId(self) -> AIngDefscodegenStructureKind_1:
            """Return a non-mutating read-only view of StructuralRoleId."""
            return self._getReadOnlyEffectiveField('StructuralRoleId')
