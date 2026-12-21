"""One read-only contract can expose independent XML, JSON and YAML identities."""
import shutil
import subprocess
import pytest
from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import _existing_contracts
from eu.algites.tool.codegen.defs.impl.cli._class_contracts import read_class_contracts
from eu.algites.tool.codegen.defs.impl.standard.canonical_identity_index import SchemaIdentityKey, TypeIdentityKey

JSON = 'https://example.org/jsondefs/sample_2.jsondef.schema.json'
YAML = 'https://example.org/yamldefs/sample_18.yamldef.schema.json'
XML = '{urn:xml:other}Sample'
IDENTITIES = frozenset((JSON, YAML, XML))
KEY = TypeIdentityKey(SchemaIdentityKey('public', ('domain',), 'sample', '2'), ('Outer',), 'Sample')
JAVA_IDENTITY = '@AIaDataObject(schemaPathPrefix="public", schemaPathComponents={"domain"}, schemaName="sample", schemaIdentityVersion="2", typePathComponents={"Outer"}, typeName="Sample")\n'
PY_IDENTITY = '@AIcdDataObject(schema_path_prefix="public", schema_path_components=("domain",), schema_name="sample", schema_identity_version="2", type_path_components=("Outer",), type_name="Sample")\n'
JAVA_META = f'''@AIaDataObjectJsonSchema(schemaId="urn:json:id", schemaVersion=2, schemaUrl="{JSON}")
@AIaDataObjectYamlSchema(schemaId="urn:yaml:id", schemaVersion=18, schemaUrl="{YAML}")
@AIaDataObjectXmlSchema(definitionKind=Kind.TYPE, namespace="urn:xml:other", namespaceLocalName="Sample")
'''


def test_source_contract_unifies_all_three_identities(tmp_path):
    java = tmp_path / 'src/product/java.gen/demo'
    python = tmp_path / 'src/product/python.gen/demo'
    java.mkdir(parents=True)
    python.mkdir(parents=True)
    (java / 'Sample.java').write_text('package demo;\n' + JAVA_IDENTITY + JAVA_META + 'public interface Sample {}\n')
    (python / 'sample.py').write_text((PY_IDENTITY + '@AIaDataObjectJsonSchema(schema_id="urn:json:id", schema_url="' +
                                       f'{JSON}' +
                                       '")\n@AIaDataObjectYamlSchema(schema_id="urn:yaml:id", schema_url="' +
                                       f'{YAML}' +
                                       '")\n@AIaDataObjectXmlSchema(definition_kind=Kind.TYPE, namespace="urn:xml:other", namespace_local_name="Sample")\nclass Sample:\n    pass\n'))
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
        (java / (name + '.java')).write_text('package demo;\n' + JAVA_IDENTITY + JAVA_META + f'public interface {name} {{}}\n')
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
@interface AIaDataObject { String schemaPathPrefix(); String[] schemaPathComponents(); String schemaName();
    String schemaIdentityVersion(); String[] typePathComponents(); String typeName(); }
@Retention(RetentionPolicy.RUNTIME)
@interface AIaDataObjectJsonSchema { String schemaId(); int schemaVersion(); String schemaUrl(); }
@Retention(RetentionPolicy.RUNTIME)
@interface AIaDataObjectYamlSchema { String schemaId(); int schemaVersion(); String schemaUrl(); }
enum Kind { TYPE, ELEMENT }
@Retention(RetentionPolicy.RUNTIME)
@interface AIaDataObjectXmlSchema { Kind definitionKind(); String namespace(); String namespaceLocalName(); }
@AIaDataObject(schemaPathPrefix="public", schemaPathComponents={"domain"}, schemaName="sample",
    schemaIdentityVersion="2", typePathComponents={"Outer"}, typeName="Sample")
