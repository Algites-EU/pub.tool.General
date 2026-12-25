"""Regression cases for cross-artifact writable generic inheritance."""
from __future__ import annotations
from eu.algites.lib.data.dataobject.jsondefs.aia_data_object_json_schema import AIaDataObjectJsonSchema
import importlib
import sys
from pathlib import Path
import pytest
from explicit_sdo_fixture import configured_service, explicit_generic_manifest


def _write(folder: Path, module: str, body: str):
    target = folder / f'{module}.py'
    target.write_text(body, encoding='utf-8')


def _emit(folder: Path, generated):
    for item in (generated.mutable_interface, generated.implementation):
        target = folder / item.relative_path
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(item.source, encoding='utf-8')


def test_nested_generic_setter_refinement_and_mutable_inheritance(tmp_path, monkeypatch):
    package = 'setter_scope_' + tmp_path.name.replace('-', '_')
    root = tmp_path / package
    root.mkdir()
    (root / '__init__.py').touch()
    _write(root, 'aiig_a', '''from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.jsondefs.aia_data_object_json_schema import AIaDataObjectJsonSchema
@AIcdDataObject()
@AIaDataObjectJsonSchema(schema_id='sample.a', schema_version=1)
class AIigA(AIiDataObject, abstract=True):
    pass
''')
    _write(root, 'aiig_b', '''from .aiig_a import AIigA
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.jsondefs.aia_data_object_json_schema import AIaDataObjectJsonSchema
@AIcdDataObject()
@AIaDataObjectJsonSchema(schema_id='sample.b', schema_version=1)
class AIigB(AIigA, abstract=True):
    pass
''')
    _write(root, 'aiig_c', '''from __future__ import annotations
from .aiig_a import AIigA
from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.jsondefs.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
@AIcdDataObject()
@AIaDataObjectJsonSchema(schema_id='sample.c', schema_version=1)
class AIigC(AIiDataObject, abstract=True):
    pass
    @AIaDataObjectField(dataFieldName='A')
    def getA(self) -> list[AIigA]: ...
''')
    _write(root, 'aiig_d', '''from __future__ import annotations
from .aiig_c import AIigC
from .aiig_b import AIigB
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.jsondefs.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
@AIcdDataObject()
@AIaDataObjectJsonSchema(schema_id='sample.d', schema_version=1)
class AIigD(AIigC, abstract=True):
    pass
    @AIaDataObjectField(dataFieldName='A')
    def getA(self) -> list[AIigB]: ...
''')
    monkeypatch.syspath_prepend(str(tmp_path))
    classes = [getattr(importlib.import_module(f'{package}.aiig_{key.lower()}'), f'AIig{key}')
               for key in 'ABCD']
    generator = configured_service()
    results = [generator.generate(cls) for cls in classes]
    for generated in results:
        _emit(tmp_path, generated)
    mutable = importlib.import_module(package + '.aiigd_d').AIigdD
    mutable_parent = importlib.import_module(package + '.aiigd_c').AIigdC
    concrete = importlib.import_module(package + '.aicgd_d').AIcgdD
    nested = importlib.import_module(package + '.aicgd_b').AIcgdB
    assert issubclass(mutable, mutable_parent)
    assert issubclass(concrete, mutable)
    instance, value = concrete(), nested()
    instance.getA().append(value)
    assert instance.getA()[0] is value
    assert 'AIigdC[TAItem]' in results[3].mutable_interface.source
    assert 'def setA(self, a_value: list[TA])' not in results[3].mutable_interface.source
    assert "AIigdD['AIigdB']" in results[3].implementation.source


def test_fixed_setter_rejects_refined_getter(tmp_path, monkeypatch):
    from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
    from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
    from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
    from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy as Policy
    @AIcdDataObject()
    class AIigA(AIiDataObject, abstract=True):
        # Only annotated DataObjects (or their neutral descendants) may have
        # writable SDO counterparts. This regression is about fixed setters,
        # not about unannotated auxiliary types.
        pass
    class AIigB(AIigA, abstract=True):
        pass
    @AIcdDataObject()
    @AIaDataObjectJsonSchema(schema_id='fixed.c', schema_version=1)
    class AIigC(AIiDataObject, abstract=True):
        @AIaDataObjectField(dataFieldName='A', setter_inheritance_policy=Policy.INHERIT_AS_FIXED_PARAMETER)
        def getA(self) -> AIigA: ...
    @AIcdDataObject()
    @AIaDataObjectJsonSchema(schema_id='fixed.d', schema_version=1)
    class AIigD(AIigC, abstract=True):
        @AIaDataObjectField(dataFieldName='A')
        def getA(self) -> AIigB: ...
    for cls in (AIigA, AIigB, AIigC, AIigD):
        cls.__module__ = 'fixture.module'
    AIigC.getA.__annotations__['return'] = AIigA
    AIigD.getA.__annotations__['return'] = AIigB
    with pytest.raises(ValueError, match='fixed inherited setter'):
        configured_service().generate(AIigD)


