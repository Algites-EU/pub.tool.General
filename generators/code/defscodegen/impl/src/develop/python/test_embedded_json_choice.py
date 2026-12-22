"""An explicit sibling CHOICE is one embedded field, not two optional fields."""
from eu.algites.lib.common.techbase.annotation.ais_annotation_registry import AIsAnnotationRegistry
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
from sdo_test_contract_helpers import raw_getter
from copy import deepcopy
import pytest
from test_canonical_schema_frontend import frontend
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    AIcgdElement_1 as Element, AIcgdCollectionNode_1 as CollectionNode,
    AIngComposition_1 as Composition, AIngElementKind_1 as ElementKind,
    AIngSourceInputKind_1 as Source)

KEY = 'x-algites-defscodegen-choice'
SCHEMA = {'type': 'object', 'properties': {
    'Version': {'type': 'string'},
    'TechnologyKinds': {'type': 'object', 'properties': {'Items': {'type': 'array', 'items': {'type': 'string'}}}},
    'TechnologyKindIds': {'type': 'array', 'items': {'type': 'string'}},
    'Extra': {'type': 'integer'}},
    KEY: {'TechnologyKindsSelection': ['TechnologyKinds', 'TechnologyKindIds']},
    'not': {'required': ['TechnologyKinds', 'TechnologyKindIds']}}


@pytest.mark.parametrize('kind', (Source.JSONDEFS, Source.YAMLDEFS))
def test_embedded_choice_storage(kind):
    root = frontend().load_json_or_yaml(SCHEMA, 'artifact.schema.json', kind)
    assert root.structure.composition is Composition.SEQUENCE
    assert [field.name for field in root.structure.children] == ['Version', 'TechnologyKindsSelection', 'Extra']
    group = root.structure.children[1]
    assert group.element_kind is ElementKind.EMBEDDED
    assert (group.min_item_count, group.max_item_count) == (0, 1)
    choice = group.structure.structure
    assert group.structure.name == "TechnologyKindsSelection"
    assert group.structure.origin.name == "DECLARED"
    assert choice.composition is Composition.CHOICE
    assert [field.name for field in choice.children] == ['TechnologyKinds', 'TechnologyKindIds']
    for variant in choice.children:
        field, = variant.structure.structure.children
        assert field.name == variant.name
        assert field.min_item_count == 1
        assert field.source_bindings[kind][0].source_pointer == '#/properties/' + field.name


@pytest.mark.parametrize('groups', ({}, {'Version': ['TechnologyKinds', 'TechnologyKindIds']},
    {'Selection': ['TechnologyKinds']}, {'Selection': ['TechnologyKinds', 'TechnologyKinds']},
    {'Selection': ['TechnologyKinds', 'Missing']},
    {'Selection': ['TechnologyKinds', 'TechnologyKindIds'], 'Other': ['Version', 'TechnologyKindIds']}))
def test_invalid_embedded_groups_fail_closed(groups):
    schema = deepcopy(SCHEMA)
    schema[KEY] = groups
    with pytest.raises(ValueError, match='Invalid x-algites-defscodegen-choice'):
        frontend().load_json_or_yaml(schema, 'artifact.schema.json', Source.JSONDEFS)


def test_required_alternative_cannot_bypass_choice():
    schema = deepcopy(SCHEMA)
    schema['required'] = ['TechnologyKinds']
    with pytest.raises(ValueError, match='required, unsupported or overlapping'):
        frontend().load_json_or_yaml(schema, 'artifact.schema.json', Source.JSONDEFS)


def test_multiple_groups_are_independent():
    schema = deepcopy(SCHEMA)
    schema[KEY]['OtherSelection'] = ['Version', 'Extra']
    root = frontend().load_json_or_yaml(schema, 'artifact.schema.json', Source.YAMLDEFS)
    assert [field.name for field in root.structure.children] == ['OtherSelection', 'TechnologyKindsSelection']
    assert all(field.element_kind is ElementKind.EMBEDDED for field in root.structure.children)


