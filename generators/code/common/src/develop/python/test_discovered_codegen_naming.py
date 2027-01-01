"""Verify effective codegen naming without overriding the provider's shared catalog."""
from eu.algites.lib.factory.cpdiscovery.ais_category_provider_discovery import AIsCategoryProviderDiscovery
from eu.algites.lib.factory.cpdiscovery.impl.standard.aic_category_provider_registry import AIcCategoryProviderRegistry
from eu.algites.lib.data.smartdataobject.impl.common.aic_field_default_scalar_value_factory import AIcFieldDefaultScalarValueFactory
from eu.algites.lib.naming.convention.aicd_single_name_component_value import AIcdSingleNameComponentValue
from eu.algites.lib.naming.convention.profile.algites.aic_algites_name_convention_catalog_provider_factory import AIcAlgitesNameConventionCatalogProviderFactory
from eu.algites.tool.codegen.profile.algites.aic_algites_codegen_name_convention_catalog_provider_factory import AIcAlgitesCodegenNameConventionCatalogProviderFactory
from eu.algites.tool.codegen.common.naming_catalog_resolver import resolve_naming_catalog
from eu.algites.tool.codegen.common.naming_profiles import resolve_catalog_codegen_naming_profile


def test_discovered_codegen_naming_override(monkeypatch, tmp_path):
    registry = AIcCategoryProviderRegistry()
    registry.register_factories('defaults', (AIcFieldDefaultScalarValueFactory(),))
    registry.register_factories('test', (AIcAlgitesCodegenNameConventionCatalogProviderFactory(),
                                         AIcAlgitesNameConventionCatalogProviderFactory()))
    monkeypatch.setattr(AIsCategoryProviderDiscovery, '_registry', registry)
    for category in ('xmldefs', 'jsondefs', 'yamldefs', 'java:sdocodegen', 'python:sdocodegen'):
        assert resolve_naming_catalog(category, [], tmp_path).get_name_convention_ids()
    for language in ('java', 'python'):
        category = language + ':commoncodegen'
        common_id = f'algites-{language}-codegen-common_1'
        defs_id = f'algites-{language}-defscodegen-standard_1'
        type_id = f'algites-{language}-gen-intf-versioned-file-name_1'
        standard = resolve_naming_catalog(category, [], tmp_path)
        source = resolve_naming_catalog(language, [], tmp_path)
        defs = resolve_naming_catalog(language + ':defscodegen', [], tmp_path)
        base = resolve_catalog_codegen_naming_profile(source, standard, defs, common_id, defs_id)
        assert base.schema_metadata['schema_source_schema_url'] == '$id'
        assert base.schema_metadata['data_source_schema_url'] == '$schema'
        assert base.method_name('standard_getter', 'street_name') == 'getStreetName'
        assert base.method_name('non_string_enum_item', '1.25') == 'Value125'
        assert base.output_name(type_id, 'type_name', type_id, 'Person',
                                version=AIcdSingleNameComponentValue('1')) == 'AIigPerson_1'
        getter = standard.find_name_composition_id_for_structural_role(common_id, 'standard_getter')
        override = tmp_path / f'{language}.yml'
        override.write_text(f'''NameCompositions:
  NameComposition:
    - NameCompositionId: {getter}
      Segments:
        - NameFragmentsSegmentValue:
            Kind: constant_string
            Content: {{Value: read}}
        - NameFragmentsSegmentValue:
            Kind: variable
            Content: {{NameConvention: {{Name: identifier, Convention: upper_camel_case_1}}}}
''')
        result = resolve_naming_catalog(category, [str(override)], tmp_path)
        effective = resolve_catalog_codegen_naming_profile(source, result, defs, common_id, defs_id)
        assert effective.method_name('standard_getter', 'street_name') == 'readStreetName'
        assert base.method_name('standard_getter', 'street_name') == 'getStreetName'
        assert resolve_naming_catalog(category, [], tmp_path) is not standard
        assert common_id not in defs.get_name_convention_ids()
        assert defs_id not in standard.get_name_convention_ids()
