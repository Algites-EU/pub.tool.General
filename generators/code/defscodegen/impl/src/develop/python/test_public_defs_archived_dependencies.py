"""Exercise public Python Defs CLI against a self-contained wheel dependency."""
from pathlib import Path
from zipfile import ZipFile
import sys

TOOL = next(p for p in Path(__file__).resolve().parents if p.name == "pub.tool.General")
LIB = TOOL.parent / "pub.lib.General"
sys.path.insert(0, str(LIB / "naming/convention/impl/src/product/python"))
sys.path.insert(0, str(LIB / "naming/convention/intf/src/product/python"))
sys.path.insert(0, str(LIB / "naming/convention/intf/src/product/config"))
for branch in ("generators/code/common/src/product/python",
               "generators/code/defscodegen/intf/src/product/python",
               "generators/code/defscodegen/impl/src/product/python",
               "generators/code/defscodegen/cli/src/product/python"):
    sys.path.insert(0, str(TOOL / branch))

from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import main

uri = 'https://defs.dev.algites.eu/api/xmldefs/example/contracts/base_1.xsd'
xsd = f'''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" targetNamespace="{uri}">
<xs:complexType name="BaseType"><xs:sequence><xs:element name="Inherited" type="xs:string"/></xs:sequence></xs:complexType></xs:schema>'''
def test_public_python_defs_cli_resolves_xsd_and_contract_from_wheel(tmp_path, monkeypatch):
    """Dependency archives supply source definitions and already compiled contracts, but are not generated."""
    dirname = str(tmp_path)
    t=Path(dirname); root=t/'repo'; artifact=root/'sample'/'intf'
    artifact.mkdir(parents=True); (artifact/'modustro-artifact.yml').write_text('identifier: test\n')
    child=artifact/'src/product/xmldefs/example/contracts/child_1.xsd'
    child.parent.mkdir(parents=True)
    child.write_text(f'''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" xmlns:base="{uri}" targetNamespace="https://defs.dev.algites.eu/api/xmldefs/example/contracts/child_1.xsd">
      <xs:import namespace="{uri}" schemaLocation="{uri}"/>
      <xs:complexType name="ChildType"><xs:complexContent><xs:extension base="base:BaseType">
      <xs:sequence><xs:element name="ChildField" type="xs:string"/></xs:sequence>
      </xs:extension></xs:complexContent></xs:complexType></xs:schema>''')
    wheel=t/'dependency-1.0-py3-none-any.whl'
    with ZipFile(wheel,'w') as z:
        z.writestr('example/contracts/base_1.xsd', xsd)
        z.writestr('eu/algites/lib/naming/convention/base_type.py',f'''from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.binding.xml.ain_xml_object_definition_kind import AInXmlObjectDefinitionKind

@AIcdDataObject()
@AIaDataObjectXmlSchema(definition_kind=AInXmlObjectDefinitionKind.TYPE, namespace={uri!r}, namespace_local_name="BaseType")
class BaseType(AIiDataObject, abstract=True):

    def getInherited(self) -> str:
        raise NotImplementedError
''')
    naming = LIB / 'naming/convention/profile/algites/src/product/config/eu/algites/lib/naming/convention/sourcecode'
    profile = TOOL / 'generators/code/profile/algites/src/product/config/eu/algites/lib/naming/convention/sourcecode'
    monkeypatch.syspath_prepend(str(TOOL / 'generators/code/defscodegen/intf/src/product/jsondefs'))
    args=[f'--repository-root={root}',
          '--input-schema-naming-convention:xmldefs=algites-xmldef-schema-versioned-file-name_1',
          '--input-schema-identity-from-identifier-naming-convention:xmldefs=algites-xmldef-schema-versioned-identity_1',
          f'--naming-conventions-file:xmldefs={naming / "algites-xmldef-name-conventions.yml"}',
          f'--naming-conventions-file:sourcecode={naming / "algites-python-name-conventions.yml"}',
          f'--naming-conventions-file:codegen_common={profile / "algites-python-common-codegen-conventions.yml"}',
          f'--naming-conventions-file:codegen_defs={profile / "algites-python-defs-codegen-conventions.yml"}',
          '--dointf-naming-convention=algites-python-gen-intf-versioned-file-name_1',
          '--output-enum-technology-naming-convention=algites-python-gen-enum-versioned-file-name_1',
          '--defs-input-paths:xmldefs=sample/intf/src/product/xmldefs',
          f'--defs-dependency-paths={wheel}',
          '--dointf-output-dir=sample/intf/src/product/python.gen',
          '--common-codegen-naming-convention=algites-python-codegen-common_1',
          '--defs-codegen-naming-convention=algites-python-defscodegen-standard_1']
    assert main(args) == 0
    out=artifact/'src/product/python.gen/example/contracts'
    generated = sorted(out.glob('*.py'))
    assert {p.name for p in generated} == {'aiig_child_type_1.py'}
    # The external wheel fixture is parsed without importing it by Codegen.
    # Load a real Python parent to verify that the generated class inherits it.
    import importlib
    installed = tmp_path / 'installed_dependency'
    with ZipFile(wheel) as dependency:
        dependency.extractall(installed)
    monkeypatch.syspath_prepend(str(installed))
    module_name = 'eu.algites.lib.naming.convention.base_type'
    monkeypatch.delitem(sys.modules, module_name, raising=False)
    BaseType = importlib.import_module(module_name).BaseType
    monkeypatch.syspath_prepend(str(artifact / 'src/product/python.gen'))
    for module in tuple(sys.modules):
        if module == 'example' or module.startswith('example.'):
            monkeypatch.delitem(sys.modules, module)
    try:
        child_contract = importlib.import_module('example.contracts.aiig_child_type_1').AIigChildType_1
        assert issubclass(child_contract, BaseType)
        assert callable(child_contract.getChildField)
        assert child_contract.getInherited is BaseType.getInherited
    finally:
        for module in tuple(sys.modules):
            if module == 'example' or module.startswith('example.'):
                sys.modules.pop(module)
        sys.modules.pop(module_name, None)
    # Neither the imported parent XML model nor its annotated contracts are
    # generation inputs: do not create duplicate inherited interfaces.
    assert not any('base_type' in file.name for file in generated)
    assert not (artifact / 'src/product/java.gen').exists()
    # Dry-run mode must succeed with identical wheel dependency resolution.
    assert main([*args, '--check']) == 0


