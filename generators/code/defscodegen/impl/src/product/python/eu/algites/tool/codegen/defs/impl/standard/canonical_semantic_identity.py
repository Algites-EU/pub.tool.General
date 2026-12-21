"""Technology neutral identity and collision planning for source and linked Defs declarations.

Source-local declaration identities are scoped before merging. Published schema
IDs and source bindings are preserved; semantic names are allocated on the
canonical graph before final linking.
"""
from __future__ import annotations

from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_fatal as _catalog_fatal

from eu.algites.tool.codegen.defs.impl.standard.ais_defs_codegen_diagnostic_ids import AIsDefsCodegenDiagnosticIds
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text as _catalog_text, catalog_validation as _catalog_validation

from collections import defaultdict
from dataclasses import dataclass, replace as replace_description
from enum import Enum
import hashlib
import json
import re
from pathlib import PurePosixPath
from typing import Callable
from xml.etree import ElementTree as ET

from .canonical_generated_model import (
    AIcgdType_1 as Type, AIcgdElementList_1 as Group, AIcgdElement_1 as Element,
    AIcgdCollectionNode_1 as CollectionNode, AIcgdMap_1 as MapNode, AIcgdResolutionTerminalTypeNode_1 as ResolutionTerminalTypeNode,
    AIcgdEnum_1 as EnumNode, AIngTypeOrigin_1 as Origin, AIngResolutionState_1 as State, _FIELDS, replace,
)


class SemanticStructureIdentityPathResolutionKind(str, Enum):
    SCHEMA_NAMESPACE_ID_OR_FAILURE = 'SCHEMA_NAMESPACE_ID_OR_FAILURE'
    SCHEMA_NAMESPACE_ID_OR_FOLDER_PATH = 'SCHEMA_NAMESPACE_ID_OR_FOLDER_PATH'
    FOLDER_PATH = 'FOLDER_PATH'


class SemanticNameConflictResolutionKind(str, Enum):
    SEMANTIC_NAME_SIMPLE_NUMBER_POSTFIX = 'SEMANTIC_NAME_SIMPLE_NUMBER_POSTFIX'
    SEMANTIC_NAME_IDENTITY_HASH_PART_POSTFIX = 'SEMANTIC_NAME_IDENTITY_HASH_PART_POSTFIX'
    SEMANTIC_NAME_STRUCTURAL_HASH_PART_POSTFIX = 'SEMANTIC_NAME_STRUCTURAL_HASH_PART_POSTFIX'
    IDENTITY_HASH_SUBPACKAGE = 'IDENTITY_HASH_SUBPACKAGE'
    STRUCTURAL_HASH_SUBPACKAGE = 'STRUCTURAL_HASH_SUBPACKAGE'
    FAIL = 'FAIL'


class SyntheticTypeNameDisambiguationKind(str, Enum):
    ON_CONFLICT = 'ON_CONFLICT'
    ALWAYS = 'ALWAYS'


def logical_identity(identity):
    return identity.rsplit('::schema-version=', 1)[0]


def concrete_identity(identity, version):
    return identity + '::schema-version=' + str(version) if version else identity


def identity_version(identity):
    return identity.rpartition('::schema-version=')[2]


def _digest(value):
    return hashlib.sha256(json.dumps(value, ensure_ascii=False, sort_keys=True,
                                     separators=(',', ':')).encode('utf-8')).hexdigest()


def _folder(document):
    if document.semantic_folder_path:
        return document.semantic_folder_path
    # Direct pipeline callers may not have an input naming catalog. Strip only
    # the actual source-root boundary and recognized technology/version suffix.
    parts = PurePosixPath(document.resource).parts
    kind = document.kind.name.lower()
    for i in range(len(parts) - 2):
        if parts[i:i + 3] in (('src', 'product', kind), ('src', 'develop', kind)):
            parts = parts[i + 3:]
            break
    else:
        if kind in parts:
            parts = parts[parts.index(kind) + 1:]
        elif PurePosixPath(document.resource).is_absolute():
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00357__CANNOT_DERIVE_SOURCE_RELATIVE_SCHEMA_PATH, str(document.resource)))
    stem = re.sub(r'(?:_\d+)?(?:\.jsondef\.schema\.json|\.yamldef\.schema\.json|\.xsd|\.json|\.yaml)$',
                  '', parts[-1])
    return '/'.join((*parts[:-1], stem))


