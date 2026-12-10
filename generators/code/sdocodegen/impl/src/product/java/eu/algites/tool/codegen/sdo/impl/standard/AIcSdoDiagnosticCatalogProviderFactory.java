package eu.algites.tool.codegen.sdo.impl.standard;

import java.util.Set;
import eu.algites.lib.diagnostic.catalog.*;
import eu.algites.lib.factory.cpdiscovery.*;

/** Catalog provider for sdo code generation diagnostics. */
@AIaCategoryProviderFactory(providerId = "algites-default", categories = {"algites-codegen-sdo-error", "algites-codegen-sdo-warning", "algites-codegen-sdo-info", "algites-codegen-sdo-debug", "algites-codegen-sdo-trace"})
public final class AIcSdoDiagnosticCatalogProviderFactory implements AIiDiagnosticCatalogProviderFactory {
    private static final Set<String> CATEGORIES = Set.of("algites-codegen-sdo-error", "algites-codegen-sdo-warning", "algites-codegen-sdo-info", "algites-codegen-sdo-debug", "algites-codegen-sdo-trace");
    @Override public Class<AIiDiagnosticCatalog> getImplementationInterfaceType() { return AIiDiagnosticCatalog.class; }
    @Override public Class<AIiCategoryProviderResolutionContext> getContextInterfaceType() { return AIiCategoryProviderResolutionContext.class; }
    @Override public AIiDiagnosticCatalog createInstance(String aCategory, AIiCategoryProviderResolutionContext aContext) {
        if (!CATEGORIES.contains(aCategory)) throw new IllegalArgumentException("Unsupported diagnostic catalog category: " + aCategory);
        String locResource = "/eu/algites/tool/codegen/sdo/diagnostic/catalog-" + aCategory.substring(aCategory.lastIndexOf('-') + 1) + ".yml";
        return AIsDiagnosticCatalogLoader.load(getClass().getResource(locResource), aCategory);
    }
}
