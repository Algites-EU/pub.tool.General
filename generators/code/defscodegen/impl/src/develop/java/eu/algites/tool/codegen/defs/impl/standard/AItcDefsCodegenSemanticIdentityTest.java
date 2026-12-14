package eu.algites.tool.codegen.defs.impl.standard;

import java.util.*;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import static eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenSemanticIdentity.*;

/** Verifies deterministic allocation, equivalence and preservation of nominal declarations. */
public final class AItcDefsCodegenSemanticIdentityTest {
    private static Candidate candidate(String aId, String aHash, boolean aSynthetic) {
        String locIdentityHash = switch(aId) {
            case "A" -> "a".repeat(64); case "B" -> "b".repeat(64);
            case "C" -> "c".repeat(64); default -> "d".repeat(64);
        };
        var locStructure = new Description(List.of("example.model", aId),
                List.of("demo/model", aId), locIdentityHash, aHash.repeat(64),
                aHash, aSynthetic, false);
        return new Candidate(0, "JSONDEFS", aId, "Config", List.of("config"),
                locStructure, true, aSuffix -> List.of("config" + aSuffix.toLowerCase(Locale.ROOT)));
    }

    @DataProvider
    public Object[][] strategies() {
        return Arrays.stream(ConflictKind.values()).filter(k->k!=ConflictKind.FAIL)
                .map(k -> new Object[]{k}).toArray(Object[][]::new);
    }

    @Test(dataProvider="strategies")
    public void equivalenceAndCollisionResolution(ConflictKind aStrategy) {
        var locCandidates=List.of(candidate("A","1",true),candidate("B","2",true),
                candidate("C","1",true),candidate("D","3",true));
        var locPlan=allocate(locCandidates,aStrategy,DisambiguationKind.ON_CONFLICT);
        Assert.assertEquals(locPlan.get(new CandidateKey(0,"C")).representative(),"A");
        Assert.assertEquals(locPlan.values().stream()
                .map(a->List.of(a.postfix(),a.subpackage())).distinct().count(),3L);
        var locReversedCandidates = new ArrayList<>(locCandidates);
        Collections.reverse(locReversedCandidates);
        Assert.assertEquals(allocate(locReversedCandidates,aStrategy,DisambiguationKind.ON_CONFLICT),locPlan);
    }

    @Test
    public void alwaysIdentityHashIsStableWhenNewConflictingTypeIsAdded() {
        var locA=candidate("A","1",true);
        var locB=candidate("B","2",true);
        var locStrategy=ConflictKind.SEMANTIC_NAME_IDENTITY_HASH_PART_POSTFIX;
        var locBefore=allocate(List.of(locA),locStrategy,DisambiguationKind.ALWAYS);
        var locAfter=allocate(List.of(locA,locB),locStrategy,DisambiguationKind.ALWAYS);
        Assert.assertFalse(locBefore.get(new CandidateKey(0,"A")).postfix().isEmpty());
        Assert.assertEquals(locBefore.get(new CandidateKey(0,"A")),locAfter.get(new CandidateKey(0,"A")));
    }

    @Test
    public void explicitNamedTypesAreNeverMerged() {
        var plan = allocate(List.of(candidate("A","1",false),candidate("B","1",false)),
                ConflictKind.SEMANTIC_NAME_STRUCTURAL_HASH_PART_POSTFIX,DisambiguationKind.ON_CONFLICT);
        Assert.assertTrue(plan.values().stream().allMatch(a -> a.representative().isEmpty()));
        Assert.assertEquals(plan.values().stream().map(Assignment::postfix).distinct().count(),2L);
    }

    @Test(expectedExceptions=IllegalArgumentException.class,expectedExceptionsMessageRegExp=".*Output path collision:.*")
    public void failStrategyRejectsDifferentStructures() {
        allocate(List.of(candidate("A","1",true),candidate("B","2",true)),
                ConflictKind.FAIL,DisambiguationKind.ON_CONFLICT);
    }
}
