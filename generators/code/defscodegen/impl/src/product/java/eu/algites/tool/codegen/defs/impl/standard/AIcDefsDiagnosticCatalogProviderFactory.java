package eu.algites.tool.codegen.defs.impl.standard;

import java.util.Set;
import eu.algites.lib.diagnostic.catalog.*;
import eu.algites.lib.factory.cpdiscovery.*;

/** Catalog provider for defs code generation diagnostics. */
@AIaCategoryProviderFactory(providerId = "algites-default", categories = {"algites-codegen-defs-error", "algites-codegen-defs-warning", "algites-codegen-defs-info", "algites-codegen-defs-debug", "algites-codegen-defs-trace"})
public final class AIcDefsDiagnosticCatalogProviderFactory implements AIiDiagnosticCatalogProviderFactory {
    private static final Set<String> CATEGORIES = Set.of("algites-codegen-defs-error", "algites-codegen-defs-warning", "algites-codegen-defs-info", "algites-codegen-defs-debug", "algites-codegen-defs-trace");
    @Override public Class<AIiDiagnosticCatalog> getImplementationInterfaceType() { return AIiDiagnosticCatalog.class; }
    @Override public Class<AIiCategoryProviderResolutionContext> getContextInterfaceType() { return AIiCategoryProviderResolutionContext.class; }
    @Override public AIiDiagnosticCatalog createInstance(String aCategory, AIiCategoryProviderResolutionContext aContext) {
        if (!CATEGORIES.contains(aCategory)) throw new IllegalArgumentException("Unsupported diagnostic catalog category: " + aCategory);
        String locResource = "/eu/algites/tool/codegen/defs/diagnostic/catalog-" + aCategory.substring(aCategory.lastIndexOf('-') + 1) + ".yml";
        return AIsDiagnosticCatalogLoader.load(getClass().getResource(locResource), aCategory);
    }
}
