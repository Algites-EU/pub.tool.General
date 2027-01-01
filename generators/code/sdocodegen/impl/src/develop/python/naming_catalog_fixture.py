"""Test-only access to a specific CPDiscovery naming provider."""


def naming_catalog(category, source=None, provider="algites"):
    """Resolve the selected test catalog through CPDiscovery."""
    from eu.algites.lib.factory.cpdiscovery.ais_category_provider_discovery import AIsCategoryProviderDiscovery
    from eu.algites.lib.factory.cpdiscovery.aix_category_provider_unavailable_exception import AIxCategoryProviderUnavailableException
    from eu.algites.lib.factory.cpdiscovery.impl.standard.aic_category_provider_registry import AIcCategoryProviderRegistry
    from eu.algites.lib.naming.convention.aii_name_convention_catalog_provider_factory import AIiNameConventionCatalogProviderFactory
    from eu.algites.lib.naming.convention.aicd_name_convention_provider_resolution_context import AIcdNameConventionProviderResolutionContext

    try:
        AIsCategoryProviderDiscovery.get_available_factory_metadata(AIiNameConventionCatalogProviderFactory)
    except AIxCategoryProviderUnavailableException:
        registry = AIcCategoryProviderRegistry()
        registry.register_entry_point_factories()
        AIsCategoryProviderDiscovery.set_registry(registry)
    factory = AIsCategoryProviderDiscovery.find_factory(AIiNameConventionCatalogProviderFactory, category, [provider])
    assert factory is not None, f"Missing naming provider {provider}/{category}"
    context = None if source is None else AIcdNameConventionProviderResolutionContext(source.resolve().as_uri())
    return factory.create_instance(category, context)
