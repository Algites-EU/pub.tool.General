"""Standard artifact-local verification of direct dependency declarations.

This test uses the owning descriptor, never a bootstrap staging project or a
sibling repository. The native Gradle test runner supplies the artifact path.
"""
from pathlib import Path
import os
import re
from importlib.metadata import distribution
import yaml

ARTIFACT = Path(os.environ.get('MODUSTRO_ARTIFACT_DIRECTORY',
                              Path(__file__).resolve().parents[3]))
DESCRIPTOR = ARTIFACT / 'modustro-artifact.yml'
REQUIRED = {'pub.lib.General_data.smartdataobject.intf': 'product_api', 'pub.lib.General_factory.cpdiscovery.intf': 'product_api'}
DISTRIBUTION = 'eu-algites-pub-tool-general-generators-code-defscodegen-impl'


def _declared():
    doc = yaml.safe_load(DESCRIPTOR.read_text(encoding='utf-8'))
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
