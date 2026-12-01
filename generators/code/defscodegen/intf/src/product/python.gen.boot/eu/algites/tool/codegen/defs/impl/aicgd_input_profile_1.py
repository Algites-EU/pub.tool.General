"""Generated SmartDataObject implementation for AIigInputProfile_1."""
from __future__ import annotations
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.yamldefs.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.jsondefs.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.defs.impl.intf.aiigd_input_profile_1 import AIigdInputProfile_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object import AIcSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.aiig_input_profile_1 import AIigInputProfile_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigInputProfile_1,))
class AIcgdInputProfile_1(AIcSmartDataObject, AIigdInputProfile_1):
    __data_object__ = AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
    """Generated implementation; inherited fields use parent behavior."""
    __json_schema__ = AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.input-profile', schema_version=1, schema_url='https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/input-profile_1.jsondef.schema.json', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
    __yaml_schema__ = AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.input-profile', schema_version=1, schema_url='https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/input-profile_1.yamldef.schema.json', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')

    def getSourceKind(self):
        return self.get_EffectiveField('SourceKind')

    def setSourceKind(self, a_value):
        self.set_RawField('SourceKind', a_value)

    def _getRaw_SourceKind(self):
        return self.get_RawField('SourceKind')

    def _isPresent_SourceKind(self):
        return self.isPresent_Field('SourceKind')

    def _unset_SourceKind(self):
        self.unset_Field('SourceKind')

    def getNamingProfile(self):
        return self.get_EffectiveField('NamingProfile')

    def setNamingProfile(self, a_value):
        self.set_RawField('NamingProfile', a_value)

    def _getRaw_NamingProfile(self):
        return self.get_RawField('NamingProfile')

    def _isPresent_NamingProfile(self):
        return self.isPresent_Field('NamingProfile')

    def _unset_NamingProfile(self):
        self.unset_Field('NamingProfile')

    def _setEmpty_NamingProfile(self):
        self.set_EmptyField('NamingProfile')

    def _isEmpty_NamingProfile(self):
        return self.isEmpty_Field('NamingProfile')

    def getRequireCanonicalIdentity(self):
        return self.get_EffectiveField('RequireCanonicalIdentity')

    def setRequireCanonicalIdentity(self, a_value):
        self.set_RawField('RequireCanonicalIdentity', a_value)

    def _getRaw_RequireCanonicalIdentity(self):
        return self.get_RawField('RequireCanonicalIdentity')

    def _isPresent_RequireCanonicalIdentity(self):
        return self.isPresent_Field('RequireCanonicalIdentity')

    def _unset_RequireCanonicalIdentity(self):
        self.unset_Field('RequireCanonicalIdentity')

    def getRequireDefinitionVersion(self):
        return self.get_EffectiveField('RequireDefinitionVersion')

    def setRequireDefinitionVersion(self, a_value):
        self.set_RawField('RequireDefinitionVersion', a_value)

    def _getRaw_RequireDefinitionVersion(self):
        return self.get_RawField('RequireDefinitionVersion')

    def _isPresent_RequireDefinitionVersion(self):
        return self.isPresent_Field('RequireDefinitionVersion')

    def _unset_RequireDefinitionVersion(self):
        self.unset_Field('RequireDefinitionVersion')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdInputProfile_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigInputProfile_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getSourceKind(self):
            """Return a non-mutating read-only view of SourceKind."""
            return self._getReadOnlyEffectiveField('SourceKind')

        def getNamingProfile(self):
            """Return a non-mutating read-only view of NamingProfile."""
            return self._getReadOnlyEffectiveField('NamingProfile')

        def getRequireCanonicalIdentity(self):
            """Return a non-mutating read-only view of RequireCanonicalIdentity."""
            return self._getReadOnlyEffectiveField('RequireCanonicalIdentity')

        def getRequireDefinitionVersion(self):
            """Return a non-mutating read-only view of RequireDefinitionVersion."""
            return self._getReadOnlyEffectiveField('RequireDefinitionVersion')
