package eu.algites.tool.codegen.sdo.impl.standard;

import org.testng.Assert;
import org.testng.annotations.Test;

/** TestNG coverage for configurable writable/proxy parents of generated Java SDOs. */
public final class AItcSdoCustomCloneBaseTest {
    /** A valid application-specific typed base. */
    public abstract static class CustomSdoBase<
            SELF extends CustomSdoBase<SELF, ROP>,
            ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<SELF>>
            extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<SELF, ROP> {
        /** Initialize an empty typed object. */
        protected CustomSdoBase() { }
        /** Initialize a typed object from its mapping.
         * @param aMapping initial field values
         */
        protected CustomSdoBase(
                java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) {
            super(aMapping);
        }
    }

    /** A valid application-specific proxy base. */
    public abstract static class CustomRopBase<
            PO extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObject<?, ?>>
            extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<PO> {
        /** Initialize the proxy for its mutable owner.
         * @param aOwner writable SDO
         */
        protected CustomRopBase(PO aOwner) { super(aOwner); }
    }

    /** Confirms that both superclass selectors affect generated source only when set. */
    @Test public void testCustomParentsAndDefaultCompatibility() {
        var input = new AItcSdoXmlFieldProjectionTest.Names("input");
        var mutable = new AItcSdoXmlFieldProjectionTest.Names("mutable");
        var concrete = new AItcSdoXmlFieldProjectionTest.Names("concrete");
        var contract = AItcSdoXmlFieldProjectionTest.AIigChild_1.class;
        var unchanged = new AIcSdoCodegenService("common", "common", "common", "smoke", new AItcSdoXmlFieldProjectionTest.Names("input"), "smoke", new AItcSdoXmlFieldProjectionTest.Names("concrete")).generate(contract, "gd", input, mutable,
                concrete, "intf", "impl").implementation().source();
        Assert.assertTrue(unchanged.contains("extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<"));
        Assert.assertTrue(unchanged.contains("extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<"));
        var configured = new AIcSdoCodegenService("common", "common", "common", "smoke", new AItcSdoXmlFieldProjectionTest.Names("input"), "smoke", new AItcSdoXmlFieldProjectionTest.Names("concrete"),
                CustomSdoBase.class.getCanonicalName(), CustomRopBase.class.getCanonicalName());
        var customized = configured.generate(contract, "gd", input, mutable,
                concrete, "intf", "impl").implementation().source();
        Assert.assertTrue(customized.contains("extends " + CustomSdoBase.class.getCanonicalName() + "<"));
        Assert.assertTrue(customized.contains("extends " + CustomRopBase.class.getCanonicalName() + "<"));
    }
    /** The common base is not a valid parent for generated typed SDOs. */
    @Test public void testCommonBaseRejected() {
        var input = new AItcSdoXmlFieldProjectionTest.Names("input");
        var mutable = new AItcSdoXmlFieldProjectionTest.Names("mutable");
        var concrete = new AItcSdoXmlFieldProjectionTest.Names("concrete");
        var service = new AIcSdoCodegenService("common", "common", "common", "smoke", new AItcSdoXmlFieldProjectionTest.Names("input"), "smoke", new AItcSdoXmlFieldProjectionTest.Names("concrete"),
                "eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObject",
                "eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy");
        var failure = Assert.expectThrows(
                eu.algites.tool.codegen.common.AIxCodegenValidationException.class,
                () -> service.generate(AItcSdoXmlFieldProjectionTest.AIigChild_1.class,
                        "gd", input, mutable, concrete, "intf", "impl"));
        Assert.assertTrue(failure.getMessage().contains("AIcTypedSmartDataObject"));
        Assert.assertEquals(failure.getDefinitionId(), AIsSdoCodegenDiagnosticIds.Error.E00055__CONFIGURED_SDO_BASE_MUST_EXTEND);
    }
    @Test public void testMissingConfiguredBase() {
        var locNames = new AItcSdoXmlFieldProjectionTest.Names("input");
        var locService = new AIcSdoCodegenService("common", "common", "common", "smoke", new AItcSdoXmlFieldProjectionTest.Names("input"), "smoke", new AItcSdoXmlFieldProjectionTest.Names("concrete"), "example.missing.Base",
                "eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy");
        var locFailure = Assert.expectThrows(
                eu.algites.tool.codegen.common.AIxCodegenValidationException.class,
                () -> locService.generate(AItcSdoXmlFieldProjectionTest.AIigChild_1.class,
                        "gd", locNames, locNames, locNames, "intf", "impl"));
        Assert.assertEquals(locFailure.getDefinitionId(), AIsSdoCodegenDiagnosticIds.Error.E00183__CONFIGURED_SDO_BASE_CLASS_NOT_FOUND);
        Assert.assertTrue(locFailure.getCause() instanceof ClassNotFoundException);
    }
}
