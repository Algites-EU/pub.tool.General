package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.defs.impl.standard.model.*;
import eu.algites.tool.codegen.defs.model.*;
import eu.algites.tool.codegen.defs.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey;

/**
 * Converts the independently parsed canonical graph into the exact field and tagged
 * choice layout of the generated {@code AIigCanonicalModel_1} schema contract.
 * This is a lossless boundary adapter: no source representation is inferred and
 * unresolved symbols are rejected instead of being silently widened to ANY.
 * The result may be validated against the published canonical JSONDEFS schema
 * before being instantiated as the generated DataObject contract.
 */
public final class AIcDefsCodegenCanonicalContractPayload {
    /** Prevents construction of a stateless serializer. */
    private AIcDefsCodegenCanonicalContractPayload() { }

    /**
     * Builds the complete canonical schema payload, checking identity collisions.
     *
     * @param types ordered, validated, reference-linked top-level declarations
     * @return mutable-container-free-by-convention JSON-compatible projection
     * @throws NullPointerException when a declaration or its required element is null
     * @throws IllegalArgumentException for duplicate IDs or unresolved references
     */
    public static Map<String, Object> emit(List<AIcDefsCanonicalType> types) {
        return emit(types, Map.of());
    }

    public static Map<String, Object> emit(List<AIcDefsCanonicalType> aTypes, Map<String,TypeKey> aIdentityKeys) {
        return emit(aTypes, aIdentityKeys, java.util.Set.of());
    }

