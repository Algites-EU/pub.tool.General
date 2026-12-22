"""Opt-in native canonical Defs CLI, separate from the historical .old CLI.

This CLI exercises the new schema frontend + validation + source emitter end to
end for the explicitly supported contract subset. Naming catalogs and all
source roots are supplied by a checked-in JSON manifest. No legacy generator
is called, and generated files are only written in owned *.gen roots. The
historical bootstrap remains unchanged until full schema parity is verified.
"""
from __future__ import annotations

from eu.algites.lib.naming.convention.aicd_single_name_component_value import AIcdSingleNameComponentValue

from eu.algites.lib.naming.convention.aii_name_component_value import AIiNameComponentValue

from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_fatal as _catalog_fatal

from eu.algites.tool.codegen.defs.impl.standard.canonical_model_linker import _linked_external_ids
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
    AIcgdElementList_1, AIcgdElement_1, AIcgdCollectionNode_1, AIcgdMap_1,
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


def _dependency_document(kind, resource, content, manifest, manifest_file):
    from eu.algites.lib.naming.convention.impl.standard.aic_name_convention_catalog import AIcNameConventionCatalog
    from eu.algites.tool.codegen.defs.impl.standard.canonical_schema_identity import extract_schema_identity, STANDARD_PROFILE
    setting = manifest.get('input_naming', {}).get(kind.value.lower(), {})
    profile = setting.get('identity_profile')
    catalog = (AIcNameConventionCatalog.load(_selected_file(manifest_file, setting['catalog']))
               if profile and profile != STANDARD_PROFILE else None)
    key = extract_schema_identity(kind, content, resource, catalog, profile)
    return AIcdDefsCodegenSourceDocument(kind, resource, content, schema_identity_key=key)


def _documents(repository: Path, inputs: list[dict[str, str]],
               manifest_file: Path, input_naming: Mapping[str, Any], package_name: str = "", *, catalog_cache=None):
    """Read typed source schemas with exact repository-relative provenance."""
    from eu.algites.lib.naming.convention.impl.standard.aic_name_convention_catalog import (
        AIcNameConventionCatalog)
    if catalog_cache is None:
        catalog_cache = {}
    catalogs = {}
    for kind in {entry['kind'].lower() for entry in inputs}:
        setting = input_naming.get(kind)
        if not isinstance(setting, Mapping) or not {'catalog', 'profile'} <= set(setting) or set(setting) - {'catalog', 'profile', 'identity_profile'}:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00069__MISSING_EXPLICIT_SOURCE_FILENAME_NAMING_CATALOG_PROFILE_FOR, f'{kind}'))
        catalog_file = _selected_file(manifest_file, setting['catalog'])
        if catalog_file not in catalog_cache:
            catalog_cache[catalog_file] = AIcNameConventionCatalog.load(catalog_file)
        catalogs[kind] = (catalog_cache[catalog_file], setting['profile'])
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
        if parsed is None or not AIiNameComponentValue.single_value_or_none(parsed.variables, 'identifier') or not AIiNameComponentValue.single_value_or_none(parsed.variables, 'version'):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00072__FILENAME_DOES_NOT_MATCH_CONFIGURED_PROFILE_WITH_IDENTIFIER_AND, f'{file}', f'{kind}', f'{selected!r}'))
        variables = parsed.variables
        source_identifier_convention = catalog.variable_convention(selected, 'file_name_stem', "identifier")
        root_name = catalog.format(selected, 'type_name', variables,
                                   source_identifier_convention)
        version = AIiNameComponentValue.require_single_value(variables, 'version')
        if kind == 'xmldefs':
            declared_version = ET.fromstring(content).attrib.get('x-algites-schema-version')
            if declared_version and str(declared_version) != version:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00088__XS_SCHEMA_X_ALGITES_SCHEMA_VERSION_DOES_NOT_MATCH, f'{file}', f'{declared_version!r}', f'{version!r}'))
        if isinstance(content, Mapping):
            declared_version = content.get('x-algites-schema-version')
            if declared_version is not None and str(declared_version) != version:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00089__X_ALGITES_SCHEMA_VERSION_DOES_NOT_MATCH_FILENAME_VERSION, f'{file}', f'{declared_version!r}', f'{version!r}'))
        from eu.algites.tool.codegen.defs.impl.standard.canonical_schema_identity import extract_schema_identity, STANDARD_PROFILE
        identity_profile = input_naming[kind].get("identity_profile")
        identity_key = extract_schema_identity(_KINDS[kind], content, filename,
            catalog if identity_profile and identity_profile != STANDARD_PROFILE else None, identity_profile)
        documents.append(AIcdDefsCodegenSourceDocument(_KINDS[kind],
            file.relative_to(repository).as_posix(), content, root_name, version,
            (package_name.replace(".", "/") + "/" + AIiNameComponentValue.require_single_value(variables, "identifier")) if package_name else "", identity_key))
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
        explicit_version = declaration.schema_version if any(b.schema_id for values in declaration.source_bindings.values() for b in values) else ''
        if explicit_version:
            selected_versions = {explicit_version}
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
        typename = profile.composed_name(compositions[role], semantic_name, version=AIcdSingleNameComponentValue(str(version)))
        module = (profile.composed_name(compositions[role + '_file'], semantic_name,
                                        version=AIcdSingleNameComponentValue(str(version))) if language == 'python' else typename)
        result[declaration.identity] = (typename, module)
    return result




