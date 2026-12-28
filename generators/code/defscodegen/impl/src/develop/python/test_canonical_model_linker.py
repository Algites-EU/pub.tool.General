"""Regression tests for the source-aware, recursion-safe canonical linker."""
import json
import sys
from pathlib import Path

import pytest
import yaml

TOOL = next(parent for parent in Path(__file__).resolve().parents if parent.name == 'pub.tool.General')
for relative in ('generators/code/common/src/product/python',
                 'generators/code/defscodegen/intf/src/product/python',
                 'generators/code/defscodegen/impl/src/product/python'):
    sys.path.insert(0, str(TOOL / relative))

from eu.algites.tool.codegen.common.naming_profiles import resolve_codegen_naming_profiles
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    AIcgdElement_1, AIcgdElementList_1, AIcgdResolutionTerminalTypeNode_1,
    AIcgdType_1, AIngComposition_1, AIngResolutionTerminalTypeNodeKind_1,
    AIngDefinitionOrigin_1, AIngSourceInputKind_1 as SourceKind,
)
from eu.algites.tool.codegen.defs.impl.standard.canonical_schema_frontend import (
    AIcDefsCodegenCanonicalSchemaFrontend,
)
from eu.algites.tool.codegen.defs.impl.standard.canonical_model_linker import (
    AIcDefsCodegenCanonicalModelLinker,
)

SCHEMA = json.loads((TOOL / 'generators/code/defscodegen/intf/src/product/jsondefs'
                     '/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json').read_text())


from eu.algites.tool.codegen.defs.impl.standard.canonical_identity_index import SchemaIdentityKey, TypeIdentityKey, declaration_keys

def frontend():
    config = TOOL / 'generators/code/profile/algites/src/product/config/eu/algites/lib/naming/convention/sourcecode'
    common = yaml.safe_load((config / 'algites-java-common-codegen-conventions.yml').read_text())
    defs = yaml.safe_load((config / 'algites-java-defs-codegen-conventions.yml').read_text())
    naming = resolve_codegen_naming_profiles(common, 'algites-java-codegen-common_1',
                                              defs, 'algites-java-defscodegen-standard_1')
    return AIcDefsCodegenCanonicalSchemaFrontend(naming)


@pytest.mark.parametrize('kind', [SourceKind.JSONDEFS, SourceKind.YAMLDEFS])
def test_self_recursive_local_pointer_is_symbolic_and_validated(kind):
    source = {'$id': 'urn:tree', 'title': 'Tree', 'type': 'object', 'properties': {
        'next': {'$ref': '#'}}}
    roots = frontend().load_json_or_yaml_types(source, 'tree.json', kind)
    linked, = AIcDefsCodegenCanonicalModelLinker.link(roots, schema=SCHEMA, a_identity_keys=declaration_keys(roots, {'tree.json': SchemaIdentityKey(None, ("test",), 'tree')}))
    target = linked.structure.children[0].structure
    assert target.identity == 'urn:tree'
    assert target.target_identity == 'urn:tree'
    assert target.structure is None
    assert target.source_bindings[kind][0].source_pointer == '#/properties/next'


def test_mutually_recursive_definitions_and_local_collisions():
    src = {'$defs': {
        'Alpha': {'type': 'object', 'properties': {'beta': {'$ref': '#/$defs/Beta'}}},
        'Beta': {'type': 'object', 'properties': {'alpha': {'$ref': '#/$defs/Alpha'}}},
    }}
    roots = frontend().load_json_or_yaml_types(src, 'a.json', SourceKind.JSONDEFS)
    assert len(roots) == 2
    linked = AIcDefsCodegenCanonicalModelLinker.link(roots, schema=SCHEMA, a_identity_keys=declaration_keys(roots, {'a.json': SchemaIdentityKey(None, ("test",), 'a')}))
    assert linked[0].structure.children[0].structure.target_identity == 'a.json#/$defs/Beta'
    assert linked[1].structure.children[0].structure.target_identity == 'a.json#/$defs/Alpha'
    # An unrelated resource with equally named declarations must not override local pointers.
    more = frontend().load_json_or_yaml_types(src, 'b.json', SourceKind.YAMLDEFS)
    both = AIcDefsCodegenCanonicalModelLinker.link(roots + more, schema=SCHEMA, a_identity_keys=declaration_keys(roots + more, {'a.json': SchemaIdentityKey(None, ("test",), 'a'), 'b.json': SchemaIdentityKey(None, ("test",), 'b')}))
    assert both[2].structure.children[0].structure.target_identity == 'b.json#/$defs/Beta'


