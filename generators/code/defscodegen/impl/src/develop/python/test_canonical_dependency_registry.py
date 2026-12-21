"""Regression coverage for the independent, lookup-only canonical registry."""
import json
from pathlib import Path
import unittest
import yaml

from eu.algites.tool.codegen.common.naming_profiles import resolve_codegen_naming_profiles
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    AIngSourceInputKind_1 as Kind)
from eu.algites.tool.codegen.defs.impl.standard.canonical_pipeline import (
    AIcDefsCodegenCanonicalPipeline, AIcdDefsCodegenSourceDocument as Doc)
from eu.algites.tool.codegen.defs.impl.standard.canonical_dependency_registry import (
    AIcDefsCodegenCanonicalDependencyRegistry as Registry)

TOOL = next(p for p in Path(__file__).resolve().parents if p.name == 'pub.tool.General')
URL = 'https://example.org/base_1.jsondef.schema.json'
XML = '''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
    xmlns:t="urn:base" targetNamespace="urn:base">
    <xs:complexType name="Base"><xs:sequence>
        <xs:element name="TechnologyKind" type="xs:string"/>
    </xs:sequence></xs:complexType>
    <xs:complexType name="Child"><xs:complexContent><xs:extension base="t:Base">
        <xs:sequence><xs:element name="Other" type="xs:string"/></xs:sequence>
    </xs:extension></xs:complexContent></xs:complexType>
</xs:schema>'''


def profile():
    config = TOOL / 'generators/code/profile/algites/src/product/config/eu/algites/lib/naming/convention/sourcecode'
    common = yaml.safe_load((config / 'algites-java-common-codegen-conventions.yml').read_text())
    defs = yaml.safe_load((config / 'algites-java-defs-codegen-conventions.yml').read_text())
    return resolve_codegen_naming_profiles(common, 'algites-java-codegen-common_1',
                                           defs, 'algites-java-defscodegen-standard_1')