def _existing_contracts(roots: tuple[Path, ...],
                        required_ids: frozenset | None = None, *, ignore_schema_path_prefix=False) -> dict:
    """Find external contracts by schema identity and actual interface inheritance.

    One unified DataObject can declare independent XMLDEFS, JSONDEFS and
    YAMLDEFS identities. Each points to the same canonical read-only contract;
    transient compiled/ABI seed copies cannot override the current source.
    Genuine unrelated source declarations sharing an identity are errors.
    """
    from eu.algites.tool.codegen.defs.impl.standard.canonical_identity_index import TypeIdentityKey
    from ._class_contracts import Contract, read_class_contracts
    aliases = {}
    # schema identity -> technology -> fully qualified symbol -> immediate bases
    candidates: dict[TypeIdentityKey, dict[str, dict[str, frozenset[str]]]] = {}
    origins: dict[tuple[TypeIdentityKey, str, str], Path] = {}
    if required_ids is not None and not required_ids:
        return {}

    def add_candidate(a_contract: Contract, language: str, source: Path) -> None:
        """Index the complete contract and retain exact collision provenance."""
        key_id, identity, symbol, parents = a_contract
        if identity is None:
            return
        if key_id is not None:
            aliases.setdefault(key_id, set()).add(identity)
        key_id = identity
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

    def java_identities(content):
        result = []
        matches = re.finditer(r'@(?:[\w.]+\.)?AIaDataObject\s*\(((?:"(?:\\.|[^"\\])*"|[^"()])*)\)', content)
        for match in matches:
            values = {}
            for field, literal in re.findall(r'(schemaPathPrefix|schemaPathComponents|schemaName|schemaIdentityVersion|typePathComponents|typeName)\s*=\s*("(?:\\.|[^"\\])*"|\{[^}]*\})', match.group(1)):
                values[field] = (tuple(json.loads(x) for x in re.findall(r'"(?:\\.|[^"\\])*"', literal))
                                 if literal.startswith('{') else json.loads(literal))
            identity = TypeIdentityKey.from_metadata(values)
            if identity is not None:
                result.append(identity)
        return tuple(result)

    def java_identity(content):
        return next(iter(java_identities(content)), None)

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
            location = re.search(url_pattern, metadata)
            if location:
                result.add(location.group(1))
        return result

    def python_schema_keys(aDeclaration: ast.ClassDef, aImports: dict[str, str]):
        """Read only schema decorators attached to this class, without importing it."""
        locKeys: set[str] = set()
        identities = []
        calls = list(aDeclaration.decorator_list)
        calls.extend(statement.value for statement in aDeclaration.body
                     if isinstance(statement, ast.Assign) and any(isinstance(target, ast.Name)
                         and target.id in ('__data_object__', '__json_schema__', '__yaml_schema__', '__xml_schema__')
                         for target in statement.targets))
        calls.extend(item for statement in aDeclaration.body
                     if isinstance(statement, ast.Assign) and isinstance(statement.value, ast.Tuple)
                     and any(isinstance(target, ast.Name) and target.id == '__equivalent_data_objects__'
                             for target in statement.targets)
                     for item in statement.value.elts)
        for locDecorator in calls:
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

            if locName in ('AIaDataObject', 'AIcdDataObject'):
                fields = ('schemaPathPrefix', 'schemaPathComponents', 'schemaName',
                          'schemaIdentityVersion', 'typePathComponents', 'typeName')
                values = {field: ast.literal_eval(locArguments[snake]) for field in fields
                          if (snake := re.sub(r'([A-Z])', r'_\1', field).lower()) in locArguments}
                identity = TypeIdentityKey.from_metadata(values)
                if identity is not None:
                    identities.append(identity)
            elif locName in ('AIaDataObjectJsonSchema', 'AIaDataObjectYamlSchema'):
                locUrl = string_value('schema_url')
                if locUrl and locUrl.startswith('https://'):
                    locKeys.add(locUrl)
            elif locName == 'AIaDataObjectXmlSchema':
                locNameValue, locNamespace = string_value('namespace_local_name'), string_value('namespace')
                locKind = locArguments.get('definition_kind')
                if locNameValue and locNamespace is not None and isinstance(locKind, ast.Attribute):
                    if locKind.attr == 'TYPE':
                        locKeys.add('{' + locNamespace + '}' + locNameValue)
                    elif locKind.attr == 'ELEMENT':
                        locKeys.add('xml:element:' + ('{' + locNamespace + '}' if locNamespace else '') + locNameValue)
        return locKeys, identities

    # These are fixed framework API symbols, not generated naming conventions.
    python_sdo_bases = frozenset({
        'eu.algites.lib.data.smartdataobject.aii_smart_data_object.AIiSmartDataObject',
        'eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object.AIiTypedSmartDataObject',
        'eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object.AIcSmartDataObject',
        'eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object.AIcTypedSmartDataObject',
        'eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy.AIcSmartDataObjectProxy',
    })
    java_sdo_bases = frozenset({
        'eu.algites.lib.data.smartdataobject.AIiSmartDataObject',
        'eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject',
    })

    def python_declarations(content: str, module: str):
        """Use actual producer symbols and class-local schema metadata; never import a dependency."""
        tree = ast.parse(content)
        imports: dict[str, str] = {}
        for statement in tree.body:
            if isinstance(statement, ast.ImportFrom):
                package = module.split('.')[:-statement.level] if statement.level else []
                prefix = '.'.join([*package, *([statement.module] if statement.module else [])])
                for alias in statement.names:
                    imports[alias.asname or alias.name] = prefix + '.' + alias.name
            elif isinstance(statement, ast.Import):
                for alias in statement.names:
                    imports[alias.asname or alias.name.split('.')[0]] = (
                        alias.name if alias.asname else alias.name.split('.')[0])

        def resolve(node: ast.expr) -> str:
            if isinstance(node, ast.Subscript):
                return resolve(node.value)
            if isinstance(node, ast.Name):
                return imports.get(node.id, module + '.' + node.id)
            if isinstance(node, ast.Attribute):
                return resolve(node.value) + '.' + node.attr
            return ''

        for declaration in tree.body:
            if not isinstance(declaration, ast.ClassDef):
                continue
            bases = frozenset(resolve(base) for base in declaration.bases)
            if bases.intersection({'enum.Enum', 'enum.IntEnum', 'enum.StrEnum'}):
                keys, identities = python_schema_keys(declaration, imports)
                for identity in identities:
                    yield declaration.name, frozenset(), keys, True, identity
                continue
            keys, identities = python_schema_keys(declaration, imports)
            identity = next(iter(identities), None)
            implementation = any(isinstance(decorator, ast.Call) and
                resolve(decorator.func) == (
                    'eu.algites.lib.data.smartdataobject.impl.common.'
                    'aia_smart_data_object_implementation_binding.AIaSmartDataObjectImplementationBinding')
                for decorator in declaration.decorator_list)
            if (keys or identity) and not implementation and not bases.intersection(python_sdo_bases):
                yield declaration.name, bases, keys, False, identity

    def java_bases(content: str, match: re.Match[str], package: str) -> frozenset[str]:
        """Resolve source parents as binary .class parents using Java imports."""
        header = content[match.end():content.find('{', match.end())]
        imports = {
            name.rsplit('.', 1)[-1]: name
            for name in re.findall(r'^\s*import\s+(?!static\b)([\w.]+)\s*;',
                                   content, flags=re.M)
        }
        # The common contract can have parameterized parents. Remove generic
        # arguments at arbitrary nesting depth before splitting interface names.
        depth = 0
        flat = []
        for character in header:
            if character == '<':
                depth += 1
            elif character == '>':
                depth -= 1
            elif depth == 0:
                flat.append(character)
        if depth != 0:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00077__MALFORMED_GENERIC_INTERFACE_PARENTS_FOR, f'{package}', f'{match.group(1)}'))
        inheritance = re.search(r'\bextends\s+(.+)', ''.join(flat), flags=re.S)
        if not inheritance:
            return frozenset()
        return frozenset(
            name if '.' in name else imports.get(name, package + '.' + name)
            for part in inheritance.group(1).split(',')
            if part.strip() and (name := part.strip().split()[0])
        )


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
            for contract in read_class_contracts(file):
                add_candidate(contract, 'java', file)
        for branch, extension in (('java.gen', '.java'), ('python.gen', '.py')):
            for file in discovered[extension]:
                relative_parts = file.relative_to(root).parts
                source_root = next((parent for parent in file.parents
                                    if parent.name in (branch, branch + '.boot')), None)
                # Source checkout paths are explicit; unpacked distributions
                # use the dependency root (or its installation wrapper).
                module_parts = relative_parts
                wrapper = next((i for i, part in enumerate(relative_parts[:-1])
                                if part in {'site-packages', 'purelib', 'platlib'}), None)
                if wrapper is not None:
                    module_parts = relative_parts[wrapper + 1:]
                published_python_module = (branch == 'python.gen' and
                    (wrapper is not None or (
                        not (root / 'devops').is_dir() and
                        not (root / 'modustro-artifact.yml').exists() and
                        not any(relative_parts[i:i+3] in (('src', 'product', 'python'), ('src', 'develop', 'python'))
                                for i in range(len(relative_parts) - 2)))))
                if file.stat().st_size > 2_000_000 or (source_root is None and not published_python_module):
                    continue
                content = file.read_text(encoding='utf-8')
                if branch == 'python.gen':
                    module = ('.'.join(file.relative_to(source_root).with_suffix('').parts)
                              if source_root is not None else '.'.join(module_parts).removesuffix('.py'))
                    # Avoid parsing arbitrary unrelated distribution modules.
                    if not any(marker in content for marker in (
                            'AIaDataObjectJsonSchema', 'AIaDataObjectYamlSchema',
                            'AIaDataObjectXmlSchema', 'AIcdDataObject', 'AIaDataObject', 'Canonical identity:', 'Equivalent schema identity:')):
                        continue
                    for name, parents, keys, is_enum, identity in python_declarations(content, module):
                        if source_root is not None and source_root.name.endswith('.boot') and not is_enum:
                            continue
                        for key_id in keys or {None}:
                            add_candidate(Contract(key_id, identity, module + '.' + name, parents), 'python', file)
                    continue
                pack = java_package.search(content)
                enum_type = re.search(r'\bpublic\s+enum\s+(\w+)', content)
                if enum_type and pack:
                    for identity in java_identities(content[:enum_type.start()]):
                        add_candidate(Contract(None, identity, pack.group(1) + '.' + enum_type.group(1), frozenset()), 'java', file)
                    continue
                if source_root is not None and source_root.name.endswith('.boot'):
                    continue
                typ = java_type.search(content)
                if not pack or not typ:
                    continue
                keys = java_schema_keys(content)
                identity = java_identity(content)
                if not keys and identity is None:
                    continue
                package = pack.group(1)
                symbol = package + '.' + typ.group(1)
                parents = java_bases(content, typ, package)
                if parents.intersection(java_sdo_bases):
                    continue
                language = 'java'
                for key_id in keys or {None}:
                    add_candidate(Contract(key_id, identity, symbol, parents), language, file)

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

    # Resolve source aliases at the input boundary only. Candidate selection is
    # always by the full canonical key, including its exact version.
    alias_queries = {} if required_ids is not None else {
        alias: keys for alias, keys in aliases.items()}
    requested = set(candidates) if required_ids is None else {
        key for key in required_ids if isinstance(key, TypeIdentityKey)}
    if required_ids is not None:
        alias_queries = {alias: aliases[alias] for alias in required_ids
                         if isinstance(alias, str) and alias in aliases}
    if ignore_schema_path_prefix and required_ids is not None:
        requested = {key.ignoring_schema_path_prefix() for key in requested}
        requested = {key for key in candidates
                     if key.ignoring_schema_path_prefix() in requested}
    for alias, keys in alias_queries.items():
        if len(keys) != 1:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00604__CONFLICTING_CANONICAL_IDENTITY, f'{alias}: {keys}'))
    canonical_queries = requested | {next(iter(keys)) for keys in alias_queries.values()}
    canonical_result: dict[TypeIdentityKey, dict] = {}
    for key_id in canonical_queries:
        languages = candidates.get(key_id)
        if languages is None:
            continue
        selected = {}
        if 'java' in languages:
            selected['java'] = unique_most_derived(key_id, 'java', languages['java'])
        if 'python' in languages:
            symbol = unique_most_derived(key_id, 'python', languages['python'])
            selected['python_module'], selected['python_type'] = symbol.rsplit('.', 1)
        selected["identity"] = key_id
        canonical_result[key_id] = selected
    result = {key: canonical_result[key] for key in requested if key in canonical_result}
    result.update({alias: canonical_result[key] for alias, keys in alias_queries.items()
                   if (key := next(iter(keys))) in canonical_result})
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
                      selected_contracts=None, registry=None, dependency_documents=None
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
        if not {'java', 'python_module', 'python_type'} <= set(contract):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00080__INCOMPLETE_EXTERNAL_JAVA_PYTHON_CONTRACT, str(reference)))
        # A selected enum declaration was read directly from a source input.
        # Its own compilation validates it; no publication or network fetch is required.
        if reference not in (selected_contracts or {}) or reference in manifest.get("external_contracts", {}):
            resolved = resolver.resolve(reference)
            if dependency_documents is not None:
                kind = (AIngSourceInputKind_1.XMLDEFS if resolved.uri.endswith('.xsd')
                        else AIngSourceInputKind_1.YAMLDEFS if resolved.uri.endswith('.yamldef.schema.json')
                        else AIngSourceInputKind_1.JSONDEFS)
                dependency_documents.append(_dependency_document(
                    kind, resolved.uri, resolved.content if kind is AIngSourceInputKind_1.XMLDEFS
                    else json.loads(resolved.content), manifest, manifest_file))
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
            if dependency_documents is not None:
                dependency_documents.append(_dependency_document(AIngSourceInputKind_1.XMLDEFS,
                    location, imported, manifest, manifest_file))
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
                    if {'java', 'python_module', 'python_type'} <= set(contract):
                        result[identity] = contract
    if dependency_documents is not None:
        for resource, content in scalar_schemas.items():
            if '#' not in resource:
                kind = AIngSourceInputKind_1.YAMLDEFS if resource.endswith('.yamldef.schema.json') else AIngSourceInputKind_1.JSONDEFS
                dependency_documents.append(_dependency_document(kind, resource, content, manifest, manifest_file))
    return result, frozenset(declared_xsd), imported_documents, scalar_schemas

