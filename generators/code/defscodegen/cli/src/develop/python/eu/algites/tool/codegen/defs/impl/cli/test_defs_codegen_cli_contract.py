"""Python counterparts of the independent Java Defs CLI regression tests."""
from eu.algites.lib.common.techbase.annotation.ais_annotation_registry import AIsAnnotationRegistry
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema
from pathlib import Path
import pytest

from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import (
    _coalesce_equivalent_enum_sources, _existing_contracts)
from eu.algites.tool.codegen.defs.impl.cli._standard_cli import _effective


def test_unknown_native_cli_argument_is_rejected():
    """Unknown command options are errors in both languages."""
    with pytest.raises((ValueError, KeyError), match='unexpected'):
        _effective(['--defs-codegen-naming-convention=algites-python-defscodegen-standard_1',
                    '--unexpected=true'])


def test_input_selectors_are_kind_qualified_and_dependencies_are_native():
    options = _effective([
        '--defs-codegen-naming-convention=algites-python-defscodegen-standard_1',
        '--defs-input-paths:xmldefs=one;two',
        '--defs-input-paths:xmldefs=three',
        '--defs-input-paths:jsondefs=json',
        '--defs-input-artifacts:yamldefs=example==1.0',
        '--defs-dependency-paths=source;archive.whl',
        '--defs-dependency-artifacts=dependency==1.0',
        '--dointf-output-dir=out'])
    assert options['defs-input-paths:xmldefs'] == 'one;two;three'
    assert options['defs-input-paths:jsondefs'] == 'json'
    assert options['defs-input-artifacts:yamldefs'] == 'example==1.0'
    assert options['defs-dependency-paths'] == 'source;archive.whl'
    assert options['defs-dependency-artifacts'] == 'dependency==1.0'
    assert options['dointf-output-dir'] == 'out'


def test_native_cli_selects_input_kinds_and_keeps_dependencies_out_of_generation(tmp_path, monkeypatch):
    from zipfile import ZipFile
    import json
    from eu.algites.tool.codegen.defs.impl.cli import _standard_cli as cli
    from eu.algites.tool.codegen.defs.impl.cli import canonical_defs_codegen_cli as canonical

    directory = tmp_path / 'schemas' / 'example'
    directory.mkdir(parents=True)
    (directory / 'local_1.jsondef.schema.json').write_text('{}')
    (directory / 'not_selected_1.xsd').touch()
    archive = tmp_path / 'inputs.whl'
    with ZipFile(archive, 'w') as package:
        package.writestr('example/archived_1.xsd', '')
        package.writestr('example/archived_1.yamldef.schema.json', '{}')
        package.writestr('example/not_selected_1.jsondef.schema.json', '{}')
    dependency = tmp_path / 'dependency'
    dependency.mkdir()
    (dependency / 'dependency_1.xsd').touch()

    resolutions = []
    def resolve(specs, technology):
        resolutions.append(technology)
        return (archive,)

    monkeypatch.setattr(cli, 'resolve_artifacts', resolve)
    manifests = []
    def capture(paths, **kwargs):
        manifests.extend(json.loads(path.read_text()) for path in paths)
        return 0

    monkeypatch.setattr(canonical, '_execute_manifests', capture)
    options = _effective([
        '--defs-codegen-naming-convention=algites-python-defscodegen-standard_1',
        f'--repository-root={tmp_path}',
        '--defs-input-paths:jsondefs=schemas',
        f'--defs-input-paths:xmldefs={archive}',
        '--defs-input-artifacts:yamldefs=example==1.0',
        '--defs-dependency-paths=dependency',
        '--defs-dependency-artifacts=example-dependency==1.0',
        '--dointf-output-dir=out'])
    assert cli._execute_effective(options) == 0
    assert resolutions == ['python', 'python']
    assert {(item['kind'], Path(item['path']).name)
            for manifest in manifests for item in manifest['inputs']} == {
        ('jsondefs', 'local_1.jsondef.schema.json'),
        ('xmldefs', 'archived_1.xsd'),
        ('yamldefs', 'archived_1.yamldef.schema.json')}
    assert all(manifest['output_dirs'] == {'python': 'out'} for manifest in manifests)
    assert all(str(dependency) in manifest['reference_roots'] for manifest in manifests)


