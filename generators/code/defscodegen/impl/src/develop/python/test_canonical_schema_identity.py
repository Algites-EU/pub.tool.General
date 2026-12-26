import pytest
"""Identity extraction and unchanged source provenance for all schema formats."""
from pathlib import Path
import json
import yaml

from eu.algites.lib.naming.convention.impl.standard.aic_name_convention_catalog import AIcNameConventionCatalog
from eu.algites.tool.codegen.common.naming_profiles import resolve_codegen_naming_profiles
from eu.algites.tool.codegen.defs.impl.standard.canonical_schema_identity import (
    extract_schema_identity, Kind, SchemaIdentityKey, declared_schema_id)
from eu.algites.tool.codegen.defs.impl.standard.canonical_schema_frontend import AIcDefsCodegenCanonicalSchemaFrontend
from eu.algites.tool.codegen.defs.impl.standard.canonical_identity_index import declaration_keys
from eu.algites.tool.codegen.defs.impl.standard.canonical_contract_payload import AIcDefsCodegenCanonicalContractPayload
from eu.algites.tool.codegen.defs.impl.standard.canonical_pipeline import (
    AIcdDefsCodegenSourceDocument, AIcDefsCodegenCanonicalPipeline)

TOOL = next(p for p in Path(__file__).resolve().parents if p.name == 'pub.tool.General')


def _naming():
    config = TOOL / 'generators/code/profile/algites/src/product/config/eu/algites/lib/naming/convention/sourcecode'
    return resolve_codegen_naming_profiles(
        yaml.safe_load((config / 'algites-java-common-codegen-conventions.yml').read_text()),
        'algites-java-codegen-common_1',
        yaml.safe_load((config / 'algites-java-defs-codegen-conventions.yml').read_text()),
        'algites-java-defscodegen-standard_1')


def _xsd(a_id):
    return ('<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" targetNamespace="' + a_id
            + '"><xs:complexType name="Example"><xs:sequence><xs:element name="Value" '
              'type="xs:string"/></xs:sequence></xs:complexType></xs:schema>')


def test_default_identity_infers_version_only_from_identifier():
    for raw, path, name, version in (
            ('https://provider-a.org/a/b/model_2', ('provider-a.org', 'a', 'b'), 'model', '2'),
            ('file:///a/b/model', ('a', 'b'), 'model', None),
            ('urn:a.b:model', ('a', 'b'), 'model', None),
            ('urnicefalus.a.b', (), 'urnicefalus.a.b', None),
            ('aaa', (), 'aaa', None)):
        source = {'$id': raw, 'x-algites-schema-version': 2}
        assert extract_schema_identity(Kind.JSONDEFS, source, 'model_2.json') == SchemaIdentityKey(None, path, name, version)
    assert extract_schema_identity(Kind.JSONDEFS, {}, 'model_2.json') is None


def test_algites_identity_and_source_binding_for_three_formats():
    for domain in ('defs.dev.algites.eu', 'defs-priv.dev.algites.eu'):
        keys = []
        for kind, family, suffix in ((Kind.JSONDEFS, 'jsondef', '.jsondef.schema.json'),
                                     (Kind.YAMLDEFS, 'yamldef', '.yamldef.schema.json'),
                                     (Kind.XMLDEFS, 'xmldef', '.xsd')):
            raw = f'https://{domain}/api/{family}s/eu/algites/example_2{suffix}'
            source = _xsd(raw) if kind is Kind.XMLDEFS else {
                '$id': raw, 'type': 'object', 'properties': {'Value': {'type': 'string'}}}
            catalog = AIcNameConventionCatalog.load_resource(f'algites-{family}-name-conventions.yml')
            key = extract_schema_identity(kind, source, 'example', catalog, f'algites-{family}-schema-versioned-identity_1')
            keys.append(key)
            frontend = AIcDefsCodegenCanonicalSchemaFrontend(_naming())
            root = (frontend.load_xsd(source, 'example.xsd')[0] if kind is Kind.XMLDEFS
                    else frontend.load_json_or_yaml(source, 'example.json', kind))
            assert root.source_bindings[kind][0].schema_id == raw
            payload = AIcDefsCodegenCanonicalContractPayload.emit((root,), declaration_keys((root,), {"example.xsd" if kind is Kind.XMLDEFS else "example.json": key}))
            assert payload['types'][0]['source_bindings']['SourceBindingGroup'][0]['Binding'][0]['schema_id'] == raw
            assert raw in str(payload['types'][0]['content'])
        assert keys == [SchemaIdentityKey(domain, ('eu', 'algites'), 'example', '2')] * 3
        assert all(key.schema_path_prefix == domain for key in keys)


