"""Regression tests for the generated CHOICE and live canonical SDO bridge."""
from __future__ import annotations

import json
from pathlib import Path

import pytest

from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    AIcgdType_1, AIcgdResolutionTerminalTypeNode_1, AIngResolutionTerminalTypeNodeKind_1, AIngDefinitionOrigin_1,
    AIngSourceInputKind_1, AIcgdSourceBinding_1,
    _bindings_object, _bindings_mapping, _schema_choice_from_field,
)
from test_canonical_schema_frontend import frontend
from eu.algites.tool.codegen.defs.impl.standard.canonical_contract_payload import _generated_data_tree


TOOL = Path(__file__).resolve().parents[7]
LIB = TOOL.parent / 'pub.lib.General'
BOOTSTRAP_READ = TOOL / 'generators/code/defscodegen/intf/src/product'
BOOTSTRAP_SDO = TOOL / 'generators/code/defscodegen/intf/src/product'


def test_bootstrap_choice_variants_are_generated_sdo_types():
    """Each choice has independent read and mutable roots and SDO alternatives."""
    from eu.algites.lib.data.smartdataobject.impl.common.ais_smart_data_object_choice import choice_variants
    from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_symbols import generated_selected_type
    for name, getter in [('Type', 'getContent'), ('Element', 'getStructure'),
                         ('ElementList', 'getChildrenList')]:
        contract = _schema_choice_from_field(name, getter)
        for variant in choice_variants(contract):
            implementation = generated_selected_type('eu.algites.tool.codegen.defs.model', variant_contract=variant)
            assert issubclass(implementation, variant)
            assert issubclass(variant, contract)
    scalar = AIcgdResolutionTerminalTypeNode_1(AIngResolutionTerminalTypeNodeKind_1.STRING)
    owner = AIcgdType_1('urn:here', 'Here', AIngDefinitionOrigin_1.NATIVE_DECLARATION, structure=scalar)
    variant = owner.getContent()
    assert variant is owner._getRaw_Content()
    assert variant is not None
    assert variant is not variant.getReadOnlyProxy()


def test_generated_type_content_preserves_both_variants_and_wire_names():
    """An alternative is selected once; serialization uses its declared field."""
    scalar = AIcgdResolutionTerminalTypeNode_1(AIngResolutionTerminalTypeNodeKind_1.STRING)
    structured = AIcgdType_1('urn:test', 'Test', AIngDefinitionOrigin_1.NATIVE_DECLARATION,
                               structure=scalar)
    referenced = AIcgdType_1('urn:ref', 'Ref', AIngDefinitionOrigin_1.NATIVE_DECLARATION,
                               target_identity='urn:test')
    assert structured.structure is scalar
    assert _generated_data_tree(structured)['content']['structure']['ResolutionTerminalTypeNode']['resolution_terminal_type_node_kind'] == 'STRING'
    assert referenced.target_identity == 'urn:test'
    assert _generated_data_tree(referenced)['content'] == {'target_identity': 'urn:test'}


def test_source_bindings_assigns_full_required_list_in_one_operation():
    """Do not insert an invalid transient empty BindingList into generated SDO."""
    source = AIcgdSourceBinding_1('a.json', '#/properties/v', 'properties')
    bindings = _bindings_object({AIngSourceInputKind_1.JSONDEFS: [source]})
    assert _bindings_mapping(bindings)[AIngSourceInputKind_1.JSONDEFS] == (source,)


def test_actual_naming_json_can_create_generated_key_definitions():
    """Guard the exact first-stage bootstrap crash in canonical Element.__init__."""
    source = LIB / ('naming/convention/model/src/product/jsondefs/eu/algites/lib/'
                    'naming/convention/common-naming-conventions_1.jsondef.schema.json')
    from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
        AIngSourceInputKind_1 as SourceKind,
    )
    roots = frontend().load_json_or_yaml_types(
        json.loads(source.read_text(encoding='utf-8')), str(source), SourceKind.JSONDEFS)
    assert any(node.name == 'VariableConventions' for node in roots)
