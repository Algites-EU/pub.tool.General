"""Regression coverage for mandatory shared Defs interfaces and XML parent indexing.

The tests use the public input/output naming catalogs and real XSD/JSONDEFS/
YAMLDEFS schemas; no generated source is manually edited.
"""
from __future__ import annotations

from collections import defaultdict
import json
import re
from pathlib import Path

import pytest

from test_canonical_native_cli import _manifest, LIB, TOOL
from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import (
    _coalesce_equivalent_enum_sources, _existing_contracts,
    _merge_common_contract, _native_contract_resolver, prepare,
)


def _common_manifests(tmp_path):
    """Select real naming-conventions schemas across the three formats."""
    paths = []
    for kind, extension in (
        ('jsondefs', 'jsondef.schema.json'),
        ('yamldefs', 'yamldef.schema.json'),
        ('xmldefs', 'xsd'),
    ):
        parent = tmp_path / kind
        manifest, _ = _manifest(parent)
        source = (LIB / 'naming/convention/model/src/product' / kind
                  / 'eu/algites/lib/naming/convention'
                  / ('common-naming-conventions_1.' + extension))
        data = json.loads(manifest.read_text())
        data['repository_root'] = str(LIB)
        data['inputs'] = [{'kind': kind, 'path': source.relative_to(LIB).as_posix()}]
        data['package_name'] = 'eu.algites.lib.naming.convention'
        data['reference_roots'] = [str(root) for repo in (LIB, TOOL)
                                   for root in repo.glob('**/src/product/*defs') if root.is_dir()]
        # Use the declared, versioned identities of each schema format.
        for input_kind, setting in data['input_naming'].items():
            technology = input_kind.removesuffix('s')
            setting['identity_from_identifier_profile'] = f'algites-{technology}-schema-versioned-identity_1'
            setting['identity_from_source_location_profile'] = f'algites-{technology}-schema-versioned-source-location-identity_1'
        # Python DefsCodegen emits Python contracts only.
        data['profiles'] = {'python': data['profiles']['python']}
        data['output_dirs'] = {'python': data['output_dirs']['python']}
        conventions = data['output_compositions']['python']
        conventions.update({
            'nested_interface': 'algites-python-gen-intf-nested-type-name_1',
            'nested_enum': 'algites-python-gen-enum-nested-type-name_1',
        })
        data['output_compositions'] = {'python': conventions}
        manifest.write_text(json.dumps(data))
        paths.append(manifest)
    return paths


def test_three_representations_share_one_common_contract_and_compile(tmp_path):
    """No last-writer-wins common projection; all representations still compile."""
    outputs = {}
    contexts = defaultdict(list)
    manifests = _common_manifests(tmp_path)
    for manifest in manifests:
        _, files, common = prepare(manifest, include_common_context=True)
        for path, definition in common.items():
            contexts[path].append(definition)
        for path, source in files.items():
            if path in common:
                continue
            if path in outputs:
                outputs[path] = _coalesce_equivalent_enum_sources(outputs[path], source, path)
            else:
                outputs[path] = source
    outputs = {path: item.content for path, item in outputs.items()}
    for path, definitions in contexts.items():
        assert path not in outputs
        outputs[path] = _merge_common_contract(path, definitions)
    assert outputs and all(path.endswith('.py') for path in outputs)
    # NameComposition.Content is an embedded CHOICE in every source format.
    # The common contract must retain all three wire-placement annotations;
    # otherwise the SDO reader expects an artificial Content wrapper.
    import ast
    composition = next(source for source in outputs.values()
                       if 'class AIigNameComposition_1(' in source
                       and 'def getContent(' in source)
    contract = next(node for node in ast.parse(composition).body
                    if isinstance(node, ast.ClassDef) and node.name == 'AIigNameComposition_1')
    getter = next(node for node in contract.body
                  if isinstance(node, ast.FunctionDef) and node.name == 'getContent')
    embedded = {decorator.func.id for decorator in getter.decorator_list
                if isinstance(decorator, ast.Call) and isinstance(decorator.func, ast.Name)
                and any(keyword.arg == 'embedded' and isinstance(keyword.value, ast.Constant)
                        and keyword.value.value is True for keyword in decorator.keywords)}
    assert {'AIaDataObjectFieldJsonSchema', 'AIaDataObjectFieldYamlSchema',
            'AIaDataObjectFieldXmlSchema'} <= embedded
    # Resolve the three schema identities from the actual emitted contracts.
    source_tree = tmp_path / 'generated'
    for path, source in outputs.items():
        output = source_tree / path
        output.parent.mkdir(parents=True, exist_ok=True)
        output.write_text(source)
    resolver = _native_contract_resolver(json.loads(manifests[0].read_text()), manifests[0])
    contracts = _existing_contracts((source_tree / json.loads(manifests[0].read_text())["output_dirs"]["python"],), None, native_resolver=resolver)
    identities = {key: value for key, value in contracts.items()
                  if isinstance(key, str) and 'common-naming-conventions_1.' in key
                  and value.get('python_type') == 'AIigCommonNamingConventions_1'}
    for kind in ('jsondefs', 'yamldefs', 'xmldefs'):
        assert any('/' + kind + '/' in key for key in identities), (kind, identities)
    assert len({value['identity'] for value in identities.values()}) == 1
    assert len({value['python_module'] for value in identities.values()}) == 1
    for path, source in outputs.items():
        if path.endswith('.py'):
            compile(source, path, 'exec')