class SchemaRegistry:
    """Invocation-scoped source index; registration never depends on emitted files."""
    pending = {'java': 'AIxPendingContract', 'python_type': 'AIxPendingContract',
               'python_module': 'aix_pending_contract'}

    def __init__(self, manifests):
        self.batches = {}
        self.naming_profiles = {}
        input_catalogs = {}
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
                              manifest.get('input_naming', {}), manifest['package_name'],
                              catalog_cache=input_catalogs)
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

    def dependencies_for(self, documents):
        """Select only the invocation documents reachable from this source batch.

        Other formats of a selected schema are independent emission inputs, not
        implicit dependencies. Actual references may cross format boundaries.
        """
        seen = {doc.resource for doc in documents}
        pending = list(documents)
        dependencies = []
        while pending:
            source = pending.pop(0)
            resources = set()
            if source.kind is AIngSourceInputKind_1.XMLDEFS:
                root = ET.fromstring(source.content)
                for child in root:
                    if child.tag == '{http://www.w3.org/2001/XMLSchema}import':
                        location = child.get('schemaLocation', '')
                        namespace = child.get('namespace', '')
                        matches = self.xml_namespaces.get(namespace, ())
                        if location == namespace and len(matches) == 1:
                            resources.add(matches[0].resource)
                        else:
                            resource = urljoin(source.resource, location)
                            if resource in self.documents:
                                resources.add(resource)
            else:
                base = str(source.content.get('$id') or source.resource)
                for ref in _json_contract_refs(source.content):
                    qualified = urljoin(base, ref)
                    for alias in (qualified, qualified.partition('#')[0]):
                        resources.update(resource for resource, _ in self.aliases.get(alias, ()))
                        if alias in self.uris:
                            resources.add(self.uris[alias])
                        if alias in self.documents:
                            resources.add(alias)
                    if not self.aliases.get(qualified) and ref in self.aliases:
                        resources.update(resource for resource, _ in self.aliases[ref])
            for resource in sorted(resources - seen):
                document = self.documents[resource]
                seen.add(resource)
                pending.append(document)
                dependencies.append(document)
        return dependencies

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
        for locLanguage, locNaming, locCompiled, locDeclarations, _ in locBatches:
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
                if isinstance(locNode.structure, (AIcgdResolutionTerminalTypeNode_1, AIcgdCollectionNode_1)):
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
                    locIdentity = locCompiled.identity_keys.get(locNode.identity)
                    if locIdentity is not None and any(binding.schema_id for bindings in locNode.source_bindings.values() for binding in bindings):
                        locSymbol['identity'] = locIdentity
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
            if locCompilation[6].get(locAlias) == registry.pending:
                locCompilation[6][locAlias] = dict(locSymbol)


