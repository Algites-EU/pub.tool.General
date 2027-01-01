"""Generated SmartDataObject implementation for AIigEnumValue_1."""
from __future__ import annotations
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_enum_value_1 import AIigdEnumValue_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_enum_value_1 import AIigEnumValue_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigEnumValue_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/EnumValue', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/EnumValue', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
class AIcgdEnumValue_1(AIcTypedSmartDataObject, AIigdEnumValue_1):
    """Generated implementation; inherited fields use parent behavior."""

    def getWireValue(self) -> str:
        return self.get_EffectiveField('WireValue')

    def setWireValue(self, a_value: object) -> None:
        self.set_RawField('WireValue', a_value)

    def _getRaw_WireValue(self) -> object:
        return self.get_RawField('WireValue')

    def _isPresent_WireValue(self) -> bool:
        return self.isPresent_Field('WireValue')

    def _unset_WireValue(self) -> None:
        self.unset_Field('WireValue')

    def _setEmpty_WireValue(self) -> None:
        self.set_EmptyField('WireValue')

    def _isEmpty_WireValue(self) -> bool:
        return self.isEmpty_Field('WireValue')

    def getDisplayName(self) -> str:
        return self.get_EffectiveField('DisplayName')

    def setDisplayName(self, a_value: object) -> None:
        self.set_RawField('DisplayName', a_value)

    def _getRaw_DisplayName(self) -> object:
        return self.get_RawField('DisplayName')

    def _isPresent_DisplayName(self) -> bool:
        return self.isPresent_Field('DisplayName')

    def _unset_DisplayName(self) -> None:
        self.unset_Field('DisplayName')

    def _setEmpty_DisplayName(self) -> None:
        self.set_EmptyField('DisplayName')

    def _isEmpty_DisplayName(self) -> bool:
        return self.isEmpty_Field('DisplayName')

    def getDescription(self) -> str:
        return self.get_EffectiveField('Description')

    def setDescription(self, a_value: object) -> None:
        self.set_RawField('Description', a_value)

    def _getRaw_Description(self) -> object:
        return self.get_RawField('Description')

    def _isPresent_Description(self) -> bool:
        return self.isPresent_Field('Description')

    def _unset_Description(self) -> None:
        self.unset_Field('Description')

    def _setEmpty_Description(self) -> None:
        self.set_EmptyField('Description')

    def _isEmpty_Description(self) -> bool:
        return self.isEmpty_Field('Description')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdEnumValue_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigEnumValue_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getWireValue(self) -> str:
            """Return a non-mutating read-only view of WireValue."""
            return self._getReadOnlyEffectiveField('WireValue')

        def getDisplayName(self) -> str:
            """Return a non-mutating read-only view of DisplayName."""
            return self._getReadOnlyEffectiveField('DisplayName')

        def getDescription(self) -> str:
            """Return a non-mutating read-only view of Description."""
            return self._getReadOnlyEffectiveField('Description')
