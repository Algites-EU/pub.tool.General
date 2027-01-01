"""Generate SmartDataObject types from imported, annotated read-only contracts.

No schema readers or definition types are imported: the normalized read-only data-object contract is
both the input and the sole source of truth. Class inheritance is preserved.
"""
from __future__ import annotations

from eu.algites.lib.naming.convention.aii_name_component_value import AIiNameComponentValue
from eu.algites.lib.naming.convention.aicd_single_name_component_value import AIcdSingleNameComponentValue
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.binding.yaml.aia_data_object_yaml_schema import AIaDataObjectYamlSchema
from eu.algites.lib.common.techbase.annotation.ais_annotation_registry import AIsAnnotationRegistry
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema

from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_fatal as _catalog_fatal

from eu.algites.tool.codegen.sdo.impl.standard.ais_sdo_codegen_diagnostic_ids import AIsSdoCodegenDiagnosticIds
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text as _catalog_text, catalog_validation as _catalog_validation

from eu.algites.tool.codegen.common.aix_codegen_validation_exception import AIxCodegenValidationException

import re
import importlib
import ast
from functools import lru_cache
from pathlib import Path
import sys
from inspect import isclass
from dataclasses import dataclass, replace
from typing import Mapping, get_type_hints, get_args, get_origin, Union
from types import UnionType
from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList
from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
from eu.algites.lib.common.set.aii_bounded_set import AIiBoundedSet
from eu.algites.lib.common.set.aii_multi_mapped_set import AIiMultiMappedSet
from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.smartdataobject.aii_smart_data_object import AIiSmartDataObject
from eu.algites.lib.data.dataobject.binding.xml.aii_xml_data_object_namespace import AIiXmlDataObjectNamespace
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from ._read_contract_fields import (_data_object_fields, _declared_fields,
                                    _default_setter_inheritance_policy)
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel
from eu.algites.tool.codegen.sdo.aicd_generated_sdo_source import AIcdGeneratedSdoSource
from eu.algites.tool.codegen.sdo.aicd_sdo_codegen_naming import AIcdSdoCodegenNaming
from eu.algites.tool.codegen.sdo.aicd_sdo_generation_result import AIcdSdoGenerationResult
from eu.algites.tool.codegen.sdo.aii_sdo_codegen_service import AIiSdoCodegenService
from eu.algites.lib.naming.convention.aii_name_convention_catalog import AIiNameConventionCatalog



@dataclass(frozen=True)
class _EffectiveXmlField:
    """Joined semantic DataObject field and explicit inherited XML wire metadata.

    The schema-neutral field descriptor owns value restrictions. The XML
    projection owns only its QName mapping; these are separate declarations in
    generated contracts, and neither may be inferred from the other's name.
    """
    semantic_name: str
    descriptor: object
    wire: object | None


def _effective_xml_fields(contract: type, fields: dict[str, object]) -> dict[str, _EffectiveXmlField]:
    """Join XSD overlays with inherited DataObject fields before code emission.

    Follow the runtime metadata precedence (base-to-derived getter annotations)
    and detect orphaned XML mappings.
    Contract field names, not Python getter spelling, identify the wire overlay.
    """
    mapping: dict[str, object] = {}
    for ancestor in reversed(contract.__mro__):
        for locName, locGetter in ancestor.__dict__.items():
            if locName.startswith('get') and (AIsAnnotationRegistry.getDeclaredAnnotation(locGetter, AIaDataObjectFieldXmlSchema) is not None):
                mapping[locName[3:]] = AIsAnnotationRegistry.getDeclaredAnnotation(locGetter, AIaDataObjectFieldXmlSchema)
    joined = {}
    consumed = set()
    for semantic, descriptor in fields.items():
        alternatives = (semantic, descriptor.field_name)
        matched = [name for name in dict.fromkeys(alternatives) if name in mapping]
        if len(matched) > 1 and any(mapping[name] != mapping[matched[0]] for name in matched[1:]):
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00053__AMBIGUOUS_XML_FIELD_PROJECTION_FOR_ON, (str(semantic), str(contract.__name__)))
        consumed.update(matched)
        joined[semantic] = _EffectiveXmlField(
            semantic, descriptor, mapping[matched[0]] if matched else None)
    unknown = mapping.keys() - consumed
    if unknown:
        raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00051__XML_FIELD_METADATA_HAS_NO_INHERITED_DATAOBJECT_FIELD_ON, (str(contract.__name__), str(', '.join(sorted(map(str, unknown))))))
    return joined


def _is_sdo_input(contract: type) -> bool:
    """Select read-only DataObjects with their own schema-neutral declaration."""
    if (not isclass(contract) or issubclass(contract, (AIiBoundedList, AIiBoundedSet))
            or not issubclass(contract, AIiDataObject)
            or issubclass(contract, AIiSmartDataObject)
            or contract.__module__.startswith('eu.algites.lib.data.dataobject')):
        return False
    return (AIsAnnotationRegistry.isDeclaredAnnotationPresent(contract, AIcdDataObject)
            or _is_choice_root(contract))


def _is_choice_root(aContract):
    return isclass(aContract) and bool(aContract.__dict__.get('__data_object_choice_variant_imports__'))


def _choice_root_of_variant(aContract):
    from eu.algites.lib.data.smartdataobject.impl.common.ais_smart_data_object_choice import import_declared_type
    return next((aBase for aBase in aContract.__bases__ if _is_choice_root(aBase)
                 and aContract in tuple(import_declared_type(aRef)
                     for aRef in aBase.__dict__['__data_object_choice_variant_imports__'])), None)


def _contract_owner(aContract):
    if not isclass(aContract):
        return None
    locParts = aContract.__qualname__.split('.')
    if len(locParts) < 2 or '<locals>' in locParts:
        return None
    locOwner = sys.modules.get(aContract.__module__)
    for locPart in locParts[:-1]:
        locOwner = getattr(locOwner, locPart, None)
        if locOwner is None:
            return None
    return locOwner if _is_sdo_input(locOwner) else None


def _contract_path(aContract):
    locOwner = _contract_owner(aContract)
    return (*_contract_path(locOwner), aContract) if locOwner is not None else (aContract,)


def _class_import(aContract):
    return f'from {aContract.__module__} import {aContract.__qualname__.split(".")[0]}'


