"""Generated ABI consumers must preserve nested lexical owners."""
import importlib

from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_symbols import (
    generated_type,
)


def test_generated_symbols_resolve_same_local_name_under_distinct_owners(tmp_path, monkeypatch):
    package = tmp_path / 'nested_abi_fixture'
    package.mkdir()
    (package / '__init__.py').write_text('', encoding='utf-8')
    (package / 'contracts.py').write_text(
        'from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema '
        'import AIaDataObjectJsonSchema\n'
        'class OwnerA:\n'
        '    @AIaDataObjectJsonSchema(schema_id="urn:owner-a/item", schema_version=1)\n'
        '    class Item: pass\n'
        'class OwnerB:\n'
        '    @AIaDataObjectJsonSchema(schema_id="urn:owner-b/item", schema_version=1)\n'
        '    class Item: pass\n',
        encoding='utf-8')
    implementation = package / 'impl'
    implementation.mkdir()
    (implementation / 'objects.py').write_text(
        'from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema '
        'import AIaDataObjectJsonSchema\n'
        'class OwnerA:\n'
        '    @AIaDataObjectJsonSchema(schema_id="urn:owner-a/item", schema_version=1)\n'
        '    class Item: pass\n'
        'class OwnerB:\n'
        '    @AIaDataObjectJsonSchema(schema_id="urn:owner-b/item", schema_version=1)\n'
        '    class Item: pass\n',
        encoding='utf-8')
    monkeypatch.syspath_prepend(str(tmp_path))
    for role, module_name in (('contract', 'contracts'), ('implementation', 'impl.objects')):
        module = importlib.import_module(f'nested_abi_fixture.{module_name}')
        a = generated_type('nested_abi_fixture', role=role, schema_id='urn:owner-a/item')
        b = generated_type('nested_abi_fixture', role=role, schema_id='urn:owner-b/item')
        assert a is module.OwnerA.Item
        assert b is module.OwnerB.Item
        assert a is not b


def test_generated_enum_resolves_explicit_equivalent_schema_identity(tmp_path, monkeypatch):
    package = tmp_path / 'enum_abi_fixture'
    package.mkdir()
    (package / '__init__.py').write_text('', encoding='utf-8')
    (package / 'contracts.py').write_text(
        'from enum import Enum\n'
        'class Owner:\n'
        '    class Kind(Enum):\n'
        '        """Canonical identity: urn:xml:owner/kind; version: 1.\n'
        '        Equivalent schema identity: https://example.org/model.json#/$defs/Owner/properties/kind; version: 1.\n'
        '        """\n'
        '        VALUE = "VALUE"\n',
        encoding='utf-8')
    monkeypatch.syspath_prepend(str(tmp_path))
    module = importlib.import_module('enum_abi_fixture.contracts')
    for identity in ('urn:xml:owner/kind',
                     'https://example.org/model.json#/$defs/Owner/properties/kind'):
        assert generated_type('enum_abi_fixture', role='enum', schema_id=identity) is module.Owner.Kind
