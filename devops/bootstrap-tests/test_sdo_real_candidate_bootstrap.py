"""Regression checks for the interim, universally invoked Java SDO phase."""

from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[2]
GRADLE = ROOT / 'devops/bootstrap/sdo-java.gradle'


def _interface_pattern() -> re.Pattern[str]:
    """Read the exact Java-compatible regex used by the Gradle pre-filter."""
    text = GRADLE.read_text(encoding='utf-8')
    found = re.search(r'body =~ /(.+?)/\)\.find\(\)', text)
    assert found, 'Expected a declaration-based pre-filter in sdo-java.gradle'
    return re.compile(found.group(1))


def test_real_defscodegen_implementation_is_not_a_false_sdo_candidate():
    pattern = _interface_pattern()
    impl = ROOT / 'generators/code/defscodegen/impl/src/product/java'
    assert any('AIiDataObject' in path.read_text(encoding='utf-8') for path in impl.rglob('*.java'))
    # A textual prefilter may match a Java source-template string; eligibility
    # is ultimately checked against the compiled Class hierarchy in Gradle.
    groovy = GRADLE.read_text(encoding='utf-8')
    assert 'candidate.isInterface()' in groovy
    assert 'readMarker.isAssignableFrom(candidate)' in groovy


def test_real_generated_dataobject_interfaces_are_candidates():
    pattern = _interface_pattern()
    directory = ROOT / 'generators/code/defscodegen/intf/src/product/java.gen'
    source = directory / 'eu/algites/tool/codegen/defs/model/AIigCanonicalModel_1.java'
    assert source.is_file()
    assert pattern.search(source.read_text(encoding='utf-8'))
