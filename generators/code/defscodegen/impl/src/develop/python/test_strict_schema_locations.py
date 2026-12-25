"""The offline schema map is a native resolver contract, not a bootstrap contract."""
import json
import pytest
from eu.algites.tool.codegen.defs.impl.standard.schema_reference_resolver import SchemaReferenceResolver


def test_resolver_map_precedes_transport(tmp_path):
    url = 'myprotocol://example.org/model_1'
    source = tmp_path / 'schema.jsondef.schema.json'
    source.write_text(json.dumps({'$id': url, 'type': 'object'}))
    config = tmp_path / 'locations.properties'
    config.write_text(f'{url}={source}\n')
    calls = []
    resolver = SchemaReferenceResolver((), tmp_path / 'cache',
                    locations_file=config, fetch=lambda *args: calls.append(args))
    assert resolver.resolve(url + '#/$defs/Person').origin == str(source)
    assert resolver.resolve_local('https://defs.dev.algites.eu/api/jsondefs/missing_1.jsondef.schema.json') is None
    assert calls == []
    assert not (tmp_path / 'cache').exists()
    config.write_text(f'{url}={source}\n{url}={source}\n')
    with pytest.raises(ValueError, match=r'\[ALG-CDG-DEFS-ERR-00750\].*duplicate schema identifier'):
        SchemaReferenceResolver((), locations_file=config)
    config.write_text(f'{url}={source}\n')
    source.write_text(json.dumps({'$id': 'https://wrong.invalid/a', 'type': 'object'}))
    with pytest.raises(ValueError, match=r'\[ALG-CDG-DEFS-ERR-00754\].*mismatch'):
        SchemaReferenceResolver((), locations_file=config).resolve(url)



def test_namespace_map_and_source_map_are_independent(tmp_path):
    identifier = 'custom:company_1'
    source = tmp_path / 'mirror.xsd'
    source.write_text(f'<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" targetNamespace="{identifier}"/>')
    retrieval = tmp_path / 'retrieval.properties'
    retrieval.write_text(f'{identifier}={source}\n')
    publication = tmp_path / 'source.properties'
    publication.write_text(f'{identifier}=https://example.org/published/company_1.xsd\n')
    resolver = SchemaReferenceResolver(locations_file=retrieval)
    assert resolver.resolve('https://mirror.invalid/company_1.xsd', namespace=identifier).origin == str(source)
    assert SchemaReferenceResolver.read_source_locations(publication)[identifier] == 'https://example.org/published/company_1.xsd'
    assert resolver.resolve('relative.xsd', namespace=identifier).content == source.read_bytes()


def test_remote_retrieval_uses_value_not_identifier(tmp_path):
    identifier = 'urn:company'
    target = 'https://mirror.invalid/company_1.jsondef.schema.json'
    config = tmp_path / 'retrieval.properties'
    config.write_text(f'{identifier}={target}\n')
    calls = []
    def fetch(uri, timeout):
        calls.append(uri)
        return json.dumps({'$id': identifier}).encode()
    resolver = SchemaReferenceResolver(locations_file=config, fetch=fetch)
    assert resolver.resolve(identifier).origin == target
    assert calls == [target]


@pytest.mark.parametrize('value', ['relative.json', 'https://[broken', 'https://example.org/a b',
                                   'https://example.org/a#fragment', 'https://example.org/%zz'])
def test_invalid_source_location_diagnostic(tmp_path, value):
    config = tmp_path / 'source.properties'
    config.write_text(f'opaque identifier={value}\n')
    with pytest.raises(ValueError, match='ALG-CDG-DEFS-ERR-00751'):
        SchemaReferenceResolver.read_source_locations(config)


@pytest.mark.parametrize('value', ['https://[broken', 'https://example.org/a b',
                                   'https://user@example.org/a', 'https://example.org/a#'])
def test_invalid_https_retrieval_diagnostic(tmp_path, value):
    config = tmp_path / 'retrieval.properties'
    config.write_text(f'opaque identifier={value}\n')
    with pytest.raises(ValueError, match='ALG-CDG-DEFS-ERR-00752'):
        SchemaReferenceResolver(locations_file=config)


def test_mapping_records_and_unsafe_retrieval(tmp_path):
    config = tmp_path / 'locations.properties'
    config.write_text('# comment\n! comment\n\nopaque identifier=urn:official\n')
    assert SchemaReferenceResolver.read_source_locations(config) == {'opaque identifier': 'urn:official'}
    with pytest.raises(ValueError, match='ALG-CDG-DEFS-ERR-00753'):
        SchemaReferenceResolver(locations_file=config)
    config.write_text('missing delimiter\n')
    with pytest.raises(ValueError, match='ALG-CDG-DEFS-ERR-00749'):
        SchemaReferenceResolver.read_source_locations(config)
    config.write_text('key=urn:first\nkey=urn:second\n')
    with pytest.raises(ValueError, match='ALG-CDG-DEFS-ERR-00750'):
        SchemaReferenceResolver.read_source_locations(config)


def test_mapped_empty_schema_diagnostic(tmp_path):
    source = tmp_path / 'mirror.json'
    source.touch()
    config = tmp_path / 'retrieval.properties'
    config.write_text(f'urn:sample={source}\n')
    with pytest.raises(ValueError, match='ALG-CDG-DEFS-ERR-00669'):
        SchemaReferenceResolver(locations_file=config).resolve('urn:sample')
