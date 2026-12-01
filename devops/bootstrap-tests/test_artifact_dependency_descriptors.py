"""Guard the native artifact dependency metadata used by the Defs/SDO bootstrap.

The generated read-only and mutable interfaces expose types from other Modustro
artifacts.  Those providers must be *direct* product dependencies of the
owning artifact; relying on an unrelated transitive Gradle dependency can make
an otherwise valid generated source tree fail at compileJava.
"""
from __future__ import annotations

import importlib.util
import json
import os
from pathlib import Path
import re

import pytest
import yaml

BOOTSTRAP = Path(__file__).resolve().parents[1] / 'bootstrap'
TOOL_ROOT = BOOTSTRAP.parents[1]
LIB_ROOT = Path(os.environ.get('MODUSTRO_BOOTSTRAP_LIB_REPOSITORY',
                               TOOL_ROOT.parent / 'pub.lib.General')).resolve()

spec = importlib.util.spec_from_file_location('p0_native_prepare', BOOTSTRAP / 'prepare.py')
assert spec and spec.loader
prepare = importlib.util.module_from_spec(spec)
spec.loader.exec_module(prepare)

def test_staged_gradle_dependencies_have_api_scope(tmp_path: Path) -> None:
    """Native bootstrap translates product_api to Gradle api and preserves coordinates."""
    records = prepare.module_records(TOOL_ROOT, '1.1-SNAPSHOT', '1.1.dev20261109000000')
    prepare.stage_gradle(TOOL_ROOT, tmp_path, records, '1.1-SNAPSHOT')
    modules = json.loads((tmp_path / 'gradle/modules.json').read_text(encoding='utf-8'))
    sdo = next(m for m in modules if m['artifactId'] ==
               'pub.tool.General_generators.code.sdocodegen.intf')
    for artifact, group in (
        ('pub.lib.General_common.util', 'eu.algites.lib.common'),
        ('pub.lib.General_naming.convention.intf', 'eu.algites.lib.naming'),
        ('pub.lib.General_data.smartdataobject.impl.common', 'eu.algites.lib.data'),
    ):
        assert any(d['configuration'] == 'api' and d['kind'] == 'external' and
                   d['target'] == f'{group}:{artifact}:1.1-SNAPSHOT'
                   for d in sdo['dependencies']), (artifact, sdo['dependencies'])
