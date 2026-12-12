"""The SDO API reports its own contract failures without relying on SDO implementation resources."""
import pytest

from eu.algites.tool.codegen.common.ais_common_codegen_diagnostic_ids import AIsCommonCodegenDiagnosticIds
from eu.algites.tool.codegen.common.aix_codegen_fatal_exception import AIxCodegenFatalException
from eu.algites.tool.codegen.sdo.aicd_generated_sdo_source import AIcdGeneratedSdoSource


def test_missing_generated_identity_uses_common_catalog():
    source = AIcdGeneratedSdoSource('Example', 'example.py', '')
    with pytest.raises(AIxCodegenFatalException) as caught:
        _ = source.primary_type
    assert caught.value.definition_id == AIsCommonCodegenDiagnosticIds.Fatal.F00011__GENERATED_TYPE_IDENTITY_IS_MISSING
    assert caught.value.message == 'Generated SDO type identity is missing'
    assert caught.value.hint


def test_present_generated_identity_is_returned():
    source = AIcdGeneratedSdoSource('Example', 'example.py', '', fully_qualified_type_name='example.Example')
    assert source.primary_type is source
