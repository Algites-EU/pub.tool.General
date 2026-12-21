"""Regression coverage for inherited setter policies and branch specialization."""
from eu.algites.lib.common.techbase.annotation.ais_annotation_registry import AIsAnnotationRegistry
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy as Policy
from eu.algites.tool.codegen.sdo.impl.standard._read_contract_fields import _data_object_fields
from explicit_sdo_fixture import configured_service
from sdo_policy_branch_fixtures.contracts_test import (
    AIigPolicyIntermediate_1, AIigPolicyJoined_1, AIigPolicyJoinedReverse_1,
    AIigPolicyGrandchild_1,
)

def test_effective_policy_is_field_local_and_survives_multiple_levels():
    assert AIsAnnotationRegistry.getDeclaredAnnotation(AIigPolicyIntermediate_1, AIcdDataObject).setter_inheritance_policy is Policy.DEFAULT
    for contract in (AIigPolicyIntermediate_1, AIigPolicyJoined_1,
                     AIigPolicyJoinedReverse_1, AIigPolicyGrandchild_1):
        fields = _data_object_fields(contract)
        assert fields['Item'].setter_inheritance_policy is Policy.INHERIT_AS_FIXED_PARAMETER
        if 'Other' in fields:
            assert fields['Other'].setter_inheritance_policy is Policy.INHERIT_AS_GENERIC_PARAMETER


def test_generic_branch_is_specialized_once():
    generator = configured_service()
    for contract in (AIigPolicyJoined_1, AIigPolicyJoinedReverse_1):
        generated = generator.generate(contract)
        source = generated.mutable_interface.source
        compile(source, '<joined mutable contract>', 'exec')
        compile(generated.implementation.source, '<joined implementation>', 'exec')
        assert "AIigdPolicyGeneric_1['AIigdPolicyItem_1'," in source
        assert source.count(' = TypeVar(') == 1
    generated = generator.generate(AIigPolicyGrandchild_1)
    source = generated.mutable_interface.source
    assert source.count(' = TypeVar(') == 1
    assert 'AIigdPolicyJoined_1[' in source
    assert "AIigdPolicyJoined_1['AIigdPolicyItem_1'," not in source
