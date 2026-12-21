import pytest
from eu.algites.tool.codegen.defs.impl.standard.aic_defs_diagnostic_catalog_provider_factory import AIcDefsDiagnosticCatalogProviderFactory


@pytest.mark.parametrize('aLevel', ['ERR', 'WRN', 'INF', 'DBG', 'TRC', 'FTL'])
def test_packaged_catalog(aLevel, caplog):
    locCategory = 'ALG-CDG-DEFS-' + aLevel
    locCatalog = AIcDefsDiagnosticCatalogProviderFactory().create_instance(locCategory, None)
    assert not [locRecord for locRecord in caplog.records
                if locRecord.name == 'eu.algites.lib.diagnostic.catalog.ais_diagnostic_catalog_loader'
                and locRecord.levelno >= 30]
    locParameters = {'example': 'value'}
    assert locCatalog.getDefinition('not-defined') is None
    locFallback = locCatalog.create('not-defined', locParameters)
    assert locFallback.catalogId == locCategory
    assert locFallback.definitionId == 'not-defined'
    assert locFallback.parameters == locParameters
    assert locFallback.message == (
        f'*** catalog {locCategory} does not contain the diagnostic item definition for code not-defined ***')
    assert locFallback.hint is None
    assert locFallback.documentationUrl is None


@pytest.mark.parametrize('aLevel,aId,aParameters,aMessage', [
    ('ERR', 'ALG-CDG-DEFS-ERR-00001', {'p1': 'sample'}, 'sample: oversized class-file metadata'),
    ('WRN', 'ALG-CDG-DEFS-WRN-00001', {'p1': 'sample', 'p2': 'sample', 'p3': 'sample'}, 'Validation-only indexed map constraints are not enforced by generated DataObjects at samplesample: sample'),
    ('FTL', 'ALG-CDG-DEFS-FTL-00001', {'p1': 'sample'}, 'Missing packaged Codegen defaults: sample'),
])
def test_known_definition_is_loaded_and_rendered(aLevel, aId, aParameters, aMessage):
    locCatalog = AIcDefsDiagnosticCatalogProviderFactory().create_instance('ALG-CDG-DEFS-' + aLevel, None)
    assert locCatalog.getDefinition(aId) is not None
    locOccurrence = locCatalog.create(aId, aParameters)
    assert locOccurrence.definitionId == aId
    assert locOccurrence.message == aMessage