def test_python_enum_coalescing_is_order_independent_and_rejects_value_changes(tmp_path, native_contract_resolver):
    from eu.algites.tool.codegen.defs.impl.standard.canonical_identity_index import SchemaIdentityKey, TypeIdentityKey
    from eu.algites.tool.codegen.defs.impl.standard.canonical_source_emitter import AIcdDefsCodegenEmittedFile
    def output(name, version='1', value='ready'):
        key = TypeIdentityKey(SchemaIdentityKey(None, (), name, version), (), 'Status')
        source = ('from enum import Enum\n'
                  'class AIngStatus_1(str, Enum):\n'
                  '    """Canonical identity: misleading; version: 99."""\n'
                  f'    READY = {value!r}\n')
        return AIcdDefsCodegenEmittedFile('python', 'aing_status_1.py', source, key, None)
    a, b, c = map(output, ('json', 'xml', 'yaml'))
    merge = lambda x, y: _coalesce_equivalent_enum_sources(x, y, 'aing_status_1.py')
    merged = merge(merge(a, b), c)
    assert merged.identities == (a.type_identity, b.type_identity, c.type_identity)
    assert merged == merge(merge(c, b), a)
    assert merged == merge(merged, b)
    namespace = {}
    exec(compile(merged.content, 'aing_status_1.py', 'exec'), namespace)
    assert [member.value for member in namespace['AIngStatus_1']] == ['ready']
    root = tmp_path / 'python.gen' / 'demo'
    root.mkdir(parents=True)
    (root / 'aing_status_1.py').write_text(merged.content)
    native_key = TypeIdentityKey(SchemaIdentityKey(None, ('demo',), 'status', '1'), (), 'Status')
    resolved = _existing_contracts((root.parent,), frozenset({native_key}), native_resolver=native_contract_resolver)
    assert set(resolved) == {native_key}
    assert all(value['python_type'] == 'AIngStatus_1' for value in resolved.values())
    with pytest.raises(ValueError):
        merge(a, output('xml', version='2'))
    with pytest.raises(ValueError):
        merge(a, output('xml', value='other'))


def test_unified_external_contract_index_prefers_derived_read_only_java_python(tmp_path, native_contract_resolver):
    """Derived annotated DO overrides base; writable SDO does not override it."""
    identity = 'https://example.org/schema/shared_1.jsondef.schema.json'
    java = tmp_path / 'owner/src/product/java.gen/demo'
    python = tmp_path / 'owner/src/product/python.gen/demo'
    java.mkdir(parents=True)
    python.mkdir(parents=True)
    for name, base in (('Base', ''), ('Child', ' extends Base')):
        (java / (name + '.java')).write_text('package demo;\n'
            + f'@AIaDataObjectJsonSchema(schemaUrl = "{identity}", schemaId = "shared#/$defs/Shared", schemaVersion=1)\n'
            + f'public interface {name}{base} {{}}\n', encoding='utf-8')
        (python / (name.lower() + '.py')).write_text(
            ('from demo.base import Base\n' if name == 'Child' else '')
            + f'@AIaDataObjectJsonSchema(schema_url="{identity}", schema_id="shared#/$defs/Shared", schema_version=1)\n'
            + f'class {name}' + ('(Base)' if name == 'Child' else '') + ':\n    pass\n',
            encoding='utf-8')
    (java / 'Mutable.java').write_text('package demo;\n'
        + f'@AIaDataObjectJsonSchema(schemaUrl = "{identity}", schemaId = "shared#/$defs/Shared", schemaVersion=1)\n'
        + 'public interface Mutable extends Child, eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject { void setValue(String value); }\n',encoding='utf-8')
    (python / 'mutable.py').write_text(('from demo.child import Child\nfrom eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject as Writable\n@AIaDataObjectJsonSchema(schema_url="' +
                                        f'{identity}' +
                                        '", schema_id="shared#/$defs/Shared", schema_version=1)\nclass Mutable(Child, Writable):\n    def setValue(self, value): ...\n'),encoding='utf-8')
    selected = _existing_contracts((python.parent,), frozenset({identity}), native_resolver=native_contract_resolver)
    assert 'java' not in selected[identity]
    assert selected[identity]['python_module'] == 'demo.child'
    assert selected[identity]['python_type'] == 'Child'


@pytest.mark.parametrize('branch', ['product', 'develop'])
@pytest.mark.parametrize('kind,suffix', [('xmldefs', '.xsd'),
                                         ('jsondefs', '.jsondef.schema.json'),
                                         ('yamldefs', '.yamldef.schema.json')])
