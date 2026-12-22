"""A repeated XML particle is one CHOICE alternative, not repeated selections."""
import pytest
from lxml import etree
from test_canonical_schema_frontend import frontend
from test_canonical_source_emitter import _pipeline, _emitter
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    AIngComposition_1 as Composition, AIngSourceInputKind_1 as Source,
    AIcgdCollectionNode_1 as CollectionNode)
from eu.algites.tool.codegen.defs.impl.standard.canonical_pipeline import AIcdDefsCodegenSourceDocument
from eu.algites.tool.codegen.defs.impl.standard.canonical_source_emitter import (
    AIcDefsCodegenCanonicalSourceEmitter as Emitter, AIcdDefsCodegenEmissionName as Name)


def schema(maximum):
    return f'''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
      <xs:complexType name="Selection"><xs:choice>
        <xs:element name="TechnologyKindId" type="xs:string" minOccurs="1" maxOccurs="{maximum}"/>
        <xs:element name="Other" type="xs:string"/>
      </xs:choice></xs:complexType>
      <xs:element name="Root" type="Selection"/>
    </xs:schema>'''


@pytest.mark.parametrize('maximum, bound', [('3', 3), ('unbounded', -1)])
def test_repeated_alternative_preserves_bounds_and_emits_typed_collection(maximum, bound):
    xsd = schema(maximum)
    declarations = frontend().load_xsd(xsd, 'selection.xsd')
    root = next(node for node in declarations if node.name == 'Selection')
    element = next(node for node in declarations if node.name == 'Root')
    assert element.structure.composition is Composition.CHOICE
    assert not element.inherited_from_types
    assert any(binding.representation_kind == 'xs:element'
               for binding in element.source_bindings[Source.XMLDEFS])
    assert root.structure.composition is Composition.CHOICE
    selected, other = root.structure.children
    assert (selected.min_item_count, selected.max_item_count) == (0, 1)
    member, = selected.structure.structure.children
    payload = member.structure
    assert isinstance(payload, CollectionNode)
    assert (member.name, payload.min_item_count, payload.max_item_count) == ('TechnologyKindId', 1, bound)
    assert payload.xml_wire is None
    assert member.xml_wire.local_name == 'TechnologyKindId'
    assert other.name == 'Other'
    result = _pipeline().process((AIcdDefsCodegenSourceDocument(Source.XMLDEFS, 'selection.xsd', xsd),))
    names = {node.identity: Name(f'AIigT{i}', f'AIigT{i}', f'aiig_t{i}')
             for i, node in enumerate(Emitter.declarations(result.types))}
    outputs = _emitter(result.types, names).render(result.types)
    java = '\n'.join(item.content for item in outputs if item.language == 'java')
    python = '\n'.join(item.content for item in outputs if item.language == 'python')
    assert 'AIiBoundedList<? extends String> getTechnologyKindIdList()' in java
    assert 'getTechnologyKindIdList' in python
    for item in outputs:
        if item.language == 'python':
            compile(item.content, item.relative_path, 'exec')


def test_xml_choice_accepts_multiple_items_but_not_mixed_alternatives():
    validator = etree.XMLSchema(etree.fromstring(schema('3').encode()))
    def valid(content):
        return validator.validate(etree.fromstring(f'<Root>{content}</Root>'.encode()))
    item = '<TechnologyKindId>java</TechnologyKindId>'
    assert valid(item + '<TechnologyKindId>python</TechnologyKindId>')
    assert valid('<Other>value</Other>')
    assert not valid(item + '<Other>value</Other>')
    assert not valid(item * 4)
    assert not valid('')


@pytest.mark.parametrize('kind', [Source.JSONDEFS, Source.YAMLDEFS])
def test_equivalent_explicit_choice_emits_same_collection_getter(kind):
    document = {'$defs': {'Selection': {'type': 'object',
        'x-algites-defscodegen-choice': True, 'minProperties': 1,
        'maxProperties': 1, 'additionalProperties': False, 'properties': {
            'TechnologyKindId': {'type': 'array', 'minItems': 1, 'maxItems': 3,
                                 'items': {'type': 'string'}},
            'Other': {'type': 'string'}}}}}
    result = _pipeline().process((AIcdDefsCodegenSourceDocument(kind, 'selection.schema.json', document),))
    names = {node.identity: Name(f'AIigT{i}', f'AIigT{i}', f'aiig_t{i}')
             for i, node in enumerate(Emitter.declarations(result.types))}
    outputs = _emitter(result.types, names).render(result.types)
    java = '\n'.join(item.content for item in outputs if item.language == 'java')
    python = '\n'.join(item.content for item in outputs if item.language == 'python')
    assert 'AIiBoundedList<? extends String> getTechnologyKindIdList()' in java
    assert 'getTechnologyKindIdList' in python
