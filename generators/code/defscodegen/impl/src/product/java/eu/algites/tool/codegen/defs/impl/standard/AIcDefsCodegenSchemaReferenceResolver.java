package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Arrays;
import java.util.Objects;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.xml.sax.InputSource;

/**
 * Offline-first HTTPS schema reference resolver for the current Defs Codegen.
 * Reference URI identity is retained even when content is served locally or from
 * a bounded disk cache. A referenced schema does not become an output contract.
 * The resolver does not depend on any historical Defs Codegen implementation.
 *
 * @author linhart1
 */
public final class AIcDefsCodegenSchemaReferenceResolver {
    /** Maximum allowed downloaded or cached schema size. */
    private static final int MAX_BYTES = 4 * 1024 * 1024;
    /** Suffixes of published, explicitly supported source schema documents. */
    private static final List<String> SUFFIXES = List.of(".jsondef.schema.json", ".yamldef.schema.json", ".xsd");
    /** Locally available source checkout roots (canonical paths). */
    private final List<Path> roots;
    /** Optional logical schema identifier-to-retrieval-location mapping. */
    private final Map<String, String> locations;
    /** Persistent download cache, which is not an output schema directory. */
    private final Path cache;
    /** Timeout of each HTTPS request. */
    private final Duration timeout;
    /** HTTP client deliberately configured to reject any redirects. */
    private final HttpClient http;
    /** JSON schema identity parser; no schema content is evaluated as code. */
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Creates an offline-first resolver for the explicit local source roots.
     *
     * @param sourceRoots declared schema source checkout roots, never arbitrary directories
     * @param cacheDirectory persistent schema cache directory, not a generated-source root
     * @param requestTimeout maximum duration of one HTTPS request
     * @throws IOException if a source root cannot be canonicalized
     * @throws IllegalArgumentException if the timeout is not positive
     * @throws NullPointerException if any required argument is null
     */
    public AIcDefsCodegenSchemaReferenceResolver(List<Path> sourceRoots, Path cacheDirectory,
            Duration requestTimeout) throws IOException {
        this(sourceRoots, cacheDirectory, requestTimeout, null);
    }

