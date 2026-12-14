"""Complete native Python frontend/merge/link/schema/normalization integration."""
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
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import AIngSourceInputKind_1 as Kind
from eu.algites.tool.codegen.defs.impl.standard.canonical_pipeline import (
    AIcDefsCodegenCanonicalPipeline, AIcdDefsCodegenSourceDocument,
)


def pipeline():
    path = TOOL / 'generators/code/profile/algites/src/product/config/eu/algites/lib/naming/convention/sourcecode'
    c = yaml.safe_load((path / 'algites-java-common-codegen-conventions.yml').read_text())
    d = yaml.safe_load((path / 'algites-java-defs-codegen-conventions.yml').read_text())
    profile = resolve_codegen_naming_profiles(c, 'algites-java-codegen-common_1',
                                               d, 'algites-java-defscodegen-standard_1')
    schema = json.loads((TOOL / 'generators/code/defscodegen/intf/src/product/jsondefs/eu/algites'
                         '/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json').read_text())
    return AIcDefsCodegenCanonicalPipeline(profile, schema)


def test_cross_technology_recursive_schema_is_merged_and_validated():
    schema = {'x-algites-schema-id': 'urn:my-model', 'title': 'Model', 'type': 'object',
              'properties': {'root': {'$ref': '#/$defs/Node'}},
              '$defs': {'Node': {'type': 'object', 'properties': {
                  'next': {'$ref': '#/$defs/Node'},
                  'value': {'type': 'string'}}}}}
    result = pipeline().process((
        AIcdDefsCodegenSourceDocument(Kind.JSONDEFS, 'tree.json', schema),
        AIcdDefsCodegenSourceDocument(Kind.YAMLDEFS, 'tree.yaml', schema)))
    assert len(result.types) == 2
    assert [t.identity for t in result.types] == ['urn:my-model', 'urn:my-model#/$defs/Node']
    assert result.types[0].structure.children[0].structure.target_identity == 'urn:my-model#/$defs/Node'
    assert result.types[1].structure.children[0].structure.target_identity == 'urn:my-model#/$defs/Node'
    assert set(result.types[1].structure.children[0].structure.source_bindings) == {Kind.JSONDEFS, Kind.YAMLDEFS}
    groups = result.payload['types'][1]['source_bindings']['SourceBindingGroup']
    assert {group['InputKind'] for group in groups} == {'JSONDEFS', 'YAMLDEFS'}
    json_group = next(group for group in groups if group['InputKind'] == 'JSONDEFS')
    assert json_group['Binding'][0]['source_resource'] == 'tree.json'


def test_xsd_named_self_recursive_type_is_linked_and_schema_validated():
    xsd = '''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
    <xs:complexType name="Node"><xs:sequence>
      <xs:element name="child" type="Node"/>
    </xs:sequence></xs:complexType></xs:schema>'''
    result = pipeline().process((AIcdDefsCodegenSourceDocument(Kind.XMLDEFS, 'tree.xsd', xsd),))
    assert result.types[0].structure.children[0].structure.target_identity == 'Node'
    groups = result.payload['types'][0]['source_bindings']['SourceBindingGroup']
    assert any(group['InputKind'] == 'XMLDEFS' for group in groups)


def test_conflict_and_unresolved_reference_prevent_result_publication():
    schema = {'$id': 'urn:a', 'title': 'A', 'type': 'object',
              'properties': {'v': {'type': 'string'}}}
    conflicting = {'$id': 'urn:a', 'title': 'A', 'type': 'object',
                   'properties': {'v': {'type': 'integer'}}}
    with pytest.raises(ValueError, match='Conflicting canonical definitions'):
        pipeline().process((AIcdDefsCodegenSourceDocument(Kind.JSONDEFS, 'a.json', schema),
                            AIcdDefsCodegenSourceDocument(Kind.YAMLDEFS, 'b.yaml', conflicting)))
    with pytest.raises(ValueError, match='unresolved reference'):
        pipeline().process((AIcdDefsCodegenSourceDocument(Kind.JSONDEFS, 'a.json',
            {'type': 'object', 'properties': {'bad': {'$ref': '#/$defs/Missing'}}}),))