def _schema_identity(document, policy):
    folder = _folder(document)
    key = document.effective_schema_identity()
    if key is not None:
        return json.dumps([key.schema_path_prefix, key.schema_path_components, key.schema_name, key.schema_version],
                          ensure_ascii=False, separators=(',', ':'))
    if policy is SemanticStructureIdentityPathResolutionKind.FOLDER_PATH:
        return folder
    if document.kind.name == 'XMLDEFS':
        source = ET.fromstring(document.content)
        identity = source.get('x-algites-schema-id') or next((
            element.text for element in source.findall('.//{http://www.w3.org/2001/XMLSchema}appinfo/*')
            if element.tag.rsplit('}', 1)[-1] == 'SchemaIdentifier' and element.text), None) or source.get('targetNamespace')
    else:
        # Published retrieval URLs are not logical schema identities.
        identity = document.content.get('x-algites-schema-id')
    if isinstance(identity, str) and identity.strip():
        return identity
    if policy is SemanticStructureIdentityPathResolutionKind.SCHEMA_NAMESPACE_ID_OR_FAILURE:
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00354__MISSING_SCHEMA_NAMESPACE_IDENTITY, str(document.resource)))
    return folder


@dataclass(frozen=True)
class SemanticStructureIdentity:
    semantic_path: tuple[str, ...]
    folder_path: tuple[str, ...]
    identity_hash: str
    structural_hash: str
    structural_key: str
    synthetic: bool
    choice_member: bool
    canonical_key: object = None


