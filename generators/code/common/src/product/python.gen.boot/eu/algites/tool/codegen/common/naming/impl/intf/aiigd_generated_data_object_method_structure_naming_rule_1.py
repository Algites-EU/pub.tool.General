"""Generated mutable contract for AIigGeneratedDataObjectMethodStructureNamingRule_1."""
from __future__ import annotations
from abc import abstractmethod
from eu.algites.tool.codegen.common.naming.aiig_generated_data_object_method_structure_naming_rule_1 import AIigGeneratedDataObjectMethodStructureNamingRule_1
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from eu.algites.tool.codegen.common.naming.aing_generated_dataobject_structure_kind_1 import AIngGeneratedDataobjectStructureKind_1
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject


@AIcdDataObject(title='', description='GeneratedDataObjectMethodStructureNamingRule', setter_inheritance_policy=AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@AIaDataObjectJsonSchema(schema_id='eu.algites.tool.codegen.common.naming.data-object-naming-conventions#/$defs/GeneratedDataObjectMethodStructureNamingRule', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectYamlSchema(schema_id='eu.algites.tool.codegen.common.naming.data-object-naming-conventions#/$defs/GeneratedDataObjectMethodStructureNamingRule', schema_version=1, schema_url='', data_source_schema_url_field='', data_source_schema_identifier_field='', data_source_schema_version_field='')
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace='https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd', namespace_local_name='GeneratedDataObjectMethodStructureNamingRule', schema_location='')
class AIigdGeneratedDataObjectMethodStructureNamingRule_1(AIigGeneratedDataObjectMethodStructureNamingRule_1, AIiTypedSmartDataObject, abstract=True):
    """Presence-aware setters, raw getters and unsetters."""
    __field_labels__ = {**getattr(AIigGeneratedDataObjectMethodStructureNamingRule_1, '__field_labels__', {}),
        'Value': AIaFieldLabel(label='Value', roleCode='field.name', labels=()),
        'StructuralRoleId': AIaFieldLabel(label='StructuralRoleId', roleCode='field.name', labels=()),
    }

    @abstractmethod
    def setValue(self, a_value: str) -> None: ...

    @abstractmethod
    def _getRaw_Value(self) -> str: ...

    @abstractmethod
    def _isPresent_Value(self) -> bool: ...

    @abstractmethod
    def _unset_Value(self) -> None: ...

    @abstractmethod
    def _setEmpty_Value(self) -> None: ...

    @abstractmethod
    def _isEmpty_Value(self) -> bool: ...

    @abstractmethod
    def setStructuralRoleId(self, a_value: AIngGeneratedDataobjectStructureKind_1) -> None: ...

    @abstractmethod
    def _getRaw_StructuralRoleId(self) -> AIngGeneratedDataobjectStructureKind_1: ...

    @abstractmethod
    def _isPresent_StructuralRoleId(self) -> bool: ...

    @abstractmethod
    def _unset_StructuralRoleId(self) -> None: ...