def test_source_package_keeps_repeated_technology_and_src_segments(tmp_path, branch, kind, suffix):
    from eu.algites.tool.codegen.defs.impl.cli._standard_cli import _local_selection, _files_for_path
    artifact = tmp_path / 'artifact'
    root = artifact / 'custom' / branch / 'schemas'
    source = root / 'eu' / 'algites' / kind / 'schema_1'
    source = source.with_name(source.name + suffix)
    nested = root / 'eu' / 'src' / 'product' / kind / ('nested_1' + suffix)
    for file in (source, nested):
        file.parent.mkdir(parents=True, exist_ok=True)
        file.write_text('fixture')
    (artifact / 'modustro-artifact.yml').touch()
    assert _local_selection(root, kind) == root
    assert set(_files_for_path(root, root, source='input', kind=kind)) == {
        (kind, source, f'eu.algites.{kind}'), (kind, nested, f'eu.src.product.{kind}')}
    assert list(_files_for_path(source, root, source='input', kind=kind)) == [
        (kind, source, f'eu.algites.{kind}')]
    assert list(_files_for_path(nested, root, source='input', kind=kind)) == [
        (kind, nested, f'eu.src.product.{kind}')]


def test_explicit_schema_directory_only_scans_selected_format(tmp_path):
    from eu.algites.tool.codegen.defs.impl.cli._standard_cli import _local_selection, _files_for_path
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
    assert _local_selection(root, 'yamldefs') == root
    assert list(_files_for_path(root, root, source='input', kind='yamldefs')) == [
        ('yamldefs', product, 'eu.example')]
    for invalid in (stray, fake, artifact / 'missing'):
        with pytest.raises(ValueError):
            _local_selection(invalid, 'yamldefs')
    with pytest.raises(ValueError):
        _local_selection(root, 'java')


def test_external_selection_preserves_root_and_sibling_imports(tmp_path):
    from eu.algites.tool.codegen.defs.impl.cli._standard_cli import (
        _local_selection, _stage_external_input, _files_for_path)
    repository = tmp_path / 'repo'
    repository.mkdir()
    root = tmp_path / 'external/custom'
    source = root / 'eu/example/yamldefs/main_1.yamldef.schema.json'
    sibling = root / 'eu/example/other_1.yamldef.schema.json'
    for file in (source, sibling):
        file.parent.mkdir(parents=True, exist_ok=True)
        file.touch()
    assert _local_selection(root, 'yamldefs') == root
    staged, staged_root = _stage_external_input(source, root, repository, repository / 'run', 'yamldefs', 0)
    assert staged_root.is_relative_to(repository)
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
        zip_file.writestr('META-INF/ignored_1.yamldef.schema.json', '')
        zip_file.writestr('eu/example/ignored_1.xsd', '')
    _unpack_archive(archive, root)
    assert list(_files_for_path(root, root, source='input', kind='yamldefs', archived=True)) == [
        ('yamldefs', root / 'eu/example/yamldefs/valid_1.yamldef.schema.json', 'eu.example.yamldefs')]


def test_explicit_root_wins_even_under_matching_checkout_ancestor(tmp_path):
    from eu.algites.tool.codegen.defs.impl.cli._standard_cli import _local_selection
    artifact = tmp_path / 'src/product/yamldefs/checkout/artifact'
    root = artifact / 'src/develop/yamldefs'
    source = root / 'eu/example/yamldefs/schema_1.yamldef.schema.json'
    source.parent.mkdir(parents=True)
    source.touch()
    (artifact / 'modustro-artifact.yml').touch()
    assert _local_selection(root, 'yamldefs') == root


def test_selected_enum_in_another_package_is_bound_without_published_artifact(tmp_path, monkeypatch):
    """An enum selected for generation is a source dependency, not a prior build."""
    import json
    from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import main
    tool = next(p for p in Path(__file__).resolve().parents if p.name == 'pub.tool.General')
    code = tool / 'generators/code'
    for path in (code / 'profile/algites/src/product/config',
                 code / 'defscodegen/intf/src/product/config'):
        monkeypatch.syspath_prepend(str(path))
    for path in (tool.parent / 'pub.lib.General').glob('**/src/product/config'):
        monkeypatch.syspath_prepend(str(path))
    artifact = tmp_path / 'artifact'
    common = artifact / 'src/product/jsondefs/demo/common'
    common.mkdir(parents=True)
    (artifact / 'modustro-artifact.yml').touch()
    uri = 'https://example.org/demo/common/inheritance_1.jsondef.schema.json'
    (common / 'inheritance_1.jsondef.schema.json').write_text(json.dumps({
        '$id': uri, 'x-algites-schema-id': 'demo.common.inheritance',
        'x-algites-schema-version': 1, '$defs': {
            'ItemsInheritancePolicy': {'type': 'string', 'enum': ['merge', 'remove']}}}))
    (common.parent / 'model_1.jsondef.schema.json').write_text(json.dumps({
        '$id': 'https://example.org/demo/model_1.jsondef.schema.json',
        'x-algites-schema-id': 'demo.model', 'x-algites-schema-version': 1,
        'type': 'object', 'properties': {key: {'$ref': uri + '#/$defs/ItemsInheritancePolicy'}
                                        for key in ('First', 'Second')}}))
    assert main([f'--repository-root={tmp_path}',
                 '--defs-input-paths:jsondefs=artifact/src/product/jsondefs',
                 '--dointf-output-dir=artifact/src/product/python.gen',
                 '--semantic-structure-identity-path-resolution-kind=SCHEMA_NAMESPACE_ID_OR_FAILURE',
                 '--semantic-name-conflict-resolution-kind=SEMANTIC_NAME_IDENTITY_HASH_PART_POSTFIX']) == 0
    output = artifact / 'src/product/python.gen/demo'
    enum = output / 'common/aing_items_inheritance_policy_1.py'
    assert enum.is_file()
    model = (output / 'aiig_model_1.py').read_text()
    assert 'def getFirst(self) -> AIngItemsInheritancePolicy_1:' in model
    assert 'def getSecond(self) -> AIngItemsInheritancePolicy_1:' in model


