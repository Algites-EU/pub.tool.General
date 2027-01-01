"""Generated SmartDataObject implementation for AIigEnum_1."""
from __future__ import annotations
from eu.algites.tool.codegen.defs.model.aiig_enum_value_1 import AIigEnumValue_1
from eu.algites.tool.codegen.defs.model.aing_resolution_terminal_type_node_kind_1 import AIngResolutionTerminalTypeNodeKind_1
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_enum_value_1 import AIigdEnumValue_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_enum_1 import AIigdEnum_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.model.aiig_enum_1 import AIigEnum_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigEnum_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Enum', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Enum', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
class AIcgdEnum_1(AIcTypedSmartDataObject, AIigdEnum_1['AIigdEnumValue_1']):
    """Generated implementation; inherited fields use parent behavior."""

    def getBaseScalarType(self) -> AIngResolutionTerminalTypeNodeKind_1:
        return self.get_EffectiveField('BaseScalarType')

    def setBaseScalarType(self, a_value: object) -> None:
        self.set_RawField('BaseScalarType', a_value)

    def _getRaw_BaseScalarType(self) -> object:
        return self.get_RawField('BaseScalarType')

    def _isPresent_BaseScalarType(self) -> bool:
        return self.isPresent_Field('BaseScalarType')

    def _unset_BaseScalarType(self) -> None:
        self.unset_Field('BaseScalarType')

    def getValuesList(self) -> AIiBoundedList[AIigdEnumValue_1]:
        return self.get_OrCreateCollectionField('ValuesList', False)

    def _getRaw_ValuesList(self) -> AIiBoundedList[AIigdEnumValue_1]:
        return self.get_RawField('ValuesList')

    def _isPresent_ValuesList(self) -> bool:
        return self.isPresent_Field('ValuesList')

    def _unset_ValuesList(self) -> None:
        self.unset_Field('ValuesList')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdEnum_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigEnum_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getBaseScalarType(self) -> AIngResolutionTerminalTypeNodeKind_1:
            """Return a non-mutating read-only view of BaseScalarType."""
            return self._getReadOnlyEffectiveField('BaseScalarType')

        def getValuesList(self) -> AIiBoundedList[AIigEnumValue_1]:
            """Return a non-mutating read-only view of ValuesList."""
            return self._getReadOnlyCollectionField('ValuesList', False)
