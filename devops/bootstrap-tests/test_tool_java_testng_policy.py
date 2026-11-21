"""Repository-wide guard for the Java test lifecycle policy.

All executable Java tests belong to TestNG/Gradle. Production CLI main methods
are intentionally outside src/develop/java and are not constrained by this test.
"""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[2]
MAIN = re.compile(r"\b(?:public\s+)?static\s+void\s+main\s*\(")


def test_development_java_tests_are_testng_only():
    sources = sorted(ROOT.glob("**/src/develop/java/**/*.java"))
    assert sources, "No Java development sources were found"
    violations = []
    for source in sources:
        content = source.read_text(encoding="utf-8")
        if MAIN.search(content):
            violations.append(f"{source.relative_to(ROOT)} defines main()")
        if source.name.endswith("Test.java"):
            if "org.testng.annotations.Test" not in content or not re.search(r"@Test\b", content):
                violations.append(f"{source.relative_to(ROOT)} is not a TestNG test")
    assert not violations, "\n".join(violations)


def test_java_test_artifacts_declare_testng():
    missing = []
    for source_dir in sorted(ROOT.glob("**/src/develop/java")):
        if not any(source_dir.rglob("*Test.java")):
            continue
        artifact = source_dir.parents[2]
        descriptor = artifact / "modustro-artifact.yml"
        if not descriptor.is_file() or not re.search(
            r"ArtifactId:\s*testng\b", descriptor.read_text(encoding="utf-8")
        ):
            missing.append(str(artifact.relative_to(ROOT)))
    assert not missing, f"Java TestNG dependencies missing from {missing}"
