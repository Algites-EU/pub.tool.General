package eu.algites.tool.codegen.defs.impl.cli;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Regression coverage for explicit schema directory selection in the native Java CLI. */
public final class AItcDefsSourcePathsTest {
    @DataProvider
    public Object[][] kindsAndBranches() {
        return new Object[][] {
            {"product", "xmldefs", ".xsd"}, {"develop", "xmldefs", ".xsd"},
            {"product", "jsondefs", ".jsondef.schema.json"}, {"develop", "jsondefs", ".jsondef.schema.json"},
            {"product", "yamldefs", ".yamldef.schema.json"}, {"develop", "yamldefs", ".yamldef.schema.json"}
        };
    }

    @Test(dataProvider = "kindsAndBranches")
    public void preservesRepeatedKindAndSourceSegments(String aBranch, String aKind, String aSuffix) throws IOException {
        Path locArtifact = Files.createTempDirectory("defs-source-root");
        try {
            Files.createFile(locArtifact.resolve("modustro-artifact.yml"));
            Path locRoot = locArtifact.resolve("custom").resolve(aBranch).resolve("schemas");
            Path locSource = create(locRoot.resolve("eu/algites").resolve(aKind).resolve("schema_1" + aSuffix));
            Path locNested = create(locRoot.resolve("eu/src/product").resolve(aKind).resolve("nested_1" + aSuffix));
            var locSelection = AIsDefsSourcePaths.localSelection(locRoot, aKind);
            Assert.assertEquals(AIsDefsSourcePaths.schemas(locSelection), List.of(
                    new AIsDefsSourcePaths.Schema(aKind, locSource, "eu.algites." + aKind),
                    new AIsDefsSourcePaths.Schema(aKind, locNested, "eu.src.product." + aKind)));
        } finally { delete(locArtifact); }
    }

    @Test
    public void selectsOnlyExplicitSchemaDirectory() throws IOException {
        Path locArtifact = Files.createTempDirectory("defs-source-selection");
        try {
            Files.createFile(locArtifact.resolve("modustro-artifact.yml"));
            Path locProduct = locArtifact.resolve("src/product/yamldefs");
            Path locDevelop = locArtifact.resolve("src/develop/jsondefs");
            Path locValid = create(locProduct.resolve("eu/example/valid_1.yamldef.schema.json"));
            create(locProduct.resolve("eu/example/wrong_1.jsondef.schema.json"));
            create(locDevelop.resolve("eu/example/valid_1.jsondef.schema.json"));
            Path locStray = create(locArtifact.resolve("docs/yamldefs/eu/example/stray_1.yamldef.schema.json"));
            Path locFake = create(locArtifact.resolve("build/src/product/yamldefs/eu/example/fake_1.yamldef.schema.json"));
            var locSelection = AIsDefsSourcePaths.localSelection(locProduct, "yamldefs");
            Assert.assertEquals(AIsDefsSourcePaths.schemas(locSelection), List.of(
                    new AIsDefsSourcePaths.Schema("yamldefs", locValid, "eu.example")));
            Assert.expectThrows(IllegalArgumentException.class,
                    () -> AIsDefsSourcePaths.localSelection(locStray, "yamldefs"));
            Assert.expectThrows(IllegalArgumentException.class,
                    () -> AIsDefsSourcePaths.localSelection(locFake, "yamldefs"));
            Assert.expectThrows(IllegalArgumentException.class,
                    () -> AIsDefsSourcePaths.localSelection(locArtifact.resolve("missing"), "yamldefs"));
            Assert.expectThrows(IllegalArgumentException.class,
                    () -> AIsDefsSourcePaths.localSelection(locProduct, "java"));
        } finally { delete(locArtifact); }
    }

    @Test
    public void publishedResourceUsesCompletePackage() throws IOException {
        Path locRoot = Files.createTempDirectory("defs-archive-resource");
        try {
            Path locValid = create(locRoot.resolve("eu/example/yamldefs/valid_1.yamldef.schema.json"));
            create(locRoot.resolve("META-INF/ignored_1.yamldef.schema.json"));
            create(locRoot.resolve("eu/example/ignored_1.xsd"));
            Assert.assertEquals(AIsDefsSourcePaths.schemas(new AIsDefsSourcePaths.Selection(locRoot, locRoot, "yamldefs", true)),
                    List.of(new AIsDefsSourcePaths.Schema("yamldefs", locValid, "eu.example.yamldefs")));
        } finally { delete(locRoot); }
    }

    @Test
    public void explicitRootWinsEvenUnderMatchingCheckoutAncestor() throws IOException {
        Path locTemp = Files.createTempDirectory("defs-artifact-owner");
        try {
            Path locArtifact = locTemp.resolve("src/product/yamldefs/checkout/artifact");
            Path locRoot = locArtifact.resolve("src/develop/yamldefs");
            Path locSource = create(locRoot.resolve("eu/example/yamldefs/schema_1.yamldef.schema.json"));
            Files.createFile(locArtifact.resolve("modustro-artifact.yml"));
            Assert.assertEquals(AIsDefsSourcePaths.schemas(
                    AIsDefsSourcePaths.localSelection(locRoot, "yamldefs")), List.of(
                    new AIsDefsSourcePaths.Schema("yamldefs", locSource, "eu.example.yamldefs")));
        } finally { delete(locTemp); }
    }

    private static Path create(Path aFile) throws IOException {
        Files.createDirectories(aFile.getParent());
        return Files.createFile(aFile);
    }

    private static void delete(Path aRoot) throws IOException {
        try (var locWalk = Files.walk(aRoot)) {
            for (Path locPath : locWalk.sorted(Comparator.reverseOrder()).toList()) Files.delete(locPath);
        }
    }
}
