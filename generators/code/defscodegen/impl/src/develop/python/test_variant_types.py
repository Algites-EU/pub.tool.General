"""Distinguish deliberate variant shapes from failed type analysis."""
from eu.algites.tool.codegen.defs.impl.standard.canonical_identity_index import SchemaIdentityKey
from eu.algites.tool.codegen.defs.impl.standard.canonical_schema_frontend import AIcDefsCodegenCanonicalSchemaFrontend as Frontend
from eu.algites.tool.codegen.defs.impl.standard.canonical_source_emitter import AIcDefsCodegenCanonicalSourceEmitter as Emitter
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import AIngResolutionTerminalTypeNodeKind_1 as Kind, AIngSourceInputKind_1 as Source

def test_variant_shapes():
    frontend = Frontend.__new__(Frontend)
    emitter = Emitter.__new__(Emitter)
    for schema, kind, java, python in (
        ({'type': 'object'}, Kind.VARIANT_OBJECT, 'AIiVariantDataObject', 'AIiVariantDataObject'),
        ({'type': ['string', 'integer', 'number', 'boolean', 'null', 'object', 'array']}, Kind.VARIANT_VALUE, 'AIiVariantValue', 'AIiVariantValue'),
        ({'type': ['number', 'boolean', 'string']}, Kind.VARIANT_SCALAR, 'AIiVariantScalar', 'AIiVariantScalar'),
    ):
        node = frontend._json_node(schema, 'Owner', '#', Source.JSONDEFS, 'schema')
        assert node.resolution_terminal_type_node_kind is kind
        assert emitter._typed(node, 'java', {}, '#').endswith(java)
        assert emitter._typed(node, 'python', {}, '#') == python
    unresolved = frontend._json_node({'description': 'Unknown'}, 'Owner', '#', Source.JSONDEFS, 'schema')
    assert unresolved.resolution_terminal_type_node_kind is Kind.UNKNOWN
    try:
        emitter._typed(unresolved, 'java', {}, 'schema#/unknown')
    except ValueError as error:
        assert 'ALG-CDG-DEFS-ERR-00395' in str(error)
    else:
        raise AssertionError('Unresolved type was emitted')

def test_sibling_binding():
    node = Frontend.__new__(Frontend)._json_node({
        'type': 'object', 'x-algites-defscodegen-variant-schema-binding': {
            'schemaIdField': 'SchemaId', 'schemaVersionField': 'SchemaVersion'}},
        'Owner', '#', Source.JSONDEFS, 'schema')
    assert node.resolution_terminal_type_node_kind is Kind.VARIANT_OBJECT
    assert node.format == 'sibling:SchemaId:SchemaVersion'


def test_explicit_builtin_variant_types():
    assert Frontend._xsd_scalar('anyType') is Kind.VARIANT_VALUE
    assert Frontend._xsd_scalar('anySimpleType') is Kind.VARIANT_SCALAR
    assert Frontend._xsd_scalar('other:anyType') is Kind.UNKNOWN
    assert Frontend._xsd_scalar('') is Kind.UNKNOWN


def test_scalar_union_projection_and_merge():
    from eu.algites.tool.codegen.defs.impl.standard.canonical_model_merger import _combine
    locFrontend = Frontend.__new__(Frontend)
    for locSource in (Source.JSONDEFS, Source.YAMLDEFS):
        locScalar = locFrontend._json_node({'type': ['string', 'boolean']}, 'Owner', '#', locSource, 'schema')
        locNumber = locFrontend._json_node({'type': ['integer', 'number']}, 'Owner', '#', locSource, 'schema')
        assert locScalar.resolution_terminal_type_node_kind is Kind.VARIANT_SCALAR
        assert locNumber.resolution_terminal_type_node_kind is Kind.NUMBER
        assert _combine(locScalar, locScalar, '#') == locScalar
        try:
            _combine(locScalar, locNumber, '#')
        except ValueError:
            pass
        else:
            raise AssertionError('Incompatible scalar kinds were merged')


def _variant_frontend(aDocuments=None):
    from pathlib import Path
    import yaml
    from eu.algites.tool.codegen.common.naming_profiles import resolve_codegen_naming_profiles
    locTool = next(parent for parent in Path(__file__).resolve().parents if parent.name == 'pub.tool.General')
    locPath = locTool / 'generators/code/profile/algites/src/product/config/eu/algites/lib/naming/convention/sourcecode'
    locCommon = yaml.safe_load((locPath / 'algites-java-common-codegen-conventions.yml').read_text())
    locDefs = yaml.safe_load((locPath / 'algites-java-defs-codegen-conventions.yml').read_text())
    return Frontend(resolve_codegen_naming_profiles(
        locCommon, 'algites-java-codegen-common_1', locDefs, 'algites-java-defscodegen-standard_1'),
        external_xsd_documents=aDocuments)


