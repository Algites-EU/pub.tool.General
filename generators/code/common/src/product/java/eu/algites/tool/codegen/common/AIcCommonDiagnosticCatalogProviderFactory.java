package eu.algites.tool.codegen.common;

import java.util.Set;
import eu.algites.lib.diagnostic.catalog.*;
import eu.algites.lib.factory.cpdiscovery.*;

/** Catalog provider for common code generation diagnostics. */
@AIaCategoryProviderFactory(providerId = "algites-default", categories = {"algites-codegen-common-error", "algites-codegen-common-warning", "algites-codegen-common-info", "algites-codegen-common-debug", "algites-codegen-common-trace"})
public final class AIcCommonDiagnosticCatalogProviderFactory implements AIiDiagnosticCatalogProviderFactory {
    private static final Set<String> CATEGORIES = Set.of("algites-codegen-common-error", "algites-codegen-common-warning", "algites-codegen-common-info", "algites-codegen-common-debug", "algites-codegen-common-trace");
    @Override public Class<AIiDiagnosticCatalog> getImplementationInterfaceType() { return AIiDiagnosticCatalog.class; }
    @Override public Class<AIiCategoryProviderResolutionContext> getContextInterfaceType() { return AIiCategoryProviderResolutionContext.class; }
    @Override public AIiDiagnosticCatalog createInstance(String aCategory, AIiCategoryProviderResolutionContext aContext) {
        if (!CATEGORIES.contains(aCategory)) throw new IllegalArgumentException("Unsupported diagnostic catalog category: " + aCategory);
        String locResource = "/eu/algites/tool/codegen/common/diagnostic/catalog-" + aCategory.substring(aCategory.lastIndexOf('-') + 1) + ".yml";
        return AIsDiagnosticCatalogLoader.load(getClass().getResource(locResource), aCategory);
    }
}
