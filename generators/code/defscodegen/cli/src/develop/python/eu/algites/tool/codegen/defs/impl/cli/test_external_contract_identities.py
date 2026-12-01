"""One read-only contract can expose independent XML, JSON and YAML identities."""
import shutil
import subprocess
import pytest
from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import _existing_contracts
from eu.algites.tool.codegen.defs.impl.cli._class_contracts import read_class_contracts

JSON = 'https://example.org/jsondefs/sample_2.jsondef.schema.json'
YAML = 'https://example.org/yamldefs/sample_18.yamldef.schema.json'
XML = '{urn:xml:other}Sample'
IDENTITIES = frozenset((JSON, YAML, XML))
JAVA_META = f'''@AIaDataObjectJsonSchema(schemaId="urn:json:id", schemaVersion=2, schemaUrl="{JSON}")
@AIaDataObjectYamlSchema(schemaId="urn:yaml:id", schemaVersion=18, schemaUrl="{YAML}")
@AIaDataObjectXmlSchema(definitionKind=Kind.TYPE, namespace="urn:xml:other", namespaceLocalName="Sample")
'''


def test_source_contract_unifies_all_three_identities(tmp_path):
    java = tmp_path / 'src/product/java.gen/demo'
    python = tmp_path / 'src/product/python.gen/demo'
    java.mkdir(parents=True)
    python.mkdir(parents=True)
    (java / 'Sample.java').write_text('package demo;\n' + JAVA_META + 'public interface Sample {}\n')
    (python / 'sample.py').write_text(f'''class Sample:
    __json_schema__ = AIaDataObjectJsonSchema(schema_id="urn:json:id", schema_url="{JSON}")
    __yaml_schema__ = AIaDataObjectYamlSchema(schema_id="urn:yaml:id", schema_url="{YAML}")
    __xml_schema__ = AIaDataObjectXmlSchema(definition_kind=Kind.TYPE, namespace="urn:xml:other", namespace_local_name="Sample")
''')
    resolved = _existing_contracts((tmp_path,), IDENTITIES)
    assert set(resolved) == IDENTITIES
    for binding in resolved.values():
        assert binding['java'] == 'demo.Sample'
        assert binding['python_type'] == 'Sample'
        assert binding['python_module'] == 'demo.sample'


def test_unrelated_live_contracts_remain_ambiguous(tmp_path):
    for name in ('First', 'Second'):
        java = tmp_path / name / 'src/product/java.gen/demo'
        java.mkdir(parents=True)
        (java / (name + '.java')).write_text('package demo;\n' + JAVA_META + f'public interface {name} {{}}\n')
    with pytest.raises(ValueError, match='Ambiguous existing generated contract'):
        _existing_contracts((tmp_path,), IDENTITIES)


def test_compiled_contract_exposes_all_three_identities(tmp_path):
    # The JDK is used only to create a binary input fixture for the Python reader.
    javac = shutil.which('javac')
    if not javac:
        pytest.skip('JDK required to produce a binary contract fixture')
    source = tmp_path / 'Sample.java'
    source.write_text('''import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME)
@interface AIaDataObjectJsonSchema { String schemaId(); int schemaVersion(); String schemaUrl(); }
@Retention(RetentionPolicy.RUNTIME)
@interface AIaDataObjectYamlSchema { String schemaId(); int schemaVersion(); String schemaUrl(); }
enum Kind { TYPE, ELEMENT }
@Retention(RetentionPolicy.RUNTIME)
@interface AIaDataObjectXmlSchema { Kind definitionKind(); String namespace(); String namespaceLocalName(); }
''' + JAVA_META + 'public interface Sample {}\n')
    subprocess.run([javac, '-d', str(tmp_path), str(source)], check=True, capture_output=True, text=True)
    assert {identity for identity, _, _ in read_class_contracts(tmp_path / 'Sample.class')} == IDENTITIES
    assert set(_existing_contracts((tmp_path,), IDENTITIES)) == IDENTITIES
