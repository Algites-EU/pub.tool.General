"""Generated SmartDataObject implementation for AIigSchemaIdentity_1."""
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
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_schema_identity_1 import AIigdSchemaIdentity_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_schema_identity_1 import AIigSchemaIdentity_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigSchemaIdentity_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER, schema_path_prefix='defs.dev.algites.eu')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SchemaIdentity', schema_version=1, schema_url='https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/SchemaIdentity', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SchemaIdentity', schema_version=1, schema_url='https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/SchemaIdentity', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='SchemaIdentity', schema_location='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd')
class AIcgdSchemaIdentity_1(AIcTypedSmartDataObject, AIigdSchemaIdentity_1):
    """Generated implementation of all effective contract fields."""

    def getSchemaPathPrefix(self) -> str:
        return self.get_EffectiveField('SchemaPathPrefix')

    def setSchemaPathPrefix(self, a_value: str) -> None:
        self.set_RawField('SchemaPathPrefix', a_value)

    def _getRaw_SchemaPathPrefix(self) -> str:
        return self.get_RawField('SchemaPathPrefix')

    def _isPresent_SchemaPathPrefix(self) -> bool:
        return self.isPresent_Field('SchemaPathPrefix')

    def _unset_SchemaPathPrefix(self) -> None:
        self.unset_Field('SchemaPathPrefix')

    def _setEmpty_SchemaPathPrefix(self) -> None:
        self.set_EmptyField('SchemaPathPrefix')

    def _isEmpty_SchemaPathPrefix(self) -> bool:
        return self.isEmpty_Field('SchemaPathPrefix')

    def getSchemaPathComponentsList(self) -> AIiBoundedList[str]:
        return self.get_OrCreateCollectionField('SchemaPathComponentsList', False)

    def _getRaw_SchemaPathComponentsList(self) -> AIiBoundedList[str]:
        return self.get_RawField('SchemaPathComponentsList')

    def _isPresent_SchemaPathComponentsList(self) -> bool:
        return self.isPresent_Field('SchemaPathComponentsList')

    def _unset_SchemaPathComponentsList(self) -> None:
        self.unset_Field('SchemaPathComponentsList')

    def getSchemaName(self) -> str:
        return self.get_EffectiveField('SchemaName')

    def setSchemaName(self, a_value: str) -> None:
        self.set_RawField('SchemaName', a_value)

    def _getRaw_SchemaName(self) -> str:
        return self.get_RawField('SchemaName')

    def _isPresent_SchemaName(self) -> bool:
        return self.isPresent_Field('SchemaName')

    def _unset_SchemaName(self) -> None:
        self.unset_Field('SchemaName')

    def _setEmpty_SchemaName(self) -> None:
        self.set_EmptyField('SchemaName')

    def _isEmpty_SchemaName(self) -> bool:
        return self.isEmpty_Field('SchemaName')

    def getSchemaVersion(self) -> str:
        return self.get_EffectiveField('SchemaVersion')

    def setSchemaVersion(self, a_value: str) -> None:
        self.set_RawField('SchemaVersion', a_value)

    def _getRaw_SchemaVersion(self) -> str:
        return self.get_RawField('SchemaVersion')

    def _isPresent_SchemaVersion(self) -> bool:
        return self.isPresent_Field('SchemaVersion')

    def _unset_SchemaVersion(self) -> None:
        self.unset_Field('SchemaVersion')

    def _setEmpty_SchemaVersion(self) -> None:
        self.set_EmptyField('SchemaVersion')

    def _isEmpty_SchemaVersion(self) -> bool:
        return self.isEmpty_Field('SchemaVersion')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdSchemaIdentity_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigSchemaIdentity_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getSchemaPathPrefix(self) -> str:
            """Return a non-mutating read-only view of SchemaPathPrefix."""
            return self._getReadOnlyEffectiveField('SchemaPathPrefix')

        def getSchemaPathComponentsList(self) -> AIiBoundedList[str]:
            """Return a non-mutating read-only view of SchemaPathComponentsList."""
            return self._getReadOnlyCollectionField('SchemaPathComponentsList', False)

        def getSchemaName(self) -> str:
            """Return a non-mutating read-only view of SchemaName."""
            return self._getReadOnlyEffectiveField('SchemaName')

        def getSchemaVersion(self) -> str:
            """Return a non-mutating read-only view of SchemaVersion."""
            return self._getReadOnlyEffectiveField('SchemaVersion')