def test_pipeline_uses_extracted_identity_and_preserves_exact_id():
    schema = json.loads((TOOL / 'generators/code/defscodegen/intf/src/product/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json').read_text())
    source = {'$id': 'urn:company.example', 'type': 'object', 'properties': {'Value': {'type': 'string'}}}
    doc = AIcdDefsCodegenSourceDocument(Kind.JSONDEFS, 'example_7.json', source, 'Example')
    result = AIcDefsCodegenCanonicalPipeline(_naming(), schema).process((doc,), resolve_names=False)
    assert next(iter(result.identity_keys.values())).schema_identity == SchemaIdentityKey(None, ('company',), 'example')
    assert result.payload['types'][0]['source_bindings']['SourceBindingGroup'][0]['Binding'][0]['schema_id'] == source['$id']
    assert declared_schema_id(Kind.JSONDEFS, {}) is None


def _pipeline():
    schema = json.loads((TOOL / 'generators/code/defscodegen/intf/src/product/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json').read_text())
    return AIcDefsCodegenCanonicalPipeline(_naming(), schema)


def _document(a_kind, a_uri, a_resource, a_key, a_type='string'):
    return AIcdDefsCodegenSourceDocument(a_kind, a_resource, {
        '$id': a_uri, 'type': 'object', 'required': ['Value'],
        'properties': {'Value': {'type': a_type}}}, 'Example', schema_identity_key=a_key)


def test_structured_merger_three_representations_and_conflict():
    key = SchemaIdentityKey('public', ('eu',), 'example', '2')
    a = _document(Kind.JSONDEFS, 'urn:a', 'a.json', key)
    b = _document(Kind.YAMLDEFS, 'urn:b', 'b.yaml', key)
    c = AIcdDefsCodegenSourceDocument(Kind.XMLDEFS, 'c.xsd', _xsd('urn:c'), schema_identity_key=key)
    for docs in ((a,b,c), (c,b,a)):
        result = _pipeline().process(docs)
        root, = result.types
        assert set(root.source_bindings) == {Kind.JSONDEFS, Kind.YAMLDEFS, Kind.XMLDEFS}
        assert set(root.structure.children[0].source_bindings) == set(root.source_bindings)
        assert result.identity_keys[root.identity].schema_identity == key
    try:
        _pipeline().process((a, _document(Kind.YAMLDEFS, 'urn:b', 'b.yaml', key, 'integer')))
    except ValueError as exc:
        assert 'a.json' in str(exc) and 'b.yaml' in str(exc)
    else:
        raise AssertionError('Conflicting structures must not merge')


def test_same_legacy_alias_different_prefixes_and_versions():
    from dataclasses import replace
    public = SchemaIdentityKey('public', ('eu',), 'example', None)
    a = _document(Kind.JSONDEFS, 'urn:a', 'a.json', public)
    b = _document(Kind.YAMLDEFS, 'urn:b', 'b.yaml', replace(public, schema_path_prefix='private'))
    c = _document(Kind.YAMLDEFS, 'urn:c', 'c.yaml', replace(public, schema_version='1'))
    docs = tuple(replace(d, content={**d.content, 'x-algites-schema-id': 'same'}) for d in (a,b,c))
    with pytest.raises(ValueError, match="ALG-CDG-DEFS-ERR-00604"):
        _pipeline().process(docs)
    for pair in ((a, replace(b, schema_identity_key=replace(public, schema_path_prefix=None))),
                 (replace(b, schema_identity_key=replace(public, schema_path_prefix=None)), a)):
        result = _pipeline().process((*pair, c))
        assert len(result.types) == 2
        assert all(k.schema_identity.schema_path_prefix == "public" for k in result.identity_keys.values())


