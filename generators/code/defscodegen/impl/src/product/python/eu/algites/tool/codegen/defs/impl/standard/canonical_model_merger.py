"""Lossless merge of equivalent canonical definitions across source technologies.

The first source establishes the canonical declaration order, names and synthetic
identities. Equivalent subsequent declarations append all source bindings at every
nested node. A semantic disagreement raises an error at its precise canonical path;
no duplicate names or independent source representations are silently overwritten.
"""
from __future__ import annotations

from eu.algites.tool.codegen.defs.impl.standard.ais_defs_codegen_diagnostic_ids import AIsDefsCodegenDiagnosticIds
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text as _catalog_text, catalog_validation as _catalog_validation

from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import replace
from collections.abc import Iterable

from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    AIcgdType_1 as TypeNode, AIcgdElementList_1 as ElementList,
    AIcgdElement_1 as Element, AIcgdCollectionNode_1 as CollectionNode,
    AIcgdMap_1 as MapNode, AIcgdResolutionTerminalTypeNode_1 as ResolutionTerminalTypeNode,
    AIcgdEnum_1 as EnumNode, AIngTypeOrigin_1 as Origin,
    merge_bindings, AIngSourceInputKind_1 as SourceKind,
)


class AIcDefsCodegenCanonicalModelMerger:
    """Combines identical logical definitions while accumulating source provenance."""

    @staticmethod
    def merge(types: Iterable[TypeNode], *, a_structured_ids=()) -> tuple[TypeNode, ...]:
        """Combine declarations with the same logical identity in input order.

        Raises:
            ValueError: Invalid top-level input or incompatible representations.
                Diagnostics include the logical identity and nested property path.
        """
        result: dict[str, TypeNode] = {}
        for root in types:
            if not isinstance(root, TypeNode) or root.target_identity:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00166__CANONICAL_SOURCE_DECLARATIONS_MUST_BE_UNLINKED_TYPE_ROOTS))
            if root.identity in result:
                previous = result[root.identity]
                try:
                    result[root.identity] = _combine(previous, root, root.identity,
                                                     same_declared_identity=True, structured_ids=a_structured_ids)
                except ValueError as exc:
                    def provenance(node):
                        return ', '.join(f'{binding.source_resource}{binding.source_pointer}'
                                         for bindings in node.source_bindings.values()
                                         for binding in bindings)
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00167__SOURCES, f'{exc}', f'{provenance(previous)}', f'{provenance(root)}')) from exc
            else:
                result[root.identity] = root
        return tuple(result.values())