    public static Map<String,Object> emit(List<AIcDefsCanonicalType> aTypes, Map<String,TypeKey> aIdentityKeys,
            java.util.Set<String> aExternalAliases) {
        var types = aTypes;
        Objects.requireNonNull(types, "types");
        var locKeys = new LinkedHashMap<>(aIdentityKeys);
        locKeys.putAll(AIcDefsCodegenCanonicalIdentityIndex.declarationKeys(
                types.stream().filter(aType -> !locKeys.containsKey(aType.identity())).toList(), Map.of(), true));
        var locDeclarationKeys = new LinkedHashMap<>(locKeys);
        locDeclarationKeys.keySet().retainAll(AIcDefsCodegenCanonicalIdentityIndex.declarations(types).keySet());
        if (new java.util.HashSet<>(locDeclarationKeys.values()).size() != locDeclarationKeys.size())
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00109__DUPLICATE_CANONICAL_TYPE_IDENTITY, locKeys.toString()));
        List<Object> result = new ArrayList<>();
        var identities = new java.util.HashSet<String>();
        for (var type : types) {
            Objects.requireNonNull(type, "type");
            if (!identities.add(type.identity())) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00109__DUPLICATE_CANONICAL_TYPE_IDENTITY, String.valueOf(type.identity())));
            }
            var locPayload = structuredFields(typeFields(type), locKeys, aExternalAliases);
            materialize(type, locKeys, aExternalAliases);
            result.add(locPayload);
        }
        return Map.of("types", List.copyOf(result));
    }

    @SuppressWarnings("unchecked")
    private static void materialize(AIiDefsCanonicalStructure aNode, Map<String,TypeKey> aKeys, java.util.Set<String> aExternalAliases) {
        if (aNode instanceof AIcDefsCanonicalType locType) {
            var locOwner = Map.<String,Object>of("identity",locType.identity(), "source_bindings",bindings(locType.sourceBindings()));
            locType.bindCanonicalReferences(aKeys.get(locType.targetIdentity()),
                    locType.inheritedFromTypes().stream().map(aKeys::get).toList());
            Map<String,Object> locFields = new LinkedHashMap<>();
            locFields.put("inherited_from_types", locType.inheritedFromTypes().stream()
                    .map(aParent -> referenceFields(aParent,locOwner,aKeys,aExternalAliases)).toList());
            if (locType.targetIdentity().isEmpty()) {
                locType.bindCanonicalIdentity(aKeys.get(locType.identity()));
                locFields.put("identity", identityFields(locType.canonicalIdentity()));
                materialize(locType.structure(), aKeys, aExternalAliases);
            } else {
                locFields.put("content", Map.of("reference", referenceFields(locType.targetIdentity(),locOwner,aKeys,aExternalAliases)));
            }
            locType.materializeTypeContract(locFields);
        } else if (aNode instanceof AIcDefsCanonicalElementList locGroup) {
            for (var locChild : locGroup.children()) materialize(locChild, aKeys, aExternalAliases);
        } else if (aNode instanceof AIcDefsCanonicalElement locElement) materialize(locElement.structure(), aKeys, aExternalAliases);
        else if (aNode instanceof AIcDefsCanonicalCollectionNode locCollection) materialize(locCollection.item(), aKeys, aExternalAliases);
        else if (aNode instanceof AIcDefsCanonicalMap locMap) {
            materialize(locMap.keyType(), aKeys, aExternalAliases);
            materialize(locMap.valueType(), aKeys, aExternalAliases);
        }
    }

    private static Map<String,Object> identityFields(TypeKey aKey) {
        var locSchema = aKey.schemaIdentity();
        Map<String,Object> locFields = new LinkedHashMap<>();
        locFields.put("schema_name", locSchema.schemaName());
        locFields.put("schema_path_components", locSchema.schemaPathComponents());
        if (locSchema.schemaPathPrefix() != null) locFields.put("schema_path_prefix", locSchema.schemaPathPrefix());
        if (locSchema.schemaVersion() != null) locFields.put("schema_version", locSchema.schemaVersion());
        return Map.of("schema_identity", locFields, "type_path_components", aKey.typePathComponents(),
                "type_name", aKey.typeName());
    }

    private static Map<String,Object> referenceFields(String aAlias, Map<String,Object> aOwner, Map<String,TypeKey> aKeys, java.util.Set<String> aExternalAliases) {
        var locKey = aKeys.get(aAlias);
        if (locKey != null) return Map.of("type_identity", identityFields(locKey));
        var locBindings = (Map<?,?>) aOwner.get("source_bindings");
        if (aExternalAliases.contains(aAlias) && locBindings.get("SourceBindingGroup") instanceof List<?> locGroups) {
            for (var locGroupObject : locGroups) {
                var locGroup = (Map<?,?>) locGroupObject;
                for (var locBindingObject : (List<?>) locGroup.get("Binding")) {
                    var locBinding = (Map<?,?>) locBindingObject;
                    if (locBinding.get("source_resource") instanceof String locResource && !locResource.isBlank()
                            && locBinding.get("source_pointer") instanceof String locPointer && !locPointer.isBlank())
                        return Map.of("source_reference", Map.of("source_kind", locGroup.get("InputKind"),
                                "source_resource", locResource, "source_pointer", locPointer, "reference_identity", aAlias));
                }
            }
        }
        throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                AIsDefsCodegenDiagnosticIds.Error.E00702__UNRESOLVED_REFERENCE_SUPPLY_ITS_DECLARED_TYPE_OR_A_SUPPORTED,
                String.valueOf(aOwner.get("identity")), aAlias));
    }

    /** Source alias projection at the canonical contract boundary; fingerprints retain their original source graph. */
    @SuppressWarnings("unchecked")
    private static Object structuredFields(Object aValue, Map<String,TypeKey> aKeys, java.util.Set<String> aExternalAliases) {
        if (aValue instanceof List<?> locList)
            return locList.stream().map(aItem -> structuredFields(aItem, aKeys, aExternalAliases)).toList();
        if (!(aValue instanceof Map<?,?> locMap)) return aValue;
        var locFields = new LinkedHashMap<String,Object>();
        locMap.forEach((aKey,aItem) -> locFields.put((String)aKey, structuredFields(aItem,aKeys,aExternalAliases)));
        if (locMap.containsKey("identity") && locMap.containsKey("origin") && locMap.containsKey("resolution_state")) {
            var locOwner = (Map<String,Object>) locMap;
            var locContent = (Map<String,Object>) locMap.get("content");
            locFields.remove("name");
            locFields.remove("path_segments");
            locFields.remove("schema_version");
            locFields.put("inherited_from_types", ((List<String>)locMap.get("inherited_from_types")).stream()
                    .map(aParent -> referenceFields(aParent,locOwner,aKeys,aExternalAliases)).toList());
            if (locContent.get("target_identity") instanceof String locTarget) {
                locFields.remove("identity");
                locFields.put("content", Map.of("reference", referenceFields(locTarget,locOwner,aKeys,aExternalAliases)));
            } else {
                locFields.put("identity", identityFields(Objects.requireNonNull(aKeys.get(locMap.get("identity")))));
            }
        }
        return locFields;
    }

    /**
     * Projects a TYPE declaration after reference resolution.
     *
     * @param type source TYPE value
     * @return source-preserving ordered map
     * @throws IllegalArgumentException when the TYPE is not resolved
     */
    static Map<String, Object> typeFields(AIcDefsCanonicalType type) {
        if (type.resolutionState() != AIngResolutionState_1.RESOLVED) {
            throw AIsCatalogDiagnostics.fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00007__UNRESOLVED_CANONICAL_TYPE_AT_RESOLVE_REFERENCES_BEFORE_CONTRACT_EMISSION, new String[]{String.valueOf(type.identity()), String.valueOf(type.resolutionState())});
        }
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("identity", type.identity());
        fields.put("name", type.name());
        fields.put("origin", type.origin().name());
        fields.put("schema_version", type.schemaVersion());
        if (type.inheritNongeneratedBusinessParentInterface()) fields.put("inherit_nongenerated_business_parent_interface", true);
        fields.put("description", type.description());
        fields.put("path_segments", type.pathSegments());
        fields.put("inherited_from_types", type.inheritedFromTypes());
        if (!type.targetIdentity().isEmpty()) {
            fields.put("content", Map.of("target_identity", type.targetIdentity()));
        } else if (type.structure() != null) {
            fields.put("content", Map.of("structure", structure(type.structure())));
        } else {
            throw AIsCatalogDiagnostics.fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00048__RESOLVED_CANONICAL_TYPE_HAS_NEITHER_NESTED_STRUCTURE_NOR_TARGET, new String[]{String.valueOf(type.identity())});
        }
        fields.put("resolution_state", type.resolutionState().name());
        fields.put("source_bindings", bindings(type.sourceBindings()));
        return fields;
    }

    /**
     * Converts a canonical node to an explicit one-member tagged union.
     *
     * @param node one of the seven structural node types
     * @return choice variant recognized by the generated closed-choice model
     */
    /**
     * Preserves original XML selector/field paths and key-versus-unique semantics.
     *
     * @param definition original unnormalized key definition
     * @return structured generated-contract payload for a single key
     */
    private static Map<String, Object> key(AIcDefsCanonicalKeyDefinition definition) {
        return Map.of("identifier", definition.identifier(), "selector", definition.selector(),
                "source_pointer", definition.sourcePointer(), "fields", definition.fields(),
                "required", definition.required());
    }

    /**
     * Encodes an XML wire QName without inventing a namespace from the field name.
     * @param xml exact source metadata
     * @return schema-compatible wire data
     */
    private static Map<String, Object> xmlWire(AIcDefsCanonicalXmlWireName xml) {
        return Map.of("namespace_uri", xml.namespaceUri(), "local_name", xml.localName(),
                "value_kind", xml.valueKind().name());
    }

    private static Map<String, Object> structure(AIiDefsCanonicalStructure node) {
        if (node instanceof AIcDefsCanonicalType type) return Map.of("Type", typeFields(type));
        if (node instanceof AIcDefsCanonicalElementList list) {
            return Map.of("ElementList", Map.of("composition", list.composition().name(),
                    "children", list.children().stream().map(AIcDefsCodegenCanonicalContractPayload::structure).toList(),
                    "min_item_count", list.minItemCount(), "max_item_count", list.maxItemCount(),
                    "min_properties", list.minProperties(), "max_properties", list.maxProperties()));
        }
        if (node instanceof AIcDefsCanonicalElement element) {
            var keys = element.keyDefinitions().stream().map(
                    AIcDefsCodegenCanonicalContractPayload::key).toList();
            Map<String, Object> fields = new LinkedHashMap<>();
            fields.put("name", element.name());
            fields.put("element_kind", element.elementKind().name());
            fields.put("structure", structure(element.structure()));
            fields.put("key_definitions", keys);
            fields.put("source_bindings", bindings(element.sourceBindings()));
            fields.put("min_item_count", element.minItemCount());
            fields.put("max_item_count", element.maxItemCount());
            fields.put("description", element.description());
            if (element.xmlWire() != null) fields.put("xml_wire", xmlWire(element.xmlWire()));
            // The canonical schema owns these fields; the projection must never
            // silently discard the default/fixed contract before validation.
            fields.put("default_kind", element.defaultKind());
            fields.put("default_value", element.defaultValue());
            fields.put("is_empty_allowed", element.isEmptyAllowed());
            fields.put("is_null_allowed", element.isNullAllowed());
            return Map.of("Element", fields);
        }
        if (node instanceof AIcDefsCanonicalCollectionNode list) {
            Map<String, Object> fields = new LinkedHashMap<>();
            fields.put("name", list.name());
            fields.put("item", structure(list.item()));
            fields.put("min_item_count", list.minItemCount());
            fields.put("max_item_count", list.maxItemCount());
            fields.put("key_definitions", list.keyDefinitions().stream().map(
                    AIcDefsCodegenCanonicalContractPayload::key).toList());
            fields.put("unique_items", list.uniqueItems());
            if (list.xmlWire() != null) fields.put("xml_wire", xmlWire(list.xmlWire()));
            return Map.of("List", fields);
        }
        if (node instanceof AIcDefsCanonicalMap map) {
            return Map.of("Map", Map.of("name", map.name(), "map_kind", map.mapKind().name(),
                    "key_type", structure(map.keyType()), "value_type", structure(map.valueType()),
                    "source_bindings", bindings(map.sourceBindings())));
        }
        if (node instanceof AIcDefsCanonicalResolutionTerminalTypeNode scalar) {
            Map<String, Object> facets = new LinkedHashMap<>();
            facets.put("resolution_terminal_type_node_kind", scalar.resolutionTerminalTypeNodeKind().name());
            facets.put("format", scalar.format());
            facets.put("min_length", scalar.minLength());
            facets.put("max_length", scalar.maxLength());
            facets.put("pattern", scalar.pattern());
            facets.put("minimum", scalar.minimum());
            facets.put("maximum", scalar.maximum());
            facets.put("exclusive_minimum", scalar.exclusiveMinimum());
            facets.put("exclusive_maximum", scalar.exclusiveMaximum());
            facets.put("multiple_of", scalar.multipleOf());
            return Map.of("ResolutionTerminalTypeNode", facets);
        }
        if (node instanceof AIcDefsCanonicalEnum values) {
            return Map.of("Enum", Map.of("base_scalar_type", values.baseScalarType().name(),
                    "values", values.values().stream().map(item -> Map.of(
                            "wire_value", item.wireValue(), "display_name", item.displayName(), "description", item.description())).toList()));
        }
        throw AIsCatalogDiagnostics.fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00049__UNKNOWN_CANONICAL_STRUCTURE, new String[]{String.valueOf(node.getClass())});
    }

    /**
     * Preserves insertion order and repeated bindings for each source kind.
     *
     * @param input grouped source bindings
     * @return immutable per-technology source binding arrays
     */
    private static Map<String, Object> bindings(
            Map<AIngSourceInputKind_1, List<AIcDefsCanonicalSourceBinding>> input) {
        List<Object> locGroups = new ArrayList<>();
        for (var entry : input.entrySet()) {
            if (entry.getValue().isEmpty()) continue;
            locGroups.add(Map.of("InputKind", entry.getKey().name(), "Binding",
                    entry.getValue().stream().map(binding -> {
                        Map<String, Object> locBinding = new java.util.LinkedHashMap<>();
                        locBinding.put("source_resource", binding.sourceResource());
                        locBinding.put("source_pointer", binding.sourcePointer());
                        locBinding.put("representation_kind", binding.representationKind());
                        if (!binding.referenceIdentities().isEmpty())
                            locBinding.put("reference_identities", binding.referenceIdentities());
                        if (binding.schemaId() != null) locBinding.put("schema_id", binding.schemaId());
                        return Map.copyOf(locBinding);
                    }).toList()));
        }
        return locGroups.isEmpty() ? Map.of() : Map.of("SourceBindingGroup", List.copyOf(locGroups));
    }
}
