"""Resolve canonical TYPE links and validate the complete graph before normalizing.

The canonical contract is a finite tree of definitions with symbolic TYPE edges.
A resolved edge carries ``target_identity`` instead of recursively copying a
referenced declaration. This makes self-recursion and mutual recursion safe and
is equal in meaning to the Java canonical linker.
"""
from __future__ import annotations

from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_fatal as _catalog_fatal

from eu.algites.tool.codegen.defs.impl.standard.ais_defs_codegen_diagnostic_ids import AIsDefsCodegenDiagnosticIds
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text as _catalog_text, catalog_validation as _catalog_validation

from collections.abc import Iterable, Mapping
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import replace
from typing import Any
from urllib.parse import urljoin

from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    AIcgdType_1 as TypeNode,
    AIcgdElement_1 as Element, AIcgdElementList_1 as ElementList,
    AIcgdCollectionNode_1 as CollectionNode, AIcgdMap_1 as MapNode,
    AIngResolutionState_1 as State, AIngSourceInputKind_1 as SourceKind, normalize_structure,
)
from eu.algites.tool.codegen.defs.impl.standard.canonical_contract_payload import (
    AIcDefsCodegenCanonicalContractPayload,
)


def _linked_external_ids(node):
    """Only linked TYPE edges and inheritance require emitted nominal contracts."""
    from .canonical_generated_model import (AIcgdType_1, AIcgdElementList_1, AIcgdElement_1,
        AIcgdCollectionNode_1, AIcgdMap_1)
    if isinstance(node, AIcgdType_1):
        if node.target_identity:
            yield node.target_identity
        else:
            yield from node.inherited_from_types
            yield from _linked_external_ids(node.structure)
    elif isinstance(node, AIcgdElementList_1):
        for child in node.children:
            yield from _linked_external_ids(child)
    elif isinstance(node, AIcgdElement_1):
        yield from _linked_external_ids(node.structure)
    elif isinstance(node, AIcgdCollectionNode_1):
        yield from _linked_external_ids(node.item)
    elif isinstance(node, AIcgdMap_1):
        yield from _linked_external_ids(node.key_type)
        yield from _linked_external_ids(node.value_type)


