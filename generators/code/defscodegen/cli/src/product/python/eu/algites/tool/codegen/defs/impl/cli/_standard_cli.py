"""Public qualified Defs CLI adaptation for the native canonical pipeline.

The temporary canonical batches are an internal implementation detail. Neither
bootstrap nor callers provide a secondary manifest protocol. All input and
external-dependency selectors are separate and technology-qualified.

@author linhart1
"""
from __future__ import annotations

from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_fatal as _catalog_fatal

from eu.algites.tool.codegen.defs.impl.standard.ais_defs_codegen_diagnostic_ids import AIsDefsCodegenDiagnosticIds
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text as _catalog_text, catalog_validation as _catalog_validation

from collections import defaultdict
from contextlib import ExitStack
import importlib.resources
import json
import os
from pathlib import Path
import re
import shutil
from typing import Mapping
import uuid
from zipfile import ZipFile

from eu.algites.tool.codegen.common.artifact_resolver import parse_artifacts, resolve_artifacts
from eu.algites.tool.codegen.common.workspace import (
    artifact_root, invocation_workspace, publish_sources, cleanup_inactive_workspaces)
from ._layered_settings import expand as expand_settings

_KINDS = {'xmldefs': '.xsd', 'jsondefs': '.jsondef.schema.json',
          'yamldefs': '.yamldef.schema.json'}
_LIST_OPTIONS = {'defs-input-artifacts', 'defs-input-paths',
                 'defs-dependency-artifacts', 'defs-dependency-paths'}
_TECHNOLOGIES = {'python'}


def _split(value: str) -> list[str]:
    return [part.strip() for part in value.split(';') if part.strip()]


def _effective(arguments: list[str]) -> dict[str, str]:
    """Load documented settings, preserving repeated input/dependency lists."""
    explicit = defaultdict(list)
    remaining = []
    for arg in arguments:
        if arg.startswith('--') and '=' in arg:
            key, value = arg[2:].split('=', 1)
            if key.split(':')[0] in _LIST_OPTIONS:
                explicit[key].extend(_split(value))
                continue
        remaining.append(arg)
    effective = {}
    for arg in expand_settings(remaining, 'defscodegen', 'python', 'defs'):
        if arg in {'--check', '--clean-only', '--allow-unversioned-schemas', '--ignore-unsupported-schema-keywords'}:
            effective[arg[2:]] = 'true'
        else:
            key, value = arg[2:].split('=', 1)
            effective[key] = value
    for key, items in explicit.items():
        old = _split(effective.get(key, ''))
        effective[key] = ';'.join([*old, *items])
    supported_unqualified = {'repository-root', 'setter-inheritance-policy', 'dointf-output-dir',
                             'codegen-validate-one-input-at-a-time-only',
                             'check', 'clean-only', 'allow-unversioned-schemas', 'ignore-unsupported-schema-keywords',
                             'cleanup-output-folder-before-generation',
                             'schema-source-locations-property-file', 'schema-retrieval-locations-property-file',
                             'semantic-structure-identity-path-resolution-kind',
                             'semantic-name-conflict-resolution-kind',
                             'synthetic-type-name-disambiguation-kind'}
    supported_unqualified.update({'nongenerated-business-parent-intf-naming-convention', 'nested-dointf-naming-convention', 'common-codegen-naming-convention', 'nested-output-enum-technology-naming-convention', 'defs-codegen-naming-convention', 'dointf-naming-convention', 'output-enum-technology-naming-convention'})
    supported_qualified = {'naming-conventions-file', 'input-schema-naming-convention',
                           'input-schema-identity-from-identifier-naming-convention', 'input-schema-identity-from-source-location-naming-convention'}
    for key in effective:
        name, sep, qualifiers = key.partition(':')
        if name in _LIST_OPTIONS:
            valid = (qualifiers in _KINDS if name.startswith('defs-input-') else not sep)
            if not valid:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00033__INVALID_QUALIFIED_SOURCE_SELECTOR, f'{key}'))
            continue
        if name == 'naming-conventions-file' and qualifiers in {'java', 'python', 'codegen_common_java', 'codegen_common_python', 'codegen_defs_java', 'codegen_defs_python'}:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00034__UNKNOWN_DEFS_CODEGEN_OPTION, key))
        if not sep and name not in supported_unqualified or sep and name not in supported_qualified:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00034__UNKNOWN_DEFS_CODEGEN_OPTION, f'{key}'))
    return effective


def _local_selection(path: Path, kind: str) -> Path:
    """Use the caller's explicit schema root and format."""
    if kind not in _KINDS or not path.is_dir():
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00033__INVALID_QUALIFIED_SOURCE_SELECTOR,
                                       f'defs-input-paths:{kind}={path}'))
    return path


