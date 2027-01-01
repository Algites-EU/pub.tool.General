"""Standard tests of the generated canonical model's public contract."""
from eu.algites.lib.common.techbase.annotation.ais_annotation_registry import AIsAnnotationRegistry
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.smartdataobject.aii_smart_data_object import AIiSmartDataObject
from eu.algites.tool.codegen.defs.model.aiig_source_binding_group_1 import AIigSourceBindingGroup_1
from eu.algites.tool.codegen.defs.model.aing_source_input_kind_1 import AIngSourceInputKind_1
from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_source_binding_group_1 import AIigdSourceBindingGroup_1
from eu.algites.tool.codegen.defs.model.impl.aicgd_source_binding_group_1 import AIcgdSourceBindingGroup_1


def test_group_lifecycle():
    value = AIcgdSourceBindingGroup_1()
    assert not value._isPresent_InputKind()
    value.setInputKind(AIngSourceInputKind_1.JSONDEFS)
    assert value._isPresent_InputKind()
    assert value.getInputKind() == AIngSourceInputKind_1.JSONDEFS
    value._unset_InputKind()
    assert not value._isPresent_InputKind()


def test_unified_read_and_mutable_contracts():
    assert issubclass(AIigdSourceBindingGroup_1, AIigSourceBindingGroup_1)
    assert issubclass(AIigdSourceBindingGroup_1, AIiSmartDataObject)
    assert issubclass(AIcgdSourceBindingGroup_1, AIigdSourceBindingGroup_1)
    for name in (AIcdDataObject, AIaDataObjectJsonSchema, AIaDataObjectYamlSchema, AIaDataObjectXmlSchema):
        assert AIsAnnotationRegistry.isDeclaredAnnotationPresent(AIigSourceBindingGroup_1, name)


def test_canonical_model_and_element_contracts():
    from eu.algites.tool.codegen.defs.model.aiig_canonical_model_1 import AIigCanonicalModel_1
    from eu.algites.tool.codegen.defs.model.impl.intf.aiigd_canonical_model_1 import AIigdCanonicalModel_1
    from eu.algites.tool.codegen.defs.model.impl.aicgd_canonical_model_1 import AIcgdCanonicalModel_1
    from eu.algites.tool.codegen.defs.model.aiig_element_1 import AIigElement_1
    assert issubclass(AIigdCanonicalModel_1, AIigCanonicalModel_1)
    assert issubclass(AIcgdCanonicalModel_1, AIigdCanonicalModel_1)
    for name in (AIaDataObjectJsonSchema, AIaDataObjectYamlSchema, AIaDataObjectXmlSchema):
        assert AIsAnnotationRegistry.isDeclaredAnnotationPresent(AIigElement_1, name)
    assert callable(AIcgdCanonicalModel_1().getTypesList)
