package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;
import eu.algites.tool.codegen.defs.impl.standard.model.*;
import eu.algites.tool.codegen.defs.model.AIngComposition_1;
import java.net.URI;
import java.util.*;

/** Read-only navigation across primary and dependency canonical declarations. */
public final class AIcDefsCodegenCanonicalModelResolver {
    private final Map<String,Map<String,AIcDefsCanonicalType>> primary = new LinkedHashMap<>();
    private final AIcDefsCodegenCanonicalDependencyRegistry dependencies;
    private final AIcDefsCodegenCanonicalIdentityIndex identityIndex;
    private final Map<String,AIcDefsCodegenCanonicalIdentityIndex.TypeKey> identityKeys;

    public AIcDefsCodegenCanonicalModelResolver(List<AIcDefsCanonicalType> types,
            AIcDefsCodegenCanonicalDependencyRegistry dependencies) {
        this(types, dependencies, Map.of());
    }

    public AIcDefsCodegenCanonicalModelResolver(List<AIcDefsCanonicalType> aTypes,
            AIcDefsCodegenCanonicalDependencyRegistry aDependencies,
            Map<String,AIcDefsCodegenCanonicalIdentityIndex.TypeKey> aIdentityKeys) {
        this.dependencies = aDependencies;
        this.identityKeys = Map.copyOf(aIdentityKeys);
        this.identityIndex = new AIcDefsCodegenCanonicalIdentityIndex(aTypes, identityKeys);
        for (var node : aTypes) {
            var aliases = new LinkedHashSet<String>();
            aliases.add(node.identity());
            aliases.add(AIcDefsCodegenSemanticIdentity.logicalIdentity(node.identity()));
            for (var bindings : node.sourceBindings().values()) for (var binding : bindings) {
                aliases.addAll(binding.referenceIdentities());
                aliases.add(binding.sourceResource() + binding.sourcePointer());
            }
            for (var alias : aliases) primary.computeIfAbsent(alias, k -> new LinkedHashMap<>()).put(node.identity(), node);
        }
    }

    public AIcDefsCodegenCanonicalIdentityIndex.TypeKey identityKey(String aAlias) { return identityKeys.get(aAlias); }

    /** Exact canonical lookup; an absent prefix is not a wildcard. */
    public Optional<AIcDefsCanonicalType> resolveType(AIcDefsCodegenCanonicalIdentityIndex.TypeKey aIdentity) {
        var locPrimary = identityIndex.resolveType(aIdentity);
        var locDependency = dependencies == null ? Optional.<AIcDefsCanonicalType>empty() : dependencies.resolveType(aIdentity);
        if (locPrimary.isPresent() && locDependency.isPresent())
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                    AIsDefsCodegenDiagnosticIds.Error.E00731__AMBIGUOUS_TYPE_REFERENCE, "Canonical type identity",
                    aIdentity.toString(), List.of(locPrimary.get().identity(), locDependency.get().identity()).toString()));
        return locPrimary.isPresent() ? locPrimary : locDependency;
    }

    /** Return all candidates, preserving version and every other identity component. */
    public List<AIcDefsCanonicalType> resolveTypesIgnoringSchemaPathPrefix(AIcDefsCodegenCanonicalIdentityIndex.TypeKey aIdentity) {
        var locMatches = new ArrayList<>(identityIndex.resolveTypesIgnoringSchemaPathPrefix(aIdentity));
        if (dependencies != null) locMatches.addAll(dependencies.resolveTypesIgnoringSchemaPathPrefix(aIdentity));
        return List.copyOf(locMatches);
    }

    public Optional<AIcDefsCanonicalType> resolve(String identity, AIcDefsCanonicalType owner) {
        var candidates = new LinkedHashSet<String>();
        if (owner != null) for (var bindings : owner.sourceBindings().values()) for (var binding : bindings) {
            String resource = binding.sourceResource();
            try {
                candidates.add(identity.startsWith("#") ? resource + identity : URI.create(resource).resolve(identity).toString());
            } catch (IllegalArgumentException ignored) { /* QName or non-URI source resource. */ }
        }
        candidates.add(identity);
        for (String candidate : candidates) {
            var locKey = identityKeys.get(candidate);
            if (locKey != null) return resolveType(locKey);
            var matches = primary.getOrDefault(candidate, Map.of());
            if (matches.size() > 1) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                    AIsDefsCodegenDiagnosticIds.Error.E00731__AMBIGUOUS_TYPE_REFERENCE, "Canonical model resolver", candidate, matches.keySet().toString()));
            if (!matches.isEmpty()) return Optional.of(matches.values().iterator().next());
            if (dependencies != null) {
                var result = dependencies.resolve(candidate);
                if (result.isPresent()) return result;
            }
        }
        return Optional.empty();
    }

    private AIcDefsCanonicalType require(String identity, AIcDefsCanonicalType owner) {
        return resolve(identity, owner).orElseThrow(() -> new IllegalArgumentException(AIsCatalogDiagnostics.text(
                AIsDefsCodegenDiagnosticIds.Error.E00702__UNRESOLVED_REFERENCE_SUPPLY_ITS_DECLARED_TYPE_OR_A_SUPPORTED, owner.identity(), identity)));
    }

    /** Follow symbolic type references to their underlying structure. */
    public AIiDefsCanonicalStructure resolveStructure(AIiDefsCanonicalStructure node) {
        Set<String> seen = new HashSet<>();
        while (node instanceof AIcDefsCanonicalType type) {
            String identity = type.targetIdentity();
            if (identity.isEmpty() && type.structure() == null) identity = type.identity();
            if (!identity.isEmpty()) {
                var target = require(identity, type);
                if (!seen.add(target.identity())) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                        AIsDefsCodegenDiagnosticIds.Error.E00707__CYCLIC_TYPE_INHERITANCE, target.identity()));
                node = target;
            } else node = type.structure();
        }
        return node;
    }

    /** Direct and inherited fields, visiting each diamond ancestor once. */
    public List<AIcDefsCanonicalElement> effectiveFields(AIiDefsCanonicalStructure node) {
        var fields = new ArrayList<AIcDefsCanonicalElement>();
        if (node instanceof AIcDefsCanonicalType type && type.structure() == null)
            node = require(type.targetIdentity().isEmpty() ? type.identity() : type.targetIdentity(), type);
        visit(node, fields, new HashSet<>(), new HashSet<>());
        return List.copyOf(fields);
    }

    private void visit(AIiDefsCanonicalStructure node, List<AIcDefsCanonicalElement> fields,
            Set<String> active, Set<String> visited) {
        if (node instanceof AIcDefsCanonicalType type) {
            String key = type.identity();
            if (active.contains(key)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                    AIsDefsCodegenDiagnosticIds.Error.E00707__CYCLIC_TYPE_INHERITANCE, key));
            if (!visited.add(key)) return;
            active.add(key);
            if (type.structure() == null) visit(require(type.targetIdentity().isEmpty() ? key : type.targetIdentity(), type), fields, active, visited);
            else {
                visit(type.structure(), fields, active, visited);
                for (String parent : type.inheritedFromTypes()) visit(require(parent, type), fields, active, visited);
            }
            active.remove(key);
        } else if (node instanceof AIcDefsCanonicalElementList group && group.composition() != AIngComposition_1.CHOICE) {
            for (var child : group.children()) if (child instanceof AIcDefsCanonicalElement element) fields.add(element);
        }
    }
}
