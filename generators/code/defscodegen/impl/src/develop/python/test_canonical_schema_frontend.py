"""Integration checks for the independent source-to-canonical frontends."""
from eu.algites.tool.codegen.defs.impl.standard.canonical_identity_index import SchemaIdentityKey
import sys
import warnings
from pathlib import Path
import yaml
import pytest

TOOL = next(p for p in Path(__file__).resolve().parents if p.name == 'pub.tool.General')
for path in (TOOL / 'generators/code/common/src/product/python',
             TOOL / 'generators/code/defscodegen/intf/src/product/python',
             TOOL / 'generators/code/defscodegen/impl/src/product/python'):
    sys.path.insert(0, str(path))

from eu.algites.tool.codegen.common.naming_profiles import resolve_codegen_naming_profiles
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    AIngStructureKind_1 as Kind, AIngMapKind_1 as MapKind,
    AIngComposition_1 as Composition, AIngSourceInputKind_1 as SourceKind,
    AIngResolutionState_1 as Resolution, AIngDefinitionOrigin_1 as Origin)
from eu.algites.tool.codegen.defs.impl.standard.canonical_schema_frontend import AIcDefsCodegenCanonicalSchemaFrontend


def frontend():
    config = TOOL / 'generators/code/profile/algites/src/product/config/eu/algites/lib/naming/convention/sourcecode'
    c = yaml.safe_load((config/'algites-java-common-codegen-conventions.yml').read_text())
    d = yaml.safe_load((config/'algites-java-defs-codegen-conventions.yml').read_text())
    return AIcDefsCodegenCanonicalSchemaFrontend(resolve_codegen_naming_profiles(c,
        'algites-java-codegen-common_1', d, 'algites-java-defscodegen-standard_1'))

