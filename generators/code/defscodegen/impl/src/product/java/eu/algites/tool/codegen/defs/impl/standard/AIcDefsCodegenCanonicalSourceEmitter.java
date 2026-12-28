package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.lib.diagnostic.AInDiagnosticSeverity;
import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.defs.impl.standard.model.*;
import eu.algites.tool.codegen.defs.model.*;
import eu.algites.tool.codegen.common.AIcCodegenNamingProfileResolver;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElement;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElementList;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalEnum;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalCollectionNode;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalMap;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalResolutionTerminalTypeNode;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalType;
import eu.algites.tool.codegen.defs.impl.standard.model.AIiDefsCanonicalStructure;
import eu.algites.tool.codegen.defs.model.AIngComposition_1;
import eu.algites.tool.codegen.defs.model.AIngMapKind_1;
import eu.algites.tool.codegen.defs.model.AIngResolutionState_1;
import eu.algites.tool.codegen.defs.model.AIngResolutionTerminalTypeNodeKind_1;
import java.util.Locale;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Native Java source renderer for a losslessly supported subset of the canonical
 * Defs graph. The implementation does not depend on the deprecated generator.
 * Names must be produced by the configured source-code naming catalog; this
 * renderer does not invent type names or reinterpret schema source identities.
 *
 * <p>Output is an immutable ordered set of complete Java and Python source files.
 * Unsupported semantic constructs fail the complete render before publication.
 * The repository and CLI layer owns atomic publishing and generated-file state.</p>
 */
public final class AIcDefsCodegenCanonicalSourceEmitter {
    /** Valid identifier characters for the Java compilation unit and package. */
    /** Resolve wrapper placement from the format-specific source bindings. */
    private static String embeddingAnnotations(AIiDefsCanonicalStructure member, AIcDefsCanonicalType owner, boolean aJava) {
        var kinds = java.util.EnumSet.noneOf(AIngSourceInputKind_1.class);
        if (member instanceof AIcDefsCanonicalCollectionNode locList && locList.xmlWire() == null
                && locList.item() instanceof AIcDefsCanonicalType locItem) {
            if (locItem.sourceBindings().getOrDefault(AIngSourceInputKind_1.XMLDEFS, List.of()).stream()
                    .anyMatch(aBinding -> aBinding.representationKind().equals("embedded_group")))
                kinds.add(AIngSourceInputKind_1.XMLDEFS);
        } else if (member instanceof AIcDefsCanonicalElement locElement) {
            locElement.sourceBindings().forEach((aKind, aBindings) -> {
                if (aBindings.stream().anyMatch(aBinding -> aBinding.representationKind().equals("embedded_group")))
                    kinds.add(aKind);
            });
            if (kinds.isEmpty() && locElement.elementKind() == AIngElementKind_1.EMBEDDED)
                kinds.addAll((locElement.sourceBindings().isEmpty() ? owner.sourceBindings() : locElement.sourceBindings()).keySet());
        }
        var result = new StringBuilder();
        for (var kind : kinds) {
            String format = switch (kind) {
                case JSONDEFS -> "Json";
                case YAMLDEFS -> "Yaml";
                case XMLDEFS -> "Xml";
                default -> "";
            };
            if (format.isEmpty()) continue;
            if (aJava) result.append("    @eu.algites.lib.data.dataobject.")
                    .append(format.toLowerCase(java.util.Locale.ROOT)).append("defs.AIaDataObjectField")
                    .append(format).append("Schema(embedded = true)\n");
            else result.append("    @AIaDataObjectField").append(format).append("Schema(embedded=True)\n");
        }
        return result.toString();
    }

    private static final Pattern JAVA_ID = Pattern.compile("[A-Za-z_$][A-Za-z0-9_$]*");
    /** Valid identifier characters for Python modules and definitions. */
    private static final Pattern PYTHON_ID = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");
    /** Java keywords and contextual declarations forbidden as generated identifiers. */
    private static final Set<String> JAVA_RESERVED = Set.of(
            "class", "interface", "record", "enum", "extends", "implements", "import", "package", "public",
            "private", "protected", "static", "final", "void", "new", "this", "super", "true", "false", "null",
            "if", "else", "for", "while", "switch", "case", "default", "break", "continue", "return",
            "try", "catch", "finally", "throw", "throws", "sealed", "permits", "var", "yield", "int",
            "long", "double", "float", "char", "byte", "short", "boolean", "abstract", "assert", "do",
            "instanceof", "native", "strictfp", "synchronized", "transient", "volatile", "const", "goto");
    /** Python keywords and reserved class identifiers. */
    private static final Set<String> PYTHON_RESERVED = Set.of(
            "and", "as", "assert", "async", "await", "break", "class", "continue", "def", "del", "elif",
            "else", "except", "False", "finally", "for", "from", "global", "if", "import", "in", "is",
            "lambda", "nonlocal", "not", "or", "pass", "raise", "return", "True", "try", "while", "with", "yield", "None");
    /** Selected Common + Defs naming role definitions and compositions. */
    private final AIcCodegenNamingProfileResolver.Profile naming;
    /** Canonical identity to Java type, Python type, and Python module names. */
    private final Map<String, Names> outputNames;
    /** Shared schema-neutral type names, generated independently of source families. */
    private final Map<String, Names> commonOutputNames;
    /** XML declaration QName and symbol-space kind as recorded by the source frontend. */
    private record XmlDeclaration(String kind, String namespace, String localName, String location) { }

