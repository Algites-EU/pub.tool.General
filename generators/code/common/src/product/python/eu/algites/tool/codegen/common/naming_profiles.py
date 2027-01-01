"""New Common/Defs/SDO naming profiles for the independent Defs/SDO pipelines.

The loader is intentionally independent of the legacy ``GeneratedDataObjectMethodNameConventions``
file format. The new domains are strictly typed, reference one common profile,
and preserve configurable helper segments, including tuple position numbering.
"""
from __future__ import annotations

from eu.algites.lib.naming.convention.aii_name_convention_catalog import AIiNameConventionCatalog
from eu.algites.lib.naming.convention.ain_naming_catalog_content_resolution_kind import AInNamingCatalogContentResolutionKind

from eu.algites.lib.naming.convention.aicd_single_name_component_value import AIcdSingleNameComponentValue

from eu.algites.lib.naming.convention.aii_name_component_value import AIiNameComponentValue

from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_fatal as _catalog_fatal

from eu.algites.tool.codegen.common.ais_common_codegen_diagnostic_ids import AIsCommonCodegenDiagnosticIds
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text as _catalog_text, catalog_validation as _catalog_validation

from dataclasses import dataclass
import re
from types import MappingProxyType
from typing import Any, Mapping, cast

COMMON_ROLES = frozenset(('standard_getter', 'standard_setter', 'list_getter', 'set_getter',
    'multi_mapped_list_key_synthetic_getter',
    'multi_mapped_list_value_synthetic_getter',
    'positional_item_synthetic_getter', 'const_container_interface', 'data_field_name_constant', 'semantic_field_name_constant', 'key_id_constant', 'enum_item_code_constant'))
DEFS_ROLES = frozenset(('synthetic_property_type', 'synthetic_inline_enum_type', 'synthetic_collection_item_type',
    'synthetic_map_value_type', 'synthetic_positional_item_type',
    'synthetic_choice_variant_type', 'synthetic_group_type',
    'string_enum_item', 'non_string_enum_item'))
SDO_ROLES = frozenset(('raw_getter', 'raw_presence_checker_method', 'raw_unsetter', 'raw_empty_setter', 'raw_empty_checker_method', 'read_only_proxy_class', 'generic_field_type_parameter_name', 'generic_list_item_type_parameter_name'))
METADATA_ROLES = frozenset(('schema_source_schema_url', 'schema_source_schema_identifier',
    'schema_source_schema_version', 'data_source_schema_url',
    'data_source_schema_identifier', 'data_source_schema_version'))
ROOTS = {'common': 'CommonCodegenNameConventions',
         'defs': 'DefsCodegenNameConventions',
         'sdo': 'SdoCodegenNameConventions'}
DOMAINS = {'common': COMMON_ROLES, 'defs': DEFS_ROLES, 'sdo': SDO_ROLES}


def _camel_words(identifier: str) -> list[str]:
    """Split a source identifier into lexical tokens without discarding numbers."""
    text = re.sub(r'([a-z0-9])([A-Z])', r'\1 \2', identifier)
    text = re.sub(r'([A-Z])([A-Z][a-z])', r'\1 \2', text)
    return [word for word in re.split(r'[^A-Za-z0-9]+', text) if word]