def test_selected_anchor_across_packages_uses_final_public_contract(tmp_path, monkeypatch):
    """Two schema-scoped anchors with equal local names resolve without prior generation."""
    import json
    from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import main
    locTool = next(p for p in Path(__file__).resolve().parents if p.name == 'pub.tool.General')
    for locPath in (locTool / 'generators/code/profile/algites/src/product/config',
                    locTool / 'generators/code/defscodegen/intf/src/product/config',
                    *(locTool.parent / 'pub.lib.General').glob('**/src/product/config')):
        monkeypatch.syspath_prepend(str(locPath))
    locRoot = tmp_path / 'artifact/src/product/jsondefs/demo'
    locRoot.mkdir(parents=True)
    (tmp_path / 'artifact/modustro-artifact.yml').touch()
    locProperties = {}
    for locName in ('first', 'second'):
        locFolder = locRoot / locName
        locFolder.mkdir()
        locUri = 'https://example.org/demo/' + locName + '/content_1.jsondef.schema.json'
        (locFolder / 'content_1.jsondef.schema.json').write_text(json.dumps({
            '$id': locUri, 'x-algites-schema-id': 'demo.' + locName, 'x-algites-schema-version': 1,
            '$defs': {locName.capitalize() + 'Content': {'$anchor': 'EmbeddedContent', 'type': 'object',
                                          'properties': {'Value': {'type': 'string'}}}}}))
        locProperties[locName.capitalize()] = {'$ref': locUri + '#EmbeddedContent'}
    (locRoot / 'model_1.jsondef.schema.json').write_text(json.dumps({
        '$id': 'https://example.org/demo/model_1.jsondef.schema.json',
        'x-algites-schema-id': 'demo.model', 'x-algites-schema-version': 1,
        'type': 'object', 'properties': locProperties}))
    assert main([f'--repository-root={tmp_path}',
                 '--defs-input-paths:jsondefs=artifact/src/product/jsondefs',
                 '--dointf-output-dir=artifact/src/product/python.gen']) == 0
    locOutput = tmp_path / 'artifact/src/product/python.gen/demo'
    locModel = (locOutput / 'aiig_model_1.py').read_text()
    for locName in ('first', 'second'):
        assert (locOutput / locName / ('aiig_' + locName + '_content_1.py')).is_file()
        assert 'demo.' + locName + '.aiig_' + locName + '_content_1' in locModel
        assert 'def get' + locName.capitalize() + '(self) -> AIig' + locName.capitalize() + 'Content_1:' in locModel
    assert 'AIxPendingAnchor' not in locModel


