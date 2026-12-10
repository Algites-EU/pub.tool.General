import pytest
from eu.algites.tool.codegen.defs.impl.standard.aic_defs_diagnostic_catalog_provider_factory import AIcDefsDiagnosticCatalogProviderFactory

@pytest.mark.parametrize('level', ['error', 'warning', 'info', 'debug', 'trace'])
def test_packaged_catalog(level):
    catalog = AIcDefsDiagnosticCatalogProviderFactory().create_instance('algites-codegen-defs-' + level, None)
    with pytest.raises(ValueError, match='Unknown diagnostic information definition'):
        catalog.create('not-defined', {})
