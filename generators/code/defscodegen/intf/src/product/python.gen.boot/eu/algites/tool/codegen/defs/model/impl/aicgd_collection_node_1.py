"""Generated SmartDataObject implementation for AIigCollectionNode_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
    from eu.algites.tool.codegen.defs.model.aiig_key_definition_1 import AIigKeyDefinition_1
    from eu.algites.tool.codegen.defs.model.aiig_structure_1 import AIigStructure_1
    from eu.algites.tool.codegen.defs.model.aiig_xml_wire_name_1 import AIigXmlWireName_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_key_definition_1 import AIigdKeyDefinition_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_structure_1 import AIigdStructure_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_xml_wire_name_1 import AIigdXmlWireName_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_collection_node_1 import AIigdCollectionNode_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_collection_node_1 import AIigCollectionNode_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigCollectionNode_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/CollectionNode', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/CollectionNode', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='CollectionNode', schema_location='')
class AIcgdCollectionNode_1(AIcTypedSmartDataObject, AIigdCollectionNode_1['AIigdXmlWireName_1', 'AIigdKeyDefinition_1']):
    """Generated implementation of all effective contract fields."""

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

    def getItem(self) -> AIigStructure_1:
        return self.get_EffectiveField('Item')

    def setItem(self, a_value: AIigdStructure_1) -> None:
        self.set_RawField('Item', a_value)

    def _getRaw_Item(self) -> AIigdStructure_1:
        return self.get_RawField('Item')

    def _isPresent_Item(self) -> bool:
        return self.isPresent_Field('Item')

    def _unset_Item(self) -> None:
        self.unset_Field('Item')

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

    def getUniqueItems(self) -> bool:
        return self.get_EffectiveField('UniqueItems')

    def setUniqueItems(self, a_value: bool) -> None:
        self.set_RawField('UniqueItems', a_value)

    def _getRaw_UniqueItems(self) -> bool:
        return self.get_RawField('UniqueItems')

    def _isPresent_UniqueItems(self) -> bool:
        return self.isPresent_Field('UniqueItems')

    def _unset_UniqueItems(self) -> None:
        self.unset_Field('UniqueItems')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdCollectionNode_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigCollectionNode_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getName(self) -> str:
            """Return a non-mutating read-only view of Name."""
            return self._getReadOnlyEffectiveField('Name')

        def getItem(self) -> AIigStructure_1:
            """Return a non-mutating read-only view of Item."""
            return self._getReadOnlyEffectiveField('Item')

        def getMinItemCount(self) -> int:
            """Return a non-mutating read-only view of MinItemCount."""
            return self._getReadOnlyEffectiveField('MinItemCount')

        def getMaxItemCount(self) -> int:
            """Return a non-mutating read-only view of MaxItemCount."""
            return self._getReadOnlyEffectiveField('MaxItemCount')

        def getXmlWire(self) -> AIigXmlWireName_1:
            """Return a non-mutating read-only view of XmlWire."""
            return self._getReadOnlyEffectiveField('XmlWire')

        def getKeyDefinitionsList(self) -> AIiBoundedList[AIigKeyDefinition_1]:
            """Return a non-mutating read-only view of KeyDefinitionsList."""
            return self._getReadOnlyCollectionField('KeyDefinitionsList', False)

        def getUniqueItems(self) -> bool:
            """Return a non-mutating read-only view of UniqueItems."""
            return self._getReadOnlyEffectiveField('UniqueItems')
