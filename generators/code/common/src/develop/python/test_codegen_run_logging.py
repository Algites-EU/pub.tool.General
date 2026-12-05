"""Native run log regression tests."""
import re
from eu.algites.tool.codegen.common.run_logging import generation_log


def test_python_logger_reports_begin_end_and_duration(tmp_path, capsys):
    """Time reports must also be emitted when a direct invocation fails."""
    try:
        with generation_log('Defs Codegen', 'python', tmp_path, tmp_path/'intf'):
            raise ValueError('example validation failure')
    except ValueError:
        pass
    lines = capsys.readouterr().out.splitlines()
    assert len(lines) == 2
    assert 'Defs Codegen START artifact=intf technology=python' in lines[0]
    assert 'Defs Codegen END artifact=intf technology=python' in lines[1]
    assert re.search(r'at=\d{4}-\d\d-\d\dT\d\d:', lines[0])
    assert re.search(r'epochMillis=\d{13}', lines[0])
    assert re.search(r'durationMs=\d+ durationSec=\d+\.\d{3}', lines[1])



def test_python_logger_artifact_root_is_not_blank(tmp_path, capsys):
    """Artifact-local CLI invocations still report a repository-relative label."""
    repository = tmp_path / 'pub.lib.General'
    repository.mkdir()
    (repository / 'modustro-source-repository.yml').write_text('SourceRepository: {}\n', encoding='utf-8')
    artifact = repository / 'naming' / 'convention' / 'intf'
    artifact.mkdir(parents=True)
    with generation_log('SDO Codegen', 'python', artifact, artifact):
        pass
    assert 'artifact=naming/convention/intf technology=python' in capsys.readouterr().out