    /**
     * Create a resolver with optional logical identifier-to-retrieval bindings.
     * @param sourceRoots declared source directories for the unmapped mode
     * @param cacheDirectory disk cache used only when no mapping is supplied
     * @param requestTimeout maximum HTTPS request duration in unmapped mode
     * @param locationsFile UTF-8 identifier=location property file, or null for
     *        ordinary source/cache/HTTPS lookup
     * @throws IOException on a missing, malformed or unsafe mapping
     * @throws IllegalArgumentException on invalid arguments
     */
    public AIcDefsCodegenSchemaReferenceResolver(List<Path> sourceRoots, Path cacheDirectory,
            Duration requestTimeout, Path locationsFile) throws IOException {
        Objects.requireNonNull(sourceRoots, "sourceRoots");
        this.roots = sourceRoots.stream().map(root -> {
            try {
                return root.toRealPath();
            } catch (IOException error) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00658__SCHEMA_SOURCE_ROOT_UNAVAILABLE, String.valueOf(root)), error);
            }
        }).toList();
        this.cache = Objects.requireNonNull(cacheDirectory, "cacheDirectory").toAbsolutePath().normalize();
        this.locations = locationsFile == null ? null : readRetrievalLocations(locationsFile);
        this.timeout = Objects.requireNonNull(requestTimeout, "requestTimeout");
        if (timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00659__HTTPS_REQUEST_TIMEOUT_MUST_BE_POSITIVE));
        }
        this.http = HttpClient.newBuilder().connectTimeout(timeout)
                .followRedirects(HttpClient.Redirect.NEVER).build();
    }

    /** Read identifier=value records. The identifier need not be a URI. */
    public static Map<String, String> readLocations(Path aFile) throws IOException {
        var locFound = new java.util.LinkedHashMap<String, String>();
        int locLineNumber = 0;
        for (String locRaw : Files.readAllLines(aFile, StandardCharsets.UTF_8)) {
            locLineNumber++;
            String locLine = locRaw.trim();
            if (locLine.isBlank() || locLine.startsWith("#") || locLine.startsWith("!")) continue;
            int locDelimiter = locLine.indexOf('=');
            if (locDelimiter <= 0 || locDelimiter == locLine.length() - 1)
                throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00749__INVALID_SCHEMA_LOCATION_MAPPING, aFile.toString(), String.valueOf(locLineNumber)));
            String locKey = locLine.substring(0, locDelimiter).trim();
            String locValue = locLine.substring(locDelimiter + 1).trim();
            if (locKey.isEmpty() || locValue.isEmpty())
                throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00749__INVALID_SCHEMA_LOCATION_MAPPING, aFile.toString(), String.valueOf(locLineNumber)));
            if (locFound.putIfAbsent(locKey, locValue) != null)
                throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00750__DUPLICATE_SCHEMA_LOCATION_IDENTIFIER, aFile.toString(), String.valueOf(locLineNumber), locKey));
        }
        return Map.copyOf(locFound);
    }

    public static Map<String, String> readSourceLocations(Path aFile) throws IOException {
        var locResult = readLocations(aFile);
        for (var locEntry : locResult.entrySet()) {
            URI locUri;
            try { locUri = URI.create(locEntry.getValue()); }
            catch (IllegalArgumentException aError) { locUri = null; }
            if (locUri == null || !locUri.isAbsolute() || locUri.getRawFragment() != null
                    || (List.of("http", "https").contains(locUri.getScheme().toLowerCase(java.util.Locale.ROOT)) && locUri.getHost() == null))
                throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00751__INVALID_SCHEMA_SOURCE_LOCATION, locEntry.getKey(), locEntry.getValue()));
        }
        return locResult;
    }

    private static Map<String, String> readRetrievalLocations(Path aFile) throws IOException {
        var locFound = new java.util.LinkedHashMap<>(readLocations(aFile));
        for (var locEntry : locFound.entrySet()) {
            String locValue = locEntry.getValue();
            if (locValue.startsWith("https://")) {
                URI locUri;
                try { locUri = URI.create(locValue); }
                catch (IllegalArgumentException aError) { locUri = null; }
                if (locUri == null || locUri.getHost() == null || locUri.getRawUserInfo() != null
                        || locUri.getRawFragment() != null)
                    throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00752__INVALID_SCHEMA_RETRIEVAL_LOCATION, locEntry.getKey(), locValue));
            } else {
                Path locPath;
                try { locPath = Path.of(locValue); }
                catch (java.nio.file.InvalidPathException aError) { locPath = null; }
                if (locPath == null || !locPath.isAbsolute() || Files.isSymbolicLink(locPath) || !Files.isRegularFile(locPath))
                    throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00753__UNSAFE_SCHEMA_RETRIEVAL_LOCATION, locEntry.getKey(), locValue));
                locEntry.setValue(locPath.toRealPath().toString());
            }
        }
        return Map.copyOf(locFound);
    }

    public boolean hasMapping(String aIdentifier) {
        return locations != null && locations.containsKey(aIdentifier);
    }

    private ResolvedSchema mapped(String aReference, String aNamespace, boolean aAllowNetwork)
            throws IOException, InterruptedException {
        String locDocument = aReference.split("#", 2)[0];
        String locKey = aNamespace != null && !aNamespace.isEmpty() ? aNamespace : locDocument;
        if (!hasMapping(locKey)) return null;
        String locTarget = locations.get(locKey);
        byte[] locContent;
        if (locTarget.startsWith("https://")) {
            if (!aAllowNetwork) return null;
            var locResponse = http.send(HttpRequest.newBuilder(URI.create(locTarget)).timeout(timeout).GET().build(),
                    HttpResponse.BodyHandlers.ofByteArray());
            if (locResponse.statusCode() != 200)
                throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00664__SCHEMA_HTTPS_RESPONSE_FOR, String.valueOf(locResponse.statusCode()), locTarget));
            locContent = locResponse.body();
        } else {
            locContent = Files.readAllBytes(Path.of(locTarget));
        }
        if (locContent.length == 0 || locContent.length > MAX_BYTES)
            throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00669__INVALID_SCHEMA_SIZE, locTarget));
        String locIdentity = new String(locContent, StandardCharsets.UTF_8).stripLeading().startsWith("<")
                ? declaredXmlNamespace(locContent)
                : mapper.readTree(locContent).path("$id").asText();
        if (!locKey.equals(locIdentity))
            throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00754__MAPPED_SCHEMA_IDENTIFIER_MISMATCH, locKey, locIdentity, locTarget));
        URI locUri;
        try {
            locUri = URI.create(locDocument);
        } catch (IllegalArgumentException aException) {
            locUri = locTarget.startsWith("https://") ? URI.create(locTarget) : Path.of(locTarget).toUri();
        }
        return new ResolvedSchema(locUri, locContent, locTarget);
    }

    /**
     * Verified reference with original public identity and physical provenance.
     *
     * @param uri absolute, fragment-free original public HTTPS URI
     * @param content unmodified verified source bytes
     * @param origin local/cache path or remote URI from which bytes were obtained
     */
    public record ResolvedSchema(URI uri, byte[] content, String origin) {
        /**
         * Return an independent copy to avoid mutation of cache/reference bytes.
         * @return defensive copy of the verified schema bytes
         */
        @Override public byte[] content() { return content.clone(); }
        /**
         * Copy source bytes on construction.
         * @param uri public schema URI
         * @param content source bytes, not null
         * @param origin physical retrieval provenance
         * @throws NullPointerException for missing attributes
         */
        public ResolvedSchema {
            Objects.requireNonNull(uri, "uri");
            content = Objects.requireNonNull(content, "content").clone();
            Objects.requireNonNull(origin, "origin");
        }
    }

    /**
     * Resolve a schema by public HTTPS identity, checking local roots and cache
     * before a bounded remote request. No network request is made on a cache hit.
     *
     * @param uri original absolute URI, optionally including a JSON Pointer fragment
     * @param expectedNamespace expected XSD targetNamespace; null disables that check
     * @return immutable original identity, verified source bytes and retrieval origin
     * @throws IOException on inaccessible input, invalid schema identity or HTTPS failure
     * @throws IllegalArgumentException on unsupported schema URIs
     * @throws InterruptedException if the calling thread is interrupted during HTTPS
     */
    public ResolvedSchema resolve(String uri, String expectedNamespace)
            throws IOException, InterruptedException {
        return resolve(uri, expectedNamespace, true);
    }

    /** Probe declared source dependencies only; absent local schemas return null. */
    public ResolvedSchema resolveLocal(String aUri, String aExpectedNamespace)
            throws IOException, InterruptedException {
        return resolve(aUri, aExpectedNamespace, false);
    }

    private ResolvedSchema resolve(String uri, String expectedNamespace, boolean aAllowNetwork)
            throws IOException, InterruptedException {
        var locMapped = mapped(uri, expectedNamespace, aAllowNetwork);
        if (locMapped != null || hasMapping(expectedNamespace == null || expectedNamespace.isEmpty()
                ? uri.split("#", 2)[0] : expectedNamespace)) return locMapped;
        String locReference = uri.split("#", 2)[0];
        String locKey = expectedNamespace == null || expectedNamespace.isEmpty() ? locReference : expectedNamespace;
        // Index only published schemas. Development examples and test fixtures
        // can legitimately reuse the $id of a production schema.
        Map<String, Path> published = new HashMap<>();
        for (Path root : roots) {
            try (var candidates = Files.walk(root)) {
                for (Path path : candidates.filter(Files::isRegularFile).filter(p -> !Files.isSymbolicLink(p))
                        .filter(p -> SUFFIXES.stream().anyMatch(s -> p.getFileName().toString().endsWith(s)))
                        .sorted().toList()) {
                    String location = path.toString().replace('\\', '/');
                    if (location.contains("/.git/") || location.contains("/build/") ||
                            location.contains("/node_modules/") || location.contains("/__pycache__/")) continue;
                    if (location.contains("/src/develop/")) continue;
                    if (Files.size(path) > MAX_BYTES) continue;
                    byte[] bytes = Files.readAllBytes(path);
                    String identity;
                    try {
                        identity = location.endsWith(".xsd") ? declaredXmlNamespace(bytes)
                                : mapper.readTree(bytes).path("$id").asText();
                    } catch (IOException aException) {
                        continue;
                    }
                    if (identity.isEmpty() || !locKey.equals(identity)) continue;
                    Path previous = published.putIfAbsent(identity, path);
                    if (previous != null && !Arrays.equals(Files.readAllBytes(previous), bytes)) {
                        throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00455__CONFLICTING_PUBLISHED_LOCAL_SCHEMA_DECLARATIONS_FOR_AND, String.valueOf(identity), String.valueOf(previous), String.valueOf(path)));
                    }
                }
            }
        }
        if (published.containsKey(locKey)) {
            Path locSource = published.get(locKey);
            byte[] locContent = Files.readAllBytes(locSource);
            if (locContent.length == 0 || locContent.length > MAX_BYTES)
                throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00669__INVALID_SCHEMA_SIZE, locSource.toString()));
            String locIdentity = locSource.toString().endsWith(".xsd") ? declaredXmlNamespace(locContent)
                    : mapper.readTree(locContent).path("$id").asText();
            if (!locKey.equals(locIdentity))
                throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00754__MAPPED_SCHEMA_IDENTIFIER_MISMATCH, locKey, locIdentity, locSource.toString()));
            return new ResolvedSchema(URI.create(locReference), locContent, locSource.toString());
        }
        if (!aAllowNetwork) return null;
        URI input = URI.create(Objects.requireNonNull(uri, "uri"));
        URI document = URI.create(input.getScheme() + "://" + input.getRawAuthority() + input.getRawPath());
        if (!"https".equals(input.getScheme()) || input.getHost() == null ||
                input.getRawUserInfo() != null || input.getRawQuery() != null ||
                (input.getRawFragment() != null && !input.getRawFragment().startsWith("/"))) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00661__UNSUPPORTED_HTTPS_SCHEMA_REFERENCE, String.valueOf(uri)));
        }
        String suffix = SUFFIXES.stream().filter(s -> document.getPath().endsWith(s)).findFirst().orElse(".schema");
        Files.createDirectories(cache);
        Path location = cache.resolve(sha256(document.toString()) + suffix);
        if (Files.exists(location, LinkOption.NOFOLLOW_LINKS)) {
            if (Files.isSymbolicLink(location)) throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00454__REFUSING_SYMLINKED_SCHEMA_CACHE_ENTRY, String.valueOf(location)));
            return new ResolvedSchema(document, verify(document, Files.readAllBytes(location), expectedNamespace),
                    location.toString());
        }
        IOException failure = null;
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                var request = HttpRequest.newBuilder(document).timeout(timeout).GET().build();
                var response = http.send(request, HttpResponse.BodyHandlers.ofByteArray());
                if (response.statusCode() != 200) {
                    throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00664__SCHEMA_HTTPS_RESPONSE_FOR, String.valueOf(response.statusCode()), String.valueOf(document)));
                }
                var bytes = verify(document, response.body(), expectedNamespace);
                Path temporary = Files.createTempFile(cache, "schema-", ".tmp");
                try {
                    Files.write(temporary, bytes);
                    Files.move(temporary, location, StandardCopyOption.REPLACE_EXISTING);
                } finally {
                    Files.deleteIfExists(temporary);
                }
                return new ResolvedSchema(document, bytes, document.toString());
            } catch (IOException exception) {
                failure = exception;
            }
        }
        throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00665__CANNOT_RESOLVE_HTTPS_SCHEMA_AFTER_TWO_ATTEMPTS, String.valueOf(document)), failure);
    }

    /**
     * Read an XSD target namespace from an untrusted packaged resource without
     * enabling DTD processing, XInclude, external entities or external schema
     * loading. A URL-shaped namespace is a stable offline package key.
     * @param contents exact XSD schema resource bytes
     * @return targetNamespace value, possibly empty
     * @throws IOException on a malformed or unsafe XML source
     */
    private static String declaredXmlNamespace(byte[] contents) throws IOException {
        String xml = new String(contents, StandardCharsets.UTF_8);
        if (xml.toUpperCase(java.util.Locale.ROOT).contains("<!DOCTYPE") ||
                xml.toUpperCase(java.util.Locale.ROOT).contains("<!ENTITY"))
            throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00449__DTD_ENTITY_DECLARATIONS_FORBIDDEN_IN_XSD_REFERENCES));
        try {
            var factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);
            var root = factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)))
                    .getDocumentElement();
            if (!XMLConstants.W3C_XML_SCHEMA_NS_URI.equals(root.getNamespaceURI()) ||
                    !"schema".equals(root.getLocalName()))
                throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00450__REFERENCED_DOCUMENT_IS_NOT_AN_XSD_SCHEMA));
            return root.getAttribute("targetNamespace");
        } catch (IOException error) {
            throw error;
        } catch (Exception error) {
            var locFatal = eu.algites.tool.codegen.common.AIcCodegenDiagnostics.findFatal(error);
            if (locFatal != null) throw locFatal;
            throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00668__MALFORMED_PACKAGED_XSD_DEPENDENCY), error);
        }
    }

    /**
     * Verify schema structure and an explicitly expected XML namespace.
     *
     * @param uri public schema URI
     * @param bytes source bytes
     * @param namespace expected XML target namespace or null
     * @return the same verified byte sequence
     * @throws IOException if schema structure, identity, or size is invalid
     */
    private byte[] verify(URI uri, byte[] bytes, String namespace) throws IOException {
        if (bytes.length == 0 || bytes.length > MAX_BYTES) throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00669__INVALID_SCHEMA_SIZE, String.valueOf(uri)));
        if (namespace != null || new String(bytes, StandardCharsets.UTF_8).stripLeading().startsWith("<")) {
            String xml = new String(bytes, StandardCharsets.UTF_8);
            if (xml.toUpperCase(java.util.Locale.ROOT).contains("<!DOCTYPE") ||
                    xml.toUpperCase(java.util.Locale.ROOT).contains("<!ENTITY")) {
                throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00449__DTD_ENTITY_DECLARATIONS_FORBIDDEN_IN_XSD_REFERENCES));
            }
            try {
                var factory = DocumentBuilderFactory.newInstance();
                factory.setNamespaceAware(true);
                factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
                factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
                factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
                factory.setXIncludeAware(false);
                factory.setExpandEntityReferences(false);
                var element = factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)))
                        .getDocumentElement();
                if (!XMLConstants.W3C_XML_SCHEMA_NS_URI.equals(element.getNamespaceURI()) ||
                        !"schema".equals(element.getLocalName())) {
                    throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00450__REFERENCED_DOCUMENT_IS_NOT_AN_XSD_SCHEMA));
                }
                if (namespace != null && !namespace.equals(element.getAttribute("targetNamespace"))) {
                    throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00451__IMPORTED_XSD_TARGETNAMESPACE_MISMATCH_FOR, uri.toString(), element.getAttribute("targetNamespace"), namespace));
                }
            } catch (IOException error) {
                throw error;
            } catch (Exception error) {
            var locFatal = eu.algites.tool.codegen.common.AIcCodegenDiagnostics.findFatal(error);
            if (locFatal != null) throw locFatal;
                throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00673__INVALID_REFERENCED_XSD, String.valueOf(uri)), error);
            }
        } else if (!mapper.readTree(bytes).path("$id").isTextual()) {
            throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00443__REFERENCED_JSON_YAMLDEFS_SCHEMA_REQUIRES_AN_EXPLICIT_ID));
        }
        return bytes;
    }

    /**
     * Compute a portable collision-resistant cache-key digest.
     * @param source public schema identity
     * @return hexadecimal SHA-256 digest
     */
    private static String sha256(String source) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(source.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException error) {
            throw AIsCatalogDiagnostics.fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00055__SHA_PROVIDER_UNAVAILABLE, new String[]{}, error);
        }
    }
}
