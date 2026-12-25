package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.defs.impl.standard.model.*;
import eu.algites.tool.codegen.defs.model.*;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalStructureNormalizer;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElement;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElementList;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalCollectionNode;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalMap;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalSourceBinding;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalType;
import eu.algites.tool.codegen.defs.impl.standard.model.AIiDefsCanonicalStructure;
import eu.algites.tool.codegen.defs.model.AIngResolutionState_1;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Resolves symbolic canonical TYPE references after all source declarations have been
 * collected. References to self-recursive or mutually recursive types become symbolic
 * {@code targetIdentity} links, rather than cyclic object graphs. Both JSONDEFS/YAMLDEFS
 * local pointers and named XMLDEFS types are supported; unresolved or ambiguous edges
 * are reported with source locations and never silently become {@code ANY}.
 *
 * <p>All seven canonical kinds and their source bindings remain intact. Structural
 * normalization is deliberately performed only <em>after</em> linking and after the
 * supplied schema-validation callback has accepted the unnormalized representation.
 */
public final class AIcDefsCodegenCanonicalModelLinker {
    /** Stateless utility; not instantiable. */
    private AIcDefsCodegenCanonicalModelLinker() { }

    /**
     * Links and structurally checks a complete set of declarations, then normalizes it.
     * The schema-validation overload should be preferred by production callers.
     *
     * @param declarations all source declarations, in deterministic output order
     * @return immutable linked, normalized declarations, preserving their order
     * @throws NullPointerException when declarations or a declaration is null
     * @throws IllegalArgumentException for duplicate declarations, invalid roots,
     *         ambiguous references, unresolved symbols, or cyclic inheritance
     */
    public static List<AIcDefsCanonicalType> link(List<AIcDefsCanonicalType> declarations) {
        return link(declarations, ignored -> { });
    }

    /**
     * Links references, validates the <em>unnormalized</em> contract, then normalizes.
     * The callback can use the published generated canonical-model schema to check
     * structural and semantic constraints before any normalization discards grouping.
     *
     * @param declarations complete input declarations in their source order
     * @param validateUnnormalizedContract callback accepting the exact schema payload;
     *        callback exceptions abort linking and no normalized output is returned
     * @return linked and normalized immutable canonical definitions
     * @throws NullPointerException if an input or callback is null
     * @throws IllegalArgumentException for a malformed canonical graph
     */
    public static List<AIcDefsCanonicalType> link(List<AIcDefsCanonicalType> declarations,
            Consumer<Map<String, Object>> validateUnnormalizedContract) {
        return link(declarations, validateUnnormalizedContract, Set.of());
    }

    /**
     * Link canonical declarations with precisely declared external parent identities.
     * Reference-only parents remain external: no source TYPE is fabricated or emitted.
     * @param declarations current generator input declarations
     * @param validateUnnormalizedContract required canonical-model validator
     * @param externalParentIds verified, preexisting parent TYPE identities
     * @return normalized graph with external parent references preserved
     * @throws IllegalArgumentException on malformed or unresolved links
     * @throws NullPointerException on null input
     */
    public static List<AIcDefsCanonicalType> link(List<AIcDefsCanonicalType> declarations,
            Consumer<Map<String, Object>> validateUnnormalizedContract,
            Set<String> externalParentIds) {
        return link(declarations, validateUnnormalizedContract, externalParentIds, Map.of());
    }

    /**
     * Links source TYPEs using both their logical identities and declared schema URLs.
     *
     * @param declarations complete input declarations
     * @param validateUnnormalizedContract mandatory schema validator callback
     * @param externalParentIds verified external parent identities
     * @param documentUris mapping from source resource path to its original `$id` URI
     * @return linked and normalized canonical types
     * @throws IllegalArgumentException on invalid or ambiguous source references
     * @throws NullPointerException on missing inputs
     */
    public static List<AIcDefsCanonicalType> link(List<AIcDefsCanonicalType> declarations,
            Consumer<Map<String, Object>> validateUnnormalizedContract,
            Set<String> externalParentIds, Map<String, String> documentUris) {
        return link(declarations, validateUnnormalizedContract, externalParentIds, documentUris, Map.of());
    }

