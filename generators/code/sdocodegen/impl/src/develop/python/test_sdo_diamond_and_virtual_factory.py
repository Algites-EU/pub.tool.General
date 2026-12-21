from eu.algites.lib.data.smartdataobject.ain_sdo_field_value_loading_mode import AInSdoFieldValueLoadingMode
"""Diamond-inherited SDO contracts retain all parents and their concrete runtime identity."""
import importlib
from eu.algites.lib.common.techbase.annotation.ais_annotation_registry import AIsAnnotationRegistry
from pathlib import Path

from explicit_sdo_fixture import configured_service, explicit_generic_manifest
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.aicd_data_object_field import AIcdDataObjectField
from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.smartdataobject.impl.common.ais_smart_data_object_factory import AIsSmartDataObjectFactory
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_binding_registry import AIcSmartDataObjectBindingRegistry


def test_diamond_contract_generated_and_constructed(tmp_path, monkeypatch):
    package = 'sdo_diamond_case'
    folder = tmp_path / package
    folder.mkdir()
    (folder / '__init__.py').write_text('')
    contracts = {
        'A': ('AIiDataObject', None, 'Name'),
        'B': ('AIigA_1', 'A', 'B'),
        'C': ('AIigA_1', 'A', 'C'),
        'D': ('AIigB_1, AIigC_1', 'B', 'D'),
    }
    for suffix, (parent, _, field) in contracts.items():
        if suffix == 'A':
            imports = 'from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject\n'
        elif suffix == 'D':
            imports = 'from .aiig_b_1 import AIigB_1\nfrom .aiig_c_1 import AIigC_1\n'
        else:
            imports = 'from .aiig_a_1 import AIigA_1\n'
        name = f'AIig{suffix}_1'
        (folder / f'aiig_{suffix.lower()}_1.py').write_text(
            imports + 'from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject\n'
            'from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField\n'
            '@AIcdDataObject()\n'
            f'class {name}({parent}):\n'
            f'    @AIaDataObjectField(dataFieldName={field!r})\n'
            f'    def get{field}(self): raise NotImplementedError\n')
    monkeypatch.syspath_prepend(str(tmp_path))
    generator = configured_service()
    for suffix in contracts:
        module = importlib.import_module(f'{package}.aiig_{suffix.lower()}_1')
        result = generator.generate(getattr(module, f'AIig{suffix}_1'))
        for source in (result.mutable_interface, result.implementation):
            path = tmp_path / source.relative_path
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(source.source)
    mutable_b = importlib.import_module(f'{package}.aiigd_b_1').AIigdB_1
    mutable_c = importlib.import_module(f'{package}.aiigd_c_1').AIigdC_1
    cls = importlib.import_module(f'{package}.aicgd_d_1').AIcgdD_1
    value = cls()
    assert isinstance(value, mutable_b) and isinstance(value, mutable_c)
    value.setName('shared')
    value.setB('b')
    value.setC('c')
    value.setD('d')
    assert value.getName() == 'shared'
    mapping = value.getRawValues()
    assert mapping['Name'] == 'shared'
    registry = AIcSmartDataObjectBindingRegistry.builder().register(cls).build()
    duplicate = AIsSmartDataObjectFactory.fromImplementationData(cls, mapping, registry)
    assert duplicate.getName() == 'shared'
    assert duplicate.getD() == 'd'
    annotation = AIsAnnotationRegistry.getDeclaredAnnotation(type(duplicate), AIcdDataObject)
    assert annotation is not None
    assert annotation.setter_inheritance_policy is not None