def test_structured_recursive_aliases_and_dependency_graph():
    from eu.algites.tool.codegen.defs.impl.standard.canonical_dependency_registry import AIcDefsCodegenCanonicalDependencyRegistry
    key = SchemaIdentityKey('public', ('eu',), 'example', '2')
    a = AIcdDefsCodegenSourceDocument(Kind.JSONDEFS, 'a.json', {'$id': 'urn:a', '$defs': {
        'Node': {'type': 'object', 'properties': {'next': {'$ref': '#/$defs/Node'}}}}}, schema_identity_key=key)
    b = AIcdDefsCodegenSourceDocument(Kind.YAMLDEFS, 'b.yaml', {'$id': 'urn:b', 'definitions': {
        'Node': {'type': 'object', 'properties': {'next': {'$ref': '#/definitions/Node'}}}}}, schema_identity_key=key)
    for docs in ((a,b), (b,a)):
        result = _pipeline().process(docs)
        root, = result.types
        assert root.structure.children[0].structure.target_identity == root.identity
        identity = result.identity_keys[root.identity]
        assert root._canonical_identity_key == identity
        assert root.structure.children[0].structure._canonical_target_identity == identity
        assert result.resolver().resolve_type(identity) is root
        dependencies = AIcDefsCodegenCanonicalDependencyRegistry(_naming(), docs)
        assert set(dependencies.resolve_type(identity).source_bindings) == {Kind.JSONDEFS, Kind.YAMLDEFS}
        assert dependencies.resolve('urn:b#/definitions/Node').identity == dependencies.resolve('urn:a#/$defs/Node').identity


def test_structured_metadata_is_independent_of_generated_name():
    from eu.algites.tool.codegen.defs.impl.standard.canonical_source_emitter import (
        AIcDefsCodegenCanonicalSourceEmitter, AIcdDefsCodegenEmissionName)
    key = SchemaIdentityKey('private', ('eu', 'example'), 'model', '2')
    doc = AIcdDefsCodegenSourceDocument(Kind.JSONDEFS, 'a.json', {'$id': 'urn:a', 'type': 'object',
        'properties': {}, 'additionalProperties': False}, 'Contract', schema_identity_key=key)
    result = _pipeline().process((doc,))
    root, = result.types
    names = {root.identity: AIcdDefsCodegenEmissionName('AIigDifferent', 'AIigDifferent', 'aiig_different')}
    for language in ('java', 'python'):
        emitter = AIcDefsCodegenCanonicalSourceEmitter(_naming(), names, 'test.output',
            target_language=language, resolver=result.resolver(),
            schema_urls={(Kind.JSONDEFS, 'a.json'): 'https://example.org/published/model.json'})
        files = emitter.render(result.types)
        source = next(f.content for f in files if f.language == language)
        if language == 'java':
            assert 'schemaPathPrefix = "private"' in source and 'typeName = "Contract"' not in source
            assert 'schemaUrl = "https://example.org/published/model.json"' in source
        else:
            assert "schema_path_prefix='private'" in source and "type_name='Contract'" not in source
            assert "schema_url='https://example.org/published/model.json'" in source
            compile(source, 'generated.py', 'exec')


