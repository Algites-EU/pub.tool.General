"""Opt-in native canonical Defs CLI, separate from the historical .old CLI.

This CLI exercises the new schema frontend + validation + source emitter end to
end for the explicitly supported contract subset. Naming catalogs and all
source roots are supplied by a checked-in JSON manifest. No legacy generator
is called, and generated files are only written in owned *.gen roots. The
historical bootstrap remains unchanged until full schema parity is verified.
"""
from __future__ import annotations

from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_fatal as _catalog_fatal

from eu.algites.tool.codegen.defs.impl.standard.ais_defs_codegen_diagnostic_ids import AIsDefsCodegenDiagnosticIds
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text as _catalog_text, catalog_validation as _catalog_validation

import argparse
import ast
import hashlib
import json
import os
import re
from pathlib import Path
import tempfile
import xml.etree.ElementTree as ET
from urllib.parse import urljoin
from typing import Any, Mapping
from collections import defaultdict

import yaml

from eu.algites.tool.codegen.common.naming_profiles import (
    resolve_codegen_naming_profiles, with_external_sourcecode_conventions)
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    AIcgdEnum_1, AIngSourceInputKind_1,
    AIcgdElementList_1, AIcgdElement_1, AIcgdList_1, AIcgdMap_1,
    AIcgdResolutionTerminalTypeNode_1, replace as model_replace)
from eu.algites.tool.codegen.defs.impl.standard.schema_reference_resolver import (
    SchemaReferenceResolver)
from eu.algites.tool.codegen.defs.impl.standard.canonical_schema_frontend import is_plain_scalar_schema, is_xml_collection_wrapper
from eu.algites.tool.codegen.defs.impl.standard.canonical_pipeline import (
    AIcDefsCodegenCanonicalPipeline, AIcdDefsCodegenSourceDocument)
from eu.algites.tool.codegen.defs.impl.standard.canonical_semantic_identity import (
    describe, allocate, Candidate, Assignment, concrete_identity, logical_identity, SemanticStructureIdentityPathResolutionKind,
    SemanticNameConflictResolutionKind, SyntheticTypeNameDisambiguationKind)
from eu.algites.tool.codegen.defs.impl.standard.canonical_source_emitter import (
    AIcdDefsCodegenEmissionName, AIcDefsCodegenCanonicalSourceEmitter)

_KINDS = {'xmldefs': AIngSourceInputKind_1.XMLDEFS,
          'jsondefs': AIngSourceInputKind_1.JSONDEFS,
          'yamldefs': AIngSourceInputKind_1.YAMLDEFS}
_ALLOWED_SUFFIXES = {'xmldefs': '.xsd', 'jsondefs': '.jsondef.schema.json',
                     'yamldefs': '.yamldef.schema.json'}


def _read_document(path: Path) -> Mapping[str, Any]:
    """Read a JSON or YAML mapping, rejecting scalar/sequence configurations."""
    if path.suffix == '.json':
        value = json.loads(path.read_text(encoding='utf-8'))
    else:
        value = yaml.safe_load(path.read_text(encoding='utf-8'))
    if not isinstance(value, Mapping):
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00055__EXPECTED_MAPPING_DOCUMENT_IN, f'{path}'))
    return value


def _selected_file(manifest_file: Path, configured: str) -> Path:
    """Resolve an explicit catalog path without repository-specific defaults."""
    path = Path(configured)
    return (path if path.is_absolute() else manifest_file.parent / path).resolve()


def _inside(root: Path, configured: str, *, generated: bool = False) -> Path:
    """Require a repository-internal, non-symlink destination/source directory."""
    path = (root / configured).absolute()
    if not path.is_relative_to(root) or path.resolve() != path or path.is_symlink():
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00056__PATH_ESCAPES_REPOSITORY_OR_TRAVERSES_A_SYMLINK, f'{configured}'))
    if generated and not any(part.endswith('.gen') for part in path.relative_to(root).parts):
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00057__OUTPUT_DIRECTORY_IS_NOT_A_GENERATED_SOURCE_ROOT, f'{configured}'))
    return path


def _profile(manifest_file: Path, setting: Mapping[str, str]):
    """Resolve one target's Common/Defs profile plus explicit source-code catalog."""
    if 'sdo_file' in setting or 'sdo_id' in setting:
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00058__SDO_NAMING_BELONGS_TO_THE_INDEPENDENT_SDO_CODEGEN_NOT))
    common = _read_document(_selected_file(manifest_file, setting['common_file']))
    defs = _read_document(_selected_file(manifest_file, setting['defs_file']))
    external = _read_document(_selected_file(manifest_file, setting['sourcecode_catalog']))
    profile = resolve_codegen_naming_profiles(common, setting['common_id'],
                                               defs, setting['defs_id'])
    return with_external_sourcecode_conventions(profile, external)


def _documents(repository: Path, inputs: list[dict[str, str]],
               manifest_file: Path, input_naming: Mapping[str, Any], package_name: str = ""):
    """Read typed source schemas with exact repository-relative provenance."""
    from eu.algites.lib.naming.convention.impl.standard.aic_name_convention_catalog import (
        AIcNameConventionCatalog)
    catalogs = {}
    for kind in {entry['kind'].lower() for entry in inputs}:
        setting = input_naming.get(kind)
        if not isinstance(setting, Mapping) or set(setting) != {'catalog', 'profile'}:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00069__MISSING_EXPLICIT_SOURCE_FILENAME_NAMING_CATALOG_PROFILE_FOR, f'{kind}'))
        catalog_file = _selected_file(manifest_file, setting['catalog'])
        catalogs[kind] = (AIcNameConventionCatalog.load(catalog_file), setting['profile'])
    documents = []
    for entry in inputs:
        kind = entry['kind'].lower()
        if kind not in _KINDS:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00070__UNKNOWN_CANONICAL_INPUT_TECHNOLOGY, f'{kind}'))
        filename = entry['path']
        if not filename.endswith(_ALLOWED_SUFFIXES[kind]):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00071__UNEXPECTED_SCHEMA_EXTENSION, f'{kind}', f'{filename}'))
        file = _inside(repository, filename)
        if not file.is_file():
            raise FileNotFoundError(file)
        content = (file.read_text(encoding='utf-8') if kind == 'xmldefs'
                   else _read_document(file))
        catalog, selected = catalogs[kind]
        parsed = catalog.recognize_filename(file.name, {selected})
        if parsed is None or not parsed.variables.get('identifier') or not parsed.variables.get('version'):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00072__FILENAME_DOES_NOT_MATCH_CONFIGURED_PROFILE_WITH_IDENTIFIER_AND, f'{file}', f'{kind}', f'{selected!r}'))
        variables = parsed.variables
        source_identifier_convention = catalog.identifier_convention(selected, 'file_name_stem')
        root_name = catalog.format(selected, 'type_name', variables,
                                   source_identifier_convention)
        version = variables['version']
        if kind == 'xmldefs':
            declared_version = ET.fromstring(content).attrib.get('x-algites-schema-version')
            if declared_version and str(declared_version) != version:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00088__XS_SCHEMA_X_ALGITES_SCHEMA_VERSION_DOES_NOT_MATCH, f'{file}', f'{declared_version!r}', f'{version!r}'))
        if isinstance(content, Mapping):
            declared_version = content.get('x-algites-schema-version')
            if declared_version is not None and str(declared_version) != version:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00089__X_ALGITES_SCHEMA_VERSION_DOES_NOT_MATCH_FILENAME_VERSION, f'{file}', f'{declared_version!r}', f'{version!r}'))
        documents.append(AIcdDefsCodegenSourceDocument(_KINDS[kind],
            file.relative_to(repository).as_posix(), content, root_name, version,
            (package_name.replace(".", "/") + "/" + variables["identifier"]) if package_name else ""))
    if not documents:
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00059__AT_LEAST_ONE_INPUT_SCHEMA_IS_REQUIRED))
    return tuple(documents)


def _names(declarations, versions: Mapping[str, str], profile, compositions: Mapping[str, str],
           language: str, documents=(), assignments=None) -> dict[str, tuple[str, str]]:
    """Use selected catalog compositions to form exact names for every TYPE."""
    result = {}
    source_versions = {source.resource: source.source_version for source in documents
                       if source.source_version}
    for declaration in declarations:
        enum = isinstance(declaration.structure, AIcgdEnum_1)
        role = 'enum' if enum else 'interface'
        # The filename-profile version has priority over the manifest wildcard
        # for *every* declaration, including embedded synthetic TYPE nodes.
        source_paths = {binding.source_resource
                        for bindings in declaration.source_bindings.values()
                        for binding in bindings}
        selected_versions = {source_versions[path] for path in source_paths
                             if path in source_versions}
        if len(selected_versions) > 1:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00073__DIFFERENT_INPUT_FILENAME_VERSIONS_FROM, f'{declaration.identity}', f'{sorted(selected_versions)}', f'{sorted(source_paths)}'))
        source_version = next(iter(selected_versions), '')
        if source_version and declaration.schema_version and declaration.schema_version != source_version:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00074__DECLARED_SCHEMA_VERSION_DOES_NOT_MATCH_FILENAME_VERSION, f'{declaration.identity}', f'{sorted(source_paths)}', f'{declaration.schema_version!r}', f'{source_version!r}'))
        version = (source_version or declaration.schema_version
                   or versions.get(declaration.identity) or versions.get(logical_identity(declaration.identity)) or versions.get('*'))
        if not version:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00075__MISSING_SOURCE_VERSION_AND_EXPLICIT_DEFAULT_FOR, f'{declaration.identity}'))
        postfix = (assignments or {}).get(declaration.identity, Assignment()).postfix
        semantic_name = declaration.name + postfix
        typename = profile.composed_name(compositions[role], semantic_name, version=str(version))
        module = (profile.composed_name(compositions[role + '_file'], semantic_name,
                                        version=str(version)) if language == 'python' else typename)
        result[declaration.identity] = (typename, module)
    return result




