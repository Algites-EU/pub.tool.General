"""Explicit XML wrapper projection and annotation generation regressions."""
import pytest
from test_canonical_schema_frontend import frontend
from test_canonical_source_emitter import _pipeline, _emitter
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    AIngSourceInputKind_1 as Source, AIcgdList_1 as ListNode)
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
    assert isinstance(locList, ListNode)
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
    assert not isinstance(next(n.structure for n in locNodes if n.name == 'Ids'), ListNode)
