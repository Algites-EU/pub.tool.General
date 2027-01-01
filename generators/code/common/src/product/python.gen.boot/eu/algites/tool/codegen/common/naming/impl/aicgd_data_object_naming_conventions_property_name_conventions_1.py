"""Generated SmartDataObject implementation for AIigDataObjectNamingConventionsPropertyNameConventions_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList
    from eu.algites.tool.codegen.common.naming.aiig_generated_data_object_method_name_convention_1 import AIigGeneratedDataObjectMethodNameConvention_1
    from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_generated_data_object_method_name_convention_1 import AIigdGeneratedDataObjectMethodNameConvention_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_data_object_naming_conventions_property_name_conventions_1 import AIigdDataObjectNamingConventionsPropertyNameConventions_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.common.naming.aiig_data_object_naming_conventions_property_name_conventions_1 import AIigDataObjectNamingConventionsPropertyNameConventions_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigDataObjectNamingConventionsPropertyNameConventions_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='generators/code/common/src/product/jsondefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.jsondef.schema.json#/properties/GeneratedDataObjectMethodNameConventions/properties/NameConventions#synthetic:synthetic_property_type', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='generators/code/common/src/product/yamldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.yamldef.schema.json#/properties/GeneratedDataObjectMethodNameConventions/properties/NameConventions#synthetic:synthetic_property_type', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='', namespace_local_name='generators/code/common/src/product/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd/schema/DataObjectNamingConventions/complexContent/extension/sequence/sequence/0/sequence/sequence/0#synthetic:synthetic_property_type', schema_location='')
class AIcgdDataObjectNamingConventionsPropertyNameConventions_1(AIcTypedSmartDataObject, AIigdDataObjectNamingConventionsPropertyNameConventions_1['AIigdGeneratedDataObjectMethodNameConvention_1']):
    """Generated implementation of all effective contract fields."""

    def getNameConventionList(self) -> AIiMultiMappedList[AIigdGeneratedDataObjectMethodNameConvention_1]:
        return self.get_OrCreateCollectionField('NameConventionList', True)

    def _getRaw_NameConventionList(self) -> AIiMultiMappedList[AIigdGeneratedDataObjectMethodNameConvention_1]:
        return self.get_RawField('NameConventionList')

    def _isPresent_NameConventionList(self) -> bool:
        return self.isPresent_Field('NameConventionList')

    def _unset_NameConventionList(self) -> None:
        self.unset_Field('NameConventionList')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdDataObjectNamingConventionsPropertyNameConventions_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigDataObjectNamingConventionsPropertyNameConventions_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getNameConventionList(self) -> AIiMultiMappedList[AIigGeneratedDataObjectMethodNameConvention_1]:
            """Return a non-mutating read-only view of NameConventionList."""
            return self._getReadOnlyCollectionField('NameConventionList', True)
