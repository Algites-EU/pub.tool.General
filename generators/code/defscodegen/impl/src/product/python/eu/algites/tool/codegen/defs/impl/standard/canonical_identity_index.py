"""Immutable lookup keys for schema-generated identities.

Keys are index snapshots, not a second serialized canonical model. The caller
supplies parsed schema components; this layer never parses URIs or filenames.
"""
from dataclasses import dataclass, field, replace

from .canonical_generated_model import (
    AIcgdType_1 as Type, AIcgdElementList_1 as Group, AIcgdElement_1 as Element,
    AIcgdCollectionNode_1 as Collection, AIcgdMap_1 as Map,
    AIngResolutionState_1 as State, AIngDefinitionOrigin_1 as Origin,
    AIngComposition_1 as Composition,
)

from .ais_defs_codegen_diagnostic_ids import AIsDefsCodegenDiagnosticIds as D
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text, catalog_trace


def _components(a_values):
    if isinstance(a_values, str):
        raise TypeError(catalog_text(D.Error.E00119__TYPE_IDENTITY_MUST_NOT_BE_EMPTY))
    values = tuple(a_values)
    if any(not isinstance(value, str) or not value.strip() for value in values):
        raise ValueError(catalog_text(D.Error.E00119__TYPE_IDENTITY_MUST_NOT_BE_EMPTY))
    return values


def _optional(a_value):
    if a_value is not None and (not isinstance(a_value, str) or not a_value.strip()):
        raise ValueError(catalog_text(D.Error.E00119__TYPE_IDENTITY_MUST_NOT_BE_EMPTY))


@dataclass(frozen=True)
class SchemaIdentityKey:
    schema_path_prefix: str | None = field(compare=False)
    schema_path_components: tuple[str, ...]
    schema_name: str
    schema_version: str | None = None

    def __post_init__(self):
        _optional(self.schema_path_prefix)
        _optional(self.schema_version)
        if not isinstance(self.schema_name, str) or not self.schema_name.strip():
            raise ValueError(catalog_text(D.Error.E00119__TYPE_IDENTITY_MUST_NOT_BE_EMPTY))
        object.__setattr__(self, "schema_path_components", _components(self.schema_path_components))


@dataclass(frozen=True)
class TypeIdentityKey:
    schema_identity: SchemaIdentityKey
    type_path_components: tuple[str, ...]
    type_name: str

    def __post_init__(self):
        if not isinstance(self.schema_identity, SchemaIdentityKey):
            raise TypeError(catalog_text(D.Error.E00119__TYPE_IDENTITY_MUST_NOT_BE_EMPTY))
        if not isinstance(self.type_name, str) or not self.type_name.strip():
            raise ValueError(catalog_text(D.Error.E00119__TYPE_IDENTITY_MUST_NOT_BE_EMPTY))
        object.__setattr__(self, "type_path_components", _components(self.type_path_components))

def register_schema(a_schemas, a_schema):
    """Retain the most specific prefix for one logical schema; reject conflicts."""
    previous = a_schemas.get(a_schema)
    if previous is not None:
        if previous.schema_path_prefix and a_schema.schema_path_prefix and previous.schema_path_prefix != a_schema.schema_path_prefix:
            raise ValueError(catalog_text(D.Error.E00604__CONFLICTING_CANONICAL_IDENTITY,
                                         f"{previous!r} vs {a_schema!r}"))
        if previous.schema_path_prefix or not a_schema.schema_path_prefix:
            return previous
        del a_schemas[previous]
    a_schemas[a_schema] = a_schema
    return a_schema


def normalize_type_keys(a_keys):
    schemas = {}
    for key in a_keys:
        register_schema(schemas, key.schema_identity)
    return tuple(key if key.schema_identity.schema_path_prefix == schemas[key.schema_identity].schema_path_prefix
                 else replace(key, schema_identity=schemas[key.schema_identity]) for key in a_keys)


def normalize_schemas(a_resources):
    schemas = {}
    for schema in a_resources.values():
        register_schema(schemas, schema)
    return {resource: schemas[schema] for resource, schema in a_resources.items()}



