"""Resolve Codegen diagnostics by generated IDs, using the shared catalog runtime."""
from functools import lru_cache

def catalog_level(aCategory):
    """Return the resource filename level for a canonical Codegen category."""
    return {"FTL": "fatal", "ERR": "error", "WRN": "warning", "INF": "info",
            "DBG": "debug", "TRC": "trace"}[aCategory.rsplit("-", 1)[1]]


@lru_cache(maxsize=18)
def _catalog(category):
    from eu.algites.lib.diagnostic.catalog.ais_diagnostic_catalog_loader import AIsDiagnosticCatalogLoader
    _, _, area_code, level_code = category.split('-')
    area = {'CMN': 'common', 'DEFS': 'defs', 'SDO': 'sdo'}[area_code]
    level = catalog_level(category)
    distributions = {
        'common': 'eu-algites-pub-tool-general-generators-code-common',
        'defs': 'eu-algites-pub-tool-general-generators-code-defscodegen-impl',
        'sdo': 'eu-algites-pub-tool-general-generators-code-sdocodegen-impl',
    }
    return AIsDiagnosticCatalogLoader.load_resource(distributions[area],
        f'eu.algites.tool.codegen.{area}.diagnostic', f'catalog-{level}.yml', category)

def resolve(aId, *aParameters):
    return _catalog(aId.rsplit('-', 1)[0]).create(aId, {
        f'p{i}': str(value) for i, value in enumerate(aParameters, 1)})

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
