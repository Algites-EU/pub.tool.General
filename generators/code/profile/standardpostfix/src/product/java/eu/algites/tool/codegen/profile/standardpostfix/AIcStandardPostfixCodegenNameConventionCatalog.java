package eu.algites.tool.codegen.profile.standardpostfix;

import eu.algites.lib.naming.convention.impl.standard.AIcAbstractStandardNameConventionCatalog;
import java.net.URL;
import java.util.List;
import java.util.Objects;

/** Standard StandardPostfix naming catalog for one source technology. */
public final class AIcStandardPostfixCodegenNameConventionCatalog extends AIcAbstractStandardNameConventionCatalog {
    private final String category;

    public AIcStandardPostfixCodegenNameConventionCatalog(String aCategory) {
        category = aCategory;
    }

    @Override
    protected List<URL> getCatalogSourceUrls() {
        String[] locParts = category.split(":");
        String locDirectory = "/eu/algites/lib/naming/convention/sourcecode/";
        String locSpecialization = locParts[1].equals("defscodegen") ? "defs" : "sdo";
        return List.of(
                Objects.requireNonNull(getClass().getResource(locDirectory + "standard-postfix-" + locParts[0] + "-name-conventions.yml")),
                Objects.requireNonNull(getClass().getResource(locDirectory + "standardpostfix-" + locParts[0] + "-common-codegen-conventions.yml")),
                Objects.requireNonNull(getClass().getResource(locDirectory + "standardpostfix-" + locParts[0] + "-" + locSpecialization + "-codegen-conventions.yml")));
    }
}
