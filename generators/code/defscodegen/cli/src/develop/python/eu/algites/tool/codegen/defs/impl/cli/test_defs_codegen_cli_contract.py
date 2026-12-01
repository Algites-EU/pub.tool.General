"""Python counterparts of the independent Java Defs CLI regression tests."""
from pathlib import Path
import pytest

from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import (
    _coalesce_equivalent_enum_sources, _existing_contracts)
from eu.algites.tool.codegen.defs.impl.cli._standard_cli import _effective


def test_unknown_native_cli_argument_is_rejected():
    """Unknown command options are errors in both languages."""
    with pytest.raises((ValueError, KeyError), match='unexpected'):
        _effective(['--defs-codegen-naming-convention:python=algites-python-defscodegen-standard_1',
                    '--unexpected=true'])


def test_python_enum_coalescing_is_order_independent_and_rejects_value_changes():
    """Equivalent JSON/XML enums share values, while conflicting ones fail."""
    json_source = '''from enum import Enum
class Status(str, Enum):
    """JSON value.

    Generated from canonical definition sample#/$defs/Status/1. Source: schemas/jsondefs/example_1.jsondef.schema.json#/$defs/Status. Do not edit manually.
    """
    A = 'a'
    B = 'b'
'''
    xml_source = (json_source.replace('JSON value.', 'XML value.')
                  .replace('sample#/$defs/Status', 'sample#/Status')
                  .replace('schemas/jsondefs/example_1.jsondef.schema.json#/$defs/Status',
                           'schemas/xmldefs/example_1.xsd#/Status'))
    merged = _coalesce_equivalent_enum_sources(json_source, xml_source, 'status.py')
    assert merged == _coalesce_equivalent_enum_sources(xml_source, json_source, 'status.py')
    assert 'Equivalent enum schema:' in merged
    assert _coalesce_equivalent_enum_sources(merged, xml_source, 'status.py') == merged
    with pytest.raises(ValueError, match='status.py'):
        _coalesce_equivalent_enum_sources(json_source,
            xml_source.replace("B = 'b'", "B = 'c'"), 'status.py')


def test_unified_external_contract_index_prefers_derived_read_only_java_python(tmp_path):
    """Derived annotated DO overrides base; writable SDO does not override it."""
    identity = 'https://example.org/schema/shared_1.jsondef.schema.json'
    java = tmp_path / 'owner/src/product/java.gen/demo'
    python = tmp_path / 'owner/src/product/python.gen/demo'
    java.mkdir(parents=True)
    python.mkdir(parents=True)
    for name, base in (('Base', ''), ('Child', ' extends Base')):
        (java / (name + '.java')).write_text('package demo;\n'
            + f'@AIaDataObjectJsonSchema(schemaUrl = "{identity}", schemaId = "shared")\n'
            + f'public interface {name}{base} {{}}\n', encoding='utf-8')
        (python / (name.lower() + '.py')).write_text(
            ('from demo.base import Base\n' if name == 'Child' else '')
            + f'class {name}' + ('(Base)' if name == 'Child' else '') + ':\n'
            + f'    __json_schema__ = AIaDataObjectJsonSchema(schema_url="{identity}", schema_id="shared")\n',
            encoding='utf-8')
    (java / 'Mutable.java').write_text('package demo;\n'
        + f'@AIaDataObjectJsonSchema(schemaUrl = "{identity}", schemaId = "shared")\n'
        + 'public interface Mutable extends Child { void setValue(String value); }\n',encoding='utf-8')
    (python / 'mutable.py').write_text('from demo.child import Child\n'
        + 'class Mutable(Child):\n'
        + f'    __json_schema__ = AIaDataObjectJsonSchema(schema_url="{identity}", schema_id="shared")\n'
        + '    def setValue(self, value): ...\n',encoding='utf-8')
    selected = _existing_contracts((tmp_path,), frozenset({identity}))
    assert selected[identity]['java'] == 'demo.Child'
    assert selected[identity]['python_module'] == 'demo.child'
    assert selected[identity]['python_type'] == 'Child'


@pytest.mark.parametrize('branch', ['product', 'develop'])
@pytest.mark.parametrize('kind,suffix', [('xmldefs', '.xsd'),
                                         ('jsondefs', '.jsondef.schema.json'),
                                         ('yamldefs', '.yamldef.schema.json')])
