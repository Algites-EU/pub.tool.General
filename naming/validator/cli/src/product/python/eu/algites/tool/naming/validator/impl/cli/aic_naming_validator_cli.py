from __future__ import annotations

import sys
from pathlib import Path
from eu.algites.lib.factory.cpdiscovery.ais_category_provider_discovery import AIsCategoryProviderDiscovery
from eu.algites.lib.factory.cpdiscovery.aix_category_provider_unavailable_exception import AIxCategoryProviderUnavailableException
from eu.algites.lib.factory.cpdiscovery.impl.standard.aic_category_provider_registry import AIcCategoryProviderRegistry
from eu.algites.lib.naming.convention.aii_name_convention_catalog_provider_factory import AIiNameConventionCatalogProviderFactory
from eu.algites.lib.naming.convention.aicd_name_convention_provider_resolution_context import AIcdNameConventionProviderResolutionContext



class AIcNamingValidatorCli:
    """Validates structural names directly against a YAML naming convention catalog."""

    @staticmethod
    def main(args: list[str] | None = None) -> int:
        """Validate a naming document against the selected naming conventions."""
        arguments = list(sys.argv[1:] if args is None else args)
        if len(arguments) != 4:
            raise SystemExit('Usage: <catalog.yml> <name-convention> <source-structure-kind> <name>')
        try:
            AIsCategoryProviderDiscovery.get_available_factory_metadata(AIiNameConventionCatalogProviderFactory)
        except AIxCategoryProviderUnavailableException:
            registry = AIcCategoryProviderRegistry()
            registry.register_entry_point_factories()
            AIsCategoryProviderDiscovery.set_registry(registry)
        factory = AIsCategoryProviderDiscovery.find_factory(
            AIiNameConventionCatalogProviderFactory, 'source-structure', ['standard'])
        if factory is None:
            raise AIxCategoryProviderUnavailableException('No standard source-structure naming provider')
        catalog = factory.create_instance('source-structure',
            AIcdNameConventionProviderResolutionContext(Path(arguments[0]).resolve().as_uri()))
        if catalog.is_name_matching_convention_for_structural_role(arguments[1], arguments[2], arguments[3]):
            return 0
        print(f'ERROR: Invalid name for {arguments[1]}/{arguments[2]}: {arguments[3]}', file=sys.stderr)
        return 2


if __name__ == '__main__':
    raise SystemExit(AIcNamingValidatorCli.main())
