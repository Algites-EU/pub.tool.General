"""Nominal service contract checks independent of generated model imports."""
import pytest
from eu.algites.tool.codegen.sdo.aii_sdo_codegen_service import AIiSdoCodegenService
from eu.algites.tool.codegen.sdo.impl.standard.aic_sdo_codegen_service import AIcSdoCodegenService


def test_concrete_service_implements_nominal_contract():
    assert isinstance(AIcSdoCodegenService(), AIiSdoCodegenService)


def test_incomplete_service_is_rejected():
    with pytest.raises(TypeError):
        class AIcIncompleteService(AIiSdoCodegenService):
            pass
