"""Resolve Codegen diagnostics by generated IDs, using the shared catalog runtime."""
from eu.algites.lib.factory.cpdiscovery.ais_category_provider_discovery import AIsCategoryProviderDiscovery
from eu.algites.lib.factory.cpdiscovery.aia_category_provider_factory_definition import AIaCategoryProviderFactoryDefinition
from eu.algites.lib.factory.cpdiscovery.aix_category_provider_unavailable_exception import AIxCategoryProviderUnavailableException
from eu.algites.lib.factory.cpdiscovery.impl.standard.aic_category_provider_registry import AIcCategoryProviderRegistry
from eu.algites.lib.diagnostic.catalog.aii_diagnostic_catalog_provider_factory import AIiDiagnosticCatalogProviderFactory


def _catalog(category):
    try:
        AIsCategoryProviderDiscovery.get_available_factory_metadata(AIiDiagnosticCatalogProviderFactory)
    except AIxCategoryProviderUnavailableException:
        registry = AIcCategoryProviderRegistry()
        registry.register_entry_point_factories()
        AIsCategoryProviderDiscovery.set_registry(registry)
    return AIsCategoryProviderDiscovery.get_instance(
        AIaCategoryProviderFactoryDefinition(AIiDiagnosticCatalogProviderFactory, category, ''),
        AIiDiagnosticCatalogProviderFactory, category)

def resolve(aId, *aParameters):
    return _catalog(aId.rsplit('-', 1)[0]).create(aId, {
        f'p{i}': str(value) for i, value in enumerate(aParameters, 1)})

def catalog_trace(aId, *aParameters):
    from eu.algites.lib.diagnostic.ain_diagnostic_severity import AInDiagnosticSeverity
    import sys
    if AInDiagnosticSeverity.TRACE.is_log_enabled():
        print(catalog_text(aId, *aParameters), file=sys.stderr, flush=True)


def catalog_text(aId, *aParameters):
    locDiagnostic = resolve(aId, *aParameters)
    return ('' if '-INF-' in aId else '[' + aId + '] ') + locDiagnostic.message + (' Hint: ' + locDiagnostic.hint if locDiagnostic.hint else '')

def catalog_validation(aId, aParameters, **aContext):
    if "-FTL-" in aId:
        raise catalog_fatal(aId, aParameters, **aContext)
    from .aix_codegen_validation_exception import AIxCodegenValidationException
    locDiagnostic = resolve(aId, *aParameters)
    locError = AIxCodegenValidationException(locDiagnostic.message, locDiagnostic.hint, **aContext)
    locError.definition_id = aId
    return locError

def catalog_fatal(aId, aParameters, **aContext):
    """Create an immediate failure from a FATAL definition, never a validation error."""
    from .aix_codegen_fatal_exception import AIxCodegenFatalException
    locDiagnostic = resolve(aId, *aParameters)
    return AIxCodegenFatalException(locDiagnostic.message, locDiagnostic.hint,
                                   definition_id=aId, **aContext)
