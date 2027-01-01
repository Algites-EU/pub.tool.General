import pytest
"""Regression tests for structural identity lookup, separate from source aliases."""
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    AIcgdType_1 as Type, AIcgdElementList_1 as Group, AIcgdElement_1 as Element,
    AIcgdResolutionTerminalTypeNode_1 as Terminal, AIcgdSourceBinding_1 as Binding,
    AIngDefinitionOrigin_1 as Origin, AIngComposition_1 as Composition,
    AIngResolutionTerminalTypeNodeKind_1 as Scalar, AIngSourceInputKind_1 as Kind,
    freeze_bindings, replace,
)
from eu.algites.tool.codegen.defs.impl.standard.canonical_identity_index import (
    SchemaIdentityKey, TypeIdentityKey, declaration_keys, CanonicalIdentityIndex,
)
from eu.algites.tool.codegen.defs.impl.standard.canonical_model_resolver import (
    AIcDefsCodegenCanonicalModelResolver,
)


def root(a_resource, a_alias):
    bindings = freeze_bindings({Kind.JSONDEFS: [Binding(a_resource, "#", "root")]})
    def choice(a_index):
        return Type(f"{a_alias}#/choice{a_index}#synthetic:synthetic_choice_variant_type",
                    f"GeneratedChoice{a_index}", Origin.SYNTHETIC, ("Root", "Choice"),
                    structure=Terminal(Scalar.STRING), source_bindings=bindings)
    return Type(a_alias, "Root", Origin.NATIVE_DECLARATION,
                structure=Group(Composition.SEQUENCE, (
                    Element("First", choice(1)), Element("Second", choice(2)))),
                source_bindings=bindings)


def test_exact_and_prefix_independent_resolution_including_nested_types():
    public = SchemaIdentityKey("public", ("eu", "example"), "model", "2")
    private = SchemaIdentityKey("private", ("eu", "example"), "model", "2")
    old = SchemaIdentityKey("public", ("eu", "example"), "model", "1")
    roots = (root("public.json", "public"), root("old.json", "old"))
    keys = declaration_keys(roots, {"public.json": public, "old.json": old})
    resolver = AIcDefsCodegenCanonicalModelResolver(roots, identity_keys=keys)
    key = TypeIdentityKey(public, (), "Root")
    assert resolver.resolve_type(key) is roots[0]
    assert resolver.resolve("public") is roots[0]
    unqualified = SchemaIdentityKey(None, ("eu", "example"), "model", "2")
    assert public == private == unqualified
    assert hash(public) == hash(private) == hash(unqualified)
    assert resolver.resolve_type(TypeIdentityKey(unqualified, (), "Root")) is roots[0]
    with pytest.raises(ValueError, match="ALG-CDG-DEFS-ERR-00604"):
        resolver.resolve_type(TypeIdentityKey(private, (), "Root"))
    first = resolver.resolve_type(TypeIdentityKey(public, ("Root",), "GeneratedChoice1"))
    second = resolver.resolve_type(TypeIdentityKey(public, ("Root",), "GeneratedChoice2"))
    assert first is roots[0].structure.children[0].structure
    assert second is roots[0].structure.children[1].structure
    assert resolver.resolve_type(TypeIdentityKey(old, (), "Root")) is roots[1]


def test_nested_paths_preserve_local_names_at_every_level():
    schema = SchemaIdentityKey(None, ("example",), "model", "1")
    bindings = freeze_bindings({Kind.JSONDEFS: [Binding("model.json", "#", "root")]})
    node = Type("leaf", "PropertyStreetLocation", Origin.SYNTHETIC, ("StreetLocation",),
                structure=Terminal(Scalar.STRING), source_bindings=bindings)
    for name in ("PropertyAddress", "PropertyAddress", "Company"):
        node = Type(name + "/" + node.identity, name, Origin.SYNTHETIC, (name,),
                    structure=Group(Composition.SEQUENCE, (Element("member", node),)),
                    source_bindings=bindings)
    keys = declaration_keys((node,), {"model.json": schema})
    assert keys["leaf"] == TypeIdentityKey(
        schema, ("Company", "PropertyAddress", "PropertyAddress"), "PropertyStreetLocation")