def declaration_keys(a_roots, a_schema_identities):
    """Build identity snapshots before output naming mutates declaration names.

    The result maps current source-local declaration identifiers to structural
    identity keys. An input without explicit schema components is not indexed.
    The frontend supplies each type's name; the containing types supply its path.
    """
    a_schema_identities = normalize_schemas(a_schema_identities)
    result = {}
    owners = {}
    def visit(a_node, a_schema, a_parent):
        if isinstance(a_node, Type):
            if a_node.target_identity or a_node.resolution_state is State.REFERENCE:
                return
            prior = result.get(a_node.identity)
            if prior is not None:
                if prior.schema_identity != a_schema or prior.type_path_components != a_parent:
                    raise ValueError(catalog_text(D.Error.E00604__CONFLICTING_CANONICAL_IDENTITY,
                        f"{a_node.identity!r}: {prior!r} vs {a_schema!r}/{a_parent!r}"))
                return
            key = getattr(a_node, '_canonical_identity_key', None)
            if key is not None:
                if key.schema_identity != a_schema or key.type_path_components != a_parent:
                    raise ValueError(catalog_text(D.Error.E00604__CONFLICTING_CANONICAL_IDENTITY,
                        f"{a_node.identity!r}: {key!r} vs {a_schema!r}/{a_parent!r}"))
                key = replace(key, schema_identity=a_schema)
            else:
                key = TypeIdentityKey(a_schema, a_parent, a_node.name)
            a_node._canonical_identity_key = key
            if a_node.origin is Origin.SYNTHETIC:
                catalog_trace(D.Trace.T00006__SYNTHETIC_TYPE_IDENTITY, a_node.identity,
                              a_node.name, getattr(a_node, '_explicit_synthetic_name', False), key)
            prior = result.setdefault(a_node.identity, key)
            if prior != key:
                raise ValueError(catalog_text(D.Error.E00604__CONFLICTING_CANONICAL_IDENTITY, f"{a_node.identity!r}: {prior!r} vs {key!r}"))
            owner = owners.setdefault(key, a_node.identity)
            if owner != a_node.identity:
                raise ValueError(catalog_text(D.Error.E00109__DUPLICATE_CANONICAL_TYPE_IDENTITY, f"{key!r}: {owner!r}, {a_node.identity!r}"))
            # Collection aliases do not own source classes. Choice variants are
            # peers of their base interface, including inside another type.
            structure = a_node.structure
            parent = (a_parent if isinstance(structure, Collection) or
                      isinstance(structure, Group) and structure.composition is Composition.CHOICE
                      else (*a_parent, key.type_name))
            visit(structure, a_schema, parent)
        elif isinstance(a_node, Group):
            for child in a_node.children:
                visit(child, a_schema, a_parent)
        elif isinstance(a_node, Element):
            visit(a_node.structure, a_schema, a_parent)
        elif isinstance(a_node, Collection):
            visit(a_node.item, a_schema, a_parent)
        elif isinstance(a_node, Map):
            visit(a_node.key_type, a_schema, a_parent)
            visit(a_node.value_type, a_schema, a_parent)

    for root in a_roots:
        schemas = {a_schema_identities[b.source_resource]
                   for bindings in root.source_bindings.values() for b in bindings
                   if b.source_resource in a_schema_identities}
        if len(schemas) > 1:
            raise ValueError(catalog_text(D.Error.E00604__CONFLICTING_CANONICAL_IDENTITY, f"{root.identity!r}: {schemas!r}"))
        if schemas:
            visit(root, next(iter(schemas)), ())
    return result


def declarations(a_roots):
    """Visit declarations including nested types; symbolic references are leaves."""
    found = {}
    def visit(a_node):
        if isinstance(a_node, Type):
            if a_node.target_identity or a_node.resolution_state is State.REFERENCE:
                return
            if a_node.identity in found:
                return
            found[a_node.identity] = a_node
            visit(a_node.structure)
        elif isinstance(a_node, Group):
            for child in a_node.children:
                visit(child)
        elif isinstance(a_node, Element):
            visit(a_node.structure)
        elif isinstance(a_node, Collection):
            visit(a_node.item)
        elif isinstance(a_node, Map):
            visit(a_node.key_type)
            visit(a_node.value_type)
    for root in a_roots:
        visit(root)
    return found


class CanonicalIdentityIndex:
    def __init__(self, a_roots, a_keys):
        self._exact = {}
        self._schemas = {}
        for key in a_keys.values():
            register_schema(self._schemas, key.schema_identity)
        for alias, node in declarations(a_roots).items():
            key = a_keys.get(alias)
            if key is not None:
                key = replace(key, schema_identity=self._schemas[key.schema_identity])
                if key in self._exact:
                    raise ValueError(catalog_text(D.Error.E00109__DUPLICATE_CANONICAL_TYPE_IDENTITY, str(key)))
                self._exact[key] = node

    def resolve_type(self, a_identity):
        if a_identity.schema_identity in self._schemas:
            register_schema(dict(self._schemas), a_identity.schema_identity)
        return self._exact.get(a_identity)
