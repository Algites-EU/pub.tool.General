"""Cross-dialect cardinality and generated runtime CHOICE regression tests."""
from eu.algites.lib.common.techbase.annotation.ais_annotation_registry import AIsAnnotationRegistry
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
from sdo_test_contract_helpers import raw_getter
import importlib

import pytest

from test_canonical_source_emitter import _pipeline, _profile
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    AIcgdCollectionNode_1 as CollectionNode, AIngSourceInputKind_1 as Source,
    AIngComposition_1 as Composition)
from eu.algites.tool.codegen.defs.impl.standard.canonical_pipeline import AIcdDefsCodegenSourceDocument
from eu.algites.tool.codegen.defs.impl.standard.canonical_source_emitter import (
    AIcDefsCodegenCanonicalSourceEmitter as Emitter, AIcdDefsCodegenEmissionName as Name)

BOUNDS = [(0, 0), (0, 1), (1, 1), (2, 2), (2, 5), (0, -1), (3, -1)]


def document(kind, minimum, maximum):
    if kind is Source.XMLDEFS:
        upper = 'unbounded' if maximum == -1 else maximum
        source = f"""<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
          <xs:complexType name="Test"><xs:sequence>
            <xs:choice minOccurs="{minimum}" maxOccurs="{upper}">
              <xs:element name="A" type="xs:string"/>
              <xs:element name="B" type="xs:integer" nillable="true"/>
            </xs:choice>
          </xs:sequence></xs:complexType>
        </xs:schema>"""
        return AIcdDefsCodegenSourceDocument(kind, 'test_1.xsd', source)
    properties = {'A': {'type': 'string'}, 'B': {'type': ['integer', 'null']}}
    marker = 'x-algites-defscodegen-choice'
    if maximum == 1:
        source = {'type': 'object', 'properties': properties,
                  marker: {'Choice1': {'Alternatives': ['A', 'B'], 'MinOccurs': minimum}}}
    else:
        array = {'type': 'array', 'minItems': minimum, 'items': {
            'type': 'object', 'properties': properties, marker: True,
            'minProperties': 1, 'maxProperties': 1, 'additionalProperties': False}}
        if maximum != -1:
            array['maxItems'] = maximum
        source = {'type': 'object', 'properties': {'Choice1': array},
                  'required': ['Choice1'] if minimum else []}
    return AIcdDefsCodegenSourceDocument(kind, 'test_1.schema.json', source)


def generate(kind, minimum, maximum):
    result = _pipeline().process((document(kind, minimum, maximum),))
    declarations = Emitter.declarations(result.types)
    names = {node.identity: Name(f'AIigT{i}_1', f'AIigT{i}_1', f'aiig_t{i}_1')
             for i, node in enumerate(declarations)}
    return declarations, names, Emitter(_profile(), names, "choice_cardinality_fixture").render(result.types)


@pytest.mark.parametrize('minimum,maximum', BOUNDS)
@pytest.mark.parametrize('kind', (Source.XMLDEFS, Source.JSONDEFS, Source.YAMLDEFS))
def test_choice_bounds_and_emission(kind, minimum, maximum):
    declarations, _, outputs = generate(kind, minimum, maximum)
    parent = next(node for node in declarations if node.name == 'Test')
    field, = parent.structure.children
    if maximum != 1:
        assert (field.min_item_count, field.max_item_count) == (int(minimum > 0), 1)
        assert isinstance(field.structure, CollectionNode)
        assert (field.structure.min_item_count, field.structure.max_item_count) == (minimum, maximum)
    else:
        assert (field.min_item_count, field.max_item_count) == (minimum, maximum)
        assert not isinstance(field.structure, CollectionNode)
    group = next(node for node in declarations if node.name == 'Choice1')
    assert group.structure.composition is Composition.CHOICE
    assert (group.structure.min_item_count, group.structure.max_item_count) == (1, 1)
    assert len(group.structure.children) == 2
    java = '\n'.join(item.content for item in outputs if item.language == 'java')
    assert 'sealed interface' in java
    assert ('AIiBoundedList<? extends' in java) == (maximum != 1)
    for item in outputs:
        if item.language == 'python':
            compile(item.content, item.relative_path, 'exec')



