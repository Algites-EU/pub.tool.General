"""Descriptor-driven publication and root-scoping regressions for Tool."""
from __future__ import annotations

import importlib.util
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SCRIPT = Path(__file__).resolve().parents[1] / 'bootstrap' / 'prepare.py'


def helper():
    spec = importlib.util.spec_from_file_location('native_bootstrap', SCRIPT)
    module = importlib.util.module_from_spec(spec)
    assert spec.loader is not None
    spec.loader.exec_module(module)
    return module


def test_repository_descriptor_controls_coordinates():
    module = helper()
    records = module.module_records(ROOT, '1.1-SNAPSHOT', '1.1.dev20261027000000')
    assert {'generators/code/common', 'generators/code/defscodegen/impl',
            'generators/code/sdocodegen/impl'}.issubset({r['path'] for r in records})
    assert all(record['artifactId'].startswith('pub.tool.General_') for record in records)
    common = next(record for record in records if record['path'] == 'generators/code/common')
    assert common['groupId'] == 'eu.algites.tool.codegen'
    impl = next(record for record in records if record['path'] == 'generators/code/defscodegen/impl')
    assert any(dep['kind'] == 'external'
               and ':pub.lib.General_' in dep['coordinate']
               for dep in impl['dependencies'])
    from importlib.util import spec_from_file_location, module_from_spec
    bootstrap = ROOT / 'generators/code/regenerate_sources.py'
    spec = spec_from_file_location('source_bootstrap', bootstrap)
    source = module_from_spec(spec)
    spec.loader.exec_module(source)
    assert 'eu_algites_pub_lib_general_naming_convention_profile_algites' in (
        source.BOOTSTRAP_BUILD_SOURCE_PYTHON_DISTRIBUTIONS)


def test_selection_never_builds_dependencies_outside_root():
    module = helper()
    records = module.module_records(ROOT, '1.1-SNAPSHOT', '1.1.dev20261027000000')
    selected = [r for r in records if r['path'] == 'generators/code/defscodegen/impl']
    assert len(selected) == 1
    module.restrict_to_selection(selected, '1.1-SNAPSHOT', '1.1.dev20261027000000')
    deps = selected[0]['dependencies']
    assert all(dep['kind'] == 'external' for dep in deps)
    assert any('pub.tool.General_generators.code.defscodegen.intf' in dep['coordinate'] for dep in deps)
