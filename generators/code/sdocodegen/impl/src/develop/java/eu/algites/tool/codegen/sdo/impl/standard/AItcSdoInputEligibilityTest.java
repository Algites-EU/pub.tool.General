package eu.algites.tool.codegen.sdo.impl.standard;

import eu.algites.lib.data.dataobject.AIaDataObject;
import eu.algites.lib.data.dataobject.AIiDataObject;
import eu.algites.lib.data.dataobject.jsondefs.AIaDataObjectJsonSchema;
import eu.algites.lib.data.dataobject.xmldefs.AIiXmlDataObjectNamespace;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Contract selection must use metadata, not a naming-convention prefix. */
public class AItcSdoInputEligibilityTest {
    public interface ChoiceHelper extends AIiDataObject { }
    public interface NamespaceMarker extends AIiDataObject, AIiXmlDataObjectNamespace { }
    @AIaDataObject
    public interface NeutralContract extends AIiDataObject { }
    public interface NeutralDescendant extends NeutralContract { }
    @AIaDataObjectJsonSchema(schemaId = "test", schemaVersion = 1)
    public interface Projection extends NeutralContract { }

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectXmlSchema(namespaceLocalName = "Projection")
    public interface XmlProjection extends NeutralContract { }
    @AIaDataObject
    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectXmlSchema(namespaceLocalName = "Independent")
    public interface IndependentXmlContract extends NeutralContract { }

    @Test
    public void testChoiceAndNamespaceAreNotGenerationInputs() {
        Assert.assertFalse(AIcSdoCodegenService.isSdoInput(ChoiceHelper.class));
        Assert.assertFalse(AIcSdoCodegenService.isReadContract(NamespaceMarker.class));
        Assert.assertFalse(AIcSdoCodegenService.isSdoInput(NamespaceMarker.class));
    }

    @Test
    public void testNeutralContractAndDescendantAreGenerationInputs() {
        Assert.assertTrue(AIcSdoCodegenService.isSdoInput(NeutralContract.class));
        Assert.assertTrue(AIcSdoCodegenService.isSdoInput(NeutralDescendant.class));
        Assert.assertFalse(AIcSdoCodegenService.isSdoInput(Projection.class));
        Assert.assertFalse(AIcSdoCodegenService.isSdoInput(XmlProjection.class));
        Assert.assertTrue(AIcSdoCodegenService.isSdoInput(IndependentXmlContract.class));
    }
    @Test
    public void testRetiredImplementationIsNotOnTheProductClasspath() {
        Assert.expectThrows(ClassNotFoundException.class, () -> Class.forName(
                "eu.algites.tool.codegen.sdo.old.impl.standard.AIcSdoCodegenService", false,
                AIcSdoCodegenService.class.getClassLoader()));
    }
}