def test_selected_xml_collection_wrapper_across_packages(tmp_path, monkeypatch):
    """A selected/imported wrapper has no nominal contract but keeps its item QName."""
    from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import main
    locTool = next(p for p in Path(__file__).resolve().parents if p.name == 'pub.tool.General')
    for locPath in (locTool / 'generators/code/profile/algites/src/product/config',
                    locTool / 'generators/code/defscodegen/intf/src/product/config',
                    *(locTool.parent / 'pub.lib.General').glob('**/src/product/config')):
        monkeypatch.syspath_prepend(str(locPath))
    locRoot = tmp_path / 'artifact/src/product/xmldefs/demo'
    locOwner = locRoot / 'owner'
    locOwner.mkdir(parents=True)
    (tmp_path / 'artifact/modustro-artifact.yml').touch()
    locUri = 'https://example.org/demo/owner/ids_1.xsd'
    locDialect = ('https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/tool/codegen/'
                  'defs/xmlmetadef/annotations/collection-annotations_1.xmlmetadef.xsd')
    (locOwner / 'ids_1.xsd').write_text(f'''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
        xmlns:d="{locDialect}" xmlns:t="{locUri}" targetNamespace="{locUri}"
        elementFormDefault="qualified">
      <xs:simpleType name="Id"><xs:restriction base="xs:string">
        <xs:minLength value="1"/></xs:restriction></xs:simpleType>
      <xs:complexType name="Ids"><xs:annotation><xs:appinfo>
        <d:x-algites-defscodegen-collection-wrapper>true</d:x-algites-defscodegen-collection-wrapper>
      </xs:appinfo></xs:annotation><xs:sequence>
        <xs:element name="Item" type="t:Id" minOccurs="1" maxOccurs="3"/>
      </xs:sequence></xs:complexType>
      <xs:complexType name="Ordinary"><xs:sequence>
        <xs:element name="Value" type="xs:string"/>
      </xs:sequence></xs:complexType></xs:schema>''')
    (locRoot / 'model_1.xsd').write_text(f'''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
        xmlns:t="{locUri}" targetNamespace="urn:consumer" elementFormDefault="unqualified">
      <xs:import namespace="{locUri}" schemaLocation="{locUri}"/>
      <xs:complexType name="Model"><xs:sequence>
        <xs:element name="Ids" type="t:Ids" minOccurs="0"/>
        <xs:element name="Ordinary" type="t:Ordinary"/>
      </xs:sequence></xs:complexType></xs:schema>''')
    assert main([f'--repository-root={tmp_path}',
                 '--dointf-naming-convention=algites-python-gen-intf-versioned-file-name_1',
                 '--output-enum-technology-naming-convention=algites-python-gen-enum-versioned-file-name_1',
                 '--common-codegen-naming-convention=algites-python-codegen-common_1',
                 '--defs-codegen-naming-convention=algites-python-defscodegen-standard_1',
                 '--naming-conventions-file:sourcecode=classpath:algites-python-name-conventions.yml',
                 '--naming-conventions-file:codegen_common=classpath:algites-python-common-codegen-conventions.yml',
                 '--naming-conventions-file:codegen_defs=classpath:algites-python-defs-codegen-conventions.yml',
                 '--defs-dependency-paths=artifact/src/product/xmldefs',
                 '--defs-input-paths:xmldefs=artifact/src/product/xmldefs',
                 '--dointf-output-dir=artifact/src/product/python.gen']) == 0
    locOutput = tmp_path / 'artifact/src/product'
    import importlib
    import sys
    from typing import get_args, get_origin, get_type_hints
    from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList

    monkeypatch.syspath_prepend(str(locOutput / 'python.gen'))
    # The fixture uses a top-level namespace package; remove its modules after use.
    locPrevious = set(sys.modules)
    try:
        locModel = importlib.import_module('demo.aiig_model_1').AIigModel_1
        locOrdinary = importlib.import_module('demo.owner.aiig_ordinary_1').AIigOrdinary_1
        locGetter = locModel.getIdsList
        locReturn = get_type_hints(locGetter)['return']
        assert get_origin(locReturn) is AIiBoundedList
        assert get_args(locReturn) == (str,)
        locXml = AIsAnnotationRegistry.getDeclaredAnnotation(locGetter, AIaDataObjectFieldXmlSchema)
        assert locXml.collection_item_element_name == 'Item'
        assert locXml.collection_item_element_namespace == locUri
        locField = AIsAnnotationRegistry.getDeclaredAnnotation(locGetter, AIaDataObjectField)
        assert (locField.min_item_count, locField.max_item_count) == (1, 3)
        assert get_type_hints(locModel.getOrdinary, localns={'AIigOrdinary_1': locOrdinary})['return'] is locOrdinary
    finally:
        for locName in set(sys.modules) - locPrevious:
            if locName == 'demo' or locName.startswith('demo.'):
                sys.modules.pop(locName, None)
    assert not list(locOutput.rglob('AIigIds_1.java'))
    assert not list(locOutput.rglob('aiig_ids_1.py'))


