"""Named scalar aliases are typed source dependencies, never generated DataObjects."""
import json
from pathlib import Path

import pytest
from test_canonical_source_emitter import _pipeline, _emitter, _profile, TOOL
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    AIngSourceInputKind_1 as Kind, AIcgdResolutionTerminalTypeNode_1 as ResolutionTerminalTypeNode)
from eu.algites.tool.codegen.defs.impl.standard.canonical_pipeline import (
    AIcDefsCodegenCanonicalPipeline, AIcdDefsCodegenSourceDocument as Document)
from eu.algites.tool.codegen.defs.impl.standard.canonical_source_emitter import (
    AIcDefsCodegenCanonicalSourceEmitter as Emitter, AIcdDefsCodegenEmissionName as Name)
from eu.algites.tool.codegen.defs.impl.standard.canonical_schema_frontend import is_plain_scalar_schema
from eu.algites.tool.codegen.defs.impl.standard.schema_reference_resolver import SchemaReferenceResolver

URI = 'https://example.org/identifier_1.jsondef.schema.json'
ALIAS = {'$id': URI, 'type': 'string', 'minLength': 2, 'pattern': '^[a-z]+$'}
HOLDER = {'$id': 'https://example.org/holder_1.jsondef.schema.json', 'type': 'object',
          'properties': {'Identifier': {'$ref': URI}, 'Identifiers': {'type': 'array', 'items': {'$ref': URI}}}}


@pytest.mark.parametrize('kind', (Kind.JSONDEFS, Kind.YAMLDEFS))
@pytest.mark.parametrize('external', (False, True))
def test_alias_emits_native_values_without_nominal_contract(kind, external):
    p = _pipeline()
    docs = [Document(kind, 'holder.schema.json', HOLDER)]
    if external:
        p = AIcDefsCodegenCanonicalPipeline(_profile(), p.schema, external_scalar_schemas={URI: ALIAS})
    else:
        docs.append(Document(kind, 'identifier.schema.json', ALIAS))
    result = p.process(docs)
    declarations = Emitter.declarations(result.types)
    names = {node.identity: Name('AIig' + node.name, 'AIig' + node.name, 'aiig_' + node.name.lower())
             for node in declarations}
    files = _emitter(result.types, names).render(result.types)
    assert len(files) == 2
    java = next(f.content for f in files if f.language == 'java')
    python = next(f.content for f in files if f.language == 'python')
    assert 'String getIdentifier()' in java
    assert 'AIiBoundedList<? extends String>' in java
    assert 'minLength = 2' in java
    assert 'def getIdentifier(self) -> str' in python
    assert 'AIiBoundedList[str]' in python
    assert 'min_length=2' in python
    assert all(f.declaration.identity == HOLDER['$id'] for f in files)


def test_lookup_only_dependency_does_not_fetch(tmp_path):
    f = tmp_path / 'identifier_1.jsondef.schema.json'
    f.write_text(json.dumps(ALIAS))
    def fail(*args):
        pytest.fail('A local-only probe must not fetch')
    resolver = SchemaReferenceResolver((tmp_path,), fetch=fail)
    assert json.loads(resolver.resolve_local(URI).content) == ALIAS
    assert resolver.resolve_local('https://example.org/missing_1.jsondef.schema.json') is None
    assert is_plain_scalar_schema(ALIAS)
    assert not is_plain_scalar_schema({**ALIAS, 'enum': ['java']})
