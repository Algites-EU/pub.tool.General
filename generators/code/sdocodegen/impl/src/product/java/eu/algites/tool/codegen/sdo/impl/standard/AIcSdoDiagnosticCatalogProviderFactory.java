package eu.algites.tool.codegen.sdo.impl.standard;

import eu.algites.lib.diagnostic.AInDiagnosticSeverity;

import java.util.Set;
import eu.algites.lib.diagnostic.catalog.*;
import eu.algites.lib.factory.cpdiscovery.*;

/** Catalog provider for sdo code generation diagnostics. */
@AIaCategoryProviderFactory(providerId = "algites-default", categories = {"ALG-CDG-SDO-ERR", "ALG-CDG-SDO-WRN", "ALG-CDG-SDO-INF", "ALG-CDG-SDO-DBG", "ALG-CDG-SDO-TRC", "ALG-CDG-SDO-FTL"})
public final class AIcSdoDiagnosticCatalogProviderFactory implements AIiDiagnosticCatalogProviderFactory {
    private static final Set<String> CATEGORIES = Set.of("ALG-CDG-SDO-" + AInDiagnosticSeverity.ERROR.getCode(), "ALG-CDG-SDO-" + AInDiagnosticSeverity.WARNING.getCode(), "ALG-CDG-SDO-" + AInDiagnosticSeverity.INFO.getCode(), "ALG-CDG-SDO-" + AInDiagnosticSeverity.DEBUG.getCode(), "ALG-CDG-SDO-" + AInDiagnosticSeverity.TRACE.getCode(), "ALG-CDG-SDO-" + AInDiagnosticSeverity.FATAL.getCode());
    @Override public Class<AIiDiagnosticCatalog> getImplementationInterfaceType() { return AIiDiagnosticCatalog.class; }
    @Override public Class<AIiCategoryProviderResolutionContext> getContextInterfaceType() { return AIiCategoryProviderResolutionContext.class; }
    @Override public AIiDiagnosticCatalog createInstance(String aCategory, AIiCategoryProviderResolutionContext aContext) {
        if (!CATEGORIES.contains(aCategory)) throw new IllegalArgumentException("Unsupported diagnostic catalog category: " + aCategory);
        String locResource = "/eu/algites/tool/codegen/sdo/diagnostic/catalog-" + AInDiagnosticSeverity.fromCode(aCategory.substring(aCategory.lastIndexOf('-') + 1)).getDefaultCatalogFileNamePostfix() + ".yml";
        return AIsDiagnosticCatalogLoader.load(getClass().getResource(locResource), aCategory);
    }
}
