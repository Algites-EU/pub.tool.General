"""Generated SmartDataObject implementation for AIigCommonCodegenNameConventionsTypePropertyNameConventions_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList
    from eu.algites.tool.codegen.common.naming.aiig_common_codegen_name_convention_1 import AIigCommonCodegenNameConvention_1
    from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_common_codegen_name_convention_1 import AIigdCommonCodegenNameConvention_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_common_codegen_name_conventions_type_property_name_conventions_1 import AIigdCommonCodegenNameConventionsTypePropertyNameConventions_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.common.naming.aiig_common_codegen_name_conventions_type_property_name_conventions_1 import AIigCommonCodegenNameConventionsTypePropertyNameConventions_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigCommonCodegenNameConventionsTypePropertyNameConventions_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='', namespace_local_name='generators/code/common/src/product/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd/schema/CommonCodegenNameConventionsType/complexContent/extension/sequence/sequence/0/sequence/sequence/0#synthetic:synthetic_property_type', schema_location='')
class AIcgdCommonCodegenNameConventionsTypePropertyNameConventions_1(AIcTypedSmartDataObject, AIigdCommonCodegenNameConventionsTypePropertyNameConventions_1['AIigdCommonCodegenNameConvention_1']):
    """Generated implementation of all effective contract fields."""

    def getNameConventionList(self) -> AIiMultiMappedList[AIigdCommonCodegenNameConvention_1]:
        return self.get_OrCreateCollectionField('NameConventionList', True)

    def _getRaw_NameConventionList(self) -> AIiMultiMappedList[AIigdCommonCodegenNameConvention_1]:
        return self.get_RawField('NameConventionList')

    def _isPresent_NameConventionList(self) -> bool:
        return self.isPresent_Field('NameConventionList')

    def _unset_NameConventionList(self) -> None:
        self.unset_Field('NameConventionList')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdCommonCodegenNameConventionsTypePropertyNameConventions_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigCommonCodegenNameConventionsTypePropertyNameConventions_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getNameConventionList(self) -> AIiMultiMappedList[AIigCommonCodegenNameConvention_1]:
            """Return a non-mutating read-only view of NameConventionList."""
            return self._getReadOnlyCollectionField('NameConventionList', True)
