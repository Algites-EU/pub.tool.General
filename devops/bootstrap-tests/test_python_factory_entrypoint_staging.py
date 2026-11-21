"""The Tool native bootstrap must retain artifact-owned PEP 621 factory metadata."""
from __future__ import annotations

import importlib.util
from pathlib import Path
import tomllib
import pytest

ROOT = Path(__file__).resolve().parents[2]


def _prepare():
    source = ROOT / 'devops/bootstrap/prepare.py'
    spec = importlib.util.spec_from_file_location('tool_python_entrypoint_prepare', source)
    assert spec and spec.loader
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


def test_entry_point_config_validation_and_absence(tmp_path):
    helper = _prepare()
    assert helper.python_declared_entry_points(tmp_path) == ''
    configuration = tmp_path / 'src/develop/config.python'
    configuration.mkdir(parents=True)
    path = configuration / 'pyproject-entry-points.toml'
    path.write_text('[project.entry-points."test.factories"]\nfactory="example.factory:Factory"\n')
    parsed = tomllib.loads(helper.python_declared_entry_points(tmp_path))
    assert parsed['project']['entry-points']['test.factories']['factory'] == 'example.factory:Factory'
    path.write_text('[project.entry-points."test.factories"]\nfactory="example:Class;malicious"\n')
    with pytest.raises(ValueError, match='Invalid Python entry-point'):
        helper.python_declared_entry_points(tmp_path)
