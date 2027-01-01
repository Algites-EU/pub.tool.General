"""Regression: format projections must not become independent SDO contracts."""

import pytest

from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.dataobject.binding.json.aia_data_object_json_schema import AIaDataObjectJsonSchema
from eu.algites.tool.codegen.common.aix_codegen_validation_exception import AIxCodegenValidationException
from explicit_sdo_fixture import configured_service


@AIcdDataObject()
class AIigNeutral_1(AIiDataObject, abstract=True):
    """Canonical read-only DataObject shared by all supported schema formats."""

    __data_object_fields__ = ()


class AIigNeutralDescendant_1(AIigNeutral_1, abstract=True):
    """Legitimate schema-neutral descendant of an annotated DataObject."""


@AIaDataObjectJsonSchema(schema_id="json")
class AIigInheritedProjection_1(AIigNeutral_1, abstract=True):
    """An inherited neutral contract with only a format-local schema annotation."""


AIigNeutralDescendant_1.__module__ = 'unit.boundary.neutral_descendant'
AIigNeutral_1.__module__ = 'unit.boundary.neutral'
AIigInheritedProjection_1.__module__ = 'unit.boundary.inherited_projection'


def test_standalone_sdo_rejects_inherited_metadata_from_format_projection():
    """A format projection with no own DataObject declaration cannot be an SDO input."""
    with pytest.raises(AIxCodegenValidationException):
        configured_service().generate(AIigInheritedProjection_1)


def test_standalone_sdo_accepts_unified_annotated_contract():
    """The canonical contract is accepted without a technology role or suffix."""
    result = configured_service().generate(AIigNeutral_1)
    assert result.mutable_interface.type_name == 'AIigdNeutral_1'


def test_standalone_sdo_rejects_neutral_descendant_with_only_inherited_metadata():
    """An inherited annotation is not a declaration on the descendant."""
    with pytest.raises(AIxCodegenValidationException):
        configured_service().generate(AIigNeutralDescendant_1)


def test_standalone_sdo_accepts_explicit_multiformat_common_contract():
    """A common DataObject may itself carry JSON metadata without an extra type."""
    @AIcdDataObject()
    @AIaDataObjectJsonSchema(schema_id="json", schema_version=1)
    class AIigAnnotatedJson_1(AIigNeutral_1, abstract=True):
        pass
    AIigAnnotatedJson_1.__module__ = 'unit.boundary.annotated_json'
    assert configured_service().generate(AIigAnnotatedJson_1).mutable_interface.type_name == 'AIigdAnnotatedJson_1'
