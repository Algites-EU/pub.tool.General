"""Generated SmartDataObject implementation for AIigSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.sdo.naming.aiig_sdocodegen_naming_conventions_property_name_conventions_1 import AIigSdocodegenNamingConventionsPropertyNameConventions_1
    from eu.algites.tool.codegen.sdo.naming.impl.intf.aiigd_sdocodegen_naming_conventions_property_name_conventions_1 import AIigdSdocodegenNamingConventionsPropertyNameConventions_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.sdo.naming.impl.intf.aiigd_sdocodegen_naming_conventions_property_sdo_codegen_name_conventions_1 import AIigdSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.sdo.naming.aiig_sdocodegen_naming_conventions_property_sdo_codegen_name_conventions_1 import AIigSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='generators/code/sdocodegen/intf/src/product/jsondefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.jsondef.schema.json#/properties/SdoCodegenNameConventions#synthetic:synthetic_property_type', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='generators/code/sdocodegen/intf/src/product/yamldefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.yamldef.schema.json#/properties/SdoCodegenNameConventions#synthetic:synthetic_property_type', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
class AIcgdSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1(AIcTypedSmartDataObject, AIigdSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1['AIigdSdocodegenNamingConventionsPropertyNameConventions_1']):
    """Generated implementation of all effective contract fields."""

    def getNameConventions(self) -> AIigdSdocodegenNamingConventionsPropertyNameConventions_1:
        return self.get_EffectiveField('NameConventions')

    def setNameConventions(self, a_value: AIigdSdocodegenNamingConventionsPropertyNameConventions_1) -> None:
        self.set_RawField('NameConventions', a_value)

    def _getRaw_NameConventions(self) -> AIigdSdocodegenNamingConventionsPropertyNameConventions_1:
        return self.get_RawField('NameConventions')

    def _isPresent_NameConventions(self) -> bool:
        return self.isPresent_Field('NameConventions')

    def _unset_NameConventions(self) -> None:
        self.unset_Field('NameConventions')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getNameConventions(self) -> AIigSdocodegenNamingConventionsPropertyNameConventions_1:
            """Return a non-mutating read-only view of NameConventions."""
            return self._getReadOnlyEffectiveField('NameConventions')
