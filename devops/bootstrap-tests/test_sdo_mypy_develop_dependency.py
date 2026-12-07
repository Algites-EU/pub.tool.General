"""SDO Mypy checks use develop-only dependencies, never product wheel metadata."""
from __future__ import annotations

import importlib.util
from pathlib import Path


ROOT = Path(__file__).resolve().parents[2]
ARTIFACT = 'generators/code/sdocodegen/impl'


def test_bootstrap_python_package_excludes_development_dependencies():
    spec = importlib.util.spec_from_file_location('algites_native_prepare_mypy',
                                                   ROOT / 'devops/bootstrap/prepare.py')
    assert spec and spec.loader
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    records = module.module_records(ROOT, '1.1-SNAPSHOT', '1.1.dev0')
    sdo = next(record for record in records if record['path'] == ARTIFACT)
    assert not any(dep.split('=', 1)[0].startswith(('mypy', 'pytest'))
                   for dep in sdo['pythonDependencies'])
