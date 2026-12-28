"""Semantic identity and collision resolution, exercised through the native frontend."""
import ast
import subprocess
import shutil

import pytest

from test_canonical_source_emitter import _pipeline, _profile, JAVA_SOURCEPATH
from eu.algites.tool.codegen.defs.impl.standard.canonical_pipeline import AIcdDefsCodegenSourceDocument as Doc
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import AIngSourceInputKind_1 as Kind
from eu.algites.tool.codegen.defs.impl.standard.canonical_semantic_identity import (
    describe, allocate, Candidate, SemanticNameConflictResolutionKind as Conflict)
from eu.algites.tool.codegen.defs.impl.standard.canonical_source_emitter import (
    AIcDefsCodegenCanonicalSourceEmitter as E, AIcdDefsCodegenEmissionName as N)

DEFAULT = 'SCHEMA_NAMESPACE_ID_OR_FOLDER_PATH'


def fixture(resource='repo/src/product/jsondefs/demo/model_1.jsondef.schema.json', identity=True,
            entries=(('A', 'string'), ('B', 'integer'), ('C', 'string'), ('D', 'boolean'))):
    schema = {'type': 'object', 'properties': {
        name: {'type': 'object', 'properties': {'Config': {'type': 'object',
                    'properties': {'Value': {'type': scalar}}}}} for name, scalar in entries}}
    if identity:
        schema['x-algites-schema-id'] = 'example.model'
    doc = Doc(Kind.JSONDEFS, resource, schema, 'Model')
    graph = _pipeline().process([doc], resolve_names=False)
    declarations = E.declarations(graph.types)
    descriptions = describe(graph.types, [doc], DEFAULT)
    candidates = [Candidate(0, 'JSONDEFS', node.identity, node.name, (node.name,),
                            descriptions[node.identity]) for node in declarations]
    return doc, graph, declarations, descriptions, candidates


@pytest.mark.parametrize('strategy', [item.value for item in Conflict if item is not Conflict.FAIL])
def test_same_name_equivalent_types_share_symbol_and_distinct_types_compile(strategy, tmp_path):
    _, graph, declarations, _, candidates = fixture()
    selected = [c for c in candidates if c.name.endswith('Config')]
    assert len(selected) == 4
    assert len({c.structure.structural_hash for c in selected}) == 3
    assignments = allocate(candidates, strategy, 'ON_CONFLICT')
    assert sum(bool(assignments[0, c.identity].representative) for c in selected) == 1
    assert len({(assignments[0, c.identity].postfix, assignments[0, c.identity].subpackage)
                for c in selected}) == 3
    assert assignments == allocate(list(reversed(candidates)), strategy, 'ON_CONFLICT')
    names = {}
    for node in declarations:
        a = assignments[0, node.identity]
        name = 'AIig' + node.name + a.postfix + '_1'
        names[node.identity] = N(name, name, name.lower(), a.subpackage, a.representative)
    output = E(_profile(), names, 'demo').render(graph.types)
    for item in output:
        path = tmp_path / item.relative_path
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(item.content)
        if item.language == 'python':
            ast.parse(item.content)
    if shutil.which('javac'):
        subprocess.run(['javac', '-d', str(tmp_path / 'classes'),
                        '-sourcepath', JAVA_SOURCEPATH,
                        *map(str, tmp_path.rglob('*.java'))], check=True)


def test_identity_is_independent_of_checkout_and_artifact_and_uses_folder_fallback():
    first = fixture('/one/artifact/src/product/jsondefs/demo/model_1.jsondef.schema.json', False)
    second = fixture('/two/another/src/product/jsondefs/demo/model_2.jsondef.schema.json', False)
    assert {x.identity_hash for x in first[3].values()} == {x.identity_hash for x in second[3].values()}
    assert {x.structural_hash for x in first[3].values()} == {x.structural_hash for x in second[3].values()}
    with pytest.raises(ValueError, match='Missing schema namespace identity'):
        describe(first[1].types, [first[0]], 'SCHEMA_NAMESPACE_ID_OR_FAILURE')
    explicit = fixture('/three/src/product/jsondefs/demo/other_1.jsondef.schema.json')
    stable = fixture('/four/src/product/jsondefs/demo/model_1.jsondef.schema.json')
    assert {x.identity_hash for x in explicit[3].values()} == {x.identity_hash for x in stable[3].values()}
    assert {x.identity_hash for x in describe(explicit[1].types, [explicit[0]], 'FOLDER_PATH').values()} != {
        x.identity_hash for x in describe(stable[1].types, [stable[0]], 'FOLDER_PATH').values()}


