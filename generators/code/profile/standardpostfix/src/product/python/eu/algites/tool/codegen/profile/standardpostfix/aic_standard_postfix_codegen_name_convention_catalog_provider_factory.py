from threading import RLock
from eu.algites.lib.factory.cpdiscovery.category_provider_factory import category_provider_factory
from eu.algites.lib.factory.cpdiscovery.aii_category_provider_resolution_context import AIiCategoryProviderResolutionContext
from eu.algites.lib.naming.convention.aii_name_convention_catalog import AIiNameConventionCatalog
from eu.algites.lib.naming.convention.aii_name_convention_catalog_provider_factory import AIiNameConventionCatalogProviderFactory
from .aic_standard_postfix_codegen_name_convention_catalog import AIcStandardPostfixCodegenNameConventionCatalog


@category_provider_factory(provider_id='standardpostfix', categories=('java:defscodegen', 'python:defscodegen', 'java:sdocodegen', 'python:sdocodegen'))
class AIcStandardPostfixCodegenNameConventionCatalogProviderFactory(AIiNameConventionCatalogProviderFactory[AIiNameConventionCatalog, AIiCategoryProviderResolutionContext]):
    """Share successfully initialized catalogs independently of context."""

    def __init__(self):
        self._catalogs: dict[str, AIiNameConventionCatalog] = {}
        self._lock = RLock()

    def get_implementation_interface_type(self) -> type[AIiNameConventionCatalog]:
        return AIiNameConventionCatalog

    def get_context_interface_type(self) -> type[AIiCategoryProviderResolutionContext]:
        return AIiCategoryProviderResolutionContext

    def create_instance(self, category: str, context: AIiCategoryProviderResolutionContext) -> AIiNameConventionCatalog:
        if category not in ('java:defscodegen', 'python:defscodegen', 'java:sdocodegen', 'python:sdocodegen'):
            raise ValueError(category)
        with self._lock:
            if category not in self._catalogs:
                catalog = AIcStandardPostfixCodegenNameConventionCatalog(category)
                catalog.initialize_catalog()
                self._catalogs[category] = catalog
            return self._catalogs[category]
