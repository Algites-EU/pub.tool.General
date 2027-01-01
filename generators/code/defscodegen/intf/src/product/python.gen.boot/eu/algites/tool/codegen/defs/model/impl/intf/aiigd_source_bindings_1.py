"""Generated mutable contract for AIigSourceBindings_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_source_binding_group_1 import AIigdSourceBindingGroup_1
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.defs.model.aiig_source_bindings_1 import AIigSourceBindings_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject

TSourceBindingGroupListItem = TypeVar('TSourceBindingGroupListItem', bound='AIigdSourceBindingGroup_1')


@AIcdDataObject(title='', description='Ordered source binding groups by technology. Corresponds to JSON/YAML SourceBindings sequence.', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBindings', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBindings', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='SourceBindings')
class AIigdSourceBindings_1(AIigSourceBindings_1, AIiTypedSmartDataObject, Generic[TSourceBindingGroupListItem], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigSourceBindings_1, '__field_labels__', {}),
        'SourceBindingGroupList': AIaFieldLabel(label='Source binding group list', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def getSourceBindingGroupList(self) -> AIiBoundedList[TSourceBindingGroupListItem]: ...

    @abstractmethod
    def _getRaw_SourceBindingGroupList(self) -> AIiBoundedList[TSourceBindingGroupListItem]: ...

    @abstractmethod
    def _isPresent_SourceBindingGroupList(self) -> bool: ...

    @abstractmethod
    def _unset_SourceBindingGroupList(self) -> None: ...