def test_naming_decisions_do_not_change_precomputed_identity_keys():
    schema = SchemaIdentityKey(None, ["example"], "model")
    node = root("schema.json", "schema")
    keys = declaration_keys((node,), {"schema.json": schema})
    changed = replace(node, name="RootOutputRenamed")
    index = CanonicalIdentityIndex((changed,), keys)
    assert index.resolve_type(TypeIdentityKey(schema, (), "Root")) is changed
    assert index.resolve_type(TypeIdentityKey(schema, (), "RootOutputRenamed")) is None
    assert schema.schema_path_components == ("example",)


def test_exact_version_is_not_wildcard():
    first = SchemaIdentityKey(None, (), "model")
    second = SchemaIdentityKey(None, (), "model", "1")
    roots = (root("unversioned.json", "u"), root("versioned.json", "v"))
    index = CanonicalIdentityIndex(roots, declaration_keys(roots, {
        "unversioned.json": first, "versioned.json": second}))
    assert index.resolve_type(TypeIdentityKey(first, (), "Root")) is roots[0]
    assert index.resolve_type(TypeIdentityKey(second, (), "Root")) is roots[1]


def test_duplicate_declaration_identity_is_not_silently_overwritten():
    schema = SchemaIdentityKey(None, (), "model")
    roots = (root("a.json", "a"), root("b.json", "b"))
    try:
        declaration_keys(roots, {"a.json": schema, "b.json": schema})
    except ValueError as exc:
        assert "ALG-CDG-DEFS-ERR-00109" in str(exc)
    else:
        raise AssertionError("Expected conflicting identities to be rejected")


def test_pipeline_and_dependency_registry_use_explicit_schema_components():
    import json
    from pathlib import Path
    import yaml
    from eu.algites.tool.codegen.common.naming_profiles import resolve_codegen_naming_profiles
    from eu.algites.tool.codegen.defs.impl.standard.canonical_pipeline import (
        AIcDefsCodegenCanonicalPipeline, AIcdDefsCodegenSourceDocument,
    )
    tool = next(p for p in Path(__file__).resolve().parents if p.name == "pub.tool.General")
    base = tool / "generators/code/profile/algites/src/product/config/eu/algites/lib/naming/convention/sourcecode"
    profile = resolve_codegen_naming_profiles(
        yaml.safe_load((base / "algites-java-common-codegen-conventions.yml").read_text()),
        "algites-java-codegen-common_1",
        yaml.safe_load((base / "algites-java-defs-codegen-conventions.yml").read_text()),
        "algites-java-defscodegen-standard_1")
    schema = json.loads(next((tool / "generators/code/defscodegen/intf/src/product/jsondefs").rglob(
        "canonical-model_1.jsondef.schema.json")).read_text())
    public = SchemaIdentityKey("public", ("example",), "model", "2")
    private = SchemaIdentityKey("private", ("example",), "model", "2")
    def document(a_resource, a_alias, a_key):
        return AIcdDefsCodegenSourceDocument(Kind.JSONDEFS, a_resource,
            {"$id": a_alias, "type": "object", "properties": {"Name": {"type": "string"}}},
            root_name="Root", schema_identity_key=a_key)
    dependency = document("dependency.json", "urn:dependency", private)
    with pytest.raises(ValueError, match="ALG-CDG-DEFS-ERR-00604"):
        AIcDefsCodegenCanonicalPipeline(profile, schema, dependency_documents=(dependency,)).process(
            (document("primary.json", "urn:primary", public),), resolve_names=False)


def test_prefix_is_completed_for_every_type_of_schema():
    from dataclasses import replace as dataclass_replace
    unknown = SchemaIdentityKey(None, ("eu",), "model")
    known = dataclass_replace(unknown, schema_path_prefix="public")
    a = root("a.json", "a")
    b = replace(root("b.json", "b"), name="Other")
    for roots in ((a, b), (b, a)):
        keys = declaration_keys(roots, {"a.json": unknown, "b.json": known})
        assert all(key.schema_identity.schema_path_prefix == "public" for key in keys.values())
    with pytest.raises(ValueError, match="ALG-CDG-DEFS-ERR-00604"):
        declaration_keys((a, b), {"a.json": known,
            "b.json": dataclass_replace(known, schema_path_prefix="private")})


