"""Generated SmartDataObject implementation for AIigDefsCodegenNameConventionPropertyStructureNaming_1."""
from __future__ import annotations
from eu.algites.tool.codegen.defs.naming.aiig_defs_codegen_structure_naming_rule_1 import AIigDefsCodegenStructureNamingRule_1
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList
    from eu.algites.tool.codegen.defs.naming.impl.intf.aiigd_defs_codegen_structure_naming_rule_1 import AIigdDefsCodegenStructureNamingRule_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.defs.naming.impl.intf.aiigd_defs_codegen_name_convention_property_structure_naming_1 import AIigdDefsCodegenNameConventionPropertyStructureNaming_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.naming.aiig_defs_codegen_name_convention_property_structure_naming_1 import AIigDefsCodegenNameConventionPropertyStructureNaming_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigDefsCodegenNameConventionPropertyStructureNaming_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='generators/code/defscodegen/intf/src/product/jsondefs/eu/algites/tool/codegen/defs/naming/defscodegen-naming-conventions_1.jsondef.schema.json#/$defs/DefsCodegenNameConvention/properties/StructureNaming#synthetic:synthetic_property_type', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='generators/code/defscodegen/intf/src/product/yamldefs/eu/algites/tool/codegen/defs/naming/defscodegen-naming-conventions_1.yamldef.schema.json#/$defs/DefsCodegenNameConvention/properties/StructureNaming#synthetic:synthetic_property_type', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
class AIcgdDefsCodegenNameConventionPropertyStructureNaming_1(AIcTypedSmartDataObject, AIigdDefsCodegenNameConventionPropertyStructureNaming_1['AIigdDefsCodegenStructureNamingRule_1']):
    """Generated implementation; inherited fields use parent behavior."""

    def getRuleList(self) -> AIiMultiMappedList[AIigdDefsCodegenStructureNamingRule_1]:
        return self.get_OrCreateCollectionField('RuleList', True)

    def _getRaw_RuleList(self) -> AIiMultiMappedList[AIigdDefsCodegenStructureNamingRule_1]:
        return self.get_RawField('RuleList')

    def _isPresent_RuleList(self) -> bool:
        return self.isPresent_Field('RuleList')

    def _unset_RuleList(self) -> None:
        self.unset_Field('RuleList')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdDefsCodegenNameConventionPropertyStructureNaming_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigDefsCodegenNameConventionPropertyStructureNaming_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getRuleList(self) -> AIiMultiMappedList[AIigDefsCodegenStructureNamingRule_1]:
            """Return a non-mutating read-only view of RuleList."""
            return self._getReadOnlyCollectionField('RuleList', True)
