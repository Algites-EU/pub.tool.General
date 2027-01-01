"""Generated SmartDataObject implementation for AIigTypeIdentity_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
    from eu.algites.tool.codegen.defs.model.aiig_schema_identity_1 import AIigSchemaIdentity_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_schema_identity_1 import AIigdSchemaIdentity_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_type_identity_1 import AIigdTypeIdentity_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_type_identity_1 import AIigTypeIdentity_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigTypeIdentity_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER, schema_path_prefix='defs.dev.algites.eu')
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/TypeIdentity', schema_version=1, schema_url='https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/TypeIdentity', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/TypeIdentity', schema_version=1, schema_url='https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/TypeIdentity', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='TypeIdentity', schema_location='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd')
class AIcgdTypeIdentity_1(AIcTypedSmartDataObject, AIigdTypeIdentity_1['AIigdSchemaIdentity_1']):
    """Generated implementation of all effective contract fields."""

    def getSchemaIdentity(self) -> AIigdSchemaIdentity_1:
        return self.get_EffectiveField('SchemaIdentity')

    def setSchemaIdentity(self, a_value: AIigdSchemaIdentity_1) -> None:
        self.set_RawField('SchemaIdentity', a_value)

    def _getRaw_SchemaIdentity(self) -> AIigdSchemaIdentity_1:
        return self.get_RawField('SchemaIdentity')

    def _isPresent_SchemaIdentity(self) -> bool:
        return self.isPresent_Field('SchemaIdentity')

    def _unset_SchemaIdentity(self) -> None:
        self.unset_Field('SchemaIdentity')

    def getTypePathComponentsList(self) -> AIiBoundedList[str]:
        return self.get_OrCreateCollectionField('TypePathComponentsList', False)

    def _getRaw_TypePathComponentsList(self) -> AIiBoundedList[str]:
        return self.get_RawField('TypePathComponentsList')

    def _isPresent_TypePathComponentsList(self) -> bool:
        return self.isPresent_Field('TypePathComponentsList')

    def _unset_TypePathComponentsList(self) -> None:
        self.unset_Field('TypePathComponentsList')

    def getTypeName(self) -> str:
        return self.get_EffectiveField('TypeName')

    def setTypeName(self, a_value: str) -> None:
        self.set_RawField('TypeName', a_value)

    def _getRaw_TypeName(self) -> str:
        return self.get_RawField('TypeName')

    def _isPresent_TypeName(self) -> bool:
        return self.isPresent_Field('TypeName')

    def _unset_TypeName(self) -> None:
        self.unset_Field('TypeName')

    def _setEmpty_TypeName(self) -> None:
        self.set_EmptyField('TypeName')

    def _isEmpty_TypeName(self) -> bool:
        return self.isEmpty_Field('TypeName')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdTypeIdentity_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigTypeIdentity_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getSchemaIdentity(self) -> AIigSchemaIdentity_1:
            """Return a non-mutating read-only view of SchemaIdentity."""
            return self._getReadOnlyEffectiveField('SchemaIdentity')

        def getTypePathComponentsList(self) -> AIiBoundedList[str]:
            """Return a non-mutating read-only view of TypePathComponentsList."""
            return self._getReadOnlyCollectionField('TypePathComponentsList', False)

        def getTypeName(self) -> str:
            """Return a non-mutating read-only view of TypeName."""
            return self._getReadOnlyEffectiveField('TypeName')