def test_source_package_keeps_repeated_technology_and_src_segments(tmp_path, branch, kind, suffix):
    from eu.algites.tool.codegen.defs.impl.cli._standard_cli import _local_selections, _files_for_path
    artifact = tmp_path / 'artifact'
    root = artifact / 'src' / branch / kind
    source = root / 'eu' / 'algites' / kind / 'schema_1'
    source = source.with_name(source.name + suffix)
    nested = root / 'eu' / 'src' / 'product' / kind / ('nested_1' + suffix)
    for file in (source, nested):
        file.parent.mkdir(parents=True, exist_ok=True)
        file.write_text('fixture')
    (artifact / 'modustro-artifact.yml').touch()
    assert _local_selections(source) == [(root, source)]
    assert _local_selections(nested) == [(root, nested)]
    assert list(_files_for_path(source, root, source='input', kind=kind)) == [
        (kind, source, f'eu.algites.{kind}')]
    assert list(_files_for_path(nested, root, source='input', kind=kind)) == [
        (kind, nested, f'eu.src.product.{kind}')]


def test_artifact_selection_only_scans_direct_source_roots(tmp_path):
    from eu.algites.tool.codegen.defs.impl.cli._standard_cli import _local_selections, _files_for_path
    artifact = tmp_path / 'artifact'
    root = artifact / 'src/product/yamldefs'
    develop = artifact / 'src/develop/jsondefs'
    product = root / 'eu/example/valid_1.yamldef.schema.json'
    wrong_kind = root / 'eu/example/other_1.jsondef.schema.json'
    dev = develop / 'eu/example/valid_1.jsondef.schema.json'
    stray = artifact / 'docs/yamldefs/eu/example/stray_1.yamldef.schema.json'
    fake = artifact / 'build/src/product/yamldefs/eu/example/fake_1.yamldef.schema.json'
    for file in (product, wrong_kind, dev, stray, fake):
        file.parent.mkdir(parents=True, exist_ok=True)
        file.touch()
    (artifact / 'modustro-artifact.yml').touch()
    assert set(_local_selections(artifact)) == {(root, root), (develop, develop)}
    assert _local_selections(artifact / 'src/product') == [(root, root)]
    assert list(_files_for_path(root, root, source='input', kind='yamldefs')) == [
        ('yamldefs', product, 'eu.example')]
    for invalid in (stray, fake, artifact / 'docs', artifact / 'build'):
        with pytest.raises(ValueError):
            _local_selections(invalid)


def test_external_selection_preserves_root_and_sibling_imports(tmp_path):
    from eu.algites.tool.codegen.defs.impl.cli._standard_cli import (
        _local_selections, _stage_external_input, _files_for_path)
    repository = tmp_path / 'repo'
    repository.mkdir()
    root = tmp_path / 'external/src/develop/yamldefs'
    source = root / 'eu/example/yamldefs/main_1.yamldef.schema.json'
    sibling = root / 'eu/example/other_1.yamldef.schema.json'
    for file in (source, sibling):
        file.parent.mkdir(parents=True, exist_ok=True)
        file.touch()
    assert _local_selections(source) == [(root, source)]
    staged, staged_root = _stage_external_input(source, root, repository, repository / 'run', 'java', 0)
    assert staged_root.parts[-3:] == ('src', 'develop', 'yamldefs')
    assert (staged_root / sibling.relative_to(root)).is_file()
    assert list(_files_for_path(staged, staged_root, source='input', kind='yamldefs')) == [
        ('yamldefs', staged, 'eu.example.yamldefs')]


def test_explicit_archive_resources_keep_full_package(tmp_path):
    from eu.algites.tool.codegen.defs.impl.cli._standard_cli import _files_for_path, _unpack_archive
    from zipfile import ZipFile
    archive = tmp_path / 'fixture.jar'
    root = tmp_path / 'unpacked'
    with ZipFile(archive, 'w') as zip_file:
        zip_file.writestr('eu/example/yamldefs/valid_1.yamldef.schema.json', '{}')
        zip_file.writestr('META-INF/ignored_1.xsd', '')
    _unpack_archive(archive, root)
    assert list(_files_for_path(root, root, source='input', kind=None)) == [
        ('yamldefs', root / 'eu/example/yamldefs/valid_1.yamldef.schema.json', 'eu.example.yamldefs')]


def test_declared_artifact_owns_root_even_under_matching_checkout_ancestor(tmp_path):
    from eu.algites.tool.codegen.defs.impl.cli._standard_cli import _local_selections
    artifact = tmp_path / 'src/product/yamldefs/checkout/artifact'
    root = artifact / 'src/develop/yamldefs'
    source = root / 'eu/example/yamldefs/schema_1.yamldef.schema.json'
    source.parent.mkdir(parents=True)
    source.touch()
    (artifact / 'modustro-artifact.yml').touch()
    assert _local_selections(source) == [(root, source)]