def test_canonical_annotation_identity_and_xml_publication():
    import ast
    from eu.algites.tool.codegen.defs.impl.standard.canonical_source_emitter import (
        AIcDefsCodegenCanonicalSourceEmitter, AIcdDefsCodegenEmissionName)
    from eu.algites.tool.codegen.common.naming_profiles import with_external_sourcecode_conventions
    catalog = next(TOOL.parent.joinpath('pub.lib.General').rglob('algites-java-name-conventions.yml'))
    naming = with_external_sourcecode_conventions(_naming(), yaml.safe_load(catalog.read_text()))
    key = SchemaIdentityKey('private', ('eu', 'example'), 'sample', '2')
    for kind in (Kind.JSONDEFS, Kind.YAMLDEFS, Kind.XMLDEFS):
        is_xml = kind is Kind.XMLDEFS
        resource = 'local/sample.xsd' if is_xml else 'local/sample.json'
        url = 'https://example.org/published/sample.xsd' if is_xml else 'https://example.org/sample.jsondef.schema.json'
        content = _xsd('urn:example') if is_xml else {
            '$id': url, 'x-algites-schema-id': 'obsolete', 'type': 'object',
            'properties': {'Value': {'type': 'string'}}}
        doc = AIcdDefsCodegenSourceDocument(kind, resource, content, 'Sample', schema_identity_key=key)
        result = _pipeline().process((doc,))
        root, = result.types
        names = {root.identity: AIcdDefsCodegenEmissionName('AIigSample', 'AIigSample', 'aiig_sample')}
        for urls in ({(kind, resource): url}, {}):
            emitter = AIcDefsCodegenCanonicalSourceEmitter(naming, names, 'test.output',
                schema_urls=urls, target_language='python', resolver=result.resolver())
            generated = next(f.content for f in emitter.render(result.types) if f.language == 'python')
            tree = ast.parse(generated)
            def fields(name):
                call = next(n for n in ast.walk(tree) if isinstance(n, ast.Call)
                            and isinstance(n.func, ast.Name) and n.func.id == name)
                return {kw.arg: ast.literal_eval(kw.value) for kw in call.keywords
                        if kw.arg != 'definition_kind'}
            assert fields('AIcdDataObject')['schema_path_prefix'] == 'private'
            if is_xml:
                metadata = fields('AIaDataObjectXmlSchema')
                assert metadata['namespace'] == 'urn:example'
                assert metadata['schema_location'] == urls.get((kind, resource), '')
            else:
                metadata = fields('AIaDataObjectJsonSchema' if kind is Kind.JSONDEFS else 'AIaDataObjectYamlSchema')
                assert metadata['schema_id'] == 'eu.example.sample'
                assert metadata['schema_version'] == 2


def test_structured_inheritance_and_nested_identity():
    key = SchemaIdentityKey('public', ('eu',), 'example', '2')
    def document(kind, uri, resource, container):
        return AIcdDefsCodegenSourceDocument(kind, resource, {'$id': uri, container: {
            'Base': {'type': 'object', 'properties': {'nested': {'type': 'object', 'properties': {'value': {'type': 'string'}}}}},
            'Child': {'type': 'object', 'allOf': [{'$ref': '#/' + container + '/Base'}],
                      'properties': {'nested': {'type': 'object', 'properties': {'value': {'type': 'string'}}}}}}},
            schema_identity_key=key)
    a = document(Kind.JSONDEFS, 'urn:a', 'a.json', '$defs')
    b = document(Kind.YAMLDEFS, 'urn:b', 'b.yaml', 'definitions')
    result = _pipeline().process((a,b))
    roots = {n.name: n for n in result.types}
    assert roots['Child'].inherited_from_types == (roots['Base'].identity,)
    assert roots['Child']._canonical_parent_identities == (roots['Base']._canonical_identity_key,)
    nested = [k for k in result.identity_keys.values() if k.type_path_components]
    assert len(nested) == 2
    assert {k.type_path_components for k in nested} == {('Base',), ('Child',)}


def test_external_reference_serializes_recovered_identity():
    from eu.algites.tool.codegen.defs.impl.standard.canonical_identity_index import TypeIdentityKey
    alias = 'https://example.org/parent.json'
    key = TypeIdentityKey(SchemaIdentityKey('public', ('domain',), 'parent', '2'), (), 'Parent')
    doc = AIcdDefsCodegenSourceDocument(Kind.JSONDEFS, 'child.json', {
        '$id': 'urn:child', 'type': 'object', 'allOf': [{'$ref': alias}],
        'properties': {'Value': {'type': 'string'}}}, 'Child')
    result = _pipeline().process((doc,), external_parents={
        alias: {'identity': key}, 'https://example.org/other.json': {'identity': key}})
    assert result.resolver().identity_key(alias) == key
    assert result.payload['types'][0]['inherited_from_types'] == [{'type_identity': {
        'schema_identity': {'schema_name': 'parent', 'schema_path_components': ['domain'],
                            'schema_path_prefix': 'public', 'schema_version': '2'},
        'type_path_components': [], 'type_name': 'Parent'}}]

