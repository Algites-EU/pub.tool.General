"""Resolve Codegen naming providers and invocation-local overrides."""
from importlib.metadata import distributions
from pathlib import Path
import sys
from collections.abc import Sequence

from eu.algites.lib.factory.cpdiscovery.ais_category_provider_discovery import AIsCategoryProviderDiscovery
from eu.algites.lib.factory.cpdiscovery.aix_category_provider_unavailable_exception import AIxCategoryProviderUnavailableException
from eu.algites.lib.factory.cpdiscovery.impl.standard.aic_category_provider_registry import AIcCategoryProviderRegistry
from eu.algites.lib.naming.convention.aii_name_convention_catalog_provider_factory import AIiNameConventionCatalogProviderFactory
from eu.algites.lib.naming.convention.impl.standard.aic_custom_name_convention_catalog import AIcCustomNameConventionCatalog
from eu.algites.lib.naming.convention.aii_name_convention_catalog import AIiNameConventionCatalog
from eu.algites.lib.naming.convention.impl.standard.aic_name_convention_catalog import AIcNameConventionCatalog


def _resource_urls(name: str) -> list[str]:
    roots = ('eu/algites/lib/naming/convention/sourcecode', 'eu/algites/lib/naming/convention',
             'eu/algites/tool/codegen')
    matches = []
    for entry in sys.path:
        for root in roots:
            candidate = Path(entry or '.').joinpath(root, name)
            if candidate.is_file():
                matches.append(candidate.resolve().as_uri())
    for distribution in distributions():
        for item in distribution.files or ():
            if any(str(item).endswith(f'{root}/{name}') for root in roots):
                candidate = Path(distribution.locate_file(item))
                if candidate.is_file():
                    matches.append(candidate.resolve().as_uri())
    if not matches:
        raise FileNotFoundError(name)
    return list(dict.fromkeys(matches))


def resolve_naming_catalog(category: str, sources: Sequence[str], base: Path) -> AIiNameConventionCatalog:
    """Use the configured default/sole provider and apply optional custom URL sources."""
    try:
        AIsCategoryProviderDiscovery.get_available_factory_metadata(AIiNameConventionCatalogProviderFactory)
    except AIxCategoryProviderUnavailableException:
        registry = AIcCategoryProviderRegistry()
        registry.register_entry_point_factories()
        AIsCategoryProviderDiscovery.set_registry(registry)
    factory = AIsCategoryProviderDiscovery.find_factory(AIiNameConventionCatalogProviderFactory, category)
    if factory is None:
        raise AIxCategoryProviderUnavailableException(f'No naming catalog provider for {category}')
    standard = factory.create_instance(category, None)
    urls = []
    for source in sources:
        if source.startswith(('classpath:', 'resource:')):
            urls.extend(_resource_urls(source.partition(':')[2]))
        elif source.startswith(('file:', 'http:', 'https:')):
            urls.append(source)
        else:
            urls.append((base / source).resolve().as_uri())
    effective = standard.create_new_catalog_by_apply_of(AIcCustomNameConventionCatalog(urls)) if urls else standard
    if not isinstance(effective, AIcNameConventionCatalog):
        raise TypeError('The selected catalog does not support Codegen catalog operations')
    return effective