def test_source_document_type_validation_and_empty_batch():
    with pytest.raises(TypeError, match='XMLDEFS'):
        AIcdDefsCodegenSourceDocument(Kind.XMLDEFS, 'bad.xsd', {})
    with pytest.raises(TypeError, match='YAMLDEFS'):
        AIcdDefsCodegenSourceDocument(Kind.YAMLDEFS, 'bad.yaml', '<schema/>')
    with pytest.raises(ValueError, match='No canonical TYPE declarations'):
        pipeline().process(())


def test_namespaced_xsd_extension_records_resolved_inheritance():
    xsd = '''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" xmlns:tns="urn:family"
                     targetNamespace="urn:family">
      <xs:complexType name="Base"><xs:sequence>
        <xs:element name="Id" type="xs:string"/>
      </xs:sequence></xs:complexType>
      <xs:complexType name="Child"><xs:complexContent>
        <xs:extension base="tns:Base"><xs:sequence>
          <xs:element name="Name" type="xs:string"/>
        </xs:sequence></xs:extension>
      </xs:complexContent></xs:complexType>
    </xs:schema>'''
    result = pipeline().process((AIcdDefsCodegenSourceDocument(Kind.XMLDEFS, 'family.xsd', xsd),))
    assert [t.identity for t in result.types] == ['{urn:family}Base', '{urn:family}Child']
    assert result.types[1].inherited_from_types == ('{urn:family}Base',)
    assert result.types[1].structure.children[0].name == 'Name'


def test_json_defs_local_inheritance_resolves_and_retains_named_declaration():
    source = {'x-algites-schema-id': 'urn:models', '$defs': {
        'Base': {'type': 'object', 'properties': {'id': {'type': 'integer'}}},
        'Child': {'type': 'object', 'allOf': [{'$ref': '#/$defs/Base'}],
                  'properties': {'name': {'type': 'string'}}}}}
    result = pipeline().process((AIcdDefsCodegenSourceDocument(Kind.JSONDEFS, 'models.json', source),))
    assert [t.identity for t in result.types] == ['urn:models#/$defs/Base', 'urn:models#/$defs/Child']
    assert result.types[1].inherited_from_types == ('urn:models#/$defs/Base',)


def test_xsd_qnames_distinguish_builtin_and_same_named_declared_type():
    xsd = '''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
                        xmlns:tns="urn:test" targetNamespace="urn:test">
      <xs:complexType name="string"><xs:sequence>
        <xs:element name="marker" type="xs:boolean"/>
      </xs:sequence></xs:complexType>
      <xs:complexType name="Holder"><xs:sequence>
        <xs:element name="builtin" type="xs:string"/>
        <xs:element name="user" type="tns:string"/>
      </xs:sequence></xs:complexType>
    </xs:schema>'''
    result = pipeline().process((AIcdDefsCodegenSourceDocument(Kind.XMLDEFS, 'types.xsd', xsd),))
    holder = next(type_ for type_ in result.types if type_.name == 'Holder')
    builtin, named = holder.structure.children
    assert builtin.structure.resolution_terminal_type_node_kind.value == 'STRING'
    assert named.structure.target_identity == '{urn:test}string'
    assert named.structure.identity == '{urn:test}string'


def test_xsd_unknown_qname_prefix_is_an_error_not_local_name_alias():
    xsd = '''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
        <xs:complexType name="Node"><xs:sequence>
           <xs:element name="child" type="missing:Node"/>
        </xs:sequence></xs:complexType></xs:schema>'''
    with pytest.raises(ValueError, match='Undeclared XSD QName prefix'):
        pipeline().process((AIcdDefsCodegenSourceDocument(Kind.XMLDEFS, 'broken.xsd', xsd),))


