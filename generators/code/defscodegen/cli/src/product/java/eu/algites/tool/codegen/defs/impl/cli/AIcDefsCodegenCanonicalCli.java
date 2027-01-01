package eu.algites.tool.codegen.defs.impl.cli;

import eu.algites.lib.naming.convention.AIiNameComponentValue;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import eu.algites.tool.codegen.common.AIcCodegenNamingProfileResolver;
import eu.algites.tool.codegen.common.AIcCodegenNamingCatalogResolver;
import eu.algites.tool.codegen.common.AIcCodegenWorkspace;
import eu.algites.lib.naming.convention.AIiNameConventionCatalog;
import eu.algites.lib.naming.convention.impl.standard.AIcNameConventionCatalog;
import eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalCompiler;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalSchemaFrontend;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenSemanticIdentity.*;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalSourceEmitter;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalSchemaValidator;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenSchemaReferenceResolver;
import eu.algites.tool.codegen.defs.impl.standard.AIcdDefsCodegenSourceDocument;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenSchemaIdentity;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.InputSource;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Native Java entry point for canonical Defs Codegen. The public CLI accepts
 * only documented technology-qualified Defs input/dependency and naming
 * parameters. Any private batch manifests are created and consumed entirely
 * within this generator, never by bootstrap or a public caller.
 *
 * <p>The Java compiler generates Java and Python from one canonical graph.
 * A remotely resolved schema does not by itself prove a compiled external
 * parent contract exists.</p>
 *
 * @author linhart1
 */
public final class AIcDefsCodegenCanonicalCli {
    /** UTF-8 JSON parser for manifest documents and canonical source schemas. */
    private static final ObjectMapper JSON = new ObjectMapper();
    /** YAML parser for naming catalogs and YAMLDEFS source documents. */
    private static final ObjectMapper YAML = new ObjectMapper(new YAMLFactory());

    /**
     * One manifest's staged source outputs and source-neutral canonical graph.
     * @param outputs generated repository-relative source files
     * @param common source-neutral types requiring batch coalescing
     */
    private record ManifestOutput(Map<String, AIcDefsCodegenCanonicalSourceEmitter.Output> outputs,
            Map<String, AIcDefsCodegenCanonicalSourceEmitter.CommonProjection> common) { }

    private record PreparedManifest(Path root, Map<String,Object> options,
            AIcDefsCodegenCanonicalCompiler.Prepared prepared) {}
    /** Prevent instantiation of a stateless CLI. */
    private AIcDefsCodegenCanonicalCli() { }

    /**
     * Command line entry point.
     * @param args qualified public Defs CLI arguments, including source selectors
     * @throws Exception on parsing, schema validation, missing dependencies or publishing failures
     */
    public static void main(String[] args) throws Exception {
        try {
            run(List.of(args));
        } catch (Exception locFailure) {
            if (eu.algites.tool.codegen.common.AIcCodegenDiagnostics.findFatal(locFailure) == null) throw locFailure;
            eu.algites.tool.codegen.common.AIcCodegenDiagnostics.exitOnExpectedError(locFailure, "Defs Codegen (Java)");
        }
    }

    /**
     * Compile and publish sources selected by the standard qualified CLI.
     * @param args command-line arguments identical to the Python native CLI
     * @return zero after successful completion
     * @throws Exception for invalid input, unsupported constructs or I/O failures
     */
    public static int run(List<String> args) throws Exception {
        Objects.requireNonNull(args, "args");
        return AIcDefsCodegenStandardCli.run(args);
    }

