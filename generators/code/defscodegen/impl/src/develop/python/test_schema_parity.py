"""Parity of the current canonical Defs frontends (not the removed legacy API).

The independent JSONDEFS, YAMLDEFS and XMLDEFS readers must retain the same
ordered member contract when equivalent schema declarations are supplied.
The historical test imported ``defs.old`` and could not be collected at all;
this test exercises the production canonical frontends instead.
"""
from __future__ import annotations

from pathlib import Path
import sys

import pytest
import yaml

TOOL = next(path for path in Path(__file__).resolve().parents
            if path.name == 'pub.tool.General')
for root in ('common', 'defscodegen/intf', 'defscodegen/impl'):
    path = TOOL / 'generators/code' / root / 'src/product/python'
    if str(path) not in sys.path:
        sys.path.insert(0, str(path))

from eu.algites.tool.codegen.common.naming_profiles import resolve_codegen_naming_profiles
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    AIngSourceInputKind_1 as SourceKind,
)
from eu.algites.tool.codegen.defs.impl.standard.canonical_model_merger import (
    AIcDefsCodegenCanonicalModelMerger,
)
from eu.algites.tool.codegen.defs.impl.standard.canonical_schema_frontend import (
    AIcDefsCodegenCanonicalSchemaFrontend,
)


def frontend():
    """Load the source-controlled production Algites codegen naming profile."""
    config = TOOL / ('generators/code/profile/algites/src/product/config/'
                     'eu/algites/lib/naming/convention/sourcecode')
    common = yaml.safe_load((config / 'algites-java-common-codegen-conventions.yml').read_text())
    defs = yaml.safe_load((config / 'algites-java-defs-codegen-conventions.yml').read_text())
    names = resolve_codegen_naming_profiles(common, 'algites-java-codegen-common_1',
                                           defs, 'algites-java-defscodegen-standard_1')
    return AIcDefsCodegenCanonicalSchemaFrontend(names)


FIELDS = ('zeta', 'alpha', 'mu')


def object_schema():
    return {
        '$id': 'urn:parity:current:1',
        'type': 'object',
        'properties': {
            'zeta': {'type': 'string'},
            'alpha': {'type': 'integer'},
            'mu': {'type': 'boolean'},
        },
        'required': list(FIELDS),
    }


XML_SCHEMA = '''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
  <xs:complexType name="ParityRoot"><xs:sequence>
    <xs:element name="zeta" type="xs:string"/>
    <xs:element name="alpha" type="xs:integer"/>
    <xs:element name="mu" type="xs:boolean"/>
  </xs:sequence></xs:complexType>
</xs:schema>'''


def members(root):
    """Extract the semantic order and scalar kinds without source provenance."""
    return tuple((member.name, member.structure.kind,
                  getattr(member.structure, 'resolution_terminal_type_node_kind', None))
                 for member in root.structure.children)


@pytest.mark.parametrize('kind', [SourceKind.JSONDEFS, SourceKind.YAMLDEFS])
def test_canonical_json_yaml_schema_order_and_values(kind):
    parser = frontend()
    result = parser.load_json_or_yaml(object_schema(), 'parity-root_1.schema.json',
                                      kind, root_name='ParityRoot')
    assert result.name == 'ParityRoot'
    assert tuple(member[0] for member in members(result)) == FIELDS
    assert len({member[2] for member in members(result)}) == len(FIELDS)
    assert kind in result.source_bindings


def test_canonical_xml_matches_json_yaml_member_order():
    parser = frontend()
    json_root = parser.load_json_or_yaml(object_schema(), 'parity-root_1.jsondef.schema.json',
                                         SourceKind.JSONDEFS, root_name='ParityRoot')
    yaml_root = parser.load_json_or_yaml(object_schema(), 'parity-root_1.yamldef.schema.json',
                                         SourceKind.YAMLDEFS, root_name='ParityRoot')
    (xml_root,) = parser.load_xsd(XML_SCHEMA, 'parity-root_1.xsd')
    assert members(json_root) == members(yaml_root) == members(xml_root)
    assert tuple(member[0] for member in members(xml_root)) == FIELDS


def test_json_and_yaml_merged_bindings_do_not_drop_provenance():
    parser = frontend()
    roots = [parser.load_json_or_yaml(object_schema(), f'parity-root_1.{name}.schema.json',
                                      kind, root_name='ParityRoot')
             for name, kind in [('jsondef', SourceKind.JSONDEFS),
                                ('yamldef', SourceKind.YAMLDEFS)]]
    (merged,) = AIcDefsCodegenCanonicalModelMerger.merge(roots)
    assert members(merged) == members(roots[0])
    assert SourceKind.JSONDEFS in merged.source_bindings
    assert SourceKind.YAMLDEFS in merged.source_bindings


def test_conflicting_field_order_is_not_silently_merged():
    parser = frontend()
    first = parser.load_json_or_yaml(object_schema(), 'one.jsondef.schema.json',
                                     SourceKind.JSONDEFS, root_name='ParityRoot')
    other = object_schema()
    other['properties'] = {'alpha': {'type': 'integer'},
                           'zeta': {'type': 'string'},
                           'mu': {'type': 'boolean'}}
    second = parser.load_json_or_yaml(other, 'two.yamldef.schema.json',
                                      SourceKind.YAMLDEFS, root_name='ParityRoot')
    with pytest.raises(ValueError, match='Conflicting canonical definitions'):
        AIcDefsCodegenCanonicalModelMerger.merge([first, second])