@pytest.mark.parametrize('kind', (Kind.JSONDEFS, Kind.YAMLDEFS))
def test_root_reference_alias_resolves_relative_and_absolute_uri(kind):
    locUri = 'https://example.org/models/version.json'
    locAlias = {'$id': locUri, 'x-algites-schema-id': 'example.version',
                '$ref': '#/$defs/Version', '$defs': {'Version': {
                    'type': 'object', 'properties': {'name': {'type': 'string'}}}}}
    locHolder = {'$id': 'https://example.org/models/holder.json', 'type': 'object',
                 'properties': {'relative': {'$ref': 'version.json'},
                                'absolute': {'$ref': locUri}}}
    locResult = pipeline().process((
        AIcdDefsCodegenSourceDocument(kind, 'schemas/version.json', locAlias),
        AIcdDefsCodegenSourceDocument(kind, 'schemas/holder.json', locHolder)))
    assert len(locResult.types) == 2
    assert {field.structure.target_identity for field in locResult.types[1].structure.children} == {
        'example.version#/$defs/Version'}


@pytest.mark.parametrize('kind', (Kind.JSONDEFS, Kind.YAMLDEFS))
def test_verified_external_field_reference_is_symbolic(kind):
    locExternal = 'https://example.org/model/credentials.json'
    locSchema = {'type': 'object', 'properties': {
        'credentials': {'$ref': locExternal},
        'many': {'type': 'array', 'items': {'$ref': locExternal}}}}
    locDoc = AIcdDefsCodegenSourceDocument(kind, 'holder.json', locSchema)
    locResult = pipeline().process((locDoc,), external_parents=(locExternal,))
    locFields = locResult.types[0].structure.children
    assert len(locResult.types) == 1
    assert locFields[0].structure.target_identity == locExternal
    assert locFields[1].structure.item.target_identity == locExternal
    with pytest.raises(ValueError, match='unresolved reference'):
        pipeline().process((locDoc,))


def test_xsd_element_reference_resolves_element_not_same_named_type():
    xsd = """<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
         xmlns:t="urn:example" targetNamespace="urn:example">
      <xs:complexType name="Shared"/>
      <xs:element name="Shared" type="t:Shared"/>
      <xs:complexType name="Holder"><xs:sequence>
        <xs:element ref="t:Shared" minOccurs="0" maxOccurs="unbounded"/>
      </xs:sequence></xs:complexType></xs:schema>"""
    result = pipeline().process((AIcdDefsCodegenSourceDocument(Kind.XMLDEFS, 'shared.xsd', xsd),))
    holder = next(t for t in result.types if t.name == 'Holder')
    occurrence = holder.structure.children[0]
    assert occurrence.item.target_identity == '{urn:example}Shared#element'
    assert occurrence.xml_wire.namespace_uri == 'urn:example'
    assert (occurrence.min_item_count, occurrence.max_item_count) == (0, -1)


def test_xsd_external_element_reference_preserves_verified_contract_and_wire():
    source = """<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
       xmlns:s="urn:security" targetNamespace="urn:builder">
      <xs:import namespace="urn:security" schemaLocation="https://example.org/security.xsd"/>
      <xs:complexType name="Holder"><xs:sequence>
        <xs:element ref="s:CredentialProfiles" minOccurs="0"/>
      </xs:sequence></xs:complexType></xs:schema>"""
    identity = 'xml:element:{urn:security}CredentialProfiles'
    existing = pipeline()
    external = AIcDefsCodegenCanonicalPipeline(existing.frontend.naming, existing.schema,
        external_xsd_types=frozenset((identity,)))
    document = AIcdDefsCodegenSourceDocument(Kind.XMLDEFS, 'holder.xsd', source)
    result = external.process((document,), external_parents=(identity,))
    occurrence = result.types[0].structure.children[0]
    assert occurrence.structure.target_identity == identity
    assert occurrence.xml_wire.namespace_uri == 'urn:security'
    assert occurrence.min_item_count == 0
    with pytest.raises(ValueError, match='Unresolved XSD element reference'):
        pipeline().process((document,))