    /** Link root document aliases to their existing named declarations without emitting duplicate types. */
    public static List<AIcDefsCanonicalType> link(List<AIcDefsCanonicalType> declarations,
            Consumer<Map<String, Object>> validateUnnormalizedContract,
            Set<String> externalParentIds, Map<String, String> documentUris,
            Map<String, String> documentAliases) {
        return link(declarations, validateUnnormalizedContract, externalParentIds, documentUris, documentAliases, Map.of());
    }

    public static List<AIcDefsCanonicalType> link(List<AIcDefsCanonicalType> declarations,
            Consumer<Map<String, Object>> validateUnnormalizedContract,
            Set<String> externalParentIds, Map<String, String> documentUris,
            Map<String, String> documentAliases, Map<String,AIcDefsCodegenCanonicalIdentityIndex.TypeKey> aIdentityKeys) {
        return link(declarations, validateUnnormalizedContract, externalParentIds, documentUris, documentAliases,
                aIdentityKeys, null);
    }

    static List<AIcDefsCanonicalType> link(List<AIcDefsCanonicalType> declarations,
            Consumer<Map<String, Object>> validateUnnormalizedContract,
            Set<String> externalParentIds, Map<String, String> documentUris,
            Map<String, String> documentAliases, Map<String,AIcDefsCodegenCanonicalIdentityIndex.TypeKey> aIdentityKeys,
            java.util.function.Function<String,AIcDefsCodegenCanonicalIdentityIndex.TypeKey> aExternalIdentityResolver) {
        Objects.requireNonNull(documentUris, "documentUris");
        Objects.requireNonNull(declarations, "declarations");
        Objects.requireNonNull(validateUnnormalizedContract, "validateUnnormalizedContract");
        Objects.requireNonNull(externalParentIds, "externalParentIds");
        Map<String, AIcDefsCanonicalType> types = new LinkedHashMap<>();
        Map<String, Set<String>> aliases = new LinkedHashMap<>();
        List<String> errors = new ArrayList<>();
        Map<String, Set<String>> locExplicitAliases = new LinkedHashMap<>();
        for (AIcDefsCanonicalType type : declarations) {
            Objects.requireNonNull(type, "declaration");
            if (type.resolutionState() != AIngResolutionState_1.RESOLVED
                    || type.structure() == null || !type.targetIdentity().isEmpty()) {
                errors.add(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00703__INVALID_TOP_LEVEL_TYPE_DECLARATION, String.valueOf(type.identity())));
                continue;
            }
            if (types.putIfAbsent(type.identity(), type) != null) {
                errors.add(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00704__DUPLICATE_CANONICAL_TYPE_DECLARATION, String.valueOf(type.identity())));
                continue;
            }
            alias(aliases, type.identity(), type.identity());
            alias(aliases, type.name(), type.identity());
            for (var entries : type.sourceBindings().entrySet()) {
                for (AIcDefsCanonicalSourceBinding binding : entries.getValue()) {
                    for (String locIdentity : binding.referenceIdentities()) {
                        alias(locExplicitAliases, locIdentity, type.identity());
                        alias(aliases, binding.sourceResource()+"::"+locIdentity, type.identity());
                    }
                    String resource = binding.sourceResource();
                    alias(aliases, resource + "::" + type.name(), type.identity());
                    if (binding.sourcePointer().startsWith("#")) {
                        alias(aliases, resource + binding.sourcePointer(), type.identity());
                        String declaredUri = documentUris.get(resource);
                        if (declaredUri != null && !declaredUri.isBlank()) {
                            String normalized = declaredUri.endsWith("#")
                                    ? declaredUri.substring(0, declaredUri.length() - 1) : declaredUri;
                            alias(aliases, normalized + ("#".equals(binding.sourcePointer())
                                    ? "" : binding.sourcePointer()), type.identity());
                        }
                        if ("#".equals(binding.sourcePointer())) {
                            alias(aliases, resource, type.identity());
                        }
                    }
                }
            }
        }
        for (var locEntry : locExplicitAliases.entrySet()) {
            if (locEntry.getValue().size() > 1 && !(locEntry.getValue().stream().allMatch(aIdentityKeys::containsKey) && locEntry.getValue().stream().map(t -> aIdentityKeys.get(t).schemaIdentity()).distinct().count() > 1) && !(locEntry.getKey().startsWith("xml:") && !locEntry.getKey().contains("{") && locEntry.getValue().stream().allMatch(t->t.startsWith("local:"))) && !(locEntry.getKey().startsWith("xml:") && locEntry.getValue().stream().map(t->types.get(t).schemaVersion()).distinct().count()==locEntry.getValue().size())) {
                errors.add(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00705__DUPLICATE_SOURCE_REFERENCE_IDENTITY, String.valueOf(locEntry.getKey()), String.valueOf(locEntry.getValue())));
            }
            aliases.computeIfAbsent(locEntry.getKey(), locKey -> new LinkedHashSet<>()).addAll(locEntry.getValue());
        }
        for (var locEntry : documentAliases.entrySet()) {
            String locResource = locEntry.getKey();
            var locTargets = aliases.getOrDefault(locResource + locEntry.getValue(), Set.of());
            if (locTargets.size() != 1) {
                errors.add(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00706__INVALID_ROOT_ALIAS, String.valueOf(locResource), String.valueOf(locEntry.getValue())));
                continue;
            }
            String locIdentity = locTargets.iterator().next();
            alias(aliases, locResource, locIdentity);
            alias(aliases, locResource + "#", locIdentity);
            String locUri = documentUris.get(locResource);
            if (locUri != null && !locUri.isBlank()) alias(aliases, locUri, locIdentity);
        }
        for (String parent : externalParentIds) {
            if (types.containsKey(parent)) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00510__EXTERNAL_PARENT_OVERLAPS_LOCAL_DECLARATION, String.valueOf(parent)));
            }
            alias(aliases, parent, parent);
        }
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00511__CANONICAL_DECLARATIONS_ARE_INVALID, String.valueOf(String.join("\n", errors))));
        }
        List<AIcDefsCanonicalType> linked = new ArrayList<>();
        for (AIcDefsCanonicalType type : declarations) {
            linked.add((AIcDefsCanonicalType) visit(type, types, aliases, errors, externalParentIds, documentUris));
        }
        checkInheritance(linked, errors, aIdentityKeys);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00163__CANONICAL_MODEL_REFERENCE_RESOLUTION_FAILED, String.valueOf(String.join("\n", errors))));
        }
        if (aExternalIdentityResolver != null) {
            var used = new LinkedHashSet<String>();
            linked.forEach(root -> collectReferences(root, used));
            used.retainAll(externalParentIds);
            for (var alias : used) aIdentityKeys.computeIfAbsent(alias, aExternalIdentityResolver);
        }
        validateUnnormalizedContract.accept(AIcDefsCodegenCanonicalContractPayload.emit(linked, aIdentityKeys, externalParentIds));
        return linked.stream().map(node ->
                (AIcDefsCanonicalType) AIcDefsCanonicalStructureNormalizer.normalize(node)).toList();
    }

    static void collectReferences(AIiDefsCanonicalStructure node, Set<String> used) {
        if (node instanceof AIcDefsCanonicalType type) {
            if (!type.targetIdentity().isEmpty()) used.add(type.targetIdentity());
            else { used.addAll(type.inheritedFromTypes()); collectReferences(type.structure(), used); }
        } else if (node instanceof AIcDefsCanonicalElementList group) {
            group.children().forEach(child -> collectReferences(child, used));
        } else if (node instanceof AIcDefsCanonicalElement element) {
            collectReferences(element.structure(), used);
        } else if (node instanceof AIcDefsCanonicalCollectionNode list) {
            collectReferences(list.item(), used);
        } else if (node instanceof AIcDefsCanonicalMap map) {
            collectReferences(map.keyType(), used); collectReferences(map.valueType(), used);
        }
    }

    /**
     * Registers a source alias without replacing another declaration with the same name.
     *
     * @param aliases lookup index of source identities
     * @param key qualified or unqualified reference spelling
     * @param identity canonical declaration identity
     */
    private static void alias(Map<String, Set<String>> aliases, String key, String identity) {
        aliases.computeIfAbsent(key, ignored -> new LinkedHashSet<>()).add(identity);
    }

    /**
     * Resolves one symbolic edge in its source-resource context.
     *
     * @param reference original reference text
     * @param bindings source locations of the referencing node
     * @param aliases previously indexed declaration aliases
     * @param errors mutable diagnostic collection
     * @return resolved canonical target identifier, or the original reference on error
     */
    private static String lookup(String reference,
            Map<?, List<AIcDefsCanonicalSourceBinding>> bindings,
            Map<String, Set<String>> aliases, List<String> errors, Map<String, String> documentUris) {
        String resource = "";
        String location = "(no source location)";
        for (var values : bindings.values()) {
            if (!values.isEmpty()) {
                var binding = values.get(0);
                resource = binding.sourceResource();
                location = resource + binding.sourcePointer();
                break;
            }
        }
        List<String> names = new ArrayList<>();
        var locXmlBindings = bindings.get(AIngSourceInputKind_1.XMLDEFS);
        if (locXmlBindings != null && !locXmlBindings.isEmpty()) {
            String locKind = "xs:group/@ref".equals(locXmlBindings.get(0).representationKind()) ? "group" : "type";
            String locAlias=reference.startsWith("xml:element:")?reference:"xml:"+locKind+":"+reference;
            names.add(resource+"::"+locAlias);
            names.add(locAlias);
        }
        if (reference.startsWith("#") && !resource.isEmpty()) {
            names.add(resource + reference);
            String locBase = documentUris.getOrDefault(resource, resource);
            if (locBase.endsWith("#")) locBase = locBase.substring(0, locBase.length() - 1);
            names.add(locBase + reference);
        } else if (!resource.isEmpty()) {
            names.add(resource + "::" + reference);
            try {
                names.add(URI.create(resource).resolve(reference).toString());
                names.add(URI.create(documentUris.getOrDefault(resource, resource)).resolve(reference).toString());
            } catch (IllegalArgumentException ignored) {
                /* Unqualified XML QName identifiers can still resolve by their local names. */
            }
        }
        names.add(reference);
        for (String name : names) {
            Set<String> matches = aliases.get(name);
            if (matches == null || matches.isEmpty()) continue;
            if (matches.size() != 1) {
                errors.add(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00731__AMBIGUOUS_TYPE_REFERENCE, String.valueOf(location), String.valueOf(reference), String.valueOf(String.join(", ", matches))));
                return reference;
            }
            return matches.iterator().next();
        }
        errors.add(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00732__UNRESOLVED_TYPE_REFERENCE_INCLUDE_THE_DECLARED_TYPE_OR_AN, String.valueOf(location), String.valueOf(reference)));
        return reference;
    }

    /**
     * Walks the finite declaration tree, retaining symbolic edges for recursive types.
     *
     * @param node source node
     * @param declarations canonical declarations indexed by identity
     * @param aliases accepted source reference aliases
     * @param errors accumulated diagnostics with source locations
     * @return graph node containing resolved references
     */
    private static AIiDefsCanonicalStructure visit(AIiDefsCanonicalStructure node,
            Map<String, AIcDefsCanonicalType> declarations, Map<String, Set<String>> aliases,
            List<String> errors, Set<String> externalIds, Map<String, String> documentUris) {
        if (node instanceof AIcDefsCanonicalType type) {
            if (type.resolutionState() == AIngResolutionState_1.UNDEFINED) {
                errors.add(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00708__UNDEFINED_CANONICAL_TYPE, String.valueOf(type.identity())));
                return type;
            }
            if (type.resolutionState() == AIngResolutionState_1.REFERENCE) {
                String id = lookup(type.identity(), type.sourceBindings(), aliases, errors, documentUris);
                AIcDefsCanonicalType target = declarations.get(id);
                if (target == null) {
                    if (!externalIds.contains(id)) return type;
                    return new AIcDefsCanonicalType(id, type.name(), type.origin(),
                            type.pathSegments(), List.of(), null, AIngResolutionState_1.RESOLVED,
                            type.sourceBindings(), id, type.schemaVersion(), type.description(), type.inheritNongeneratedBusinessParentInterface());
                }
                return new AIcDefsCanonicalType(target.identity(), target.name(), target.origin(),
                        type.pathSegments(), List.of(), null, AIngResolutionState_1.RESOLVED,
                        type.sourceBindings(), target.identity(),
                        target.schemaVersion(), target.description());
            }
            if (!type.targetIdentity().isEmpty()) {
                if (!declarations.containsKey(type.targetIdentity()) && !externalIds.contains(type.targetIdentity())) {
                    errors.add(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00733__LINKED_TYPE_REFERS_TO_AN_UNKNOWN_TARGET, String.valueOf(type.identity()), String.valueOf(type.targetIdentity())));
                }
                return type;
            }
            List<String> inherited = new ArrayList<>();
            for (String base : type.inheritedFromTypes()) {
                inherited.add(lookup(base, type.sourceBindings(), aliases, errors, documentUris));
            }
            return new AIcDefsCanonicalType(type.identity(), type.name(), type.origin(),
                    type.pathSegments(), inherited, visit(type.structure(), declarations, aliases, errors, externalIds, documentUris),
                    type.resolutionState(), type.sourceBindings(), "",
                    type.schemaVersion(), type.description(), type.inheritNongeneratedBusinessParentInterface());
        }
        if (node instanceof AIcDefsCanonicalElementList list) {
            return new AIcDefsCanonicalElementList(list.composition(), list.children().stream()
                    .map(child -> visit(child, declarations, aliases, errors, externalIds, documentUris)).toList(),
                    list.minItemCount(), list.maxItemCount(), list.minProperties(), list.maxProperties());
        }
        if (node instanceof AIcDefsCanonicalElement element) {
            return new AIcDefsCanonicalElement(element.name(),
                    visit(element.structure(), declarations, aliases, errors, externalIds, documentUris),
                    element.keyDefinitions(), element.sourceBindings(),
                    element.minItemCount(), element.maxItemCount(), element.description(), element.xmlWire(),
                    element.defaultKind(), element.defaultValue(), element.isEmptyAllowed(),
                    element.elementKind(), element.isNullAllowed());
        }
        if (node instanceof AIcDefsCanonicalCollectionNode list) {
            return new AIcDefsCanonicalCollectionNode(list.name(),
                    visit(list.item(), declarations, aliases, errors, externalIds, documentUris),
                    list.minItemCount(), list.maxItemCount(), list.keyDefinitions(), list.xmlWire(), list.uniqueItems());
        }
        if (node instanceof AIcDefsCanonicalMap map) {
            return new AIcDefsCanonicalMap(map.name(), map.mapKind(),
                    visit(map.keyType(), declarations, aliases, errors, externalIds, documentUris),
                    visit(map.valueType(), declarations, aliases, errors, externalIds, documentUris), map.sourceBindings());
        }
        return node;
    }

    /**
     * Rejects cyclic inherited TYPE graphs while allowing self-recursive fields.
     *
     * @param linked reference-resolved top-level declarations
     * @param errors aggregated reference-resolution diagnostics
     */
    private static Object keyFor(String aAlias, Map<String,AIcDefsCodegenCanonicalIdentityIndex.TypeKey> aKeys) {
        return aKeys.containsKey(aAlias) ? aKeys.get(aAlias) : aAlias;
    }

    private static void checkInheritance(List<AIcDefsCanonicalType> aLinked, List<String> aErrors,
            Map<String,AIcDefsCodegenCanonicalIdentityIndex.TypeKey> aKeys) {
        Map<Object,AIcDefsCanonicalType> locTypes = new HashMap<>();
        for (var locType : aLinked) locTypes.put(keyFor(locType.identity(), aKeys), locType);
        Set<Object> locCompleted = new HashSet<>();
        Set<Object> locActive = new LinkedHashSet<>();
        for (var locType : aLinked)
            checkInheritance(keyFor(locType.identity(), aKeys), locTypes, locActive, locCompleted, aErrors, aKeys);
    }

    private static void checkInheritance(Object aKey, Map<Object,AIcDefsCanonicalType> aTypes,
            Set<Object> aActive, Set<Object> aCompleted, List<String> aErrors,
            Map<String,AIcDefsCodegenCanonicalIdentityIndex.TypeKey> aKeys) {
        if (aCompleted.contains(aKey)) return;
        if (!aActive.add(aKey)) {
            aErrors.add(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00734__CYCLIC_TYPE_INHERITANCE,
                    aActive.toString(), aKey.toString()));
            return;
        }
        var locType = aTypes.get(aKey);
        if (locType != null) {
            for (String locBase : locType.inheritedFromTypes()) {
                Object locKey = keyFor(locBase, aKeys);
                if (aTypes.containsKey(locKey)) checkInheritance(locKey, aTypes, aActive, aCompleted, aErrors, aKeys);
            }
        }
        aActive.remove(aKey);
        aCompleted.add(aKey);
    }
}