def _compile_manifest(manifest_file: Path, *, selected_contracts=None, registry=None, target=None):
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
    if manifest.get('schema_locations_property_file'):
        locations = SchemaReferenceResolver._load_locations(
            _selected_file(manifest_file, manifest['schema_locations_property_file']))
        for source in documents:
            if source.kind != AIngSourceInputKind_1.XMLDEFS:
                continue
            path = (repository / source.resource).resolve(strict=True)
            urls = [url for url, target in locations.items() if url.endswith('.xsd') and target == path]
            if len(urls) > 1:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00503__CONFLICTING_PUBLISHED_URL_FOR,
                                               source.resource))
            if urls:
                schema_urls[(source.kind, source.resource)] = urls[0]
    dependency_documents = list(registry.dependencies_for(documents)) if registry else []
    external, external_xsd_types, external_xsd_documents, external_scalar_schemas = _external_parents(
        manifest, manifest_file, documents, selected_contracts, registry, dependency_documents)
    versions = manifest.get('versions', {})
    batches = []
    for language in sorted(manifest['profiles']):
        if target is not None and language != target:
            continue
        settings = manifest['profiles'][language]
        profiles = registry.naming_profiles if registry else {}
        key = (manifest_file.parent, language, json.dumps(settings, sort_keys=True))
        if key not in profiles:
            profiles[key] = _profile(manifest_file, settings)
        naming = profiles[key]
        compiled = AIcDefsCodegenCanonicalPipeline(
            naming, schema, external_xsd_types=external_xsd_types,
            external_xsd_documents=external_xsd_documents,
            external_scalar_schemas=external_scalar_schemas,
            dependency_documents=dependency_documents).process(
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
                emits = (not isinstance(node.structure, AIcgdCollectionNode_1)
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
            business_parents=parent_names, target_language=language, resolver=compiled.resolver(external))
        produced = [item for item in emitter.render(compiled.types) if item.language == language]
        output_root = _inside(repository, manifest['output_dirs'][language], generated=True)
        if include_common_context:
            # Retain the linked, representation-specific canonical graph as the
            # authoritative material for cross-format common contract merging.
            # Never parse generated Java/Python text to recover schema semantics.
            shared_emitter = AIcDefsCodegenCanonicalSourceEmitter(
                naming, common_names, package, external_parents=external,
                schema_urls=schema_urls, common_projection=True, qualified_references=qualified,
                business_parents=parent_names, target_language=language, resolver=compiled.resolver(external))
            shared_files = shared_emitter.render(compiled.types)
            nodes = {node.identity: node for node in declarations}
            for shared in shared_files:
                if shared.language != language:
                    continue
                relative = (output_root / shared.relative_path).relative_to(repository).as_posix()
                common_context[relative] = (shared.declaration, nodes,
                                            shared_emitter, compiled.types, language, shared.content)
        for item in produced:
            file = output_root / item.relative_path
            if not file.is_relative_to(output_root):
                raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00005__INVALID_GENERATED_RELATIVE_PATH, ())
            relative = file.relative_to(repository).as_posix()
            if include_common_context and relative not in common_context \
                    and not isinstance(item.declaration.structure, AIcgdEnum_1):
                # A schema dialect no longer owns a separate nominal SDO
                # read-only interface: the unified contract is the output.
                continue
            if relative in outputs:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00095__DUPLICATE_GENERATED_OUTPUT_FILE, str(relative)))
            outputs[relative] = item
    return (repository, outputs, common_context) if include_common_context else (repository, {path: item.content for path, item in outputs.items()})