def test_structured_payload_uses_identity_for_recursive_edges_and_inheritance():
    from pathlib import Path
    import json
    from jsonschema import Draft202012Validator
    from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import AIngResolutionState_1 as State
    from eu.algites.tool.codegen.defs.impl.standard.canonical_contract_payload import AIcDefsCodegenCanonicalContractPayload as Payload

    schema = SchemaIdentityKey("private", ("eu", "example"), "model", "2")
    bindings = freeze_bindings({Kind.JSONDEFS: [Binding("model.json", "#/$defs/Node", "type")]})
    base = Type("source-base", "Base", Origin.NATIVE_DECLARATION,
                structure=Terminal(Scalar.STRING), source_bindings=bindings)
    edge = Type("source-node", "OutputName", Origin.NATIVE_DECLARATION,
                structure=None, resolution_state=State.RESOLVED,
                target_identity="source-node", source_bindings=bindings)
    node = Type("source-node", "OutputName", Origin.NATIVE_DECLARATION,
                inherited_from_types=("source-base",),
                structure=Group(Composition.SEQUENCE, (Element("next", edge),)),
                source_bindings=bindings)
    keys = {"source-base": TypeIdentityKey(schema, (), "Base"),
            "source-node": TypeIdentityKey(schema, (), "Node")}
    payload = Payload.emit((base, node), keys)
    declarations = payload["types"]
    assert declarations[1]["identity"]["type_name"] == "Node"
    assert declarations[1]["identity"]["schema_identity"]["schema_path_prefix"] == "private"
    assert declarations[1]["identity"]["schema_identity"]["schema_version"] == "2"
    assert not ({"name", "path_segments", "schema_version"} & declarations[1].keys())
    assert declarations[1]["inherited_from_types"] == [{"type_identity": declarations[0]["identity"]}]
    reference = declarations[1]["content"]["structure"]["ElementList"]["children"][0]["Element"]["structure"]["Type"]
    assert "identity" not in reference
    assert reference["content"] == {"reference": {"type_identity": declarations[1]["identity"]}}
    # When run after ABI regeneration the structured fields are present on the
    # actual generated SDO, not merely in its serialized representation.
    if not hasattr(Type, "getName"):
        assert node.getIdentity().getTypeName() == "Node"
        assert node.getIdentity().getSchemaIdentity().getSchemaVersion() == "2"
        assert edge.getContent().getReference().getTypeIdentity().getTypeName() == "Node"
        assert node.getInheritedFromTypesList()[0].getTypeIdentity().getTypeName() == "Base"
    root = next(p for p in Path(__file__).resolve().parents if p.name == "defscodegen")
    for kind in ("jsondefs", "yamldefs"):
        definition = next((root / "intf/src/product" / kind).rglob("canonical-model_1.*schema.json"))
        Draft202012Validator(json.loads(definition.read_text())).validate(payload)


def test_external_reference_without_structured_metadata_requires_verified_alias():
    from eu.algites.tool.codegen.defs.impl.standard.canonical_contract_payload import AIcDefsCodegenCanonicalContractPayload as Payload
    bindings = freeze_bindings({Kind.JSONDEFS: [Binding("model.json", "#/$defs/Node", "type")]})
    node = Type("source-node", "Node", Origin.NATIVE_DECLARATION, inherited_from_types=("external",),
                structure=Terminal(Scalar.STRING), source_bindings=bindings)
    keys = declaration_keys((node,), {"model.json": SchemaIdentityKey(None, ("test",), "model")})
    try:
        Payload.emit((node,), keys)
    except ValueError as exc:
        assert "ALG-CDG-DEFS-ERR-00702" in str(exc)
    else:
        raise AssertionError("An unverified external alias was accepted")
    wire = Payload.emit((node,), keys, a_external_aliases=("external",))["types"][0]
    assert wire["inherited_from_types"] == [{"source_reference": {
        "source_kind": "JSONDEFS", "source_resource": "model.json",
        "source_pointer": "#/$defs/Node", "reference_identity": "external"}}]


def test_structured_keys_preserve_component_boundaries_and_snapshot_paths():
    path = ["eu", "example"]
    type_path = ["Outer", "Inner"]
    schema = SchemaIdentityKey(None, path, "model", "1.0")
    key = TypeIdentityKey(schema, type_path, "Node")
    index = {key: "declaration"}
    path.clear()
    type_path.clear()
    assert index[TypeIdentityKey(SchemaIdentityKey("public", ("eu", "example"),
                                 "model", "1.0"), ("Outer", "Inner"), "Node")] == "declaration"
    assert TypeIdentityKey(SchemaIdentityKey(None, ("eu.example",), "model", "1.0"),
                           ("Outer", "Inner"), "Node") not in index
    assert TypeIdentityKey(schema, ("Outer.Inner",), "Node") not in index
    assert TypeIdentityKey(SchemaIdentityKey(None, ("eu", "example"), "model", "1"),
                           ("Outer", "Inner"), "Node") not in index