@pytest.mark.parametrize('kind', (Source.JSONDEFS, Source.YAMLDEFS))
def test_optional_choice_collection_can_require_items_when_present(kind):
    source = document(kind, 2, 5)
    source.content.pop('required')
    result = _pipeline().process((source,))
    parent = next(node for node in result.types if node.name == 'Test')
    field, = parent.structure.children
    assert (field.min_item_count, field.max_item_count) == (0, 1)
    assert isinstance(field.structure, CollectionNode)
    assert (field.structure.min_item_count, field.structure.max_item_count) == (2, 5)


def test_nullable_and_repeated_choice_data_tree(tmp_path, monkeypatch):
    from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
    from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object import AIcSmartDataObject
    from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
    from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_binding_registry import AIcSmartDataObjectBindingRegistry
    from eu.algites.lib.data.smartdataobject.impl.common.ais_smart_data_object_factory import AIsSmartDataObjectFactory
    from eu.algites.lib.data.smartdataobject.impl.common.ais_smart_data_object_data_tree import AIsSmartDataObjectDataTree
    declarations, names, outputs = generate(Source.JSONDEFS, 2, 5)
    for item in outputs:
        if item.language == 'python':
            target = tmp_path / item.relative_path
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_text(item.content)
    monkeypatch.syspath_prepend(str(tmp_path))
    root = next(node for node in declarations if node.name == 'Test')
    symbol = names[root.identity]
    package = next(item.relative_path.rsplit('/', 1)[0].replace('/', '.')
                   for item in outputs if item.language == 'python')
    read = getattr(importlib.import_module(package + '.' + symbol.python_module), symbol.python_type)
    methods = {}
    for name, getter in read.__dict__.items():
        if AIsAnnotationRegistry.getDeclaredAnnotation(getter, AIaDataObjectField) is not None:
            methods[name] = raw_getter(getter, name[3:])
    implementation = AIaSmartDataObjectImplementationBinding(readContracts=(read,))(
        type('Concrete' + read.__name__, (AIcTypedSmartDataObject, read), {**methods, "__init__": AIcSmartDataObject.__init__}))
    registry = AIcSmartDataObjectBindingRegistry.builder().register(implementation).build()
    # Verify the independent SDO generator retains the auxiliary immutable
    # variant interface and never fabricates a mutable variant implementation.
    from test_canonical_source_emitter import LIB, TOOL
    from eu.algites.lib.naming.convention.impl.standard.aic_name_convention_catalog import AIcNameConventionCatalog
    from eu.algites.tool.codegen.sdo.impl.standard.aic_sdo_codegen_service import AIcSdoCodegenService
    profile_path = 'src/product/config/eu/algites/lib/naming/convention/sourcecode'
    library = LIB / 'naming/convention/profile/algites' / profile_path
    tool = TOOL / 'generators/code/profile/algites' / profile_path
    catalog = AIcNameConventionCatalog.load_many([
        library / 'algites-python-name-conventions.yml',
        tool / 'algites-python-common-codegen-conventions.yml',
        tool / 'algites-python-sdo-codegen-conventions.yml',
    ]).with_codegen_naming_profiles('algites-python-codegen-common_1',
                                    'algites-python-sdocodegen-standard_1', 'sdo')
    generated = AIcSdoCodegenService().generate(read, naming=(
        'algites-python-gen-intf-versioned-file-name_1',
        'algites-python-gen-data-intf-versioned-file-name_1',
        'algites-python-gen-data-class-versioned-file-name_1', catalog, 'algites-python-sdocodegen-standard_1'))
    choice = next(node for node in declarations if node.name == 'Choice1')
    choice_name = names[choice.identity].python_type
    for source in (generated.mutable_interface.source, generated.implementation.source):
        assert f'AIiBoundedList[{choice_name}]' in source
        compile(source, '<generated-sdo>', 'exec')
    data = {'Choice1': [{'A': 'value'}, {'B': None}, {'B': 7}]}
    obj = AIsSmartDataObjectFactory.fromData(read, data, registry)
    assert AIsSmartDataObjectDataTree.toData(obj, registry) == data
    values = next(getattr(obj, name)() for name in methods)
    assert (values.getMinSize(), values.getMaxSize()) == (2, 5)
    with pytest.raises(ValueError):
        values.extend([values[0]] * 3)