def test_external_selected_source_resolves_identity_before_payload():
    from eu.algites.tool.codegen.defs.impl.standard.canonical_identity_index import TypeIdentityKey
    from eu.algites.tool.codegen.defs.impl.standard.canonical_source_emitter import (
        AIcDefsCodegenCanonicalSourceEmitter, AIcdDefsCodegenEmissionName)
    alias = 'https://example.org/parent.json'
    schema_key = SchemaIdentityKey('public', ('domain',), 'parent', '2')
    key = TypeIdentityKey(schema_key, (), 'Parent')
    parent = AIcdDefsCodegenSourceDocument(Kind.JSONDEFS, 'parent.json', {
        '$id': alias, 'type': 'object', 'properties': {}},
        'Parent', schema_identity_key=schema_key)
    child = AIcdDefsCodegenSourceDocument(Kind.JSONDEFS, 'child.json', {
        '$id': 'urn:child', 'type': 'object', 'allOf': [{'$ref': alias}],
        'properties': {}}, 'Child')
    schema = json.loads((TOOL / 'generators/code/defscodegen/intf/src/product/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json').read_text())
    result = AIcDefsCodegenCanonicalPipeline(_naming(), schema, dependency_documents=(parent,)).process(
        (child,), external_parents=(alias,))
    assert result.resolver().identity_key(alias) == key
    assert result.payload['types'][0]['inherited_from_types'][0]['type_identity']['type_name'] == 'Parent'
    # The producer's symbol may be registered only under another representation's alias.
    contracts = {'urn:producer': {'identity': key, 'java': 'producer.Read',
                                  'python_type': 'Read', 'python_module': 'producer.read'}}
    names = {result.types[0].identity: AIcdDefsCodegenEmissionName('AIigChild', 'AIigChild', 'aiig_child')}
    for language in ('java', 'python'):
        emitter = AIcDefsCodegenCanonicalSourceEmitter(_naming(), names, 'demo',
            external_parents=contracts, target_language=language, resolver=result.resolver())
        files = emitter.render(result.types)
        source = next(f.content for f in files if f.language == language)
        assert ('extends producer.Read' if language == 'java' else 'from producer.read import Read') in source


def test_identifier_priority_and_location_fallback():
    location = 'https://example.org/a/model_2'
    for kind in (Kind.JSONDEFS, Kind.YAMLDEFS, Kind.XMLDEFS):
        content = _xsd('urn:a:model') if kind is Kind.XMLDEFS else {'$id': 'urn:a:model'}
        absent = _xsd('') if kind is Kind.XMLDEFS else {}
        options = dict(a_source_location=location, a_location_profile='standard-schema-identity_1')
        assert extract_schema_identity(kind, content, 'source', a_profile='standard-schema-identity_1', **options).schema_version is None
        assert extract_schema_identity(kind, absent, 'source', a_profile='standard-schema-identity_1', **options).schema_version == '2'
        assert extract_schema_identity(kind, content, 'source', **options).schema_version == '2'



@pytest.mark.parametrize("kind,family,suffix", [
    (Kind.JSONDEFS, "jsondef", ".jsondef.schema.json"),
    (Kind.YAMLDEFS, "yamldef", ".yamldef.schema.json"),
    (Kind.XMLDEFS, "xmldef", ".xsd"),
])
def test_algites_location_convention_rejects_local_and_accepts_published_sources(kind, family, suffix):
    catalog = AIcNameConventionCatalog.load_resource(f"algites-{family}-name-conventions.yml")
    profile = f"algites-{family}-schema-versioned-source-location-identity_1"
    content = _xsd("") if kind is Kind.XMLDEFS else {}
    local = f"artifact/src/product/{family}s/eu/example/model_2{suffix}"
    published = f"https://defs.dev.algites.eu/api/{family}s/eu/example/model_2{suffix}"
    def resolve(location):
        return extract_schema_identity(kind, content, local, catalog,
            a_source_location=location, a_location_profile=profile)
    with pytest.raises(ValueError):
        resolve(local)
    published_key = resolve(published)
    assert published_key == SchemaIdentityKey("defs.dev.algites.eu", ("eu", "example"), "model", "2")
    assert published_key.schema_path_prefix == "defs.dev.algites.eu"