def test_fail_and_always_identity_hash():
    *_, candidates = fixture()
    with pytest.raises(ValueError, match='Output path collision'):
        allocate(candidates, 'FAIL', 'ON_CONFLICT')
    strategy = 'SEMANTIC_NAME_IDENTITY_HASH_PART_POSTFIX'
    first = fixture(entries=(('A', 'string'),))[-1]
    second = fixture(entries=(('A', 'string'), ('B', 'integer')))[-1]
    before = allocate(first, strategy, 'ALWAYS')
    after = allocate(second, strategy, 'ALWAYS')
    for c in first:
        if c.structure.synthetic:
            assert before[0, c.identity].postfix
            assert before[0, c.identity] == after[0, c.identity]

def _local_xsd(name, value_type):
    return Doc(Kind.XMLDEFS, name + '.xsd', f"""
      <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
        <xs:complexType name="Shared"><xs:sequence>
          <xs:element name="Value" type="xs:{value_type}"/>
        </xs:sequence></xs:complexType>
        <xs:complexType name="Parent"><xs:sequence>
          <xs:element name="Child" type="Shared"/>
        </xs:sequence></xs:complexType>
      </xs:schema>""")


@pytest.mark.parametrize('strategy', [item.value for item in Conflict if item is not Conflict.FAIL])
def test_local_xsd_duplicates_are_scoped_and_named_before_linking(strategy):
    docs = [_local_xsd('one', 'string'), _local_xsd('two', 'int')]
    result = _pipeline().process(docs, conflict_kind=strategy)
    shared = [t for t in result.types if t.identity.endswith(':Shared')]
    parents = [t for t in result.types if t.identity.endswith(':Parent')]
    assert len(shared) == len(parents) == 2
    assert len({result.semantic_descriptions[t.identity].structural_hash for t in shared}) == 2
    assert len({(t.name, result.name_assignments[t.identity].subpackage) for t in shared}) == 2
    for parent in parents:
        source = next(b.source_resource for bs in parent.source_bindings.values() for b in bs)
        target = next(t for t in shared if any(b.source_resource == source for bs in t.source_bindings.values() for b in bs))
        child = parent.structure.children[0].structure
        assert child.target_identity == target.identity
        assert child.name == target.name
    reversed_result = _pipeline().process(list(reversed(docs)), conflict_kind=strategy)
    assert result.name_assignments == reversed_result.name_assignments
    assert {t.identity: t.name for t in result.types} == {t.identity: t.name for t in reversed_result.types}


def test_equivalent_local_xsd_declarations_retain_nominal_identity():
    result = _pipeline().process([_local_xsd('one', 'string'), _local_xsd('two', 'string')])
    shared = [t for t in result.types if t.identity.endswith(':Shared')]
    assert len(shared) == 2
    assert len({t.name for t in shared}) == 2
    assert len({result.semantic_descriptions[t.identity].structural_hash for t in shared}) == 1


def test_local_fragment_fingerprints_include_logical_owner():
    def schema(name, scalar):
        return Doc(Kind.JSONDEFS, name + '.json', {
            'x-algites-schema-id': name, '$defs': {
                'Value': {'type': scalar},
                'Config': {'type': 'object', 'properties': {'Entry': {'$ref': '#/$defs/Value'}}}}})
    result = _pipeline().process([schema('one', 'string'), schema('two', 'integer')])
    configs = [t for t in result.types if 'Config' in t.name]
    assert len(configs) == 2
    assert len({result.semantic_descriptions[t.identity].structural_hash for t in configs}) == 2


