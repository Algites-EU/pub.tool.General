package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.common.AIcCodegenNamingProfileResolver;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalType;
import eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1;
import java.io.StringReader;
import java.net.URI;
import java.util.*;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

/**
 * Independent lookup-only canonical declaration graph for verified schema
 * dependencies. Source aliases are indexed before canonical materialization.
 * Nodes keep symbolic reference and inheritance identities; linking them to
 * primary declarations is a separate operation. No dependency is emitted.
 */
public final class AIcDefsCodegenCanonicalDependencyRegistry {
    private record Origin(String resource, String pointer) {}
    private List<AIcDefsCanonicalType> merged;
    private AIcDefsCodegenCanonicalIdentityIndex identityIndex;
    private Map<String,AIcDefsCodegenCanonicalIdentityIndex.TypeKey> identityKeys;
    private AIcDefsCodegenSemanticIdentity.IdentityKind identityKind = AIcDefsCodegenSemanticIdentity.IdentityKind.SCHEMA_NAMESPACE_ID_OR_FOLDER_PATH;
    private final AIcCodegenNamingProfileResolver.Profile naming;
    private final Set<String> externalXsdTypes;
    private final Map<String,String> xsdDocuments;
    private final Map<String,Map<String,Object>> scalarSchemas;
    private final Map<String,AIcdDefsCodegenSourceDocument> documents = new LinkedHashMap<>();
    private final Map<String,List<AIcDefsCanonicalType>> declarations = new LinkedHashMap<>();
    private Map<String,Set<Origin>> aliases;

    public AIcDefsCodegenCanonicalDependencyRegistry(AIcCodegenNamingProfileResolver.Profile naming,
            List<AIcdDefsCodegenSourceDocument> dependencies, List<AIcdDefsCodegenSourceDocument> primary,
            Set<String> externalXsdTypes, Map<String,String> externalXsdDocuments,
            Map<String,Map<String,Object>> scalarSchemas) {
        this(naming, dependencies, primary, externalXsdTypes, externalXsdDocuments, scalarSchemas, false);
    }

    private final boolean ignoreUnsupportedSchemaKeywords;

