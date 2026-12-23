package eu.algites.tool.codegen.common;

import eu.algites.lib.factory.cpdiscovery.AIsCategoryProviderDiscovery;
import eu.algites.lib.naming.convention.AIiNameConventionCatalogProviderFactory;
import eu.algites.lib.naming.convention.AIcdSingleNameComponentValue;
import eu.algites.lib.naming.convention.impl.standard.AIcNameConventionCatalog;
import eu.algites.lib.naming.convention.impl.standard.AIcCustomNameConventionCatalog;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;

public final class AItcDiscoveredCodegenNamingTest {
    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void testEffectiveDiscoveredNaming() throws Exception {
        var locRegistry = AIsCategoryProviderDiscovery.getRegistry();
        Path locOverride = Files.createTempFile("codegen-naming-", ".yml");
        try {
            for (String locLanguage : List.of("java", "python")) {
                String locCategory = locLanguage + ":defscodegen";
                String locCommon = "algites-" + locLanguage + "-codegen-common_1";
                String locDefs = "algites-" + locLanguage + "-defscodegen-standard_1";
                String locType = "algites-" + locLanguage + "-gen-intf-versioned-file-name_1";
                var locStandard = (AIcNameConventionCatalog) locRegistry.getInstance(
                        (Class) AIiNameConventionCatalogProviderFactory.class, locCategory, "algites", null);
                var locBase = AIcCodegenNamingProfileResolver.resolveCatalog(locStandard, locCommon, locDefs);
                Assert.assertEquals(locBase.render("standard_getter", "street_name", Map.of()), "getStreetName");
                Assert.assertEquals(locBase.render("non_string_enum_item", "1.25", Map.of()), "Value125");
                Assert.assertEquals(locBase.outputName(locType, "type_name", locType, "Person",
                        Map.of("version", new AIcdSingleNameComponentValue("1"))), "AIigPerson_1");
                Files.writeString(locOverride, """
                        NameCompositions:
                          %s:
                            Segments:
                              - {Kind: constant_string, Value: read}
                              - {Kind: variable, Name: identifier, Convention: upper_camel_case_1}
                        """.formatted(locStandard.compositionReference(locCommon, "standard_getter")));
                var locCustom = new AIcCustomNameConventionCatalog(List.of(locOverride.toUri().toURL()));
                var locResult = (AIcNameConventionCatalog) locStandard.createNewCatalogByApplyOf(locCustom);
                var locEffective = AIcCodegenNamingProfileResolver.resolveCatalog(locResult, locCommon, locDefs);
                Assert.assertEquals(locEffective.render("standard_getter", "street_name", Map.of()), "readStreetName");
                Assert.assertEquals(locBase.render("standard_getter", "street_name", Map.of()), "getStreetName");
                Assert.assertSame(locStandard, locRegistry.getInstance(
                        (Class) AIiNameConventionCatalogProviderFactory.class, locCategory, "algites", null));
            }
        } finally {
            Files.deleteIfExists(locOverride);
        }
    }
}
