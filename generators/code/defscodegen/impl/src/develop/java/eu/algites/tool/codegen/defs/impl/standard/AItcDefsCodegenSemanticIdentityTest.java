package eu.algites.tool.codegen.defs.impl.standard;

import java.util.*;
import eu.algites.tool.codegen.defs.model.*;
import eu.algites.tool.codegen.defs.impl.standard.model.*;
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
    @Test
    public void crossFormatAllocationUsesSelectedIdentity() {
        for (boolean sameOwner : List.of(false, true)) {
            for (boolean sameHierarchy : List.of(false, true)) {
                var a = new Candidate(0, "JSONDEFS", "a", "Config", List.of("config"),
                        new Description(List.of("owner-a", "Config"), List.of("shared", "Config"),
                                "a".repeat(64), "1".repeat(64), "1", false, false),
                        true, suffix -> List.of("config" + suffix));
                String owner = sameOwner ? "owner-a" : "owner-b";
                var b = new Candidate(1, "XMLDEFS", "b", "Config", List.of("config"),
                        new Description(sameHierarchy ? List.of(owner, "Config") : List.of(owner, "Nested", "Config"),
                                List.of("shared", "Config"), "b".repeat(64), "1".repeat(64), "1", false, false),
                        true, suffix -> List.of("config" + suffix));
                if (sameOwner) {
                    var plan = allocate(List.of(a,b), ConflictKind.FAIL, DisambiguationKind.ON_CONFLICT);
                    Assert.assertTrue(plan.values().stream().allMatch(x -> x.postfix().isEmpty() && x.subpackage().isEmpty()));
                } else {
                    Assert.expectThrows(IllegalArgumentException.class,
                            () -> allocate(List.of(a,b), ConflictKind.FAIL, DisambiguationKind.ON_CONFLICT));
                    var plan = allocate(List.of(a,b), ConflictKind.SEMANTIC_NAME_SIMPLE_NUMBER_POSTFIX, DisambiguationKind.ON_CONFLICT);
                    Assert.assertEquals(plan.values().stream().map(Assignment::postfix).distinct().count(), 2L);
                }
            }
        }
    }

    @Test
    public void sameLocalNameUnderDifferentOwnersDoesNotConflict() {
        var locKind = AIngSourceInputKind_1.JSONDEFS;
        var locResource = "model.json";
        var locSchema = new AIcDefsCodegenCanonicalIdentityIndex.SchemaKey(null, List.of("example"), "model", "1");
        var locBindings = Map.of(locKind, List.of(new AIcDefsCanonicalSourceBinding(locResource, "#", "root")));
        var locRoots = new ArrayList<AIcDefsCanonicalType>();
        for (String locOwner : List.of("First", "Second")) {
            var locNested = new AIcDefsCanonicalType(locOwner + "/member", "PropertyAddress",
                    AIngDefinitionOrigin_1.SYNTHETIC, List.of(locOwner, "Address"), List.of(),
                    new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE, List.of()),
                    AIngResolutionState_1.RESOLVED, locBindings);
            locRoots.add(new AIcDefsCanonicalType(locOwner, locOwner, AIngDefinitionOrigin_1.NATIVE_DECLARATION,
                    List.of(), List.of(), new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE,
                            List.of(new AIcDefsCanonicalElement("Address", locNested, List.of(), locBindings))),
                    AIngResolutionState_1.RESOLVED, locBindings));
        }
        var locKeys = AIcDefsCodegenCanonicalIdentityIndex.declarationKeys(locRoots, Map.of(locResource, locSchema));
        var locPlan = planCanonicalNames(locRoots,
                List.of(new AIcdDefsCodegenSourceDocument(locKind, locResource, Map.of("type", "object"))),
                IdentityKind.SCHEMA_NAMESPACE_ID_OR_FOLDER_PATH, ConflictKind.FAIL, DisambiguationKind.ON_CONFLICT, locKeys);
        Assert.assertEquals(locPlan.assignments().get("First/member"), Assignment.UNCHANGED);
        Assert.assertEquals(locPlan.assignments().get("Second/member"), Assignment.UNCHANGED);
    }

    private static List<List<String>> repeatedSyntheticPaths(String aResource, AIngSourceInputKind_1 aKind) {
        var locBindings = Map.of(aKind, List.of(new AIcDefsCanonicalSourceBinding(aResource, "#", "root")));
        var locChildren = new ArrayList<AIiDefsCanonicalStructure>();
        var locIds = new ArrayList<String>();
        for (String locName : List.of("First", "Second")) {
            String locId = aResource + "#/" + locName + "#synthetic:synthetic_choice_variant_type";
            locIds.add(locId);
            var locSynthetic = new AIcDefsCanonicalType(locId, "Generated" + locName,
                    AIngDefinitionOrigin_1.SYNTHETIC, List.of("Root", "Choice"), List.of(),
                    new AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1.STRING, ""),
                    AIngResolutionState_1.RESOLVED, locBindings);
            locChildren.add(new AIcDefsCanonicalElement("Choice", locSynthetic, List.of(), locBindings));
        }
        var locRoot = new AIcDefsCanonicalType(aResource, "Root", AIngDefinitionOrigin_1.NATIVE_DECLARATION,
                List.of(), List.of(), new AIcDefsCanonicalElementList(AIngComposition_1.SEQUENCE, locChildren),
                AIngResolutionState_1.RESOLVED, locBindings);
        var locDoc = new AIcdDefsCodegenSourceDocument(aKind, aResource,
                Map.of("x-algites-schema-id", "example.root"));
        var locResult = describe(List.of(locRoot), List.of(locDoc), IdentityKind.SCHEMA_NAMESPACE_ID_OR_FOLDER_PATH);
        return locIds.stream().map(aId -> locResult.get(aId).semanticPath()).toList();
    }

    @Test
    public void repeatedSyntheticRolesAtSameMemberPathAreNumbered() {
        var locPaths = repeatedSyntheticPaths("model.json", AIngSourceInputKind_1.JSONDEFS);
        Assert.assertEquals(locPaths.get(0).get(locPaths.get(0).size() - 1), "@synthetic_choice_variant_type:1");
        Assert.assertEquals(locPaths.get(1).get(locPaths.get(1).size() - 1), "@synthetic_choice_variant_type:2");
        Assert.assertEquals(locPaths, repeatedSyntheticPaths("model.yaml", AIngSourceInputKind_1.YAMLDEFS));
    }
}