def _package(aFile: Path, aRoot: Path) -> str:
    """Derive the package relative to the already identified source/resource root."""
    locPackage = aFile.relative_to(aRoot).parts[:-1]
    if not locPackage or any(not part.isidentifier() for part in locPackage):
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00021__INVALID_PACKAGE_PATH_BENEATH, f'{aFile}', f'{aRoot}', f'{locPackage}'))
    return '.'.join(locPackage)


def _files_for_path(path: Path, root: Path, *, source: str, kind: str, archived: bool = False):
    """Yield only schemas of the selected root's kind (or published archive resources)."""
    if not path.exists():
        raise FileNotFoundError(f'{source}: {path}')
    if any(p.is_symlink() for p in (path, *path.parents)):
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00022__SYMLINKED_SOURCE_PATH, f'{source}', f'{path}'))
    files = [path] if path.is_file() else sorted(path.rglob('*'))
    for file in files:
        if file.is_symlink():
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00036__SYMLINKED_SOURCE_ENTRY, f'{source}', f'{file}'))
        if not file.is_file():
            continue
        actual = next((name for name, suffix in _KINDS.items()
                       if file.name.endswith(suffix)), None)
        if actual == kind:
            # Published wheels/JARs flatten resource roots into package paths.
            # Their distribution metadata is not a schema package.
            if archived and any(p == 'META-INF' or p.endswith(('.dist-info', '.data'))
                                    for p in file.relative_to(root).parts[:-1]):
                continue
            yield actual, file, _package(file, root)


def _stage_external_input(path: Path, root: Path, repository: Path, run: Path,
                          kind: str, index: int) -> tuple[Path, Path]:
    """Stage the known source root, preserving package and sibling schema imports."""
    if root.is_relative_to(repository):
        return path, root
    for candidate in [root, *root.rglob('*')]:
        if candidate.is_symlink():
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00037__EXTERNAL_DEFS_SOURCE_TRAVERSES_SYMLINK, f'{candidate}'))
    destination = run / 'tmp' / 'external-input' / kind / str(index)
    destination.parent.mkdir(parents=True, exist_ok=True)
    shutil.copytree(root, destination, symlinks=True, dirs_exist_ok=True)
    return destination / path.relative_to(root), destination


def _unpack_archive(archive: Path, destination: Path) -> None:
    """Expand selected archives to private staging; reject traversal and links."""
    with ZipFile(archive) as zf:
        for member in zf.infolist():
            relative = Path(member.filename)
            if relative.is_absolute() or '..' in relative.parts:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00048__UNSAFE_ARCHIVE_ENTRY, f'{archive}', f'{member.filename}'))
            if member.is_dir():
                continue
            # ZIP symlinks have a Unix mode in the external attribute.
            if (member.external_attr >> 16) & 0o170000 == 0o120000:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00049__SYMLINK_ENTRY, f'{archive}', f'{member.filename}'))
            if member.file_size > 128 * 1024 * 1024:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00050__OVERSIZED_RESOURCE, f'{archive}', f'{member.filename}'))
            output = destination / relative
            output.parent.mkdir(parents=True, exist_ok=True)
            output.write_bytes(zf.read(member))


def _canonical_schema(run: Path) -> Path:
    """Materialize the installed canonical schema in the invocation workspace."""
    import sys
    package = 'eu.algites.tool.codegen.defs.model'
    name = 'canonical-model_1.jsondef.schema.json'
    destination = run / 'tmp' / name
    try:
        resource = importlib.resources.files(package).joinpath(name)
        if resource.is_file():
            destination.write_bytes(resource.read_bytes())
            return destination
    except (ModuleNotFoundError, FileNotFoundError, TypeError):
        pass
    resource_path = Path(*package.split('.')) / name
    for prefix in sys.path:
        candidate = Path(prefix or '.') / resource_path
        if candidate.is_file():
            shutil.copyfile(candidate, destination)
            return destination
    raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00002__MISSING_PACKAGED_CANONICAL_MODEL_JSONDEF_SCHEMA_JSON_INSTALL_THE, ())


