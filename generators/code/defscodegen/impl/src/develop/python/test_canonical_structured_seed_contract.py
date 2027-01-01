"""Materialization against the structured canonical seed contract."""
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    AIcgdType_1, AIcgdResolutionTerminalTypeNode_1, AIcgdSourceBinding_1,
    AIngDefinitionOrigin_1, AIngResolutionTerminalTypeNodeKind_1,
    AIngSourceInputKind_1, materialize_type_contract,
)


def test_structured_type_materialization():
    identity = {
        'schema_identity': {
            'schema_path_prefix': 'public',
            'schema_path_components': ['eu', 'example'],
            'schema_name': 'model',
            'schema_version': '2',
        },
        'type_path_components': ['Outer'],
        'type_name': 'Inner',
    }
    parent = {'type_identity': identity}
    external = {'source_reference': {
        'source_kind': 'JSONDEFS',
        'source_resource': 'model.json',
        'source_pointer': '#/properties/Thing',
        'reference_identity': 'urn:external',
    }}
    scalar = AIcgdResolutionTerminalTypeNode_1(AIngResolutionTerminalTypeNodeKind_1.STRING)
    root = AIcgdType_1('source', 'Inner', AIngDefinitionOrigin_1.NATIVE_DECLARATION,
                       structure=scalar, inherited_from_types=('source', 'urn:external'))
    materialize_type_contract(root, {'identity': identity, 'inherited_from_types': [parent, external]})
    actual = root.getIdentity()
    schema = actual.getSchemaIdentity()
    assert schema.getSchemaPathPrefix() == 'public'
    assert list(schema.getSchemaPathComponentsList()) == ['eu', 'example']
    assert schema.getSchemaName() == 'model'
    assert schema.getSchemaVersion() == '2'
    assert list(actual.getTypePathComponentsList()) == ['Outer']
    assert actual.getTypeName() == 'Inner'
    assert root.identity == 'source'
    assert root.structure is scalar
    internal, unresolved = root.getInheritedFromTypesList()
    assert internal.getTypeIdentity().getTypeName() == 'Inner'
    source = unresolved.getSourceReference()
    assert source.getSourceKind() == AIngSourceInputKind_1.JSONDEFS
    assert source.getSourceResource() == 'model.json'
    assert source.getSourcePointer() == '#/properties/Thing'
    assert source.getReferenceIdentity() == 'urn:external'

    for reference, alias in ((parent, 'source'), (external, 'urn:external')):
        node = AIcgdType_1('ref', 'Ref', AIngDefinitionOrigin_1.NATIVE_DECLARATION,
                           target_identity=alias)
        materialize_type_contract(node, {
            'content': {'reference': reference}, 'inherited_from_types': [],
        })
        selected = node.getContent().getReference()
        if reference is parent:
            assert selected.getTypeIdentity().getTypeName() == 'Inner'
        else:
            assert selected.getSourceReference().getReferenceIdentity() == alias
        assert node.target_identity == alias
        assert node.structure is None


def test_source_binding_schema_id_uses_generated_field():
    binding = AIcgdSourceBinding_1('model.json', '#', 'type', schema_id='urn:source')
    assert binding.getSchemaId() == binding.schema_id == 'urn:source'
    assert AIcgdSourceBinding_1('model.json', '#', 'type').schema_id is None
