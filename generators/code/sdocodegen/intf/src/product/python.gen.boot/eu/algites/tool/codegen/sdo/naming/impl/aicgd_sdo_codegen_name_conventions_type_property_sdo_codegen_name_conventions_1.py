"""Generated SmartDataObject implementation for AIigSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.sdo.naming.aiig_sdo_codegen_name_conventions_type_property_name_conventions_1 import AIigSdoCodegenNameConventionsTypePropertyNameConventions_1
    from eu.algites.tool.codegen.sdo.naming.impl.intf.aiigd_sdo_codegen_name_conventions_type_property_name_conventions_1 import AIigdSdoCodegenNameConventionsTypePropertyNameConventions_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.tool.codegen.sdo.naming.impl.intf.aiigd_sdo_codegen_name_conventions_type_property_sdo_codegen_name_conventions_1 import AIigdSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.sdo.naming.aiig_sdo_codegen_name_conventions_type_property_sdo_codegen_name_conventions_1 import AIigSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='', namespace_local_name='generators/code/sdocodegen/intf/src/product/xmldefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.xsd/schema/SdoCodegenNameConventionsType/complexContent/extension/sequence/sequence/0#synthetic:synthetic_property_type', schema_location='')
class AIcgdSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1(AIcTypedSmartDataObject, AIigdSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1['AIigdSdoCodegenNameConventionsTypePropertyNameConventions_1']):
    """Generated implementation of all effective contract fields."""

    def getNameConventions(self) -> AIigdSdoCodegenNameConventionsTypePropertyNameConventions_1:
        return self.get_EffectiveField('NameConventions')

    def setNameConventions(self, a_value: AIigdSdoCodegenNameConventionsTypePropertyNameConventions_1) -> None:
        self.set_RawField('NameConventions', a_value)

    def _getRaw_NameConventions(self) -> AIigdSdoCodegenNameConventionsTypePropertyNameConventions_1:
        return self.get_RawField('NameConventions')

    def _isPresent_NameConventions(self) -> bool:
        return self.isPresent_Field('NameConventions')

    def _unset_NameConventions(self) -> None:
        self.unset_Field('NameConventions')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigSdoCodegenNameConventionsTypePropertySdoCodegenNameConventions_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getNameConventions(self) -> AIigSdoCodegenNameConventionsTypePropertyNameConventions_1:
            """Return a non-mutating read-only view of NameConventions."""
            return self._getReadOnlyEffectiveField('NameConventions')
