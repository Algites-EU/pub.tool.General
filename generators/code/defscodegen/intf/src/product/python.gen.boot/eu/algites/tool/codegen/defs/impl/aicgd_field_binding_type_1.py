"""Generated SmartDataObject implementation for AIigFieldBindingType_1."""
from __future__ import annotations
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.defs.impl.intf.aiigd_field_binding_type_1 import AIigdFieldBindingType_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.aiig_field_binding_type_1 import AIigFieldBindingType_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigFieldBindingType_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.schema-field-bindings#/$defs/FieldBindingType', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.schema-field-bindings#/$defs/FieldBindingType', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
class AIcgdFieldBindingType_1(AIcTypedSmartDataObject, AIigdFieldBindingType_1):
    """Generated implementation; inherited fields use parent behavior."""

    def getSchema(self) -> str:
        return self.get_EffectiveField('Schema')

    def setSchema(self, a_value: object) -> None:
        self.set_RawField('Schema', a_value)

    def _getRaw_Schema(self) -> object:
        return self.get_RawField('Schema')

    def _isPresent_Schema(self) -> bool:
        return self.isPresent_Field('Schema')

    def _unset_Schema(self) -> None:
        self.unset_Field('Schema')

    def _setEmpty_Schema(self) -> None:
        self.set_EmptyField('Schema')

    def _isEmpty_Schema(self) -> bool:
        return self.isEmpty_Field('Schema')

    def getPointer(self) -> str:
        return self.get_EffectiveField('Pointer')

    def setPointer(self, a_value: object) -> None:
        self.set_RawField('Pointer', a_value)

    def _getRaw_Pointer(self) -> object:
        return self.get_RawField('Pointer')

    def _isPresent_Pointer(self) -> bool:
        return self.isPresent_Field('Pointer')

    def _unset_Pointer(self) -> None:
        self.unset_Field('Pointer')

    def _setEmpty_Pointer(self) -> None:
        self.set_EmptyField('Pointer')

    def _isEmpty_Pointer(self) -> bool:
        return self.isEmpty_Field('Pointer')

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

    def getCommonOneOfFields(self) -> bool:
        return self.get_EffectiveField('CommonOneOfFields')

    def setCommonOneOfFields(self, a_value: object) -> None:
        self.set_RawField('CommonOneOfFields', a_value)

    def _getRaw_CommonOneOfFields(self) -> object:
        return self.get_RawField('CommonOneOfFields')

    def _isPresent_CommonOneOfFields(self) -> bool:
        return self.isPresent_Field('CommonOneOfFields')

    def _unset_CommonOneOfFields(self) -> None:
        self.unset_Field('CommonOneOfFields')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdFieldBindingType_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigFieldBindingType_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getSchema(self) -> str:
            """Return a non-mutating read-only view of Schema."""
            return self._getReadOnlyEffectiveField('Schema')

        def getPointer(self) -> str:
            """Return a non-mutating read-only view of Pointer."""
            return self._getReadOnlyEffectiveField('Pointer')

        def getName(self) -> str:
            """Return a non-mutating read-only view of Name."""
            return self._getReadOnlyEffectiveField('Name')

        def getCommonOneOfFields(self) -> bool:
            """Return a non-mutating read-only view of CommonOneOfFields."""
            return self._getReadOnlyEffectiveField('CommonOneOfFields')
