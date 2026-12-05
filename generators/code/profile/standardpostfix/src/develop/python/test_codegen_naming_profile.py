"""Verify installed naming-profile contracts, independently of bootstrap."""
from importlib.metadata import distribution
import pytest
import yaml

PROFILE = 'standardpostfix'
PREFIX = 'standard-postfix'
CATALOG = 'eu/algites/lib/naming/convention/sourcecode/'
CODEGEN = 'eu/algites/tool/codegen/'


def _distribution(repository, artifact):
    return distribution(f'eu-algites-{repository}-{artifact}-{PROFILE}')


def _file(dist, name):
    assert name in {str(entry) for entry in dist.files or ()}, name
    return dist.locate_file(name)


def _settings(dist, generator, language):
    artifact = {'defs': 'defscodegen', 'sdo': 'sdocodegen'}[generator]
    path = _file(dist, f'{CODEGEN}{generator}/{artifact}-{language}.settings')
    values = {}
    for line in path.read_text(encoding='utf-8').splitlines():
        if line.startswith('--') and '=' in line:
            key, value = line[2:].split('=', 1)
            assert key not in values, key
            values[key] = value
    return values


def _catalog(dist, filename, root):
    document = yaml.safe_load(_file(dist, CATALOG + filename).read_text(encoding='utf-8'))
    return document[root]['NameConventions']['NameConvention']


@pytest.mark.parametrize('language', ('java', 'python'))
def test_shared_contract_naming(language):
    tool = _distribution('pub-tool-general', 'generators-code-profile')
    lib = _distribution('pub-lib-general', 'naming-convention-profile')
    defs = _settings(tool, 'defs', language)
    sdo = _settings(tool, 'sdo', language)
    filename = f'{PREFIX}-{language}-name-conventions.yml'
    names = {item['name'] for item in _catalog(lib, filename, 'SourceStructureNameConventions')}
    read, mutable, concrete = (f'{role}-naming-convention:{language}'
                               for role in ('dointf', 'sdointf', 'sdoimpl'))
    assert defs[read] == sdo[read]
    assert len({sdo[read], sdo[mutable], sdo[concrete]}) == 3
    for key in (read, mutable, concrete):
        assert sdo[key] in names
        assert not any(token in sdo[key] for token in ('-xml-', '-json-', '-yaml-'))
    assert defs[f'output-enum-technology-naming-convention:{language}'] in names
    for settings in (defs, sdo):
        assert settings[f'naming-conventions-file:{language}'] == 'classpath:' + filename


@pytest.mark.parametrize('language', ('java', 'python'))
@pytest.mark.parametrize('generator, root', (('defs', 'DefsCodegenNameConventions'),
                                             ('sdo', 'SdoCodegenNameConventions')))
def test_specialized_catalogs_reference_shared_catalog(language, generator, root):
    tool = _distribution('pub-tool-general', 'generators-code-profile')
    settings = _settings(tool, generator, language)
    common = f'{PROFILE}-{language}-common-codegen-conventions.yml'
    specialized = f'{PROFILE}-{language}-{generator}-codegen-conventions.yml'
    assert settings['naming-conventions-file:codegen_common'] == 'classpath:' + common
    assert settings[f'naming-conventions-file:codegen_{generator}'] == 'classpath:' + specialized
    shared = _catalog(tool, common, 'CommonCodegenNameConventions')
    specific = _catalog(tool, specialized, root)
    assert len(shared) == len(specific) == 1
    assert shared[0]['name'] == settings[f'common-codegen-naming-convention:{language}']
    assert specific[0]['name'] == settings[f'{generator}-codegen-naming-convention:{language}']
    assert specific[0]['CommonNamingConvention'] == shared[0]['name']
    assert not any(key.startswith('generated-dataobject-method-naming-convention:') for key in settings)


@pytest.mark.parametrize('language', ('java', 'python'))
def test_retired_parallel_catalogs_are_not_distributed(language):
    tool = _distribution('pub-tool-general', 'generators-code-profile')
    files = {str(entry) for entry in tool.files or ()}
    for obsolete in ('dataobject', 'smartdataobject'):
        assert CATALOG + f'{PROFILE}-{language}-{obsolete}-conventions.yml' not in files
    _file(tool, CATALOG + f'{PROFILE}-{language}-codegen-method-conventions.yml')
