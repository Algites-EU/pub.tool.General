package eu.algites.tool.codegen.sdo.impl.cli;

import eu.algites.lib.data.dataobject.AIiDataObject;
import eu.algites.tool.codegen.common.AIxCodegenValidationException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.net.URLClassLoader;
import java.util.LinkedHashSet;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Exercises real CLI parsing, source selection and classpath preflight, without a second Java entry point. */
public final class AItcSdoCliInputSelectionTest {
    @DataProvider
    public Object[][] selections() {
        return new Object[][] {{true}, {false}};
    }

    @Test(dataProvider = "selections")
    public void testExplicitFileAndDirectorySelection(boolean aSingleFile) throws Exception {
        Path locRoot = Files.createTempDirectory("sdo-cli-selection-");
        try {
            Path locSources = prepareFixture(locRoot);
            List<String> locArguments = arguments(locRoot);
            locArguments.add("--sdo-input-paths:java=" + (aSingleFile
                    ? locSources.resolve("example/AIigSelected_1.java") : locSources));
            // A recognized peer-language option is permitted in a combined invocation.
            locArguments.add("--sdo-input-paths:python=not-a-java-input");
            executeBatch(locArguments);
            Path locOutput = locRoot.resolve("artifact/src/product/java.gen");
            Assert.assertTrue(Files.isRegularFile(locOutput.resolve("example/impl/intf/AIigdSelected_1.java")));
            Assert.assertTrue(Files.isRegularFile(locOutput.resolve("example/impl/AIcgdSelected_1.java")));
            Assert.assertEquals(Files.isRegularFile(locOutput.resolve("example/impl/intf/AIigdSibling_1.java")), !aSingleFile);
            Assert.assertEquals(Files.isRegularFile(locOutput.resolve("example/impl/AIcgdSibling_1.java")), !aSingleFile);
            // This unannotated interface is a real source candidate but not a DO.
            Assert.assertFalse(Files.exists(locOutput.resolve("example/impl/intf/AIigdChoiceHelper_1.java")));
            Assert.assertFalse(Files.exists(locOutput.resolve("example/impl/AIcgdChoiceHelper_1.java")));
        } finally {
            deleteTree(locRoot);
        }
    }

    @Test
    public void testMissingSharedClasspathIsReportedBeforeInputBatch() throws Exception {
        Path locRoot = Files.createTempDirectory("sdo-cli-classpath-");
        try {
            Path locSources = prepareFixture(locRoot);
            Path locMissing = locRoot.resolve("missing.jar");
            List<String> locArguments = arguments(locRoot);
            locArguments.add("--sdo-input-paths:java=" + locSources);
            locArguments.add("--sdo-dependency-paths:java=" + locMissing);
            locArguments.add("--codegen-validate-one-input-at-a-time-only=false");
            AIxCodegenValidationException locError = Assert.expectThrows(AIxCodegenValidationException.class,
                    () -> executeBatch(locArguments));
            Assert.assertTrue(locError.getMessage().contains("Missing Java SDO dependency classpath entry"));
            Assert.assertEquals(locError.getSource(), locMissing.toString());
            Assert.assertFalse(Files.exists(locRoot.resolve("artifact/src/product/java.gen")));
        } finally {
            deleteTree(locRoot);
        }
    }

    @DataProvider
    public Object[][] invalidOptions() {
        return new Object[][] {{"--technology-dointf-input-dir:java=old"},
                {"--unexpected:python=value"}, {"--sdo-input-paths:python:extra=value"}};
    }

    @Test(dataProvider = "invalidOptions")
    public void testRejectsOldUnknownAndMalformedPeerOptions(String aOption) {
        AIxCodegenValidationException locError = Assert.expectThrows(AIxCodegenValidationException.class,
                () -> executeBatch(List.of(aOption)));
        Assert.assertTrue(locError.getMessage().contains(aOption)
                || locError.getMessage().contains(aOption.substring(2, aOption.indexOf('='))), locError.getMessage());
    }