def test_fixed_lists_are_mutable_and_inherited_in_python(tmp_path, monkeypatch):
    """Fixed SDO interfaces retain concrete list item types and allow mutation."""
    package = 'fixed_mutable_' + tmp_path.name.replace('-', '_')
    root = tmp_path / package
    root.mkdir()
    (root / '__init__.py').touch()
    _write(root, 'aiig_fixed_item_1', '''from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
@AIcdDataObject()
class AIigFixedItem_1(AIiDataObject, abstract=True):
    pass
    @AIaDataObjectField(dataFieldName='Name')
    def getName(self) -> str: ...
''')
    _write(root, 'aiig_fixed_parent_1', '''from __future__ import annotations
from .aiig_fixed_item_1 import AIigFixedItem_1
from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList
from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy as Policy
@AIcdDataObject(setter_inheritance_policy=Policy.INHERIT_AS_FIXED_PARAMETER)
class AIigFixedParent_1(AIiDataObject, abstract=True):
    pass
    @AIaDataObjectField(dataFieldName='Items')
    def getItemsList(self) -> AIiMultiMappedList[AIigFixedItem_1]: ...
    @AIaDataObjectField(dataFieldName='Labels')
    def getLabelsList(self) -> list[str]: ...
    @AIaDataObjectField(dataFieldName='Item')
    def getItem(self) -> AIigFixedItem_1: ...
''')
    _write(root, 'aiig_fixed_child_1', '''from .aiig_fixed_parent_1 import AIigFixedParent_1
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
@AIcdDataObject()
class AIigFixedChild_1(AIigFixedParent_1, abstract=True):
    pass
    @AIaDataObjectField(dataFieldName='Description')
    def getDescription(self) -> str: ...
''')
    monkeypatch.syspath_prepend(str(tmp_path))
    names = [('aiig_fixed_item_1', 'AIigFixedItem_1'),
             ('aiig_fixed_parent_1', 'AIigFixedParent_1'),
             ('aiig_fixed_child_1', 'AIigFixedChild_1')]
    contracts = [getattr(importlib.import_module(package + '.' + module), klass)
                 for module, klass in names]
    service = configured_service()
    naming = service._naming(contracts[0])
    generated = [service.service.generate(contract, naming=naming)
                 for contract in contracts]
    for result in generated:
        _emit(tmp_path, result)
        for source in (result.mutable_interface.source, result.implementation.source):
            compile(source, '<fixed SDO>', 'exec')
    mutable_parent = generated[1].mutable_interface.source
    assert 'TypeVar(' not in mutable_parent
    assert 'AIiMultiMappedList[AIigdFixedItem_1]' in mutable_parent
    # Scalar lists remain available through the read contract in Python.
    # The fixed nested MultiMappedList is explicitly typed by the SDO interface.
    assert 'def setItem(self,' in mutable_parent
    from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList
    from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList
    implementation_module = importlib.import_module(package + '.aicgd_fixed_parent_1')
    item_module = importlib.import_module(package + '.aicgd_fixed_item_1')
    child_module = importlib.import_module(package + '.aicgd_fixed_child_1')
    from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
    mutable_parent_type = importlib.import_module(package + '.aiigd_fixed_parent_1').AIigdFixedParent_1
    mutable_child_type = importlib.import_module(package + '.aiigd_fixed_child_1').AIigdFixedChild_1
    parent_type = implementation_module.AIcgdFixedParent_1
    child_type = child_module.AIcgdFixedChild_1
    assert issubclass(child_type, mutable_child_type)
    assert issubclass(child_type, mutable_parent_type)
    assert child_type.__bases__[0] is AIcTypedSmartDataObject
    assert parent_type.__bases__[0] is AIcTypedSmartDataObject
    assert not issubclass(child_type, parent_type)
    child = child_type()
    child.setDescription('child')
    assert child.getReadOnlyProxy().getDescription() == 'child'
    assert isinstance(child.getReadOnlyProxy(), contracts[2])
    item = item_module.AIcgdFixedItem_1()
    item.setName('a')
    for container in (implementation_module.AIcgdFixedParent_1(),
                      child_module.AIcgdFixedChild_1()):
        container.setItem(item)
        entries = container.getItemsList()
        assert isinstance(entries, AIiMultiMappedList)
        entries.append(item)
        entries[0] = item
        labels = container.getLabelsList()
        assert isinstance(labels, AIiBoundedList)
        labels.append('first')
        labels[0] = 'second'
        assert labels[0] == 'second'
