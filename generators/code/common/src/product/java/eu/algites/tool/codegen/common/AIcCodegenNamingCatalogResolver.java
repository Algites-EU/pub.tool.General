package eu.algites.tool.codegen.common;

import eu.algites.lib.factory.cpdiscovery.AIsCategoryProviderDiscovery;
import eu.algites.lib.naming.convention.AIiNameConventionCatalog;
import eu.algites.lib.naming.convention.AIcdNameConventionProviderResolutionContext;
import eu.algites.lib.common.object.merging.AIngListMergeStrategy_1;
import eu.algites.lib.naming.convention.AIiNameConventionCatalogProviderFactory;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Resolves the selected standard naming provider and optional invocation-local definitions. */
public final class AIcCodegenNamingCatalogResolver {
    private AIcCodegenNamingCatalogResolver() { }

    /**
     * Resolve the default or sole provider for the category; custom sources override
     * only the catalog for this invocation. Relative paths are resolved against the
     * configuration location. No copies of classpath resources are made.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static AIiNameConventionCatalog<?> resolve(String aCategory, List<String> aSources, Path aBase)
            throws IOException {
        var locRegistry = AIsCategoryProviderDiscovery.getRegistry();
        AIiNameConventionCatalog<?> locStandard = (AIiNameConventionCatalog<?>) locRegistry.getInstance(
                (Class) AIiNameConventionCatalogProviderFactory.class, aCategory, null);
        List<URL> locUrls = new ArrayList<>();
        for (String locSource : aSources) {
            if (locSource.startsWith("classpath:") || locSource.startsWith("resource:")) {
                String locName = locSource.substring(locSource.indexOf(':') + 1);
                ClassLoader locLoader = Thread.currentThread().getContextClassLoader();
                if (locLoader == null) locLoader = AIcCodegenNamingCatalogResolver.class.getClassLoader();
                int locBefore = locUrls.size();
                for (String locPrefix : List.of("eu/algites/lib/naming/convention/sourcecode/",
                        "eu/algites/lib/naming/convention/", "eu/algites/tool/codegen/")) {
                    var locResources = locLoader.getResources(locPrefix + locName);
                    while (locResources.hasMoreElements()) locUrls.add(locResources.nextElement());
                }
                if (locUrls.size() == locBefore) throw new IOException("Missing naming catalog: " + locSource);
            } else if (locSource.startsWith("file:") || locSource.startsWith("https:") || locSource.startsWith("http:")) {
                locUrls.add(URI.create(locSource).toURL());
            } else {
                locUrls.add(aBase.resolve(locSource).normalize().toUri().toURL());
            }
        }
        AIiNameConventionCatalog<?> locEffective = locStandard;
        for (URL locUrl : locUrls)
            locEffective = (AIiNameConventionCatalog<?>) locRegistry.getInstance(
                    (Class) AIiNameConventionCatalogProviderFactory.class, aCategory,
                    new AIcdNameConventionProviderResolutionContext(locUrl, locEffective,
                            AIngListMergeStrategy_1.APPEND_IGNORE_ITEMS_MATCHING_BY_KEY));
        return locEffective;
    }
}