@pytest.mark.parametrize('kind', (Source.JSONDEFS, Source.YAMLDEFS))
def test_embedded_choice_emits_typed_sealed_contract(kind):
    from test_canonical_source_emitter import _pipeline, _emitter
    from eu.algites.tool.codegen.defs.impl.standard.canonical_pipeline import AIcdDefsCodegenSourceDocument
    from eu.algites.tool.codegen.defs.impl.standard.canonical_source_emitter import (
        AIcDefsCodegenCanonicalSourceEmitter as Emitter, AIcdDefsCodegenEmissionName as Name)
    result = _pipeline().process((AIcdDefsCodegenSourceDocument(kind, 'artifact.schema.json', SCHEMA),))
    types = Emitter.declarations(result.types)
    names = {node.identity: Name(f'AIigT{i}', f'AIigT{i}', f'aiig_t{i}') for i,node in enumerate(types)}
    outputs = _emitter(result.types, names).render(result.types)
    java = '\n'.join(item.content for item in outputs if item.language == 'java')
    python = '\n'.join(item.content for item in outputs if item.language == 'python')
    assert 'sealed interface' in java
    fmt = kind.name[:-4].title()
    assert f'AIaDataObjectField{fmt}Schema(embedded = true)' in java
    assert '@eu.algites.lib.data.dataobject.AIaDataObjectField(embedded' not in java
    assert 'getTechnologyKindsSelection()' in java
    assert f'AIaDataObjectField{fmt}Schema(embedded=True)' in python
    assert '@AIaDataObjectField(embedded' not in python
    for item in outputs:
        if item.language == 'python':
            compile(item.content, item.relative_path, 'exec')


def test_shared_enum_is_nominal_for_both_payloads():
    from test_canonical_source_emitter import _pipeline
    from eu.algites.tool.codegen.defs.impl.standard.canonical_pipeline import AIcdDefsCodegenSourceDocument
    from eu.algites.tool.codegen.defs.impl.standard.canonical_source_emitter import AIcDefsCodegenCanonicalSourceEmitter as Emitter
    schema = deepcopy(SCHEMA)
    schema['$defs'] = {'TechnologyKind': {'type': 'string', 'enum': ['java', 'python']},
                       'TechnologyKinds': {'type':'object', 'properties': {
                            'Items': {'type': 'array', 'items': {'$ref':'#/$defs/TechnologyKind'}}}}}
    schema['properties']['TechnologyKinds'] = {'$ref': '#/$defs/TechnologyKinds'}
    schema['properties']['TechnologyKindIds']['items'] = {'$ref': '#/$defs/TechnologyKind'}
    result = _pipeline().process((AIcdDefsCodegenSourceDocument(Source.JSONDEFS, 'artifact.schema.json', schema),))
    types = {node.identity:node for node in Emitter.declarations(result.types)}
    enum = next(node for node in types.values() if node.name == 'TechnologyKind')
    complex_type = next(node for node in types.values() if node.name == 'TechnologyKinds')
    group = next(node for node in types.values() if node.name == 'TechnologyKindsSelection')
    short = group.structure.children[1].structure
    short = types[short.target_identity or short.identity]
    short_item = short.structure.children[0].structure.item
    long_item = complex_type.structure.children[0].structure.item
    assert (short_item.target_identity or short_item.identity) == enum.identity
    assert (long_item.target_identity or long_item.identity) == enum.identity


