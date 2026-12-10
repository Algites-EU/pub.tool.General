"""Repository-neutral snapshot selection, integrity and rollback."""
import importlib.util
from pathlib import Path
import pytest

spec = importlib.util.spec_from_file_location('snapshot_engine', Path(__file__).resolve().parents[1] / 'bootstrap/selfhosting.py')
engine = importlib.util.module_from_spec(spec)
spec.loader.exec_module(engine)


def artifact(repo, name, languages=('java', 'python')):
    owner = repo / name
    owner.mkdir()
    (owner / 'modustro-artifact.yml').touch()
    for language in languages:
        for suffix, value in (('.gen', 'fresh'), ('.gen.boot', 'old')):
            folder = owner / 'src/product' / (language + suffix)
            folder.mkdir(parents=True)
            (folder / 'arbitrary.source').write_text(value)
    return owner


def test_selection_and_refresh(tmp_path, monkeypatch):
    a = artifact(tmp_path, 'a')
    b = artifact(tmp_path, 'b')
    monkeypatch.setenv('MODUSTRO_BOOTSTRAP_SOURCE_PHASE', 'seed')
    assert engine.source_directories(a, 'arbitrary', 'java', tmp_path)[-1].endswith('.gen.boot')
    monkeypatch.setenv('MODUSTRO_BOOTSTRAP_SOURCE_PHASE', 'generated')
    assert engine.source_directories(a, 'arbitrary', 'java', tmp_path)[-1].endswith('.gen')
    monkeypatch.setenv('MODUSTRO_BOOTSTRAP_SESSION_ARTIFACT_PATHS', '["a"]')
    engine.run_phase(tmp_path, tmp_path, 'after-build')
    assert (a / 'src/product/java.gen.boot/arbitrary.source').read_text() == 'fresh'
    assert (b / 'src/product/java.gen.boot/arbitrary.source').read_text() == 'old'
    assert not (a / 'src/product/kotlin.gen.boot').exists()


def test_seed_never_promotes(tmp_path, monkeypatch):
    a = artifact(tmp_path, 'a')
    monkeypatch.setenv('MODUSTRO_BOOTSTRAP_SDO_ABI_SEED', '1')
    engine.run_phase(tmp_path, a, 'after-build')
    assert (a / 'src/product/java.gen.boot/arbitrary.source').read_text() == 'old'


def test_missing_or_symlinked_source_preserves_all(tmp_path):
    a = artifact(tmp_path, 'a')
    source = a / 'src/product/python.gen/arbitrary.source'
    source.unlink()
    with pytest.raises(ValueError, match='Empty'):
        engine.run_phase(tmp_path, a, 'after-build')
    source.symlink_to(a / 'src/product/java.gen/arbitrary.source')
    with pytest.raises(ValueError, match='Unsafe'):
        engine.run_phase(tmp_path, a, 'after-build')
    assert (a / 'src/product/java.gen.boot/arbitrary.source').read_text() == 'old'


def test_exchange_failure_rolls_back(tmp_path, monkeypatch):
    a = artifact(tmp_path, 'a')
    original = engine.os.replace
    def fail(source, target):
        if '.stage-' in source.name and target.name == 'python.gen.boot':
            raise OSError('injected')
        original(source, target)
    monkeypatch.setattr(engine.os, 'replace', fail)
    with pytest.raises(OSError, match='injected'):
        engine.run_phase(tmp_path, a, 'after-build')
    for language in ('java', 'python'):
        assert (a / 'src/product' / (language + '.gen.boot') / 'arbitrary.source').read_text() == 'old'
    assert not list(a.rglob('*.stage-*'))
    assert not list(a.rglob('*.backup-*'))