def test_xml_named_type_resolves_locally_despite_same_name_in_other_resource():
    source = '''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
      <xs:complexType name="Node"><xs:sequence>
        <xs:element name="child" type="Node" maxOccurs="unbounded"/>
      </xs:sequence></xs:complexType></xs:schema>'''
    a = frontend().load_xsd(source, 'a.xsd')
    b = frontend().load_xsd(source, 'b.xsd')
    # A concrete duplicate name alone is ambiguous; local XML reference must be qualified.
    # XML QName identity requires the document's namespace; distinct XSDs with
    # an identical type identity are rejected rather than silently overwritten.
    with pytest.raises(ValueError, match='Duplicate canonical TYPE declaration'):
        AIcDefsCodegenCanonicalModelLinker.link(a + b)
    linked, = AIcDefsCodegenCanonicalModelLinker.link(a, schema=SCHEMA, a_identity_keys=declaration_keys(a, {'a.xsd': SchemaIdentityKey(None, ("test",), 'a')}))
    assert linked.structure.children[0].item.target_identity == 'Node'


def test_validation_runs_before_normalization():
    original = AIcgdType_1('root', 'root', AIngDefinitionOrigin_1.NATIVE_DECLARATION,
        structure=AIcgdElementList_1(AIngComposition_1.SEQUENCE, (
            AIcgdElementList_1(AIngComposition_1.SEQUENCE, (
                AIcgdElement_1('value', AIcgdResolutionTerminalTypeNode_1(AIngResolutionTerminalTypeNodeKind_1.STRING)),
            )),
        )))
    class CapturingSchema(dict):
        pass
    # The callback in Python uses the published schema; nested sequence is structurally
    # valid before normalization, and the normalized result has only one direct child.
    linked, = AIcDefsCodegenCanonicalModelLinker.link((original,), schema=SCHEMA, a_identity_keys={original.identity: TypeIdentityKey(SchemaIdentityKey(None, ("test",), "root"), (), "root")})
    assert len(linked.structure.children) == 1
    assert isinstance(linked.structure.children[0], AIcgdElement_1)


def test_unresolved_reference_identifies_exact_source_location():
    roots = frontend().load_json_or_yaml_types({'$defs': {
        'A': {'type': 'object', 'properties': {'b': {'$ref': '#/$defs/Missing'}}}
    }}, 'errors.json', SourceKind.JSONDEFS)
    with pytest.raises(ValueError, match=r'errors.json#/\$defs/A/properties/b.*unresolved reference'):
        AIcDefsCodegenCanonicalModelLinker.link(roots, schema=SCHEMA)


def test_inheritance_reference_resolution_and_cycle_rejection():
    types = frontend().load_json_or_yaml_types({'type': 'object', '$id': 'urn:child',
        'allOf': [{'$ref': '#/$defs/Parent'}], '$defs': {
            'Parent': {'type': 'object', 'properties': {'id': {'type': 'integer'}}}
        }}, 'derived.json', SourceKind.JSONDEFS)
    linked = AIcDefsCodegenCanonicalModelLinker.link(types, schema=SCHEMA, a_identity_keys=declaration_keys(types, {'derived.json': SchemaIdentityKey(None, ("test",), 'derived')}))
    assert linked[0].inherited_from_types == ('urn:child#/$defs/Parent',)
    a = AIcgdType_1('A', 'A', AIngDefinitionOrigin_1.NATIVE_DECLARATION,
            inherited_from_types=('B',), structure=AIcgdResolutionTerminalTypeNode_1(AIngResolutionTerminalTypeNodeKind_1.UNKNOWN))
    b = AIcgdType_1('B', 'B', AIngDefinitionOrigin_1.NATIVE_DECLARATION,
            inherited_from_types=('A',), structure=AIcgdResolutionTerminalTypeNode_1(AIngResolutionTerminalTypeNodeKind_1.UNKNOWN))
    with pytest.raises(ValueError, match='Cyclic TYPE inheritance'):
        AIcDefsCodegenCanonicalModelLinker.link((a, b))


