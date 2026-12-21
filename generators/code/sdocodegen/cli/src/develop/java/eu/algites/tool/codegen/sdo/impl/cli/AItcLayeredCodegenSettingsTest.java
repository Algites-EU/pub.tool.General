package eu.algites.tool.codegen.sdo.impl.cli;

import eu.algites.tool.codegen.common.AIxCodegenValidationException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.nio.charset.StandardCharsets;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Exercises real settings resource precedence, independently of bootstrap. */
public class AItcLayeredCodegenSettingsTest {
    private static final String RESOURCE = "eu/algites/tool/codegen/sdo/sdocodegen-java.settings";
    private static final String COMMON = "--common-codegen-naming-convention:java=algites-java-codegen-common_1";
    private static final String SDO = "--sdo-codegen-naming-convention:java=algites-java-sdocodegen-standard_1";
    private static final String CURRENT = "--dointf-naming-convention:java=algites-java-gen-intf-versioned-file-name_1";
    private static final String OLD = "--dointf-naming-convention:java=algites-java-old-intf-versioned_1";

    @Test
    public void testCurrentSourceProfileOverridesPublishedCopy() throws Exception {
        Path locRoot = Files.createTempDirectory("sdo-profile-");
        Path locSource = locRoot.resolve("source");
        writeResource(locSource, String.join("\n", COMMON, SDO, CURRENT,
                "--naming-conventions-file:codegen_sdo=classpath:current.yml"));
        Path locJar = locRoot.resolve("published.jar");
        try (var locArchive = new JarOutputStream(Files.newOutputStream(locJar))) {
            locArchive.putNextEntry(new JarEntry(RESOURCE));
            locArchive.write(String.join("\n", COMMON, SDO, OLD,
                "--naming-conventions-file:codegen_sdo=classpath:obsolete.yml").getBytes(StandardCharsets.UTF_8));
            locArchive.closeEntry();
        }
        List<String> locActual = expand(new URL[]{locSource.toUri().toURL(), locJar.toUri().toURL()},
                new String[]{COMMON, SDO, CURRENT});
        Assert.assertTrue(locActual.contains(CURRENT));
        Assert.assertTrue(locActual.contains("--naming-conventions-file:codegen_sdo=classpath:current.yml"));
        Assert.assertFalse(locActual.contains(OLD));
        Assert.assertFalse(locActual.contains("--naming-conventions-file:codegen_sdo=classpath:obsolete.yml"));
    }

    @Test
    public void testIndependentFamiliesStillConflict() throws Exception {
        Path locRoot = Files.createTempDirectory("sdo-profile-conflict-");
        Path locSource = locRoot.resolve("source");
        Path locOther = locRoot.resolve("other");
        writeResource(locSource, String.join("\n", COMMON, SDO, CURRENT));
        writeResource(locOther, String.join("\n",
                "--common-codegen-naming-convention:java=standardprefix-java-codegen-common_1",
                "--sdo-codegen-naming-convention:java=standardprefix-java-sdocodegen-standard_1"));
        try {
            expand(new URL[]{locSource.toUri().toURL(), locOther.toUri().toURL()}, new String[0]);
            Assert.fail("Independent profile families must not merge");
        } catch (AIxCodegenValidationException locExpected) {
            Assert.assertTrue(locExpected.getMessage().contains("Ambiguous Codegen naming profile overlays"));
        }
    }

    private static final String OLD_SELECTOR = "--input-technology-naming-convention:java:common:defsintf=obsolete_1";

    @Test
    public void testLegacyOverlayDoesNotShadowCurrentProfile() throws Exception {
        Path locRoot = Files.createTempDirectory("sdo-legacy-overlay-");
        Path locFresh = locRoot.resolve("fresh");
        Path locStale = locRoot.resolve("stale");
        writeResource(locFresh, String.join("\n", COMMON, SDO,
                "--dointf-naming-convention:java=source-input_1"));
        writeResource(locStale, OLD_SELECTOR);
        URL locFreshUrl = locFresh.toUri().toURL();
        URL locStaleUrl = locStale.toUri().toURL();
        for (URL[] locUrls : List.of(new URL[]{locFreshUrl, locStaleUrl}, new URL[]{locStaleUrl, locFreshUrl})) {
            List<String> locActual = expand(locUrls, new String[]{COMMON, SDO});
            Assert.assertFalse(locActual.contains(OLD_SELECTOR));
            Assert.assertTrue(locActual.contains("--dointf-naming-convention:java=source-input_1"));
        }
    }

    @Test
    public void testOnlyStaleProfileIsRejected() throws Exception {
        Path locStale = Files.createTempDirectory("sdo-only-stale-");
        writeResource(locStale, OLD_SELECTOR);
        try {
            expand(new URL[]{locStale.toUri().toURL()}, new String[0]);
            Assert.fail("A stale profile must not silently become the default");
        } catch (AIxCodegenValidationException locExpected) {
            Assert.assertTrue(locExpected.getMessage().contains("Only outdated SDO naming profile overlays"));
        }
    }

    @Test
    public void testExplicitLegacyOptionIsNotSilentlyRemoved() throws Exception {
        Path locFresh = Files.createTempDirectory("sdo-explicit-old-");
        writeResource(locFresh, String.join("\n", COMMON, SDO));
        Assert.assertTrue(expand(new URL[]{locFresh.toUri().toURL()},
                new String[]{COMMON, SDO, OLD_SELECTOR}).contains(OLD_SELECTOR));
    }

    private static void writeResource(Path aRoot, String aContent) throws Exception {
        Path locFile = aRoot.resolve(RESOURCE);
        Files.createDirectories(locFile.getParent());
        Files.writeString(locFile, aContent + "\n");
    }

    private static List<String> expand(URL[] aUrls, String[] aArguments) throws Exception {
        Thread locThread = Thread.currentThread();
        ClassLoader locPrevious = locThread.getContextClassLoader();
        // Initialize application services before isolating settings resources.
        eu.algites.lib.factory.cpdiscovery.AIsCategoryProviderDiscovery.getRegistry();
        try (var locLoader = new URLClassLoader(aUrls, null)) {
            locThread.setContextClassLoader(locLoader);
            return Arrays.asList(AIcLayeredCodegenSettings.expand(aArguments, "sdocodegen", "java", "sdo"));
        } finally {
            locThread.setContextClassLoader(locPrevious);
        }
    }
}
