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
KEY = TypeIdentityKey(SchemaIdentityKey('public', ('domain',), 'sample', '2'), (), 'Sample')
JAVA_IDENTITY = '@AIaDataObject(schemaPathPrefix="public")\n'
PY_IDENTITY = '@AIcdDataObject(schema_path_prefix="public")\n'
JAVA_META = f'''@AIaDataObjectJsonSchema(schemaId="domain.sample#/$defs/Sample", schemaVersion=2, schemaUrl="{JSON}")
@AIaDataObjectYamlSchema(schemaId="domain.sample#/$defs/Sample", schemaVersion=18, schemaUrl="{YAML}")
@AIaDataObjectXmlSchema(definitionKind=Kind.TYPE, namespace="urn:xml:other", namespaceLocalName="Sample")
'''


def test_source_contract_unifies_all_three_identities(tmp_path, native_contract_resolver):
    java = tmp_path / 'src/product/java.gen/demo'
    python = tmp_path / 'src/product/python.gen/demo'
    java.mkdir(parents=True)
    python.mkdir(parents=True)
    (java / 'Sample.java').write_text('package demo;\n' + JAVA_IDENTITY + JAVA_META + 'public interface Sample {}\n')
    (python / 'sample.py').write_text((PY_IDENTITY + '@AIaDataObjectJsonSchema(schema_id="domain.sample#/$defs/Sample", schema_version=2, schema_url="' +
                                       f'{JSON}' +
                                       '")\n@AIaDataObjectYamlSchema(schema_id="domain.sample#/$defs/Sample", schema_version=18, schema_url="' +
                                       f'{YAML}' +
                                       '")\n@AIaDataObjectXmlSchema(definition_kind=Kind.TYPE, namespace="urn:xml:other", namespace_local_name="Sample")\nclass Sample:\n    pass\n'))
    resolved = _existing_contracts((tmp_path,), IDENTITIES, native_resolver=native_contract_resolver)
    assert set(resolved) == IDENTITIES
    for binding in resolved.values():
        assert binding['java'] == 'demo.Sample'
        assert binding['python_type'] == 'Sample'
        assert binding['python_module'] == 'demo.sample'


def test_unrelated_live_contracts_remain_ambiguous(tmp_path, native_contract_resolver):
    for name in ('First', 'Second'):
        java = tmp_path / name / 'src/product/java.gen/demo'
        java.mkdir(parents=True)
        (java / (name + '.java')).write_text('package demo;\n' + JAVA_IDENTITY + JAVA_META + f'public interface {name} {{}}\n')
    with pytest.raises(ValueError, match='Ambiguous existing generated contract'):
        _existing_contracts((tmp_path,), IDENTITIES, native_resolver=native_contract_resolver)


def test_compiled_contract_exposes_all_three_identities(tmp_path, native_contract_resolver):
    # The JDK is used only to create a binary input fixture for the Python reader.
    javac = shutil.which('javac')
    if not javac:
        pytest.skip('JDK required to produce a binary contract fixture')
    source = tmp_path / 'Sample.java'
    source.write_text('''package demo;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME)
@interface AIaDataObject { String schemaPathPrefix(); }
@Retention(RetentionPolicy.RUNTIME)
@interface AIaDataObjectJsonSchema { String schemaId(); int schemaVersion(); String schemaUrl(); }
@Retention(RetentionPolicy.RUNTIME)
@interface AIaDataObjectYamlSchema { String schemaId(); int schemaVersion(); String schemaUrl(); }
enum Kind { TYPE, ELEMENT }
@Retention(RetentionPolicy.RUNTIME)
@interface AIaDataObjectXmlSchema { Kind definitionKind(); String namespace(); String namespaceLocalName(); }
@AIaDataObject(schemaPathPrefix="public")
''' + JAVA_META + 'public interface Sample {}\n')
    subprocess.run([javac, '-d', str(tmp_path), str(source)], check=True, capture_output=True, text=True)
    from eu.algites.tool.codegen.defs.impl.standard.canonical_identity_index import SchemaIdentityKey, TypeIdentityKey
    contracts = read_class_contracts(tmp_path / 'demo/Sample.class', native_resolver=native_contract_resolver)
    assert {contract.source_alias for contract in contracts} == IDENTITIES
    assert {contract.identity for contract in contracts} == {
        KEY, TypeIdentityKey(SchemaIdentityKey('public', ('domain',), 'sample', '18'), (), 'Sample'),
        TypeIdentityKey(SchemaIdentityKey(None, ('xml',), 'other'), (), 'Sample')}
    assert set(_existing_contracts((tmp_path,), IDENTITIES, native_resolver=native_contract_resolver)) == IDENTITIES


