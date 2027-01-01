"""Generated SmartDataObject implementation for AIigSourceBinding_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_source_binding_1 import AIigdSourceBinding_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_source_binding_1 import AIigSourceBinding_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigSourceBinding_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER, schema_path_prefix='defs.dev.algites.eu')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBinding', schema_version=1, schema_url='https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/SourceBinding', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBinding', schema_version=1, schema_url='https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/SourceBinding', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='SourceBinding', schema_location='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd')
class AIcgdSourceBinding_1(AIcTypedSmartDataObject, AIigdSourceBinding_1):
    """Generated implementation of all effective contract fields."""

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

    def getSchemaId(self) -> str:
        return self.get_EffectiveField('SchemaId')

    def setSchemaId(self, a_value: str) -> None:
        self.set_RawField('SchemaId', a_value)

    def _getRaw_SchemaId(self) -> str:
        return self.get_RawField('SchemaId')

    def _isPresent_SchemaId(self) -> bool:
        return self.isPresent_Field('SchemaId')

    def _unset_SchemaId(self) -> None:
        self.unset_Field('SchemaId')

    def _setEmpty_SchemaId(self) -> None:
        self.set_EmptyField('SchemaId')

    def _isEmpty_SchemaId(self) -> bool:
        return self.isEmpty_Field('SchemaId')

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

    def getRepresentationKind(self) -> str:
        return self.get_EffectiveField('RepresentationKind')

    def setRepresentationKind(self, a_value: str) -> None:
        self.set_RawField('RepresentationKind', a_value)

    def _getRaw_RepresentationKind(self) -> str:
        return self.get_RawField('RepresentationKind')

    def _isPresent_RepresentationKind(self) -> bool:
        return self.isPresent_Field('RepresentationKind')

    def _unset_RepresentationKind(self) -> None:
        self.unset_Field('RepresentationKind')

    def _setEmpty_RepresentationKind(self) -> None:
        self.set_EmptyField('RepresentationKind')

    def _isEmpty_RepresentationKind(self) -> bool:
        return self.isEmpty_Field('RepresentationKind')

    def getReferenceIdentitiesList(self) -> AIiBoundedList[str]:
        return self.get_OrCreateCollectionField('ReferenceIdentitiesList', False)

    def _getRaw_ReferenceIdentitiesList(self) -> AIiBoundedList[str]:
        return self.get_RawField('ReferenceIdentitiesList')

    def _isPresent_ReferenceIdentitiesList(self) -> bool:
        return self.isPresent_Field('ReferenceIdentitiesList')

    def _unset_ReferenceIdentitiesList(self) -> None:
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

        def getSourceResource(self) -> str:
            """Return a non-mutating read-only view of SourceResource."""
            return self._getReadOnlyEffectiveField('SourceResource')

        def getSchemaId(self) -> str:
            """Return a non-mutating read-only view of SchemaId."""
            return self._getReadOnlyEffectiveField('SchemaId')

        def getSourcePointer(self) -> str:
            """Return a non-mutating read-only view of SourcePointer."""
            return self._getReadOnlyEffectiveField('SourcePointer')

        def getRepresentationKind(self) -> str:
            """Return a non-mutating read-only view of RepresentationKind."""
            return self._getReadOnlyEffectiveField('RepresentationKind')

        def getReferenceIdentitiesList(self) -> AIiBoundedList[str]:
            """Return a non-mutating read-only view of ReferenceIdentitiesList."""
            return self._getReadOnlyCollectionField('ReferenceIdentitiesList', False)