    @Test
    public void testRetiredCliIsNotOnTheProductClasspath() {
        Assert.expectThrows(ClassNotFoundException.class, () -> Class.forName(
                "eu.algites.tool.codegen.sdo.old.impl.cli.AIcSdoCodegenCli", false,
                AIcSdoCodegenCli.class.getClassLoader()));
    }

    private static Path prepareFixture(Path aRoot) throws Exception {
        Path locSource = Files.createDirectories(aRoot.resolve("artifact/src/product/java/example"));
        Files.writeString(aRoot.resolve("artifact/modustro-artifact.yml"), "Artifact: {}\n");
        for (String locName : List.of("Selected", "Sibling")) {
            Files.writeString(locSource.resolve("AIig" + locName + "_1.java"), """
                    package example;
                    import eu.algites.lib.data.dataobject.AIaDataObject;
                    import eu.algites.lib.data.dataobject.AIaDataObjectField;
                    import eu.algites.lib.data.dataobject.AIiDataObject;
                    @AIaDataObject
                    public interface AIig%s_1 extends AIiDataObject {
                        @AIaDataObjectField String getName();
                    }
                    """.formatted(locName));
        }
        Files.writeString(locSource.resolve("AIigChoiceHelper_1.java"), """
                package example;
                import eu.algites.lib.data.dataobject.AIiDataObject;
                public interface AIigChoiceHelper_1 extends AIiDataObject {}
                """);
        return locSource.getParent();
    }

    private static List<String> arguments(Path aRoot) throws Exception {
        String locResource = "eu/algites/tool/codegen/sdo/sdocodegen-java.settings";
        ClassLoader locLoader = Thread.currentThread().getContextClassLoader();
        List<String> locArguments = new ArrayList<>();
        // This is the actual separately installed Algites profile, a test-only dependency.
        try (InputStream locStream = locLoader.getResourceAsStream(locResource)) {
            Assert.assertNotNull(locStream, "Missing test profile: " + locResource);
            Arrays.stream(new String(locStream.readAllBytes(), StandardCharsets.UTF_8).split("\\R"))
                    .map(String::trim).filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .forEach(locArguments::add);
        }
        locArguments.add("--repository-root=" + aRoot);
        locArguments.add("--technology-sdointf-output-dir:java=artifact/src/product/java.gen");
        locArguments.add("--technology-sdoimpl-output-dir:java=artifact/src/product/java.gen");
        locArguments.add("--sdointf-subpackage=impl.intf");
        locArguments.add("--sdoclass-subpackage=impl");
        // Gradle TestNG worker's java.class.path may contain only the worker launcher.
        Path locDataObject = Path.of(AIiDataObject.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        var locClasspath = new LinkedHashSet<Path>();
        locClasspath.add(locDataObject);
        for (ClassLoader locCurrent = locLoader; locCurrent != null; locCurrent = locCurrent.getParent()) {
            if (locCurrent instanceof URLClassLoader locUrls) {
                for (var locUrl : locUrls.getURLs()) {
                    if (locUrl.getProtocol().equals("file")) {
                        Path locPath = Path.of(locUrl.toURI());
                        if (Files.exists(locPath)) locClasspath.add(locPath);
                    }
                }
            }
        }
        locArguments.add("--sdo-dependency-paths:java=" + String.join(";",
                locClasspath.stream().map(Path::toString).toList()));
        return locArguments;
    }

    private static void executeBatch(List<String> aArguments) throws Exception {
        // The CLI main method maps validation exceptions to process exit codes.
        // Invoke its real batch implementation to keep this a normal TestNG test.
        var locMethod = AIcSdoCodegenCli.class.getDeclaredMethod("batch", String[].class);
        locMethod.setAccessible(true);
        try {
            locMethod.invoke(null, (Object) aArguments.toArray(String[]::new));
        } catch (InvocationTargetException locFailure) {
            if (locFailure.getCause() instanceof Exception locException) throw locException;
            if (locFailure.getCause() instanceof Error locError) throw locError;
            throw locFailure;
        }
    }

    private static void deleteTree(Path aRoot) throws Exception {
        try (var locPaths = Files.walk(aRoot)) {
            for (Path locPath : locPaths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(locPath);
        }
    }
}
