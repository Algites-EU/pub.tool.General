package eu.algites.tool.codegen.defs.impl.cli;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Regression coverage for structural source selection in the native Java CLI. */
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
            Path locRoot = locArtifact.resolve("src").resolve(aBranch).resolve(aKind);
            Path locSource = create(locRoot.resolve("eu/algites").resolve(aKind).resolve("schema_1" + aSuffix));
            Path locNested = create(locRoot.resolve("eu/src/product").resolve(aKind).resolve("nested_1" + aSuffix));
            var locSelection = new AIsDefsSourcePaths.Selection(locRoot, locSource, aKind);
            var locNestedSelection = new AIsDefsSourcePaths.Selection(locRoot, locNested, aKind);
            Assert.assertEquals(AIsDefsSourcePaths.localSelections(locSource), List.of(locSelection));
            Assert.assertEquals(AIsDefsSourcePaths.localSelections(locNested), List.of(locNestedSelection));
            Assert.assertEquals(AIsDefsSourcePaths.schemas(locSelection), List.of(
                    new AIsDefsSourcePaths.Schema(aKind, locSource, "eu.algites." + aKind)));
            Assert.assertEquals(AIsDefsSourcePaths.schemas(locNestedSelection), List.of(
                    new AIsDefsSourcePaths.Schema(aKind, locNested, "eu.src.product." + aKind)));
        } finally { delete(locArtifact); }
    }

    @Test
    public void selectsOnlyDirectArtifactSourceRoots() throws IOException {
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
            Assert.assertEquals(Set.copyOf(AIsDefsSourcePaths.localSelections(locArtifact)), Set.of(
                    new AIsDefsSourcePaths.Selection(locProduct, locProduct, "yamldefs"),
                    new AIsDefsSourcePaths.Selection(locDevelop, locDevelop, "jsondefs")));
            var locSelections = AIsDefsSourcePaths.localSelections(locArtifact.resolve("src/product"));
            Assert.assertEquals(locSelections.size(), 1);
            Assert.assertEquals(AIsDefsSourcePaths.schemas(locSelections.get(0)), List.of(
                    new AIsDefsSourcePaths.Schema("yamldefs", locValid, "eu.example")));
            for (Path locInvalid : List.of(locStray, locFake, locArtifact.resolve("docs"), locArtifact.resolve("build"))) {
                Assert.expectThrows(IllegalArgumentException.class,
                        () -> AIsDefsSourcePaths.localSelections(locInvalid));
            }
        } finally { delete(locArtifact); }
    }

    @Test
    public void publishedResourceUsesCompletePackage() throws IOException {
        Path locRoot = Files.createTempDirectory("defs-archive-resource");
        try {
            Path locValid = create(locRoot.resolve("eu/example/yamldefs/valid_1.yamldef.schema.json"));
            create(locRoot.resolve("META-INF/ignored_1.xsd"));
            Assert.assertEquals(AIsDefsSourcePaths.schemas(new AIsDefsSourcePaths.Selection(locRoot, locRoot, null)),
                    List.of(new AIsDefsSourcePaths.Schema("yamldefs", locValid, "eu.example.yamldefs")));
        } finally { delete(locRoot); }
    }

    @Test
    public void declaredArtifactOwnsRootEvenUnderMatchingCheckoutAncestor() throws IOException {
        Path locTemp = Files.createTempDirectory("defs-artifact-owner");
        try {
            Path locArtifact = locTemp.resolve("src/product/yamldefs/checkout/artifact");
            Path locRoot = locArtifact.resolve("src/develop/yamldefs");
            Path locSource = create(locRoot.resolve("eu/example/yamldefs/schema_1.yamldef.schema.json"));
            Files.createFile(locArtifact.resolve("modustro-artifact.yml"));
            Assert.assertEquals(AIsDefsSourcePaths.localSelections(locSource), List.of(
                    new AIsDefsSourcePaths.Selection(locRoot, locSource, "yamldefs")));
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