def test_canonical_schema_materialized_from_archive(tmp_path, monkeypatch):
    import importlib.resources
    from zipfile import Path as ArchivePath
    from eu.algites.tool.codegen.defs.impl.cli._standard_cli import _canonical_schema

    run = tmp_path / 'run'
    (run / 'tmp').mkdir(parents=True)
    name = 'canonical-model_1.jsondef.schema.json'
    payload = (TOOL / 'generators/code/defscodegen/intf/src/product/jsondefs'
               / 'eu/algites/tool/codegen/defs/model' / name).read_bytes()
    with ZipFile(tmp_path / 'schema.zip', 'w') as archive:
        archive.writestr('model/' + name, payload)
    with ZipFile(tmp_path / 'schema.zip') as archive:
        monkeypatch.setattr(importlib.resources, 'files', lambda _package: ArchivePath(archive, 'model/'))
        result = _canonical_schema(run)
        assert result == run / 'tmp' / name
        assert result.read_bytes() == payload


def test_defs_settings_ignore_unselected_checkout(tmp_path, monkeypatch):
    import importlib.resources
    from eu.algites.tool.codegen.defs.impl.cli._layered_settings import expand

    resource = Path('eu/algites/tool/codegen/defs')
    installed = tmp_path / 'resources' / resource
    installed.mkdir(parents=True)
    (installed / 'defscodegen-python-default.settings').write_text('--check=false\n')
    checkout = tmp_path / 'generators/code/defscodegen/intf/src/product/config' / resource
    checkout.mkdir(parents=True)
    (checkout / 'defscodegen-python.settings').write_text(
        '--common-codegen-naming-convention=unselected-checkout-common\n'
        '--defs-codegen-naming-convention=unselected-checkout-defs\n')
    monkeypatch.chdir(tmp_path)
    monkeypatch.setattr(importlib.resources, 'files', lambda _package: installed)
    monkeypatch.setattr(sys, 'path', [str(tmp_path / 'resources')])
    actual = expand([], 'defscodegen', 'python', 'defs')
    assert '--check=false' in actual
    assert all('unselected-checkout' not in option for option in actual)
