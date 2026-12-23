package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.lib.naming.convention.AIiNameComponentValue;
import eu.algites.lib.naming.convention.AIcdMultipleNameComponentValue;
import eu.algites.lib.naming.convention.impl.standard.AIcNameConventionCatalog;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;
import eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1;
import java.io.IOException;
import java.io.StringReader;
import java.util.List;
import java.util.Map;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.xml.sax.InputSource;

/** Extracts identity components using naming conventions, never URI heuristics. */
public final class AIcDefsCodegenSchemaIdentity {
    public static final String STANDARD_PROFILE = "standard-schema-identity_1";
    private AIcDefsCodegenSchemaIdentity() {}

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
                locValue = locFactory.newDocumentBuilder().parse(new InputSource(new StringReader((String) aContent)))
                        .getDocumentElement().getAttribute("targetNamespace");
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

    private static volatile AIcNameConventionCatalog standard;
    private static synchronized AIcNameConventionCatalog standardCatalog() throws IOException {
        if (standard == null) standard = AIcNameConventionCatalog.loadResource("standard-schema-identity-conventions.yml");
        return standard;
    }

    public static AIcDefsCodegenCanonicalIdentityIndex.SchemaKey extract(
            AIngSourceInputKind_1 aKind, Object aContent, String aResource,
            AIcNameConventionCatalog aCatalog, String aProfile) {
        String locRaw = declaredSchemaId(aKind, aContent);
        if (locRaw == null) return null;
        String locProfile = aProfile == null ? STANDARD_PROFILE : aProfile;
        try {
            var locValues = (aCatalog == null ? standardCatalog() : aCatalog).extractVariableValues(locProfile, "schema_identity", locRaw);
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
