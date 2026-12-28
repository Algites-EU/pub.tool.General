package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.lib.naming.convention.AIiNameComponentValue;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.defs.impl.standard.model.*;
import eu.algites.tool.codegen.defs.model.*;
import eu.algites.tool.codegen.common.AIcCodegenNamingProfileResolver;
import eu.algites.tool.codegen.defs.*;
import java.io.StringReader;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.math.BigDecimal;
import java.io.StringWriter;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Objects;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.InputSource;

/**
 * Independent source-schema frontend for the new seven-kind canonical model.
 * XMLDEFS, JSONDEFS and YAMLDEFS all map to the same contracts, without importing
 * any legacy generator classes. JSON and YAML documents must have been parsed into
 * ordinary maps by their respective adapters; XML is parsed as namespace-aware XSD.
 * References are retained as unresolved {@code TYPE} records for the later resolver.
 * This class does not implement schema validation, reference resolution, XML-to-MAP,
 * patternProperties or XML key references. Local and global xs:key
 * and xs:unique remain occurrence-scoped on the declaring element; they do
 * not synthesize, clone, or mutate its referenced nominal TYPE.
 */
public final class AIcDefsCodegenCanonicalSchemaFrontend {
    /** Namespace URI for XML Schema. */
    private static boolean isEnumDocumentationOneOf(Map<?, ?> aSchema, List<?> aBranches) {
        if (!(aSchema.get("enum") instanceof List<?> locItems) || locItems.isEmpty()
                || locItems.size() != aBranches.size()) return false;
        java.util.Set<Object> locKeys = new java.util.HashSet<>();
        for (Object locItem : locItems) {
            if (!isEnumDocumentationLiteral(locItem) || !locKeys.add(locItem)) return false;
        }
        java.util.Set<Object> locBranchKeys = new java.util.HashSet<>();
        for (Object locBranch : aBranches) {
            if (!(locBranch instanceof Map<?, ?> locMap) || !locMap.containsKey("const")
                    || !java.util.Set.of("const", "title", "description", "$comment").containsAll(locMap.keySet())
                    || !isEnumDocumentationLiteral(locMap.get("const"))) return false;
            locBranchKeys.add(locMap.get("const"));
        }
        return locKeys.equals(locBranchKeys);
    }

    private static boolean isEnumDocumentationLiteral(Object aValue) {
        return aValue instanceof String || aValue instanceof Boolean || aValue instanceof Integer
                || aValue instanceof Long || aValue instanceof java.math.BigInteger;
    }

    private static final String XS = XMLConstants.W3C_XML_SCHEMA_NS_URI;
    /** Resolved naming conventions including Defs synthetic-type naming. */
    private final AIcCodegenNamingProfileResolver.Profile naming;
    /** Restriction resolution stack used to reject cyclic named scalar aliases. */
    private final java.util.Set<String> resolvingXsdSimpleTypes = new java.util.HashSet<>();
    /** Qualified names verified by the reference resolver as imported XSD TYPEs. */
    private final java.util.Set<String> importedTypes;
    private java.util.Set<String> localXsdElementIds = java.util.Set.of();
    /** Verified imported complex definitions, used only for element-scoped key projection. */
    private final Map<String, Element> importedComplexTypes;
    private final Map<String, Element> importedSimpleTypes;
    private final java.util.Set<String> resolvingXsdWrappers = new java.util.HashSet<>();
    /** Per-document schema versions for every nested or synthetic canonical TYPE. */
    private final Map<String, String> sourceSchemaIds = new java.util.HashMap<>();
    private final Map<String, AIcDefsCodegenCanonicalIdentityIndex.SchemaKey> sourceIdentities = new java.util.HashMap<>();
    private String schemaVersion(String aResource) {
        var locIdentity = sourceIdentities.get(aResource);
        return locIdentity == null ? "" : Objects.toString(locIdentity.schemaVersion(), "");
    }
    private final Map<String, Boolean> xsdNullable = new java.util.HashMap<>();
    private final java.util.Set<Object> jsonNestedScopes = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
    private final Map<String, Map<String, Object>> jsonDocuments = new java.util.HashMap<>();
    private final Map<String, String> jsonBaseUris = new java.util.HashMap<>();
    private final Map<String, Map<String, Object>> externalScalarSchemas;

    /** A plain named scalar is a schema alias, not a nominal DataObject or enum. */
    public static boolean isPlainScalarSchema(Map<String, Object> aSchema) {
        return aSchema.get("type") instanceof String locType
                && java.util.Set.of("string", "integer", "number", "boolean").contains(locType)
                && java.util.Set.of("$schema", "$id", "$comment", "$anchor", "title", "description",
                    "x-algites-schema-id", "x-algites-schema-version", "x-algites-schema-source-location", "type",
                    "minLength", "maxLength", "pattern", "format", "minimum", "maximum",
                    "exclusiveMinimum", "exclusiveMaximum", "multipleOf", "examples", "default",
                    "deprecated", "readOnly", "writeOnly").containsAll(aSchema.keySet());
    }


    /**
     * Creates a frontend with already validated Common and Defs conventions.
     *
     * @param naming resolved conventions shared by all source technologies
     * @throws NullPointerException when naming is null
     */
    public AIcDefsCodegenCanonicalSchemaFrontend(AIcCodegenNamingProfileResolver.Profile naming) {
        this(naming, java.util.Set.of());
    }

    /**
     * Create a frontend accepting precisely the externally resolved XSD QNames.
     * @param naming explicitly resolved Common+Defs naming conventions
     * @param importedTypes expanded XSD QNames confirmed from imports by the resolver
     * @throws NullPointerException if naming or importedTypes is null
     */
    public AIcDefsCodegenCanonicalSchemaFrontend(AIcCodegenNamingProfileResolver.Profile naming,
            java.util.Set<String> importedTypes) {
        this(naming, importedTypes, Map.of());
    }

    /**
     * Create a frontend with verified source documents for imported XSD types.
     * @param naming resolved conventions
     * @param importedTypes verified imported QName identities
     * @param importedDocuments imported schema URI to XSD source text
     * @throws IllegalArgumentException when an imported XSD is malformed
     */
    public AIcDefsCodegenCanonicalSchemaFrontend(AIcCodegenNamingProfileResolver.Profile naming,
            java.util.Set<String> importedTypes, Map<String, String> importedDocuments) {
        this(naming, importedTypes, importedDocuments, Map.of());
    }

    /** Includes verified, lookup-only JSON/YAML scalar definitions. */
    public AIcDefsCodegenCanonicalSchemaFrontend(AIcCodegenNamingProfileResolver.Profile naming,
            java.util.Set<String> importedTypes, Map<String, String> importedDocuments,
            Map<String, Map<String, Object>> aExternalScalarSchemas) {
        this(naming, importedTypes, importedDocuments, aExternalScalarSchemas, false);
    }

    private final boolean ignoreUnsupportedSchemaKeywords;