def test_element_and_type_contract_index_are_distinct(tmp_path, native_contract_resolver):
    java = tmp_path / 'src/product/java.gen/demo'
    python = tmp_path / 'src/product/python.gen/demo'
    java.mkdir(parents=True)
    python.mkdir(parents=True)
    for kind in ('TYPE', 'ELEMENT'):
        name = 'Sample' + kind.title()
        (java / (name + '.java')).write_text(
            'package demo;\n' + f'@AIaDataObjectXmlSchema(definitionKind=Kind.{kind}, '
            'namespace="urn:xml:other", namespaceLocalName="Sample")\n'
            + f'public interface {name} {{}}')
        (python / (name.lower() + '.py')).write_text(
            ('@AIaDataObjectXmlSchema(definition_kind=Kind.' +
             f'{kind}' +
             ', namespace="urn:xml:other", namespace_local_name="Sample")\nclass ' +
             f'{name}' +
             ':\n    pass\n'))
    element = 'xml:element:' + XML
    resolved = _existing_contracts((tmp_path,), frozenset((XML, element)), native_resolver=native_contract_resolver)
    assert resolved[XML]['java'] == 'demo.SampleType'
    assert resolved[element]['java'] == 'demo.SampleElement'
    assert resolved[element]['python_type'] == 'SampleElement'


def test_external_nominal_enum_source_index(tmp_path, native_contract_resolver):
    identities = {TypeIdentityKey(SchemaIdentityKey(None, ('custom', 'vendor'), 'strategy', '1'), (), 'Strategy')}
    java = tmp_path / 'java.gen.boot' / 'custom/vendor/AIngStrategy_1.java'
    python = tmp_path / 'python.gen.boot' / 'custom/vendor/aing_strategy_1.py'
    for file in (java, python):
        file.parent.mkdir(parents=True)
    java.write_text('package custom.vendor;\npublic enum AIngStrategy_1 { APPEND }')
    python.write_text('from enum import Enum as Choice\nclass Constants:\n    pass\n'
        'class AIngStrategy_1(str, Choice, metaclass=CustomMeta):\n'
        '    APPEND = "append"\n')
    found = _existing_contracts((tmp_path,), frozenset(identities), native_resolver=native_contract_resolver)
    assert set(found) == identities
    assert all(symbol == {'java': 'custom.vendor.AIngStrategy_1', 'python_type': 'AIngStrategy_1',
                          'python_module': 'custom.vendor.aing_strategy_1', 'identity': key}
               for key, symbol in found.items())


def test_external_custom_wheel_and_framework_role(tmp_path, native_contract_resolver):
    package = tmp_path / 'site-packages' / 'vendor' / 'smartdataobject'
    package.mkdir(parents=True)
    metadata = PY_IDENTITY + f'@AIaDataObjectJsonSchema(schema_id="domain.sample#/$defs/Sample", schema_version=2, schema_url="{JSON}")\n'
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
    found = _existing_contracts((tmp_path,), frozenset({JSON}), native_resolver=native_contract_resolver)
    assert found[JSON] == {'python_type': 'Whatever',
                          'python_module': 'vendor.smartdataobject.unusual_module', 'identity': KEY}


def test_java_generic_mutable_contract_excluded_without_method_name_heuristic(tmp_path, native_contract_resolver):
    java = tmp_path / 'java.gen' / 'demo'
    java.mkdir(parents=True)
    (java / 'Read.java').write_text('package demo;\n' + JAVA_IDENTITY + JAVA_META
        + 'public interface Read<T extends Object> { void setBusinessOperation(); }')
    (java / 'Writer.java').write_text('package demo;\n' + JAVA_IDENTITY + JAVA_META
        + 'public interface Writer<T extends Object> extends Read<T>, '
        + 'eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject {}')
    found = _existing_contracts((tmp_path,), IDENTITIES, native_resolver=native_contract_resolver)
    assert all(value['java'] == 'demo.Read' for value in found.values())


