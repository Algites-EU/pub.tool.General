"""Native Python SDO CLI with explicit semantic naming roles and external settings."""
from __future__ import annotations

from eu.algites.tool.codegen.sdo.impl.standard.ais_sdo_codegen_diagnostic_ids import AIsSdoCodegenDiagnosticIds
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text as _catalog_text, catalog_validation as _catalog_validation

from eu.algites.tool.codegen.common.aix_codegen_validation_exception import AIxCodegenValidationException
from eu.algites.tool.codegen.common.validation_batch import (
    AIcCodegenValidationBatch, selected_policy, parse_boolean)


import ast
import os
from pathlib import Path
import sys

from eu.algites.tool.codegen.sdo.impl.standard.aic_sdo_codegen_service import AIcSdoCodegenService
from eu.algites.tool.codegen.common.workspace import (
    artifact_root, invocation_workspace, publish_sources, cleanup_inactive_workspaces)
from ._layered_settings import expand as expand_layered_settings
from eu.algites.tool.codegen.sdo.aicd_sdo_codegen_naming import AIcdSdoCodegenNaming
from eu.algites.tool.codegen.common.naming_catalog_resolver import resolve_naming_catalog



def _settings(arguments: list[str]) -> list[str]:
    """Resolve packaged, classpath, invocation and CLI configuration layers."""
    return expand_layered_settings(arguments, 'sdocodegen', 'python', 'sdo')


def _write(root: Path, item, check: bool):
    output = (root / item.relative_path).resolve()
    if not output.is_relative_to(root):
        raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00014__GENERATED_SDO_OUTPUT_ESCAPES_ROOT, (f'{item.relative_path}',))
    if check:
        if not output.is_file() or output.read_text(encoding='utf-8') != item.source:
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00023__MISSING_OR_OUTDATED_GENERATED_SDO_OUTPUT, (f'{output}',))
    else:
        output.parent.mkdir(parents=True, exist_ok=True)
        if not output.is_file() or output.read_text(encoding='utf-8') != item.source:
            output.write_text(item.source, encoding='utf-8')
    print(output)


def _declared_dataobject_candidates(tree):
    """Static prefilter; runtime annotation identity is authoritative."""
    names = {'AIcdDataObject'}
    for node in tree.body:
        if isinstance(node, ast.ImportFrom):
            names.update(alias.asname or alias.name for alias in node.names
                         if alias.name == 'AIcdDataObject')
    for node in tree.body:
        if not isinstance(node, ast.ClassDef):
            continue
        if any(isinstance(member, ast.Assign)
               and any(isinstance(target, ast.Name) and target.id == '__data_object_choice_variant_imports__'
                       for target in member.targets) for member in node.body):
            yield node.name
            continue
        for decorator in node.decorator_list:
            target = decorator.func if isinstance(decorator, ast.Call) else decorator
            if ((isinstance(target, ast.Name) and target.id in names)
                    or (isinstance(target, ast.Attribute) and target.attr == 'AIcdDataObject')):
                yield node.name
                break