    public AIcDefsCodegenCanonicalSchemaFrontend(AIcCodegenNamingProfileResolver.Profile aNaming,
            java.util.Set<String> aImportedTypes, Map<String, String> aImportedDocuments,
            Map<String, Map<String, Object>> aExternalScalarSchemas, boolean aIgnoreUnsupported) {
        ignoreUnsupportedSchemaKeywords = aIgnoreUnsupported;
        this.externalScalarSchemas = Map.copyOf(aExternalScalarSchemas);
        this.naming = Objects.requireNonNull(aNaming, "naming");
        var locImportedTypes = new java.util.LinkedHashSet<>(Objects.requireNonNull(aImportedTypes, "importedTypes"));
        var indexed = new java.util.LinkedHashMap<String, Element>();
        var locIndexedSimple = new java.util.LinkedHashMap<String, Element>();
        for (var entry : Objects.requireNonNull(aImportedDocuments, "importedDocuments").entrySet()) {
            try {
                var factory = DocumentBuilderFactory.newInstance();
                factory.setNamespaceAware(true);
                factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
                factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
                factory.setXIncludeAware(false);
                factory.setExpandEntityReferences(false);
                var document = factory.newDocumentBuilder().parse(
                        new InputSource(new StringReader(entry.getValue())));
                Element root = document.getDocumentElement();
                if (!is(root, "schema")) throw new IllegalArgumentException(
                        AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00514__IMPORTED_DOCUMENT_IS_NOT_AN_XSD_SCHEMA, String.valueOf(entry.getKey())));
                String ns = root.getAttribute("targetNamespace");
                sourceSchemaIds.put(entry.getKey(), ns.isEmpty() ? null : ns);
                for (var child : elements(root)) {
                    if (is(child, "element") && child.hasAttribute("name"))
                        xsdNullable.put("xml:element:" + (ns.isEmpty() ? "" : "{" + ns + "}") + child.getAttribute("name"), nillable(child));
                    if ((is(child, "complexType") || is(child, "simpleType")) && child.hasAttribute("name"))
                        locImportedTypes.add((ns.isEmpty() ? "" : "{" + ns + "}") + child.getAttribute("name"));
                    if (is(child, "simpleType") && child.hasAttribute("name")) {
                        locIndexedSimple.put((ns.isEmpty() ? "" : "{" + ns + "}") + child.getAttribute("name"), child);
                    }
                    if (!is(child, "complexType") || !child.hasAttribute("name")) continue;
                    String id = ns.isEmpty() ? child.getAttribute("name")
                            : "{" + ns + "}" + child.getAttribute("name");
                    isXmlCollectionWrapper(child, entry.getKey() + "#" + id);
                    if (indexed.putIfAbsent(id, child) != null) {
                        throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00515__DUPLICATE_IMPORTED_COMPLEXTYPE, String.valueOf(id)));
                    }
                }
            } catch (javax.xml.parsers.ParserConfigurationException | org.xml.sax.SAXException
                    | java.io.IOException e) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00516__CANNOT_PARSE_IMPORTED_XSD, String.valueOf(entry.getKey())), e);
            }
        }
        this.importedTypes = java.util.Set.copyOf(locImportedTypes);
        this.importedComplexTypes = Map.copyOf(indexed);
        this.importedSimpleTypes = Map.copyOf(locIndexedSimple);
    }

    /** Index a source before projection, allowing forward and cross-document references. */
    public void registerJsonSchema(Map<String,Object> source, String resource) {
        sourceSchemaIds.put(resource, source.get("$id") instanceof String locId && !locId.isEmpty() ? locId : null);
        String base = string(source.get("$id"), resource);
        jsonBaseUris.put(resource, base);
        jsonDocuments.put(resource, source);
        jsonDocuments.put(base, source);
        markNestedScopes(source, source, false);
    }

    private void markNestedScopes(Object node, Object root, boolean nested) {
        if (node instanceof Map<?,?> mapping) {
            nested = nested || (node != root && mapping.containsKey("$id"));
            if (nested) jsonNestedScopes.add(node);
            for (Object child : mapping.values()) markNestedScopes(child, root, nested);
        } else if (node instanceof List<?> list) {
            for (Object child : list) markNestedScopes(child, root, nested);
        }
    }

    private static boolean nillable(Element element) {
        String lexical = element.hasAttribute("nillable") ? element.getAttribute("nillable").strip() : "false";
        return switch (lexical) {
            case "true", "1" -> true;
            case "false", "0" -> false;
            default -> throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00180__INVALID_XSD_NILLABLE, String.valueOf(lexical)));
        };
    }

    private static Boolean nullAnd(List<Boolean> states) {
        return states.contains(Boolean.FALSE) ? Boolean.FALSE : states.contains(null) ? null : Boolean.TRUE;
    }

    private static Boolean nullOr(List<Boolean> states) {
        return states.contains(Boolean.TRUE) ? Boolean.TRUE : states.contains(null) ? null : Boolean.FALSE;
    }

    private static void anchors(Object node, Object root, String name, List<Object> matches) {
        if (node instanceof Map<?,?> values) {
            if (node != root && values.containsKey("$id")) return;
            if (name.equals(values.get("$anchor"))) matches.add(node);
            for (Object value : values.values()) anchors(value, root, name, matches);
        } else if (node instanceof List<?> values) {
            for (Object value : values) anchors(value, root, name, matches);
        }
    }

    /** Null means indeterminate; only a proven false excludes explicit null. */
    private Boolean nullState(Object raw, String resource, java.util.Set<Object> active) {
        if (raw instanceof Boolean truth) return truth;
        if (!(raw instanceof Map<?,?> schema) || !active.add(raw)) return null;
        try {
            List<Boolean> results = new ArrayList<>();
            if (schema.get("$ref") instanceof String ref) {
                Object target = null;
                String doc = resource;
                try {
                    String base = jsonBaseUris.getOrDefault(resource, resource).split("#", 2)[0];
                    var absolute = ref.startsWith("#") ? java.net.URI.create(base + ref) : java.net.URI.create(base).resolve(ref);
                    String address = absolute.toString();
                    int hash = address.indexOf('#');
                    doc = hash < 0 ? address : address.substring(0, hash);
                    String fragment = absolute.getFragment();
                    Object root = jsonDocuments.get(doc);
                    target = externalScalarSchemas.get(address);
                    if (root != null) {
                        if (fragment == null || fragment.isEmpty()) target = root;
                        else if (fragment.startsWith("/")) {
                            target = root;
                            for (String encoded : fragment.substring(1).split("/", -1)) {
                                String part = encoded.replace("~1", "/").replace("~0", "~");
                                if (target instanceof Map<?,?> m) target = m.get(part);
                                else if (target instanceof List<?> l) target = l.get(Integer.parseInt(part));
                                else { target = null; break; }
                            }
                        } else {
                            List<Object> matches = new ArrayList<>();
                            anchors(root, root, fragment, matches);
                            target = matches.size() == 1 ? matches.get(0) : null;
                        }
                    }
                } catch (IllegalArgumentException | IndexOutOfBoundsException e) { target = null; }
                results.add(jsonNestedScopes.contains(raw) ? null : nullState(target, doc, active));
                String dialect = String.valueOf(jsonDocuments.getOrDefault(resource, Map.of()).get("$schema"));
                if (dialect.contains("draft-04") || dialect.contains("draft-06") || dialect.contains("draft-07"))
                    return results.get(0);
            }
            if (schema.containsKey("type")) {
                Object t = schema.get("type");
                results.add(t instanceof List<?> l ? l.contains("null") : "null".equals(t));
            }
            if (schema.get("enum") instanceof List<?> values)
                results.add(values.stream().anyMatch(Objects::isNull));
            if (schema.containsKey("const")) results.add(schema.get("const") == null);
            for (String keyword : List.of("allOf", "anyOf", "oneOf")) {
                if (!(schema.get(keyword) instanceof List<?> branches)) continue;
                List<Boolean> states = new ArrayList<>();
                for (Object branch : branches) states.add(nullState(branch, resource, active));
                if ("oneOf".equals(keyword)) {
                    long yes = states.stream().filter(Boolean.TRUE::equals).count();
                    long unknown = states.stream().filter(Objects::isNull).count();
                    if (yes > 1 || yes + unknown == 0) results.add(false);
                    else if (unknown > 0) results.add(null);
                    else results.add(yes == 1);
                } else results.add("allOf".equals(keyword) ? nullAnd(states) : nullOr(states));
            }
            if (schema.containsKey("not")) {
                Boolean state = nullState(schema.get("not"), resource, active);
                results.add(state == null ? null : !state);
            }
            if (schema.containsKey("if")) {
                Boolean condition = nullState(schema.get("if"), resource, active);
                Boolean thenState = schema.containsKey("then") ? nullState(schema.get("then"), resource, active) : Boolean.TRUE;
                Boolean elseState = schema.containsKey("else") ? nullState(schema.get("else"), resource, active) : Boolean.TRUE;
                results.add(Boolean.TRUE.equals(condition) ? thenState : Boolean.FALSE.equals(condition) ? elseState
                        : Objects.equals(thenState, elseState) ? thenState : null);
            }
            if (schema.containsKey("$dynamicRef") || schema.containsKey("$recursiveRef")) results.add(null);
            if (!java.util.Set.of("type", "enum", "const", "allOf", "anyOf", "oneOf", "not", "if", "then", "else", "$ref", "$dynamicRef", "$recursiveRef", "$schema", "$id", "$anchor", "$dynamicAnchor", "$recursiveAnchor", "$defs", "definitions", "$comment", "title", "description", "default", "examples", "deprecated", "readOnly", "writeOnly", "multipleOf", "maximum", "exclusiveMaximum", "minimum", "exclusiveMinimum", "maxLength", "minLength", "pattern", "maxItems", "minItems", "uniqueItems", "maxContains", "minContains", "maxProperties", "minProperties", "required", "dependentRequired", "properties", "patternProperties", "additionalProperties", "propertyNames", "dependentSchemas", "dependencies", "items", "prefixItems", "additionalItems", "contains", "unevaluatedItems", "unevaluatedProperties", "format", "contentEncoding", "contentMediaType", "contentSchema", SYNTHETIC_FIELD_NAME, SYNTHETIC_TYPE_NAME).containsAll(schema.keySet())) results.add(null);
            return nullAnd(results);
        } finally { active.remove(raw); }
    }

    private boolean allowsNull(Object schema, String resource) {
        return !Boolean.FALSE.equals(nullState(schema, resource,
                java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>())));
    }

    /**
     * Rejects structural choice declarations nested inside validation-only subschemas.
     * @param node current schema map, list or scalar
     * @param path JSON pointer for precise diagnostics
     * @param blocked whether an ancestor is already a validation-only keyword
     * @throws IllegalArgumentException when a choice appears under oneOf/anyOf etc.
     */
    private static void validateChoicePlacements(Object aNode, String aPath, boolean aBlocked) {
        validateChoicePlacements(aNode, aPath, aBlocked, false);
    }

    private static void validateChoicePlacements(Object aNode, String aPath, boolean aBlocked,
            boolean aEmbeddedAllowed) {
        var locValidators = java.util.Set.of("oneOf", "anyOf", "allOf", "not", "if", "then",
                "else", "contains", "dependentSchemas", "dependencies", "propertyNames");
        if (aNode instanceof Map<?, ?> locMapping) {
            if (aBlocked && locMapping.containsKey("x-algites-defscodegen-choice")) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00286__STRUCTURAL_CHOICE_INSIDE_VALIDATION_ONLY_BRANCH_AT, String.valueOf(aPath)));
            }
            if (locMapping.containsKey("x-algites-defscodegen-embedded-with-semantic-field-name")) {
                if (!aEmbeddedAllowed || !(locMapping.get("x-algites-defscodegen-embedded-with-semantic-field-name") instanceof String locMarker)
                        || !locMarker.matches("[A-Za-z_][A-Za-z0-9_]*")
                        || !(locMapping.get("$ref") instanceof String locReference) || locReference.isEmpty()
                        || !Set.of("$ref", "x-algites-defscodegen-embedded-with-semantic-field-name", "title", "description", "$comment").containsAll(locMapping.keySet())) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00747__INVALID_EMBEDDED_REFERENCE, aPath));
                }
            }
            for (var locEntry : locMapping.entrySet()) {
                String locKey = String.valueOf(locEntry.getKey());
                String locPath = aPath + "/" + locKey.replace("~", "~0").replace("/", "~1");
                if (Set.of("allOf", "oneOf").contains(locKey) && locEntry.getValue() instanceof List<?> locBranches) {
                    boolean locAllowed = !aBlocked && !locMapping.containsKey("$ref")
                            && (locMapping.get("type") == null || "object".equals(locMapping.get("type")))
                            && ("allOf".equals(locKey)
                            || locMapping.get("x-algites-defscodegen-choice") instanceof Map<?, ?>);
                    for (int locIndex = 0; locIndex < locBranches.size(); locIndex++) {
                        validateChoicePlacements(locBranches.get(locIndex), locPath + "/" + locIndex, true, locAllowed);
                    }
                } else validateChoicePlacements(locEntry.getValue(), locPath, aBlocked || locValidators.contains(locKey));
            }
        } else if (aNode instanceof List<?> locItems) {
            for (int locIndex = 0; locIndex < locItems.size(); locIndex++) {
                validateChoicePlacements(locItems.get(locIndex), aPath + "/" + locIndex, aBlocked);
            }
        }
    }

    /**
     * Provides a deterministic filename-only fallback for direct frontend callers.
     * Production callers pass the type name resolved by the selected naming profile.
     * Titles and descriptions are never naming inputs.
     * @param resource original source resource path
     * @return a PascalCase-compatible root name derived from the filename
     */
    private static String sourceFilenameRootName(String resource) {
        String filename = resource.substring(resource.lastIndexOf('/') + 1);
        String stem = filename.split("\\.", 2)[0].replaceFirst("_\\d+$", "");
        StringBuilder result = new StringBuilder();
        boolean capitalize = true;
        for (int index = 0; index < stem.length(); index++) {
            char character = stem.charAt(index);
            if (character == '-' || character == '_' || character == ' ') {
                capitalize = true;
            } else {
                result.append(capitalize ? Character.toUpperCase(character) : character);
                capitalize = false;
            }
        }
        if (result.isEmpty()) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00183__CANNOT_DERIVE_ROOT_NAME_FROM_SOURCE_FILENAME, String.valueOf(resource)));
        }
        return result.toString();
    }

    /**
     * Loads a parsed JSONDEFS or YAMLDEFS schema into one declared canonical type.
     *
     * @param source schema root map, preserving its ordered fields
     * @param resource original document identifier used in source bindings
     * @param kind either JSONDEFS or YAMLDEFS, never XMLDEFS
     * @return unnormalized declared type, including source provenance
     * @throws IllegalArgumentException for malformed or unsupported schema structures
     */
    public AIcDefsCanonicalType loadJsonOrYaml(Map<String, Object> source, String resource,
            AIngSourceInputKind_1 kind) {
        return loadJsonOrYaml(source, resource, kind, "", null);
    }

    /**
     * Parse a JSONDEFS/YAMLDEFS document root using externally validated filename naming.
     * @param source parsed schema
     * @param resource source location
     * @param kind input technology
     * @param rootName type name produced from the selected source filename catalog
     * @param aSchemaIdentity resolved schema identity, if available
     * @return canonical root declaration
     * @throws IllegalArgumentException for invalid schema structures
     */
    public AIcDefsCanonicalType loadJsonOrYaml(Map<String, Object> source, String resource,
            AIngSourceInputKind_1 kind, String rootName, AIcDefsCodegenCanonicalIdentityIndex.SchemaKey aSchemaIdentity) {
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(resource, "resource");
        if (kind != AIngSourceInputKind_1.JSONDEFS &&
                kind != AIngSourceInputKind_1.YAMLDEFS) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00517__SOURCE_MUST_BE_JSONDEFS_OR_YAMLDEFS));
        }
        validateChoicePlacements(source, "#", false);
        sourceIdentities.put(resource, aSchemaIdentity);
        registerJsonSchema(source, resource);
        String name = rootName.isEmpty()
                ? sourceFilenameRootName(resource)
                : rootName;
        // Match the opt-in JSON/YAML root identity supported by the Python frontend.
        // This names the shared DO contract, not the physical JSON/XML root.
        if (source.containsKey("x-algites-defscodegen-root-type-name")) {
            Object override = source.get("x-algites-defscodegen-root-type-name");
            if (!(override instanceof String configured)
                    || !configured.matches("[A-Za-z_][A-Za-z0-9_]*")) {
                throw new IllegalArgumentException(
                        AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00228__INVALID_X_ALGITES_DEFSCODEGEN_ROOT_TYPE_NAME_AT));
            }
            name = configured;
        }
        String identity = string(source.get("$id"), resource);
        List<String> inherited = new ArrayList<>();
        for (Object item : list(source.get("allOf"))) {
            if (item instanceof Map<?, ?> map && map.get("$ref") instanceof String reference
                    && !map.containsKey("x-algites-defscodegen-embedded-with-semantic-field-name")
                    && !inherited.contains(reference)) {
                inherited.add(reference);
            }
        }
        for (Object reference : list(source.get("x-algites-defscodegen-extends"))) {
            if (!(reference instanceof String)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00518__INVALID_X_ALGITES_DEFSCODEGEN_EXTENDS));
            if (!inherited.contains(reference)) inherited.add((String) reference);
        }
        var locProjection = documentMetadataAllOfProjection(source);
        boolean locBusinessParent = jsonBusinessParent(source);
        AIiDefsCanonicalStructure locStructure = jsonNode(locProjection, name, "#", kind, resource);
        if (locProjection != source) {
            // The transport metadata wrapper is not business inheritance.
            String locRef = String.valueOf(map(list(locProjection.get("allOf")).get(0), "allOf").get("$ref"));
            String locName = locRef.substring("#/$defs/".length()).replace("~1", "/").replace("~0", "~");
            var locContent = map(map(source.get("$defs"), "$defs").get(locName), locRef);
            String locOwner = !java.util.Set.of("Content", "DocumentContent", "Embedded", "EmbeddedContent").contains(locName)
                    || locContent.containsKey("$id")
                    ? locName : naming.syntheticTypeName("synthetic_property_type", name, locName, null);
            locStructure = jsonNode(locContent, locOwner, locRef, kind, resource);
            locBusinessParent |= jsonBusinessParent(locContent);
            inherited.clear();
            for (Object locPart : list(locContent.get("allOf"))) {
                if (locPart instanceof Map<?, ?> locMap && locMap.get("$ref") instanceof String locParent
                        && !locMap.containsKey("x-algites-defscodegen-embedded-with-semantic-field-name")
                        && !inherited.contains(locParent)) inherited.add(locParent);
            }
            for (Object locParent : list(locContent.get("x-algites-defscodegen-extends"))) {
                if (!(locParent instanceof String locId))
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00518__INVALID_X_ALGITES_DEFSCODEGEN_EXTENDS));
                if (!inherited.contains(locId)) inherited.add(locId);
            }
        }
        var root = new AIcDefsCanonicalType(identity, name, AIngDefinitionOrigin_1.NATIVE_DECLARATION,
                List.of(name), inherited, locStructure,
                AIngResolutionState_1.RESOLVED, binding(kind, resource, "#", "root", jsonReferenceIdentities(resource, "#", source)),
                "", schemaVersion(resource),
                string(source.get("description"), ""), locBusinessParent);
        return root;
    }

    /**
     * Collects a schema's root and all standalone named {@code $defs}/{@code definitions}.
     * References remain symbolic until a later source-aware linking pass.
     *
     * @param source root parsed schema mapping
     * @param resource source resource identifier
     * @param kind JSONDEFS or YAMLDEFS input kind
     * @return immutable ordered named canonical types, without name-based replacement
     * @throws IllegalArgumentException when the definitions structure is invalid
     */
    public List<AIcDefsCanonicalType> loadJsonOrYamlTypes(Map<String, Object> source, String resource,
            AIngSourceInputKind_1 kind) {
        return loadJsonOrYamlTypes(source, resource, kind, "", null);
    }

    /**
     * Enumerate named definitions with a filename-derived document root.
     * @param source parsed input schema
     * @param resource original input path
     * @param kind input technology
     * @param rootName filename-derived root type name
     * @param aSchemaIdentity resolved schema identity, if available
     * @return ordered canonical declarations
     */
    public List<AIcDefsCanonicalType> loadJsonOrYamlTypes(Map<String, Object> source, String resource,
            AIngSourceInputKind_1 kind, String rootName, AIcDefsCodegenCanonicalIdentityIndex.SchemaKey aSchemaIdentity) {
        Objects.requireNonNull(source, "source");
        if (kind != AIngSourceInputKind_1.JSONDEFS &&
                kind != AIngSourceInputKind_1.YAMLDEFS) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00517__SOURCE_MUST_BE_JSONDEFS_OR_YAMLDEFS));
        }
        validateChoicePlacements(source, "#", false);
        sourceIdentities.put(resource, aSchemaIdentity);
        registerJsonSchema(source, resource);
        List<AIcDefsCanonicalType> result = new ArrayList<>();
        boolean directLocalAlias = source.get("$ref") instanceof String reference
                && reference.startsWith("#/$defs/")
                && reference.indexOf('/', "#/$defs/".length()) < 0
                && source.get("$defs") instanceof Map<?, ?> definitions
                && definitions.containsKey(reference.substring("#/$defs/".length()))
                && List.of("type", "properties", "additionalProperties", "items", "prefixItems",
                        "oneOf", "anyOf", "enum", "const", "required", "minItems", "maxItems",
                        "allOf", "not", "if", "then", "else", "patternProperties", "contains",
                        "propertyNames", "minProperties", "maxProperties", "unevaluatedProperties")
                        .stream().noneMatch(source::containsKey);
        if (!directLocalAlias && (List.of("type", "properties", "additionalProperties", "items", "prefixItems", "$ref",
                "oneOf", "anyOf", "enum", "const", "required", "minItems", "maxItems", "allOf")
                .stream().anyMatch(source::containsKey)
                || (!source.containsKey("$defs") && !source.containsKey("definitions")))) {
            result.add(loadJsonOrYaml(source, resource, kind, rootName, aSchemaIdentity));
        }
        var locProjection = documentMetadataAllOfProjection(source);
        boolean locBusinessParent = jsonBusinessParent(source);
        String locContentRef = locProjection != source
                ? String.valueOf(map(list(locProjection.get("allOf")).get(0), "allOf").get("$ref")) : null;
        for (String section : List.of("$defs", "definitions")) {
            Map<String, Object> definitions = source.containsKey(section)
                    ? map(source.get(section), section) : Map.of();
            for (var entry : definitions.entrySet()) {
                String name = entry.getKey();
                String pointer = "#/" + section + "/" + name.replace("~", "~0").replace("/", "~1");
                Map<String, Object> definition = map(entry.getValue(), pointer);
                // Schema-local content helper names must not collide across documents.
                if (locContentRef != null && "$defs".equals(section)
                        && java.util.Set.of("Content", "DocumentContent", "Embedded", "EmbeddedContent").contains(name)
                        && !definition.containsKey("$id")
                        && (pointer.equals(locContentRef) || (
                            java.util.Set.of("$anchor", "$comment", "title", "description", "allOf", "unevaluatedProperties")
                                .containsAll(definition.keySet())
                            && List.of(Map.of("$ref", locContentRef)).equals(definition.get("allOf"))))) {
                    name = naming.syntheticTypeName("synthetic_property_type", result.get(0).name(), name, null);
                }
                var node = jsonNode(definition, name, pointer, kind, resource);
                String baseIdentity = string(source.get("$id"), resource);
                String identity = string(definition.get("$id"), baseIdentity + pointer);
                List<String> inherited = new ArrayList<>();
                for (Object part : list(definition.get("allOf"))) {
                    if (part instanceof Map<?, ?> mapping && mapping.get("$ref") instanceof String base
                            && !mapping.containsKey("x-algites-defscodegen-embedded-with-semantic-field-name")
                            && !inherited.contains(base)) {
                        inherited.add(base);
                    }
                }
                for (Object reference : list(definition.get("x-algites-defscodegen-extends"))) {
                    if (!(reference instanceof String)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00518__INVALID_X_ALGITES_DEFSCODEGEN_EXTENDS));
                    if (!inherited.contains(reference)) inherited.add((String) reference);
                }
                if (locContentRef != null && "$defs".equals(section)
                        && !java.util.Set.of("Content", "DocumentContent", "Embedded", "EmbeddedContent").contains(entry.getKey())
                        && Boolean.FALSE.equals(definition.get("unevaluatedProperties"))
                        && "EmbeddedContent".equals(definition.get("$anchor"))
                        && java.util.Set.of("$anchor", "$comment", "title", "description", "allOf", "unevaluatedProperties")
                            .containsAll(definition.keySet())
                        && List.of(Map.of("$ref", locContentRef)).equals(definition.get("allOf"))) {
                    String locName = locContentRef.substring("#/$defs/".length()).replace("~1", "/").replace("~0", "~");
                    var locContent = map(map(source.get("$defs"), "$defs").get(locName), locContentRef);
                    String locOwner = !java.util.Set.of("Content", "DocumentContent", "Embedded", "EmbeddedContent").contains(locName)
                            || locContent.containsKey("$id")
                            ? locName : naming.syntheticTypeName("synthetic_property_type", result.get(0).name(), locName, null);
                    node = jsonNode(locContent, locOwner, locContentRef, kind, resource);
                    inherited.clear();
                    for (Object locPart : list(locContent.get("allOf"))) {
                        if (locPart instanceof Map<?, ?> locMap && locMap.get("$ref") instanceof String locParent
                                && !locMap.containsKey("x-algites-defscodegen-embedded-with-semantic-field-name")
                                && !inherited.contains(locParent)) inherited.add(locParent);
                    }
                    for (Object locParent : list(locContent.get("x-algites-defscodegen-extends"))) {
                        if (!(locParent instanceof String locId))
                            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00518__INVALID_X_ALGITES_DEFSCODEGEN_EXTENDS));
                        if (!inherited.contains(locId)) inherited.add(locId);
                    }
                }
                var locAliases = new java.util.LinkedHashSet<>(jsonReferenceIdentities(resource, pointer, definition));
                if (directLocalAlias && pointer.equals(source.get("$ref"))) {
                    locAliases.addAll(jsonReferenceIdentities(resource, "#", source));
                }
                var type = new AIcDefsCanonicalType(identity, name,
                        AIngDefinitionOrigin_1.NATIVE_DECLARATION, List.of(name), inherited, node,
                        AIngResolutionState_1.RESOLVED, binding(kind, resource, pointer, section, List.copyOf(locAliases)),
                        "", schemaVersion(resource),
                        string(definition.get("description"), ""), jsonBusinessParent(definition) || (directLocalAlias && pointer.equals(source.get("$ref")) && locBusinessParent));
                result.add(type);
            }
        }
        return List.copyOf(result);
    }

    /**
     * Parses XSD named complex and simple types, retaining their compositional groups.
     * DTD/external-entity loading is disabled to prevent resolution outside the document.
     *
     * @param xml complete XSD text
     * @param resource original schema identifier
     * @return declared types in source order
     * @throws IllegalArgumentException for invalid XML or unsupported schema structures
     */
    private Map<String, Element> localXsdSimpleTypes = Map.of();
    /** Named complex declarations used to project element-scoped XML identity constraints. */
    private Map<String, Element> localXsdComplexTypes = Map.of();
    /** Named xs:group definitions keyed by expanded QName, independent of the type symbol space. */
    private Map<String, Element> localXsdGroups = Map.of();

    /** Load a source document and establish identities before any cross-document merge. */
    @SuppressWarnings("unchecked")
    public List<AIcDefsCanonicalType> loadDocument(AIcdDefsCodegenSourceDocument aDocument,
            AIcDefsCodegenCanonicalIdentityIndex.SchemaKey aSchemaIdentity) {
        var locRoots = aDocument.kind() == AIngSourceInputKind_1.XMLDEFS
                ? loadXsd((String)aDocument.content(), aDocument.resource(), aSchemaIdentity)
                : loadJsonOrYamlTypes((Map<String,Object>)aDocument.content(), aDocument.resource(),
                        aDocument.kind(), aDocument.rootName(), aSchemaIdentity);
        for (var locRoot : locRoots)
            AIcDefsCodegenCanonicalIdentityIndex.declarationKeys(List.of(locRoot),
                    Map.of(aDocument.resource(), aSchemaIdentity));
        return locRoots;
    }

    public List<AIcDefsCanonicalType> loadXsd(String xml, String resource) {
        return loadXsd(xml, resource, null);
    }

    /**
     * Read named XSD types and global elements using the resolved schema identity.
     * @param xml complete source XSD
     * @param resource original source path
     * @param aSchemaIdentity resolved schema identity, if available
     * @return declared canonical TYPE definitions
     * @throws NullPointerException if a required argument is null
     * @throws IllegalArgumentException for malformed XML or invalid schema constructs
     * @throws UnsupportedOperationException for unsupported schema constructs
     */
    public List<AIcDefsCanonicalType> loadXsd(String xml, String resource, AIcDefsCodegenCanonicalIdentityIndex.SchemaKey aSchemaIdentity) {
        Objects.requireNonNull(xml, "xml");
        Objects.requireNonNull(resource, "resource");
        try {
            var factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);
            var document = factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
            Element schema = document.getDocumentElement();
            if (!is(schema, "schema")) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00519__EXPECTED_XS_SCHEMA));
            sourceSchemaIds.put(resource, schema.getAttribute("targetNamespace").isEmpty() ? null : schema.getAttribute("targetNamespace"));
            sourceIdentities.put(resource, aSchemaIdentity);
            /* Validate form defaults even for an attribute-only or empty schema.
             * Otherwise Java could accept an input rejected by the Python frontend,
             * or silently ignore a malformed default when no fields are visited. */
            for (String formAttribute : List.of("elementFormDefault", "attributeFormDefault")) {
                if (schema.hasAttribute(formAttribute)
                        && !List.of("qualified", "unqualified")
                                .contains(schema.getAttribute(formAttribute))) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00520__INVALID_XSD_ELEMENT_ATTRIBUTE_FORM_DEFAULT, String.valueOf(formAttribute), String.valueOf(schema.getAttribute(formAttribute))));
                }
            }
            /* Named TYPEs and global ELEMENTs inhabit distinct XSD symbol spaces.
             * Load both; reuse xmlNode() for element-scoped key extraction. */
            for (var constraint : List.of("keyref", "identityConstraint")) {
                if (schema.getElementsByTagNameNS(XS, constraint).getLength() > 0) {
                    throw new UnsupportedOperationException(
                            AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00521__XSD_KEYREF_IDENTITYCONSTRAINT_REQUIRES_A_DEDICATED_RESOLVER, String.valueOf(constraint)));
                }
            }
            for (var child : elements(schema)) {
                if (List.of("include", "redefine", "override").contains(child.getLocalName())) {
                    throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00522__XSD_INCLUDE_REDEFINE_OVERRIDE_IS_NOT_SUPPORTED));
                }
                if (is(child, "import") && child.getAttribute("schemaLocation").isBlank()
                        && child.getAttribute("namespace").isBlank()) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00523__XSD_IMPORT_MUST_HAVE_A_SCHEMALOCATION));
                }
            }
            Map<String, Element> groups = new java.util.LinkedHashMap<>();
            String groupNamespace = schema.getAttribute("targetNamespace");
            for (var child : elements(schema)) {
                if (is(child, "group") && child.hasAttribute("name")) {
                    String name = child.getAttribute("name");
                    String identity = groupNamespace.isEmpty() ? name : "{" + groupNamespace + "}" + name;
                    if (groups.putIfAbsent(identity, child) != null) {
                        throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00524__DUPLICATE_NAMED_XS_GROUP_IN, String.valueOf(identity), String.valueOf(resource)));
                    }
                }
            }
            localXsdGroups = Map.copyOf(groups);
            List<Element> named = new ArrayList<>();
            for (var child : elements(schema)) {
                if ((is(child, "complexType") || is(child, "simpleType")) && child.hasAttribute("name")) {
                    named.add(child);
                }
            }
            var declared = new java.util.HashSet<String>();
            for (var child : named) declared.add(child.getAttribute("name"));
            for (var child : groups.values()) {
                if (xmlNamedListGroup(child) != null) continue;
                String name = child.getAttribute("name");
                if (!declared.add(name)) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00525__XSD_GROUP_TYPE_CANONICAL_IDENTITY_CONFLICT_IN, String.valueOf(name), String.valueOf(resource)));
                }
                named.add(child);
            }
            String targetNamespace = schema.getAttribute("targetNamespace");
            var locElementIds = new java.util.HashSet<String>();
            for (var locDeclaration : elements(schema)) {
                if (is(locDeclaration, "element") && locDeclaration.hasAttribute("name")) {
                    String id = "xml:element:" + (targetNamespace.isEmpty() ? "" :
                            "{" + targetNamespace + "}") + locDeclaration.getAttribute("name");
                    locElementIds.add(id);
                    xsdNullable.put(id, nillable(locDeclaration));
                }
            }
            localXsdElementIds = java.util.Set.copyOf(locElementIds);
            Map<String, Element> localSimpleTypes = new java.util.LinkedHashMap<>();
            for (var child : named) {
                if (is(child, "simpleType")) {
                    String name = child.getAttribute("name");
                    String identity = targetNamespace.isEmpty() ? name : "{" + targetNamespace + "}" + name;
                    localSimpleTypes.put(identity, child);
                }
            }
            localXsdSimpleTypes = Map.copyOf(localSimpleTypes);
            Map<String, Element> localComplexTypes = new java.util.LinkedHashMap<>();
            for (var child : named) {
                if (is(child, "complexType")) {
                    String name = child.getAttribute("name");
                    String identity = targetNamespace.isEmpty() ? name : "{" + targetNamespace + "}" + name;
                    localComplexTypes.put(identity, child);
                }
            }
            localXsdComplexTypes = Map.copyOf(localComplexTypes);
            resolvingXsdSimpleTypes.clear();
            List<AIcDefsCanonicalType> result = new ArrayList<>();
            for (var child : named) {
                String name = child.getAttribute("name");
                List<String> ignoredWildcards = new ArrayList<>();
                var value = xmlNode(child, name, "/schema/" + name, resource, declared, false, ignoredWildcards);
                if (is(child, "simpleType") && value instanceof AIcDefsCanonicalResolutionTerminalTypeNode) {
                    if (xmlBusinessParent(child)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00300__BUSINESS_PARENT_REQUIRES_A_NOMINAL_DATAOBJECT_INTERFACE, String.valueOf(name)));
                    // Inline scalar alias restrictions on their consuming DO fields.
                    continue;
                }
                String namespace = schema.getAttribute("targetNamespace");
                String identity = namespace.isEmpty() ? name : "{" + namespace + "}" + name;
                List<String> inherited = new ArrayList<>();
                for (var group : elements(child)) {
                    if (is(group, "complexContent")) {
                        for (var derivation : elements(group)) {
                            if ((is(derivation, "extension") || is(derivation, "restriction"))
                                    && derivation.hasAttribute("base")) {
                                String base = xmlTypeIdentity(derivation,
                                        derivation.getAttribute("base"), declared);
                                if (base.startsWith("@xs:")) {
                                    if (!List.of("anyType", "anySimpleType").contains(base.substring(4))) {
                                        throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00526__UNSUPPORTED_XSD_BUILT_IN_EXTENSION_BASE, String.valueOf(derivation.getAttribute("base"))));
                                    }
                                } else {
                                    inherited.add(base);
                                }
                            }
                        }
                    }
                }
                result.add(new AIcDefsCanonicalType(identity, name, AIngDefinitionOrigin_1.NATIVE_DECLARATION,
                        List.of(name), inherited, value, AIngResolutionState_1.RESOLVED,
                        binding(AIngSourceInputKind_1.XMLDEFS, resource,
                                "/schema/" + name, child.getLocalName(),
                                List.of("xml:" + ("group".equals(child.getLocalName()) ? "group" : "type") + ":" + identity)),
                        "", schemaVersion(resource),
                        String.join("\n", java.util.stream.Stream.concat(
                                java.util.stream.Stream.of(xmlDescription(child)),
                                ignoredWildcards.stream()).filter(note -> !note.isBlank()).toList()), xmlBusinessParent(child)));
            }
            // Global XML element declarations are first-class DataObject contracts.
            // Their identity constraints have the same occurrence scope as local xs:key.
            var globalNames = new java.util.HashSet<String>();
            for (var child : elements(schema)) {
                if (!is(child, "element")) continue;
                String name = child.getAttribute("name");
                if (name.isBlank() || !globalNames.add(name)) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00527__MISSING_DUPLICATE_GLOBAL_XS_ELEMENT_NAME_AT, String.valueOf(resource), String.valueOf(name)));
                }
                String pointer = "/schema/element/" + name;
                List<String> ignoredWildcards = new ArrayList<>();
                var occurrence = xmlNode(child, name, pointer, resource, declared,
                        false, ignoredWildcards);
                if (!(occurrence instanceof AIcDefsCanonicalElement element)) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00270__GLOBAL_XS_ELEMENT_IS_NOT_AN_OBJECT_OCCURRENCE_AT, String.valueOf(resource), String.valueOf(pointer)));
                }
                AIiDefsCanonicalStructure structure = element.structure();
                String locReferencedType = null;
                boolean locBusinessParent = xmlBusinessParent(child);
                if (structure instanceof AIcDefsCanonicalType reference) {
                    if (reference.targetIdentity().isEmpty() && reference.resolutionState() != AIngResolutionState_1.REFERENCE)
                        locBusinessParent |= reference.inheritNongeneratedBusinessParentInterface();
                    if (reference.resolutionState() == AIngResolutionState_1.REFERENCE
                            || !reference.targetIdentity().isEmpty()) {
                        String referenced = reference.targetIdentity().isEmpty()
                                ? reference.identity() : reference.targetIdentity();
                        locReferencedType = referenced;
                        Element declaration = localXsdComplexTypes.get(referenced);
                        java.util.Set<String> definitionNames = declared;
                        if (declaration == null) {
                            declaration = importedComplexTypes.get(referenced);
                            if (declaration != null) {
                                definitionNames = new java.util.HashSet<>();
                                for (var candidate : elements(
                                        declaration.getOwnerDocument().getDocumentElement())) {
                                    if ((is(candidate, "complexType") || is(candidate, "simpleType"))
                                            && candidate.hasAttribute("name")) {
                                        definitionNames.add(candidate.getAttribute("name"));
                                    }
                                }
                            }
                        }
                        if (declaration != null) {
                            structure = xmlNode(declaration, name, pointer + "/@type", resource,
                                    definitionNames, false, ignoredWildcards);
                        }
                    } else {
                        structure = reference.structure();
                    }
                }
                if (structure instanceof AIcDefsCanonicalResolutionTerminalTypeNode
                        || structure instanceof AIcDefsCanonicalEnum) {
                    if (locBusinessParent) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00300__BUSINESS_PARENT_REQUIRES_A_NOMINAL_DATAOBJECT_INTERFACE, String.valueOf(name)));
                    if (!element.keyDefinitions().isEmpty()) {
                        throw new IllegalArgumentException(
                                AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00301__SCALAR_GLOBAL_ELEMENT_CANNOT_OWN_XS_KEY_AT, String.valueOf(pointer)));
                    }
                    continue;
                }
                if (!(structure instanceof AIcDefsCanonicalElementList group)) {
                    throw new UnsupportedOperationException(
                            AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00271__GLOBAL_XML_ELEMENT_REQUIRES_A_RESOLVABLE_COMPLEX_TYPE, String.valueOf(resource), String.valueOf(pointer)));
                }
                if (!element.keyDefinitions().isEmpty()) {
                    Map<String, AIcDefsCanonicalKeyDefinition> keyed =
                            new java.util.LinkedHashMap<>();
                    for (var key : element.keyDefinitions()) {
                        if (keyed.putIfAbsent(key.selector(), key) != null) {
                            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00321__MULTIPLE_GLOBAL_KEYS_FOR_THE_SAME_SELECTED_LIST_REQUIRE, String.valueOf(key.selector())));
                        }
                    }
                    List<AIiDefsCanonicalStructure> children = new ArrayList<>();
                    for (var member : group.children()) {
                        if (member instanceof AIcDefsCanonicalElement locField
                                && locField.structure() instanceof AIcDefsCanonicalCollectionNode list
                                && keyed.containsKey(locField.name())) {
                            if (!list.keyDefinitions().isEmpty()) {
                                throw new IllegalArgumentException(
                                        AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00339__CONFLICTING_KEY_DEFINITIONS_FOR, String.valueOf(locField.name())));
                            }
                            var locKey = keyed.remove(locField.name());
                            var locCollection = new AIcDefsCanonicalCollectionNode(locField.name(), list.item(),
                                    list.minItemCount(), list.maxItemCount(), List.of(locKey),
                                    list.xmlWire(), list.uniqueItems());
                            member = new AIcDefsCanonicalElement(locField.name(), locCollection, locField.keyDefinitions(),
                                    locField.sourceBindings(), locField.minItemCount(), locField.maxItemCount(),
                                    locField.description(), locField.xmlWire(), locField.defaultKind(), locField.defaultValue(),
                                    locField.isEmptyAllowed(), locField.elementKind(), locField.isNullAllowed());
                        }
                        children.add(member);
                    }
                    if (!keyed.isEmpty()) {
                        throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00302__UNBOUND_GLOBAL_XML_KEY_SELECTORS_AT, String.valueOf(pointer), String.valueOf(keyed.keySet())));
                    }
                    structure = new AIcDefsCanonicalElementList(group.composition(),
                            children, group.minItemCount(), group.maxItemCount());
                }
                // Preserve XML element QName independent of generated contract name.
                // Explicitly disambiguate a same-named global xs:complexType.
                boolean collides = declared.contains(name);
                String typeName = collides ? name + "Element" : name;
                String identity = targetNamespace.isEmpty() ? name
                        : "{" + targetNamespace + "}" + name;
                if (collides) identity += "#element";
                result.add(new AIcDefsCanonicalType(identity, typeName,
                        AIngDefinitionOrigin_1.NATIVE_DECLARATION, List.of(typeName),
                        // A global CHOICE element has its own wire projection, not a derived sealed type.
                        locReferencedType == null || group.composition() == AIngComposition_1.CHOICE
                                ? List.of() : List.of(locReferencedType),
                        structure, AIngResolutionState_1.RESOLVED,
                        binding(AIngSourceInputKind_1.XMLDEFS, resource, pointer, "xs:element",
                                List.of("xml:element:" + (collides ? identity.substring(0, identity.length() - 8) : identity))),
                        "", schemaVersion(resource),
                        String.join("\n", java.util.stream.Stream.concat(
                                java.util.stream.Stream.of(xmlDescription(child)),
                                ignoredWildcards.stream()).filter(note -> !note.isBlank()).toList()), locBusinessParent));
            }
            return List.copyOf(result);
        } catch (IllegalArgumentException | UnsupportedOperationException ex) {
            /* Preserve a precise validation or unsupported-feature diagnostic;
             * only actual XML parse failures are wrapped with the resource. */
            throw ex;
        } catch (Exception ex) {
            var locFatal = eu.algites.tool.codegen.common.AIcCodegenDiagnostics.findFatal(ex);
            if (locFatal != null) throw locFatal;
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00528__CANNOT_PARSE_XMLDEFS_SCHEMA, String.valueOf(resource)), ex);
        }
    }

    /**
     * Projects a homogeneous JSON/YAML property map with an explicit key into
     * a typed indexed COLLECTION, without losing the raw enum identity.
     * Explicit properties are accepted only when their value schemas match
     * additionalProperties exactly; distinct constraints cannot be erased.
     *
     * @param schema JSON/YAML object schema with x-algites-defscodegen-key
     * @param owner logical owner of this schema node
     * @param path original JSON Pointer
     * @param kind JSONDEFS or YAMLDEFS
     * @param resource defining schema resource
     * @return keyed COLLECTION with a synthetic key/value TYPE
     * @throws IllegalArgumentException for malformed metadata
     * @throws UnsupportedOperationException for unsupported map constraints
     */
    /** Validation-only JSON Schema facets which cannot change map value storage type. */
    private static final java.util.Set<String> INDEXED_VALUE_VALIDATION_FACETS = java.util.Set.of(
            "minLength", "maxLength", "pattern", "format", "minimum", "maximum",
            "exclusiveMinimum", "exclusiveMaximum", "multipleOf", "minItems",
            "maxItems", "uniqueItems", "minProperties", "maxProperties", "enum",
            "const", "required", "title", "description", "examples", "default");

    /**
     * Return the structural part of an indexed-map value schema.
     * @param source map-value definition to normalize
     * @return mapping without exclusively validation/documentation assertions
     */
    private static Map<String, Object> indexedMapStorageShape(Map<String, Object> source) {
        Map<String, Object> result = new java.util.LinkedHashMap<>();
        for (var entry : source.entrySet()) {
            if (INDEXED_VALUE_VALIDATION_FACETS.contains(entry.getKey())) continue;
            Object value = entry.getValue();
            if (value instanceof Map<?, ?> nested) {
                value = indexedMapStorageShape(map(nested, entry.getKey()));
            }
            if ("type".equals(entry.getKey()) && value instanceof List<?> types &&
                    types.size() == 2 && types.contains("null")) {
                Object other = types.get(0).equals("null") ? types.get(1) : types.get(0);
                if (other instanceof String) value = other;
            }
            result.put(entry.getKey(), value);
        }
        return result;
    }

    /**
     * Interpret an explicit JSON/YAML array key as an identity constraint on
     * each named item field. Object-property maps use jsonIndexedMap instead.
     * @param schema array schema carrying the key metadata
     * @param owner surrounding canonical type name
     * @param path source JSON pointer
     * @param kind JSONDEFS/YAMLDEFS source kind
     * @param resource source file identifier
     * @return typed list with a canonical key definition
     * @throws IllegalArgumentException when the key or item shape is invalid
     */
    private AIcDefsCanonicalCollectionNode jsonKeyedArray(Map<String, Object> schema, String owner,
            String path, AIngSourceInputKind_1 kind, String resource) {
        String location = resource + path + "/x-algites-defscodegen-key";
        Map<String, Object> metadata = map(schema.get("x-algites-defscodegen-key"), location);
        String id = string(metadata.get("id"), "");
        String field = string(metadata.get("field-name"), "");
        if (!metadata.keySet().equals(java.util.Set.of("id", "field-name")) || id.isBlank() || field.isBlank()) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00184__INVALID_X_ALGITES_DEFSCODEGEN_KEY_AT, String.valueOf(location)));
        }
        if (schema.containsKey("prefixItems") || !(schema.get("items") instanceof Map<?, ?> item)) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00529__KEYED_ARRAY_NEEDS_HOMOGENEOUS_ITEMS_SCHEMA_AT, String.valueOf(location)));
        }
        Map<String, Object> itemSchema = map(item, path + "/items");
        if (!itemSchema.containsKey("$ref")) {
            if (!"object".equals(itemSchema.get("type")) ||
                    !(itemSchema.get("properties") instanceof Map<?, ?>)) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00231__KEYED_ARRAY_ITEM_MUST_BE_AN_OBJECT_OR_TYPED, String.valueOf(location)));
            }
            Map<String, Object> properties = map(itemSchema.get("properties"), path + "/items/properties");
            if (!properties.containsKey(field)) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00232__KEYED_ARRAY_ITEM_IS_MISSING_FIELD_AT, String.valueOf(field), String.valueOf(location)));
            }
            if (!list(itemSchema.get("required")).contains(field)) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00233__KEYED_ARRAY_REQUIRES_FIELD_IN_ITEMS_REQUIRED_AT, String.valueOf(field), String.valueOf(location)));
            }
            Map<String, Object> fieldSchema = map(properties.get(field), path + "/items/properties/" + field);
            if (!fieldSchema.containsKey("$ref") && !fieldSchema.containsKey("enum")
                    && !fieldSchema.containsKey("const") && !fieldSchema.containsKey("allOf")
                    && !java.util.Set.of("string", "number", "integer", "boolean")
                            .contains(String.valueOf(fieldSchema.get("type")))) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00234__KEYED_ARRAY_FIELD_MUST_BE_A_TYPED_SCALAR_ENUM, String.valueOf(location)));
            }
        }
        var unkeyed = new java.util.LinkedHashMap<>(schema);
        unkeyed.remove("x-algites-defscodegen-key");
        AIiDefsCanonicalStructure result = jsonNode(unkeyed, owner, path, kind, resource);
        if (!(result instanceof AIcDefsCanonicalCollectionNode listNode)) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00530__KEYED_ARRAY_DID_NOT_RESOLVE_TO_A_LIST_AT, String.valueOf(location)));
        }
        String member = path.substring(path.lastIndexOf('/') + 1).replace("~1", "/").replace("~0", "~");
        return new AIcDefsCanonicalCollectionNode(member, listNode.item(), listNode.minItemCount(),
                listNode.maxItemCount(), List.of(new AIcDefsCanonicalKeyDefinition(
                    id, member, path + "/x-algites-defscodegen-key", List.of(field), true)),
                listNode.xmlWire(), listNode.uniqueItems());
    }

    private AIcDefsCanonicalCollectionNode jsonIndexedMap(Map<String, Object> schema, String owner,
            String path, AIngSourceInputKind_1 kind, String resource) {
        Map<String, Object> metadata = map(schema.get("x-algites-defscodegen-key"), path);
        if (!metadata.keySet().equals(java.util.Set.of("id", "field-name"))
                || !(metadata.get("id") instanceof String id) || id.isBlank()
                || !(metadata.get("field-name") instanceof String fieldName) || fieldName.isBlank()) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00184__INVALID_X_ALGITES_DEFSCODEGEN_KEY_AT, String.valueOf(path)));
        }
        if (!"object".equals(schema.getOrDefault("type", "object"))
                || !(schema.get("additionalProperties") instanceof Map<?, ?>)) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00531__INDEXED_MAP_REQUIRES_OBJECT_ADDITIONALPROPERTIES_AT, String.valueOf(path)));
        }
        // JSON Schema properties constrain values at named keys; they do not
        // introduce additional DataObject members beside the indexed map.
        // A homogeneous map may list those keys explicitly without changing
        // the value type. Reject distinct constraints instead of silently
        // widening them to the common additionalProperties schema.
        if (schema.containsKey("properties")) {
            Map<String, Object> properties = map(schema.get("properties"), path + "/properties");
            Map<String, Object> baseShape = indexedMapStorageShape(
                    map(schema.get("additionalProperties"), path + "/additionalProperties"));
            for (var named : properties.entrySet()) {
                String propertyPath = path + "/properties/" + named.getKey().replace("~", "~0").replace("/", "~1");
                Map<String, Object> definition = map(named.getValue(), propertyPath);
                if (!baseShape.equals(indexedMapStorageShape(definition))) {
                    throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00532__INDEXED_MAP_VALUE_HAS_A_DIFFERENT_STRUCTURAL_TYPE_AT, String.valueOf(propertyPath)));
                }
                if (!definition.equals(schema.get("additionalProperties"))) {
                    if (eu.algites.lib.diagnostic.AInDiagnosticSeverity.WARNING.isLogEnabled())
                        System.getLogger(AIcDefsCodegenCanonicalSchemaFrontend.class.getName())
                            .log(System.Logger.Level.WARNING,
                                    AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Warning.W00009__VALIDATION_ONLY_INDEXED_MAP_KEY_CONSTRAINTS_ARE_NOT_ENFORCED, String.valueOf(resource), String.valueOf(propertyPath)));
                }
            }
        }
        for (String entry : schema.keySet()) {
            if (!java.util.Set.of("type", "additionalProperties", "propertyNames", "properties",
                    "x-algites-defscodegen-key", "description", "title").contains(entry)) {
                boolean conditionalAllOf = "allOf".equals(entry) && schema.get(entry) instanceof List<?> branches
                        && branches.stream().allMatch(part -> part instanceof Map<?, ?> conditional
                                && java.util.Set.of("if", "then", "else", "contains", "minContains", "maxContains", "not", "anyOf", "oneOf").containsAll(conditional.keySet()));
                if (INDEXED_VALUE_VALIDATION_FACETS.contains(entry) || conditionalAllOf) {
                    if (eu.algites.lib.diagnostic.AInDiagnosticSeverity.WARNING.isLogEnabled())
                        System.getLogger(AIcDefsCodegenCanonicalSchemaFrontend.class.getName())
                            .log(System.Logger.Level.WARNING,
                                    AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Warning.W00010__VALIDATION_ONLY_INDEXED_MAP_CONSTRAINT_IS_NOT_ENFORCED_BY, String.valueOf(entry), String.valueOf(resource), String.valueOf(path)));
                } else {
                    throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00533__INDEXED_MAP_STRUCTURAL_CONSTRAINT_UNSUPPORTED_AT, String.valueOf(path), String.valueOf(entry)));
                }
            }
        }
        String keyPath = path + "/propertyNames";
        Map<String, Object> keySchema = schema.containsKey("propertyNames")
                ? map(schema.get("propertyNames"), keyPath) : Map.of("type", "string");
        /* Property names are always JSON strings. An external schema only
         * validates allowed key spellings and must not become a required
         * cross-package field type in the generated storage structure.
         * Local enum references continue to provide typed keys. */
        Object externalKeyRef = keySchema.get("$ref");
        AIiDefsCanonicalStructure keyType;
        if (externalKeyRef instanceof String uri && uri.startsWith("https://")) {
            if (eu.algites.lib.diagnostic.AInDiagnosticSeverity.WARNING.isLogEnabled())
                System.getLogger(AIcDefsCodegenCanonicalSchemaFrontend.class.getName())
                    .log(System.Logger.Level.WARNING,
                            AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Warning.W00002__VALIDATION_ONLY_EXTERNAL_PROPERTYNAMES_IS_NOT_ENFORCED_BY_GENERATED, String.valueOf(resource), String.valueOf(keyPath), String.valueOf(uri)));
            keyType = new AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1.STRING, "");
        } else {
            keyType = jsonNode(keySchema, owner, keyPath, kind, resource);
        }
        if (keyType instanceof AIcDefsCanonicalEnum) {
            /* A propertyNames enum uses the same nominal inline-enum role
             * as an inline enum on an XML element/attribute. */
            keyType = synthetic(owner, fieldName, keyPath, "synthetic_inline_enum_type",
                    keyType, kind, resource, null, jsonSyntheticName(keySchema, SYNTHETIC_TYPE_NAME, null, keyPath));
        }
        if (!(keyType instanceof AIcDefsCanonicalResolutionTerminalTypeNode || keyType instanceof AIcDefsCanonicalType)) {
            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00534__INDEXED_MAP_PROPERTYNAMES_MUST_BE_SCALAR_OR_ENUM_AT, String.valueOf(path)));
        }
        String member = path.substring(path.lastIndexOf('/') + 1).replace("~1", "/").replace("~0", "~");
        String valuePath = path + "/additionalProperties";
        String locValueName = jsonSyntheticName(map(schema.get("additionalProperties"), valuePath),
                SYNTHETIC_FIELD_NAME, "value", valuePath);
        AIiDefsCanonicalStructure value = jsonNode(map(schema.get("additionalProperties"), valuePath),
                owner, valuePath, kind, resource);
        if (value instanceof AIcDefsCanonicalEnum) {
            value = synthetic(owner, member + "Value", valuePath, "synthetic_inline_enum_type",
                    value, kind, resource, null,
                    jsonSyntheticName(map(schema.get("additionalProperties"), valuePath), SYNTHETIC_TYPE_NAME, null, valuePath));
        }
        if (value instanceof AIcDefsCanonicalElementList) {
            value = synthetic(owner, member, valuePath, "synthetic_map_value_type",
                    value, kind, resource, null,
                    jsonSyntheticName(map(schema.get("additionalProperties"), valuePath), SYNTHETIC_TYPE_NAME, null, valuePath));
            if (jsonBusinessParent(map(schema.get("additionalProperties"), valuePath)))
                ((AIcDefsCanonicalType)value).setInheritNongeneratedBusinessParentInterface(true);
        }
        if (value instanceof AIcDefsCanonicalCollectionNode collection) {
            var keys = collection.keyDefinitions().stream().map(key ->
                    new AIcDefsCanonicalKeyDefinition(key.identifier(), locValueName, key.sourcePointer(),
                            key.fields(), key.required())).toList();
            value = new AIcDefsCanonicalCollectionNode(locValueName, collection.item(), collection.minItemCount(),
                    collection.maxItemCount(), keys, collection.xmlWire(), collection.uniqueItems());
        }
        if (!(value instanceof AIcDefsCanonicalResolutionTerminalTypeNode || value instanceof AIcDefsCanonicalType
                || value instanceof AIcDefsCanonicalCollectionNode)) {
            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00535__INDEXED_MAP_VALUE_MUST_BE_SCALAR_OR_NAMED_TYPE, String.valueOf(path)));
        }
        var itemFields = new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE, List.of(
                new AIcDefsCanonicalElement(fieldName, keyType, List.of(),
                        binding(kind, resource, keyPath, "synthetic_map_key"), 1, 1),
                new AIcDefsCanonicalElement(locValueName, value, List.of(),
                        binding(kind, resource, valuePath, "synthetic_map_value"), 1, 1)));
        /* Distinct indexed properties require distinct synthetic list-item names.
         * Render the logical field through the configured naming composition. */
        var item = synthetic(owner, member, path, "synthetic_collection_item_type",
                itemFields, kind, resource, null, jsonSyntheticName(schema, SYNTHETIC_TYPE_NAME, null, path));
        var key = new AIcDefsCanonicalKeyDefinition(id, member,
                path + "/x-algites-defscodegen-key", List.of(fieldName), true);
        return new AIcDefsCanonicalCollectionNode(member, item, 0, -1, List.of(key));
    }

    /** Read a nonnegative integral cardinality facet, distinguishing booleans and decimals.
     * @param schema JSON/YAML Schema node
     * @param name facet name
     * @param path source pointer for diagnostics
     * @return exact integer facet, -1 when absent
     * @throws IllegalArgumentException for an invalid facet
     */
    private static int nonnegativeFacet(Map<String, Object> schema, String name, String path) {
        if (!schema.containsKey(name)) return -1;
        Object raw = schema.get(name);
        if (!(raw instanceof Number number) || raw instanceof Float || raw instanceof Double) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00206__REQUIRES_A_NONNEGATIVE_INTEGER_AT, String.valueOf(name), String.valueOf(path)));
        }
        try {
            int result = new BigDecimal(number.toString()).intValueExact();
            if (result < 0) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00735__MUST_NOT_BE_NEGATIVE_AT, String.valueOf(name), String.valueOf(path)));
            return result;
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00206__REQUIRES_A_NONNEGATIVE_INTEGER_AT, String.valueOf(name), String.valueOf(path)), ex);
        }
    }

    /** Preserve supported scalar restrictions without dropping their lexical precision.
     * @param schema source schema object
     * @param scalar type of scalar
     * @param format optional declared format
     * @param path source pointer for diagnostics
     * @return canonical scalar with typed facets
     * @throws IllegalArgumentException for invalid numeric or length bounds
     * @throws UnsupportedOperationException for constraints on incompatible scalar types
     */
    private static AIcDefsCanonicalResolutionTerminalTypeNode scalarFacets(Map<String, Object> schema,
            AIngResolutionTerminalTypeNodeKind_1 scalar, String format, String path) {
        boolean string = List.of("minLength", "maxLength", "pattern").stream().anyMatch(schema::containsKey);
        boolean numeric = List.of("minimum", "maximum", "exclusiveMinimum", "exclusiveMaximum", "multipleOf")
                .stream().anyMatch(schema::containsKey);
        if (string && scalar != AIngResolutionTerminalTypeNodeKind_1.STRING && scalar != AIngResolutionTerminalTypeNodeKind_1.URI)
            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00207__STRING_CONSTRAINTS_REQUIRE_A_STRING_SCHEMA_AT, String.valueOf(path)));
        if (numeric && scalar != AIngResolutionTerminalTypeNodeKind_1.INTEGER && scalar != AIngResolutionTerminalTypeNodeKind_1.NUMBER)
            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00536__NUMERIC_CONSTRAINTS_REQUIRE_NUMERIC_SCHEMA_AT, String.valueOf(path)));
        int min = nonnegativeFacet(schema, "minLength", path);
        int max = nonnegativeFacet(schema, "maxLength", path);
        if (max >= 0 && min > max) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00209__MINLENGTH_EXCEEDS_MAXLENGTH_AT, String.valueOf(path)));
        String pattern = string(schema.get("pattern"), "");
        if (schema.containsKey("pattern") && !(schema.get("pattern") instanceof String))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00537__PATTERN_MUST_BE_STRING_AT, String.valueOf(path)));
        if (!pattern.isEmpty()) try { java.util.regex.Pattern.compile(pattern); }
            catch (java.util.regex.PatternSyntaxException e) { throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00262__INVALID_PATTERN_AT, String.valueOf(path)), e); }
        String lower = "", upper = "", multiple = "";
        boolean lowerExclusive = false, upperExclusive = false;
        for (String key : List.of("minimum", "maximum", "multipleOf")) {
            if (!schema.containsKey(key)) continue;
            Object raw = schema.get(key);
            if (!(raw instanceof Number number)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00736__MUST_BE_NUMBER_AT, String.valueOf(key), String.valueOf(path)));
            BigDecimal value = new BigDecimal(number.toString());
            if (key.equals("multipleOf")) {
                if (value.signum() <= 0) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00538__INVALID_MULTIPLEOF_AT, String.valueOf(path)));
                multiple = value.toPlainString();
            } else if (key.equals("minimum")) lower = value.toPlainString();
            else upper = value.toPlainString();
        }
        for (String key : List.of("exclusiveMinimum", "exclusiveMaximum")) {
            if (!schema.containsKey(key)) continue;
            Object raw = schema.get(key);
            boolean exclusive;
            String bound = key.equals("exclusiveMinimum") ? lower : upper;
            if (raw instanceof Boolean flag) {
                exclusive = flag;
                if (flag && bound.isEmpty()) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00737__LACKS_BOUND_AT, String.valueOf(key), String.valueOf(path)));
            } else if (raw instanceof Number number) {
                BigDecimal candidate = new BigDecimal(number.toString());
                BigDecimal inclusive = bound.isEmpty() ? null : new BigDecimal(bound);
                boolean tighter = inclusive == null || (key.equals("exclusiveMinimum")
                        ? candidate.compareTo(inclusive) >= 0 : candidate.compareTo(inclusive) <= 0);
                exclusive = tighter;
                if (tighter) bound = candidate.toPlainString();
            } else throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00291__INVALID_AT, String.valueOf(key), String.valueOf(path)));
            if (key.equals("exclusiveMinimum")) { lower = bound; lowerExclusive = exclusive; }
            else { upper = bound; upperExclusive = exclusive; }
        }
        if (!lower.isEmpty() && !upper.isEmpty()) {
            int comparison = new BigDecimal(lower).compareTo(new BigDecimal(upper));
            if (comparison > 0 || comparison == 0 && (lowerExclusive || upperExclusive))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00263__UNSATISFIABLE_NUMERIC_BOUNDS_AT, String.valueOf(path)));
        }
        return new AIcDefsCanonicalResolutionTerminalTypeNode(scalar, format, min, max, pattern,
                lower, upper, lowerExclusive, upperExclusive, multiple);
    }

    /** Conjoin inherited and local scalar facets for a named XML simpleType.
     * A constraint chain is represented by its effective scalar bounds.
     * Different regular expressions cannot be represented by the one-pattern
     * contract and are rejected rather than silently discarded.
     *
     * @param parent resolved base scalar including its inherited restrictions
     * @param child additional local facet restrictions
     * @param path declaration location for diagnostics
     * @return scalar with the effective intersection of both restrictions
     * @throws IllegalArgumentException if the intersection is contradictory
     * @throws UnsupportedOperationException if multiple patterns need a composite contract
     */
    private static AIcDefsCanonicalResolutionTerminalTypeNode intersectScalarFacets(
            AIcDefsCanonicalResolutionTerminalTypeNode parent, AIcDefsCanonicalResolutionTerminalTypeNode child, String path) {
        if (parent.resolutionTerminalTypeNodeKind() != child.resolutionTerminalTypeNodeKind())
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00211__XSD_SIMPLETYPE_RESOLUTION_TERMINAL_TYPE_NODE_KIND_MISMATCH_AT, String.valueOf(path)));
        if (!parent.pattern().isEmpty() && !child.pattern().isEmpty()
                && !parent.pattern().equals(child.pattern()))
            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00212__MULTIPLE_INHERITED_XSD_PATTERNS_REQUIRE_CONJUNCTIVE_PATTERN_ANNOTATIONS_AT, String.valueOf(path)));
        int minimumLength = Math.max(parent.minLength(), child.minLength());
        int maximumLength = parent.maxLength() < 0 ? child.maxLength()
                : child.maxLength() < 0 ? parent.maxLength()
                : Math.min(parent.maxLength(), child.maxLength());
        if (maximumLength >= 0 && minimumLength > maximumLength)
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00213__UNSATISFIABLE_INHERITED_XSD_LENGTH_BOUNDS_AT, String.valueOf(path)));
        String lower = parent.minimum();
        boolean lowerExclusive = parent.exclusiveMinimum();
        if (!child.minimum().isEmpty()) {
            int comparison = lower.isEmpty() ? 1 : new BigDecimal(child.minimum()).compareTo(new BigDecimal(lower));
            if (comparison > 0) { lower = child.minimum(); lowerExclusive = child.exclusiveMinimum(); }
            else if (comparison == 0) lowerExclusive |= child.exclusiveMinimum();
        }
        String upper = parent.maximum();
        boolean upperExclusive = parent.exclusiveMaximum();
        if (!child.maximum().isEmpty()) {
            int comparison = upper.isEmpty() ? -1 : new BigDecimal(child.maximum()).compareTo(new BigDecimal(upper));
            if (comparison < 0) { upper = child.maximum(); upperExclusive = child.exclusiveMaximum(); }
            else if (comparison == 0) upperExclusive |= child.exclusiveMaximum();
        }
        if (!lower.isEmpty() && !upper.isEmpty()) {
            int comparison = new BigDecimal(lower).compareTo(new BigDecimal(upper));
            if (comparison > 0 || (comparison == 0 && (lowerExclusive || upperExclusive)))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00264__UNSATISFIABLE_INHERITED_XSD_NUMERIC_BOUNDS_AT, String.valueOf(path)));
        }
        String multiple = parent.multipleOf().isEmpty() ? child.multipleOf() : parent.multipleOf();
        if (!parent.multipleOf().isEmpty() && !child.multipleOf().isEmpty()) {
            BigDecimal a = new BigDecimal(parent.multipleOf());
            BigDecimal b = new BigDecimal(child.multipleOf());
            int scale = Math.max(0, Math.max(a.scale(), b.scale()));
            var ai = a.setScale(scale).unscaledValue().abs();
            var bi = b.setScale(scale).unscaledValue().abs();
            multiple = new BigDecimal(ai.divide(ai.gcd(bi)).multiply(bi), scale)
                    .stripTrailingZeros().toPlainString();
        }
        return new AIcDefsCanonicalResolutionTerminalTypeNode(child.resolutionTerminalTypeNodeKind(),
                parent.format().isEmpty() ? child.format() : parent.format(),
                minimumLength, maximumLength, child.pattern().isEmpty() ? parent.pattern() : child.pattern(),
                lower, upper, lowerExclusive, upperExclusive,
                multiple);
    }

    /** Confirm that an ENUM or CONST member satisfies every projected scalar facet.
     * Once all finite members satisfy the restrictions, the ENUM contract itself
     * implies those facets; therefore no separate intersection kind is needed.
     *
     * @param facets scalar JSON/YAML or parsed XSD restriction facets
     * @param kind declared scalar kind of the finite enumeration
     * @param literal original JSON literal or XSD lexical value
     * @param path source location used in diagnostics
     * @param xmlLexical true when literal uses XSD lexical numeric and pattern rules
     * @throws IllegalArgumentException when a member contradicts a restriction
     * @throws UnsupportedOperationException when a facet is incompatible with the kind
     */
    private static void validateEnumFacets(Map<String, Object> facets, AIngResolutionTerminalTypeNodeKind_1 kind,
            Object literal, String path, boolean xmlLexical) {
        AIcDefsCanonicalResolutionTerminalTypeNode limits = scalarFacets(facets, kind, "", path);
        if (kind == AIngResolutionTerminalTypeNodeKind_1.STRING || kind == AIngResolutionTerminalTypeNodeKind_1.URI) {
            String value = Objects.toString(literal, "");
            if (kind == AIngResolutionTerminalTypeNodeKind_1.URI) {
                var locUri = java.net.URI.create(value);
                if ("uri".equals(facets.get("format")) && !locUri.isAbsolute())
                    throw new IllegalArgumentException("Expected absolute URI at " + path);
            }
            if (limits.minLength() >= 0 && value.codePointCount(0, value.length()) < limits.minLength()
                    || limits.maxLength() >= 0 && value.codePointCount(0, value.length()) > limits.maxLength())
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00265__ENUM_CONST_LITERAL_VIOLATES_LENGTH_CONSTRAINT_AT, String.valueOf(path)));
            if (!limits.pattern().isEmpty()) {
                var matcher = java.util.regex.Pattern.compile(limits.pattern()).matcher(value);
                if (!(xmlLexical ? matcher.matches() : matcher.find()))
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00297__ENUM_CONST_LITERAL_VIOLATES_PATTERN_AT, String.valueOf(path)));
            }
        } else if (kind == AIngResolutionTerminalTypeNodeKind_1.NUMBER || kind == AIngResolutionTerminalTypeNodeKind_1.INTEGER) {
            BigDecimal value;
            try { value = new BigDecimal(Objects.toString(literal, "")); }
            catch (NumberFormatException error) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00318__INVALID_NUMERIC_ENUM_CONST_LITERAL_AT, String.valueOf(path)), error);
            }
            if (!limits.minimum().isEmpty()) {
                int compare = value.compareTo(new BigDecimal(limits.minimum()));
                if (compare < 0 || compare == 0 && limits.exclusiveMinimum())
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00319__ENUM_CONST_LITERAL_VIOLATES_MINIMUM_AT, String.valueOf(path)));
            }
            if (!limits.maximum().isEmpty()) {
                int compare = value.compareTo(new BigDecimal(limits.maximum()));
                if (compare > 0 || compare == 0 && limits.exclusiveMaximum())
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00320__ENUM_CONST_LITERAL_VIOLATES_MAXIMUM_AT, String.valueOf(path)));
            }
            if (!limits.multipleOf().isEmpty() &&
                    value.remainder(new BigDecimal(limits.multipleOf())).signum() != 0)
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00299__ENUM_CONST_LITERAL_VIOLATES_MULTIPLEOF_AT, String.valueOf(path)));
        }
    }

    /** Intersect all inline scalar allOf facets without dropping any member.
     * Only a supported, typed scalar intersection can be reduced to one
     * canonical SCALAR; non-scalar branches remain explicit failures.
     *
     * @param schema source schema with an inline allOf array
     * @param path source pointer used for precise diagnostics
     * @return effective scalar restrictions from every inline branch
     * @throws IllegalArgumentException if types or limits contradict
     * @throws UnsupportedOperationException if the intersection is not representable
     */
    private static AIcDefsCanonicalResolutionTerminalTypeNode jsonInlineScalarAllOf(
            Map<String, Object> schema, String path) {
        List<?> parts = list(schema.get("allOf"));
        if (parts.isEmpty()) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00193__ALLOF_REQUIRES_A_NONEMPTY_ARRAY_AT, String.valueOf(path)));
        var outer = new java.util.LinkedHashMap<>(schema);
        outer.remove("allOf");
        var sources = new ArrayList<Map<String, Object>>();
        sources.add(outer);
        for (Object part : parts) {
            if (!(part instanceof Map<?, ?>))
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00235__INLINE_NON_SCALAR_ALLOF_REQUIRES_CANONICAL_INTERSECTION_AT, String.valueOf(path)));
            sources.add(map(part, path));
        }
        var allowed = java.util.Set.of("type", "minLength", "maxLength", "pattern", "format",
                "minimum", "maximum", "exclusiveMinimum", "exclusiveMaximum", "multipleOf", "title", "description");
        var declaredTypes = new ArrayList<String>();
        for (var part : sources) {
            if (!allowed.containsAll(part.keySet()))
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00235__INLINE_NON_SCALAR_ALLOF_REQUIRES_CANONICAL_INTERSECTION_AT, String.valueOf(path)));
            if (part.containsKey("type")) {
                Object raw = part.get("type");
                if (raw instanceof List<?> types && types.size() == 2 && types.contains("null"))
                    raw = types.stream().filter(value -> !"null".equals(value)).findFirst().orElse(null);
                if (!(raw instanceof String candidate) ||
                        !List.of("string", "number", "integer", "boolean", "null").contains(candidate))
                    throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00235__INLINE_NON_SCALAR_ALLOF_REQUIRES_CANONICAL_INTERSECTION_AT, String.valueOf(path)));
                declaredTypes.add(candidate);
            }
        }
        if (declaredTypes.isEmpty())
            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00194__UNTYPED_INLINE_ALLOF_CANNOT_BE_REPRESENTED_AS_A_SCALAR, String.valueOf(path)));
        String type = declaredTypes.contains("integer") &&
                declaredTypes.stream().allMatch(t -> t.equals("integer") || t.equals("number"))
                ? "integer" : declaredTypes.get(0);
        for (String current : declaredTypes) {
            if (!current.equals(type) && !(type.equals("integer") && current.equals("number")))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00195__UNSATISFIABLE_SCALAR_ALLOF_TYPES_AT, String.valueOf(path)));
        }
        if (sources.stream().anyMatch(part -> part.containsKey("format")) &&
                !List.of("string", "number", "integer").contains(type))
            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00200__FORMAT_ON_AN_UNTYPED_OR_NON_SCALAR_SCHEMA_AT, String.valueOf(path)));
        AIngResolutionTerminalTypeNodeKind_1 kind = "string".equals(type) && sources.stream().anyMatch(part -> Set.of("uri", "uri-reference").contains(string(part.get("format"), ""))) ? AIngResolutionTerminalTypeNodeKind_1.URI : resolutionTerminalTypeNodeKind(type);
        AIcDefsCanonicalResolutionTerminalTypeNode merged = null;
        for (var part : sources) {
            if (part.containsKey("format") && !(part.get("format") instanceof String))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00236__FORMAT_MUST_BE_A_STRING_AT, String.valueOf(path)));
            AIcDefsCanonicalResolutionTerminalTypeNode current = scalarFacets(part, kind, string(part.get("format"), ""), path);
            if (merged == null) merged = current;
            else {
                if (!merged.format().isEmpty() && !current.format().isEmpty()
                        && !merged.format().equals(current.format()))
                    throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00287__MULTIPLE_DIFFERENT_ALLOF_FORMATS_NEED_CONJUNCTIVE_VALIDATION_AT, String.valueOf(path)));
                merged = intersectScalarFacets(merged, current, path);
            }
        }
        return merged;
    }

    /**
     * Project a metadata-only conjunct around one local object definition.
     * The wire schema stays unchanged; other intersections still fail closed.
     * @param aSource original document schema
     * @return schema view used only for the canonical object projection
     */
    private Map<String, Object> documentMetadataAllOfProjection(Map<String, Object> aSource) {
        var locAllowed = java.util.Set.of("$schema", "$id", "$defs", "$comment", "$anchor",
                "title", "description", "x-algites-schema-id", "x-algites-schema-version", "x-algites-schema-source-location",
                "x-algites-defscodegen-root-type-name", "unevaluatedProperties", "allOf");
        if (!locAllowed.containsAll(aSource.keySet())
                || !(aSource.get("allOf") instanceof List<?> locParts) || locParts.size() != 2) {
            return aSource;
        }
        var locReserved = new java.util.HashSet<String>();
        for (String locRole : List.of("data_source_schema_url", "data_source_schema_identifier",
                "data_source_schema_version")) {
            String locName = naming.schemaMetadata().get(locRole);
            if (locName != null && !locName.isEmpty()) locReserved.add(locName);
        }
        for (int locIndex = 0; locIndex < 2; locIndex++) {
            if (!(locParts.get(locIndex) instanceof Map<?, ?> locMetadata)
                    || !locMetadata.keySet().equals(java.util.Set.of("type", "properties"))
                    || !"object".equals(locMetadata.get("type"))
                    || !(locMetadata.get("properties") instanceof Map<?, ?> locProperties)
                    || locProperties.isEmpty() || !locReserved.containsAll(locProperties.keySet())
                    || !(locParts.get(1 - locIndex) instanceof Map<?, ?> locReference)
                    || !locReference.keySet().equals(java.util.Set.of("$ref"))
                    || !(locReference.get("$ref") instanceof String locRef)
                    || !locRef.startsWith("#/$defs/")) continue;
            String locName = locRef.substring("#/$defs/".length());
            if (locName.contains("/") || !(aSource.get("$defs") instanceof Map<?, ?> locDefinitions)
                    || !(locDefinitions.get(locName.replace("~1", "/").replace("~0", "~"))
                         instanceof Map<?, ?> locTarget)
                    || !"object".equals(locTarget.get("type"))) continue;
            var locProjection = new java.util.LinkedHashMap<String, Object>(aSource);
            locProjection.put("type", "object");
            locProjection.put("properties", locProperties);
            locProjection.put("allOf", List.of(locReference));
            return locProjection;
        }
        return aSource;
    }

    /** Creates a required embedded member from an allOf reference. */
    private AIcDefsCanonicalElement jsonEmbeddedReference(Map<String, Object> aBranch,
            String aOwner, String aPointer, AIngSourceInputKind_1 aKind, String aResource) {
        String locName = (String) aBranch.get("x-algites-defscodegen-embedded-with-semantic-field-name");
        String locReference = (String) aBranch.get("$ref");
        if (locReference.startsWith("#/")) {
            Object locTarget = jsonDocuments.getOrDefault(aResource, Map.of());
            for (String locPart : locReference.substring(2).split("/")) {
                locTarget = locTarget instanceof Map<?, ?> locObject
                        ? locObject.get(locPart.replace("~1", "/").replace("~0", "~")) : null;
            }
            if (!(locTarget instanceof Map<?, ?> locObject) || !("object".equals(locObject.get("type"))
                    || locObject.containsKey("properties") || locObject.containsKey("allOf"))) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00747__INVALID_EMBEDDED_REFERENCE, aPointer));
            }
        }
        var locNode = jsonNode(aBranch, aOwner, aPointer, aKind, aResource);
        if (!(locNode instanceof AIcDefsCanonicalType locType)
                || locType.resolutionState() != AIngResolutionState_1.REFERENCE) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00747__INVALID_EMBEDDED_REFERENCE, aPointer));
        }
        return new AIcDefsCanonicalElement(locName, locNode, List.of(),
                binding(aKind, aResource, aPointer, "embedded_group"),
                1, 1, "", null, "", "", false, AIngElementKind_1.EMBEDDED);
    }

    /** Projects a local named object directly into a CHOICE variant. */
    private AIcDefsCanonicalElement jsonEmbeddedVariant(Map<String, Object> aBranch,
            String aOwner, String aPointer, AIngSourceInputKind_1 aKind, String aResource, int aIndex) {
        String locRef = (String) aBranch.get("$ref");
        var locMatch = java.util.regex.Pattern.compile("#/(\\$defs|definitions)/([^/]+)").matcher(locRef);
        Object locTarget = null;
        if (locMatch.matches() && jsonDocuments.getOrDefault(aResource, Map.of()).get(locMatch.group(1)) instanceof Map<?, ?> locDefinitions) {
            locTarget = locDefinitions.get(locMatch.group(2).replace("~1", "/").replace("~0", "~"));
        }
        if (!(locTarget instanceof Map<?, ?> locDefinition) || !"object".equals(locDefinition.get("type"))
                || !java.util.Collections.disjoint(locDefinition.keySet(), Set.of("$ref", "$id", "allOf",
                        "x-algites-defscodegen-extends", "x-algites-defscodegen-choice"))) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00748__EMBEDDED_CHOICE_REQUIRES_LOCAL_SEQUENCE, aPointer));
        }
        var locPayload = jsonNode(map(locDefinition, aPointer), aOwner, aPointer, aKind, aResource);
        if (!(locPayload instanceof AIcDefsCanonicalElementList locSequence)
                || locSequence.composition() != AIngComposition_1.SEQUENCE) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00748__EMBEDDED_CHOICE_REQUIRES_LOCAL_SEQUENCE, aPointer));
        }
        List<AIiDefsCanonicalStructure> locFields = new ArrayList<>();
        for (var locMember : locSequence.children()) {
            if (locMember instanceof AIcDefsCanonicalElement locField) {
                locFields.add(new AIcDefsCanonicalElement(locField.name(), locField.structure(), locField.keyDefinitions(),
                        binding(aKind, aResource, locRef + "/properties/" + locField.name().replace("~", "~0").replace("/", "~1"), "properties"),
                        locField.minItemCount(), locField.maxItemCount(), locField.description(), locField.xmlWire(),
                        locField.defaultKind(), locField.defaultValue(), locField.isEmptyAllowed(), locField.elementKind(), locField.isNullAllowed()));
            } else locFields.add(locMember);
        }
        String locName = (String) aBranch.get("x-algites-defscodegen-embedded-with-semantic-field-name");
        var locVariant = synthetic(aOwner, locName, aPointer, "synthetic_choice_variant_type",
                new AIcDefsCanonicalElementList(locSequence.composition(), locFields,
                        locSequence.minItemCount(), locSequence.maxItemCount(), locSequence.minProperties(), locSequence.maxProperties()),
                aKind, aResource, aIndex);
        return new AIcDefsCanonicalElement(locName, locVariant, List.of(),
                binding(aKind, aResource, aPointer, "embedded_group"),
                0, 1, "", null, "", "", false, AIngElementKind_1.EMBEDDED);
    }

    /** Projects sibling alternatives into optional, wire-transparent CHOICE fields. */
    private List<AIiDefsCanonicalStructure> jsonEmbeddedChoices(Map<String, Object> aGroups,
            List<AIiDefsCanonicalStructure> aMembers, Map<String, Object> aProperties,
            List<?> aRequired, String aType, String aOwner, String aPath,
            AIngSourceInputKind_1 aKind, String aResource, List<?> aBranches) {
        String locError = "Invalid x-algites-defscodegen-choice at " + aPath + ": ";
        if (!"object".equals(aType) || aGroups.isEmpty()) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00196__EMBEDDED_GROUPS_REQUIRE_AN_EXPLICIT_OBJECT_AND_NONEMPTY_MAPPING, String.valueOf(locError)));
        }
        var locFields = new java.util.LinkedHashMap<String, AIcDefsCanonicalElement>();
        for (var locMember : aMembers) {
            if (locMember instanceof AIcDefsCanonicalElement locField) locFields.put(locField.name(), locField);
        }
        var locReferences = new java.util.LinkedHashMap<String, Integer>();
        for (int locIndex = 0; locIndex < aBranches.size(); locIndex++) {
            if (aBranches.get(locIndex) instanceof Map<?, ?> locBranch && locBranch.containsKey("x-algites-defscodegen-embedded-with-semantic-field-name")) {
                String locName = (String) locBranch.get("x-algites-defscodegen-embedded-with-semantic-field-name");
                if (aProperties.containsKey(locName) || locFields.containsKey(locName)
                        || locReferences.putIfAbsent(locName, locIndex) != null) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00747__INVALID_EMBEDDED_REFERENCE, aPath));
                }
            }
        }
        var locClaimed = new java.util.HashMap<String, String>();
        var locEmbedded = new java.util.LinkedHashMap<String, AIcDefsCanonicalElement>();
        for (var locEntry : aGroups.entrySet()) {
            String locGroup = locEntry.getKey();
            if (!locGroup.matches("[A-Za-z_][A-Za-z0-9_]*") || aProperties.containsKey(locGroup)
                    || locFields.containsKey(locGroup) || locReferences.containsKey(locGroup)) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00237__INVALID_OR_CONFLICTING_EMBEDDED_GROUP_NAME, String.valueOf(locError), String.valueOf(locGroup)));
            }
            int locMinimum = 0;
            Object locAlternativeDeclaration = locEntry.getValue();
            if (locAlternativeDeclaration instanceof Map<?, ?> locGroupDefinition) {
                if (!locGroupDefinition.keySet().equals(java.util.Set.of("Alternatives", "MinOccurs"))
                        || !(locGroupDefinition.get("MinOccurs") instanceof Integer locBound)
                        || (locBound != 0 && locBound != 1))
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00288__EMBEDDED_GROUP_REQUIRES_ALTERNATIVES_AND_MINOCCURS_OR, String.valueOf(locError), String.valueOf(locGroup)));
                locMinimum = locBound;
                locAlternativeDeclaration = locGroupDefinition.get("Alternatives");
            }
            if (!(locAlternativeDeclaration instanceof List<?> locAlternatives) || locAlternatives.size() < 2
                    || locAlternatives.stream().anyMatch(locName -> !(locName instanceof String))
                    || new java.util.HashSet<>(locAlternatives).size() != locAlternatives.size()) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00238__GROUP_REQUIRES_AT_LEAST_TWO_DISTINCT_PROPERTY_NAMES, String.valueOf(locError), String.valueOf(locGroup)));
            }
            String locGroupPath = aPath + "/x-algites-defscodegen-choice/" + locGroup;
            String locGroupOwner = locGroup; // The group has an explicit semantic name.
            List<AIiDefsCanonicalStructure> locVariants = new ArrayList<>();
            int locIndex = 0;
            for (Object locAlternative : locAlternatives) {
                String locName = (String) locAlternative;
                if (locReferences.containsKey(locName) && !locClaimed.containsKey(locName)) {
                    int locBranchIndex = locReferences.get(locName);
                    String locPointer = aPath + "/oneOf/" + locBranchIndex;
                    locVariants.add(jsonEmbeddedVariant(map(aBranches.get(locBranchIndex), locPointer),
                            locGroupOwner, locPointer, aKind, aResource, locIndex++));
                    locClaimed.put(locName, locGroup);
                    continue;
                }
                if (!locFields.containsKey(locName) || !aProperties.containsKey(locName)
                        || aRequired.contains(locName) || locClaimed.containsKey(locName)) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00289__UNKNOWN_REQUIRED_UNSUPPORTED_OR_OVERLAPPING_ALTERNATIVE, String.valueOf(locError), String.valueOf(locName)));
                }
                var locField = locFields.get(locName);
                if (!locField.defaultKind().isEmpty()) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00290__DEFAULT_ON_AN_ALTERNATIVE_IS_AMBIGUOUS, String.valueOf(locError), String.valueOf(locName)));
                }
                locClaimed.put(locName, locGroup);
                String locPointer = aPath + "/properties/" + locName.replace("~", "~0").replace("/", "~1");
                var locPayload = new AIcDefsCanonicalElement(locName, locField.structure(), locField.keyDefinitions(),
                        locField.sourceBindings(), 1, 1, locField.description(), locField.xmlWire(),
                        locField.defaultKind(), locField.defaultValue(), locField.isEmptyAllowed(), locField.elementKind(), locField.isNullAllowed());
                var locVariant = synthetic(locGroupOwner, locName, locPointer, "synthetic_choice_variant_type",
                        new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE, List.of(locPayload)),
                        aKind, aResource, locIndex++,
                        locField.structure() instanceof AIcDefsCanonicalType locType
                                && locType.origin() == AIngDefinitionOrigin_1.SYNTHETIC ? null
                                : jsonSyntheticName(map(aProperties.get(locName), locPointer), SYNTHETIC_TYPE_NAME, null, locPointer));
                locVariants.add(new AIcDefsCanonicalElement(locName, locVariant, locField.keyDefinitions(),
                        locField.sourceBindings(), 0, 1, locField.description(), locField.xmlWire(),
                        locField.defaultKind(), locField.defaultValue(), locField.isEmptyAllowed(), locField.elementKind(), locField.isNullAllowed()));
            }
            var locChoice = new AIcDefsCanonicalType(aResource + locGroupPath + "#embedded_group",
                    locGroup, AIngDefinitionOrigin_1.NATIVE_DECLARATION, List.of(aOwner, "embedded_group", locGroup),
                    List.of(), new AIcDefsCanonicalElementList(AIngComposition_1.CHOICE, locVariants),
                    AIngResolutionState_1.RESOLVED, binding(aKind, aResource, locGroupPath, "embedded_group"),
                    "", schemaVersion(aResource), "");
            locEmbedded.put(locGroup, new AIcDefsCanonicalElement(locGroup, locChoice, List.of(),
                    binding(aKind, aResource, locGroupPath, "embedded_group"),
                    locMinimum, 1, "", null, "", "", false, AIngElementKind_1.EMBEDDED));
        }
        List<AIiDefsCanonicalStructure> locResult = new ArrayList<>();
        var locEmitted = new java.util.HashSet<String>();
        for (var locMember : aMembers) {
            String locGroup = locMember instanceof AIcDefsCanonicalElement locField
                    ? locClaimed.get(locField.name()) : null;
            if (locGroup == null) locResult.add(locMember);
            else if (locEmitted.add(locGroup)) locResult.add(locEmbedded.get(locGroup));
        }
        if (!locClaimed.keySet().containsAll(locReferences.keySet())) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00747__INVALID_EMBEDDED_REFERENCE, aPath));
        }
        locEmbedded.forEach((aName, aField) -> { if (!locEmitted.contains(aName)) locResult.add(aField); });
        return locResult;
    }

    private static final Set<String> VARIANT_METADATA = Set.of(
            "x-algites-synthetic-data-field-name", "x-algites-synthetic-data-type-name",
            "type", "title", "description", "$comment", "examples", "default",
            "$schema", "$id", "$anchor", "$defs", "definitions", "deprecated", "x-algites-schema-id",
            "x-algites-schema-version", "x-algites-schema-source-location", "oneOf", "anyOf", "allOf", "not",
            "if", "then", "else", "contains", "unevaluatedItems", "unevaluatedProperties",
            "dependentSchemas", "propertyNames", "dependencies", "contentEncoding",
            "contentMediaType", "contentSchema", "dependentRequired", "minContains",
            "maxContains", "readOnly", "writeOnly");
    private static final Set<String> VARIANT_FACETS = Set.of(
            "minLength", "maxLength", "pattern", "format", "minimum", "maximum",
            "exclusiveMinimum", "exclusiveMaximum", "multipleOf", "minItems",
            "maxItems", "uniqueItems", "minProperties", "maxProperties");

    private static boolean variantKeys(Map<String, Object> aSchema, Set<String> aExtra) {
        return aSchema.keySet().stream().allMatch(aKey -> VARIANT_METADATA.contains(aKey)
                || VARIANT_FACETS.contains(aKey) || aExtra.contains(aKey));
    }

    private static AIngResolutionTerminalTypeNodeKind_1 jsonVariantUnion(Map<String, Object> aSchema) {
        if (!(aSchema.get("type") instanceof List<?> locTypes)
                || locTypes.stream().anyMatch(aType -> !(aType instanceof String))
                || !variantKeys(aSchema, Set.of())) return null;
        if (locTypes.containsAll(List.of("string", "number", "boolean", "null", "object", "array"))
                && List.of("string", "number", "integer", "boolean", "null", "object", "array").containsAll(locTypes))
            return AIngResolutionTerminalTypeNodeKind_1.VARIANT_VALUE;
        var locKinds = new java.util.HashSet<>(locTypes);
        locKinds.remove("null");
        if (locKinds.size() >= 2 && Set.of("string", "number", "integer", "boolean").containsAll(locKinds)
                && !locKinds.equals(Set.of("integer", "number")))
            return AIngResolutionTerminalTypeNodeKind_1.VARIANT_SCALAR;
        return null;
    }

    private static boolean jsonOpenObject(Map<String, Object> aSchema) {
        Object locType = aSchema.get("type");
        Object locAdditional = aSchema.getOrDefault("additionalProperties", true);
        return ("object".equals(locType) || List.of("object").equals(locType) || List.of("object", "null").equals(locType)
                || List.of("null", "object").equals(locType))
                && Map.of().equals(aSchema.getOrDefault("properties", Map.of()))
                && List.of().equals(aSchema.getOrDefault("required", List.of()))
                && !jsonBusinessParent(aSchema)
                && variantKeys(aSchema, Set.of("properties", "required", "additionalProperties",
                        "x-algites-defscodegen-variant-schema-binding"))
                && (Boolean.TRUE.equals(locAdditional) || locAdditional instanceof Map<?, ?> locMap
                    && Set.of("title", "description", "examples", "default", "$comment", SYNTHETIC_FIELD_NAME, SYNTHETIC_TYPE_NAME).containsAll(locMap.keySet()));
    }

    private static void warnVariantFacets(Map<String, Object> aSchema, String aResource, String aPath) {
        for (String locKeyword : new java.util.TreeSet<>(VARIANT_FACETS)) {
            if (aSchema.containsKey(locKeyword))
                if (eu.algites.lib.diagnostic.AInDiagnosticSeverity.WARNING.isLogEnabled())
                    System.getLogger(AIcDefsCodegenCanonicalSchemaFrontend.class.getName()).log(System.Logger.Level.WARNING,
                        AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Warning.W00003__VALIDATION_ONLY_JSON_SCHEMA_KEYWORD_IS_NOT_ENFORCED_BY,
                                locKeyword, aResource, aPath));
        }
    }

    private AIiDefsCanonicalStructure jsonNode(Map<String, Object> schema, String owner,
            String path, AIngSourceInputKind_1 kind, String resource) {
        jsonSyntheticName(schema, SYNTHETIC_FIELD_NAME, null, path);
        jsonSyntheticName(schema, SYNTHETIC_TYPE_NAME, null, path);
        if (jsonBusinessParent(schema)) {
            Object locType = schema.get("type");
            if (locType != null && !"object".equals(locType)
                    && !(locType instanceof List<?> locTypes && locTypes.size() == 2 && locTypes.containsAll(List.of("object","null")))
                    || Boolean.TRUE.equals(schema.get("x-algites-defscodegen-choice"))
                    || schema.containsKey("enum") || schema.containsKey("const"))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00239__BUSINESS_PARENT_REQUIRES_A_NOMINAL_DATAOBJECT_INTERFACE_AT, String.valueOf(resource), String.valueOf(path)));
        }
        // JSON Schema alternatives are validation-only, not structural CHOICE.
        // The explicit Algites choice marker is handled in the object branch.
        for (String assertion : List.of("oneOf", "anyOf")) {
            if (schema.containsKey(assertion)) {
                Object raw = schema.get(assertion);
                if (!(raw instanceof List<?> branches) || branches.isEmpty() ||
                        branches.stream().anyMatch(v -> !(v instanceof Map<?, ?> || v instanceof Boolean))) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00291__INVALID_AT, String.valueOf(assertion), String.valueOf(path)));
                }
                if ("oneOf".equals(assertion) && isEnumDocumentationOneOf(schema, branches)) continue;
                if (eu.algites.lib.diagnostic.AInDiagnosticSeverity.WARNING.isLogEnabled())
                    System.getLogger(AIcDefsCodegenCanonicalSchemaFrontend.class.getName())
                        .log(System.Logger.Level.WARNING, AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Warning.W00006__VALIDATION_ONLY_JSON_SCHEMA_IS_NOT_ENFORCED_BY_GENERATED, String.valueOf(assertion), String.valueOf(resource), String.valueOf(path)));
            }
        }
        for (String keyword : List.of("oneOf", "anyOf")) {
            if (schema.get(keyword) instanceof List<?> variants &&
                    java.util.Set.of(keyword, "title", "description", "default", "$comment", SYNTHETIC_FIELD_NAME, SYNTHETIC_TYPE_NAME).containsAll(schema.keySet())) {
                List<Object> nonnull = new ArrayList<>();
                for (Object branch : variants) {
                    boolean nullOnly = branch instanceof Map<?,?> m && m.size() == 1 &&
                            ("null".equals(m.get("type")) || m.containsKey("const") && m.get("const") == null);
                    if (!nullOnly) nonnull.add(branch);
                }
                if (nonnull.size() == 1 && nonnull.size() != variants.size() && nonnull.get(0) instanceof Map<?,?>)
                    return jsonNode(map(nonnull.get(0), path), owner, path, kind, resource);
            }
        }
        if (schema.containsKey("x-algites-defscodegen-key")) {
            if ("array".equals(schema.get("type"))) {
                return jsonKeyedArray(schema, owner, path, kind, resource);
            }
            return jsonIndexedMap(schema, owner, path, kind, resource);
        }
        for (String keyword : List.of("not", "if", "then", "else", "contains",
                "unevaluatedItems", "unevaluatedProperties", "dependentSchemas", "propertyNames",
                "dependencies", "contentEncoding", "contentMediaType", "contentSchema",
                "dependentRequired", "minContains", "maxContains", "readOnly", "writeOnly")) {
            if (schema.containsKey(keyword)) {
                if (eu.algites.lib.diagnostic.AInDiagnosticSeverity.WARNING.isLogEnabled())
                    System.getLogger(AIcDefsCodegenCanonicalSchemaFrontend.class.getName())
                        .log(System.Logger.Level.WARNING, AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Warning.W00003__VALIDATION_ONLY_JSON_SCHEMA_KEYWORD_IS_NOT_ENFORCED_BY, String.valueOf(keyword), String.valueOf(resource), String.valueOf(path)));
            }
        }
        for (String keyword : List.of("patternProperties", "$dynamicRef", "$recursiveRef", "additionalItems")) {
            if (schema.containsKey(keyword)) {
                String locMessage = AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00539__UNSUPPORTED_STRUCTURAL_SCHEMA_KEYWORD_AT, keyword, path);
                if (!ignoreUnsupportedSchemaKeywords) throw new UnsupportedOperationException(locMessage);
                if (eu.algites.lib.diagnostic.AInDiagnosticSeverity.WARNING.isLogEnabled())
                    System.getLogger(getClass().getName()).log(System.Logger.Level.WARNING,
                        AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Warning.W00015__UNSUPPORTED_SCHEMA_KEYWORD_IGNORED, keyword, path, resource));
            }
        }
        boolean conditionalAllOf = schema.get("allOf") instanceof List<?> parts &&
                !parts.isEmpty() && parts.stream().allMatch(part -> part instanceof Map<?, ?> map &&
                        !map.isEmpty() && java.util.Set.of("if", "then", "else", "contains", "minContains", "maxContains", "not", "anyOf", "oneOf").containsAll(map.keySet()));
        var locVariant = jsonVariantUnion(schema);
        if ((locVariant != null || jsonOpenObject(schema)) && schema.get("allOf") instanceof List<?> locParts
                && !locParts.isEmpty() && locParts.stream().allMatch(aPart -> aPart instanceof Boolean
                    || aPart instanceof Map<?, ?> locMap && !locMap.containsKey("$ref")))
            conditionalAllOf = true;
        if (conditionalAllOf) {
            if (java.util.Collections.disjoint(schema.keySet(), java.util.Set.of(
                    "type", "properties", "items", "prefixItems", "additionalProperties", "$ref", "enum", "const"))) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00240__MISSING_STRUCTURAL_SCHEMA_DECLARATION_AT_HINT_DECLARE_TYPE_AND, String.valueOf(resource), String.valueOf(path)));
            }
            if (eu.algites.lib.diagnostic.AInDiagnosticSeverity.WARNING.isLogEnabled())
                System.getLogger(AIcDefsCodegenCanonicalSchemaFrontend.class.getName())
                    .log(System.Logger.Level.WARNING,
                            AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Warning.W00004__VALIDATION_ONLY_ALLOF_ASSERTIONS_ARE_NOT_ENFORCED_BY_GENERATED, String.valueOf(resource), String.valueOf(path)));
        } else {
            for (Object part : list(schema.get("allOf"))) {
                if (!(part instanceof Map<?, ?> mapping) || !(mapping.get("$ref") instanceof String)) {
                    return jsonInlineScalarAllOf(schema, path);
                }
            }
        }
        if (schema.get("$ref") instanceof String reference) {
            var constrained = new java.util.TreeSet<String>();
            for (String keyword : List.of("minLength", "maxLength", "pattern", "format",
                    "minimum", "maximum", "exclusiveMinimum", "exclusiveMaximum", "multipleOf",
                    "minItems", "maxItems", "uniqueItems", "minProperties", "maxProperties",
                    "const", "enum", "properties", "items", "additionalProperties", "required")) {
                if (schema.containsKey(keyword)) constrained.add(keyword);
            }
            if (!constrained.isEmpty()) throw new UnsupportedOperationException(
                    AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00241__REF_SIBLING_CONSTRAINTS_NEED_CANONICAL_INTERSECTION_AT, String.valueOf(path), String.valueOf(constrained)));
            String locAbsolute;
            try {
                locAbsolute = java.net.URI.create(jsonBaseUris.getOrDefault(resource, resource)).resolve(reference).toString();
            } catch (IllegalArgumentException locInvalidUri) {
                locAbsolute = reference;
            }
            var locScalar = externalScalarSchemas.get(locAbsolute);
            if (locScalar != null) {
                if (!isPlainScalarSchema(locScalar)) throw new IllegalArgumentException(
                        AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00292__INVALID_EXTERNAL_SCALAR_ALIAS_AT, String.valueOf(path), String.valueOf(reference)));
                return jsonNode(locScalar, owner, path, kind, resource);
            }
            return new AIcDefsCanonicalType(reference, reference.substring(reference.lastIndexOf('/') + 1),
                    AIngDefinitionOrigin_1.NATIVE_DECLARATION, List.of(owner, reference), List.of(), null,
                    AIngResolutionState_1.REFERENCE, binding(kind, resource, path, "$ref"));
        }
        Object rawType = schema.get("type");
        String type;
        if (rawType instanceof List<?> types) {
            if (types.containsAll(List.of("integer", "number"))
                    && List.of("integer", "number", "null").containsAll(types)) {
                type = "number";
            } else if (types.size() == 2 && types.contains("null") &&
                    types.stream().allMatch(value -> value instanceof String)) {
                type = (String) (types.get(0).equals("null") ? types.get(1) : types.get(0));
            } else if (locVariant != null && (!schema.containsKey("allOf") || conditionalAllOf)) {
                warnVariantFacets(schema, resource, path);
                return new AIcDefsCanonicalResolutionTerminalTypeNode(locVariant, "");
            } else if (types.size() == 1 && types.get(0) instanceof String singular) {
                type = singular;
            } else {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00293__JSON_SCHEMA_INCOMPATIBLE_TYPE_UNIONS_ARE_NOT_STRUCTURALLY_REPRESENTABLE, String.valueOf(path)));
            }
        } else if (rawType instanceof String text) {
            type = text;
        } else if (rawType == null) {
            type = "";
        } else {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00540__INVALID_JSON_SCHEMA_TYPE_AT, String.valueOf(path), String.valueOf(rawType)));
        }
        if (!type.isEmpty() && !List.of("object", "array", "string", "integer", "number", "boolean", "null")
                .contains(type)) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00199__UNKNOWN_JSON_SCHEMA_TYPE_AT, String.valueOf(path), String.valueOf(type)));
        }
        if (jsonOpenObject(schema) && (!schema.containsKey("allOf") || conditionalAllOf)) {
            warnVariantFacets(schema, resource, path);
            return new AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1.VARIANT_OBJECT, variantBindingFormat(schema.get("x-algites-defscodegen-variant-schema-binding"), resource + path));
        }
        /* Reject incompatible conditional facets before object/array/choice
         * branches can silently discard them. Missing JSON type is not itself
         * a type assertion, so inferring a type would also change semantics. */
        for (var family : List.of(
                Map.entry("string", List.of("minLength", "maxLength", "pattern")),
                Map.entry("number", List.of("minimum", "maximum", "exclusiveMinimum",
                        "exclusiveMaximum", "multipleOf")),
                Map.entry("array", List.of("minItems", "maxItems", "uniqueItems")),
                Map.entry("object", List.of("minProperties", "maxProperties")))) {
            boolean applicable = switch (family.getKey()) {
                case "string" -> "string".equals(type);
                case "number" -> "integer".equals(type) || "number".equals(type);
                case "array" -> "array".equals(type) || type.isEmpty() &&
                        (schema.containsKey("items") || schema.containsKey("prefixItems"));
                default -> "object".equals(type) || type.isEmpty() &&
                        (schema.containsKey("properties") || schema.containsKey("additionalProperties"));
            };
            if (!applicable) for (String keyword : family.getValue()) {
                if (schema.containsKey(keyword)) throw new UnsupportedOperationException(
                        AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00242__CONDITIONAL_CONSTRAINTS_REQUIRE_AN_EXPLICIT_COMPATIBLE_TYPE_AT, String.valueOf(family.getKey()), String.valueOf(path), String.valueOf(keyword)));
            }
        }
        if (schema.containsKey("format") && !List.of("string", "number", "integer").contains(type))
            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00200__FORMAT_ON_AN_UNTYPED_OR_NON_SCALAR_SCHEMA_AT, String.valueOf(path)));
        /* A scalar `const` is a singleton ENUM in the seven-kind canonical
         * model. Preserve the fixed wire value for later type emission;
         * reject conjunctions that cannot be projected without losing rules. */
        if (schema.containsKey("const")) {
            // A scalar const already implies any restriction satisfied by its
            // only member. Validate scalar facets before reducing to ENUM.
            for (String keyword : List.of("format", "minItems", "maxItems", "uniqueItems",
                    "minProperties", "maxProperties")) {
                if (schema.containsKey(keyword) && !(keyword.equals("format") && Set.of("uri", "uri-reference").contains(string(schema.get("format"), "")))) throw new UnsupportedOperationException(
                        AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00243__SCALAR_CONST_WITH_ADDITIONAL_CONSTRAINTS_NEEDS_CANONICAL_INTERSECTION_AT, String.valueOf(path), String.valueOf(keyword)));
            }
            Object value = schema.get("const");
            if (value instanceof Map<?, ?> || value instanceof List<?>) {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00244__STRUCTURED_JSON_SCHEMA_CONST_NEEDS_A_STRUCTURED_VALUE_CONSTRAINT, String.valueOf(path)));
            }
            if (schema.containsKey("$ref") || schema.containsKey("oneOf")
                    || schema.containsKey("anyOf") || schema.containsKey("allOf")) {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00245__COMBINED_CONST_REFERENCE_COMPOSITION_CONSTRAINTS_NEED_CANONICAL_INTERSECTION_AT, String.valueOf(path)));
            }
            var actual = inferScalar(value);
            var base = resolutionTerminalTypeNodeKind(type);
            if (base == AIngResolutionTerminalTypeNodeKind_1.UNKNOWN) base = actual;
            if (base != actual && !(base == AIngResolutionTerminalTypeNodeKind_1.NUMBER
                    && actual == AIngResolutionTerminalTypeNodeKind_1.INTEGER)) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00246__JSON_SCHEMA_CONST_CONFLICTS_WITH_DECLARED_TYPE_AT, String.valueOf(path)));
            }
            if (schema.containsKey("enum")) {
                boolean memberFound = false;
                for (Object member : list(schema.get("enum"))) {
                    if (sameJsonScalar(member, value)) {
                        memberFound = true;
                        break;
                    }
                }
                if (!memberFound) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00294__JSON_SCHEMA_CONST_IS_NOT_ALLOWED_BY_ENUM_AT, String.valueOf(path)));
                }
            }
            if (base == AIngResolutionTerminalTypeNodeKind_1.NUMBER && actual == AIngResolutionTerminalTypeNodeKind_1.INTEGER)
                base = AIngResolutionTerminalTypeNodeKind_1.INTEGER;
            if (base == AIngResolutionTerminalTypeNodeKind_1.STRING && Set.of("uri", "uri-reference").contains(string(schema.get("format"), ""))) base = AIngResolutionTerminalTypeNodeKind_1.URI;
            validateEnumFacets(schema, base, value, path, false);
            if (base == AIngResolutionTerminalTypeNodeKind_1.NULL)
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00247__NULL_CONST_NEEDS_A_NULLABLE_LITERAL_REPRESENTATION_AT, String.valueOf(path)));
            if (base == AIngResolutionTerminalTypeNodeKind_1.NUMBER)
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00248__NON_INTEGER_NUMERIC_CONST_NEEDS_EXACT_DECIMAL_ENUM_EMISSION, String.valueOf(path)));
            return new AIcDefsCanonicalEnum(base,
                    List.of(new AIcDefsCanonicalEnumValue(String.valueOf(value), "")));
        }
        if (schema.get("items") instanceof Boolean) {
            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00201__BOOLEAN_ITEMS_CONSTRAINTS_ARE_NOT_YET_CANONICALIZED_AT, String.valueOf(path)));
        }
        if (schema.containsKey("enum")) {
            if (schema.containsKey("format") && !Set.of("uri", "uri-reference").contains(string(schema.get("format"), ""))) throw new UnsupportedOperationException(
                    AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00249__ENUM_FORMAT_ASSERTIONS_REQUIRE_FORMAT_AWARE_VALIDATION_AT, String.valueOf(path)));
            var raw = list(schema.get("enum"));
            if (raw.isEmpty()) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00541__EMPTY_ENUM_AT, String.valueOf(path)));
            if ("object".equals(type) || "array".equals(type)) {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00251__STRUCTURED_ENUM_VALUES_CANNOT_BE_CANONICALIZED_AT, String.valueOf(path)));
            }
            raw = raw.stream().filter(Objects::nonNull).toList();
            if (raw.isEmpty()) throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00252__NULL_ONLY_ENUM_HAS_NO_NON_NULL_STORAGE_TYPE, String.valueOf(path)));
            var base = resolutionTerminalTypeNodeKind(type);
            if (base == AIngResolutionTerminalTypeNodeKind_1.UNKNOWN) base = inferScalar(raw.get(0));
            for (var item : raw) {
                var actual = inferScalar(item);
                if (actual != base && !(base == AIngResolutionTerminalTypeNodeKind_1.NUMBER
                        && actual == AIngResolutionTerminalTypeNodeKind_1.INTEGER)) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00295__MIXED_OR_INCOMPATIBLE_ENUM_RESOLUTION_TERMINAL_TYPE_NODE_KINDS_AT_VERSUS, String.valueOf(path), String.valueOf(base), String.valueOf(actual)));
                }
                validateEnumFacets(schema, base == AIngResolutionTerminalTypeNodeKind_1.STRING && Set.of("uri", "uri-reference").contains(string(schema.get("format"), "")) ? AIngResolutionTerminalTypeNodeKind_1.URI : base, item, path, false);
            }
            List<AIcDefsCanonicalEnumValue> values = new ArrayList<>();
            for (var item : raw) {
                String locDescription = "";
                for (Object locBranch : list(schema.get("oneOf"))) {
                    if (locBranch instanceof Map<?, ?> locAnnotation && locAnnotation.containsKey("const")
                            && sameJsonScalar(item, locAnnotation.get("const"))) {
                        if (locAnnotation.get("description") instanceof String locText) locDescription = locText;
                        break;
                    }
                }
                values.add(new AIcDefsCanonicalEnumValue(String.valueOf(item), "", locDescription));
            }
            if (base == AIngResolutionTerminalTypeNodeKind_1.STRING && Set.of("uri", "uri-reference").contains(string(schema.get("format"), ""))) base = AIngResolutionTerminalTypeNodeKind_1.URI;
            return new AIcDefsCanonicalEnum(base, values);
        }
        if ("object".equals(type) || schema.containsKey("properties") || schema.containsKey("additionalProperties")
                || (type.isEmpty() && list(schema.get("allOf")).stream().anyMatch(aPart ->
                        aPart instanceof Map<?, ?> locPart && locPart.containsKey("x-algites-defscodegen-embedded-with-semantic-field-name")))) {
            if (schema.containsKey("patternProperties")) {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00542__PATTERNPROPERTIES_INTENTIONALLY_DEFERRED));
            }
            List<AIiDefsCanonicalStructure> members = new ArrayList<>();
            Map<String, Object> properties = schema.containsKey("properties")
                    ? map(schema.get("properties"), path + "/properties") : Map.of();
            List<?> required = list(schema.get("required"));
            if (required.stream().anyMatch(item -> !(item instanceof String))
                    || new java.util.HashSet<>(required).size() != required.size()) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00255__EXPECTED_UNIQUE_STRING_REQUIRED_PROPERTY_NAMES_AT, String.valueOf(path)));
            }
            if (!properties.keySet().containsAll(required)) {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00256__REQUIRED_PROPERTIES_WITHOUT_DEFINITIONS_CANNOT_BE_REPRESENTED_AT, String.valueOf(path)));
            }
            /* Configured serialized-document schema metadata is not a
             * DataObject property. Match its actual naming-convention values,
             * never a hard-coded "$schema" field. */
            var reserved = new java.util.HashSet<String>();
            for (String role : List.of("data_source_schema_url",
                    "data_source_schema_identifier", "data_source_schema_version")) {
                String configured = naming.schemaMetadata().get(role);
                if (configured != null && !configured.isEmpty()) reserved.add(configured);
            }
            for (var entry : properties.entrySet()) {
                String name = entry.getKey();
                if (reserved.contains(name)) continue;
                String pointer = path + "/properties/" + name.replace("~", "~0").replace("/", "~1");
                var node = jsonNode(map(entry.getValue(), pointer), owner, pointer, kind, resource);
                if (node instanceof AIcDefsCanonicalCollectionNode indexed && !indexed.keyDefinitions().isEmpty()) {
                    List<AIcDefsCanonicalKeyDefinition> keys = new ArrayList<>();
                    for (var key : indexed.keyDefinitions()) {
                        keys.add(new AIcDefsCanonicalKeyDefinition(key.identifier(), name,
                                key.sourcePointer(), key.fields(), key.required()));
                    }
                    node = new AIcDefsCanonicalCollectionNode(name, indexed.item(),
                            indexed.minItemCount(), indexed.maxItemCount(), keys, indexed.xmlWire(), indexed.uniqueItems());
                }
                if (!Boolean.TRUE.equals(schema.get("x-algites-defscodegen-choice")) &&
                        (node instanceof AIcDefsCanonicalElementList || node instanceof AIcDefsCanonicalEnum)) {
                    /* Inline enums have their own cross-dialect naming role;
                     * inline object properties keep their existing role. */
                    String role = anonymousTypeRole(node, false);
                    node = synthetic(owner, name, pointer, role, node, kind, resource, null,
                            jsonSyntheticName(map(entry.getValue(), pointer), SYNTHETIC_TYPE_NAME, null, pointer));
                    if (jsonBusinessParent(map(entry.getValue(), pointer))) ((AIcDefsCanonicalType)node).setInheritNongeneratedBusinessParentInterface(true);
                }
                Map<String, Object> property = map(entry.getValue(), pointer);
                String defaultKind = "";
                String defaultValue = "";
                if (property.containsKey("default")) {
                    Object value = property.get("default");
                    if (value instanceof List<?> locItems
                            && (node instanceof AIcDefsCanonicalCollectionNode || node instanceof AIcDefsCanonicalType)
                            && ("array".equals(property.get("type")) || property.containsKey("$ref"))
                            && locItems.stream().allMatch(
                            aItem -> aItem instanceof String || aItem instanceof Number || aItem instanceof Boolean)) {
                        try {
                            defaultValue = new ObjectMapper().writeValueAsString(locItems.stream().map(String::valueOf).toList());
                        } catch (JsonProcessingException aError) {
                            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00543__CANNOT_ENCODE_DEFAULT_AT, String.valueOf(pointer)), aError);
                        }
                    } else if (value == null || value instanceof String || value instanceof Number || value instanceof Boolean) {
                        defaultValue = value == null ? "null" : String.valueOf(value);
                    } else {
                        throw new UnsupportedOperationException(
                                AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00544__STRUCTURED_JSON_YAML_DEFAULTS_REQUIRE_TYPED_METADATA_AT, String.valueOf(pointer)));
                    }
                    defaultKind = "DECLARATION_ONLY";
                }
                members.add(new AIcDefsCanonicalElement(name, node, List.of(),
                        binding(kind, resource, pointer, "properties"),
                        required.contains(name) ? 1 : 0, 1,
                        string(property.get("description"), ""), null,
                        defaultKind, defaultValue, false, AIngElementKind_1.REFERENCED, allowsNull(property, resource)));
            }
            Object additional = schema.get("additionalProperties");
            boolean unrestricted = Boolean.TRUE.equals(additional)
                    || additional instanceof Map<?, ?> meta &&
                    java.util.Set.of("title", "description", "examples", "default", "$comment", SYNTHETIC_FIELD_NAME, SYNTHETIC_TYPE_NAME)
                            .containsAll(meta.keySet());
            if (unrestricted) {
                if (eu.algites.lib.diagnostic.AInDiagnosticSeverity.WARNING.isLogEnabled())
                    System.getLogger(AIcDefsCodegenCanonicalSchemaFrontend.class.getName())
                        .log(System.Logger.Level.WARNING,
                                AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Warning.W00011__WARNING_DEFS_UNTYPED_ADDITIONAL_PROPERTIES_AT_ADDITIONALPROPERTIES_UNCONSTRAINED_ADDITIONALPROPERTIES, String.valueOf(resource), String.valueOf(path)));
            }
            if (additional instanceof Map<?, ?> raw && !unrestricted) {
                String pointer = path + "/additionalProperties";
                AIiDefsCanonicalStructure value = jsonNode(map(raw, pointer), owner, pointer, kind, resource);
                if (value instanceof AIcDefsCanonicalResolutionTerminalTypeNode scalar &&
                        scalar.resolutionTerminalTypeNodeKind() == AIngResolutionTerminalTypeNodeKind_1.UNKNOWN) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00395__UNKNOWN_TYPE_CANNOT_BE_EMITTED_AS_A_PUBLIC, resource + pointer, "Java/Python"));
                } else {
                    if (value instanceof AIcDefsCanonicalElementList || value instanceof AIcDefsCanonicalEnum) {
                        value = synthetic(owner, "additionalProperties", pointer,
                                "synthetic_map_value_type", value, kind, resource, null,
                                jsonSyntheticName(raw, SYNTHETIC_TYPE_NAME, null, pointer));
                        if (jsonBusinessParent(map(schema.get("additionalProperties"), pointer)))
                            ((AIcDefsCanonicalType)value).setInheritNongeneratedBusinessParentInterface(true);
                    }
                    var integrated = new AIcDefsCanonicalMap(
                            jsonSyntheticName(raw, SYNTHETIC_FIELD_NAME, "additionalProperties", pointer),
                            AIngMapKind_1.INTEGRATED_PROPERTY_MAP,
                            new AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1.STRING, ""), value,
                            binding(kind, resource, pointer, "additionalProperties"));
                    members.add(integrated);
                }
            }
            int minProperties = nonnegativeFacet(schema, "minProperties", path);
            int maxProperties = nonnegativeFacet(schema, "maxProperties", path);
            if (maxProperties >= 0 && minProperties > maxProperties)
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00257__MINPROPERTIES_EXCEEDS_MAXPROPERTIES_AT, String.valueOf(path)));
            var locMemberNames = new java.util.HashSet<String>();
            for (var locMember : members) {
                if (locMember instanceof AIcDefsCanonicalElement locField) locMemberNames.add(locField.name());
                else if (locMember instanceof AIcDefsCanonicalCollectionNode locCollection) locMemberNames.add(locCollection.name());
                else if (locMember instanceof AIcDefsCanonicalMap locMap) locMemberNames.add(locMap.name());
            }
            var locConjuncts = list(schema.get("allOf"));
            for (int locIndex = 0; locIndex < locConjuncts.size(); locIndex++) {
                if (locConjuncts.get(locIndex) instanceof Map<?, ?> locBranch && locBranch.containsKey("x-algites-defscodegen-embedded-with-semantic-field-name")) {
                    String locPointer = path + "/allOf/" + locIndex;
                    var locField = jsonEmbeddedReference(map(locBranch, locPointer), owner, locPointer, kind, resource);
                    if (!locMemberNames.add(locField.name())) {
                        throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00747__INVALID_EMBEDDED_REFERENCE, path));
                    }
                    members.add(locField);
                }
            }
            Object locChoiceMarker = schema.get("x-algites-defscodegen-choice");
            boolean explicitChoice = Boolean.TRUE.equals(locChoiceMarker);
            if (locChoiceMarker instanceof Map<?, ?> locGroups) {
                members = jsonEmbeddedChoices(map(locGroups, path), members, properties,
                        required, type, owner, path, kind, resource, list(schema.get("oneOf")));
            } else if (schema.containsKey("x-algites-defscodegen-choice")) {
                if (!Boolean.TRUE.equals(schema.get("x-algites-defscodegen-choice")) ||
                        !"object".equals(type) || properties.size() < 2 || !required.isEmpty() ||
                        minProperties != 1 || maxProperties != 1 ||
                        !Boolean.FALSE.equals(schema.get("additionalProperties"))) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00545__INVALID_X_ALGITES_DEFSCODEGEN_CHOICE_AT_REQUIRES_OBJECT_VARIANTS, String.valueOf(path)));
                }
                List<AIiDefsCanonicalStructure> variants = new ArrayList<>();
                int index = 0;
                for (var member : members) {
                    if (!(member instanceof AIcDefsCanonicalElement field)) {
                        throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00546__INVALID_CHOICE_MEMBER_AT, String.valueOf(path)));
                    }
                    String pointer = path + "/properties/" + field.name().replace("~", "~0").replace("/", "~1");
                    // Named $defs choice matches XSD named complexType/choice.
                    // Inline alternatives retain the established record payload
                    // contract. Neither creates an extra JSON/YAML wire level.
                    boolean namedChoice = path.startsWith("#/$defs/")
                            && path.indexOf('/', "#/$defs/".length()) < 0 || path.endsWith("/items");
                    AIiDefsCanonicalStructure branch = field.structure();
                    if (namedChoice || field.isNullAllowed() || (branch instanceof AIcDefsCanonicalType ref
                            && ref.resolutionState() == AIngResolutionState_1.REFERENCE)) {
                        branch = new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE,
                                List.of(new AIcDefsCanonicalElement(field.name(), branch, field.keyDefinitions(),
                                        field.sourceBindings(), 1, 1, field.description(), field.xmlWire(),
                                        field.defaultKind(), field.defaultValue(), field.isEmptyAllowed(),
                                        field.elementKind(), field.isNullAllowed())));
                    }
                    var variant = synthetic(owner, field.name(), pointer,
                            "synthetic_choice_variant_type", branch, kind, resource, index++,
                            jsonSyntheticName(map(properties.get(field.name()), pointer), SYNTHETIC_TYPE_NAME, null, pointer));
                    variants.add(new AIcDefsCanonicalElement(field.name(), variant, field.keyDefinitions(),
                            field.sourceBindings(), field.minItemCount(), field.maxItemCount(),
                            field.description(), field.xmlWire(), field.defaultKind(),
                            field.defaultValue(), field.isEmptyAllowed(), field.elementKind(), field.isNullAllowed()));
                }
                members = variants;
            }
            return new AIcDefsCanonicalElementList(
                    explicitChoice ? AIngComposition_1.CHOICE : AIngComposition_1.SEQUENCE,
                    members, 1, 1, minProperties, maxProperties);
        }
        if (schema.containsKey("x-algites-defscodegen-choice")) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00202__INVALID_X_ALGITES_DEFSCODEGEN_CHOICE_AT_CHOICE_MUST_BE, String.valueOf(path)));
        }
        if ("array".equals(type) || schema.containsKey("prefixItems") || schema.containsKey("items")) {
            int minItems = optionalBound(schema.get("minItems"), 0, path);
            int maxItems = optionalBound(schema.get("maxItems"), -1, path);
            Object uniqueValue = schema.getOrDefault("uniqueItems", Boolean.FALSE);
            if (!(uniqueValue instanceof Boolean))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00258__UNIQUEITEMS_MUST_BE_BOOLEAN_AT, String.valueOf(path)));
            boolean uniqueItems = (Boolean) uniqueValue;
            AIcDefsCodegenOccurrences.check(minItems, maxItems);
            if (schema.containsKey("prefixItems") && (schema.containsKey("minItems") || schema.containsKey("maxItems") || uniqueItems)) {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00261__TUPLE_MINITEMS_MAXITEMS_CONSTRAINTS_REQUIRE_A_TUPLE_LENGTH_MODEL, String.valueOf(path)));
            }
            List<AIiDefsCanonicalStructure> items = new ArrayList<>();
            int i = 0;
            for (var item : list(schema.get("prefixItems"))) {
                String pointer = path + "/prefixItems/" + i;
                var node = jsonNode(map(item, pointer), owner, pointer, kind, resource);
                var synthetic = synthetic(owner, "item", pointer, "synthetic_positional_item_type",
                        node, kind, resource, i,
                        jsonSyntheticName(map(item, pointer), SYNTHETIC_TYPE_NAME, null, pointer));
                if (jsonBusinessParent(map(item, pointer))) synthetic.setInheritNongeneratedBusinessParentInterface(true);
                String getter = naming.render("positional_item_synthetic_getter", "item",
                        AIiNameComponentValue.singleValues(Map.of("position", Integer.toString(naming.positionalNumber(i)))));
                items.add(new AIcDefsCanonicalElement(
                        jsonSyntheticName(map(item, pointer), SYNTHETIC_FIELD_NAME, getter, pointer), synthetic, List.of(),
                        binding(kind, resource, pointer, "prefixItems")));
                i++;
            }
            if (schema.get("items") instanceof Map<?, ?> rest) {
                String pointer = path + "/items";
                String locMember = "#".equals(path) ? owner
                        : path.substring(path.lastIndexOf('/') + 1).replace("~1", "/").replace("~0", "~");
                boolean locChoice = Boolean.TRUE.equals(rest.get("x-algites-defscodegen-choice"));
                String locExplicitType = jsonSyntheticName(rest, SYNTHETIC_TYPE_NAME, null, pointer);
                String locItemTypeName = locExplicitType == null ? locMember : locExplicitType;
                String locItemsName = jsonSyntheticName(rest, SYNTHETIC_FIELD_NAME, "items", pointer);
                var node = jsonNode(map(rest, pointer), locChoice ? locItemTypeName : owner, pointer, kind, resource);
                if (locChoice) {
                    if (uniqueItems) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00315__REPEATED_CHOICE_IS_AN_ORDERED_LIST_AT, String.valueOf(path)));
                    node = new AIcDefsCanonicalType(resource + pointer + "#embedded_group", locItemTypeName,
                            AIngDefinitionOrigin_1.NATIVE_DECLARATION, List.of(owner, "embedded_group", locItemTypeName), List.of(),
                            new AIcDefsCanonicalElementList(AIngComposition_1.CHOICE,
                                    ((AIcDefsCanonicalElementList) node).children()),
                            AIngResolutionState_1.RESOLVED, binding(kind, resource, pointer, "embedded_group"),
                            "", schemaVersion(resource), "");
                } else if (node instanceof AIcDefsCanonicalElementList || node instanceof AIcDefsCanonicalEnum) {
                    node = synthetic(owner, locMember, pointer, anonymousTypeRole(node, true), node, kind, resource, null, locExplicitType);
                    if (jsonBusinessParent(rest)) ((AIcDefsCanonicalType)node).setInheritNongeneratedBusinessParentInterface(true);
                }
                var listNode = new AIcDefsCanonicalCollectionNode(locItemsName, node, minItems, maxItems, List.of(), null, uniqueItems);
                if (items.isEmpty()) return listNode;
                items.add(new AIcDefsCanonicalElement(locItemsName, listNode, List.of(), binding(kind, resource, pointer, "items"),
                        minItems > 0 ? 1 : 0, 1, "", null));
            }
            if (items.isEmpty()) {
                /* A bare array is unconstrained, not an empty fixed-length tuple. */
                return new AIcDefsCanonicalCollectionNode("items", new AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1.UNKNOWN, ""), minItems, maxItems, List.of(), null, uniqueItems);
            }
            if (!schema.containsKey("items")) {
                /* prefixItems by itself still permits additional unconstrained entries. */
                items.add(new AIcDefsCanonicalElement("items",
                        new AIcDefsCanonicalCollectionNode("items", new AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1.UNKNOWN, "")),
                        List.of(), Map.of(), 0, 1, "", null));
            }
            return new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE, items);
        }
        if (schema.containsKey("required")) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00203__REQUIRED_IS_VALID_ONLY_FOR_OBJECT_SCHEMAS_AT, String.valueOf(path)));
        if (schema.containsKey("minItems") || schema.containsKey("maxItems") || schema.containsKey("uniqueItems"))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00547__MINITEMS_MAXITEMS_REQUIRE_AN_ARRAY_SCHEMA_AT, String.valueOf(path)));
        if (schema.containsKey("minProperties") || schema.containsKey("maxProperties"))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00548__OBJECT_CONSTRAINTS_REQUIRE_OBJECT_SCHEMA_AT, String.valueOf(path)));
        if (type.isEmpty() && schema.get("allOf") instanceof List<?> parts && !parts.isEmpty()
                && parts.stream().allMatch(part->part instanceof Map<?,?> m && m.containsKey("$ref"))
                && parts.stream().anyMatch(part->objectReference(((Map<?,?>)part).get("$ref"),resource,new java.util.HashSet<>())))
            return new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE,List.of());
        return scalarFacets(schema, "string".equals(type) && Set.of("uri", "uri-reference").contains(string(schema.get("format"), "")) ? AIngResolutionTerminalTypeNodeKind_1.URI : resolutionTerminalTypeNodeKind(type), string(schema.get("format"), ""), path);
    }

    private boolean objectReference(Object raw, String resource, java.util.Set<String> active) {
        if (!(raw instanceof String ref) || !ref.startsWith("#/$defs/") || !active.add(ref)) return false;
        var root=jsonDocuments.get(resource);
        if(root==null || !(root.get("$defs") instanceof Map<?,?> defs)) return false;
        Object target=defs.get(ref.substring("#/$defs/".length()).replace("~1","/").replace("~0","~"));
        if(!(target instanceof Map<?,?> m))return false;
        if("object".equals(m.get("type")) || m.containsKey("properties"))return true;
        return m.get("allOf") instanceof List<?> parts && parts.stream().anyMatch(
                part->part instanceof Map<?,?> p && objectReference(p.get("$ref"),resource,active));
    }

    /**
     * Parses a JSON Schema array bound and rejects fractional or boolean values.
     * @param raw raw JSON integer, or null
     * @param fallback default bound
     * @param path source pointer for diagnostics
     * @return a canonical bound value
     */
    private static int optionalBound(Object raw, int fallback, String path) {
        if (raw == null) return fallback;
        if (!(raw instanceof Number number) || !(raw instanceof Byte || raw instanceof Short
                || raw instanceof Integer || raw instanceof Long) || number.longValue() > Integer.MAX_VALUE
                || number.longValue() < 0) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00549__INVALID_MINITEMS_MAXITEMS_BOUND_AT, String.valueOf(path), String.valueOf(raw)));
        }
        return number.intValue();
    }

    /**
     * Parses XSD occurrence bounds without losing explicit optional/unbounded cases.
     * @param text XML attribute value, or empty if missing
     * @param fallback specification default value
     * @param upper whether an unbounded maximum is allowed
     * @param path source pointer for diagnostics
     * @return canonical numeric bound
     */
    private static int xmlOccurs(String text, int fallback, boolean upper, String path) {
        if (text == null || text.isEmpty()) return fallback;
        if (upper && "unbounded".equals(text)) return -1;
        try {
            int result = Integer.parseInt(text);
            if (result < 0) throw new NumberFormatException();
            return result;
        } catch (NumberFormatException invalid) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00550__INVALID_XSD_OCCURRENCE_AT, String.valueOf(path), String.valueOf(text)), invalid);
        }
    }

    private static String anonymousTypeRole(AIiDefsCanonicalStructure aStructure, boolean aCollectionItem) {
        if (aCollectionItem) return "synthetic_collection_item_type";
        return aStructure instanceof AIcDefsCanonicalEnum
                ? "synthetic_inline_enum_type" : "synthetic_property_type";
    }

    private static final String SYNTHETIC_FIELD_NAME = "x-algites-synthetic-data-field-name";
    private static final String SYNTHETIC_TYPE_NAME = "x-algites-synthetic-data-type-name";
    private static final String COMMON_DEFS_VOCABULARY =
            "https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/lib/common/defs/vocabulary_1.xmlmetadef.xsd";

    /** Read a source-format synthetic name without changing the declared wire name. */
    private static String jsonSyntheticName(Map<?, ?> aSchema, String aKeyword, String aFallback, String aPath) {
        if (!aSchema.containsKey(aKeyword)) return aFallback;
        if (!(aSchema.get(aKeyword) instanceof String locName) || locName.isBlank())
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                    AIsDefsCodegenDiagnosticIds.Error.E00291__INVALID_AT, aKeyword, aPath));
        return locName;
    }

    /** Read only annotations directly attached to the anonymous XSD construct. */
    private static String xmlSyntheticName(Element aElement, String aKeyword, String aFallback, String aPath) {
        if (aElement == null) return aFallback;
        var locMarkers = elements(aElement).stream().filter(aNode -> is(aNode, "annotation"))
                .flatMap(aNode -> elements(aNode).stream()).filter(aNode -> is(aNode, "appinfo"))
                .flatMap(aNode -> allChildElements(aNode).stream())
                .filter(aNode -> COMMON_DEFS_VOCABULARY.equals(aNode.getNamespaceURI())
                        && aKeyword.equals(aNode.getLocalName())).toList();
        if (locMarkers.isEmpty()) return aFallback;
        var locMarker = locMarkers.get(0);
        String locName = locMarker.getTextContent();
        if (locMarkers.size() != 1 || locName.isBlank() || !allChildElements(locMarker).isEmpty()
                || java.util.stream.IntStream.range(0, locMarker.getAttributes().getLength()).anyMatch(
                    aIndex -> !"http://www.w3.org/2000/xmlns/".equals(
                            locMarker.getAttributes().item(aIndex).getNamespaceURI())))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                    AIsDefsCodegenDiagnosticIds.Error.E00291__INVALID_AT, aKeyword, aPath));
        return locName;
    }

    private AIcDefsCanonicalType synthetic(String owner, String name, String pointer, String role,
            AIiDefsCanonicalStructure node, AIngSourceInputKind_1 kind,
            String resource, Integer index) {
        return synthetic(owner, name, pointer, role, node, kind, resource, index, null);
    }

    /** An explicit data type name replaces the automatic synthetic naming composition. */
    private AIcDefsCanonicalType synthetic(String aOwner, String aName, String aPointer, String aRole,
            AIiDefsCanonicalStructure aNode, AIngSourceInputKind_1 aKind,
            String aResource, Integer aIndex, String aExplicitName) {
        List<String> locSegments = new ArrayList<>(List.of(aOwner, aRole,
                aExplicitName == null ? aName : aExplicitName));
        if (aIndex != null) locSegments.add(aIndex.toString());
        var locType = new AIcDefsCanonicalType(aResource + aPointer + "#synthetic:" + aRole,
                aExplicitName == null ? naming.syntheticTypeName(aRole, aOwner, aName, aIndex) : aExplicitName,
                AIngDefinitionOrigin_1.SYNTHETIC, locSegments, List.of(), aNode, AIngResolutionState_1.RESOLVED,
                binding(aKind, aResource, aPointer, aRole), "", schemaVersion(aResource), "");
        locType.setExplicitSyntheticName(aExplicitName != null);
        return locType;
    }

    /** Translate XSD default/fixed facets without materializing defaults in raw storage.
     * @param element XML declaration, local attribute or element
     * @param value canonical value structure
     * @param attribute whether the declaration is an XML attribute
     * @param path diagnostics path
     * @return the default kind, lexical value and empty permission
     * @throws IllegalArgumentException when default and fixed are both declared
     * @throws UnsupportedOperationException for unsupported complex typed defaults
     */
    private static XmlDefault xmlDefault(Element element, AIiDefsCanonicalStructure value,
            boolean attribute, String path) {
        if (element.hasAttribute("default") && element.hasAttribute("fixed")) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00551__XSD_DEFAULT_AND_FIXED_ARE_MUTUALLY_EXCLUSIVE_AT, String.valueOf(path)));
        }
        boolean stringType = value instanceof AIcDefsCanonicalResolutionTerminalTypeNode scalar
                && scalar.resolutionTerminalTypeNodeKind() == AIngResolutionTerminalTypeNodeKind_1.STRING;
        boolean hasFixed = element.hasAttribute("fixed");
        boolean hasDefault = element.hasAttribute("default");
        if ((hasFixed || hasDefault) && !(value instanceof AIcDefsCanonicalResolutionTerminalTypeNode
                || value instanceof AIcDefsCanonicalType || value instanceof AIcDefsCanonicalEnum)) {
            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00552__STRUCTURED_XML_DEFAULT_FIXED_UNSUPPORTED_AT, String.valueOf(path)));
        }
        return new XmlDefault(hasFixed ? "CONSTRAINT_DEFAULT"
                : hasDefault ? attribute ? "IF_FIELD_VALUE_NOT_PRESENT" : "IF_FIELD_VALUE_EMPTY" : "",
                hasFixed ? element.getAttribute("fixed")
                        : hasDefault ? element.getAttribute("default") : "", stringType);
    }

    /** Parsed XSD declaration default metadata: kind, lexical literal and empty permission.
     * @param kind default kind or empty
     * @param lexical lexical value, possibly empty
     * @param emptyAllowed true for string scalars
     */
    private record XmlDefault(String kind, String lexical, boolean emptyAllowed) { }

    /**
     * Find a named group whose only particle is a repeated reference to one
     * reusable named item group. The outer group supplies the semantic field
     * name; it is not a wire element or an independently allocated object.
     * @param declaration global xs:group to inspect
     * @return repeated group reference, or null when this is an ordinary group
     */
    private static Element xmlNamedListGroup(Element declaration) {
        var particles = elements(declaration).stream().filter(child -> !is(child, "annotation")).toList();
        if (particles.size() != 1 || !is(particles.get(0), "sequence")) return null;
        var members = elements(particles.get(0)).stream().filter(child -> !is(child, "annotation")).toList();
        if (members.size() != 1 || !is(members.get(0), "group")
                || !members.get(0).hasAttribute("ref")
                || !members.get(0).hasAttribute("maxOccurs")
                || "1".equals(members.get(0).getAttribute("maxOccurs"))) return null;
        return members.get(0);
    }

    /**
     * Resolve an xs:group reference in the dedicated group QName namespace.
     * @param element group reference declaration
     * @param path source location for diagnostics
     * @return expanded QName registered by this schema
     */
    private String xmlGroupIdentity(Element element, String path) {
        String qname = element.getAttribute("ref");
        int colon = qname.indexOf(':');
        String prefix = colon < 0 ? null : qname.substring(0, colon);
        String name = colon < 0 ? qname : qname.substring(colon + 1);
        String namespace = element.lookupNamespaceURI(prefix);
        if (colon >= 0 && namespace == null) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00553__UNDECLARED_GROUP_QNAME_PREFIX_AT, String.valueOf(prefix), String.valueOf(path)));
        }
        String identity = namespace == null || namespace.isEmpty()
                ? name : "{" + namespace + "}" + name;
        if (!localXsdGroups.containsKey(identity)) {
            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00554__UNRESOLVED_OR_IMPORTED_XS_GROUP_REF_AT, String.valueOf(qname), String.valueOf(path)));
        }
        return identity;
    }

    /**
     * Convert a named group reference into either a no-wrapper embedded TYPE
     * or a named COLLECTION of another reusable TYPE. No XML QName is synthesized.
     * @param group reference particle
     * @param owner canonical containing type name
     * @param path source location
     * @param resource source artifact
     * @return resolved canonical group particle
     */
    private AIiDefsCanonicalStructure xmlGroupReference(Element group, String owner,
            String path, String resource) {
        String identity = xmlGroupIdentity(group, resource + path);
        Element definition = localXsdGroups.get(identity);
        String label = definition.getAttribute("name");
        int minimum = xmlOccurs(group.getAttribute("minOccurs"), 1, false, path);
        int maximum = xmlOccurs(group.getAttribute("maxOccurs"), 1, true, path);
        Element inner = xmlNamedListGroup(definition);
        if (inner != null) {
            if (maximum != 1) throw new UnsupportedOperationException(
                    AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00555__REPEATED_OUTER_NAMED_LIST_GROUP_IS_AMBIGUOUS_AT, String.valueOf(resource), String.valueOf(path)));
            String innerIdentity = xmlGroupIdentity(inner, resource + path);
            if (identity.equals(innerIdentity) || xmlNamedListGroup(localXsdGroups.get(innerIdentity)) != null) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00556__CYCLIC_NESTED_NAMED_LIST_GROUP_AT, String.valueOf(label), String.valueOf(resource), String.valueOf(path)));
            }
            var item = new AIcDefsCanonicalType(innerIdentity,
                    localXsdGroups.get(innerIdentity).getAttribute("name"), AIngDefinitionOrigin_1.NATIVE_DECLARATION,
                    List.of(owner, label), List.of(), null, AIngResolutionState_1.REFERENCE,
                    binding(AIngSourceInputKind_1.XMLDEFS, resource, path, "xs:group/@ref"));
            int innerMin = xmlOccurs(inner.getAttribute("minOccurs"), 1, false, path);
            int innerMax = xmlOccurs(inner.getAttribute("maxOccurs"), 1, true, path);
            return xmlCollectionMember(label, item, minimum == 0 ? 0 : innerMin, innerMax, resource, path,
                    "embedded_group", null, xmlDescription(group), false);
        }
        var item = new AIcDefsCanonicalType(identity, label, AIngDefinitionOrigin_1.NATIVE_DECLARATION,
                List.of(owner, label), List.of(), null, AIngResolutionState_1.REFERENCE,
                binding(AIngSourceInputKind_1.XMLDEFS, resource, path, "xs:group/@ref"));
        if (maximum != 1) {
            return xmlCollectionMember(label, item, minimum, maximum, resource, path,
                    "embedded_group", null, xmlDescription(group), false);
        }
        return new AIcDefsCanonicalElement(label, item, List.of(),
                binding(AIngSourceInputKind_1.XMLDEFS, resource, path, "embedded_group"),
                minimum, maximum, "", null, "", "", false, AIngElementKind_1.EMBEDDED);
    }

    /** Represent a repeated particle as a field without introducing an XML wrapper. */
    private AIcDefsCanonicalElement xmlCollectionMember(String aName, AIiDefsCanonicalStructure aItem,
            int aMinimum, int aMaximum, String aResource, String aPath, String aRepresentation,
            AIcDefsCanonicalXmlWireName aWire, String aDescription, boolean aUnique) {
        var locCollection = new AIcDefsCanonicalCollectionNode("items", aItem, aMinimum, aMaximum,
                List.of(), null, aUnique);
        return new AIcDefsCanonicalElement(aName, locCollection, List.of(),
                binding(AIngSourceInputKind_1.XMLDEFS, aResource, aPath, aRepresentation),
                aMinimum > 0 ? 1 : 0, 1, aDescription, aWire, "", "", false,
                "embedded_group".equals(aRepresentation) ? AIngElementKind_1.EMBEDDED : AIngElementKind_1.REFERENCED, false);
    }

    /** Preserve independent occurrence bounds on a use of one nominal CHOICE. */
    private AIiDefsCanonicalStructure xmlChoiceUse(AIcDefsCanonicalElementList group,
            String owner, String name, String path, String resource, int index, Element aSource) {
        String locFieldName = xmlSyntheticName(aSource, SYNTHETIC_FIELD_NAME, name, path);
        String locTypeName = xmlSyntheticName(aSource, SYNTHETIC_TYPE_NAME, name, path);
        List<AIiDefsCanonicalStructure> variants = new ArrayList<>();
        int position = 0;
        var locSources = aSource == null ? List.<Element>of() : elements(aSource).stream()
                .filter(aChild -> List.of("element", "sequence", "all", "choice", "any", "group").contains(aChild.getLocalName()))
                .toList();
        for (var child : group.children()) {
            var field = (AIcDefsCanonicalElement) child;
            Element locSource = locSources.size() == group.children().size() ? locSources.get(position) : null;
            String locExplicitVariant = locSource != null && is(locSource, "sequence")
                    ? xmlSyntheticName(locSource, SYNTHETIC_TYPE_NAME, null, path + "/variant/" + position) : null;
            var variant = synthetic(locTypeName, field.name(), path + "/variant/" + position,
                    "synthetic_choice_variant_type", ((AIcDefsCanonicalType) field.structure()).structure(),
                    AIngSourceInputKind_1.XMLDEFS, resource, position++, locExplicitVariant);
            variants.add(new AIcDefsCanonicalElement(field.name(), variant, field.keyDefinitions(),
                    field.sourceBindings(), 0, 1, field.description(), field.xmlWire(),
                    field.defaultKind(), field.defaultValue(), field.isEmptyAllowed(),
                    field.elementKind(), field.isNullAllowed()));
        }
        var choice = new AIcDefsCanonicalType(resource + path + "#embedded_group", locTypeName,
                AIngDefinitionOrigin_1.NATIVE_DECLARATION, List.of(owner, "embedded_group", locTypeName), List.of(),
                new AIcDefsCanonicalElementList(AIngComposition_1.CHOICE, variants),
                AIngResolutionState_1.RESOLVED,
                binding(AIngSourceInputKind_1.XMLDEFS, resource, path, "embedded_group"),
                "", schemaVersion(resource), "");
        if (group.maxItemCount() != 1)
            return xmlCollectionMember(locFieldName, choice, group.minItemCount(), group.maxItemCount(), resource, path,
                    "embedded_group", null, "", false);
        return new AIcDefsCanonicalElement(locFieldName, choice, List.of(),
                binding(AIngSourceInputKind_1.XMLDEFS, resource, path, "embedded_group"),
                group.minItemCount(), 1, "", null, "", "", false, AIngElementKind_1.EMBEDDED);
    }

    private AIiDefsCanonicalStructure xmlNode(Element element, String owner, String path,
            String resource, java.util.Set<String> declared, boolean optionalContext,
            List<String> ignoredWildcards) {
        xmlSyntheticName(element, SYNTHETIC_FIELD_NAME, null, path);
        xmlSyntheticName(element, SYNTHETIC_TYPE_NAME, null, path);
        String tag = element.getLocalName();
        var kind = AIngSourceInputKind_1.XMLDEFS;
        if ("group".equals(tag)) {
            if (element.hasAttribute("ref")) return xmlGroupReference(element, owner, path, resource);
            if (!element.hasAttribute("name")) throw new IllegalArgumentException(
                    AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00557__XS_GROUP_REQUIRES_NAME_OR_REF_AT, String.valueOf(resource), String.valueOf(path)));
            var particles = elements(element).stream().filter(child -> !is(child, "annotation")).toList();
            if (particles.size() != 1 || !List.of("sequence", "all", "choice")
                    .contains(particles.get(0).getLocalName())) {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00558__NAMED_XS_GROUP_REQUIRES_ONE_COMPOSITOR_AT, String.valueOf(resource), String.valueOf(path)));
            }
            return xmlNode(particles.get(0), owner, path + "/group", resource,
                    declared, optionalContext, ignoredWildcards);
        }
        if ("any".equals(tag) || "anyAttribute".equals(tag)) {
            /* An attribute wildcard has no minItemCount and is never a required field.
             * xs:any is mandatory unless its own particle or an enclosing group
             * makes it optional. Neither wildcard becomes a generated field. */
            boolean optional = "anyAttribute".equals(tag) || optionalContext
                    || "0".equals(element.getAttribute("minOccurs"));
            if (!optional) {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00559__REQUIRED_XSD_WILDCARD_XS_CANNOT_BE_REPRESENTED_AS_A, String.valueOf(tag), String.valueOf(resource), String.valueOf(path)));
            }
            String original;
            try {
                var transformer = TransformerFactory.newInstance().newTransformer();
                transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
                StringWriter writer = new StringWriter();
                transformer.transform(new DOMSource(element), new StreamResult(writer));
                original = writer.toString().trim();
            } catch (javax.xml.transform.TransformerException invalid) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00560__UNABLE_TO_RETAIN_XSD_WILDCARD_DECLARATION_AT, String.valueOf(path)), invalid);
            }
            String hint = "anyAttribute".equals(tag)
                    ? "<xs:attribute name=\"Extra\" type=\"xs:string\"/>"
                    : "<xs:element name=\"Extra\" type=\"xs:string\" minOccurs=\"0\"/>";
            String diagnostic = AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Warning.W00013__OPTIONAL_XML_WILDCARD_IGNORED, tag, resource, path, original, hint);
            if (eu.algites.lib.diagnostic.AInDiagnosticSeverity.WARNING.isLogEnabled())
                System.getLogger(AIcDefsCodegenCanonicalSchemaFrontend.class.getName())
                    .log(System.Logger.Level.WARNING, diagnostic);
            ignoredWildcards.add(diagnostic);
            return null;
        }
        if ("simpleType".equals(tag)) {
            Element locUnion = first(element, "union");
            if (locUnion != null) return xmlUnion(locUnion, owner, path, resource, declared, optionalContext, ignoredWildcards);
            Element restriction = first(element, "restriction");
            if (restriction != null) {
                var locInline = first(restriction, "simpleType");
                String baseReference;
                AIiDefsCanonicalStructure locResolved;
                if (locInline != null) {
                    if (restriction.hasAttribute("base") || elements(restriction).stream().filter(aPart -> is(aPart, "simpleType")).count() != 1)
                        throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00304__UNSUPPORTED_XSD_SCALAR_BASE, path + "/base"));
                    baseReference = path + "/base";
                    locResolved = xmlNode(locInline, owner, baseReference, resource, declared, optionalContext, ignoredWildcards);
                } else {
                    baseReference = xmlTypeIdentity(restriction, restriction.getAttribute("base"), declared);
                    locResolved = baseReference.startsWith("@xs:")
                        ? new AIcDefsCanonicalResolutionTerminalTypeNode(resolutionTerminalTypeNodeKindXsd(baseReference.substring(4)),
                                baseReference.substring(4).equals("anyURI") ? "uri-reference" : "")
                        : resolveXmlSimple(baseReference, owner, path + "/base", resource, declared, optionalContext, ignoredWildcards);
                }
                if (locResolved == null)
                    throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00322__XSD_SIMPLETYPE_RESTRICTION_BASE_IS_NOT_A_LOCAL_SCALAR, baseReference));
                if (!(locResolved instanceof AIcDefsCanonicalResolutionTerminalTypeNode inheritedScalar))
                    throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00324__RESTRICTION_OF_AN_XSD_ENUM_BASE_NEEDS_EXPLICIT_ENUM, path));
                var base = inheritedScalar.resolutionTerminalTypeNodeKind();
                if (base == AIngResolutionTerminalTypeNodeKind_1.UNKNOWN || base == AIngResolutionTerminalTypeNodeKind_1.VARIANT_VALUE)
                    throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00304__UNSUPPORTED_XSD_SCALAR_BASE, baseReference));
                if (base == AIngResolutionTerminalTypeNodeKind_1.VARIANT_SCALAR) {
                    if (elements(restriction).stream().anyMatch(aPart -> !is(aPart, "annotation") && !is(aPart, "simpleType")))
                        if (eu.algites.lib.diagnostic.AInDiagnosticSeverity.WARNING.isLogEnabled())
                            System.getLogger(AIcDefsCodegenCanonicalSchemaFrontend.class.getName()).log(System.Logger.Level.WARNING,
                                AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Warning.W00014__VALIDATION_ONLY_XSD_UNION, resource, path));
                    return inheritedScalar;
                }
                List<AIcDefsCanonicalEnumValue> values = new ArrayList<>();
                Map<String, Object> facets = new java.util.LinkedHashMap<>();
                for (var value : elements(restriction)) {
                    String facet = value.getLocalName();
                    if (is(value, "enumeration")) {
                        values.add(new AIcDefsCanonicalEnumValue(value.getAttribute("value"), "", xmlDescription(value)));
                        continue;
                    }
                    if (is(value, "annotation") || is(value, "simpleType")) continue;
                    String literal = value.getAttribute("value");
                    if (!value.hasAttribute("value"))
                        throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00561__MISSING_XML_FACET_VALUE_FOR, String.valueOf(facet)));
                    switch (facet) {
                        case "length" -> {
                            facets.put("minLength", Integer.parseInt(literal));
                            facets.put("maxLength", Integer.parseInt(literal));
                        }
                        case "minLength", "maxLength" -> {
                            if (facets.containsKey(facet)) throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00562__REPEATED_XML_FACET, String.valueOf(facet)));
                            facets.put(facet, Integer.parseInt(literal));
                        }
                        case "pattern" -> {
                            if (facets.containsKey(facet)) throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00563__REPEATED_XML_PATTERN_FACET));
                            facets.put(facet, literal);
                        }
                        case "minInclusive", "maxInclusive", "minExclusive", "maxExclusive" -> {
                            boolean lower = facet.startsWith("min");
                            String bound = lower ? "minimum" : "maximum";
                            if (facets.containsKey(bound)) throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00564__CONFLICTING_XSD_BOUND_FACETS));
                            facets.put(bound, new BigDecimal(literal));
                            if (facet.endsWith("Exclusive"))
                                facets.put(lower ? "exclusiveMinimum" : "exclusiveMaximum", Boolean.TRUE);
                        }
                        default -> {
                            String locMessage = AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00565__UNSUPPORTED_XML_RESTRICTION_FACET, facet);
                            if (!ignoreUnsupportedSchemaKeywords) throw new UnsupportedOperationException(locMessage);
                            if (eu.algites.lib.diagnostic.AInDiagnosticSeverity.WARNING.isLogEnabled())
                                System.getLogger(getClass().getName()).log(System.Logger.Level.WARNING,
                                    AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Warning.W00015__UNSUPPORTED_SCHEMA_KEYWORD_IGNORED, facet, path, resource));
                        }
                    }
                }
                if (!values.isEmpty()) {
                    for (var item : values) validateEnumFacets(
                            facets, base, item.wireValue(), path, true);
                    return new AIcDefsCanonicalEnum(base, values);
                }
                AIcDefsCanonicalResolutionTerminalTypeNode localScalar = scalarFacets(facets, base, "", path);
                return inheritedScalar == null ? localScalar : intersectScalarFacets(inheritedScalar, localScalar, path);
            }
            for (var child : elements(element)) {
                if (!is(child, "annotation")) {
                    throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00278__UNSUPPORTED_XML_SIMPLETYPE_WITHOUT_XS_RESTRICTION_AT, String.valueOf(path)));
                }
            }
            return new AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1.UNKNOWN, "");
        }
        if (List.of("sequence", "all", "choice").contains(tag)) {
            AIngComposition_1 composition = switch (tag) {
                case "all" -> AIngComposition_1.ALL;
                case "choice" -> AIngComposition_1.CHOICE;
                default -> AIngComposition_1.SEQUENCE;
            };
            List<AIiDefsCanonicalStructure> children = new ArrayList<>();
            List<Element> locChildSources = new ArrayList<>();
            int index = 0;
            for (var child : elements(element)) {
                if (List.of("element", "sequence", "all", "choice", "any", "group").contains(child.getLocalName())) {
                    var nested = xmlNode(child, owner, path + "/" + tag + "/" + index,
                            resource, declared, optionalContext
                                    || "0".equals(element.getAttribute("minOccurs")), ignoredWildcards);
                    if (nested instanceof AIcDefsCanonicalElementList group
                            && composition != AIngComposition_1.CHOICE) {
                        String groupName = switch (child.getLocalName()) {
                            case "choice" -> "Choice";
                            case "all" -> "All";
                            default -> "Sequence";
                        };
                        String groupPath = path + "/" + tag + "/" + index;
                        if (group.composition() == AIngComposition_1.CHOICE) {
                            children.add(xmlChoiceUse(group, owner, groupName + (index + 1),
                                    groupPath, resource, index, child));
                            locChildSources.add(child);
                            index++;
                            continue;
                        }
                        var groupType = synthetic(owner, groupName, groupPath,
                                "synthetic_group_type", group, AIngSourceInputKind_1.XMLDEFS,
                                resource, index, xmlSyntheticName(child, SYNTHETIC_TYPE_NAME, null, groupPath));
                        children.add(new AIcDefsCanonicalElement(
                                xmlSyntheticName(child, SYNTHETIC_FIELD_NAME, groupName + (index + 1), groupPath),
                                groupType, List.of(), binding(AIngSourceInputKind_1.XMLDEFS, resource, groupPath, "embedded_group"),
                                group.minItemCount(), group.maxItemCount(), "", null,
                                "", "", false, AIngElementKind_1.EMBEDDED));
                    } else if (nested != null) children.add(nested);
                    if (nested != null) locChildSources.add(child);
                } else if (!is(child, "annotation")) {
                    throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00326__UNSUPPORTED_XML_GROUP_CHILD_AT, String.valueOf(child.getLocalName()), String.valueOf(path)));
                }
                index++;
            }
            int minimum = xmlOccurs(element.getAttribute("minOccurs"), 1, false, path);
            int maximum = xmlOccurs(element.getAttribute("maxOccurs"), 1, true, path);
            if (maximum != -1 && minimum > maximum)
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00279__MINOCCURS_EXCEEDS_MAXOCCURS_AT, String.valueOf(path)));
            if (composition == AIngComposition_1.CHOICE) {
                /* An xs:choice declares storage alternatives, exactly like an
                 * explicit JSON/YAML choice. Keep XML wire metadata inside
                 * each immutable named variant, rather than treating the
                 * alternatives as unrelated scalar properties. */
                List<AIiDefsCanonicalStructure> selected = new ArrayList<>();
                for (int position = 0; position < children.size(); position++) {
                    AIiDefsCanonicalStructure candidate = children.get(position);
                    if (candidate instanceof AIcDefsCanonicalElementList locSequence
                            && locSequence.composition() == AIngComposition_1.SEQUENCE) {
                        if (locSequence.children().isEmpty() || locSequence.minItemCount() != 1 || locSequence.maxItemCount() != 1
                                || locSequence.children().stream().anyMatch(aPart -> !(aPart instanceof AIcDefsCanonicalElement
                                        || aPart instanceof AIcDefsCanonicalCollectionNode))) {
                            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00341__NESTED_XML_CHOICE_SEQUENCE_REQUIRES_FIELDS_AT, resource, path));
                        }
                        String locGroupName = locSequence.children().stream()
                                .map(aPart -> aPart instanceof AIcDefsCanonicalElement locField ? locField.name()
                                        : ((AIcDefsCanonicalCollectionNode) aPart).name())
                                .collect(java.util.stream.Collectors.joining());
                        String locVariantPath = path + "/" + tag + "/" + position;
                        Element locSource = locChildSources.get(position);
                        var locVariant = synthetic(owner, locGroupName, locVariantPath,
                                "synthetic_choice_variant_type", locSequence,
                                AIngSourceInputKind_1.XMLDEFS, resource, position,
                                xmlSyntheticName(locSource, SYNTHETIC_TYPE_NAME, null, locVariantPath));
                        selected.add(new AIcDefsCanonicalElement(
                                xmlSyntheticName(locSource, SYNTHETIC_FIELD_NAME, locGroupName, locVariantPath), locVariant, List.of(),
                                binding(AIngSourceInputKind_1.XMLDEFS, resource, locVariantPath, "embedded_group"),
                                0, 1, "", null, "", "", false, AIngElementKind_1.EMBEDDED));
                        continue;
                    }
                    if (!(candidate instanceof AIcDefsCanonicalElement field)
                            || field.maxItemCount() != 1) {
                        throw new UnsupportedOperationException(
                                AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00327__XML_CHOICE_REQUIRES_SINGLE_VALUED_ELEMENT_ALTERNATIVES_AT, String.valueOf(path)));
                    }
                    String locVariantPath = path + "/" + tag + "/" + position;
                    if (field.elementKind() == AIngElementKind_1.EMBEDDED && field.minItemCount() == 1
                            && field.structure() instanceof AIcDefsCanonicalType locRef
                            && locRef.resolutionState() == AIngResolutionState_1.REFERENCE
                            && localXsdGroups.containsKey(locRef.identity())) {
                        var locParticles = elements(localXsdGroups.get(locRef.identity())).stream()
                                .filter(aPart -> !is(aPart, "annotation")).toList();
                        if (locParticles.size() == 1 && is(locParticles.get(0), "sequence")) {
                            var locPayload = xmlNode(locParticles.get(0), owner, locVariantPath,
                                    resource, declared, optionalContext, ignoredWildcards);
                            if (locPayload instanceof AIcDefsCanonicalElementList locSequence
                                    && locSequence.minItemCount() == 1 && locSequence.maxItemCount() == 1) {
                                var locVariant = synthetic(owner, field.name(), locVariantPath,
                                        "synthetic_choice_variant_type", locPayload,
                                        AIngSourceInputKind_1.XMLDEFS, resource, position);
                                selected.add(new AIcDefsCanonicalElement(field.name(), locVariant,
                                        field.keyDefinitions(), field.sourceBindings(), 0, 1,
                                        field.description(), field.xmlWire(), field.defaultKind(), field.defaultValue(),
                                        field.isEmptyAllowed(), field.elementKind(), field.isNullAllowed()));
                                continue;
                            }
                        }
                    }
                    var variant = synthetic(owner, field.name(), locVariantPath,
                            "synthetic_choice_variant_type",
                            new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE, List.of(field)),
                            AIngSourceInputKind_1.XMLDEFS, resource, position);
                    selected.add(new AIcDefsCanonicalElement(field.name(), variant,
                            field.keyDefinitions(), field.sourceBindings(), 0, 1,
                            field.description(), field.xmlWire(), field.defaultKind(),
                            field.defaultValue(), field.isEmptyAllowed(), field.elementKind(), field.isNullAllowed()));
                }
                children = selected;
            }
            return new AIcDefsCanonicalElementList(composition, children, minimum, maximum);
        }
        if (List.of("complexType", "complexContent", "extension", "restriction").contains(tag)) {
            if (tag.equals("complexType") && isXmlVariantObject(element, resource + path))
                return new AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1.VARIANT_OBJECT, "");
            if (tag.equals("complexType") && isXmlCollectionWrapper(element, resource + path)) {
                var locParticles = elements(element).stream().filter(aNode -> !is(aNode, "annotation")).toList();
                if (locParticles.size() != 1 || !is(locParticles.get(0), "sequence")
                        || List.of("true", "1").contains(element.getAttribute("mixed"))
                        || xmlOccurs(locParticles.get(0).getAttribute("minOccurs"), 1, false, path) != 1
                        || xmlOccurs(locParticles.get(0).getAttribute("maxOccurs"), 1, true, path) != 1)
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00328__COLLECTION_WRAPPER_REQUIRES_EXACTLY_ONE_UNIT_SEQUENCE_AT, String.valueOf(path)));
                var locItems = elements(locParticles.get(0)).stream().filter(aNode -> !is(aNode, "annotation")).toList();
                if (locItems.size() != 1 || !is(locItems.get(0), "element"))
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00329__COLLECTION_WRAPPER_REQUIRES_EXACTLY_ONE_ITEM_ELEMENT_AT, String.valueOf(path)));
                var locItem = xmlNode(locItems.get(0), owner, path + "/collection-item", resource,
                        declared, optionalContext, ignoredWildcards);
                var locField = (AIcDefsCanonicalElement) locItem;
                if (locField.structure() instanceof AIcDefsCanonicalCollectionNode locList && locList.xmlWire() == null)
                    return new AIcDefsCanonicalCollectionNode("items", locList.item(), locList.minItemCount(),
                            locList.maxItemCount(), locList.keyDefinitions(), locField.xmlWire(), locList.uniqueItems() || xmlUniqueItems(element));
                if (locField.isNullAllowed() || !locField.defaultKind().isEmpty() || !locField.keyDefinitions().isEmpty())
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00330__UNSUPPORTED_COLLECTION_ITEM_METADATA_AT, String.valueOf(path)));
                return new AIcDefsCanonicalCollectionNode("items", locField.structure(), locField.minItemCount(),
                        locField.maxItemCount(), List.of(), locField.xmlWire(), xmlUniqueItems(element));
            }
            List<AIiDefsCanonicalStructure> groups = new ArrayList<>();
            for (var child : elements(element)) {
                if (List.of("sequence", "all", "choice", "complexContent", "extension", "restriction", "group")
                        .contains(child.getLocalName())) {
                    groups.add(xmlNode(child, owner, path + "/" + child.getLocalName(), resource,
                            declared, optionalContext, ignoredWildcards));
                } else if (is(child, "attribute")) {
                    groups.add(xmlNode(child, owner, path + "/attribute/" + child.getAttribute("name"),
                            resource, declared, optionalContext, ignoredWildcards));
                } else if (is(child, "anyAttribute")) {
                    xmlNode(child, owner, path + "/anyAttribute", resource,
                            declared, optionalContext, ignoredWildcards);
                } else if (!is(child, "annotation")) {
                    throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00566__UNSUPPORTED_XML_COMPLEXTYPE_CHILD, String.valueOf(child.getLocalName())));
                }
            }
            if (groups.size() == 1 && groups.get(0) instanceof AIcDefsCanonicalElementList group) {
                if (group.composition() == AIngComposition_1.CHOICE
                        && (group.minItemCount() != 1 || group.maxItemCount() != 1))
                    return new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE,
                            List.of(xmlChoiceUse(group, owner, "Choice1", path + "/choice", resource, 0, first(element, "choice"))));
                return group;
            }
            var particles = groups.stream().filter(AIcDefsCanonicalElementList.class::isInstance)
                    .map(AIcDefsCanonicalElementList.class::cast).toList();
            if (!particles.isEmpty()) {
                var particle = particles.get(0);
                if (particles.size() == 1 && particle.composition() == AIngComposition_1.CHOICE) {
                    List<AIiDefsCanonicalStructure> flattened = new ArrayList<>();
                    flattened.add(xmlChoiceUse(particle, owner, "Choice1", path + "/choice", resource, 0, first(element, "choice")));
                    for (var group : groups)
                        if (!(group instanceof AIcDefsCanonicalElementList)) flattened.add(group);
                    return new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE, flattened);
                }
                if (particles.size() != 1 || !List.of(AIngComposition_1.SEQUENCE, AIngComposition_1.ALL)
                        .contains(particle.composition()) || particle.minItemCount() != 1 || particle.maxItemCount() != 1) {
                    throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00567__XML_GROUP_PLUS_ATTRIBUTES_REQUIRES_SEQUENCE_ALL_WITH_CARDINALITY, String.valueOf(path)));
                }
                List<AIiDefsCanonicalStructure> flattened = new ArrayList<>();
                for (var group : groups) {
                    if (group instanceof AIcDefsCanonicalElementList nested) flattened.addAll(nested.children());
                    else flattened.add(group);
                }
                return new AIcDefsCanonicalElementList(particle.composition(), flattened);
            }
            return new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE, groups);
        }
        if ("attribute".equals(tag)) {
            if (element.hasAttribute("ref")) {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00568__REFERENCED_XML_ATTRIBUTE_UNSUPPORTED_AT, String.valueOf(path)));
            }
            String name = element.getAttribute("name");
            if (name.isBlank()) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00569__XSD_ATTRIBUTE_NEEDS_A_NAME_AT, String.valueOf(path)));
            String use = element.hasAttribute("use") ? element.getAttribute("use") : "optional";
            if (!List.of("optional", "required").contains(use)) {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00570__UNSUPPORTED_XML_ATTRIBUTE_USE_AT, String.valueOf(use), String.valueOf(path)));
            }
            AIiDefsCanonicalStructure value;
            if (element.hasAttribute("type")) {
                String reference = xmlTypeIdentity(element, element.getAttribute("type"), declared);
                if (!reference.startsWith("@xs:")) {
                    AIiDefsCanonicalStructure resolved = resolveXmlSimple(reference, owner, path, resource,
                            declared, optionalContext, ignoredWildcards);
                    value = resolved instanceof AIcDefsCanonicalResolutionTerminalTypeNode ? resolved
                            : new AIcDefsCanonicalType(reference, local(element.getAttribute("type")),
                                    AIngDefinitionOrigin_1.NATIVE_DECLARATION, List.of(owner, name), List.of(), null,
                                    AIngResolutionState_1.REFERENCE,
                                    binding(kind, resource, path, "xs:attribute/@type"));
                } else {
                    var scalar = resolutionTerminalTypeNodeKindXsd(reference.substring(4));
                    if (scalar == AIngResolutionTerminalTypeNodeKind_1.UNKNOWN) {
                        throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00571__UNSUPPORTED_XML_ATTRIBUTE_TYPE, String.valueOf(reference)));
                    }
                    value = new AIcDefsCanonicalResolutionTerminalTypeNode(scalar, scalar == AIngResolutionTerminalTypeNodeKind_1.URI ? "uri-reference" : "");
                }
            } else {
                Element inline = first(element, "simpleType");
                value = inline == null ? new AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1.STRING, "")
                        : xmlNode(inline, owner, path, resource, declared, optionalContext, ignoredWildcards);
            }
            if (value instanceof AIcDefsCanonicalEnum && !element.hasAttribute("type")) {
                value = synthetic(owner, name, path, "synthetic_inline_enum_type",
                        value, kind, resource, null,
                        xmlSyntheticName(first(element, "simpleType"), SYNTHETIC_TYPE_NAME, null, path));
            }
            var defaults = xmlDefault(element, value, true, path);
            return new AIcDefsCanonicalElement(name, value, List.of(),
                    binding(kind, resource, path, "xs:attribute"), "required".equals(use) ? 1 : 0, 1,
                    xmlDescription(element), xmlWire(element, name, AIngXmlWireNameValueKind_1.ATTRIBUTE),
                    defaults.kind(), defaults.lexical(), defaults.emptyAllowed());
        }
        if ("element".equals(tag)) {
            boolean nullable = nillable(element);
            if (element.hasAttribute("substitutionGroup")) {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00283__XSD_SUBSTITUTIONGROUP_REQUIRES_AN_ELEMENT_RESOLVER_AT, String.valueOf(path)));
            }
            List<Element> constraints = new ArrayList<>();
            for (var child : elements(element)) {
                if (is(child, "key") || is(child, "unique")) constraints.add(child);
                if (is(child, "keyref") || is(child, "identityConstraint")) {
                    throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00284__XSD_KEYREF_IDENTITYCONSTRAINT_UNSUPPORTED_AT, String.valueOf(path)));
                }
            }
            if (element.hasAttribute("ref")) {
                if (!constraints.isEmpty() || List.of("name", "type", "form", "default", "fixed", "nillable")
                        .stream().anyMatch(element::hasAttribute)
                        || elements(element).stream().anyMatch(child -> !is(child, "annotation")))
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00306__INVALID_XS_ELEMENT_REF_OCCURRENCE_AT, String.valueOf(resource), String.valueOf(path)));
                String locQName = element.getAttribute("ref");
                int locColon = locQName.indexOf(':');
                String locPrefix = locColon < 0 ? null : locQName.substring(0, locColon);
                String locName = locColon < 0 ? locQName : locQName.substring(locColon + 1);
                String locNs = element.lookupNamespaceURI(locPrefix);
                if (locColon >= 0 && locNs == null) throw new IllegalArgumentException(
                        AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00572__UNDECLARED_XSD_ELEMENT_PREFIX_IN_AT, String.valueOf(locQName), String.valueOf(resource), String.valueOf(path)));
                if (locNs == null) locNs = "";
                String locIdentity = "xml:element:" + (locNs.isEmpty() ? "" : "{" + locNs + "}") + locName;
                if (!localXsdElementIds.contains(locIdentity) && !importedTypes.contains(locIdentity))
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00307__UNRESOLVED_XSD_ELEMENT_REFERENCE_AT, String.valueOf(locQName), String.valueOf(locIdentity), String.valueOf(resource), String.valueOf(path)));
                int locMin = xmlOccurs(element.getAttribute("minOccurs"), 1, false, path);
                int locMax = xmlOccurs(element.getAttribute("maxOccurs"), 1, true, path);
                AIcDefsCodegenOccurrences.check(locMin, locMax);
                var locBinding = binding(kind, resource, path, "xs:element/@ref");
                var locValue = new AIcDefsCanonicalType(locIdentity, locName, AIngDefinitionOrigin_1.NATIVE_DECLARATION,
                        List.of(owner, locName), List.of(), null, AIngResolutionState_1.REFERENCE, locBinding);
                var locWire = new AIcDefsCanonicalXmlWireName(locNs, locName, AIngXmlWireNameValueKind_1.ELEMENT);
                nullable = xsdNullable.getOrDefault(locIdentity, true);
                if (locMax == -1 || locMax > 1) {
                    if (Boolean.TRUE.equals(xsdNullable.get(locIdentity)))
                        throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00310__NILLABLE_REPEATED_XSD_ITEMS_REQUIRE_PER_ITEM_NULLABILITY_AT, String.valueOf(path)));
                    return xmlCollectionMember(locName, locValue, locMin, locMax, resource, path,
                            "xs:element/@ref", locWire, xmlDescription(element), xmlUniqueItems(element));
                }
                return new AIcDefsCanonicalElement(locName, locValue, List.of(), locBinding,
                        locMin, locMax, xmlDescription(element), locWire, "", "", false, AIngElementKind_1.REFERENCED, nullable);
            }
            String name = element.hasAttribute("name") ? element.getAttribute("name") :
                    element.hasAttribute("ref") ? element.getAttribute("ref") : "unnamed";
            String rawType = element.getAttribute("type");
            AIiDefsCanonicalStructure value;
            if (!rawType.isEmpty()) {
                String type = xmlTypeIdentity(element, rawType, declared);
                if (type.startsWith("@xs:")) {
                    String builtinName = type.substring(4);
                    var builtin = resolutionTerminalTypeNodeKindXsd(builtinName);
                    if (builtin == AIngResolutionTerminalTypeNodeKind_1.UNKNOWN
                            && !List.of("anyType", "anySimpleType").contains(builtinName)) {
                        throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00333__UNSUPPORTED_XSD_BUILT_IN_TYPE_AT, String.valueOf(rawType), String.valueOf(resource), String.valueOf(path)));
                    }
                    value = new AIcDefsCanonicalResolutionTerminalTypeNode(builtin, builtin == AIngResolutionTerminalTypeNodeKind_1.URI ? "uri-reference" : "");
                } else {
                    AIiDefsCanonicalStructure resolved = resolveXmlSimple(type, owner, path, resource,
                            declared, optionalContext, ignoredWildcards);
                    if (resolved == null) {
                        var locComplex = localXsdComplexTypes.getOrDefault(type, importedComplexTypes.get(type));
                        if (locComplex != null && isXmlVariantObject(locComplex, resource + path))
                            resolved = new AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1.VARIANT_OBJECT, "");
                    }
                    if (resolved == null) resolved = importedXmlCollection(type, owner, path, resource, optionalContext, ignoredWildcards);
                    value = resolved instanceof AIcDefsCanonicalResolutionTerminalTypeNode || resolved instanceof AIcDefsCanonicalCollectionNode ? resolved
                            : new AIcDefsCanonicalType(type, local(rawType), AIngDefinitionOrigin_1.NATIVE_DECLARATION,
                                    List.of(owner, name), List.of(), null, AIngResolutionState_1.REFERENCE,
                                    binding(kind, resource, path, "xs:element/@type"));
                }
            } else {
                Element inline = first(element, "complexType");
                if (inline == null) inline = first(element, "simpleType");
                value = inline == null ? new AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1.UNKNOWN, "")
                        : xmlNode(inline, owner, path, resource, declared, optionalContext, ignoredWildcards);
            }
            var locBindingMarkers = element.getElementsByTagNameNS("https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/tool/codegen/defs/xmlmetadef/annotations/type-annotations_1.xmlmetadef.xsd", "x-algites-defscodegen-variant-schema-binding");
            for (int locIndex = 0; locIndex < locBindingMarkers.getLength(); locIndex++) {
                Element locMarker = (Element) locBindingMarkers.item(locIndex);
                if (locMarker.getParentNode().getParentNode().getParentNode() != element) continue;
                if (!(value instanceof AIcDefsCanonicalResolutionTerminalTypeNode locScalar) || locScalar.resolutionTerminalTypeNodeKind() != AIngResolutionTerminalTypeNodeKind_1.VARIANT_OBJECT)
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00197__EXPECTED_INLINE_SCHEMA_MAPPING_AT, resource + path));
                value = new AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1.VARIANT_OBJECT, variantBindingFormat(Map.of("schemaIdField", locMarker.getAttribute("schemaIdField"), "schemaVersionField", locMarker.getAttribute("schemaVersionField")), resource + path));
            }
            // Identity constraints are scoped to this element occurrence.
            // Parsing its named TYPE for selector validation must never create
            // a derived or synthetic copy of the shared nominal definition.
            List<AIcDefsCanonicalKeyDefinition> scopedKeys = new ArrayList<>();
            if (!constraints.isEmpty()) {
                AIiDefsCanonicalStructure inspected = value;
                if (value instanceof AIcDefsCanonicalType reference) {
                    Element declaration = localXsdComplexTypes.get(reference.identity());
                    java.util.Set<String> definitionNames = declared;
                    if (declaration == null) {
                        declaration = importedComplexTypes.get(reference.identity());
                        if (declaration != null) {
                            definitionNames = new java.util.HashSet<>();
                            for (var candidate : elements(declaration.getOwnerDocument().getDocumentElement())) {
                                if ((is(candidate, "complexType") || is(candidate, "simpleType"))
                                        && candidate.hasAttribute("name"))
                                    definitionNames.add(candidate.getAttribute("name"));
                            }
                        }
                    }
                    if (declaration != null)
                        inspected = xmlNode(declaration, owner, path + "/@type", resource,
                                definitionNames, optionalContext, ignoredWildcards);
                }
                if (!(inspected instanceof AIcDefsCanonicalElementList) && !(inspected instanceof AIcDefsCanonicalCollectionNode)) {
                    throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00308__LOCAL_XSD_KEYS_REQUIRE_A_RESOLVED_OBJECT_TYPE_AT, String.valueOf(resource), String.valueOf(path), String.valueOf(rawType)));
                }
                java.util.Set<String> keyNames = new java.util.HashSet<>();
                int keyIndex = 0;
                for (var constraint : constraints) {
                    String keyName = constraint.getAttribute("name");
                    Element selectorNode = first(constraint, "selector");
                    List<String> paths = new ArrayList<>();
                    List<Element> fieldNodes = new ArrayList<>();
                    for (var candidate : elements(constraint)) {
                        if (is(candidate, "field")) {
                            if (!candidate.hasAttribute("xpath") || candidate.getAttribute("xpath").isBlank())
                                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00573__MISSING_XSD_KEY_FIELD_XPATH_AT, String.valueOf(resource), String.valueOf(path)));
                            paths.add(candidate.getAttribute("xpath"));
                            fieldNodes.add(candidate);
                        } else if (!(is(candidate, "selector") || is(candidate, "annotation"))) {
                            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00574__UNKNOWN_XSD_IDENTITY_CONSTRAINT_CHILD_AT, String.valueOf(resource), String.valueOf(path)));
                        }
                    }
                    if (keyName.isBlank() || !keyNames.add(keyName) || selectorNode == null
                            || !selectorNode.hasAttribute("xpath") || paths.isEmpty()) {
                        throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00575__XSD_KEY_UNIQUE_REQUIRES_UNIQUE_NAME_SELECTOR_FIELDS_AT, String.valueOf(resource), String.valueOf(path)));
                    }
                    String selector = selectorNode.getAttribute("xpath");
                    String selected = selector.startsWith("./") ? selector.substring(2) : selector;
                    if (selected.contains("/") || selected.contains("[") || selected.contains("*")
                            || selected.contains("(") || selected.contains("::")) {
                        throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00336__UNSUPPORTED_XSD_KEY_XPATH_SELECTOR_AT, String.valueOf(selector), String.valueOf(resource), String.valueOf(path)));
                    }
                    String localName = selected;
                    String namespace = "";
                    if (selected.contains(":")) {
                        int colon = selected.indexOf(':');
                        String prefix = selected.substring(0, colon);
                        localName = selected.substring(colon + 1);
                        namespace = selectorNode.lookupNamespaceURI(prefix);
                        if (namespace == null || namespace.isBlank() || localName.isBlank()) {
                            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00342__UNBOUND_XSD_KEY_SELECTOR_PREFIX_AT, String.valueOf(selector), String.valueOf(resource), String.valueOf(path)));
                        }
                    }
                    final String targetLocal = localName;
                    final String targetNamespace = namespace;
                    var collectionCandidates = inspected instanceof AIcDefsCanonicalCollectionNode direct
                            ? List.<AIiDefsCanonicalStructure>of(direct)
                            : ((AIcDefsCanonicalElementList) inspected).children();
                    var matches = collectionCandidates.stream().filter(member -> {
                        AIcDefsCanonicalXmlWireName locWire;
                        String locName;
                        if (member instanceof AIcDefsCanonicalCollectionNode locList) {
                            locWire = locList.xmlWire();
                            locName = locList.name();
                        } else if (member instanceof AIcDefsCanonicalElement locField
                                && locField.structure() instanceof AIcDefsCanonicalCollectionNode locList
                                && locList.xmlWire() == null) {
                            locWire = locField.xmlWire();
                            locName = locField.name();
                        } else return false;
                        return (locWire != null ? locWire.localName() : locName).equals(targetLocal)
                                && (locWire == null ? "" : locWire.namespaceUri()).equals(targetNamespace);
                    }).toList();
                    if (matches.size() != 1)
                        throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00337__XSD_KEY_SELECTOR_MUST_TARGET_EXACTLY_ONE_DIRECTLY_REPEATED, String.valueOf(selector), String.valueOf(resource), String.valueOf(path)));
                    var locSelected = matches.get(0);
                    var selectedList = (AIcDefsCanonicalCollectionNode) (locSelected instanceof AIcDefsCanonicalElement locField ? locField.structure() : locSelected);
                    if (is(constraint, "unique") && paths.size() == 1 && paths.get(0).equals(".")) {
                        if (!(selectedList.item() instanceof AIcDefsCanonicalResolutionTerminalTypeNode)
                                && !(selectedList.item() instanceof AIcDefsCanonicalEnum))
                            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00346__UNSUPPORTED_XSD_KEY_FIELD_XPATH, "."));
                        if (value instanceof AIcDefsCanonicalCollectionNode || value instanceof AIcDefsCanonicalElementList) {
                            selectedList.setUniqueItems(true);
                        } else if (!selectedList.uniqueItems()) {
                            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00346__UNSUPPORTED_XSD_KEY_FIELD_XPATH, "."));
                        }
                        keyIndex++;
                        continue;
                    }
                    List<String> resolvedPaths = new ArrayList<>();
                    for (var fieldNode : fieldNodes) {
                        String xpath = fieldNode.getAttribute("xpath");
                        String relative = xpath.startsWith("./") ? xpath.substring(2) : xpath;
                        AIiDefsCanonicalStructure current = selectedList.item();
                        List<String> canonicalPath = new ArrayList<>();
                        for (String step : relative.split("/", -1)) {
                            boolean attribute = step.startsWith("@");
                            String qname = attribute ? step.substring(1) : step;
                            if (!qname.matches("(?:[A-Za-z_][A-Za-z0-9_.-]*:)?[A-Za-z_][A-Za-z0-9_.-]*"))
                                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00346__UNSUPPORTED_XSD_KEY_FIELD_XPATH, String.valueOf(xpath)));
                            int colon = qname.indexOf(':');
                            String local = qname.substring(colon + 1);
                            String uri = colon < 0 ? "" : fieldNode.lookupNamespaceURI(qname.substring(0, colon));
                            if (uri == null) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00347__UNBOUND_XSD_KEY_FIELD_PREFIX, String.valueOf(xpath)));
                            var candidates = xmlKeyFields(current, owner, path + "/@keytype", resource, declared, optionalContext, ignoredWildcards, new java.util.HashSet<>()).stream().filter(field -> {
                                var wire = field.xmlWire();
                                return wire != null && wire.localName().equals(local) && wire.namespaceUri().equals(uri)
                                        && wire.valueKind() == (attribute ? AIngXmlWireNameValueKind_1.ATTRIBUTE : AIngXmlWireNameValueKind_1.ELEMENT);
                            }).toList();
                            if (candidates.size() != 1) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00349__UNRESOLVED_OR_AMBIGUOUS_XSD_KEY_FIELD_XPATH, xpath, keyName, resource, path, step, uri, String.valueOf(candidates.size())));
                            var field = (AIcDefsCanonicalElement) candidates.get(0);
                            canonicalPath.add((attribute ? "@" : "") + field.name());
                            current = field.structure();
                        }
                        resolvedPaths.add(String.join("/", canonicalPath));
                    }
                    scopedKeys.add(new AIcDefsCanonicalKeyDefinition(keyName, value instanceof AIcDefsCanonicalCollectionNode ? selectedList.name() : ((AIcDefsCanonicalElement) locSelected).name(),
                            path + "/" + constraint.getLocalName() + "/" + keyIndex++, resolvedPaths,
                            is(constraint, "key")));
                }
            }
            if (value instanceof AIcDefsCanonicalCollectionNode direct && !scopedKeys.isEmpty()) {
                var keys = new ArrayList<>(direct.keyDefinitions());
                keys.addAll(scopedKeys);
                value = new AIcDefsCanonicalCollectionNode(direct.name(), direct.item(), direct.minItemCount(),
                        direct.maxItemCount(), keys, direct.xmlWire(), direct.uniqueItems());
                scopedKeys.clear();
            }
            if (rawType.isEmpty() && (value instanceof AIcDefsCanonicalElementList || value instanceof AIcDefsCanonicalEnum)) {
                int locMaximum = xmlOccurs(element.getAttribute("maxOccurs"), 1, true, path);
                Element locInline = first(element, "complexType");
                if (locInline == null) locInline = first(element, "simpleType");
                value = synthetic(owner, name, path, anonymousTypeRole(value, locMaximum == -1 || locMaximum > 1), value,
                        kind, resource, null, xmlSyntheticName(locInline, SYNTHETIC_TYPE_NAME, null, path));
                if (xmlBusinessParent(element) || (locInline != null && xmlBusinessParent(locInline)))
                    ((AIcDefsCanonicalType)value).setInheritNongeneratedBusinessParentInterface(true);
            }
            int minimum = xmlOccurs(element.getAttribute("minOccurs"), 1, false, path);
            int maximum = xmlOccurs(element.getAttribute("maxOccurs"), 1, true, path);
            AIcDefsCodegenOccurrences.check(minimum, maximum);
            AIcDefsCanonicalXmlWireName wire = xmlWire(element, name, AIngXmlWireNameValueKind_1.ELEMENT);
            if (maximum == -1 || maximum > 1) {
                if (nullable) throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00310__NILLABLE_REPEATED_XSD_ITEMS_REQUIRE_PER_ITEM_NULLABILITY_AT, String.valueOf(path)));
                if (!scopedKeys.isEmpty()) throw new UnsupportedOperationException(
                        AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00577__CONTEXTUAL_XSD_KEYS_ON_A_REPEATED_OWNER_REQUIRE_SEPARATE, String.valueOf(resource), String.valueOf(path)));
                if (element.hasAttribute("default") || element.hasAttribute("fixed")) {
                    throw new UnsupportedOperationException(
                            AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00578__REPEATED_XML_ELEMENT_DEFAULTS_FIXED_REQUIRE_PER_ITEM_METADATA, String.valueOf(path)));
                }
                return xmlCollectionMember(name, value, minimum, maximum, resource, path,
                        "xs:element", wire, xmlDescription(element), xmlUniqueItems(element));
            }
            var defaults = xmlDefault(element, value, false, path);
            return new AIcDefsCanonicalElement(name, value, scopedKeys,
                    binding(kind, resource, path, "xs:element"), minimum, maximum,
                    xmlDescription(element), wire, defaults.kind(), defaults.lexical(),
                    defaults.emptyAllowed(), AIngElementKind_1.REFERENCED, nullable);
        }
        throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00579__UNSUPPORTED_XML_SCHEMA_CONSTRUCT, String.valueOf(tag)));
    }

    /**
     * Resolves a locally declared element/attribute QName using the schema's form defaults.
     * @param element XSD declaration
     * @param name unprefixed local field name
     * @param valueKind element or attribute representation
     * @return exact XML wire identity for serialization and SDO metadata
     * @throws IllegalArgumentException for an unknown form override
     */
    private static boolean xmlUniqueItems(Element aElement) {
        var locAnnotations = aElement.getElementsByTagNameNS(
                "https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/tool/codegen/defs/xmlmetadef/annotations/collection-annotations_1.xmlmetadef.xsd",
                "x-algites-defscodegen-collection-unique-items");
        Boolean locUnique = null;
        for (int locIndex = 0; locIndex < locAnnotations.getLength(); locIndex++) {
            var locNode = locAnnotations.item(locIndex);
            var locParent = locNode.getParentNode();
            if (!"appinfo".equals(locParent.getLocalName()) ||
                    !"annotation".equals(locParent.getParentNode().getLocalName()) ||
                    locParent.getParentNode().getParentNode() != aElement) continue;
            if (locUnique != null) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00580__DUPLICATE_COLLECTION_UNIQUE_ITEMS));
            locUnique = switch (locNode.getTextContent().trim()) {
                case "true", "1" -> true;
                case "false", "0" -> false;
                default -> throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00581__INVALID_COLLECTION_UNIQUE_ITEMS));
            };
        }
        return Boolean.TRUE.equals(locUnique);
    }

    private List<AIcDefsCanonicalElement> xmlKeyFields(AIiDefsCanonicalStructure current,
            String owner, String path, String resource, java.util.Set<String> declared,
            boolean optionalContext, List<String> ignoredWildcards, java.util.Set<String> active) {
        if (current instanceof AIcDefsCanonicalType type) {
            String identity = type.targetIdentity().isEmpty() ? type.identity() : type.targetIdentity();
            if (!active.add(identity)) throw new IllegalArgumentException("Cyclic XSD key field type inheritance: " + identity);
            try {
                return xmlKeyFieldsByIdentity(identity, type, owner, path, resource, declared, optionalContext, ignoredWildcards, active);
            } finally { active.remove(identity); }
        }
        if (current instanceof AIcDefsCanonicalElementList group)
            return new ArrayList<>(group.children().stream().filter(AIcDefsCanonicalElement.class::isInstance).map(AIcDefsCanonicalElement.class::cast).toList());
        return new ArrayList<>();
    }

    private List<AIcDefsCanonicalElement> xmlKeyFieldsByIdentity(String identity, AIcDefsCanonicalType type,
            String owner, String path, String resource, java.util.Set<String> declared,
            boolean optionalContext, List<String> ignoredWildcards, java.util.Set<String> active) {
        Element declaration = localXsdComplexTypes.get(identity);
        if (declaration == null) declaration = importedComplexTypes.get(identity);
        if (declaration == null) {
            if (type != null && type.targetIdentity().isEmpty() && type.structure() != null)
                return xmlKeyFields(type.structure(), owner, path, resource, declared, optionalContext, ignoredWildcards, active);
            throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00353__UNRESOLVED_XSD_KEY_FIELD_TYPE, identity));
        }
        var names = new java.util.HashSet<String>();
        for (var candidate : elements(declaration.getOwnerDocument().getDocumentElement()))
            if (candidate.hasAttribute("name")) names.add(candidate.getAttribute("name"));
        var fields = xmlKeyFields(xmlNode(declaration, owner, path, resource, names, optionalContext, ignoredWildcards), owner, path, resource, names, optionalContext, ignoredWildcards, active);
        var content = first(declaration, "complexContent");
        var extension = content == null ? null : first(content, "extension");
        if (extension != null) {
            String base = xmlTypeIdentity(extension, extension.getAttribute("base"), names);
            if (!base.startsWith("@xs:")) {
                if (!active.add(base)) throw new IllegalArgumentException("Cyclic XSD key field type inheritance: " + base);
                try { fields.addAll(xmlKeyFieldsByIdentity(base, null, owner, path, resource, names, optionalContext, ignoredWildcards, active)); }
                finally { active.remove(base); }
            }
        }
        return fields;
    }

    private static AIcDefsCanonicalXmlWireName xmlWire(Element element, String name,
            AIngXmlWireNameValueKind_1 valueKind) {
        Element schema = element.getOwnerDocument().getDocumentElement();
        String attribute = valueKind == AIngXmlWireNameValueKind_1.ELEMENT
                ? "elementFormDefault" : "attributeFormDefault";
        String fallback = schema.hasAttribute(attribute) ? schema.getAttribute(attribute) : "unqualified";
        String form = element.hasAttribute("form") ? element.getAttribute("form") : fallback;
        if (!List.of("qualified", "unqualified").contains(form)) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00226__INVALID_XML_FORM_FOR, String.valueOf(name), String.valueOf(form)));
        }
        String namespace = "qualified".equals(form) ? schema.getAttribute("targetNamespace") : "";
        return new AIcDefsCanonicalXmlWireName(namespace, name, valueKind);
    }

    private Map<AIngSourceInputKind_1, List<AIcDefsCanonicalSourceBinding>> binding(
            AIngSourceInputKind_1 kind, String resource, String path, String representation) {
        return binding(kind, resource, path, representation, List.of());
    }

    private Map<AIngSourceInputKind_1, List<AIcDefsCanonicalSourceBinding>> binding(
            AIngSourceInputKind_1 aKind, String aResource, String aPath, String aRepresentation,
            List<String> aReferenceIdentities) {
        return Map.of(aKind, List.of(new AIcDefsCanonicalSourceBinding(aResource, aPath,
                aRepresentation, aReferenceIdentities, sourceSchemaIds.get(aResource))));
    }

    /** Return source-scoped pointer and anchor aliases, not semantic type identifiers. */
    private List<String> jsonReferenceIdentities(String aResource, String aPointer, Map<String, Object> aDeclaration) {
        var locBase = jsonBaseUris.getOrDefault(aResource, aResource);
        if (locBase.endsWith("#")) locBase = locBase.substring(0, locBase.length() - 1);
        var locBases = new java.util.LinkedHashSet<>(List.of(aResource, locBase));
        var locAliases = new java.util.LinkedHashSet<String>();
        var locAnchor = aDeclaration.get("$anchor");
        if (locAnchor != null && (!(locAnchor instanceof String locValue)
                || !locValue.matches("[A-Za-z_][-A-Za-z0-9._]*"))) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00285__INVALID_ANCHOR_AT, String.valueOf(aResource), String.valueOf(aPointer), String.valueOf(locAnchor)));
        }
        for (String locResource : locBases) {
            locAliases.add(locResource + aPointer);
            if ("#".equals(aPointer)) locAliases.add(locResource);
            if (locAnchor != null) locAliases.add(locResource + "#" + locAnchor);
        }
        return List.copyOf(locAliases);
    }

    /**
     * Extracts source documentation without treating XSD annotation markup as text.
     *
     * @param element declaration whose annotation is examined
     * @return first xs:documentation text, empty when undocumented
     */
    private static String xmlDescription(Element element) {
        for (var child : elements(element)) {
            if (is(child, "annotation")) {
                for (var documentation : elements(child)) {
                    if (is(documentation, "documentation")) {
                        return documentation.getTextContent().trim();
                    }
                }
            }
        }
        return "";
    }

    private static String string(Object input, String fallback) {
        return input instanceof String value && !value.isEmpty() ? value : fallback;
    }

    private static String local(String qname) {
        return qname.substring(qname.lastIndexOf(':') + 1);
    }

    private static final String BUSINESS_PARENT_KEY = "x-algites-defscodegen-inherit-nongenerated-business-parent-interface";
    private static boolean jsonBusinessParent(Map<?, ?> aSchema) {
        if (!aSchema.containsKey(BUSINESS_PARENT_KEY)) return false;
        if (!(aSchema.get(BUSINESS_PARENT_KEY) instanceof Boolean locValue))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00175__MUST_BE_BOOLEAN, String.valueOf(BUSINESS_PARENT_KEY)));
        return locValue;
    }
    private static boolean xmlBusinessParent(Element aElement) {
        var locMarkers = elements(aElement).stream().filter(aNode -> is(aNode, "annotation"))
                .flatMap(aNode -> elements(aNode).stream()).filter(aNode -> is(aNode, "appinfo"))
                .flatMap(aNode -> allChildElements(aNode).stream())
                .filter(aNode -> "https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/tool/codegen/defs/xmlmetadef/annotations/type-annotations_1.xmlmetadef.xsd".equals(aNode.getNamespaceURI())
                        && BUSINESS_PARENT_KEY.equals(aNode.getLocalName())).toList();
        if (locMarkers.isEmpty()) return false;
        var locMarker = locMarkers.get(0);
        String locFlag = locMarker.getTextContent().trim();
        if (locMarkers.size() != 1 || !allChildElements(locMarker).isEmpty()
                || java.util.stream.IntStream.range(0, locMarker.getAttributes().getLength()).anyMatch(
                    aIndex -> !"http://www.w3.org/2000/xmlns/".equals(locMarker.getAttributes().item(aIndex).getNamespaceURI()))
                || !List.of("true", "1", "false", "0").contains(locFlag))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00582__INVALID, String.valueOf(BUSINESS_PARENT_KEY)));
        return List.of("true", "1").contains(locFlag);
    }

    /** A marked complex type is a structural collection alias, not a nominal contract. */
    public static boolean isXmlCollectionWrapper(Element aElement, String aLocation) {
        var locMarkers = elements(aElement).stream().filter(aNode -> is(aNode, "annotation"))
                .flatMap(aNode -> elements(aNode).stream()).filter(aNode -> is(aNode, "appinfo"))
                .flatMap(aNode -> allChildElements(aNode).stream())
                .filter(aNode -> "https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/tool/codegen/defs/xmlmetadef/annotations/collection-annotations_1.xmlmetadef.xsd".equals(aNode.getNamespaceURI())
                        && "x-algites-defscodegen-collection-wrapper".equals(aNode.getLocalName())).toList();
        if (locMarkers.isEmpty()) return false;
        var locMarker = locMarkers.get(0);
        String locFlag = locMarker.getTextContent().trim();
        if (locMarkers.size() != 1 || !allChildElements(locMarker).isEmpty()
                || java.util.stream.IntStream.range(0, locMarker.getAttributes().getLength()).anyMatch(
                    aIndex -> !"http://www.w3.org/2000/xmlns/".equals(locMarker.getAttributes().item(aIndex).getNamespaceURI()))
                || !List.of("true", "1", "false", "0").contains(locFlag))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00174__INVALID_COLLECTION_WRAPPER_ANNOTATION_AT, String.valueOf(aLocation)));
        return List.of("true", "1").contains(locFlag);
    }

    private static boolean isXmlVariantObject(Element aElement, String aLocation) {
        if (!is(aElement, "complexType") || xmlBusinessParent(aElement)
                || isXmlCollectionWrapper(aElement, aLocation)
                || !List.of("", "false", "0").contains(aElement.getAttribute("mixed"))) return false;
        var locParticles = elements(aElement).stream().filter(aNode -> !is(aNode, "annotation")).toList();
        if (locParticles.size() != 1 || !is(locParticles.get(0), "sequence")) return false;
        var locSequence = locParticles.get(0);
        var locItems = elements(locSequence).stream().filter(aNode -> !is(aNode, "annotation")).toList();
        if (locItems.size() != 1 || !is(locItems.get(0), "any")) return false;
        var locItem = locItems.get(0);
        return List.of("", "##any").contains(locItem.getAttribute("namespace"))
                && "0".equals(locItem.getAttribute("minOccurs"))
                && "unbounded".equals(locItem.getAttribute("maxOccurs"))
                && List.of("lax", "skip").contains(locItem.getAttribute("processContents"))
                && List.of("", "1").contains(locSequence.getAttribute("minOccurs"))
                && List.of("", "1").contains(locSequence.getAttribute("maxOccurs"))
                && !locItem.hasAttribute("notNamespace") && !locItem.hasAttribute("notQName");
    }

    private AIiDefsCanonicalStructure resolveXmlSimple(String aIdentity, String aOwner,
            String aPath, String aResource, Set<String> aDeclared, boolean aOptionalContext,
            List<String> aIgnoredWildcards) {
        Element locDefinition = localXsdSimpleTypes.get(aIdentity);
        var locSaved = localXsdSimpleTypes;
        var locDeclared = aDeclared;
        if (locDefinition == null) {
            locDefinition = importedSimpleTypes.get(aIdentity);
            if (locDefinition == null) return null;
            var locRoot = locDefinition.getOwnerDocument().getDocumentElement();
            String locNamespace = locRoot.getAttribute("targetNamespace");
            String locPrefix = locNamespace.isEmpty() ? "" : "{" + locNamespace + "}";
            var locSimple = new java.util.LinkedHashMap<String, Element>();
            locDeclared = new java.util.HashSet<>();
            for (Element locChild : elements(locRoot)) {
                if (!locChild.hasAttribute("name")) continue;
                String locName = locChild.getAttribute("name");
                if (is(locChild, "simpleType") || is(locChild, "complexType")) locDeclared.add(locName);
                if (is(locChild, "simpleType")) locSimple.put(locPrefix + locName, locChild);
            }
            if (resolvingXsdSimpleTypes.contains(aIdentity))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00323__CYCLIC_XSD_SIMPLETYPE_RESTRICTION_AT, aPath, aIdentity));
            localXsdSimpleTypes = locSimple;
        }
        if (!resolvingXsdSimpleTypes.add(aIdentity))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00323__CYCLIC_XSD_SIMPLETYPE_RESTRICTION_AT, aPath, aIdentity));
        try {
            return xmlNode(locDefinition, aOwner, aPath, aResource, locDeclared, aOptionalContext, aIgnoredWildcards);
        } finally {
            resolvingXsdSimpleTypes.remove(aIdentity);
            localXsdSimpleTypes = locSaved;
        }
    }

    private AIiDefsCanonicalStructure xmlUnion(Element aUnion, String aOwner, String aPath,
            String aResource, Set<String> aDeclared, boolean aOptionalContext, List<String> aIgnoredWildcards) {
        var locMembers = new ArrayList<AIiDefsCanonicalStructure>();
        String locMemberTypes = aUnion.getAttribute("memberTypes").trim();
        if (!locMemberTypes.isEmpty()) {
            for (String locQName : locMemberTypes.split("\\s+")) {
                String locIdentity = xmlTypeIdentity(aUnion, locQName, aDeclared);
                locMembers.add(locIdentity.startsWith("@xs:")
                        ? new AIcDefsCanonicalResolutionTerminalTypeNode(resolutionTerminalTypeNodeKindXsd(locIdentity.substring(4)), "")
                        : resolveXmlSimple(locIdentity, aOwner, aPath + "/union", aResource, aDeclared,
                                aOptionalContext, aIgnoredWildcards));
            }
        }
        for (Element locChild : elements(aUnion)) {
            if (is(locChild, "annotation")) continue;
            if (!is(locChild, "simpleType"))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00304__UNSUPPORTED_XSD_SCALAR_BASE, aPath + "/union"));
            locMembers.add(xmlNode(locChild, aOwner, aPath + "/union", aResource, aDeclared,
                    aOptionalContext, aIgnoredWildcards));
        }
        var locKinds = new java.util.HashSet<AIngResolutionTerminalTypeNodeKind_1>();
        for (var locMember : locMembers) {
            var locKind = locMember instanceof AIcDefsCanonicalEnum locEnum ? locEnum.baseScalarType()
                    : locMember instanceof AIcDefsCanonicalResolutionTerminalTypeNode locScalar
                        ? locScalar.resolutionTerminalTypeNodeKind() : null;
            if (locKind == null || !Set.of(AIngResolutionTerminalTypeNodeKind_1.STRING, AIngResolutionTerminalTypeNodeKind_1.URI,
                    AIngResolutionTerminalTypeNodeKind_1.INTEGER, AIngResolutionTerminalTypeNodeKind_1.NUMBER,
                    AIngResolutionTerminalTypeNodeKind_1.BOOLEAN, AIngResolutionTerminalTypeNodeKind_1.VARIANT_SCALAR).contains(locKind))
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00304__UNSUPPORTED_XSD_SCALAR_BASE, aPath + "/union"));
            locKinds.add(locKind);
        }
        if (locKinds.isEmpty())
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00304__UNSUPPORTED_XSD_SCALAR_BASE, aPath + "/union"));
        if (eu.algites.lib.diagnostic.AInDiagnosticSeverity.WARNING.isLogEnabled())
            System.getLogger(AIcDefsCodegenCanonicalSchemaFrontend.class.getName()).log(System.Logger.Level.WARNING,
                AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Warning.W00014__VALIDATION_ONLY_XSD_UNION, aResource, aPath));
        // Member-specific restrictions are not a conjunctive field constraint.
        var locKind = locKinds.size() == 1 ? locKinds.iterator().next()
                : Set.of(AIngResolutionTerminalTypeNodeKind_1.INTEGER, AIngResolutionTerminalTypeNodeKind_1.NUMBER).containsAll(locKinds)
                    ? AIngResolutionTerminalTypeNodeKind_1.NUMBER : AIngResolutionTerminalTypeNodeKind_1.VARIANT_SCALAR;
        return new AIcDefsCanonicalResolutionTerminalTypeNode(locKind, "");
    }

    /** Expand an imported collection using the declaring schema's QName and particle scope. */
    private AIiDefsCanonicalStructure importedXmlCollection(String aIdentity, String aOwner,
            String aPath, String aResource, boolean aOptionalContext, List<String> aIgnoredWildcards) {
        Element locDeclaration = importedComplexTypes.get(aIdentity);
        if (locDeclaration == null || localXsdComplexTypes.containsKey(aIdentity)
                || !isXmlCollectionWrapper(locDeclaration, aIdentity)) return null;
        if (!resolvingXsdWrappers.add(aIdentity))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00221__RECURSIVE_XSD_COLLECTION_WRAPPER, String.valueOf(aIdentity)));
        var locSimple = localXsdSimpleTypes;
        var locComplex = localXsdComplexTypes;
        var locGroups = localXsdGroups;
        var locElements = localXsdElementIds;
        try {
            Element locRoot = locDeclaration.getOwnerDocument().getDocumentElement();
            String locNamespace = locRoot.getAttribute("targetNamespace");
            String locPrefix = locNamespace.isEmpty() ? "" : "{" + locNamespace + "}";
            Map<String, Element> locImportedSimple = new java.util.LinkedHashMap<>();
            Map<String, Element> locImportedGroups = new java.util.LinkedHashMap<>();
            var locDeclared = new java.util.HashSet<String>();
            var locImportedElements = new java.util.HashSet<String>();
            for (Element locChild : elements(locRoot)) {
                if (!locChild.hasAttribute("name")) continue;
                String locName = locChild.getAttribute("name");
                if (is(locChild, "simpleType") || is(locChild, "complexType")) locDeclared.add(locName);
                if (is(locChild, "simpleType")) locImportedSimple.put(locPrefix + locName, locChild);
                if (is(locChild, "group")) locImportedGroups.put(locPrefix + locName, locChild);
                if (is(locChild, "element")) locImportedElements.add("xml:element:" + locPrefix + locName);
            }
            localXsdSimpleTypes = locImportedSimple;
            localXsdComplexTypes = Map.of();
            localXsdGroups = locImportedGroups;
            localXsdElementIds = locImportedElements;
            return xmlNode(locDeclaration, aOwner, aPath + "/@type", aResource,
                    locDeclared, aOptionalContext, aIgnoredWildcards);
        } finally {
            localXsdSimpleTypes = locSimple;
            localXsdComplexTypes = locComplex;
            localXsdGroups = locGroups;
            localXsdElementIds = locElements;
            resolvingXsdWrappers.remove(aIdentity);
        }
    }

    /**
     * Resolves the lexical prefix of a QName-valued XSD type attribute in the
     * declaration's real namespace context. Built-in XML Schema types are
     * tagged distinctly from locally declared types, even when they share a name.
     *
     * @param element containing declaration, whose in-scope prefix bindings are used
     * @param qname QName-valued type or extension base attribute
     * @param declared names of types declared in the current XSD document
     * @return a canonical expanded local identity, or an @xs:-prefixed built-in name
     * @throws IllegalArgumentException when the QName prefix has no namespace binding
     * @throws UnsupportedOperationException for external or unresolved types
     */
    private String xmlTypeIdentity(Element element, String qname, java.util.Set<String> declared) {
        if (qname == null || qname.isEmpty()) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00220__EMPTY_XSD_TYPE_QNAME));
        }
        int separator = qname.indexOf(':');
        String prefix = separator < 0 ? null : qname.substring(0, separator);
        String name = separator < 0 ? qname : qname.substring(separator + 1);
        String namespace = element.lookupNamespaceURI(prefix);
        if (separator >= 0 && namespace == null) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00583__UNDECLARED_XSD_QNAME_PREFIX_IN, String.valueOf(prefix), String.valueOf(qname)));
        }
        if (XS.equals(namespace)) {
            return "@xs:" + name;
        }
        String targetNamespace = element.getOwnerDocument().getDocumentElement().getAttribute("targetNamespace");
        if (declared.contains(name)
                && (namespace == null || namespace.isEmpty() || namespace.equals(targetNamespace))) {
            return targetNamespace.isEmpty() ? name : "{" + targetNamespace + "}" + name;
        }
        String expanded = namespace == null || namespace.isEmpty() ? name : "{" + namespace + "}" + name;
        if (importedTypes.contains(expanded)) return expanded;
        throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00584__UNRESOLVED_OR_EXTERNAL_XSD_QNAME_NAMESPACE, String.valueOf(qname), String.valueOf(namespace)));
    }

    /**
     * Compare JSON scalar values with JSON numeric equality but without
     * accidentally treating Java booleans as numbers.
     *
     * @param first a parsed JSON scalar
     * @param second another parsed JSON scalar
     * @return whether they denote the same JSON scalar value
     */
    private static boolean sameJsonScalar(Object first, Object second) {
        if (first instanceof Number left && second instanceof Number right) {
            return new java.math.BigDecimal(left.toString()).compareTo(
                    new java.math.BigDecimal(right.toString())) == 0;
        }
        return Objects.equals(first, second);
    }

    private static String variantBindingFormat(Object aBinding, String aContext) {
        if (aBinding == null) return "";
        if (!(aBinding instanceof Map<?, ?> locMap) || !locMap.keySet().equals(Set.of("schemaIdField", "schemaVersionField"))
                || !(locMap.get("schemaIdField") instanceof String locId) || !(locMap.get("schemaVersionField") instanceof String locVersion)
                || !locId.matches("[A-Za-z_][A-Za-z0-9_]*") || !locVersion.matches("[A-Za-z_][A-Za-z0-9_]*") || locId.equals(locVersion))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00197__EXPECTED_INLINE_SCHEMA_MAPPING_AT, aContext + "/variant-schema-binding"));
        return "sibling:" + locId + ":" + locVersion;
    }

    private static AIngResolutionTerminalTypeNodeKind_1 resolutionTerminalTypeNodeKind(String type) {
        return switch (type) {
            case "string" -> AIngResolutionTerminalTypeNodeKind_1.STRING;
            case "integer" -> AIngResolutionTerminalTypeNodeKind_1.INTEGER;
            case "number" -> AIngResolutionTerminalTypeNodeKind_1.NUMBER;
            case "boolean" -> AIngResolutionTerminalTypeNodeKind_1.BOOLEAN;
            case "null" -> AIngResolutionTerminalTypeNodeKind_1.NULL;
            default -> AIngResolutionTerminalTypeNodeKind_1.UNKNOWN;
        };
    }

    private static AIngResolutionTerminalTypeNodeKind_1 inferScalar(Object value) {
        if (value instanceof Boolean) return AIngResolutionTerminalTypeNodeKind_1.BOOLEAN;
        if (value instanceof Byte || value instanceof Short || value instanceof Integer ||
                value instanceof Long || value instanceof java.math.BigInteger)
            return AIngResolutionTerminalTypeNodeKind_1.INTEGER;
        if (value instanceof Number) return AIngResolutionTerminalTypeNodeKind_1.NUMBER;
        if (value == null) return AIngResolutionTerminalTypeNodeKind_1.NULL;
        return AIngResolutionTerminalTypeNodeKind_1.STRING;
    }

    private static AIngResolutionTerminalTypeNodeKind_1 resolutionTerminalTypeNodeKindXsd(String aBuiltinName) {
        // The QName must have been resolved to the XML Schema namespace.
        return switch (aBuiltinName) {
            case "anyURI" -> AIngResolutionTerminalTypeNodeKind_1.URI;
            case "string", "normalizedString", "token", "date", "dateTime" -> AIngResolutionTerminalTypeNodeKind_1.STRING;
            case "int", "integer", "long", "short", "positiveInteger", "nonNegativeInteger" -> AIngResolutionTerminalTypeNodeKind_1.INTEGER;
            case "decimal", "float", "double" -> AIngResolutionTerminalTypeNodeKind_1.NUMBER;
            case "anyType" -> AIngResolutionTerminalTypeNodeKind_1.VARIANT_VALUE;
            case "anySimpleType" -> AIngResolutionTerminalTypeNodeKind_1.VARIANT_SCALAR;
            case "boolean" -> AIngResolutionTerminalTypeNodeKind_1.BOOLEAN;
            default -> AIngResolutionTerminalTypeNodeKind_1.UNKNOWN;
        };
    }

    private static List<?> list(Object value) {
        if (value == null) return List.of();
        if (value instanceof List<?> list) return list;
        throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00585__EXPECTED_SOURCE_LIST_GOT, String.valueOf(value.getClass().getName())));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> map(Object value, String path) {
        if (!(value instanceof Map<?, ?> source)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00586__EXPECTED_OBJECT_AT, String.valueOf(path)));
        for (var key : source.keySet()) {
            if (!(key instanceof String)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00587__NON_STRING_OBJECT_KEY_AT, String.valueOf(path)));
        }
        return (Map<String, Object>) source;
    }

    private static boolean is(Element node, String localName) {
        return XS.equals(node.getNamespaceURI()) && localName.equals(node.getLocalName());
    }

    /** Direct element children, including foreign-namespace appinfo markers. */
    private static List<Element> allChildElements(Element parent) {
        List<Element> result = new ArrayList<>();
        for (Node child = parent.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child instanceof Element element) result.add(element);
        }
        return result;
    }

    private static List<Element> elements(Element parent) {
        List<Element> result = new ArrayList<>();
        for (Node child = parent.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child instanceof Element element && XS.equals(element.getNamespaceURI())) result.add(element);
        }
        return result;
    }

    private static Element first(Element parent, String localName) {
        for (var element : elements(parent)) if (is(element, localName)) return element;
        return null;
    }
}