def _existing_contracts(roots: tuple[Path, ...],
                        required_ids: frozenset[str] | None = None) -> dict[str, dict[str, str]]:
    """Find external contracts by schema identity and actual interface inheritance.

    One unified DataObject can declare independent XMLDEFS, JSONDEFS and
    YAMLDEFS identities. Each points to the same canonical read-only contract;
    transient compiled/ABI seed copies cannot override the current source.
    Genuine unrelated source declarations sharing an identity are errors.
    """
    # schema identity -> technology -> fully qualified symbol -> immediate bases
    candidates: dict[str, dict[str, dict[str, frozenset[str]]]] = {}
    origins: dict[tuple[str, str, str], Path] = {}
    if required_ids is not None and not required_ids:
        return {}

    def add_candidate(key_id: str, language: str, symbol: str,
                      parents: frozenset[str], source: Path) -> None:
        """Index only required identities and retain exact collision provenance."""
        if required_ids is not None and key_id not in required_ids:
            return
        group = candidates.setdefault(key_id, {}).setdefault(language, {})
        previous = group.get(symbol)
        if previous is not None and previous != parents:
            original = origins[(key_id, language, symbol)]
            raise ValueError(
                _catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00076__CONFLICTING_GENERATED_CONTRACT_DEFINITIONS_FOR_PARENTS_PARENTS, f'{key_id}', f'{language}', f'{symbol}', f'{original}', f'{sorted(previous)}', f'{source}', f'{sorted(parents)}'))
        if previous is None:
            group[symbol] = parents
            origins[(key_id, language, symbol)] = source

    java_package = re.compile(r'^package\s+([a-zA-Z0-9_.]+)\s*;', re.M)
    java_type = re.compile(r'\bpublic\s+interface\s+([A-Za-z0-9_]+)\b')

    def java_schema_keys(content: str) -> set[str]:
        """Index independent format identities on the Java contract."""
        result: set[str] = set()
        annotations = {
            match.group(1): match.group(2)
            for match in re.finditer(
                r'@(?:[\w.]+\.)?(AIaDataObjectJsonSchema|AIaDataObjectYamlSchema|'
                r'AIaDataObjectXmlSchema)\s*\(([^)]*)\)',
                content)}
        xml = annotations.get('AIaDataObjectXmlSchema')
        json_meta = annotations.get('AIaDataObjectJsonSchema')
        yaml_meta = annotations.get('AIaDataObjectYamlSchema')
        url_pattern = r'\bschemaUrl\s*=\s*"(https://[^"\s]+)"'
        id_pattern = r'\bschemaId\s*=\s*"([^"\s]+)"'
        xml_name = r'\bnamespaceLocalName\s*=\s*"([^"]+)"'
        xml_namespace = r'\bnamespace\s*=\s*"([^"]*)"'
        xml_kind = r'\bdefinitionKind\s*=\s*[\w.]+\.(TYPE|ELEMENT)\b'
        if xml and re.search(xml_kind, xml):
            name, namespace = re.search(xml_name, xml), re.search(xml_namespace, xml)
            if name and namespace:
                locQName = ('{' + namespace.group(1) + '}' if namespace.group(1) else '') + name.group(1)
                result.add('xml:element:' + locQName if re.search(xml_kind, xml).group(1) == 'ELEMENT'
                           else '{' + namespace.group(1) + '}' + name.group(1))
        for metadata in (json_meta, yaml_meta):
            if not metadata:
                continue
            name, location = re.search(id_pattern, metadata), re.search(url_pattern, metadata)
            if name and location and '#' not in name.group(1):
                result.add(location.group(1))
        return result

    def python_schema_keys(aDeclaration: ast.ClassDef, aImports: dict[str, str]) -> set[str]:
        """Read only schema decorators attached to this class, without importing it."""
        locKeys: set[str] = set()
        for locDecorator in aDeclaration.decorator_list:
            if not isinstance(locDecorator, ast.Call):
                continue
            locFunction = locDecorator.func
            if isinstance(locFunction, ast.Name):
                locName = aImports.get(locFunction.id, locFunction.id).rsplit('.', 1)[-1]
            elif isinstance(locFunction, ast.Attribute):
                locName = locFunction.attr
            else:
                continue
            locArguments = {locKeyword.arg: locKeyword.value for locKeyword in locDecorator.keywords}

            def string_value(aName: str) -> str | None:
                locValue = locArguments.get(aName)
                return locValue.value if isinstance(locValue, ast.Constant) and isinstance(locValue.value, str) else None

            if locName in ('AIaDataObjectJsonSchema', 'AIaDataObjectYamlSchema'):
                locId, locUrl = string_value('schema_id'), string_value('schema_url')
                if locId and '#' not in locId and locUrl and locUrl.startswith('https://'):
                    locKeys.add(locUrl)
            elif locName == 'AIaDataObjectXmlSchema':
                locNameValue, locNamespace = string_value('namespace_local_name'), string_value('namespace')
                locKind = locArguments.get('definition_kind')
                if locNameValue and locNamespace is not None and isinstance(locKind, ast.Attribute):
                    if locKind.attr == 'TYPE':
                        locKeys.add('{' + locNamespace + '}' + locNameValue)
                    elif locKind.attr == 'ELEMENT':
                        locKeys.add('xml:element:' + ('{' + locNamespace + '}' if locNamespace else '') + locNameValue)
        return locKeys

    def python_declaration(content: str, module: str) -> tuple[str, frozenset[str], set[str]] | None:
        """Extract an annotated class and its imported parent symbols using AST."""
        tree = ast.parse(content)
        imports: dict[str, str] = {}
        for statement in tree.body:
            if isinstance(statement, ast.ImportFrom) and statement.module and not statement.level:
                for alias in statement.names:
                    imports[alias.asname or alias.name] = statement.module + '.' + alias.name
        for declaration in tree.body:
            if not isinstance(declaration, ast.ClassDef):
                continue
            # Format schema annotations belong to the same unified read-only
            # contract as AIaDataObject; all identities are indexed there.
            locKeys = python_schema_keys(declaration, imports)
            if not locKeys:
                continue
            # The external parent is a Defs *read-only* contract. Writable SDO
            # contracts repeat the same __data_object__ metadata, but expose
            # mutations and must never replace the source interface. Recognize
            # that semantic role from the generated class members and parents,
            # rather than from its naming-profile-dependent class prefix.
            if (any(isinstance(item, (ast.FunctionDef, ast.AsyncFunctionDef)) and
                    (item.name.startswith('set') or item.name.startswith('_unset'))
                    for item in declaration.body) or
                    (ast.get_docstring(declaration) or '').startswith('Generated mutable contract')):
                continue
            bases: set[str] = set()
            for base in declaration.bases:
                if isinstance(base, ast.Name):
                    bases.add(imports.get(base.id, module + '.' + base.id))
                elif isinstance(base, ast.Attribute):
                    # Handle a module-qualified parent without assuming class prefixes.
                    parts = []
                    node = base
                    while isinstance(node, ast.Attribute):
                        parts.append(node.attr)
                        node = node.value
                    if isinstance(node, ast.Name):
                        bases.add('.'.join((imports.get(node.id, node.id), *reversed(parts))))
            if any('.smartdataobject.' in parent for parent in bases):
                continue
            return declaration.name, frozenset(bases), locKeys
        return None

    def java_bases(content: str, match: re.Match[str], package: str) -> frozenset[str]:
        """Resolve source parents as binary .class parents using Java imports."""
        header = content[match.end():content.find('{', match.end())]
        inheritance = re.search(r'\bextends\s+(.+)', header, flags=re.S)
        if not inheritance:
            return frozenset()
        imports = {
            name.rsplit('.', 1)[-1]: name
            for name in re.findall(r'^\s*import\s+(?!static\b)([\w.]+)\s*;',
                                   content, flags=re.M)
        }
        # The common contract can have parameterized parents. Remove generic
        # arguments at arbitrary nesting depth before splitting interface names.
        depth = 0
        flat = []
        for character in inheritance.group(1):
            if character == '<':
                depth += 1
            elif character == '>':
                depth -= 1
            elif depth == 0:
                flat.append(character)
        if depth != 0:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00077__MALFORMED_GENERIC_INTERFACE_PARENTS_FOR, f'{package}', f'{match.group(1)}'))
        return frozenset(
            name if '.' in name else imports.get(name, package + '.' + name)
            for part in ''.join(flat).split(',')
            if (name := part.strip().split()[0])
        )

    from ._class_contracts import read_class_contracts

    def indexable_files(root: Path) -> dict[str, list[Path]]:
        """Scan a dependency root without entering previous bootstrap workspaces.

        A source checkout can contain arbitrarily many historic setuptools
        ``build/lib`` trees under ``build/run/bootstrap/<run-id>``. They are
        *not* declared dependencies and must never affect contract selection,
        even when the checkout has no current source for a requested identity.
        Explicitly unpacked JAR/wheel roots still work: their importable files
        are directly below the selected root, not in a nested ``build`` tree.
        """
        excluded = {'.git', '.gradle', '.tox', '.venv', '__pycache__',
                    'build', 'dist', 'target', 'node_modules'}
        found: dict[str, list[Path]] = {'.class': [], '.java': [], '.py': []}
        for folder, children, names in os.walk(root, topdown=True, followlinks=False):
            directory = Path(folder)
            children[:] = [name for name in sorted(children)
                           if name not in excluded and not (directory / name).is_symlink()]
            for name in sorted(names):
                file = directory / name
                if file.suffix in found and file.is_file() and not file.is_symlink():
                    found[file.suffix].append(file)
        return found

    for root in roots:
        discovered = indexable_files(root)
        for file in discovered['.class']:
            for key_id, symbol, parents in read_class_contracts(file):
                add_candidate(key_id, 'java', symbol, parents, file)
        for branch, extension in (('java.gen', '.java'), ('python.gen', '.py')):
            for file in discovered[extension]:
                relative_parts = file.relative_to(root).parts
                # An extracted wheel may put modules directly under eu/ or
                # inside a standard installation wrapper. A source checkout's
                # arbitrary src/product/python/eu subtree is NOT a wheel.
                published_python_module = (branch == 'python.gen' and (
                    relative_parts[:2] == ('eu', 'algites') or
                    any(relative_parts[index + 1:index + 3] == ('eu', 'algites')
                        for index, piece in enumerate(relative_parts)
                        if piece in {'site-packages', 'purelib', 'platlib'})))
                if (not file.is_file() or file.is_symlink() or file.stat().st_size > 2_000_000 or
                        (branch not in file.parts and branch + '.boot' not in file.parts and not published_python_module) or
                        any(piece in {'.git', '__pycache__'} for piece in relative_parts)):
                    continue
                content = file.read_text(encoding='utf-8')
                # Nominal enums do not carry DataObject annotations. Their
                # generated schema identity documentation binds the same enum
                # in all source formats without guessing a class name.
                enum_keys = {key for identity, version in re.findall(r'(?:Canonical|Equivalent schema) identity: (.*?); version: ([0-9]+)\.', content) for key in (identity, concrete_identity(identity, version))}
                if branch == 'java.gen':
                    enum_type = re.search(r'\bpublic\s+enum\s+(\w+)', content)
                    pack = java_package.search(content)
                    if enum_type and pack and enum_keys:
                        for key_id in enum_keys:
                            add_candidate(key_id, 'java', pack.group(1) + '.' + enum_type.group(1), frozenset(), file)
                        continue
                else:
                    enum_type = re.search(r'^class (\w+)\([^\n]*\bEnum\):', content, re.M)
                    if enum_type and enum_keys:
                        source_root = next((parent for parent in file.parents if parent.name in (branch, branch + '.boot')), None)
                        if source_root is not None:
                            module = '.'.join(file.relative_to(source_root).with_suffix('').parts)
                        else:
                            module = '.'.join(relative_parts[relative_parts.index('eu'):]).removesuffix('.py')
                        for key_id in enum_keys:
                            add_candidate(key_id, 'python', module + '.' + enum_type.group(1), frozenset(), file)
                        continue
                if branch + '.boot' in file.parts:
                    continue
                if branch == 'java.gen':
                    pack, typ = java_package.search(content), java_type.search(content)
                    format_annotations = ('AIaDataObjectJsonSchema', 'AIaDataObjectYamlSchema',
                                          'AIaDataObjectXmlSchema')
                    if (not (pack and typ) or not any(
                            re.search(r'@(?:[\w.]+\.)?' + name + r'\s*\(', content)
                            for name in format_annotations)):
                        continue
                    # Writable SDO interfaces repeat the read-only metadata but
                    # must never supersede the generated Defs parent. Match
                    # semantic API members, not technology-specific name prefixes.
                    interface_header_end = content.find('{', typ.end())
                    if interface_header_end < 0:
                        continue
                    if (any(marker in content[typ.end():interface_header_end] for marker in ('AIiSmartDataObject', 'AIiTypedSmartDataObject')) or
                            re.search(r'\b(?:set[A-Z]\w*|_unset\w*)\s*\(',
                                      content[interface_header_end + 1:])):
                        continue
                    keys = java_schema_keys(content)
                    if not keys:
                        continue
                    package = pack.group(1)
                    symbol = package + '.' + typ.group(1)
                    parents = java_bases(content, typ, package)
                    language = 'java'
                else:
                    source_path = next((parent for parent in file.parents
                                        if parent.name == 'python.gen'), None)
                    if source_path is None:
                        # Distributions may include a site-packages wrapper.
                        module = '.'.join(relative_parts[relative_parts.index('eu'):])
                        module = module.removesuffix('.py')
                    else:
                        module = '.'.join(file.relative_to(source_path).with_suffix('').parts)
                    declaration = python_declaration(content, module)
                    if declaration is None:
                        continue
                    symbol = module + '.' + declaration[0]
                    parents = declaration[1]
                    keys = declaration[2]
                    language = 'python'
                for key_id in keys:
                    add_candidate(key_id, language, symbol, parents, file)

    def unique_most_derived(key_id: str, language: str,
                            group: dict[str, frozenset[str]]) -> str:
        """Select the unique source interface, ignoring stale packaging copies.

        Source checkout scanning excludes historic build and staging trees.
        When a separate compiled/ABI dependency is explicitly selected along
        with live ``src/product/*.gen`` sources, the live source prevails for
        its identity. Real source-to-source ambiguities remain errors, and
        standalone unpacked distributions remain supported.
        """
        # Staging ABI seeds (*.gen.boot), compiled copies, and wheel build/lib
        # may still expose obsolete per-format interfaces. They are not peers
        # of newly regenerated product contracts. Prefer the real product
        # source *for this same identity and language*, independent of format.
        source_component = 'java.gen' if language == 'java' else 'python.gen'
        live_present = any(
            source_component in origins[(key_id, language, symbol)].parts
            for symbol in group)
        if live_present:
            group = {
                symbol: bases for symbol, bases in group.items()
                if source_component in origins[(key_id, language, symbol)].parts
                or not (any(part.endswith('.gen.boot') for part in
                            origins[(key_id, language, symbol)].parts)
                        or any(pair == ('build', 'lib') for pair in zip(
                            origins[(key_id, language, symbol)].parts,
                            origins[(key_id, language, symbol)].parts[1:]))
                        or origins[(key_id, language, symbol)].suffix == '.class')
            }

        def ancestors(symbol: str) -> set[str]:
            found: set[str] = set()
            pending = list(group[symbol])
            while pending:
                parent = pending.pop()
                if parent == symbol or parent in found:
                    continue
                found.add(parent)
                pending.extend(group.get(parent, ()))
            return found
        choices = [symbol for symbol in group if all(
            symbol == other or other in ancestors(symbol) for other in group)]
        if len(choices) != 1:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00078__AMBIGUOUS_EXISTING_GENERATED_CONTRACT_UNRELATED_CANDIDATES, f'{key_id}', f'{language}', str(', '.join((f'{symbol} [{origins[key_id, language, symbol]}]' for symbol in sorted(group))))))
        return choices[0]

    result: dict[str, dict[str, str]] = {}
    for key_id, languages in candidates.items():
        # Indexing declared checkouts must not diagnose unrelated contracts.
        # A neighboring Security artifact may legitimately contain different
        # projections of its own XSD types; Defs is not compiling that artifact.
        if required_ids is not None and key_id not in required_ids:
            continue
        selected: dict[str, str] = {}
        if 'java' in languages:
            selected['java'] = unique_most_derived(key_id, 'java', languages['java'])
        if 'python' in languages:
            symbol = unique_most_derived(key_id, 'python', languages['python'])
            selected['python_module'], selected['python_type'] = symbol.rsplit('.', 1)
        result[key_id] = selected
    return result