    /**
     * Obtain a global ELEMENT's wire QName from its source pointer rather than
     * treating it as a same-named nominal TYPE. Java and Python emitters must
     * agree even when a global element and a complexType share their QName.
     */
    private XmlDeclaration xmlDeclaration(AIcDefsCanonicalType node) {
        var sources = node.sourceBindings().getOrDefault(AIngSourceInputKind_1.XMLDEFS, List.of());
        if (sources.isEmpty()) return null;
        var elementNames = new java.util.LinkedHashSet<String>();
        for (var binding : sources) {
            if ("xs:element".equals(binding.representationKind())) {
                String pointer = binding.sourcePointer();
                elementNames.add(pointer.substring(pointer.lastIndexOf('/') + 1));
            }
        }
        String kind = elementNames.isEmpty() ? "TYPE" : "ELEMENT";
        if (elementNames.size() > 1) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00386__AMBIGUOUS_GLOBAL_XML_ELEMENT_IDENTITY, String.valueOf(node.identity())));
        }
        String identity = node.identity();
        String namespace = "";
        String localName = identity;
        if (identity.startsWith("{") && identity.contains("}")) {
            int end = identity.indexOf('}');
            namespace = identity.substring(1, end);
            localName = identity.substring(end + 1);
        }
        for (var binding : sources) if (binding.schemaId() != null) {
            namespace = binding.schemaId();
            if (elementNames.isEmpty()) {
                String pointer = binding.sourcePointer();
                localName = pointer.substring(pointer.lastIndexOf('/') + 1);
            }
            break;
        }
        if (!elementNames.isEmpty()) localName = elementNames.iterator().next();
        var locResources = sources.stream().map(aBinding -> publishedSchemaUrls.getOrDefault(aBinding.sourceResource(), ""))
                .filter(aLocation -> aLocation != null && !aLocation.isBlank()).distinct().toList();
        if (locResources.size() > 1)
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                    AIsDefsCodegenDiagnosticIds.Error.E00375__CONFLICTING_PUBLISHED_SCHEMA_URLS_FOR, String.valueOf(node.identity())));
        return new XmlDeclaration(kind, namespace, localName, locResources.isEmpty() ? "" : locResources.get(0));
    }

    /** True when rendering the schema-neutral base contract. */
    private final boolean commonProjection;
    /** Source dialects contributing metadata to the single read-only contract. */
    private final Map<AIngSourceInputKind_1, AIcDefsCanonicalType> representations;
    /** Validated target package shared by both output technologies. */
    private final String packageName;
    /** Verified externally compiled parents; never emitted as local files. */
    private final Map<String, Names> externalParents;
    /** Published schema document URLs keyed by source resource, not by logical TYPE ID. */
    private final Map<String, String> publishedSchemaUrls;
    /** Referenced TYPE members that are capable of holding scoped XML indexes. */
    private Set<String> scopedIndexedMembers = Set.of();

    /**
     * Fully resolved output names of one canonical TYPE declaration.
     *
     * @param javaType Java class/interface name selected by the naming catalog
     * @param pythonType Python class name selected by the naming catalog
     * @param pythonModule filename stem for the Python source file
     */
    public record Names(String javaType, String pythonType, String pythonModule,
                        String subpackage, String representative,
                        AIcDefsCodegenCanonicalIdentityIndex.TypeKey identity) {
        public Names(String javaType, String pythonType, String pythonModule, String subpackage, String representative) {
            this(javaType, pythonType, pythonModule, subpackage, representative, null);
        }
        public Names(String javaType, String pythonType, String pythonModule) {
            this(javaType, pythonType, pythonModule, "", "");
        }
    }

    /** Resolve the structured canonical identity, including through a source alias. */
    static Names resolveExternalContract(Map<String, Names> aContracts, String aAlias,
            AIcDefsCodegenCanonicalIdentityIndex.TypeKey aIdentity) {
        var direct = aContracts.get(aAlias);
        var key = aIdentity != null ? aIdentity : direct == null ? null : direct.identity();
        if (key == null) return null;
        var locIdentities = new ArrayList<AIcDefsCodegenCanonicalIdentityIndex.TypeKey>();
        locIdentities.add(key);
        aContracts.values().stream().map(Names::identity).filter(key::equals).forEach(locIdentities::add);
        var locNormalized = AIcDefsCodegenCanonicalIdentityIndex.normalizeTypeKeys(locIdentities).get(0);
        var matches = aContracts.values().stream().filter(aName -> key.equals(aName.identity())).distinct().toList();
        if (matches.size() > 1)
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                    AIsDefsCodegenDiagnosticIds.Error.E00604__CONFLICTING_CANONICAL_IDENTITY, key + ": " + matches));
        if (!matches.isEmpty()) {
            var locMatch = matches.get(0);
            if (Objects.equals(locMatch.identity().schemaIdentity().schemaPathPrefix(), locNormalized.schemaIdentity().schemaPathPrefix()))
                return locMatch;
            return new Names(locMatch.javaType(), locMatch.pythonType(), locMatch.pythonModule(),
                    locMatch.subpackage(), locMatch.representative(), locNormalized);
        }
        return null;
    }

    private Names externalContract(String aAlias) {
        return resolveExternalContract(externalParents, aAlias,
                resolver == null ? null : resolver.identityKey(aAlias));
    }

    private String packageFor(Names aName) {
        return packageName + (aName.subpackage().isEmpty() ? "" : "." + aName.subpackage());
    }
    private boolean qualifiedReferences;
    public AIcDefsCodegenCanonicalSourceEmitter withQualifiedReferences(boolean aValue) {
        qualifiedReferences = aValue; return this;
    }
    private String javaRef(Names aName) {
        return qualifiedReferences || outputNames.values().stream().anyMatch(n -> !n.subpackage().isEmpty())
                ? packageFor(aName)+"."+aName.javaType() : aName.javaType();
    }
    private static String pythonRef(Names aName) {
        return aName.pythonType()+(aName.subpackage().isEmpty()?"":"_"+aName.subpackage());
    }
    private String pythonModule(Names aName) { return packageFor(aName)+"."+aName.pythonModule(); }
    private String pythonImport(Names aName) {
        String locModule=qualifiedReferences || outputNames.values().stream().anyMatch(n->!n.subpackage().isEmpty())
                ? pythonModule(aName) : "."+aName.pythonModule();
        return "from "+locModule+" import "+aName.pythonType()+
                (pythonRef(aName).equals(aName.pythonType())?"":" as "+pythonRef(aName))+"\n";
    }
    private List<String> aliases(String aIdentity) {
        return outputNames.entrySet().stream().filter(e->e.getValue().representative().equals(aIdentity))
                .map(Map.Entry::getKey).sorted().toList();
    }


    /**
     * One rendered compilation unit, before committing to a generated source root.
     *
     * @param language target language ({@code java} or {@code python})
     * @param relativePath package-relative output path for generated source roots
     * @param sourceText complete UTF-8 source text
     * @param typeIdentity structured canonical identity, if available
     * @param declaration owning canonical declaration
     */
    public record Output(String language, String relativePath, String sourceText, AIcDefsCodegenCanonicalIdentityIndex.TypeKey typeIdentity,
                         AIcDefsCanonicalType declaration, List<AIcDefsCodegenCanonicalIdentityIndex.TypeKey> identities) {
        public Output(String aLanguage, String aRelativePath, String aSourceText,
                      AIcDefsCodegenCanonicalIdentityIndex.TypeKey aTypeIdentity, AIcDefsCanonicalType aDeclaration) {
            this(aLanguage, aRelativePath, aSourceText, aTypeIdentity, aDeclaration,
                    aTypeIdentity == null ? List.of() : List.of(aTypeIdentity));
        }
        public Output { identities = List.copyOf(identities); }
    }

    /**
     * One schema's canonical common-contract projection for batch coalescing.
     * Retains typed graph data: no generated source is parsed to reconstruct
     * schema semantics. Both output technologies have independent projections.
     *
     * @param type local canonical declaration
     * @param declarations source-local resolved TYPE registry
     * @param renderer common-only source emitter configured by the same profile
     * @param language target Java or Python
     * @param original originally emitted common interface
     */
    public record CommonProjection(AIcDefsCanonicalType type,
            Map<String, AIcDefsCanonicalType> declarations,
            AIcDefsCodegenCanonicalSourceEmitter renderer, String language, Output original) { }

    /**
     * Create the common-only renderer from the selected naming catalog.
     * @param naming Common/Defs naming conventions
     * @param names names of schema-neutral interfaces
     * @param packageName destination package
     * @param external existing declared read-only parents
     * @return renderer with representation metadata suppressed
     */
    public static AIcDefsCodegenCanonicalSourceEmitter commonOnly(
            AIcCodegenNamingProfileResolver.Profile naming, Map<String, Names> names,
            String packageName, Map<String, Names> external,
            Map<String, String> publishedSchemaUrls) {
        return new AIcDefsCodegenCanonicalSourceEmitter(naming, names, packageName,
                external, publishedSchemaUrls, Map.of(), true);
    }

    /**
     * Creates a fail-closed, pure output renderer.
     *
     * @param naming explicit Common + Defs naming context with resolved method compositions
     * @param outputNames catalog-derived names for every canonical declaration
     * @param packageName required target Java package, also used as Python module path
     * @throws IllegalArgumentException if the package name is not a legal Java package
     */
    public AIcDefsCodegenCanonicalSourceEmitter(AIcCodegenNamingProfileResolver.Profile naming,
            Map<String, Names> outputNames, String packageName) {
        this(naming, outputNames, packageName, Map.of(), Map.of());
    }

    /**
     * Bind existing external parent symbols without adding source declarations.
     * @param naming explicit Common+Defs naming catalog
     * @param outputNames names of local canonical declarations
     * @param packageName output package for local generated sources
     * @param externalParents verified external parent names with fully-qualified Java
     *        and Python modules; these are never added to generated source outputs
     * @throws NullPointerException on missing arguments
     * @throws IllegalArgumentException on malformed output package
     */
    public AIcDefsCodegenCanonicalSourceEmitter(AIcCodegenNamingProfileResolver.Profile naming,
            Map<String, Names> outputNames, String packageName, Map<String, Names> externalParents) {
        this(naming, outputNames, packageName, externalParents, Map.of());
    }

    /**
     * Supply published format document URLs independently from logical type IDs.
     *
     * @param naming resolved naming profile
     * @param outputNames declared source output symbols
     * @param packageName output package
     * @param externalParents verified external parent interfaces
     * @param publishedSchemaUrls source resource to published document URL
     */
    public AIcDefsCodegenCanonicalSourceEmitter(AIcCodegenNamingProfileResolver.Profile naming,
            Map<String, Names> outputNames, String packageName, Map<String, Names> externalParents,
            Map<String, String> publishedSchemaUrls) {
        this(naming, outputNames, packageName, externalParents, publishedSchemaUrls, Map.of(), false);
    }

    /**
     * Configure mandatory common contracts alongside the source-family interfaces.
     * @param naming resolved Common/Defs naming profile
     * @param outputNames canonical catalog names
     * @param packageName destination package
     * @param externalParents resolved compiled external parents
     * @param publishedSchemaUrls published format document IDs
     * @param commonOutputNames schema-neutral catalog names
     */
    public AIcDefsCodegenCanonicalSourceEmitter(AIcCodegenNamingProfileResolver.Profile naming,
            Map<String, Names> outputNames, String packageName, Map<String, Names> externalParents,
            Map<String, String> publishedSchemaUrls, Map<String, Names> commonOutputNames) {
        this(naming, outputNames, packageName, externalParents, publishedSchemaUrls, commonOutputNames, false);
    }

    /** Rendering constructor for the two independent contract projections. */
    private AIcDefsCodegenCanonicalSourceEmitter(AIcCodegenNamingProfileResolver.Profile naming,
            Map<String, Names> outputNames, String packageName, Map<String, Names> externalParents,
            Map<String, String> publishedSchemaUrls, Map<String, Names> commonOutputNames,
            boolean commonProjection) {
        this.naming = Objects.requireNonNull(naming, "naming");
        this.outputNames = Map.copyOf(Objects.requireNonNull(outputNames, "outputNames"));
        if (!Objects.requireNonNull(commonOutputNames, "commonOutputNames").isEmpty()) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00598__DEFS_CODEGEN_EMITS_ONLY_UNIFIED_READ_ONLY_CONTRACTS_SEPARATE));
        }
        this.commonOutputNames = Map.of();
        this.commonProjection = commonProjection;
        this.representations = Map.of();
        this.externalParents = Map.copyOf(Objects.requireNonNull(externalParents, "externalParents"));
        this.publishedSchemaUrls = Map.copyOf(Objects.requireNonNull(publishedSchemaUrls, "publishedSchemaUrls"));
        this.packageName = Objects.requireNonNull(packageName, "packageName");
        for (var part : packageName.split("\\.", -1)) identifier(part, true);
    }

    /**
     * Rebind a stateless shared renderer to the source schema representations of
     * exactly one canonical contract. A new renderer is used for each merge so
     * concurrent processing cannot contaminate another type's format metadata.
     *
     * @param sources source family to canonical declaration, all type-checked
     * @return independent renderer containing only the requested representation metadata
     */
    private AIcDefsCodegenCanonicalSourceEmitter withRepresentations(
            Map<AIngSourceInputKind_1, AIcDefsCanonicalType> sources,
            Map<String, String> sourceUrls) {
        return new AIcDefsCodegenCanonicalSourceEmitter(this, sources, sourceUrls);
    }

    private AIcDefsCodegenCanonicalModelResolver resolver;

    public AIcDefsCodegenCanonicalSourceEmitter withResolver(AIcDefsCodegenCanonicalModelResolver resolver) {
        this.resolver = Objects.requireNonNull(resolver);
        return this;
    }

    private AIcDefsCodegenCanonicalModelResolver indexResolver(Map<String, AIcDefsCanonicalType> types) {
        return resolver != null ? resolver : new AIcDefsCodegenCanonicalModelResolver(List.copyOf(types.values()), null);
    }

    private Map<String, Names> businessParents = Map.of();
    private String targetLanguage = "";

    /** Bind convention-derived symbols for handwritten parents of nominal interfaces. */
    public AIcDefsCodegenCanonicalSourceEmitter withBusinessParents(Map<String, Names> aParents, String aLanguage) {
        businessParents = Map.copyOf(aParents);
        targetLanguage = aLanguage;
        return this;
    }

    /** Copy immutable naming state and install per-contract representation metadata. */
    private AIcDefsCodegenCanonicalSourceEmitter(AIcDefsCodegenCanonicalSourceEmitter source,
            Map<AIngSourceInputKind_1, AIcDefsCanonicalType> sources,
            Map<String, String> sourceUrls) {
        this.resolver = source.resolver;
        this.naming = source.naming;
        this.businessParents = source.businessParents;
        this.targetLanguage = source.targetLanguage;
        this.qualifiedReferences = source.qualifiedReferences;
        this.outputNames = source.outputNames;
        this.commonOutputNames = source.commonOutputNames;
        this.commonProjection = source.commonProjection;
        this.packageName = source.packageName;
        this.externalParents = source.externalParents;
        this.publishedSchemaUrls = Map.copyOf(sourceUrls);
        this.scopedIndexedMembers = source.scopedIndexedMembers;
        this.representations = Map.copyOf(sources);
    }

    /**
     * Render the unversioned logical schema ID from the parsed canonical schema
     * components, retaining the format-local declaration pointer.
     * @param aType canonical declaration
     * @param aKind input technology
     * @return logical schema ID with an optional declaration fragment
     */
    private String formatSchemaId(AIcDefsCanonicalType aType, AIngSourceInputKind_1 aKind) {
        var locKey = resolver == null ? null : resolver.identityKey(aType.identity());
        if (locKey == null) return aType.identity();
        var locSchema = locKey.schemaIdentity();
        var locParts = new ArrayList<>(locSchema.schemaPathComponents());
        locParts.add(locSchema.schemaName());
        String locId = String.join(".", locParts);
        var locPointers = aType.sourceBindings().getOrDefault(aKind, List.of()).stream()
                .map(aBinding -> aBinding.sourcePointer()).distinct().toList();
        if (locPointers.contains("#")) return locId;
        if (locPointers.size() > 1)
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                    AIsDefsCodegenDiagnosticIds.Error.E00604__CONFLICTING_CANONICAL_IDENTITY,
                    aType.identity() + ": " + locPointers));
        return locId + (locPointers.isEmpty() || "#".equals(locPointers.get(0)) ? "" : locPointers.get(0));
    }

    private String identityMetadata(AIcDefsCanonicalType aType, boolean aJava) {
        var key = resolver == null ? null : resolver.identityKey(aType.identity());
        if (key == null || aType.sourceBindings().values().stream().flatMap(List::stream)
                .noneMatch(b -> b.schemaId() != null)) return "";
        return identityMetadata(key, aJava);
    }

    private static String identityMetadata(AIcDefsCodegenCanonicalIdentityIndex.TypeKey aKey, boolean aJava) {
        String locPrefix = aKey.schemaIdentity().schemaPathPrefix();
        if (locPrefix == null || locPrefix.isBlank()) return "";
        return aJava ? ", schemaPathPrefix = " + javaString(locPrefix)
                : ", schema_path_prefix=" + pyString(locPrefix);
    }

    /** Return the positive integral schema version for the format annotation. */
    private int schemaVersionNumber(AIcDefsCanonicalType aType) {
        var locKey = resolver == null ? null : resolver.identityKey(aType.identity());
        String locVersion = locKey == null ? aType.schemaVersion()
                : locKey.schemaIdentity().schemaVersion();
        try {
            int locNumeric = locVersion == null ? -1 : Integer.parseInt(locVersion);
            return locNumeric > 0 ? locNumeric : -1;
        } catch (NumberFormatException aInvalidVersion) {
            return -1;
        }
    }

    private AIcDefsCanonicalType representation(AIngSourceInputKind_1 kind, AIcDefsCanonicalType fallback) {
        return representations.getOrDefault(kind, fallback);
    }

    /**
     * Validates and emits every supported declaration for both language targets.
     * No files are written until the caller receives the complete output list.
     *
     * @param roots normalized and reference-resolved declarations from the pipeline
     * @return immutable, reproducibly ordered list of Java and Python compilation units
     * @throws IllegalArgumentException for missing/duplicate names or unknown type links
     * @throws UnsupportedOperationException when a shape would lose semantics in emission
     */
    /**
     * Resolve document roots and named top-level definitions to exact published URLs.
     * Synthetic nested definitions do not advertise public contract URLs.
     *
     * @param type local declared TYPE
     * @param kind representation family
     * @return published schema URL or empty string
     */
    private String publishedSchemaUrl(AIcDefsCanonicalType type, AIngSourceInputKind_1 kind) {
        Set<String> urls = new HashSet<>();
        for (var source : type.sourceBindings().getOrDefault(kind, List.of())) {
            var pointer = source.sourcePointer();
            if (!"#".equals(pointer) && !pointer.matches("#/(?:\\$defs|definitions)/[^/]+")) continue;
            var url = publishedSchemaUrls.get(source.sourceResource());
            if (url != null && !url.isBlank()) urls.add(url + ("#".equals(pointer) ? "" : pointer));
        }
        if (urls.size() > 1)
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00375__CONFLICTING_PUBLISHED_SCHEMA_URLS_FOR, String.valueOf(type.identity())));
        return urls.isEmpty() ? "" : urls.iterator().next();
    }

    public List<Output> render(List<AIcDefsCanonicalType> roots) {
        Objects.requireNonNull(roots, "roots");
        Map<String, AIcDefsCanonicalType> types = new LinkedHashMap<>();
        for (var root : roots) collect(root, types);
        if (types.isEmpty()) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00376__NO_CANONICAL_SOURCE_TYPES_TO_EMIT));
        if (!types.keySet().equals(outputNames.keySet())) {
            throw AIsCatalogDiagnostics.fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00051__OUTPUT_NAMES_DO_NOT_EXACTLY_COVER_CANONICAL_IDENTITIES_VERSUS, new String[]{String.valueOf(types.keySet()), String.valueOf(outputNames.keySet())});
        }
        Set<String> paths = new HashSet<>();
        Map<String, String> choiceParents = choiceParents(types);
        for (var type : types.values()) {
            if (type.inheritNongeneratedBusinessParentInterface()) {
                if (!(type.structure() instanceof AIcDefsCanonicalElementList locGroup)
                        || locGroup.composition() == AIngComposition_1.CHOICE || choiceParents.containsKey(type.identity()))
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00300__BUSINESS_PARENT_REQUIRES_A_NOMINAL_DATAOBJECT_INTERFACE, String.valueOf(type.identity())));
                if (!businessParents.containsKey(type.identity()))
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00414__MISSING_BUSINESS_PARENT_NAMING_CONVENTION_FOR, String.valueOf(type.identity())));
            }
            var names = outputNames.get(type.identity());
            identifier(names.javaType(), true);
            identifier(names.pythonType(), false);
            identifier(names.pythonModule(), false);
            if (!names.subpackage().isEmpty()) identifier(names.subpackage(),true);
            if (!names.representative().isEmpty()) {
                var primary=outputNames.get(names.representative());
                if(primary==null || !primary.representative().isEmpty()
                        || !primary.javaType().equals(names.javaType()) || !primary.pythonType().equals(names.pythonType())
                        || !primary.pythonModule().equals(names.pythonModule()) || !primary.subpackage().equals(names.subpackage()))
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00421__INVALID_EQUIVALENT_DECLARATION_ALIAS, String.valueOf(type.identity())));
            } else if (!(type.structure() instanceof AIcDefsCanonicalCollectionNode)
                    && (!(type.structure() instanceof AIcDefsCanonicalResolutionTerminalTypeNode) || choiceParents.containsKey(type.identity()))
                    && (!paths.add("java:" + packageFor(names).toLowerCase(Locale.ROOT)+":" + names.javaType().toLowerCase(Locale.ROOT)) ||
                    !paths.add("python:" + packageFor(names).toLowerCase(Locale.ROOT)+":" + names.pythonModule().toLowerCase(Locale.ROOT)))) {
                throw AIsCatalogDiagnostics.fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00040__UNRESOLVABLE_SEMANTIC_SUBPACKAGE_COLLISION, new String[]{String.valueOf(type.identity())});
            }
            for (String parent : type.inheritedFromTypes()) {
                if (!types.containsKey(parent) && externalContract(parent) == null)
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00600__UNRESOLVED_PARENT, String.valueOf(parent)));
            }
        }
        Set<String> indexed = new HashSet<>();
        for (var definition : types.values()) {
            if (!(definition.structure() instanceof AIcDefsCanonicalElementList group)) continue;
            for (var child : group.children()) {
                if (!(child instanceof AIcDefsCanonicalElement element) || element.keyDefinitions().isEmpty()) continue;
                if (!(element.structure() instanceof AIcDefsCanonicalType reference))
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00601__CONTEXTUAL_XS_KEY_REQUIRES_A_NAMED_OBJECT_TYPE, String.valueOf(element.name())));
                String identity = reference.targetIdentity().isEmpty() ? reference.identity() : reference.targetIdentity();
                for (var key : scopedIndexKeys(element, types)) indexed.add(identity + "#" + key.selector());
            }
        }
        scopedIndexedMembers = Set.copyOf(indexed);
        List<Output> result = new ArrayList<>();
        for (var type : types.values()) {
            if (type.structure() instanceof AIcDefsCanonicalResolutionTerminalTypeNode locUnknown && locUnknown.resolutionTerminalTypeNodeKind() == AIngResolutionTerminalTypeNodeKind_1.UNKNOWN)
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00395__UNKNOWN_TYPE_CANNOT_BE_EMITTED_AS_A_PUBLIC, type.identity(), targetLanguage.isEmpty() ? "Java/Python" : targetLanguage));
            // A named list schema is a referenceable collection shape, not
            // a generated DataObject that inherits AIiMultiMappedList.
            if (type.structure() instanceof AIcDefsCanonicalCollectionNode ||
                    type.structure() instanceof AIcDefsCanonicalResolutionTerminalTypeNode locScalar
                    && java.util.Set.of(AIngResolutionTerminalTypeNodeKind_1.STRING, AIngResolutionTerminalTypeNodeKind_1.URI, AIngResolutionTerminalTypeNodeKind_1.INTEGER,
                            AIngResolutionTerminalTypeNodeKind_1.NUMBER, AIngResolutionTerminalTypeNodeKind_1.BOOLEAN, AIngResolutionTerminalTypeNodeKind_1.VARIANT_OBJECT, AIngResolutionTerminalTypeNodeKind_1.VARIANT_SCALAR, AIngResolutionTerminalTypeNodeKind_1.VARIANT_VALUE).contains(locScalar.resolutionTerminalTypeNodeKind())
                    && !choiceParents.containsKey(type.identity())) {
                if (!type.inheritedFromTypes().isEmpty())
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00415__VALUE_ALIAS_CANNOT_HAVE_DATAOBJECT_PARENTS, String.valueOf(type.identity())));
                continue;
            }
            var names = outputNames.get(type.identity());
            if(!names.representative().isEmpty())continue;
            String folder=packageFor(names).replace('.', '/')+'/';
            if (targetLanguage.isEmpty() || targetLanguage.equals("java"))
                result.add(new Output("java", folder + names.javaType() + ".java", javaSource(type, types, choiceParents), resolver == null ? null : resolver.identityKey(type.identity()), type));
            if (targetLanguage.isEmpty() || targetLanguage.equals("python"))
                result.add(new Output("python", folder + names.pythonModule() + ".py", pythonSource(type, types, choiceParents), resolver == null ? null : resolver.identityKey(type.identity()), type));
        }
        return List.copyOf(result);
    }

    /**
     * Merge one shared output from schema representations in a single batch.
     * A common getter must be present in all representations with an identical
     * catalog-derived name and compatible return type. Incompatible or missing
     * semantic fields are diagnosed rather than silently dropped or typed as Object.
     * Matching member restrictions are widened without imposing one format's facets.
     *
     * @param path unique output path shared by all representations
     * @param contexts canonical graphs producing that shared path
     * @return single source text for the shared DataObject interface
     * @throws IllegalArgumentException for incompatible group shapes
     */
    public static String mergeCommon(String path, List<CommonProjection> contexts) {
        // Select a stable representative by source content, not manifest order.
        // The common-member intersection itself is independent of this order.
        contexts = contexts.stream().sorted(java.util.Comparator
                .comparing((CommonProjection context) ->
                        !context.type().sourceBindings().containsKey(AIngSourceInputKind_1.XMLDEFS))
                .thenComparing(context -> context.original().sourceText())).toList();
        if (contexts.isEmpty()) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00602__EMPTY_COMMON_PROJECTIONS, String.valueOf(path)));
        var locFirst = contexts.get(0);
        for (var locContext : contexts) {
            if (locContext.type().inheritNongeneratedBusinessParentInterface() != locFirst.type().inheritNongeneratedBusinessParentInterface()
                    || !Objects.equals(locContext.renderer().businessParents.get(locContext.type().identity()),
                                       locFirst.renderer().businessParents.get(locFirst.type().identity())))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00066__CONFLICTING_BUSINESS_PARENT_INHERITANCE_ACROSS_SCHEMA_FORMATS, String.valueOf(path)));
        }
        Map<AIngSourceInputKind_1, AIcDefsCanonicalType> sources = new LinkedHashMap<>();
        for (var context : contexts) {
            for (var kind : context.type().sourceBindings().keySet()) {
                var existing = sources.putIfAbsent(kind, context.type());
                if (existing != null && !existing.equals(context.type()))
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00738__MULTIPLE_DISTINCT_REPRESENTATIONS_OF_ONE_CONTRACT, String.valueOf(path), String.valueOf(kind)));
            }
        }
        // A shared TYPE can represent several schema documents. Preserve each
        // format's own published URL rather than using just the first renderer.
        Map<String, String> publishedUrls = new LinkedHashMap<>();
        for (var context : contexts) {
            for (var entry : context.renderer().publishedSchemaUrls.entrySet()) {
                var previous = publishedUrls.putIfAbsent(entry.getKey(), entry.getValue());
                if (previous != null && !previous.equals(entry.getValue()))
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00097__CONFLICTING_PUBLISHED_SCHEMA_URL_FOR, String.valueOf(path), String.valueOf(entry.getKey())));
            }
        }
        if (contexts.size() == 1) {
            var only = contexts.get(0);
            var renderer = only.renderer().withRepresentations(sources, publishedUrls);
            return only.language().equals("java")
                    ? renderer.javaSource(only.type(), only.declarations(), choiceParents(only.declarations()))
                    : renderer.pythonSource(only.type(), only.declarations(), choiceParents(only.declarations()));
        }
        boolean choices = contexts.stream().allMatch(ctx ->
                ctx.type().structure() instanceof AIcDefsCanonicalElementList group
                && group.composition() == AIngComposition_1.CHOICE);
        if (choices) {
            var first = contexts.get(0);
            var renderer = first.renderer().withRepresentations(sources, publishedUrls);
            return first.language().equals("java")
                    ? renderer.javaSource(first.type(), first.declarations(), choiceParents(first.declarations()))
                    : renderer.pythonSource(first.type(), first.declarations(), choiceParents(first.declarations()));
        }
        for (var context : contexts) {
            if (!(context.type().structure() instanceof AIcDefsCanonicalElementList group)
                    || (group.composition() != AIngComposition_1.ALL
                        && group.composition() != AIngComposition_1.SEQUENCE)) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00739__CANNOT_MERGE_NON_OBJECT_SHARED_TYPE, String.valueOf(path), String.valueOf(context.type().identity())));
            }
        }
        var maps = new ArrayList<Map<String, Member>>();
        for (var context : contexts) {
            Map<String, Member> byName = new LinkedHashMap<>();
            for (var member : context.renderer().members(context.type(),
                    context.declarations(), context.language().equals("java"))) {
                byName.put(member.sourceName(), member);
            }
            maps.add(byName);
        }
        // Neither silent member intersection nor Object/Any fallbacks are
        // permissible in the shared semantic DataObject. Each wire-specific
        // getter must originate from a compatible neutral typed field.
        Set<String> shared = new HashSet<>();
        for (var members : maps) shared.addAll(members.keySet());
        for (String name : shared.stream().sorted().toList()) {
            var absent = new ArrayList<String>();
            for (int index = 0; index < maps.size(); index++) {
                if (!maps.get(index).containsKey(name))
                    absent.add(contexts.get(index).type().origin().toString());
            }
            if (!absent.isEmpty())
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00740__SEMANTIC_FIELD_IS_ABSENT_IN_HARMONIZE_THE_XML_JSON, String.valueOf(path), String.valueOf(name), String.valueOf(absent)));
            Member original = maps.get(0).get(name);
            for (int index = 1; index < maps.size(); index++) {
                Member alternative = maps.get(index).get(name);
                if (!original.getter().equals(alternative.getter())
                        || !original.type().equals(alternative.type())) {
                    if (AInDiagnosticSeverity.TRACE.isLogEnabled()) {
                        for (var locContext : contexts) {
                            AIsCatalogDiagnostics.trace(AIsDefsCodegenDiagnosticIds.Trace.T00004__COMMON_FIELD_MERGE,
                                    String.valueOf(path), name, locContext.type().identity(),
                                    String.valueOf(locContext.type().sourceBindings()),
                                    String.valueOf(locContext.renderer().members(locContext.type(),
                                            locContext.declarations(), locContext.language().equals("java"))));
                        }
                    }
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00741__INCOMPATIBLE_TYPES_FOR_SEMANTIC_FIELD_VERSUS_HARMONIZE_THE_XML, String.valueOf(path), String.valueOf(name), String.valueOf(original.getter()), String.valueOf(original.type()), String.valueOf(alternative.getter()), String.valueOf(alternative.type())));
                }
            }
        }
        var first = contexts.get(0);
        var firstGroup = (AIcDefsCanonicalElementList) first.type().structure();
        List<AIiDefsCanonicalStructure> commonChildren = new ArrayList<>();
        for (var member : firstGroup.children()) {
            String name = member instanceof AIcDefsCanonicalElement element ? element.name()
                    : member instanceof AIcDefsCanonicalCollectionNode list ? list.name()
                    : member instanceof AIcDefsCanonicalMap map ? map.name() : "";
            if (!shared.contains(name)) continue;
            List<AIiDefsCanonicalStructure> counterparts = new ArrayList<>();
            for (var context : contexts) {
                var group = (AIcDefsCanonicalElementList) context.type().structure();
                var matching = group.children().stream().filter(child ->
                        child instanceof AIcDefsCanonicalElement e && e.name().equals(name)
                        || child instanceof AIcDefsCanonicalCollectionNode l && l.name().equals(name)
                        || child instanceof AIcDefsCanonicalMap m && m.name().equals(name))
                        .findFirst().orElseThrow();
                counterparts.add(matching);
            }
            commonChildren.add(commonMember(member, counterparts));
        }
        var mergedGroup = new AIcDefsCanonicalElementList(firstGroup.composition(), commonChildren,
                firstGroup.minItemCount(), firstGroup.maxItemCount(), -1, -1);
        var type = first.type();
        Map<AIngSourceInputKind_1, List<AIcDefsCanonicalSourceBinding>> mergedBindings = new LinkedHashMap<>();
        for (var source : sources.values()) source.sourceBindings().forEach((kind, bindings) -> {
            if (mergedBindings.putIfAbsent(kind, bindings) != null)
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00742__DUPLICATE_REPRESENTATION, String.valueOf(path), String.valueOf(kind)));
        });
        var mergedType = new AIcDefsCanonicalType(type.identity(), type.name(), type.origin(),
                type.pathSegments(), type.inheritedFromTypes(), mergedGroup,
                type.resolutionState(), mergedBindings, type.targetIdentity(),
                type.schemaVersion(), type.description(), type.inheritNongeneratedBusinessParentInterface());
        Map<String, AIcDefsCanonicalType> registry = new LinkedHashMap<>(first.declarations());
        registry.put(mergedType.identity(), mergedType);
        var renderer = first.renderer().withRepresentations(sources, publishedUrls);
        String text = first.language().equals("java")
                ? renderer.javaSource(mergedType, registry, choiceParents(registry))
                : renderer.pythonSource(mergedType, registry, choiceParents(registry));
        return text;
    }

    /**
     * Compute the least restrictive source-neutral scalar constraints.
     * @param candidates equivalent-typed scalar representations
     * @return constraints shared safely across every representation
     */
    private static AIiDefsCanonicalStructure commonScalar(List<AIiDefsCanonicalStructure> candidates) {
        if (candidates.stream().anyMatch(value -> !(value instanceof AIcDefsCanonicalResolutionTerminalTypeNode)))
            return candidates.get(0);
        var scalars = candidates.stream().map(value -> (AIcDefsCanonicalResolutionTerminalTypeNode) value).toList();
        var source = scalars.get(0);
        if (scalars.stream().anyMatch(value -> value.resolutionTerminalTypeNodeKind() != source.resolutionTerminalTypeNodeKind()))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00603__DIFFERENT_RESOLUTION_TERMINAL_TYPE_NODE_KINDS_IN_A_SHARED_GETTER));
        int min = scalars.stream().anyMatch(value -> value.minLength() == -1)
                ? -1 : scalars.stream().mapToInt(AIcDefsCanonicalResolutionTerminalTypeNode::minLength).min().orElse(-1);
        int max = scalars.stream().anyMatch(value -> value.maxLength() == -1)
                ? -1 : scalars.stream().mapToInt(AIcDefsCanonicalResolutionTerminalTypeNode::maxLength).max().orElse(-1);
        String pattern = scalars.stream().allMatch(value -> value.pattern().equals(source.pattern()))
                ? source.pattern() : "";
        String format = scalars.stream().allMatch(value -> value.format().equals(source.format()))
                ? source.format() : "";
        String minimum = scalars.stream().anyMatch(value -> value.minimum().isBlank()) ? ""
                : scalars.stream().map(AIcDefsCanonicalResolutionTerminalTypeNode::minimum)
                    .min((a, b) -> new java.math.BigDecimal(a).compareTo(new java.math.BigDecimal(b))).orElse("");
        String maximum = scalars.stream().anyMatch(value -> value.maximum().isBlank()) ? ""
                : scalars.stream().map(AIcDefsCanonicalResolutionTerminalTypeNode::maximum)
                    .max((a, b) -> new java.math.BigDecimal(a).compareTo(new java.math.BigDecimal(b))).orElse("");
        boolean exclusiveMinimum = !minimum.isBlank() && scalars.stream().allMatch(value ->
                value.minimum().equals(minimum) && value.exclusiveMinimum());
        boolean exclusiveMaximum = !maximum.isBlank() && scalars.stream().allMatch(value ->
                value.maximum().equals(maximum) && value.exclusiveMaximum());
        String multiple = scalars.stream().allMatch(value -> value.multipleOf().equals(source.multipleOf()))
                ? source.multipleOf() : "";
        return new AIcDefsCanonicalResolutionTerminalTypeNode(source.resolutionTerminalTypeNodeKind(), format, min, max, pattern,
                minimum, maximum, exclusiveMinimum, exclusiveMaximum, multiple);
    }

    /**
     * Strip source-specific wire annotations and intersect shared constraints.
     * @param member first representation's common member
     * @param candidates same named member from every representation
     * @return source-neutral typed member
     */
    private static AIiDefsCanonicalStructure commonMember(AIiDefsCanonicalStructure member,
            List<AIiDefsCanonicalStructure> candidates) {
        if (member instanceof AIcDefsCanonicalElement first && candidates.stream().allMatch(
                item -> item instanceof AIcDefsCanonicalElement)) {
            var values = candidates.stream().map(item -> (AIcDefsCanonicalElement) item).toList();
            var structures = values.stream().map(AIcDefsCanonicalElement::structure).toList();
            int min = values.stream().mapToInt(AIcDefsCanonicalElement::minItemCount).min().orElse(0);
            int max = values.stream().anyMatch(value -> value.maxItemCount() == -1) ? -1
                    : values.stream().mapToInt(AIcDefsCanonicalElement::maxItemCount).max().orElse(-1);
            boolean sameDefault = values.stream().allMatch(value ->
                    value.defaultKind().equals(first.defaultKind())
                    && value.defaultValue().equals(first.defaultValue()));
            boolean emptyAllowed = values.stream().anyMatch(AIcDefsCanonicalElement::isEmptyAllowed);
            var xml = values.stream().map(AIcDefsCanonicalElement::xmlWire)
                    .filter(Objects::nonNull).findFirst().orElse(null);
            var locStructure = structures.stream().allMatch(aStructure -> aStructure instanceof AIcDefsCanonicalCollectionNode)
                    ? commonMember(first.structure(), structures) : commonScalar(structures);
            return new AIcDefsCanonicalElement(first.name(), locStructure, first.keyDefinitions(),
                    Map.of(), min, max, first.description(), xml,
                    sameDefault ? first.defaultKind() : "", sameDefault ? first.defaultValue() : "",
                    emptyAllowed, first.elementKind(), values.stream().anyMatch(AIcDefsCanonicalElement::isNullAllowed));
        }
        if (member instanceof AIcDefsCanonicalCollectionNode first && candidates.stream().allMatch(
                item -> item instanceof AIcDefsCanonicalCollectionNode)) {
            var values = candidates.stream().map(item -> (AIcDefsCanonicalCollectionNode) item).toList();
            int min = values.stream().mapToInt(AIcDefsCanonicalCollectionNode::minItemCount).min().orElse(0);
            int max = values.stream().anyMatch(value -> value.maxItemCount() == -1) ? -1
                    : values.stream().mapToInt(AIcDefsCanonicalCollectionNode::maxItemCount).max().orElse(-1);
            var xml = values.stream().map(AIcDefsCanonicalCollectionNode::xmlWire)
                    .filter(Objects::nonNull).findFirst().orElse(null);
            return new AIcDefsCanonicalCollectionNode(first.name(), first.item(), min, max, first.keyDefinitions(),
                    xml, values.stream().allMatch(AIcDefsCanonicalCollectionNode::uniqueItems));
        }
        return member;
    }

    /**
     * Exposes every ordered output declaration, including embedded synthetic
     * variants, for the external catalog naming phase. This method never
     * invents class identifiers or modifies the canonical graph.
     *
     * @param roots normalized, reference-linked top-level type declarations
     * @return unmodifiable ordered set of output TYPE definitions
     * @throws IllegalArgumentException when a nested canonical identity conflicts
     */
    public static List<AIcDefsCanonicalType> declarations(List<AIcDefsCanonicalType> roots) {
        Objects.requireNonNull(roots, "roots");
        Map<String, AIcDefsCanonicalType> registry = new LinkedHashMap<>();
        for (var type : roots) collect(type, registry);
        return List.copyOf(registry.values());
    }

    /**
     * Collects an embedded synthetic type exactly once and detects inconsistent aliases.
     *
     * @param node canonical node under traversal
     * @param result mutable insertion-order identity registry
     */
    private static void collect(AIiDefsCanonicalStructure node, Map<String, AIcDefsCanonicalType> result) {
        if (node instanceof AIcDefsCanonicalType type) {
            if (type.resolutionState() != AIngResolutionState_1.RESOLVED) {
                throw AIsCatalogDiagnostics.fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00052__UNRESOLVED_CANONICAL_TYPE, new String[]{String.valueOf(type.identity())});
            }
            if (!type.targetIdentity().isBlank()) return;
            var previous = result.putIfAbsent(type.identity(), type);
            if (previous != null) {
                if (!previous.equals(type)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00604__CONFLICTING_CANONICAL_IDENTITY, String.valueOf(type.identity())));
                return;
            }
            collect(type.structure(), result);
        } else if (node instanceof AIcDefsCanonicalElementList group) {
            for (var child : group.children()) collect(child, result);
        } else if (node instanceof AIcDefsCanonicalElement member) {
            collect(member.structure(), result);
        } else if (node instanceof AIcDefsCanonicalCollectionNode list) {
            collect(list.item(), result);
        } else if (node instanceof AIcDefsCanonicalMap map) {
            collect(map.keyType(), result);
            collect(map.valueType(), result);
        } else if (!(node instanceof AIcDefsCanonicalResolutionTerminalTypeNode) && !(node instanceof AIcDefsCanonicalEnum)) {
            throw AIsCatalogDiagnostics.fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00053__UNSUPPORTED_CANONICAL_STRUCTURE, new String[]{String.valueOf(node)});
        }
    }

    /**
     * Computes ownership of first-class closed variants and validates
     * every exclusive choice before generating any target-language source.
     *
     * @param types ordered registry of explicit and embedded synthetic types
     * @return canonical variant ID to its sealed parent type ID
     * @throws UnsupportedOperationException for unsupported nested choice structures
     * @throws IllegalArgumentException for ambiguous or dangling variant ownership
     */
    private static Map<String, String> choiceParents(Map<String, AIcDefsCanonicalType> types) {
        Map<String, String> result = new LinkedHashMap<>();
        for (var owner : types.values()) {
            if (!(owner.structure() instanceof AIcDefsCanonicalElementList group) ||
                    group.composition() != AIngComposition_1.CHOICE) continue;
            if (group.minItemCount() != 1 || group.maxItemCount() != 1 || !owner.inheritedFromTypes().isEmpty()) {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00605__CHOICE_GROUP_OCCURRENCES_INHERITANCE_UNSUPPORTED, String.valueOf(owner.identity())));
            }
            if (group.children().isEmpty()) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00606__EMPTY_CHOICE, String.valueOf(owner.identity())));
            for (var child : group.children()) {
                if (!(child instanceof AIcDefsCanonicalElement element) ||
                        !(element.structure() instanceof AIcDefsCanonicalType variant) ||
                        !variant.targetIdentity().isEmpty() || element.minItemCount() != 0 || element.maxItemCount() != 1) {
                    throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00607__CHOICE_REQUIRES_NAMED_EXCLUSIVE_VARIANTS, String.valueOf(owner.identity())));
                }
                if (!(variant.structure() instanceof AIcDefsCanonicalResolutionTerminalTypeNode) &&
                        !(variant.structure() instanceof AIcDefsCanonicalElementList object &&
                        (object.composition() == AIngComposition_1.SEQUENCE ||
                         object.composition() == AIngComposition_1.ALL))) {
                    throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00608__UNSUPPORTED_CHOICE_VARIANT, String.valueOf(variant.identity())));
                }
                if (!variant.inheritedFromTypes().isEmpty() || !types.containsKey(variant.identity())) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00419__INVALID_CHOICE_VARIANT, String.valueOf(variant.identity())));
                }
                if (result.putIfAbsent(variant.identity(), owner.identity()) != null) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00609__CHOICE_VARIANT_HAS_MULTIPLE_OWNERS, String.valueOf(variant.identity())));
                }
            }
        }
        return Map.copyOf(result);
    }

    /**
     * One source key translated into runtime semantic paths (not arbitrary XPath).
     *
     * @param name identity of the XSD key or unique constraint
     * @param fields source-ordered semantic paths for runtime field extraction
     * @param required whether incomplete composite keys are forbidden
     */
    private record IndexKey(String name, List<String> fields, boolean required) { }

    /**
     * Converts the safe direct-child XPath subset to the SDO's field path format.
     * Descendant selectors, namespaces and predicates need a namespace-aware
     * resolver and are rejected rather than silently converted incorrectly.
     *
     * @param list directly indexed canonical COLLECTION
     * @param types resolved declared and synthetic model types
     * @return runtime key definitions in source order
     * @throws UnsupportedOperationException if any XPath cannot be resolved safely
     * @throws IllegalArgumentException if a definition lacks fields
     */
    /** One declared key whose selector is relative to the referencing element. */
    private record ScopedKey(String selector, IndexKey index) { }

    /**
     * Resolve keys through an existing named TYPE without ever projecting a new
     * nominal TYPE. Only a temporary COLLECTION descriptor is used for validation.
     * @param element referencing element carrying occurrence-local constraints
     * @param types fully resolved canonical declarations
     * @return semantic index descriptions grouped by selected direct list
     */
    private List<ScopedKey> scopedIndexKeys(AIcDefsCanonicalElement element,
            Map<String, AIcDefsCanonicalType> types) {
        if (element.keyDefinitions().isEmpty()) return List.of();
        if (!(element.structure() instanceof AIcDefsCanonicalType reference))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00610__SCOPED_XSD_KEY_REQUIRES_NAMED_OBJECT_TYPE, String.valueOf(element.name())));
        String identity = reference.targetIdentity().isEmpty() ? reference.identity() : reference.targetIdentity();
        AIcDefsCanonicalType resolved = types.get(identity);
        if (resolved == null || !(resolved.structure() instanceof AIcDefsCanonicalElementList group))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00611__UNRESOLVED_SCOPED_XSD_KEY_OWNER_TYPE_AT, String.valueOf(identity), String.valueOf(element.name())));
        List<ScopedKey> result = new ArrayList<>();
        for (var key : element.keyDefinitions()) {
            String selector = key.selector().startsWith("./") ? key.selector().substring(2) : key.selector();
            AIcDefsCanonicalCollectionNode matched = null;
            for (var child : group.children()) {
                AIcDefsCanonicalCollectionNode locList = null;
                if (child instanceof AIcDefsCanonicalElement locField && locField.name().equals(selector)
                        && locField.structure() instanceof AIcDefsCanonicalCollectionNode locCollection) {
                    locList = locCollection;
                } else if (child instanceof AIcDefsCanonicalCollectionNode locCollection && locCollection.name().equals(selector)) {
                    locList = locCollection;
                }
                if (locList != null) {
                    if (matched != null) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00612__AMBIGUOUS_XSD_KEY_SELECTOR, String.valueOf(selector)));
                    matched = locList;
                }
            }
            if (matched == null) throw new IllegalArgumentException(
                    AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00613__MISSING_REPEATED_MEMBER_IN_NAMED_TYPE, String.valueOf(selector), String.valueOf(identity)));
            var view = new AIcDefsCanonicalCollectionNode(selector, matched.item(),
                    matched.minItemCount(), matched.maxItemCount(), List.of(key), matched.xmlWire());
            for (var index : indexKeys(view, types)) result.add(new ScopedKey(selector, index));
        }
        return List.copyOf(result);
    }

    private List<IndexKey> indexKeys(AIcDefsCanonicalCollectionNode list,
            Map<String, AIcDefsCanonicalType> types) {
        if (list.keyDefinitions().isEmpty()) return List.of();
        if (list.minItemCount() != 0 || list.maxItemCount() != -1) {
            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00614__INDEXED_LIST_CARDINALITY_UNSUPPORTED, String.valueOf(list.name())));
        }
        if (!(list.item() instanceof AIcDefsCanonicalType)) {
            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00615__INDEXED_LIST_REQUIRES_NAMED_TYPE_ELEMENTS, String.valueOf(list.name())));
        }
        List<IndexKey> keys = new ArrayList<>();
        for (var key : list.keyDefinitions()) {
            String selector = key.selector().startsWith("./")
                    ? key.selector().substring(2) : key.selector();
            if (!selector.equals(list.name())) {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00616__INDEXED_LIST_SELECTOR_MUST_NAME_ITS_DIRECT_CHILD, String.valueOf(key.selector())));
            }
            if (key.fields().isEmpty()) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00617__INDEXED_LIST_KEY_REQUIRES_FIELDS, String.valueOf(key.identifier())));
            List<String> fields = new ArrayList<>();
            for (var xpath : key.fields()) {
                String relative = xpath.startsWith("./") ? xpath.substring(2) : xpath;
                String[] segments = relative.split("/", -1);
                List<String> names = new ArrayList<>();
                boolean attributeTerminal = false;
                for (int i = 0; i < segments.length; i++) {
                    String segment = segments[i];
                    if (segment.startsWith("@")) {
                        if (i != segments.length - 1)
                            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00618__XML_XPATH_ATTRIBUTE_MUST_BE_TERMINAL, String.valueOf(xpath)));
                        attributeTerminal = true;
                        segment = segment.substring(1);
                    }
                    if (!segment.matches("[A-Za-z_][A-Za-z0-9_-]*")) {
                        throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00619__NAMESPACE_PREDICATE_AXIS_IN_INDEXED_LIST_XPATH_NEEDS_A, String.valueOf(xpath)));
                    }
                    names.add(segment);
                }
                String normalized = String.join(".", names);
                validateIndexPath(list.item(), normalized, types, attributeTerminal);
                fields.add(normalized);
            }
            if (new HashSet<>(fields).size() != fields.size()) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00620__DUPLICATE_NORMALIZED_INDEX_KEY_FIELDS, String.valueOf(key.identifier())));
            }
            keys.add(new IndexKey(key.identifier(), List.copyOf(fields), key.required()));
        }
        return List.copyOf(keys);
    }

    /**
     * Resolves named canonical references without traversing object recursion.
     *
     * @param node nested structure or TYPE reference
     * @param types known declared and synthetic types
     * @return effective structure of this one TYPE
     */
    /**
     * Ensures a translated index path refers to an actual scalar member chain.
     *
     * @param item indexed list element
     * @param path semantic dot-separated field path
     * @param types named TYPE registry for reference resolution
     * @throws IllegalArgumentException for missing or ambiguous members
     * @throws UnsupportedOperationException for complex or untyped key values
     */
    private void validateIndexPath(AIiDefsCanonicalStructure item, String path,
            Map<String, AIcDefsCanonicalType> types, boolean attributeTerminal) {
        String[] components = path.split("\\.", -1);
        AIiDefsCanonicalStructure node = item;
        for (int index = 0; index < components.length; index++) {
            var original = node;
            node = indexResolver(types).resolveStructure(node);
            if (!(node instanceof AIcDefsCanonicalElementList group) ||
                    group.composition() == AIngComposition_1.CHOICE) {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00622__INDEXED_LIST_PATH_CROSSES_A_NON_OBJECT, String.valueOf(path)));
            }
            AIcDefsCanonicalElement match = null;
            for (var element : indexResolver(types).effectiveFields(original)) {
                if (element.name().equals(components[index])) {
                    if (match != null) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00384__UNRESOLVED_OR_AMBIGUOUS_INDEXED_LIST_FIELD_PATH, String.valueOf(path)));
                    match = element;
                }
            }
            if (match == null) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00384__UNRESOLVED_OR_AMBIGUOUS_INDEXED_LIST_FIELD_PATH, String.valueOf(path)));
            node = match.structure();
            if (index == components.length - 1) {
                var wire = match.xmlWire();
                boolean isAttribute = wire != null && wire.valueKind() == AIngXmlWireNameValueKind_1.ATTRIBUTE;
                if (attributeTerminal != isAttribute && wire != null) throw new IllegalArgumentException(
                        AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00625__INDEXED_XML_PATH_ATTRIBUTE_MISMATCH, String.valueOf(path)));
                node = indexResolver(types).resolveStructure(node);
                if (!(node instanceof AIcDefsCanonicalResolutionTerminalTypeNode) && !(node instanceof AIcDefsCanonicalEnum)) {
                    throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00626__INDEX_MUST_RESOLVE_TO_A_TYPED_SCALAR, String.valueOf(path)));
                }
                if (node instanceof AIcDefsCanonicalResolutionTerminalTypeNode scalar &&
                        (scalar.resolutionTerminalTypeNodeKind() == AIngResolutionTerminalTypeNodeKind_1.UNKNOWN ||
                         scalar.resolutionTerminalTypeNodeKind() == AIngResolutionTerminalTypeNodeKind_1.NULL)) {
                    throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00627__UNINDEXABLE_RESOLUTION_TERMINAL_TYPE_NODE_KIND_AT, String.valueOf(path)));
                }
                boolean virtualMapKey = match.sourceBindings().values().stream()
                        .flatMap(List::stream)
                        .anyMatch(binding -> "synthetic_map_key".equals(binding.representationKind()));
                if (virtualMapKey &&
                        (node instanceof AIcDefsCanonicalResolutionTerminalTypeNode scalar
                            && scalar.resolutionTerminalTypeNodeKind() != AIngResolutionTerminalTypeNodeKind_1.STRING ||
                         node instanceof AIcDefsCanonicalEnum enumeration
                            && enumeration.baseScalarType() != AIngResolutionTerminalTypeNodeKind_1.STRING)) {
                    throw new UnsupportedOperationException(
                            AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00412__JSON_YAML_PROPERTYNAMES_KEYS_MUST_RESOLVE_TO_STRING_OR, String.valueOf(path)));
                }
            }
        }
    }

    /**
     * Finds source COLLECTION metadata for a contract member without inventing a wrapper.
     *
     * @param type owning TYPE
     * @param member source member name
     * @return source COLLECTION, or null when this field is not a direct COLLECTION
     */
    private static AIcDefsCanonicalCollectionNode directList(AIcDefsCanonicalType type, String member) {
        if (!(type.structure() instanceof AIcDefsCanonicalElementList group)) return null;
        for (var entry : group.children()) {
            if (entry instanceof AIcDefsCanonicalCollectionNode list && list.name().equals(member)) return list;
            if (entry instanceof AIcDefsCanonicalElement element && element.name().equals(member)
                    && element.structure() instanceof AIcDefsCanonicalCollectionNode list) return list;
        }
        return null;
    }

    /**
     * Canonicalizes a member/key pair into an unambiguous Java constant identifier.
     * This helper is intentionally identical in meaning to the Python emitter.
     *
     * @param field XML repeated child element name
     * @param key local XSD identity constraint name
     * @return normalized KEY_ID___ constant identifier
     * @throws IllegalArgumentException when either name has no usable lexical words
     */
    private String keyConstant(String field, String key, boolean aJava) {
        return identifier(naming.render("key_id_constant", key, Map.of()), aJava);
    }

    /**
     * Plans every key constant before rendering in either target technology.
     *
     * @param type owning canonical object type
     * @param types resolved canonical type registry
     * @return source-ordered scoped symbol to original key or field identity
     * @throws IllegalArgumentException on normalized naming collisions
     */
    private Map<String, String> keyConstants(AIcDefsCanonicalType type,
            Map<String, AIcDefsCanonicalType> types, boolean aJava) {
        Map<String, String> result = new LinkedHashMap<>();
        if (!(type.structure() instanceof AIcDefsCanonicalElementList group)) return result;
        // Schema names and SDO semantic names are separate contracts.
        for (var member : members(type, types, aJava)) {
            String dataName = member.sourceName();
            String getter = member.getter();
            String semanticName = getter.startsWith("get") ? getter.substring(3)
                    : getter.startsWith("_get") ? getter.substring(4) : null;
            registerFieldConstant(result, type, "data_field_name_constant", dataName, aJava);
            if (semanticName != null)
                registerFieldConstant(result, type, "semantic_field_name_constant", semanticName, aJava);
        }
        for (var member : group.children()) {
            List<IndexKey> defined;
            String owner;
            if (member instanceof AIcDefsCanonicalCollectionNode list) {
                defined = indexKeys(list, types);
                owner = list.name();
            } else if (member instanceof AIcDefsCanonicalElement element
                    && element.structure() instanceof AIcDefsCanonicalCollectionNode list) {
                defined = indexKeys(list, types);
                owner = element.name();
            } else if (member instanceof AIcDefsCanonicalElement element && !element.keyDefinitions().isEmpty()) {
                defined = scopedIndexKeys(element, types).stream().map(ScopedKey::index).toList();
                owner = element.name();
            } else continue;
            for (var key : defined) {
                String symbol = keyConstant(owner, key.name(), aJava);
                String prior = result.putIfAbsent(symbol, key.name());
                if (prior != null && !prior.equals(key.name()))
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00629__CONFLICTING_KEY_ID_CONSTANT_IN, String.valueOf(type.identity()), String.valueOf(symbol)));
                for (String path : key.fields()) {
                    String fieldSymbol = identifier(naming.render("data_field_name_constant", path, Map.of()), aJava);
                    String former = result.putIfAbsent(fieldSymbol, path);
                    if (former != null && !former.equals(path))
                        throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00630__CONFLICTING_KEY_FIELD_CONSTANT_IN, String.valueOf(type.identity()), String.valueOf(fieldSymbol)));
                }
            }
        }
        return result;
    }

    private void registerFieldConstant(Map<String, String> result, AIcDefsCanonicalType type,
            String role, String value, boolean aJava) {
        String symbol = identifier(naming.render(role, value, Map.of()), aJava);
        String prior = result.putIfAbsent(symbol, value);
        if (prior != null && !prior.equals(value))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00628__CONFLICTING_FIELD_CONSTANT_IN, String.valueOf(type.identity()), String.valueOf(symbol)));
    }

    /**
     * An output member with resolved methods and parameter types.
     *
     * @param sourceName original schema field name
     * @param getter configured getter method name
     * @param setter configured setter method name
     * @param type target-specific member type
     * @param minimum minimum occurrences
     * @param maximum maximum occurrences
     * @param description source documentation
     */
    private static boolean variantNullable(AIcDefsCanonicalType type, String name) {
        return ((AIcDefsCanonicalElementList) type.structure()).children().stream()
                .anyMatch(child -> child instanceof AIcDefsCanonicalElement field
                        && field.name().equals(name) && field.isNullAllowed());
    }

    /** Element-only XML projections inherit ordinary getters; keys may narrow a collection. */
    private static boolean inheritsXmlMember(AIcDefsCanonicalType aType, String aName) {
        if (aType.inheritedFromTypes().size() != 1
                || !aType.sourceBindings().keySet().equals(Set.of(AIngSourceInputKind_1.XMLDEFS))
                || aType.sourceBindings().get(AIngSourceInputKind_1.XMLDEFS).stream()
                    .noneMatch(b -> b.representationKind().equals("xs:element"))
                || !(aType.structure() instanceof AIcDefsCanonicalElementList locGroup)) return false;
        return locGroup.children().stream().noneMatch(c ->
                c instanceof AIcDefsCanonicalElement e && e.name().equals(aName)
                    && (!e.keyDefinitions().isEmpty() || e.structure() instanceof AIcDefsCanonicalCollectionNode locCollection
                        && !locCollection.keyDefinitions().isEmpty())
                || c instanceof AIcDefsCanonicalCollectionNode l && l.name().equals(aName) && !l.keyDefinitions().isEmpty());
    }

    private record Member(String sourceName, String getter, String setter, String type,
            int minimum, int maximum, String description) { }

    /**
     * Converts a supported source structure into the corresponding typed method contracts.
     *
     * @param type owning type
     * @param types all available resolved canonical symbols
     * @param javaTarget whether the requested syntax is Java rather than Python
     * @return source-ordered members with lossless type signatures
     */
    private List<Member> members(AIcDefsCanonicalType type, Map<String, AIcDefsCanonicalType> types, boolean javaTarget) {
        if (!(type.structure() instanceof AIcDefsCanonicalElementList group)) {
            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00631__ONLY_OBJECT_AND_TOP_LEVEL_ENUM_SUPPORTED, String.valueOf(type.identity())));
        }
        if ((group.composition() != AIngComposition_1.SEQUENCE &&
                group.composition() != AIngComposition_1.ALL) ||
                group.minItemCount() != 1 || group.maxItemCount() != 1) {
            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00632__CHOICE_GROUP_CARDINALITY_EMISSION_NEEDS_A_DEDICATED_BACKEND, String.valueOf(type.identity())));
        }
        List<Member> result = new ArrayList<>();
        Set<String> methods = new HashSet<>();
        for (var entry : group.children()) {
            String field;
            AIiDefsCanonicalStructure structure;
            int minimum;
            int maximum;
            String description;
            if (entry instanceof AIcDefsCanonicalElement element) {
                if (element.maxItemCount() != 1) {
                    throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00633__IDENTITY_REPEATED_FIELD_EMISSION_NEEDS_EXTENDED_BACKEND, String.valueOf(type.identity()), String.valueOf('/'), String.valueOf(element.name())));
                }
                field = element.name();
                structure = element.structure();
                minimum = element.minItemCount();
                maximum = element.maxItemCount();
                description = element.description();
            } else if (entry instanceof AIcDefsCanonicalCollectionNode list) {
                /* A direct XSD repeated particle is COLLECTION, not ELEMENT(COLLECTION).
                 * Keep the collection's original bounds; typed() rejects all
                 * bounds which the current emitter cannot represent safely. */
                if (list.name().isBlank()) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00435__UNNAMED_DIRECT_LIST_INSIDE, String.valueOf(type.identity())));
                }
                field = list.name();
                structure = list;
                minimum = list.minItemCount();
                maximum = list.maxItemCount();
                description = "";
            } else if (entry instanceof AIcDefsCanonicalMap map &&
                    map.mapKind() == AIngMapKind_1.INTEGRATED_PROPERTY_MAP) {
                field = map.name();
                structure = map;
                minimum = 0;
                maximum = -1;
                description = "";
            } else {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00634__UNSUPPORTED_OBJECT_CHILD, String.valueOf(entry.kind())));
            }
            boolean virtualKey = entry instanceof AIcDefsCanonicalElement element
                    && element.sourceBindings().values().stream().flatMap(List::stream)
                    .anyMatch(binding -> "synthetic_map_key".equals(binding.representationKind()));
            boolean virtualValue = entry instanceof AIcDefsCanonicalElement element
                    && element.sourceBindings().values().stream().flatMap(List::stream)
                    .anyMatch(binding -> "synthetic_map_value".equals(binding.representationKind()));
            var locCollection = defaultCollection(structure, types);
            String getterRole = virtualKey ? "multi_mapped_list_key_synthetic_getter"
                    : virtualValue ? "multi_mapped_list_value_synthetic_getter"
                    : locCollection != null ? (locCollection.uniqueItems() ? "set_getter" : "list_getter") : "standard_getter";
            String getter = identifier(naming.render(getterRole, field, Map.of()), javaTarget);
            String setter = identifier(naming.render("standard_setter", field, Map.of()), javaTarget);
            if (getter.equals(setter) || !methods.add(getter) || !methods.add(setter)) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00635__DUPLICATE_GETTER_SETTER_IN, String.valueOf(type.identity()), String.valueOf('/'), String.valueOf(field)));
            }
            String resolvedType = typed(structure, types, javaTarget, type.identity() + '/' + field);
            if (locCollection != null
                    && scopedIndexedMembers.contains(type.identity() + "#" + field)) {
                String itemType = typed(locCollection.item(), types, javaTarget, type.identity() + '/' + field + "/items");
                resolvedType = locCollection.uniqueItems() ? (javaTarget ? "eu.algites.lib.common.set.AIiMultiMappedSet<? extends " + itemType + ">" : "AIiMultiMappedSet[" + itemType + "]") : javaTarget ? "eu.algites.lib.common.list.AIiMultiMappedList<"
                        + "? extends " + itemType + ">"
                        : "AIiMultiMappedList[" + itemType + "]";
            }
            result.add(new Member(field, getter, setter, resolvedType,
                    minimum, maximum, description));
        }
        return List.copyOf(result);
    }

    /**
     * Resolves one nested field type without coercing unsupported semantics to {@code ANY}.
     *
     * @param node canonical source value
     * @param types valid identity references
     * @param javaTarget whether to use Java rather than Python syntax
     * @param context full semantic path for diagnostics
     * @return Java/Python type expression
     */
    private String typed(AIiDefsCanonicalStructure node, Map<String, AIcDefsCanonicalType> types,
            boolean javaTarget, String context) {
        if (node instanceof AIcDefsCanonicalType reference) {
            String key = reference.targetIdentity().isEmpty() ? reference.identity() : reference.targetIdentity();
            if (!types.containsKey(key)) {
                var locExternal = externalContract(key);
                if (locExternal != null) return javaTarget ? locExternal.javaType() : locExternal.pythonType();
                throw AIsCatalogDiagnostics.fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00054__UNKNOWN_REFERENCED_TYPE_AT, new String[]{String.valueOf(key), String.valueOf(context)});
            }
            var declaration = types.get(key);
            if (declaration.structure() instanceof AIcDefsCanonicalCollectionNode || declaration.structure() instanceof AIcDefsCanonicalResolutionTerminalTypeNode) {
                return typed(declaration.structure(), types, javaTarget, context);
            }
            var names = outputNames.get(key);
            return javaTarget ? javaRef(names) : (context.startsWith(key + "/") ? names.pythonType() : pythonRef(names));
        }
        if (node instanceof AIcDefsCanonicalResolutionTerminalTypeNode scalar) {
            if (!scalar.format().isEmpty() && scalar.resolutionTerminalTypeNodeKind() != AIngResolutionTerminalTypeNodeKind_1.STRING
                    && scalar.resolutionTerminalTypeNodeKind() != AIngResolutionTerminalTypeNodeKind_1.URI
                    && scalar.resolutionTerminalTypeNodeKind() != AIngResolutionTerminalTypeNodeKind_1.INTEGER
                    && scalar.resolutionTerminalTypeNodeKind() != AIngResolutionTerminalTypeNodeKind_1.NUMBER && scalar.resolutionTerminalTypeNodeKind() != AIngResolutionTerminalTypeNodeKind_1.VARIANT_OBJECT) {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00636__UNSUPPORTED_SCALAR_FORMAT_AT, String.valueOf(scalar.format()), String.valueOf(context)));
            }
            return switch (scalar.resolutionTerminalTypeNodeKind()) {
                case STRING -> javaTarget ? "String" : "str";
                case URI -> javaTarget ? "java.net.URI" : "AIcUri";
                case INTEGER -> javaTarget ? "Long" : "int";
                case NUMBER -> javaTarget ? "Double" : "float";
                case BOOLEAN -> javaTarget ? "Boolean" : "bool";
                case VARIANT_OBJECT -> javaTarget ? "eu.algites.lib.data.dataobject.AIiVariantDataObject" : "AIiVariantDataObject";
                case VARIANT_VALUE -> javaTarget ? "eu.algites.lib.data.dataobject.AIiVariantValue" : "AIiVariantValue";
                case VARIANT_SCALAR -> javaTarget ? "eu.algites.lib.common.scalar.AIiVariantScalar" : "AIiVariantScalar";
                case UNKNOWN -> throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00395__UNKNOWN_TYPE_CANNOT_BE_EMITTED_AS_A_PUBLIC, String.valueOf(context), String.valueOf((javaTarget ? "Java" : "Python"))));
                default -> throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00637__UNREPRESENTABLE_SCALAR_AT, String.valueOf(scalar.resolutionTerminalTypeNodeKind()), String.valueOf(context)));
            };
        }
        if (node instanceof AIcDefsCanonicalCollectionNode list) {
            indexKeys(list, types);
            // Bounds apply to the list items, not to the existence of the
            // containing property. Both emitted field metadata and the list
            // constraints annotation preserve them independently.
            String value = typed(list.item(), types, javaTarget, context + "/items");
            if (list.uniqueItems()) {
                String locKind = list.keyDefinitions().isEmpty() ? "AIiBoundedSet" : "AIiMultiMappedSet";
                return javaTarget ? "eu.algites.lib.common.set." + locKind + "<? extends " + value + ">" : locKind + "[" + value + "]";
            }
            if (!list.keyDefinitions().isEmpty()) {
                return javaTarget ? "eu.algites.lib.common.list.AIiMultiMappedList<"
                        + "? extends " + value + ">"
                        : "AIiMultiMappedList[" + value + "]";
            }
            return javaTarget ? "eu.algites.lib.common.list.AIiBoundedList<? extends " + value + ">" : "AIiBoundedList[" + value + "]";
        }
        if (node instanceof AIcDefsCanonicalMap map) {
            String key = typed(map.keyType(), types, javaTarget, context + "/key");
            String value = typed(map.valueType(), types, javaTarget, context + "/value");
            return javaTarget ? "java.util.Map<" + (commonProjection ? "? extends " : "")
                    + key + ", " + "? extends " + value + ">"
                    : "dict[" + key + ", " + value + "]";
        }
        throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00638__INLINE_REQUIRES_NAMED_TYPE_AT, String.valueOf(node.kind()), String.valueOf(context)));
    }

    /**
     * Renders the native Java contract of one declaration.
     *
     * @param type linked canonical type
     * @param types complete identity registry
     * @return full Java source file
     */
    /** Recover the schema structure owning a direct getter, following validated TYPE references.
     * @param type source declaration
     * @param fieldName logical member name
     * @param types all linked declarations
     * @return canonical constrained value, or null when there is no matching field
     */
    private AIiDefsCanonicalStructure constrainedValue(AIcDefsCanonicalType type, String fieldName,
            Map<String, AIcDefsCanonicalType> types) {
        if (!(type.structure() instanceof AIcDefsCanonicalElementList parent)) return null;
        AIiDefsCanonicalStructure value = null;
        for (var member : parent.children()) {
            if (member instanceof AIcDefsCanonicalElement element && element.name().equals(fieldName))
                value = element.structure();
            if (member instanceof AIcDefsCanonicalCollectionNode list && list.name().equals(fieldName))
                value = list;
        }
        var visited = new java.util.HashSet<String>();
        while (value instanceof AIcDefsCanonicalType reference) {
            String identity = reference.targetIdentity().isEmpty() ? reference.identity() : reference.targetIdentity();
            if (!visited.add(identity)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00639__RECURSIVE_CONSTRAINED_TYPE, String.valueOf(identity)));
            AIcDefsCanonicalType target = types.get(identity);
            if (target == null && externalContract(identity) != null) return null;
            if (target == null) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00640__MISSING_CONSTRAINED_TYPE, String.valueOf(identity)));
            value = target.structure();
        }
        return value;
    }

    private AIcDefsCanonicalType defaultEnumType(AIiDefsCanonicalStructure aValue,
            Map<String, AIcDefsCanonicalType> aTypes) {
        var locVisited = new HashSet<String>();
        AIcDefsCanonicalType locType = null;
        while (aValue instanceof AIcDefsCanonicalType locReference) {
            String locIdentity = locReference.targetIdentity().isEmpty() ? locReference.identity() : locReference.targetIdentity();
            if (!locVisited.add(locIdentity) || !aTypes.containsKey(locIdentity)) break;
            locType = aTypes.get(locIdentity);
            aValue = locType.structure();
        }
        return aValue instanceof AIcDefsCanonicalEnum && locType != null && outputNames.containsKey(locType.identity()) ? locType : null;
    }

    private String defaultArgument(AIiDefsCanonicalStructure aValue, Map<String, AIcDefsCanonicalType> aTypes,
            String aWire, String aTypeName, boolean aJava) {
        var locType = defaultEnumType(aValue, aTypes);
        if (locType != null && locType.structure() instanceof AIcDefsCanonicalEnum locEnum) {
            if (locEnum.values().stream().noneMatch(aItem -> aItem.wireValue().equals(aWire)))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00393__INVALID_ENUM_DEFAULT_AT, String.valueOf(aWire), String.valueOf(locType.identity())));
            String locRole = (locEnum.baseScalarType() == AIngResolutionTerminalTypeNodeKind_1.STRING || locEnum.baseScalarType() == AIngResolutionTerminalTypeNodeKind_1.URI) ? "string_enum_item" : "non_string_enum_item";
            String locSymbol = identifier(naming.render(locRole, aWire, Map.of()), aJava);
            String locContainer = identifier(naming.render("const_container_interface", locType.name(), Map.of()), aJava);
            return aTypeName + "." + locContainer + "." + identifier(naming.render("enum_item_code_constant", locSymbol, Map.of()), aJava);
        }
        return aJava ? javaString(aWire) : pyString(aWire);
    }

    private void appendPythonXmlField(StringBuilder result, AIcDefsCanonicalType type,
            String name, Map<String, AIcDefsCanonicalType> types) {
        if (!(type.structure() instanceof AIcDefsCanonicalElementList group)) return;
        for (var child : group.children()) {
            String memberName = child instanceof AIcDefsCanonicalElement element ? element.name()
                    : child instanceof AIcDefsCanonicalCollectionNode list ? list.name() : null;
            if (!name.equals(memberName)) continue;
            var wire = child instanceof AIcDefsCanonicalElement element ? element.xmlWire()
                    : ((AIcDefsCanonicalCollectionNode) child).xmlWire();
            if (wire != null) {
                result.append("    @AIaDataObjectFieldXmlSchema(namespace=")
                        .append(pyString(wire.namespaceUri())).append(", namespace_local_name=")
                        .append(pyString(wire.localName())).append(", value_kind=AInXmlNamedValueKind.")
                        .append(wire.valueKind().name()).append(xmlCollectionArguments(child, types, false)).append(")\n");
            }
        }
    }

    private String xmlCollectionArguments(AIiDefsCanonicalStructure aMember,
            Map<String, AIcDefsCanonicalType> aTypes, boolean aJava) {
        var locCollection = aMember instanceof AIcDefsCanonicalElement locField
                ? defaultCollection(locField.structure(), aTypes) : null;
        var locWire = locCollection == null ? null : locCollection.xmlWire();
        if (locWire == null) return "";
        return aJava
                ? ", collectionItemElementName = " + javaString(locWire.localName())
                    + ", collectionItemElementNamespace = " + javaString(locWire.namespaceUri())
                : ", collection_item_element_name=" + pyString(locWire.localName())
                    + ", collection_item_element_namespace=" + pyString(locWire.namespaceUri());
    }

    private AIcDefsCanonicalCollectionNode defaultCollection(AIiDefsCanonicalStructure aValue, Map<String, AIcDefsCanonicalType> aTypes) {
        var locVisited = new HashSet<String>();
        while (aValue instanceof AIcDefsCanonicalType locType) {
            String locIdentity = locType.targetIdentity().isEmpty() ? locType.identity() : locType.targetIdentity();
            if (!locVisited.add(locIdentity) || !aTypes.containsKey(locIdentity)) return null;
            aValue = aTypes.get(locIdentity).structure();
        }
        return aValue instanceof AIcDefsCanonicalCollectionNode locList ? locList : null;
    }

    private String defaultArguments(AIiDefsCanonicalStructure aValue, Map<String, AIcDefsCanonicalType> aTypes,
            String aWire, String aTypeName, boolean aJava) {
        var locCollection = defaultCollection(aValue, aTypes);
        if (locCollection == null) return defaultArgument(aValue, aTypes, aWire, aTypeName, aJava);
        if (!locCollection.keyDefinitions().isEmpty())
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00641__LEXICAL_DEFAULTS_REQUIRE_AN_UNINDEXED_LIST));
        try {
            String[] locItems = new ObjectMapper().readValue(aWire, String[].class);
            if (locItems == null) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00642__EXPECTED_LEXICAL_LIST_DEFAULT));
            String locItemType = typed(locCollection.item(), aTypes, aJava, "collection default");
            var locArguments = new ArrayList<String>();
            for (String locItem : locItems) {
                locArguments.add(defaultArgument(locCollection.item(), aTypes, Objects.requireNonNull(locItem), locItemType, aJava));
            }
            return String.join(", ", locArguments);
        } catch (JsonProcessingException aError) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00643__INVALID_LEXICAL_LIST_DEFAULT), aError);
        }
    }

    /** Render type-specific getter annotations from canonical constraint values.
     * @param value resolved canonical value
     * @param java whether Java (rather than Python) is emitted
     * @return complete annotation lines with indentation
     */
    private static String constraintAnnotations(AIiDefsCanonicalStructure value, boolean java) {
        if (value == null) return "";
        String category = "";
        var values = new LinkedHashMap<String, Object>();
        if (value instanceof AIcDefsCanonicalResolutionTerminalTypeNode scalar) {
            if (scalar.resolutionTerminalTypeNodeKind() == AIngResolutionTerminalTypeNodeKind_1.STRING || scalar.resolutionTerminalTypeNodeKind() == AIngResolutionTerminalTypeNodeKind_1.URI) {
                category = "String";
                if (scalar.minLength() >= 0) values.put("minLength", scalar.minLength());
                if (scalar.maxLength() >= 0) values.put("maxLength", scalar.maxLength());
                if (!scalar.pattern().isEmpty()) values.put("pattern", scalar.pattern());
                if (!scalar.format().isEmpty()) values.put("format", scalar.format());
            } else if (scalar.resolutionTerminalTypeNodeKind() == AIngResolutionTerminalTypeNodeKind_1.INTEGER
                    || scalar.resolutionTerminalTypeNodeKind() == AIngResolutionTerminalTypeNodeKind_1.NUMBER) {
                category = "Numeric";
                if (!scalar.minimum().isEmpty()) values.put("minimum", scalar.minimum());
                if (!scalar.maximum().isEmpty()) values.put("maximum", scalar.maximum());
                if (scalar.exclusiveMinimum()) values.put("exclusiveMinimum", true);
                if (scalar.exclusiveMaximum()) values.put("exclusiveMaximum", true);
                if (!scalar.multipleOf().isEmpty()) values.put("multipleOf", scalar.multipleOf());
                if (!scalar.format().isEmpty()) values.put("format", scalar.format());
            }
        } else if (value instanceof AIcDefsCanonicalCollectionNode list) {
            category = "List";
            if (list.minItemCount() > 0) values.put("minItems", list.minItemCount());
            if (list.maxItemCount() >= 0) values.put("maxItems", list.maxItemCount());
            if (list.uniqueItems()) values.put("uniqueItems", true);
        } else if (value instanceof AIcDefsCanonicalElementList group) {
            category = "Object";
            if (group.minProperties() >= 0) values.put("minProperties", group.minProperties());
            if (group.maxProperties() >= 0) values.put("maxProperties", group.maxProperties());
        }
        if (values.isEmpty()) return "";
        StringBuilder result = new StringBuilder("    @");
        if (java) result.append("eu.algites.lib.data.dataobject.");
        result.append("AIaDataObjectField").append(category).append("Constraints(");
        String comma = "";
        for (var entry : values.entrySet()) {
            String field = entry.getKey();
            if (!java) field = field.replaceAll("([A-Z])", "_$1").toLowerCase(Locale.ROOT);
            Object raw = entry.getValue();
            result.append(comma).append(field).append(" = ")
                    .append(raw instanceof String literal ? java ? javaString(literal) : pyString(literal)
                            : raw instanceof Boolean bool ? java ? bool.toString() : bool ? "True" : "False"
                            : raw.toString());
            comma = ", ";
        }
        return result.append(")\n").toString();
    }

    private Set<String> enumReferenceIdentities(AIcDefsCanonicalType aType) {
        Set<String> locIdentities = new java.util.TreeSet<>(aliases(aType.identity()));
        for (var locKind : List.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS)) {
            for (var locBinding : aType.sourceBindings().getOrDefault(locKind, List.of())) {
                String locUrl = publishedSchemaUrls.get(locBinding.sourceResource());
                if (locUrl != null && !locUrl.isBlank()) {
                    String locPointer = locBinding.sourcePointer();
                    locIdentities.add("#".equals(locPointer) ? locUrl : locUrl + locPointer);
                }
            }
        }
        return locIdentities;
    }

    private String javaSource(AIcDefsCanonicalType type, Map<String, AIcDefsCanonicalType> types,
            Map<String, String> choiceParents) {
        String name = outputNames.get(type.identity()).javaType();
        StringBuilder result = new StringBuilder("package ").append(packageFor(outputNames.get(type.identity()))).append(";\n\n")
                .append("/**\n * ").append(javaDoc(type.description().isEmpty() ? "Contract for " + type.name() : type.description()))
                .append("\n *\n * <p>Canonical identity: ").append(javaDoc(type.identity())).append("; version: ")
                .append(javaDoc(type.schemaVersion())).append(".</p>\n");
        for(String alias : type.structure() instanceof AIcDefsCanonicalEnum ? enumReferenceIdentities(type) : aliases(type.identity())) result.append(" * <p>Equivalent schema identity: ")
                .append(javaDoc(alias)).append("; version: ").append(javaDoc(type.schemaVersion())).append(".</p>\n");
        result.append(" */\n");
        if (type.structure() instanceof AIcDefsCanonicalElementList choice &&
                choice.composition() == AIngComposition_1.CHOICE) {
            if (commonProjection && representations.isEmpty()) {
                return result.append("public interface ").append(name).append(" {\n}\n").toString();
            }
            result.append("public sealed interface ").append(name);
            if (!commonOutputNames.isEmpty())
                result.append(" extends ").append(commonOutputNames.get(type.identity()).javaType());
            else result.append(" extends eu.algites.lib.data.dataobject.AIiDataObject");
            result.append(" permits ");
            String separator = "";
            for (var child : choice.children()) {
                var variant = (AIcDefsCanonicalType) ((AIcDefsCanonicalElement) child).structure();
                result.append(separator).append(javaRef(outputNames.get(variant.identity())));
                separator = ", ";
            }
            return result.append(" {\n}\n").toString();
        }
        if (choiceParents.containsKey(type.identity())) {
            if (!type.inheritedFromTypes().isEmpty()) {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00402__CHOICE_VARIANT_INHERITANCE_UNSUPPORTED, String.valueOf(type.identity())));
            }
            String parent = javaRef(outputNames.get(choiceParents.get(type.identity())));
            if (type.structure() instanceof AIcDefsCanonicalResolutionTerminalTypeNode) {
                String scalarType = typed(type.structure(), types, true, type.identity() + "/value");
                String getter = identifier(naming.render("standard_getter", "value", Map.of()), true);
                return result.append("public record ").append(name).append('(').append(scalarType)
                        .append(" value) implements ").append(parent).append(" {\n")
                        .append(constraintAnnotations(type.structure(), true))
                        .append("    /** @return exact typed value of this exclusive alternative */\n")
                        .append("    public ").append(scalarType).append(' ').append(getter)
                        .append("() { return value; }\n}\n").toString();
            }
            var fields = members(type, types, true);
            Set<String> components = new HashSet<>();
            for (int i = 0; i < fields.size(); i++) components.add("field" + (i + 1));
            for (var field : fields) {
                if (components.contains(field.getter())) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00403__CHOICE_GETTER_CONFLICTS_WITH_RECORD_COMPONENT, String.valueOf(type.identity())));
                }
            }
            int index = 0;
            for (var field : fields) {
                result.insert(result.length() - 4, " * @param field" + (++index) + " " +
                        javaDoc(field.description().isBlank() ? "Schema field " + field.sourceName() : field.description()) + "\n");
            }
            result.append("public record ").append(name).append('(');
            index = 0;
            for (var field : fields) {
                if (index++ > 0) result.append(", ");
                result.append(field.type()).append(" field").append(index);
            }
            result.append(") implements ").append(parent).append(" {\n");
            if (fields.stream().anyMatch(field -> field.minimum() > 0 && !variantNullable(type, field.sourceName()))) {
                result.append("    /** Validate required fields on construction. */\n")
                        .append("    public ").append(name).append(" {\n");
                index = 0;
                for (var field : fields) {
                    index++;
                    if (field.minimum() > 0 && !variantNullable(type, field.sourceName())) {
                        result.append("        java.util.Objects.requireNonNull(field")
                                .append(index).append(", ").append(javaString(field.sourceName()))
                                .append(");\n");
                    }
                }
                result.append("    }\n\n");
            }
            index = 0;
            for (var field : fields) {
                String doc = javaDoc(field.description().isBlank()
                        ? "Value of " + field.sourceName() : field.description());
                var locMember = ((AIcDefsCanonicalElementList) type.structure()).children().stream()
                        .filter(aChild -> aChild instanceof AIcDefsCanonicalElement aElement && aElement.name().equals(field.sourceName())
                                || aChild instanceof AIcDefsCanonicalCollectionNode aList && aList.name().equals(field.sourceName())
                                || aChild instanceof AIcDefsCanonicalMap aMap && aMap.name().equals(field.sourceName()))
                        .findFirst().orElseThrow();
                var locWire = locMember instanceof AIcDefsCanonicalElement locElement ? locElement.xmlWire()
                        : locMember instanceof AIcDefsCanonicalCollectionNode locList ? locList.xmlWire() : null;
                if (locWire != null) {
                    result.append("    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = ")
                            .append(javaString(locWire.namespaceUri())).append(", namespaceLocalName = ")
                            .append(javaString(locWire.localName())).append(", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.")
                            .append(locWire.valueKind().name()).append(xmlCollectionArguments(locMember, types, true)).append(")\n");
                }
                result.append(embeddingAnnotations(locMember, type, true));
                result.append("    @eu.algites.lib.data.dataobject.AIaDataObjectField(")
                        .append("dataFieldName = " + javaString(field.sourceName()))
                        .append(", order = ").append(index).append(", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.")
                        .append(field.minimum() > 0 ? "REQUIRED" : "ALLOWED");
                result.append(", allowsNull = ").append(variantNullable(type, field.sourceName()));
                var locBounds = defaultCollection(locMember instanceof AIcDefsCanonicalElement locField
                        ? locField.structure() : locMember, types);
                if (locBounds != null) result.append(", minItemCount = ").append(locBounds.minItemCount())
                        .append(", maxItemCount = ").append(locBounds.maxItemCount());
                result.append(")\n");
                result.append(constraintAnnotations(
                        constrainedValue(type, field.sourceName(), types), true));
                result.append("    /** @return ").append(doc)
                        .append(field.minimum() > 0 ? " (required)" : " (optional)")
                        .append(" */\n    public ").append(field.type()).append(' ')
                        .append(field.getter()).append("() { return field")
                        .append(++index).append("; }\n");
            }
            return result.append("}\n").toString();
        }
        if (type.structure() instanceof AIcDefsCanonicalEnum enumeration) {
            if (!type.inheritedFromTypes().isEmpty()) {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00644__ENUM_INHERITANCE_UNSUPPORTED_AT, String.valueOf(type.identity())));
            }
            String codeType = switch (enumeration.baseScalarType()) {
                case STRING -> "String";
                case URI -> "java.net.URI";
                case INTEGER -> "java.math.BigInteger";
                case BOOLEAN -> "Boolean";
                default -> throw new UnsupportedOperationException(
                        AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00645__EXACT_DECIMAL_ENUM_REPRESENTATION_UNSUPPORTED_AT, String.valueOf(type.identity())));
            };
            String constContainer = identifier(naming.render("const_container_interface", type.name(), Map.of()), true);
            if (constContainer.equals(name)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00407__ENUM_CONST_CONTAINER_COLLIDES_WITH_ENUM_TYPE, String.valueOf(name)));
            StringBuilder locConstants = new StringBuilder();
            result.append("public enum ").append(name).append(" implements eu.algites.lib.common.enums.AIiEnumItem<").append(codeType).append("> {\n");
            Set<String> values = new HashSet<>();
            Set<String> identifiers = new HashSet<>();
            Set<String> locConstantNames = new HashSet<>();
            int index = 0;
            for (var value : enumeration.values()) {
                if (!values.add(value.wireValue())) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00646__DUPLICATE_ENUM_WIRE_CODE_AT, String.valueOf(type.identity())));
                }
                if (index > 0) result.append(",\n");
                String role = (enumeration.baseScalarType() == AIngResolutionTerminalTypeNodeKind_1.STRING || enumeration.baseScalarType() == AIngResolutionTerminalTypeNodeKind_1.URI)
                        ? "string_enum_item" : "non_string_enum_item";
                String symbol = identifier(naming.render(role, value.wireValue(), Map.of()), true);
                if (!identifiers.add(symbol)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00647__ENUM_SYMBOL_COLLISION, String.valueOf(symbol)));
                result.append("    /** ").append(value.description().isEmpty() ? "" : javaDoc(value.description()) + " ").append("Exact source code ").append(javaDoc(value.wireValue()))
                        .append(". */\n    ").append(symbol).append('(');
                enumLiteral(value.wireValue(), enumeration.baseScalarType(), true);
                if (symbol.equals(constContainer)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00648__ENUM_CONST_COLLISION, String.valueOf(symbol)));
                String locConstant = identifier(naming.render("enum_item_code_constant", symbol, Map.of()), true);
                if (!locConstantNames.add(locConstant)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00429__ENUM_CODE_CONSTANT_COLLISION, String.valueOf(locConstant)));
                if (!value.description().isEmpty()) locConstants.append("        /** ").append(javaDoc(value.description())).append(" */\n");
                locConstants.append("        String ").append(locConstant).append(" = ")
                        .append(javaString(value.wireValue())).append(";\n");
                String locReference = constContainer + "." + locConstant;
                result.append(switch (enumeration.baseScalarType()) {
                    case STRING -> locReference;
                    case URI -> "java.net.URI.create(" + locReference + ")";
                    case INTEGER -> "new java.math.BigInteger(" + locReference + ")";
                    case BOOLEAN -> "Boolean.valueOf(" + locReference + ")";
                    default -> throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00649__UNSUPPORTED_ENUM_TYPE));
                }).append(')');
                index++;
            }
            return result.append(";\n\n    /** Compile-time constants for exact schema wire codes. */\n")
                    .append("    public interface ").append(constContainer).append(" {\n")
                    .append(locConstants).append("    }\n\n    private final ").append(codeType).append(" wireCode;\n\n")
                    .append("    /** @param aWireCode original typed schema code */\n")
                    .append("    ").append(name).append('(').append(codeType)
                    .append(" aWireCode) { wireCode = aWireCode; }\n\n")
                    .append("    /** @return exact typed schema wire code */\n")
                    .append("    public ").append(codeType).append(" code() { return wireCode; }\n}\n").toString();
        }
        var members = members(type, types, true);
        /* A read-only DataObject always carries a complete declaration identity.
         * The effective naming profile is selected by the independent SDO step. */
        for (AIngSourceInputKind_1 kind : List.of(AIngSourceInputKind_1.JSONDEFS,
                AIngSourceInputKind_1.YAMLDEFS)) {
            if (commonProjection && representations.isEmpty()
                    || !type.sourceBindings().containsKey(kind)) continue;
            var sourceType = representation(kind, type);
            String technology = kind == AIngSourceInputKind_1.JSONDEFS
                    ? "jsondefs.AIaDataObjectJsonSchema" : "yamldefs.AIaDataObjectYamlSchema";
            result.append("@eu.algites.lib.data.dataobject.").append(technology)
                    .append("(schemaId = ").append(javaString(formatSchemaId(sourceType,kind)))
                    .append(", schemaVersion = ").append(schemaVersionNumber(sourceType));
            String schemaUrl = publishedSchemaUrl(sourceType, kind);
            if (!schemaUrl.isEmpty()) result.append(", schemaUrl = ").append(javaString(schemaUrl));
            result.append(")\n");
        }
        if ((!commonProjection || !representations.isEmpty())
                && type.sourceBindings().containsKey(AIngSourceInputKind_1.XMLDEFS)) {
            var declaration = xmlDeclaration(representation(AIngSourceInputKind_1.XMLDEFS, type));
            if (declaration != null) {
                result.append("@eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectXmlSchema(")
                        .append("definitionKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlObjectDefinitionKind.")
                        .append(declaration.kind())
                        .append(", namespace = ").append(javaString(declaration.namespace()))
                        .append(", namespaceLocalName = ").append(javaString(declaration.localName()))
                        .append(", schemaLocation = ").append(javaString(declaration.location()))
                        .append(")\n");
            }
        }
        if (commonProjection) result.append("@eu.algites.lib.data.dataobject.AIaDataObject(description = ")
                .append(javaString(type.description())).append(identityMetadata(type,true)).append(")\n");
        result.append("public interface ").append(name);
        result.append(" extends ");
        if (commonProjection) {
            if (type.inheritedFromTypes().isEmpty()) {
                result.append("eu.algites.lib.data.dataobject.AIiDataObject");
            } else {
                String sep = "";
                for (var parent : type.inheritedFromTypes()) {
                    result.append(sep).append((outputNames.containsKey(parent) ? javaRef(outputNames.get(parent))
                            : externalContract(parent).javaType()));
                    sep = ", ";
                }
            }
        } else {
            if (!commonOutputNames.isEmpty()) {
                result.append(commonOutputNames.get(type.identity()).javaType()).append(", ");
            }
            for (var parent : type.inheritedFromTypes()) {
                result.append((outputNames.containsKey(parent) ? javaRef(outputNames.get(parent))
                        : externalContract(parent).javaType())).append(", ");
            }
            if (commonOutputNames.isEmpty() && type.inheritedFromTypes().isEmpty())
                result.append("eu.algites.lib.data.dataobject.AIiDataObject");
            else if (result.toString().endsWith(", "))
                result.setLength(result.length() - 2);
        }
        if (type.inheritNongeneratedBusinessParentInterface()) {
            String locParent = identifier(businessParents.get(type.identity()).javaType(), true);
            if (locParent.equals(name) || outputNames.values().stream().anyMatch(aSymbol ->
                    packageFor(aSymbol).equals(packageFor(outputNames.get(type.identity()))) && aSymbol.javaType().equals(locParent)))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00651__BUSINESS_PARENT_COLLIDES_WITH_GENERATED_INTERFACE, String.valueOf(type.identity())));
            result.append(", ").append(locParent);
        }
        result.append(" {\n");
        Map<String, String> constValues = keyConstants(type, types, true);
        String constContainer = constValues.isEmpty() ? "" :
                identifier(naming.render("const_container_interface", type.name(), Map.of()), true);
        if (!constValues.isEmpty()) {
            if (members.stream().anyMatch(member -> member.getter().equals(constContainer)
                    || member.setter().equals(constContainer))) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00652__CONST_CONTAINER_COLLIDES_WITH_A_METHOD_IN, String.valueOf(type.identity())));
            }
            result.append("    /** Canonical key IDs and logical field names for this DataObject. */\n")
                    .append("    interface ").append(constContainer).append(" {\n");
            for (var entry : constValues.entrySet()) {
                result.append("        /** Canonical source identifier ")
                        .append(javaDoc(entry.getValue())).append(". */\n")
                        .append("        String ").append(entry.getKey()).append(" = ")
                        .append(javaString(entry.getValue())).append(";\n");
            }
            result.append("    }\n\n");
        }
        for (int position = 0; position < members.size(); position++) {
            var field = members.get(position);
            if (inheritsXmlMember(type, field.sourceName())) continue;
            boolean virtualEntry = type.structure() instanceof AIcDefsCanonicalElementList group
                    && group.children().stream().filter(child -> child instanceof AIcDefsCanonicalElement element
                            && element.name().equals(field.sourceName()))
                    .map(child -> (AIcDefsCanonicalElement) child)
                    .flatMap(element -> element.sourceBindings().values().stream().flatMap(List::stream))
                    .anyMatch(binding -> "synthetic_map_key".equals(binding.representationKind())
                            || "synthetic_map_value".equals(binding.representationKind()));
            if (virtualEntry) {
                var collection = directList(type, field.sourceName());
                if (collection != null) {
                    result.append(constraintAnnotations(collection, true));
                    for (var key : indexKeys(collection, types)) {
                        result.append("    @eu.algites.lib.data.dataobject.AIaDataObjectListKeyDefinition(name = ")
                                .append(constContainer).append('.').append(keyConstant(field.sourceName(), key.name(), true))
                                .append(", fields = {");
                        String separator = "";
                        for (String path : key.fields()) {
                            result.append(separator).append(constContainer).append('.').append(identifier(naming.render("data_field_name_constant", path, Map.of()), true));
                            separator = ", ";
                        }
                        result.append("}, required = ").append(key.required()).append(")\n");
                    }
                }
                result.append("    /** @return synthetic indexed-map entry key/value; not a persisted field */\n"
                        + "    ").append(field.type()).append(' ').append(field.getter()).append("();\n\n");
                continue;
            }
            var xmlWire = type.structure() instanceof AIcDefsCanonicalElementList group
                    ? group.children().stream().filter(child ->
                            child instanceof AIcDefsCanonicalElement element && element.name().equals(field.sourceName())
                            || child instanceof AIcDefsCanonicalCollectionNode collection && collection.name().equals(field.sourceName()))
                            .findFirst().map(child -> child instanceof AIcDefsCanonicalElement element
                                    ? element.xmlWire() : ((AIcDefsCanonicalCollectionNode) child).xmlWire()).orElse(null)
                    : null;
            if (xmlWire != null && (!commonProjection || !representations.isEmpty())) {
                result.append("    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = ")
                        .append(javaString(xmlWire.namespaceUri()))
                        .append(", namespaceLocalName = ").append(javaString(xmlWire.localName()))
                        .append(", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.")
                        .append(xmlWire.valueKind().name()).append(xmlCollectionArguments(
                                ((AIcDefsCanonicalElementList) type.structure()).children().stream()
                                    .filter(aChild -> aChild instanceof AIcDefsCanonicalElement aField && aField.name().equals(field.sourceName()))
                                    .findFirst().orElse(null), types, true)).append(")\n");
            }
            var metadata = type.structure() instanceof AIcDefsCanonicalElementList fieldsGroup
                    ? fieldsGroup.children().stream().filter(child ->
                            child instanceof AIcDefsCanonicalElement element
                                    && element.name().equals(field.sourceName()))
                            .map(child -> (AIcDefsCanonicalElement) child).findFirst().orElse(null)
                    : null;
            var constrained = constrainedValue(type, field.sourceName(), types);
            int countMinimum = constrained instanceof AIcDefsCanonicalCollectionNode collection
                    ? collection.minItemCount() : field.minimum();
            int countMaximum = constrained instanceof AIcDefsCanonicalCollectionNode collection
                    ? collection.maxItemCount() : field.maximum();
            result.append(embeddingAnnotations(metadata != null ? metadata : type.structure() instanceof AIcDefsCanonicalElementList locGroup ? locGroup.children().stream().filter(aChild -> aChild instanceof AIcDefsCanonicalCollectionNode aList && aList.name().equals(field.sourceName())).findFirst().orElse(null) : null, type, true));
            if (commonProjection) {
            result.append("    @eu.algites.lib.data.dataobject.AIaDataObjectField(")
                    .append("dataFieldName = " + javaString(field.sourceName()))
                    .append(", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.")
                    .append(field.minimum() > 0 ? "REQUIRED" : "ALLOWED")
                    .append(", allowsNull = ").append(metadata != null && metadata.isNullAllowed())
                    .append(", order = ").append(position)
                    .append(", minItemCount = ").append(countMinimum)
                    .append(", maxItemCount = ").append(countMaximum)
                    .append(", isEmptyAllowed = ").append(metadata != null && metadata.isEmptyAllowed());
            if (constrained instanceof AIcDefsCanonicalResolutionTerminalTypeNode locVariant && locVariant.resolutionTerminalTypeNodeKind() == AIngResolutionTerminalTypeNodeKind_1.VARIANT_OBJECT && locVariant.format().startsWith("sibling:")) {
                String[] locNames = locVariant.format().split(":");
                result.append(", variantSchemaIdField = ").append(javaString(locNames[1])).append(", variantSchemaVersionField = ").append(javaString(locNames[2]));
            }
            result.append(")\n");
            if (metadata != null && !metadata.defaultKind().isEmpty()) {
                result.append("    @eu.algites.lib.data.dataobject.AIaDataObjectFieldDefault(")
                        .append("kind = eu.algites.lib.data.dataobject.AInDataObjectFieldDefaultKind.")
                        .append(metadata.defaultKind())
                        .append(", defaultValueFactory = @eu.algites.lib.factory.cpdiscovery.AIaCategoryProviderFactoryDefinition(")
                        .append("factoryInterface = eu.algites.lib.data.dataobject.AIiFieldDefault")
                        .append(defaultCollection(metadata.structure(), types) != null ? "Collection" : "Scalar")
                        .append("ValueFactory.class)")
                        .append(", defaultArguments = {").append(defaultArguments(metadata.structure(), types, metadata.defaultValue(), field.type(), true))
                        .append("})\n");
            }
            result.append(constraintAnnotations(constrained, true));
            }
            var list = directList(type, field.sourceName());
            if (list != null) {
                for (var key : indexKeys(list, types)) {
                    result.append("    @eu.algites.lib.data.dataobject.AIaDataObjectListKeyDefinition(name = ")
                            .append(constContainer).append('.').append(keyConstant(list.name(), key.name(), true))
                            .append(", fields = {");
                    String separator = "";
                    for (var path : key.fields()) {
                        result.append(separator).append(constContainer).append('.').append(identifier(naming.render("data_field_name_constant", path, Map.of()), true));
                        separator = ", ";
                    }
                    result.append("}, required = ").append(key.required()).append(")\n");
                }
            }
            if (metadata != null && !metadata.keyDefinitions().isEmpty()) {
                for (var scoped : scopedIndexKeys(metadata, types)) {
                    var key = scoped.index();
                    result.append("    @eu.algites.lib.data.dataobject.AIaDataObjectListKeyDefinition(name = ")
                            .append(constContainer).append('.').append(keyConstant(metadata.name(), key.name(), true))
                            .append(", selector = ").append(javaString(scoped.selector())).append(", fields = {");
                    String separator = "";
                    for (var path : key.fields()) {
                        result.append(separator).append(constContainer).append('.').append(identifier(naming.render("data_field_name_constant", path, Map.of()), true));
                        separator = ", ";
                    }
                    result.append("}, required = ").append(key.required()).append(")\n");
                }
            }
            String doc = javaDoc(field.description().isBlank()
                    ? "Value of schema field " + field.sourceName() : field.description());
            String required = field.minimum() == 0 ? "optional" : "required";
            result.append("    /** ").append(doc).append(" Field is ").append(required)
                    .append("; cardinality ").append(countMinimum).append("..").append(countMaximum)
                    .append(".\n     * @return canonical field value\n     */\n    ")
                    .append(field.type()).append(' ').append(field.getter()).append("();\n\n");
        }
        return result.append("}\n").toString();
    }

    /**
     * Emits explicit lazy type references for the format-neutral runtime.
     * @param aType linked canonical type
     * @param aTypes complete identity registry
     * @param aFields effective member declarations
     * @return Python class metadata for nominal type imports
     */
    private String pythonRuntimeImports(AIcDefsCanonicalType aType, Map<String, AIcDefsCanonicalType> aTypes,
            List<Member> aFields) {
        var locImports = new java.util.TreeMap<String,String>();
        for (var locEntry : outputNames.entrySet()) {
            var locName = locEntry.getValue();
            if (!locEntry.getKey().equals(aType.identity()) && !(aTypes.get(locEntry.getKey()).structure() instanceof AIcDefsCanonicalCollectionNode)
                    && aFields.stream().anyMatch(aField -> Pattern.compile("\\b" + Pattern.quote(pythonRef(locName)) + "\\b").matcher(aField.type()).find())) {
                locImports.put(pythonRef(locName), pythonModule(locName) + ":" + locName.pythonType());
            }
        }
        for (var locName : externalParents.values()) {
            if (aFields.stream().anyMatch(aField -> Pattern.compile("\\b" + Pattern.quote(locName.pythonType()) + "\\b").matcher(aField.type()).find())) {
                locImports.put(locName.pythonType(), locName.pythonModule() + ":" + locName.pythonType());
            }
        }
        return "    __data_object_type_imports__ = {" + locImports.entrySet().stream()
                .map(aEntry -> pyString(aEntry.getKey()) + ": " + pyString(aEntry.getValue()))
                .collect(java.util.stream.Collectors.joining(", ")) + "}\n";
    }

    private String pythonSource(AIcDefsCanonicalType type, Map<String, AIcDefsCanonicalType> types,
            Map<String, String> choiceParents) {
        String locSource = pythonSourceBody(type, types, choiceParents);
        var locDeclarations = java.util.regex.Pattern.compile(
                "(?m)^    __(?:data_object|json_schema|yaml_schema|xml_schema)__ = (AI[^\\n]+)\\n").matcher(locSource);
        var locDecorators = new StringBuilder();
        while (locDeclarations.find()) locDecorators.append('@').append(locDeclarations.group(1)).append('\n');
        locSource = locDeclarations.replaceAll("");
        String locClass = "class " + outputNames.get(type.identity()).pythonType() + "(";
        int locClassIndex = locSource.indexOf(locClass);
        if (locClassIndex >= 0) locSource = locSource.substring(0, locClassIndex)
                + locDecorators + locSource.substring(locClassIndex);

        String locImports = "";
        if (locSource.contains("AIiVariantDataObject"))
            locImports += "from eu.algites.lib.data.dataobject.aii_variant_data_object import AIiVariantDataObject\n";
        if (locSource.contains("AIiVariantValue"))
            locImports += "from eu.algites.lib.data.dataobject.aii_variant_value import AIiVariantValue\n";
        if (locSource.contains("AIcUri"))
            locImports += "from eu.algites.lib.common.techbase.scalar.aic_uri import AIcUri\n";
        if (locSource.contains("AIiVariantScalar"))
            locImports += "from eu.algites.lib.common.scalar.aii_variant_scalar import AIiVariantScalar\n";
        return locSource.replace("from __future__ import annotations\n", "from __future__ import annotations\n" + locImports);
    }

    private String pythonSourceBody(AIcDefsCanonicalType type, Map<String, AIcDefsCanonicalType> types,
            Map<String, String> choiceParents) {
        String name = outputNames.get(type.identity()).pythonType();
        StringBuilder result = new StringBuilder("from __future__ import annotations\n\n");
        if (type.structure() instanceof AIcDefsCanonicalElementList choice &&
                choice.composition() == AIngComposition_1.CHOICE) {
            result.append("from abc import ABC\n");
            if (!commonOutputNames.isEmpty()) {
                var common = commonOutputNames.get(type.identity());
                result.append("from .").append(common.pythonModule()).append(" import ")
                        .append(common.pythonType()).append("\n");
            }
            result.append("\n\nclass ").append(name).append('(')
                    .append(commonOutputNames.isEmpty() ? "ABC" : commonOutputNames.get(type.identity()).pythonType())
                    .append("):\n")
                    .append("    \"\"\"").append(pyDoc(type.description().isEmpty()
                            ? "Exclusive canonical choice" : type.description()))
                     .append("\"\"\"\n    __data_object_choice_variant_imports__ = (");
            for (var locChild : choice.children()) {
                var locVariant = (AIcDefsCanonicalType) ((AIcDefsCanonicalElement) locChild).structure();
                var locName = outputNames.get(locVariant.identity());
                result.append(pyString(pythonModule(locName) + ":" + locName.pythonType())).append(", ");
            }
            return result.append(")\n    __xml_choice_variant_imports__ = __data_object_choice_variant_imports__\n").toString();
        }
        if (choiceParents.containsKey(type.identity())) {
            if (!type.inheritedFromTypes().isEmpty()) {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00402__CHOICE_VARIANT_INHERITANCE_UNSUPPORTED, String.valueOf(type.identity())));
            }
            var parent = outputNames.get(choiceParents.get(type.identity()));
            result.append("from dataclasses import dataclass\nfrom typing import final\n")
                    .append("from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField\nfrom eu.algites.lib.data.dataobject.jsondefs.aia_data_object_field_json_schema import AIaDataObjectFieldJsonSchema\nfrom eu.algites.lib.data.dataobject.yamldefs.aia_data_object_field_yaml_schema import AIaDataObjectFieldYamlSchema\nfrom eu.algites.lib.data.dataobject.xmldefs.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema\n")
                    .append("from eu.algites.lib.data.dataobject.ain_field_presence_kind import AInFieldPresenceKind\n")
                    .append("from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList\n")
                    .append("from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList\n")
                    .append("from eu.algites.lib.common.set.aii_bounded_set import AIiBoundedSet\n")
                    .append("from eu.algites.lib.common.set.aii_multi_mapped_set import AIiMultiMappedSet\n");
            for (String category : List.of("string", "numeric", "list", "object")) {
                String symbol = Character.toUpperCase(category.charAt(0)) + category.substring(1);
                result.append("from eu.algites.lib.data.dataobject.aia_data_object_field_")
                        .append(category).append("_constraints import AIaDataObjectField")
                        .append(symbol).append("Constraints\n");
            }
            result.append(pythonImport(parent)).append("\n\n@final\n@dataclass(frozen=True)\nclass ")
                    .append(name).append('(').append(pythonRef(parent)).append("):\n")
                    .append("    \"\"\"").append(pyDoc(type.description().isEmpty()
                            ? "Exclusive canonical variant" : type.description()))
                    .append("\"\"\"\n");
            if (type.structure() instanceof AIcDefsCanonicalResolutionTerminalTypeNode) {
                String scalarType = typed(type.structure(), types, false, type.identity() + "/value");
                String getter = identifier(naming.render("standard_getter", "value", Map.of()), false);
                return result.append("    value: ").append(scalarType).append("\n\n")
                        .append(constraintAnnotations(type.structure(), false))
                        .append("    def ").append(getter).append("(self) -> ").append(scalarType)
                        .append(":\n        \"\"\"Return the exact typed alternative value.\"\"\"\n")
                        .append("        return self.value\n").toString();
            }
            var fields = members(type, types, false);
            Set<String> components = new HashSet<>();
            for (int i = 0; i < fields.size(); i++) components.add("field" + (i + 1));
            for (var field : fields) {
                if (components.contains(field.getter())) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00409__CHOICE_GETTER_CONFLICTS_WITH_DATACLASS_COMPONENT, String.valueOf(type.identity())));
                }
            }
            result.append(pythonRuntimeImports(type, types, fields));
            result.append("    __xml_choice_component_names__ = (");
            for (var locField : fields) result.append(pyString(locField.sourceName())).append(", ");
            result.append(")\n");
            var locXmlFields = ((AIcDefsCanonicalElementList) type.structure()).children().stream()
                    .filter(child -> (child instanceof AIcDefsCanonicalElement field && field.xmlWire() != null)
                            || (child instanceof AIcDefsCanonicalCollectionNode list && list.xmlWire() != null)).toList();
            if (!locXmlFields.isEmpty()) {
                result.insert("from __future__ import annotations\n\n".length(), "from eu.algites.lib.data.dataobject.xmldefs.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema\n"
                        + "from eu.algites.lib.data.dataobject.xmldefs.ain_xml_named_value_kind import AInXmlNamedValueKind\n");
            }
            if (fields.isEmpty()) result.append("    pass\n");
            int index = 0;
            for (var field : fields) {
                String annotation = field.type() + (field.minimum() == 0 || variantNullable(type, field.sourceName()) ? " | None" : "");
                result.append("    field").append(++index).append(": ").append(annotation).append('\n');
            }
            if (fields.stream().anyMatch(field -> field.minimum() > 0 && !variantNullable(type, field.sourceName()))) {
                result.append("\n    def __post_init__(self) -> None:\n")
                        .append("        \"\"\"Validate required fields of this exact alternative.\"\"\"\n");
                index = 0;
                for (var field : fields) {
                    index++;
                    if (field.minimum() > 0 && !variantNullable(type, field.sourceName())) {
                        result.append("        if self.field").append(index).append(" is None:\n")
                                .append("            raise ValueError(").append(pyString(field.sourceName() + " is required"))
                                .append(")\n");
                    }
                }
            }
            index = 0;
            for (var field : fields) {
                String annotation = field.type() + (field.minimum() == 0 || variantNullable(type, field.sourceName()) ? " | None" : "");
                String doc = pyDoc(field.description().isBlank()
                        ? "field " + field.sourceName() : field.description());
                var locEmbedded = ((AIcDefsCanonicalElementList) type.structure()).children().stream()
                        .anyMatch(aChild -> aChild instanceof AIcDefsCanonicalElement aElement
                                && aElement.name().equals(field.sourceName()) && aElement.elementKind() == AIngElementKind_1.EMBEDDED);
                result.append("\n").append(embeddingAnnotations(((AIcDefsCanonicalElementList) type.structure()).children().stream()
                        .filter(aChild -> aChild instanceof AIcDefsCanonicalElement aElement && aElement.name().equals(field.sourceName()))
                        .map(aChild -> (AIcDefsCanonicalElement) aChild).findFirst().orElse(null), type, false));
                appendPythonXmlField(result, type, field.sourceName(), types);
                result.append("    @AIaDataObjectField(")
                        .append("dataFieldName=" + pyString(field.sourceName()))
                        .append(", order=").append(index).append(", presence=AInFieldPresenceKind.")
                        .append(field.minimum() > 0 ? "REQUIRED" : "ALLOWED")
                        .append(", allows_null=").append(variantNullable(type, field.sourceName()) ? "True" : "False");
                var locBounds = defaultCollection(constrainedValue(type, field.sourceName(), types), types);
                if (locBounds != null) result.append(", min_item_count=").append(locBounds.minItemCount())
                        .append(", max_item_count=").append(locBounds.maxItemCount());
                result.append(")\n").append(constraintAnnotations(constrainedValue(type, field.sourceName(), types), false));
                result.append("    def ").append(field.getter()).append("(self) -> ").append(annotation)
                        .append(":\n        \"\"\"Return ").append(doc)
                        .append(".\"\"\"\n        return self.field")
                        .append(++index).append('\n');
            }
            return result.toString();
        }
        if (type.structure() instanceof AIcDefsCanonicalEnum enumeration) {
            if (!type.inheritedFromTypes().isEmpty()) {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00644__ENUM_INHERITANCE_UNSUPPORTED_AT, String.valueOf(type.identity())));
            }
            String base = switch (enumeration.baseScalarType()) {
                case STRING -> "str, Enum";
                case URI -> "Enum";
                case INTEGER -> "int, Enum";
                case BOOLEAN -> "Enum";
                default -> throw new UnsupportedOperationException(
                        AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00645__EXACT_DECIMAL_ENUM_REPRESENTATION_UNSUPPORTED_AT, String.valueOf(type.identity())));
            };
            String returnType = switch (enumeration.baseScalarType()) {
                case STRING -> "str";
                case URI -> "AIcUri";
                case INTEGER -> "int";
                case BOOLEAN -> "bool";
                default -> throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00653__UNREPRESENTABLE_ENUM));
            };
            String constContainer = identifier(naming.render("const_container_interface", type.name(), Map.of()), false);
            if (constContainer.equals(name)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00407__ENUM_CONST_CONTAINER_COLLIDES_WITH_ENUM_TYPE, String.valueOf(name)));
            result.append("from enum import Enum\n\n");
            int locConstantStart = result.length();
            StringBuilder locConstants = new StringBuilder("class ").append(constContainer)
                    .append(":\n    \"\"\"Exact schema wire codes.\"\"\"\n");
            result.append("class ").append(name).append('(').append(base).append("):\n")
                    .append("    \"\"\"").append(pyDoc(type.description().isEmpty() ? "Schema enum" : type.description()))
                    .append("\n\n    Canonical identity: ").append(pyDoc(type.identity()))
                    .append("; version: ").append(type.schemaVersion()).append(".");
            for(String alias:enumReferenceIdentities(type)) result.append("\n    Equivalent schema identity: ")
                    .append(pyDoc(alias)).append("; version: ").append(type.schemaVersion()).append(".");
            result.append("\"\"\"\n\n");
            Set<String> values = new HashSet<>();
            Set<String> identifiers = new HashSet<>();
            Set<String> locConstantNames = new HashSet<>();
            int index = 0;
            for (var value : enumeration.values()) {
                if (!values.add(value.wireValue())) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00646__DUPLICATE_ENUM_WIRE_CODE_AT, String.valueOf(type.identity())));
                String role = (enumeration.baseScalarType() == AIngResolutionTerminalTypeNodeKind_1.STRING || enumeration.baseScalarType() == AIngResolutionTerminalTypeNodeKind_1.URI)
                        ? "string_enum_item" : "non_string_enum_item";
                String symbol = identifier(naming.render(role, value.wireValue(), Map.of()), false);
                if (!identifiers.add(symbol)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00647__ENUM_SYMBOL_COLLISION, String.valueOf(symbol)));
                enumLiteral(value.wireValue(), enumeration.baseScalarType(), false);
                if (symbol.equals(constContainer)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00648__ENUM_CONST_COLLISION, String.valueOf(symbol)));
                String locConstant = identifier(naming.render("enum_item_code_constant", symbol, Map.of()), false);
                if (!locConstantNames.add(locConstant)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00429__ENUM_CODE_CONSTANT_COLLISION, String.valueOf(locConstant)));
                locConstants.append("    ").append(locConstant).append(" = ")
                        .append(pyString(value.wireValue())).append('\n');
                String locReference = constContainer + "." + locConstant;
                result.append("    ").append(symbol).append(" = ").append(switch (enumeration.baseScalarType()) {
                    case STRING -> locReference;
                    case URI -> "AIcUri(" + locReference + ")";
                    case INTEGER -> "int(" + locReference + ")";
                    case BOOLEAN -> "(" + locReference + " == 'true')";
                    default -> throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00649__UNSUPPORTED_ENUM_TYPE));
                }).append('\n');
                index++;
            }
            result.insert(locConstantStart, locConstants.append("\n\n"));
            return result.append("\n    def code(self) -> ").append(returnType).append(":\n")
                    .append("        \"\"\"Return the exact typed wire code.\"\"\"\n")
                    .append("        return self.value\n\n\n").append(name).append('.').append(constContainer)
                    .append(" = ").append(constContainer).append('\n').toString();
        }
        var fields = members(type, types, false);
        result.append("from abc import ABC, abstractmethod\nfrom typing import TYPE_CHECKING\n")
                .append("from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject\n")
                .append("from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField\nfrom eu.algites.lib.data.dataobject.jsondefs.aia_data_object_field_json_schema import AIaDataObjectFieldJsonSchema\nfrom eu.algites.lib.data.dataobject.yamldefs.aia_data_object_field_yaml_schema import AIaDataObjectFieldYamlSchema\nfrom eu.algites.lib.data.dataobject.xmldefs.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema\n")
                .append("from eu.algites.lib.data.dataobject.ain_field_presence_kind import AInFieldPresenceKind\n");
        int locDefaultImportPosition = result.length();
        var locDefaultFactories = new java.util.TreeSet<String>();
        for (String category : List.of("string", "numeric", "list", "object")) {
            String symbol = switch (category) {
                case "string" -> "String";
                case "numeric" -> "Numeric";
                case "list" -> "List";
                default -> "Object";
            };
            result.append("from eu.algites.lib.data.dataobject.aia_data_object_field_")
                    .append(category).append("_constraints import AIaDataObjectField")
                    .append(symbol).append("Constraints\n");
        }
        if (commonProjection || type.inheritedFromTypes().isEmpty() || !commonOutputNames.isEmpty()) {
            result.append("from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject\n");
        }
        if (!commonOutputNames.isEmpty()) {
            var common = commonOutputNames.get(type.identity());
            result.append("from .").append(common.pythonModule()).append(" import ")
                    .append(common.pythonType()).append("\n");
        }
        boolean hasIndexedList = fields.stream().anyMatch(field -> {
            var list = directList(type, field.sourceName());
            return list != null && !list.keyDefinitions().isEmpty();
        });
        if (hasIndexedList || fields.stream().anyMatch(field -> field.type().contains("AIiMultiMappedList["))
                || scopedIndexedMembers.stream().anyMatch(member ->
                member.startsWith(type.identity() + "#"))) {
            result.append("from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList\n")
                    .append("from eu.algites.lib.common.set.aii_bounded_set import AIiBoundedSet\n")
                    .append("from eu.algites.lib.common.set.aii_multi_mapped_set import AIiMultiMappedSet\n");
        }
        if (fields.stream().anyMatch(field -> field.type().contains("AIiBoundedList["))) {
            result.append("from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList\n");
        }
        if (fields.stream().anyMatch(field -> field.type().contains("AIiBoundedSet[")))
            result.append("from eu.algites.lib.common.set.aii_bounded_set import AIiBoundedSet\n");
        if (fields.stream().anyMatch(field -> field.type().contains("AIiMultiMappedSet[")))
            result.append("from eu.algites.lib.common.set.aii_multi_mapped_set import AIiMultiMappedSet\n");
        boolean hasXmlWires = type.structure() instanceof AIcDefsCanonicalElementList group
                && group.children().stream().anyMatch(child ->
                        child instanceof AIcDefsCanonicalElement element && element.xmlWire() != null
                        || child instanceof AIcDefsCanonicalCollectionNode list && list.xmlWire() != null);
        for (AIngSourceInputKind_1 kind : List.of(AIngSourceInputKind_1.JSONDEFS,
                AIngSourceInputKind_1.YAMLDEFS)) {
            if ((commonProjection && representations.isEmpty()) || !type.sourceBindings().containsKey(kind)) continue;
            String prefix = kind == AIngSourceInputKind_1.JSONDEFS ? "json" : "yaml";
            String typeName = kind == AIngSourceInputKind_1.JSONDEFS ? "Json" : "Yaml";
            result.append("from eu.algites.lib.data.dataobject.").append(prefix)
                    .append("defs.aia_data_object_").append(prefix).append("_schema import AIaDataObject")
                    .append(typeName).append("Schema\n");
        }
        if (hasXmlWires && (!commonProjection || !representations.isEmpty())) {
            result.append("from eu.algites.lib.data.dataobject.xmldefs.aia_data_object_field_xml_schema "
                    + "import AIaDataObjectFieldXmlSchema\n")
                    .append("from eu.algites.lib.data.dataobject.xmldefs.ain_xml_named_value_kind "
                    + "import AInXmlNamedValueKind\n");
        }
        for (String parent : type.inheritedFromTypes()) {
            var names = outputNames.containsKey(parent) ? outputNames.get(parent) : externalContract(parent);
            if (!outputNames.containsKey(parent))
                result.append("from ").append(names.pythonModule()).append(" import ").append(names.pythonType()).append('\n');
            else result.append(pythonImport(names));
        }
        var imported = new HashSet<>(type.inheritedFromTypes());
        if (type.structure() instanceof AIcDefsCanonicalElementList locGroup) {
            for (var locChild : locGroup.children()) {
                if (locChild instanceof AIcDefsCanonicalElement locElement && !locElement.defaultKind().isEmpty()) {
                    var locCollection = defaultCollection(locElement.structure(), types);
                    var locEnum = defaultEnumType(locCollection == null ? locElement.structure() : locCollection.item(), types);
                    if (locEnum != null && imported.add(locEnum.identity()))
                        result.append(pythonImport(outputNames.get(locEnum.identity())));
                }
            }
        }
        var typingImports = new StringBuilder();
        for (var field : fields) {
            for (var entry : outputNames.entrySet()) {
                String identity = entry.getKey();
                String symbol = pythonRef(entry.getValue());
                if (!identity.equals(type.identity()) && !imported.contains(identity)
                        && !(types.get(identity).structure() instanceof AIcDefsCanonicalCollectionNode)
                        && Pattern.compile("\\b" + Pattern.quote(symbol) + "\\b").matcher(field.type()).find()) {
                    typingImports.append("    ").append(pythonImport(entry.getValue()));
                    imported.add(identity);
                }
            }
        }
        var locExternalImports = new java.util.LinkedHashSet<String>();
        for (var locEntry : externalParents.entrySet()) {
            var locNames = locEntry.getValue();
            if (!imported.contains(locEntry.getKey()) && fields.stream().anyMatch(f ->
                    Pattern.compile("\\b" + Pattern.quote(locNames.pythonType()) + "\\b").matcher(f.type()).find())) {
                locExternalImports.add("    from " + locNames.pythonModule() + " import " + locNames.pythonType() + "\n");
            }
        }
        for (String locImport : locExternalImports) typingImports.append(locImport);
        if (!typingImports.isEmpty()) result.append("\nif TYPE_CHECKING:\n").append(typingImports);
        if (type.inheritNongeneratedBusinessParentInterface()) {
            var locParent = businessParents.get(type.identity());
            identifier(locParent.pythonType(), false);
            identifier(locParent.pythonModule(), false);
            if (locParent.pythonType().equals(name) || locParent.pythonModule().equals(outputNames.get(type.identity()).pythonModule())
                    || outputNames.values().stream().anyMatch(aSymbol -> packageFor(aSymbol).equals(packageFor(outputNames.get(type.identity())))
                        && (aSymbol.pythonType().equals(locParent.pythonType()) || aSymbol.pythonModule().equals(locParent.pythonModule()))))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00651__BUSINESS_PARENT_COLLIDES_WITH_GENERATED_INTERFACE, String.valueOf(type.identity())));
            result.append("from .").append(locParent.pythonModule()).append(" import ").append(locParent.pythonType()).append('\n');
        }
        result.append("\n\nclass ").append(name).append('(');
        String separator = "";
        if (type.inheritNongeneratedBusinessParentInterface()) {
            result.append(businessParents.get(type.identity()).pythonType());
            separator = ", ";
        }
        if (!commonProjection && !commonOutputNames.isEmpty()) {
            result.append(commonOutputNames.get(type.identity()).pythonType());
            separator = ", ";
        }
        for (var parent : type.inheritedFromTypes()) {
            result.append(separator).append((outputNames.containsKey(parent) ? pythonRef(outputNames.get(parent))
                    : externalContract(parent).pythonType()));
            separator = ", ";
        }
        if (separator.isEmpty()) result.append("AIiDataObject, ABC");
        else if (type.inheritNongeneratedBusinessParentInterface() && type.inheritedFromTypes().isEmpty()) result.append(", AIiDataObject");
        result.append("):\n    \"\"\"").append(pyDoc(type.description().isEmpty() ? "Contract for " + type.name() : type.description()))
                .append("\"\"\"\n\n");
        result.append(pythonRuntimeImports(type, types, fields));
        if (commonProjection) result.append("    __data_object__ = AIcdDataObject(description=")
                .append(pyString(type.description())).append(identityMetadata(type,false)).append(")\n");
        for (AIngSourceInputKind_1 kind : List.of(AIngSourceInputKind_1.JSONDEFS,
                AIngSourceInputKind_1.YAMLDEFS)) {
            if ((commonProjection && representations.isEmpty()) || !type.sourceBindings().containsKey(kind)) continue;
            String prefix = kind == AIngSourceInputKind_1.JSONDEFS ? "json" : "yaml";
            result.append("    __").append(prefix).append("_schema__ = AIaDataObject")
                    .append(kind == AIngSourceInputKind_1.JSONDEFS ? "Json" : "Yaml")
                    .append("Schema(schema_id=").append(pyString(formatSchemaId(representation(kind,type),kind)))
                    .append(", schema_version=").append(schemaVersionNumber(representation(kind,type)));
            String schemaUrl = publishedSchemaUrl(representation(kind,type), kind);
            if (!schemaUrl.isEmpty()) result.append(", schema_url=").append(pyString(schemaUrl));
            result.append(")\n");
        }
        result.append("\n");
        if ((!commonProjection || !representations.isEmpty())
                && type.sourceBindings().containsKey(AIngSourceInputKind_1.XMLDEFS)) {
            var declaration = xmlDeclaration(representation(AIngSourceInputKind_1.XMLDEFS, type));
            if (declaration != null) {
                result.insert("from __future__ import annotations\n\n".length(),
                        "from eu.algites.lib.data.dataobject.xmldefs.aia_data_object_xml_schema "
                        + "import AIaDataObjectXmlSchema\n"
                        + "from eu.algites.lib.data.dataobject.xmldefs.ain_xml_object_definition_kind "
                        + "import AInXmlObjectDefinitionKind\n");
                result.append("    __xml_schema__ = AIaDataObjectXmlSchema(")
                        .append("definition_kind=AInXmlObjectDefinitionKind.")
                        .append(declaration.kind()).append(", namespace=")
                        .append(pyString(declaration.namespace())).append(", namespace_local_name=")
                        .append(pyString(declaration.localName())).append(", schema_location=")
                        .append(pyString(declaration.location())).append(")\n\n");
            }
        }
        if (type.sourceBindings().containsKey(AIngSourceInputKind_1.XMLDEFS)
                && (!commonProjection || !representations.isEmpty())
                && type.structure() instanceof AIcDefsCanonicalElementList group) {
            result.append("    __xml_repeated_fields__ = (");
            for (var child : group.children()) {
                if (child instanceof AIcDefsCanonicalCollectionNode list) result.append(pyString(list.name())).append(", ");
                else if (child instanceof AIcDefsCanonicalElement locField
                        && locField.structure() instanceof AIcDefsCanonicalCollectionNode locCollection
                        && locCollection.xmlWire() == null
                        && locField.sourceBindings().containsKey(AIngSourceInputKind_1.XMLDEFS))
                    result.append(pyString(locField.name())).append(", ");
            }
            result.append(")\n\n");
        }
        Map<String, String> pythonConstValues = keyConstants(type, types, false);
        String pythonConstContainer = pythonConstValues.isEmpty() ? "" :
                identifier(naming.render("const_container_interface", type.name(), Map.of()), false);
        if (!pythonConstValues.isEmpty()) {
            if (fields.stream().anyMatch(member -> member.getter().equals(pythonConstContainer)
                    || member.setter().equals(pythonConstContainer))) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00652__CONST_CONTAINER_COLLIDES_WITH_A_METHOD_IN, String.valueOf(type.identity())));
            }
            result.append("    class ").append(pythonConstContainer).append(":\n")
                    .append("        \"\"\"Stable key IDs and logical field names for this DataObject.\"\"\"\n");
            for (var entry : pythonConstValues.entrySet()) {
                result.append("        ").append(entry.getKey()).append(" = ")
                        .append(pyString(entry.getValue())).append('\n');
            }
            result.append('\n');
        }
        if (hasIndexedList) {
            result.append("    __key_definitions__ = {\n");
            for (var field : fields) {
                var list = directList(type, field.sourceName());
                if (list == null || list.keyDefinitions().isEmpty()) continue;
                result.append("        ").append(pyString(field.sourceName())).append(": (");
                for (var key : indexKeys(list, types)) {
                    result.append('(').append(pythonConstContainer).append('.')
                            .append(keyConstant(list.name(), key.name(), false)).append(", (");
                    for (var path : key.fields()) result.append(pythonConstContainer)
                            .append('.').append(identifier(naming.render("data_field_name_constant", path, Map.of()), false)).append(", ");
                    result.append("), ").append(key.required() ? "True" : "False").append("), ");
                }
                result.append("),\n");
            }
            result.append("    }\n\n");
        }
        if (type.structure() instanceof AIcDefsCanonicalElementList group) {
            boolean hasScoped = group.children().stream().anyMatch(child ->
                    child instanceof AIcDefsCanonicalElement element && !element.keyDefinitions().isEmpty());
            if (hasScoped) {
                result.append("    __scoped_key_definitions__ = {\n");
                for (var child : group.children()) {
                    if (!(child instanceof AIcDefsCanonicalElement element) || element.keyDefinitions().isEmpty()) continue;
                    result.append("        ").append(pyString(element.name())).append(": (\n");
                    for (var scoped : scopedIndexKeys(element, types)) {
                        result.append("            (").append(pyString(scoped.selector()))
                                .append(", ").append(pyString(scoped.index().name())).append(", (");
                        for (var path : scoped.index().fields()) result.append(pyString(path)).append(", ");
                        result.append("), ").append(scoped.index().required() ? "True" : "False")
                                .append("),\n");
                    }
                    result.append("        ),\n");
                }
                result.append("    }\n\n");
            }
        }
        if (fields.isEmpty()) result.append("    pass\n");
        for (int position = 0; position < fields.size(); position++) {
            var field = fields.get(position);
            if (inheritsXmlMember(type, field.sourceName())) continue;
            boolean virtualEntry = type.structure() instanceof AIcDefsCanonicalElementList group
                    && group.children().stream().filter(child -> child instanceof AIcDefsCanonicalElement element
                            && element.name().equals(field.sourceName()))
                    .map(child -> (AIcDefsCanonicalElement) child)
                    .flatMap(element -> element.sourceBindings().values().stream().flatMap(List::stream))
                    .anyMatch(binding -> "synthetic_map_key".equals(binding.representationKind())
                            || "synthetic_map_value".equals(binding.representationKind()));
            if (virtualEntry) {
                var collection = directList(type, field.sourceName());
                if (collection != null) result.append(constraintAnnotations(collection, false));
                result.append("    @abstractmethod\n    def ").append(field.getter())
                        .append("(self) -> ").append(field.type())
                        .append(":\n        \"\"\"Return synthetic indexed-map entry key/value.\"\"\"\n"
                                + "        raise NotImplementedError\n\n");
                continue;
            }
            String required = field.minimum() == 0 ? "optional" : "required";
            String doc = pyDoc(field.description().isBlank() ? "Canonical field " + field.sourceName() : field.description());
            var metadata = type.structure() instanceof AIcDefsCanonicalElementList fieldsGroup
                    ? fieldsGroup.children().stream().filter(child ->
                            child instanceof AIcDefsCanonicalElement element
                                    && element.name().equals(field.sourceName()))
                            .map(child -> (AIcDefsCanonicalElement) child).findFirst().orElse(null)
                    : null;
            var constrained = constrainedValue(type, field.sourceName(), types);
            int countMinimum = constrained instanceof AIcDefsCanonicalCollectionNode collection
                    ? collection.minItemCount() : field.minimum();
            int countMaximum = constrained instanceof AIcDefsCanonicalCollectionNode collection
                    ? collection.maxItemCount() : field.maximum();
            result.append(embeddingAnnotations(metadata != null ? metadata : type.structure() instanceof AIcDefsCanonicalElementList locGroup ? locGroup.children().stream().filter(aChild -> aChild instanceof AIcDefsCanonicalCollectionNode aList && aList.name().equals(field.sourceName())).findFirst().orElse(null) : null, type, false));
            if (hasXmlWires && (!commonProjection || !representations.isEmpty())) appendPythonXmlField(result, type, field.sourceName(), types);
            if (commonProjection) {
            result.append("    @AIaDataObjectField(")
                    .append("dataFieldName=" + pyString(field.sourceName()))
                    .append(", presence=AInFieldPresenceKind.")
                    .append(field.minimum() > 0 ? "REQUIRED" : "ALLOWED")
                    .append(", allows_null=").append(metadata != null && metadata.isNullAllowed() ? "True" : "False")
                    .append(", order=").append(position)
                    .append(", min_item_count=").append(countMinimum)
                    .append(", max_item_count=").append(countMaximum)
                    .append(", is_empty_allowed=").append(metadata != null && metadata.isEmptyAllowed() ? "True" : "False");
            if (constrained instanceof AIcDefsCanonicalResolutionTerminalTypeNode locVariant && locVariant.resolutionTerminalTypeNodeKind() == AIngResolutionTerminalTypeNodeKind_1.VARIANT_OBJECT && locVariant.format().startsWith("sibling:")) {
                String[] locNames = locVariant.format().split(":");
                result.append(", variant_schema_id_field=").append(pyString(locNames[1])).append(", variant_schema_version_field=").append(pyString(locNames[2]));
            }
            if (metadata != null && !metadata.defaultKind().isEmpty()
                    && (defaultEnumType(metadata.structure(), types) != null || defaultCollection(metadata.structure(), types) != null)) {
                result.append(", expected_type=").append(field.type());
            }
            result.append(")\n");
            if (metadata != null && !metadata.defaultKind().isEmpty()) {
                String locFactory = defaultCollection(metadata.structure(), types) != null ? "Collection" : "Scalar";
                locDefaultFactories.add(locFactory);
                result.append("    @AIaDataObjectFieldDefault(kind=AInDataObjectFieldDefaultKind.")
                        .append(metadata.defaultKind())
                        .append(", default_value_factory=AIaCategoryProviderFactoryDefinition(")
                        .append("AIiFieldDefault")
                        .append(locFactory)
                        .append("ValueFactory), default_arguments=(");
                String locArguments = defaultArguments(metadata.structure(), types, metadata.defaultValue(), field.type(), false);
                result.append(locArguments).append(locArguments.isEmpty() ? "))\n" : ",))\n");
            }
            result.append(constraintAnnotations(constrained, false));
            }
            result.append("    @abstractmethod\n    def ").append(field.getter()).append("(self) -> ")
                    .append(field.type()).append(":\n        \"\"\"Return ")
                    .append(doc).append(" (").append(required).append(", cardinality ")
                    .append(countMinimum).append("..").append(countMaximum)
                    .append(").\"\"\"\n        raise NotImplementedError\n\n");

        }
        if (!locDefaultFactories.isEmpty()) {
            var locImports = new StringBuilder()
                    .append("from eu.algites.lib.data.dataobject.aia_data_object_field_default import AIaDataObjectFieldDefault\n")
                    .append("from eu.algites.lib.data.dataobject.ain_data_object_field_default_kind import AInDataObjectFieldDefaultKind\n")
                    .append("from eu.algites.lib.factory.cpdiscovery.aia_category_provider_factory_definition import AIaCategoryProviderFactoryDefinition\n");
            for (String locFactory : locDefaultFactories) {
                locImports.append("from eu.algites.lib.data.dataobject.aii_field_default_")
                        .append(locFactory.toLowerCase(java.util.Locale.ROOT)).append("_value_factory import AIiFieldDefault")
                        .append(locFactory).append("ValueFactory\n");
            }
            result.insert(locDefaultImportPosition, locImports);
        }
        return result.toString();
    }

    /**
     * Validates a resolved lexical identifier against the target language keywords.
     *
     * @param value resolved naming-catalog token
     * @param javaTarget whether the output syntax is Java
     * @return unchanged validated identifier
     */
    private static String identifier(String value, boolean javaTarget) {
        Objects.requireNonNull(value, "identifier");
        if (!(javaTarget ? JAVA_ID : PYTHON_ID).matcher(value).matches() ||
                (javaTarget ? JAVA_RESERVED : PYTHON_RESERVED).contains(value)) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00654__INVALID_NAMING_CATALOG_IDENTIFIER, String.valueOf((javaTarget ? "Java" : "Python")), String.valueOf(value)));
        }
        return value;
    }

    /**
     * Escapes a source string for safe HTML/Javadoc inclusion.
     *
     * @param value arbitrary source text
     * @return literal-text-safe Javadoc payload
     */
    private static String javaDoc(String value) {
        var escaped = value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("*/", "* /").replace('\n', ' ').replace('\r', ' ');
        StringBuilder result = new StringBuilder();
        for (int position = 0; position < escaped.length(); position++) {
            char current = escaped.charAt(position);
            if (current < 32 && current != '\t') {
                result.append(String.format("[U+%04X]", (int) current));
            } else {
                result.append(current);
            }
        }
        return result.toString();
    }

    /**
     * Escapes a source string for a Python triple-quoted documentation literal.
     *
     * @param value arbitrary source documentation
     * @return source-safe docstring payload
     */
    private static String pyDoc(String value) {
        return value.replace("\\", "\\\\").replace("\"\"\"", "\\\"\\\"\\\"")
                .replace('\n', ' ').replace('\r', ' ');
    }

    /**
     * Quotes any lexical code as a Java string literal, retaining control characters.
     *
     * @param value original enum code
     * @return escaped Java string literal
     */
    private static String javaString(String value) {
        StringBuilder result = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> result.append("\\\"");
                case '\\' -> result.append("\\\\");
                case '\n' -> result.append("\\n");
                case '\r' -> result.append("\\r");
                case '\t' -> result.append("\\t");
                default -> {
                    if (c < 32) result.append(String.format("\\%03o", (int) c));
                    else result.append(c);
                }
            }
        }
        return result.append('"').toString();
    }

    /**
     * Converts a validated scalar wire code into an exact Java/Python literal.
     * Arbitrary-precision integer values are supported without rounding; a
     * decimal {@code NUMBER} requires a later lossless decimal parsing layer.
     *
     * @param wire the exact source code from the canonical schema
     * @param kind the canonical scalar kind of the enum
     * @param javaTarget whether to render Java instead of Python
     * @return a valid exact-value language literal
     * @throws IllegalArgumentException if lexical syntax is invalid
     * @throws UnsupportedOperationException if the scalar kind is unsupported
     */
    private static String enumLiteral(String wire, AIngResolutionTerminalTypeNodeKind_1 kind, boolean javaTarget) {
        return switch (kind) {
            case STRING -> javaTarget ? javaString(wire) : pyString(wire);
            case URI -> { java.net.URI.create(wire); yield javaTarget ? "java.net.URI.create(" + javaString(wire) + ")" : "AIcUri(" + pyString(wire) + ")"; }
            case INTEGER -> {
                if (!wire.matches("0|-?[1-9][0-9]*")) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00655__INVALID_INTEGER_ENUM_CODE, String.valueOf(wire)));
                }
                yield javaTarget ? "new java.math.BigInteger(" + javaString(wire) + ")" : wire;
            }
            case BOOLEAN -> {
                if (!wire.equals("true") && !wire.equals("false")) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00656__INVALID_BOOLEAN_ENUM_CODE, String.valueOf(wire)));
                }
                yield javaTarget ? wire : wire.equals("true") ? "True" : "False";
            }
            default -> throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00657__EXACT_ENUM_CODE_UNSUPPORTED_FOR, String.valueOf(kind)));
        };
    }

    /**
     * Quotes the original lexical enum code in Python syntax.
     *
     * @param value original wire code
     * @return escaped Python string literal
     */
    private static String pyString(String value) {
        return javaString(value);
    }
}
