package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.lib.naming.convention.AIiNameComponentValue;
import eu.algites.lib.naming.convention.AIcdMultipleNameComponentValue;
import eu.algites.lib.naming.convention.AIiNameConventionCatalog;
import eu.algites.lib.factory.cpdiscovery.AIsCategoryProviderDiscovery;
import eu.algites.lib.naming.convention.AIiNameConventionCatalogProviderFactory;
import eu.algites.lib.naming.convention.AIcdNameConventionProviderResolutionContext;

import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;
import eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1;
import java.io.IOException;
import java.io.StringReader;
import java.util.List;
import java.util.Map;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.xml.sax.InputSource;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/** Extracts identity components using naming conventions, never URI heuristics. */
public final class AIcDefsCodegenSchemaIdentity {
    public static final String STANDARD_PROFILE = "standard-schema-identity_1";
    private static final String XML_METADATA_NAMESPACE = "https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/lib/common/defs/vocabulary_1.xmlmetadef.xsd";
    private static final String SOURCE_LOCATION_ELEMENT = "x-algites-schema-source-location";
    private AIcDefsCodegenSchemaIdentity() {}

    /** Read the optional official document location from its root XSD appinfo only. */
    public static String declaredXmlSchemaSourceLocation(String aContent) {
        try {
            var locFactory = DocumentBuilderFactory.newInstance();
            locFactory.setNamespaceAware(true);
            locFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            locFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            locFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            var locRoot = locFactory.newDocumentBuilder().parse(new InputSource(new StringReader(aContent))).getDocumentElement();
            String locLocation = null;
            if (!isElement(locRoot, XMLConstants.W3C_XML_SCHEMA_NS_URI, "schema")) return null;
            for (Node locAnnotation = locRoot.getFirstChild(); locAnnotation != null; locAnnotation = locAnnotation.getNextSibling()) {
                if (!isElement(locAnnotation, XMLConstants.W3C_XML_SCHEMA_NS_URI, "annotation")) continue;
                for (Node locAppinfo = locAnnotation.getFirstChild(); locAppinfo != null; locAppinfo = locAppinfo.getNextSibling()) {
                    if (!isElement(locAppinfo, XMLConstants.W3C_XML_SCHEMA_NS_URI, "appinfo")) continue;
                    for (Node locMarker = locAppinfo.getFirstChild(); locMarker != null; locMarker = locMarker.getNextSibling()) {
                        if (!isElement(locMarker, XML_METADATA_NAMESPACE, SOURCE_LOCATION_ELEMENT)) continue;
                        if (locLocation != null || ((Element) locMarker).getElementsByTagName("*").getLength() != 0)
                            throw new IllegalArgumentException("Expected one simple " + SOURCE_LOCATION_ELEMENT);
                        String locValue = locMarker.getTextContent().strip();
                        var locUri = java.net.URI.create(locValue);
                        if (!locUri.isAbsolute() || locUri.getRawFragment() != null)
                            throw new IllegalArgumentException("Expected an absolute schema source location without a fragment");
                        locLocation = locValue;
                    }
                }
            }
            return locLocation;
        } catch (Exception aError) {
            throw new IllegalArgumentException("Invalid " + SOURCE_LOCATION_ELEMENT + ": " + aError.getMessage(), aError);
        }
    }

    private static boolean isElement(Node aNode, String aNamespace, String aName) {
        return aNode instanceof Element && aNamespace.equals(aNode.getNamespaceURI()) && aName.equals(aNode.getLocalName());
    }

    /** Read the declared official location for any source format, independently of its identifier. */
    public static String declaredSchemaSourceLocation(AIngSourceInputKind_1 aKind, Object aContent) {
        if (aKind == AIngSourceInputKind_1.XMLDEFS) return declaredXmlSchemaSourceLocation((String) aContent);
        if (!(aContent instanceof Map<?, ?> locMap) || !locMap.containsKey(SOURCE_LOCATION_ELEMENT)) return null;
        if (!(locMap.get(SOURCE_LOCATION_ELEMENT) instanceof String locText))
            throw new IllegalArgumentException("Expected a string " + SOURCE_LOCATION_ELEMENT);
        var locUri = java.net.URI.create(locText);
        if (!locUri.isAbsolute() || locUri.getRawFragment() != null)
            throw new IllegalArgumentException("Expected an absolute schema source location without a fragment");
        return locText;
    }

