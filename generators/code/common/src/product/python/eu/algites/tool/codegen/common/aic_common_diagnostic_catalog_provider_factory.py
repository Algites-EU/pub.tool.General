"""Catalog provider for common code generation diagnostics."""
from eu.algites.lib.factory.cpdiscovery.category_provider_factory import category_provider_factory
from eu.algites.lib.factory.cpdiscovery.aii_category_provider_resolution_context import AIiCategoryProviderResolutionContext
from eu.algites.lib.diagnostic.catalog.aii_diagnostic_catalog_provider_factory import AIiDiagnosticCatalogProviderFactory
from eu.algites.lib.diagnostic.catalog.aii_diagnostic_catalog import AIiDiagnosticCatalog
from eu.algites.lib.diagnostic.catalog.ais_diagnostic_catalog_loader import AIsDiagnosticCatalogLoader

_CATEGORIES = ('algites-codegen-common-error', 'algites-codegen-common-warning', 'algites-codegen-common-info', 'algites-codegen-common-debug', 'algites-codegen-common-trace')

@category_provider_factory(provider_id='algites-default', categories=_CATEGORIES)
class AIcCommonDiagnosticCatalogProviderFactory(AIiDiagnosticCatalogProviderFactory):
    def get_implementation_interface_type(self):
        return AIiDiagnosticCatalog

    def get_context_interface_type(self):
        return AIiCategoryProviderResolutionContext

    def create_instance(self, aCategory, aContext):
        if aCategory not in _CATEGORIES:
            raise ValueError('Unsupported diagnostic catalog category: ' + str(aCategory))
        return AIsDiagnosticCatalogLoader.load_resource('eu-algites-pub-tool-general-generators-code-common', 'eu.algites.tool.codegen.common.diagnostic',
            'catalog-' + aCategory.rsplit('-', 1)[1] + '.yml', aCategory)
