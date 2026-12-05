"""Standard artifact-local verification of direct dependency declarations.

This test uses the owning descriptor, never a bootstrap staging project or a
sibling repository. The native Gradle test runner supplies the artifact path.
"""
from pathlib import Path
import os
import re
from importlib.metadata import distribution
import pytest
import yaml

ARTIFACT = Path(os.environ.get('MODUSTRO_ARTIFACT_DIRECTORY',
                              Path(__file__).resolve().parents[3]))
DESCRIPTOR = ARTIFACT / 'modustro-artifact.yml'
REQUIRED = {'pub.lib.General_common.util': 'product_api', 'pub.lib.General_naming.convention.intf': 'product_api', 'pub.lib.General_data.smartdataobject.impl.common': 'product_api'}
DISTRIBUTION = 'eu-algites-pub-tool-general-generators-code-sdocodegen-intf'


class UniqueKeyLoader(yaml.SafeLoader):
    """Reject duplicate descriptor mapping keys before YAML can overwrite them."""


def _mapping(loader, node, deep=False):
    seen = set()
    for key_node, _ in node.value:
        key = loader.construct_object(key_node, deep=False)
        if key in seen:
            raise ValueError(f'{DESCRIPTOR}:{key_node.start_mark.line + 1}: duplicate key {key!r}')
        seen.add(key)
    return yaml.SafeLoader.construct_mapping(loader, node, deep=deep)


UniqueKeyLoader.add_constructor(yaml.resolver.BaseResolver.DEFAULT_MAPPING_TAG, _mapping)


def _declared():
    doc = yaml.load(DESCRIPTOR.read_text(encoding='utf-8'), Loader=UniqueKeyLoader)
    result = {}
    for group in doc.get('Dependencies', []):
        for item in group.get('Items', []):
            assert item.get('Usages'), (DESCRIPTOR, item.get('ArtifactId'))
            if group['DependencyKind'] == 'modustro':
                result.setdefault(item['ArtifactId'], set()).update(item['Usages'])
    return result


def _distribution_name(identifier):
    return 'eu-algites-' + re.sub(r'[^a-z0-9]+', '-', identifier.lower()).strip('-')


def _requirement_names():
    # The installed wheel (not generated pyproject text) is the runtime contract.
    return {re.sub(r'[-_.]+', '-', re.split(r'[\[<>=!~;\s]', value, maxsplit=1)[0].lower())
            for value in distribution(DISTRIBUTION).requires or []}


def test_direct_product_dependencies_have_required_usage():
    declared = _declared()
    for identifier, usage in REQUIRED.items():
        assert usage in declared.get(identifier, set()), (identifier, usage, declared)


def test_direct_product_dependencies_are_in_installed_distribution_metadata():
    actual = _requirement_names()
    assert {_distribution_name(dep) for dep in REQUIRED} <= actual


def test_duplicate_descriptor_keys_are_rejected():
    with pytest.raises(ValueError, match='duplicate key'):
        yaml.load('Dependencies:\n  - Items: []\n    Items: []\n', Loader=UniqueKeyLoader)


def test_installed_wheel_does_not_export_retired_sdo_namespace():
    retired = ('eu', 'algites', 'tool', 'codegen', 'sdo', 'old')
    files = distribution(DISTRIBUTION).files
    assert files is not None, 'Installed wheel must expose its file inventory'
    assert not any(tuple(path.parts[:len(retired)]) == retired for path in files)