def test_generated_choice_runtime_roundtrip(tmp_path, monkeypatch):
    """Use actual emitted contracts, not only hand-written variant fixtures."""
    from importlib import import_module
    from test_canonical_source_emitter import _pipeline, _profile
    from eu.algites.tool.codegen.defs.impl.standard.canonical_pipeline import AIcdDefsCodegenSourceDocument
    from eu.algites.tool.codegen.defs.impl.standard.canonical_source_emitter import (
        AIcDefsCodegenCanonicalSourceEmitter as Emitter, AIcdDefsCodegenEmissionName as Name)
    from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
    from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object import AIcSmartDataObject
    from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
    from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_binding_registry import AIcSmartDataObjectBindingRegistry
    from eu.algites.lib.data.smartdataobject.impl.common.ais_smart_data_object_data_tree import AIsSmartDataObjectDataTree
    from eu.algites.lib.data.smartdataobject.impl.common.ais_smart_data_object_factory import AIsSmartDataObjectFactory
    schema = deepcopy(SCHEMA)
    schema['$defs'] = {'TechnologyKind': {'type': 'string', 'enum': ['java', 'python']},
                       'TechnologyKinds': {'type':'object', 'properties': {
                            'Items': {'type':'array', 'items': {'$ref':'#/$defs/TechnologyKind'}}}}}
    schema['properties']['TechnologyKinds'] = {'$ref':'#/$defs/TechnologyKinds'}
    schema['properties']['TechnologyKindIds']['items'] = {'$ref':'#/$defs/TechnologyKind'}
    result = _pipeline().process((AIcdDefsCodegenSourceDocument(Source.JSONDEFS, 'artifact.schema.json', schema),))
    declarations = Emitter.declarations(result.types)
    names = {node.identity:Name(f'AIigT{i}',f'AIigT{i}',f'aiig_t{i}') for i,node in enumerate(declarations)}
    package = 'embedded_choice_runtime_fixture'
    for item in Emitter(_profile(), names, package).render(result.types):
        if item.language == 'python':
            target = tmp_path / item.relative_path
            target.parent.mkdir(parents=True,exist_ok=True)
            target.write_text(item.content)
    monkeypatch.syspath_prepend(str(tmp_path))
    def contract(node):
        name = names[node.identity]
        return getattr(import_module(package + '.' + name.python_module), name.python_type)
    root = next(node for node in declarations if any(getattr(field,'name',None)=='TechnologyKindsSelection'
                for field in getattr(node.structure,'children',())))
    long = next(node for node in declarations if node.name == 'TechnologyKinds')
    enum = contract(next(node for node in declarations if node.name == 'TechnologyKind'))
    root_type = contract(root)
    def concrete(read):
        methods = {}
        for name in (name for name, getter in read.__dict__.items() if AIsAnnotationRegistry.getDeclaredAnnotation(getter, AIaDataObjectField) is not None):
            methods[name] = raw_getter(getattr(read, name), name[3:])
        return AIaSmartDataObjectImplementationBinding(readContracts=(read,))(
            type('Concrete' + read.__name__,(AIcTypedSmartDataObject,read),{**methods, "__init__": AIcSmartDataObject.__init__}))
    registry = (AIcSmartDataObjectBindingRegistry.builder().register(concrete(root_type))
                .register(concrete(contract(long))).build())
    for data in ({'Version':'1','TechnologyKindIds':['java','python']},
                 {'Version':'1','TechnologyKinds':{'Items':['java']}}, {'Version':'1'}):
        obj = AIsSmartDataObjectFactory.fromData(root_type,data,registry)
        selection = obj.getTechnologyKindsSelection()
        if 'TechnologyKindIds' in data:
            assert all(isinstance(item,enum) for item in selection.getTechnologyKindIdsList())
        assert AIsSmartDataObjectDataTree.toData(obj,registry)==data


def test_explicit_choice_group_name_matches_named_xml_group():
    xml = """<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
      <xs:group name="TechnologyKindsSelection"><xs:choice>
        <xs:element name="TechnologyKinds" type="xs:string"/>
        <xs:element name="TechnologyKindIds" type="xs:string"/>
      </xs:choice></xs:group>
      <xs:complexType name="Owner"><xs:sequence>
        <xs:group ref="TechnologyKindsSelection"/>
      </xs:sequence></xs:complexType>
    </xs:schema>"""
    xml_group = next(t for t in frontend().load_xsd(xml, 'named-choice.xsd')
                     if t.name == 'TechnologyKindsSelection')
    assert xml_group.origin.name == 'DECLARED'
    for kind in (Source.JSONDEFS, Source.YAMLDEFS):
        root = frontend().load_json_or_yaml(SCHEMA, 'artifact.schema.json', kind)
        group = root.structure.children[1].structure
        assert group.name == xml_group.name
        assert group.origin == xml_group.origin


EMBEDDED = 'x-algites-defscodegen-embedded-with-semantic-field-name'