class AIcSdoCodegenService(AIiSdoCodegenService):
    """Generate SDOs from annotated or handwritten read-only data-object contracts."""

    def __init__(self, default_sdo_implementation_class: str | None = None,
                 default_sdo_rop_implementation_class: str | None = None,
                 nested_naming_conventions: tuple[str | None, str | None, str | None] = (None, None, None)):
        self._nested_naming_conventions = nested_naming_conventions
        self._custom_sdo_base = self._resolve_base(default_sdo_implementation_class,
            'eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object',
            'AIcTypedSmartDataObject')
        self._custom_rop_base = self._resolve_base(default_sdo_rop_implementation_class,
            'eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy',
            'AIcSmartDataObjectProxy')

    @staticmethod
    def _resolve_base(value, default_module, default_name):
        if not value:
            return default_module, default_name
        module, _, class_name = value.rpartition('.')
        if not module or not class_name.isidentifier():
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00054__EXPECTED_QUALIFIED_PYTHON_CLASS, (str(repr(value)),))
        import importlib
        def loc_load(a_module, a_name, a_missing_id):
            loc_qualified = a_module + '.' + a_name
            try:
                loc_module = importlib.import_module(a_module)
            except ModuleNotFoundError as loc_error:
                loc_missing = loc_error.name or ''
                if loc_missing and (a_module == loc_missing or a_module.startswith(loc_missing + '.')):
                    raise _catalog_validation(a_missing_id, (loc_qualified,)) from loc_error
                raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00185__CONFIGURED_SDO_BASE_CLASS_LOADING_FAILED, (loc_qualified, str(loc_error))) from loc_error
            except ImportError as loc_error:
                raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00185__CONFIGURED_SDO_BASE_CLASS_LOADING_FAILED, (loc_qualified, str(loc_error))) from loc_error
            try:
                return getattr(loc_module, a_name)
            except AttributeError as loc_error:
                raise _catalog_validation(a_missing_id, (loc_qualified,)) from loc_error

        loc_target = loc_load(module, class_name, AIsSdoCodegenDiagnosticIds.Error.E00183__CONFIGURED_SDO_BASE_CLASS_NOT_FOUND)
        loc_parent = loc_load(default_module, default_name, AIsSdoCodegenDiagnosticIds.Error.E00184__REQUIRED_SDO_BASE_CLASS_NOT_FOUND)
        if not isinstance(loc_target, type):
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00186__CONFIGURED_SDO_BASE_IS_NOT_A_CLASS, (value,))
        if not issubclass(loc_target, loc_parent):
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00055__CONFIGURED_SDO_BASE_MUST_EXTEND, (value, loc_parent.__module__, loc_parent.__name__))
        return module, class_name

    def generate_from_sources(self, source_root: Path, contracts: Mapping[Path, str],
                              marker: str = 'd', naming: AIcdSdoCodegenNaming | None = None, mutable_subpackage: str = '', concrete_subpackage: str = '') -> dict[Path, AIcdSdoGenerationResult]:
        """Import read-only contract modules from source roots and reuse the reflection-based generator.

        No separate packaging or Python build step is needed. Relative imports from
        sibling generated contracts work through the temporary import search entry.
        """
        root = Path(source_root).resolve(strict=True)
        if not root.is_dir():
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00056__NOT_A_DO_CONTRACT_SOURCE_ROOT, (f'{root}',))
        if not contracts:
            return {}
        prepared = {}
        for path, name in contracts.items():
            source = (root / path).resolve(strict=True)
            if not source.is_relative_to(root) or source.suffix != '.py' or not source.is_file():
                raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00069__INVALID_DO_CONTRACT_SOURCE, (f'{path}',))
            if not name.isidentifier():
                raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00070__INVALID_DO_CONTRACT_CLASS_NAME, (f'{name}',))
            prepared[source] = ('.'.join(source.relative_to(root).with_suffix('').parts), name)
        inserted = str(root) not in sys.path
        if inserted:
            sys.path.insert(0, str(root))
        # pkgutil.extend_path-based Algites packages capture their search paths
        # when first imported. A newly staged read-only contract must override
        # that stale snapshot (and any same-named generated module) for this
        # invocation only; restore all package paths afterwards.
        previous_package_paths = {}
        for module_name, _ in prepared.values():
            parts = module_name.split('.')
            for count in range(1, len(parts)):
                package_name = '.'.join(parts[:count])
                package = sys.modules.get(package_name)
                if package is None or not hasattr(package, '__path__'):
                    continue
                staged_directory = root.joinpath(*parts[:count])
                if not staged_directory.is_dir():
                    continue
                if package_name not in previous_package_paths:
                    previous_package_paths[package_name] = package.__path__
                original_paths = list(package.__path__)
                stage_path = str(staged_directory)
                package.__path__ = [stage_path] + [path for path in original_paths
                                                   if path != stage_path]
        try:
            importlib.invalidate_caches()
            # Reload precisely the requested source contracts, not possibly stale
            # installed/generated modules with the same qualified import names.
            for module_name, _ in prepared.values():
                sys.modules.pop(module_name, None)
            results = {}
            for source, (module_name, class_name) in prepared.items():
                module = importlib.import_module(module_name)
                loaded = Path(module.__file__).resolve() if getattr(module, '__file__', None) else None
                if loaded != source:
                    raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00084__IMPORTED_DO_CONTRACT_IS_NOT_THE_REQUESTED_SOURCE_LOADED, (f'{source}', f'{loaded}'))
                contract = getattr(module, class_name)
                # The input schema dialect does not select an SDO naming role.
                # Every annotated read-only DataObject belongs to the one
                # format-neutral 'common' contract family.  XML/JSON/YAML
                # metadata are interpreted later by format binding providers.
                if not _is_sdo_input(contract):
                    continue
                results[source] = self.generate(contract, marker, naming, mutable_subpackage, concrete_subpackage)
            return results
        finally:
            for package_name, original_path in previous_package_paths.items():
                package = sys.modules.get(package_name)
                if package is not None:
                    package.__path__ = original_path
            if inserted:
                sys.path.remove(str(root))

    def generate(self, read_contract: type, marker: str = 'd', naming: AIcdSdoCodegenNaming | None = None, mutable_subpackage: str = '', concrete_subpackage: str = '') -> AIcdSdoGenerationResult:
        """Generate the two lexical SDO hierarchies from the selected root contract."""
        if _contract_owner(read_contract) is not None:
            raise ValueError(f'Select the root DataObject contract: {read_contract.__qualname__}')
        return self._generate_tree(read_contract, marker, naming, mutable_subpackage, concrete_subpackage)

    def _generate_tree(self, aContract, aMarker, aNaming, aMutableSubpackage, aConcreteSubpackage):
        locFragments = []

        def collect(aOwner):
            locPair = self._generate_one(aOwner, aMarker, aNaming, aMutableSubpackage, aConcreteSubpackage)
            locFragments.append((aOwner, locPair))
            locChildren = [value for value in vars(aOwner).values()
                           if _is_sdo_input(value) and _contract_owner(value) is aOwner]
            locChildren.sort(key=lambda value: value.__qualname__)
            locPending = list(locChildren)
            while locPending:
                locChild = next((value for value in locPending
                                 if not any(base in locPending for base in value.__bases__)), None)
                if locChild is None:
                    raise ValueError(f'Cyclic nested SDO inheritance: {aOwner.__qualname__}')
                locPending.remove(locChild)
                collect(locChild)

        collect(aContract)
        if len(locFragments) == 1:
            return locFragments[0][1]

        def combine(aRole):
            locRoot = getattr(locFragments[0][1], aRole)
            locImports = []
            locChecking = []
            locHelpers = []
            locBodies = {}
            locChildren = {}
            for locContract, locPair in locFragments:
                locSource = getattr(locPair, aRole).source
                locLines = locSource.splitlines()
                locModule = ast.parse(locSource)
                locClass = next(item for item in locModule.body if isinstance(item, ast.ClassDef))
                locStart = min([locClass.lineno, *(item.lineno for item in locClass.decorator_list)]) - 1
                locBodies[locContract] = locLines[locStart:locClass.end_lineno]
                locOwner = _contract_owner(locContract)
                locChildren.setdefault(locOwner, []).append(locContract)
                for locNode in locModule.body:
                    if locNode is locClass or isinstance(locNode, ast.Expr):
                        continue
                    if isinstance(locNode, (ast.Import, ast.ImportFrom)):
                        if isinstance(locNode, ast.ImportFrom) and locNode.module == locRoot.module_name:
                            continue
                        locText = ast.get_source_segment(locSource, locNode)
                        if locText not in locImports:
                            locImports.append(locText)
                    elif isinstance(locNode, ast.If):
                        for locImport in locNode.body:
                            if isinstance(locImport, ast.ImportFrom) and locImport.module == locRoot.module_name:
                                continue
                            locText = ast.get_source_segment(locSource, locImport)
                            if locText not in locChecking:
                                locChecking.append(locText)
                    else:
                        locText = ast.get_source_segment(locSource, locNode)
                        if locText not in locHelpers:
                            locHelpers.append(locText)

            def render(aOwner):
                locBody = list(locBodies[aOwner])
                for locChild in locChildren.get(aOwner, []):
                    locBody.extend(['', *['    ' + line if line else '' for line in render(locChild)]])
                return locBody

            locFuture = 'from __future__ import annotations'
            locImports = [line for line in locImports if line != locFuture]
            locHeader = [f'"""Generated SDO hierarchy for {aContract.__name__}."""', locFuture, *locImports]
            if locChecking:
                locHeader.extend(['', 'if TYPE_CHECKING:', *['    ' + line for line in locChecking]])
            locHeader.extend(['', *locHelpers, '', *render(aContract), ''])
            return replace(locRoot, source='\n'.join(locHeader))

        return AIcdSdoGenerationResult(combine('mutable_interface'), combine('implementation'))

    def _generate_one(self, read_contract: type, marker: str, naming: AIcdSdoCodegenNaming | None, mutable_subpackage: str, concrete_subpackage: str):
        """Generate a single class fragment before nesting it in its owner."""
        if naming is None:
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00057__MISSING_EXPLICIT_SDO_INPUT_MUTABLE_IMPLEMENTATION_NAMING_PROFILES, ())
        if isclass(read_contract) and issubclass(read_contract, (AIiBoundedList, AIiBoundedSet)):
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00058__A_COLLECTION_IS_NOT_A_DATAOBJECT, (str(read_contract.__name__),))
        if not isclass(read_contract) or not issubclass(read_contract, AIiDataObject) or read_contract.__module__.startswith("eu.algites.lib.data.dataobject"):
            # Source-family marker types are infrastructure, not generated schema contracts.
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00059__READ_CONTRACT_MUST_EXTEND_AIIDATAOBJECT, ())
        if not _is_sdo_input(read_contract):
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00060__SDO_INPUT_MUST_DECLARE_SCHEMA_NEUTRAL_DATA, (str(read_contract.__module__), str(read_contract.__name__)))
        if not re.fullmatch(r'[a-z][a-z0-9]*', marker):
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00061__INVALID_MUTABLE_IMPLEMENTATION_MARKER, (f'{marker!r}',))
        if '.' not in read_contract.__module__:
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00062__READ_CONTRACT_MUST_LIVE_IN_AN_IMPORTABLE_PACKAGE, ())
        input_name_convention_id = naming.input_name_convention_id
        mutable_name_convention_id = naming.mutable_name_convention_id
        concrete_name_convention_id = naming.concrete_name_convention_id
        name_catalog = naming.name_catalog
        common_catalog = naming.common_catalog
        common_name_convention_id = naming.common_name_convention_id
        sdo_catalog = naming.sdo_catalog
        sdo_name_convention_id = naming.sdo_name_convention_id
        if not all(isinstance(item, AIiNameConventionCatalog) for item in (name_catalog, common_catalog, sdo_catalog)):
            raise TypeError(_catalog_text(AIsSdoCodegenDiagnosticIds.Error.E00073__SDO_NAMING_CATALOG_MUST_IMPLEMENT_AIINAMECONVENTIONCATALOG))
        if not all(isinstance(item, str) and item for item in
                   (input_name_convention_id, mutable_name_convention_id, concrete_name_convention_id, common_name_convention_id, sdo_name_convention_id)):
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00057__MISSING_EXPLICIT_SDO_INPUT_MUTABLE_IMPLEMENTATION_NAMING_PROFILES, ())

        def resolve_identity(owner, getter_name):
            if not input_name_convention_id:
                raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00071__MISSING_SOURCE_GETTER_NAMING_CONVENTION_FOR, (str(owner.__name__),))
            parsed = common_catalog.extract_variable_values_from_name(common_name_convention_id, 'standard_getter', getter_name)
            identifier = AIiNameComponentValue.single_value_or_none(parsed, 'identifier')
            if not identifier:
                raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00072__GETTER_NAMING_CONVENTION_LACKS_AN_IDENTIFIER, (str(getter_name),))
            return common_catalog.convert_variable_value_between_variable_conventions(identifier,
                common_catalog.evaluate_variable_convention_id_in_name_composition(common_name_convention_id, 'standard_getter', "identifier"), 'upper_camel_case_1')

        all_fields = _data_object_fields(read_contract, resolve_identity)
        owned_identifiers = {resolve_identity(read_contract, field.getter_name)
                             for field in _declared_fields(read_contract, resolve_identity)}
        fields = tuple(field for key, field in all_fields.items() if key in owned_identifiers)
        parents = [c for c in read_contract.__bases__ if not c.__module__.startswith('eu.algites.lib.data.dataobject')
                   and issubclass(c, AIiDataObject)
                   and _is_sdo_input(c)
                   and not (issubclass(c, AIiXmlDataObjectNamespace)
                            and not AIsAnnotationRegistry.isDeclaredAnnotationPresent(c, AIcdDataObject))]
        # Concrete implementations derive from the technology runtime base,
        # never from a parent's concrete class. They must therefore implement
        # every inherited semantic field, including format-only projections.
        fields = tuple(all_fields.values())
        root_conventions = (input_name_convention_id, mutable_name_convention_id, concrete_name_convention_id)

        def selected(contract, index):
            if _contract_owner(contract) is None:
                return root_conventions[index]
            value = self._nested_naming_conventions[index]
            if not value:
                raise ValueError(f'Missing nested SDO naming convention for {contract.__qualname__}')
            return value

        def catalog() -> AIiNameConventionCatalog:
            return name_catalog

        def accessor_profile(contract, index):
            """Require configured naming catalogs and roles for every generated accessor."""
            if naming is None:
                raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00074__MISSING_REQUIRED_SDO_GENERATOR_NAMING_PROFILE, ())
            return (catalog()), root_conventions[index]

        def semantic_identifier(name):
            """Use the canonical ID already resolved through the input getter catalog."""
            return name, 'upper_camel_case_1'

        def accessor_name(contract, field, structure, index):
            profile_catalog, profile_name = accessor_profile(contract, index)
            identifier, source_convention = semantic_identifier(field.name)
            return common_catalog.compose_name_from_variable_values(common_name_convention_id, structure,
                                          {'identifier': AIcdSingleNameComponentValue(identifier)}, {'identifier': source_convention})

        def input_values(contract):
            input_catalog = catalog()
            values = dict(input_catalog.extract_variable_values_from_name(
                selected(contract, 0), 'type_name', contract.__name__))
            root = _contract_path(contract)[0]
            if root is not contract:
                root_values = input_catalog.extract_variable_values_from_name(
                    input_name_convention_id, 'type_name', root.__name__)
                if 'version' in root_values:
                    values.setdefault('version', root_values['version'])
            return values

        def names_for(contract):
            input_catalog = catalog()
            values = input_values(contract)
            source_profile = selected(contract, 0)
            lexical = {'identifier': input_catalog.evaluate_variable_convention_id_in_name_composition(
                source_profile, 'type_name', 'identifier')}
            local = tuple(input_catalog.compose_name_from_variable_values(
                selected(contract, index), 'type_name', values, lexical) for index in (1, 2))
            owner = _contract_owner(contract)
            if owner is not None:
                return tuple(parent + '.' + child for parent, child in zip(names_for(owner), local))
            return local

        def stem_for(type_name, is_mutable, contract=None):
            profile = root_conventions[1 if is_mutable else 2]
            all_catalog = catalog()
            values = all_catalog.extract_variable_values_from_name(profile, 'type_name', type_name.split('.')[0])
            return all_catalog.compose_name_from_variable_values(profile, 'file_name_stem', values,
                                      {'identifier': all_catalog.evaluate_variable_convention_id_in_name_composition(profile, 'type_name', "identifier")})

        def extension_for(is_mutable):
            profile = root_conventions[1 if is_mutable else 2]
            return catalog().compose_name_from_variable_values(profile, 'file_name_suffix', {})

        mutable_qualified, concrete_qualified = names_for(read_contract)
        mutable_name, concrete_name = mutable_qualified.rsplit('.', 1)[-1], concrete_qualified.rsplit('.', 1)[-1]
        read_name = (read_contract.__qualname__ if _contract_owner(read_contract) is not None
                     else read_contract.__name__)
        input_role = selected(read_contract, 0)
        concrete_role = root_conventions[2]
        proxy_catalog = sdo_catalog
        proxy_profile = sdo_name_convention_id
        if not proxy_profile or not proxy_catalog.has_structural_role(sdo_name_convention_id, 'read_only_proxy_class'):
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00064__MISSING_READ_ONLY_PROXY_CLASS_SDO_NAMING_ROLE, ())
        proxy_name = proxy_catalog.compose_name_from_variable_values(proxy_profile, 'read_only_proxy_class',
                                          {'identifier': AIcdSingleNameComponentValue(concrete_name)}, {'identifier': 'upper_camel_case_1'})
        if not proxy_name.isidentifier() or __import__('keyword').iskeyword(proxy_name):
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00065__INVALID_READ_ONLY_PROXY_CLASS_IDENTIFIER, (str(repr(proxy_name)),))
        proxy_methods = []
        # SDO implementations are independent of their original Defs technology.
        # Schema-specific annotations remain on the read-only getter contracts.
        technology = None
        mutable_technology = 'AIiTypedSmartDataObject'
        concrete_technology = self._custom_sdo_base[1]
        # The selected YAML profiles also own names of generated method parameters.
        parameter_catalog, parameter_profile = accessor_profile(read_contract, 1)
        parameter_name = parameter_catalog.compose_name_from_variable_values(parameter_profile, 'method_parameter_name',
                                                  {'identifier': AIcdSingleNameComponentValue('value')}, {'identifier': 'lower_snake_case_1'})
        if naming is not None and not (catalog()).is_name_matching_convention_for_structural_role(
                concrete_role, 'method_parameter_name', parameter_name):
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00066__SDO_PARAMETER_NAME_DOES_NOT_MATCH_THE_IMPLEMENTATION_NAMING, ())
        package = read_contract.__module__.rsplit('.', 1)[0]
        def subpackage(base, value):
            if not value:
                return base
            if not all(re.fullmatch(r'[A-Za-z_][A-Za-z0-9_]*', part) for part in value.split('.')):
                raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00075__INVALID_GENERATED_SUBPACKAGE, (f'{value!r}',))
            return base + '.' + value

        mutable_package = subpackage(package, mutable_subpackage)
        concrete_package = subpackage(package, concrete_subpackage)
        mutable_prefix = mutable_package.replace('.', '/') + '/'
        concrete_prefix = concrete_package.replace('.', '/') + '/'
        contract_import = f'from {read_contract.__module__} import {read_name.split(".")[0]}'
        mutable_lines = [f'"""Generated mutable contract for {read_contract.__name__}."""',
            'from __future__ import annotations',
            'from abc import abstractmethod',
            contract_import,
            'from eu.algites.lib.data.smartdataobject.aii_typed_smart_data_object import AIiTypedSmartDataObject']
        concrete_lines = [f'"""Generated SmartDataObject implementation for {read_contract.__name__}."""',
            'from __future__ import annotations',
            f'from {mutable_package}.{stem_for(mutable_qualified, True)} import {mutable_qualified.split(".")[0]}',
            f'from {self._custom_sdo_base[0]} import {self._custom_sdo_base[1]}',
            'from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding',
            contract_import]
        def generic_parameter_name(field, nested):
            """Resolve the field/item naming role from the selected SDO profile."""
            naming_catalog = sdo_catalog
            naming_profile = sdo_name_convention_id
            role = ('generic_list_item_type_parameter_name' if nested[2]
                    else 'generic_field_type_parameter_name')
            if not naming_profile or not naming_catalog.has_structural_role(sdo_name_convention_id, role):
                raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00076__MISSING_SDO_GENERIC_NAMING_ROLE_FOR, (f'{role}', f'{field.name}'))
            try:
                value = naming_catalog.compose_name_from_variable_values(naming_profile, role,
                                              {'identifier': AIcdSingleNameComponentValue(field.name)}, {'identifier': 'upper_camel_case_1'})
            except (KeyError, ValueError) as exc:
                raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00086__MISSING_SDO_NAMING_COMPOSITION_FOR, (f'{role}', f'{field.name}', f'{exc}')) from exc
            if not value.isidentifier() or __import__('keyword').iskeyword(value):
                raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00077__INVALID_SDO_GENERIC_TYPE_PARAMETER, (str(repr(value)),))
            return value

        generic_fields = {}
        type_variables = {}
        for field in all_fields.values():
            getter = field.getter_name or accessor_name(read_contract, field, 'standard_getter', 0)
            nested = _nested_contract(read_contract, getter, field.name)
            if nested is not None and field.setter_inheritance_policy is AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER:
                type_variables[field.name] = (generic_parameter_name(field, nested) if _contract_owner(read_contract) is None
                                              else '_' + mutable_qualified.replace('.', '_') + '_' + generic_parameter_name(field, nested))
                generic_fields[field.name] = nested
        # Resolve the published signature of each direct parent, not the union
        # of its ancestors. A fixed sibling specializes the generic parameter.
        parent_type_arguments = {}
        for ancestor in parents:
            entries = []
            for field in _data_object_fields(ancestor, resolve_identity).values():
                getter = field.getter_name or accessor_name(ancestor, field, 'standard_getter', 0)
                ancestor_nested = _nested_contract(ancestor, getter, field.name)
                current = all_fields[field.name]
                child_getter = current.getter_name or accessor_name(read_contract, current, 'standard_getter', 0)
                child_nested = _nested_contract(read_contract, child_getter, current.name)
                if field.setter_inheritance_policy is AInFieldSetterInheritancePolicy.INHERIT_AS_FIXED_PARAMETER:
                    if ancestor_nested is not None and (child_nested is None
                            or child_nested[0] is not ancestor_nested[0]
                            or child_nested[2] != ancestor_nested[2]):
                        raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00097__CANNOT_REFINE_A_FIXED_INHERITED_SETTER_PARAMETER, (str(field.name),))
                elif ancestor_nested is not None:
                    if child_nested is None:
                        raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00091__AN_INHERITED_GENERIC_SETTER_CANNOT_LOSE_ITS_VALUE_TYPE, (str(field.name),))
                    entries.append(type_variables[field.name] if field.name in type_variables
                                   else repr(names_for(child_nested[0])[0]))
            parent_type_arguments[ancestor] = entries
        if len(set(type_variables.values())) != len(type_variables):
            raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00067__CONFLICTING_SDO_GENERIC_PARAMETER_NAMES, (str(repr(type_variables)),))
        generic_arguments = ', '.join(type_variables.values())
        generic_imports = ['from typing import TypeVar, Generic'] if type_variables else []
        typevar_rows = [f'{var} = TypeVar({var!r}, bound={names_for(generic_fields[name][0])[0]!r})'
                        for name, var in type_variables.items()]
        parent_mutable_annotations = {}
        for ancestor in parents:
            entries = parent_type_arguments[ancestor]
            parent_mutable_annotations[ancestor] = ('' if not entries else '['
                 + ', '.join(entries) + ']')

        # Concrete SDOs implement their complete contract independently of
        # other generated implementations, just as in the Java generator.
        concrete_base = concrete_technology
        locChoiceRoot = _choice_root_of_variant(read_contract)
        if locChoiceRoot is not None:
            locChoiceName = names_for(locChoiceRoot)[1]
            concrete_base = (locChoiceName.rsplit('.', 1)[-1]
                             if _contract_owner(locChoiceRoot) is not None
                             and _contract_owner(locChoiceRoot) is _contract_owner(read_contract)
                             else locChoiceName)
            locChoicePackage = locChoiceRoot.__module__.rsplit('.', 1)[0]
            concrete_lines.append(f'from {subpackage(locChoicePackage, concrete_subpackage)}.{stem_for(locChoiceName, False, locChoiceRoot)} import {locChoiceName.split(".")[0]}')
            concrete_lines.append('from typing import final')
        mutable_bases = ', '.join([read_name,
            *((names_for(ancestor)[0].rsplit('.', 1)[-1] if _contract_owner(ancestor) is not None
                and _contract_owner(ancestor) is _contract_owner(read_contract) else names_for(ancestor)[0]) + parent_mutable_annotations[ancestor]
              for ancestor in parents), mutable_technology])
        for ancestor in parents:
            parent_mut, _ = names_for(ancestor)
            parent_pkg = ancestor.__module__.rsplit('.', 1)[0]
            mutable_lines.append(f'from {subpackage(parent_pkg, mutable_subpackage)}.{stem_for(parent_mut, True, ancestor)} import {parent_mut.split(".")[0]}')
        if type_variables:
            mutable_bases += ', Generic[' + generic_arguments + ']'
            mutable_lines[2:2] = generic_imports
            mutable_lines.extend([''] + typevar_rows)
        import re as _re
        inherited_definition = AIsAnnotationRegistry.getDeclaredAnnotation(read_contract, AIcdDataObject)
        inherited_format = (AIsAnnotationRegistry.getDeclaredAnnotation(read_contract, AIaDataObjectJsonSchema)
                            or AIsAnnotationRegistry.getDeclaredAnnotation(read_contract, AIaDataObjectYamlSchema))
        schema_id = getattr(inherited_format, 'schema_id', '') if inherited_format else ''
        schema_version = getattr(inherited_format, 'schema_version', -1) if inherited_format else -1
        input_catalog = catalog()
        selected_source_profile = input_role
        details = input_values(read_contract)
        if not schema_id:
            identifier = AIiNameComponentValue.single_value_or_none(details, 'identifier')
            if not identifier:
                raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00078__INPUT_NAMING_CONVENTION_DOES_NOT_IDENTIFY_THE_CONTRACT, (str(selected_source_profile),))
            lexical = input_catalog.evaluate_variable_convention_id_in_name_composition(selected_source_profile, 'type_name', "identifier")
            logical = input_catalog.convert_variable_value_between_variable_conventions(identifier, lexical, 'lower_kebab_case_1')
            schema_id = read_contract.__module__.rsplit('.', 1)[0] + '.' + logical
        if schema_version < 0:
            version = AIiNameComponentValue.single_value_or_none(details, 'version')
            if not version or not str(version).isdigit() or int(version) <= 0:
                raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00079__SCHEMAVERSION_REQUIRES_EXPLICIT_METADATA_OR_A_VERSIONED_INPUT_NAMING, ())
            schema_version = int(version)
        if _is_choice_root(read_contract):
            locMutableModule = mutable_package + '.' + stem_for(mutable_qualified, True)
            locConcreteModule = concrete_package + '.' + stem_for(concrete_qualified, False)
            locMutableSource = ('from __future__ import annotations\n'
                                'from abc import ABC\n'
                                'from eu.algites.lib.common.techbase.aic_abstract_interface_meta import AIcAbstractInterfaceMeta\n\n'
                                f'class {mutable_name}(ABC, metaclass=AIcAbstractInterfaceMeta, abstract=True):\n'
                                '    """Independent mutable choice root."""\n')
            locConcreteSource = ('from __future__ import annotations\n'
                                 f'from {self._custom_sdo_base[0]} import {self._custom_sdo_base[1]}\n\n'
                                 f'class {concrete_name}({self._custom_sdo_base[1]}, abstract=True):\n'
                                 '    """Independent implementation choice root."""\n')
            return AIcdSdoGenerationResult(
                AIcdGeneratedSdoSource(mutable_name, mutable_prefix + stem_for(mutable_qualified, True) + extension_for(True),
                    locMutableSource, mutable_package, locMutableModule, locMutableModule + '.' + mutable_qualified,
                    'MUTABLE_INTERFACE_TYPE', schema_id, schema_version),
                AIcdGeneratedSdoSource(concrete_name, concrete_prefix + stem_for(concrete_qualified, False) + extension_for(False),
                    locConcreteSource, concrete_package, locConcreteModule, locConcreteModule + '.' + concrete_qualified,
                    'SMART_DATA_OBJECT_TYPE', schema_id, schema_version))
        inherited = inherited_definition or AIcdDataObject()
        # Only source-declared schema metadata is copied into the mutable SDO
        # contract. Generated types still retain their independent canonical
        # identity for naming, even when a source member was disabled.
        prefix_metadata = (f', schema_path_prefix={inherited.schema_path_prefix!r}'
                           if inherited.schema_path_prefix else '')
        annotation = ('AIcdDataObject('
            + f'title={inherited.title!r}, description={inherited.description!r}, '
            + f'setter_inheritance_policy=AInFieldSetterInheritancePolicy.{(inherited.setter_inheritance_policy if inherited.setter_inheritance_policy is not AInFieldSetterInheritancePolicy.DEFAULT else _default_setter_inheritance_policy()).name}' + prefix_metadata + ')')
        mutable_lines.insert(4, 'from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject')
        mutable_lines.insert(5, 'from eu.algites.lib.common.object.props.labels.aia_field_label import AIaFieldLabel')
        mutable_lines.insert(6, 'from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy')
        labels = {}
        for field in fields:
            getter = field.getter_name or accessor_name(read_contract, field, 'standard_getter', 0)
            method = getattr(read_contract, getter, None)
            explicit = getattr(method, '__field_label__', None)
            if explicit is None:
                for base in read_contract.__mro__:
                    explicit = base.__dict__.get('__field_labels__', {}).get(field.name)
                    if explicit is not None: break
            if explicit is not None:
                # Preserve the entire original annotation (including resolver and rendering axes)
                # on the inherited read contract instead of flattening it into partial metadata.
                continue
            else:
                value = _default_field_title(field.name)
                labels[field.name] = AIaFieldLabel(label=value)
        def encode_label(label):
            entries = ', '.join('AIaFieldLabel.Entry(' + ', '.join(f'{a}={getattr(entry, a)!r}' for a in ('label','roleCode')) + ')'
                for entry in label.labels)
            tuple_text = '(' + entries + (',' if len(label.labels) == 1 else '') + ')'
            return f'AIaFieldLabel(label={label.label!r}, roleCode={label.roleCode!r}, labels={tuple_text})'
        mutable_lines.extend(['', '', f'class {mutable_name}({mutable_bases}, abstract=True):',
                              f'    __data_object__ = {annotation}', 
                              '    """Presence-aware setters, raw getters and unsetters."""'])
        # JSON and YAML bindings are independent: a contract can originate from
        # both schema representations. Preserve both format-specific descriptors,
        # never flattening their identity into the neutral AIcdDataObject.
        concrete_format_annotations = []
        for format_kind, schema_type in (('json', AIaDataObjectJsonSchema), ('yaml', AIaDataObjectYamlSchema)):
            metadata = AIsAnnotationRegistry.getDeclaredAnnotation(read_contract, schema_type)
            if metadata is None:
                continue
            format_name = format_kind.title()
            import_line = (f'from eu.algites.lib.data.dataobject.{format_kind}defs.'
                           f'aia_data_object_{format_kind}_schema import AIaDataObject{format_name}Schema')
            mutable_lines.insert(4, import_line)
            concrete_lines.insert(2, import_line)
            values = ', '.join(f'{key}={getattr(metadata, key)!r}' for key in (
                'schema_id', 'schema_version', 'schema_url', 'data_source_schema_url_field',
                'data_source_schema_identifier_field', 'data_source_schema_version_field'))
            descriptor = f'    __{format_kind}_schema__ = AIaDataObject{format_name}Schema({values})'
            mutable_lines.append(descriptor)
            concrete_format_annotations.append(descriptor)
        xml_metadata = AIsAnnotationRegistry.getDeclaredAnnotation(read_contract, AIaDataObjectXmlSchema)
        if xml_metadata is not None:
            mutable_lines.insert(4, 'from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema')
            mutable_lines.insert(5, 'from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind')
            xml_descriptor = ('    __xml_schema__ = AIaDataObjectXmlSchema('
                + f'definition_kind=AInXmlObjectDefinitionKind.{xml_metadata.definition_kind.name}, '
                + f'namespace={xml_metadata.namespace!r}, '
                + f'namespace_local_name={xml_metadata.namespace_local_name!r}, '
                + f'schema_location={xml_metadata.schema_location!r})')
            mutable_lines.append(xml_descriptor)
            concrete_format_annotations.append(xml_descriptor)
            concrete_lines.insert(2, 'from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema')
            concrete_lines.insert(3, 'from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind')
        if labels:
            # A new mapping would shadow the read contract's mapping.  Start with
            # its explicit annotations, then add defaults only for missing fields.
            # Getter decorators and custom resolvers remain on the read contract.
            mutable_lines.append(f"    __field_labels__ = {{**getattr({read_name}, '__field_labels__', {{}}),")
            for field_name, label in labels.items():
                mutable_lines.append(f'        {field_name!r}: {encode_label(label)},')
            mutable_lines.append('    }')
        concrete_lines.insert(2, 'from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject')
        concrete_lines.insert(3, 'from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy')
        concrete_lines.insert(4, f'from {self._custom_rop_base[0]} import {self._custom_rop_base[1]}')
        concrete_lines.extend(['', '',
                               f'@AIaSmartDataObjectImplementationBinding(readContracts=({read_name},))',
                               *(['@final'] if locChoiceRoot is not None else []),
                               f'class {concrete_name}({concrete_base}, {mutable_qualified}' + ('' if not type_variables else '[' + ', '.join(repr(names_for(generic_fields[key][0])[0]) for key in type_variables) + ']') + '):',
                               f'    __data_object__ = AIcdDataObject(setter_inheritance_policy=AInFieldSetterInheritancePolicy.{(inherited.setter_inheritance_policy if inherited.setter_inheritance_policy is not AInFieldSetterInheritancePolicy.DEFAULT else _default_setter_inheritance_policy()).name}{prefix_metadata})',
                               '    """Generated implementation of all effective contract fields."""'])
        concrete_lines.extend(concrete_format_annotations)
        method_catalog = common_catalog
        synthetic_key_method = None
        synthetic_value_method = None
        if method_catalog is not None and common_name_convention_id:
            if method_catalog.has_structural_role(common_name_convention_id, 'multi_mapped_list_key_synthetic_getter'):
                candidate = method_catalog.compose_name_from_variable_values(common_name_convention_id, 'multi_mapped_list_key_synthetic_getter', {})
                if not candidate.isidentifier():
                    raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00088__INVALID_SYNTHETIC_KEY_GETTER_IDENTIFIER, (str(repr(candidate)),))
                if callable(getattr(read_contract, candidate, None)):
                    if AIsAnnotationRegistry.getDeclaredAnnotation(read_contract, AIaDataObjectXmlSchema) is not None:
                        raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00092__VIRTUAL_OBJECT_PROPERTY_KEY_GETTER_IS_NOT_AN_XML, ())
                    if candidate in all_fields:
                        raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00093__VIRTUAL_PARENT_PROPERTY_KEY_CANNOT_BE_A_SERIALIZED_FIELD, ())
                    synthetic_key_method = candidate
            if method_catalog.has_structural_role(common_name_convention_id, 'multi_mapped_list_value_synthetic_getter'):
                value_getter = method_catalog.compose_name_from_variable_values(common_name_convention_id, 'multi_mapped_list_value_synthetic_getter', {})
                if not value_getter.isidentifier():
                    raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00089__INVALID_SYNTHETIC_VALUE_GETTER_IDENTIFIER, (str(repr(value_getter)),))
                method = getattr(read_contract, value_getter, None)
                if callable(method):
                    if AIsAnnotationRegistry.getDeclaredAnnotation(read_contract, AIaDataObjectXmlSchema) is not None:
                        raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00094__VIRTUAL_MAP_VALUE_GETTER_IS_NOT_AN_XML_FIELD, ())
                    if value_getter in all_fields or AIsAnnotationRegistry.getDeclaredAnnotation(method, AIaDataObjectField) is not None:
                        raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00095__VIRTUAL_MAP_VALUE_GETTER_CANNOT_BE_A_SERIALIZED_FIELD, ())
                    if synthetic_key_method is None:
                        raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00096__VIRTUAL_MAP_VALUE_GETTER_REQUIRES_A_VIRTUAL_KEY_GETTER, ())
                    synthetic_value_method = value_getter
        def annotation_source(aAnnotation, aImports):
            if aAnnotation is None:
                return 'object'
            if aAnnotation is type(None):
                return 'None'
            locOrigin = get_origin(aAnnotation)
            if locOrigin in (Union, UnionType):
                return ' | '.join(annotation_source(locItem, aImports) for locItem in get_args(aAnnotation))
            if locOrigin is not None:
                return annotation_source(locOrigin, aImports) + '[' + ', '.join(
                    annotation_source(locItem, aImports) for locItem in get_args(aAnnotation)) + ']'
            if aAnnotation is Ellipsis:
                return '...'
            locName = aAnnotation.__qualname__ if '<locals>' not in aAnnotation.__qualname__ else aAnnotation.__name__
            if aAnnotation.__module__ != 'builtins':
                aImports.append(f'from {aAnnotation.__module__} import {locName.split(".")[0]}')
            return locName

        mutable_imports = []
        concrete_imports = []
        synthetic_key_type = (annotation_source(_field_annotation(read_contract, synthetic_key_method, ''), concrete_imports)
                              if synthetic_key_method is not None else None)
        synthetic_value_type = (annotation_source(_field_annotation(read_contract, synthetic_value_method, ''), concrete_imports)
                                if synthetic_value_method is not None else None)
        if synthetic_key_method is not None:
            concrete_lines.extend(['',
                '    def __init__(self, aMapping=None, *, parent_property_key=None, parent_property_value=None):',
                '        """Initialize the SDO and its nonserialized map-entry key identity.',
                '',
                '        Args:',
                '            aMapping: Optional typed virtual field graph.',
                '            parent_property_key: Actual property name of this JSON/YAML map entry.',
                '            parent_property_value: Typed value belonging to the map entry, not an embedded field.',
                '        """',
                '        super().__init__(aMapping)'])
            if synthetic_key_method is not None:
                key_annotation = _field_annotation(read_contract, synthetic_key_method, '')
                if key_annotation.__module__ != 'builtins':
                    concrete_lines.append('        ' + _class_import(key_annotation))
                concrete_lines.extend([
                    f'        if parent_property_key is not None and (not isinstance(parent_property_key, {synthetic_key_type}) or (isinstance(parent_property_key, str) and not parent_property_key)):',
                    "            raise ValueError('Invalid map property key')",
                    '        self._parent_property_key = parent_property_key',
                    '',
                    f'    __sdo_synthetic_key_accessor__ = {synthetic_key_method!r}',
                    '',
                    f'    def {synthetic_key_method}(self) -> {synthetic_key_type}:',
                    '        """Return the containing map property name, never a data field."""',
                    '        if self._parent_property_key is None:',
                    "            raise ValueError('Map entry was not constructed with its parent property key')",
                    '        return self._parent_property_key'])
            if synthetic_value_method is not None:
                # Constructor assignment is inserted before the key accessor, not inside it.
                constructor_end = next(i for i, line in enumerate(concrete_lines)
                                       if line == '        self._parent_property_key = parent_property_key')
                concrete_lines.insert(constructor_end + 1,
                    '        self._parent_property_value = parent_property_value')
                concrete_lines.extend(['', f'    __sdo_synthetic_value_accessor__ = {synthetic_value_method!r}'])
                concrete_lines.extend([
                    '',
                    f'    def {synthetic_value_method}(self) -> {synthetic_value_type}:',
                    "        '''Return the typed map value without introducing a serialized field.'''",
                    '        if self._parent_property_value is None:',
                    "            raise ValueError('Map entry was not constructed with its parent property value')",
                    '        return self._parent_property_value'])
        xml_nested_imports = {}
        xml_repeated = set()
        # An XML specialization can inherit schema-neutral DataObject fields.
        # Only an explicitly XML-mapped field belongs in the XML parser's
        # nested-type/repeated-field tables. Collect mappings along the MRO so
        # genuine XML ancestors remain supported without inventing QNames for
        # neutral fields. Match Java SDO's @AIaDataObjectFieldXmlSchema rule.
        effective_xml = (_effective_xml_fields(read_contract, all_fields)
                         if technology == 'xmldefs' else {})
        if not fields:
            mutable_lines.append('    pass')
            concrete_lines.append('    pass')
        for descriptor in fields:
            name = descriptor.name
            getter = descriptor.getter_name or accessor_name(read_contract, descriptor, 'standard_getter', 0)
            suffix = name[:1].upper() + name[1:]
            method_catalog = sdo_catalog
            if method_catalog is not None and sdo_name_convention_id:
                method_profile = sdo_name_convention_id
                identifier, source_convention = semantic_identifier(name)
                def method_name(kind):
                    if not method_catalog.has_structural_role(sdo_name_convention_id, kind):
                        return None
                    return method_catalog.compose_name_from_variable_values(method_profile, kind,
                                                 {'identifier': AIcdSingleNameComponentValue(identifier)}, {'identifier': source_convention})
                raw_getter = method_name('raw_getter')
                presence_checker = method_name('raw_presence_checker_method')
                unsetter = method_name('raw_unsetter')
                empty_setter = method_name('raw_empty_setter') if descriptor.is_empty_allowed else None
                empty_checker = method_name('raw_empty_checker_method') if descriptor.is_empty_allowed else None
            else:
                raw_getter, presence_checker, unsetter = ('get_' + suffix,
                    'isPresent_' + suffix, 'unset_' + suffix)
                empty_setter = empty_checker = None
            if descriptor.is_empty_allowed and (empty_setter is None or empty_checker is None):
                raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00080__MISSING_EMPTY_STATE_NAMING_ROLES_FOR, (str(name),))
            active_methods = [item for item in (getter, raw_getter, presence_checker, unsetter,
                                                empty_setter, empty_checker)
                              if item is not None]
            if (len(set(active_methods)) != len(active_methods)
                    or not all(item.isidentifier() for item in active_methods)):
                raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00081__CONFLICTING_OR_INVALID_SDO_METHOD_NAMES_FOR, (str(name),))
            # A setter is named independently from its read getter and from the raw SDO API.
            setter = accessor_name(read_contract, descriptor, 'standard_setter', 1)
            if naming is not None and not common_catalog.is_name_matching_convention_for_structural_role(
                    common_name_convention_id, 'standard_setter', setter):
                raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00082__SDO_SETTER_NAME_DOES_NOT_MATCH_CONCRETE_NAMING_PROFILE, (str(setter),))
            if not getter.isidentifier() or not suffix.isidentifier():
                raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00083__INVALID_FIELD_GETTER, (str(getter),))
            nested_details = _nested_contract(read_contract, getter, name)
            auxiliary_details = (_auxiliary_read_only_contract(read_contract, getter, name)
                                 if nested_details is None else None)
            collection_origin = get_origin(_unwrap_optional(_field_annotation(read_contract, getter, name))[0])
            keyed_collection = collection_origin in (AIiMultiMappedList, AIiMultiMappedSet)
            set_collection = collection_origin in (AIiBoundedSet, AIiMultiMappedSet)
            collection_name = ('AIiMultiMappedSet' if keyed_collection else 'AIiBoundedSet') if set_collection else ('AIiMultiMappedList' if keyed_collection else 'AIiBoundedList')
            if set_collection:
                collection_import = f'from {collection_origin.__module__} import {collection_name}'
                mutable_imports.append(collection_import)
                concrete_imports.append(collection_import)
            nested_type = (((collection_name + '[') + names_for(nested_details[0])[0] + ']' 
                if nested_details[2] else names_for(nested_details[0])[0])
                + (' | None' if nested_details[1] else '')) if nested_details else None
            xml_binding = effective_xml.get(name)
            if ((xml_binding is not None and xml_binding.wire is not None)
                    or (xml_binding is not None and getattr(xml_binding.wire, 'embedded', False))):
                if (xml_binding is not None and xml_binding.wire is not None and nested_details
                        and AIsAnnotationRegistry.getDeclaredAnnotation(nested_details[0], AIaDataObjectXmlSchema) is None):
                    raise _catalog_validation(AIsSdoCodegenDiagnosticIds.Error.E00090__XML_FIELD_REFERENCES_A_NON_XML_DATAOBJECT, (str(read_contract.__module__), str(read_contract.__name__), str(getter), str(nested_details[0].__module__), str(nested_details[0].__name__)))
                if (nested_details and nested_details[2]) or _repeated_contract_field(read_contract, getter, name, descriptor):
                    xml_repeated.add(name)
                if nested_details and AIsAnnotationRegistry.getDeclaredAnnotation(nested_details[0], AIaDataObjectXmlSchema) is not None:
                    nested_concrete = names_for(nested_details[0])[1]
                    nested_package = nested_details[0].__module__.rsplit('.', 1)[0]
                    nested_concrete_module = subpackage(nested_package, concrete_subpackage) + '.' + stem_for(nested_concrete, False, nested_details[0])
                    xml_nested_imports[name] = nested_concrete_module + ':' + nested_concrete
            auxiliary_type = None
            if auxiliary_details is not None:
                aux_class, aux_nullable, aux_repeated = auxiliary_details
                auxiliary_type = (((collection_name + '[')
                                   + aux_class.__qualname__ + ']') if aux_repeated else aux_class.__qualname__)
                if aux_nullable:
                    auxiliary_type += ' | None'
                aux_import = _class_import(aux_class)
                mutable_imports.append(aux_import)
                concrete_imports.append(aux_import)
                if aux_repeated and not set_collection:
                    collection_import = 'from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList'
                    mutable_imports.append(collection_import)
                    concrete_imports.append(collection_import)
                if keyed_collection and not set_collection:
                    collection_import = 'from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList'
                    mutable_imports.append(collection_import)
                    concrete_imports.append(collection_import)
            fixed_set_type = None
            if set_collection and nested_type is None and auxiliary_type is None:
                annotation, nullable = _unwrap_optional(_field_annotation(read_contract, getter, name))
                arguments = get_args(annotation)
                item = arguments[0] if len(arguments) == 1 else None
                if isclass(item):
                    if item.__module__ != 'builtins':
                        item_import = _class_import(item)
                        mutable_imports.append(item_import)
                        concrete_imports.append(item_import)
                    fixed_set_type = f'{collection_name}[{item.__qualname__}]' + (' | None' if nullable else '')
            read_type = annotation_source(_field_annotation(read_contract, getter, name), concrete_imports)
            scalar_type = annotation_source(_field_annotation(read_contract, getter, name), mutable_imports)
            typed_value = nested_type or auxiliary_type or fixed_set_type or scalar_type
            locChoiceProperty = auxiliary_details is not None and _is_choice_root(auxiliary_details[0]) and not auxiliary_details[2]
            if locChoiceProperty:
                locChoice = auxiliary_details[0]
                locChoiceName = names_for(locChoice)[0]
                typed_value = locChoiceName + (' | None' if auxiliary_details[1] else '')
                locChoicePackage = locChoice.__module__.rsplit('.', 1)[0]
                locImport = f'from {subpackage(locChoicePackage, mutable_subpackage)}.{stem_for(locChoiceName, True, locChoice)} import {locChoiceName.split(".")[0]}'
                mutable_imports.append(locImport)
                concrete_imports.append(locImport)
            variable = type_variables.get(name)
            interface_type = ((f'{collection_name}[{variable}]' if nested_details[2] else variable)
                              + (' | None' if nested_details[1] else '')) if variable else typed_value
            if nested_type is not None:
                nested_class = nested_details[0]
                nested_name = names_for(nested_class)[0]
                nested_package = nested_class.__module__.rsplit('.', 1)[0]
                nested_file = stem_for(nested_name, True, nested_class)
                if keyed_collection and not set_collection:
                    mutable_imports.append('from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList')
                    concrete_imports.append('from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList')
                elif nested_details[2] and not set_collection:
                    mutable_imports.append('from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList')
                    concrete_imports.append('from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList')
                mutable_imports.append(f'from {subpackage(nested_package, mutable_subpackage)}.{nested_file} import {nested_name.split(".")[0]}')
                concrete_imports.append(f'from {subpackage(nested_package, mutable_subpackage)}.{nested_file} import {nested_name.split(".")[0]}')
            is_collection = (keyed_collection
                or nested_details is not None and nested_details[2]
                or get_origin(_unwrap_optional(_field_annotation(read_contract, getter, name))[0])
                in (list, tuple, AIiBoundedList, AIiMultiMappedList, AIiBoundedSet, AIiMultiMappedSet))
            if not locChoiceProperty and (nested_type is not None or auxiliary_type is not None or fixed_set_type is not None):
                mutable_lines.extend(['', '    @abstractmethod',
                    f'    def {getter}(self) -> {interface_type}: ...'])
            if not is_collection:
                mutable_lines.extend(['', '    @abstractmethod',
                    f'    def {setter}(self, {parameter_name}: {interface_type}) -> None: ...'])
            if is_collection:
                getter_body = f'        return self.get_OrCreateCollectionField({name!r}, {keyed_collection})'
            else:
                getter_body = f'        return self.get_EffectiveField({name!r})'
            concrete_lines.extend(['', f'    def {getter}(self) -> {read_type if locChoiceProperty else typed_value}:', getter_body])
            proxy_reader = ('_getReadOnlyCollectionField' if is_collection
                            else '_getReadOnlyEffectiveField')
            proxy_call = f'self.{proxy_reader}({name!r}' + (f', {keyed_collection}' if is_collection else '') + ')'
            proxy_methods.extend(['', f'        def {getter}(self) -> {read_type}:',
                                  f'            """Return a non-mutating read-only view of {name}."""',
                                  f'            return {proxy_call}'])
            if not is_collection:
                concrete_lines.extend(['', f'    def {setter}(self, {parameter_name}'
                    + f': {typed_value}) -> None:',
                    f'        self.set_RawField({name!r}, {parameter_name})'])
            if raw_getter is not None:
                mutable_lines.extend(['', '    @abstractmethod',
                    f'    def {raw_getter}(self) -> {interface_type}: ...'])
                concrete_lines.extend(['', f'    def {raw_getter}(self) -> {typed_value}:',
                    f'        return self.get_RawField({name!r})'])
            if presence_checker is not None:
                mutable_lines.extend(['', '    @abstractmethod',
                    f'    def {presence_checker}(self) -> bool: ...'])
                concrete_lines.extend(['', f'    def {presence_checker}(self) -> bool:',
                    f'        return self.isPresent_Field({name!r})'])
            if unsetter is not None:
                mutable_lines.extend(['', '    @abstractmethod',
                    f'    def {unsetter}(self) -> None: ...'])
                concrete_lines.extend(['', f'    def {unsetter}(self) -> None:',
                    f'        self.unset_Field({name!r})'])
            if empty_setter is not None:
                mutable_lines.extend(['', '    @abstractmethod',
                    f'    def {empty_setter}(self) -> None: ...'])
                concrete_lines.extend(['', f'    def {empty_setter}(self) -> None:',
                    f'        self.set_EmptyField({name!r})'])
            if empty_checker is not None:
                mutable_lines.extend(['', '    @abstractmethod',
                    f'    def {empty_checker}(self) -> bool: ...'])
                concrete_lines.extend(['', f'    def {empty_checker}(self) -> bool:',
                    f'        return self.isEmpty_Field({name!r})'])
        # Every generated concrete instance owns its nested proxy; the constructor
        # only stores a backlink and never reads unfinished SDO field state.
        if synthetic_key_method is None:
            concrete_lines.extend(['',
                '    def __init__(self, aMapping=None):',
                '        """Initialize writable semantic fields and one stable read-only proxy."""',
                '        super().__init__(aMapping)',
                f'        self._sdo_read_only_proxy = self.{proxy_name}(self)'])
        else:
            try:
                constructor = concrete_lines.index('        super().__init__(aMapping)')
            except ValueError as exc:
                raise _catalog_fatal(AIsSdoCodegenDiagnosticIds.Fatal.F00002__SYNTHETIC_SDO_CONSTRUCTOR_LACKS_SUPER_INITIALIZATION, ()) from exc
            concrete_lines.insert(constructor + 1,
                f'        self._sdo_read_only_proxy = self.{proxy_name}(self)')
        concrete_lines.extend(['',
            f'    def getReadOnlyProxy(self) -> "{concrete_qualified}.{proxy_name}":',
            '        """Return this SDO instance’s unique live read-only proxy."""',
            '        return self._sdo_read_only_proxy',
            '',
            f'    class {proxy_name}({self._custom_rop_base[1]}, {read_name}):',
            '        """Read-only schema interface projection with stable nested SDO identity."""',
            '        def __init__(self, aOwner):',
            '            """Retain the parent SDO; never examine an incomplete object."""',
            '            super().__init__(aOwner)'])
        concrete_lines.extend(proxy_methods)
        if synthetic_key_method is not None:
            concrete_lines.extend(['', f'        def {synthetic_key_method}(self) -> {synthetic_key_type}:',
                '            """Read the containing JSON/YAML map property name."""',
                f'            return self._getProxiedObject().{synthetic_key_method}()'])
        if synthetic_value_method is not None:
            concrete_lines.extend(['', f'        def {synthetic_value_method}(self) -> {synthetic_value_type}:',
                '            """Project the synthetic map-entry value to a protected view."""',
                '            return self._getProxiedObject()._read_only_value(',
                f'                self._getProxiedObject().{synthetic_value_method}())'])
        def decorate_contract(lines):
            declarations = [line for line in lines if line.startswith((
                '    __data_object__ = ', '    __json_schema__ = ',
                '    __yaml_schema__ = ', '    __xml_schema__ = '))]
            for line in declarations:
                lines.remove(line)
            index = next(i for i, line in enumerate(lines) if line.startswith('class '))
            lines[index:index] = ['@' + line.split(' = ', 1)[1] for line in declarations]
        decorate_contract(mutable_lines)
        decorate_contract(concrete_lines)
        mutable_lines[4:4] = ['from typing import TYPE_CHECKING', '', 'if TYPE_CHECKING:',
            *['    ' + item for item in sorted(set(mutable_imports))]] if mutable_imports else []
        concrete_lines[2:2] = ['from typing import TYPE_CHECKING', '', 'if TYPE_CHECKING:',
            *['    ' + item for item in sorted(set(concrete_imports))]] if concrete_imports else []
        source_id = schema_id
        source_version = schema_version
        mutable_module = mutable_package + '.' + stem_for(mutable_qualified, True)
        concrete_module = concrete_package + '.' + stem_for(concrete_qualified, False)
        return AIcdSdoGenerationResult(
            AIcdGeneratedSdoSource(
                mutable_name, mutable_prefix + stem_for(mutable_qualified, True) + extension_for(True),
                '\n'.join(mutable_lines) + '\n', mutable_package, mutable_module,
                mutable_module + '.' + mutable_qualified, 'MUTABLE_INTERFACE_TYPE', source_id, source_version),
            AIcdGeneratedSdoSource(
                concrete_name, concrete_prefix + stem_for(concrete_qualified, False) + extension_for(False),
                '\n'.join(concrete_lines) + '\n', concrete_package, concrete_module,
                concrete_module + '.' + concrete_qualified, 'SMART_DATA_OBJECT_TYPE', source_id, source_version))


