package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.defs.impl.standard.model.*;
import eu.algites.tool.codegen.defs.model.*;
import eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1;
import java.util.Map;
import java.util.Objects;

/**
 * One source document to the canonical Defs compiler pipeline. The content is
 * namespace-aware XSD XML text for XMLDEFS, or a parsed string-keyed map of JSON
 * Schema/YAML Schema fields for JSONDEFS and YAMLDEFS. The resource identifies
 * the actual input file and remains attached to all source bindings.
 *
 * @param kind explicit source technology; never inferred from filename suffix
 * @param resource source URI or original source filename, nonempty
 * @param content XSD string for XMLDEFS or a parsed Map for JSONDEFS/YAMLDEFS
 * @param rootName type-local identifier extracted by the selected source filename naming convention
 * @param sourceVersion version extracted by the selected source filename naming convention
 * @author linhart1
 */
public record AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1 kind,
        String resource, Object content, String rootName, String sourceVersion, String semanticFolderPath,
        AIcDefsCodegenCanonicalIdentityIndex.SchemaKey schemaIdentityKey) {
    public AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1 aKind, String aResource, Object aContent,
            String aRootName, String aSourceVersion, String aSemanticFolderPath) {
        this(aKind, aResource, aContent, aRootName, aSourceVersion, aSemanticFolderPath, null);
    }
    public AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1 kind, String resource, Object content, String rootName, String sourceVersion) {
        this(kind, resource, content, rootName, sourceVersion, "");
    }

    /**
     * Create a source document for a direct frontend caller without a selected filename profile.
     * CLI production callers supply both parsed naming values explicitly.
     * @param kind source technology
     * @param resource exact source path
     * @param content typed schema content
     */
    public AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1 kind, String resource, Object content) {
        this(kind, resource, content, "", "");
    }

    /** Use the explicit identity convention result, or the standard profile by default. */
    public AIcDefsCodegenCanonicalIdentityIndex.SchemaKey effectiveSchemaIdentity() {
        return schemaIdentityKey != null ? schemaIdentityKey
                : AIcDefsCodegenSchemaIdentity.extract(kind, content, resource, null, null);
    }

    /**
     * Validates the source family, resource and representation before loading.
     *
     * @throws NullPointerException if kind, resource or content is null
     * @throws IllegalArgumentException if the resource or value type is inappropriate
     */
    public AIcdDefsCodegenSourceDocument {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(resource, "resource");
        Objects.requireNonNull(content, "content");
        Objects.requireNonNull(rootName, "rootName");
        Objects.requireNonNull(sourceVersion, "sourceVersion");
        Objects.requireNonNull(semanticFolderPath, "semanticFolderPath");
        if (resource.isBlank()) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00678__SOURCE_RESOURCE_CANNOT_BE_EMPTY));
        if (kind == AIngSourceInputKind_1.XMLDEFS) {
            if (!(content instanceof String)) {
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00679__XMLDEFS_REQUIRES_XSD_XML_SOURCE_TEXT));
            }
        } else if (!(content instanceof Map<?, ?>)) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00680__JSONDEFS_AND_YAMLDEFS_REQUIRE_PARSED_SOURCE_MAPS));
        }
    }
}
