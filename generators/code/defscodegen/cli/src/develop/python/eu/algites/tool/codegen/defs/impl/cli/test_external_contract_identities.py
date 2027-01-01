"""One read-only contract can expose independent XML, JSON and YAML identities."""
import pytest
from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import _existing_contracts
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
    python = tmp_path / 'opaque/native-input/demo'
    java.mkdir(parents=True)
    python.mkdir(parents=True)
    (java / 'Sample.java').write_text('package demo;\n' + JAVA_IDENTITY + JAVA_META + 'public interface Sample {}\n')
    (python / 'sample.py').write_text((PY_IDENTITY + '@AIaDataObjectJsonSchema(schema_id="domain.sample#/$defs/Sample", schema_version=2, schema_url="' +
                                       f'{JSON}' +
                                       '")\n@AIaDataObjectYamlSchema(schema_id="domain.sample#/$defs/Sample", schema_version=18, schema_url="' +
                                       f'{YAML}' +
                                       '")\n@AIaDataObjectXmlSchema(definition_kind=Kind.TYPE, namespace="urn:xml:other", namespace_local_name="Sample")\nclass Sample:\n    pass\n'))
    resolved = _existing_contracts((tmp_path / "opaque/native-input",), IDENTITIES, native_resolver=native_contract_resolver)
    assert set(resolved) == IDENTITIES
    for binding in resolved.values():
        assert binding['python_type'] == 'Sample'
        assert binding['python_module'] == 'demo.sample'


