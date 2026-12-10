import pytest
from eu.algites.tool.codegen.sdo.impl.standard.aic_sdo_diagnostic_catalog_provider_factory import AIcSdoDiagnosticCatalogProviderFactory

@pytest.mark.parametrize('level', ['error', 'warning', 'info', 'debug', 'trace'])
def test_packaged_catalog(level):
    catalog = AIcSdoDiagnosticCatalogProviderFactory().create_instance('algites-codegen-sdo-' + level, None)
    with pytest.raises(ValueError, match='Unknown diagnostic information definition'):
        catalog.create('not-defined', {})