def _json_contract_refs(aSchema):
    """Collect references throughout a schema, not just root inheritance."""
    if isinstance(aSchema, Mapping):
        if isinstance(aSchema.get('$ref'), str):
            yield aSchema['$ref']
        yield from (ref for ref in aSchema.get('x-algites-defscodegen-extends', ())
                    if isinstance(ref, str))
        for locValue in aSchema.values():
            yield from _json_contract_refs(locValue)
    elif isinstance(aSchema, list):
        for locValue in aSchema:
            yield from _json_contract_refs(locValue)


def _required_external_contract_ids(
        documents: tuple[AIcdDefsCodegenSourceDocument, ...]) -> frozenset[str]:
    """Find only schema identities actually used as external API dependencies.

    XML imports are document dependencies, not implicit inheritance from every
    type they declare.  Resolve imported QName references in XSD type/base
    attributes; unrelated contracts in a sibling checkout must not block a
    separate generation batch.  JSON/YAML inheritance is explicit via $ref.
    """
    required: set[str] = set()
    locLocalUris = {str(source.content.get('$id')) for source in documents
                    if isinstance(source.content, Mapping)}
    qname_attributes = ('base', 'type', 'ref', 'itemType', 'memberTypes',
                        'substitutionGroup')
    for source in documents:
        if source.kind in (AIngSourceInputKind_1.JSONDEFS,
                           AIngSourceInputKind_1.YAMLDEFS):
            schema = source.content
            refs = _json_contract_refs(schema)
            for ref in refs:
                locUri = urljoin(str(schema.get('$id') or ''), ref)
                if locUri.startswith('https://') and locUri.partition('#')[0] not in locLocalUris:
                    required.add(locUri.partition('#')[0])
                    required.add(locUri)
            continue
        if source.kind is not AIngSourceInputKind_1.XMLDEFS:
            continue
        text = source.content
        from eu.algites.tool.codegen.defs.impl.standard.canonical_schema_frontend import AIcDefsCodegenCanonicalSchemaFrontend
        root, scopes = AIcDefsCodegenCanonicalSchemaFrontend._parse_xsd_scopes(text)
        imported = {child.get('namespace', '') for child in root
                    if child.tag == '{http://www.w3.org/2001/XMLSchema}import'}
        for element in root.iter():
            for attribute in qname_attributes:
                for value in element.get(attribute, '').split():
                    prefix, sep, local = value.partition(':')
                    if not sep:
                        local, prefix = prefix, ''
                    namespace = scopes[id(element)].get(prefix, '' if not prefix else None)
                    if namespace in imported and local:
                        qname = '{' + namespace + '}' + local if namespace else local
                        required.add('xml:element:' + qname if attribute == 'ref' and
                                     element.tag == '{http://www.w3.org/2001/XMLSchema}element'
                                     else '{' + namespace + '}' + local)
    return frozenset(required)