def _xml_reference_files(tmp_path):
    """Materialize realistic Defs read-only interface headers, without old schemaId."""
    ns = 'https://defs.dev.algites.eu/api/xmldefs/eu/algites/lib/naming/convention/common-naming-conventions_1.xsd'
    pkg = 'eu/algites/lib/naming/convention'
    java = tmp_path / 'intf/src/product/java.gen' / pkg
    py = tmp_path / 'intf/src/product/python.gen' / pkg
    java.mkdir(parents=True)
    py.mkdir(parents=True)
    (java / 'AIigCommonNamingConventions_1.java').write_text(
        'package eu.algites.lib.naming.convention;\n'
        '@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema('
        'definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, '
        f'namespace = "{ns}", namespaceLocalName = "CommonNamingConventions")\n'
        '@eu.algites.lib.data.dataobject.AIaDataObject(description = "CommonNamingConventions")\n'
        'public interface AIigCommonNamingConventions_1 '
        'extends '
        'eu.algites.lib.data.dataobject.AIiDataObject {}\n')
    (py / 'aiig_common_naming_conventions_1.py').write_text(
        'from .aiig_common_naming_conventions_1 import AIigCommonNamingConventions_1\n'
        'from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject\n'
        'from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject\n'
        'from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema\n'
        'from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind\n'
        '@AIcdDataObject(description="CommonNamingConventions")\n'
        '@AIaDataObjectXmlSchema('
        'definition_kind=AInXmlObjectDefinitionKind.TYPE, '
        f'namespace={ns!r}, namespace_local_name="CommonNamingConventions")\n'
        'class AIigCommonNamingConventions_1(AIiDataObject):\n    pass\n')
    return '{' + ns + '}CommonNamingConventions'


def test_external_xsd_contract_is_selected_without_generic_schema_id(tmp_path, native_contract_resolver):
    """The XML type's own annotation, not AIaDataObject, supplies identity."""
    key = _xml_reference_files(tmp_path)
    selected = _existing_contracts((tmp_path / "intf/src/product/python.gen",), frozenset({key}), native_resolver=native_contract_resolver)
    assert selected[key]['python_type'] == 'AIigCommonNamingConventions_1'
    assert selected[key]['python_module'].endswith('.aiig_common_naming_conventions_1')


def test_emission_does_not_duplicate_unified_contracts(tmp_path):
    """Three source dialects coalesce to one semantic read contract per name."""
    outputs, contexts = {}, defaultdict(list)
    for manifest in _common_manifests(tmp_path):
        _, produced, common = prepare(manifest, include_common_context=True)
        for path, source in produced.items():
            if path not in common:
                previous = outputs.get(path)
                outputs[path] = (source if previous is None else
                                 _coalesce_equivalent_enum_sources(previous, source, path))
        for path, definition in common.items():
            contexts[path].append(definition)
    outputs = {path: item.content for path, item in outputs.items()}
    for path, definitions in contexts.items():
        assert path not in outputs
        outputs[path] = _merge_common_contract(path, definitions)
    matches = [name for name in outputs if name.endswith('/aiig_common_naming_conventions_1.py')]
    assert len(matches) == 1, matches
    assert len(outputs) == len(set(outputs))


def test_format_constraint_is_not_a_scalar_storage_type_conflict():
    from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
        AIcgdResolutionTerminalTypeNode_1, AIngResolutionTerminalTypeNodeKind_1)
    from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import _combine_common_scalar
    locUri = AIcgdResolutionTerminalTypeNode_1(AIngResolutionTerminalTypeNodeKind_1.STRING, format='uri', min_length=1)
    locString = AIcgdResolutionTerminalTypeNode_1(AIngResolutionTerminalTypeNodeKind_1.STRING, min_length=1)
    locCommon = _combine_common_scalar([locUri, locString])
    assert locCommon.resolution_terminal_type_node_kind == AIngResolutionTerminalTypeNodeKind_1.STRING
    assert locCommon.format == '' and locCommon.min_length == 1
    assert _combine_common_scalar([locUri, locUri]).format == 'uri'
    with pytest.raises(ValueError, match='Conflicting scalar type'):
        _combine_common_scalar([locUri, AIcgdResolutionTerminalTypeNode_1(AIngResolutionTerminalTypeNodeKind_1.INTEGER)])


def test_codegen_diagnostic_providers_resolve_real_catalogs():
    """The source or installed test runtime must discover the actual providers."""
    from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text
    from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_fatal

    for identifier, argument, expected in (
        ('ALG-CDG-CMN-ERR-00001', 'test-technology', 'Unsupported technology: test-technology'),
        ('ALG-CDG-DEFS-ERR-00756', 'JSONDEFS', 'No schema identity naming convention configured for JSONDEFS'),
        ('ALG-CDG-SDO-ERR-00001', 'test-catalog', 'Naming catalog test-catalog not found'),
    ):
        assert expected in catalog_text(identifier, argument)
    fatal = catalog_fatal('ALG-CDG-DEFS-FTL-00040', ('TestType',))
    assert fatal.definition_id == 'ALG-CDG-DEFS-FTL-00040'
    assert 'Unresolvable semantic subpackage collision: TestType' in str(fatal)