def test_java_sources_and_binaries_are_not_python_contracts(tmp_path, native_contract_resolver):
    java = tmp_path / 'src/product/java.gen/demo'
    java.mkdir(parents=True)
    (java / 'Read.java').write_text('package demo;\n' + JAVA_IDENTITY + JAVA_META + 'public interface Read {}\n')
    (java / 'Read.class').write_bytes(b'invalid class file')
    assert _existing_contracts((tmp_path,), IDENTITIES, native_contract_resolver) == {}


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
    resolved = _existing_contracts((tmp_path / "src/product/python.gen",), frozenset((XML, element)), native_resolver=native_contract_resolver)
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
    found = _existing_contracts((tmp_path / "python.gen.boot",), frozenset(identities), native_resolver=native_contract_resolver)
    assert set(found) == identities
    assert all(symbol == {'python_type': 'AIngStrategy_1',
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
    found = _existing_contracts((tmp_path / "site-packages",), frozenset({JSON}), native_resolver=native_contract_resolver)
    assert found[JSON] == {'python_type': 'Whatever',
                          'python_module': 'vendor.smartdataobject.unusual_module', 'identity': KEY}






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
        f'    __json_schema__ = AIaDataObjectJsonSchema(schema_id="domain.sub.Schema#/$defs/Read", schema_version=2, schema_url="{JSON}")\n'
        f'    __yaml_schema__ = AIaDataObjectYamlSchema(schema_id="domain.sub.Schema#/$defs/Read", schema_version=2, schema_url="{YAML}")\n')
    key = TypeIdentityKey(SchemaIdentityKey('public', ('domain', 'sub'), 'Schema', '2'), (), 'Read')
    result = _existing_contracts((tmp_path / "python.gen",), frozenset({JSON, YAML, key}), native_resolver=native_contract_resolver)
    assert all(value == {'identity': key, 'python_module': 'demo.read',
                         'python_type': 'Read'} for value in result.values())
    assert set(result) == {JSON, YAML, key}
    # Different canonical identity must not be hidden by the same source alias.
    (python / 'other.py').write_text((python / 'read.py').read_text()
        .replace('schema_version=2', 'schema_version=3'))
    with pytest.raises(ValueError):
        _existing_contracts((tmp_path / "python.gen",), frozenset({YAML}), native_resolver=native_contract_resolver)
    assert _existing_contracts((tmp_path / "python.gen",), frozenset({key}), native_resolver=native_contract_resolver)[key]['python_type'] == 'Read'

    # Different nonempty prefixes for one logical schema are a conflict.
    (python / 'private.py').write_text((python / 'read.py').read_text()
        .replace('schema_path_prefix="public"', 'schema_path_prefix="private"'))
    with pytest.raises(ValueError, match="ALG-CDG-DEFS-ERR-00604"):
        _existing_contracts((tmp_path / "python.gen",), frozenset({key}), native_resolver=native_contract_resolver)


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
    assert _existing_contracts((tmp_path / "python.gen",), frozenset({key, 'misleading'}), native_resolver=native_contract_resolver) == {
        key: {'identity': key, 'python_module': 'demo.aing_choice_2', 'python_type': 'AIngChoice_2'}}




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
    found = cli._existing_contracts((tmp_path / "src/product/python.gen",), frozenset({url}), resolve)
    assert found[url]['identity'] == native_key
    assert found[url]['identity'].schema_identity.schema_path_prefix == 'public'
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
    found = cli._existing_contracts((tmp_path / "src/product/python",), frozenset({manual_key}), resolve)
    assert found[manual_key]['python_module'] == 'demo.aii_order'
    # No configured format means no annotated contract is inferred as a native one.
    manifest['input_naming'] = {}
    disabled = cli._native_contract_resolver(manifest, tmp_path / 'manifest.json')
    assert cli._existing_contracts((tmp_path / "src/product/python.gen",), frozenset({url}), disabled) == {}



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
    resources = tmp_path / 'resources'
    resources.mkdir()
    (resources / uri.rsplit('/', 1)[-1]).write_text(schema)
    source = tmp_path / 'src/product/python.gen/demo'
    source.mkdir(parents=True)
    (source / 'aiig_base_2.py').write_text(PY_IDENTITY + metadata + '\nclass AIigBase_2:\n    pass\n')
    monkeypatch.setattr(cli, '_native_contract_resolver', lambda *args: native_contract_resolver)
    manifest = {'repository_root': str(tmp_path), 'reference_roots': [str(resources), str(source.parent)],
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

def test_nested_python_source_contracts(tmp_path, native_contract_resolver):
    source = tmp_path / 'src/product/python.gen/demo/aiig_company_2.py'
    source.parent.mkdir(parents=True)
    source.write_text("""
from enum import Enum
from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding as Binding

@AIcdDataObject()
@AIaDataObjectJsonSchema(schema_id="demo.company", schema_version=2, schema_url="https://example.org/company")
class AIigCompany_2(AIiDataObject):
    @AIcdDataObject()
    class AIigAddress(AIiDataObject):
        @AIcdDataObject()
        @AIaDataObjectJsonSchema(schema_id="demo.company#/properties/address/properties/location",
                                 schema_version=2, schema_url="https://example.org/company")
        class AIigLocation(AIiDataObject):
            pass

        class AIngMode(Enum):
            ONE = 1

        class AIigChoice:
            __data_object_choice_variant_imports__ = ()

        class AIigText(AIigChoice):
            value: str

        class AIigNumber(AIigChoice):
            value: int

        @AIcdDataObject()
        class AIigWritable(AIigLocation, AIiTypedSmartDataObject):
            pass

        @Binding()
        @AIcdDataObject()
        class AIcgImplementation(AIigLocation):
            pass

        def helper(self):
            @AIcdDataObject()
            class AIigLocal(AIiDataObject):
                pass

    @AIcdDataObject()
    class AIigOffice(AIiDataObject):
        @AIcdDataObject()
        class AIigLocation(AIiDataObject):
            pass
""", encoding='utf-8')
    schema = SchemaIdentityKey(None, ('demo',), 'company', '2')
    expected = {
        ((), 'Company'): 'AIigCompany_2',
        (('Company',), 'Address'): 'AIigCompany_2.AIigAddress',
        (('Company', 'Address'), 'Location'): 'AIigCompany_2.AIigAddress.AIigLocation',
        (('Company', 'Office'), 'Location'): 'AIigCompany_2.AIigOffice.AIigLocation',
        (('Company', 'Address'), 'Mode'): 'AIigCompany_2.AIigAddress.AIngMode',
        (('Company', 'Address'), 'Choice'): 'AIigCompany_2.AIigAddress.AIigChoice',
        (('Company', 'Address'), 'Text'): 'AIigCompany_2.AIigAddress.AIigText',
        (('Company', 'Address'), 'Number'): 'AIigCompany_2.AIigAddress.AIigNumber',
        (('Company',), 'Office'): 'AIigCompany_2.AIigOffice',
    }
    keys = {TypeIdentityKey(schema, owners, name): symbol
            for (owners, name), symbol in expected.items()}
    result = _existing_contracts((tmp_path / "src/product/python.gen",), None, native_contract_resolver)
    assert {key for key in result if isinstance(key, TypeIdentityKey)} == set(keys)
    for key, symbol in keys.items():
        assert result[key] == {'python_module': 'demo.aiig_company_2',
                               'python_type': symbol, 'identity': key}
    alias = 'https://example.org/company#/properties/address/properties/location'
    assert result[alias]['python_type'] == 'AIigCompany_2.AIigAddress.AIigLocation'


def test_root_choice_contracts_across_modules(tmp_path, native_contract_resolver):
    package = tmp_path / 'demo'
    package.mkdir()
    (package / 'z_choice.py').write_text(
        'class AIigChoice_2:\n    __data_object_choice_variant_imports__ = ()\n')
    (package / 'a_variant.py').write_text(
        'from .z_choice import AIigChoice_2\nclass AIigText_2(AIigChoice_2):\n    pass\n')
    result = _existing_contracts((tmp_path,), None, native_contract_resolver)
    for name in ('Choice', 'Text'):
        key = TypeIdentityKey(SchemaIdentityKey(None, ('demo',), name.lower(), '2'), (), name)
        assert result[key]['python_type'] == f'AIig{name}_2'