def describe(roots, documents, policy, *, _bases=None):
    """Derive logical paths by walking containment, never physical JSON/XPath.

    References stop traversal; fingerprints contain nominal reference identities
    and recurse through inline declarations only. Cyclic named references thus
    never cause recursive hashing.
    """
    policy = SemanticStructureIdentityPathResolutionKind(policy)
    bases = _bases if _bases is not None else {doc.resource: (_schema_identity(doc, policy), _folder(doc)) for doc in documents}
    paths = {}
    nodes = {}
    choice_members = set()
    synthetic_occurrences = defaultdict(int)

    def walk(node, semantic, folder, choice=False):
        if isinstance(node, Type):
            if node.target_identity or node.resolution_state is State.REFERENCE or node.identity in paths:
                return
            role = next((str(binding.representation_kind)
                         for bindings in node.source_bindings.values() for binding in bindings), '')
            # Synthetic role is part of the identity; not the source-format wire pointer.
            if node.origin is Origin.SYNTHETIC:
                role = logical_identity(node.identity).rpartition('#synthetic:')[2] or role
                key = (semantic, role)
                synthetic_occurrences[key] += 1
                component = '@' + role + ':' + str(synthetic_occurrences[key])
                semantic = (*semantic, component)
                folder = (*folder, component)
            paths[node.identity] = (semantic, folder)
            nodes[node.identity] = node
            if choice:
                choice_members.add(node.identity)
            walk(node.structure, semantic, folder)
        elif isinstance(node, Group):
            choice = node.composition.name == 'CHOICE'
            for index, child in enumerate(node.children):
                if isinstance(child, (Element, CollectionNode, MapNode)):
                    walk(child, semantic, folder, choice)
                else:
                    walk(child, (*semantic, str(index)), (*folder, str(index)), choice)
        elif isinstance(node, Element):
            walk(node.structure, (*semantic, node.name), (*folder, node.name), choice)
        elif isinstance(node, CollectionNode):
            walk(node.item, (*semantic, node.name, '[]'), (*folder, node.name, '[]'), choice)
        elif isinstance(node, MapNode):
            walk(node.key_type, (*semantic, node.name, '<key>'), (*folder, node.name, '<key>'), choice)
            walk(node.value_type, (*semantic, node.name, '<value>'), (*folder, node.name, '<value>'), choice)

    for root in roots:
        resource = next((binding.source_resource for bindings in root.source_bindings.values()
                         for binding in bindings if binding.source_resource in bases), None)
        if resource is None:
            raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00039__MISSING_OWNING_SCHEMA_FOR_CANONICAL_DECLARATION, (str(root.identity),))
        base, folder = bases[resource]
        # Named roots have a stable semantic name; generated type prefixes and
        # format-specific schema pointers are deliberately not used here.
        name = root.name
        synthetic_occurrences.clear()
        walk(root, (concrete_identity(base, root.schema_version), name),
             (concrete_identity(folder, root.schema_version), name))

    def ref(identity, node):
        if identity in paths:
            return paths[identity][0]
        # An unresolved fragment is local to its logical schema, not a global symbol.
        if identity.startswith('#') and _source(node) in bases:
            return concrete_identity(bases[_source(node)][0], node.schema_version) + '::' + identity
        return identity

    def shape(value):
        if isinstance(value, Type):
            if value.target_identity or value.resolution_state is State.REFERENCE:
                return {'Reference': ref(value.target_identity or value.identity, value)}
            return {'Type': {'inherited_from_types': tuple(ref(x, value) for x in value.inherited_from_types),
                             'structure': shape(value.structure),
                             **({'inherit_nongenerated_business_parent_interface': True}
                                if value.inherit_nongenerated_business_parent_interface else {})}}
        fields = _FIELDS.get(type(value))
        if fields:
            name = type(value).__name__.removeprefix('AIcgd').removesuffix('_1')
            data = {f: shape(getattr(value, f)) for f in fields[0]
                    if f not in {'source_bindings', 'source_pointer', 'description'}
                    and getattr(value, f) is not None}
            return {name: data} if isinstance(value, (Group, Element, CollectionNode, MapNode, ResolutionTerminalTypeNode, EnumNode)) else data
        if isinstance(value, Enum):
            return value.value
        if isinstance(value, (tuple, list)):
            return [shape(item) for item in value]
        if isinstance(value, dict):
            return {str(k): shape(v) for k, v in value.items()}
        return value

    result = {}
    for identity, node in nodes.items():
        key = json.dumps(shape(node), ensure_ascii=False, sort_keys=True, separators=(',', ':'))
        semantic, folder = paths[identity]
        result[identity] = SemanticStructureIdentity(semantic, folder, _digest(semantic),
            hashlib.sha256(key.encode('utf-8')).hexdigest(), key,
            node.origin is Origin.SYNTHETIC,
            identity in choice_members or isinstance(node.structure, Group)
            and node.structure.composition.name == 'CHOICE')
    return result


def _source(node):
    return next((b.source_resource for bindings in node.source_bindings.values() for b in bindings), '')


def _rewrite(node, transform):
    # Visit a finite source graph; symbolic references are leaves.
    if isinstance(node, Type):
        if node.target_identity or node.resolution_state is State.REFERENCE:
            return transform(node)
        child = _rewrite(node.structure, transform)
        return transform(node if child is node.structure else replace(node, structure=child))
    if isinstance(node, Group):
        old = node.children
        children = tuple(_rewrite(c, transform) for c in old)
        return node if all(a is b for a,b in zip(children,old)) else replace(node, children=children)
    if isinstance(node, Element):
        child = _rewrite(node.structure, transform)
        return node if child is node.structure else replace(node, structure=child)
    if isinstance(node, CollectionNode):
        child = _rewrite(node.item, transform)
        return node if child is node.item else replace(node, item=child)
    if isinstance(node, MapNode):
        key, value = _rewrite(node.key_type, transform), _rewrite(node.value_type, transform)
        return node if key is node.key_type and value is node.value_type else replace(node, key_type=key, value_type=value)
    return node


