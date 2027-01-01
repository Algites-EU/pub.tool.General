"""Generated mutable contract for AIigSdocodegenNamingConventionsPropertyNameConventions_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList
    from eu.algites.tool.codegen.sdo.naming.aiig_sdo_codegen_name_convention_1 import AIigSdoCodegenNameConvention_1
    from eu.algites.tool.codegen.sdo.naming.impl.intf.aiigd_sdo_codegen_name_convention_1 import AIigdSdoCodegenNameConvention_1
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.sdo.naming.aiig_sdocodegen_naming_conventions_property_name_conventions_1 import AIigSdocodegenNamingConventionsPropertyNameConventions_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject

TNameConventionListItem = TypeVar('TNameConventionListItem', bound='AIigdSdoCodegenNameConvention_1')


@AIcdDataObject(title='', description='SdocodegenNamingConventionsPropertyNameConventions', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='generators/code/sdocodegen/intf/src/product/jsondefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.jsondef.schema.json#/properties/SdoCodegenNameConventions/properties/NameConventions#synthetic:synthetic_property_type', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='generators/code/sdocodegen/intf/src/product/yamldefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.yamldef.schema.json#/properties/SdoCodegenNameConventions/properties/NameConventions#synthetic:synthetic_property_type', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
class AIigdSdocodegenNamingConventionsPropertyNameConventions_1(AIigSdocodegenNamingConventionsPropertyNameConventions_1, AIiTypedSmartDataObject, Generic[TNameConventionListItem], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigSdocodegenNamingConventionsPropertyNameConventions_1, '__field_labels__', {}),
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