def test_object_inheritance_only_anchor_is_a_nominal_contract():
    doc = Doc(Kind.JSONDEFS, 'doc.json', {'x-algites-schema-id': 'demo.doc', '$defs': {
        'DocumentContent': {'type': 'object', 'properties': {'Name': {'type': 'string'}}},
        'EmbeddedContent': {'$anchor': 'EmbeddedContent', 'allOf': [{'$ref': '#/$defs/DocumentContent'}]},
        'Holder': {'type': 'object', 'properties': {'Content': {'$ref': '#EmbeddedContent'}}}}})
    graph = _pipeline().process([doc])
    embedded = next(t for t in graph.types if t.name == 'EmbeddedContent')
    holder = next(t for t in graph.types if t.name == 'Holder')
    assert embedded in E.declarations(graph.types)
    assert embedded.inherited_from_types == ('demo.doc#/$defs/DocumentContent',)
    assert holder.structure.children[0].structure.target_identity == embedded.identity


@pytest.mark.parametrize('same_owner', [False, True])
@pytest.mark.parametrize('same_hierarchy', [False, True])
def test_cross_format_allocation_uses_selected_identity(same_owner, same_hierarchy):
    from dataclasses import replace
    base = fixture(entries=(('A', 'string'),))[-1][0]
    a = replace(base, identity='a', name='Config', output_key=('Config',),
                structure=replace(base.structure, semantic_path=('owner-a', 'Config'),
                                  folder_path=('shared', 'Config'), synthetic=False))
    b = replace(a, batch=1, kind='XMLDEFS', identity='b',
                structure=replace(a.structure, semantic_path=('owner-a' if same_owner else 'owner-b',
                                                              'Config' if same_hierarchy else 'Nested', 'Config')
                                  if not same_hierarchy else ('owner-a' if same_owner else 'owner-b', 'Config')))
    if same_owner:
        plan = allocate([a, b], 'FAIL', 'ON_CONFLICT')
        assert all(not x.postfix and not x.subpackage for x in plan.values())
    else:
        with pytest.raises(ValueError, match='Output path collision'):
            allocate([a, b], 'FAIL', 'ON_CONFLICT')
        plan = allocate([a, b], 'SEMANTIC_NAME_SIMPLE_NUMBER_POSTFIX', 'ON_CONFLICT')
        assert len({(x.postfix, x.subpackage) for x in plan.values()}) == 2

def test_repeated_synthetic_roles_at_same_member_path_are_numbered():
    from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
        AIcgdType_1 as Type, AIcgdElementList_1 as Group, AIcgdElement_1 as Element,
        AIcgdResolutionTerminalTypeNode_1 as Terminal, AIcgdSourceBinding_1 as Binding,
        AIngDefinitionOrigin_1 as Origin, AIngComposition_1 as Composition,
        AIngResolutionTerminalTypeNodeKind_1 as ScalarKind, freeze_bindings)

    def build(a_resource, a_kind):
        bindings = freeze_bindings({a_kind: [Binding(a_resource, "#", "root")]})
        def synthetic(a_id, a_name):
            return Type(a_resource + a_id + "#synthetic:synthetic_choice_variant_type",
                        a_name, Origin.SYNTHETIC, ("Root", "Choice"),
                        structure=Terminal(ScalarKind.STRING), source_bindings=bindings)
        first = synthetic("#/first", "GeneratedFirst")
        second = synthetic("#/second", "GeneratedSecond")
        root = Type(a_resource, "Root", Origin.NATIVE_DECLARATION,
                    structure=Group(Composition.SEQUENCE, (
                        Element("Choice", first), Element("Choice", second))),
                    source_bindings=bindings)
        doc = Doc(a_kind, a_resource, {"x-algites-schema-id": "example.root"})
        result = describe((root,), (doc,), DEFAULT)
        return tuple(result[node.identity].semantic_path for node in (first, second))

    paths = build("model.json", Kind.JSONDEFS)
    assert paths[0][-1] == "@synthetic_choice_variant_type:1"
    assert paths[1][-1] == "@synthetic_choice_variant_type:2"
    assert paths == build("model.yaml", Kind.YAMLDEFS)
