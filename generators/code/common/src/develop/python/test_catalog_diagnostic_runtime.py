"""Regression tests for catalog-backed Codegen diagnostics."""
from eu.algites.tool.codegen.common.ais_common_codegen_diagnostic_ids import AIsCommonCodegenDiagnosticIds
from eu.algites.tool.codegen.common.catalog_diagnostics import resolve, catalog_validation
from eu.algites.tool.codegen.common.validation_batch import AIcCodegenValidationBatch
from eu.algites.tool.codegen.common.diagnostics import format_diagnostic


def test_catalog_diagnostic_id_and_hint():
    identifier = AIsCommonCodegenDiagnosticIds.Error.E00054__EXPECTS_TRUE_OR_FALSE_RECEIVED
    occurrence = resolve(identifier, '--example', 'bad')
    assert '--example' in occurrence.message
    assert 'bad' in occurrence.message
    assert occurrence.hint
    error = catalog_validation(identifier, ('--example', 'bad'))
    batch = AIcCodegenValidationBatch()
    batch.add(error, source='input.json')
    assert batch.diagnostics[0].definition_id == identifier
    assert identifier in format_diagnostic(batch.errors[0])


def test_fatal_aborts_batch_and_reports_traceback():
    from io import StringIO
    from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_fatal
    from eu.algites.tool.codegen.common.aix_codegen_fatal_exception import AIxCodegenFatalException
    from eu.algites.tool.codegen.common.diagnostics import report_exception

    identifier = AIsCommonCodegenDiagnosticIds.Fatal.F00001__VALIDATION_HINT_MUST_NOT_BE_BLANK
    assert identifier == 'ALG-CDG-CMN-FTL-00001'
    batch = AIcCodegenValidationBatch()
    try:
        try:
            raise RuntimeError('original cause')
        except RuntimeError as cause:
            raise catalog_fatal(identifier, ()) from cause
    except AIxCodegenFatalException as error:
        assert error.definition_id == identifier
        assert error.hint
        try:
            batch.add(error)
        except AIxCodegenFatalException as propagated:
            assert propagated is error
        else:
            raise AssertionError('FATAL was aggregated')
        assert not batch.errors
        output = StringIO()
        assert report_exception(error, stream=output)
        assert 'FATAL' in output.getvalue()
        assert 'Traceback' in output.getvalue()
        assert 'original cause' in output.getvalue()
        assert identifier in output.getvalue()
