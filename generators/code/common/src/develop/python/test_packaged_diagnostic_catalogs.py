import pytest
from eu.algites.tool.codegen.common.aic_common_diagnostic_catalog_provider_factory import AIcCommonDiagnosticCatalogProviderFactory


@pytest.mark.parametrize('aLevel', ['ERR', 'WRN', 'INF', 'DBG', 'TRC', 'FTL'])
def test_packaged_catalog(aLevel, caplog):
    locCategory = 'ALG-CDG-CMN-' + aLevel
    locCatalog = AIcCommonDiagnosticCatalogProviderFactory().create_instance(locCategory, None)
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
    ('ERR', 'ALG-CDG-CMN-ERR-00001', {'p1': 'sample'}, 'Unsupported technology: sample'),
    ('INF', 'ALG-CDG-CMN-INF-00001', {'p1': 'sample', 'p2': 'sample', 'p3': 'sample', 'p4': 'sample', 'p5': 'sample', 'p6': 'sample', 'p7': 'sample'}, 'sample sample artifact=sample technology=sample at=sample epochMillis=samplesample'),
    ('FTL', 'ALG-CDG-CMN-FTL-00001', {}, 'Validation hint must not be blank'),
])
def test_known_definition_is_loaded_and_rendered(aLevel, aId, aParameters, aMessage):
    locCatalog = AIcCommonDiagnosticCatalogProviderFactory().create_instance('ALG-CDG-CMN-' + aLevel, None)
    assert locCatalog.getDefinition(aId) is not None
    locOccurrence = locCatalog.create(aId, aParameters)
    assert locOccurrence.definitionId == aId
    assert locOccurrence.message == aMessage
