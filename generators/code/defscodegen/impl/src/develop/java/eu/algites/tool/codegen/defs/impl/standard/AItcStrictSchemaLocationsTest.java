package eu.algites.tool.codegen.defs.impl.standard;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

/** An explicit schema location map must never fall back to HTTPS or cache. */
public class AItcStrictSchemaLocationsTest {
    @Test
    public void testStrictLocations() throws Exception {
        Path locRoot = Files.createTempDirectory("schema-location-");
        Path locSchema = locRoot.resolve("schema.jsondef.schema.json");
        Path locLocations = locRoot.resolve("locations.properties");
        Path locCache = locRoot.resolve("cache");
        String locUri = "https://example.invalid/api/jsondefs/sample_1.jsondef.schema.json";
        try {
            Files.writeString(locSchema, "{\"$id\":\"" + locUri + "\",\"type\":\"object\"}");
            String locEntry = locUri + "=" + locSchema + "\n";
            Files.writeString(locLocations, locEntry);
            var locResolver = new AIcDefsCodegenSchemaReferenceResolver(List.of(), locCache,
                    Duration.ofSeconds(1), locLocations);
            Assert.assertEquals(locResolver.resolve(locUri + "#/$defs/Person", null).origin(), locSchema.toString());
            IOException locMissing = Assert.expectThrows(IOException.class, () -> locResolver.resolve(
                    "https://example.invalid/api/jsondefs/missing_1.jsondef.schema.json", null));
            Assert.assertTrue(locMissing.getMessage().contains("absent from --schema-locations"));
            Assert.assertFalse(Files.exists(locCache));
            Files.writeString(locLocations, locEntry + locEntry);
            Assert.expectThrows(IOException.class, () -> new AIcDefsCodegenSchemaReferenceResolver(
                    List.of(), locCache, Duration.ofSeconds(1), locLocations));
            Files.writeString(locLocations, locEntry);
            Files.writeString(locSchema, "{\"$id\":\"https://wrong.invalid/a\",\"type\":\"object\"}");
            Assert.expectThrows(IOException.class, () -> new AIcDefsCodegenSchemaReferenceResolver(
                    List.of(), locCache, Duration.ofSeconds(1), locLocations).resolve(locUri, null));
        } finally {
            Files.deleteIfExists(locLocations);
            Files.deleteIfExists(locSchema);
            Files.deleteIfExists(locRoot);
        }
    }
    @Test
    public void publishedXmlLocationIsIndependentOfNamespace() throws Exception {
        Path locRoot = Files.createTempDirectory("xml-publication-");
        Path locSchema = locRoot.resolve("local.xsd");
        Path locLocations = locRoot.resolve("locations.properties");
        String locUri = "https://example.invalid/published/sample.xsd";
        try {
            Files.writeString(locSchema, "<xs:schema xmlns:xs='http://www.w3.org/2001/XMLSchema' targetNamespace='urn:sample'/>");
            Files.writeString(locLocations, locUri + "=" + locSchema + "\n");
            var locResolver = new AIcDefsCodegenSchemaReferenceResolver(List.of(), locRoot.resolve("cache"),
                    Duration.ofSeconds(1), locLocations);
            Assert.assertEquals(locResolver.publishedXmlLocation(locSchema), locUri);
            Files.writeString(locLocations, locUri + "=" + locSchema + "\n"
                    + "https://example.invalid/another.xsd=" + locSchema + "\n");
            var locAmbiguous = new AIcDefsCodegenSchemaReferenceResolver(List.of(), locRoot.resolve("cache"),
                    Duration.ofSeconds(1), locLocations);
            Assert.expectThrows(IllegalArgumentException.class, () -> locAmbiguous.publishedXmlLocation(locSchema));
        } finally {
            Files.deleteIfExists(locLocations);
            Files.deleteIfExists(locSchema);
            Files.deleteIfExists(locRoot);
        }
    }

}
