"""Keep the complete generated model in its schema-owning artifact.

The first-stage ABI snapshot is generated from a single canonical contract
family, without separate technology-specific interfaces.
"""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
MODEL = ROOT / 'generators/code/defscodegen'
JAVA_IMPL = MODEL / 'impl/src/product/java/eu/algites/tool/codegen/defs/impl/standard/model'
READ = MODEL / 'intf/src/product'
MUTABLE = READ
PKG = 'eu/algites/tool/codegen/defs/model'




def test_one_writable_family_extends_one_read_only_family():
    """The current ABI contains only shared read and writable contracts."""
    java_read = READ / 'java.gen.boot' / PKG / 'AIigElement_1.java'
    py_read = READ / 'python.gen.boot' / PKG / 'aiig_element_1.py'
    java_write = MUTABLE / 'java.gen.boot' / PKG / 'impl/intf/AIigdElement_1.java'
    py_write = MUTABLE / 'python.gen.boot' / PKG / 'impl/intf/aiigd_element_1.py'
    assert all(p.is_file() for p in (java_read, py_read, java_write, py_write))
    assert 'extends eu.algites.tool.codegen.defs.model.AIigElement_1' in java_write.read_text()
    assert 'AIigElement_1' in py_write.read_text()
    assert not any('AIiJsonSmartDataObject' in p.read_text()
                   for p in (java_read, java_write))
    assert len(list((READ / 'java.gen.boot').rglob('AIigElement_1.java'))) == 1
    assert len(list((MUTABLE / 'java.gen.boot').rglob('AIigdElement_1.java'))) == 1


def test_schema_owner_has_all_generated_sources():
    for language in ('java', 'python'):
        for variant in ('gen', 'gen.boot'):
            assert not (MODEL / 'impl/src/product' / (language + '.' + variant)).exists()
        assert (READ / (language + '.gen.boot')).is_dir()
    assert all((READ / kind).is_dir() for kind in ('jsondefs', 'yamldefs', 'xmldefs'))