def _format_identifier(value: str, convention: str) -> str:
    """Render one common lexical convention using the shared conversion semantics."""
    if 'upper_snake' in convention:
        if re.fullmatch(r'[A-Z][A-Z0-9]*(?:_{1,3}[A-Z][A-Z0-9]*)*', value):
            return value
        if re.fullmatch(r'[a-z][a-z0-9]*(?:_[a-z][a-z0-9]*)*(?::[a-z][a-z0-9]*(?:_[a-z][a-z0-9]*)*)+', value):
            return value.replace(':', '__').upper()
    words = _camel_words(value)
    if not words:
        raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00017__EMPTY_IDENTIFIER_AFTER_SPLITTING))
    if 'upper_camel' in convention or 'upper-camel' in convention:
        return ''.join(word[0].upper() + word[1:].lower() for word in words)
    if 'lower_camel' in convention or 'lower-camel' in convention:
        return words[0].lower() + ''.join(w[0].upper() + w[1:].lower() for w in words[1:])
    if 'upper_snake' in convention:
        return '_'.join(w.upper() for w in words)
    if 'lower_snake' in convention:
        return '_'.join(w.lower() for w in words)
    if 'upper_kebab' in convention:
        return '-'.join(w.upper() for w in words)
    if 'lower_kebab' in convention:
        return '-'.join(w.lower() for w in words)
    if 'upper_flat' in convention:
        return ''.join(w.upper() for w in words)
    if 'lower_flat' in convention:
        return ''.join(w.lower() for w in words)
    raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00016__UNSUPPORTED_LEXICAL_CONVENTION_USE_THE_NAMING_CATALOG_FOR_CUSTOM, f'{convention!r}'))