def _configurations(options: Mapping[str, str], repository: Path, selected: list[tuple[str, Path, str]],
                    dependencies: list[Path], catalogs: Mapping[str, str], run: Path):
    languages = {'python'}
    if not options.get('dointf-output-dir'):
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00027__MISSING_TECHNOLOGY_DOINTF_OUTPUT_DIR_JAVA_PYTHON))
    profiles = {}
    compositions = {}
    for lang in sorted(languages):
        for key in (f'common-codegen-naming-convention',
                    f'defs-codegen-naming-convention',
                    f'dointf-naming-convention',
                    f'output-enum-technology-naming-convention'):
            if key not in options:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00051__MISSING_DEFS_CODEGEN_NAMING_OPTION, f'{key}'))
        profiles[lang] = {'common_id': options[f'common-codegen-naming-convention'],
                          'defs_id': options[f'defs-codegen-naming-convention']}
        for key, source in (
            ('common_file', catalogs.get('codegen_common')),
            ('defs_file', catalogs.get('codegen_defs')),
            ('sourcecode_catalog', catalogs.get('sourcecode')),
        ):
            if source is not None:
                profiles[lang][key] = source
        common_id = options[f'dointf-naming-convention']
        enum_id = options[f'output-enum-technology-naming-convention']
        compositions[lang] = {'common_interface': common_id, 'common_interface_file': common_id,
                              'enum': enum_id, 'enum_file': enum_id}
        for option, role in (('nested-dointf-naming-convention', 'nested_interface'),
                             ('nested-output-enum-technology-naming-convention', 'nested_enum')):
            if option in options:
                compositions[lang][role] = options[option]
        parent = options.get(f'nongenerated-business-parent-intf-naming-convention')
        if parent is not None:
            compositions[lang].update(business_parent=parent, business_parent_file=parent)
    catalog_input = {}
    selected_kinds = {kind for kind, _, _ in selected}
    for kind in sorted(selected_kinds | {kind for kind in ("jsondefs", "yamldefs", "xmldefs")
                                        if f"input-schema-naming-convention:{kind}" in options}):
        key = f'input-schema-naming-convention:{kind}'
        if key not in options:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00047__MISSING_SOURCE_NAMING_CATALOG_PROFILE_FOR, f'{kind}'))
        catalog_input[kind] = {'profile': options[key]}
        if kind in catalogs:
            catalog_input[kind]['catalog'] = catalogs[kind]
        for option, field in (('input-schema-identity-from-identifier-naming-convention', 'identity_from_identifier_profile'),
                              ('input-schema-identity-from-source-location-naming-convention', 'identity_from_source_location_profile')):
            if f'{option}:{kind}' in options:
                catalog_input[kind][field] = options[f'{option}:{kind}']
    grouped = defaultdict(list)
    for kind, file, package in selected:
        grouped[(kind, package)].append(
            {'kind': kind, 'path': file.relative_to(repository).as_posix()})
    schema = _canonical_schema(run)
    configurations = []
    for (kind, package), inputs in sorted(grouped.items()):
        group_compositions = {}
        for lang in sorted(languages):
            intf = options[f'dointf-naming-convention']
            group_compositions[lang] = {**compositions[lang], 'interface': intf,
                                         'interface_file': compositions[lang]['common_interface_file']}
        configurations.append({
            **({'schema_source_locations_property_file': str((repository / options['schema-source-locations-property-file']).resolve())}
               if options.get('schema-source-locations-property-file') else {}),
            **({'schema_retrieval_locations_property_file': str((repository / options['schema-retrieval-locations-property-file']).resolve())}
               if options.get('schema-retrieval-locations-property-file') else {}),
            **{key: options[key] for key in ('semantic-structure-identity-path-resolution-kind',
                  'semantic-name-conflict-resolution-kind', 'synthetic-type-name-disambiguation-kind')
               if key in options},
            'ignore_unsupported_schema_keywords': options.get('ignore-unsupported-schema-keywords') == 'true',
            'repository_root': str(repository),
            'inputs': inputs,
            'input_naming': catalog_input,
            'canonical_schema': str(schema),
            'profiles': profiles,
            'output_compositions': group_compositions,
            'package_name': package,
            'reference_roots': [str(path) for path in dependencies],
            'output_dirs': {lang: options['dointf-output-dir']
                            for lang in sorted(languages)}
        })
    return configurations