class AIcDefsCodegenCanonicalModelLinker:
    """Links local or registered external schema refs while collecting diagnostics."""

    @staticmethod
    def link(types: Iterable[TypeNode], *, schema: Mapping[str, Any] | None = None,
             external_parents: Iterable[str] = (),
             document_uris: Mapping[str, str] | None = None,
             document_aliases: Mapping[str, str] | None = None,
             a_identity_keys: Mapping | None = None, a_external_identity_resolver=None
             ) -> tuple[TypeNode, ...]:
        """Resolve references, validate all outputs, then normalize, in that order.

        Args:
            types: All named definitions collected from the selected source inputs.
            schema: Optional generated canonical-model JSON Schema contract to
                validate prior to normalization, including closed choices and maps.
            external_parents: Verified external base-type identities.
            document_uris: Declared `$id` URL for each input source resource;
                permits qualified local or cross-document `$ref` while preserving
                the logical `x-algites-schema-id` as canonical TYPE identity.

        Returns:
            Finalized roots; any recursive usage is a resolved symbolic TYPE edge.

        Raises:
            ValueError: Missing/ambiguous declarations, unresolved references,
                invalid shapes, or contract incompatibility. Diagnostics include
                exact schema source locations where available.
        """
        from .canonical_semantic_identity import logical_identity
        candidates = tuple(types)
        external = frozenset(external_parents)
        uris = document_uris or {}
        declarations: dict[str, TypeNode] = {}
        aliases: dict[str, set[str]] = {}
        problems: list[str] = []
        explicit_aliases: dict[str, set[str]] = {}
        for root in candidates:
            if not isinstance(root, TypeNode) or root.resolution_state is not State.RESOLVED \
                    or root.structure is None or root.target_identity:
                problems.append(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00703__INVALID_TOP_LEVEL_TYPE_DECLARATION, f'{root!r}'))
                continue
            if root.identity in declarations:
                problems.append(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00704__DUPLICATE_CANONICAL_TYPE_DECLARATION, f'{root.identity}'))
                continue
            declarations[root.identity] = root
            aliases.setdefault(root.identity, set()).add(root.identity)
            aliases.setdefault(logical_identity(root.identity), set()).add(root.identity)
            aliases.setdefault(root.name, set()).add(root.identity)
            for values in root.source_bindings.values():
                for b in values:
                    for locAlias in b.reference_identities:
                        explicit_aliases.setdefault(locAlias, set()).add(root.identity)
                        aliases.setdefault(b.source_resource + '::' + locAlias, set()).add(root.identity)
                    aliases.setdefault(b.source_resource + '::' + root.name, set()).add(root.identity)
                    if b.source_pointer.startswith('#'):
                        aliases.setdefault(b.source_resource + b.source_pointer, set()).add(root.identity)
                        declared_uri = uris.get(b.source_resource)
                        if declared_uri:
                            # `#` is the root, not a separate URI fragment.
                            qualified = declared_uri.rstrip('#') + (
                                '' if b.source_pointer == '#' else b.source_pointer)
                            aliases.setdefault(qualified, set()).add(root.identity)
                        if b.source_pointer == '#':
                            aliases.setdefault(b.source_resource, set()).add(root.identity)
        for locAlias, locTargets in explicit_aliases.items():
            if len(locTargets) > 1 and not (a_identity_keys and all(t in a_identity_keys for t in locTargets) and len({a_identity_keys[t].schema_identity for t in locTargets}) > 1) and not (locAlias.startswith(('xml:type:', 'xml:group:', 'xml:element:')) and '{' not in locAlias and all(t.startswith('local:') for t in locTargets)) and not (locAlias.startswith('xml:') and len({declarations[t].schema_version for t in locTargets}) == len(locTargets)):
                problems.append(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00705__DUPLICATE_SOURCE_REFERENCE_IDENTITY, f'{locAlias!r}', str(', '.join(sorted(locTargets)))))
            aliases.setdefault(locAlias, set()).update(locTargets)
        for resource, pointer in (document_aliases or {}).items():
            targets = aliases.get(resource + pointer, set())
            if len(targets) != 1:
                problems.append(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00706__INVALID_ROOT_ALIAS, f'{resource}', f'{pointer!r}'))
                continue
            for key in (resource, resource + '#', uris.get(resource)):
                if key:
                    aliases.setdefault(key, set()).update(targets)
        if problems:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00162__CANONICAL_MODEL_DECLARATION_ERRORS, str('\n'.join(problems))))

        def find_target(identity: str, bindings) -> str | None:
            """Prefer a local declaration, then a qualified URI, then an unqualified name."""
            location = next((f'{b.source_resource}{b.source_pointer}'
                             for values in bindings.values() for b in values), '(no location)')
            resource = next((b.source_resource for values in bindings.values()
                             for b in values), '')
            names: list[str] = []
            locXml = next(iter(bindings.get(SourceKind.XMLDEFS, ())), None)
            if locXml is not None:
                locKind = 'group' if locXml.representation_kind == 'xs:group/@ref' else 'type'
                locAlias = identity if identity.startswith('xml:element:') else 'xml:' + locKind + ':' + identity
                names.extend((resource + '::' + locAlias, locAlias))
            if identity.startswith('#') and resource:
                names.append(resource + identity)
                names.append(uris.get(resource, resource).rstrip('#') + identity)
            elif resource:
                names.extend((resource + '::' + identity, urljoin(resource, identity),
                              urljoin(uris.get(resource, resource), identity)))
            names.append(identity)
            for name in names:
                matches = aliases.get(name)
                if matches:
                    if len(matches) > 1:
                        problems.append(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00709__AMBIGUOUS_REFERENCE_USE_A_VERSION_SPECIFIC_SCHEMA_REFERENCE, f'{location}', f'{identity!r}', str(', '.join(sorted(matches)))))
                        return None
                    return next(iter(matches))
            for locName in names:
                if locName in external:
                    return locName
            problems.append(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00702__UNRESOLVED_REFERENCE_SUPPLY_ITS_DECLARED_TYPE_OR_A_SUPPORTED, f'{location}', f'{identity!r}'))
            return None

        def resolve(ref: TypeNode) -> TypeNode:
            identity = find_target(ref.identity, ref.source_bindings)
            if identity is None:
                return ref
            if identity in external:
                return replace(ref, identity=identity, inherited_from_types=(),
                               structure=None, resolution_state=State.RESOLVED,
                               target_identity=identity)
            target = declarations[identity]
            return replace(ref, identity=target.identity, name=target.name,
                           origin=target.origin, inherited_from_types=(),
                           schema_version=target.schema_version, description=target.description,
                           structure=None, resolution_state=State.RESOLVED,
                           target_identity=target.identity)

        def visit(node):
            if isinstance(node, TypeNode):
                if node.resolution_state is State.REFERENCE:
                    return resolve(node)
                if node.resolution_state is State.UNDEFINED:
                    problems.append(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00708__UNDEFINED_CANONICAL_TYPE, f'{node.identity}'))
                    return node
                if node.target_identity:
                    if node.target_identity not in declarations and node.target_identity not in external:
                        problems.append(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00710__UNKNOWN_LINKED_TYPE, f'{node.target_identity}'))
                    return node
                inherited = tuple(find_target(base, node.source_bindings) or base
                                  for base in node.inherited_from_types)
                return replace(node, inherited_from_types=inherited,
                               structure=visit(node.structure))
            if isinstance(node, ElementList):
                return replace(node, children=tuple(visit(child) for child in node.children))
            if isinstance(node, Element):
                return replace(node, structure=visit(node.structure))
            if isinstance(node, CollectionNode):
                return replace(node, item=visit(node.item))
            if isinstance(node, MapNode):
                return replace(node, key_type=visit(node.key_type),
                               value_type=visit(node.value_type))
            return node

        linked = tuple(visit(node) for node in candidates)
        def check_inheritance(identity: str, chain: list[str], complete: set[str]):
            if identity in complete:
                return
            if identity in chain:
                problems.append(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00707__CYCLIC_TYPE_INHERITANCE, str(' -> '.join(chain + [identity]))))
                return
            node = declarations.get(identity)
            if node is not None:
                chain.append(identity)
                linked_node = next(item for item in linked if item.identity == identity)
                for parent in linked_node.inherited_from_types:
                    check_inheritance(parent, chain, complete)
                chain.pop()
            complete.add(identity)

        completed: set[str] = set()
        for root in linked:
            check_inheritance(root.identity, [], completed)
        if problems:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00163__CANONICAL_MODEL_REFERENCE_RESOLUTION_FAILED, str('\n'.join(problems))))
        if a_external_identity_resolver is not None:
            used = {alias for root in linked for alias in _linked_external_ids(root)} & external
            for alias in used:
                if alias not in a_identity_keys:
                    identity = a_external_identity_resolver(alias)
                    if identity is not None:
                        a_identity_keys[alias] = identity
        # A generated interface contract describes the graph *before* normalization.
        if schema is not None:
            try:
                from jsonschema import Draft202012Validator
            except ImportError as error:
                raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00038__DEFS_CODEGEN_REQUIRES_THE_PYTHON_RUNTIME_DEPENDENCY_JSONSCHEMA_FOR, ()) from error
            errors = sorted(Draft202012Validator(schema).iter_errors(
                AIcDefsCodegenCanonicalContractPayload.emit(linked, a_identity_keys, external)), key=lambda e: str(e.path))
            if errors:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00164__CANONICAL_MODEL_VALIDATION_FAILED, str('\n'.join((f'{error.json_path}: {error.message}' for error in errors)))))
        return tuple(normalize_structure(node) for node in linked)