@dataclass(frozen=True)
class AIcdCodegenNamingProfile:
    """Resolved common profile and its optional Defs/SDO specializations."""
    common_profile_id: str
    common_roles: Mapping[str, str]
    defs_roles: Mapping[str, str]
    sdo_roles: Mapping[str, str]
    schema_metadata: Mapping[str, str]
    indexes_starting_from: int
    name_compositions: Mapping[str, Mapping[str, Any]]
    catalog: AIiNameConventionCatalog | None = None
    defs_profile_id: str | None = None
    common_catalog: AIiNameConventionCatalog | None = None
    defs_catalog: AIiNameConventionCatalog | None = None

    def positional_number(self, zero_based_index: int) -> int:
        """Convert a zero-based position to the configurable display suffix."""
        if not isinstance(zero_based_index, int) or isinstance(zero_based_index, bool) or zero_based_index < 0:
            raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00022__POSITION_MUST_BE_A_NON_NEGATIVE_INTEGER))
        return zero_based_index + self.indexes_starting_from

    def method_name(self, role: str, identifier: str = '', **variables: AIiNameComponentValue) -> str:
        """Render a supported role through its configured composition.

        Roles whose compositions belong to a standard external catalog require
        that catalog to supply them; no implicit prefix or suffix is invented.
        """
        if self.catalog is not None:
            return self._compose_catalog_role(self.common_catalog if role in COMMON_ROLES else self.defs_catalog,
                                              self.common_profile_id if role in COMMON_ROLES else self.defs_profile_id,
                                              role, identifier, variables)
        if role in COMMON_ROLES:
            target = self.common_roles.get(role)
        elif role in DEFS_ROLES:
            target = self.defs_roles.get(role)
        elif role in SDO_ROLES:
            target = self.sdo_roles.get(role)
        else:
            raise KeyError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00041__UNKNOWN_NAMING_ROLE, f'{role!r}'))
        if not target:
            raise KeyError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00023__ROLE_IS_NOT_CONFIGURED, f'{role!r}'))
        composition = self.name_compositions.get(target)
        if composition is None:
            raise KeyError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00024__COMPOSITION_IS_EXTERNAL_OR_ABSENT_FROM_THE_LOADED_PROFILE, f'{target!r}'))
        return self._render_segments(composition['Segments'], identifier, variables, frozenset((target,)))

    def output_name(self, name_convention_id: str, structural_role_id: str,
                    composition_id: str, identifier: str, **variables: AIiNameComponentValue) -> str:
        """Compose a selected output convention role through the effective catalog."""
        if self.catalog is None:
            return self.composed_name(composition_id, identifier, **variables)
        return self._compose_catalog_role(self.catalog, name_convention_id, structural_role_id, identifier, variables)

    def _compose_catalog_role(self, catalog, name_convention_id, structural_role_id, identifier, variables):
        values = dict(variables)
        value = AIiNameComponentValue.require_single_value(values, 'identifier') if 'identifier' in values else identifier
        target = catalog.evaluate_variable_convention_id_in_name_composition(name_convention_id, structural_role_id, 'identifier')
        origins = {}
        if target is not None:
            if re.fullmatch(r'[A-Z][A-Z0-9]*(?:_{1,3}[A-Z][A-Z0-9]*)*', value):
                source = 'upper_snake_case_1'
            elif re.fullmatch(r'[a-z][a-z0-9]*(?:_[a-z][a-z0-9]*)*(?::[a-z][a-z0-9]*(?:_[a-z][a-z0-9]*)*)+', value):
                source = 'optionally_qualified_lower_snake_case_1'
            else:
                value = _format_identifier(value, 'lower_snake_case_1')
                source = 'lower_snake_case_1'
            origins['identifier'] = source
        values['identifier'] = AIcdSingleNameComponentValue(value)
        return catalog.compose_name_from_variable_values(name_convention_id, structural_role_id, values, origins)

    def _render_segments(self, segments: list[dict], identifier: str,
                         variables: Mapping[str, AIiNameComponentValue], visited: frozenset[str]) -> str:
        rendered = []
        for segment in segments:
            if 'Ref' in segment:
                target = segment['Ref']
                if target in visited:
                    raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00042__CYCLIC_NAMING_COMPOSITION_REFERENCE, f'{target}'))
                composition = self.name_compositions.get(target)
                if composition is None:
                    raise KeyError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00043__UNKNOWN_REFERENCED_COMPOSITION, f'{target!r}'))
                rendered.append(self._render_segments(composition['Segments'], identifier,
                                                      variables, visited | {target}))
                continue
            value = segment['NameFragmentsSegmentValue']
            if 'Content' in value:
                if set(value) != {'Kind', 'Content'}:
                    raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00044__INLINE_NAMING_SEGMENT_REQUIRES_KIND_AND_CONTENT))
                content = value['Content']
                if not isinstance(content, Mapping) or len(content) != 1:
                    raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00045__INLINE_NAMING_CONTENT_REQUIRES_EXACTLY_ONE_ALTERNATIVE))
                variant, selected = next(iter(content.items()))
                if variant in {'NameRegexp', 'NameConvention'}:
                    field = 'Regexp' if variant == 'NameRegexp' else 'Convention'
                    if not isinstance(selected, Mapping) or set(selected) != {'Name', field}:
                        raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00048__NAMEREGEXP_MUST_CONTAIN_NAME_AND_REGEXP))
                    value = {'Kind': value['Kind'], **selected}
                elif variant == 'Value':
                    value = {'Kind': value['Kind'], variant: selected}
                else:
                    raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00049__UNSUPPORTED_NAMING_CONTENT_ALTERNATIVE, f'{variant}'))
            kind = value['Kind']
            if kind == 'constant_string':
                rendered.append(value['Value'])
            elif kind == 'variable':
                name = value['Name']
                if name in variables:
                    text = AIiNameComponentValue.require_single_value(variables, name)
                elif name == 'identifier':
                    text = identifier
                else:
                    raise KeyError(name)
                if 'Convention' in value and name == 'identifier':
                    text = _format_identifier(text, value['Convention'])
                if 'Regexp' in value and re.fullmatch(value['Regexp'], text) is None:
                    raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00051__VARIABLE_DOES_NOT_MATCH_ITS_NAMING_RULE, f'{name!r}'))
                rendered.append(text)
            else:
                raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00052__UNKNOWN_NAMING_SEGMENT_KIND, f'{kind!r}'))
        return ''.join(rendered)

    def composed_name(self, composition_id: str, identifier: str, **variables: AIiNameComponentValue) -> str:
        """Format a catalog-selected type/file name using resolved compositions.

        Unlike a method naming role this accepts a named type, enum or file-stem
        composition explicitly selected by the caller. An absent composition is
        a configuration error, never an implicit naming convention.
        """
        composition = self.name_compositions.get(composition_id)
        if composition is None:
            raise KeyError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00025__UNKNOWN_OUTPUT_NAMING_COMPOSITION, f'{composition_id!r}'))
        return self._render_segments(composition['Segments'], identifier, variables,
                                     frozenset((composition_id,)))

    def synthetic_type_name(self, role: str, owner_type: str, identifier: str,
                            zero_based_index: int | None = None, *, root_level_helper: bool = False) -> str:
        """Compose a local synthetic name; root-level content helpers retain their owner."""
        if role not in DEFS_ROLES or not role.startswith('synthetic_'):
            raise _catalog_fatal(AIsCommonCodegenDiagnosticIds.Fatal.F00005__EXPECTED_A_SYNTHETIC_DEFS_ROLE, ())
        variables = {'ownerType': AIcdSingleNameComponentValue(owner_type),
                     'rootOwnerType': AIcdSingleNameComponentValue(owner_type if root_level_helper else '')}
        if zero_based_index is not None:
            variables['position'] = AIcdSingleNameComponentValue(str(self.positional_number(zero_based_index)))
        return self.method_name(role, identifier, **variables)



