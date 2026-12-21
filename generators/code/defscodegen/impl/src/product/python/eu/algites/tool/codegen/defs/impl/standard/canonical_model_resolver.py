"""Read-only navigation across primary and dependency canonical declarations."""
from urllib.parse import urljoin
from .canonical_generated_model import AIcgdType_1 as TypeNode, AIcgdElement_1 as Element, AIcgdElementList_1 as ElementList, AIngComposition_1 as Composition
from .canonical_semantic_identity import logical_identity
from .canonical_identity_index import CanonicalIdentityIndex
from .ais_defs_codegen_diagnostic_ids import AIsDefsCodegenDiagnosticIds as D
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text


class AIcDefsCodegenCanonicalModelResolver:
    def __init__(self, types, dependencies=None, identity_keys=None):
        self.dependencies = dependencies
        types = tuple(types)
        self._identity_keys = dict(identity_keys or {})
        self._identity_index = CanonicalIdentityIndex(types, self._identity_keys)
        self._primary = {}
        for node in types:
            aliases = {node.identity, logical_identity(node.identity)}
            for bindings in node.source_bindings.values():
                for binding in bindings:
                    aliases.update(binding.reference_identities)
                    aliases.add(binding.source_resource + binding.source_pointer)
            for alias in aliases:
                self._primary.setdefault(alias, {})[node.identity] = node

    def identity_key(self, a_alias):
        return self._identity_keys.get(a_alias)

    def resolve_type(self, a_identity):
        """Resolve exactly, without treating an absent prefix as a wildcard."""
        primary = self._identity_index.resolve_type(a_identity)
        dependency = self.dependencies.resolve_type(a_identity) if self.dependencies is not None else None
        if primary is not None and dependency is not None:
            raise ValueError(catalog_text(D.Error.E00731__AMBIGUOUS_TYPE_REFERENCE,
                'Canonical type identity', str(a_identity), str((primary.identity, dependency.identity))))
        return primary if primary is not None else dependency

    def resolve_types_ignoring_schema_path_prefix(self, a_identity):
        """Return every candidate, preserving version and all other components."""
        primary = self._identity_index.resolve_types_ignoring_schema_path_prefix(a_identity)
        dependency = (self.dependencies.resolve_types_ignoring_schema_path_prefix(a_identity)
                      if self.dependencies is not None else ())
        return primary + dependency

    def resolve(self, identity, owner=None):
        candidates = []
        if owner is not None:
            for bindings in owner.source_bindings.values():
                for binding in bindings:
                    resource = binding.source_resource
                    candidates.append(resource + identity if identity.startswith('#') else urljoin(resource, identity))
        candidates.append(identity)
        for candidate in dict.fromkeys(candidates):
            if candidate in self._identity_keys:
                return self.resolve_type(self._identity_keys[candidate])
            matches = self._primary.get(candidate, {})
            if len(matches) > 1:
                raise ValueError(catalog_text(D.Error.E00731__AMBIGUOUS_TYPE_REFERENCE, 'Canonical model resolver', candidate, str(list(matches))))
            if matches:
                return next(iter(matches.values()))
            if self.dependencies is not None:
                result = self.dependencies.resolve(candidate)
                if result is not None:
                    return result
        return None

    def resolve_structure(self, structure):
        """Follow symbolic type references to their underlying structure."""
        seen = set()
        while isinstance(structure, TypeNode):
            identity = structure.target_identity or (structure.identity if structure.structure is None else None)
            if identity:
                target = self.resolve(identity, structure)
                if target is None:
                    raise ValueError(catalog_text(D.Error.E00702__UNRESOLVED_REFERENCE_SUPPLY_ITS_DECLARED_TYPE_OR_A_SUPPORTED, structure.identity, identity))
                if target.identity in seen:
                    raise ValueError(catalog_text(D.Error.E00707__CYCLIC_TYPE_INHERITANCE, target.identity))
                seen.add(target.identity)
                structure = target
            else:
                structure = structure.structure
        return structure

    def effective_fields(self, node):
        """Return direct and inherited fields; deduplicate diamond ancestors only."""
        fields, active, visited = [], set(), set()

        def visit(current):
            if not isinstance(current, TypeNode):
                if isinstance(current, ElementList) and current.composition != Composition.CHOICE:
                    fields.extend(child for child in current.children if isinstance(child, Element))
                return
            key = current.identity
            if key in active:
                raise ValueError(catalog_text(D.Error.E00707__CYCLIC_TYPE_INHERITANCE, key))
            if key in visited:
                return
            active.add(key)
            target = current.target_identity or (current.identity if current.structure is None else None)
            if target:
                visit(require(target, current))
            else:
                visit(current.structure)
                for parent in current.inherited_from_types:
                    visit(require(parent, current))
            active.remove(key)
            visited.add(key)

        def require(identity, owner):
            result = self.resolve(identity, owner)
            if result is None:
                raise ValueError(catalog_text(D.Error.E00702__UNRESOLVED_REFERENCE_SUPPLY_ITS_DECLARED_TYPE_OR_A_SUPPORTED, owner.identity, identity))
            return result

        # A reference can carry the same identity as its declaration.
        if isinstance(node, TypeNode) and node.structure is None:
            node = require(node.target_identity or node.identity, node)
        visit(node)
        return tuple(fields)
