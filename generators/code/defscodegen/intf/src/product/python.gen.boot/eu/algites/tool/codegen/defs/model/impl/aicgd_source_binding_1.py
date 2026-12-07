"""Generated SmartDataObject implementation for AIigSourceBinding_1."""
from __future__ import annotations
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.yamldefs.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.jsondefs.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_source_binding_1 import AIigdSourceBinding_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object import AIcSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_source_binding_1 import AIigSourceBinding_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigSourceBinding_1,))
class AIcgdSourceBinding_1(AIcSmartDataObject, AIigdSourceBinding_1):
    __data_object__ = AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
    """Generated implementation; inherited fields use parent behavior."""
    __json_schema__ = AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBinding', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
    __yaml_schema__ = AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBinding', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')

    def getSourceResource(self):
        return self.get_EffectiveField('SourceResource')

    def setSourceResource(self, a_value):
        self.set_RawField('SourceResource', a_value)

    def _getRaw_SourceResource(self):
        return self.get_RawField('SourceResource')

    def _isPresent_SourceResource(self):
        return self.isPresent_Field('SourceResource')

    def _unset_SourceResource(self):
        self.unset_Field('SourceResource')

    def _setEmpty_SourceResource(self):
        self.set_EmptyField('SourceResource')

    def _isEmpty_SourceResource(self):
        return self.isEmpty_Field('SourceResource')

    def getSourcePointer(self):
        return self.get_EffectiveField('SourcePointer')

    def setSourcePointer(self, a_value):
        self.set_RawField('SourcePointer', a_value)

    def _getRaw_SourcePointer(self):
        return self.get_RawField('SourcePointer')

    def _isPresent_SourcePointer(self):
        return self.isPresent_Field('SourcePointer')

    def _unset_SourcePointer(self):
        self.unset_Field('SourcePointer')

    def _setEmpty_SourcePointer(self):
        self.set_EmptyField('SourcePointer')

    def _isEmpty_SourcePointer(self):
        return self.isEmpty_Field('SourcePointer')

    def getRepresentationKind(self):
        return self.get_EffectiveField('RepresentationKind')

    def setRepresentationKind(self, a_value):
        self.set_RawField('RepresentationKind', a_value)

    def _getRaw_RepresentationKind(self):
        return self.get_RawField('RepresentationKind')

    def _isPresent_RepresentationKind(self):
        return self.isPresent_Field('RepresentationKind')

    def _unset_RepresentationKind(self):
        self.unset_Field('RepresentationKind')

    def _setEmpty_RepresentationKind(self):
        self.set_EmptyField('RepresentationKind')

    def _isEmpty_RepresentationKind(self):
        return self.isEmpty_Field('RepresentationKind')

    def getReferenceIdentitiesList(self):
        return self.get_OrCreateCollectionField('ReferenceIdentitiesList', False)

    def _getRaw_ReferenceIdentitiesList(self):
        return self.get_RawField('ReferenceIdentitiesList')

    def _isPresent_ReferenceIdentitiesList(self):
        return self.isPresent_Field('ReferenceIdentitiesList')

    def _unset_ReferenceIdentitiesList(self):
        self.unset_Field('ReferenceIdentitiesList')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdSourceBinding_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigSourceBinding_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getSourceResource(self):
            """Return a non-mutating read-only view of SourceResource."""
            return self._getReadOnlyEffectiveField('SourceResource')

        def getSourcePointer(self):
            """Return a non-mutating read-only view of SourcePointer."""
            return self._getReadOnlyEffectiveField('SourcePointer')

        def getRepresentationKind(self):
            """Return a non-mutating read-only view of RepresentationKind."""
            return self._getReadOnlyEffectiveField('RepresentationKind')

        def getReferenceIdentitiesList(self):
            """Return a non-mutating read-only view of ReferenceIdentitiesList."""
            return self._getReadOnlyCollectionField('ReferenceIdentitiesList', False)
