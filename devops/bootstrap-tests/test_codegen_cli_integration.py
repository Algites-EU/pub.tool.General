"""Regression tests for native Defs/SDO CLI invocation from bootstrap."""
from __future__ import annotations

import importlib.util
import os
from pathlib import Path
import sys

import pytest

HERE = Path(__file__).resolve().parents[1] / 'bootstrap'
sys.path.insert(0, str(HERE))
spec = importlib.util.spec_from_file_location('bootstrap_codegen_source_adapter', HERE / 'generate_sources.py')
adapter = importlib.util.module_from_spec(spec)
spec.loader.exec_module(adapter)


def test_defs_bootstrap_no_longer_selects_old_cli():
    """The generation driver must load current Defs and SDO public entrypoints."""
    assert 'defs/impl/cli/canonical_defs_codegen_cli.py' in adapter._CODEGEN_MODULE.as_posix()
    assert '/old/' not in adapter._CODEGEN_MODULE.as_posix()
    assert 'sdo/impl/cli/aic_sdo_codegen_cli.py' in adapter._SDO_MODULE.as_posix()
    assert '/old/' not in adapter._SDO_MODULE.as_posix()


def test_defs_bootstrap_uses_public_cli_once_per_artifact(monkeypatch, tmp_path):
    """Bootstrap passes the selected inputs directly, without any --manifest."""
    artifact = tmp_path / 'contracts'
    (artifact / 'src/product/jsondefs').mkdir(parents=True)
    (artifact / 'src/product/java.gen').mkdir(parents=True)
    seen = []

    def fake_cli(arguments):
        seen.append(arguments)
        for i in (1, 2):
            out = artifact / f'src/product/java.gen/example/AIigThing{i}_1.java'
            out.parent.mkdir(parents=True, exist_ok=True)
            out.write_text(f'interface AIigThing{i}_1 {{}}', encoding='utf-8')
        return 0

    monkeypatch.setattr(adapter, '_applicable_artifacts', lambda repo, root: {
        (artifact, 'product'): (['java'], ['jsondefs'])})
    monkeypatch.setattr(adapter, '_native_settings_owner', lambda repo: HERE.parents[1])
    monkeypatch.setattr(adapter, '_source_checkouts', lambda repo: [repo])
    monkeypatch.setattr(adapter, '_load_codegen', lambda repo, output: fake_cli)
    assert adapter.generate(tmp_path, tmp_path, tmp_path / 'output') == 2
    assert len(seen) == 1
    assert not any('--manifest' in token for token in seen[0])
    assert any(item.startswith('--defs-input-paths:java=') for item in seen[0])
    assert any(item.startswith('--defs-dependency-paths:java=') for item in seen[0])
    assert any(item.startswith('--technology-dointf-output-dir:java=') for item in seen[0])


def test_bootstrap_policy_is_strict_and_defaults_false(monkeypatch):
    monkeypatch.delenv('MODUSTRO_CODEGEN_VALIDATE_ONE_INPUT_AT_A_TIME_ONLY', raising=False)
    assert adapter._validation_policy() == 'false'
    monkeypatch.setenv('MODUSTRO_CODEGEN_VALIDATE_ONE_INPUT_AT_A_TIME_ONLY', 'false')
    assert adapter._validation_policy() == 'false'
    monkeypatch.setenv('MODUSTRO_CODEGEN_VALIDATE_ONE_INPUT_AT_A_TIME_ONLY', 'no')
    with pytest.raises(ValueError, match='true or false'):
        adapter._validation_policy()


def test_bootstrap_does_not_select_scalar_xsd_vocabulary(tmp_path):
    """Mirror the library regression: schema metadata are not generated DOs."""
    artifact = tmp_path / 'documentation/intf'
    artifact.mkdir(parents=True)
    (artifact / 'modustro-artifact.yml').write_text('Artifact: {}\n', encoding='utf-8')
    (artifact / 'src/product/java.gen').mkdir(parents=True)
    path = artifact / 'src/product/xmldefs/eu/example/annotation_1.xsd'
    path.parent.mkdir(parents=True)
    path.write_text('''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
<xs:element name="title" type="xs:string"/></xs:schema>''', encoding='utf-8')
    assert adapter._applicable_artifacts(tmp_path, tmp_path) == {}
