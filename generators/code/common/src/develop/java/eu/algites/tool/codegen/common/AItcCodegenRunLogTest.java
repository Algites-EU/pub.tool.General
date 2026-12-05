package eu.algites.tool.codegen.common;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Exercises the common run log in the ordinary TestNG lifecycle. */
public class AItcCodegenRunLogTest {
    @Test
    public void testStartAndEndEvenOnFailure() throws Exception {
        Path locRoot = Files.createTempDirectory("codegen-log-");
        try {
            String locOutput = capture(() -> {
                try (var locLog = new AIcCodegenRunLog("SDO Codegen", "java", locRoot, locRoot.resolve("intf"))) {
                    throw new IllegalStateException("test failure");
                } catch (IllegalStateException locFailure) {
                    Assert.assertEquals(locFailure.getMessage(), "test failure");
                }
            });
            String[] locLines = locOutput.lines().toArray(String[]::new);
            Assert.assertEquals(locLines.length, 2);
            Assert.assertTrue(locLines[0].startsWith("SDO Codegen START artifact=intf technology=java"));
            Assert.assertTrue(locLines[1].startsWith("SDO Codegen END artifact=intf technology=java"));
            Assert.assertTrue(locLines[0].matches(".*at=\\d{4}-\\d{2}-\\d{2}T.*epochMillis=\\d{13}.*"));
            Assert.assertTrue(locLines[1].matches(".*durationMs=\\d+ durationSec=\\d+\\.\\d{3}"));
        } finally {
            Files.delete(locRoot);
        }
    }

    @Test
    public void testArtifactLocalRoot() throws Exception {
        Path locRoot = Files.createTempDirectory("codegen-log-");
        Path locMarker = locRoot.resolve("modustro-source-repository.yml");
        Path locArtifact = locRoot.resolve("naming/convention/intf");
        try {
            Files.writeString(locMarker, "SourceRepository: {}\n");
            Files.createDirectories(locArtifact);
            String locOutput = capture(() -> {
                try (var locLog = new AIcCodegenRunLog("SDO Codegen", "java", locArtifact, locArtifact)) { }
            });
            Assert.assertTrue(locOutput.contains("artifact=naming/convention/intf technology=java"));
        } finally {
            Files.deleteIfExists(locArtifact);
            Files.deleteIfExists(locArtifact.getParent());
            Files.deleteIfExists(locArtifact.getParent().getParent());
            Files.deleteIfExists(locMarker);
            Files.delete(locRoot);
        }
    }

    private String capture(Runnable aAction) {
        var locBytes = new ByteArrayOutputStream();
        PrintStream locPrevious = System.out;
        try (var locStream = new PrintStream(locBytes, true, StandardCharsets.UTF_8)) {
            System.setOut(locStream);
            aAction.run();
        } finally {
            System.setOut(locPrevious);
        }
        return locBytes.toString(StandardCharsets.UTF_8);
    }
}
