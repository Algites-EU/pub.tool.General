"""Generated mutable contract for AIigSdoCodegenNameConventionsTypePropertyNameConventions_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList
    from eu.algites.tool.codegen.sdo.naming.aiig_sdo_codegen_name_convention_1 import AIigSdoCodegenNameConvention_1
    from eu.algites.tool.codegen.sdo.naming.impl.intf.aiigd_sdo_codegen_name_convention_1 import AIigdSdoCodegenNameConvention_1
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.sdo.naming.aiig_sdo_codegen_name_conventions_type_property_name_conventions_1 import AIigSdoCodegenNameConventionsTypePropertyNameConventions_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject

TNameConventionListItem = TypeVar('TNameConventionListItem', bound='AIigdSdoCodegenNameConvention_1')


@AIcdDataObject(title='', description='SdoCodegenNameConventionsTypePropertyNameConventions', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='', namespace_local_name='generators/code/sdocodegen/intf/src/product/xmldefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.xsd/schema/SdoCodegenNameConventionsType/complexContent/extension/sequence/sequence/0/sequence/sequence/0#synthetic:synthetic_property_type', schema_location='')
class AIigdSdoCodegenNameConventionsTypePropertyNameConventions_1(AIigSdoCodegenNameConventionsTypePropertyNameConventions_1, AIiTypedSmartDataObject, Generic[TNameConventionListItem], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigSdoCodegenNameConventionsTypePropertyNameConventions_1, '__field_labels__', {}),
        'NameConventionList': AIaFieldLabel(label='Name convention list', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def getNameConventionList(self) -> AIiMultiMappedList[TNameConventionListItem]: ...

    @abstractmethod
    def _getRaw_NameConventionList(self) -> AIiMultiMappedList[TNameConventionListItem]: ...

    @abstractmethod
    def _isPresent_NameConventionList(self) -> bool: ...

    @abstractmethod
    def _unset_NameConventionList(self) -> None: ...