class TestCanonicalDependencyRegistry(unittest.TestCase):
    def test_resolver_inherited_external_fields(self):
        from eu.algites.tool.codegen.defs.impl.standard.canonical_model_resolver import AIcDefsCodegenCanonicalModelResolver as Resolver
        registry = Registry(profile(), external_xsd_documents={'base.xsd': XML.encode()})
        child = registry.resolve('{urn:base}Child')
        resolver = Resolver([child], registry)
        self.assertEqual([f.name for f in resolver.effective_fields(child)], ['Other', 'TechnologyKind'])
        self.assertIs(resolver.resolve(child.identity), child)
        self.assertIsNone(resolver.resolve('urn:missing'))

    def test_indexed_collection_uses_external_inherited_key(self):
        from eu.algites.tool.codegen.defs.impl.standard.canonical_model_resolver import AIcDefsCodegenCanonicalModelResolver as Resolver
        from eu.algites.tool.codegen.defs.impl.standard.canonical_source_emitter import _indexed_paths
        from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
            AIcgdCollectionNode_1 as Collection, AIcgdKeyDefinition_1 as Key, replace)
        registry = Registry(profile(), external_xsd_documents={'base.xsd': XML.encode()})
        child = registry.resolve('{urn:base}Child')
        resolver = Resolver([child], registry)
        collection = Collection('items', child, 0, -1,
            key_definitions=(Key('ByKind', 'items', '#', ('TechnologyKind',), True),), unique_items=True)
        self.assertEqual(_indexed_paths(collection, {child.identity: child}, resolver),
                         (('ByKind', ('TechnologyKind',), True),))
        invalid = replace(collection, key_definitions=(Key('ByKind', 'items', '#', ('Missing',), True),))
        with self.assertRaises(ValueError):
            _indexed_paths(invalid, {child.identity: child}, resolver)

    def test_resolver_local_fragment_and_diamond(self):
        from eu.algites.tool.codegen.defs.impl.standard.canonical_model_resolver import AIcDefsCodegenCanonicalModelResolver as Resolver
        schema = {'$id': URL, '$defs': {
            'Base': {'type': 'object', 'properties': {'TechnologyKind': {'type': 'string'}}},
            'Left': {'type': 'object', 'allOf': [{'$ref': '#/$defs/Base'}]},
            'Right': {'type': 'object', 'allOf': [{'$ref': '#/$defs/Base'}]},
            'Child': {'type': 'object', 'allOf': [{'$ref': '#/$defs/Left'}, {'$ref': '#/$defs/Right'}]}}}
        registry = Registry(profile(), [Doc(Kind.JSONDEFS, URL, schema)])
        child = registry.resolve(URL + '#/$defs/Child')
        self.assertEqual([f.name for f in Resolver([], registry).effective_fields(child)], ['TechnologyKind'])

    def test_exact_json_aliases_and_cached_declarations(self):
        schema = {'$id': URL, '$ref': '#/$defs/Base', '$defs': {
            'Base': {'type': 'object', '$anchor': 'base',
                     'properties': {'TechnologyKind': {'type': 'string'}}},
            'Other': {'type': 'object', 'properties': {'Name': {'type': 'string'}}}}}
        registry = Registry(profile(), [Doc(Kind.JSONDEFS, URL, schema)])
        node = registry.resolve(URL + '#/$defs/Base')
        self.assertIsNotNone(node)
        self.assertIs(node, registry.resolve(URL))
        self.assertIs(node, registry.resolve(URL + '#base'))
        self.assertIs(node, registry.resolve(URL + '#'))
        self.assertEqual(node.structure.children[0].name, 'TechnologyKind')
        self.assertIsNot(node, registry.resolve(URL + '#/$defs/Other'))
        self.assertIsNone(registry.resolve(URL + '#/$defs/Unknown'))

    def test_xsd_parent_and_own_members_are_canonical(self):
        registry = Registry(profile(), external_xsd_documents={'base.xsd': XML.encode()})
        base = registry.resolve('{urn:base}Base')
        child = registry.resolve('{urn:base}Child')
        self.assertIsNotNone(base)
        self.assertIsNotNone(child)
        self.assertEqual(tuple(child.inherited_from_types), ('{urn:base}Base',))
        self.assertEqual(base.structure.children[0].name, 'TechnologyKind')
        self.assertIs(base, registry.resolve('xml:type:{urn:base}Base'))
        self.assertIsNone(registry.resolve('xml:element:{urn:base}Base'))

    def test_shared_logical_identity_merges_representations(self):
        schema = {'x-algites-schema-id': 'urn:shared', 'type': 'object',
                  'properties': {'Name': {'type': 'string'}}}
        registry = Registry(profile(), [Doc(Kind.JSONDEFS, 'a.json', schema),
                                        Doc(Kind.YAMLDEFS, 'a.yaml', schema)])
        node = registry.resolve('urn:shared')
        self.assertIsNotNone(node)
        self.assertIs(node, registry.resolve('urn:shared', kind=Kind.JSONDEFS))
        self.assertIs(node, registry.resolve('urn:shared', kind=Kind.YAMLDEFS))
        self.assertEqual(set(node.source_bindings), {Kind.JSONDEFS, Kind.YAMLDEFS})

    def test_conflicting_external_representations_fail(self):
        def schema(kind):
            return {'x-algites-schema-id': 'urn:shared', 'type': 'object',
                    'properties': {'Name': {'type': kind}}}
        registry = Registry(profile(), [Doc(Kind.JSONDEFS, 'a.json', schema('string')),
                                        Doc(Kind.YAMLDEFS, 'a.yaml', schema('integer'))])
        with self.assertRaises(ValueError):
            registry.resolve('urn:shared')

    def test_three_formats_share_canonical_identity(self):
        identity = '{urn:base}Base'
        schema = {'x-algites-schema-id': identity, 'type': 'object',
                  'required': ['TechnologyKind'],
                  'properties': {'TechnologyKind': {'type': 'string'}}}
        registry = Registry(profile(), [Doc(Kind.JSONDEFS, 'a.json', schema, root_name='Base'),
                                        Doc(Kind.YAMLDEFS, 'a.yaml', schema, root_name='Base')],
                            external_xsd_documents={'base.xsd': XML.encode()})
        node = registry.resolve(identity)
        self.assertEqual(set(node.source_bindings), {Kind.JSONDEFS, Kind.YAMLDEFS, Kind.XMLDEFS})
        self.assertIs(node, registry.resolve('xml:type:' + identity))

    def test_verified_cli_document_retained_without_changing_symbol_contract(self):
        from tempfile import TemporaryDirectory
        from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import _external_parents
        schema = {'$id': URL, '$defs': {'Base': {'type': 'object',
                  'properties': {'TechnologyKind': {'type': 'string'}}}}}
        ref = URL + '#/$defs/Base'
        binding = {'java': 'sample.Base', 'python_module': 'sample.base', 'python_type': 'Base'}
        source = Doc(Kind.JSONDEFS, 'child.json', {'type': 'object',
                     'properties': {'Base': {'$ref': ref}}})
        with TemporaryDirectory() as directory:
            root = Path(directory)
            (root / 'base_1.jsondef.schema.json').write_text(json.dumps(schema))
            manifest = {'repository_root': directory, 'reference_roots': [directory],
                        'external_contracts': {ref: binding}, 'schema_cache': str(root / 'cache')}
            documents = []
            external, _, _, _ = _external_parents(manifest, root / 'manifest.json',
                                                  (source,), dependency_documents=documents)
            self.assertEqual(external[ref], binding)
            self.assertEqual(len(documents), 1)
            registry = Registry(profile(), documents)
            self.assertEqual(registry.resolve(ref).structure.children[0].name, 'TechnologyKind')

    def test_primary_pipeline_keeps_dependency_out_of_payload(self):
        contract = TOOL / ('generators/code/defscodegen/intf/src/product/jsondefs/eu/algites/'
                           'tool/codegen/defs/model/canonical-model_1.jsondef.schema.json')
        source = Doc(Kind.JSONDEFS, 'child.json', {'type': 'object',
                     'properties': {'Base': {'$ref': URL}}})
        dependency = Doc(Kind.JSONDEFS, URL, {'$id': URL, 'type': 'object',
                         'properties': {'Name': {'type': 'string'}}})
        pipeline = AIcDefsCodegenCanonicalPipeline(profile(), json.loads(contract.read_text()),
                        dependency_documents=(source, dependency))
        result = pipeline.process([source], external_parents=[URL])
        self.assertEqual(result.dependencies.resources, (URL,))
        self.assertEqual(len(result.types), 1)
        self.assertEqual(len(result.payload['types']), 1)
        self.assertIsNotNone(result.dependencies.resolve(URL))
        self.assertIsNone(result.dependencies.resolve(source.resource))


if __name__ == '__main__':
    unittest.main()
