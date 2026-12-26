"""Catalog provider for sdo code generation diagnostics."""
from eu.algites.lib.diagnostic.ain_diagnostic_severity import AInDiagnosticSeverity
from eu.algites.lib.factory.cpdiscovery.category_provider_factory import category_provider_factory
from eu.algites.lib.factory.cpdiscovery.aii_category_provider_resolution_context import AIiCategoryProviderResolutionContext
from eu.algites.lib.diagnostic.catalog.aii_diagnostic_catalog_provider_factory import AIiDiagnosticCatalogProviderFactory
from eu.algites.lib.diagnostic.catalog.aii_diagnostic_catalog import AIiDiagnosticCatalog
from eu.algites.lib.diagnostic.catalog.ais_diagnostic_catalog_loader import AIsDiagnosticCatalogLoader

_CATEGORIES = ("ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.code, "ALG-CDG-SDO-" + AInDiagnosticSeverity.WARNING.code, "ALG-CDG-SDO-" + AInDiagnosticSeverity.INFO.code, "ALG-CDG-SDO-" + AInDiagnosticSeverity.DEBUG.code, "ALG-CDG-SDO-" + AInDiagnosticSeverity.TRACE.code, "ALG-CDG-SDO-" + AInDiagnosticSeverity.FATAL.code)

@category_provider_factory(provider_id='algites-default', categories=_CATEGORIES)
class AIcSdoDiagnosticCatalogProviderFactory(AIiDiagnosticCatalogProviderFactory):
    def get_implementation_interface_type(self) -> type[AIiDiagnosticCatalog]:
        return AIiDiagnosticCatalog

    def get_context_interface_type(self) -> type[AIiCategoryProviderResolutionContext]:
        return AIiCategoryProviderResolutionContext

    def create_instance(self, category: str, context: AIiCategoryProviderResolutionContext) -> AIiDiagnosticCatalog:
        if category not in _CATEGORIES:
            raise ValueError('Unsupported diagnostic catalog category: ' + str(category))
        return AIsDiagnosticCatalogLoader.load_resource('eu-algites-pub-tool-general-generators-code-sdocodegen-impl', 'eu.algites.tool.codegen.sdo.diagnostic',
            'catalog-' + AInDiagnosticSeverity.from_code(category.rsplit('-', 1)[1]).default_catalog_file_name_postfix + '.yml', category)
