"""Generated SmartDataObject implementation for AIigKeyDefinition_1."""
from __future__ import annotations
from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_key_definition_1 import AIigdKeyDefinition_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_key_definition_1 import AIigKeyDefinition_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigKeyDefinition_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/KeyDefinition', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/KeyDefinition', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
class AIcgdKeyDefinition_1(AIcTypedSmartDataObject, AIigdKeyDefinition_1):
    """Generated implementation; inherited fields use parent behavior."""

    def getIdentifier(self) -> str:
        return self.get_EffectiveField('Identifier')

    def setIdentifier(self, a_value: object) -> None:
        self.set_RawField('Identifier', a_value)

    def _getRaw_Identifier(self) -> object:
        return self.get_RawField('Identifier')

    def _isPresent_Identifier(self) -> bool:
        return self.isPresent_Field('Identifier')

    def _unset_Identifier(self) -> None:
        self.unset_Field('Identifier')

    def _setEmpty_Identifier(self) -> None:
        self.set_EmptyField('Identifier')

    def _isEmpty_Identifier(self) -> bool:
        return self.isEmpty_Field('Identifier')

    def getSelector(self) -> str:
        return self.get_EffectiveField('Selector')

    def setSelector(self, a_value: object) -> None:
        self.set_RawField('Selector', a_value)

    def _getRaw_Selector(self) -> object:
        return self.get_RawField('Selector')

    def _isPresent_Selector(self) -> bool:
        return self.isPresent_Field('Selector')

    def _unset_Selector(self) -> None:
        self.unset_Field('Selector')

    def _setEmpty_Selector(self) -> None:
        self.set_EmptyField('Selector')

    def _isEmpty_Selector(self) -> bool:
        return self.isEmpty_Field('Selector')

    def getSourcePointer(self) -> str:
        return self.get_EffectiveField('SourcePointer')

    def setSourcePointer(self, a_value: object) -> None:
        self.set_RawField('SourcePointer', a_value)

    def _getRaw_SourcePointer(self) -> object:
        return self.get_RawField('SourcePointer')

    def _isPresent_SourcePointer(self) -> bool:
        return self.isPresent_Field('SourcePointer')

    def _unset_SourcePointer(self) -> None:
        self.unset_Field('SourcePointer')

    def _setEmpty_SourcePointer(self) -> None:
        self.set_EmptyField('SourcePointer')

    def _isEmpty_SourcePointer(self) -> bool:
        return self.isEmpty_Field('SourcePointer')

    def getFieldsList(self) -> AIiBoundedList[str]:
        return self.get_OrCreateCollectionField('FieldsList', False)

    def _getRaw_FieldsList(self) -> object:
        return self.get_RawField('FieldsList')

    def _isPresent_FieldsList(self) -> bool:
        return self.isPresent_Field('FieldsList')

    def _unset_FieldsList(self) -> None:
        self.unset_Field('FieldsList')

    def getRequired(self) -> bool:
        return self.get_EffectiveField('Required')

    def setRequired(self, a_value: object) -> None:
        self.set_RawField('Required', a_value)

    def _getRaw_Required(self) -> object:
        return self.get_RawField('Required')

    def _isPresent_Required(self) -> bool:
        return self.isPresent_Field('Required')

    def _unset_Required(self) -> None:
        self.unset_Field('Required')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdKeyDefinition_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigKeyDefinition_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getIdentifier(self) -> str:
            """Return a non-mutating read-only view of Identifier."""
            return self._getReadOnlyEffectiveField('Identifier')

        def getSelector(self) -> str:
            """Return a non-mutating read-only view of Selector."""
            return self._getReadOnlyEffectiveField('Selector')

        def getSourcePointer(self) -> str:
            """Return a non-mutating read-only view of SourcePointer."""
            return self._getReadOnlyEffectiveField('SourcePointer')

        def getFieldsList(self) -> AIiBoundedList[str]:
            """Return a non-mutating read-only view of FieldsList."""
            return self._getReadOnlyCollectionField('FieldsList', False)

        def getRequired(self) -> bool:
            """Return a non-mutating read-only view of Required."""
            return self._getReadOnlyEffectiveField('Required')
