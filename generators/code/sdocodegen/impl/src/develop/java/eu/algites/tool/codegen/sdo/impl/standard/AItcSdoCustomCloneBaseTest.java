package eu.algites.tool.codegen.sdo.impl.standard;

import org.testng.Assert;
import org.testng.annotations.Test;

/** TestNG coverage for configurable writable/proxy parents of generated Java SDOs. */
public final class AItcSdoCustomCloneBaseTest {
    /** Confirms that both superclass selectors affect generated source only when set. */
    @Test public void testCustomParentsAndDefaultCompatibility() {
        var input = new AItcSdoXmlFieldProjectionTest.Names("input");
        var mutable = new AItcSdoXmlFieldProjectionTest.Names("mutable");
        var concrete = new AItcSdoXmlFieldProjectionTest.Names("concrete");
        var contract = AItcSdoXmlFieldProjectionTest.AIigChild_1.class;
        var unchanged = new AIcSdoCodegenService().generate(contract, "gd", input, mutable,
                concrete, "intf", "impl").implementation().source();
        Assert.assertTrue(unchanged.contains("extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObject<"));
        Assert.assertTrue(unchanged.contains("extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<"));
        var configured = new AIcSdoCodegenService(
                "example.project.CustomSdoBase", "example.project.CustomRopBase");
        var customized = configured.generate(contract, "gd", input, mutable,
                concrete, "intf", "impl").implementation().source();
        Assert.assertTrue(customized.contains("extends example.project.CustomSdoBase<"));
        Assert.assertTrue(customized.contains("extends example.project.CustomRopBase<"));
    }
}
