package eu.algites.tool.codegen.profile.standardprefix;

import eu.algites.lib.naming.convention.impl.standard.AIcAbstractStandardNameConventionCatalog;
import java.net.URL;
import java.util.List;
import java.util.Objects;

/** Standard StandardPrefix naming catalog for one source technology. */
public final class AIcStandardPrefixCodegenNameConventionCatalog extends AIcAbstractStandardNameConventionCatalog {
    private final String category;

    public AIcStandardPrefixCodegenNameConventionCatalog(String aCategory) {
        category = aCategory;
    }

    @Override
    protected List<URL> getCatalogSourceUrls() {
        String[] locParts = category.split(":");
        String locDirectory = "/eu/algites/lib/naming/convention/sourcecode/";
        String locSpecialization = locParts[1].equals("defscodegen") ? "defs" : "sdo";
        return List.of(
                Objects.requireNonNull(getClass().getResource(locDirectory + "standard-prefix-" + locParts[0] + "-name-conventions.yml")),
                Objects.requireNonNull(getClass().getResource(locDirectory + "standardprefix-" + locParts[0] + "-common-codegen-conventions.yml")),
                Objects.requireNonNull(getClass().getResource(locDirectory + "standardprefix-" + locParts[0] + "-" + locSpecialization + "-codegen-conventions.yml")));
    }
}