@pytest.mark.parametrize('kind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS, SourceKind.XMLDEFS))
def test_nested_canonical_identity_uses_configured_local_names(kind):
    from eu.algites.tool.codegen.defs.impl.standard.canonical_identity_index import (
        TypeIdentityKey, declaration_keys, CanonicalIdentityIndex)

    schema = SchemaIdentityKey(None, ("example",), "company", "1")
    resource = "company.schema"
    if kind is SourceKind.XMLDEFS:
        roots = frontend().load_xsd(
            """<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
                <xs:complexType name="Company"><xs:sequence>
                  <xs:element name="Address"><xs:complexType><xs:sequence>
                    <xs:element name="StreetLocation"><xs:complexType><xs:sequence>
                      <xs:element name="street" type="xs:string"/>
                    </xs:sequence></xs:complexType></xs:element>
                  </xs:sequence></xs:complexType></xs:element>
                </xs:sequence></xs:complexType></xs:schema>""",
            resource, schema_identity=schema)
    else:
        roots = (frontend().load_json_or_yaml(
            {'type': 'object', 'properties': {'Address': {'type': 'object', 'properties': {
                'StreetLocation': {'type': 'object', 'properties': {'street': {'type': 'string'}}}}}}},
            resource, kind, root_name='Company', schema_identity=schema),)
    keys = declaration_keys(roots, {resource: schema})
    expected = TypeIdentityKey(schema, ("Company", "PropertyAddress"), "PropertyStreetLocation")
    index = CanonicalIdentityIndex(roots, keys)
    assert index.resolve_type(expected) is roots[0].structure.children[0].structure.structure.children[0].structure


class TestSchemaFrontendSemantics:
    """Functional tests grouped by the business contract, not a snapshot number."""

    @staticmethod
    @pytest.mark.parametrize('kind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS))
    def test_object_fields_integrated_map_and_precise_source_binding(kind):
        source = {'$id':'https://example.org/a','title':'Person','type':'object','properties':{
            'first/name':{'type':'string'}, 'contact':{'type':'object','properties':{'age':{'type':'integer'}}}},
            'additionalProperties':{'type':'boolean'}}
        root = frontend().load_json_or_yaml(source, 'person.schema.json', kind)
        assert root.kind == Kind.TYPE and root.identity == 'https://example.org/a'
        assert root.structure.kind == Kind.ELEMENTLIST
        name, contact, additional = root.structure.children
        assert name.name == 'first/name'
        assert name.source_bindings[kind][0].source_pointer == '#/properties/first~1name'
        assert contact.structure.origin == Origin.SYNTHETIC
        assert contact.structure.name == 'PropertyContact'
        assert additional.kind == Kind.MAP
        assert additional.map_kind == MapKind.INTEGRATED_PROPERTY_MAP
        assert additional.value_type.kind == Kind.SCALAR
        assert additional.source_bindings[kind][0].source_pointer == '#/additionalProperties'

    @staticmethod
    @pytest.mark.parametrize('start', (0, 1))
    def test_tuple_accessor_and_synthetic_type_numbering(start):
        config = TOOL / 'generators/code/profile/algites/src/product/config/eu/algites/lib/naming/convention/sourcecode'
        common = yaml.safe_load((config/'algites-java-common-codegen-conventions.yml').read_text())
        defs = yaml.safe_load((config/'algites-java-defs-codegen-conventions.yml').read_text())
        next(entry for entry in common['CommonCodegenNameConventions']['NameConventions']['NameConvention']
             if entry['name'] == 'algites-java-codegen-common_1')['IndexesStartingFrom'] = start
        naming = resolve_codegen_naming_profiles(common, 'algites-java-codegen-common_1',
                                                  defs, 'algites-java-defscodegen-standard_1')
        root = AIcDefsCodegenCanonicalSchemaFrontend(naming).load_json_or_yaml(
            {'type':'array', 'prefixItems':[{'type':'string'}, {'type':'boolean'}],
             'items':{'type':'integer'}}, 'tuple.json', SourceKind.JSONDEFS, root_name='tuple')
        first, second, rest = root.structure.children
        assert [first.name, second.name] == [f'getItem{start}', f'getItem{start+1}']
        assert first.structure.name == f'PositionItem{start}'
        assert first.structure.origin == Origin.SYNTHETIC
        assert rest.structure.kind == Kind.COLLECTION and rest.structure.item.kind == Kind.SCALAR

    @staticmethod
    def test_oneof_reference_and_no_implicit_choice_for_array():
        """Validation-only oneOf cannot define or replace structural members."""
        source = {'title':'ChoiceHolder','type':'object','properties':{
            'value':{'oneOf':[{'type':'integer'}, {'$ref':'#/$defs/item'}]},
            'items':{'type':'array','items':{'type':'string'}}}}
        with pytest.warns(UserWarning, match='oneOf'):
            root = frontend().load_json_or_yaml(source,'schema.json',SourceKind.JSONDEFS)
        assert root.structure.composition == Composition.SEQUENCE
        assert root.structure.children[0].structure.kind == Kind.SCALAR
        assert root.structure.children[1].structure.kind == Kind.COLLECTION

    @staticmethod
    def test_xsd_sequence_all_and_repetition_without_map():
        xml = '''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
        <xs:complexType name="Person"><xs:sequence>
          <xs:element name="Name" type="xs:string"/>
          <xs:element name="Children" type="xs:integer" maxOccurs="unbounded"/>
          <xs:choice><xs:element name="Postal" type="xs:string"/>
            <xs:element name="Email" type="xs:string"/></xs:choice>
        </xs:sequence></xs:complexType>
        <xs:complexType name="Config"><xs:all>
          <xs:element name="Enabled" type="xs:boolean"/>
          <xs:element name="Count" type="xs:int"/>
        </xs:all></xs:complexType></xs:schema>'''
        a,b = frontend().load_xsd(xml, 'schema.xsd')
        assert [a.name,b.name] == ['Person', 'Config']
        assert a.structure.composition == Composition.SEQUENCE
        assert [x.kind for x in a.structure.children] == [Kind.ELEMENT, Kind.COLLECTION, Kind.ELEMENT]
        assert a.structure.children[2].structure.structure.composition == Composition.CHOICE
        assert b.structure.composition == Composition.ALL
        assert [x.name for x in b.structure.children] == ['Enabled','Count']
        assert not any(x.kind == Kind.MAP for x in a.structure.children)

    @staticmethod
    @pytest.mark.parametrize('kind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS))
    @pytest.mark.parametrize('fragment,diagnostic', (
        ({'type': 'unsupported'}, 'Unknown JSON Schema type'),
        ({'enum': [1, True]}, 'Mixed or incompatible enum scalar kinds'),
        ({'type': 'string', 'enum': ['a', 1]}, 'Mixed or incompatible enum scalar kinds'),
        ({'type': 'array', 'items': False}, 'Boolean items'),
    ))
    def test_unsupported_json_semantics_are_not_silently_discarded(kind, fragment, diagnostic):
        with pytest.raises((ValueError, NotImplementedError), match=diagnostic):
            frontend().load_json_or_yaml(fragment, 'invalid.schema.json', kind)

    @staticmethod
    @pytest.mark.parametrize('kind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS))
    def test_heterogeneous_scalar_union(kind):
        from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
            AIngResolutionTerminalTypeNodeKind_1 as TerminalKind)
        locRoot = frontend().load_json_or_yaml(
            {'type': ['string', 'integer']}, 'union.schema.json', kind)
        assert locRoot.structure.resolution_terminal_type_node_kind is TerminalKind.VARIANT_SCALAR

    @staticmethod
    @pytest.mark.parametrize('kind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS))
    def test_unconstrained_array_is_not_misrepresented_as_empty_tuple(kind):
        result = frontend().load_json_or_yaml({'type': 'array'}, 'array.schema.json', kind)
        assert result.structure.kind == Kind.COLLECTION
        assert result.structure.item.kind == Kind.SCALAR
        result = frontend().load_json_or_yaml(
            {'type': 'array', 'prefixItems': [{'type': 'string'}]},
            'tuple.schema.json', kind)
        assert result.structure.kind == Kind.ELEMENTLIST
        assert result.structure.children[-1].structure.kind == Kind.COLLECTION


@pytest.mark.parametrize('kind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS))
@pytest.mark.parametrize('literal,declared,base,wire', (
    ('https://example.org/schema', 'string', 'STRING', 'https://example.org/schema'),
    ('ready', None, 'STRING', 'ready'),
    (7, 'integer', 'INTEGER', '7'),
    (7, 'number', 'INTEGER', '7'),
    (True, 'boolean', 'BOOLEAN', 'true'),
))
def test_scalar_const_is_lossless_singleton_enum(kind, literal, declared, base, wire):
    """Both dialects retain the fixed scalar restriction in the canonical model."""
    const_schema = {'const': literal}
    if declared is not None:
        const_schema['type'] = declared
    root = frontend().load_json_or_yaml(
        {'type': 'object', 'properties': {'fixed': const_schema}}, 'fixed.json', kind)
    field = root.structure.children[0]
    assert field.structure.origin == Origin.SYNTHETIC
    assert field.structure.structure.kind == Kind.ENUM
    assert field.structure.structure.base_scalar_type.name == base
    assert [item.wire_value for item in field.structure.structure.values] == [wire]


@pytest.mark.parametrize('kind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS))
@pytest.mark.parametrize('fixed,extra,reason', (
    (7, {'type': 'string'}, 'conflicts with declared type'),
    ('ready', {'enum': ['waiting']}, 'not allowed by enum'),
    (True, {'enum': [1]}, 'not allowed by enum'),
    ({'a': 1}, {}, 'Structured JSON Schema const'),
    ([1, 2], {}, 'Structured JSON Schema const'),
    (None, {}, 'Null const'),
    (1.5, {}, 'Non-integer numeric const'),
))
def test_unsupported_or_contradictory_const_fails_closed(kind, fixed, extra, reason):
    """A fixed value must not silently become a string or lose constraints."""
    with pytest.raises((ValueError, NotImplementedError), match=reason):
        frontend().load_json_or_yaml({'const': fixed, **extra}, 'fixed.json', kind)


@pytest.mark.parametrize('kind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS))
def test_configured_schema_metadata_is_not_generated_as_a_field(kind):
    """The configured $schema field is metadata, not a DataObject getter."""
    root = frontend().load_json_or_yaml({
        'type': 'object',
        'properties': {
            '$schema': {'type': 'string', 'const': 'urn:representation-specific'},
            'fixed': {'type': 'string', 'const': 'business-value'},
        },
        'required': ['$schema', 'fixed'],
    }, 'metadata.json', kind)
    assert [item.name for item in root.structure.children] == ['fixed']
    assert root.structure.children[0].structure.structure.values[0].wire_value == 'business-value'


def test_local_xsd_key_on_named_complex_type_is_element_scoped():
    """A named xs:complexType can be keyed at one element usage only."""
    source = '''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
      xmlns:tns="urn:keys" targetNamespace="urn:keys">
      <xs:complexType name="Container"><xs:sequence>
        <xs:element name="Keyed" type="tns:Entries"><xs:key name="ByName">
          <xs:selector xpath="Entry"/><xs:field xpath="@name"/>
        </xs:key></xs:element>
        <xs:element name="Ordinary" type="tns:Entries"/>
      </xs:sequence></xs:complexType>
      <xs:complexType name="Entries"><xs:sequence>
        <xs:element name="Entry" maxOccurs="unbounded"><xs:complexType>
          <xs:attribute name="name" type="xs:string" use="required"/>
        </xs:complexType></xs:element>
      </xs:sequence></xs:complexType>
    </xs:schema>'''
    types = {item.name: item for item in frontend().load_xsd(source, 'named-keys.xsd')}
    keyed, ordinary = types['Container'].structure.children
    # A locally scoped xs:key belongs to the referring element occurrence,
    # never a synthetic clone of its referenced nominal type.
    assert keyed.structure.origin == Origin.NATIVE_DECLARATION
    assert keyed.key_definitions[0].identifier == 'ByName'
    assert keyed.key_definitions[0].selector == 'Entry'
    assert ordinary.structure.identity == types['Entries'].identity
    assert not types['Entries'].structure.children[0].key_definitions


def test_local_xsd_key_on_unknown_complex_type_is_explicitly_rejected():
    """An imported type is not silently dereferenced without its declaration."""
    source = '''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
      xmlns:ext="urn:external" targetNamespace="urn:local">
      <xs:complexType name="Owner"><xs:sequence>
        <xs:element name="Keyed" type="ext:Entries"><xs:key name="ByName">
          <xs:selector xpath="Entry"/><xs:field xpath="@name"/>
        </xs:key></xs:element>
      </xs:sequence></xs:complexType></xs:schema>'''
    with pytest.raises(NotImplementedError, match=r'named-keys.xsd.*ext:Entries'):
        # QName verified as imported, but its definition is not part of this XSD.
        selected = frontend()
        selected.external_xsd_types = frozenset({'{urn:external}Entries'})
        selected.load_xsd(source, 'named-keys.xsd')


def test_xsd_choice_sequence_is_one_atomic_alternative():
    """A Name/Regexp pair must not become two independent choice branches."""
    xml = '''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
      <xs:complexType name="Choice"><xs:choice>
        <xs:element name="Literal" type="xs:string"/>
        <xs:sequence><xs:element name="Name" type="xs:string"/>
          <xs:element name="Regexp" type="xs:string"/></xs:sequence>
      </xs:choice></xs:complexType></xs:schema>'''
    root, = frontend().load_xsd(xml, 'choice-group.xsd')
    choices = root.structure.children
    assert [item.name for item in choices] == ['Literal', 'NameRegexp']
    group = choices[1].structure.structure
    assert [item.name for item in group.children] == ['Name', 'Regexp']


def test_actual_naming_conventions_xsd_parses_with_keys():
    """The actual ABI seed XSD must pass the new frontend, not only fixtures."""
    library = TOOL.parent / 'pub.lib.General'
    source = library / ('naming/convention/model/src/product/xmldefs/eu/algites/lib/'
                        'naming/convention/common-naming-conventions_1.xsd')
    # In a standalone tool checkout, this sibling may not be available.
    if not source.exists():
        pytest.skip('pub.lib.General checkpoint unavailable')
    nodes = frontend().load_xsd(source.read_text(), str(source))
    common = next(node for node in nodes if node.name == 'CommonNamingConventions')
    expected = {'VariableConventions': ('VariableConvention', '@name'),
                'NameFragments': ('NameFragment', '@name'),
                'NameCompositions': ('NameComposition', '@NameCompositionId')}
    for field, (selector, key_field) in expected.items():
        member = next(member for member in common.structure.children if member.name == field)
        key, = member.key_definitions
        assert key.required and key.selector == selector and key.fields == (key_field,)


@pytest.mark.parametrize('kind, extension', (
    (SourceKind.JSONDEFS, 'jsondef.schema.json'),
    (SourceKind.YAMLDEFS, 'yamldef.schema.json'),
    (SourceKind.XMLDEFS, 'xsd')))
def test_actual_naming_choice_variants_have_direct_payloads(kind, extension):
    """The real naming definitions expose the same exclusive payload fields."""
    import json
    library = TOOL.parent / 'pub.lib.General'
    source = (library / 'naming/convention/model/src/product' / kind.name.lower() /
              'eu/algites/lib/naming/convention' / ('common-naming-conventions_1.' + extension))
    if not source.exists():
        pytest.skip('pub.lib.General checkpoint unavailable')
    loader = frontend()
    if kind is SourceKind.XMLDEFS:
        nodes = loader.load_xsd(source.read_text(), str(source))
    else:
        nodes = loader.load_json_or_yaml_types(json.loads(source.read_text()), str(source), kind)
    composition = next(node for node in nodes if node.name == 'NameComposition')
    assert {field.name for field in composition.structure.children} == {'NameCompositionId', 'Content'}
    content = next(field for field in composition.structure.children if field.name == 'Content')
    assert content.min_item_count == content.max_item_count == 1
    group = (next(node for node in nodes if node.name == 'Content')
             if kind is SourceKind.XMLDEFS else content.structure)
    assert group.structure.composition is Composition.CHOICE
    segments, choice = group.structure.children
    assert [segments.name, choice.name] == ['Segments', 'Choice']
    for variant, names, bound, item_type in (
        (segments, ['Segments'], 1, 'NameFragmentsSegmentChoice'),
        (choice, ['ChoiceResolutionKind', 'Choice'], 2, 'NameCompositionReference')):
        assert variant.min_item_count == 0 and variant.max_item_count == 1
        payload = variant.structure.structure
        assert payload.composition is Composition.SEQUENCE
        assert [field.name for field in payload.children] == names
        collection = payload.children[-1]
        assert collection.kind == Kind.ELEMENT
        assert collection.min_item_count == collection.max_item_count == 1
        collection = collection.structure
        assert collection.kind == Kind.COLLECTION
        assert (collection.min_item_count, collection.max_item_count) == (bound, -1)
        assert collection.item.name == item_type
    policy = choice.structure.structure.children[0]
    assert policy.min_item_count == 0 and policy.max_item_count == 1
    assert policy.structure.name == 'ChoiceResolutionKind'


@pytest.mark.parametrize('kind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS))
def test_inline_property_enum_uses_dialect_neutral_naming_role(kind):
    """An inline JSON/YAML enum follows the same local member name as XSD."""
    source = {'title': 'Person', 'type': 'object', 'properties': {
        'Status': {'type': 'string', 'enum': ['active', 'inactive']},
        'Level': {'type': 'integer', 'enum': [1, 2]},
        'Fixed': {'type': 'string', 'const': 'yes'},
        'Details': {'type': 'object', 'properties': {'name': {'type': 'string'}}},
    }}
    root = frontend().load_json_or_yaml(source, 'inline-enum.schema.json', kind, root_name='Person')
    status, level, fixed, details = root.structure.children
    assert [x.structure.name for x in (status, level, fixed)] == [
        'Status', 'Level', 'Fixed']
    for field in (status, level, fixed):
        assert field.structure.origin == Origin.SYNTHETIC
        assert field.structure.structure.kind == Kind.ENUM
        assert field.structure.path_segments[1] == 'synthetic_inline_enum_type'
        assert field.structure.source_bindings[kind][0].source_pointer.startswith('#/properties/')
    assert details.structure.name == 'PropertyDetails'
    assert details.structure.path_segments[1] == 'synthetic_property_type'


def test_inline_property_enum_name_matches_xml_enum():
    """XSD and JSON use the same naming convention rather than hardcoded names."""
    xsd = '''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
      <xs:complexType name="Person"><xs:sequence>
        <xs:element name="Status"><xs:simpleType><xs:restriction base="xs:string">
          <xs:enumeration value="active"/><xs:enumeration value="inactive"/>
        </xs:restriction></xs:simpleType></xs:element>
      </xs:sequence></xs:complexType>
    </xs:schema>'''
    (person,) = frontend().load_xsd(xsd, 'person.xsd')
    xml_enum = person.structure.children[0].structure
    assert xml_enum.name == 'Status'
    assert xml_enum.path_segments[1] == 'synthetic_inline_enum_type'
    for kind in (SourceKind.JSONDEFS, SourceKind.YAMLDEFS):
        root = frontend().load_json_or_yaml({
            'title': 'Person', 'type': 'object',
            'properties': {'Status': {'type': 'string', 'enum': ['active', 'inactive']}},
        }, 'person.json', kind)
        json_enum = root.structure.children[0].structure
        assert json_enum.name == xml_enum.name
        assert json_enum.path_segments[1] == xml_enum.path_segments[1]
        assert json_enum.structure.values == xml_enum.structure.values


@pytest.mark.parametrize('kind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS))
def test_named_enum_reference_does_not_gain_inline_enum_type(kind):
    """A $defs enum has its own declared identity; no synthetic enum is added."""
    source = {'$id': 'urn:types', '$defs': {
        'Person': {'type': 'object', 'properties': {'Status': {'$ref': '#/$defs/Status'}}},
        'Status': {'type': 'string', 'enum': ['active', 'inactive']}}}
    types = frontend().load_json_or_yaml_types(source, 'named.json', kind)
    assert [node.name for node in types] == ['Person', 'Status']
    status = types[1]
    assert status.origin == Origin.NATIVE_DECLARATION
    assert status.structure.kind == Kind.ENUM
    assert types[0].structure.children[0].structure.kind != Kind.ENUM


@pytest.mark.parametrize('kind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS))
def test_inline_object_key_enum_uses_inline_enum_role(kind):
    """Indexed JSON/YAML object keys are also anonymous enum declarations."""
    source = {'title': 'Person', 'type': 'object', 'properties': {
        'Entries': {'type': 'object',
                    'x-algites-defscodegen-key': {'id': 'ByCode', 'field-name': 'Code'},
                    'propertyNames': {'type': 'string', 'enum': ['A', 'B']},
                    'additionalProperties': {'type': 'string'}}}}
    root = frontend().load_json_or_yaml(source, 'keyed.schema.json', kind, root_name='Person')
    indexed = root.structure.children[0].structure
    assert indexed.kind == Kind.COLLECTION
    key = indexed.item.structure.children[0].structure
    assert key.name == 'Code'
    assert key.path_segments[1] == 'synthetic_inline_enum_type'
    assert key.structure.kind == Kind.ENUM


@pytest.mark.parametrize('kind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS))
def test_synthetic_types_inherit_own_document_filename_version(kind):
    """Nested object and enum TYPEs must not use another document's version."""
    instance = frontend()
    for version in ('1', '7'):
        resource = f'person_{version}.schema.json'
        types = instance.load_json_or_yaml_types({
            '$id': f'https://example.org/person_{version}',
            'type': 'object',
            'properties': {
                'state': {'type': 'string', 'enum': ['on', 'off']},
                'details': {'type': 'object', 'properties': {'name': {'type': 'string'}}},
            },
            '$defs': {'Detail': {'type': 'object', 'properties': {
                'status': {'type': 'string', 'enum': ['on', 'off']},
            }}},
        }, resource, kind, root_name='Person', schema_identity=SchemaIdentityKey(None, (), "test", version))
        root, detail = types
        assert root.schema_version == version
        assert detail.schema_version == version
        for node in (root, detail):
            for field in node.structure.children:
                if field.structure.origin == Origin.SYNTHETIC:
                    assert field.structure.schema_version == version, (
                        resource, node.name, field.name, field.structure.name)


def test_xsd_inline_types_inherit_own_document_filename_version():
    """XSD inline synthetic types use the version of the containing XSD."""
    instance = frontend()
    for version in ('1', '7'):
        xml = '''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
          targetNamespace="urn:test"><xs:complexType name="Person"><xs:sequence>
          <xs:element name="State"><xs:simpleType>
            <xs:restriction base="xs:string"><xs:enumeration value="on"/>
              <xs:enumeration value="off"/></xs:restriction>
          </xs:simpleType></xs:element>
          <xs:element name="Details"><xs:complexType><xs:sequence>
            <xs:element name="Name" type="xs:string"/>
          </xs:sequence></xs:complexType></xs:element>
        </xs:sequence></xs:complexType></xs:schema>'''
        (root,) = instance.load_xsd(xml, f'person_{version}.xsd',
                                     schema_identity=SchemaIdentityKey(None, (), "test", version))
        assert root.schema_version == version
        for field in root.structure.children:
            assert field.structure.origin == Origin.SYNTHETIC
            assert field.structure.schema_version == version


def test_direct_named_root_alias_emits_exactly_one_contract_for_both_formats():
    """A validating root alias must not duplicate its named canonical type."""
    source = {
        '$id': 'https://example.org/credential-document_1.jsondef.schema.json',
        'x-algites-schema-id': 'eu.algites.lib.security.credentials.core.credential-document',
        'x-algites-schema-version': 1,
        '$ref': '#/$defs/CredentialDocument',
        '$defs': {
            'CredentialDocument': {
                'type': 'object',
                'properties': {'Profile': {'type': 'array', 'items': {'type': 'string'}}}
            },
            'ProfileType': {'type': 'object', 'properties': {'Id': {'type': 'string'}}},
        }
    }
    for kind in (SourceKind.JSONDEFS, SourceKind.YAMLDEFS):
        roots = frontend().load_json_or_yaml_types(
            source, 'credential-document_1.schema.json', kind,
            root_name='CredentialDocument', schema_identity=SchemaIdentityKey(None, (), "test", '1'))
        assert [item.name for item in roots] == ['CredentialDocument', 'ProfileType']
        assert [item.source_bindings[kind][0].representation_kind for item in roots] == [
            '$defs', '$defs']


@pytest.mark.parametrize('kind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS))
@pytest.mark.parametrize('reverse', (False, True))
def test_document_metadata_allof_preserves_inheritance(kind, reverse):
    from copy import deepcopy
    source = {'$defs': {'Content': {'type': 'object', 'properties': {'value': {'type': 'string'}}}},
              'allOf': [{'type': 'object', 'properties': {'$schema': {'type': 'string'}}},
                        {'$ref': '#/$defs/Content'}], 'unevaluatedProperties': False}
    if reverse:
        source['allOf'].reverse()
    original = deepcopy(source)
    with pytest.warns(UserWarning, match='unevaluatedProperties'):
        root, content = frontend().load_json_or_yaml_types(source, 'document.json', kind)
    assert root.structure.kind == Kind.ELEMENTLIST
    assert not root.structure.children
    assert root.inherited_from_types == ('#/$defs/Content',)
    assert [field.name for field in content.structure.children] == ['value']
    assert content.name == 'DocumentPropertyContent'
    assert source == original


@pytest.mark.parametrize('kind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS))
@pytest.mark.parametrize('unsupported', ('business-field', 'nonobject-target', 'closed-conjunct'))
def test_document_metadata_allof_does_not_hide_other_intersections(kind, unsupported):
    source = {'$defs': {'Content': {'type': 'object'}},
              'allOf': [{'type': 'object', 'properties': {'$schema': {'type': 'string'}}},
                        {'$ref': '#/$defs/Content'}]}
    if unsupported == 'business-field':
        source['allOf'][0]['properties']['value'] = {'type': 'string'}
    elif unsupported == 'nonobject-target':
        source['$defs']['Content']['type'] = 'string'
    else:
        source['allOf'][0]['additionalProperties'] = False
    with pytest.raises(NotImplementedError, match='Inline non-scalar allOf'):
        frontend().load_json_or_yaml(source, 'document.json', kind)


@pytest.mark.parametrize('kind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS))
def test_document_content_helper_names_are_scoped_by_owner(kind):
    locSource = {'allOf': [{'type': 'object', 'properties': {'$schema': {'type': 'string'}}},
                            {'$ref': '#/$defs/Content'}],
                 '$defs': {'Content': {'type': 'object', 'properties': {'value': {'type': 'string'}}},
                           'Embedded': {'$anchor': 'Embedded', 'allOf': [{'$ref': '#/$defs/Content'}]}}}
    locFrontend = frontend()
    locFirst = locFrontend.load_json_or_yaml_types(locSource, 'first.json', kind)
    locSecond = locFrontend.load_json_or_yaml_types(locSource, 'second.json', kind)
    assert [t.name for t in locFirst] == ['First', 'FirstPropertyContent', 'FirstPropertyEmbedded']
    assert [t.name for t in locSecond] == ['Second', 'SecondPropertyContent', 'SecondPropertyEmbedded']
    assert locFirst[1].identity == 'first.json#/$defs/Content'
    assert locFirst[2].source_bindings[kind][0].source_pointer == '#/$defs/Embedded'


def test_enum_item_documentation_across_dialects():
    source = {'title': 'Mode', 'type': 'string', 'enum': ['a', 'b'],
              'oneOf': [{'const': 'a', 'description': 'First mode.'},
                        {'const': 'b', 'description': 'Second mode.'}]}
    for kind in (SourceKind.JSONDEFS, SourceKind.YAMLDEFS):
        with warnings.catch_warnings():
            warnings.simplefilter('error', UserWarning)
            root = frontend().load_json_or_yaml(source, 'mode.schema.json', kind)
        assert [v.description for v in root.structure.values] == ['First mode.', 'Second mode.']
    xml = """<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
      <xs:simpleType name="Mode"><xs:restriction base="xs:string">
        <xs:enumeration value="a"><xs:annotation><xs:documentation>First mode.</xs:documentation></xs:annotation></xs:enumeration>
        <xs:enumeration value="b"><xs:annotation><xs:documentation>Second mode.</xs:documentation></xs:annotation></xs:enumeration>
      </xs:restriction></xs:simpleType></xs:schema>"""
    root, = frontend().load_xsd(xml, 'mode.xsd')
    assert [v.description for v in root.structure.values] == ['First mode.', 'Second mode.']


@pytest.mark.parametrize('kind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS))
def test_explicitly_named_closed_embedded_view_inherits_content(kind):
    locSource = {'x-algites-schema-id': 'example.document',
                 'allOf': [{'type': 'object', 'properties': {'$schema': {'type': 'string'}}},
                           {'$ref': '#/$defs/DocumentContent'}],
                 '$defs': {'DocumentContent': {'type': 'object', 'properties': {'Value': {'type': 'string'}}},
                           'ExampleDocumentType': {'$anchor': 'EmbeddedContent',
                               'allOf': [{'$ref': '#/$defs/DocumentContent'}], 'unevaluatedProperties': False}}}
    locRoot, locContent, locEmbedded = frontend().load_json_or_yaml_types(locSource, 'example-document.json', kind)
    assert locEmbedded.name == 'ExampleDocumentType'
    assert locRoot.inherited_from_types == locEmbedded.inherited_from_types == ('#/$defs/DocumentContent',)
    assert not locRoot.structure.children
    assert not locEmbedded.structure.children
    assert [field.name for field in locContent.structure.children] == ['Value']
    assert any(alias.endswith('#EmbeddedContent') for alias in
               locEmbedded.source_bindings[kind][0].reference_identities)


@pytest.mark.parametrize('kind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS))
@pytest.mark.parametrize('keyword', ('anyOf', 'oneOf'))
def test_validation_allof_preserves_declared_structure(kind, keyword):
    schema = {'type': 'object', 'properties': {'value': {'type': 'string'}}}
    rules = [{'if': {'required': ['value']}, 'then': {'required': ['value']}},
             {keyword: [{'required': ['value']}, {'not': {'required': ['value']}}]}]
    plain = frontend().load_json_or_yaml(schema, 'support.json', kind)
    with pytest.warns(UserWarning, match='Validation-only allOf'):
        constrained = frontend().load_json_or_yaml(dict(schema, allOf=rules), 'support.json', kind)
    assert constrained.structure == plain.structure
    with pytest.raises(ValueError, match='Missing structural schema declaration.*Hint:'):
        frontend().load_json_or_yaml({'allOf': rules}, 'support.json', kind)


@pytest.mark.parametrize('enum', (False, True))
@pytest.mark.parametrize('collection,unique', ((False, False), (True, False), (True, True)))
def test_anonymous_type_role_format_parity(enum, collection, unique):
    item = {'type': 'string', 'enum': ['A', 'B']} if enum else {
        'type': 'object', 'properties': {'Value': {'type': 'string'}}}
    xml_item = ('<xs:simpleType><xs:restriction base="xs:string">'
                '<xs:enumeration value="A"/><xs:enumeration value="B"/>'
                '</xs:restriction></xs:simpleType>') if enum else (
                '<xs:complexType><xs:sequence><xs:element name="Value" type="xs:string"/>'
                '</xs:sequence></xs:complexType>')
    annotation = ('<xs:annotation><xs:appinfo><m:x-algites-defscodegen-collection-unique-items '
                  'xmlns:m="https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/tool/codegen/defs/xmlmetadef/annotations/collection-annotations_1.xmlmetadef.xsd">true'
                  '</m:x-algites-defscodegen-collection-unique-items></xs:appinfo></xs:annotation>') if unique else ''
    xml = ('<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">'
           '<xs:complexType name="Root"><xs:sequence><xs:element name="Entries"' +
           (' maxOccurs="unbounded"' if collection else '') + '>' + annotation + xml_item +
           '</xs:element></xs:sequence></xs:complexType></xs:schema>')
    source = {'title': 'Root', 'type': 'object', 'properties': {'Entries':
              {'type': 'array', 'items': item, 'uniqueItems': unique} if collection else item}}
    role = ('synthetic_collection_item_type' if collection else
            'synthetic_inline_enum_type' if enum else 'synthetic_property_type')
    roots = [frontend().load_json_or_yaml(source, 'root.json', kind)
             for kind in (SourceKind.JSONDEFS, SourceKind.YAMLDEFS)]
    roots.extend(frontend().load_xsd(xml, 'root.xsd'))
    names = []
    for root in roots:
        member = root.structure.children[0]
        if collection and member.kind == Kind.ELEMENT:
            member = member.structure
        node = member.item if collection else member.structure
        assert node.origin == Origin.SYNTHETIC
        assert '#synthetic:' + role in node.identity
        names.append(node.name)
        if collection:
            assert member.unique_items == unique
    assert len(set(names)) == 1


@pytest.mark.parametrize('aKind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS))
@pytest.mark.parametrize('aBranches', (
    [{'const': 'a'}],
    [{'const': 'a'}, {'const': 'a'}],
    [{'const': 'a'}, {'const': 'c'}],
    [{'const': 'a'}, {'const': 'b', 'minLength': 2}],
    [{'const': 'a'}, True],
))
def test_enum_oneof_with_additional_validation_still_warns(aKind, aBranches):
    locSource = {'title': 'Mode', 'type': 'string', 'enum': ['a', 'b'],
                 'oneOf': aBranches}
    with pytest.warns(UserWarning, match='ALG-CDG-DEFS-WRN-00006'):
        locRoot = frontend().load_json_or_yaml(locSource, 'mode.schema.json', aKind)
    assert len(locRoot.structure.values) == 2


@pytest.mark.parametrize('kind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS))
def test_indexed_map_inline_values_have_distinct_nominal_types(kind):
    def mapping(name, value):
        return {'type': 'object', 'x-algites-defscodegen-key':
                {'id': name, 'field-name': 'Key'}, 'additionalProperties': value}
    locObject = {'type': 'object', 'properties': {'Name': {'type': 'string'}}}
    locRoot = frontend().load_json_or_yaml({'title': 'Root', 'type': 'object',
        'properties': {'First': mapping('FirstKey', locObject),
                       'Second': mapping('SecondKey', locObject),
                       'States': mapping('StateKey', {'type': 'string', 'enum': ['on', 'off']})}},
        'root.schema.json', kind, root_name='Root')
    locFirst, locSecond, locStates = [item.item.structure.children[1].structure
                                      for item in locRoot.structure.children]
    assert locFirst.name != locSecond.name
    assert locFirst.identity != locSecond.identity
    assert locFirst.structure.children[0].name == locSecond.structure.children[0].name == 'Name'
    assert locFirst.structure.children[0].structure == locSecond.structure.children[0].structure
    assert locStates.structure.kind == Kind.ENUM
    assert locStates.path_segments[1] == 'synthetic_inline_enum_type'


@pytest.mark.parametrize('source_kind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS))
@pytest.mark.parametrize('fmt', ('uri', 'uri-reference'))
def test_uri_scalar_projection(source_kind, fmt):
    """URI format selects a distinct canonical scalar, never plain STRING."""
    from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import AIngResolutionTerminalTypeNodeKind_1 as ResolutionTerminalTypeNodeKind
    root = frontend().load_json_or_yaml({'title': 'Link', 'type': 'object',
        'properties': {'target': {'type': 'string', 'format': fmt, 'minLength': 1}}},
        'link.schema.json', source_kind)
    scalar = root.structure.children[0].structure
    assert scalar.resolution_terminal_type_node_kind is ResolutionTerminalTypeNodeKind.URI
    assert scalar.format == fmt
    assert scalar.min_length == 1


def test_xsd_uri_scalar_projection():
    from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import AIngResolutionTerminalTypeNodeKind_1 as ResolutionTerminalTypeNodeKind
    root, = frontend().load_xsd('''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
      <xs:complexType name="Link"><xs:sequence>
        <xs:element name="Target" type="xs:anyURI"/>
      </xs:sequence></xs:complexType></xs:schema>''', 'link.xsd')
    assert root.structure.children[0].structure.resolution_terminal_type_node_kind is ResolutionTerminalTypeNodeKind.URI


def test_nested_xsd_choice_sequence_preserves_repeated_particle():
    """A selected sequence can contain an optional strategy and repeated items."""
    root, = frontend().load_xsd('''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
        <xs:complexType name="Selection"><xs:choice>
          <xs:element name="Segments" type="xs:string" maxOccurs="unbounded"/>
          <xs:sequence><xs:element name="Strategy" type="xs:string" minOccurs="0"/>
            <xs:element name="Choice" type="xs:string" minOccurs="2" maxOccurs="unbounded"/>
          </xs:sequence>
        </xs:choice></xs:complexType></xs:schema>''', 'selection.xsd')
    choice = root.structure
    assert choice.composition is Composition.CHOICE
    payload = choice.children[1].structure.structure
    strategy, items = payload.children
    assert strategy.name == 'Strategy' and strategy.min_item_count == 0
    assert items.name == 'Choice' and items.min_item_count == 2 and items.max_item_count == -1
    assert items.xml_wire.local_name == 'Choice'


def test_xsd_uri_reference_facets_match_json_and_yaml():
    """Direct, restricted and attribute URI fields have the same canonical format."""
    root, = frontend().load_xsd('''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
      <xs:complexType name="Link"><xs:sequence>
        <xs:element name="Target" type="xs:anyURI"/>
        <xs:element name="Restricted"><xs:simpleType><xs:restriction base="xs:anyURI">
          <xs:minLength value="1"/>
        </xs:restriction></xs:simpleType></xs:element>
      </xs:sequence><xs:attribute name="Attribute" type="xs:anyURI"/></xs:complexType>
    </xs:schema>''', 'link.xsd')
    fields = {child.name: child.structure for child in root.structure.children}
    for kind in (SourceKind.JSONDEFS, SourceKind.YAMLDEFS):
        json_root = frontend().load_json_or_yaml({'title': 'Link', 'type': 'object',
            'properties': {'Target': {'type': 'string', 'format': 'uri-reference'},
                           'Restricted': {'type': 'string', 'format': 'uri-reference', 'minLength': 1}}},
            'link.schema.json', kind)
        for field in json_root.structure.children:
            assert fields[field.name] == field.structure
    assert fields['Attribute'].format == 'uri-reference'


@pytest.mark.parametrize('kind', (SourceKind.JSONDEFS, SourceKind.YAMLDEFS))
def test_explicit_synthetic_data_names(kind):
    field_name = 'x-algites-synthetic-data-field-name'
    type_name = 'x-algites-synthetic-data-type-name'
    source = {'type': 'object', 'properties': {
        'Declared': {'type': 'object', type_name: 'Payload',
                     'properties': {'Value': {'type': 'string'}}}},
        'additionalProperties': {'type': 'object', field_name: 'Extra', type_name: 'ExtraValue',
                                 'properties': {'Value': {'type': 'integer'}}}}
    root = frontend().load_json_or_yaml(source, 'example.json', kind)
    declared, additional = root.structure.children
    assert declared.name == 'Declared'
    assert declared.structure.name == 'Payload'
    assert declared.structure.origin == Origin.SYNTHETIC
    assert additional.name == 'Extra'
    assert additional.value_type.name == 'ExtraValue'
    assert declared.structure.source_bindings[kind][0].source_pointer == '#/properties/Declared'
    from eu.algites.tool.codegen.defs.impl.standard.canonical_model_merger import merge_structured
    merged, keys = merge_structured((root,), {'example.json': SchemaIdentityKey(None, (), 'example', '1')})
    merged_declared, merged_additional = merged[0].structure.children
    assert merged_declared.structure.name == 'Payload'
    assert merged_additional.value_type.name == 'ExtraValue'
    assert keys[merged_declared.structure.identity].type_name == 'Payload'
    tuple_schema = {'type': 'array', 'prefixItems': [
        {'type': 'string', field_name: 'First', type_name: 'FirstType'},
        {'type': 'integer'}], 'items': {'type': 'string'}}
    root = frontend().load_json_or_yaml(tuple_schema, 'tuple.json', kind)
    first, second, rest = root.structure.children
    assert (first.name, first.structure.name) == ('First', 'FirstType')
    assert second.name == 'getItem2'


def test_xml_explicit_synthetic_choice_names():
    source = '''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
        xmlns:c="https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/lib/common/defs/vocabulary_1.xmlmetadef.xsd">
        <xs:complexType name="NameComposition">
          <xs:choice><xs:annotation><xs:appinfo>
            <c:x-algites-synthetic-data-field-name>Content</c:x-algites-synthetic-data-field-name>
            <c:x-algites-synthetic-data-type-name>ContentType</c:x-algites-synthetic-data-type-name>
          </xs:appinfo></xs:annotation>
            <xs:element name="Segments" type="xs:string"/>
            <xs:element name="Choice" type="xs:string"/>
          </xs:choice>
          <xs:attribute name="NameCompositionId" type="xs:string" use="required"/>
        </xs:complexType>
    </xs:schema>'''
    root, = frontend().load_xsd(source, 'naming.xsd')
    content, identifier = root.structure.children
    assert content.name == 'Content'
    assert content.structure.name == 'ContentType'
    assert content.structure.structure.composition == Composition.CHOICE
    assert identifier.name == 'NameCompositionId'
    assert [branch.name for branch in content.structure.structure.children] == ['Segments', 'Choice']
    assert [branch.xml_wire.local_name for branch in content.structure.structure.children] == ['Segments', 'Choice']
    # The two annotations do not implicitly rename one another.
    field_only = source.replace('<c:x-algites-synthetic-data-type-name>ContentType</c:x-algites-synthetic-data-type-name>', '')
    root, = frontend().load_xsd(field_only, 'naming.xsd')
    assert root.structure.children[0].name == 'Content'
    assert root.structure.children[0].structure.name == 'Choice1'


def test_xml_explicit_inline_type_and_nested_group():
    source = """<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
        xmlns:c="https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/lib/common/defs/vocabulary_1.xmlmetadef.xsd">
        <xs:complexType name="Container"><xs:sequence>
          <xs:element name="Status"><xs:simpleType><xs:annotation><xs:appinfo>
            <c:x-algites-synthetic-data-type-name>StatusKind</c:x-algites-synthetic-data-type-name>
          </xs:appinfo></xs:annotation><xs:restriction base="xs:string">
            <xs:enumeration value="active"/><xs:enumeration value="inactive"/>
          </xs:restriction></xs:simpleType></xs:element>
          <xs:sequence><xs:annotation><xs:appinfo>
            <c:x-algites-synthetic-data-field-name>Details</c:x-algites-synthetic-data-field-name>
            <c:x-algites-synthetic-data-type-name>DetailType</c:x-algites-synthetic-data-type-name>
          </xs:appinfo></xs:annotation>
            <xs:element name="Value" type="xs:string"/>
          </xs:sequence>
        </xs:sequence></xs:complexType>
    </xs:schema>"""
    root, = frontend().load_xsd(source, 'example.xsd')
    status, details = root.structure.children
    assert status.name == status.xml_wire.local_name == 'Status'
    assert status.structure.name == 'StatusKind'
    assert status.structure.origin == Origin.SYNTHETIC
    assert (details.name, details.structure.name) == ('Details', 'DetailType')
    assert details.structure.structure.children[0].xml_wire.local_name == 'Value'
    from eu.algites.tool.codegen.defs.impl.standard.canonical_model_merger import merge_structured
    merged, _ = merge_structured((root,), {'example.xsd': SchemaIdentityKey(None, (), 'example', '1')})
    assert [field.structure.name for field in merged[0].structure.children] == ['StatusKind', 'DetailType']
