package eu.algites.tool.codegen.sdo.impl.cli;

import eu.algites.tool.codegen.common.AIxCodegenValidationException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Package root resolution must not depend on generated type or source-root names. */
public final class AItcJavaSourceRootTest {
    @Test
    public void testExplicitFilePackageRootAndUnnamedPackage() throws Exception {
        Path locRoot = Files.createTempDirectory("java-source-root-");
        try {
            Path locNested = Files.createDirectories(locRoot.resolve("ordinary/example/java/gen"));
            Path locFile = locNested.resolve("Sample.java");
            Files.writeString(locFile, "/* package misleading; */\npackage ordinary.example.java.gen;\npublic interface Sample {}\n");
            Assert.assertEquals(AIsJavaSourceRoot.forFile(locFile), locRoot);
            Path locUnnamed = locRoot.resolve("Unnamed.java");
            Files.writeString(locUnnamed, "public interface Unnamed {}\n");
            Assert.assertEquals(AIsJavaSourceRoot.forFile(locUnnamed), locRoot);
            Files.writeString(locFile, "package other; public interface Sample {}\n");
            var locError = Assert.expectThrows(AIxCodegenValidationException.class,
                    () -> AIsJavaSourceRoot.forFile(locFile));
            Assert.assertTrue(locError.getMessage().contains("does not match package other"));
        } finally {
            try (var locPaths = Files.walk(locRoot)) {
                for (Path locPath : locPaths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(locPath);
            }
        }
    }
}