def test_xml_metadata_location_independent_of_identifier_and_retrieval():
    from eu.algites.tool.codegen.defs.impl.standard.canonical_schema_identity import (
        declared_xml_schema_source_location, STANDARD_PROFILE)
    namespace = "https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/lib/common/defs/vocabulary_1.xmlmetadef.xsd"
    url = "https://example.org/a/model_2"
    marker = f'<m:x-algites-schema-source-location>{url}</m:x-algites-schema-source-location>'
    start = f'<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" xmlns:m="{namespace}" targetNamespace="urn:a:model">'
    annotation = f'<xs:annotation><xs:appinfo>{marker}</xs:appinfo></xs:annotation>'
    source = start + annotation + '</xs:schema>'
    nested = start + '<xs:complexType name="Example">' + annotation + '</xs:complexType></xs:schema>'
    assert declared_schema_id(Kind.XMLDEFS, source) == 'urn:a:model'
    assert declared_xml_schema_source_location(source) == url
    assert declared_xml_schema_source_location(nested) is None
    assert declared_xml_schema_source_location(source.replace(namespace, 'urn:other')) is None
    assert extract_schema_identity(Kind.XMLDEFS, source, 'local.xsd',
        a_source_location='https://mirror.example.org/model_9', a_location_profile=STANDARD_PROFILE).schema_version == '2'
    assert extract_schema_identity(Kind.XMLDEFS, source, 'local.xsd', a_profile=STANDARD_PROFILE,
        a_source_location=url, a_location_profile=STANDARD_PROFILE).schema_version is None
    for invalid in (source.replace(marker, marker * 2), source.replace(url, 'relative.xsd'),
                    source.replace(url, url + '#type'), source.replace(url, '<m:nested/>')):
        with pytest.raises(ValueError):
            declared_xml_schema_source_location(invalid)


def test_json_yaml_metadata_location_independent_of_identifier():
    from eu.algites.tool.codegen.defs.impl.standard.canonical_schema_identity import (
        declared_schema_source_location, STANDARD_PROFILE)
    from eu.algites.tool.codegen.defs.impl.standard.canonical_schema_frontend import is_plain_scalar_schema
    url = 'https://example.org/a/model_2'
    for kind in (Kind.JSONDEFS, Kind.YAMLDEFS):
        source = {'$id': 'urn:a:model', 'x-algites-schema-source-location': url, 'type': 'string'}
        assert declared_schema_source_location(kind, source) == url
        assert extract_schema_identity(kind, source, 'local.json',
            a_source_location='https://mirror.example.org/model_9', a_location_profile=STANDARD_PROFILE).schema_version == '2'
        assert extract_schema_identity(kind, source, 'local.json', a_profile=STANDARD_PROFILE,
            a_source_location=url, a_location_profile=STANDARD_PROFILE).schema_version is None
        assert is_plain_scalar_schema(source)
        for invalid in ('relative.json', url + '#type', 42, '', None):
            with pytest.raises(ValueError):
                declared_schema_source_location(kind, {'x-algites-schema-source-location': invalid})


def test_legacy_identity_metadata_cannot_change_declaration_or_version():
    from dataclasses import fields
    source = {'$id': 'https://example.org/model_2',
              'x-algites-schema-id': 'obsolete',
              'x-algites-schema-version': 99,
              '$defs': {'Node': {'type': 'object', 'x-algites-schema-id': 'wrong',
                                 'properties': {'next': {'$ref': '#/$defs/Node'}}}}}
    doc = AIcdDefsCodegenSourceDocument(Kind.JSONDEFS, 'local.json', source)
    assert 'source_version' not in {f.name for f in fields(doc)}
    assert doc.effective_schema_identity().schema_version == '2'
    result = _pipeline().process((doc,))
    root, = result.types
    key = result.identity_keys[root.identity]
    assert key.schema_identity.schema_version == '2'
    assert key.type_name == 'Node'
    assert 'obsolete' not in root.identity and 'wrong' not in root.identity
    assert root.structure.children[0].structure.target_identity == root.identity
    assert result.dependencies.resolve('wrong') is None