def test_compiled_framework_role_not_setter_name(tmp_path, native_contract_resolver):
    javac = shutil.which('javac')
    if not javac:
        pytest.skip('JDK required to produce a binary contract fixture')
    sources = {
        'eu/algites/lib/data/smartdataobject/AIiTypedSmartDataObject.java':
            'package eu.algites.lib.data.smartdataobject; public interface AIiTypedSmartDataObject {}',
        'demo/Read.java': 'package demo; import java.lang.annotation.*;\n'
            '@Retention(RetentionPolicy.RUNTIME) @interface AIaDataObjectJsonSchema '
            '{ String schemaId(); String schemaUrl(); int schemaVersion() default -1; }\n'
            '@Retention(RetentionPolicy.RUNTIME) @interface AIaDataObject { String schemaPathPrefix(); }\n'
            + JAVA_IDENTITY + f'@AIaDataObjectJsonSchema(schemaId="domain.sample#/$defs/Sample", schemaVersion=2, schemaUrl="{JSON}")\n'
            'public interface Read { void setBusinessOperation(); }',
        'demo/Writer.java': 'package demo;\n' + JAVA_IDENTITY +
            f'@AIaDataObjectJsonSchema(schemaId="domain.sample#/$defs/Sample", schemaVersion=2, schemaUrl="{JSON}")\n'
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
    assert read_class_contracts(binary / 'demo' / 'Read.class', native_resolver=native_contract_resolver) == ((JSON, KEY, 'demo.Read', frozenset()),)
    assert read_class_contracts(binary / 'demo' / 'Writer.class', native_resolver=native_contract_resolver) == ()
    assert _existing_contracts((binary,), frozenset({JSON}), native_resolver=native_contract_resolver) == {JSON: {'java': 'demo.Read', 'identity': KEY}}


def test_structured_contract_pairs_distinct_source_aliases(tmp_path, native_contract_resolver):
    from eu.algites.tool.codegen.defs.impl.standard.canonical_identity_index import (
        SchemaIdentityKey, TypeIdentityKey)
    java = tmp_path / 'java.gen' / 'demo'
    python = tmp_path / 'python.gen' / 'demo'
    java.mkdir(parents=True)
    python.mkdir(parents=True)
    (java / 'Read.java').write_text('package demo;\n'
        '@AIaDataObject(description="Contract (read-only)", schemaPathPrefix="public")\n'
        f'@AIaDataObjectJsonSchema(schemaId="domain.sub.Schema#/$defs/Read", schemaVersion=2, schemaUrl="{JSON}")\n'
        'public interface Read {}\n')
    (python / 'read.py').write_text('class Read:\n'
        '    __data_object__ = AIcdDataObject(schema_path_prefix="public")\n'
        f'    __yaml_schema__ = AIaDataObjectYamlSchema(schema_id="domain.sub.Schema#/$defs/Read", schema_version=2, schema_url="{YAML}")\n')
    key = TypeIdentityKey(SchemaIdentityKey('public', ('domain', 'sub'), 'Schema', '2'), (), 'Read')
    result = _existing_contracts((tmp_path,), frozenset({JSON, YAML, key}), native_resolver=native_contract_resolver)
    assert all(value == {'identity': key, 'java': 'demo.Read', 'python_module': 'demo.read',
                         'python_type': 'Read'} for value in result.values())
    assert set(result) == {JSON, YAML, key}
    # Different canonical identity must not be hidden by the same source alias.
    (python / 'other.py').write_text((python / 'read.py').read_text()
        .replace('schema_version=2', 'schema_version=3'))
    with pytest.raises(ValueError):
        _existing_contracts((tmp_path,), frozenset({YAML}), native_resolver=native_contract_resolver)
    assert _existing_contracts((tmp_path,), frozenset({key}), native_resolver=native_contract_resolver)[key]['java'] == 'demo.Read'

    # Different nonempty prefixes for one logical schema are a conflict.
    (python / 'private.py').write_text((python / 'read.py').read_text()
        .replace('schema_path_prefix="public"', 'schema_path_prefix="private"'))
    with pytest.raises(ValueError, match="ALG-CDG-DEFS-ERR-00604"):
        _existing_contracts((tmp_path,), frozenset({key}), native_resolver=native_contract_resolver)


def test_selected_contract_finalization_preserves_complete_identity():
    from pathlib import Path
    from types import SimpleNamespace
    from unittest.mock import patch
    from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import (
        AIcdDefsCodegenCompilationBatch, AIcdDefsCodegenManifestCompilation, _finalize_selected_contracts)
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
    batches = [AIcdDefsCodegenCompilationBatch(language=language, naming=None, compiled=compiled,
        declarations=(node,), identities={}) for language in ('java', 'python')]
    external = {alias: dict(pending)}
    existing = {alias: {'java': 'other.Existing', 'python_type': 'Existing',
                        'python_module': 'other.existing', 'identity': identity}}
    manifest = {'output_compositions': compositions}
    producer = AIcdDefsCodegenManifestCompilation(
        manifest_file=Path('producer.json'), manifest=manifest, repository=Path('.'),
        package='demo', documents=(), schema_urls={}, external=external, batches=batches)
    consumer = AIcdDefsCodegenManifestCompilation(
        manifest_file=Path('consumer.json'), manifest=manifest, repository=Path('.'),
        package='other', documents=(), schema_urls={}, external=existing, batches=[])
    plans = {(0, language): {} for language in ('java', 'python')}
    with patch('eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli._names',
               return_value={node.identity: ('Read', 'read')}):
        _finalize_selected_contracts([producer, consumer], plans, registry)
    assert external[alias] == {'java': 'demo.Read', 'python_type': 'Read',
                               'python_module': 'demo.read', 'identity': identity}
    assert external[alias]['identity'] is identity
    assert existing[alias]['java'] == 'other.Existing'


def test_enum_index_uses_structured_metadata_not_documentation(tmp_path, native_contract_resolver):
    from eu.algites.tool.codegen.defs.impl.standard.canonical_identity_index import SchemaIdentityKey, TypeIdentityKey
    java = tmp_path / 'java.gen' / 'demo'
    python = tmp_path / 'python.gen' / 'demo'
    java.mkdir(parents=True)
    python.mkdir(parents=True)
    (java / 'AIngChoice_2.java').write_text('package demo;\n'
        '/** Canonical identity: misleading; version: 9. */\n'
        'public enum AIngChoice_2 { FIRST }\n')
    (python / 'aing_choice_2.py').write_text('from enum import Enum\nclass AIngChoice_2(Enum):\n'
        '    """Canonical identity: misleading; version: 9."""\n'
        '    FIRST = "first"\n')
    key = TypeIdentityKey(SchemaIdentityKey(None, ('demo',), 'choice', '2'), (), 'Choice')
    assert _existing_contracts((tmp_path,), frozenset({key, 'misleading'}), native_resolver=native_contract_resolver) == {
        key: {'identity': key, 'java': 'demo.AIngChoice_2', 'python_module': 'demo.aing_choice_2', 'python_type': 'AIngChoice_2'}}


def test_compiled_enum_resolves_native_identity(tmp_path, native_contract_resolver):
    javac = shutil.which('javac')
    if not javac:
        pytest.skip('JDK required to produce a binary enum fixture')
    source = tmp_path / 'AIngStatus_2.java'
    source.write_text('''package demo;
public enum AIngStatus_2 { READY }
''')
    subprocess.run([javac, '-d', str(tmp_path), str(source)], check=True, capture_output=True, text=True)
    expected = {TypeIdentityKey(SchemaIdentityKey(None, ('demo',), 'status', '2'), (), 'Status')}
    contracts = read_class_contracts(tmp_path / 'demo/AIngStatus_2.class', native_resolver=native_contract_resolver)
    assert {contract.identity for contract in contracts} == expected
    assert {contract.symbol for contract in contracts} == {'demo.AIngStatus_2'}
    assert set(_existing_contracts((tmp_path,), frozenset(expected), native_resolver=native_contract_resolver)) == expected


def test_configured_native_contract_identity(tmp_path, monkeypatch):
    from types import SimpleNamespace
    from eu.algites.lib.naming.convention.impl.standard.aic_name_convention_catalog import AIcNameConventionCatalog
    from eu.algites.tool.codegen.defs.impl.cli import canonical_defs_codegen_cli as cli

    catalogs = {language: AIcNameConventionCatalog.load_resource(f'algites-{language}-name-conventions.yml')
                for language in ('java', 'python')}
    monkeypatch.setattr(cli, '_profile', lambda path, language, setting: SimpleNamespace(catalog=catalogs[language]))
    manifest = {
        'profiles': {language: {} for language in catalogs},
        'output_compositions': {language: {
            'common_interface': f'algites-{language}-gen-intf-versioned-file-name_1',
            'business_parent': f'algites-{language}-intf-file-name_1',
        } for language in catalogs},
        'input_naming': {'jsondefs': {'identity_from_identifier_profile': 'standard-schema-identity_1'}},
    }
    resolve = cli._native_contract_resolver(manifest, tmp_path / 'manifest.json')
    java = tmp_path / 'src/product/java.gen/demo'
    python = tmp_path / 'src/product/python.gen/demo'
    java.mkdir(parents=True)
    python.mkdir(parents=True)
    url = 'https://example.org/contracts/customer'
    (java / 'AIigCustomer_2.java').write_text('package demo;\n'
        '@AIaDataObject(schemaPathPrefix="public")\n'
        f'@AIaDataObjectJsonSchema(schemaId="demo.customer", schemaVersion=2, schemaUrl="{url}")\n'
        'public interface AIigCustomer_2 {}')
    (python / 'aiig_customer_2.py').write_text(
        '@AIaDataObject(schema_path_prefix="public")\n'
        f'@AIaDataObjectJsonSchema(schema_id="demo.customer", schema_version=2, schema_url="{url}")\n'
        'class AIigCustomer_2:\n    pass\n')
    native_key = TypeIdentityKey(SchemaIdentityKey(None, ('demo',), 'customer', '2'), (), 'Customer')
    found = cli._existing_contracts((tmp_path,), frozenset({url}), resolve)
    assert found[url]['identity'] == native_key
    assert found[url]['identity'].schema_identity.schema_path_prefix == 'public'
    assert found[url]['java'] == 'demo.AIigCustomer_2'
    assert found[url]['python_type'] == 'AIigCustomer_2'
    manual_java = tmp_path / 'src/product/java/demo/AIiOrder.java'
    manual_python = tmp_path / 'src/product/python/demo/aii_order.py'
    manual_java.parent.mkdir(parents=True)
    manual_python.parent.mkdir(parents=True)
    manual_java.write_text('package demo;\nimport eu.algites.lib.data.dataobject.AIiDataObject;\n'
                           'public interface AIiOrder extends AIiDataObject {}')
    manual_python.write_text('from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject\n'
                             'class AIiOrder(AIiDataObject, abstract=True):\n    pass\n')
    manual_key = TypeIdentityKey(SchemaIdentityKey(None, ('demo',), 'order'), (), 'Order')
    found = cli._existing_contracts((tmp_path,), frozenset({manual_key}), resolve)
    assert found[manual_key]['java'] == 'demo.AIiOrder'
    assert found[manual_key]['python_module'] == 'demo.aii_order'
    # No configured format means no annotated contract is inferred as a native one.
    manifest['input_naming'] = {}
    disabled = cli._native_contract_resolver(manifest, tmp_path / 'manifest.json')
    assert cli._existing_contracts((tmp_path,), frozenset({url}), disabled) == {}

    # The compiled reader uses the same actual format fields, not fabricated metadata.
    javac = shutil.which('javac')
    if javac:
        compiled_source = tmp_path / 'compiled-src'
        compiled_source.mkdir()
        (compiled_source / 'AIigCustomer_2.java').write_text(
            'package demo; import java.lang.annotation.*; '
            '@Retention(RetentionPolicy.RUNTIME) @interface AIaDataObject { String schemaPathPrefix(); } '
            '@Retention(RetentionPolicy.RUNTIME) @interface AIaDataObjectJsonSchema { '
            'String schemaId(); int schemaVersion(); String schemaUrl(); } '
            '@AIaDataObject(schemaPathPrefix="public") '
            f'@AIaDataObjectJsonSchema(schemaId="demo.customer",schemaVersion=2,schemaUrl="{url}") '
            'public interface AIigCustomer_2 {}')
        subprocess.run([javac, '-d', str(tmp_path / 'classes'), str(compiled_source / 'AIigCustomer_2.java')],
                       check=True, capture_output=True)
        contracts = read_class_contracts(tmp_path / 'classes/demo/AIigCustomer_2.class', native_resolver=resolve)
        assert len(contracts) == 1
        assert contracts[0].identity == native_key
        assert contracts[0].identity.schema_identity.schema_path_prefix == 'public'


@pytest.mark.parametrize('kind', ['jsondefs', 'yamldefs', 'xmldefs'])
def test_python_only_external_contract(tmp_path, native_contract_resolver, monkeypatch, kind):
    from eu.algites.tool.codegen.defs.impl.cli import canonical_defs_codegen_cli as cli
    from eu.algites.tool.codegen.defs.impl.standard.canonical_pipeline import AIcdDefsCodegenSourceDocument as Doc
    from eu.algites.tool.codegen.defs.model.aing_source_input_kind_1 import AIngSourceInputKind_1 as Kind
    import json

    uri = 'https://example.org/contracts/base_2.' + ('xsd' if kind == 'xmldefs' else kind.removesuffix('s') + '.schema.json')
    if kind == 'xmldefs':
        alias = '{' + uri + '}Base'
        schema = f'<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" targetNamespace="{uri}"><xs:complexType name="Base"/></xs:schema>'
        child = f'<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" xmlns:b="{uri}" targetNamespace="urn:child"><xs:import namespace="{uri}" schemaLocation="{uri}"/><xs:complexType name="Child"><xs:complexContent><xs:extension base="b:Base"/></xs:complexContent></xs:complexType></xs:schema>'
        metadata = f'@AIaDataObjectXmlSchema(definition_kind=Kind.TYPE, namespace="{uri}", namespace_local_name="Base")'
    else:
        alias = uri
        schema = json.dumps({'$id': uri, 'type': 'object', 'properties': {'Value': {'type': 'string'}}})
        child = {'type': 'object', 'allOf': [{'$ref': uri}], 'x-algites-defscodegen-extends': [uri]}
        annotation = 'Json' if kind == 'jsondefs' else 'Yaml'
        metadata = f'@AIaDataObject{annotation}Schema(schema_id="demo.base", schema_version=2, schema_url="{uri}")'
    (tmp_path / uri.rsplit('/', 1)[-1]).write_text(schema)
    source = tmp_path / 'src/product/python.gen/demo'
    source.mkdir(parents=True)
    (source / 'aiig_base_2.py').write_text(PY_IDENTITY + metadata + '\nclass AIigBase_2:\n    pass\n')
    monkeypatch.setattr(cli, '_native_contract_resolver', lambda *args: native_contract_resolver)
    manifest = {'repository_root': str(tmp_path), 'reference_roots': [str(tmp_path)],
                'profiles': {'python': {}}, 'schema_cache': str(tmp_path / 'cache'),
                'input_naming': {kind: {'identity_from_identifier_profile': 'standard-schema-identity_1'}}}
    from eu.algites.lib.naming.convention.impl.standard.aic_name_convention_catalog import AIcNameConventionCatalog
    monkeypatch.setattr(cli, 'resolve_naming_catalog', lambda *args: AIcNameConventionCatalog.load_resource('standard-schema-identity-conventions.yml'))
    document = Doc(getattr(Kind, kind.upper()), 'child.xsd' if kind == 'xmldefs' else 'child.json', child)
    parents = cli._external_parents(manifest, tmp_path / 'manifest.json', (document,))
    assert parents.contracts[alias]['python_type'] == 'AIigBase_2'
    assert parents.contracts[alias]['python_module'] == 'demo.aiig_base_2'
    assert 'java' not in parents.contracts[alias]
    assert parents.contracts[alias]['identity'] is not None
