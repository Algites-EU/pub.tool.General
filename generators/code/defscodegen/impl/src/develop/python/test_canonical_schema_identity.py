"""Identity extraction and unchanged source provenance for all schema formats."""
from pathlib import Path
import json
import yaml

from eu.algites.lib.naming.convention.impl.standard.aic_name_convention_catalog import AIcNameConventionCatalog
from eu.algites.tool.codegen.common.naming_profiles import resolve_codegen_naming_profiles
from eu.algites.tool.codegen.defs.impl.standard.canonical_schema_identity import (
    extract_schema_identity, Kind, SchemaIdentityKey, declared_schema_id)
from eu.algites.tool.codegen.defs.impl.standard.canonical_schema_frontend import AIcDefsCodegenCanonicalSchemaFrontend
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
            payload = AIcDefsCodegenCanonicalContractPayload.emit((root,))
            assert payload['types'][0]['source_bindings']['SourceBindingGroup'][0]['Binding'][0]['schema_id'] == raw
            assert raw in str(payload['types'][0]['content'])
        assert keys == [SchemaIdentityKey(domain, ('eu', 'algites'), 'example', '2')] * 3


def test_pipeline_uses_extracted_identity_and_preserves_exact_id():
    schema = json.loads((TOOL / 'generators/code/defscodegen/intf/src/product/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json').read_text())
    source = {'$id': 'urn:company.example', 'type': 'object', 'properties': {'Value': {'type': 'string'}}}
    doc = AIcdDefsCodegenSourceDocument(Kind.JSONDEFS, 'example_7.json', source, 'Example', '7')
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
    result = _pipeline().process(docs)
    assert len(result.types) == len({t.identity for t in result.types}) == 3
    assert len({t.name for t in result.types}) >= 2
    exact = next(k for k in result.identity_keys.values() if k.schema_identity == public)
    assert len(result.resolver().resolve_types_ignoring_schema_path_prefix(exact)) == 2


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
            target_language=language, resolver=result.resolver())
        files = emitter.render(result.types)
        source = next(f.content for f in files if f.language == language)
        if language == 'java':
            assert 'schemaPathPrefix = "private"' in source and 'typeName = "Contract"' in source
            assert 'schemaUrl = "urn:a"' in source
        else:
            assert "schema_path_prefix='private'" in source and "type_name='Contract'" in source
            assert "schema_url='urn:a'" in source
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
        doc = AIcdDefsCodegenSourceDocument(kind, resource, content, 'Sample', '2', schema_identity_key=key)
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
