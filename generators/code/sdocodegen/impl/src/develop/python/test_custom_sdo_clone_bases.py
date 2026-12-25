"""Optional SDO base classes preserve defaults and permit custom runtime inheritance."""
from __future__ import annotations

import sys
from types import ModuleType
import pytest

from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object import AIcSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy
from eu.algites.tool.codegen.sdo.impl.standard.aic_sdo_codegen_service import AIcSdoCodegenService
from eu.algites.tool.codegen.common.aix_codegen_validation_exception import AIxCodegenValidationException
from explicit_sdo_fixture import AItcConfiguredSdoGenerator


@AIcdDataObject()
class AIigPerson_1(AIiDataObject, abstract=True):

    @AIaDataObjectField(dataFieldName='name')
    def getName(self) -> str: ...


AIigPerson_1.__module__ = 'example.custombases'


def generate_with(service):
    fixture = AItcConfiguredSdoGenerator()
    return service.generate(AIigPerson_1, naming=fixture._naming(AIigPerson_1))


def test_default_base_output_is_unchanged():
    result = generate_with(AIcSdoCodegenService())
    source = result.implementation.source
    assert "AIiTypedSmartDataObject" in result.mutable_interface.source
    assert 'from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject' in source
    assert 'from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_proxy import AIcSmartDataObjectProxy' in source
    assert 'class ROP(AIcSmartDataObjectProxy,' in source


def test_user_subclasses_are_imported_and_selected(monkeypatch):
    module = ModuleType('example_sdo_custom')

    class CustomSdoBase(AIcTypedSmartDataObject, abstract=True):
        pass

    class CustomRopBase(AIcSmartDataObjectProxy):
        pass

    module.CustomSdoBase = CustomSdoBase
    module.CustomRopBase = CustomRopBase
    monkeypatch.setitem(sys.modules, module.__name__, module)
    service = AIcSdoCodegenService('example_sdo_custom.CustomSdoBase',
                                   'example_sdo_custom.CustomRopBase')
    source = generate_with(service).implementation.source
    assert 'from example_sdo_custom import CustomSdoBase' in source
    assert 'from example_sdo_custom import CustomRopBase' in source
    assert 'class ROP(CustomRopBase,' in source
    assert 'class AIcgdPerson_1(CustomSdoBase,' in source


def test_non_sdo_parent_is_rejected(monkeypatch):
    module = ModuleType('example_sdo_invalid')
    module.Wrong = dict
    monkeypatch.setitem(sys.modules, module.__name__, module)
    with pytest.raises(AIxCodegenValidationException, match='must extend'):
        AIcSdoCodegenService('example_sdo_invalid.Wrong')


def test_common_base_is_rejected():
    with pytest.raises(AIxCodegenValidationException, match='AIcTypedSmartDataObject'):
        AIcSdoCodegenService(AIcSmartDataObject.__module__ + '.AIcSmartDataObject')


@pytest.mark.parametrize('a_name,a_expected', [
    ('missing_sdo_test_module.Base', 'ALG-CDG-SDO-ERR-00183'),
    ('example_sdo_diagnostics.Missing', 'ALG-CDG-SDO-ERR-00183'),
    ('example_sdo_diagnostics.Value', 'ALG-CDG-SDO-ERR-00186'),
    ('example_sdo_diagnostics.Wrong', 'ALG-CDG-SDO-ERR-00055'),
])
def test_base_diagnostic_identity(monkeypatch, a_name, a_expected):
    loc_module = ModuleType('example_sdo_diagnostics')
    loc_module.Value = 42
    loc_module.Wrong = dict
    monkeypatch.setitem(sys.modules, loc_module.__name__, loc_module)
    with pytest.raises(AIxCodegenValidationException) as loc_failure:
        AIcSdoCodegenService(a_name)
    assert loc_failure.value.definition_id == a_expected


def test_base_transitive_import_failure(monkeypatch, tmp_path):
    (tmp_path / 'broken_sdo_base.py').write_text('import missing_sdo_transitive_dependency\n')
    monkeypatch.syspath_prepend(str(tmp_path))
    with pytest.raises(AIxCodegenValidationException) as loc_failure:
        AIcSdoCodegenService('broken_sdo_base.Base')
    assert loc_failure.value.definition_id == 'ALG-CDG-SDO-ERR-00185'
    assert isinstance(loc_failure.value.__cause__, ModuleNotFoundError)
