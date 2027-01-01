"""Generated mutable contract for AIigCollectionNode_1."""
from __future__ import annotations
from typing import TypeVar, Generic
from abc import abstractmethod
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
    from eu.algites.tool.codegen.defs.model.aiig_key_definition_1 import AIigKeyDefinition_1
    from eu.algites.tool.codegen.defs.model.aiig_structure_1 import AIigStructure_1
    from eu.algites.tool.codegen.defs.model.aiig_xml_wire_name_1 import AIigXmlWireName_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_key_definition_1 import AIigdKeyDefinition_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_structure_1 import AIigdStructure_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_xml_wire_name_1 import AIigdXmlWireName_1
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.tool.codegen.defs.model.aiig_collection_node_1 import AIigCollectionNode_1
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject

TXmlWire = TypeVar('TXmlWire', bound='AIigdXmlWireName_1')
TKeyDefinitionsListItem = TypeVar('TKeyDefinitionsListItem', bound='AIigdKeyDefinition_1')


@AIcdDataObject(title='', description='Homogeneous collection', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/CollectionNode', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.defs.model.canonical-model#/$defs/CollectionNode', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd', namespace_local_name='CollectionNode', schema_location='')
class AIigdCollectionNode_1(AIigCollectionNode_1, AIiTypedSmartDataObject, Generic[TXmlWire, TKeyDefinitionsListItem], abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigCollectionNode_1, '__field_labels__', {}),
        'Name': AIaFieldLabel(label='Name', roleCode='field.name', labels=()),
        'Item': AIaFieldLabel(label='Item', roleCode='field.name', labels=()),
        'MinItemCount': AIaFieldLabel(label='Min item count', roleCode='field.name', labels=()),
        'MaxItemCount': AIaFieldLabel(label='Max item count', roleCode='field.name', labels=()),
        'XmlWire': AIaFieldLabel(label='Xml wire', roleCode='field.name', labels=()),
        'KeyDefinitionsList': AIaFieldLabel(label='Key definitions list', roleCode='field.name', labels=()),
        'UniqueItems': AIaFieldLabel(label='Unique items', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def setName(self, a_value: str) -> None: ...

    @abstractmethod
    def _getRaw_Name(self) -> str: ...

    @abstractmethod
    def _isPresent_Name(self) -> bool: ...

    @abstractmethod
    def _unset_Name(self) -> None: ...

    @abstractmethod
    def _setEmpty_Name(self) -> None: ...

    @abstractmethod
    def _isEmpty_Name(self) -> bool: ...

    @abstractmethod
    def setItem(self, a_value: AIigdStructure_1) -> None: ...

    @abstractmethod
    def _getRaw_Item(self) -> AIigdStructure_1: ...

    @abstractmethod
    def _isPresent_Item(self) -> bool: ...

    @abstractmethod
    def _unset_Item(self) -> None: ...

    @abstractmethod
    def setMinItemCount(self, a_value: int) -> None: ...

    @abstractmethod
    def _getRaw_MinItemCount(self) -> int: ...

    @abstractmethod
    def _isPresent_MinItemCount(self) -> bool: ...

    @abstractmethod
    def _unset_MinItemCount(self) -> None: ...

    @abstractmethod
    def setMaxItemCount(self, a_value: int) -> None: ...

    @abstractmethod
    def _getRaw_MaxItemCount(self) -> int: ...

    @abstractmethod
    def _isPresent_MaxItemCount(self) -> bool: ...

    @abstractmethod
    def _unset_MaxItemCount(self) -> None: ...

    @abstractmethod
    def getXmlWire(self) -> TXmlWire: ...

    @abstractmethod
    def setXmlWire(self, a_value: TXmlWire) -> None: ...

    @abstractmethod
    def _getRaw_XmlWire(self) -> TXmlWire: ...

    @abstractmethod
    def _isPresent_XmlWire(self) -> bool: ...

    @abstractmethod
    def _unset_XmlWire(self) -> None: ...

    @abstractmethod
    def getKeyDefinitionsList(self) -> AIiBoundedList[TKeyDefinitionsListItem]: ...

    @abstractmethod
    def _getRaw_KeyDefinitionsList(self) -> AIiBoundedList[TKeyDefinitionsListItem]: ...

    @abstractmethod
    def _isPresent_KeyDefinitionsList(self) -> bool: ...

    @abstractmethod
    def _unset_KeyDefinitionsList(self) -> None: ...

    @abstractmethod
    def setUniqueItems(self, a_value: bool) -> None: ...

    @abstractmethod
    def _getRaw_UniqueItems(self) -> bool: ...

    @abstractmethod
    def _isPresent_UniqueItems(self) -> bool: ...

    @abstractmethod
    def _unset_UniqueItems(self) -> None: ...
