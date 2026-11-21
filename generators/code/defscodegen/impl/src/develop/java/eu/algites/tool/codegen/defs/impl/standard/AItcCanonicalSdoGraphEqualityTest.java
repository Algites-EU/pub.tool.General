package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.defs.impl.standard.model.AIcDefsCanonicalSourceBinding;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Verifies that canonical model wrappers inherit the shared SDO graph-equality
 * policy instead of overriding the final SDO equality and hash methods.
 */
public final class AItcCanonicalSdoGraphEqualityTest {
    /**
     * Independently created wrappers with the same raw field graph compare equal.
     * Equal graphs must also produce the same hash value.
     */
    @Test
    public void independentEqualSourceBindingsHaveTheSameHash() {
        var first = new AIcDefsCanonicalSourceBinding("schema.json", "#/properties/name", "field");
        var second = new AIcDefsCanonicalSourceBinding("schema.json", "#/properties/name", "field");
        Assert.assertEquals(first, second);
        Assert.assertEquals(first.hashCode(), second.hashCode());
    }

    /** Different canonical source pointers must not compare equal. */
    @Test
    public void differentRawFieldsAreNotEqual() {
        var first = new AIcDefsCanonicalSourceBinding("schema.json", "#/properties/name", "field");
        var second = new AIcDefsCanonicalSourceBinding("schema.json", "#/properties/age", "field");
        Assert.assertNotEquals(first, second);
    }
}
