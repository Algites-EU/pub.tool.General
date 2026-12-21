"""Native Python CLI explicit input selection and qualifier validation."""
from contextlib import contextmanager
from pathlib import Path
import pytest
from eu.algites.tool.codegen.sdo.impl.cli import aic_sdo_codegen_cli as cli


@pytest.mark.parametrize('single_file', (True, False))
def test_python_cli_single_file_is_not_parent_directory(monkeypatch, tmp_path, single_file):
    source = tmp_path / 'module/src/product/python/demo'
    source.mkdir(parents=True)
    (source / 'selected.py').write_text('@AIcdDataObject()\nclass Selected:\n    pass\n')
    (source / 'sibling.py').write_text('@AIcdDataObject()\nclass Sibling:\n    pass\n')
    (tmp_path / 'module/modustro-artifact.yml').write_text('Artifact: {}\n')
    seen = []
    class FakeCatalog:
        @staticmethod
        def load_many(_paths):
            return FakeCatalog()
        def with_codegen_naming_profiles(self, *_args):
            return self
        def profile(self, _name):
            return None
    @contextmanager
    def fake_catalog(_paths):
        yield [Path('fake.yml')]
    class FakeService:
        def __init__(self, *_args):
            pass
        def generate_from_sources(self, root, selection, **_kwargs):
            seen.extend((root, tuple(selection.items())))
            return {}
    monkeypatch.setattr(cli, 'AIcNameConventionCatalog', FakeCatalog)
    monkeypatch.setattr(cli, 'expand_naming_catalogs', fake_catalog)
    monkeypatch.setattr(cli, 'AIcSdoCodegenService', FakeService)
    chosen = source / 'selected.py' if single_file else source.parent
    options = [
        f'--repository-root={tmp_path}',
        '--technology-sdointf-output-dir:python=module/src/product/python.gen',
        '--technology-sdoimpl-output-dir:python=module/src/product/python.gen',
        '--naming-conventions-file:codegen_common=classpath:fake-common.yml',
        '--naming-conventions-file:codegen_sdo=classpath:fake-sdo.yml',
        '--common-codegen-naming-convention:python=common',
        '--sdo-codegen-naming-convention:python=sdo',
        '--dointf-naming-convention:python=input',
        '--sdointf-naming-convention:python=mutable',
        '--sdoimpl-naming-convention:python=concrete',
        f'--sdo-input-paths:python={chosen}',
    ]
    with pytest.raises(Exception, match='No eligible DataObject'):
        cli._main(options)
    names = {name for selection in seen[1::2] for _rel, name in selection}
    assert names == ({'Selected'} if single_file else {'Selected', 'Sibling'})



def test_python_cli_rejects_unused_old_input_dir(monkeypatch):
    with pytest.raises(Exception, match='Unknown or unqualified Python SDO option'):
        cli._main(['--technology-dointf-input-dir:python=src/product/python.gen'])



def test_python_cli_rejects_malformed_other_language_qualifier(monkeypatch):
    """The peer-language bypass is valid only for one exact qualifier."""
    with pytest.raises(Exception, match='Unknown or unqualified Python SDO option'):
        cli._main(['--sdo-input-paths:java:unexpected=somewhere'])



def test_decorator_discovery():
    import ast
    tree = ast.parse("""from example import AIcdDataObject as Contract
@Contract()
class First: pass
@annotations.AIcdDataObject()
class Second: pass
class Unannotated(First): pass
class Legacy:
    __data_object__ = object()
""")
    assert list(cli._declared_dataobject_candidates(tree)) == ['First', 'Second']
