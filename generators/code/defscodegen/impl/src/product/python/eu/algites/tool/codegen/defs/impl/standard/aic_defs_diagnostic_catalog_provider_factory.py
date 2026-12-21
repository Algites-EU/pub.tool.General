"""Catalog provider for defs code generation diagnostics."""
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_level
from eu.algites.lib.factory.cpdiscovery.category_provider_factory import category_provider_factory
from eu.algites.lib.factory.cpdiscovery.aii_category_provider_resolution_context import AIiCategoryProviderResolutionContext
from eu.algites.lib.diagnostic.catalog.aii_diagnostic_catalog_provider_factory import AIiDiagnosticCatalogProviderFactory
from eu.algites.lib.diagnostic.catalog.aii_diagnostic_catalog import AIiDiagnosticCatalog
from eu.algites.lib.diagnostic.catalog.ais_diagnostic_catalog_loader import AIsDiagnosticCatalogLoader

_CATEGORIES = ('ALG-CDG-DEFS-ERR', 'ALG-CDG-DEFS-WRN', 'ALG-CDG-DEFS-INF', 'ALG-CDG-DEFS-DBG', 'ALG-CDG-DEFS-TRC', 'ALG-CDG-DEFS-FTL')

@category_provider_factory(provider_id='algites-default', categories=_CATEGORIES)
class AIcDefsDiagnosticCatalogProviderFactory(AIiDiagnosticCatalogProviderFactory):
    def get_implementation_interface_type(self) -> type[AIiDiagnosticCatalog]:
        return AIiDiagnosticCatalog

    def get_context_interface_type(self) -> type[AIiCategoryProviderResolutionContext]:
        return AIiCategoryProviderResolutionContext

    def create_instance(self, category: str, context: AIiCategoryProviderResolutionContext) -> AIiDiagnosticCatalog:
        if category not in _CATEGORIES:
            raise ValueError('Unsupported diagnostic catalog category: ' + str(category))
        return AIsDiagnosticCatalogLoader.load_resource('eu-algites-pub-tool-general-generators-code-defscodegen-impl', 'eu.algites.tool.codegen.defs.diagnostic',
            'catalog-' + catalog_level(category) + '.yml', category)
