import pytest
from eu.algites.tool.codegen.profile.standardpostfix.aic_standard_postfix_codegen_name_convention_catalog_provider_factory import AIcStandardPostfixCodegenNameConventionCatalogProviderFactory
from eu.algites.lib.factory.cpdiscovery.impl.standard.aic_category_provider_registry import AIcCategoryProviderRegistry
from eu.algites.lib.naming.convention.aii_name_convention_catalog_provider_factory import AIiNameConventionCatalogProviderFactory


@pytest.mark.parametrize('category', ['java:defscodegen', 'python:defscodegen', 'java:sdocodegen', 'python:sdocodegen'])
def test_discovered_catalog(category):
    registry = AIcCategoryProviderRegistry()
    registry.register_factories('profile', (AIcStandardPostfixCodegenNameConventionCatalogProviderFactory(),))
    catalog = registry.get_instance(AIiNameConventionCatalogProviderFactory, category, None, 'standardpostfix')
    assert catalog is registry.get_instance(AIiNameConventionCatalogProviderFactory, category, None, 'standardpostfix')
    assert catalog.convert_variable_value_between_variable_conventions('CustomerAddress', 'upper_camel_case_1', 'all_lower_1') == 'customeraddress'
    language, generator = category.split(':')
    assert f'standardpostfix-{language}-{generator}-standard_1' in catalog.get_name_convention_ids()
