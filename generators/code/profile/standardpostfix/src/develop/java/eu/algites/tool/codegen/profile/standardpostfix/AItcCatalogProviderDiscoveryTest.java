package eu.algites.tool.codegen.profile.standardpostfix;

import eu.algites.lib.factory.cpdiscovery.AIsCategoryProviderDiscovery;
import eu.algites.lib.naming.convention.AIiNameConventionCatalog;
import eu.algites.lib.naming.convention.AIiNameConventionCatalogProviderFactory;
import org.testng.Assert;
import org.testng.annotations.Test;

public final class AItcCatalogProviderDiscoveryTest {
    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void testDiscoveredCatalog() {
        var locRegistry = AIsCategoryProviderDiscovery.getRegistry();
        for (String locCategory : java.util.List.of("java:defscodegen", "python:defscodegen", "java:sdocodegen", "python:sdocodegen")) {
            var locCatalog = (AIiNameConventionCatalog<?>) locRegistry.getInstance(
                    (Class) AIiNameConventionCatalogProviderFactory.class, locCategory, "standardpostfix", null);
            Assert.assertSame(locCatalog, locRegistry.getInstance(
                    (Class) AIiNameConventionCatalogProviderFactory.class, locCategory, "standardpostfix", null));
            String[] locParts = locCategory.split(":");
            Assert.assertTrue(locCatalog.getNameConventionIds().contains("standardpostfix-" + locParts[0] + "-" + locParts[1] + "-standard_1"));
            Assert.assertEquals(locCatalog.convertVariableValueBetweenVariableConventions(
                    "CustomerAddress", "upper_camel_case_1", "all_lower_1"), "customeraddress");
        }
    }
}