def _catalog_entries(value: Mapping[str, Any], singular: str, field: str, path: str) -> dict[str, Any]:
    """Convert serialized named arrays into indexed runtime entries, rejecting duplicates."""
    if not isinstance(value, Mapping):
        raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00018__EXPECTED_MAPPING, f'{path}'))
    if singular not in value:
        return dict(value)  # Allow already indexed in-memory callers.
    if len(value) != 1 or not isinstance(value[singular], list):
        raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00019__EXPECTED_ARRAY, f'{path}', f'{singular}'))
    result = {}
    for index, item in enumerate(value[singular]):
        location = f'{path}/{singular}[{index}]'
        if not isinstance(item, Mapping) or not isinstance(item.get(field), str) or not item[field]:
            raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00026__MISSING, f'{location}', f'{field}'))
        if item[field] in result:
            raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00027__DUPLICATE, f'{location}', f'{field}', f'{item[field]!r}'))
        result[item[field]] = {k: v for k, v in item.items() if k != field}
    return result


def _profile_roles(profile: Mapping[str, Any], collection: str, location: str) -> dict[str, str]:
    named = _catalog_entries(profile.get(collection, {}), 'Rule', 'StructuralRoleId', location+'/'+collection)
    roles = {}
    for kind, item in named.items():
        if isinstance(item, Mapping):
            if set(item) != {'Value'} or not isinstance(item['Value'], str):
                raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00033__EXPECTED_STRING_VALUE, f'{location}', f'{collection}', f'{kind}'))
            roles[kind] = item['Value']
        elif isinstance(item, str):
            roles[kind] = item
        else:
            raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00034__INVALID_VALUE, f'{location}', f'{collection}', f'{kind}'))
    return roles

def resolve_catalog_codegen_naming_profile(source_catalog: AIiNameConventionCatalog,
                                           common_catalog: AIiNameConventionCatalog,
                                           defs_catalog: AIiNameConventionCatalog,
                                           common_id: str, defs_id: str) -> AIcdCodegenNamingProfile:
    """Select naming conventions from three independently resolved catalogs."""
    content = common_catalog.get_content(AInNamingCatalogContentResolutionKind.RESOLVED_CATALOG)
    convention = next((item for item in content.getCommonCodegenNameConventions().getNameConventions().getNameConventionList()
                       if item.getName() == common_id), None)
    if convention is None:
        raise ValueError(f'Unknown common naming convention: {common_id}')
    common = {role: common_catalog.find_name_composition_id_for_structural_role(common_id, role) for role in COMMON_ROLES
              if common_catalog.has_structural_role(common_id, role)}
    defs = {role: defs_catalog.find_name_composition_id_for_structural_role(defs_id, role) for role in DEFS_ROLES
            if defs_catalog.has_structural_role(defs_id, role)}
    metadata = {rule.getStructuralRoleId().code(): rule.getValue()
                for rule in convention.getSchemaMetadataNaming().getRuleList()
                if rule.getValue()} if convention.getSchemaMetadataNaming() is not None else {}
    for suffix in ('url', 'identifier', 'version'):
        if metadata.get('data_source_schema_' + suffix) and not metadata.get('schema_source_schema_' + suffix):
            raise ValueError(f'Data-source schema metadata requires source schema metadata: {suffix}')
    if not {'standard_getter', 'standard_setter', 'list_getter'} <= common.keys():
        raise ValueError('Required common codegen naming roles are missing')
    start = convention.getIndexesStartingFrom()
    start = 1 if start is None else start
    if isinstance(start, bool) or not isinstance(start, int) or start < 0:
        raise ValueError('IndexesStartingFrom must be a non-negative integer')
    return AIcdCodegenNamingProfile(common_id, common, defs, {}, metadata, start, {},
                                    source_catalog, defs_id, common_catalog, defs_catalog)