def test_selected_root_registry_across_packages_and_versions(tmp_path, monkeypatch):
    """Unanchored roots and named pointers resolve before either package is emitted."""
    import json
    from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import main
    tool = next(p for p in Path(__file__).resolve().parents if p.name == 'pub.tool.General')
    for path in (tool / 'generators/code/profile/algites/src/product/config',
                 tool / 'generators/code/defscodegen/intf/src/product/config',
                 *(tool.parent / 'pub.lib.General').glob('**/src/product/config')):
        monkeypatch.syspath_prepend(str(path))
    root = tmp_path / 'artifact/src/product/jsondefs/demo'
    owner = root / 'owner'
    owner.mkdir(parents=True)
    (tmp_path / 'artifact/modustro-artifact.yml').touch()
    for version in (1, 2):
        (owner / f'revision_{version}.jsondef.schema.json').write_text(json.dumps({
            '$id': f'https://example.org/demo/owner/revision_{version}.jsondef.schema.json',
            'x-algites-schema-id': 'demo.revision', 'x-algites-schema-version': version,
            'type': 'object', 'properties': {
                'Value': {'type': 'integer'},
                'Model': {'$ref': '../model_1.jsondef.schema.json'}},
            '$defs': {'Detail': {'type': 'object', 'properties': {'Text': {'type': 'string'}}}}}))
    (root / 'model_1.jsondef.schema.json').write_text(json.dumps({
        '$id': 'https://example.org/demo/model_1.jsondef.schema.json',
        'x-algites-schema-id': 'demo.model', 'x-algites-schema-version': 1,
        'type': 'object', 'properties': {
            'First': {'$ref': 'owner/revision_1.jsondef.schema.json'},
            'Second': {'$ref': 'owner/revision_2.jsondef.schema.json'},
            'Detail': {'$ref': 'owner/revision_1.jsondef.schema.json#/$defs/Detail'}}}))
    arguments = [f'--repository-root={tmp_path}']
    for language in ('python',):
        arguments.extend([
            f'--defs-input-paths:jsondefs=artifact/src/product/jsondefs',
            f'--dointf-output-dir=artifact/src/product/{language}.gen',
            f'--dointf-naming-convention=algites-{language}-gen-intf-versioned-file-name_1',
            f'--output-enum-technology-naming-convention=algites-{language}-gen-enum-versioned-file-name_1',
            f'--common-codegen-naming-convention=algites-{language}-codegen-common_1',
            f'--defs-codegen-naming-convention=algites-{language}-defscodegen-standard_1',
            f'--naming-conventions-file:sourcecode=classpath:algites-{language}-name-conventions.yml',
            f'--naming-conventions-file:codegen_common=classpath:algites-{language}-common-codegen-conventions.yml',
            f'--naming-conventions-file:codegen_defs=classpath:algites-{language}-defs-codegen-conventions.yml'])
    assert main(arguments) == 0
    output = tmp_path / 'artifact/src/product/python.gen/demo'
    model = (output / 'aiig_model_1.py').read_text()
    assert 'AIigRevision_1' in model and 'AIigRevision_2' in model and 'AIigDetail_1' in model
    assert 'demo.owner.aiig_revision_1' in model and 'demo.owner.aiig_revision_2' in model
    assert 'AIigModel_1' in (output / 'owner/aiig_revision_1.py').read_text()
    assert not (tmp_path / 'artifact/src/product/java.gen').exists()
    assert 'AIxPendingContract' not in model
    # A duplicate published document URI must fail before replacing any outputs.
    (owner / 'duplicate_1.jsondef.schema.json').write_text(
        (owner / 'revision_1.jsondef.schema.json').read_text())
    try:
        main(arguments)
    except ValueError as exc:
        assert 'Duplicate schema URI' in str(exc)
    else:
        raise AssertionError('Duplicate document URI was accepted')
    assert (output / 'aiig_model_1.py').read_text() == model


def test_selected_dependency_documents_follow_actual_references():
    """An alternate representation is not an implicit dependency of each batch."""
    from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import SchemaRegistry
    from eu.algites.tool.codegen.defs.impl.standard.canonical_pipeline import AIcdDefsCodegenSourceDocument as Doc
    from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import AIngSourceInputKind_1 as Kind

    def document(kind, resource, uri, reference=None):
        content = {'$id': uri, 'type': 'object', 'properties': {}}
        if reference:
            content['properties']['Dependency'] = {'$ref': reference}
        return Doc(kind, resource, content)

    registry = SchemaRegistry([])
    root = document(Kind.YAMLDEFS, 'root.yaml', 'https://example.org/root.yaml', 'dependency.yaml')
    dependency = document(Kind.YAMLDEFS, 'dependency.yaml', 'https://example.org/dependency.yaml', 'leaf.json')
    leaf = document(Kind.JSONDEFS, 'leaf.json', 'https://example.org/leaf.json', 'root.yaml')
    alternate = document(Kind.JSONDEFS, 'root.json', 'https://example.org/root.json')
    for item in (root, dependency, leaf, alternate):
        registry.documents[item.resource] = item
        registry._register(item)
    assert registry.dependencies_for((root,)) == [dependency, leaf]


