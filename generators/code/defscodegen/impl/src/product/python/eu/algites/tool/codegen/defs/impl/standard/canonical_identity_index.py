"""Immutable lookup keys for schema-generated identities.

Keys are index snapshots, not a second serialized canonical model. The caller
supplies parsed schema components; this layer never parses URIs or filenames.
"""
from collections import defaultdict
from dataclasses import dataclass, field, replace

from .canonical_generated_model import (
    AIcgdType_1 as Type, AIcgdElementList_1 as Group, AIcgdElement_1 as Element,
    AIcgdCollectionNode_1 as Collection, AIcgdMap_1 as Map,
    AIngResolutionState_1 as State, AIngTypeOrigin_1 as Origin,
)

from .ais_defs_codegen_diagnostic_ids import AIsDefsCodegenDiagnosticIds as D
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text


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

    @classmethod
    def from_metadata(cls, values):
        """Decode directly declared identity metadata, without parsing aliases."""
        prefix = values.get('schemaPathPrefix', '')
        path = values.get('schemaPathComponents', ())
        name = values.get('schemaName', '')
        version = values.get('schemaIdentityVersion', '')
        type_path = values.get('typePathComponents', ())
        type_name = values.get('typeName', '')
        if not any((path, name, version, type_path, type_name)):
            return None
        return cls(SchemaIdentityKey(prefix or None, path, name, version or None),
                   type_path, type_name)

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



def declaration_keys(a_roots, a_schema_identities, *, a_legacy_fallback=False, a_legacy_schema_names=None):
    """Build identity snapshots before output naming mutates declaration names.

    The result maps current source-local declaration identifiers to structural
    identity keys. An input without explicit schema components is not indexed.
    A synthetic type's ordinal is local to the containing type and role.
    """
    a_schema_identities = normalize_schemas(a_schema_identities)
    result = {}
    owners = {}
    def visit(a_node, a_schema, a_parent, a_counts):
        if isinstance(a_node, Type):
            if a_node.target_identity or a_node.resolution_state is State.REFERENCE:
                return
            prior = result.get(a_node.identity)
            if prior is not None:
                if prior.schema_identity != a_schema or prior.type_path_components != a_parent:
                    raise ValueError(catalog_text(D.Error.E00604__CONFLICTING_CANONICAL_IDENTITY,
                        f"{a_node.identity!r}: {prior!r} vs {a_schema!r}/{a_parent!r}"))
                return
            if a_node.origin is Origin.SYNTHETIC:
                role = a_node.identity.rpartition("#synthetic:")[2]
                if not role:
                    raise ValueError(catalog_text(D.Error.E00120__SYNTHETIC_TYPE_MUST_PRESERVE_ITS_SEMANTIC_PATH))
                a_counts[role] += 1
                name = "".join(word.title() for word in role.removeprefix("synthetic_").removesuffix("_type").split("_")) + str(a_counts[role])
            else:
                name = a_node.name
            key = getattr(a_node, '_canonical_identity_key', None)
            if key is not None:
                if key.schema_identity != a_schema or key.type_path_components != a_parent:
                    raise ValueError(f'Conflicting canonical identity: {key!r}')
                key = replace(key, schema_identity=a_schema)
            else:
                key = TypeIdentityKey(a_schema, a_parent, name)
            a_node._canonical_identity_key = key
            name = key.type_name
            prior = result.setdefault(a_node.identity, key)
            if prior != key:
                raise ValueError(catalog_text(D.Error.E00604__CONFLICTING_CANONICAL_IDENTITY, f"{a_node.identity!r}: {prior!r} vs {key!r}"))
            owner = owners.setdefault(key, a_node.identity)
            if owner != a_node.identity:
                raise ValueError(catalog_text(D.Error.E00109__DUPLICATE_CANONICAL_TYPE_IDENTITY, f"{key!r}: {owner!r}, {a_node.identity!r}"))
            visit(a_node.structure, a_schema, (*a_parent, name), defaultdict(int))
        elif isinstance(a_node, Group):
            for child in a_node.children:
                visit(child, a_schema, a_parent, a_counts)
        elif isinstance(a_node, Element):
            visit(a_node.structure, a_schema, a_parent, a_counts)
        elif isinstance(a_node, Collection):
            visit(a_node.item, a_schema, a_parent, a_counts)
        elif isinstance(a_node, Map):
            visit(a_node.key_type, a_schema, a_parent, a_counts)
            visit(a_node.value_type, a_schema, a_parent, a_counts)

    for root in a_roots:
        schemas = {a_schema_identities[b.source_resource]
                   for bindings in root.source_bindings.values() for b in bindings
                   if b.source_resource in a_schema_identities}
        if len(schemas) > 1:
            raise ValueError(catalog_text(D.Error.E00604__CONFLICTING_CANONICAL_IDENTITY, f"{root.identity!r}: {schemas!r}"))
        if not schemas and a_legacy_fallback:
            # Until identity naming configuration reaches every caller, preserve
            # the old logical identity as one opaque component. Never infer a
            # URI path, prefix, or version from its spelling.
            legacy_names = {a_legacy_schema_names[b.source_resource]
                            for bindings in root.source_bindings.values() for b in bindings
                            if a_legacy_schema_names and b.source_resource in a_legacy_schema_names}
            if len(legacy_names) > 1:
                raise ValueError(catalog_text(D.Error.E00604__CONFLICTING_CANONICAL_IDENTITY, f"{root.identity!r}: {legacy_names!r}"))
            schemas.add(SchemaIdentityKey(None, (), next(iter(legacy_names), root.identity),
                                          root.schema_version or None))
        if schemas:
            visit(root, next(iter(schemas)), (), defaultdict(int))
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
