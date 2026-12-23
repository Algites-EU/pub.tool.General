package eu.algites.tool.codegen.profile.standardpostfix;

import eu.algites.lib.factory.cpdiscovery.*;
import eu.algites.lib.naming.convention.AIiNameConventionCatalog;
import eu.algites.lib.naming.convention.AIiNameConventionCatalogProviderFactory;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

/** Discovers and shares initialized, context-independent naming catalogs. */
@AIaCategoryProviderFactory(providerId = "standardpostfix", categories = {"java:defscodegen", "python:defscodegen", "java:sdocodegen", "python:sdocodegen"})
public final class AIcStandardPostfixCodegenNameConventionCatalogProviderFactory implements AIiNameConventionCatalogProviderFactory<AIiNameConventionCatalog, AIiCategoryProviderResolutionContext> {
    private final Map<String, AIiNameConventionCatalog> catalogs = new HashMap<>();

    public Class<AIiNameConventionCatalog> getImplementationInterfaceType() { return AIiNameConventionCatalog.class; }
    public Class<AIiCategoryProviderResolutionContext> getContextInterfaceType() { return AIiCategoryProviderResolutionContext.class; }

    public synchronized AIiNameConventionCatalog createInstance(String aCategory, AIiCategoryProviderResolutionContext aContext) {
        if (!Set.of("java:defscodegen", "python:defscodegen", "java:sdocodegen", "python:sdocodegen").contains(aCategory))
            throw new IllegalArgumentException(aCategory);
        return catalogs.computeIfAbsent(aCategory, locCategory -> {
            String locTechnology = locCategory;
            var locCatalog = new AIcStandardPostfixCodegenNameConventionCatalog(locTechnology);
            try { locCatalog.initializeCatalog(); }
            catch (IOException locException) { throw new UncheckedIOException(locException); }
            return locCatalog;
        });
    }
}
