package eu.algites.tool.naming.validator.impl.cli;

import eu.algites.lib.factory.cpdiscovery.AIsCategoryProviderDiscovery;
import eu.algites.lib.naming.convention.AIiNameConventionCatalogProviderFactory;
import eu.algites.lib.naming.convention.AIcdNameConventionProviderResolutionContext;
import eu.algites.lib.naming.convention.AIiNameConventionCatalog;
import java.nio.file.Path;

/** CLI adapter for validating one name using a declarative NameConvention. */
public final class AIcNamingValidatorCli {
    private AIcNamingValidatorCli() { }

    /**
     * Tests one name against a YAML catalog, profile and source-structure kind.
     *
     * @param aArguments catalog YAML, profile ID, structure kind and name
     * @throws Exception when the catalog cannot be loaded
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void main(String[] aArguments) throws Exception {
        if (aArguments.length != 4)
            throw new IllegalArgumentException("Usage: <catalog.yml> <name-convention> <source-structure-kind> <name>");
        AIiNameConventionCatalog<?> locCatalog = (AIiNameConventionCatalog<?>) AIsCategoryProviderDiscovery.getRegistry().getInstance(
                (Class) AIiNameConventionCatalogProviderFactory.class, "source-structure", "standard",
                new AIcdNameConventionProviderResolutionContext(Path.of(aArguments[0]).toUri().toURL(), null, null));
        if (!locCatalog.isNameMatchingConventionForStructuralRole(aArguments[1], aArguments[2], aArguments[3])) {
            System.err.println("ERROR: Invalid name for " + aArguments[1] + "/" + aArguments[2] + ": " + aArguments[3]);
            System.exit(2);
        }
    }
}
