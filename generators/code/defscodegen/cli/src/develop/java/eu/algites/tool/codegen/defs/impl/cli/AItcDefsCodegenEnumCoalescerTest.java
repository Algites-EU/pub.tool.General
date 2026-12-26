package eu.algites.tool.codegen.defs.impl.cli;

import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.SchemaKey;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalSourceEmitter.Output;
import java.nio.file.Files;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

public final class AItcDefsCodegenEnumCoalescerTest {
    private static Output output(String aName, String aVersion, String aSource) {
        var locKey = new TypeKey(new SchemaKey(null, List.of(), aName, aVersion), List.of(), "Status");
        return new Output("java", "AIngStatus_1.java", aSource, locKey, null);
    }

    @Test
    public void preservesStructuredIdentitiesAcrossMerges() throws Exception {
        String locSource = "package demo;\n/**\n * Documentation only.\n */\npublic enum AIngStatus_1 { READY, HOLD; }\n";
        Output locA = output("json", "1", locSource);
        Output locB = output("xml", "1", locSource);
        Output locC = output("yaml", "1", locSource);
        Output locMerged = AIcDefsCodegenEnumCoalescer.merge("AIngStatus_1.java",
                AIcDefsCodegenEnumCoalescer.merge("AIngStatus_1.java", locA, locB), locC);
        Assert.assertEquals(locMerged.identities(), List.of(locA.typeIdentity(), locB.typeIdentity(), locC.typeIdentity()));
        var locRoot = Files.createTempDirectory("defs-enum-identities-");
        var locSourceRoot = Files.createDirectories(locRoot.resolve("java.gen/demo"));
        Files.writeString(locSourceRoot.resolve("AIngStatus_1.java"), locMerged.sourceText());
        var locNativeKey = new TypeKey(new SchemaKey(null, List.of("demo"), "status", "1"), List.of(), "Status");
        var locResolved = AIcDefsCodegenExternalContractIndex.resolveStructured(List.of(locRoot),
                java.util.Set.of(locNativeKey), AItcDefsCodegenExternalContractIndexTest.naming());
        Assert.assertEquals(locResolved.keySet(), java.util.Set.of(locNativeKey));
        Assert.assertTrue(locResolved.values().stream().allMatch(aValue -> "demo.AIngStatus_1".equals(aValue.javaType())));
        Assert.assertEquals(AIcDefsCodegenEnumCoalescer.merge("AIngStatus_1.java", locMerged, locB), locMerged);
        Assert.assertEquals(AIcDefsCodegenEnumCoalescer.merge("AIngStatus_1.java",
                AIcDefsCodegenEnumCoalescer.merge("AIngStatus_1.java", locC, locB), locA), locMerged);
        Assert.expectThrows(IllegalArgumentException.class, () -> AIcDefsCodegenEnumCoalescer.merge("AIngStatus_1.java", locA, output("xml", "2", locSource)));
        Assert.expectThrows(IllegalArgumentException.class, () -> AIcDefsCodegenEnumCoalescer.merge("AIngStatus_1.java", locA, output("xml", "1", locSource.replace("HOLD", "ERROR"))));
    }
}