def _main(arguments: list[str]):
    """Generate SDO sources from already expanded native CLI arguments.

    Every qualified option is interpreted directly.  Explicit input classes
    restrict selection rather than adding unwanted transitive contracts.
    """
    from contextlib import ExitStack
    from zipfile import ZipFile
    from eu.algites.tool.codegen.common.artifact_resolver import (
        parse_artifacts, resolve_artifacts)

    root = Path('.')
    directories: dict[str, str] = {}
    input_convention_id: str | None = None
    mutable_convention_id: str | None = None
    concrete_convention_id: str | None = None
    nested_conventions = [None, None, None]
    naming_sources: list[str] = []
    common_sources: list[str] = []
    sdo_sources: list[str] = []
    default_sdo_impl = None
    default_sdo_rop = None
    dependency_paths: list[str] = []
    dependency_artifacts: list[str] = []
    input_classes: list[str] = []
    input_artifacts: list[str] = []
    input_paths: list[str] = []
    method_profile = None
    common_profile = sdo_profile = None
    mutable_package = concrete_package = ''
    setter_policy = None
    validation_policy = selected_policy(arguments)
    check = clean = cleanup = False
    for option in arguments:
        if option in {'--check', '--clean-only'}:
            if option == '--check': check = True
            else: clean = True
            continue
        if not option.startswith('--') or '=' not in option:
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00024__INVALID_SDO_OPTION, (f'{option}',))
        key, value = option[2:].split('=', 1)
        name, *qualifiers = key.split(':')
        if name in {'repository-root', 'sdointf-subpackage', 'sdoclass-subpackage',
                    'setter-inheritance-policy', 'codegen-validate-one-input-at-a-time-only',
                    'cleanup-output-folder-before-generation'} and not qualifiers:
            if name == 'repository-root': root = Path(value).resolve()
            elif name == 'sdointf-subpackage': mutable_package = value
            elif name == 'sdoclass-subpackage': concrete_package = value
            elif name == 'cleanup-output-folder-before-generation':
                if value not in {'true', 'false'}:
                    raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00039__CLEANUP_OUTPUT_FOLDER_BEFORE_GENERATION_EXPECTS_TRUE_OR_FALSE, ())
                cleanup = value == 'true' 
            elif name == 'setter-inheritance-policy': setter_policy = value
            else: validation_policy = parse_boolean(value)
        elif name == 'naming-conventions-file' and len(qualifiers) == 1:
            catalog_sources = {"sourcecode": naming_sources, "codegen_common": common_sources, "codegen_sdo": sdo_sources}
            if qualifiers[0] not in catalog_sources:
                raise ValueError(f'Unknown SDO naming catalog qualifier: {qualifiers[0]}')
            catalog_sources[qualifiers[0]].append(value)
        elif name in {'technology-sdointf-output-dir',
                      'technology-sdoimpl-output-dir'} and not qualifiers:
            directories[name] = value
        elif name == 'generated-dataobject-method-naming-convention' and not qualifiers:
            method_profile = value
        elif name == 'common-codegen-naming-convention' and not qualifiers:
            common_profile = value
        elif name == 'sdo-codegen-naming-convention' and not qualifiers:
            sdo_profile = value
        elif name == 'dointf-naming-convention' and not qualifiers:
            input_convention_id = value
        elif name == 'sdointf-naming-convention' and not qualifiers:
            mutable_convention_id = value
        elif name == 'sdoimpl-naming-convention' and not qualifiers:
            concrete_convention_id = value
        elif name in ('nested-dointf-naming-convention', 'nested-sdointf-naming-convention', 'nested-sdoimpl-naming-convention') and not qualifiers:
            nested_conventions[('nested-dointf-naming-convention', 'nested-sdointf-naming-convention', 'nested-sdoimpl-naming-convention').index(name)] = value
        elif name == 'default-sdo-implementation-class' and not qualifiers:
            default_sdo_impl = value
        elif name == 'default-sdo-rop-implementation-class' and not qualifiers:
            default_sdo_rop = value
        elif name == 'sdo-dependency-artifacts' and not qualifiers:
            dependency_artifacts.extend(part.strip() for part in value.split(';') if part.strip())
        elif name == 'sdo-dependency-paths' and not qualifiers:
            dependency_paths.extend(part.strip() for part in value.split(';') if part.strip())
        elif name == 'sdo-input-artifacts' and not qualifiers:
            input_artifacts.extend(part.strip() for part in value.split(';') if part.strip())
        elif name == 'sdo-input-paths' and not qualifiers:
            input_paths.extend(part.strip() for part in value.split(';') if part.strip())
        elif name == 'dointf-input-classes' and not qualifiers:
            input_classes = [item.strip() for item in value.split(';') if item.strip()]
        else:
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00040__UNKNOWN_OR_UNQUALIFIED_PYTHON_SDO_OPTION, (f'{option}',))
    if check and cleanup:
        raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00015__CHECK_CONFLICTS_WITH_CLEANUP_OUTPUT_FOLDER_BEFORE_GENERATION_TRUE, ())
    if check and clean:
        raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00016__CHECK_AND_CLEAN_ONLY_CANNOT_BOTH_BE_USED, ())
    # Avoid loading profiles for an optional source root that is absent.
    # Source bootstrap intentionally invokes the CLI only when eligible
    # contracts exist, while direct invocations may use an empty root.
    if setter_policy is not None and setter_policy not in {'INHERIT_AS_GENERIC_PARAMETER', 'INHERIT_AS_FIXED_PARAMETER'}:
        raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00018__INVALID_SETTER_INHERITANCE_POLICY, (str(setter_policy),))
    if not {'technology-sdointf-output-dir', 'technology-sdoimpl-output-dir'} <= directories.keys():
        raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00019__BOTH_PYTHON_SDO_OUTPUT_DIRECTORIES_ARE_REQUIRED, ())
    mutable_root = (root / directories['technology-sdointf-output-dir']).resolve()
    concrete_root = (root / directories['technology-sdoimpl-output-dir']).resolve()
    from eu.algites.lib.naming.convention.ain_naming_catalog_content_resolution_kind import AInNamingCatalogContentResolutionKind
    catalog = resolve_naming_catalog('python', naming_sources, root)
    common_catalog = resolve_naming_catalog('python:commoncodegen', common_sources, root)
    sdo_catalog = resolve_naming_catalog('python:sdocodegen', sdo_sources, root)
    if not common_profile or not sdo_profile or method_profile is not None:
        raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00025__SDO_NEEDS_COMMON_AND_SDO_NAMING_PROFILES_AND_BOTH, ())
    content = sdo_catalog.get_content(AInNamingCatalogContentResolutionKind.RESOLVED_CATALOG)
    selected = next((item for item in content.getSdoCodegenNameConventions().getNameConventions().getNameConventionList()
                     if item.getName() == sdo_profile), None)
    if selected is None or selected.getCommonNamingConvention() != common_profile:
        raise ValueError(f'SDO naming convention must reference the selected common naming convention: {sdo_profile}')
    if not all((input_convention_id, mutable_convention_id, concrete_convention_id)):
        raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00020__SELECT_DOINTF_NAMING_CONVENTION_PYTHON_SDOINTF_NAMING_CONVENTION_PYTHON, ())
    profiles = [input_convention_id, mutable_convention_id, concrete_convention_id]
    for convention_id in profiles:
        if convention_id not in catalog.get_name_convention_ids():
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00031__MISSING_NAMING_PROFILE_FOR, (repr(convention_id), 'SDO'))
    if clean:
        artifact = artifact_root(root, mutable_root)
        if artifact != artifact_root(root, concrete_root):
            raise ValueError(_catalog_text(AIsSdoCodegenDiagnosticIds.Error.E00026__SDO_OUTPUT_ROOTS_MUST_BELONG_TO_SAME_ARTIFACT))
        with invocation_workspace(root, artifact, 'sdocodegen') as run:
            publish_sources(root, artifact, 'sdocodegen', {}, run,
                            cleanup_output_folder_before_generation=True)
        cleanup_inactive_workspaces(root, artifact, 'sdocodegen')
        return 0
    source_roots: list[Path] = []
    if not clean and not (input_artifacts or input_paths or input_classes):
        raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00021__NO_PYTHON_SDO_INPUTS_SELECTED_USE_SDO_INPUT_PATHS, ())
    selected_qualified = set()
    for item in input_classes:
        module, separator, class_name = item.partition(':')
        if not separator or not module or not class_name.isidentifier():
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00027__EXPECTED_MODULE_PATH_CLASSNAME_IN_DOINTF_INPUT_CLASSES_PYTHON, (f'{item}',))
        selected_qualified.add((module, class_name))
    if artifact_root(root, mutable_root) != artifact_root(root, concrete_root):
        raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00022__SDO_OUTPUT_ROOTS_MUST_BELONG_TO_THE_SAME_ARTIFACT, ())
    artifact = artifact_root(root, mutable_root)
    with invocation_workspace(root, artifact, 'sdocodegen') as run, ExitStack() as stack:
        # A direct .py selector names exactly one read-only contract module,
        # not every sibling in the enclosing technology source tree.
        direct_source_files: dict[Path, set[Path]] = {}
        unrestricted_source_roots: set[Path] = set()
        archives = list(resolve_artifacts(parse_artifacts(';'.join(input_artifacts), 'python'), 'python')) if input_artifacts else []
        archives += [(root / value).resolve() for value in input_paths]
        dependencies = [(root / value).resolve() for value in dependency_paths]
        if dependency_artifacts:
            dependencies += list(resolve_artifacts(parse_artifacts(';'.join(dependency_artifacts), 'python'), 'python'))

        explicit_roots = [path for path in (*archives, *dependencies) if path.is_dir()]

        def python_module_root(source: Path) -> Path:
            """Resolve a file against selected or already configured Python import roots."""
            for candidate in (*explicit_roots, *(Path(path or '.').resolve() for path in sys.path)):
                if candidate.is_dir() and source.is_relative_to(candidate):
                    relative = source.relative_to(candidate).with_suffix('')
                    if all(part.isidentifier() for part in relative.parts):
                        return candidate
            return source.parent

        for archive in archives:
            if archive.is_dir():
                source = archive.resolve()
                unrestricted_source_roots.add(source)
                if source not in source_roots: source_roots.append(source)
            elif archive.is_file() and archive.suffix == '.py':
                source = archive.resolve()
                module_root = python_module_root(source)
                direct_source_files.setdefault(module_root, set()).add(source)
                if module_root not in source_roots: source_roots.append(module_root)
            elif not archive.is_file() or archive.suffix not in {'.whl', '.zip'}:
                raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00035__UNSUPPORTED_PYTHON_SDO_INPUT, (f'{archive}',))
        for index, archive in enumerate(a for a in archives if a.is_file() and a.suffix in {'.whl', '.zip'}):
            target = run / 'tmp' / f'sdo-wheel-{index}'
            target.mkdir(parents=True)
            with ZipFile(archive) as zf:
                for entry in zf.infolist():
                    if entry.is_dir() or not entry.filename.endswith('.py'): continue
                    relative = Path(entry.filename)
                    if relative.is_absolute() or '..' in relative.parts:
                        raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00036__INVALID_PATH_IN_WHEEL, (f'{entry.filename}',))
                    output = target / relative
                    output.parent.mkdir(parents=True, exist_ok=True)
                    output.write_bytes(zf.read(entry))
            source_roots.append(target)
        if selected_qualified and not source_roots:
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00028__EXPLICIT_CLASSES_REQUIRE_A_SELECTED_SOURCE_ROOT_OR_INPUT, ())
        added = []
        for index, dependency in enumerate(dependencies):
            if not dependency.exists():
                raise FileNotFoundError(_catalog_text(AIsSdoCodegenDiagnosticIds.Error.E00029__SDO_DEPENDENCY_NOT_FOUND, f'{dependency}'))
            if dependency.is_file() and dependency.suffix == '.py':
                dependency = python_module_root(dependency.resolve())
            elif dependency.is_file():
                target = run / 'tmp' / f'dependency-{index}'
                target.mkdir(parents=True)
                with ZipFile(dependency) as zf:
                    for entry in zf.infolist():
                        relative = Path(entry.filename)
                        if relative.is_absolute() or '..' in relative.parts:
                            raise ValueError(_catalog_text(AIsSdoCodegenDiagnosticIds.Error.E00037__UNSAFE_SDO_DEPENDENCY_ENTRY, f'{entry.filename}'))
                        if entry.is_dir() or not entry.filename.endswith('.py'):
                            continue
                        dst = target / relative
                        dst.parent.mkdir(parents=True, exist_ok=True)
                        dst.write_bytes(zf.read(entry))
                dependency = target
            absolute = str(dependency)
            if absolute not in sys.path:
                sys.path.insert(0, absolute)
                added.append(absolute)
        results = {}
        validation = AIcCodegenValidationBatch(validation_policy)
        found = set()
        policy_key = 'ALGITES_SDO_CODEGEN_SETTER_INHERITANCE_POLICY'
        previous_policy = os.environ.get(policy_key)
        if setter_policy is not None: os.environ[policy_key] = setter_policy
        try:
            for source_root in source_roots:
                selected = {}
                sources = (direct_source_files[source_root]
                           if source_root in direct_source_files and source_root not in unrestricted_source_roots
                           else source_root.rglob('*.py'))
                for source in sorted(sources):
                    try:
                        module = ast.parse(source.read_text(encoding='utf-8'), filename=str(source))
                        for declaration in _declared_dataobject_candidates(module):
                            selected[(source.relative_to(source_root), declaration)] = declaration
                    except AIxCodegenValidationException as exc:
                        validation.add(exc, source=str(source))
                    except (SyntaxError, UnicodeError, ValueError) as exc:
                        validation.add(AIxCodegenValidationException(str(exc),
                            'Correct the Python DataObject source declaration.'), source=str(source))
                    validation.finish_input(str(source))
                # Explicit module:Class selectors can name hand-written
                # contracts that do not use the generated filename grammar.
                for module, selected_class in selected_qualified:
                    candidate = Path(*module.split('.')).with_suffix('.py')
                    if (source_root in direct_source_files and source_root not in unrestricted_source_roots
                            and (source_root / candidate).resolve() not in direct_source_files[source_root]):
                        continue
                    if (source_root / candidate).is_file():
                        # A syntax error was already reported during the source
                        # discovery pass. Do not abort exhaustive validation by
                        # reparsing that same broken source unguarded.
                        try:
                            declarations = ast.parse((source_root / candidate).read_text(encoding='utf-8'))
                        except (SyntaxError, UnicodeError):
                            continue
                        if any(isinstance(item, ast.ClassDef) and item.name == selected_class
                               for item in declarations.body):
                            selected[(candidate, selected_class)] = selected_class
                if selected_qualified:
                    selected = {(rel, name): name for (rel, _), name in selected.items()
                        if ('.'.join(rel.with_suffix('').parts), name) in selected_qualified}
                for (rel, _), name in selected.items():
                    found.add(('.'.join(rel.with_suffix('').parts), name))
                if selected:
                    # Each DataObject source is an independent validation unit
                    # in both modes. Never let one failed contract conceal the
                    # remaining contracts in exhaustive mode.
                    groups = [{relative: type_name} for (relative, _), type_name in selected.items()]
                    for group in groups:
                        try:
                            generated = AIcSdoCodegenService(default_sdo_impl, default_sdo_rop, tuple(nested_conventions)).generate_from_sources(
                                source_root, group, naming=AIcdSdoCodegenNaming(
                                    input_name_convention_id=input_convention_id,
                                    mutable_name_convention_id=mutable_convention_id,
                                    concrete_name_convention_id=concrete_convention_id,
                                    name_catalog=catalog, common_catalog=common_catalog,
                                    common_name_convention_id=common_profile,
                                    sdo_catalog=sdo_catalog, sdo_name_convention_id=sdo_profile),
                                mutable_subpackage=mutable_package,
                                concrete_subpackage=concrete_package)
                            results.update({(source_root, key, next(iter(group.values()))): item for key, item in generated.items()})
                        except AIxCodegenValidationException as exc:
                            validation.add(exc, source=str(source_root / next(iter(group))))
                        except (ValueError, SyntaxError) as exc:
                            validation.add(AIxCodegenValidationException(str(exc),
                                'Correct the invalid Python DataObject contract.'),
                                source=str(source_root / next(iter(group))))
                        validation.finish_input(str(source_root / next(iter(group))))
            missing = selected_qualified - found
            if missing:
                validation.add(_catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00032__EXPLICIT_PYTHON_DATAOBJECT_CONTRACTS_NOT_FOUND, (f'{sorted(missing)}',)),
                    source=';'.join(str(item) for item in source_roots))
            validation.finish()
            validation.report_non_errors(generator='SDO Codegen (Python)')
        finally:
            if setter_policy is not None:
                if previous_policy is None: os.environ.pop(policy_key, None)
                else: os.environ[policy_key] = previous_policy
            for path in added:
                sys.path.remove(path)
        if not results:
            if input_artifacts or input_paths:
                raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00030__NO_ELIGIBLE_DATAOBJECT_CONTRACTS_IN_SELECTED_INPUT_ARTIFACTS, ())
            return 0
        outputs: set[Path] = set()
        for item in results.values():
            for out_root, generated in ((mutable_root, item.mutable_interface),
                                        (concrete_root, item.implementation)):
                path = (out_root / generated.relative_path).resolve()
                if path in outputs:
                    raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00033__CONFLICTING_GENERATED_SDO_PATH, (f'{path}',))
                outputs.add(path)
        contents = {}
        for item in results.values():
            for out_root, generated in ((mutable_root, item.mutable_interface),
                                        (concrete_root, item.implementation)):
                dst = out_root / generated.relative_path
                if dst in contents and contents[dst] != generated.source:
                    raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00034__CONFLICTING_SDO_OUTPUT, (f'{dst}',))
                contents[dst] = generated.source
        for path in publish_sources(root, artifact, 'sdocodegen', contents,
                                    run, check=check,
                                    cleanup_output_folder_before_generation=cleanup):
            print(path)
    return 0


def main(args=None):
    """Log Python SDO generation for its selected artifact and duration."""
    from eu.algites.tool.codegen.common.run_logging import generation_log
    expanded = _settings(list(args) if args is not None else sys.argv[1:])
    options = {key: value for option in expanded if option.startswith('--') and '=' in option
               for key, value in [option[2:].split('=', 1)]}
    root = Path(options.get('repository-root', '.')).resolve()
    mutable_output = options.get('technology-sdointf-output-dir')
    if mutable_output is None:
        return _main(expanded)
    artifact = artifact_root(root, root / mutable_output)
    with generation_log('SDO Codegen', 'python', root, artifact):
        return _main(expanded)


if __name__ == '__main__':
    # Library callers keep original exception types. Only the process boundary
    # translates expected input errors to readable diagnostics and exit code 2.
    from eu.algites.tool.codegen.common.diagnostics import report_exception, find_fatal
    try:
        raise SystemExit(main())
    except Exception as failure:
        if report_exception(failure, generator='SDO Codegen (Python)'):
            raise SystemExit(1 if find_fatal(failure) else 2) from None
        raise