def test_declared_variant_types_are_independent_of_validation_constraints():
    import warnings
    from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import AIcgdElementList_1 as ElementList, AIcgdMap_1 as MapNode
    locFrontend = _variant_frontend()
    for locSource in (Source.JSONDEFS, Source.YAMLDEFS):
        with warnings.catch_warnings(record=True) as locWarnings:
            warnings.simplefilter('always')
            locRoot = locFrontend.load_json_or_yaml({
                'type': 'object', 'properties': {
                    'Scalar': {'type': ['string', 'boolean'], 'minLength': 3,
                               'oneOf': [{'type': 'string'}, {'type': 'boolean'}]},
                    'Value': {'type': ['string', 'number', 'boolean', 'null', 'object', 'array'],
                              'minItems': 1, 'not': {'type': 'null'}},
                    'Open': {'type': 'object', 'additionalProperties': {'description': 'Any value'},
                             'minProperties': 1, 'allOf': [{'maxProperties': 4}]},
                    'NullableOpen': {'type': ['null', 'object'], 'maxProperties': 3},
                    'SingletonOpen': {'type': ['object']},
                    'Closed': {'type': 'object', 'additionalProperties': False},
                    'Fixed': {'type': 'object', 'properties': {'Name': {'type': 'string'}}},
                    'Map': {'type': 'object', 'additionalProperties': {'type': 'integer'}},
                }}, 'variants.schema.json', locSource, root_name='Owner')
        locFields = {part.name: part.structure for part in locRoot.structure.children}
        assert locFields['Scalar'].resolution_terminal_type_node_kind is Kind.VARIANT_SCALAR
        assert locFields['Value'].resolution_terminal_type_node_kind is Kind.VARIANT_VALUE
        assert locFields['Open'].resolution_terminal_type_node_kind is Kind.VARIANT_OBJECT
        assert locFields['NullableOpen'].resolution_terminal_type_node_kind is Kind.VARIANT_OBJECT
        assert locFields['SingletonOpen'].resolution_terminal_type_node_kind is Kind.VARIANT_OBJECT
        assert isinstance(locFields['Closed'].structure, ElementList)
        assert isinstance(locFields['Fixed'].structure, ElementList)
        assert any(isinstance(part, MapNode) for part in locFields['Map'].structure.children)
        assert any('minLength' in str(item.message) for item in locWarnings)
        assert any('minProperties' in str(item.message) for item in locWarnings)


_XSD_VARIANTS = '''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
    xmlns:t="urn:local" xmlns:f="urn:foreign" targetNamespace="urn:local">
  <xs:simpleType name="anyType"><xs:restriction base="xs:string"/></xs:simpleType>
  <xs:simpleType name="Scalar"><xs:union memberTypes="t:anyType xs:boolean"/></xs:simpleType>
  <xs:simpleType name="Derived"><xs:restriction base="t:Scalar"><xs:pattern value=".*"/></xs:restriction></xs:simpleType>
  <xs:simpleType name="Numeric"><xs:union memberTypes="xs:int xs:decimal"/></xs:simpleType>
  <xs:complexType name="Open"><xs:sequence>
    <xs:any minOccurs="0" maxOccurs="unbounded" processContents="skip"/>
  </xs:sequence></xs:complexType>
  <xs:complexType name="Owner"><xs:sequence>
    <xs:element name="Scalar" type="t:Derived"/>
    <xs:element name="Number" type="t:Numeric"/>
    <xs:element name="Local" type="t:anyType"/>
    <xs:element name="Builtin" type="xs:anyType"/>
    <xs:element name="Foreign" type="f:anyType"/>
    <xs:element name="Open" type="t:Open"/>
    <xs:element name="RemoteOpen" type="f:Open"/>
    <xs:element name="Inline"><xs:simpleType><xs:union memberTypes="xs:string">
      <xs:simpleType><xs:restriction base="xs:string"><xs:enumeration value="a"/></xs:restriction></xs:simpleType>
    </xs:union></xs:simpleType></xs:element>
    <xs:element name="InlineDerived"><xs:simpleType><xs:restriction>
      <xs:simpleType><xs:union memberTypes="xs:string xs:boolean"/></xs:simpleType>
      <xs:pattern value=".*"/>
    </xs:restriction></xs:simpleType></xs:element>
  </xs:sequence><xs:attribute name="Attribute" type="t:Scalar"/></xs:complexType>
</xs:schema>'''
_XSD_FOREIGN = b'''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
    xmlns:f="urn:foreign" targetNamespace="urn:foreign">
  <xs:simpleType name="Base"><xs:restriction base="xs:integer"/></xs:simpleType>
  <xs:simpleType name="anyType"><xs:union memberTypes="f:Base xs:long"/></xs:simpleType>
  <xs:complexType name="Open"><xs:sequence>
    <xs:any minOccurs="0" maxOccurs="unbounded" processContents="lax"/>
  </xs:sequence></xs:complexType>
</xs:schema>'''


