"""Generated SmartDataObject implementation for AIigType_1."""
from __future__ import annotations
from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
from eu.algites.tool.codegen.defs.model.aiig_source_bindings_1 import AIigSourceBindings_1
from eu.algites.tool.codegen.defs.model.aing_resolution_state_1 import AIngResolutionState_1
from eu.algites.tool.codegen.defs.model.aing_definition_origin_1 import AIngDefinitionOrigin_1
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aiig_type_content_1 import AIigTypeContent_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_source_bindings_1 import AIigdSourceBindings_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.yamldefs.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.jsondefs.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_type_1 import AIigdType_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_type_1 import AIigType_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigType_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Type', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Type', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
class AIcgdType_1(AIcTypedSmartDataObject, AIigdType_1['AIigdSourceBindings_1']):
    """Generated implementation; inherited fields use parent behavior."""

    def getIdentity(self) -> str:
        return self.get_EffectiveField('Identity')

    def setIdentity(self, a_value: object) -> None:
        self.set_RawField('Identity', a_value)

    def _getRaw_Identity(self) -> object:
        return self.get_RawField('Identity')

    def _isPresent_Identity(self) -> bool:
        return self.isPresent_Field('Identity')

    def _unset_Identity(self) -> None:
        self.unset_Field('Identity')

    def _setEmpty_Identity(self) -> None:
        self.set_EmptyField('Identity')

    def _isEmpty_Identity(self) -> bool:
        return self.isEmpty_Field('Identity')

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

    def getOrigin(self) -> AIngDefinitionOrigin_1:
        return self.get_EffectiveField('Origin')

    def setOrigin(self, a_value: object) -> None:
        self.set_RawField('Origin', a_value)

    def _getRaw_Origin(self) -> object:
        return self.get_RawField('Origin')

    def _isPresent_Origin(self) -> bool:
        return self.isPresent_Field('Origin')

    def _unset_Origin(self) -> None:
        self.unset_Field('Origin')

    def getSchemaVersion(self) -> str:
        return self.get_EffectiveField('SchemaVersion')

    def setSchemaVersion(self, a_value: object) -> None:
        self.set_RawField('SchemaVersion', a_value)

    def _getRaw_SchemaVersion(self) -> object:
        return self.get_RawField('SchemaVersion')

    def _isPresent_SchemaVersion(self) -> bool:
        return self.isPresent_Field('SchemaVersion')

    def _unset_SchemaVersion(self) -> None:
        self.unset_Field('SchemaVersion')

    def _setEmpty_SchemaVersion(self) -> None:
        self.set_EmptyField('SchemaVersion')

    def _isEmpty_SchemaVersion(self) -> bool:
        return self.isEmpty_Field('SchemaVersion')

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

    def getPathSegmentsList(self) -> AIiBoundedList[str]:
        return self.get_OrCreateCollectionField('PathSegmentsList', False)

    def _getRaw_PathSegmentsList(self) -> object:
        return self.get_RawField('PathSegmentsList')

    def _isPresent_PathSegmentsList(self) -> bool:
        return self.isPresent_Field('PathSegmentsList')

    def _unset_PathSegmentsList(self) -> None:
        self.unset_Field('PathSegmentsList')

    def getInheritedFromTypesList(self) -> AIiBoundedList[str]:
        return self.get_OrCreateCollectionField('InheritedFromTypesList', False)

    def _getRaw_InheritedFromTypesList(self) -> object:
        return self.get_RawField('InheritedFromTypesList')

    def _isPresent_InheritedFromTypesList(self) -> bool:
        return self.isPresent_Field('InheritedFromTypesList')

    def _unset_InheritedFromTypesList(self) -> None:
        self.unset_Field('InheritedFromTypesList')

    def getContent(self) -> AIigTypeContent_1:
        return self.get_EffectiveField('Content')

    def setContent(self, a_value: AIigTypeContent_1) -> None:
        self.set_RawField('Content', a_value)

    def _getRaw_Content(self) -> AIigTypeContent_1:
        return self.get_RawField('Content')

    def _isPresent_Content(self) -> bool:
        return self.isPresent_Field('Content')

    def _unset_Content(self) -> None:
        self.unset_Field('Content')

    def getResolutionState(self) -> AIngResolutionState_1:
        return self.get_EffectiveField('ResolutionState')

    def setResolutionState(self, a_value: object) -> None:
        self.set_RawField('ResolutionState', a_value)

    def _getRaw_ResolutionState(self) -> object:
        return self.get_RawField('ResolutionState')

    def _isPresent_ResolutionState(self) -> bool:
        return self.isPresent_Field('ResolutionState')

    def _unset_ResolutionState(self) -> None:
        self.unset_Field('ResolutionState')

    def getSourceBindings(self) -> AIigdSourceBindings_1:
        return self.get_EffectiveField('SourceBindings')

    def setSourceBindings(self, a_value: AIigdSourceBindings_1) -> None:
        self.set_RawField('SourceBindings', a_value)

    def _getRaw_SourceBindings(self) -> AIigdSourceBindings_1:
        return self.get_RawField('SourceBindings')

    def _isPresent_SourceBindings(self) -> bool:
        return self.isPresent_Field('SourceBindings')

    def _unset_SourceBindings(self) -> None:
        self.unset_Field('SourceBindings')

    def getInheritNongeneratedBusinessParentInterface(self) -> bool:
        return self.get_EffectiveField('InheritNongeneratedBusinessParentInterface')

    def setInheritNongeneratedBusinessParentInterface(self, a_value: object) -> None:
        self.set_RawField('InheritNongeneratedBusinessParentInterface', a_value)

    def _getRaw_InheritNongeneratedBusinessParentInterface(self) -> object:
        return self.get_RawField('InheritNongeneratedBusinessParentInterface')

    def _isPresent_InheritNongeneratedBusinessParentInterface(self) -> bool:
        return self.isPresent_Field('InheritNongeneratedBusinessParentInterface')

    def _unset_InheritNongeneratedBusinessParentInterface(self) -> None:
        self.unset_Field('InheritNongeneratedBusinessParentInterface')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdType_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigType_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getIdentity(self) -> str:
            """Return a non-mutating read-only view of Identity."""
            return self._getReadOnlyEffectiveField('Identity')

        def getName(self) -> str:
            """Return a non-mutating read-only view of Name."""
            return self._getReadOnlyEffectiveField('Name')

        def getOrigin(self) -> AIngDefinitionOrigin_1:
            """Return a non-mutating read-only view of Origin."""
            return self._getReadOnlyEffectiveField('Origin')

        def getSchemaVersion(self) -> str:
            """Return a non-mutating read-only view of SchemaVersion."""
            return self._getReadOnlyEffectiveField('SchemaVersion')

        def getDescription(self) -> str:
            """Return a non-mutating read-only view of Description."""
            return self._getReadOnlyEffectiveField('Description')

        def getPathSegmentsList(self) -> AIiBoundedList[str]:
            """Return a non-mutating read-only view of PathSegmentsList."""
            return self._getReadOnlyCollectionField('PathSegmentsList', False)

        def getInheritedFromTypesList(self) -> AIiBoundedList[str]:
            """Return a non-mutating read-only view of InheritedFromTypesList."""
            return self._getReadOnlyCollectionField('InheritedFromTypesList', False)

        def getContent(self) -> AIigTypeContent_1:
            """Return a non-mutating read-only view of Content."""
            return self._getReadOnlyEffectiveField('Content')

        def getResolutionState(self) -> AIngResolutionState_1:
            """Return a non-mutating read-only view of ResolutionState."""
            return self._getReadOnlyEffectiveField('ResolutionState')

        def getSourceBindings(self) -> AIigSourceBindings_1:
            """Return a non-mutating read-only view of SourceBindings."""
            return self._getReadOnlyEffectiveField('SourceBindings')

        def getInheritNongeneratedBusinessParentInterface(self) -> bool:
            """Return a non-mutating read-only view of InheritNongeneratedBusinessParentInterface."""
            return self._getReadOnlyEffectiveField('InheritNongeneratedBusinessParentInterface')
