"""Product tests of native SDO settings resource precedence."""
from pathlib import Path
import sys
import importlib.resources
import pytest
from eu.algites.tool.codegen.sdo.impl.cli._layered_settings import expand

RESOURCE = Path('eu/algites/tool/codegen/sdo')
COMMON_ID = '--common-codegen-naming-convention=algites-java-codegen-common_1'
SDO_ID = '--sdo-codegen-naming-convention=algites-java-sdocodegen-standard_1'
SOURCE_DO = '--dointf-naming-convention=algites-java-gen-intf-versioned-file-name_1'
OLD_DO = '--dointf-naming-convention=algites-java-old-intf-versioned_1'


def _settings(*options: str) -> str:
    return '\n'.join(options) + '\n'


def _resource(where: Path, name: str, contents: str) -> None:
    dest = where / RESOURCE / name
    dest.parent.mkdir(parents=True, exist_ok=True)
    dest.write_text(contents, encoding='utf-8')


@pytest.fixture
def sample(tmp_path: Path):
    """Current profile resource before stale installed copy, with deliberately divergent DO ID."""
    source, packaged = tmp_path / 'source', tmp_path / 'packaged'
    _resource(source, 'sdocodegen-java-default.settings', '--check=false\n')
    _resource(source, 'sdocodegen-python-default.settings', '--check=false\n')
    for language in ('java', 'python'):
        old = _settings(COMMON_ID.replace('=algites-java-', f'=algites-{language}-'),
                        SDO_ID.replace('=algites-java-', f'=algites-{language}-'),
                        OLD_DO.replace('=algites-java-', f'=algites-{language}-'),
                        '--naming-conventions-file:codegen_sdo=classpath:obsolete.yml')
        new = _settings(COMMON_ID.replace('=algites-java-', f'=algites-{language}-'),
                        SDO_ID.replace('=algites-java-', f'=algites-{language}-'),
                        SOURCE_DO.replace('=algites-java-', f'=algites-{language}-'),
                        '--naming-conventions-file:codegen_sdo=classpath:current.yml')
        _resource(source, f'sdocodegen-{language}.settings', new)
        _resource(packaged, f'sdocodegen-{language}.settings', old)
    return source, packaged


def test_python_current_source_profile_overrides_packaged_copy(sample, tmp_path, monkeypatch):
    source, packaged = sample
    monkeypatch.chdir(tmp_path)
    monkeypatch.setattr(importlib.resources, "files", lambda _package: source / RESOURCE)
    # Resource order follows sys.path: source first, stale installed copy later.
    monkeypatch.setattr(sys, "path", [str(source), str(packaged)])
    requested = [COMMON_ID.replace('=algites-java-', '=algites-python-'),
                 SDO_ID.replace('=algites-java-', '=algites-python-'),
                 SOURCE_DO.replace('=algites-java-', '=algites-python-')]
    actual = expand(requested, 'sdocodegen', 'python', 'sdo')
    assert SOURCE_DO.replace('=algites-java-', '=algites-python-') in actual
    assert '--naming-conventions-file:codegen_sdo=classpath:current.yml' in actual
    assert all('obsolete.yml' not in x and 'old-intf' not in x for x in actual)


def test_python_different_families_remain_ambiguous(sample, tmp_path, monkeypatch):
    source, _ = sample
    other = tmp_path / 'other'
    _resource(other, 'sdocodegen-python.settings', _settings(
        '--common-codegen-naming-convention=standardprefix-python-codegen-common_1',
        '--sdo-codegen-naming-convention=standardprefix-python-sdocodegen-standard_1'))
    monkeypatch.chdir(tmp_path)
    monkeypatch.setattr(importlib.resources, "files", lambda _package: source / RESOURCE)
    monkeypatch.setattr(sys, "path", [str(source), str(other)])
    with pytest.raises(ValueError, match='Ambiguous Codegen naming profile overlays'):
        expand([], 'sdocodegen', 'python', 'sdo')


OLD_SELECTOR = '--input-technology-naming-convention:python:common:defsintf=obsolete_1'


def _legacy_profile_fixture(tmp_path, monkeypatch):
    fresh, stale = tmp_path / 'fresh', tmp_path / 'stale'
    _resource(fresh, 'sdocodegen-python-default.settings', '--repository-root=.\n')
    requested = [COMMON_ID.replace('=algites-java-', '=algites-python-'), SDO_ID.replace('=algites-java-', '=algites-python-')]
    _resource(fresh, 'sdocodegen-python.settings', _settings(*requested,
              '--dointf-naming-convention=source-input_1'))
    _resource(stale, 'sdocodegen-python.settings', _settings(OLD_SELECTOR))
    monkeypatch.chdir(tmp_path)
    # Defaults are packaged with the generator independently of the overlay.
    defaults = tmp_path / 'defaults'
    _resource(defaults, 'sdocodegen-python-default.settings', '--repository-root=.\n')
    monkeypatch.setattr(importlib.resources, 'files', lambda _package: defaults / RESOURCE)
    return fresh, stale, requested


@pytest.mark.parametrize('fresh_first', (True, False))
def test_legacy_overlay_does_not_shadow_current_profile(tmp_path, monkeypatch, fresh_first):
    fresh, stale, requested = _legacy_profile_fixture(tmp_path, monkeypatch)
    monkeypatch.setattr(sys, 'path', [str(p) for p in ((fresh, stale) if fresh_first else (stale, fresh))])
    actual = expand(requested, 'sdocodegen', 'python', 'sdo')
    assert OLD_SELECTOR not in actual
    assert '--dointf-naming-convention=source-input_1' in actual


def test_only_stale_profile_is_rejected(tmp_path, monkeypatch):
    _, stale, requested = _legacy_profile_fixture(tmp_path, monkeypatch)
    monkeypatch.setattr(sys, 'path', [str(stale)])
    with pytest.raises(ValueError, match='Only outdated SDO naming profile overlays'):
        expand(requested, 'sdocodegen', 'python', 'sdo')


def test_explicit_legacy_option_is_not_silently_removed(tmp_path, monkeypatch):
    fresh, _, requested = _legacy_profile_fixture(tmp_path, monkeypatch)
    monkeypatch.setattr(sys, 'path', [str(fresh)])
    assert OLD_SELECTOR in expand(requested + [OLD_SELECTOR], 'sdocodegen', 'python', 'sdo')


def test_checkout_settings_not_loaded_without_resource_path(tmp_path, monkeypatch):
    resources = tmp_path / 'resources'
    _resource(resources, 'sdocodegen-python-default.settings', '--check=false\n')
    checkout = tmp_path / 'generators/code/sdocodegen/intf/src/product/config'
    _resource(checkout, 'sdocodegen-python.settings', _settings(
        COMMON_ID.replace('=algites-java-', '=algites-python-'),
        SDO_ID.replace('=algites-java-', '=algites-python-'),
        '--dointf-naming-convention=unselected-checkout-profile'))
    monkeypatch.chdir(tmp_path)
    monkeypatch.setattr(importlib.resources, 'files', lambda _package: resources / RESOURCE)
    monkeypatch.setattr(sys, 'path', [str(resources)])
    actual = expand([], 'sdocodegen', 'python', 'sdo')
    assert '--check=false' in actual
    assert '--dointf-naming-convention=unselected-checkout-profile' not in actual
