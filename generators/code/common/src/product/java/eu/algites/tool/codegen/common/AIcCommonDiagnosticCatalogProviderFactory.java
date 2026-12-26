package eu.algites.tool.codegen.common;

import eu.algites.lib.diagnostic.AInDiagnosticSeverity;

import java.util.Set;
import eu.algites.lib.diagnostic.catalog.*;
import eu.algites.lib.factory.cpdiscovery.*;

/** Catalog provider for common code generation diagnostics. */
@AIaCategoryProviderFactory(providerId = "algites-default", categories = {"ALG-CDG-CMN-ERR", "ALG-CDG-CMN-WRN", "ALG-CDG-CMN-INF", "ALG-CDG-CMN-DBG", "ALG-CDG-CMN-TRC", "ALG-CDG-CMN-FTL"})
public final class AIcCommonDiagnosticCatalogProviderFactory implements AIiDiagnosticCatalogProviderFactory {
    private static final Set<String> CATEGORIES = Set.of("ALG-CDG-CMN-" + AInDiagnosticSeverity.ERROR.getCode(), "ALG-CDG-CMN-" + AInDiagnosticSeverity.WARNING.getCode(), "ALG-CDG-CMN-" + AInDiagnosticSeverity.INFO.getCode(), "ALG-CDG-CMN-" + AInDiagnosticSeverity.DEBUG.getCode(), "ALG-CDG-CMN-" + AInDiagnosticSeverity.TRACE.getCode(), "ALG-CDG-CMN-" + AInDiagnosticSeverity.FATAL.getCode());
    @Override public Class<AIiDiagnosticCatalog> getImplementationInterfaceType() { return AIiDiagnosticCatalog.class; }
    @Override public Class<AIiCategoryProviderResolutionContext> getContextInterfaceType() { return AIiCategoryProviderResolutionContext.class; }
    @Override public AIiDiagnosticCatalog createInstance(String aCategory, AIiCategoryProviderResolutionContext aContext) {
        if (!CATEGORIES.contains(aCategory)) throw new IllegalArgumentException("Unsupported diagnostic catalog category: " + aCategory);
        String locResource = "/eu/algites/tool/codegen/common/diagnostic/catalog-" + AInDiagnosticSeverity.fromCode(aCategory.substring(aCategory.lastIndexOf('-') + 1)).getDefaultCatalogFileNamePostfix() + ".yml";
        return AIsDiagnosticCatalogLoader.load(getClass().getResource(locResource), aCategory);
    }
}