def _reference_choice_schema():
    return {
        'type': 'object', 'properties': {'Id': {'type': 'string'}}, 'required': ['Id'],
        '$defs': {
            'SegmentsPayload': {'type': 'object', 'properties': {
                'Segments': {'type': 'array', 'minItems': 1, 'items': {'type': 'string'}}},
                'required': ['Segments']},
            'ChoicePayload': {'type': 'object', 'properties': {
                'ChoiceResolutionKind': {'type': 'string'},
                'Choice': {'type': 'array', 'minItems': 2, 'items': {'type': 'string'}}},
                'required': ['Choice']}},
        'oneOf': [{'$ref': '#/$defs/SegmentsPayload', EMBEDDED: 'Segments'},
                  {'$ref': '#/$defs/ChoicePayload', EMBEDDED: 'Choice'}],
        KEY: {'Content': {'Alternatives': ['Segments', 'Choice'], 'MinOccurs': 1}},
        'unevaluatedProperties': False}


@pytest.mark.parametrize('kind', (Source.JSONDEFS, Source.YAMLDEFS))
def test_embedded_reference_is_composition_not_inheritance(kind):
    schema = {'type': 'object', 'properties': {'Name': {'type': 'string'}},
              '$defs': {'Address': {'type': 'object', 'properties': {'City': {'type': 'string'}}}},
              'allOf': [{'$ref': '#/$defs/Address', EMBEDDED: 'Location'}]}
    root = frontend().load_json_or_yaml(schema, 'person.schema.json', kind)
    assert not root.inherited_from_types
    field = root.structure.children[1]
    assert field.name == 'Location'
    assert field.element_kind is ElementKind.EMBEDDED
    assert field.structure.identity == '#/$defs/Address'
    assert field.min_item_count == field.max_item_count == 1
    assert field.source_bindings[kind][0].source_pointer == '#/allOf/0'


@pytest.mark.parametrize('kind', (Source.JSONDEFS, Source.YAMLDEFS))
def test_embedded_reference_choice_has_direct_payload_fields(kind):
    schema = _reference_choice_schema()
    root = frontend().load_json_or_yaml(schema, 'composition.schema.json', kind)
    assert [field.name for field in root.structure.children] == ['Id', 'Content']
    group = root.structure.children[1]
    assert group.min_item_count == 1
    variants = group.structure.structure.children
    assert [variant.name for variant in variants] == ['Segments', 'Choice']
    assert [field.name for field in variants[0].structure.structure.children] == ['Segments']
    fields = variants[1].structure.structure.children
    assert [field.name for field in fields] == ['ChoiceResolutionKind', 'Choice']
    assert [field.min_item_count for field in fields] == [0, 1]
    from jsonschema import Draft202012Validator
    validator = Draft202012Validator(schema)
    assert validator.is_valid({'Id': 'example', 'Segments': ['x']})
    assert validator.is_valid({'Id': 'example', 'ChoiceResolutionKind': 'first_match', 'Choice': ['x', 'y']})
    assert validator.is_valid({'Id': 'example', 'Choice': ['x', 'y']})
    assert not validator.is_valid({'Id': 'example', 'Segments': ['x'], 'ChoiceResolutionKind': 'first_match'})
    assert not validator.is_valid({'Id': 'example', 'Segments': ['x'], 'Choice': ['x', 'y']})
    assert not validator.is_valid({'Id': 'example', 'Choice': {'Choice': ['x', 'y']}})


@pytest.mark.parametrize('marker', (True, False, '', 'not a name'))
def test_invalid_embedded_reference_names(marker):
    schema = _reference_choice_schema()
    schema['oneOf'][1][EMBEDDED] = marker
    with pytest.raises(ValueError, match='00747'):
        frontend().load_json_or_yaml(schema, 'composition.schema.json', Source.JSONDEFS)


def test_embedded_reference_must_be_structurally_claimed():
    schema = _reference_choice_schema()
    del schema[KEY]
    with pytest.raises(ValueError, match='00747'):
        frontend().load_json_or_yaml(schema, 'composition.schema.json', Source.JSONDEFS)


