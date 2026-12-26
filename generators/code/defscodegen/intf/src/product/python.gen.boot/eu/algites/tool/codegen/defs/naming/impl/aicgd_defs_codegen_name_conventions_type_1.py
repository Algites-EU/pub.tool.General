"""Generated SmartDataObject implementation for AIigDefsCodegenNameConventionsType_1."""
from __future__ import annotations
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.techbase.scalar.aic_uri import AIcUri
    from eu.algites.lib.naming.convention.aiig_identifier_conventions_1 import AIigIdentifierConventions_1
    from eu.algites.lib.naming.convention.aiig_name_compositions_1 import AIigNameCompositions_1
    from eu.algites.lib.naming.convention.aiig_name_fragments_1 import AIigNameFragments_1
    from eu.algites.lib.naming.convention.aiig_version_conventions_1 import AIigVersionConventions_1
    from eu.algites.lib.naming.convention.impl.intf.aiigd_identifier_conventions_1 import AIigdIdentifierConventions_1
    from eu.algites.lib.naming.convention.impl.intf.aiigd_name_compositions_1 import AIigdNameCompositions_1
    from eu.algites.lib.naming.convention.impl.intf.aiigd_name_fragments_1 import AIigdNameFragments_1
    from eu.algites.lib.naming.convention.impl.intf.aiigd_version_conventions_1 import AIigdVersionConventions_1
    from eu.algites.tool.codegen.defs.naming.aiig_defs_codegen_name_conventions_type_property_defs_codegen_name_conventions_1 import AIigDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1
    from eu.algites.tool.codegen.defs.naming.impl.intf.aiigd_defs_codegen_name_conventions_type_property_defs_codegen_name_conventions_1 import AIigdDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.lib.data.dataobject.xmldefs.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.xmldefs.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.tool.codegen.defs.naming.impl.intf.aiigd_defs_codegen_name_conventions_type_1 import AIigdDefsCodegenNameConventionsType_1
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
from eu.algites.tool.codegen.defs.naming.aiig_defs_codegen_name_conventions_type_1 import AIigDefsCodegenNameConventionsType_1


@AIaSmartDataObjectImplementationBinding(readContracts=(AIigDefsCodegenNameConventionsType_1,))
@AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/naming/defscodegen-naming-conventions_1.xsd', namespace_local_name='DefsCodegenNameConventionsType', schema_location='')
class AIcgdDefsCodegenNameConventionsType_1(AIcTypedSmartDataObject, AIigdDefsCodegenNameConventionsType_1['AIigdIdentifierConventions_1', 'AIigdVersionConventions_1', 'AIigdNameFragments_1', 'AIigdNameCompositions_1', 'AIigdDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1']):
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

    def getIdentifierConventions(self) -> AIigdIdentifierConventions_1:
        return self.get_EffectiveField('IdentifierConventions')

    def setIdentifierConventions(self, a_value: AIigdIdentifierConventions_1) -> None:
        self.set_RawField('IdentifierConventions', a_value)

    def _getRaw_IdentifierConventions(self) -> AIigdIdentifierConventions_1:
        return self.get_RawField('IdentifierConventions')

    def _isPresent_IdentifierConventions(self) -> bool:
        return self.isPresent_Field('IdentifierConventions')

    def _unset_IdentifierConventions(self) -> None:
        self.unset_Field('IdentifierConventions')

    def getVersionConventions(self) -> AIigdVersionConventions_1:
        return self.get_EffectiveField('VersionConventions')

    def setVersionConventions(self, a_value: AIigdVersionConventions_1) -> None:
        self.set_RawField('VersionConventions', a_value)

    def _getRaw_VersionConventions(self) -> AIigdVersionConventions_1:
        return self.get_RawField('VersionConventions')

    def _isPresent_VersionConventions(self) -> bool:
        return self.isPresent_Field('VersionConventions')

    def _unset_VersionConventions(self) -> None:
        self.unset_Field('VersionConventions')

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

    def getDefsCodegenNameConventions(self) -> AIigdDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1:
        return self.get_EffectiveField('DefsCodegenNameConventions')

    def setDefsCodegenNameConventions(self, a_value: AIigdDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1) -> None:
        self.set_RawField('DefsCodegenNameConventions', a_value)

    def _getRaw_DefsCodegenNameConventions(self) -> AIigdDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1:
        return self.get_RawField('DefsCodegenNameConventions')

    def _isPresent_DefsCodegenNameConventions(self) -> bool:
        return self.isPresent_Field('DefsCodegenNameConventions')

    def _unset_DefsCodegenNameConventions(self) -> None:
        self.unset_Field('DefsCodegenNameConventions')

    def __init__(self, aMapping=None):
        """Initialize writable semantic fields and one stable read-only proxy."""
        super().__init__(aMapping)
        self._sdo_read_only_proxy = self.ROP(self)

    def getReadOnlyProxy(self) -> "AIcgdDefsCodegenNameConventionsType_1.ROP":
        """Return this SDO instance’s unique live read-only proxy."""
        return self._sdo_read_only_proxy

    class ROP(AIcSmartDataObjectProxy, AIigDefsCodegenNameConventionsType_1):
        """Read-only schema interface projection with stable nested SDO identity."""
        def __init__(self, aOwner):
            """Retain the parent SDO; never examine an incomplete object."""
            super().__init__(aOwner)

        def getStandardConventionsFile(self) -> AIcUri:
            """Return a non-mutating read-only view of StandardConventionsFile."""
            return self._getReadOnlyEffectiveField('StandardConventionsFile')

        def getIdentifierConventions(self) -> AIigIdentifierConventions_1:
            """Return a non-mutating read-only view of IdentifierConventions."""
            return self._getReadOnlyEffectiveField('IdentifierConventions')

        def getVersionConventions(self) -> AIigVersionConventions_1:
            """Return a non-mutating read-only view of VersionConventions."""
            return self._getReadOnlyEffectiveField('VersionConventions')

        def getNameFragments(self) -> AIigNameFragments_1:
            """Return a non-mutating read-only view of NameFragments."""
            return self._getReadOnlyEffectiveField('NameFragments')

        def getNameCompositions(self) -> AIigNameCompositions_1:
            """Return a non-mutating read-only view of NameCompositions."""
            return self._getReadOnlyEffectiveField('NameCompositions')

        def getDefsCodegenNameConventions(self) -> AIigDefsCodegenNameConventionsTypePropertyDefsCodegenNameConventions_1:
            """Return a non-mutating read-only view of DefsCodegenNameConventions."""
            return self._getReadOnlyEffectiveField('DefsCodegenNameConventions')
