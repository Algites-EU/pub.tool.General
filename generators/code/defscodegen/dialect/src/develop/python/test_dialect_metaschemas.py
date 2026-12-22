"""Offline conformance tests for the independent JSON meta-definitions artifact."""
from __future__ import annotations

import json
from pathlib import Path

import pytest
from jsonschema import Draft201909Validator, Draft202012Validator
from jsonschema_specifications import REGISTRY
from referencing import Resource


SOURCES = Path(__file__).resolve().parents[2] / 'product' / 'jsonmetadefs' / 'eu' / 'algites' / 'tool' / 'codegen' / 'defs' / 'jsonmetadef'
VERSIONS = {'2019-09': Draft201909Validator, '2020-12': Draft202012Validator}


def _load(draft: str, name: str) -> dict:
    return json.loads((SOURCES / draft / (name + '_1.jsonmetadef.schema.json')).read_text(encoding='utf-8'))


def _registry(draft: str):
    registry = REGISTRY
    for name in ('dialect', 'vocabulary'):
        schema = _load(draft, name)
        registry = registry.with_resource(schema['$id'], Resource.from_contents(schema))
    lib = next(parent for parent in SOURCES.parents if parent.name == 'pub.tool.General').parent / 'pub.lib.General'
    common = (lib / 'common/defs/jsonmetadefs/src/product/jsonmetadefs'
              / 'eu/algites/lib/common/defs' / draft / 'vocabulary_1.jsonmetadef.schema.json')
    schema = json.loads(common.read_text(encoding='utf-8'))
    registry = registry.with_resource(schema['$id'], Resource.from_contents(schema))
    return registry


@pytest.mark.parametrize('draft', sorted(VERSIONS))
def test_dialect_and_keyword_schemas_valid(draft):
    cls = VERSIONS[draft]
    for name in ('dialect', 'vocabulary'):
        schema = _load(draft, name)
        assert schema['$schema'] == cls.META_SCHEMA['$id']
        cls.check_schema(schema)
    dialect = _load(draft, 'dialect')
    assert dialect['$vocabulary']['https://json-schema.org/draft/' + draft + '/vocab/core'] is True
    assert [value for key, value in dialect['$vocabulary'].items() if key.endswith('vocabulary_1.md')] == [False, False]


@pytest.mark.parametrize('draft', sorted(VERSIONS))
def test_custom_dialect_validates_nested_keyword_shapes(draft):
    cls = VERSIONS[draft]
    registry = _registry(draft)
    meta = _load(draft, 'dialect')
    val = cls(meta, registry=registry)
    choice = {'type': 'object', 'x-algites-defscodegen-choice': True,
              'properties': {'StringValue': {'type': 'string'},
                             'IntegerValue': {'type': 'integer'}},
              'minProperties': 1, 'maxProperties': 1, 'additionalProperties': False}
    good = {'$schema': meta['$id'], '$id': 'https://example.org/child',
            'type': 'object', 'properties': {'Nested': choice}}
    val.validate(good)
    bad = json.loads(json.dumps(good))
    bad['properties']['Nested']['x-algites-defscodegen-choice'] = {'alternatives':['#A']}
    assert not val.is_valid(bad)
    bad = json.loads(json.dumps(good))
    bad['properties']['Nested']['maxProperties'] = 2
    assert not val.is_valid(bad)
    bad = json.loads(json.dumps(good))
    bad['properties']['Nested']['properties'].pop('IntegerValue')
    assert not val.is_valid(bad)
    bad = json.loads(json.dumps(good))
    bad['properties']['Nested']['patternProperties'] = {'^x': {'type':'string'}}
    assert not val.is_valid(bad)



def test_one_shared_semantic_vocabulary_and_versioned_keyword_syntaxes():
    vocab = (SOURCES / 'vocabulary_1.md').read_text(encoding='utf-8')
    assert 'x-algites-defscodegen-extends' in vocab
    assert 'x-algites-defscodegen-choice' in vocab
    assert 'x-algites-defscodegen-key' in vocab
    for name in ('extends', 'choice'):
        assert name in vocab
    keyword_sets = [_load(draft, 'vocabulary')['properties'] for draft in sorted(VERSIONS)]
    assert keyword_sets[0] == keyword_sets[1]
    assert _load('2019-09','dialect')['$vocabulary'] != _load('2020-12','dialect')['$vocabulary']


@pytest.mark.parametrize('draft', sorted(VERSIONS))
def test_modern_key_keyword_has_required_fields_and_rejects_extras(draft):
    cls = VERSIONS[draft]
    val = cls(_load(draft, 'dialect'), registry=_registry(draft))
    original = {'type': 'object', 'properties': {'Map': {
        'type': 'object',
        'x-algites-defscodegen-key': {'id': 'UniqueRole', 'field-name': 'kind'},
        'additionalProperties': {'type': 'string'}}}}
    assert val.is_valid(original)
    for invalid in ({'id': 'UniqueRole'}, {'field-name': 'kind'},
                    {'id': '', 'field-name': 'kind'},
                    {'id': 'UniqueRole', 'field-name': ''},
                    {'id': 'UniqueRole', 'field-name': 'kind', 'unknown': 1},
                    'invalid'):
        bad = json.loads(json.dumps(original))
        bad['properties']['Map']['x-algites-defscodegen-key'] = invalid
        assert not val.is_valid(bad), (draft, invalid)


@pytest.mark.parametrize('draft', sorted(VERSIONS))
def test_embedded_choice_group_syntax(draft):
    val = VERSIONS[draft](_load(draft, 'dialect'), registry=_registry(draft))
    key = 'x-algites-defscodegen-choice'
    schema = {'type':'object', 'properties': {'A':{'type':'string'}, 'B':{'type':'integer'},
              'Other':{'type':'boolean'}}, key: {'Selection':['A','B']},
              'required':['Other'], 'not':{'required':['A','B']}}
    assert val.is_valid(schema)
    for marker in ({}, {'Selection':['A']}, {'Selection':['A','A']}, {'invalid name':['A','B']}, False):
        assert not val.is_valid({**schema,key:marker}), marker


@pytest.mark.parametrize('draft', sorted(VERSIONS))
def test_business_parent_annotation_requires_boolean(draft):
    validator = VERSIONS[draft](_load(draft, 'dialect'), registry=_registry(draft))
    key = 'x-algites-defscodegen-inherit-nongenerated-business-parent-interface'
    for value in (True, False):
        assert validator.is_valid({'type': 'object', 'properties': {'Nested': {'type': 'object', key: value}}})
    for value in ('true', 1, None, {}):
        assert not validator.is_valid({'type': 'object', 'properties': {'Nested': {'type': 'object', key: value}}})


@pytest.mark.parametrize('draft', sorted(VERSIONS))
def test_embedded_reference_keyword_is_string_and_choice_can_use_references(draft):
    cls = VERSIONS[draft]
    val = cls(_load(draft, 'dialect'), registry=_registry(draft))
    marker = 'x-algites-defscodegen-embedded-with-semantic-field-name'
    schema = {'type': 'object', 'properties': {'Id': {'type': 'string'}},
              'oneOf': [{'$ref': '#/$defs/A', marker: 'A'}, {'$ref': '#/$defs/B', marker: 'B'}],
              'x-algites-defscodegen-choice': {'Content': {'Alternatives': ['A', 'B'], 'MinOccurs': 1}}}
    assert val.is_valid(schema)
    for invalid in (True, False, '', 'not a name'):
        bad = json.loads(json.dumps(schema))
        bad['oneOf'][0][marker] = invalid
        assert not val.is_valid(bad)
