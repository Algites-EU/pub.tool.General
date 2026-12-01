"""Check only the persistent SourceBindingGroup seed inventory.

Contract inheritance, annotations and behavior belong to the owning artifact's
TestNG/pytest tests, not to the bootstrap snapshot.
"""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
PRODUCT = ROOT / 'generators/code/defscodegen/intf/src/product'
PACKAGE = Path('eu/algites/tool/codegen/defs/model')


def test_source_binding_seed_inventory():
    for technology, names, obsolete in (
        ('java', ('AIigSourceBindingGroup_1.java', 'impl/intf/AIigdSourceBindingGroup_1.java',
                  'impl/AIcgdSourceBindingGroup_1.java'), 'AIcgdSourceBindingsAdditionalProperties_1.java'),
        ('python', ('aiig_source_binding_group_1.py', 'impl/intf/aiigd_source_binding_group_1.py',
                    'impl/aicgd_source_binding_group_1.py'), 'aicgd_source_bindings_additional_properties_1.py'),
    ):
        seed = PRODUCT / f'{technology}.gen.boot'
        for name in names:
            assert (seed / PACKAGE / name).is_file(), name
        assert not list(seed.rglob(obsolete))
