package eu.algites.tool.codegen.defs.impl.standard;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Explicit retrieval mappings are keyed by logical schema identifiers. */
public class AItcStrictSchemaLocationsTest {
    @Test
    public void testCachedRetrievalLocationIsNotSchemaIdentity() throws Exception {
        Path locCache = Files.createTempDirectory("schema-retrieval-");
        String locUri = "https://mirror.invalid/cache/12345";
        byte[] locContent = "{\"$id\":\"urn:example:company_1\",\"type\":\"object\"}"
                .getBytes(java.nio.charset.StandardCharsets.UTF_8);
        String locDigest = java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256")
                .digest(locUri.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        Path locEntry = locCache.resolve(locDigest + ".schema");
        try {
            Files.write(locEntry, locContent);
            var locResolver = new AIcDefsCodegenSchemaReferenceResolver(List.of(), locCache, Duration.ofSeconds(1));
            Assert.assertEquals(locResolver.resolve(locUri, null).content(), locContent);
        } finally {
            Files.deleteIfExists(locEntry);
            Files.deleteIfExists(locCache);
        }
    }

    @Test
    public void testStrictLocations() throws Exception {
        Path locRoot = Files.createTempDirectory("schema-location-");
        Path locSchema = locRoot.resolve("schema.jsondef.schema.json");
        Path locLocations = locRoot.resolve("locations.properties");
        Path locCache = locRoot.resolve("cache");
        String locUri = "myprotocol://example.org/sample_1";
        try {
            Files.writeString(locSchema, "{\"$id\":\"" + locUri + "\",\"type\":\"object\"}");
            String locEntry = locUri + "=" + locSchema + "\n";
            Files.writeString(locLocations, locEntry);
            var locResolver = new AIcDefsCodegenSchemaReferenceResolver(List.of(), locCache,
                    Duration.ofSeconds(1), locLocations);
            Assert.assertEquals(locResolver.resolve(locUri + "#/$defs/Person", null).origin(), locSchema.toString());
            Assert.assertNull(locResolver.resolveLocal(
                    "https://example.invalid/api/jsondefs/missing_1.jsondef.schema.json", null));
            Assert.assertFalse(Files.exists(locCache));
            Files.writeString(locLocations, locEntry + locEntry);
            Assert.assertTrue(Assert.expectThrows(IOException.class, () -> new AIcDefsCodegenSchemaReferenceResolver(
                    List.of(), locCache, Duration.ofSeconds(1), locLocations)).getMessage().contains("ALG-CDG-DEFS-ERR-00750"));
            Files.writeString(locLocations, locEntry);
            Files.writeString(locSchema, "{\"$id\":\"https://wrong.invalid/a\",\"type\":\"object\"}");
            Assert.assertTrue(Assert.expectThrows(IOException.class, () -> new AIcDefsCodegenSchemaReferenceResolver(
                    List.of(), locCache, Duration.ofSeconds(1), locLocations).resolve(locUri, null)).getMessage().contains("ALG-CDG-DEFS-ERR-00754"));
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
            Files.writeString(locLocations, "urn:sample=" + locSchema + "\n");
            var locResolver = new AIcDefsCodegenSchemaReferenceResolver(List.of(), locRoot.resolve("cache"),
                    Duration.ofSeconds(1), locLocations);
            Assert.assertEquals(locResolver.resolve(locUri, "urn:sample").origin(), locSchema.toString());
            Assert.assertEquals(locResolver.resolve("relative.xsd", "urn:sample").origin(), locSchema.toString());
            Files.writeString(locLocations, "urn:sample=" + locUri + "\n");
            Assert.assertEquals(AIcDefsCodegenSchemaReferenceResolver.readSourceLocations(locLocations).get("urn:sample"), locUri);
        } finally {
            Files.deleteIfExists(locLocations);
            Files.deleteIfExists(locSchema);
            Files.deleteIfExists(locRoot);
        }
    }

    @Test
    public void testInvalidMappingsAndEmptySchema() throws Exception {
        Path locRoot = Files.createTempDirectory("schema-mapping-errors-");
        Path locConfig = locRoot.resolve("locations.properties");
        Path locSchema = locRoot.resolve("mirror.json");
        try {
            for (String locValue : List.of("relative.json", "https://[broken", "https://example.org/a b",
                    "https://example.org/a#fragment", "https://example.org/%zz")) {
                Files.writeString(locConfig, "opaque identifier=" + locValue + "\n");
                Assert.assertTrue(Assert.expectThrows(IOException.class, () ->
                        AIcDefsCodegenSchemaReferenceResolver.readSourceLocations(locConfig))
                        .getMessage().contains("ALG-CDG-DEFS-ERR-00751"));
            }
            for (String locValue : List.of("https://[broken", "https://example.org/a b",
                    "https://user@example.org/a", "https://example.org/a#")) {
                Files.writeString(locConfig, "opaque identifier=" + locValue + "\n");
                Assert.assertTrue(Assert.expectThrows(IOException.class, () ->
                        new AIcDefsCodegenSchemaReferenceResolver(List.of(), locRoot.resolve("cache"),
                                Duration.ofSeconds(1), locConfig)).getMessage().contains("ALG-CDG-DEFS-ERR-00752"));
            }
            Files.writeString(locConfig, "# comment\n! comment\n\nopaque identifier=urn:official\n");
            Assert.assertEquals(AIcDefsCodegenSchemaReferenceResolver.readSourceLocations(locConfig),
                    java.util.Map.of("opaque identifier", "urn:official"));
            Assert.assertTrue(Assert.expectThrows(IOException.class, () ->
                    new AIcDefsCodegenSchemaReferenceResolver(List.of(), locRoot.resolve("cache"),
                            Duration.ofSeconds(1), locConfig)).getMessage().contains("ALG-CDG-DEFS-ERR-00753"));
            Files.writeString(locConfig, "missing delimiter\n");
            Assert.assertTrue(Assert.expectThrows(IOException.class, () ->
                    AIcDefsCodegenSchemaReferenceResolver.readSourceLocations(locConfig))
                    .getMessage().contains("ALG-CDG-DEFS-ERR-00749"));
            Files.writeString(locConfig, "key=urn:first\nkey=urn:second\n");
            Assert.assertTrue(Assert.expectThrows(IOException.class, () ->
                    AIcDefsCodegenSchemaReferenceResolver.readSourceLocations(locConfig))
                    .getMessage().contains("ALG-CDG-DEFS-ERR-00750"));
            Files.createFile(locSchema);
            Files.writeString(locConfig, "urn:sample=" + locSchema + "\n");
            var locResolver = new AIcDefsCodegenSchemaReferenceResolver(List.of(), locRoot.resolve("cache"),
                    Duration.ofSeconds(1), locConfig);
            Assert.assertTrue(Assert.expectThrows(IOException.class, () -> locResolver.resolve("urn:sample", null))
                    .getMessage().contains("ALG-CDG-DEFS-ERR-00669"));
        } finally {
            Files.deleteIfExists(locSchema);
            Files.deleteIfExists(locConfig);
            Files.deleteIfExists(locRoot);
        }
    }
}