    /** Exact, document-level source identifier; absent when no identifier is declared. */
    public static String declaredSchemaId(AIngSourceInputKind_1 aKind, Object aContent) {
        Object locValue;
        if (aKind == AIngSourceInputKind_1.XMLDEFS) {
            try {
                var locFactory = DocumentBuilderFactory.newInstance();
                locFactory.setNamespaceAware(true);
                locFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                locFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
                locFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
                var locRoot = locFactory.newDocumentBuilder().parse(new InputSource(new StringReader((String) aContent))).getDocumentElement();
                if (!isElement(locRoot, XMLConstants.W3C_XML_SCHEMA_NS_URI, "schema"))
                    throw new IllegalArgumentException("Expected an XML Schema root element");
                locValue = locRoot.getAttribute("targetNamespace");
            } catch (Exception aError) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                        AIsDefsCodegenDiagnosticIds.Error.E00676__INVALID_XSD_IDENTITY), aError);
            }
        } else locValue = ((Map<?,?>) aContent).get("$id");
        if (locValue == null || "".equals(locValue)) return null;
        if (!(locValue instanceof String locText) || locText.isBlank())
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                    AIsDefsCodegenDiagnosticIds.Error.E00746__INVALID_SCHEMA_IDENTITY,
                    "<source>", String.valueOf(locValue), "<none>", "The declared schema identifier must be a nonempty string"));
        return locText;
    }

    private static volatile AIiNameConventionCatalog<?> standard;
    /** Resolve the standalone standard schema identity catalog without merging a language profile. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static synchronized AIiNameConventionCatalog<?> standardCatalog() throws IOException {
        if (standard == null) {
            var locSource = AIcDefsCodegenSchemaIdentity.class.getClassLoader().getResource(
                    "eu/algites/lib/naming/convention/sourcecode/standard-schema-identity-conventions.yml");
            if (locSource == null) throw new IOException("Missing standard schema identity catalog");
            standard = (AIiNameConventionCatalog<?>) AIsCategoryProviderDiscovery.getRegistry().getInstance(
                    (Class) AIiNameConventionCatalogProviderFactory.class, "source-structure", "standard",
                    new AIcdNameConventionProviderResolutionContext(locSource, null, null));
        }
        return standard;
    }

    public static AIcDefsCodegenCanonicalIdentityIndex.SchemaKey extract(
            AIngSourceInputKind_1 aKind, Object aContent, String aResource,
            AIiNameConventionCatalog<?> aCatalog, String aProfile) {
        return extract(aKind, aContent, aResource, aCatalog, aProfile, null, null);
    }

    /** Resolve the declared identifier first, or the configured source location. */
    public static AIcDefsCodegenCanonicalIdentityIndex.SchemaKey extract(
            AIngSourceInputKind_1 aKind, Object aContent, String aResource,
            AIiNameConventionCatalog<?> aCatalog, String aProfile,
            String aSourceLocation, String aLocationProfile) {
        String locRaw = aProfile != null
                ? declaredSchemaId(aKind, aContent) : null;
        String locProfile = aProfile;
        if (locRaw == null && aLocationProfile != null) {
            String locDeclared = declaredSchemaSourceLocation(aKind, aContent);
            locRaw = locDeclared == null ? aSourceLocation : locDeclared;
            locProfile = aLocationProfile;
            if (locRaw == null || locRaw.isBlank())
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                        AIsDefsCodegenDiagnosticIds.Error.E00746__INVALID_SCHEMA_IDENTITY,
                        aResource, String.valueOf(locRaw), locProfile, "Missing schema source location"));
        }
        return extractDeclared(locRaw, aResource, aCatalog, locProfile);
    }

    /** Resolve an already extracted document-level identifier or source location. */
    public static AIcDefsCodegenCanonicalIdentityIndex.SchemaKey extractDeclared(
            String aRaw, String aResource, AIiNameConventionCatalog<?> aCatalog, String aProfile) {
        String locRaw = aRaw, locProfile = aProfile;
        if (locRaw == null || locProfile == null) return null;
        try {
            var locValues = (aCatalog == null || STANDARD_PROFILE.equals(locProfile) ? standardCatalog() : aCatalog).extractVariableValuesFromName(locProfile, "schema_identity", locRaw);
            var locPath = locValues.get("schemaPath");
            if (locPath != null && !(locPath instanceof AIcdMultipleNameComponentValue))
                throw new IllegalArgumentException("schemaPath must be a multiple name component value");
            return new AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(
                    AIiNameComponentValue.singleValueOrNull(locValues, "schemaPathPrefix"),
                    locPath == null ? List.of() : ((AIcdMultipleNameComponentValue) locPath).getValues(),
                    AIiNameComponentValue.requireSingleValue(locValues, "schemaName"),
                    AIiNameComponentValue.singleValueOrNull(locValues, "schemaVersion"));
        } catch (RuntimeException | IOException aError) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                    AIsDefsCodegenDiagnosticIds.Error.E00746__INVALID_SCHEMA_IDENTITY,
                    aResource, locRaw, locProfile, String.valueOf(aError.getMessage())), aError);
        }
    }
}