def prepare(manifest_file: Path, *, include_common_context: bool = False):
    """Compile and render a single internal manifest with a complete name plan."""
    registry = SchemaRegistry([manifest_file])
    compilation = _compile_manifest(manifest_file, registry=registry)
    planned = _plan_compilations([compilation])
    _finalize_selected_contracts([compilation], planned, registry)
    rendered = _render_compilation(compilation, {lang: planned[0, lang]
        for lang, *_ in compilation[-1]}, include_common_context=include_common_context)
    if include_common_context:
        repository, outputs, common = rendered
        return repository, outputs, common
    return rendered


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



_ENUM_JAVA_ALTERNATE = re.compile(r'(?m)^ \* <p>Equivalent schema identity: TypeIdentityKey\(.*?</p>\n')
_ENUM_PYTHON_ALTERNATE = re.compile(r'(?m)\n    Equivalent schema identity: TypeIdentityKey\(.*?(?=\n|""")')
_ENUM_JAVA_SOURCE_CONSTANT = re.compile(
    r'(?m)^\s*public static final String CANONICAL_SOURCE_(?:ID|RESOURCE)\s*=\s*"(?:\\.|[^"\\])*";\s*$')


def _enum_api(source: str, *, python: bool) -> str:
    """Compare executable enum contracts, not representation-specific Javadocs.

    Only Java's canonical SOURCE_ID and SOURCE_RESOURCE fields are excluded:
    these denote the original wire schema rather than the shared enum ABI.
    CANONICAL_SOURCE_VERSION and all enum values/methods stay in the comparison.
    """
    if python:
        tree = ast.parse(re.sub(r"(?m)^    (?:__data_object__|__equivalent_data_objects__) = .*\s*$", "", source))
        for node in ast.walk(tree):
            if isinstance(node, (ast.Module, ast.ClassDef, ast.FunctionDef,
                                 ast.AsyncFunctionDef)) and node.body:
                first = node.body[0]
                if (isinstance(first, ast.Expr) and isinstance(first.value, ast.Constant)
                        and isinstance(first.value.value, str)):
                    node.body.pop(0)
        return ast.dump(tree, include_attributes=False)
    without_sources = _ENUM_JAVA_SOURCE_CONSTANT.sub('', source)
    without_sources = re.sub(r"(?m)^@eu\.algites\.lib\.data\.dataobject\.AIaDataObject\((?:description|schemaPathPrefix) = .*\)\s*$", "", without_sources)
    without_comments = re.sub(r'/\*.*?\*/', '', without_sources, flags=re.DOTALL)
    return '\n'.join(line.strip() for line in without_comments.splitlines() if line.strip())