def _external_parents(manifest: Mapping[str, Any], manifest_file: Path,
                      documents: tuple[AIcdDefsCodegenSourceDocument, ...],
                      selected_contracts=None, registry=None
                      ) -> tuple[dict[str, dict[str, str]], frozenset[str], dict[str, bytes], dict[str, Mapping[str, Any]]]:
    """Verify remote parent schemas and bind them to existing external interfaces."""
    repository = _selected_file(manifest_file, manifest['repository_root'])
    roots = tuple(_selected_file(manifest_file, path) for path in manifest.get('reference_roots', ()))
    source_roots = tuple(root for root in roots if root.is_dir())
    required = _required_external_contract_ids(documents)
    contract_index = _existing_contracts(
        source_roots, required - set(selected_contracts or {}) - (set(registry.uris) if registry else set()))
    contract_index.update(selected_contracts or {})
    # Explicit manifest bindings may be used with packaged (not checked-out)
    # dependencies. They still require fetching and verifying the source schema.
    for uri, declaration in manifest.get('external_contracts', {}).items():
        if not isinstance(declaration, Mapping):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00079__EXTERNAL_CONTRACT_BINDING_MUST_BE_AN_OBJECT, str(uri)))
        contract_index[uri] = dict(declaration)
    requested: set[str] = set()
    for source in documents:
        if source.kind not in (AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS):
            continue
        schema = source.content
        for ref in _json_contract_refs(schema):
            qualified = urljoin(str(schema.get('$id') or source.resource), ref)
            if ref in contract_index and qualified not in contract_index:
                requested.add(ref)
            else:
                requested.add(qualified)
    resolver = SchemaReferenceResolver(source_roots,
        cache_dir=_selected_file(manifest_file, manifest.get('schema_cache',
            str(Path.home() / '.modustro/cache/defs-schemas'))),
        locations_file=_selected_file(manifest_file, manifest['schema_locations_property_file'])
        if manifest.get('schema_locations_property_file') else None)
    result = {}
    scalar_schemas = {}
    local_ids = {str(source.content.get('$id') or source.resource) for source in documents
                 if isinstance(source.content, Mapping)} | {source.resource for source in documents}
    for reference in sorted(requested):
        # A root allOf can also refer to a local named definition; that is not
        # an external contract and remains a normal canonical link.
        if reference.startswith('#') or reference.partition('#')[0] in local_ids:
            continue
        document_uri = reference.partition('#')[0]
        if registry and reference in registry.scalars:
            scalar_schemas[reference] = registry.scalars[reference]
            continue
        if not document_uri.startswith('https://') and reference not in contract_index:
            continue  # canonical linker will diagnose non-HTTPS unresolved refs
        # Do not interpret arbitrary fragments as the document's root contract.
        contract = contract_index.get(reference)
        if contract is None:
            # Plain named scalar types are structural source dependencies, not
            # generated interface dependencies. Probe only supplied local roots.
            if '#' not in reference and reference.endswith(('.jsondef.schema.json', '.yamldef.schema.json')):
                resolved = resolver.resolve_local(reference)
                if resolved is not None:
                    candidate = json.loads(resolved.content)
                    if is_plain_scalar_schema(candidate):
                        scalar_schemas[reference] = candidate
            continue  # Validation-only references are not necessarily API types.
        if set(contract) != {'java', 'python_module', 'python_type'}:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00080__INCOMPLETE_EXTERNAL_JAVA_PYTHON_CONTRACT, str(reference)))
        # A selected enum declaration was read directly from a source input.
        # Its own compilation validates it; no publication or network fetch is required.
        if reference not in (selected_contracts or {}) or reference in manifest.get("external_contracts", {}):
            resolver.resolve(reference)
        result[reference] = contract
    # Resolve imported XML types using the *import's own* targetNamespace and
    # declare only public contracts with verified existing Java/Python bindings.
    # Local imports still need to be present as explicit generation inputs.
    declared_xsd: set[str] = set()
    imported_documents: dict[str, bytes] = {}
    for source in documents:
        if source.kind is not AIngSourceInputKind_1.XMLDEFS:
            continue
        root = ET.fromstring(source.content)
        for child in root:
            if child.tag != '{http://www.w3.org/2001/XMLSchema}import':
                continue
            location = child.get('schemaLocation')
            namespace = child.get('namespace', '')
            if not location:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00090__XSD_IMPORT_REQUIRES_SCHEMALOCATION_IN, str(source.resource)))
            if location.startswith('https://'):
                indexed = registry.xml_namespaces.get(namespace, ()) if registry and location == namespace else ()
                imported = (indexed[0].content.encode('utf-8') if len(indexed) == 1
                            else resolver.resolve(location, namespace=namespace).content)
                document_uri = location.partition('#')[0]
            else:
                if '://' in location or Path(location).is_absolute():
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00099__UNSUPPORTED_XSD_IMPORT_LOCATION, str(location)))
                target = (repository / source.resource).parent / location
                if not target.resolve().is_relative_to(repository.resolve()):
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00100__XSD_RELATIVE_IMPORT_ESCAPES_REPOSITORY, str(location)))
                if not target.is_file():
                    raise FileNotFoundError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00101__MISSING_LOCAL_XSD_IMPORT, str(str(target))))
                imported = target.read_bytes()
                document_uri = ''
            imported_root = ET.fromstring(imported)
            imported_documents[location] = imported
            if imported_root.get('targetNamespace', '') != namespace:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00091__XSD_IMPORTED_TARGETNAMESPACE_MISMATCH, str(location)))
            for declaration in imported_root:
                if declaration.tag not in ('{http://www.w3.org/2001/XMLSchema}complexType',
                                           '{http://www.w3.org/2001/XMLSchema}simpleType',
                                           '{http://www.w3.org/2001/XMLSchema}element'):
                    continue
                name = declaration.get('name')
                if not name:
                    continue
                identity = '{' + namespace + '}' + name if namespace else name
                if declaration.tag == '{http://www.w3.org/2001/XMLSchema}element':
                    identity = 'xml:element:' + identity
                declared_xsd.add(identity)
                # A marked wrapper is structurally expanded by the frontend.
                # Even a stale generated interface must not turn it into an API type.
                if (declaration.tag == '{http://www.w3.org/2001/XMLSchema}complexType'
                        and is_xml_collection_wrapper(declaration, location + '#' + identity)):
                    continue
                if (document_uri or identity in (selected_contracts or {})) and identity in contract_index and identity in required:
                    contract = contract_index[identity]
                    if set(contract) == {'java', 'python_module', 'python_type'}:
                        result[identity] = contract
    return result, frozenset(declared_xsd), imported_documents, scalar_schemas

