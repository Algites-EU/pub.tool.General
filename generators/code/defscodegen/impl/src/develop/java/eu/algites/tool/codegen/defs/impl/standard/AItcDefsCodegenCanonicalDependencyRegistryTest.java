package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.common.AIcCodegenNamingProfileResolver;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElementList;
import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalElement;
import eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Regression contracts for the lookup-only canonical dependency graph. */
public final class AItcDefsCodegenCanonicalDependencyRegistryTest {
    private static final String URL = "https://example.org/base_1.jsondef.schema.json";
    private static final String XML = """
            <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
                xmlns:t="urn:base" targetNamespace="urn:base">
                <xs:complexType name="Base"><xs:sequence>
                    <xs:element name="TechnologyKind" type="xs:string"/>
                </xs:sequence></xs:complexType>
                <xs:complexType name="Child"><xs:complexContent><xs:extension base="t:Base">
                    <xs:sequence><xs:element name="Other" type="xs:string"/></xs:sequence>
                </xs:extension></xs:complexContent></xs:complexType>
            </xs:schema>
            """;

    private static AIcCodegenNamingProfileResolver.Profile profile() {
        return new AIcCodegenNamingProfileResolver.Profile("test",
                Map.of("standard_getter", "unused", "standard_setter", "unused"),
                Map.of(), Map.of(), Map.of(), 1, Map.of());
    }

    @Test
    public void AIcResolverInheritedExternalFields() {
        var registry = new AIcDefsCodegenCanonicalDependencyRegistry(profile(),
                List.of(), List.of(), Set.of(), Map.of("base.xsd", XML), Map.of());
        var child = registry.resolve("{urn:base}Child").orElseThrow();
        var resolver = new AIcDefsCodegenCanonicalModelResolver(List.of(child), registry);
        Assert.assertEquals(resolver.effectiveFields(child).stream().map(AIcDefsCanonicalElement::name).toList(),
                List.of("Other", "TechnologyKind"));
        Assert.assertSame(resolver.resolve(child.identity(), null).orElseThrow(), child);
        Assert.assertTrue(resolver.resolve("urn:missing", null).isEmpty());
    }

    @Test
    public void AIcExactJsonAliasesAndCache() {
        Map<String,Object> schema = Map.of("$id", URL, "$ref", "#/$defs/Base", "$defs", Map.of(
                "Base", Map.of("type", "object", "$anchor", "base", "properties",
                        Map.of("TechnologyKind", Map.of("type", "string"))),
                "Other", Map.of("type", "object", "properties", Map.of("Name", Map.of("type", "string")))));
        var registry = new AIcDefsCodegenCanonicalDependencyRegistry(profile(),
                List.of(new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.JSONDEFS, URL, schema)),
                List.of(), Set.of(), Map.of(), Map.of());
        var node = registry.resolve(URL + "#/$defs/Base").orElseThrow();
        Assert.assertSame(registry.resolve(URL).orElseThrow(), node);
        Assert.assertSame(registry.resolve(URL + "#base").orElseThrow(), node);
        Assert.assertSame(registry.resolve(URL + "#").orElseThrow(), node);
        Assert.assertEquals(((AIcDefsCanonicalElement)((AIcDefsCanonicalElementList)node.structure())
                .children().getFirst()).name(), "TechnologyKind");
        Assert.assertNotSame(registry.resolve(URL + "#/$defs/Other").orElseThrow(), node);
        Assert.assertTrue(registry.resolve(URL + "#/$defs/Unknown").isEmpty());
    }

    @Test
    public void AIcXsdParentAndMembersAreCanonical() {
        var registry = new AIcDefsCodegenCanonicalDependencyRegistry(profile(),
                List.of(), List.of(), Set.of(), Map.of("base.xsd", XML), Map.of());
        var base = registry.resolve("{urn:base}Base").orElseThrow();
        var child = registry.resolve("{urn:base}Child").orElseThrow();
        Assert.assertEquals(child.inheritedFromTypes(), List.of("{urn:base}Base"));
        Assert.assertEquals(((AIcDefsCanonicalElement)((AIcDefsCanonicalElementList)base.structure())
                .children().getFirst()).name(), "TechnologyKind");
        Assert.assertSame(registry.resolve("xml:type:{urn:base}Base").orElseThrow(), base);
        Assert.assertTrue(registry.resolve("xml:element:{urn:base}Base").isEmpty());
    }

    @Test
    public void AIcSharedLogicalIdentityMergesRepresentations() {
        Map<String,Object> schema = Map.of("x-algites-schema-id", "urn:shared", "type", "object",
                "properties", Map.of("Name", Map.of("type", "string")));
        var registry = new AIcDefsCodegenCanonicalDependencyRegistry(profile(), List.of(
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.JSONDEFS, "a.json", schema),
                new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.YAMLDEFS, "a.yaml", schema)),
                List.of(), Set.of(), Map.of(), Map.of());
        var node = registry.resolve("urn:shared").orElseThrow();
        Assert.assertEquals(node.sourceBindings().keySet(), Set.of(AIngSourceInputKind_1.JSONDEFS, AIngSourceInputKind_1.YAMLDEFS));
        Assert.assertSame(registry.resolve("urn:shared", AIngSourceInputKind_1.JSONDEFS).orElseThrow(), node);
        Assert.assertSame(registry.resolve("urn:shared", AIngSourceInputKind_1.YAMLDEFS).orElseThrow(), node);
    }

    @Test
    public void AIcPrimaryPipelineDoesNotIncludeDependencyInPayload() {
        var source = new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.JSONDEFS, "child.json",
                Map.of("type", "object", "properties", Map.of("Base", Map.of("$ref", URL))));
        var dependency = new AIcdDefsCodegenSourceDocument(AIngSourceInputKind_1.JSONDEFS, URL,
                Map.of("$id", URL, "type", "object", "properties", Map.of("Name", Map.of("type", "string"))));
        var pipeline = new AIcDefsCodegenCanonicalPipeline(profile(), ignored -> {}, Set.of(),
                Map.of(), Map.of(), List.of(source, dependency));
        var result = pipeline.process(List.of(source), Set.of(URL));
        Assert.assertEquals(result.dependencies().resources(), Set.of(URL));
        Assert.assertEquals(result.types().size(), 1);
        Assert.assertEquals(((List<?>)result.payload().get("types")).size(), 1);
        Assert.assertTrue(result.dependencies().resolve(URL).isPresent());
        Assert.assertTrue(result.dependencies().resolve(source.resource()).isEmpty());
    }
}