def _camel_to_snake(value: str) -> str:
    return re.sub(r'(?<=[a-z0-9])(?=[A-Z])', '_', value).lower()


@lru_cache(maxsize=256)
def _type_checking_imports(filename: str) -> tuple[tuple[str, str, int, str], ...]:
    """Index TYPE_CHECKING imports without executing the source code as a module.

    Defs Codegen deliberately emits many recursive read-only references only
    under TYPE_CHECKING to prevent runtime import cycles. Runtime reflection
    must resolve those declared types lazily rather than treating them as
    untyped fields or synthesizing a writable class from the field name.
    """
    try:
        document = ast.parse(Path(filename).read_text(encoding='utf-8'), filename)
    except (OSError, SyntaxError):
        return ()
    bindings = []
    for statement in document.body:
        if not isinstance(statement, ast.If):
            continue
        condition = statement.test
        is_type_checking = (isinstance(condition, ast.Name) and condition.id == 'TYPE_CHECKING'
                            or isinstance(condition, ast.Attribute)
                            and condition.attr == 'TYPE_CHECKING'
                            and isinstance(condition.value, ast.Name)
                            and condition.value.id == 'typing')
        if not is_type_checking:
            continue
        for entry in statement.body:
            if not isinstance(entry, ast.ImportFrom):
                continue
            for alias in entry.names:
                bindings.append((alias.asname or alias.name, entry.module or '',
                                 entry.level, alias.name))
    return tuple(bindings)