class SchemaRegistry:
    """Invocation-scoped source index; registration never depends on emitted files."""
    pending = {'java': 'AIxPendingContract', 'python_type': 'AIxPendingContract',
               'python_module': 'aix_pending_contract'}

    def __init__(self, manifests):
        self.batches = {}
        self.aliases = defaultdict(set)
        self.scalars = {}
        self.documents = {}
        self.uris = {}
        self.xml_namespaces = defaultdict(list)
        repository = None
        for path in manifests:
            path = path.resolve()
            manifest = _read_document(path)
            repo = _selected_file(path, manifest['repository_root'])
            if repository is not None and repo != repository:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00086__ALL_DEFS_INPUTS_MUST_SHARE_ONE_REPOSITORY_ROOT))
            repository = repo
            docs = _documents(repo, manifest['inputs'], path,
                              manifest.get('input_naming', {}), manifest['package_name'])
            self.batches[path] = manifest, docs
            for doc in docs:
                if doc.resource in self.documents:
                    continue
                self.documents[doc.resource] = doc
                self._register(doc)
        candidates = defaultdict(set)
        for alias in self.aliases:
            logical = logical_identity(alias)
            if logical != alias:
                candidates[logical].add(alias)
        for logical, versions in candidates.items():
            if len(versions) == 1:
                self.aliases[logical].update(self.aliases[next(iter(versions))])

    def _register(self, doc):
        def register(aliases, pointer, scalar=None):
            for alias in filter(None, aliases):
                if scalar is not None:
                    self.scalars[alias] = scalar
                else:
                    self.aliases[alias].add((doc.resource, pointer))
        if doc.kind is AIngSourceInputKind_1.XMLDEFS:
            root = ET.fromstring(doc.content)
            namespace = root.get('targetNamespace', '')
            prefix = '{' + namespace + '}' if namespace else ''
            self.xml_namespaces[namespace].append(doc)
            for declaration in root:
                tag = declaration.tag.removeprefix('{http://www.w3.org/2001/XMLSchema}')
                name = declaration.get('name')
                if not name:
                    continue
                if tag == 'complexType' and not is_xml_collection_wrapper(declaration, doc.resource):
                    register([prefix + name], 'xml:type:' + prefix + name)
                elif tag == 'element':
                    register(['xml:element:' + prefix + name], 'xml:element:' + prefix + name)
                elif tag == 'simpleType' and declaration.findall(
                        '{http://www.w3.org/2001/XMLSchema}restriction/{http://www.w3.org/2001/XMLSchema}enumeration'):
                    register([prefix + name], 'xml:type:' + prefix + name)
            return
        source = doc.content
        base = str(source.get('$id') or '').rstrip('#')
        if base:
            previous = self.uris.setdefault(base, doc.resource)
            if previous != doc.resource:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00092__DUPLICATE_SCHEMA_URI_USE_DISTINCT_DOCUMENT_IDS, f'{base}', f'{previous}', f'{doc.resource}'))
        logical = str(source.get('x-algites-schema-id') or '')
        definitions = [('#', source)]
        for container in ('$defs', 'definitions'):
            definitions.extend(('#/' + container + '/' + name.replace('~', '~0').replace('/', '~1'), value)
                               for name, value in source.get(container, {}).items())
        root_ref = source.get('$ref')
        direct = (isinstance(root_ref, str) and root_ref.startswith('#/$defs/')
                  and '/' not in root_ref[len('#/$defs/'):]
                  and root_ref[len('#/$defs/'):] in source.get('$defs', {})
                  and not any(key in source for key in (
                      'type', 'properties', 'additionalProperties', 'items', 'prefixItems',
                      'oneOf', 'anyOf', 'enum', 'const', 'required', 'minItems', 'maxItems',
                      'allOf', 'not', 'if', 'then', 'else', 'patternProperties', 'contains',
                      'propertyNames', 'minProperties', 'maxProperties', 'unevaluatedProperties')))
        for pointer, declaration in definitions:
            if not isinstance(declaration, Mapping):
                continue
            if pointer == '#' and direct:
                continue
            aliases = [doc.resource + pointer]
            if base:
                aliases.append(base + pointer)
                if declaration.get('$anchor'):
                    aliases.append(base + '#' + declaration['$anchor'])
            if pointer == '#' or (direct and pointer == root_ref):
                aliases.extend((doc.resource, doc.resource + '#', base, base + '#' if base else ''))
                if direct and base and source.get('$anchor'):
                    aliases.append(base + '#' + source['$anchor'])
            declared = declaration.get('x-algites-schema-id') or (logical + (pointer if pointer != '#' else '') if logical else '')
            if declared:
                aliases.append(concrete_identity(declared, declaration.get('x-algites-schema-version', doc.source_version)))
            if pointer != '#' and declaration.get('$id'):
                aliases.append(urljoin(base, declaration['$id']))
            if is_plain_scalar_schema(declaration):
                register(aliases, pointer, declaration)
            elif (isinstance(declaration.get('enum'), list) or declaration.get('type') == 'object'
                  or (isinstance(declaration.get('type'), list) and 'object' in declaration['type'])
                  or 'properties' in declaration or 'allOf' in declaration
                  or '$ref' in declaration or '$anchor' in declaration):
                register(aliases, pointer)

    def external_contracts(self, documents):
        local = {doc.resource for doc in documents}
        return {alias: dict(self.pending) for alias, origins in self.aliases.items()
                if not any(resource in local for resource, _ in origins)}

    def matches(self, alias, node):
        origins = self.aliases.get(alias, ())
        for bindings in node.source_bindings.values():
            for binding in bindings:
                if (binding.source_resource, binding.source_pointer) in origins:
                    return True
                if any((binding.source_resource, identity) in origins
                       for identity in binding.reference_identities):
                    return True
        return False


def _finalize_selected_contracts(compilations, plans, registry):
    """Bind cross-batch aliases to the allocated public Java/Python symbols."""
    locRequested = {locAlias for locCompilation in compilations
                    for locAlias in locCompilation[6] if locCompilation[6][locAlias] == registry.pending}
    if not locRequested:
        return
    locSymbols = defaultdict(dict)
    for locIndex, locCompilation in enumerate(compilations):
        _, locManifest, _, locPackage, locDocs, _, _, locVersions, locBatches = locCompilation
        for locLanguage, locNaming, _, locDeclarations, _ in locBatches:
            locPlan = plans[locIndex, locLanguage]
            locCompositions = locManifest['output_compositions'][locLanguage]
            locRoles = dict(locCompositions,
                            interface=locCompositions['common_interface'],
                            interface_file=locCompositions['common_interface_file'])
            locNames = _names(locDeclarations, locVersions, locNaming, locRoles,
                              locLanguage, locDocs, locPlan)
            for locNode in locDeclarations:
                locAliases = {alias for alias in locRequested if registry.matches(alias, locNode)}
                if not locAliases.intersection(locRequested):
                    continue
                if isinstance(locNode.structure, (AIcgdResolutionTerminalTypeNode_1, AIcgdList_1)):
                    continue  # These aliases have no emitted nominal contract.
                locAssignment = locPlan.get(locNode.identity, Assignment())
                locPrimary = locAssignment.representative or locNode.identity
                locType, locModule = locNames[locPrimary]
                locPackageName = locPackage
                locSubpackage = locPlan.get(locPrimary, Assignment()).subpackage
                if locSubpackage:
                    locPackageName += '.' + locSubpackage
                for locAlias in locAliases.intersection(locRequested):
                    locSymbol = ({'java': locPackageName + '.' + locType} if locLanguage == 'java'
                                 else {'python_type': locType, 'python_module': locPackageName + '.' + locModule})
                    for locKey, locValue in locSymbol.items():
                        locPrior = locSymbols[locAlias].setdefault(locKey, locValue)
                        if locPrior != locValue:
                            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00103__AMBIGUOUS_SELECTED_SCHEMA_CONTRACT, str(locAlias)))
    for locAlias in locRequested:
        if not locSymbols.get(locAlias):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00081__SELECTED_SCHEMA_DECLARATION_HAS_NO_EMITTED_NOMINAL_CONTRACT, str(locAlias)))
        locSymbol = locSymbols[locAlias]
        # Single-language generation still validates both emitter projections.
        locSymbol.setdefault('java', 'AIxUnusedExternal')
        locSymbol.setdefault('python_type', 'AIxUnusedExternal')
        locSymbol.setdefault('python_module', 'aix_unused_external')
        for locCompilation in compilations:
            if locAlias in locCompilation[6]:
                locCompilation[6][locAlias] = dict(locSymbol)


def _linked_external_ids(node):
    """Only linked TYPE edges and inheritance require emitted nominal contracts."""
    from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import AIcgdType_1
    if isinstance(node, AIcgdType_1):
        if node.target_identity:
            yield node.target_identity
        else:
            yield from node.inherited_from_types
            yield from _linked_external_ids(node.structure)
    elif isinstance(node, AIcgdElementList_1):
        for child in node.children:
            yield from _linked_external_ids(child)
    elif isinstance(node, AIcgdElement_1):
        yield from _linked_external_ids(node.structure)
    elif isinstance(node, AIcgdList_1):
        yield from _linked_external_ids(node.item)
    elif isinstance(node, AIcgdMap_1):
        yield from _linked_external_ids(node.key_type)
        yield from _linked_external_ids(node.value_type)


def _compile_manifest(manifest_file: Path, *, selected_contracts=None, registry=None):
    """Construct and render all output targets without modifying the repository.

    This is intentionally strict: the manifest provides the original schema
    documents, selected naming catalogs, explicit versions and source outputs.
    Every supported source is validated through the generated JSON contract.
    """
    manifest_file = manifest_file.resolve()
    manifest = registry.batches[manifest_file][0] if registry else _read_document(manifest_file)
    if {'mutable_sdo_java', 'mutable_sdo_python'} & manifest.keys():
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00060__DEFS_CODEGEN_PRODUCES_READ_ONLY_DATAOBJECT_CONTRACTS_ONLY_RUN))
    root_value = manifest['repository_root']
    repository = _selected_file(manifest_file, root_value)
    if not repository.is_dir():
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00061__REPOSITORY_ROOT_DOES_NOT_EXIST))
    schema = _read_document(_selected_file(manifest_file, manifest['canonical_schema']))
    package = manifest['package_name']
    documents = (registry.batches[manifest_file][1] if registry else
                 _documents(repository, manifest['inputs'], manifest_file,
                            manifest.get('input_naming', {}), package))
    if registry:
        selected_contracts = registry.external_contracts(documents)
    # Carry document-level representation URLs beside the canonical graph.
    # x-algites-schema-id remains the *logical* type ID; the published $id is
    # independent format metadata and must never replace that logical ID.
    schema_urls = {(source.kind, source.resource): source.content['$id']
                   for source in documents
                   if source.kind in (AIngSourceInputKind_1.JSONDEFS,
                                      AIngSourceInputKind_1.YAMLDEFS)
                   and isinstance(source.content, Mapping)
                   and isinstance(source.content.get('$id'), str)
                   and source.content['$id'].startswith('https://')
                   and '#' not in source.content['$id']}
    external, external_xsd_types, external_xsd_documents, external_scalar_schemas = _external_parents(
        manifest, manifest_file, documents, selected_contracts, registry)
    versions = manifest.get('versions', {})
    batches = []
    for language in sorted(manifest['profiles']):
        settings = manifest['profiles'][language]
        naming = _profile(manifest_file, settings)
        compiled = AIcDefsCodegenCanonicalPipeline(
            naming, schema, external_xsd_types=external_xsd_types,
            external_xsd_documents=external_xsd_documents,
            external_scalar_schemas=external_scalar_schemas).process(
            documents, external_parents=external,
            identity_kind=manifest.get('semantic-structure-identity-path-resolution-kind','SCHEMA_NAMESPACE_ID_OR_FOLDER_PATH'),
            conflict_kind=manifest.get('semantic-name-conflict-resolution-kind','SEMANTIC_NAME_SIMPLE_NUMBER_POSTFIX'),
            disambiguation_kind=manifest.get('synthetic-type-name-disambiguation-kind','ON_CONFLICT'))
        declarations = AIcDefsCodegenCanonicalSourceEmitter.declarations(compiled.types)
        policy = manifest.get('semantic-structure-identity-path-resolution-kind',
                              'SCHEMA_NAMESPACE_ID_OR_FOLDER_PATH')
        identities = compiled.semantic_descriptions
        batches.append((language, naming, compiled, declarations, identities))
    if registry:
        used = {identity for _, _, compiled, _, _ in batches
                for root in compiled.types for identity in _linked_external_ids(root)}
        external = {alias: value for alias, value in external.items()
                    if value != registry.pending or alias in used}
    return (manifest_file, manifest, repository, package, documents, schema_urls, external, versions, batches)