def test_xsd_union_open_alias_and_namespace_projection():
    import warnings
    locFrontend = _variant_frontend({'foreign.xsd': _XSD_FOREIGN})
    with warnings.catch_warnings(record=True) as locWarnings:
        warnings.simplefilter('always')
        locTypes = locFrontend.load_xsd(_XSD_VARIANTS, 'local.xsd', schema_identity=SchemaIdentityKey(None, (), "test", '1'))
    locOwner = next(part for part in locTypes if part.name == 'Owner')
    locExpected = {'Scalar': Kind.VARIANT_SCALAR, 'Number': Kind.NUMBER,
                   'Local': Kind.STRING, 'Builtin': Kind.VARIANT_VALUE,
                   'Foreign': Kind.INTEGER, 'Open': Kind.VARIANT_OBJECT,
                   'RemoteOpen': Kind.VARIANT_OBJECT, 'Inline': Kind.STRING,
                   'Attribute': Kind.VARIANT_SCALAR, 'InlineDerived': Kind.VARIANT_SCALAR}
    assert {part.name: part.structure.resolution_terminal_type_node_kind
            for part in locOwner.structure.children} == locExpected
    assert not any(part.name in ('Scalar', 'Derived', 'Numeric') for part in locTypes)
    assert next(part for part in locTypes if part.name == 'Open').structure.resolution_terminal_type_node_kind is Kind.VARIANT_OBJECT
    assert any('ALG-CDG-DEFS-WRN-00014' in str(item.message) for item in locWarnings)


def test_xsd_union_rejects_empty_complex_and_cyclic_members():
    for locDeclaration in (
        '<xs:simpleType name="A"><xs:union/></xs:simpleType>',
        '<xs:simpleType name="A"><xs:union memberTypes="xs:anyType"/></xs:simpleType>',
        '<xs:simpleType name="A"><xs:union memberTypes="t:A"/></xs:simpleType>',
        '<xs:simpleType name="A"><xs:union memberTypes="bad:string"/></xs:simpleType>',
        '<xs:complexType name="C"/><xs:simpleType name="A"><xs:union memberTypes="t:C"/></xs:simpleType>',
    ):
        try:
            _variant_frontend().load_xsd(
                '<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" xmlns:t="urn:test" '
                'targetNamespace="urn:test">' + locDeclaration + '</xs:schema>', 'invalid.xsd')
        except (ValueError, NotImplementedError):
            pass
        else:
            raise AssertionError('Invalid XSD union was accepted: ' + locDeclaration)


def test_xsd_restricted_or_named_wildcards_are_not_open_variants():
    import warnings
    from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import AIcgdElementList_1
    locSchema = '''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
        targetNamespace="urn:test">
      <xs:complexType name="Restricted"><xs:sequence>
        <xs:any namespace="##other" minOccurs="0" maxOccurs="unbounded" processContents="skip"/>
      </xs:sequence></xs:complexType>
      <xs:complexType name="Named"><xs:sequence>
        <xs:element name="Name" type="xs:string"/>
        <xs:any minOccurs="0" maxOccurs="unbounded" processContents="skip"/>
      </xs:sequence></xs:complexType>
      <xs:complexType name="Attributed"><xs:sequence>
        <xs:any minOccurs="0" maxOccurs="unbounded" processContents="skip"/>
      </xs:sequence><xs:attribute name="Name" type="xs:string"/></xs:complexType>
      <xs:complexType name="AttributeWildcard"><xs:sequence>
        <xs:any minOccurs="0" maxOccurs="unbounded" processContents="skip"/>
      </xs:sequence><xs:anyAttribute namespace="urn:algites:variant-sdo:1" processContents="skip"/></xs:complexType>
    </xs:schema>'''
    with warnings.catch_warnings(record=True) as locWarnings:
        warnings.simplefilter('always')
        locTypes = _variant_frontend().load_xsd(locSchema, 'wildcards.xsd')
    assert all(isinstance(part.structure, AIcgdElementList_1) for part in locTypes)
    assert len(locTypes) == 4
    assert any('ALG-CDG-DEFS-WRN-00013' in str(item.message) for item in locWarnings)
