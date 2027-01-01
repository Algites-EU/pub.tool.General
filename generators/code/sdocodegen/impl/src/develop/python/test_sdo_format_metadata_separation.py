"""Regression tests for independent JSONDEFS/YAMLDEFS metadata."""
from eu.algites.lib.common.techbase.annotation.ais_annotation_registry import AIsAnnotationRegistry
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
import importlib
from explicit_sdo_fixture import configured_service


def test_json_and_yaml_metadata_are_independent(tmp_path, monkeypatch):
    locPackage = tmp_path / 'independent_format_metadata_fixture'
    locPackage.mkdir()
    (locPackage / '__init__.py').touch()
    (locPackage / 'aiig_independent_format_metadata_1.py').write_text("""from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
@AIcdDataObject(schema_path_prefix='example', schema_name='independent-format', schema_identity_version='1', type_name='IndependentFormatMetadata')
@AIaDataObjectXmlSchema(namespace='urn:example', namespace_local_name='IndependentFormatMetadata', schema_location='schemas/example.xsd')
@AIaDataObjectJsonSchema(schema_id='json-identity', schema_version=2, schema_url='https://example.org/json-schema')
@AIaDataObjectYamlSchema(schema_id='yaml-identity', schema_version=5, schema_url='https://example.org/yaml-schema')
class AIigIndependentFormatMetadata_1(AIiDataObject, abstract=True):
    pass
""", encoding='utf-8')
    monkeypatch.syspath_prepend(str(tmp_path))
    locRead = importlib.import_module(locPackage.name + '.aiig_independent_format_metadata_1').AIigIndependentFormatMetadata_1
    locResult = configured_service().generate(locRead)
    assert locResult.implementation.source_definition_id == 'json-identity'
    assert locResult.implementation.source_definition_version == 2
    for locUnit in (locResult.mutable_interface, locResult.implementation):
        locTarget = tmp_path / locUnit.relative_path
        locTarget.parent.mkdir(parents=True, exist_ok=True)
        locTarget.write_text(locUnit.source, encoding='utf-8')
        locType = getattr(importlib.import_module(locUnit.module_name), locUnit.type_name)
        assert AIsAnnotationRegistry.getDeclaredAnnotation(locType, AIaDataObjectJsonSchema) == AIsAnnotationRegistry.getDeclaredAnnotation(locRead, AIaDataObjectJsonSchema)
        assert AIsAnnotationRegistry.getDeclaredAnnotation(locType, AIaDataObjectYamlSchema) == AIsAnnotationRegistry.getDeclaredAnnotation(locRead, AIaDataObjectYamlSchema)
        assert AIsAnnotationRegistry.getDeclaredAnnotation(locType, AIaDataObjectXmlSchema) == AIsAnnotationRegistry.getDeclaredAnnotation(locRead, AIaDataObjectXmlSchema)
        locMetadata = AIsAnnotationRegistry.getDeclaredAnnotation(locType, AIcdDataObject)
        assert locMetadata.schema_path_prefix == 'example'
        assert locMetadata.schema_name == ''
        assert locMetadata.type_name == ''