def _plan_compilations(compilations):
    candidates = defaultdict(list)
    settings = {}
    for index, entry in enumerate(compilations):
        manifest_file, manifest, repository, package, documents, urls, external, versions, batches = entry
        strategy = SemanticNameConflictResolutionKind(manifest.get(
            'semantic-name-conflict-resolution-kind', 'SEMANTIC_NAME_SIMPLE_NUMBER_POSTFIX'))
        mode = SyntheticTypeNameDisambiguationKind(manifest.get(
            'synthetic-type-name-disambiguation-kind', 'ON_CONFLICT'))
        for language, naming, compiled, declarations, identities in batches:
            domain = (package, language, manifest['output_dirs'][language])
            if domain in settings and settings[domain] != (strategy, mode):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00093__CONFLICTING_SEMANTIC_NAMING_STRATEGIES_FOR, str(package)))
            settings[domain] = strategy, mode
            compositions = manifest['output_compositions'][language]
            selected = _names(declarations, versions, naming, compositions, language, documents)
            choices = AIcDefsCodegenCanonicalSourceEmitter._choice_parents(
                {node.identity: node for node in declarations})
            kind = '+'.join(sorted({doc.kind.name for doc in documents}))
            for node in declarations:
                typename, module = selected[node.identity]
                early = compiled.name_assignments.get(node.identity, Assignment())
                key = (typename.casefold(), module.casefold(), early.subpackage)
                # Scalar/list aliases don't generate a public nominal symbol.
                emits = (not isinstance(node.structure, AIcgdList_1)
                         and (not isinstance(node.structure, AIcgdResolutionTerminalTypeNode_1) or node.identity in choices))
                # Reserve the actual naming-profile rendering, including existing
                # natural names such as Configuration2, not a guessed filename.
                def postfix_key(suffix, node=node, naming=naming, versions=versions,
                                compositions=compositions, language=language, documents=documents, early=early):
                    pair = _names((node,), versions, naming, compositions, language, documents,
                                  {node.identity: Assignment(suffix)})[node.identity]
                    return (*tuple(name.casefold() for name in pair), early.subpackage)
                candidates[domain].append(Candidate(index, kind, node.identity, node.name,
                    key, identities[node.identity], emits, postfix_key))
    planned = defaultdict(dict)
    for domain, values in candidates.items():
        assignments = allocate(values, settings[domain][0], SyntheticTypeNameDisambiguationKind.ON_CONFLICT)
        for (index, identity), assignment in assignments.items():
            batch = next(b for b in compilations[index][8] if b[0] == domain[1])
            early = batch[2].name_assignments.get(identity, Assignment())
            planned[index, domain[1]][identity] = Assignment(assignment.postfix,
                early.subpackage or assignment.subpackage, early.representative or assignment.representative)
    return planned


def _render_compilation(compilation, assignments, *, include_common_context=False):
    manifest_file, manifest, repository, package, documents, schema_urls, external, versions, batches = compilation
    outputs = {}
    common_context = {}
    qualified = manifest.get("semantic-name-conflict-resolution-kind", "").endswith("SUBPACKAGE")
    for language, naming, compiled, declarations, identities in batches:
        plan = assignments.get(language, {})
        selected = _names(declarations, versions, naming,
                          manifest['output_compositions'][language], language, documents, plan)
        # This target may carry different (yet semantically equivalent) synthetic
        # identifier spellings than the other language's naming profile.
        names = {node.identity: AIcdDefsCodegenEmissionName(
            selected[node.identity][0] if language == 'java' else f'AIxUnused{index}',
            selected[node.identity][0] if language == 'python' else f'AIxUnused{index}',
            selected[node.identity][1] if language == 'python' else f'aix_unused_{index}',
            plan.get(node.identity, Assignment()).subpackage,
            plan.get(node.identity, Assignment()).representative)
            for index, node in enumerate(declarations)}
        compositions = manifest['output_compositions'][language]
        parent_names = {}
        opted_in = [node for node in declarations if node.inherit_nongenerated_business_parent_interface]
        if opted_in:
            if not compositions.get('business_parent') or not compositions.get('business_parent_file'):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00094__MISSING_NONGENERATED_BUSINESS_PARENT_INTF_NAMING_CONVENTION, str(language)))
            roles = dict(compositions, interface=compositions['business_parent'],
                         interface_file=compositions['business_parent_file'])
            for node in opted_in:
                if isinstance(node.structure, AIcgdEnum_1):
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00102__BUSINESS_PARENT_REQUIRES_A_DATAOBJECT_INTERFACE, str(node.identity)))
                pair = _names((node,), versions, naming, roles, language, documents, plan)[node.identity]
                parent_names[node.identity] = pair
        if not compositions.get('common_interface') or not compositions.get('common_interface_file'):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00082__MISSING_EXPLICIT_COMMON_INTERFACE_NAMING_COMPOSITIONS_FOR, f'{manifest_file}', f'{language}'))
        common_roles = dict(compositions, interface=compositions['common_interface'],
                            interface_file=compositions['common_interface_file'])
        common_selected = _names(declarations, versions, naming, common_roles,
                                 language, documents, plan)
        common_names = {node.identity: AIcdDefsCodegenEmissionName(
            common_selected[node.identity][0] if language == 'java' else f'AIxUnused{index}',
            common_selected[node.identity][0] if language == 'python' else f'AIxUnused{index}',
            common_selected[node.identity][1] if language == 'python' else f'aix_unused_{index}',
            plan.get(node.identity, Assignment()).subpackage,
            plan.get(node.identity, Assignment()).representative)
            for index, node in enumerate(declarations)}
        for table in (names, common_names):
            for identity, symbol in tuple(table.items()):
                if symbol.representative:
                    primary = table[symbol.representative]
                    table[identity] = AIcdDefsCodegenEmissionName(primary.java_type, primary.python_type,
                        primary.python_module, primary.subpackage, symbol.representative)
        # The source dialect no longer has its own public DO interface.
        # Emit its enum/value types separately; unified interfaces come from
        # the common contract merger using the canonical source representation.
        emitter = AIcDefsCodegenCanonicalSourceEmitter(
            naming, names, package, compositions['interface'],
            external_parents=external, schema_urls=schema_urls, qualified_references=qualified,
            business_parents=parent_names, target_language=language)
        produced = [item for item in emitter.render(compiled.types) if item.language == language]
        output_root = _inside(repository, manifest['output_dirs'][language], generated=True)
        if include_common_context:
            # Retain the linked, representation-specific canonical graph as the
            # authoritative material for cross-format common contract merging.
            # Never parse generated Java/Python text to recover schema semantics.
            shared_emitter = AIcDefsCodegenCanonicalSourceEmitter(
                naming, common_names, package, external_parents=external,
                schema_urls=schema_urls, common_projection=True, qualified_references=qualified,
                business_parents=parent_names, target_language=language)
            shared_files = shared_emitter.render(compiled.types)
            nodes = {node.identity: node for node in declarations}
            for shared in shared_files:
                if shared.language != language:
                    continue
                relative = (output_root / shared.relative_path).relative_to(repository).as_posix()
                common_context[relative] = (nodes[shared.type_identity], nodes,
                                            shared_emitter, compiled.types, language, shared.content)
        for item in produced:
            file = output_root / item.relative_path
            if not file.is_relative_to(output_root):
                raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00005__INVALID_GENERATED_RELATIVE_PATH, ())
            relative = file.relative_to(repository).as_posix()
            if include_common_context and relative not in common_context \
                    and not isinstance(nodes[item.type_identity].structure, AIcgdEnum_1):
                # A schema dialect no longer owns a separate nominal SDO
                # read-only interface: the unified contract is the output.
                continue
            if relative in outputs:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00095__DUPLICATE_GENERATED_OUTPUT_FILE, str(relative)))
            outputs[relative] = item.content
    return (repository, outputs, common_context) if include_common_context else (repository, outputs)


def prepare(manifest_file: Path, *, include_common_context: bool = False):
    """Compile and render a single internal manifest with a complete name plan."""
    registry = SchemaRegistry([manifest_file])
    compilation = _compile_manifest(manifest_file, registry=registry)
    planned = _plan_compilations([compilation])
    _finalize_selected_contracts([compilation], planned, registry)
    return _render_compilation(compilation, {lang: planned[0, lang]
        for lang, *_ in compilation[-1]}, include_common_context=include_common_context)


