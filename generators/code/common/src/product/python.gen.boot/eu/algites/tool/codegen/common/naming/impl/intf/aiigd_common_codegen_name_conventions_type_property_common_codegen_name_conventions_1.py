"""Generated mutable contract for AIigCommonCodegenNameConventionsTypePropertyCommonCodegenNameConventions_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.common.naming.aiig_common_codegen_name_conventions_type_property_name_conventions_1 import AIigCommonCodegenNameConventionsTypePropertyNameConventions_1
    from eu.algites.tool.codegen.common.naming.impl.intf.aiigd_common_codegen_name_conventions_type_property_name_conventions_1 import AIigdCommonCodegenNameConventionsTypePropertyNameConventions_1
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.common.naming.aiig_common_codegen_name_conventions_type_property_common_codegen_name_conventions_1 import AIigCommonCodegenNameConventionsTypePropertyCommonCodegenNameConventions_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject

TNameConventions = TypeVar('TNameConventions', bound='AIigdCommonCodegenNameConventionsTypePropertyNameConventions_1')


@AIcdDataObject(title='', description='CommonCodegenNameConventionsTypePropertyCommonCodegenNameConventions', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='', namespace_local_name='generators/code/common/src/product/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd/schema/CommonCodegenNameConventionsType/complexContent/extension/sequence/sequence/0#synthetic:synthetic_property_type', schema_location='')
class AIigdCommonCodegenNameConventionsTypePropertyCommonCodegenNameConventions_1(AIigCommonCodegenNameConventionsTypePropertyCommonCodegenNameConventions_1, AIiTypedSmartDataObject, Generic[TNameConventions], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigCommonCodegenNameConventionsTypePropertyCommonCodegenNameConventions_1, '__field_labels__', {}),
        'NameConventions': AIaFieldLabel(label='Name conventions', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def getNameConventions(self) -> TNameConventions: ...

    @abstractmethod
    def setNameConventions(self, a_value: TNameConventions) -> None: ...

    @abstractmethod
    def _getRaw_NameConventions(self) -> TNameConventions: ...

    @abstractmethod
    def _isPresent_NameConventions(self) -> bool: ...

    @abstractmethod
    def _unset_NameConventions(self) -> None: ...