def _combine(left, right, path: str, *, same_declared_identity=False, structured_ids=()):
    """Merge structural equals and retain source-specific bindings at each node."""
    def conflict(details):
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00165__CONFLICTING_CANONICAL_DEFINITIONS_AT, f'{path}', f'{details}'))

    def combine(a, b, child_path):
        return _combine(a, b, child_path, structured_ids=structured_ids)

    if type(left) is not type(right):
        conflict(f'{type(left).__name__} versus {type(right).__name__}')
    if isinstance(left, TypeNode):
        structured = left.identity in structured_ids or right.identity in structured_ids
        if structured and left.identity != right.identity:
            conflict(f'type identities differ: {left.identity} versus {right.identity}')
        from .canonical_generated_model import AIngResolutionState_1 as State
        if structured_ids and not structured and left.resolution_state is State.REFERENCE and right.resolution_state is State.REFERENCE and left.identity.startswith('#'):
            def scope(node):
                return {b.schema_id or b.source_resource for values in node.source_bindings.values() for b in values}
            if scope(left) != scope(right):
                conflict('unresolved fragment references belong to different schema resources')
        if structured and left.resolution_state is State.REFERENCE and right.resolution_state is State.REFERENCE:
            return replace(left, source_bindings=merge_bindings(left.source_bindings, right.source_bindings))
        def element_parent(node):
            return any(b.representation_kind == 'xs:element' for bindings in node.source_bindings.values() for b in bindings)
        parents = left.inherited_from_types
        if parents != right.inherited_from_types:
            if not parents and SourceKind.XMLDEFS not in left.source_bindings and element_parent(right):
                parents = right.inherited_from_types
            elif not right.inherited_from_types and SourceKind.XMLDEFS not in right.source_bindings and element_parent(left):
                pass
            else:
                conflict('type ancestry differs')
        if left.origin != right.origin or left.name != right.name or \
                left.inherit_nongenerated_business_parent_interface != right.inherit_nongenerated_business_parent_interface or \
                (not structured and left.path_segments != right.path_segments) or \
                left.resolution_state != right.resolution_state or \
                left.target_identity != right.target_identity or \
                (left.schema_version and right.schema_version and left.schema_version != right.schema_version) or \
                (left.description and right.description and left.description != right.description):
            conflict('type name, ancestry, origin or resolution differs')
        embedded = all(any(binding.representation_kind == 'embedded_group'
                           for bindings in node.source_bindings.values() for binding in bindings)
                       for node in (left, right))
        if left.identity != right.identity and (same_declared_identity or
                (left.origin is not Origin.SYNTHETIC and not embedded)):
            conflict(f'type identities differ: {left.identity} versus {right.identity}')
        if (left.structure is None) != (right.structure is None):
            conflict('one representation has no structure')
        return replace(left, inherited_from_types=parents, structure=combine(left.structure, right.structure, path + '/structure')
                       if left.structure is not None else None,
                       source_bindings=merge_bindings(left.source_bindings, right.source_bindings),
                       schema_version=left.schema_version or right.schema_version,
                       description=left.description or right.description)
    if isinstance(left, ElementList):
        if (left.composition != right.composition or len(left.children) != len(right.children)
                or left.min_item_count != right.min_item_count or left.max_item_count != right.max_item_count
                or left.min_properties != right.min_properties
                or left.max_properties != right.max_properties):
            conflict('group composition or child count differs')
        return replace(left, children=tuple(combine(a, b, path + f'/children/{i}')
                                            for i, (a, b) in enumerate(zip(left.children, right.children))))
    if isinstance(left, Element):
        if (left.name != right.name or left.key_definitions != right.key_definitions
                or (left.element_kind != right.element_kind and set(left.source_bindings) & set(right.source_bindings))
                or left.min_item_count != right.min_item_count or left.max_item_count != right.max_item_count
                or (left.xml_wire is not None and right.xml_wire is not None
                    and left.xml_wire != right.xml_wire)
                or (left.description and right.description and left.description != right.description)):
            conflict('field name, XML QName, documentation, occurrences or key definitions differ')
        return replace(left, structure=combine(left.structure, right.structure, path + '/' + left.name),
                       source_bindings=merge_bindings(left.source_bindings, right.source_bindings),
                       description=left.description or right.description,
                       xml_wire=left.xml_wire or right.xml_wire,
                       element_kind=left.element_kind if left.element_kind == right.element_kind else type(left.element_kind).REFERENCED,
                       is_null_allowed=left.is_null_allowed or right.is_null_allowed)
    if isinstance(left, CollectionNode):
        if (left.name != right.name or left.min_item_count != right.min_item_count
                or left.max_item_count != right.max_item_count
                or left.unique_items != right.unique_items
                or left.key_definitions != right.key_definitions
                or (left.xml_wire is not None and right.xml_wire is not None
                    and left.xml_wire != right.xml_wire)):
            conflict('array names, XML QName, key definitions or occurrence bounds differ')
        return replace(left, item=combine(left.item, right.item, path + '/items'),
                       xml_wire=left.xml_wire or right.xml_wire)
    if isinstance(left, MapNode):
        if left.name != right.name or left.map_kind != right.map_kind:
            conflict('map names or kinds differ')
        return replace(left, key_type=combine(left.key_type, right.key_type, path + '/keys'),
                       value_type=combine(left.value_type, right.value_type, path + '/values'),
                       source_bindings=merge_bindings(left.source_bindings, right.source_bindings))
    if isinstance(left, (ResolutionTerminalTypeNode, EnumNode)):
        if left != right:
            conflict('scalar kind, format or enumeration values differ')
        return left
    conflict('unsupported canonical structure')


