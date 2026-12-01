"""SDO Mypy checks use develop-only dependencies, never product wheel metadata."""
from __future__ import annotations

import importlib.util
from pathlib import Path

import yaml

ROOT = Path(__file__).resolve().parents[2]
ARTIFACT = 'generators/code/sdocodegen/impl'


def test_sdo_mypy_is_declared_only_for_python_development():
    descriptor = yaml.safe_load((ROOT / ARTIFACT / 'modustro-artifact.yml').read_text())
    deps = [item for group in descriptor['Dependencies']
            if group['DependencyKind'] == 'python' for item in group['Items']]
    mypy = [item for item in deps if item['ArtifactId'] == 'mypy']
    assert len(mypy) == 1
    assert mypy[0]['Usages'] == ['develop_implementation']
    assert mypy[0]['VersionRequirement']['Minimum'].startswith('>=')

    spec = importlib.util.spec_from_file_location('algites_native_prepare_mypy',
                                                   ROOT / 'devops/bootstrap/prepare.py')
    assert spec and spec.loader
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    records = module.module_records(ROOT, '1.1-SNAPSHOT', '1.1.dev0')
    sdo = next(record for record in records if record['path'] == ARTIFACT)
    assert not any(dep.split('=', 1)[0].startswith(('mypy', 'pytest'))
                   for dep in sdo['pythonDependencies'])


def test_sdo_mypy_uses_native_gradle_python_testing_without_shell_runner():
    gradle_properties = (ROOT / 'gradle.properties').read_text(encoding='utf-8')
    assert 'MODUSTRO_ENABLE_NATIVE_PYTHON_TESTS=true' in gradle_properties

    native_test = ROOT / ARTIFACT / 'src/develop/python/test_sdo_mypy_typecheck.py'
    source = native_test.read_text(encoding='utf-8')
    assert "sys.executable, '-m', 'mypy'" in source
    assert "os.pathsep.join" in source  # Windows-safe MYPYPATH separator
    assert 'subprocess.run(' in source
    assert not (ROOT / ARTIFACT / 'run-python-type-tests.sh').exists()

    doc = (ROOT / ARTIFACT / 'README-python-type-tests.md').read_text(encoding='utf-8')
    assert './gradlew testModustroPython' in doc
    assert 'gradlew.bat testModustroPython' in doc
