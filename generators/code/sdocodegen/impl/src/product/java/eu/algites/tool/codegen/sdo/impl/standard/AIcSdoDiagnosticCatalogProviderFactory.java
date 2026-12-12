package eu.algites.tool.codegen.sdo.impl.standard;

import java.util.Set;
import eu.algites.lib.diagnostic.catalog.*;
import eu.algites.lib.factory.cpdiscovery.*;

/** Catalog provider for sdo code generation diagnostics. */
@AIaCategoryProviderFactory(providerId = "algites-default", categories = {"ALG-CDG-SDO-ERR", "ALG-CDG-SDO-WRN", "ALG-CDG-SDO-INF", "ALG-CDG-SDO-DBG", "ALG-CDG-SDO-TRC", "ALG-CDG-SDO-FTL"})
public final class AIcSdoDiagnosticCatalogProviderFactory implements AIiDiagnosticCatalogProviderFactory {
    private static final Set<String> CATEGORIES = Set.of("ALG-CDG-SDO-ERR", "ALG-CDG-SDO-WRN", "ALG-CDG-SDO-INF", "ALG-CDG-SDO-DBG", "ALG-CDG-SDO-TRC", "ALG-CDG-SDO-FTL");
    @Override public Class<AIiDiagnosticCatalog> getImplementationInterfaceType() { return AIiDiagnosticCatalog.class; }
    @Override public Class<AIiCategoryProviderResolutionContext> getContextInterfaceType() { return AIiCategoryProviderResolutionContext.class; }
    @Override public AIiDiagnosticCatalog createInstance(String aCategory, AIiCategoryProviderResolutionContext aContext) {
        if (!CATEGORIES.contains(aCategory)) throw new IllegalArgumentException("Unsupported diagnostic catalog category: " + aCategory);
        String locResource = "/eu/algites/tool/codegen/sdo/diagnostic/catalog-" + eu.algites.tool.codegen.common.AIsCatalogDiagnostics.catalogLevel(aCategory) + ".yml";
        return AIsDiagnosticCatalogLoader.load(getClass().getResource(locResource), aCategory);
    }
}