def _execute_effective(options: dict[str, str]) -> int:
    """Execute one already normalized native Defs configuration."""
    from . import canonical_defs_codegen_cli as canonical
    repository = Path(options.get('repository-root', '.')).resolve(strict=True)
    cleanup = options.get('cleanup-output-folder-before-generation', 'false').lower()
    if cleanup not in {'true', 'false'}:
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00028__CLEANUP_OUTPUT_FOLDER_BEFORE_GENERATION_MUST_BE_TRUE_OR))
    if options.get('check') == 'true' and cleanup == 'true':
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00029__CHECK_CONFLICTS_WITH_CLEANUP_OUTPUT_FOLDER_BEFORE_GENERATION_TRUE))
    if options.get('check') == 'true' and options.get('clean-only') == 'true':
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00030__CHECK_CONFLICTS_WITH_CLEAN_ONLY))
    languages = {'python'}
    if not options.get('dointf-output-dir'):
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00031__NO_DEFS_OUTPUT_TECHNOLOGY_SELECTED))
    roots = [repository / options['dointf-output-dir']
             for lang in sorted(languages)]
    artifacts = {artifact_root(repository, root) for root in roots}
    if len(artifacts) != 1:
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00032__ONE_DEFS_INVOCATION_MUST_TARGET_ONE_ARTIFACT_INVOKE_PER))
    artifact = next(iter(artifacts))
    if options.get('clean-only') == 'true':
        with invocation_workspace(repository, artifact, 'defscodegen') as run:
            publish_sources(repository, artifact, 'defscodegen', {}, run,
                            cleanup_output_folder_before_generation=True)
        cleanup_inactive_workspaces(repository, artifact, 'defscodegen')
        return 0
    with invocation_workspace(repository, artifact, 'defscodegen') as run:
        with ExitStack() as stack:
            selected = {}
            dependencies = []
            for kind in sorted(_KINDS):
                entries = [Path(os.path.abspath(repository / item))
                           for item in _split(options.get(f'defs-input-paths:{kind}', ''))]
                specified = options.get(f'defs-input-artifacts:{kind}')
                if specified:
                    entries.extend(resolve_artifacts(parse_artifacts(specified, 'python'), 'python'))
                for index, path in enumerate(entries):
                    if not path.exists():
                        raise FileNotFoundError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00053__DEFS, 'input', 'python', f'{path}'))
                    if any(p.is_symlink() for p in (path, *path.parents)):
                        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00054__SYMLINKED_DEFS_INPUT, f'{path}'))
                    archived = path.is_file() and path.suffix in {'.whl', '.zip'}
                    if archived:
                        dest = run / 'tmp' / 'input' / kind / str(index)
                        dest.mkdir(parents=True, exist_ok=True)
                        _unpack_archive(path, dest)
                        root = dest
                    else:
                        root = _local_selection(path, kind)
                        _, root = _stage_external_input(root, root, repository, run, kind, index)
                    for actual, source, package in _files_for_path(
                            root, root, source='input', kind=kind, archived=archived):
                        selected[(actual, source.resolve())] = (actual, source.resolve(), package)
            entries = [Path(os.path.abspath(repository / item))
                       for item in _split(options.get('defs-dependency-paths', ''))]
            specified = options.get('defs-dependency-artifacts')
            if specified:
                entries.extend(resolve_artifacts(parse_artifacts(specified, 'python'), 'python'))
            for index, path in enumerate(entries):
                if not path.exists():
                    raise FileNotFoundError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00053__DEFS, 'dependency', 'python', f'{path}'))
                if path.is_file() and path.suffix in {'.whl', '.zip'}:
                    dest = run / 'tmp' / 'dependency' / 'python' / str(index)
                    dest.mkdir(parents=True, exist_ok=True)
                    _unpack_archive(path, dest)
                    path = dest
                if path not in dependencies:
                    dependencies.append(path)
            if not selected and options.get('clean-only') != 'true':
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00052__NO_DEFS_INPUT_SCHEMAS_SELECTED_BY_DEFS_INPUT))
            catalogs = {key.partition(':')[2]: (value if value.startswith(('classpath:', 'resource:', 'file:', 'http:', 'https:'))
                                                   else str(Path(value).resolve()))
                        for key, value in options.items() if key.startswith('naming-conventions-file:')}
            configurations = _configurations(options, repository, list(selected.values()),
                                             dependencies, catalogs, run)
            manifest_paths = []
            for index, config in enumerate(configurations):
                path = run / 'tmp' / f'canonical-{index:04}.json'
                path.write_text(json.dumps(config, indent=2), encoding='utf-8')
                manifest_paths.append(path)
            # Only the CLI internally owns these temporary files. They are NOT a
            # bootstrap/API protocol and can change without external callers.
            return canonical._execute_manifests(manifest_paths,
                                                check=options.get('check') == 'true',
                                                cleanup_output_folder_before_generation=cleanup == 'true')


def execute(arguments: list[str]) -> int:
    """Generate and time each output technology for the selected artifact."""
    from contextlib import ExitStack
    from eu.algites.tool.codegen.common.run_logging import generation_log
    options = _effective(arguments)
    repository = Path(options.get('repository-root', '.')).resolve(strict=True)
    languages = ['python'] if options.get('dointf-output-dir') else []
    with ExitStack() as timing:
        if languages:
            for language in languages:
                artifact = artifact_root(repository,
                    repository / options['dointf-output-dir'])
                timing.enter_context(generation_log('Defs Codegen', language,
                                                    repository, artifact))
        return _execute_effective(options)