def _get_type_hints_with_type_checking_imports(method, contract):
    """Resolve explicit annotations using their source-declared lazy imports."""
    try:
        return get_type_hints(method)
    except NameError:
        pass
    module_globals = getattr(method, '__globals__', {})
    filename = module_globals.get('__file__')
    if not filename:
        return {}
    annotations = getattr(method, '__annotations__', {})
    expression = annotations.get('return', '')
    referenced_names = set()
    if isinstance(expression, str):
        try:
            referenced_names = {node.id for node in ast.walk(ast.parse(expression, mode='eval'))
                                if isinstance(node, ast.Name)}
        except SyntaxError:
            return {}
    namespace = dict(module_globals)
    from eu.algites.lib.data.smartdataobject.impl.common.ais_smart_data_object_choice import declared_type_namespace
    namespace.update(declared_type_namespace(contract, referenced_names))
    package = module_globals.get('__package__') or module_globals.get('__name__', '').rpartition('.')[0]
    for local_name, from_module, level, symbol in _type_checking_imports(str(filename)):
        if local_name not in referenced_names or local_name in namespace:
            continue
        try:
            module = importlib.import_module('.' * level + from_module, package=package)
            namespace[local_name] = getattr(module, symbol)
        except (ImportError, AttributeError, TypeError, ValueError):
            continue
    try:
        return get_type_hints(method, globalns=namespace)
    except (NameError, TypeError):
        return {}


