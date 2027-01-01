"""Generated SmartDataObject implementation for AIigSourceBindingGroup_1."""
from __future__ import annotations
from eu.algites.tool.codegen.defs.model.aiig_source_binding_1 import AIigSourceBinding_1
from eu.algites.tool.codegen.defs.model.aing_source_input_kind_1 import AIngSourceInputKind_1
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_source_binding_1 import AIigdSourceBinding_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_source_binding_group_1 import AIigdSourceBindingGroup_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_source_binding_group_1 import AIigSourceBindingGroup_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigSourceBindingGroup_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBindingGroup', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBindingGroup', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
class AIcgdSourceBindingGroup_1(AIcTypedSmartDataObject, AIigdSourceBindingGroup_1['AIigdSourceBinding_1']):
    """Generated implementation; inherited fields use parent behavior."""

    def getInputKind(self) -> AIngSourceInputKind_1:
        return self.get_EffectiveField('InputKind')

    def setInputKind(self, a_value: object) -> None:
        self.set_RawField('InputKind', a_value)

    def _getRaw_InputKind(self) -> object:
        return self.get_RawField('InputKind')

    def _isPresent_InputKind(self) -> bool:
        return self.isPresent_Field('InputKind')

    def _unset_InputKind(self) -> None:
        self.unset_Field('InputKind')

    def getBindingList(self) -> AIiBoundedList[AIigdSourceBinding_1]:
        return self.get_OrCreateCollectionField('BindingList', False)

    def _getRaw_BindingList(self) -> AIiBoundedList[AIigdSourceBinding_1]:
        return self.get_RawField('BindingList')

    def _isPresent_BindingList(self) -> bool:
        return self.isPresent_Field('BindingList')

    def _unset_BindingList(self) -> None:
        self.unset_Field('BindingList')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdSourceBindingGroup_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigSourceBindingGroup_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getInputKind(self) -> AIngSourceInputKind_1:
            """Return a non-mutating read-only view of InputKind."""
            return self._getReadOnlyEffectiveField('InputKind')

        def getBindingList(self) -> AIiBoundedList[AIigSourceBinding_1]:
            """Return a non-mutating read-only view of BindingList."""
            return self._getReadOnlyCollectionField('BindingList', False)
