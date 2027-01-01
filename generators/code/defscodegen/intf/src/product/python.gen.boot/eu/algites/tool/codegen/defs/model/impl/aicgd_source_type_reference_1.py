"""Generated SmartDataObject implementation for AIigSourceTypeReference_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.defs.model.aing_source_input_kind_1 import AIngSourceInputKind_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_source_type_reference_1 import AIigdSourceTypeReference_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_source_type_reference_1 import AIigSourceTypeReference_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigSourceTypeReference_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER, schema_path_prefix='defs.dev.algites.eu')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceTypeReference', schema_version=1, schema_url='https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/SourceTypeReference', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceTypeReference', schema_version=1, schema_url='https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/SourceTypeReference', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='SourceTypeReference', schema_location='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd')
class AIcgdSourceTypeReference_1(AIcTypedSmartDataObject, AIigdSourceTypeReference_1):
    """Generated implementation of all effective contract fields."""

    def getSourceKind(self) -> AIngSourceInputKind_1:
        return self.get_EffectiveField('SourceKind')

    def setSourceKind(self, a_value: AIngSourceInputKind_1) -> None:
        self.set_RawField('SourceKind', a_value)

    def _getRaw_SourceKind(self) -> AIngSourceInputKind_1:
        return self.get_RawField('SourceKind')

    def _isPresent_SourceKind(self) -> bool:
        return self.isPresent_Field('SourceKind')

    def _unset_SourceKind(self) -> None:
        self.unset_Field('SourceKind')

    def getSourceResource(self) -> str:
        return self.get_EffectiveField('SourceResource')

    def setSourceResource(self, a_value: str) -> None:
        self.set_RawField('SourceResource', a_value)

    def _getRaw_SourceResource(self) -> str:
        return self.get_RawField('SourceResource')

    def _isPresent_SourceResource(self) -> bool:
        return self.isPresent_Field('SourceResource')

    def _unset_SourceResource(self) -> None:
        self.unset_Field('SourceResource')

    def _setEmpty_SourceResource(self) -> None:
        self.set_EmptyField('SourceResource')

    def _isEmpty_SourceResource(self) -> bool:
        return self.isEmpty_Field('SourceResource')

    def getSourcePointer(self) -> str:
        return self.get_EffectiveField('SourcePointer')

    def setSourcePointer(self, a_value: str) -> None:
        self.set_RawField('SourcePointer', a_value)

    def _getRaw_SourcePointer(self) -> str:
        return self.get_RawField('SourcePointer')

    def _isPresent_SourcePointer(self) -> bool:
        return self.isPresent_Field('SourcePointer')

    def _unset_SourcePointer(self) -> None:
        self.unset_Field('SourcePointer')

    def _setEmpty_SourcePointer(self) -> None:
        self.set_EmptyField('SourcePointer')

    def _isEmpty_SourcePointer(self) -> bool:
        return self.isEmpty_Field('SourcePointer')

    def getReferenceIdentity(self) -> str:
        return self.get_EffectiveField('ReferenceIdentity')

    def setReferenceIdentity(self, a_value: str) -> None:
        self.set_RawField('ReferenceIdentity', a_value)

    def _getRaw_ReferenceIdentity(self) -> str:
        return self.get_RawField('ReferenceIdentity')

    def _isPresent_ReferenceIdentity(self) -> bool:
        return self.isPresent_Field('ReferenceIdentity')

    def _unset_ReferenceIdentity(self) -> None:
        self.unset_Field('ReferenceIdentity')

    def _setEmpty_ReferenceIdentity(self) -> None:
        self.set_EmptyField('ReferenceIdentity')

    def _isEmpty_ReferenceIdentity(self) -> bool:
        return self.isEmpty_Field('ReferenceIdentity')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdSourceTypeReference_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigSourceTypeReference_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getSourceKind(self) -> AIngSourceInputKind_1:
            """Return a non-mutating read-only view of SourceKind."""
            return self._getReadOnlyEffectiveField('SourceKind')

        def getSourceResource(self) -> str:
            """Return a non-mutating read-only view of SourceResource."""
            return self._getReadOnlyEffectiveField('SourceResource')

        def getSourcePointer(self) -> str:
            """Return a non-mutating read-only view of SourcePointer."""
            return self._getReadOnlyEffectiveField('SourcePointer')

        def getReferenceIdentity(self) -> str:
            """Return a non-mutating read-only view of ReferenceIdentity."""
            return self._getReadOnlyEffectiveField('ReferenceIdentity')
