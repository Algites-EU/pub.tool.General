package eu.algites.tool.codegen.defs.impl.cli;

import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.SchemaKey;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalSourceEmitter;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalSourceEmitter.Output;
import java.nio.file.Files;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

public final class AItcDefsCodegenEnumCoalescerTest {
    private static Output output(String aName, String aVersion, String aSource) {
        var locKey = new TypeKey(new SchemaKey(null, List.of(), aName, aVersion), List.of(), "Status");
        String locSource = aSource.replace("public enum ", "@eu.algites.lib.data.dataobject.AIaDataObject(description = \"Status\""
                + AIcDefsCodegenCanonicalSourceEmitter.identityMetadata(locKey, true) + ")\npublic enum ");
        return new Output("java", "Status.java", locSource, locKey, null);
    }

    @Test
    public void preservesStructuredIdentitiesAcrossMerges() throws Exception {
        String locSource = "package demo;\n/**\n * Documentation only.\n */\npublic enum Status { READY, HOLD; }\n";
        Output locA = output("json", "1", locSource);
        Output locB = output("xml", "1", locSource);
        Output locC = output("yaml", "1", locSource);
        Output locMerged = AIcDefsCodegenEnumCoalescer.merge("Status.java",
                AIcDefsCodegenEnumCoalescer.merge("Status.java", locA, locB), locC);
        Assert.assertEquals(locMerged.identities(), List.of(locA.typeIdentity(), locB.typeIdentity(), locC.typeIdentity()));
        var locRoot = Files.createTempDirectory("defs-enum-identities-");
        var locSourceRoot = Files.createDirectories(locRoot.resolve("java.gen/demo"));
        Files.writeString(locSourceRoot.resolve("Status.java"), locMerged.sourceText());
        var locResolved = AIcDefsCodegenExternalContractIndex.resolveStructured(List.of(locRoot),
                new java.util.LinkedHashSet<>(locMerged.identities()));
        Assert.assertEquals(locResolved.keySet(), new java.util.LinkedHashSet<>(locMerged.identities()));
        Assert.assertTrue(locResolved.values().stream().allMatch(aValue -> "demo.Status".equals(aValue.javaType())));
        Assert.assertEquals(AIcDefsCodegenEnumCoalescer.merge("Status.java", locMerged, locB), locMerged);
        Assert.assertEquals(AIcDefsCodegenEnumCoalescer.merge("Status.java",
                AIcDefsCodegenEnumCoalescer.merge("Status.java", locC, locB), locA), locMerged);
        Assert.expectThrows(IllegalArgumentException.class, () -> AIcDefsCodegenEnumCoalescer.merge("Status.java", locA, output("xml", "2", locSource)));
        Assert.expectThrows(IllegalArgumentException.class, () -> AIcDefsCodegenEnumCoalescer.merge("Status.java", locA, output("xml", "1", locSource.replace("HOLD", "ERROR"))));
    }
}