def test_xml_named_sequence_choice_has_direct_payload_fields():
    xml = """<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
      <xs:group name="Choice"><xs:sequence>
        <xs:element name="ChoiceResolutionKind" type="xs:string" minOccurs="0"/>
        <xs:element name="Choice" type="xs:string" minOccurs="2" maxOccurs="unbounded"/>
      </xs:sequence></xs:group>
      <xs:group name="Content"><xs:choice>
        <xs:element name="Segments" type="xs:string" maxOccurs="unbounded"/>
        <xs:group ref="Choice"/>
      </xs:choice></xs:group>
    </xs:schema>"""
    nodes = frontend().load_xsd(xml, 'choice.xsd')
    group = next(node for node in nodes if node.name == 'Content')
    variants = group.structure.children
    assert [variant.name for variant in variants] == ['Segments', 'Choice']
    fields = variants[1].structure.structure.children
    assert [field.name for field in fields] == ['ChoiceResolutionKind', 'Choice']
    assert all(isinstance(field, Element) for field in fields)
    assert [(field.min_item_count, field.max_item_count) for field in fields] == [(0, 1), (1, 1)]
    collection = fields[1].structure
    assert isinstance(collection, CollectionNode)
    assert (collection.min_item_count, collection.max_item_count) == (2, -1)


def test_generated_embedded_reference_variants_roundtrip(tmp_path, monkeypatch):
    """The emitted exclusive variants expose their fields without a payload getter."""
    from importlib import import_module
    from test_canonical_source_emitter import _pipeline, _profile
    from eu.algites.tool.codegen.defs.impl.standard.canonical_pipeline import AIcdDefsCodegenSourceDocument
    from eu.algites.tool.codegen.defs.impl.standard.canonical_source_emitter import (
        AIcDefsCodegenCanonicalSourceEmitter as Emitter, AIcdDefsCodegenEmissionName as Name)
    from eu.algites.lib.data.smartdataobject.impl.common.aia_smart_data_object_implementation_binding import AIaSmartDataObjectImplementationBinding
    from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object import AIcSmartDataObject
    from eu.algites.lib.data.smartdataobject.impl.common.aic_typed_smart_data_object import AIcTypedSmartDataObject
    from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_binding_registry import AIcSmartDataObjectBindingRegistry
    from eu.algites.lib.data.smartdataobject.impl.common.ais_smart_data_object_data_tree import AIsSmartDataObjectDataTree
    from eu.algites.lib.data.smartdataobject.impl.common.ais_smart_data_object_factory import AIsSmartDataObjectFactory
    schema = _reference_choice_schema()
    result = _pipeline().process((AIcdDefsCodegenSourceDocument(Source.JSONDEFS, 'composition.schema.json', schema),))
    declarations = Emitter.declarations(result.types)
    names = {node.identity: Name(f'AIigT{i}', f'AIigT{i}', f'aiig_t{i}') for i, node in enumerate(declarations)}
    package = 'embedded_reference_runtime_fixture'
    outputs = Emitter(_profile(), names, package).render(result.types)
    for item in outputs:
        if item.language == 'python':
            target = tmp_path / item.relative_path
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_text(item.content)
    monkeypatch.syspath_prepend(str(tmp_path))
    root = next(node for node in declarations if any(getattr(field, 'name', None) == 'Content'
                for field in getattr(node.structure, 'children', ())))
    name = names[root.identity]
    read = getattr(import_module(package + '.' + name.python_module), name.python_type)
    methods = {method: raw_getter(getattr(read, method), method[3:]) for method, getter in read.__dict__.items()
               if AIsAnnotationRegistry.getDeclaredAnnotation(getter, AIaDataObjectField) is not None}
    concrete = AIaSmartDataObjectImplementationBinding(readContracts=(read,))(
        type('Concrete' + read.__name__, (AIcTypedSmartDataObject, read),
             {**methods, '__init__': AIcSmartDataObject.__init__}))
    registry = AIcSmartDataObjectBindingRegistry.builder().register(concrete).build()
    for data in ({'Id': 'example', 'Segments': ['one']},
                 {'Id': 'example', 'Choice': ['one', 'two']},
                 {'Id': 'example', 'ChoiceResolutionKind': 'first_match', 'Choice': ['one', 'two']}):
        obj = AIsSmartDataObjectFactory.fromData(read, data, registry)
        selection = obj.getContent()
        if 'Segments' in data:
            assert list(selection.getSegmentsList()) == data['Segments']
        else:
            assert list(selection.getChoiceList()) == data['Choice']
            assert selection.getChoiceResolutionKind() == data.get('ChoiceResolutionKind')
        assert AIsSmartDataObjectDataTree.toData(obj, registry) == data