    public AIcDefsCodegenCanonicalDependencyRegistry(AIcCodegenNamingProfileResolver.Profile aNaming,
            List<AIcdDefsCodegenSourceDocument> aDependencies, List<AIcdDefsCodegenSourceDocument> aPrimary,
            Set<String> aExternalXsdTypes, Map<String,String> aExternalXsdDocuments,
            Map<String,Map<String,Object>> aScalarSchemas, boolean aIgnoreUnsupported) {
        ignoreUnsupportedSchemaKeywords = aIgnoreUnsupported;
        this.naming = Objects.requireNonNull(aNaming);
        this.externalXsdTypes = Set.copyOf(aExternalXsdTypes);
        this.xsdDocuments = new LinkedHashMap<>(aExternalXsdDocuments);
        this.scalarSchemas = Map.copyOf(aScalarSchemas);
        var primaryResources = new HashSet<String>();
        var primaryJsonIds = new HashSet<String>();
        var seenJson = new LinkedHashMap<List<String>, AIcdDefsCodegenSourceDocument>();
        for (var doc : aPrimary) {
            var locKey = doc.effectiveSchemaIdentity();
            if (locKey != null) AIcDefsCodegenCanonicalIdentityIndex.registerSchema(schemaKeys, locKey);
            primaryResources.add(doc.resource());
            if (doc.kind() != AIngSourceInputKind_1.XMLDEFS && schema(doc).get("$id") instanceof String id) primaryJsonIds.add(id);
        }
        for (var doc : aDependencies) register(doc, primaryResources, primaryJsonIds, seenJson);
        aExternalXsdDocuments.forEach((resource, content) -> register(
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.XMLDEFS, resource, content),
                primaryResources, primaryJsonIds, seenJson));
        aScalarSchemas.forEach((resource, content) -> {
            if (!resource.contains("#") && !documents.containsKey(resource))
                register(new AIcdDefsCodegenSourceDocument(jsonKind(resource), resource, content),
                        primaryResources, primaryJsonIds, seenJson);
        });
    }

    private final Map<AIcDefsCodegenCanonicalIdentityIndex.SchemaKey,AIcDefsCodegenCanonicalIdentityIndex.SchemaKey> schemaKeys = new LinkedHashMap<>();

    private static AIngSourceInputKind_1 jsonKind(String resource) {
        return resource.endsWith(".yamldef.schema.json") ? AIngSourceInputKind_1.YAMLDEFS
                : AIngSourceInputKind_1.JSONDEFS;
    }

    private void register(AIcdDefsCodegenSourceDocument doc, Set<String> primary,
            Set<String> primaryJsonIds, Map<List<String>,AIcdDefsCodegenSourceDocument> seenJson) {
        var locKey = doc.effectiveSchemaIdentity();
        if (locKey != null) AIcDefsCodegenCanonicalIdentityIndex.registerSchema(schemaKeys, locKey);
        if (primary.contains(doc.resource())) return;
        if (doc.kind() == AIngSourceInputKind_1.XMLDEFS) {
            var locPrevious = xsdDocuments.putIfAbsent(doc.resource(), (String)doc.content());
            if (locPrevious != null && !locPrevious.equals(doc.content()))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                        AIsDefsCodegenDiagnosticIds.Error.E00745__CONFLICTING_DEPENDENCY_SOURCE, doc.resource()));
        } else if (schema(doc).get("$id") instanceof String uri) {
            if (primaryJsonIds.contains(uri)) return;
            var key = List.of(doc.kind().name(), uri);
            var prior = seenJson.get(key);
            if (prior != null && prior.content().equals(doc.content())) return;
            seenJson.put(key, doc);
        }
        var previous = documents.putIfAbsent(doc.resource(), doc);
        if (previous != null && (previous.kind() != doc.kind() || !previous.content().equals(doc.content())))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                    AIsDefsCodegenDiagnosticIds.Error.E00745__CONFLICTING_DEPENDENCY_SOURCE, doc.resource()));
    }

    /** Exact source resources, excluding the primary generation inputs. */
    public Set<String> resources() {
        return Collections.unmodifiableSet(documents.keySet());
    }

    @SuppressWarnings("unchecked")
    private static Map<String,Object> schema(AIcdDefsCodegenSourceDocument doc) {
        return (Map<String,Object>) doc.content();
    }

    /** Materialize a source once using the same canonical frontend as the primary graph. */
    public List<AIcDefsCanonicalType> declarations(String resource) {
        return declarations.computeIfAbsent(resource, key -> {
            var doc = Objects.requireNonNull(documents.get(key), key);
            var frontend = new AIcDefsCodegenCanonicalSchemaFrontend(naming, externalXsdTypes,
                    xsdDocuments, scalarSchemas, ignoreUnsupportedSchemaKeywords);
            for (var source : documents.values())
                if (source.kind() != AIngSourceInputKind_1.XMLDEFS)
                    frontend.registerJsonSchema(schema(source), source.resource());
            try {
                return List.copyOf(frontend.loadDocument(doc,
                        AIcDefsCodegenSemanticIdentity.schemaKey(doc, identityKind)));
            } catch (IllegalArgumentException | UnsupportedOperationException ex) {
                throw new IllegalArgumentException(key + ": " + ex.getMessage(), ex);
            }
        });
    }

    private static void add(Map<String,Set<Origin>> aliases, String alias, String resource, String pointer) {
        if (!alias.isEmpty()) aliases.computeIfAbsent(alias, k -> new LinkedHashSet<>())
                .add(new Origin(resource, pointer));
    }

    private static void indexXml(Map<String,Set<Origin>> aliases, AIcdDefsCodegenSourceDocument doc) {
        try {
            var factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setXIncludeAware(false);
            var root = factory.newDocumentBuilder().parse(new InputSource(new StringReader((String)doc.content()))).getDocumentElement();
            String ns = root.getAttribute("targetNamespace");
            for (var child = root.getFirstChild(); child != null; child = child.getNextSibling()) {
                if (!(child instanceof Element el) || !XMLConstants.W3C_XML_SCHEMA_NS_URI.equals(el.getNamespaceURI())) continue;
                String tag = el.getLocalName(), name = el.getAttribute("name");
                if (name.isEmpty() || !Set.of("complexType", "simpleType", "element", "group").contains(tag)) continue;
                String qname = (ns.isEmpty() ? "" : "{" + ns + "}") + name;
                String symbol = "xml:" + (tag.equals("element") ? "element" : tag.equals("group") ? "group" : "type") + ":" + qname;
                add(aliases, symbol, doc.resource(), symbol);
                if (!Set.of("element", "group").contains(tag)) add(aliases, qname, doc.resource(), symbol);
            }
        } catch (Exception ex) {
            throw new IllegalArgumentException(doc.resource() + ": " + ex.getMessage(), ex);
        }
    }

    private static String value(Map<?,?> map, String key, String fallback) {
        var result = map.get(key);
        return result == null ? fallback : result.toString();
    }

    private static void indexJson(Map<String,Set<Origin>> aliases, AIcdDefsCodegenSourceDocument doc) {
        var source = schema(doc);
        String resource = doc.resource(), base = value(source, "$id", resource).replaceFirst("#$", "");
        var definitions = new LinkedHashMap<String,Object>();
        definitions.put("#", source);
        for (String container : List.of("$defs", "definitions"))
            if (source.get(container) instanceof Map<?,?> defs)
                defs.forEach((name, val) -> definitions.put("#/" + container + "/" +
                        name.toString().replace("~", "~0").replace("/", "~1"), val));
        for (var entry : definitions.entrySet()) {
            String pointer = entry.getKey();
            if (!(entry.getValue() instanceof Map<?,?> declaration)) continue;
            for (String origin : new LinkedHashSet<>(List.of(resource, base))) {
                add(aliases, origin + pointer, resource, pointer);
                if (pointer.equals("#")) add(aliases, origin, resource, pointer);
                if (declaration.get("$anchor") instanceof String anchor)
                    add(aliases, origin + "#" + anchor, resource, pointer);
            }
            if (!pointer.equals("#") && declaration.get("$id") instanceof String id)
                add(aliases, URI.create(base).resolve(id).toString(), resource, pointer);
        }
    }

    private void index() {
        var index = new LinkedHashMap<String,Set<Origin>>();
        for (var doc : documents.values()) {
            if (doc.kind() == AIngSourceInputKind_1.XMLDEFS) indexXml(index, doc);
            else indexJson(index, doc);
        }
        aliases = index;
    }

    public AIcDefsCodegenCanonicalDependencyRegistry withIdentityKind(AIcDefsCodegenSemanticIdentity.IdentityKind kind) {
        if (merged != null) throw new IllegalStateException("Registry already materialized");
        identityKind = Objects.requireNonNull(kind);
        return this;
    }

    private List<AIcDefsCanonicalType> canonicalTypes() {
        if (merged == null) {
            var roots = documents.keySet().stream().flatMap(resource -> declarations(resource).stream()).toList();
            var locSchemas = new LinkedHashMap<String,AIcDefsCodegenCanonicalIdentityIndex.SchemaKey>();
            for (var doc : documents.values()) {
                var locKey = AIcDefsCodegenSemanticIdentity.schemaKey(doc, identityKind);
                locSchemas.put(doc.resource(), schemaKeys.getOrDefault(locKey, locKey));
            }
            var locMerge = AIcDefsCodegenCanonicalModelMerger.mergeStructured(
                    roots, locSchemas, Map.of());
            merged = locMerge.types();
            identityKeys = locMerge.keys();
        }
        return merged;
    }

    private AIcDefsCodegenCanonicalIdentityIndex structuredIndex() {
        if (identityIndex == null) {
            var locRoots = canonicalTypes();
            identityIndex = new AIcDefsCodegenCanonicalIdentityIndex(locRoots, identityKeys);
        }
        return identityIndex;
    }

    /** Obtain the existing structured key for an actually registered source alias. */
    public AIcDefsCodegenCanonicalIdentityIndex.TypeKey identityKey(String aAlias) {
        if (aliases == null) index();
        if (!aliases.containsKey(aAlias)) return null;
        return resolve(aAlias)
                .map(type -> identityKeys.get(type.identity())).orElse(null);
    }

    public Optional<AIcDefsCanonicalType> resolveType(AIcDefsCodegenCanonicalIdentityIndex.TypeKey aIdentity) {
        return structuredIndex().resolveType(aIdentity);
    }

    public Optional<AIcDefsCanonicalType> resolve(String identity) {
        return resolve(identity, null);
    }

    /** Resolve source aliases to shared canonical declarations. */
    public Optional<AIcDefsCanonicalType> resolve(String identity, AIngSourceInputKind_1 kind) {
        if (aliases == null) index();
        var origins = aliases.getOrDefault(identity, Set.of());
        var matches = new LinkedHashMap<AIcDefsCodegenCanonicalIdentityIndex.TypeKey,AIcDefsCanonicalType>();
        for (var type : canonicalTypes()) {
            for (var entry : type.sourceBindings().entrySet()) {
                if (kind != null && entry.getKey() != kind) continue;
                if (identity.equals(type.identity())
                        || entry.getValue().stream().anyMatch(b -> b.referenceIdentities().contains(identity)
                        || origins.contains(new Origin(b.sourceResource(), b.sourcePointer()))
                        || origins.stream().anyMatch(o -> o.resource().equals(b.sourceResource()) && b.referenceIdentities().contains(o.pointer()))))
                    matches.put(identityKeys.get(type.identity()), type);
            }
        }
        if (matches.size() > 1)
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                    AIsDefsCodegenDiagnosticIds.Error.E00731__AMBIGUOUS_TYPE_REFERENCE,
                    "External dependency registry", identity, matches.keySet().toString()));
        return matches.values().stream().findFirst();
    }
}
