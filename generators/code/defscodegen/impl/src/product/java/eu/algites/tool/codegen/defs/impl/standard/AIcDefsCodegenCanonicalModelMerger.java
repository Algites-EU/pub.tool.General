package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.defs.impl.standard.model.*;
import eu.algites.tool.codegen.defs.model.*;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalSourceBindings;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElement;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElementList;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalEnum;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalCollectionNode;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalMap;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalResolutionTerminalTypeNode;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalType;
import eu.algites.tool.codegen.defs.impl.standard.model.AIiDefsCanonicalStructure;
import eu.algites.tool.codegen.defs.model.AIngTypeOrigin_1;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.*;
import java.net.URI;
import static eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.*;

/**
 * Combines logically equivalent declarations from XMLDEFS, JSONDEFS, and YAMLDEFS
 * while preserving every source location, including multiple bindings for one
 * technology. The first representation establishes the canonical type names,
 * source ordering, and synthetic type identities. Conflicting structures fail
 * with a path-qualified diagnostic rather than overwriting previously loaded data.
 */
public final class AIcDefsCodegenCanonicalModelMerger {
    /** Utility-only class; it does not hold mutable merge state. */
    private AIcDefsCodegenCanonicalModelMerger() { }

    /**
     * Accumulates canonical declarations with identical logical type identifiers.
     * Reference linking must happen <em>after</em> this merge, because each input
     * representation may have a different source resource for its local pointers.
     *
     * @param declarations source declarations, in stable input order
     * @return immutable ordered merged declarations with all source bindings retained
     * @throws NullPointerException for null input/declarations
     * @throws IllegalArgumentException if two declarations for an identity disagree
     */
    public static List<AIcDefsCanonicalType> merge(List<AIcDefsCanonicalType> declarations) {
        return merge(declarations, Set.of());
    }