def resolve_codegen_naming_profiles(common_doc: Mapping, common_id: str,
                                    defs_doc: Mapping | None = None, defs_id: str | None = None,
                                    sdo_doc: Mapping | None = None, sdo_id: str | None = None
                                    ) -> AIcdCodegenNamingProfile:
    """Resolve named, typed configuration profiles and validate their cross-references.

    Validation is deliberately repeated at runtime for XMLDEFS and for callers that
    construct configuration dictionaries without first validating their JSON Schema.
    """
    documents = [('common', common_doc, common_id)]
    if defs_doc is not None:
        documents.append(('defs', defs_doc, defs_id))
    if sdo_doc is not None:
        documents.append(('sdo', sdo_doc, sdo_id))
    roles: dict[str, Mapping[str, str]] = {}
    metadata: Mapping[str, str] = {}
    compositions: dict[str, Mapping] = {}
    starting_from = 1
    for domain, doc, profile_id in documents:
        profiles = _catalog_entries(doc[ROOTS[domain]]['NameConventions'], 'NameConvention', 'name', domain+'/NameConventions')
        if not profile_id or profile_id not in profiles:
            raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00028__MISSING_NAMING_PROFILE, f'{domain}', f'{profile_id!r}'))
        profile = profiles[profile_id]
        if domain != 'common' and profile.get('CommonNamingConvention') != common_id:
            raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00029__MUST_REFERENCE_EXISTING_COMMON_PROFILE, f'{domain}', f'{common_id!r}'))
        mapping = _profile_roles(profile, 'StructureNaming', domain+'/'+profile_id)
        if not isinstance(mapping, dict) or set(mapping) - DOMAINS[domain]:
            raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00030__UNKNOWN_OR_FOREIGN_NAMING_ROLES, f'{domain}', f'{set(mapping) - DOMAINS[domain]}'))
        if any(not isinstance(value, str) or not value for value in mapping.values()):
            raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00031__EMPTY_NAMING_COMPOSITION_IDENTIFIER, f'{domain}'))
        if domain == 'common':
            if not {'standard_getter', 'standard_setter', 'list_getter'} <= set(mapping):
                raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00035__COMMON_GETTER_SETTER_AND_LIST_GETTER_ROLES_ARE_REQUIRED))
            source_meta = _profile_roles(profile, 'SchemaMetadataNaming', domain+'/'+profile_id)
            if set(source_meta) - METADATA_ROLES:
                raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00036__UNKNOWN_SCHEMA_METADATA_ROLE))
            for suffix in ('url', 'identifier', 'version'):
                if source_meta.get('data_source_schema_' + suffix) and not source_meta.get('schema_source_schema_' + suffix):
                    raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00046__CONFIGURED_DATA_SOURCE_SCHEMA_REQUIRES_SOURCE_METADATA_MAPPING, f'{suffix}'))
            metadata = MappingProxyType(dict(source_meta))
            starting_from = profile.get('IndexesStartingFrom', 1)
            if isinstance(starting_from, bool) or not isinstance(starting_from, int) or starting_from < 0:
                raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00037__INDEXESSTARTINGFROM_MUST_BE_A_NON_NEGATIVE_INTEGER))
        for name, composition in _catalog_entries(doc.get('NameCompositions', {}), 'NameComposition', 'NameCompositionId', domain+'/NameCompositions').items():
            if name in compositions and compositions[name] != composition:
                raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00038__CONFLICTING_COMPOSITION, f'{name!r}'))
            compositions[name] = composition
        roles[domain] = MappingProxyType(dict(mapping))
    return AIcdCodegenNamingProfile(common_id, roles['common'], roles.get('defs', MappingProxyType({})),
                                    roles.get('sdo', MappingProxyType({})), metadata,
                                    starting_from, MappingProxyType(compositions))


