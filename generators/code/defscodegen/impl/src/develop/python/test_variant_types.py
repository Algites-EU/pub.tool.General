"""Distinguish deliberate variant shapes from failed type analysis."""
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