def test_identity_profiles_use_publication_location_only_as_fallback(tmp_path, monkeypatch):
    import json
    from eu.algites.lib.naming.convention.impl.standard.aic_name_convention_catalog import AIcNameConventionCatalog
    from eu.algites.tool.codegen.defs.impl.cli import canonical_defs_codegen_cli as cli

    local = tmp_path / 'model_7.jsondef.schema.json'
    public = 'https://defs.dev.algites.eu/api/jsondefs/eu/example/model_2.jsondef.schema.json'
    declared = 'https://defs.dev.algites.eu/api/jsondefs/eu/example/model_3.jsondef.schema.json'
    locations = tmp_path / 'locations.properties'
    locations.write_text(f'{declared}={public}\n')
    profile = 'algites-jsondef-schema-versioned-identity_1'
    catalog = AIcNameConventionCatalog.load_resource('algites-jsondef-name-conventions.yml')
    monkeypatch.setattr(cli, 'resolve_naming_catalog', lambda *args: catalog)
    setting = {'profile': 'algites-jsondef-schema-versioned-file-name_1',
               'identity_from_source_location_profile': 'algites-jsondef-schema-versioned-source-location-identity_1',
               'identity_from_identifier_profile': profile}
    inputs = [{'kind': 'jsondefs', 'path': local.name}]
    def load(content):
        local.write_text(json.dumps(content))
        return cli._documents(tmp_path, inputs, tmp_path / 'manifest.json',
                              {'jsondefs': setting}, locations_file=locations)[0]
    assert load({'$id': declared}).effective_schema_identity().schema_version == '3'
    fallback = load({'x-algites-schema-source-location': public})
    assert fallback.effective_schema_identity().schema_version == '2'
    assert fallback.schema_identity_key.schema_path_components == ('eu', 'example')
    assert fallback.schema_identity_key.schema_path_prefix == 'defs.dev.algites.eu'
    with pytest.raises(ValueError):
        load({'$id': 'invalid'})
    del setting['identity_from_identifier_profile']
    assert load({'$id': declared}).effective_schema_identity().schema_version == '2'
    locations.write_text(f'{declared}={public}\n{declared}={declared}\n')
    with pytest.raises(ValueError, match='duplicate schema identifier'):
        load({})


def test_selected_xml_dependencies_follow_namespace_and_relative_imports():
    from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import SchemaRegistry
    from eu.algites.tool.codegen.defs.impl.standard.canonical_pipeline import AIcdDefsCodegenSourceDocument as Doc
    from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import AIngSourceInputKind_1 as Kind

    def document(resource, namespace, imports):
        content = f'<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" targetNamespace="{namespace}">{imports}</xs:schema>'
        return Doc(Kind.XMLDEFS, resource, content)

    registry = SchemaRegistry([])
    root = document('root.xsd', 'urn:root', '<xs:import namespace="urn:dependency" schemaLocation="https://mirror.example.org/other.xsd"/>')
    dependency = document('sub/dependency.xsd', 'urn:dependency', '<xs:import schemaLocation="leaf.xsd"/>')
    leaf = document('sub/leaf.xsd', '', '<xs:import namespace="urn:root"/>')
    unrelated = document('unrelated.xsd', 'urn:unrelated', '')
    for item in (root, dependency, leaf, unrelated):
        registry.documents[item.resource] = item
        registry._register(item)
    assert registry.dependencies_for((root,)) == [dependency, leaf]


@pytest.mark.parametrize('kind', ['jsondefs', 'yamldefs', 'xmldefs'])
def test_external_schema_kind_uses_explicit_identity_profile(tmp_path, kind):
    from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import _classify_dependency
    from eu.algites.tool.codegen.defs.impl.standard.schema_reference_resolver import ResolvedSchema

    identifier = 'https://example.org/model_2'
    content = (f'<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" targetNamespace="{identifier}"/>'
               if kind == 'xmldefs' else '{"$id":"' + identifier + '"}')
    resolved = ResolvedSchema(identifier, content.encode(), 'cache/wrong.yamldef.schema.json')
    manifest = {'input_naming': {kind: {'identity_from_identifier_profile': 'standard-schema-identity_1'}}}
    document = _classify_dependency(resolved, manifest, tmp_path / 'manifest.json')
    assert document.kind.value.lower() == kind
    assert document.schema_identity_key.schema_name == 'model'
    assert document.schema_identity_key.schema_version == '2'


