"""Generated SmartDataObject implementation for AIigDataObjectNamingConventions_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.techbase.scalar.aic_uri import AIcUri
    from eu.algites.lib.naming.convention.aiig_variable_conventions_1 import AIigVariableConventions_1
    from eu.algites.lib.naming.convention.aiig_name_compositions_1 import AIigNameCompositions_1
    from eu.algites.lib.naming.convention.aiig_name_fragments_1 import AIigNameFragments_1
    from eu.algites.lib.naming.convention.impl.intf.aiigd_variable_conventions_1 import AIigdVariableConventions_1
    from eu.algites.lib.naming.convention.impl.intf.aiigd_name_compositions_1 import AIigdNameCompositions_1
    from eu.algites.lib.naming.convention.impl.intf.aiigd_name_fragments_1 import AIigdNameFragments_1
    from eu.algites.tool.codegen.common.naming.aiig_data_object_naming_conventions_property_generated_data_object_method_name_conventions_1 import AIigDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1
    from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_data_object_naming_conventions_property_generated_data_object_method_name_conventions_1 import AIigdDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_data_object_naming_conventions_1 import AIigdDataObjectNamingConventions_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.common.naming.aiig_data_object_naming_conventions_1 import AIigDataObjectNamingConventions_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigDataObjectNamingConventions_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.common.naming.data-object-naming-conventions', schema_version=1, schema_url='https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.jsondef.schema.json', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.common.naming.data-object-naming-conventions', schema_version=1, schema_url='https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.yamldef.schema.json', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd', namespace_local_name='DataObjectNamingConventions', schema_location='')
class AIcgdDataObjectNamingConventions_1(AIcTypedSmartDataObject, AIigdDataObjectNamingConventions_1['AIigdVariableConventions_1', 'AIigdNameCompositions_1', 'AIigdNameFragments_1', 'AIigdDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1']):
    """Generated implementation of all effective contract fields."""

    def getStandardConventionsFile(self) -> AIcUri:
        return self.get_EffectiveField('StandardConventionsFile')

    def setStandardConventionsFile(self, a_value: AIcUri) -> None:
        self.set_RawField('StandardConventionsFile', a_value)

    def _getRaw_StandardConventionsFile(self) -> AIcUri:
        return self.get_RawField('StandardConventionsFile')

    def _isPresent_StandardConventionsFile(self) -> bool:
        return self.isPresent_Field('StandardConventionsFile')

    def _unset_StandardConventionsFile(self) -> None:
        self.unset_Field('StandardConventionsFile')

    def _setEmpty_StandardConventionsFile(self) -> None:
        self.set_EmptyField('StandardConventionsFile')

    def _isEmpty_StandardConventionsFile(self) -> bool:
        return self.isEmpty_Field('StandardConventionsFile')

    def getVariableConventions(self) -> AIigdVariableConventions_1:
        return self.get_EffectiveField('VariableConventions')

    def setVariableConventions(self, a_value: AIigdVariableConventions_1) -> None:
        self.set_RawField('VariableConventions', a_value)

    def _getRaw_VariableConventions(self) -> AIigdVariableConventions_1:
        return self.get_RawField('VariableConventions')

    def _isPresent_VariableConventions(self) -> bool:
        return self.isPresent_Field('VariableConventions')

    def _unset_VariableConventions(self) -> None:
        self.unset_Field('VariableConventions')

    def getNameFragments(self) -> AIigdNameFragments_1:
        return self.get_EffectiveField('NameFragments')

    def setNameFragments(self, a_value: AIigdNameFragments_1) -> None:
        self.set_RawField('NameFragments', a_value)

    def _getRaw_NameFragments(self) -> AIigdNameFragments_1:
        return self.get_RawField('NameFragments')

    def _isPresent_NameFragments(self) -> bool:
        return self.isPresent_Field('NameFragments')

    def _unset_NameFragments(self) -> None:
        self.unset_Field('NameFragments')

    def getNameCompositions(self) -> AIigdNameCompositions_1:
        return self.get_EffectiveField('NameCompositions')

    def setNameCompositions(self, a_value: AIigdNameCompositions_1) -> None:
        self.set_RawField('NameCompositions', a_value)

    def _getRaw_NameCompositions(self) -> AIigdNameCompositions_1:
        return self.get_RawField('NameCompositions')

    def _isPresent_NameCompositions(self) -> bool:
        return self.isPresent_Field('NameCompositions')

    def _unset_NameCompositions(self) -> None:
        self.unset_Field('NameCompositions')

    def getGeneratedDataObjectMethodNameConventions(self) -> AIigdDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1:
        return self.get_EffectiveField('GeneratedDataObjectMethodNameConventions')

    def setGeneratedDataObjectMethodNameConventions(self, a_value: AIigdDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1) -> None:
        self.set_RawField('GeneratedDataObjectMethodNameConventions', a_value)

    def _getRaw_GeneratedDataObjectMethodNameConventions(self) -> AIigdDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1:
        return self.get_RawField('GeneratedDataObjectMethodNameConventions')

    def _isPresent_GeneratedDataObjectMethodNameConventions(self) -> bool:
        return self.isPresent_Field('GeneratedDataObjectMethodNameConventions')

    def _unset_GeneratedDataObjectMethodNameConventions(self) -> None:
        self.unset_Field('GeneratedDataObjectMethodNameConventions')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdDataObjectNamingConventions_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigDataObjectNamingConventions_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getStandardConventionsFile(self) -> AIcUri:
            """Return a non-mutating read-only view of StandardConventionsFile."""
            return self._getReadOnlyEffectiveField('StandardConventionsFile')

        def getVariableConventions(self) -> AIigVariableConventions_1:
            """Return a non-mutating read-only view of VariableConventions."""
            return self._getReadOnlyEffectiveField('VariableConventions')

        def getNameFragments(self) -> AIigNameFragments_1:
            """Return a non-mutating read-only view of NameFragments."""
            return self._getReadOnlyEffectiveField('NameFragments')

        def getNameCompositions(self) -> AIigNameCompositions_1:
            """Return a non-mutating read-only view of NameCompositions."""
            return self._getReadOnlyEffectiveField('NameCompositions')

        def getGeneratedDataObjectMethodNameConventions(self) -> AIigDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1:
            """Return a non-mutating read-only view of GeneratedDataObjectMethodNameConventions."""
            return self._getReadOnlyEffectiveField('GeneratedDataObjectMethodNameConventions')