def publish(repository: Path, outputs: Mapping[str, str], check: bool = False,
            cleanup_output_folder_before_generation: bool = False) -> list[str]:
    """Publish one isolated transaction per declared artifact with scoped locking.

    The shared batch has already validated every source representation and
    merged common contracts. An artifact's publication lock is acquired only
    around the final ownership check and staging commit, never compilation.
    """
    from eu.algites.tool.codegen.common.workspace import (
        artifact_root, invocation_workspace, publish_sources)
    groups = defaultdict(dict)
    for relative, content in outputs.items():
        destination = _inside(repository, relative, generated=True)
        groups[artifact_root(repository, destination)][destination] = content
    produced = []
    for artifact, contents in sorted(groups.items()):
        with invocation_workspace(repository, artifact, 'defscodegen') as run:
            produced.extend(publish_sources(repository, artifact, 'defscodegen',
                                            contents, run, check=check,
                                            cleanup_output_folder_before_generation=
                                            cleanup_output_folder_before_generation))
    return sorted(path.relative_to(repository).as_posix() for path in produced)



_ENUM_ORIGIN = re.compile(
    r'Generated from canonical definition ([^\n]*?)\. Source: ([^\n]*?)\. Do not edit manually\.')
_ENUM_CANONICAL_IDENTITY = re.compile(r'Canonical identity: ([^;\n]+); version: ([0-9]+)\.')
_ENUM_JAVA_LEGACY_ALTERNATE = re.compile(
    r'(?m)^ \* <p>Equivalent schema identity: (.*?)</p>\n')
_ENUM_PYTHON_LEGACY_ALTERNATE = re.compile(
    r'(?m)\n    Equivalent schema identity: (.*?); version: ([0-9]+)\.(?=\n|""")')
_ENUM_JAVA_ALTERNATE = re.compile(
    r'(?m)^ \* <p>Equivalent enum schema: (.*?) Source: (.*?)</p>\n')
_ENUM_PYTHON_ALTERNATE = re.compile(
    r'(?m)\n    Equivalent enum schema: (.*?) Source: (.*?)(?=\n|""")')
_ENUM_JAVA_SOURCE_CONSTANT = re.compile(
    r'(?m)^\s*public static final String CANONICAL_SOURCE_(?:ID|RESOURCE)\s*=\s*"(?:\\.|[^"\\])*";\s*$')


def _enum_provenance(source: str, *, python: bool) -> list[tuple[str, str]]:
    """Read either canonical-emitter or older schema-backend enum provenance."""
    generated = _ENUM_ORIGIN.search(source)
    older = _ENUM_CANONICAL_IDENTITY.search(source)
    if generated:
        values = [(generated.group(1), generated.group(2))]
    elif older:
        # The canonical emitter has no physical source resource in its ENUM
        # documentation. Never invent one; preserve its exact schema identity.
        values = [(older.group(1) + '/' + older.group(2), '')]
    else:
        return []
    alternate = _ENUM_PYTHON_ALTERNATE if python else _ENUM_JAVA_ALTERNATE
    values.extend(alternate.findall(source))
    if python:
        values.extend((identifier + '/' + version, '')
                      for identifier, version in _ENUM_PYTHON_LEGACY_ALTERNATE.findall(source))
    else:
        default_version = values[0][0].rpartition('/')[2]
        for tag in _ENUM_JAVA_LEGACY_ALTERNATE.findall(source):
            identifier, sep, version = tag.rpartition('; version: ')
            values.append(((identifier if sep else tag) + '/' +
                           (version.rstrip('.') if sep else default_version), ''))
    return list(dict.fromkeys(values))


def _enum_api(source: str, *, python: bool) -> str:
    """Compare executable enum contracts, not representation-specific Javadocs.

    Only Java's canonical SOURCE_ID and SOURCE_RESOURCE fields are excluded:
    these denote the original wire schema rather than the shared enum ABI.
    CANONICAL_SOURCE_VERSION and all enum values/methods stay in the comparison.
    """
    if python:
        tree = ast.parse(source)
        for node in ast.walk(tree):
            if isinstance(node, (ast.Module, ast.ClassDef, ast.FunctionDef,
                                 ast.AsyncFunctionDef)) and node.body:
                first = node.body[0]
                if (isinstance(first, ast.Expr) and isinstance(first.value, ast.Constant)
                        and isinstance(first.value.value, str)):
                    node.body.pop(0)
        return ast.dump(tree, include_attributes=False)
    without_sources = _ENUM_JAVA_SOURCE_CONSTANT.sub('', source)
    without_comments = re.sub(r'/\*.*?\*/', '', without_sources, flags=re.DOTALL)
    return '\n'.join(line.strip() for line in without_comments.splitlines() if line.strip())


def _coalesce_equivalent_enum_sources(existing: str, proposed: str, path: str) -> str:
    """Coalesce format-equivalent enum declarations while retaining all origins.

    Enums are shared named value types across XMLDEFS/JSONDEFS/YAMLDEFS.
    Different descriptions, schema IDs and source locations are expected;
    different code, wire values, public signatures or versions are not.
    The canonical source selected for the compatibility constants is stable
    regardless of input order; all other source identities appear in docs.
    """
    if existing == proposed:
        return existing
    is_java = path.endswith('.java')
    is_python = path.endswith('.py')
    if not ((is_java and 'public enum ' in existing and 'public enum ' in proposed)
            or (is_python and 'class ' in existing and 'class ' in proposed
                and 'Enum' in existing and 'Enum' in proposed)):
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00062__CONFLICTING_DEFS_OUTPUTS_AT_NON_ENUM_DECLARATION_COLLISION, f'{path}'))
    origins_a = _enum_provenance(existing, python=is_python)
    origins_b = _enum_provenance(proposed, python=is_python)
    origins = sorted(set(origins_a + origins_b), key=lambda x: (x[1], x[0]))
    if not origins_a or not origins_b or _enum_api(existing, python=is_python) != _enum_api(proposed, python=is_python):
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00063__CONFLICTING_DEFS_ENUM_DECLARATIONS_AT_VERSUS_ENUM_VALUES_VERSION, f'{path}', f"{origins_a or ['missing canonical provenance']}", f"{origins_b or ['missing canonical provenance']}"))
    versions = {identifier.rpartition('/')[2] for identifier, _ in origins}
    if len(versions) != 1 or not next(iter(versions)).isdigit():
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00064__CONFLICTING_DEFS_ENUM_SCHEMA_VERSIONS_AT, f'{path}', f'{origins}'))
    # First choose a stable source regardless of input/manifest ordering.
    primary = origins[0]
    source = existing if origins_a[0] == primary else proposed
    alternate = _ENUM_PYTHON_ALTERNATE if is_python else _ENUM_JAVA_ALTERNATE
    source = alternate.sub('', source)
    source = (_ENUM_PYTHON_LEGACY_ALTERNATE if is_python
              else _ENUM_JAVA_LEGACY_ALTERNATE).sub('', source)
    extras = [item for item in origins if item != primary]
    if not extras:
        return source
    if is_java:
        marker = ' * @author '
        additions = ''.join(
            (f' * <p>Equivalent enum schema: {name} Source: {resource}</p>\n'
             if resource else f' * <p>Equivalent schema identity: '
                              f'{name.rpartition("/")[0]}; version: '
                              f'{name.rpartition("/")[2]}.</p>\n')
            for name, resource in extras)
        if marker in source:
            return source.replace(marker, additions + marker, 1)
        end = source.find(' */')
        if end < 0:
            raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00004__MISSING_JAVA_ENUM_JAVADOC_AT, (f'{path}',))
        return source[:end] + additions + source[end:]
    match = _ENUM_ORIGIN.search(source) or _ENUM_CANONICAL_IDENTITY.search(source)
    if match is None:
        raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00003__MISSING_PYTHON_ENUM_PROVENANCE_INSERTION_POINT_AT, (f'{path}',))
    additions = ''.join(
        (f'\n    Equivalent enum schema: {name} Source: {resource}' if resource else
         f'\n    Equivalent schema identity: {name.rpartition("/")[0]}; '
         f'version: {name.rpartition("/")[2]}.') for name, resource in extras)
    return source[:match.end()] + additions + source[match.end():]


def _combine_common_scalar(values):
    """Keep constraints that are valid for *every* source representation.

    The representation-specific method retains its full original facets. A
    common getter may advertise only constraints all representations satisfy.
    """
    if not all(isinstance(item, AIcgdResolutionTerminalTypeNode_1) for item in values):
        return values[0]
    first = values[0]
    if any(item.resolution_terminal_type_node_kind != first.resolution_terminal_type_node_kind for item in values[1:]):
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00065__CONFLICTING_SCALAR_TYPE_IN_COMMON_DATAOBJECT_PROJECTION))
    common_format = first.format if all(item.format == first.format for item in values) else ''
    def lower(name):
        bounds = [getattr(item, name) for item in values]
        return min(bounds) if all(x != -1 for x in bounds) else -1
    def upper(name):
        bounds = [getattr(item, name) for item in values]
        return max(bounds) if all(x != -1 for x in bounds) else -1
    def bound(name, minimize):
        bounds = [getattr(item, name) for item in values]
        if not all(x != '' for x in bounds):
            return '', False
        from decimal import Decimal
        winner = min(bounds, key=lambda item: Decimal(item)) if minimize else max(bounds, key=lambda item: Decimal(item))
        return winner, all(getattr(item, name) == winner and getattr(item, 'exclusive_' + name)
                           for item in values)
    minimum, exclusive_minimum = bound('minimum', True)
    maximum, exclusive_maximum = bound('maximum', False)
    return model_replace(first, format=common_format, min_length=lower('min_length'),
                         max_length=upper('max_length'),
                         pattern=first.pattern if all(v.pattern == first.pattern for v in values) else '',
                         minimum=minimum, maximum=maximum,
                         exclusive_minimum=exclusive_minimum,
                         exclusive_maximum=exclusive_maximum,
                         multiple_of=first.multiple_of if all(v.multiple_of == first.multiple_of for v in values) else '')


