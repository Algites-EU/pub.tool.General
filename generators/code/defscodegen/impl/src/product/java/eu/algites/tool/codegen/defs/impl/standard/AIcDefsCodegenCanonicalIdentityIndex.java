package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.defs.impl.standard.model.*;
import eu.algites.tool.codegen.defs.model.*;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;
import java.util.*;

/** Immutable index snapshots of parsed identities; not a second serialized canonical model. */
public final class AIcDefsCodegenCanonicalIdentityIndex {
    public record SchemaKey(String schemaPathPrefix, List<String> schemaPathComponents,
                            String schemaName, String schemaVersion) {
        public SchemaKey {
            optional(schemaPathPrefix);
            optional(schemaVersion);
            schemaPathComponents = components(schemaPathComponents);
            required(schemaName);
        }

        @Override public boolean equals(Object aOther) {
            return aOther instanceof SchemaKey locOther
                    && schemaPathComponents.equals(locOther.schemaPathComponents)
                    && schemaName.equals(locOther.schemaName)
                    && Objects.equals(schemaVersion, locOther.schemaVersion);
        }

        @Override public int hashCode() {
            return Objects.hash(schemaPathComponents, schemaName, schemaVersion);
        }
    }

    public record TypeKey(SchemaKey schemaIdentity, List<String> typePathComponents, String typeName) {
        public TypeKey {
            Objects.requireNonNull(schemaIdentity);
            typePathComponents = components(typePathComponents);
            required(typeName);
        }
    }