def _field_annotation(read_contract: type, getter: str, field_name: str):
    """Obtain a source annotation without mistaking missing type hints for scalar values."""
    method = getattr(read_contract, getter, None)
    if method is not None:
        try:
            annotation = _get_type_hints_with_type_checking_imports(method, read_contract).get('return')
            if annotation is not None:
                return annotation
        except (NameError, TypeError):
            pass
    candidates = (field_name, field_name[:1].lower() + field_name[1:])
    for base in read_contract.__mro__:
        declarations = base.__dict__.get('__annotations__', {})
        for candidate in candidates:
            if candidate not in declarations:
                continue
            try:
                annotation = get_type_hints(base).get(candidate)
                if annotation is not None:
                    return annotation
            except (NameError, TypeError):
                pass
    return None


def _unwrap_optional(annotation):
    nullable = False
    if get_origin(annotation) in (Union, UnionType):
        values = get_args(annotation)
        if len(values) == 2 and type(None) in values:
            annotation = next(value for value in values if value is not type(None))
            nullable = True
    return annotation, nullable


def _nested_contract(read_contract: type, getter: str, field_name: str = '') -> tuple[type, bool, bool] | None:
    """Discover referenced contracts under optional single values and repeated collections."""
    annotation, nullable = _unwrap_optional(_field_annotation(read_contract, getter, field_name))
    repeated = False
    if get_origin(annotation) in (list, tuple, AIiBoundedList, AIiMultiMappedList, AIiBoundedSet, AIiMultiMappedSet):
        args = get_args(annotation)
        if args:
            repeated = True
            annotation, _ = _unwrap_optional(args[0])
    # Converting an unannotated read-only helper into a writable type would
    # invent a module/class that SDO never generates. Keep choice/union helpers
    # as original read-only types rather than treating them as nested SDOs.
    if isclass(annotation) and _is_sdo_input(annotation) and not _is_choice_root(annotation):
        return annotation, nullable, repeated
    return None


