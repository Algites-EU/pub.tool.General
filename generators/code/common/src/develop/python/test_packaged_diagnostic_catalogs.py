import pytest
from eu.algites.tool.codegen.common.aic_common_diagnostic_catalog_provider_factory import AIcCommonDiagnosticCatalogProviderFactory

@pytest.mark.parametrize('level', ['ERR', 'WRN', 'INF', 'DBG', 'TRC', 'FTL'])
def test_packaged_catalog(level):
    catalog = AIcCommonDiagnosticCatalogProviderFactory().create_instance('ALG-CDG-CMN-' + level, None)
    with pytest.raises(ValueError, match='Unknown diagnostic information definition'):
        catalog.create('not-defined', {})