def _common_member(member, counterparts):
    """Intersect source-neutral metadata without mutating the canonical inputs."""
    values = (member, *counterparts)
    def minimum_bound(attr):
        return min(getattr(value, attr) for value in values)
    def maximum_bound(attr):
        bounds = [getattr(value, attr) for value in values]
        return -1 if -1 in bounds else max(bounds)
    if isinstance(member, AIcgdElement_1) and all(isinstance(v, AIcgdElement_1) for v in values):
        structures = [v.structure for v in values]
        common_structure = _combine_common_scalar(structures)
        return model_replace(member, structure=common_structure,
                             min_item_count=minimum_bound('min_item_count'),
                             max_item_count=maximum_bound('max_item_count'),
                             default_kind=member.default_kind if all(v.default_kind == member.default_kind
                                and v.default_value == member.default_value for v in values) else '',
                             default_value=member.default_value if all(v.default_kind == member.default_kind
                                and v.default_value == member.default_value for v in values) else '',
                             is_empty_allowed=any(v.is_empty_allowed for v in values),
                             is_null_allowed=any(v.is_null_allowed for v in values),
                             xml_wire=next((v.xml_wire for v in values if v.xml_wire is not None), None),
                             key_definitions=member.key_definitions)
    if isinstance(member, AIcgdList_1) and all(isinstance(v, AIcgdList_1) for v in values):
        return model_replace(member, min_item_count=minimum_bound('min_item_count'),
                             max_item_count=maximum_bound('max_item_count'),
                             unique_items=all(v.unique_items for v in values),
                             xml_wire=next((v.xml_wire for v in values if v.xml_wire is not None), None),
                             key_definitions=member.key_definitions)
    # The same public getter can have different internal structure (e.g. XML
    # repeated element versus JSON array). Preserve the first source only for
    # type emission; strip representation metadata from the common projection.
    return member


def _merge_common_contract(path: str, contexts) -> str:
    """Project a single common interface from all available format contracts.

    Source identities and wire metadata remain on the format-specific contracts.
    Every semantic member must have a matching, typed neutral declaration; a
    mismatch is reported with its output path rather than silently discarded.
    Source provenance selects a stable representative for documentation.
    """
    contexts = sorted(contexts, key=lambda context: (
        AIngSourceInputKind_1.XMLDEFS not in context[0].source_bindings,
        context[4], context[5]))
    if len({context[0].inherit_nongenerated_business_parent_interface for context in contexts}) != 1:
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00066__CONFLICTING_BUSINESS_PARENT_INHERITANCE_ACROSS_SCHEMA_FORMATS, f'{path}'))
    if len({context[2].business_parents.get(context[0].identity) for context in contexts}) != 1:
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00067__CONFLICTING_BUSINESS_PARENT_NAMES_ACROSS_SCHEMA_FORMATS, f'{path}'))
    representations = {}
    for node, *_ in contexts:
        for kind in node.source_bindings:
            if kind in representations and representations[kind] != node:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00096__MULTIPLE_INCOMPATIBLE_REPRESENTATIONS, f'{path}', f'{kind}'))
            representations[kind] = node

    # The published URL belongs to each source document, not to the arbitrary
    # common emitter selected for one merged Java/Python type.
    schema_urls = {}
    for context in contexts:
        for key, value in context[2].schema_urls.items():
            previous = schema_urls.setdefault(key, value)
            if previous != value:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00097__CONFLICTING_PUBLISHED_SCHEMA_URL_FOR, f'{path}', f'{key}'))

    def render_shared(node, nodes, emitter, language):
        renderer = emitter.with_source_representations(representations, schema_urls)
        parents = renderer._choice_parents(nodes)
        return (renderer._java_source(node, nodes, parents) if language == 'java'
                else renderer._python_source(node, nodes, parents))

    if len(contexts) == 1:
        node, nodes, emitter, _, language, _ = contexts[0]
        return render_shared(node, nodes, emitter, language)
    # Exclusive alternatives are not objects with a common getter map. Their
    # shared CHOICE interface is deliberately empty; the concrete variants
    # remain format-owned and keep their complete alternative metadata.
    shapes = [context[0].structure for context in contexts]
    if all(isinstance(item, AIcgdElementList_1) and item.composition.name == 'CHOICE'
           for item in shapes):
        node, nodes, emitter, _, language, _ = contexts[0]
        return render_shared(node, nodes, emitter, language)
    entries = []
    for node, nodes, emitter, roots, language, original in contexts:
        structure = node.structure
        if not isinstance(structure, AIcgdElementList_1):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00083__COMMON_REPRESENTATION_MERGING_OF_NON_OBJECT_TYPES_REQUIRES_AN, f'{path}'))
        target = language
        fields = {field[0]: field for field in emitter._fields(node, nodes, target)}
        children = {member.name: member for member in structure.children
                    if isinstance(member, (AIcgdElement_1, AIcgdList_1, AIcgdMap_1))}
        entries.append((node, nodes, emitter, roots, language, fields, children))
    # A representation may specialize the wire format, but it must never
    # introduce a business field missing from the shared semantic contract.
    # In particular do not discard incompatible members or invent Object/Any.
    shared = set.union(*(set(entry[5]) for entry in entries))
    for name in sorted(shared):
        missing = [','.join(sorted(kind.name for kind in entry[0].source_bindings))
                   for entry in entries if name not in entry[5]]
        if missing:
            raise ValueError(
                _catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00084__SEMANTIC_FIELD_IS_ABSENT_IN_HARMONIZE_THE_XML_JSON, f'{path}', f'{name!r}', f"{', '.join(missing)}"))
        signatures = {(entry[5][name][1], entry[5][name][3]) for entry in entries}
        if len(signatures) != 1:
            differences = '; '.join(
                f'{",".join(sorted(kind.name for kind in entry[0].source_bindings))}: '
                f'{entry[5][name][1]!r}, '
                f'{entry[5][name][3]!r}' for entry in entries)
            raise ValueError(
                _catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00085__INCOMPATIBLE_TYPES_FOR_SEMANTIC_FIELD_HARMONIZE_THE_XML_JSON, f'{path}', f'{name!r}', f'{differences}'))
    first = entries[0]
    node, nodes, emitter, roots, language = first[:5]
    children = [(_common_member(member, tuple(entry[6][member.name] for entry in entries[1:]))
                 if member.name in shared else None)
                for member in node.structure.children if hasattr(member, 'name')]
    bindings = {}
    for source in representations.values():
        for kind, values in source.source_bindings.items():
            if kind in bindings:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00098__AMBIGUOUS_SOURCE_REPRESENTATION, f'{path}', f'{kind}'))
            bindings[kind] = values
    projected = model_replace(node, source_bindings=bindings, structure=model_replace(node.structure,
        children=tuple(child for child in children if child is not None)))
    # Preserve the other named declarations as type-resolution dependencies,
    # including synthetic types referenced by retained common getters.
    projected_types = dict(nodes, **{node.identity: projected})
    return render_shared(projected, projected_types, emitter, language)


def _execute_manifests(manifests: list[Path], *, check: bool = False,
                       cleanup_output_folder_before_generation: bool = False) -> int:
    """Internal canonical compilation, never a second public configuration API."""
    if not manifests:
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00068__NO_DEFS_INPUT_SCHEMAS_SELECTED))
    registry = SchemaRegistry(manifests)
    compilations = [_compile_manifest(manifest, registry=registry) for manifest in manifests]
    plans = _plan_compilations(compilations)
    _finalize_selected_contracts(compilations, plans, registry)
    prepared = [_render_compilation(compilation, {lang: plans[index, lang]
                 for lang, *_ in compilation[-1]}, include_common_context=True)
                for index, compilation in enumerate(compilations)]
    repository = prepared[0][0]
    outputs = {}
    common_groups = defaultdict(list)
    for repo, files, common in prepared:
        if repo != repository:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00086__ALL_DEFS_INPUTS_MUST_SHARE_ONE_REPOSITORY_ROOT))
        for path, context in common.items():
            common_groups[path].append(context)
        for path, content in files.items():
            if path in common:
                continue
            if path in outputs:
                outputs[path] = _coalesce_equivalent_enum_sources(outputs[path], content, path)
                continue
            outputs[path] = content
    for path, contexts in sorted(common_groups.items()):
        if path in outputs:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00087__SOURCE_SPECIFIC_COMMON_OUTPUT_COLLISION, str(path)))
        outputs[path] = _merge_common_contract(path, contexts)
    for path in publish(repository, outputs, check=check,
                        cleanup_output_folder_before_generation=cleanup_output_folder_before_generation):
        print(path)
    return 0


def main(args: list[str] | None = None) -> int:
    """Generate via the standard qualified Defs options and layered settings."""
    from ._standard_cli import execute
    return execute(list(args) if args is not None else __import__('sys').argv[1:])


if __name__ == '__main__':
    from eu.algites.tool.codegen.common.diagnostics import report_exception, find_fatal
    try:
        raise SystemExit(main())
    except Exception as failure:
        if find_fatal(failure) is not None:
            report_exception(failure, generator='Defs Codegen (Python)')
            raise SystemExit(1) from None
        raise
