package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;
import eu.algites.tool.codegen.defs.impl.standard.model.*;
import eu.algites.tool.codegen.defs.model.AIngComposition_1;
import java.net.URI;
import java.util.*;

/** Read-only navigation across primary and dependency canonical declarations. */
public final class AIcDefsCodegenCanonicalModelResolver {
    private final Map<String,Map<Object,AIcDefsCanonicalType>> primary = new LinkedHashMap<>();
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
            for (var bindings : node.sourceBindings().values()) for (var binding : bindings) {
                aliases.addAll(binding.referenceIdentities());
                aliases.add(binding.sourceResource() + binding.sourcePointer());
            }
            var locKey = identityKeys.get(node.identity());
            for (var alias : aliases) primary.computeIfAbsent(alias, k -> new LinkedHashMap<>()).put(locKey == null ? node.identity() : locKey, node);
        }
    }

    public AIcDefsCodegenCanonicalIdentityIndex.TypeKey identityKey(String aAlias) { return identityKeys.get(aAlias); }

    /** Canonical lookup; a specified prefix must not conflict. */
    public Optional<AIcDefsCanonicalType> resolveType(AIcDefsCodegenCanonicalIdentityIndex.TypeKey aIdentity) {
        var locPrimary = identityIndex.resolveType(aIdentity);
        var locDependency = dependencies == null ? Optional.<AIcDefsCanonicalType>empty() : dependencies.resolveType(aIdentity);
        if (locPrimary.isPresent() && locDependency.isPresent())
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                    AIsDefsCodegenDiagnosticIds.Error.E00731__AMBIGUOUS_TYPE_REFERENCE, "Canonical type identity",
                    aIdentity.toString(), List.of(locPrimary.get().identity(), locDependency.get().identity()).toString()));
        return locPrimary.isPresent() ? locPrimary : locDependency;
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

    private AIcDefsCanonicalType require(String aIdentity, AIcDefsCanonicalType aOwner,
            AIcDefsCodegenCanonicalIdentityIndex.TypeKey aKey) {
        return (aKey == null ? resolve(aIdentity, aOwner) : resolveType(aKey)).orElseThrow(() -> new IllegalArgumentException(AIsCatalogDiagnostics.text(
                AIsDefsCodegenDiagnosticIds.Error.E00702__UNRESOLVED_REFERENCE_SUPPLY_ITS_DECLARED_TYPE_OR_A_SUPPORTED, aOwner.identity(), aIdentity)));
    }

    private Object visitKey(AIcDefsCanonicalType aType) {
        var locKey = aType.canonicalIdentity();
        if (locKey == null) locKey = identityKey(aType.identity());
        if (locKey == null && dependencies != null) locKey = dependencies.identityKey(aType.identity());
        return locKey == null ? aType.identity() : locKey;
    }

    /** Follow symbolic type references to their underlying structure. */
    public AIiDefsCanonicalStructure resolveStructure(AIiDefsCanonicalStructure node) {
        Set<Object> seen = new HashSet<>();
        while (node instanceof AIcDefsCanonicalType type) {
            String identity = type.targetIdentity();
            if (identity.isEmpty() && type.structure() == null) identity = type.identity();
            if (!identity.isEmpty()) {
                var target = require(identity, type, type.canonicalTargetIdentity());
                if (!seen.add(visitKey(target))) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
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
            node = require(type.targetIdentity().isEmpty() ? type.identity() : type.targetIdentity(), type, type.canonicalTargetIdentity());
        visit(node, fields, new HashSet<>(), new HashSet<>());
        return List.copyOf(fields);
    }

    private void visit(AIiDefsCanonicalStructure node, List<AIcDefsCanonicalElement> fields,
            Set<Object> active, Set<Object> visited) {
        if (node instanceof AIcDefsCanonicalType type) {
            Object key = visitKey(type);
            if (active.contains(key)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                    AIsDefsCodegenDiagnosticIds.Error.E00707__CYCLIC_TYPE_INHERITANCE, key.toString()));
            if (!visited.add(key)) return;
            active.add(key);
            if (type.structure() == null) visit(require(type.targetIdentity().isEmpty() ? type.identity() : type.targetIdentity(), type, type.canonicalTargetIdentity()), fields, active, visited);
            else {
                visit(type.structure(), fields, active, visited);
                for (int locIndex = 0; locIndex < type.inheritedFromTypes().size(); locIndex++) {
                    var locParents = type.canonicalParentIdentities();
                    var locKey = locIndex < locParents.size() ? locParents.get(locIndex) : null;
                    visit(require(type.inheritedFromTypes().get(locIndex), type, locKey), fields, active, visited);
                }
            }
            active.remove(key);
        } else if (node instanceof AIcDefsCanonicalElementList group && group.composition() != AIngComposition_1.CHOICE) {
            for (var child : group.children()) if (child instanceof AIcDefsCanonicalElement element) fields.add(element);
        }
    }
}
