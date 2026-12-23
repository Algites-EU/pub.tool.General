"""Verify effective codegen naming without overriding the provider's shared catalog."""
from eu.algites.lib.factory.cpdiscovery.ais_category_provider_discovery import AIsCategoryProviderDiscovery
from eu.algites.lib.factory.cpdiscovery.impl.standard.aic_category_provider_registry import AIcCategoryProviderRegistry
from eu.algites.lib.naming.convention.aicd_single_name_component_value import AIcdSingleNameComponentValue
from eu.algites.lib.naming.convention.profile.algites.aic_algites_name_convention_catalog_provider_factory import AIcAlgitesNameConventionCatalogProviderFactory
from eu.algites.tool.codegen.profile.algites.aic_algites_codegen_name_convention_catalog_provider_factory import AIcAlgitesCodegenNameConventionCatalogProviderFactory
from eu.algites.tool.codegen.common.naming_catalog_resolver import resolve_naming_catalog
from eu.algites.tool.codegen.common.naming_profiles import resolve_catalog_codegen_naming_profile


def test_discovered_codegen_naming_override(monkeypatch, tmp_path):
    registry = AIcCategoryProviderRegistry()
    registry.register_factories('test', (AIcAlgitesCodegenNameConventionCatalogProviderFactory(),
                                         AIcAlgitesNameConventionCatalogProviderFactory()))
    monkeypatch.setattr(AIsCategoryProviderDiscovery, '_registry', registry)
    for category in ('xmldefs', 'jsondefs', 'yamldefs', 'java:sdocodegen', 'python:sdocodegen'):
        assert resolve_naming_catalog(category, [], tmp_path).get_name_convention_ids()
    for language in ('java', 'python'):
        category = language + ':defscodegen'
        common_id = f'algites-{language}-codegen-common_1'
        defs_id = f'algites-{language}-defscodegen-standard_1'
        type_id = f'algites-{language}-gen-intf-versioned-file-name_1'
        standard = resolve_naming_catalog(category, [], tmp_path)
        base = resolve_catalog_codegen_naming_profile(standard, common_id, defs_id)
        assert base.method_name('standard_getter', 'street_name') == 'getStreetName'
        assert base.method_name('non_string_enum_item', '1.25') == 'Value125'
        assert base.output_name(type_id, 'type_name', type_id, 'Person',
                                version=AIcdSingleNameComponentValue('1')) == 'AIigPerson_1'
        getter = standard.composition_reference(common_id, 'standard_getter')
        override = tmp_path / f'{language}.yml'
        override.write_text(f'''NameCompositions:
  {getter}:
    Segments:
      - {{Kind: constant_string, Value: read}}
      - {{Kind: variable, Name: identifier, Convention: upper_camel_case_1}}
''')
        result = resolve_naming_catalog(category, [str(override)], tmp_path)
        effective = resolve_catalog_codegen_naming_profile(result, common_id, defs_id)
        assert effective.method_name('standard_getter', 'street_name') == 'readStreetName'
        assert base.method_name('standard_getter', 'street_name') == 'getStreetName'
        assert resolve_naming_catalog(category, [], tmp_path) is standard