    /**
     * Consume compiler-private batch files created in a UUID workspace by
     * {@link AIcDefsCodegenStandardCli}. Not part of the public CLI protocol.
     * @param args internal batch paths and optional verification switch
     * @return zero on successful internal compilation
     * @throws Exception for invalid or inconsistent canonical definitions
     */
    static int runInternalBatches(List<String> args) throws Exception {
        var manifests = new ArrayList<Path>();
        boolean check = false;
        boolean cleanup = false;
        for (int index = 0; index < args.size(); index++) {
            switch (args.get(index)) {
                case "--manifest" -> {
                    if (++index >= args.size()) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00457__MISSING_MANIFEST_VALUE));
                    manifests.add(Path.of(args.get(index)).toRealPath());
                }
                case "--check" -> check = true;
                case "--cleanup-output-folder-before-generation" -> cleanup = true;
                default -> throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00458__UNKNOWN_NATIVE_DEFS_CLI_ARGUMENT, String.valueOf(args.get(index))));
            }
        }
        if (check && cleanup) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00459__CHECK_AND_CLEANUP_CONFLICT));
        if (manifests.isEmpty()) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00460__AT_LEAST_ONE_MANIFEST_IS_REQUIRED));
        Path repository = null;
        Map<String, AIcDefsCodegenCanonicalSourceEmitter.Output> locStaged = new LinkedHashMap<>();
        Map<String, String> pending = new LinkedHashMap<>();
        Map<String, List<AIcDefsCodegenCanonicalSourceEmitter.CommonProjection>> commonGroups =
                new LinkedHashMap<>();
        var prepared = new ArrayList<PreparedManifest>();
        var registry = new SchemaRegistry(manifests);
        for (Path manifest : manifests) {
            Map<String, Object> document = registry.options.get(manifest);
            Path root = absolute(manifest, string(document, "repository_root"));
            if (!Files.isDirectory(root)) throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00461__MISSING_REPOSITORY, String.valueOf(root)));
            if (repository != null && !repository.equals(root)) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00462__ALL_DEFS_MANIFESTS_MUST_SHARE_A_REPOSITORY_ROOT));
            }
            repository = root;
            prepared.add(compile(manifest, document, root, registry));
        }
        var compiled = AIcDefsCodegenCanonicalCompiler.renderPrepared(
                prepared.stream().map(PreparedManifest::prepared).toList(), (alias, type) -> {
                    var origins = registry.aliases.getOrDefault(alias, Set.of());
                    return type.sourceBindings().values().stream().flatMap(List::stream).anyMatch(binding ->
                        origins.contains(new SchemaRegistry.Origin(binding.sourceResource(), binding.sourcePointer()))
                        || binding.referenceIdentities().stream().anyMatch(id -> origins.contains(new SchemaRegistry.Origin(binding.sourceResource(), id))));
                });
        for(int index=0;index<prepared.size();index++){
            var manifest=prepared.get(index);
            ManifestOutput produced=materialize(manifest.root(),manifest.options(),compiled.get(index));
            for (var entry : produced.common().entrySet()) {
                commonGroups.computeIfAbsent(entry.getKey(), ignored -> new ArrayList<>())
                        .add(entry.getValue());
            }
            for (var output : produced.outputs().entrySet()) {
                if (produced.common().containsKey(output.getKey())) continue;
                locStaged.merge(output.getKey(), output.getValue(),
                        (aExisting, aNext) -> AIcDefsCodegenEnumCoalescer.merge(output.getKey(), aExisting, aNext));
            }
        }
        locStaged.forEach((aPath, aOutput) -> pending.put(aPath, aOutput.sourceText()));
        for (var entry : commonGroups.entrySet()) {
            String path = entry.getKey();
            if (pending.containsKey(path)) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00463__COMMON_SPECIFIC_SOURCE_COLLISION_AT, String.valueOf(path)));
            }
            pending.put(path, AIcDefsCodegenCanonicalSourceEmitter.mergeCommon(path, entry.getValue()));
        }
        publish(Objects.requireNonNull(repository), pending, check, cleanup);
        pending.keySet().forEach(System.out::println);
        return 0;
    }

    /**
     * Parse one manifest and compile its complete schema and naming context.
     * @param manifest manifest filename used for relative configuration paths
     * @param options validated manifest mapping
     * @param root canonical root of the output repository
     * @return repository-relative generated paths and complete source strings
     * @throws Exception on unsupported input or invalid schema provenance
     */
    private static List<AIcdDefsCodegenSourceDocument> documents(Path manifest, Map<String,Object> options, Path root) throws Exception {
        var documents = new ArrayList<AIcdDefsCodegenSourceDocument>();
        Map<String, Object> inputNaming = mapping(options.get("input_naming"), "input_naming");
        var inputCatalogs = new LinkedHashMap<String, AIiNameConventionCatalog<?>>();
        var locLocations = options.containsKey("schema_source_locations_property_file")
                ? AIcDefsCodegenSchemaReferenceResolver.readSourceLocations(absolute(manifest, string(options, "schema_source_locations_property_file")))
                : Map.<String,String>of();
        for (Object raw : array(options, "inputs")) {
            Map<String, Object> input = mapping(raw, "input");
            String kind = string(input, "kind").toUpperCase(java.util.Locale.ROOT);
            var sourceKind = AIngSourceInputKind_1.valueOf(kind);
            String relative = string(input, "path");
            Path file = inside(root, relative, false);
            Object content = sourceKind == AIngSourceInputKind_1.XMLDEFS
                    ? Files.readString(file) : read(file);
            String family = kind.toLowerCase(java.util.Locale.ROOT);
            Map<String, Object> selected = mapping(inputNaming.get(family), "input_naming/" + family);
            if (selected.get("identity_from_identifier_profile") == null && selected.get("identity_from_source_location_profile") == null)
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00756__MISSING_SCHEMA_IDENTITY_CONFIGURATION, sourceKind.name()));
            String catalogPath = (String) selected.get("catalog");
            String sourceProfile = string(selected, "profile");
            String locCatalogKey = family + ":" + catalogPath;
            var catalog = inputCatalogs.get(locCatalogKey);
            if (catalog == null) {
                catalog = AIcCodegenNamingCatalogResolver.resolve(family, catalogPath == null ? List.of() : List.of(catalogPath), manifest.toAbsolutePath().getParent());
                inputCatalogs.put(locCatalogKey, catalog);
            }
            var locMatches = catalog.parseNameByMatchingConventions(file.getFileName().toString(),
                    List.of("file_name_stem", "file_name_suffix"), Set.of(sourceProfile));
            var locMatched = locMatches.size() == 1 ? locMatches.get(0) : null;
            if (locMatched == null || !locMatched.extractedVariableValues().containsKey("identifier")) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00711__FILENAME_DOES_NOT_MATCH_WITH_IDENTIFIER_AND_VERSION, String.valueOf(file), String.valueOf(sourceProfile)));
            }
            String identifierRule = catalog.evaluateVariableConventionIdInNameComposition(sourceProfile, "file_name_stem", "identifier");
            String rootName = catalog.composeNameFromVariableValues(sourceProfile, "type_name", locMatched.extractedVariableValues(), java.util.Collections.singletonMap("identifier", identifierRule));
            String locIdentifierProfile = (String) selected.get("identity_from_identifier_profile");
            String locLocationProfile = (String) selected.get("identity_from_source_location_profile");
            String locDeclaredId = AIcDefsCodegenSchemaIdentity.declaredSchemaId(sourceKind, content);
            String locSourceLocation = locDeclaredId == null ? null : locLocations.get(locDeclaredId);
            var identityKey = AIcDefsCodegenSchemaIdentity.extract(sourceKind, content, relative,
                    locIdentifierProfile != null || locLocationProfile != null ? catalog : null,
                    locIdentifierProfile, locSourceLocation, locLocationProfile);
            if (identityKey == null)
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00755__MISSING_SCHEMA_IDENTITY_SOURCE, String.valueOf(relative)));
            documents.add(new AIcdDefsCodegenSourceDocument(sourceKind, relative, content,
                    rootName, string(options,"package_name").replace('.','/') + "/" + AIiNameComponentValue.requireSingleValue(locMatched.extractedVariableValues(), "identifier"), identityKey));
        }
        if (documents.isEmpty()) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00464__NO_DEFS_INPUT_DOCUMENTS));
        return List.copyOf(documents);
    }


    /** Invocation-scoped document and declaration index, independent of output order. */
    private static final class SchemaRegistry {
        record Origin(String resource, String pointer) {}
        final Map<Path, Map<String,Object>> options = new LinkedHashMap<>();
        final Map<Path, List<AIcdDefsCodegenSourceDocument>> batches = new LinkedHashMap<>();
        final Map<String, AIcdDefsCodegenSourceDocument> documents = new LinkedHashMap<>();
        final Map<String, String> uris = new LinkedHashMap<>();
        final Map<String, List<AIcdDefsCodegenSourceDocument>> xmlNamespaces = new LinkedHashMap<>();
        final Map<String, Set<Origin>> aliases = new LinkedHashMap<>();
        final Map<String, Map<String,Object>> scalars = new LinkedHashMap<>();

        SchemaRegistry(List<Path> manifests) throws Exception {
            Path repository = null;
            for (Path manifest : manifests) {
                var config = read(manifest);
                Path root = absolute(manifest, string(config, "repository_root"));
                if (repository != null && !repository.equals(root)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00086__ALL_DEFS_INPUTS_MUST_SHARE_ONE_REPOSITORY_ROOT));
                repository = root;
                var docs = documents(manifest, config, root);
                options.put(manifest, config);
                batches.put(manifest, docs);
                for (var doc : docs)
                    if (documents.putIfAbsent(doc.resource(), doc) == null) register(doc);
            }
        }

        void register(AIcdDefsCodegenSourceDocument doc) throws Exception {
            if (!(doc.content() instanceof Map<?,?> raw)) {
                var factory = DocumentBuilderFactory.newInstance();
                factory.setNamespaceAware(true);
                factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                var xml = factory.newDocumentBuilder().parse(new InputSource(new StringReader((String)doc.content()))).getDocumentElement();
                String namespace = xml.getAttribute("targetNamespace");
                String prefix = namespace.isEmpty() ? "" : "{" + namespace + "}";
                xmlNamespaces.computeIfAbsent(namespace, k -> new ArrayList<>()).add(doc);
                for (Node child = xml.getFirstChild(); child != null; child = child.getNextSibling()) {
                    if (!(child instanceof Element el) || !XMLConstants.W3C_XML_SCHEMA_NS_URI.equals(el.getNamespaceURI())) continue;
                    String name = el.getAttribute("name");
                    if (name.isEmpty()) continue;
                    if (("complexType".equals(el.getLocalName()) && !AIcDefsCodegenCanonicalSchemaFrontend.isXmlCollectionWrapper(el, doc.resource()))
                            || ("simpleType".equals(el.getLocalName()) && el.getElementsByTagNameNS(XMLConstants.W3C_XML_SCHEMA_NS_URI, "enumeration").getLength() > 0))
                        add(prefix + name, new Origin(doc.resource(), "xml:type:" + prefix + name));
                    else if ("element".equals(el.getLocalName()))
                        add("xml:element:" + prefix + name, new Origin(doc.resource(), "xml:element:" + prefix + name));
                }
                return;
            }
            var source = mapping(raw, "schema");
            String base = String.valueOf(source.getOrDefault("$id", "")).replaceFirst("#$", "");
            if (!base.isEmpty()) {
                String previous = uris.putIfAbsent(base, doc.resource());
                if (previous != null && !previous.equals(doc.resource()))
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00092__DUPLICATE_SCHEMA_URI_USE_DISTINCT_DOCUMENT_IDS, String.valueOf(base), String.valueOf(previous), String.valueOf(doc.resource())));
            }
            var definitions = new LinkedHashMap<String, Object>();
            definitions.put("#", source);
            for (String container : List.of("$defs", "definitions"))
                if (source.get(container) instanceof Map<?,?> defs)
                    defs.forEach((name, value) -> definitions.put("#/" + container + "/" + String.valueOf(name).replace("~", "~0").replace("/", "~1"), value));
            String rootRef = String.valueOf(source.getOrDefault("$ref", ""));
            boolean direct = rootRef.startsWith("#/$defs/") && !rootRef.substring(8).contains("/")
                    && source.get("$defs") instanceof Map<?,?> defs && defs.containsKey(rootRef.substring(8))
                    && java.util.Collections.disjoint(source.keySet(), Set.of("type", "properties", "additionalProperties",
                    "items", "prefixItems", "oneOf", "anyOf", "enum", "const", "required", "minItems", "maxItems",
                    "allOf", "not", "if", "then", "else", "patternProperties", "contains", "propertyNames",
                    "minProperties", "maxProperties", "unevaluatedProperties"));
            for (var entry : definitions.entrySet()) {
                String pointer = entry.getKey();
                if (!(entry.getValue() instanceof Map<?,?> value) || (direct && pointer.equals("#"))) continue;
                var declaration = mapping(value, "declaration");
                var ids = new java.util.LinkedHashSet<String>();
                ids.add(doc.resource() + pointer);
                if (!base.isEmpty()) {
                    ids.add(base + pointer);
                    if (declaration.get("$anchor") instanceof String anchor) ids.add(base + "#" + anchor);
                }
                if (pointer.equals("#") || (direct && pointer.equals(rootRef))) {
                    ids.add(doc.resource()); ids.add(doc.resource() + "#");
                    if (!base.isEmpty()) {
                        ids.add(base); ids.add(base + "#");
                        if (direct && source.get("$anchor") instanceof String anchor) ids.add(base + "#" + anchor);
                    }
                }
                if (!pointer.equals("#") && declaration.get("$id") instanceof String id)
                    ids.add(java.net.URI.create(base).resolve(id).toString());
                if (AIcDefsCodegenCanonicalSchemaFrontend.isPlainScalarSchema(declaration))
                    ids.forEach(id -> scalars.put(id, declaration));
                else if (declaration.get("enum") instanceof List<?> || "object".equals(declaration.get("type"))
                        || (declaration.get("type") instanceof List<?> kinds && kinds.contains("object"))
                        || declaration.containsKey("properties") || declaration.containsKey("allOf")
                        || declaration.containsKey("$ref") || declaration.containsKey("$anchor"))
                    ids.forEach(id -> add(id, new Origin(doc.resource(), pointer)));
            }
        }

        void add(String alias, Origin origin) {
            aliases.computeIfAbsent(alias, k -> new java.util.LinkedHashSet<>()).add(origin);
        }

        /** Select the reachable invocation documents, not unrelated emission inputs. */
        List<AIcdDefsCodegenSourceDocument> dependenciesFor(List<AIcdDefsCodegenSourceDocument> aDocuments) throws Exception {
            var locSeen = new java.util.HashSet<String>();
            aDocuments.forEach(aDocument -> locSeen.add(aDocument.resource()));
            var locPending = new java.util.ArrayDeque<>(aDocuments);
            var locDependencies = new ArrayList<AIcdDefsCodegenSourceDocument>();
            while (!locPending.isEmpty()) {
                var locSource = locPending.removeFirst();
                var locResources = new java.util.TreeSet<String>();
                if (locSource.kind() == AIngSourceInputKind_1.XMLDEFS) {
                    var locFactory = DocumentBuilderFactory.newInstance();
                    locFactory.setNamespaceAware(true);
                    locFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                    var locRoot = locFactory.newDocumentBuilder().parse(new InputSource(new StringReader((String) locSource.content()))).getDocumentElement();
                    for (Node locChild = locRoot.getFirstChild(); locChild != null; locChild = locChild.getNextSibling()) {
                        if (!(locChild instanceof Element locElement) || !XMLConstants.W3C_XML_SCHEMA_NS_URI.equals(locElement.getNamespaceURI())
                                || !"import".equals(locElement.getLocalName())) continue;
                        String locLocation = locElement.getAttribute("schemaLocation");
                        String locNamespace = locElement.getAttribute("namespace");
                        var locMatches = xmlNamespaces.getOrDefault(locNamespace, List.of());
                        if (!locNamespace.isBlank() && locMatches.size() == 1) {
                            locResources.add(locMatches.get(0).resource());
                        } else {
                            String locResource = java.net.URI.create(locSource.resource()).resolve(locLocation).toString();
                            if (documents.containsKey(locResource)) locResources.add(locResource);
                        }
                    }
                } else {
                    var locSchema = mapping(locSource.content(), "schema");
                    String locBase = String.valueOf(locSchema.getOrDefault("$id", locSource.resource()));
                    var locReferences = new java.util.LinkedHashSet<String>();
                    collectJsonContractRefs(locSchema, locReferences);
                    for (String locReference : locReferences) {
                        String locQualified = java.net.URI.create(locBase).resolve(locReference).toString();
                        for (String locAlias : List.of(locQualified, locQualified.split("#", 2)[0])) {
                            for (var locOrigin : aliases.getOrDefault(locAlias, Set.of())) locResources.add(locOrigin.resource());
                            if (uris.containsKey(locAlias)) locResources.add(uris.get(locAlias));
                            if (documents.containsKey(locAlias)) locResources.add(locAlias);
                        }
                        if (!aliases.containsKey(locQualified)) {
                            for (var locOrigin : aliases.getOrDefault(locReference, Set.of())) locResources.add(locOrigin.resource());
                        }
                    }
                }
                for (String locResource : locResources) {
                    if (!locSeen.add(locResource)) continue;
                    var locDocument = documents.get(locResource);
                    locPending.addLast(locDocument);
                    locDependencies.add(locDocument);
                }
            }
            return locDependencies;
        }

        Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> external(List<AIcdDefsCodegenSourceDocument> docs) {
            var local = docs.stream().map(AIcdDefsCodegenSourceDocument::resource).collect(java.util.stream.Collectors.toSet());
            var result = new LinkedHashMap<String, AIcDefsCodegenCanonicalSourceEmitter.Names>();
            aliases.forEach((alias, origins) -> {
                if (origins.stream().noneMatch(origin -> local.contains(origin.resource())))
                    result.put(alias, AIcDefsCodegenCanonicalCompiler.PENDING_CONTRACT);
            });
            return result;
        }
    }

    private static PreparedManifest compile(Path manifest, Map<String, Object> options, Path root,
            SchemaRegistry registry) throws Exception {
        var documents=registry.batches.get(manifest);
        var selectedContracts=registry.external(documents);
        Path canonical = absolute(manifest, string(options, "canonical_schema"));
        Map<String, Object> canonicalSchema = read(canonical);
        if (!canonicalSchema.containsKey("$defs") || !canonicalSchema.containsKey("$id")) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00465__MISSING_OR_INCOMPLETE_GENERATED_CANONICAL_SCHEMA, String.valueOf(canonical)));
        }
        Map<String, Object> profiles = mapping(options.get("profiles"), "profiles");
        Map<String, Object> compositions = mapping(options.get("output_compositions"), "output compositions");
        if (!profiles.keySet().equals(Set.of("java")) || !compositions.keySet().equals(Set.of("java")))
            throw new IllegalArgumentException("Java DefsCodegen requires a Java-only output profile");
        var javaNaming = profile(manifest, "java", mapping(profiles.get("java"), "java profile"));
        if (options.containsKey("versions"))
            throw new IllegalArgumentException("Manifest versions are no longer supported; configure schema identity conventions");
        String packageName = string(options, "package_name");
        // The Java adapter validates the same published canonical-model schema
        // as the Python native pipeline; unknown schema keywords fail closed.
        boolean locIgnoreUnsupported = Boolean.TRUE.equals(options.get("ignore_unsupported_schema_keywords"));
        var schemaValidator = new AIcDefsCodegenCanonicalSchemaValidator(canonicalSchema, locIgnoreUnsupported);
        var compiler = new AIcDefsCodegenCanonicalCompiler(javaNaming, schemaValidator::validate,
                stringMap(mapping(compositions.get("java"), "java output compositions"), "java"),
                packageName).withIgnoreUnsupportedSchemaKeywords(locIgnoreUnsupported).withSemanticNaming(
                    IdentityKind.valueOf(String.valueOf(options.getOrDefault(
                        "semantic-structure-identity-path-resolution-kind","SCHEMA_NAMESPACE_ID_OR_FOLDER_PATH"))),
                    ConflictKind.valueOf(String.valueOf(options.getOrDefault(
                        "semantic-name-conflict-resolution-kind","SEMANTIC_NAME_SIMPLE_NUMBER_POSTFIX"))),
                    DisambiguationKind.valueOf(String.valueOf(options.getOrDefault(
                        "synthetic-type-name-disambiguation-kind","ON_CONFLICT"))));
        Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> external = new LinkedHashMap<>();
        Map<String, Object> declarations = mapping(options.getOrDefault("external_contracts", Map.of()),
                "external_contracts");
        var roots = new ArrayList<Path>();
        for (Object raw : arrayOrEmpty(options, "reference_roots")) {
            Path path = absolute(manifest, String.valueOf(raw));
            if (Files.isDirectory(path)) roots.add(path);
        }
        Path cache = options.containsKey("schema_cache")
                ? absolute(manifest, string(options, "schema_cache"))
                : Path.of(System.getProperty("user.home"), ".modustro/cache/defs-schemas");
        var resolver = new AIcDefsCodegenSchemaReferenceResolver(roots, cache,
                Duration.ofSeconds(20), options.containsKey("schema_retrieval_locations_property_file")
                        ? absolute(manifest, string(options, "schema_retrieval_locations_property_file")) : null);
        var dependencyDocuments = new ArrayList<>(registry.dependenciesFor(documents));
        var required = new java.util.LinkedHashSet<>(requiredExternalContracts(documents));
        var existingRequired = new java.util.LinkedHashSet<>(required);
        existingRequired.removeAll(selectedContracts.keySet());
        existingRequired.removeAll(registry.uris.keySet());
        var discovered = new LinkedHashMap<String, AIcDefsCodegenCanonicalSourceEmitter.Names>();
        if (!existingRequired.isEmpty())
            discovered.putAll(existingContracts(roots, existingRequired, nativeNaming(manifest, options, profiles, compositions)));
        discovered.putAll(selectedContracts);
        for (var entry : declarations.entrySet()) {
            var binding = mapping(entry.getValue(), "external contract " + entry.getKey());
            dependencyDocuments.add(dependencyDocument(resolver.resolve(entry.getKey(), null), options, manifest));
            external.put(entry.getKey(), new AIcDefsCodegenCanonicalSourceEmitter.Names(string(binding, "java")));
        }
        // Resolve the parent schema, then bind it to the previously generated
        // compiled interface. Availability of HTTPS content alone is not enough.
        var importedXsdTypes = new java.util.LinkedHashSet<String>();
        Map<String, String> locImportedXsdDocuments = new LinkedHashMap<>();
        Map<String, Map<String, Object>> locScalarSchemas = new LinkedHashMap<>();
        for (var input : documents) {
            if (input.kind() == AIngSourceInputKind_1.XMLDEFS) {
                for (var imported : xsdImports((String) input.content(), input.resource(), root,
                        resolver, discovered, external, locImportedXsdDocuments, registry)) {
                    importedXsdTypes.add(imported);
                }
                continue;
            }
            Map<String, Object> schema = mapping(input.content(), "schema");
            var needed = new java.util.LinkedHashSet<String>();
            collectJsonContractRefs(schema, needed);
            var locLocalUris = new java.util.HashSet<String>();
            for (var locDocument : documents) {
                if (locDocument.content() instanceof Map<?, ?> locSchema
                        && locSchema.get("$id") instanceof String locUri) locLocalUris.add(locUri);
            }
            for (String locReference : needed) {
                if (locReference.startsWith("#")) continue;
                String identity = java.net.URI.create(input.resource()).resolve(locReference).toString();
                if (schema.get("$id") instanceof String locBase) {
                    identity = java.net.URI.create(locBase).resolve(locReference).toString();
                }
                if (discovered.containsKey(locReference) && !discovered.containsKey(identity)) identity = locReference;
                if (registry.scalars.containsKey(identity)) {
                    locScalarSchemas.put(identity, registry.scalars.get(identity));
                    continue;
                }
                if (locLocalUris.contains(identity.split("#", 2)[0]) || documents.stream().map(AIcdDefsCodegenSourceDocument::resource).anyMatch(identity.split("#", 2)[0]::equals)) continue;
                if (!external.containsKey(identity)) {
                    var compiled = discovered.get(identity);
                    if (compiled == null) {
                        if (!identity.contains("#") && !locScalarSchemas.containsKey(identity)) {
                            var locResolved = resolver.hasMapping(identity) ? resolver.resolve(identity, null)
                                    : resolver.resolveLocal(identity, null);
                            if (locResolved != null) {
                                var locSchema = mapping(JSON.readValue(locResolved.content(), Object.class), "scalar schema");
                                if (eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalSchemaFrontend.isPlainScalarSchema(locSchema)) {
                                    locScalarSchemas.put(identity, locSchema);
                                }
                            }
                        }
                        continue; // Validation-only references need not denote API contracts.
                    }
                    // Selected contracts are verified by their own source batch.
                    if (!selectedContracts.containsKey(identity))
                        dependencyDocuments.add(dependencyDocument(resolver.resolve(identity, null), options, manifest));
                    external.put(identity, compiled);
                }
            }
        }
        external.entrySet().removeIf(e -> e.getValue().equals(AIcDefsCodegenCanonicalCompiler.PENDING_CONTRACT)
                && !required.contains(e.getKey()) && (e.getKey().startsWith("{") || e.getKey().startsWith("xml:element:")));
        for (var locEntry : locImportedXsdDocuments.entrySet())
            dependencyDocuments.add(dependencyDocument(AIngSourceInputKind_1.XMLDEFS,
                    locEntry.getKey(), locEntry.getValue(), options, manifest));
        for (var locEntry : locScalarSchemas.entrySet()) if (!locEntry.getKey().contains("#"))
            dependencyDocuments.add(classifyDependency(
                    locEntry.getKey(), locEntry.getValue(), options, manifest));
        var locXmlLocations = new LinkedHashMap<String, String>();
        var locSourceLocations = sourceLocations(options, manifest);
        for (var locDocument : documents) {
            String locLocation = AIcDefsCodegenSchemaIdentity.declaredSchemaSourceLocation(locDocument.kind(), locDocument.content());
            String locDeclaredId = AIcDefsCodegenSchemaIdentity.declaredSchemaId(locDocument.kind(), locDocument.content());
            if (locLocation == null && locDeclaredId != null) locLocation = locSourceLocations.get(locDeclaredId);
            if (locLocation != null && !locLocation.isEmpty()) locXmlLocations.put(locDocument.resource(), locLocation);
        }
        return new PreparedManifest(root,options,
                compiler.prepare(documents,external,Set.copyOf(importedXsdTypes),locScalarSchemas,locImportedXsdDocuments,dependencyDocuments,locXmlLocations));
    }
    /** Preserve the verified source, not just its published Java/Python symbols. */
    private static AIcdDefsCodegenSourceDocument dependencyDocument(
            AIcDefsCodegenSchemaReferenceResolver.ResolvedSchema resolved, Map<String,Object> aOptions,
            Path aManifest) throws Exception {
        String locUri = resolved.uri().toString();
        String locText = new String(resolved.content(), StandardCharsets.UTF_8);
        boolean locXml = locText.stripLeading().startsWith("<");
        Object locContent = locXml ? locText : JSON.readValue(resolved.content(), Object.class);
        return classifyDependency(locUri, locContent, aOptions, aManifest);
    }

    private static AIcdDefsCodegenSourceDocument classifyDependency(String aResource, Object aContent,
            Map<String,Object> aOptions, Path aManifest) throws Exception {
        if (aContent instanceof String locXml) {
            var locFactory = DocumentBuilderFactory.newInstance();
            locFactory.setNamespaceAware(true);
            locFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            locFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            locFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            var locRoot = locFactory.newDocumentBuilder().parse(new InputSource(new StringReader(locXml))).getDocumentElement();
            if (!XMLConstants.W3C_XML_SCHEMA_NS_URI.equals(locRoot.getNamespaceURI()) || !"schema".equals(locRoot.getLocalName()))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00759__INCOMPATIBLE_SCHEMA_CONTENT, aResource));
        } else if (!(aContent instanceof Map<?,?>)) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00759__INCOMPATIBLE_SCHEMA_CONTENT, aResource));
        }
        var locKinds = aContent instanceof String ? List.of(AIngSourceInputKind_1.XMLDEFS)
                : List.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS);
        var locMatches = new ArrayList<AIcdDefsCodegenSourceDocument>();
        var locSettings = mapping(aOptions.getOrDefault("input_naming", Map.of()), "input_naming");
        for (var locKind : locKinds) {
            var locSelected = mapping(locSettings.getOrDefault(locKind.name().toLowerCase(java.util.Locale.ROOT), Map.of()), "dependency naming");
            if (locSelected.get("identity_from_identifier_profile") == null && locSelected.get("identity_from_source_location_profile") == null) continue;
            try {
                locMatches.add(dependencyDocument(locKind, aResource, aContent, aOptions, aManifest));
            } catch (IllegalArgumentException aError) {
                /* This candidate did not resolve an identity. */
            }
        }
        if (locMatches.isEmpty())
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00757__UNRECOGNIZED_SCHEMA_KIND, aResource));
        if (locMatches.size() > 1)
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00758__AMBIGUOUS_SCHEMA_KIND, aResource, String.join(", ", locMatches.stream().map(locDocument -> locDocument.kind().name()).toList())));
        return locMatches.get(0);
    }

    private static AIcdDefsCodegenSourceDocument dependencyDocument(AIngSourceInputKind_1 aKind,
            String aResource, Object aContent, Map<String,Object> aOptions, Path aManifest) throws Exception {
        var locSettings = mapping(aOptions.getOrDefault("input_naming", Map.of()), "input_naming");
        var locSelected = mapping(locSettings.getOrDefault(aKind.name().toLowerCase(java.util.Locale.ROOT), Map.of()), "dependency naming");
        String locProfile = (String) locSelected.get("identity_from_identifier_profile");
        String locLocationProfile = (String) locSelected.get("identity_from_source_location_profile");
        var locCatalog = locProfile != null || locLocationProfile != null
                ? AIcCodegenNamingCatalogResolver.resolve(aKind.name().toLowerCase(java.util.Locale.ROOT),
                        locSelected.get("catalog") instanceof String locPath ? List.of(locPath) : List.of(), aManifest.toAbsolutePath().getParent()) : null;
        String locDeclaredId = AIcDefsCodegenSchemaIdentity.declaredSchemaId(aKind, aContent);
        String locSourceLocation = locDeclaredId == null ? null : sourceLocations(aOptions, aManifest).get(locDeclaredId);
        var locKey = AIcDefsCodegenSchemaIdentity.extract(aKind, aContent, aResource, locCatalog, locProfile,
                locSourceLocation, locLocationProfile);
        if (locKey == null)
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00755__MISSING_SCHEMA_IDENTITY_SOURCE, String.valueOf(aResource)));
        return new AIcdDefsCodegenSourceDocument(aKind, aResource, aContent, "", "", locKey);
    }

    private static Map<String, String> sourceLocations(Map<String, Object> aOptions, Path aManifest) throws IOException {
        return aOptions.containsKey("schema_source_locations_property_file")
                ? AIcDefsCodegenSchemaReferenceResolver.readSourceLocations(absolute(aManifest, string(aOptions, "schema_source_locations_property_file")))
                : Map.of();
    }

    private static ManifestOutput materialize(Path root,Map<String,Object> options,
            AIcDefsCodegenCanonicalCompiler.Compilation compiled) throws Exception {
        Map<String, Object> dirs = mapping(options.get("output_dirs"), "output_dirs");
        Map<String, AIcDefsCodegenCanonicalSourceEmitter.Output> result = new LinkedHashMap<>();
        Map<String, AIcDefsCodegenCanonicalSourceEmitter.CommonProjection> shared = new LinkedHashMap<>();
        for (var item : compiled.outputs()) {
            if (!dirs.containsKey(item.language())) continue;
            Path dir = inside(root, string(dirs, item.language()), true);
            Path destination = dir.resolve(item.relativePath()).normalize();
            if (!destination.startsWith(dir)) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00467__GENERATED_PATH_ESCAPES_OUTPUT_DIRECTORY, String.valueOf(destination)));
            }
            String relative = root.relativize(destination).toString().replace('\\', '/');
            if (result.putIfAbsent(relative, item) != null) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00468__DUPLICATE_JAVA_NATIVE_OUTPUT, String.valueOf(relative)));
            }
            var common = compiled.shared().get(item.relativePath());
            if (common != null) shared.put(relative, common);
        }
        return new ManifestOutput(Map.copyOf(result), Map.copyOf(shared));
    }

    /**
     * Determine which external compiled contracts are referenced by this batch.
     * Importing an XML schema alone does not mean that every named type in
     * that document is an API parent.  The selected type is identified through
     * the qualified QName actually used by a type/base reference.
     *
     * @param documents typed source declarations of the generation batch
     * @return exact public JSON schema IDs and imported XSD QNames
     * @throws Exception when XML is malformed or cannot be inspected securely
     */
    private static void collectJsonContractRefs(Object aNode, Set<String> aReferences) {
        if (aNode instanceof Map<?, ?> locMap) {
            if (locMap.get("$ref") instanceof String locRef) aReferences.add(locRef);
            if (locMap.get("x-algites-defscodegen-extends") instanceof List<?> locParents) {
                for (Object locParent : locParents) if (locParent instanceof String locRef) aReferences.add(locRef);
            }
            for (Object locValue : locMap.values()) collectJsonContractRefs(locValue, aReferences);
        } else if (aNode instanceof List<?> locList) {
            for (Object locValue : locList) collectJsonContractRefs(locValue, aReferences);
        }
    }

    private static Set<String> requiredExternalContracts(
            List<AIcdDefsCodegenSourceDocument> documents) throws Exception {
        Set<String> needed = new java.util.LinkedHashSet<>();
        var localUris = new java.util.HashSet<String>();
        for (var doc : documents) if (doc.content() instanceof Map<?,?> schema && schema.get("$id") instanceof String uri) localUris.add(uri);
        var factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setXIncludeAware(false);
        for (var source : documents) {
            if (source.kind() != AIngSourceInputKind_1.XMLDEFS) {
                Map<String, Object> schema = mapping(source.content(), "schema");
                var references = new java.util.LinkedHashSet<String>();
                collectJsonContractRefs(schema, references);
                for (Object reference : references) {
                    String id = String.valueOf(reference);
                    if (schema.get("$id") instanceof String base) id = java.net.URI.create(base).resolve(id).toString();
                    if (!String.valueOf(reference).startsWith("#") && id.split("#", 2)[0].contains(":")
                            && !localUris.contains(id.split("#",2)[0])) {
                        needed.add(id.split("#",2)[0]);
                        needed.add(id);
                    }
                }
                continue;
            }
            Element document = factory.newDocumentBuilder().parse(
                    new InputSource(new StringReader((String) source.content()))).getDocumentElement();
            Set<String> namespaces = new java.util.HashSet<>();
            for (int i = 0; i < document.getChildNodes().getLength(); i++) {
                Node child = document.getChildNodes().item(i);
                if (child instanceof Element element
                        && XMLConstants.W3C_XML_SCHEMA_NS_URI.equals(element.getNamespaceURI())
                        && "import".equals(element.getLocalName())) {
                    namespaces.add(element.getAttribute("namespace"));
                }
            }
            var pending = new java.util.ArrayDeque<Element>();
            pending.add(document);
            for (Element element; (element = pending.poll()) != null;) {
                for (String attribute : List.of("base", "type", "ref", "itemType",
                        "memberTypes", "substitutionGroup")) {
                    for (String qname : element.getAttribute(attribute).trim().split("\\s+")) {
                        int colon = qname.indexOf(':');
                        if (qname.isBlank() || colon == 0 || colon == qname.length() - 1) continue;
                        String namespace = element.lookupNamespaceURI(colon < 0 ? null : qname.substring(0, colon));
                        if (namespace != null && namespaces.contains(namespace)) {
                            String locLocal = qname.substring(colon + 1);
                            String locId = (namespace.isEmpty() ? "" : "{" + namespace + "}") + locLocal;
                            needed.add("ref".equals(attribute) && "element".equals(element.getLocalName())
                                    && XMLConstants.W3C_XML_SCHEMA_NS_URI.equals(element.getNamespaceURI())
                                    ? "xml:element:" + locId : "{" + namespace + "}" + locLocal);
                        }
                    }
                }
                for (int i = 0; i < element.getChildNodes().getLength(); i++) {
                    Node child = element.getChildNodes().item(i);
                    if (child instanceof Element nested) pending.add(nested);
                }
            }
        }
        return Set.copyOf(needed);
    }

    /**
     * Inspect verified generated DataObject contracts from declared dependency
     * checkouts. Only schema IDs/URLs and declaration identities are read; no
     * external Java code is loaded or executed.
     * @param roots declared source checkouts containing already generated contracts
     * @return public URI/QName to compiled Java technology names
     * @throws IOException on unreadable declared source roots
     */
    private static AIcDefsCodegenExternalContractIndex.NativeNaming nativeNaming(Path aManifest,
            Map<String, Object> aOptions, Map<String, Object> aProfiles, Map<String, Object> aCompositions) throws IOException {
        Map<String, AIiNameConventionCatalog<?>> locCatalogs = new LinkedHashMap<>();
        Map<String, Map<String, String>> locConventions = new LinkedHashMap<>();
        for (String locLanguage : aProfiles.keySet()) {
            if (!locLanguage.equals("java")) continue;
            locCatalogs.put(locLanguage, profile(aManifest, locLanguage, mapping(aProfiles.get(locLanguage), locLanguage)).catalog());
            locConventions.put(locLanguage, stringMap(mapping(aCompositions.get(locLanguage), locLanguage), locLanguage));
        }
        var locInput = mapping(aOptions.getOrDefault("input_naming", Map.of()), "input_naming");
        Set<String> locFormats = new java.util.LinkedHashSet<>();
        for (String locFormat : locInput.keySet()) {
            var locSettings = mapping(locInput.get(locFormat), locFormat);
            if (locSettings.get("identity_from_identifier_profile") != null || locSettings.get("identity_from_source_location_profile") != null)
                locFormats.add(locFormat);
        }
        var locXml = mapping(locInput.getOrDefault("xmldefs", Map.of()), "xmldefs");
        String locIdentifier = (String) locXml.get("identity_from_identifier_profile");
        String locLocation = (String) locXml.get("identity_from_source_location_profile");
        var locXmlCatalog = locFormats.contains("xmldefs") ? AIcCodegenNamingCatalogResolver.resolve("xmldefs",
                locXml.get("catalog") instanceof String locPath ? List.of(locPath) : List.of(), aManifest.toAbsolutePath().getParent()) : null;
        var locStandard = AIcDefsCodegenSchemaIdentity.STANDARD_PROFILE.equals(locIdentifier)
                || AIcDefsCodegenSchemaIdentity.STANDARD_PROFILE.equals(locLocation)
                ? AIcNameConventionCatalog.loadResource("standard-schema-identity-conventions.yml") : null;
        return new AIcDefsCodegenExternalContractIndex.NativeNaming(locCatalogs, locConventions, locFormats,
                (aNamespace, aLocation) -> {
                    String locRaw = locIdentifier != null && !aNamespace.isBlank() ? aNamespace : aLocation;
                    String locProfile = locIdentifier != null && !aNamespace.isBlank() ? locIdentifier : locLocation;
                    if (locProfile == null || locRaw.isBlank()) return null;
                    var locCatalog = AIcDefsCodegenSchemaIdentity.STANDARD_PROFILE.equals(locProfile) ? locStandard : locXmlCatalog;
                    if (!locCatalog.isNameMatchingConventionForStructuralRole(locProfile, "schema_identity", locRaw)) return null;
                    return AIcDefsCodegenSchemaIdentity.extractDeclared(locRaw, locRaw, locCatalog, locProfile);
                });
    }

    static Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> existingContracts(
            List<Path> aRoots, Set<String> aRequired, AIcDefsCodegenExternalContractIndex.NativeNaming aNaming) throws IOException {
        Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> locResult = new LinkedHashMap<>();
        for (var locEntry : AIcDefsCodegenExternalContractIndex.resolve(aRoots, aRequired, aNaming).entrySet()) {
            var locSymbols = locEntry.getValue();
            locResult.put(locEntry.getKey(), new AIcDefsCodegenCanonicalSourceEmitter.Names(
                    locSymbols.javaType(), "", "", locSymbols.identity()));
        }
        return locResult;
    }

    /**
     * Verify XSD import namespaces without converting helper type imports
     * into duplicate parent DataObject contracts.
     * @param source XSD document text
     * @param resource original source resource, used for local import resolution
     * @param root repository root
     * @param resolver approved HTTPS/local schema resolver
     * @param discovered already compiled schema contracts
     * @param external output map of needed typed external parent contracts
     * @return externally verified QNames of XSD declarations
     * @throws Exception on invalid XML, missing schema or wrong namespace
     */
    private static Set<String> xsdImports(String source, String resource, Path root,
            AIcDefsCodegenSchemaReferenceResolver resolver,
            Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> discovered,
            Map<String, AIcDefsCodegenCanonicalSourceEmitter.Names> external, Map<String, String> aImportedDocuments, SchemaRegistry registry) throws Exception {
        var factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setXIncludeAware(false);
        var rootXml = factory.newDocumentBuilder().parse(new InputSource(new StringReader(source))).getDocumentElement();
        var result = new java.util.LinkedHashSet<String>();
        for (int i = 0; i < rootXml.getChildNodes().getLength(); i++) {
            Node node = rootXml.getChildNodes().item(i);
            if (!(node instanceof Element element) ||
                    !XMLConstants.W3C_XML_SCHEMA_NS_URI.equals(element.getNamespaceURI()) ||
                    !"import".equals(element.getLocalName())) continue;
            String location = element.getAttribute("schemaLocation");
            String namespace = element.getAttribute("namespace");
            var locLocalSchema = namespace.isBlank() ? null : resolver.resolveLocal(location.isBlank() ? namespace : location, namespace);
            if (location.isBlank() && !resolver.hasMapping(namespace) && locLocalSchema == null && !registry.xmlNamespaces.containsKey(namespace)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00469__XSD_IMPORT_REQUIRES_SCHEMALOCATION));
            String content;
            String locDocumentKey = location.isBlank() ? namespace : location;
            if (locLocalSchema != null || resolver.hasMapping(namespace) || registry.xmlNamespaces.containsKey(namespace) || location.startsWith("https://")) {
                var indexed = registry.xmlNamespaces.getOrDefault(namespace, List.of());
                if (indexed.size() == 1) {
                    content = (String) indexed.get(0).content();
                    locDocumentKey = indexed.get(0).resource();
                } else {
                    var locResolved = locLocalSchema != null ? locLocalSchema
                            : resolver.resolve(location.isBlank() ? namespace : location, namespace);
                    content = new String(locResolved.content(), StandardCharsets.UTF_8);
                    locDocumentKey = locLocalSchema != null ? locResolved.origin() : locResolved.uri().toString();
                    if (!locDocumentKey.contains("://")) {
                        var locPath = Path.of(locDocumentKey).toAbsolutePath().normalize();
                        locDocumentKey = locPath.startsWith(root) ? root.relativize(locPath).toString() : locPath.toString();
                    }
                }
            } else {
                Path parent = inside(root, resource, false).getParent();
                Path local = parent.resolve(location).normalize();
                if (!local.startsWith(root)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00470__XSD_IMPORT_ESCAPES_REPOSITORY));
                content = Files.readString(local);
                locDocumentKey = root.relativize(local).toString();
            }
            var imported = factory.newDocumentBuilder().parse(
                    new InputSource(new StringReader(content))).getDocumentElement();
            if (!namespace.equals(imported.getAttribute("targetNamespace"))) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00471__XSD_IMPORT_NAMESPACE_MISMATCH, String.valueOf(location)));
            }
            var locPrevious = aImportedDocuments.putIfAbsent(locDocumentKey, content);
            if (locPrevious != null && !locPrevious.equals(content))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                        AIsDefsCodegenDiagnosticIds.Error.E00745__CONFLICTING_DEPENDENCY_SOURCE, locDocumentKey));
            for (int n = 0; n < imported.getChildNodes().getLength(); n++) {
                Node child = imported.getChildNodes().item(n);
                if (!(child instanceof Element declaration) ||
                        !XMLConstants.W3C_XML_SCHEMA_NS_URI.equals(declaration.getNamespaceURI()) ||
                        !Set.of("complexType", "simpleType", "element").contains(declaration.getLocalName()) ||
                        declaration.getAttribute("name").isBlank()) continue;
                String key = (namespace.isEmpty() ? "" : "{" + namespace + "}") + declaration.getAttribute("name");
                if ("element".equals(declaration.getLocalName())) {
                    key = "xml:element:" + (namespace.isEmpty() ? declaration.getAttribute("name") : key);
                }
                result.add(key);
                if ("complexType".equals(declaration.getLocalName())
                        && AIcDefsCodegenCanonicalSchemaFrontend.isXmlCollectionWrapper(declaration, location + "#" + key)) {
                    external.remove(key);
                    continue;
                }
                if (discovered.containsKey(key)) external.put(key, discovered.get(key));
            }
        }
        return result;
    }

    /**
     * Resolve validated Common/Defs naming profiles from manifest-selected catalogs.
     * @param manifest manifest path for resolving referenced catalogs
     * @param settings selected profile identifiers and filenames
     * @return fully resolved catalog without hardcoded Algites naming prefixes
     * @throws IOException on unreadable catalog
     */
    private static AIcCodegenNamingProfileResolver.Profile profile(Path aManifest, String aLanguage,
            Map<String, Object> aSettings) throws IOException {
        Path locBase = aManifest.toAbsolutePath().getParent();
        var locSource = AIcCodegenNamingCatalogResolver.resolve(aLanguage,
                catalogSources(aSettings, "sourcecode_catalog"), locBase);
        var locCommon = AIcCodegenNamingCatalogResolver.resolve(aLanguage + ":commoncodegen",
                catalogSources(aSettings, "common_file"), locBase);
        var locDefs = AIcCodegenNamingCatalogResolver.resolve(aLanguage + ":defscodegen",
                catalogSources(aSettings, "defs_file"), locBase);
        String locCommonId = string(aSettings, "common_id");
        String locDefsId = string(aSettings, "defs_id");
        var locContent = (eu.algites.tool.codegen.defs.naming.AIigDefscodegenNamingConventions_1) locDefs.getContent(
                eu.algites.lib.naming.convention.AInNamingCatalogContentResolutionKind.RESOLVED_CATALOG);
        var locSelected = locContent.getDefsCodegenNameConventions().getNameConventions().getNameConventionList()
                .getOneKeyMap().get(locDefsId);
        if (locSelected == null || locSelected.isEmpty() || !locCommonId.equals(locSelected.get(0).getCommonNamingConvention()))
            throw new IllegalArgumentException("Defs naming convention must reference the selected common naming convention: " + locDefsId);
        return AIcCodegenNamingProfileResolver.resolveCatalog(locSource, locCommon, locDefs, locCommonId, locDefsId);
    }

    private static List<String> catalogSources(Map<String, Object> aSettings, String aKey) {
        return aSettings.get(aKey) instanceof String locSource && !locSource.isBlank() ? List.of(locSource) : List.of();
    }

    /**
     * Verify previous publication ownership, stage replacements and publish
     * atomically per path with rollback on failure.
     * @param root repository root
     * @param outputs expected owned files
     * @param check true to verify without modification
     * @throws IOException when the existing files are stale, unowned or inaccessible
     */
    private static void publish(Path root, Map<String, String> outputs, boolean check,
            boolean cleanup) throws IOException {
        Map<Path, Map<Path, String>> groups = new LinkedHashMap<>();
        for (var entry : outputs.entrySet()) {
            Path destination = inside(root, entry.getKey(), true);
            Path artifact = AIcCodegenWorkspace.artifactRoot(root, destination);
            groups.computeIfAbsent(artifact, ignored -> new LinkedHashMap<>())
                    .put(destination, entry.getValue());
        }
        for (var entry : groups.entrySet()) {
            try (var workspace = new AIcCodegenWorkspace(root, entry.getKey(), "defscodegen")) {
                workspace.publish(entry.getValue(), check, cleanup);
            }
        }
    }

    /**
     * Read a JSON or YAML mapping from a validated path.
     * @param file source file
     * @return string-keyed map
     * @throws IOException for invalid JSON/YAML syntax or unreadable source
     */
    private static Map<String, Object> read(Path file) throws IOException {
        ObjectMapper parser = file.getFileName().toString().endsWith(".json") ? JSON : YAML;
        return mapping(parser.readValue(Files.readAllBytes(file), Map.class), file.toString());
    }

    /**
     * Verify and resolve manifest-relative paths without changing URI identity.
     * @param manifest referencing manifest
     * @param raw configured path
     * @return absolute normalized path
     */
    private static Path absolute(Path manifest, String raw) {
        Path configured = Path.of(raw);
        return (configured.isAbsolute() ? configured : manifest.getParent().resolve(configured))
                .toAbsolutePath().normalize();
    }

    /**
     * Require generated destination paths to be within the repository and
     * explicitly named *.gen, which distinguishes them from tracked *.extgen.
     * @param root repository root
     * @param relative repository-relative path
     * @param generated whether to enforce generated-root ownership
     * @return normalized path
     * @throws IllegalArgumentException on an escape or non-generated destination
     */
    private static Path inside(Path root, String relative, boolean generated) {
        Path path = root.resolve(relative).normalize();
        if (!path.startsWith(root) || Files.isSymbolicLink(path)) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00472__PATH_ESCAPES_REPOSITORY_OR_IS_A_SYMLINK, String.valueOf(relative)));
        }
        boolean generatedRoot = false;
        for (Path part : root.relativize(path)) {
            if (part.toString().endsWith(".gen")) generatedRoot = true;
        }
        if (generated && !generatedRoot) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00473__NOT_AN_OWNED_GENERATED_SOURCE_PATH, String.valueOf(relative)));
        }
        return path;
    }

    /**
     * Safely interpret a parsed JSON/YAML mapping.
     * @param raw untyped parsed value
     * @param name diagnostic name
     * @return string-keyed map
     * @throws IllegalArgumentException for missing or malformed object
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> mapping(Object raw, String name) {
        if (!(raw instanceof Map<?, ?> map) || map.keySet().stream().anyMatch(k -> !(k instanceof String))) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00474__EXPECTED_STRING_KEYED_MAPPING, String.valueOf(name)));
        }
        return (Map<String, Object>) map;
    }

    /**
     * Select required string member.
     * @param object mapping
     * @param key required field
     * @return nonempty value
     */
    private static String string(Map<String, Object> object, String key) {
        Object value = object.get(key);
        if (!(value instanceof String result) || result.isBlank()) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00475__EXPECTED_NONEMPTY_STRING_FIELD, String.valueOf(key)));
        }
        return result;
    }

    /**
     * Convert an object of string values; reject implicit string coercion.
     * @param raw mapping
     * @param name diagnostic name
     * @return immutable typed values
     */
    private static Map<String, String> stringMap(Object raw, String name) {
        Map<String, Object> values = mapping(raw, name);
        Map<String, String> result = new LinkedHashMap<>();
        for (var entry : values.entrySet()) {
            if (!(entry.getValue() instanceof String value)) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00476__NON_STRING_VALUE_IN, String.valueOf(name), String.valueOf(entry.getKey())));
            }
            result.put(entry.getKey(), value);
        }
        return Map.copyOf(result);
    }

    /**
     * Require array member from JSON/YAML configuration.
     * @param object mapping
     * @param key required key
     * @return ordered array
     */
    private static List<?> array(Map<String, Object> object, String key) {
        if (!(object.get(key) instanceof List<?> list)) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00477__EXPECTED_ARRAY_FIELD, String.valueOf(key)));
        }
        return list;
    }

    /**
     * Read optional array as an empty list when absent.
     * @param object mapping
     * @param key optional key
     * @return ordered array or empty
     */
    private static List<?> arrayOrEmpty(Map<String, Object> object, String key) {
        return object.containsKey(key) ? array(object, key) : List.of();
    }

    /**
     * Ordered set union for deterministic file publishing checks.
     * @param first set of current files
     * @param second set of desired files
     * @return union preserving first-seen order
     */
    private static Set<String> union(Set<String> first, Set<String> second) {
        var result = new java.util.LinkedHashSet<String>(first);
        result.addAll(second);
        return result;
    }

    /**
     * Digest one UTF-8 source string for ownership validation.
     * @param source full source text
     * @return lowercase SHA-256 hex
     */
    private static String sha256(String source) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(source.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException impossible) {
            throw AIsCatalogDiagnostics.fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00046__SHA_UNAVAILABLE, new String[]{}, impossible);
        }
    }
}