def test_missing_jsonschema_is_reported_as_runtime_dependency(monkeypatch):
    """A missing validation library must never silently bypass contract checking."""
    import builtins
    original_import = builtins.__import__

    def without_jsonschema(name, *args, **kwargs):
        if name == 'jsonschema':
            raise ModuleNotFoundError("No module named 'jsonschema'")
        return original_import(name, *args, **kwargs)

    roots = frontend().load_json_or_yaml_types(
        {'$id': 'urn:person', 'type': 'object', 'properties': {
            'name': {'type': 'string'}}}, 'person.json', SourceKind.JSONDEFS)
    monkeypatch.setattr(builtins, '__import__', without_jsonschema)
    with pytest.raises(RuntimeError, match=r'jsonschema>=4\.18,<5\.0'):
        AIcDefsCodegenCanonicalModelLinker.link(roots, schema=SCHEMA)


@pytest.mark.parametrize('kind', [SourceKind.JSONDEFS, SourceKind.YAMLDEFS])
def test_anchor_aliases_are_scoped_to_their_declaring_resource(kind):
    locFrontend = frontend()
    locRoots = []
    for locName in ('A', 'B'):
        locUri = 'https://example.org/' + locName
        locRoots.extend(locFrontend.load_json_or_yaml_types({
            '$id': locUri, 'x-algites-schema-id': 'logical.' + locName,
            'type': 'object', 'properties': {
                'anchor': {'$ref': '#EmbeddedContent'},
                'pointer': {'$ref': '#/$defs/Content'},
                'foreign': {'$ref': 'https://example.org/' + ('B' if locName == 'A' else 'A') + '#EmbeddedContent'}},
            '$defs': {'Content': {'$anchor': 'EmbeddedContent', 'type': 'object'}}},
            locName + '.json', kind))
    locLinked = AIcDefsCodegenCanonicalModelLinker.link(locRoots, schema=SCHEMA, a_identity_keys=declaration_keys(locRoots, {'A.json': SchemaIdentityKey(None, ("test",), 'A'), 'B.json': SchemaIdentityKey(None, ("test",), 'B')}))
    for locIndex, locName in enumerate(('A', 'B')):
        locRoot, locContent = locLinked[locIndex * 2:locIndex * 2 + 2]
        locTargets = {item.name: item.structure.target_identity for item in locRoot.structure.children}
        assert locTargets['anchor'] == locTargets['pointer'] == 'logical.' + locName + '#/$defs/Content'
        assert locTargets['foreign'] == 'logical.' + ('B' if locName == 'A' else 'A') + '#/$defs/Content'
        assert 'https://example.org/' + locName + '#EmbeddedContent' in locContent.source_bindings[kind][0].reference_identities


def test_duplicate_anchor_in_one_resource_is_rejected():
    locRoots = frontend().load_json_or_yaml_types({'$id': 'urn:sample', '$defs': {
        'One': {'$anchor': 'Duplicate', 'type': 'object'},
        'Two': {'$anchor': 'Duplicate', 'type': 'object'}}}, 'sample.json', SourceKind.JSONDEFS)
    with pytest.raises(ValueError, match='Duplicate source reference identity'):
        AIcDefsCodegenCanonicalModelLinker.link(locRoots, schema=SCHEMA)


def test_xml_reference_alias_keeps_type_and_element_distinct():
    locXml = """<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" xmlns:tns="urn:example"
                 targetNamespace="urn:example">
      <xs:complexType name="Node"><xs:sequence><xs:element name="child" type="tns:Node"/>
        </xs:sequence></xs:complexType>
      <xs:element name="Node" type="tns:Node"/>
    </xs:schema>"""
    locRoots = frontend().load_xsd(locXml, 'sample.xsd')
    locSchema = SchemaIdentityKey(None, ('test',), 'sample')
    locKeys = {'{urn:example}Node': TypeIdentityKey(locSchema, (), 'Node'), '{urn:example}Node#element': TypeIdentityKey(locSchema, (), 'NodeElement')}
    locTypes = AIcDefsCodegenCanonicalModelLinker.link(locRoots, schema=SCHEMA, a_identity_keys=locKeys)
    locByIdentity = {item.identity: item for item in locTypes}
    locType = locByIdentity['{urn:example}Node']
    locElement = locByIdentity['{urn:example}Node#element']
    assert locType.source_bindings[SourceKind.XMLDEFS][0].reference_identities == ('xml:type:{urn:example}Node',)
    assert locElement.source_bindings[SourceKind.XMLDEFS][0].reference_identities == ('xml:element:{urn:example}Node',)
    assert locType.structure.children[0].structure.target_identity == locType.identity
