"""Generated SmartDataObject implementation for AIigCommonCodegenNameConventionPropertySchemaMetadataNaming_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
    from eu.algites.tool.codegen.common.naming.aiig_common_codegen_schema_metadata_naming_rule_1 import AIigCommonCodegenSchemaMetadataNamingRule_1
    from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_common_codegen_schema_metadata_naming_rule_1 import AIigdCommonCodegenSchemaMetadataNamingRule_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_common_codegen_name_convention_property_schema_metadata_naming_1 import AIigdCommonCodegenNameConventionPropertySchemaMetadataNaming_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.common.naming.aiig_common_codegen_name_convention_property_schema_metadata_naming_1 import AIigCommonCodegenNameConventionPropertySchemaMetadataNaming_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigCommonCodegenNameConventionPropertySchemaMetadataNaming_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='generators/code/common/src/product/jsondefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.jsondef.schema.json#/$defs/CommonCodegenNameConvention/properties/SchemaMetadataNaming#synthetic:synthetic_property_type', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='generators/code/common/src/product/yamldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.yamldef.schema.json#/$defs/CommonCodegenNameConvention/properties/SchemaMetadataNaming#synthetic:synthetic_property_type', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='', namespace_local_name='generators/code/common/src/product/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd/schema/CommonCodegenNameConvention/sequence/sequence/2#synthetic:synthetic_property_type', schema_location='')
class AIcgdCommonCodegenNameConventionPropertySchemaMetadataNaming_1(AIcTypedSmartDataObject, AIigdCommonCodegenNameConventionPropertySchemaMetadataNaming_1['AIigdCommonCodegenSchemaMetadataNamingRule_1']):
    """Generated implementation of all effective contract fields."""

    def getRuleList(self) -> AIiBoundedList[AIigdCommonCodegenSchemaMetadataNamingRule_1]:
        return self.get_OrCreateCollectionField('RuleList', False)

    def _getRaw_RuleList(self) -> AIiBoundedList[AIigdCommonCodegenSchemaMetadataNamingRule_1]:
        return self.get_RawField('RuleList')

    def _isPresent_RuleList(self) -> bool:
        return self.isPresent_Field('RuleList')

    def _unset_RuleList(self) -> None:
        self.unset_Field('RuleList')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdCommonCodegenNameConventionPropertySchemaMetadataNaming_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigCommonCodegenNameConventionPropertySchemaMetadataNaming_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getRuleList(self) -> AIiBoundedList[AIigCommonCodegenSchemaMetadataNamingRule_1]:
            """Return a non-mutating read-only view of RuleList."""
            return self._getReadOnlyCollectionField('RuleList', False)