''' + JAVA_META + 'public interface Sample {}\n')
    subprocess.run([javac, '-d', str(tmp_path), str(source)], check=True, capture_output=True, text=True)
    from eu.algites.tool.codegen.defs.impl.standard.canonical_identity_index import SchemaIdentityKey, TypeIdentityKey
    contracts = read_class_contracts(tmp_path / 'Sample.class')
    assert {contract.source_alias for contract in contracts} == IDENTITIES
    assert {contract.identity for contract in contracts} == {
        TypeIdentityKey(SchemaIdentityKey('public', ('domain',), 'sample', '2'), ('Outer',), 'Sample')}
    assert set(_existing_contracts((tmp_path,), IDENTITIES)) == IDENTITIES


def test_element_and_type_contract_index_are_distinct(tmp_path):
    java = tmp_path / 'src/product/java.gen/demo'
    python = tmp_path / 'src/product/python.gen/demo'
    java.mkdir(parents=True)
    python.mkdir(parents=True)
    for kind in ('TYPE', 'ELEMENT'):
        name = 'Sample' + kind.title()
        (java / (name + '.java')).write_text(
            'package demo;\n' + f'@AIaDataObject(schemaName="sample", schemaIdentityVersion="2", typeName="{name}")\n' + f'@AIaDataObjectXmlSchema(definitionKind=Kind.{kind}, '
            'namespace="urn:xml:other", namespaceLocalName="Sample")\n'
            + f'public interface {name} {{}}')
        (python / (name.lower() + '.py')).write_text(
            (f'@AIcdDataObject(schema_name="sample", schema_identity_version="2", type_name="{name}")\n' + '@AIaDataObjectXmlSchema(definition_kind=Kind.' +
             f'{kind}' +
             ', namespace="urn:xml:other", namespace_local_name="Sample")\nclass ' +
             f'{name}' +
             ':\n    pass\n'))
    element = 'xml:element:' + XML
    resolved = _existing_contracts((tmp_path,), frozenset((XML, element)))
    assert resolved[XML]['java'] == 'demo.SampleType'
    assert resolved[element]['java'] == 'demo.SampleElement'
    assert resolved[element]['python_type'] == 'SampleElement'


def test_external_nominal_enum_source_index(tmp_path):
    identities = {TypeIdentityKey(SchemaIdentityKey(None, (), name, '1'), (), 'Strategy')
                  for name in ('json', 'yaml', 'xml')}
    java = tmp_path / 'java.gen.boot' / 'custom/vendor/Strategy.java'
    python = tmp_path / 'python.gen.boot' / 'custom/vendor/strategy.py'
    for file in (java, python):
        file.parent.mkdir(parents=True)
    java.write_text('package custom.vendor;\n' + ''.join(
        f'@AIaDataObject(schemaName="{name}", schemaIdentityVersion="1", typeName="Strategy")\n'
        for name in ('json', 'yaml', 'xml')) + 'public enum Strategy { APPEND }')
    python.write_text('from enum import Enum as Choice\nclass Constants:\n    pass\n'
        'class Strategy(str, Choice, metaclass=CustomMeta):\n'
        '    __data_object__ = AIcdDataObject(schema_name="json", schema_identity_version="1", type_name="Strategy")\n'
        '    __equivalent_data_objects__ = (AIcdDataObject(schema_name="yaml", schema_identity_version="1", type_name="Strategy"), '
        'AIcdDataObject(schema_name="xml", schema_identity_version="1", type_name="Strategy"))\n'
        '    APPEND = "append"\n')
    found = _existing_contracts((tmp_path,), frozenset(identities))
    assert set(found) == identities
    assert all(symbol == {'java': 'custom.vendor.Strategy', 'python_type': 'Strategy',
                          'python_module': 'custom.vendor.strategy', 'identity': key}
               for key, symbol in found.items())


def test_external_custom_wheel_and_framework_role(tmp_path):
    package = tmp_path / 'site-packages' / 'vendor' / 'smartdataobject'
    package.mkdir(parents=True)
    metadata = PY_IDENTITY + f'@AIaDataObjectJsonSchema(schema_id="demo", schema_url="{JSON}")\n'
    (package / 'unusual_module.py').write_text(
        'from vendor.smartdataobject.business import Parent\n' + metadata
        + 'class Whatever(Parent):\n    def setExample(self): ...\n')
    (package / 'writer.py').write_text(
        'from vendor.smartdataobject.unusual_module import Whatever\n'
        'from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject as Writable\n'
        + metadata + 'class NotAReadContract(Whatever, Writable):\n    pass\n')
    (package / 'implementation.py').write_text(
        'from vendor.smartdataobject.writer import NotAReadContract\n'
        'from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding as Binding\n'
        '@Binding(readContracts=(Whatever,))\n' + metadata
        + 'class Implementation(NotAReadContract):\n    pass\n')
    found = _existing_contracts((tmp_path,), frozenset({JSON}))
    assert found[JSON] == {'python_type': 'Whatever',
                          'python_module': 'vendor.smartdataobject.unusual_module', 'identity': KEY}


def test_java_generic_mutable_contract_excluded_without_method_name_heuristic(tmp_path):
    java = tmp_path / 'java.gen' / 'demo'
    java.mkdir(parents=True)
    (java / 'Read.java').write_text('package demo;\n' + JAVA_IDENTITY + JAVA_META
        + 'public interface Read<T extends Object> { void setBusinessOperation(); }')
    (java / 'Writer.java').write_text('package demo;\n' + JAVA_IDENTITY + JAVA_META
        + 'public interface Writer<T extends Object> extends Read<T>, '
        + 'eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject {}')
    found = _existing_contracts((tmp_path,), IDENTITIES)
    assert all(value['java'] == 'demo.Read' for value in found.values())


def test_compiled_framework_role_not_setter_name(tmp_path):
    javac = shutil.which('javac')
    if not javac:
        pytest.skip('JDK required to produce a binary contract fixture')
    sources = {
        'eu/algites/lib/data/smartdataobject/AIiTypedSmartDataObject.java':
            'package eu.algites.lib.data.smartdataobject; public interface AIiTypedSmartDataObject {}',
        'demo/Read.java': 'package demo; import java.lang.annotation.*;\n'
            '@Retention(RetentionPolicy.RUNTIME) @interface AIaDataObjectJsonSchema '
            '{ String schemaId(); String schemaUrl(); }\n'
            '@Retention(RetentionPolicy.RUNTIME) @interface AIaDataObject { String schemaPathPrefix(); String[] schemaPathComponents(); String schemaName(); String schemaIdentityVersion(); String[] typePathComponents(); String typeName(); }\n'
            + JAVA_IDENTITY + f'@AIaDataObjectJsonSchema(schemaId="demo", schemaUrl="{JSON}")\n'
            'public interface Read { void setBusinessOperation(); }',
        'demo/Writer.java': 'package demo;\n' + JAVA_IDENTITY +
            f'@AIaDataObjectJsonSchema(schemaId="demo", schemaUrl="{JSON}")\n'
            'public interface Writer extends Read, eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject {}',
    }
    paths = []
    for name, content in sources.items():
        path = tmp_path / 'sources' / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(content)
        paths.append(str(path))
    binary = tmp_path / 'binary'
    binary.mkdir()
    subprocess.run([javac, '-d', str(binary), *paths], check=True, capture_output=True, text=True)
    assert read_class_contracts(binary / 'demo' / 'Read.class') == ((JSON, None, 'demo.Read', frozenset()),)
    assert read_class_contracts(binary / 'demo' / 'Writer.class') == ()
    assert _existing_contracts((binary,), frozenset({JSON})) == {JSON: {'java': 'demo.Read', 'identity': KEY}}


def test_structured_contract_pairs_distinct_source_aliases(tmp_path):
    from eu.algites.tool.codegen.defs.impl.standard.canonical_identity_index import (
        SchemaIdentityKey, TypeIdentityKey)
    java = tmp_path / 'java.gen' / 'demo'
    python = tmp_path / 'python.gen' / 'demo'
    java.mkdir(parents=True)
    python.mkdir(parents=True)
    (java / 'Read.java').write_text('package demo;\n'
        '@AIaDataObject(description="Contract (read-only)", schemaPathPrefix="public", schemaPathComponents={"domain","sub"}, '
        'schemaName="Schema", schemaIdentityVersion="2", typePathComponents={"Outer"}, typeName="Read")\n'
        f'@AIaDataObjectJsonSchema(schemaId="demo", schemaUrl="{JSON}")\n'
        'public interface Read {}\n')
    (python / 'read.py').write_text('class Read:\n'
        '    __data_object__ = AIcdDataObject(schema_path_prefix="public", schema_path_components=("domain","sub"), '
        'schema_name="Schema", schema_identity_version="2", type_path_components=("Outer",), type_name="Read")\n'
        f'    __yaml_schema__ = AIaDataObjectYamlSchema(schema_id="demo", schema_url="{YAML}")\n')
    key = TypeIdentityKey(SchemaIdentityKey('public', ('domain', 'sub'), 'Schema', '2'), ('Outer',), 'Read')
    result = _existing_contracts((tmp_path,), frozenset({JSON, YAML, key}))
    assert all(value == {'identity': key, 'java': 'demo.Read', 'python_module': 'demo.read',
                         'python_type': 'Read'} for value in result.values())
    assert set(result) == {JSON, YAML, key}
    # Different canonical identity must not be hidden by the same source alias.
    (python / 'other.py').write_text((python / 'read.py').read_text()
        .replace('schema_identity_version="2"', 'schema_identity_version="3"'))
    with pytest.raises(ValueError):
        _existing_contracts((tmp_path,), frozenset({YAML}))
    assert _existing_contracts((tmp_path,), frozenset({key}))[key]['java'] == 'demo.Read'

    # Explicit prefix-independent lookup preserves all other identity fields.
    (python / 'private.py').write_text((python / 'read.py').read_text()
        .replace('schema_path_prefix="public"', 'schema_path_prefix="private"'))
    matches = _existing_contracts((tmp_path,), frozenset({key}), ignore_schema_path_prefix=True)
    assert len(matches) == 2
    assert {candidate.schema_identity.schema_path_prefix for candidate in matches} == {'public', 'private'}
    assert all(candidate.schema_identity.schema_version == '2' for candidate in matches)


def test_selected_contract_finalization_preserves_complete_identity():
    from types import SimpleNamespace
    from unittest.mock import patch
    from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import _finalize_selected_contracts
    from eu.algites.tool.codegen.defs.impl.standard.canonical_identity_index import SchemaIdentityKey, TypeIdentityKey

    identity = TypeIdentityKey(SchemaIdentityKey('public', ('domain', 'sub'), 'Schema', '2'),
                               ('Outer',), 'Read')
    alias = 'https://example.org/consumer-alias'
    node = SimpleNamespace(identity='producer-local-handle', structure=object(),
                           source_bindings={'jsondefs': (SimpleNamespace(schema_id='urn:original'),)})
    compiled = SimpleNamespace(identity_keys={node.identity: identity})
    pending = {'java': 'AIxPendingContract', 'python_type': 'AIxPendingContract',
               'python_module': 'aix_pending_contract'}
    registry = SimpleNamespace(pending=pending, matches=lambda key, candidate: key == alias and candidate is node)
    compositions = {language: {'common_interface': 'interface', 'common_interface_file': 'file'}
                    for language in ('java', 'python')}
    batches = [(language, None, compiled, [node], {}) for language in ('java', 'python')]
    external = {alias: dict(pending)}
    existing = {alias: {'java': 'other.Existing', 'python_type': 'Existing',
                        'python_module': 'other.existing', 'identity': identity}}
    manifest = {'output_compositions': compositions}
    producer = (None, manifest, None, 'demo', (), {}, external, {}, batches)
    consumer = (None, manifest, None, 'other', (), {}, existing, {}, [])
    plans = {(0, language): {} for language in ('java', 'python')}
    with patch('eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli._names',
               return_value={node.identity: ('Read', 'read')}):
        _finalize_selected_contracts([producer, consumer], plans, registry)
    assert external[alias] == {'java': 'demo.Read', 'python_type': 'Read',
                               'python_module': 'demo.read', 'identity': identity}
    assert external[alias]['identity'] is identity
    assert existing[alias]['java'] == 'other.Existing'


def test_enum_index_uses_structured_metadata_not_documentation(tmp_path):
    from eu.algites.tool.codegen.defs.impl.standard.canonical_identity_index import SchemaIdentityKey, TypeIdentityKey
    java = tmp_path / 'java.gen' / 'demo'
    python = tmp_path / 'python.gen' / 'demo'
    java.mkdir(parents=True)
    python.mkdir(parents=True)
    (java / 'Choice.java').write_text('package demo;\n'
        '/** Canonical identity: misleading; version: 9. */\n'
        '@AIaDataObject(schemaName="Schema", schemaIdentityVersion="2", typeName="Choice")\n'
        'public enum Choice { FIRST }\n')
    (python / 'choice.py').write_text('from enum import Enum\nclass Choice(Enum):\n'
        '    """Canonical identity: misleading; version: 9."""\n'
        '    __data_object__ = AIcdDataObject(schema_name="Schema", schema_identity_version="2", type_name="Choice")\n'
        '    FIRST = "first"\n')
    key = TypeIdentityKey(SchemaIdentityKey(None, (), 'Schema', '2'), (), 'Choice')
    assert _existing_contracts((tmp_path,), frozenset({key, 'misleading'})) == {
        key: {'identity': key, 'java': 'demo.Choice', 'python_module': 'demo.choice', 'python_type': 'Choice'}}


def test_compiled_enum_restores_all_structured_identities(tmp_path):
    javac = shutil.which('javac')
    if not javac:
        pytest.skip('JDK required to produce a binary enum fixture')
    source = tmp_path / 'Status.java'
    source.write_text('''import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(AIaDataObjects.class)
@interface AIaDataObject { String schemaName(); String schemaIdentityVersion(); String typeName(); }
@Retention(RetentionPolicy.RUNTIME)
@interface AIaDataObjects { AIaDataObject[] value(); }
@AIaDataObject(schemaName="json", schemaIdentityVersion="2", typeName="Status")
@AIaDataObject(schemaName="xml", schemaIdentityVersion="2", typeName="Status")
@AIaDataObject(schemaName="yaml", schemaIdentityVersion="2", typeName="Status")
public enum Status { READY }
''')
    subprocess.run([javac, '-d', str(tmp_path), str(source)], check=True, capture_output=True, text=True)
    expected = {TypeIdentityKey(SchemaIdentityKey(None, (), name, '2'), (), 'Status')
                for name in ('json', 'xml', 'yaml')}
    contracts = read_class_contracts(tmp_path / 'Status.class')
    assert {contract.identity for contract in contracts} == expected
    assert {contract.symbol for contract in contracts} == {'Status'}
    assert set(_existing_contracts((tmp_path,), frozenset(expected))) == expected
