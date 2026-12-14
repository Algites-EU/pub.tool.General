"""Regression tests for independent JSONDEFS/YAMLDEFS metadata."""
import importlib
from explicit_sdo_fixture import configured_service


def test_json_and_yaml_metadata_are_independent(tmp_path, monkeypatch):
    locPackage = tmp_path / 'independent_format_metadata_fixture'
    locPackage.mkdir()
    (locPackage / '__init__.py').touch()
    (locPackage / 'aiig_independent_format_metadata_1.py').write_text("""from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.jsondefs.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.yamldefs.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
@AIcdDataObject()
@AIaDataObjectJsonSchema(schema_id='json-identity', schema_version=2, schema_url='https://example.org/json-schema')
@AIaDataObjectYamlSchema(schema_id='yaml-identity', schema_version=5, schema_url='https://example.org/yaml-schema')
class AIigIndependentFormatMetadata_1(AIiDataObject):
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
        assert vars(locType)['__json_schema__'] == vars(locRead)['__json_schema__']
        assert vars(locType)['__yaml_schema__'] == vars(locRead)['__yaml_schema__']