    /** Retain the most specific prefix for one logical schema; reject conflicts. */
    public static SchemaKey registerSchema(Map<SchemaKey,SchemaKey> aSchemas, SchemaKey aSchema) {
        var locPrevious = aSchemas.get(aSchema);
        if (locPrevious != null) {
            if (locPrevious.schemaPathPrefix() != null && aSchema.schemaPathPrefix() != null
                    && !locPrevious.schemaPathPrefix().equals(aSchema.schemaPathPrefix()))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                        AIsDefsCodegenDiagnosticIds.Error.E00604__CONFLICTING_CANONICAL_IDENTITY,
                        locPrevious + " vs " + aSchema));
            if (locPrevious.schemaPathPrefix() != null || aSchema.schemaPathPrefix() == null)
                return locPrevious;
            aSchemas.remove(locPrevious);
        }
        aSchemas.put(aSchema, aSchema);
        return aSchema;
    }

    public static List<TypeKey> normalizeTypeKeys(Collection<TypeKey> aKeys) {
        var locSchemas = new LinkedHashMap<SchemaKey,SchemaKey>();
        aKeys.forEach(aKey -> registerSchema(locSchemas, aKey.schemaIdentity()));
        return aKeys.stream().map(aKey -> Objects.equals(aKey.schemaIdentity().schemaPathPrefix(),
                locSchemas.get(aKey.schemaIdentity()).schemaPathPrefix()) ? aKey
                : new TypeKey(locSchemas.get(aKey.schemaIdentity()), aKey.typePathComponents(), aKey.typeName())).toList();
    }

    public static Map<String,SchemaKey> normalizeSchemas(Map<String,SchemaKey> aResources) {
        var locSchemas = new LinkedHashMap<SchemaKey,SchemaKey>();
        aResources.values().forEach(aSchema -> registerSchema(locSchemas, aSchema));
        var locResult = new LinkedHashMap<String,SchemaKey>();
        aResources.forEach((aResource,aSchema) -> locResult.put(aResource, locSchemas.get(aSchema)));
        return locResult;
    }

    private static void required(String aValue) {
        if (aValue == null || aValue.isBlank()) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00119__TYPE_IDENTITY_MUST_NOT_BE_EMPTY));
    }

    private static void optional(String aValue) {
        if (aValue != null) required(aValue);
    }

    private static List<String> components(List<String> aValues) {
        var locValues = List.copyOf(aValues);
        locValues.forEach(AIcDefsCodegenCanonicalIdentityIndex::required);
        return locValues;
    }

    private static List<String> append(List<String> aPath, String aName) {
        var locPath = new ArrayList<>(aPath);
        locPath.add(aName);
        return List.copyOf(locPath);
    }

    private static List<AIiDefsCanonicalStructure> children(AIiDefsCanonicalStructure aNode) {
        if (aNode instanceof AIcDefsCanonicalElementList locGroup) return locGroup.children();
        if (aNode instanceof AIcDefsCanonicalElement locElement) return List.of(locElement.structure());
        if (aNode instanceof AIcDefsCanonicalCollectionNode locCollection) return List.of(locCollection.item());
        if (aNode instanceof AIcDefsCanonicalMap locMap) return List.of(locMap.keyType(), locMap.valueType());
        return List.of();
    }

    private static boolean isReference(AIcDefsCanonicalType aType) {
        return !aType.targetIdentity().isEmpty() || aType.resolutionState() == AIngResolutionState_1.REFERENCE;
    }

    private static void assign(AIiDefsCanonicalStructure aNode, SchemaKey aSchema, List<String> aParent,
            Map<String,TypeKey> aKeys, Map<TypeKey,String> aOwners) {
        if (aNode instanceof AIcDefsCanonicalType locType) {
            if (isReference(locType)) return;
            var locExisting = aKeys.get(locType.identity());
            if (locExisting != null) {
                if (!locExisting.schemaIdentity().equals(aSchema) || !locExisting.typePathComponents().equals(aParent))
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00604__CONFLICTING_CANONICAL_IDENTITY,
                            locType.identity() + ": " + locExisting + " vs " + aSchema + "/" + aParent));
                return;
            }
            var locKey = locType.canonicalIdentity();
            if (locKey == null) {
                locKey = new TypeKey(aSchema, aParent, locType.name());
            } else {
                if (!locKey.schemaIdentity().equals(aSchema) || !locKey.typePathComponents().equals(aParent))
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                            AIsDefsCodegenDiagnosticIds.Error.E00604__CONFLICTING_CANONICAL_IDENTITY,
                            locType.identity() + ": " + locKey + " vs " + aSchema + "/" + aParent));
                locKey = new TypeKey(aSchema, aParent, locKey.typeName());
            }
            locType.bindCanonicalIdentity(locKey);
            if (locType.origin() == AIngDefinitionOrigin_1.SYNTHETIC
                    && eu.algites.lib.diagnostic.AInDiagnosticSeverity.TRACE.isLogEnabled())
                AIsCatalogDiagnostics.trace(AIsDefsCodegenDiagnosticIds.Trace.T00006__SYNTHETIC_TYPE_IDENTITY,
                        locType.identity(), locType.name(), String.valueOf(locType.hasExplicitSyntheticName()),
                        String.valueOf(locKey));
            var locPrevious = aKeys.putIfAbsent(locType.identity(), locKey);
            if (locPrevious != null && !locPrevious.equals(locKey))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00604__CONFLICTING_CANONICAL_IDENTITY, locType.identity() + ": " + locPrevious + " vs " + locKey));
            var locOwner = aOwners.putIfAbsent(locKey, locType.identity());
            if (locOwner != null && !locOwner.equals(locType.identity()))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00109__DUPLICATE_CANONICAL_TYPE_IDENTITY, locKey + ": " + locOwner + ", " + locType.identity()));
            var locStructure = locType.structure();
            var locParent = locStructure instanceof AIcDefsCanonicalCollectionNode
                    || locStructure instanceof AIcDefsCanonicalElementList locGroup
                    && locGroup.composition() == AIngComposition_1.CHOICE
                    ? aParent : append(aParent, locKey.typeName());
            assign(locStructure, aSchema, locParent, aKeys, aOwners);
        } else {
            for (var locChild : children(aNode)) assign(locChild, aSchema, aParent, aKeys, aOwners);
        }
    }

    /** Compute keys before output collision handling can change generated names. */
    public static Map<String,TypeKey> declarationKeys(List<AIcDefsCanonicalType> aRoots, Map<String,SchemaKey> aSchemas) {
        aSchemas = normalizeSchemas(aSchemas);
        var locKeys = new LinkedHashMap<String,TypeKey>();
        var locOwners = new HashMap<TypeKey,String>();
        for (var locRoot : aRoots) {
            var locSchemas = new HashSet<SchemaKey>();
            for (var locBindings : locRoot.sourceBindings().values()) for (var locBinding : locBindings) {
                var locSchema = aSchemas.get(locBinding.sourceResource());
                if (locSchema != null) locSchemas.add(locSchema);
            }
            if (locSchemas.size() > 1) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00604__CONFLICTING_CANONICAL_IDENTITY, locRoot.identity() + ": " + locSchemas));
            if (!locSchemas.isEmpty()) assign(locRoot, locSchemas.iterator().next(), List.of(), locKeys, locOwners);
        }
        return Collections.unmodifiableMap(locKeys);
    }

    private static void collect(AIiDefsCanonicalStructure aNode, Map<String,AIcDefsCanonicalType> aTypes) {
        if (aNode instanceof AIcDefsCanonicalType locType) {
            if (isReference(locType) || aTypes.putIfAbsent(locType.identity(), locType) != null) return;
            collect(locType.structure(), aTypes);
        } else {
            for (var locChild : children(aNode)) collect(locChild, aTypes);
        }
    }

    public static Map<String,AIcDefsCanonicalType> declarations(List<AIcDefsCanonicalType> aRoots) {
        var locTypes = new LinkedHashMap<String,AIcDefsCanonicalType>();
        for (var locRoot : aRoots) collect(locRoot, locTypes);
        return locTypes;
    }

    private final Map<TypeKey,AIcDefsCanonicalType> exact = new LinkedHashMap<>();
    private final Map<SchemaKey,SchemaKey> schemas = new LinkedHashMap<>();

    public AIcDefsCodegenCanonicalIdentityIndex(List<AIcDefsCanonicalType> aRoots, Map<String,TypeKey> aKeys) {
        aKeys.values().forEach(aKey -> registerSchema(schemas, aKey.schemaIdentity()));
        declarations(aRoots).forEach((aAlias,aType) -> {
            var locKey = aKeys.get(aAlias);
            if (locKey == null) return;
            locKey = new TypeKey(schemas.get(locKey.schemaIdentity()), locKey.typePathComponents(), locKey.typeName());
            if (exact.putIfAbsent(locKey,aType) != null)
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00109__DUPLICATE_CANONICAL_TYPE_IDENTITY, locKey.toString()));
        });
    }

    public Optional<AIcDefsCanonicalType> resolveType(TypeKey aIdentity) {
        if (schemas.containsKey(aIdentity.schemaIdentity()))
            registerSchema(new LinkedHashMap<>(schemas), aIdentity.schemaIdentity());
        return Optional.ofNullable(exact.get(aIdentity));
    }
}