def _auxiliary_read_only_contract(read_contract: type, getter: str,
                                  field_name: str = '') -> tuple[type, bool, bool] | None:
    """Preserve a typed read-only helper without inventing an SDO counterpart.

    Covers XML choices (including concrete choice variants) and unannotated
    DataObject-compatible helper interfaces. These types can appear in fields,
    but have no writable AIigd equivalent because they are not SDO inputs.
    """
    annotation, nullable = _unwrap_optional(_field_annotation(read_contract, getter, field_name))
    repeated = False
    if get_origin(annotation) in (list, tuple, AIiBoundedList, AIiMultiMappedList, AIiBoundedSet, AIiMultiMappedSet):
        arguments = get_args(annotation)
        if arguments:
            repeated = True
            annotation, _ = _unwrap_optional(arguments[0])
    if not isclass(annotation) or (_is_sdo_input(annotation) and not _is_choice_root(annotation)):
        return None
    is_choice = any('__xml_choice_variant_imports__' in base.__dict__
                    for base in annotation.__mro__)
    is_unannotated_dataobject = (issubclass(annotation, AIiDataObject)
                                 and not annotation.__module__.startswith('eu.algites.lib.data.dataobject'))
    from eu.algites.lib.data.dataobject.aii_variant_value import AIiVariantValue
    from eu.algites.lib.common.scalar.aii_variant_scalar import AIiVariantScalar
    from eu.algites.lib.data.dataobject.aii_variant_data_object import AIiVariantDataObject
    from eu.algites.lib.data.smartdataobject.aii_variant_smart_data_object import AIiVariantSmartDataObject
    if annotation is AIiVariantDataObject:
        return AIiVariantSmartDataObject, nullable, repeated
    return (annotation, nullable, repeated) if is_choice or is_unannotated_dataobject or annotation in (AIiVariantScalar, AIiVariantValue) else None


def _repeated_contract_field(read_contract: type, getter: str, field_name: str, descriptor) -> bool:
    """Recognize XML repeated element contracts even when the items are scalars."""
    annotation, _ = _unwrap_optional(_field_annotation(read_contract, getter, field_name))
    return (get_origin(annotation) in (list, tuple, AIiBoundedList, AIiMultiMappedList, AIiBoundedSet, AIiMultiMappedSet)
            or getattr(descriptor, 'expected_type', None) in (list, tuple, AIiBoundedList, AIiMultiMappedList, AIiBoundedSet, AIiMultiMappedSet))


def _default_field_title(name: str) -> str:
    """Create a sentence-case fallback, retaining uppercase acronyms."""
    value = re.sub(r'([A-Z]+)([A-Z][a-z])', r'\1 \2', name)
    value = re.sub(r'([a-z0-9])([A-Z])', r'\1 \2', value).replace('_', ' ').replace('-', ' ')
    words = value.split()
    if not words:
        return name
    normalized = [word if len(word) > 1 and word.isupper() else word.lower() for word in words]
    if not normalized[0].isupper():
        normalized[0] = normalized[0].capitalize()
    return ' '.join(normalized)