def merge_structured(a_roots, a_schemas, *, a_legacy_schema_names=None, a_document_aliases=None):
    """Freeze representation-local keys, remap aliases, then merge exact identities.

    Legacy identifier-less declarations retain their old grouping. Graph handles
    are not canonical identities: an alias shared by distinct keys receives a
    private handle, and every original alias stays attached to its source.
    """
    from collections import defaultdict
    from urllib.parse import urljoin
    from .canonical_identity_index import declaration_keys, declarations, CanonicalIdentityIndex
    from .canonical_semantic_identity import logical_identity, _rewrite, _digest
    def key_token(key):
        if isinstance(key, str):
            return key
        s = key.schema_identity
        return [s.schema_path_prefix, s.schema_path_components, s.schema_name, s.schema_version, key.type_path_components, key.type_name]
    from .canonical_generated_model import AIngResolutionState_1 as State
    roots = tuple(a_roots)
    per_root = [declaration_keys((root,), a_schemas) for root in roots]
    if not any(per_root):
        merged = AIcDefsCodegenCanonicalModelMerger.merge(roots)
        keys = declaration_keys(merged, a_schemas, a_legacy_fallback=a_legacy_schema_names is not None,
                                a_legacy_schema_names=a_legacy_schema_names)
        return merged, keys
    groups = defaultdict(set)
    owners = defaultdict(set)
    for root, keys in zip(roots, per_root):
        for alias in declarations((root,)):
            key = keys.get(alias, alias)
            groups[key].add(alias)
            owners[alias].add(key)
    handles = {}
    used = set(owners)
    for key, aliases in groups.items():
        eligible = sorted(a for a in aliases if len(owners[a]) == 1)
        if eligible:
            handle = eligible[0]
        else:
            handle = 'canonical:' + _digest(key_token(key))
            while handle in used:
                handle += ':'
        used.add(handle)
        handles[key] = handle
    keys = {handles[key]: key for key in groups if not isinstance(key, str)}
    local, global_aliases = defaultdict(set), defaultdict(set)
    def register(resource, alias, handle):
        local[resource, alias].add(handle)
        if not alias.startswith('#'):
            global_aliases[alias].add(handle)
    for root, ids in zip(roots, per_root):
        for alias, node in declarations((root,)).items():
            handle = handles[ids.get(alias, alias)]
            for bindings in node.source_bindings.values():
                for binding in bindings:
                    resource = binding.source_resource
                    for token in (*binding.reference_identities, alias, logical_identity(alias), node.name):
                        register(resource, token, handle)
                    if binding.source_pointer.startswith('#'):
                        register(resource, binding.source_pointer, handle)
                        register(resource, resource + binding.source_pointer, handle)
                        if binding.schema_id:
                            register(resource, binding.schema_id.rstrip('#') +
                                     ('' if binding.source_pointer == '#' else binding.source_pointer), handle)
                        if binding.source_pointer == '#':
                            register(resource, resource, handle)
    for resource, pointer in (a_document_aliases or {}).items():
        for handle in local.get((resource, pointer), ()):
            register(resource, resource, handle)
    def resolve(token, bindings):
        for kind, entries in bindings.items():
            for binding in entries:
                resource = binding.source_resource
                names = [token]
                if kind is SourceKind.XMLDEFS:
                    role = 'group' if binding.representation_kind == 'xs:group/@ref' else 'type'
                    names.insert(0, token if token.startswith('xml:') else 'xml:' + role + ':' + token)
                for name in names:
                    targets = local.get((resource, name), ())
                    if targets:
                        return unique(token, targets, resource)
                for name in (urljoin(resource, token), urljoin(binding.schema_id or resource, token), *names):
                    targets = global_aliases.get(name, ())
                    if targets:
                        return unique(token, targets, resource)
        return token
    def unique(token, targets, resource):
        if len(targets) != 1:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00731__AMBIGUOUS_TYPE_REFERENCE,
                                           resource, token, str(sorted(targets))))
        return next(iter(targets))
    normalized = []
    for root, ids in zip(roots, per_root):
        def transform(node):
            if node.resolution_state is State.REFERENCE:
                target = resolve(node.identity, node.source_bindings)
                if target not in keys:
                    return replace(node, identity=target)
                key = keys[target]
                return replace(node, identity=target, name=key.type_name,
                               schema_version=key.schema_identity.schema_version or '')
            handle = handles[ids.get(node.identity, node.identity)]
            if handle not in keys:
                return replace(node, identity=handle,
                               inherited_from_types=tuple(resolve(t, node.source_bindings) for t in node.inherited_from_types))
            key = keys[handle]
            bindings = {kind: tuple(replace(b, reference_identities=tuple(dict.fromkeys(
                (*(a for a in b.reference_identities if a != logical_identity(node.identity)), node.identity, logical_identity(node.identity)))))
                for b in values) for kind, values in node.source_bindings.items()}
            return replace(node, identity=handle, name=key.type_name,
                           schema_version=key.schema_identity.schema_version or '',
                           source_bindings=bindings,
                           inherited_from_types=tuple(resolve(t, node.source_bindings) for t in node.inherited_from_types))
        normalized.append(_rewrite(root, transform))
    merged = AIcDefsCodegenCanonicalModelMerger.merge(normalized, a_structured_ids=keys)
    if a_legacy_schema_names is not None:
        for root in merged:
            if root.identity not in keys:
                keys.update(declaration_keys((root,), {}, a_legacy_fallback=True,
                                             a_legacy_schema_names=a_legacy_schema_names))
    CanonicalIdentityIndex(merged, keys)
    return merged, keys
