"""Common validation collector and policy regression tests."""
import pytest


def test_codegen_batch_reports_multiple_sources_without_writing(tmp_path):
    from eu.algites.tool.codegen.common.validation_batch import (
        AIcCodegenValidationBatch, AIxCodegenBatchValidationException,
    )
    from eu.algites.tool.codegen.common.aix_codegen_validation_exception import AIxCodegenValidationException
    from eu.algites.tool.codegen.common.diagnostics import report_exception
    import io
    batch = AIcCodegenValidationBatch(False)
    batch.add(AIxCodegenValidationException('first', 'fix first'), source='one.json')
    batch.add(AIxCodegenValidationException('second', 'fix second'), source='two.xsd')
    with pytest.raises(AIxCodegenBatchValidationException) as capture:
        batch.finish()
    output = io.StringIO()
    assert report_exception(capture.value, generator='Defs Codegen', stream=output)
    assert '2 issue(s)' in output.getvalue()
    assert 'one.json' in output.getvalue()
    assert 'two.xsd' in output.getvalue()



def test_validation_policy_defaults_to_exhaustive_and_first_file_mode_waits_for_all_issues(monkeypatch):
    """An optimized run reports every recorded issue in the first invalid file."""
    from eu.algites.tool.codegen.common.validation_batch import (
        AIcCodegenValidationBatch, AIxCodegenBatchValidationException, selected_policy)
    from eu.algites.tool.codegen.common.aix_codegen_validation_exception import AIxCodegenValidationException

    monkeypatch.delenv('MODUSTRO_CODEGEN_VALIDATE_ONE_INPUT_AT_A_TIME_ONLY', raising=False)
    assert selected_policy([]) is False
    collector = AIcCodegenValidationBatch(True)
    collector.add(AIxCodegenValidationException('invalid attribute A', 'correct A'),
                  source='first.xsd', location='/a')
    collector.add(AIxCodegenValidationException('invalid attribute B', 'correct B'),
                  source='first.xsd', location='/b')
    with pytest.raises(AIxCodegenBatchValidationException) as capture:
        collector.finish_input('first.xsd')
    assert [(item.source, item.location) for item in capture.value.errors] == [
        ('first.xsd', '/a'), ('first.xsd', '/b')]