    private static List<AIcDefsCanonicalType> merge(List<AIcDefsCanonicalType> declarations, Set<String> aStructuredIds) {
        Objects.requireNonNull(declarations, "declarations");
        Map<String, AIcDefsCanonicalType> output = new LinkedHashMap<>();
        for (AIcDefsCanonicalType type : declarations) {
            Objects.requireNonNull(type, "declaration");
            if (!type.targetIdentity().isEmpty()) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00512__SOURCE_DECLARATIONS_MUST_NOT_ALREADY_BE_REFERENCE_LINKED));
            }
            AIcDefsCanonicalType previous = output.get(type.identity());
            if (previous == null) {
                output.put(type.identity(), type);
            } else {
                try {
                    output.put(type.identity(),
                            (AIcDefsCanonicalType) combine(previous, type, type.identity(), aStructuredIds));
                } catch (IllegalArgumentException exception) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00167__SOURCES, String.valueOf(exception.getMessage()), String.valueOf(provenance(previous)), String.valueOf(provenance(type))), exception);
                }
            }
        }
        return List.copyOf(output.values());
    }

    /**
     * Lists original document locations for one canonical root declaration.
     * @param root schema-generated canonical type carrying source bindings
     * @return semicolon-separated source resource and pointer references
     */
    private static String provenance(AIcDefsCanonicalType root) {
        return root.sourceBindings().values().stream().flatMap(List::stream)
                .map(binding -> binding.sourceResource() + binding.sourcePointer())
                .distinct().collect(java.util.stream.Collectors.joining(", "));
    }

    /**
     * Merges one pair of matching nodes while preserving their original binding sets.
     *
     * @param a existing canonical node
     * @param b equivalent input representation
     * @param path hierarchical diagnostic path of this node
     * @return merged immutable canonical node
     * @throws IllegalArgumentException on a structural or semantic disagreement
     */
    private static boolean embeddedGroup(AIcDefsCanonicalType type) {
        return type.sourceBindings().values().stream().flatMap(List::stream)
                .anyMatch(binding -> binding.representationKind().equals("embedded_group"));
    }

    private static Set<String> referenceScopes(AIcDefsCanonicalType aType) {
        return aType.sourceBindings().values().stream().flatMap(List::stream)
                .map(b -> Objects.toString(b.schemaId(),b.sourceResource())).collect(java.util.stream.Collectors.toSet());
    }

    private static boolean globalElement(AIcDefsCanonicalType aType) {
        return aType.sourceBindings().values().stream().flatMap(List::stream)
                .anyMatch(b -> b.representationKind().equals("xs:element"));
    }

    private static AIiDefsCanonicalStructure combine(AIiDefsCanonicalStructure a,
            AIiDefsCanonicalStructure b, String path, Set<String> aStructuredIds) {
        if (a.getClass() != b.getClass()) {
            throw conflict(path, "structural kinds differ: " + a.kind() + " / " + b.kind());
        }
        if (a instanceof AIcDefsCanonicalType left && b instanceof AIcDefsCanonicalType right) {
            boolean locStructured = aStructuredIds.contains(left.identity()) || aStructuredIds.contains(right.identity());
            if (locStructured && !left.identity().equals(right.identity()))
                throw conflict(path, "TYPE identities differ: " + left.identity() + " / " + right.identity());
            if (!aStructuredIds.isEmpty() && !locStructured && left.resolutionState()==AIngResolutionState_1.REFERENCE
                    && right.resolutionState()==AIngResolutionState_1.REFERENCE && left.identity().startsWith("#")
                    && !referenceScopes(left).equals(referenceScopes(right)))
                throw conflict(path,"unresolved fragment references belong to different schema resources");
            if (locStructured && left.resolutionState()==AIngResolutionState_1.REFERENCE
                    && right.resolutionState()==AIngResolutionState_1.REFERENCE)
                return new AIcDefsCanonicalType(left.identity(),left.name(),left.origin(),left.pathSegments(),
                        List.of(),null,left.resolutionState(),AIcDefsCanonicalSourceBindings.merge(left.sourceBindings(),right.sourceBindings()),
                        "",left.schemaVersion(),left.description(),left.inheritNongeneratedBusinessParentInterface());
            var locParents = left.inheritedFromTypes();
            if (!locParents.equals(right.inheritedFromTypes())) {
                if (locParents.isEmpty() && !left.sourceBindings().containsKey(AIngSourceInputKind_1.XMLDEFS) && globalElement(right))
                    locParents = right.inheritedFromTypes();
                else if (!(right.inheritedFromTypes().isEmpty() && !right.sourceBindings().containsKey(AIngSourceInputKind_1.XMLDEFS) && globalElement(left)))
                    throw conflict(path, "TYPE ancestry differs");
            }
            if (left.origin() != right.origin() || !left.name().equals(right.name())
                    || (!locStructured && !left.pathSegments().equals(right.pathSegments()))
                    || left.inheritNongeneratedBusinessParentInterface() != right.inheritNongeneratedBusinessParentInterface()
                    || left.resolutionState() != right.resolutionState()
                    || !left.targetIdentity().equals(right.targetIdentity())
                    || !left.identity().equals(right.identity())
                        && left.origin() != AIngTypeOrigin_1.SYNTHETIC
                        && !(embeddedGroup(left) && embeddedGroup(right))
                    || (left.structure() == null) != (right.structure() == null)
                    || (!left.schemaVersion().isEmpty() && !right.schemaVersion().isEmpty()
                            && !left.schemaVersion().equals(right.schemaVersion()))
                    || (!left.description().isEmpty() && !right.description().isEmpty()
                            && !left.description().equals(right.description()))
) {
                throw conflict(path, "TYPE identities, origin, naming, ancestry or state differ");
            }
            var nested = left.structure() == null ? null
                    : combine(left.structure(), right.structure(), path + "/structure", aStructuredIds);
            return new AIcDefsCanonicalType(left.identity(), left.name(), left.origin(),
                    left.pathSegments(), locParents, nested,
                    left.resolutionState(), AIcDefsCanonicalSourceBindings.merge(
                            left.sourceBindings(), right.sourceBindings()), left.targetIdentity(),
                    left.schemaVersion().isEmpty() ? right.schemaVersion() : left.schemaVersion(),
                    left.description().isEmpty() ? right.description() : left.description(), left.inheritNongeneratedBusinessParentInterface());
        }
        if (a instanceof AIcDefsCanonicalElementList left && b instanceof AIcDefsCanonicalElementList right) {
            if (left.composition() != right.composition() || left.children().size() != right.children().size()
                    || left.minItemCount() != right.minItemCount() || left.maxItemCount() != right.maxItemCount()
                    || left.minProperties() != right.minProperties() || left.maxProperties() != right.maxProperties()) {
                throw conflict(path, "group composition or child count differs");
            }
            List<AIiDefsCanonicalStructure> children = new ArrayList<>();
            for (int index = 0; index < left.children().size(); index++) {
                children.add(combine(left.children().get(index), right.children().get(index),
                        path + "/children/" + index, aStructuredIds));
            }
            return new AIcDefsCanonicalElementList(left.composition(), children, left.minItemCount(), left.maxItemCount(), left.minProperties(), left.maxProperties());
        }
        if (a instanceof AIcDefsCanonicalElement left && b instanceof AIcDefsCanonicalElement right) {
            if (!left.name().equals(right.name()) || (left.elementKind() != right.elementKind() && !java.util.Collections.disjoint(left.sourceBindings().keySet(), right.sourceBindings().keySet()))
                    || !left.keyDefinitions().equals(right.keyDefinitions())
                    || left.minItemCount() != right.minItemCount() || left.maxItemCount() != right.maxItemCount()
                    || (left.xmlWire() != null && right.xmlWire() != null
                            && !left.xmlWire().equals(right.xmlWire()))
                    || (!left.description().isEmpty() && !right.description().isEmpty()
                            && !left.description().equals(right.description()))) {
                throw conflict(path, "field name, XML QName or key declarations differ");
            }
            return new AIcDefsCanonicalElement(left.name(),
                    combine(left.structure(), right.structure(), path + "/" + left.name(), aStructuredIds),
                    left.keyDefinitions(), AIcDefsCanonicalSourceBindings.merge(
                            left.sourceBindings(), right.sourceBindings()),
                    left.minItemCount(), left.maxItemCount(),
                    left.description().isEmpty() ? right.description() : left.description(),
                    left.xmlWire() == null ? right.xmlWire() : left.xmlWire(),
                    left.defaultKind().isEmpty() ? right.defaultKind() : left.defaultKind(),
                    left.defaultKind().isEmpty() ? right.defaultValue() : left.defaultValue(),
                    left.isEmptyAllowed() || right.isEmptyAllowed(), left.elementKind() == right.elementKind() ? left.elementKind() : eu.algites.tool.codegen.defs.model.AIngElementKind_1.REFERENCED, left.isNullAllowed() || right.isNullAllowed());
        }
        if (a instanceof AIcDefsCanonicalCollectionNode left && b instanceof AIcDefsCanonicalCollectionNode right) {
            if (!left.name().equals(right.name()) || left.minItemCount() != right.minItemCount()
                    || left.maxItemCount() != right.maxItemCount() || left.uniqueItems() != right.uniqueItems() || !left.keyDefinitions().equals(right.keyDefinitions())
                    || (left.xmlWire() != null && right.xmlWire() != null
                            && !left.xmlWire().equals(right.xmlWire())))
                throw conflict(path, "list names, XML QName, key definitions or occurrence bounds differ");
            return new AIcDefsCanonicalCollectionNode(left.name(),
                    combine(left.item(), right.item(), path + "/items", aStructuredIds), left.minItemCount(), left.maxItemCount(),
                    left.keyDefinitions(), left.xmlWire() == null ? right.xmlWire() : left.xmlWire(), left.uniqueItems());
        }
        if (a instanceof AIcDefsCanonicalMap left && b instanceof AIcDefsCanonicalMap right) {
            if (!left.name().equals(right.name()) || left.mapKind() != right.mapKind()) {
                throw conflict(path, "map name or kind differs");
            }
            return new AIcDefsCanonicalMap(left.name(), left.mapKind(),
                    combine(left.keyType(), right.keyType(), path + "/keys", aStructuredIds),
                    combine(left.valueType(), right.valueType(), path + "/values", aStructuredIds),
                    AIcDefsCanonicalSourceBindings.merge(left.sourceBindings(), right.sourceBindings()));
        }
        if (a instanceof AIcDefsCanonicalResolutionTerminalTypeNode || a instanceof AIcDefsCanonicalEnum) {
            if (!a.equals(b)) throw conflict(path, "scalar kind, format or enumeration values differ");
            return a;
        }
        throw conflict(path, "unrecognized canonical structure: " + a.getClass().getName());
    }

    /**
     * Formats a precise semantic merge conflict with its canonical path.
     *
     * @param path path to the incompatible node
     * @param description reason that the node is incompatible
     * @return exception to be thrown by the merging caller
     */
    private static IllegalArgumentException conflict(String path, String description) {
        return new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00165__CONFLICTING_CANONICAL_DEFINITIONS_AT, String.valueOf(path), String.valueOf(description)));
    }

    public record StructuredMerge(List<AIcDefsCanonicalType> types, Map<String,TypeKey> keys) {}
    private record ScopedAlias(String resource, String alias) {}

    /** Representation-local keys are computed before merging; handles are only ABI bridges. */
    public static StructuredMerge mergeStructured(List<AIcDefsCanonicalType> aRoots,
            Map<String,SchemaKey> aSchemas, Map<String,String> aLegacyNames, Map<String,String> aDocumentAliases) {
        var locPerRoot = aRoots.stream().map(root -> declarationKeys(List.of(root), aSchemas)).toList();
        if (locPerRoot.stream().allMatch(Map::isEmpty)) {
            var locMerged = merge(aRoots);
            return new StructuredMerge(locMerged, declarationKeys(locMerged, aSchemas,
                    aLegacyNames != null, aLegacyNames == null ? Map.of() : aLegacyNames));
        }
        Map<Object,Set<String>> locGroups = new LinkedHashMap<>();
        Map<String,Set<Object>> locOwners = new LinkedHashMap<>();
        for (int i=0; i<aRoots.size(); i++) {
            var locIds = locPerRoot.get(i);
            for (var alias : declarations(List.of(aRoots.get(i))).keySet()) {
                Object key = locIds.containsKey(alias) ? locIds.get(alias) : alias;
                locGroups.computeIfAbsent(key, k -> new LinkedHashSet<>()).add(alias);
                locOwners.computeIfAbsent(alias, k -> new LinkedHashSet<>()).add(key);
            }
        }
        Map<Object,String> locHandles = new LinkedHashMap<>();
        Set<String> locUsed = new HashSet<>(locOwners.keySet());
        Map<String,TypeKey> locKeys = new LinkedHashMap<>();
        for (var entry : locGroups.entrySet()) {
            String handle = entry.getValue().stream().filter(a -> locOwners.get(a).size()==1)
                    .sorted().findFirst().orElse(null);
            if (handle == null) {
                Object key = entry.getKey();
                Object token = key instanceof TypeKey t ? Arrays.asList(t.schemaIdentity().schemaPathPrefix(),
                        t.schemaIdentity().schemaPathComponents(),t.schemaIdentity().schemaName(),t.schemaIdentity().schemaVersion(),
                        t.typePathComponents(),t.typeName()) : key;
                handle = "canonical:" + AIcDefsCodegenSemanticIdentity.hash(AIcDefsCodegenSemanticIdentity.json(token));
                while (locUsed.contains(handle)) handle += ":";
            }
            locUsed.add(handle);
            locHandles.put(entry.getKey(), handle);
            if (entry.getKey() instanceof TypeKey key) locKeys.put(handle, key);
        }
        Map<ScopedAlias,Set<String>> locLocal = new LinkedHashMap<>();
        Map<String,Set<String>> locGlobal = new LinkedHashMap<>();
        for (int i=0; i<aRoots.size(); i++) {
            var locIds = locPerRoot.get(i);
            for (var entry : declarations(List.of(aRoots.get(i))).entrySet()) {
                var node = entry.getValue();
                String alias = entry.getKey();
                String handle = locHandles.get(locIds.containsKey(alias) ? locIds.get(alias) : alias);
                for (var bindings : node.sourceBindings().values()) for (var binding : bindings) {
                    String resource = binding.sourceResource();
                    var tokens = new LinkedHashSet<>(binding.referenceIdentities());
                    tokens.add(alias);
                    tokens.add(AIcDefsCodegenSemanticIdentity.logicalIdentity(alias));
                    tokens.add(node.name());
                    if (binding.sourcePointer().startsWith("#")) {
                        tokens.add(binding.sourcePointer());
                        tokens.add(resource + binding.sourcePointer());
                        if (binding.schemaId() != null)
                            tokens.add(binding.schemaId().replaceFirst("#$", "") +
                                    (binding.sourcePointer().equals("#") ? "" : binding.sourcePointer()));
                        if (binding.sourcePointer().equals("#")) tokens.add(resource);
                    }
                    for (String token : tokens) register(locLocal, locGlobal, resource, token, handle);
                }
            }
        }
        aDocumentAliases.forEach((resource, pointer) -> {
            for (var handle : locLocal.getOrDefault(new ScopedAlias(resource, pointer), Set.of()))
                register(locLocal, locGlobal, resource, resource, handle);
        });
        var locNormalized = new ArrayList<AIcDefsCanonicalType>();
        for (int i=0; i<aRoots.size(); i++) {
            var locIds = locPerRoot.get(i);
            locNormalized.add((AIcDefsCanonicalType)AIcDefsCodegenSemanticIdentity.rewrite(aRoots.get(i), node -> {
                if (node.resolutionState() == AIngResolutionState_1.REFERENCE) {
                    String target = resolve(node.identity(), node, locLocal, locGlobal);
                    var key = locKeys.get(target);
                    return new AIcDefsCanonicalType(target, key == null ? node.name() : key.typeName(), node.origin(),
                            node.pathSegments(), List.of(), null, node.resolutionState(), node.sourceBindings(), "",
                            key == null ? node.schemaVersion() : Objects.toString(key.schemaIdentity().schemaVersion(), ""),
                            node.description(), node.inheritNongeneratedBusinessParentInterface());
                }
                String handle = locHandles.get(locIds.containsKey(node.identity()) ? locIds.get(node.identity()) : node.identity());
                var key = locKeys.get(handle);
                var parents = node.inheritedFromTypes().stream().map(t -> resolve(t,node,locLocal,locGlobal)).toList();
                var bindings = new LinkedHashMap<AIngSourceInputKind_1,List<AIcDefsCanonicalSourceBinding>>();
                node.sourceBindings().forEach((kind, values) -> bindings.put(kind, values.stream().map(b -> {
                    if (key == null) return b;
                    var aliases = new LinkedHashSet<>(b.referenceIdentities());
                    aliases.add(node.identity());
                    String logical = AIcDefsCodegenSemanticIdentity.logicalIdentity(node.identity());
                    aliases.remove(logical);
                    aliases.add(logical);
                    return new AIcDefsCanonicalSourceBinding(b.sourceResource(), b.sourcePointer(), b.representationKind(),
                            List.copyOf(aliases), b.schemaId());
                }).toList()));
                return new AIcDefsCanonicalType(handle, key == null ? node.name() : key.typeName(), node.origin(),
                        node.pathSegments(), parents, node.structure(), node.resolutionState(), bindings, node.targetIdentity(),
                        key == null ? node.schemaVersion() : Objects.toString(key.schemaIdentity().schemaVersion(), ""),
                        node.description(), node.inheritNongeneratedBusinessParentInterface());
            }));
        }
        var locMerged = merge(locNormalized, locKeys.keySet());
        if (aLegacyNames != null) for (var root : locMerged)
            if (!locKeys.containsKey(root.identity()))
                locKeys.putAll(declarationKeys(List.of(root), Map.of(), true, aLegacyNames));
        new AIcDefsCodegenCanonicalIdentityIndex(locMerged, locKeys);
        return new StructuredMerge(locMerged, Map.copyOf(locKeys));
    }

    private static void register(Map<ScopedAlias,Set<String>> aLocal, Map<String,Set<String>> aGlobal,
            String aResource, String aToken, String aHandle) {
        aLocal.computeIfAbsent(new ScopedAlias(aResource,aToken), k -> new LinkedHashSet<>()).add(aHandle);
        if (!aToken.startsWith("#")) aGlobal.computeIfAbsent(aToken, k -> new LinkedHashSet<>()).add(aHandle);
    }

    private static String qualified(String aBase, String aToken) {
        try { return URI.create(aBase).resolve(aToken).toString(); }
        catch (IllegalArgumentException ex) { return aToken; }
    }

    private static String resolve(String aToken, AIcDefsCanonicalType aNode,
            Map<ScopedAlias,Set<String>> aLocal, Map<String,Set<String>> aGlobal) {
        for (var entry : aNode.sourceBindings().entrySet()) for (var binding : entry.getValue()) {
            String resource = binding.sourceResource();
            var names = new ArrayList<String>();
            if (entry.getKey() == AIngSourceInputKind_1.XMLDEFS) {
                String role = binding.representationKind().equals("xs:group/@ref") ? "group" : "type";
                names.add(aToken.startsWith("xml:") ? aToken : "xml:" + role + ":" + aToken);
            }
            names.add(aToken);
            for (var name : names) {
                var targets = aLocal.get(new ScopedAlias(resource,name));
                if (targets != null) return unique(resource,aToken,targets);
            }
            names.add(0, qualified(Objects.toString(binding.schemaId(),resource),aToken));
            names.add(0, qualified(resource,aToken));
            for (var name : names) {
                var targets = aGlobal.get(name);
                if (targets != null) return unique(resource,aToken,targets);
            }
        }
        return aToken;
    }

    private static String unique(String aResource, String aToken, Set<String> aTargets) {
        if (aTargets.size()!=1) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                AIsDefsCodegenDiagnosticIds.Error.E00731__AMBIGUOUS_TYPE_REFERENCE,aResource,aToken,aTargets.toString()));
        return aTargets.iterator().next();
    }
}
