"""Generated SmartDataObject implementation for AIigElement_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
    from eu.algites.tool.codegen.defs.model.aiig_key_definition_1 import AIigKeyDefinition_1
    from eu.algites.tool.codegen.defs.model.aiig_source_bindings_1 import AIigSourceBindings_1
    from eu.algites.tool.codegen.defs.model.aiig_structure_1 import AIigStructure_1
    from eu.algites.tool.codegen.defs.model.aiig_xml_wire_name_1 import AIigXmlWireName_1
    from eu.algites.tool.codegen.defs.model.aing_element_kind_1 import AIngElementKind_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_key_definition_1 import AIigdKeyDefinition_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_source_bindings_1 import AIigdSourceBindings_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_structure_1 import AIigdStructure_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_xml_wire_name_1 import AIigdXmlWireName_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_element_1 import AIigdElement_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_element_1 import AIigElement_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigElement_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Element', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Element', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='Element', schema_location='')
class AIcgdElement_1(AIcTypedSmartDataObject, AIigdElement_1['AIigdXmlWireName_1', 'AIigdKeyDefinition_1', 'AIigdSourceBindings_1']):
    """Generated implementation of all effective contract fields."""

    def getElementKind(self) -> AIngElementKind_1:
        return self.get_EffectiveField('ElementKind')

    def setElementKind(self, a_value: AIngElementKind_1) -> None:
        self.set_RawField('ElementKind', a_value)

    def _getRaw_ElementKind(self) -> AIngElementKind_1:
        return self.get_RawField('ElementKind')

    def _isPresent_ElementKind(self) -> bool:
        return self.isPresent_Field('ElementKind')

    def _unset_ElementKind(self) -> None:
        self.unset_Field('ElementKind')

    def getName(self) -> str:
        return self.get_EffectiveField('Name')

    def setName(self, a_value: str) -> None:
        self.set_RawField('Name', a_value)

    def _getRaw_Name(self) -> str:
        return self.get_RawField('Name')

    def _isPresent_Name(self) -> bool:
        return self.isPresent_Field('Name')

    def _unset_Name(self) -> None:
        self.unset_Field('Name')

    def _setEmpty_Name(self) -> None:
        self.set_EmptyField('Name')

    def _isEmpty_Name(self) -> bool:
        return self.isEmpty_Field('Name')

    def getStructure(self) -> AIigStructure_1:
        return self.get_EffectiveField('Structure')

    def setStructure(self, a_value: AIigdStructure_1) -> None:
        self.set_RawField('Structure', a_value)

    def _getRaw_Structure(self) -> AIigdStructure_1:
        return self.get_RawField('Structure')

    def _isPresent_Structure(self) -> bool:
        return self.isPresent_Field('Structure')

    def _unset_Structure(self) -> None:
        self.unset_Field('Structure')

    def getDescription(self) -> str:
        return self.get_EffectiveField('Description')

    def setDescription(self, a_value: str) -> None:
        self.set_RawField('Description', a_value)

    def _getRaw_Description(self) -> str:
        return self.get_RawField('Description')

    def _isPresent_Description(self) -> bool:
        return self.isPresent_Field('Description')

    def _unset_Description(self) -> None:
        self.unset_Field('Description')

    def _setEmpty_Description(self) -> None:
        self.set_EmptyField('Description')

    def _isEmpty_Description(self) -> bool:
        return self.isEmpty_Field('Description')

    def getXmlWire(self) -> AIigdXmlWireName_1:
        return self.get_EffectiveField('XmlWire')

    def setXmlWire(self, a_value: AIigdXmlWireName_1) -> None:
        self.set_RawField('XmlWire', a_value)

    def _getRaw_XmlWire(self) -> AIigdXmlWireName_1:
        return self.get_RawField('XmlWire')

    def _isPresent_XmlWire(self) -> bool:
        return self.isPresent_Field('XmlWire')

    def _unset_XmlWire(self) -> None:
        self.unset_Field('XmlWire')

    def getKeyDefinitionsList(self) -> AIiBoundedList[AIigdKeyDefinition_1]:
        return self.get_OrCreateCollectionField('KeyDefinitionsList', False)

    def _getRaw_KeyDefinitionsList(self) -> AIiBoundedList[AIigdKeyDefinition_1]:
        return self.get_RawField('KeyDefinitionsList')

    def _isPresent_KeyDefinitionsList(self) -> bool:
        return self.isPresent_Field('KeyDefinitionsList')

    def _unset_KeyDefinitionsList(self) -> None:
        self.unset_Field('KeyDefinitionsList')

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

    def getMinItemCount(self) -> int:
        return self.get_EffectiveField('MinItemCount')

    def setMinItemCount(self, a_value: int) -> None:
        self.set_RawField('MinItemCount', a_value)

    def _getRaw_MinItemCount(self) -> int:
        return self.get_RawField('MinItemCount')

    def _isPresent_MinItemCount(self) -> bool:
        return self.isPresent_Field('MinItemCount')

    def _unset_MinItemCount(self) -> None:
        self.unset_Field('MinItemCount')

    def getMaxItemCount(self) -> int:
        return self.get_EffectiveField('MaxItemCount')

    def setMaxItemCount(self, a_value: int) -> None:
        self.set_RawField('MaxItemCount', a_value)

    def _getRaw_MaxItemCount(self) -> int:
        return self.get_RawField('MaxItemCount')

    def _isPresent_MaxItemCount(self) -> bool:
        return self.isPresent_Field('MaxItemCount')

    def _unset_MaxItemCount(self) -> None:
        self.unset_Field('MaxItemCount')

    def getDefaultKind(self) -> str:
        return self.get_EffectiveField('DefaultKind')

    def setDefaultKind(self, a_value: str) -> None:
        self.set_RawField('DefaultKind', a_value)

    def _getRaw_DefaultKind(self) -> str:
        return self.get_RawField('DefaultKind')

    def _isPresent_DefaultKind(self) -> bool:
        return self.isPresent_Field('DefaultKind')

    def _unset_DefaultKind(self) -> None:
        self.unset_Field('DefaultKind')

    def _setEmpty_DefaultKind(self) -> None:
        self.set_EmptyField('DefaultKind')

    def _isEmpty_DefaultKind(self) -> bool:
        return self.isEmpty_Field('DefaultKind')

    def getDefaultValue(self) -> str:
        return self.get_EffectiveField('DefaultValue')

    def setDefaultValue(self, a_value: str) -> None:
        self.set_RawField('DefaultValue', a_value)

    def _getRaw_DefaultValue(self) -> str:
        return self.get_RawField('DefaultValue')

    def _isPresent_DefaultValue(self) -> bool:
        return self.isPresent_Field('DefaultValue')

    def _unset_DefaultValue(self) -> None:
        self.unset_Field('DefaultValue')

    def _setEmpty_DefaultValue(self) -> None:
        self.set_EmptyField('DefaultValue')

    def _isEmpty_DefaultValue(self) -> bool:
        return self.isEmpty_Field('DefaultValue')

    def getIsEmptyAllowed(self) -> bool:
        return self.get_EffectiveField('IsEmptyAllowed')

    def setIsEmptyAllowed(self, a_value: bool) -> None:
        self.set_RawField('IsEmptyAllowed', a_value)

    def _getRaw_IsEmptyAllowed(self) -> bool:
        return self.get_RawField('IsEmptyAllowed')

    def _isPresent_IsEmptyAllowed(self) -> bool:
        return self.isPresent_Field('IsEmptyAllowed')

    def _unset_IsEmptyAllowed(self) -> None:
        self.unset_Field('IsEmptyAllowed')

    def getIsNullAllowed(self) -> bool:
        return self.get_EffectiveField('IsNullAllowed')

    def setIsNullAllowed(self, a_value: bool) -> None:
        self.set_RawField('IsNullAllowed', a_value)

    def _getRaw_IsNullAllowed(self) -> bool:
        return self.get_RawField('IsNullAllowed')

    def _isPresent_IsNullAllowed(self) -> bool:
        return self.isPresent_Field('IsNullAllowed')

    def _unset_IsNullAllowed(self) -> None:
        self.unset_Field('IsNullAllowed')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdElement_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigElement_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getElementKind(self) -> AIngElementKind_1:
            """Return a non-mutating read-only view of ElementKind."""
            return self._getReadOnlyEffectiveField('ElementKind')

        def getName(self) -> str:
            """Return a non-mutating read-only view of Name."""
            return self._getReadOnlyEffectiveField('Name')

        def getStructure(self) -> AIigStructure_1:
            """Return a non-mutating read-only view of Structure."""
            return self._getReadOnlyEffectiveField('Structure')

        def getDescription(self) -> str:
            """Return a non-mutating read-only view of Description."""
            return self._getReadOnlyEffectiveField('Description')

        def getXmlWire(self) -> AIigXmlWireName_1:
            """Return a non-mutating read-only view of XmlWire."""
            return self._getReadOnlyEffectiveField('XmlWire')

        def getKeyDefinitionsList(self) -> AIiBoundedList[AIigKeyDefinition_1]:
            """Return a non-mutating read-only view of KeyDefinitionsList."""
            return self._getReadOnlyCollectionField('KeyDefinitionsList', False)

        def getSourceBindings(self) -> AIigSourceBindings_1:
            """Return a non-mutating read-only view of SourceBindings."""
            return self._getReadOnlyEffectiveField('SourceBindings')

        def getMinItemCount(self) -> int:
            """Return a non-mutating read-only view of MinItemCount."""
            return self._getReadOnlyEffectiveField('MinItemCount')

        def getMaxItemCount(self) -> int:
            """Return a non-mutating read-only view of MaxItemCount."""
            return self._getReadOnlyEffectiveField('MaxItemCount')

        def getDefaultKind(self) -> str:
            """Return a non-mutating read-only view of DefaultKind."""
            return self._getReadOnlyEffectiveField('DefaultKind')

        def getDefaultValue(self) -> str:
            """Return a non-mutating read-only view of DefaultValue."""
            return self._getReadOnlyEffectiveField('DefaultValue')

        def getIsEmptyAllowed(self) -> bool:
            """Return a non-mutating read-only view of IsEmptyAllowed."""
            return self._getReadOnlyEffectiveField('IsEmptyAllowed')

        def getIsNullAllowed(self) -> bool:
            """Return a non-mutating read-only view of IsNullAllowed."""
            return self._getReadOnlyEffectiveField('IsNullAllowed')
