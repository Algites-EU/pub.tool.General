package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.lib.diagnostic.AInDiagnosticSeverity;

import java.util.Set;
import eu.algites.lib.diagnostic.catalog.*;
import eu.algites.lib.factory.cpdiscovery.*;

/** Catalog provider for defs code generation diagnostics. */
@AIaCategoryProviderFactory(providerId = "algites-default", categories = {"ALG-CDG-DEFS-ERR", "ALG-CDG-DEFS-WRN", "ALG-CDG-DEFS-INF", "ALG-CDG-DEFS-DBG", "ALG-CDG-DEFS-TRC", "ALG-CDG-DEFS-FTL"})
public final class AIcDefsDiagnosticCatalogProviderFactory implements AIiDiagnosticCatalogProviderFactory {
    private static final Set<String> CATEGORIES = Set.of("ALG-CDG-DEFS-" + AInDiagnosticSeverity.ERROR.getCode(), "ALG-CDG-DEFS-" + AInDiagnosticSeverity.WARNING.getCode(), "ALG-CDG-DEFS-" + AInDiagnosticSeverity.INFO.getCode(), "ALG-CDG-DEFS-" + AInDiagnosticSeverity.DEBUG.getCode(), "ALG-CDG-DEFS-" + AInDiagnosticSeverity.TRACE.getCode(), "ALG-CDG-DEFS-" + AInDiagnosticSeverity.FATAL.getCode());
    @Override public Class<AIiDiagnosticCatalog> getImplementationInterfaceType() { return AIiDiagnosticCatalog.class; }
    @Override public Class<AIiCategoryProviderResolutionContext> getContextInterfaceType() { return AIiCategoryProviderResolutionContext.class; }
    @Override public AIiDiagnosticCatalog createInstance(String aCategory, AIiCategoryProviderResolutionContext aContext) {
        if (!CATEGORIES.contains(aCategory)) throw new IllegalArgumentException("Unsupported diagnostic catalog category: " + aCategory);
        String locResource = "/eu/algites/tool/codegen/defs/diagnostic/catalog-" + AInDiagnosticSeverity.fromCode(aCategory.substring(aCategory.lastIndexOf('-') + 1)).getDefaultCatalogFileNamePostfix() + ".yml";
        return AIsDiagnosticCatalogLoader.load(getClass().getResource(locResource), aCategory);
    }
}