def prepare_declarations(roots, documents, policy):
    # Establish source-scoped local declaration IDs and fingerprint before merging.

    # Unqualified XSD names are not global identities. A duplicate local QName
    # in independent documents is split by its logical source scope. Qualified
    # QNames and explicit logical IDs retain their nominal identity, so a
    # contradictory declaration of the same global identity is still an error.
    policy = SemanticStructureIdentityPathResolutionKind(policy)
    docs = {d.resource: d for d in documents}
    bases = {d.resource: _schema_identity(d, policy) for d in documents}
    by_raw = defaultdict(list)
    for root in roots:
        by_raw[root.identity].append(root)
    local = {}
    for raw, values in by_raw.items():
        scopes = {bases[_source(v)] for v in values}
        if len(scopes) < 2:
            continue
        for v in values:
            resource = _source(v)
            if docs[resource].kind.name == 'XMLDEFS' and not raw.startswith('{'):
                # Include source declaration kind through the existing raw ID.
                local[resource, raw] = 'local:' + _digest((bases[resource], raw)) + ':' + raw
    # The XSD element alias is a different symbol space than the type QName.
    for root in roots:
        resource = _source(root)
        new = local.get((resource, root.identity))
        if new:
            for bindings in root.source_bindings.values():
                for b in bindings:
                    for alias in b.reference_identities:
                        local[resource, alias] = new
    def rewrite(root):
        resource = _source(root)
        def transform(node):
            if node.resolution_state is State.REFERENCE:
                loc = _source(node) or resource
                target = local.get((loc, node.identity))
                if target is None:
                    return node
                return replace(node, identity=target)
            if node.target_identity:
                return node
            loc = _source(node) or resource
            identity = concrete_identity(local.get((loc, node.identity), node.identity), node.schema_version)
            parents = tuple(local.get((loc, parent), parent) for parent in node.inherited_from_types)
            return node if identity == node.identity and parents == node.inherited_from_types else replace(
                node, identity=identity, inherited_from_types=parents)
        return _rewrite(root, transform)
    prepared = tuple(rewrite(root) for root in roots)
    # Compute every original declaration, including same-ID declarations;
    # never let a dict keyed by raw identity discard one before fingerprinting.
    source_paths = {d.resource: (bases[d.resource], _folder(d)) for d in documents}
    fingerprints = tuple(describe((root,), documents, policy, _bases=source_paths) for root in prepared)
    seen = {}
    for root, descriptions in zip(prepared, fingerprints):
        if docs[_source(root)].effective_schema_identity() is not None:
            continue
        key = root.identity
        description = descriptions[key]
        kind = docs[_source(root)].kind
        previous = seen.setdefault((key, kind), description)
        if previous.structural_hash != description.structural_hash or previous.structural_key != description.structural_key:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00355__CONFLICTING_CANONICAL_DEFINITIONS_AT_DIFFERENT_STRUCTURES_FOR_THE_SAME, str(key)))
    return prepared, fingerprints