def test_xml_choice_serializes_qnames(tmp_path, monkeypatch):
    """Repeated selections are sibling XML elements, not artificial Choice1 wrappers."""
    import xml.etree.ElementTree as ET
    from dataclasses import replace
    from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
    from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object import AIcSmartDataObject
    from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
    from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_binding_registry import AIcSmartDataObjectBindingRegistry
    from eu.algites.lib.data.smartdataobject.impl.common.ais_smart_data_object_factory import AIsSmartDataObjectFactory
    from eu.algites.lib.factory.cpdiscovery.ais_category_provider_discovery import AIsCategoryProviderDiscovery
    from eu.algites.lib.factory.cpdiscovery.impl.standard.aic_category_provider_registry import AIcCategoryProviderRegistry
    from eu.algites.lib.data.smartdataobject.impl.format.xml.aic_xml_format_binding_provider_factory import AIcXmlFormatBindingProviderFactory
    from eu.algites.lib.data.smartdataobject.impl.format.xml.aic_xml_xsd_sdo_string_renderer import AIcXmlXsdSdoStringRenderer
    from eu.algites.lib.data.smartdataobject.impl.format.xml.ais_xml_text_format_profiles import AIsXmlTextFormatProfiles as Profiles
    from eu.algites.lib.text.format.ain_text_output_object_reference_mode import AInTextOutputObjectReferenceMode as Ref
    from eu.algites.lib.data.smartdataobject.ain_sdo_field_value_loading_mode import AInSdoFieldValueLoadingMode as VM

    doc = document(Source.XMLDEFS, 2, 5)
    doc = replace(doc, content=doc.content.replace('</xs:schema>',
                  '<xs:element name="Root" type="Test"/></xs:schema>'))
    result = _pipeline().process((doc,))
    declarations = Emitter.declarations(result.types)
    names = {node.identity: Name(f'AIigT{i}_1', f'AIigT{i}_1', f'aiig_t{i}_1')
             for i, node in enumerate(declarations)}
    outputs = Emitter(_profile(), names, 'xml_choice_fixture').render(result.types)
    for item in outputs:
        if item.language == 'python':
            target = tmp_path / item.relative_path
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_text(item.content)
    monkeypatch.syspath_prepend(str(tmp_path))
    root = next(node for node in declarations if node.name == 'Root')
    symbol = names[root.identity]
    read = getattr(importlib.import_module('xml_choice_fixture.' + symbol.python_module), symbol.python_type)
    methods = {}
    for owner in read.__mro__:
        for name, getter in owner.__dict__.items():
            if AIsAnnotationRegistry.getDeclaredAnnotation(getter, AIaDataObjectField) is not None:
                methods[name] = raw_getter(getter, name[3:])
    discovery = AIcCategoryProviderRegistry()
    discovery.register_factories('xml-choice', (AIcXmlFormatBindingProviderFactory(),))
    monkeypatch.setattr(AIsCategoryProviderDiscovery, '_registry', discovery)
    implementation = AIaSmartDataObjectImplementationBinding(readContracts=(read,))(
        type('Concrete' + read.__name__, (AIcTypedSmartDataObject, read), {**methods, "__init__": AIcSmartDataObject.__init__}))
    registry = AIcSmartDataObjectBindingRegistry.builder().register(implementation).build()
    data = {'Choice1': [{'A': 'aa'}, {'B': None}, {'B': 7}]}
    obj = AIsSmartDataObjectFactory.fromData(read, data, registry)
    xml = AIcXmlXsdSdoStringRenderer(Profiles.XML_XSD).render(obj, VM.RAW_VALUES, Ref.NO_REFERENCES)
    element = ET.fromstring(xml)
    assert [child.tag for child in element] == ['A', 'B', 'B']
    assert element[1].get('{http://www.w3.org/2001/XMLSchema-instance}nil') == 'true'