def with_external_sourcecode_conventions(
        profile: AIcdCodegenNamingProfile, source_document: Mapping[str, Any]
        ) -> AIcdCodegenNamingProfile:
    """Resolve selected source-code naming fragments from an external catalog.

    The Common/Defs/SDO profile identifies getter and setter compositions by name.
    Their definitions live in the shared source-code naming catalog, not in the
    codegen-specific profile. Importing that explicitly selected catalog gives
    every target a complete compositional naming context without hardcoded
    `get`/`set` prefixes or language-specific fallback paths.

    Historical `NameFragmentsSegmentReference` and the newer direct `Ref` shape
    are both resolved into the common `Ref` representation. Conflicting IDs are
    not silently overwritten. The original profile and source documents remain
    unchanged.
    """
    if not isinstance(profile, AIcdCodegenNamingProfile):
        raise TypeError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00020__EXPECTED_AN_EXPLICIT_RESOLVED_COMMON_NAMING_PROFILE))
    if not isinstance(source_document, Mapping):
        raise TypeError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00021__SOURCE_CODE_NAMING_CATALOG_MUST_BE_A_MAPPING))
    from dataclasses import replace
    compositions = dict(profile.name_compositions)
    for domain in ('NameFragments', 'NameCompositions'):
        group = _catalog_entries(source_document.get(domain, {}), 'NameFragment' if domain == 'NameFragments' else 'NameComposition', 'name' if domain == 'NameFragments' else 'NameCompositionId', domain)
        if not isinstance(group, Mapping):
            raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00032__INVALID_SOURCE_CODE_NAMING_CATALOG, f'{domain}'))
        for identifier, definition in group.items():
            if not isinstance(definition, Mapping) or not isinstance(definition.get('Segments'), list):
                raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00039__INVALID_SOURCE_CODE_COMPOSITION, f'{identifier!r}'))
            segments = []
            for segment in definition['Segments']:
                if not isinstance(segment, Mapping):
                    raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00047__INVALID_SOURCE_CODE_NAMING_SEGMENT_IN, f'{identifier!r}'))
                if 'NameFragmentsSegmentReference' in segment:
                    reference = segment['NameFragmentsSegmentReference']
                    if not isinstance(reference, Mapping) or not isinstance(reference.get('Ref'), str):
                        raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00050__INVALID_SOURCE_CODE_FRAGMENT_REFERENCE_IN, f'{identifier!r}'))
                    segments.append({'Ref': reference['Ref']})
                elif 'Ref' in segment:
                    segments.append({'Ref': segment['Ref']})
                elif 'NameFragmentsSegmentValue' in segment:
                    segments.append({'NameFragmentsSegmentValue': dict(segment['NameFragmentsSegmentValue'])})
                else:
                    raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00053__UNSUPPORTED_SOURCE_CODE_NAMING_SEGMENT_IN, f'{identifier!r}'))
            normalized = {'Segments': segments}
            if identifier in compositions and compositions[identifier] != normalized:
                raise ValueError(_catalog_text(AIsCommonCodegenDiagnosticIds.Error.E00040__CONFLICTING_SOURCE_CODE_COMPOSITION, f'{identifier!r}'))
            compositions[identifier] = normalized
    return replace(profile, name_compositions=MappingProxyType(compositions))