def plan_canonical_names(roots, documents, policy, strategy, mode, *, a_identity_keys=None):
    # Allocate a source-neutral semantic name before final reference linking.
    descriptions = describe(roots, documents, policy)
    for alias, key in (a_identity_keys or {}).items():
        if alias in descriptions:
            schema = key.schema_identity
            path = (json.dumps([schema.schema_path_prefix, schema.schema_path_components, schema.schema_name, schema.schema_version], ensure_ascii=False, separators=(',', ':')), *key.type_path_components, key.type_name)
            descriptions[alias] = replace_description(descriptions[alias], semantic_path=path,
                                                        identity_hash=_digest(path), canonical_key=key)
    documents_by_resource = {d.resource: d for d in documents}
    candidates = []
    nodes = {}
    def visit(node):
        if node.resolution_state is State.REFERENCE or node.target_identity:
            return node
        if node.identity in nodes:
            return node
        nodes[node.identity] = node
        d = descriptions[node.identity]
        kind = documents_by_resource[_source(node)].kind.name
        emits = not isinstance(node.structure, CollectionNode) and (not isinstance(node.structure, ResolutionTerminalTypeNode) or d.choice_member)
        candidates.append(Candidate(0, kind, node.identity, node.name, (node.name.casefold(), node.schema_version), d, emits))
        return node
    for root in roots:
        _rewrite(root, visit)
    assignments = {identity: a for (_, identity), a in allocate(candidates, strategy, mode).items()}
    def rename(node):
        assignment = assignments.get(node.identity)
        if assignment is None or node.resolution_state is State.REFERENCE or node.target_identity:
            return node
        return replace(node, name=node.name + assignment.postfix) if assignment.postfix else node
    return tuple(_rewrite(root, rename) for root in roots), descriptions, assignments


@dataclass(frozen=True)
class Candidate:
    batch: int
    kind: str
    identity: str
    name: str
    output_key: tuple[str, ...]
    structure: SemanticStructureIdentity
    # Value aliases don't emit files.
    emits: bool = True
    postfix_key: Callable[[str], tuple[str, ...]] | None = None


@dataclass(frozen=True)
class Assignment:
    postfix: str = ''
    subpackage: str = ''
    representative: str = ''