def test_versioned_identity_preserves_recursive_and_cross_document_references():
    def schema(version, value_type):
        return {'x-algites-schema-id': 'urn:versioned', 'x-algites-schema-version': version,
                '$id': f'https://example.test/model_{version}.json',
                'type': 'object', 'properties': {'node': {'$ref': '#/$defs/Node'}},
                '$defs': {'Node': {'type': 'object', 'properties': {
                    'next': {'$ref': '#/$defs/Node'}, 'value': {'type': value_type}}}}}
    docs = tuple(AIcdDefsCodegenSourceDocument(Kind.JSONDEFS, f'model_{v}.json',
                 schema(v, t), root_name='Model', source_version=str(v))
                 for v, t in ((1, 'string'), (2, 'integer')))
    result = pipeline().process(docs)
    assert len(result.types) == 4
    assert len({t.identity for t in result.types}) == 4
    for root, nested in zip(result.types[::2], result.types[1::2]):
        assert root.schema_version == nested.schema_version
        assert root.structure.children[0].structure.target_identity == nested.identity
        assert nested.structure.children[0].structure.target_identity == nested.identity
        assert root.name == 'Model'
    consumer = AIcdDefsCodegenSourceDocument(Kind.JSONDEFS, 'consumer.json',
        {'type': 'object', 'properties': {'old': {'$ref': 'https://example.test/model_1.json'},
                                         'new': {'$ref': 'https://example.test/model_2.json'}}})
    linked = pipeline().process((*docs, consumer))
    targets = [c.structure.target_identity for c in linked.types[-1].structure.children]
    assert targets == [linked.types[0].identity, linked.types[2].identity]


def test_equal_shapes_in_different_versions_stay_distinct_and_unversioned_reference_fails():
    def document(version, kind=Kind.JSONDEFS):
        return AIcdDefsCodegenSourceDocument(kind, f'model_{version}.{kind.name.lower()}.json',
            {'x-algites-schema-id': 'urn:versioned', 'x-algites-schema-version': version,
             'type': 'object', 'properties': {'value': {'type': 'string'}}},
            root_name='Model', source_version=str(version))
    docs = (document(1), document(2), document(1, Kind.YAMLDEFS))
    result = pipeline().process(docs)
    assert len(result.types) == 2
    assert len(result.types[0].source_bindings) == 2
    consumer = AIcdDefsCodegenSourceDocument(Kind.JSONDEFS, 'consumer.json',
        {'type': 'object', 'properties': {'bad': {'$ref': 'urn:versioned'}}})
    with pytest.raises(ValueError, match='ambiguous reference.*versioned'):
        pipeline().process((*docs, consumer))


def test_same_version_conflicting_declarations_are_rejected():
    def doc(resource, value_type):
        return AIcdDefsCodegenSourceDocument(Kind.JSONDEFS, resource,
            {'x-algites-schema-id': 'urn:versioned', 'x-algites-schema-version': 1,
             'type': 'object', 'properties': {'value': {'type': value_type}}},
            root_name='Model', source_version='1')
    with pytest.raises(ValueError, match='Conflicting canonical definitions.*reconcile'):
        pipeline().process((doc('first.json', 'string'), doc('second.json', 'integer')))


def test_xsd_same_qname_in_different_versions_links_locally():
    xsd = '''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
        xmlns:tns="urn:logical" targetNamespace="urn:logical">
        <xs:complexType name="Node"><xs:sequence>
        <xs:element name="next" type="tns:Node"/>
        </xs:sequence></xs:complexType></xs:schema>'''
    result = pipeline().process(tuple(
        AIcdDefsCodegenSourceDocument(Kind.XMLDEFS, f'node_{v}.xsd', xsd,
                                     source_version=str(v)) for v in (1, 2)))
    assert len(result.types) == 2
    for node in result.types:
        assert node.structure.children[0].structure.target_identity == node.identity
