package eu.algites.tool.codegen.common;

import eu.algites.lib.factory.cpdiscovery.AIsCategoryProviderDiscovery;
import eu.algites.lib.naming.convention.AIiNameConventionCatalogProviderFactory;
import eu.algites.lib.naming.convention.AIcdSingleNameComponentValue;
import eu.algites.lib.naming.convention.AIiNameConventionCatalog;
import eu.algites.lib.naming.convention.AIcdNameConventionProviderResolutionContext;
import eu.algites.lib.common.object.merging.AIngListMergeStrategy_1;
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
                String locCategory = locLanguage + ":commoncodegen";
                String locCommon = "algites-" + locLanguage + "-codegen-common_1";
                String locDefs = "algites-" + locLanguage + "-defscodegen-standard_1";
                String locType = "algites-" + locLanguage + "-gen-intf-versioned-file-name_1";
                var locStandard = (AIiNameConventionCatalog<?>) locRegistry.getInstance(
                        (Class) AIiNameConventionCatalogProviderFactory.class, locCategory, "algites", null);
                var locSource = (AIiNameConventionCatalog<?>) locRegistry.getInstance(
                        (Class) AIiNameConventionCatalogProviderFactory.class, locLanguage, "algites", null);
                var locDefsCatalog = (AIiNameConventionCatalog<?>) locRegistry.getInstance(
                        (Class) AIiNameConventionCatalogProviderFactory.class, locLanguage + ":defscodegen", "algites", null);
                var locBase = AIcCodegenNamingProfileResolver.resolveCatalog(locSource, locStandard, locDefsCatalog, locCommon, locDefs);
                Assert.assertEquals(locBase.schemaMetadata().get("schema_source_schema_url"), "$id");
                Assert.assertEquals(locBase.schemaMetadata().get("data_source_schema_url"), "$schema");
                Assert.assertEquals(locBase.render("standard_getter", "street_name", Map.of()), "getStreetName");
                Assert.assertEquals(locBase.render("non_string_enum_item", "1.25", Map.of()), "Value125");
                Assert.assertEquals(locBase.outputName(locType, "type_name", locType, "Person",
                        Map.of("version", new AIcdSingleNameComponentValue("1"))), "AIigPerson_1");
                Files.writeString(locOverride, """
                        NameCompositions:
                          NameComposition:
                            - NameCompositionId: %s
                              Segments:
                                - NameFragmentsSegmentValue:
                                    Kind: constant_string
                                    Content: {Value: read}
                                - NameFragmentsSegmentValue:
                                    Kind: variable
                                    Content: {NameConvention: {Name: identifier, Convention: upper_camel_case_1}}
                        """.formatted(locStandard.findNameCompositionIdForStructuralRole(locCommon, "standard_getter")));
                var locResult = (AIiNameConventionCatalog<?>) locRegistry.getInstance(
                        (Class) AIiNameConventionCatalogProviderFactory.class, locCategory, "algites",
                        new AIcdNameConventionProviderResolutionContext(locOverride.toUri().toURL(), locStandard,
                                AIngListMergeStrategy_1.APPEND_IGNORE_ITEMS_MATCHING_BY_KEY));
                var locEffective = AIcCodegenNamingProfileResolver.resolveCatalog(locSource, locResult, locDefsCatalog, locCommon, locDefs);
                Assert.assertEquals(locEffective.render("standard_getter", "street_name", Map.of()), "readStreetName");
                Assert.assertEquals(locBase.render("standard_getter", "street_name", Map.of()), "getStreetName");
                Assert.assertNotSame(locStandard, locRegistry.getInstance(
                        (Class) AIiNameConventionCatalogProviderFactory.class, locCategory, "algites", null));
            }
        } finally {
            Files.deleteIfExists(locOverride);
        }
    }
}
