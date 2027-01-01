"""Generated SmartDataObject implementation for AIigResolutionTerminalTypeNode_1."""
from __future__ import annotations
from eu.algites.tool.codegen.defs.model.aing_resolution_terminal_type_node_kind_1 import AIngResolutionTerminalTypeNodeKind_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_resolution_terminal_type_node_1 import AIigdResolutionTerminalTypeNode_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_resolution_terminal_type_node_1 import AIigResolutionTerminalTypeNode_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigResolutionTerminalTypeNode_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/ResolutionTerminalTypeNode', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/ResolutionTerminalTypeNode', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
class AIcgdResolutionTerminalTypeNode_1(AIcTypedSmartDataObject, AIigdResolutionTerminalTypeNode_1):
    """Generated implementation; inherited fields use parent behavior."""

    def getResolutionTerminalTypeNodeKind(self) -> AIngResolutionTerminalTypeNodeKind_1:
        return self.get_EffectiveField('ResolutionTerminalTypeNodeKind')

    def setResolutionTerminalTypeNodeKind(self, a_value: object) -> None:
        self.set_RawField('ResolutionTerminalTypeNodeKind', a_value)

    def _getRaw_ResolutionTerminalTypeNodeKind(self) -> object:
        return self.get_RawField('ResolutionTerminalTypeNodeKind')

    def _isPresent_ResolutionTerminalTypeNodeKind(self) -> bool:
        return self.isPresent_Field('ResolutionTerminalTypeNodeKind')

    def _unset_ResolutionTerminalTypeNodeKind(self) -> None:
        self.unset_Field('ResolutionTerminalTypeNodeKind')

    def getFormat(self) -> str:
        return self.get_EffectiveField('Format')

    def setFormat(self, a_value: object) -> None:
        self.set_RawField('Format', a_value)

    def _getRaw_Format(self) -> object:
        return self.get_RawField('Format')

    def _isPresent_Format(self) -> bool:
        return self.isPresent_Field('Format')

    def _unset_Format(self) -> None:
        self.unset_Field('Format')

    def _setEmpty_Format(self) -> None:
        self.set_EmptyField('Format')

    def _isEmpty_Format(self) -> bool:
        return self.isEmpty_Field('Format')

    def getMinLength(self) -> int:
        return self.get_EffectiveField('MinLength')

    def setMinLength(self, a_value: object) -> None:
        self.set_RawField('MinLength', a_value)

    def _getRaw_MinLength(self) -> object:
        return self.get_RawField('MinLength')

    def _isPresent_MinLength(self) -> bool:
        return self.isPresent_Field('MinLength')

    def _unset_MinLength(self) -> None:
        self.unset_Field('MinLength')

    def getMaxLength(self) -> int:
        return self.get_EffectiveField('MaxLength')

    def setMaxLength(self, a_value: object) -> None:
        self.set_RawField('MaxLength', a_value)

    def _getRaw_MaxLength(self) -> object:
        return self.get_RawField('MaxLength')

    def _isPresent_MaxLength(self) -> bool:
        return self.isPresent_Field('MaxLength')

    def _unset_MaxLength(self) -> None:
        self.unset_Field('MaxLength')

    def getPattern(self) -> str:
        return self.get_EffectiveField('Pattern')

    def setPattern(self, a_value: object) -> None:
        self.set_RawField('Pattern', a_value)

    def _getRaw_Pattern(self) -> object:
        return self.get_RawField('Pattern')

    def _isPresent_Pattern(self) -> bool:
        return self.isPresent_Field('Pattern')

    def _unset_Pattern(self) -> None:
        self.unset_Field('Pattern')

    def _setEmpty_Pattern(self) -> None:
        self.set_EmptyField('Pattern')

    def _isEmpty_Pattern(self) -> bool:
        return self.isEmpty_Field('Pattern')

    def getMinimum(self) -> str:
        return self.get_EffectiveField('Minimum')

    def setMinimum(self, a_value: object) -> None:
        self.set_RawField('Minimum', a_value)

    def _getRaw_Minimum(self) -> object:
        return self.get_RawField('Minimum')

    def _isPresent_Minimum(self) -> bool:
        return self.isPresent_Field('Minimum')

    def _unset_Minimum(self) -> None:
        self.unset_Field('Minimum')

    def _setEmpty_Minimum(self) -> None:
        self.set_EmptyField('Minimum')

    def _isEmpty_Minimum(self) -> bool:
        return self.isEmpty_Field('Minimum')

    def getMaximum(self) -> str:
        return self.get_EffectiveField('Maximum')

    def setMaximum(self, a_value: object) -> None:
        self.set_RawField('Maximum', a_value)

    def _getRaw_Maximum(self) -> object:
        return self.get_RawField('Maximum')

    def _isPresent_Maximum(self) -> bool:
        return self.isPresent_Field('Maximum')

    def _unset_Maximum(self) -> None:
        self.unset_Field('Maximum')

    def _setEmpty_Maximum(self) -> None:
        self.set_EmptyField('Maximum')

    def _isEmpty_Maximum(self) -> bool:
        return self.isEmpty_Field('Maximum')

    def getExclusiveMinimum(self) -> bool:
        return self.get_EffectiveField('ExclusiveMinimum')

    def setExclusiveMinimum(self, a_value: object) -> None:
        self.set_RawField('ExclusiveMinimum', a_value)

    def _getRaw_ExclusiveMinimum(self) -> object:
        return self.get_RawField('ExclusiveMinimum')

    def _isPresent_ExclusiveMinimum(self) -> bool:
        return self.isPresent_Field('ExclusiveMinimum')

    def _unset_ExclusiveMinimum(self) -> None:
        self.unset_Field('ExclusiveMinimum')

    def getExclusiveMaximum(self) -> bool:
        return self.get_EffectiveField('ExclusiveMaximum')

    def setExclusiveMaximum(self, a_value: object) -> None:
        self.set_RawField('ExclusiveMaximum', a_value)

    def _getRaw_ExclusiveMaximum(self) -> object:
        return self.get_RawField('ExclusiveMaximum')

    def _isPresent_ExclusiveMaximum(self) -> bool:
        return self.isPresent_Field('ExclusiveMaximum')

    def _unset_ExclusiveMaximum(self) -> None:
        self.unset_Field('ExclusiveMaximum')

    def getMultipleOf(self) -> str:
        return self.get_EffectiveField('MultipleOf')

    def setMultipleOf(self, a_value: object) -> None:
        self.set_RawField('MultipleOf', a_value)

    def _getRaw_MultipleOf(self) -> object:
        return self.get_RawField('MultipleOf')

    def _isPresent_MultipleOf(self) -> bool:
        return self.isPresent_Field('MultipleOf')

    def _unset_MultipleOf(self) -> None:
        self.unset_Field('MultipleOf')

    def _setEmpty_MultipleOf(self) -> None:
        self.set_EmptyField('MultipleOf')

    def _isEmpty_MultipleOf(self) -> bool:
        return self.isEmpty_Field('MultipleOf')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdResolutionTerminalTypeNode_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigResolutionTerminalTypeNode_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getResolutionTerminalTypeNodeKind(self) -> AIngResolutionTerminalTypeNodeKind_1:
            """Return a non-mutating read-only view of ResolutionTerminalTypeNodeKind."""
            return self._getReadOnlyEffectiveField('ResolutionTerminalTypeNodeKind')

        def getFormat(self) -> str:
            """Return a non-mutating read-only view of Format."""
            return self._getReadOnlyEffectiveField('Format')

        def getMinLength(self) -> int:
            """Return a non-mutating read-only view of MinLength."""
            return self._getReadOnlyEffectiveField('MinLength')

        def getMaxLength(self) -> int:
            """Return a non-mutating read-only view of MaxLength."""
            return self._getReadOnlyEffectiveField('MaxLength')

        def getPattern(self) -> str:
            """Return a non-mutating read-only view of Pattern."""
            return self._getReadOnlyEffectiveField('Pattern')

        def getMinimum(self) -> str:
            """Return a non-mutating read-only view of Minimum."""
            return self._getReadOnlyEffectiveField('Minimum')

        def getMaximum(self) -> str:
            """Return a non-mutating read-only view of Maximum."""
            return self._getReadOnlyEffectiveField('Maximum')

        def getExclusiveMinimum(self) -> bool:
            """Return a non-mutating read-only view of ExclusiveMinimum."""
            return self._getReadOnlyEffectiveField('ExclusiveMinimum')

        def getExclusiveMaximum(self) -> bool:
            """Return a non-mutating read-only view of ExclusiveMaximum."""
            return self._getReadOnlyEffectiveField('ExclusiveMaximum')

        def getMultipleOf(self) -> str:
            """Return a non-mutating read-only view of MultipleOf."""
            return self._getReadOnlyEffectiveField('MultipleOf')
