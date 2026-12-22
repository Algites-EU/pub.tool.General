"""Explicit XML wrapper projection and annotation generation regressions."""
import pytest
from test_canonical_schema_frontend import frontend
from test_canonical_source_emitter import _pipeline, _emitter
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    AIngSourceInputKind_1 as Source, AIcgdCollectionNode_1 as CollectionNode)
from eu.algites.tool.codegen.defs.impl.standard.canonical_pipeline import AIcdDefsCodegenSourceDocument
from eu.algites.tool.codegen.defs.impl.standard.canonical_source_emitter import (
    AIcDefsCodegenCanonicalSourceEmitter as Emitter, AIcdDefsCodegenEmissionName as Name)

NS = 'https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/tool/codegen/defs/xmlmetadef/annotations/collection-annotations_1.xmlmetadef.xsd'


def schema(aChoice=False, aForm='qualified', aExtra='', aFlag='true'):
    locGroup = 'choice' if aChoice else 'sequence'
    locOther = '<xs:element name="Other" type="xs:string"/>' if aChoice else ''
    return f'''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
        xmlns:d="{NS}" xmlns:t="urn:sample" targetNamespace="urn:sample" elementFormDefault="qualified">
      <xs:complexType name="Ids"><xs:annotation><xs:appinfo>
        <d:x-algites-defscodegen-collection-wrapper>{aFlag}</d:x-algites-defscodegen-collection-wrapper>
      </xs:appinfo></xs:annotation><xs:sequence>
        <xs:element name="Item" type="xs:string" form="{aForm}" minOccurs="0" maxOccurs="3"/>
        {aExtra}
      </xs:sequence></xs:complexType>
      <xs:complexType name="Selection"><xs:{locGroup}>
        <xs:element name="Ids" type="t:Ids" {'minOccurs="0"' if not aChoice else ''}/>
        {locOther}
      </xs:{locGroup}></xs:complexType></xs:schema>'''


@pytest.mark.parametrize('aChoice', [False, True])
@pytest.mark.parametrize('aForm', ['qualified', 'unqualified'])
def test_projection_and_emission(aChoice, aForm):
    locXsd = schema(aChoice, aForm)
    locNodes = frontend().load_xsd(locXsd, 'wrapper.xsd')
    locList = next(n.structure for n in locNodes if n.name == 'Ids')
    assert isinstance(locList, CollectionNode)
    assert (locList.min_item_count, locList.max_item_count) == (0, 3)
    locNamespace = 'urn:sample' if aForm == 'qualified' else ''
    assert locList.xml_wire.namespace_uri == locNamespace
    locResult = _pipeline().process((AIcdDefsCodegenSourceDocument(Source.XMLDEFS, 'wrapper.xsd', locXsd),))
    locNames = {n.identity: Name(f'AIigT{i}', f'AIigT{i}', f'aiig_t{i}')
                for i, n in enumerate(Emitter.declarations(locResult.types))}
    locOutputs = _emitter(locResult.types, locNames).render(locResult.types)
    locJava = '\n'.join(o.content for o in locOutputs if o.language == 'java')
    locPython = '\n'.join(o.content for o in locOutputs if o.language == 'python')
    assert 'AIiBoundedList<? extends String> getIdsList()' in locJava
    assert 'collectionItemElementName = "Item"' in locJava
    assert f'collectionItemElementNamespace = "{locNamespace}"' in locJava
    assert "collection_item_element_name='Item'" in locPython
    assert f"collection_item_element_namespace={locNamespace!r}" in locPython
    assert 'minItemCount = 0, maxItemCount = 3' in locJava
    for locOutput in locOutputs:
        if locOutput.language == 'python':
            compile(locOutput.content, locOutput.relative_path, 'exec')


def test_invalid_wrapper_rejected():
    with pytest.raises(ValueError, match='exactly one item'):
        frontend().load_xsd(schema(aExtra='<xs:element name="Other" type="xs:string"/>'), 'invalid.xsd')


def test_false_wrapper_keeps_object():
    locNodes = frontend().load_xsd(schema(aFlag='false'), 'ordinary.xsd')
    assert not isinstance(next(n.structure for n in locNodes if n.name == 'Ids'), CollectionNode)


@pytest.mark.parametrize('annotated', [False, True])
def test_scalar_unique_constraint_projects_to_bounded_set(annotated):
    marker = ('<xs:annotation><xs:appinfo><d:x-algites-defscodegen-collection-unique-items>true</d:x-algites-defscodegen-collection-unique-items></xs:appinfo></xs:annotation>' if annotated else '')
    xsd = f'''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" xmlns:d="{NS}" xmlns:t="urn:sample" targetNamespace="urn:sample" elementFormDefault="qualified">
      <xs:complexType name="Selection"><xs:sequence><xs:element name="Ids"><xs:complexType><xs:sequence>
      <xs:element name="Item" type="xs:string" minOccurs="0" maxOccurs="3">{marker}</xs:element>
      </xs:sequence></xs:complexType><xs:unique name="UniqueItems"><xs:selector xpath="t:Item"/><xs:field xpath="."/></xs:unique></xs:element></xs:sequence></xs:complexType></xs:schema>'''
    nodes = frontend().load_xsd(xsd, 'unique.xsd')
    owner = next(n.structure for n in nodes if n.name == 'Selection')
    collections = [c.structure for c in owner.children[0].structure.structure.children
                   if isinstance(c.structure, CollectionNode)]
    assert len(collections) == 1
    assert collections[0].unique_items
    assert not collections[0].key_definitions
    assert (collections[0].min_item_count, collections[0].max_item_count) == (0, 3)


