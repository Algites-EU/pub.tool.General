"""The offline schema map is a native resolver contract, not a bootstrap contract."""
import json
import pytest
from eu.algites.tool.codegen.defs.impl.standard.schema_reference_resolver import SchemaReferenceResolver


def test_resolver_map_is_strict_and_never_calls_web(tmp_path):
    url = 'https://defs.dev.algites.eu/api/jsondefs/example_1.jsondef.schema.json'
    source = tmp_path / 'schema.jsondef.schema.json'
    source.write_text(json.dumps({'$id': url, 'type': 'object'}))
    config = tmp_path / 'locations.properties'
    config.write_text(f'{url}={source}\n')
    calls = []
    resolver = SchemaReferenceResolver((), tmp_path / 'cache',
                    locations_file=config, fetch=lambda *args: calls.append(args))
    assert resolver.resolve(url + '#/$defs/Person').origin == str(source)
    with pytest.raises(FileNotFoundError, match='absent from --schema-locations'):
        resolver.resolve('https://defs.dev.algites.eu/api/jsondefs/missing_1.jsondef.schema.json')
    assert calls == []
    assert not (tmp_path / 'cache').exists()
    config.write_text(f'{url}={source}\n{url}={source}\n')
    with pytest.raises(ValueError, match='duplicate schema URL'):
        SchemaReferenceResolver((), locations_file=config)
    config.write_text(f'{url}={source}\n')
    source.write_text(json.dumps({'$id': 'https://wrong.invalid/a', 'type': 'object'}))
    with pytest.raises(ValueError, match='mismatch'):
        SchemaReferenceResolver((), locations_file=config).resolve(url)

