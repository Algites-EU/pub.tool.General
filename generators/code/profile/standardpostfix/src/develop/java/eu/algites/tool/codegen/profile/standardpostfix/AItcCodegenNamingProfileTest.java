package eu.algites.tool.codegen.profile.standardpostfix;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Tests the actual profile resources on the artifact's product classpath. */
public class AItcCodegenNamingProfileTest {
    private static final String PROFILE = "standardpostfix";
    private static final String PREFIX = "standard-postfix";
    private static final String CATALOG = "eu/algites/lib/naming/convention/sourcecode/";
    private static final String CODEGEN = "eu/algites/tool/codegen/";
    private static final ObjectMapper YAML = new ObjectMapper(new YAMLFactory());

    private static InputStream resource(String aName) {
        InputStream locStream = AItcCodegenNamingProfileTest.class.getClassLoader().getResourceAsStream(aName);
        Assert.assertNotNull(locStream, aName);
        return locStream;
    }

    private static Map<String, String> settings(String aGenerator, String aLanguage) throws Exception {
        String locArtifact = aGenerator.equals("defs") ? "defscodegen" : "sdocodegen";
        Map<String, String> locSettings = new LinkedHashMap<>();
        try (var locStream = resource(CODEGEN + aGenerator + "/" + locArtifact + "-" + aLanguage + ".settings")) {
            for (String locLine : new String(locStream.readAllBytes(), StandardCharsets.UTF_8).split("\\R")) {
                if (!locLine.startsWith("--") || !locLine.contains("=")) continue;
                int locEquals = locLine.indexOf('=');
                String locKey = locLine.substring(2, locEquals);
                Assert.assertNull(locSettings.put(locKey, locLine.substring(locEquals + 1)), locKey);
            }
        }
        return locSettings;
    }

    private static JsonNode catalog(String aFilename, String aRoot) throws Exception {
        try (var locStream = resource(CATALOG + aFilename)) {
            JsonNode locEntries = YAML.readTree(locStream).path(aRoot).path("NameConventions").path("NameConvention");
            Assert.assertTrue(locEntries.isArray(), aFilename);
            return locEntries;
        }
    }

    @DataProvider
    public Object[][] languages() { return new Object[][] {{"java"}, {"python"}}; }

    @Test(dataProvider = "languages")
    public void testSharedContractNaming(String aLanguage) throws Exception {
        Map<String, String> locDefs = settings("defs", aLanguage);
        Map<String, String> locSdo = settings("sdo", aLanguage);
        String locFilename = PREFIX + "-" + aLanguage + "-name-conventions.yml";
        Set<String> locNames = new HashSet<>();
        for (JsonNode locItem : catalog(locFilename, "SourceStructureNameConventions")) {
            locNames.add(locItem.path("name").asText());
        }
        String locRead = "dointf-naming-convention:" + aLanguage;
        Assert.assertEquals(locDefs.get(locRead), locSdo.get(locRead));
        Set<String> locSelected = new HashSet<>();
        for (String locRole : new String[] {"dointf", "sdointf", "sdoimpl"}) {
            String locName = locSdo.get(locRole + "-naming-convention:" + aLanguage);
            Assert.assertNotNull(locName, locRole);
            Assert.assertTrue(locNames.contains(locName), locName);
            Assert.assertFalse(locName.contains("-xml-") || locName.contains("-json-") || locName.contains("-yaml-"));
            locSelected.add(locName);
        }
        Assert.assertEquals(locSelected.size(), 3);
        Assert.assertTrue(locNames.contains(locDefs.get("output-enum-technology-naming-convention:" + aLanguage)));
        for (Map<String, String> locSettings : java.util.List.of(locDefs, locSdo)) {
            Assert.assertEquals(locSettings.get("naming-conventions-file:" + aLanguage), "classpath:" + locFilename);
        }
    }

    @Test(dataProvider = "languages")
    public void testSpecializedCatalogsReferenceSharedCatalog(String aLanguage) throws Exception {
        String locCommon = PROFILE + "-" + aLanguage + "-common-codegen-conventions.yml";
        JsonNode locShared = catalog(locCommon, "CommonCodegenNameConventions");
        Assert.assertEquals(locShared.size(), 1);
        String locCommonName = locShared.get(0).path("name").asText();
        for (String locGenerator : new String[] {"defs", "sdo"}) {
            Map<String, String> locSettings = settings(locGenerator, aLanguage);
            String locSpecialized = PROFILE + "-" + aLanguage + "-" + locGenerator + "-codegen-conventions.yml";
            Assert.assertEquals(locSettings.get("naming-conventions-file:codegen_common"), "classpath:" + locCommon);
            Assert.assertEquals(locSettings.get("naming-conventions-file:codegen_" + locGenerator), "classpath:" + locSpecialized);
            JsonNode locSpecific = catalog(locSpecialized, locGenerator.equals("defs") ? "DefsCodegenNameConventions" : "SdoCodegenNameConventions");
            Assert.assertEquals(locSpecific.size(), 1);
            Assert.assertEquals(locSettings.get("common-codegen-naming-convention:" + aLanguage), locCommonName);
            Assert.assertEquals(locSpecific.get(0).path("name").asText(), locSettings.get(locGenerator + "-codegen-naming-convention:" + aLanguage));
            Assert.assertEquals(locSpecific.get(0).path("CommonNamingConvention").asText(), locCommonName);
            Assert.assertFalse(locSettings.keySet().stream().anyMatch(aKey -> aKey.startsWith("generated-dataobject-method-naming-convention:")));
        }
    }

    @Test(dataProvider = "languages")
    public void testRetiredParallelCatalogsAreNotDistributed(String aLanguage) throws Exception {
        for (String locObsolete : new String[] {"dataobject", "smartdataobject"}) {
            Assert.assertNull(getClass().getClassLoader().getResource(CATALOG + PROFILE + "-" + aLanguage + "-" + locObsolete + "-conventions.yml"));
        }
        try (var locStream = resource(CATALOG + PROFILE + "-" + aLanguage + "-codegen-method-conventions.yml")) {
            Assert.assertTrue(locStream.readAllBytes().length > 0);
        }
    }
}
