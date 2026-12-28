"""Regression coverage for mandatory shared Defs interfaces and XML parent indexing.

The tests use the public input/output naming catalogs and real XSD/JSONDEFS/
YAMLDEFS schemas; no generated source is manually edited.
"""
from __future__ import annotations

from collections import defaultdict
import json
import re
from pathlib import Path
import subprocess

import pytest

from test_canonical_native_cli import _manifest, LIB, TOOL
from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import (
    _coalesce_equivalent_enum_sources, _existing_contracts,
    _merge_common_contract, prepare,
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
        data['reference_roots'] = [str(LIB), str(TOOL)]
        data['versions'] = {}
        for language in ('java', 'python'):
            conventions = data['output_compositions'][language]
            # One common output naming role for all three schema dialects.
            # Per-format schema identities remain in annotations, not filenames.
            conventions['interface'] = f'algites-{language}-gen-intf-versioned-file-name_1'
            conventions['interface_file'] = f'algites-{language}-gen-intf-versioned-file_1'
        manifest.write_text(json.dumps(data))
        paths.append(manifest)
    return paths


def test_three_representations_share_one_common_contract_and_compile(tmp_path, native_contract_resolver):
    """No last-writer-wins common projection; all representations still compile."""
    outputs = {}
    contexts = defaultdict(list)
    for manifest in _common_manifests(tmp_path):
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
    java = {path: text for path, text in outputs.items() if path.endswith('.java')}
    python = {path: text for path, text in outputs.items() if path.endswith('.py')}
    # Resolve the three schema identities from the actual emitted contracts.
    source_tree = tmp_path / 'generated'
    for path, source in outputs.items():
        output = source_tree / path
        output.parent.mkdir(parents=True, exist_ok=True)
        output.write_text(source)
    contracts = _existing_contracts((source_tree,), native_resolver=native_contract_resolver)
    identities = [value for key, value in contracts.items()
                  if isinstance(key, str) and 'common-naming-conventions_1.' in key
                  and value.get('python_type') == 'AIigCommonNamingConventions_1']
    assert identities
    assert all(value['java'].endswith('.AIigCommonNamingConventions_1')
               for value in identities)
    assert len({value['python_module'] for value in identities}) == 1
    assert len({value['java'] for value in identities}) == 1
    for path, source in outputs.items():
        if path.endswith('.py'):
            compile(source, path, 'exec')
    source_tree = tmp_path / 'generated'
    for path, text in java.items():
        output = source_tree / path
        output.parent.mkdir(parents=True, exist_ok=True)
        output.write_text(text)
    roots = [str(path) for repo in (LIB, TOOL) for path in repo.rglob('src/product/java')]
    roots += [str(path) for repo in (LIB, TOOL) for path in repo.rglob('src/product/java.gen')]
    roots += [str(path) for repo in (LIB, TOOL) for path in repo.rglob('src/product/java.gen.boot')]
    result = subprocess.run(['javac', '-d', str(tmp_path / 'classes'),
                             '-sourcepath', ':'.join(roots),
                             *map(str, source_tree.rglob('*.java'))],
                            text=True, capture_output=True)
    assert result.returncode == 0, result.stderr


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
        '@eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectXmlSchema('
        'definitionKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlObjectDefinitionKind.TYPE, '
        f'namespace = "{ns}", namespaceLocalName = "CommonNamingConventions")\n'
        '@eu.algites.lib.data.dataobject.AIaDataObject(description = "CommonNamingConventions")\n'
        'public interface AIigCommonNamingConventions_1 '
        'extends AIigCommonNamingConventions_1, '
        'eu.algites.lib.data.dataobject.xmldefs.AIiXmlDataObject {}\n')
    (py / 'aiig_common_naming_conventions_1.py').write_text(
        'from .aiig_common_naming_conventions_1 import AIigCommonNamingConventions_1\n'
        'from eu.algites.lib.data.dataobject.xmldefs.aii_xml_data_object import AIiXmlDataObject\n'
        'from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject\n'
        'from eu.algites.lib.data.dataobject.xmldefs.aia_data_object_xml_schema import AIaDataObjectXmlSchema\n'
        'from eu.algites.lib.data.dataobject.xmldefs.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind\n'
        '@AIcdDataObject(description="CommonNamingConventions")\n'
        '@AIaDataObjectXmlSchema('
        'definition_kind=AInXmlObjectDefinitionKind.TYPE, '
        f'namespace={ns!r}, namespace_local_name="CommonNamingConventions")\n'
        'class AIigCommonNamingConventions_1(AIiXmlDataObject):\n    pass\n')
    return '{' + ns + '}CommonNamingConventions'


def test_external_xsd_contract_is_selected_without_generic_schema_id(tmp_path, native_contract_resolver):
    """The XML type's own annotation, not AIaDataObject, supplies identity."""
    key = _xml_reference_files(tmp_path)
    selected = _existing_contracts((tmp_path,), frozenset({key}), native_resolver=native_contract_resolver)
    assert selected[key]['java'].endswith('.AIigCommonNamingConventions_1')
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
    for suffix in ('AIigCommonNamingConventions_1.java',
                   'aiig_common_naming_conventions_1.py'):
        matches = [name for name in outputs if name.endswith('/' + suffix)]
        assert len(matches) == 1, (suffix, matches)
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