@pytest.mark.parametrize('kinds,content,code', [
    ((), {'$id': 'urn:example:model_2'}, '00757'),
    (('xmldefs',), {'$id': 'urn:example:model_2'}, '00757'),
    (('jsondefs', 'yamldefs'), {'$id': 'urn:example:model_2'}, '00758'),
    (('xmldefs',), '<definitions xmlns="http://schemas.xmlsoap.org/wsdl/"/>', '00759'),
    (('jsondefs',), [], '00759'),
])
def test_external_schema_kind_rejects_invalid_candidates(tmp_path, kinds, content, code):
    from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import _classify_dependency_content

    manifest = {'input_naming': {kind: {'identity_from_identifier_profile': 'standard-schema-identity_1'}
                                 for kind in kinds}}
    with pytest.raises(ValueError, match='ALG-CDG-DEFS-ERR-' + code):
        _classify_dependency_content('urn:example:model_2', content, manifest, tmp_path / 'manifest.json')


def test_external_schema_kind_uses_official_location(tmp_path):
    from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import _classify_dependency_content

    manifest = {'input_naming': {'yamldefs': {'identity_from_source_location_profile': 'standard-schema-identity_1'}}}
    document = _classify_dependency_content('cache/other.json',
        {'x-algites-schema-source-location': 'https://example.org/model_2'}, manifest, tmp_path / 'manifest.json')
    assert document.kind.value.lower() == 'yamldefs'
    assert document.schema_identity_key.schema_version == '2'



def test_primary_schema_requires_explicit_identity_profile(tmp_path):
    from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import _documents

    source = tmp_path / 'model_2.jsondef.schema.json'
    source.write_text('{"$id":"https://example.org/model_2"}', encoding='utf-8')
    inputs = [{'kind': 'jsondefs', 'path': source.name}]
    input_naming = {'jsondefs': {'profile': 'algites-jsondef-schema-versioned-file-name_1'}}
    with pytest.raises(ValueError, match='ALG-CDG-DEFS-ERR-00756'):
        _documents(tmp_path, inputs, tmp_path / 'manifest.json', input_naming)


def test_manifest_compilation_plans_python_enum(tmp_path, monkeypatch):
    """The native Python path must allocate and publish a standalone enum."""
    import json
    import runpy
    from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import main
    tool = next(p for p in Path(__file__).resolve().parents if p.name == 'pub.tool.General')
    for path in (tool / 'generators/code/profile/algites/src/product/config',
                 tool / 'generators/code/defscodegen/intf/src/product/config'):
        monkeypatch.syspath_prepend(str(path))
    for path in (tool.parent / 'pub.lib.General').glob('**/src/product/config'):
        monkeypatch.syspath_prepend(str(path))
    artifact = tmp_path / 'artifact'
    source = artifact / 'src/product/jsondefs/demo'
    source.mkdir(parents=True)
    (artifact / 'modustro-artifact.yml').touch()
    (source / 'status_1.jsondef.schema.json').write_text(json.dumps({
        '$id': 'https://defs.dev.algites.eu/api/jsondefs/demo/status_1.jsondef.schema.json',
        'type': 'string', 'enum': ['ready', 'pending']}))
    assert main([f'--repository-root={tmp_path}',
                 '--defs-codegen-naming-convention=algites-python-defscodegen-standard_1',
                 '--defs-input-paths:jsondefs=artifact/src/product/jsondefs',
                 '--dointf-output-dir=artifact/src/product/python.gen']) == 0
    namespace = runpy.run_path(str(artifact / 'src/product/python.gen/demo/aing_status_1.py'))
    assert {member.value for member in namespace['AIngStatus_1']} == {'ready', 'pending'}


@pytest.mark.parametrize('option,diagnostic', [
    ('--dointf-naming-convention:python=old', 'ALG-CDG-DEFS-ERR-00034'),
    ('--dointf-output-dir:java=artifact/src/product/java.gen', 'ALG-CDG-DEFS-ERR-00034'),
    ('--technology-dointf-output-dir:python=missing', 'ALG-CDG-DEFS-ERR-00034'),
    ('--schema-input-dir:xmldefs=missing', 'ALG-CDG-DEFS-ERR-00034'),
    ('--defs-input-paths=missing', 'ALG-CDG-DEFS-ERR-00033'),
    ('--defs-dependency-paths:java=missing', 'ALG-CDG-DEFS-ERR-00033'),
    ('--defs-dependency-artifacts:java=missing', 'ALG-CDG-DEFS-ERR-00033'),
    ('--defs-input-paths:java=missing', 'ALG-CDG-DEFS-ERR-00033'),
    ('--defs-input-artifacts:java=missing', 'ALG-CDG-DEFS-ERR-00033'),
])
def test_native_only_python_cli(tmp_path, option, diagnostic):
    from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import main
    with pytest.raises(ValueError, match=diagnostic):
        main([f'--repository-root={tmp_path}',
              '--dointf-output-dir=artifact/src/product/python.gen', option])
    assert not (tmp_path / 'artifact').exists()