def _coalesce_equivalent_enum_sources(existing, proposed, path: str):
    """Merge enum API and structured provenance before publication."""
    from dataclasses import replace
    a, b = existing.content, proposed.content
    is_java = path.endswith('.java')
    is_python = path.endswith('.py')
    if not ((is_java and 'public enum ' in a and 'public enum ' in b)
            or (is_python and 'class ' in a and 'class ' in b and 'Enum' in a and 'Enum' in b)):
        if a == b:
            return existing
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00062__CONFLICTING_DEFS_OUTPUTS_AT_NON_ENUM_DECLARATION_COLLISION, path))
    if not existing.identities or not proposed.identities or _enum_api(a, python=is_python) != _enum_api(b, python=is_python):
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00063__CONFLICTING_DEFS_ENUM_DECLARATIONS_AT_VERSUS_ENUM_VALUES_VERSION, path, str(existing.identities), str(proposed.identities)))
    identities = tuple(sorted(set(existing.identities + proposed.identities), key=lambda key: (key.schema_identity.schema_path_prefix or "", key.schema_identity.schema_path_components, key.schema_identity.schema_name, key.schema_identity.schema_version or "", key.type_path_components, key.type_name)))
    versions = {key.schema_identity.schema_version for key in identities}
    if len(versions) != 1 or None in versions or not next(iter(versions)).isdigit():
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00064__CONFLICTING_DEFS_ENUM_SCHEMA_VERSIONS_AT, path, str(identities)))
    primary = existing if existing.type_identity == identities[0] else proposed
    source = (_ENUM_PYTHON_ALTERNATE if is_python else _ENUM_JAVA_ALTERNATE).sub('', primary.content)
    source = re.sub(r"(?m)^@eu\.algites\.lib\.data\.dataobject\.AIaDataObject\(schemaPathPrefix = .*\)\n", "", source)
    source = re.sub(r"(?m)^    __equivalent_data_objects__ = .*\n", "", source)
    if len(identities) > 1:
        if is_java:
            additions = ''.join(f' * <p>Equivalent schema identity: {key}</p>\n' for key in identities[1:])
            end = source.find(' * @author ')
            if end < 0:
                end = source.find(' */')
        else:
            additions = ''.join(f'\n    Equivalent schema identity: {key}' for key in identities[1:])
            end = source.find('"""', source.find('Canonical identity:'))
        if end >= 0:
            source = source[:end] + additions + source[end:]
    return replace(primary, content=source, identities=identities)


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
        common_structure = (_common_member(structures[0], structures[1:])
                            if all(isinstance(v, AIcgdCollectionNode_1) for v in structures)
                            else _combine_common_scalar(structures))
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
    if isinstance(member, AIcgdCollectionNode_1) and all(isinstance(v, AIcgdCollectionNode_1) for v in values):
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
                    if isinstance(member, (AIcgdElement_1, AIcgdCollectionNode_1, AIcgdMap_1))}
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
    if (os.environ.get('ALGITES_DEFS_PARALLEL_TARGETS') == '1'
            and all(set(_read_document(path)['profiles']) == {'java', 'python'} for path in manifests)):
        from concurrent.futures import ProcessPoolExecutor
        from multiprocessing import get_context
        # Keep every package in the same naming domain in one process. Only
        # rendered sources cross process boundaries, never live SDO instances.
        print('Defs Codegen: parallel targets java + python (2 processes)', flush=True)
        with ProcessPoolExecutor(max_workers=2, mp_context=get_context('spawn')) as pool:
            java, python = [pool.submit(_prepare_outputs, manifests, lang)
                            for lang in ('java', 'python')]
            repository, outputs = java.result()
            other_repository, other = python.result()
        if repository != other_repository:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00086__ALL_DEFS_INPUTS_MUST_SHARE_ONE_REPOSITORY_ROOT))
        for path, content in other.items():
            if path in outputs:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00087__SOURCE_SPECIFIC_COMMON_OUTPUT_COLLISION, str(path)))
            outputs[path] = content
    else:
        repository, outputs = _prepare_outputs(manifests)
    # One publication barrier, including cleanup and check-only mode.
    for path in publish(repository, outputs, check=check,
                        cleanup_output_folder_before_generation=cleanup_output_folder_before_generation):
        print(path)
    return 0


def _prepare_outputs(manifests, target=None):
    registry = SchemaRegistry(manifests)
    compilations = [_compile_manifest(manifest, registry=registry, target=target) for manifest in manifests]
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
        for path, item in files.items():
            if path in common:
                continue
            if path in outputs:
                outputs[path] = _coalesce_equivalent_enum_sources(outputs[path], item, path)
                continue
            outputs[path] = item
    outputs = {path: item.content for path, item in outputs.items()}
    for path, contexts in sorted(common_groups.items()):
        if path in outputs:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00087__SOURCE_SPECIFIC_COMMON_OUTPUT_COLLISION, str(path)))
        outputs[path] = _merge_common_contract(path, contexts)
    return repository, outputs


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