def allocate(candidates, strategy, disambiguation):
    """Assign names in one output package, jointly across representations.

    Distinct globally named types never auto-merge within a representation. Equivalent
    synthetic or source-local declarations share a symbol only when their complete canonical
    structural keys match and they are not exclusive-choice contracts.
    """
    strategy = SemanticNameConflictResolutionKind(strategy)
    disambiguation = SyntheticTypeNameDisambiguationKind(disambiguation)
    result = {(c.batch, c.identity): Assignment() for c in candidates}
    buckets = defaultdict(list)
    for c in candidates:
        if c.emits:
            buckets[c.output_key].append(c)
    reserved = {key for key in buckets}
    occupied = set(reserved)
    occupied_subpackages = set()
    for key, bucket in sorted(buckets.items()):
        # Group same-dialect equivalent synthetic types first, then connect
        # their format counterparts by the selected semantic path.
        groups = []
        for c in sorted(bucket, key=lambda x: (x.kind, x.structure.semantic_path, x.identity)):
            matches = []
            for group in groups:
                for peer in group:
                    s, p = c.structure, peer.structure
                    if s.canonical_key is not None or p.canonical_key is not None:
                        if s.canonical_key == p.canonical_key:
                            matches.append(group)
                            break
                        continue
                    if identity_version(c.identity) != identity_version(peer.identity):
                        continue
                    if c.kind == peer.kind:
                        equal = (c.name == peer.name and (s.synthetic and p.synthetic or
                                 c.identity.startswith('local:') and peer.identity.startswith('local:')) and not s.choice_member
                                 and not p.choice_member and s.structural_hash == p.structural_hash
                                 and s.structural_key == p.structural_key)
                    else:
                        equal = s.semantic_path == p.semantic_path
                    if equal:
                        matches.append(group)
                        break
            if matches:
                group = matches[0]
                # Transitive cross-format matching must not conflate two
                # incompatible structures in the same dialect.
                for other in matches:
                    if other is not group:
                        group.extend(other)
                        groups.remove(other)
                group.append(c)
            else:
                groups.append([c])
        # Existing common contracts may have different wire shapes. Preserve
        # their established shared name when each format contributes one group.
        kinds = [kind for group in groups for kind in {c.kind for c in group}]
        if len(groups) > 1 and len(kinds) == len(set(kinds)) and all(c.structure.canonical_key is None for c in bucket):
            # Existing multi-format contracts may use different hierarchy
            # wrappers, but their owner must be the same logical document.
            if len({c.structure.semantic_path[0] for c in bucket}) == 1:
                groups = [sum(groups, [])]
        for group in groups:
            by_kind = defaultdict(list)
            for c in group:
                by_kind[c.kind].append(c)
            for same in by_kind.values():
                if len(same) > 1 and (not all((c.structure.synthetic or c.identity.startswith('local:')) and not c.structure.choice_member for c in same)
                                      or len({c.structure.structural_key for c in same}) != 1):
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00358__INCOMPATIBLE_CANONICAL_IDENTITIES_IN_SEMANTIC_NAME_GROUP, str(', '.join((c.identity for c in same)))))
        groups.sort(key=lambda g: (not any(not c.structure.synthetic for c in g),
                                  min(c.structure.semantic_path for c in g)))
        if len(groups) > 1 and strategy is SemanticNameConflictResolutionKind.FAIL:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00356__OUTPUT_PATH_COLLISION_FOR, str(', '.join((c.identity for c in bucket)))))
        for index, group in enumerate(groups):
            named = any(not c.structure.synthetic for c in group)
            hash_strategy = 'HASH' in strategy.name
            add = (index > 0 or not named and disambiguation is SyntheticTypeNameDisambiguationKind.ALWAYS
                   or hash_strategy and len(groups) > 1)
            if strategy is SemanticNameConflictResolutionKind.FAIL:
                add = False
            # Use a stable source priority for a shared cross-format group.
            representative = min(group, key=lambda c: (c.kind, c.structure.semantic_path, c.identity))
            suffix = package = ''
            if add:
                def output_keys(postfix):
                    return {c.postfix_key(postfix) if c.postfix_key else
                            tuple(name + postfix.casefold() for name in c.output_key) for c in group}
                if strategy is SemanticNameConflictResolutionKind.SEMANTIC_NAME_SIMPLE_NUMBER_POSTFIX:
                    number = index + 1 if index else 1
                    while output_keys(str(number)) & occupied:
                        number += 1
                    suffix = str(number)
                else:
                    digest = (representative.structure.structural_hash if 'STRUCTURAL_HASH' in strategy.name
                              else representative.structure.identity_hash)
                    # A structural hash can be identical for distinct nominal
                    # alternatives (e.g. CHOICE). Keep identity as a secondary
                    # discriminator, never merge their distinct alternatives.
                    if strategy.name.endswith('SUBPACKAGE') and not any(c.structure.choice_member for c in group):
                        for length in range(12, 65, 4):
                            package = 'h' + digest[:length]
                            if (key, package) not in occupied_subpackages:
                                break
                        else:
                            package += representative.structure.identity_hash[:12]
                            if (key, package) in occupied_subpackages:
                                raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00040__UNRESOLVABLE_SEMANTIC_SUBPACKAGE_COLLISION, (str(representative.identity),))
                        occupied_subpackages.add((key, package))
                    else:
                        # Java sealed CHOICE variants must remain in their
                        # parent's package in the unnamed-module build. Use a
                        # hash postfix for that family rather than invalid Java.
                        for length in range(12, 65, 4):
                            suffix = 'H' + digest[:length]
                            if not output_keys(suffix) & occupied:
                                break
                        else:
                            suffix += representative.structure.identity_hash[:12]
                            if output_keys(suffix) & occupied:
                                raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00041__UNRESOLVABLE_SEMANTIC_HASH_COLLISION, (str(representative.identity),))
                if suffix:
                    occupied.update(output_keys(suffix))
            for kind in sorted({c.kind for c in group}):
                members = sorted((c for c in group if c.kind == kind),
                                 key=lambda c: (c.structure.semantic_path, c.identity))
                primary = members[0]
                for c in members:
                    result[c.batch, c.identity] = Assignment(suffix, package,
                        primary.identity if c.identity != primary.identity and c.batch == primary.batch else '')
    return result
