"""Generated SmartDataObject implementation for AIigXmlWireName_1."""
from __future__ import annotations
from eu.algites.tool.codegen.defs.model.aing_xml_wire_name_value_kind_1 import AIngXmlWireNameValueKind_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_xml_wire_name_1 import AIigdXmlWireName_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_xml_wire_name_1 import AIigXmlWireName_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigXmlWireName_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/XmlWireName', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/XmlWireName', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
class AIcgdXmlWireName_1(AIcTypedSmartDataObject, AIigdXmlWireName_1):
    """Generated implementation; inherited fields use parent behavior."""

    def getNamespaceUri(self) -> str:
        return self.get_EffectiveField('NamespaceUri')

    def setNamespaceUri(self, a_value: object) -> None:
        self.set_RawField('NamespaceUri', a_value)

    def _getRaw_NamespaceUri(self) -> object:
        return self.get_RawField('NamespaceUri')

    def _isPresent_NamespaceUri(self) -> bool:
        return self.isPresent_Field('NamespaceUri')

    def _unset_NamespaceUri(self) -> None:
        self.unset_Field('NamespaceUri')

    def _setEmpty_NamespaceUri(self) -> None:
        self.set_EmptyField('NamespaceUri')

    def _isEmpty_NamespaceUri(self) -> bool:
        return self.isEmpty_Field('NamespaceUri')

    def getLocalName(self) -> str:
        return self.get_EffectiveField('LocalName')

    def setLocalName(self, a_value: object) -> None:
        self.set_RawField('LocalName', a_value)

    def _getRaw_LocalName(self) -> object:
        return self.get_RawField('LocalName')

    def _isPresent_LocalName(self) -> bool:
        return self.isPresent_Field('LocalName')

    def _unset_LocalName(self) -> None:
        self.unset_Field('LocalName')

    def _setEmpty_LocalName(self) -> None:
        self.set_EmptyField('LocalName')

    def _isEmpty_LocalName(self) -> bool:
        return self.isEmpty_Field('LocalName')

    def getValueKind(self) -> AIngXmlWireNameValueKind_1:
        return self.get_EffectiveField('ValueKind')

    def setValueKind(self, a_value: object) -> None:
        self.set_RawField('ValueKind', a_value)

    def _getRaw_ValueKind(self) -> object:
        return self.get_RawField('ValueKind')

    def _isPresent_ValueKind(self) -> bool:
        return self.isPresent_Field('ValueKind')

    def _unset_ValueKind(self) -> None:
        self.unset_Field('ValueKind')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdXmlWireName_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigXmlWireName_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getNamespaceUri(self) -> str:
            """Return a non-mutating read-only view of NamespaceUri."""
            return self._getReadOnlyEffectiveField('NamespaceUri')

        def getLocalName(self) -> str:
            """Return a non-mutating read-only view of LocalName."""
            return self._getReadOnlyEffectiveField('LocalName')

        def getValueKind(self) -> AIngXmlWireNameValueKind_1:
            """Return a non-mutating read-only view of ValueKind."""
            return self._getReadOnlyEffectiveField('ValueKind')
