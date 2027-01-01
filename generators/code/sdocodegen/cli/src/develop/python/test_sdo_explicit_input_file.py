"""Native Python CLI explicit input selection and qualifier validation."""
from pathlib import Path
import pytest
from eu.algites.tool.codegen.sdo.impl.cli import aic_sdo_codegen_cli as cli


@pytest.mark.parametrize('selection_mode', ('directory', 'explicit_root', 'import_root', 'standalone'))
def test_python_cli_single_file_is_not_parent_directory(monkeypatch, tmp_path, selection_mode):
    single_file = selection_mode != 'directory'
    source = tmp_path / 'module/arbitrary-import-root/demo'
    source.mkdir(parents=True)
    (source / 'selected.py').write_text('@AIcdDataObject()\nclass Selected:\n    pass\n')
    (source / 'sibling.py').write_text('@AIcdDataObject()\nclass Sibling:\n    pass\n')
    (tmp_path / 'module/modustro-artifact.yml').write_text('Artifact: {}\n')
    seen = []
    class FakeCatalog:
        def get_content(self, _kind):
            return self
        def getSdoCodegenNameConventions(self):
            return self
        def getNameConventions(self):
            return self
        def getNameConventionList(self):
            return [self]
        def getName(self):
            return 'sdo'
        def getCommonNamingConvention(self):
            return 'common'
        def get_name_convention_ids(self):
            return ('input', 'mutable', 'concrete')
    class FakeService:
        def __init__(self, *_args):
            pass
        def generate_from_sources(self, root, selection, **_kwargs):
            seen.extend((root, tuple(selection.items())))
            return {}
    monkeypatch.setattr(cli, 'resolve_naming_catalog', lambda *_args: FakeCatalog())
    monkeypatch.setattr(cli, 'AIcSdoCodegenService', FakeService)
    chosen = source / 'selected.py' if single_file else source.parent
    options = [
        f'--repository-root={tmp_path}',
        '--technology-sdointf-output-dir=module/src/product/python.gen',
        '--technology-sdoimpl-output-dir=module/src/product/python.gen',
        '--naming-conventions-file:codegen_common=classpath:fake-common.yml',
        '--naming-conventions-file:codegen_sdo=classpath:fake-sdo.yml',
        '--common-codegen-naming-convention=common',
        '--sdo-codegen-naming-convention=sdo',
        '--dointf-naming-convention=input',
        '--sdointf-naming-convention=mutable',
        '--sdoimpl-naming-convention=concrete',
        f'--sdo-input-paths={chosen}',
    ]
    if selection_mode == 'explicit_root':
        options.append(f'--sdo-dependency-paths={source.parent};{source / "sibling.py"}')
    elif selection_mode == 'import_root':
        monkeypatch.syspath_prepend(str(source.parent))
    with pytest.raises(Exception, match='No eligible DataObject'):
        cli._main(options)
    names = {name for selection in seen[1::2] for _rel, name in selection}
    assert names == ({'Selected'} if single_file else {'Selected', 'Sibling'})
    expected_root = source if selection_mode == 'standalone' else source.parent
    assert set(seen[::2]) == {expected_root}
    relative = Path('selected.py') if selection_mode == 'standalone' else Path('demo/selected.py')
    assert any((relative, 'Selected') in selection for selection in seen[1::2])



def test_python_cli_rejects_unused_old_input_dir(monkeypatch):
    with pytest.raises(Exception, match='Unknown or unqualified Python SDO option'):
        cli._main(['--technology-dointf-input-dir:python=src/product/python.gen'])



@pytest.mark.parametrize("option", ["--sdo-input-paths:java=somewhere", "--sdo-input-paths:java:unexpected=somewhere"])
def test_python_cli_rejects_other_language_qualifier(monkeypatch, option):
    """Native CLI rejects technology qualifiers."""
    with pytest.raises(Exception, match='Unknown or unqualified Python SDO option'):
        cli._main([option])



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
class Choice:
    __data_object_choice_variant_imports__ = ('example:Variant',)
@Contract()
class Variant(Choice): pass
""")
    assert list(cli._declared_dataobject_candidates(tree)) == ['First', 'Second', 'Choice', 'Variant']
