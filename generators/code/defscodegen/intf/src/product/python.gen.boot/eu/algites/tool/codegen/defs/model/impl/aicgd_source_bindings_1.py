"""Generated SmartDataObject implementation for AIigSourceBindings_1."""
from __future__ import annotations
from eu.algites.tool.codegen.defs.model.aiig_source_binding_group_1 import AIigSourceBindingGroup_1
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_source_binding_group_1 import AIigdSourceBindingGroup_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_source_bindings_1 import AIigdSourceBindings_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_source_bindings_1 import AIigSourceBindings_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigSourceBindings_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBindings', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBindings', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
class AIcgdSourceBindings_1(AIcTypedSmartDataObject, AIigdSourceBindings_1['AIigdSourceBindingGroup_1']):
    """Generated implementation; inherited fields use parent behavior."""

    def getSourceBindingGroupList(self) -> AIiBoundedList[AIigdSourceBindingGroup_1]:
        return self.get_OrCreateCollectionField('SourceBindingGroupList', False)

    def _getRaw_SourceBindingGroupList(self) -> AIiBoundedList[AIigdSourceBindingGroup_1]:
        return self.get_RawField('SourceBindingGroupList')

    def _isPresent_SourceBindingGroupList(self) -> bool:
        return self.isPresent_Field('SourceBindingGroupList')

    def _unset_SourceBindingGroupList(self) -> None:
        self.unset_Field('SourceBindingGroupList')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdSourceBindings_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigSourceBindings_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getSourceBindingGroupList(self) -> AIiBoundedList[AIigSourceBindingGroup_1]:
            """Return a non-mutating read-only view of SourceBindingGroupList."""
            return self._getReadOnlyCollectionField('SourceBindingGroupList', False)