@pytest.mark.parametrize('annotated', [False, True])
@pytest.mark.parametrize('qualified', [False, True])
def test_transparent_wrapper_scalar_unique(annotated, qualified):
    marker = ('<xs:annotation><xs:appinfo><d:x-algites-defscodegen-collection-unique-items>true</d:x-algites-defscodegen-collection-unique-items></xs:appinfo></xs:annotation>' if annotated else '')
    selector = 't:Item' if qualified else 'Item'
    form = 'qualified' if qualified else 'unqualified'
    xsd = f'''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" xmlns:d="{NS}" xmlns:t="urn:sample" targetNamespace="urn:sample" elementFormDefault="{form}">
      <xs:complexType name="Selection"><xs:sequence><xs:element name="Ids"><xs:complexType>
      <xs:annotation><xs:appinfo><d:x-algites-defscodegen-collection-wrapper>true</d:x-algites-defscodegen-collection-wrapper></xs:appinfo></xs:annotation><xs:sequence>
      <xs:element name="Item" type="xs:string" minOccurs="0" maxOccurs="3">{marker}</xs:element>
      </xs:sequence></xs:complexType><xs:unique name="UniqueItems"><xs:selector xpath="{selector}"/><xs:field xpath="."/></xs:unique></xs:element></xs:sequence></xs:complexType></xs:schema>'''
    nodes = frontend().load_xsd(xsd, 'unique-wrapper.xsd')
    collection = next(n.structure for n in nodes if n.name == 'Selection').children[0].structure
    assert isinstance(collection, CollectionNode)
    assert collection.unique_items and not collection.key_definitions
    assert (collection.min_item_count, collection.max_item_count) == (0, 3)
    assert collection.xml_wire.local_name == 'Item'
    assert collection.xml_wire.namespace_uri == ('urn:sample' if qualified else '')
    result = _pipeline().process((AIcdDefsCodegenSourceDocument(Source.XMLDEFS, 'unique-wrapper.xsd', xsd),))
    names = {n.identity: Name(f'AIigT{i}', f'AIigT{i}', f'aiig_t{i}') for i, n in enumerate(Emitter.declarations(result.types))}
    outputs = _emitter(result.types, names).render(result.types)
    assert any('AIiBoundedSet<? extends String> getIdsSet()' in o.content for o in outputs if o.language == 'java')
    assert any('AIiBoundedSet[str]' in o.content for o in outputs if o.language == 'python')
    with pytest.raises(NotImplementedError):
        frontend().load_xsd(xsd.replace(f'xpath="{selector}"', 'xpath="Wrong"'), 'wrong.xsd')


def test_common_configuration_cross_format_projection():
    import json
    from test_canonical_schema_frontend import TOOL
    root = TOOL / 'generators/code/common/src/product'
    documents = []
    for kind, folder, suffix in ((Source.XMLDEFS, 'xmldefs', '.xsd'),
                                 (Source.JSONDEFS, 'jsondefs', '.jsondef.schema.json'),
                                 (Source.YAMLDEFS, 'yamldefs', '.yamldef.schema.json')):
        path = next((root / folder).rglob('codegen-configuration_1' + suffix))
        content = path.read_text()
        documents.append(AIcdDefsCodegenSourceDocument(kind, str(path), content if kind == Source.XMLDEFS else json.loads(content)))
    result = _pipeline().process(documents)
    names = {n.identity: Name(f'AIigT{i}', f'AIigT{i}', f'aiig_t{i}') for i, n in enumerate(Emitter.declarations(result.types))}
    for output in _emitter(result.types, names).render(result.types):
        if output.language == 'python':
            compile(output.content, output.relative_path, 'exec')


@pytest.mark.parametrize('field', ['t:Id', 't:Missing'])
def test_inherited_key_field(field):
    xsd = f'''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" xmlns:t="urn:sample" targetNamespace="urn:sample" elementFormDefault="qualified">
      <xs:complexType name="Base"><xs:sequence><xs:element name="Id" type="xs:string"/></xs:sequence></xs:complexType>
      <xs:complexType name="Middle"><xs:complexContent><xs:extension base="t:Base"/></xs:complexContent></xs:complexType>
      <xs:complexType name="Child"><xs:complexContent><xs:extension base="t:Middle"/></xs:complexContent></xs:complexType>
      <xs:complexType name="Selection"><xs:sequence><xs:element name="Items"><xs:complexType><xs:sequence>
      <xs:element name="Item" type="t:Child" maxOccurs="unbounded"/>
      </xs:sequence></xs:complexType><xs:key name="ById"><xs:selector xpath="t:Item"/><xs:field xpath="{field}"/></xs:key></xs:element></xs:sequence></xs:complexType></xs:schema>'''
    if field.endswith('Missing'):
        with pytest.raises(ValueError, match='00349.*ById.*inherited.xsd.*matching fields: 0'):
            frontend().load_xsd(xsd, 'inherited.xsd')
    else:
        nodes = frontend().load_xsd(xsd, 'inherited.xsd')
        owner = next(n.structure for n in nodes if n.name == 'Selection')
        assert owner.children[0].key_definitions[0].fields == ('Id',)
