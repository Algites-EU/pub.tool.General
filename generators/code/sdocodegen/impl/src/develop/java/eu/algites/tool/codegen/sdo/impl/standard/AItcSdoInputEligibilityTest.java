package eu.algites.tool.codegen.sdo.impl.standard;

import eu.algites.lib.data.dataobject.AIaDataObject;
import eu.algites.lib.data.dataobject.AIiDataObject;
import eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema;
import eu.algites.lib.data.dataobject.binding.xml.AIiXmlDataObjectNamespace;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Contract selection must use metadata, not a naming-convention prefix. */
public class AItcSdoInputEligibilityTest {
    public interface ChoiceHelper extends AIiDataObject { }
    public interface NamespaceMarker extends AIiDataObject, AIiXmlDataObjectNamespace { }
    @AIaDataObject
    public interface NeutralContract extends AIiDataObject { }
    public interface NeutralDescendant extends NeutralContract { }
    @AIaDataObject
    public interface AnnotatedDescendant extends NeutralContract { }
    @AIaDataObjectJsonSchema(schemaId = "test", schemaVersion = 1)
    public interface Projection extends NeutralContract { }

    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(namespaceLocalName = "Projection")
    public interface XmlProjection extends NeutralContract { }
    @AIaDataObject
    @eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(namespaceLocalName = "Independent")
    public interface IndependentXmlContract extends NeutralContract { }

    @Test
    public void testChoiceAndNamespaceAreNotGenerationInputs() {
        Assert.assertFalse(AIcSdoCodegenService.isSdoInput(ChoiceHelper.class));
        Assert.assertFalse(AIcSdoCodegenService.isReadContract(NamespaceMarker.class));
        Assert.assertFalse(AIcSdoCodegenService.isSdoInput(NamespaceMarker.class));
    }

    @Test
    public void testOnlyDirectlyAnnotatedContractsAreGenerationInputs() {
        Assert.assertTrue(AIcSdoCodegenService.isSdoInput(NeutralContract.class));
        Assert.assertFalse(AIcSdoCodegenService.isSdoInput(NeutralDescendant.class));
        Assert.assertTrue(AIcSdoCodegenService.isSdoInput(AnnotatedDescendant.class));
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
    @Test
    public void testIndependentContractTypeIdentity() throws Exception {
        var locUrls = java.util.Arrays.stream(System.getProperty("java.class.path")
                .split(java.io.File.pathSeparator))
                .map(java.nio.file.Path::of).map(java.nio.file.Path::toUri)
                .map(aUri -> {
                    try { return aUri.toURL(); }
                    catch (java.net.MalformedURLException locError) { throw new IllegalArgumentException(locError); }
                }).toArray(java.net.URL[]::new);
        try (var locLoader = new java.net.URLClassLoader(locUrls, ClassLoader.getPlatformClassLoader())) {
            Class<?> locContract = Class.forName(NeutralContract.class.getName(), false, locLoader);
            Assert.assertNotSame(locContract, NeutralContract.class);
            Assert.assertFalse(AIiDataObject.class.isAssignableFrom(locContract));
            Assert.assertTrue(AIcSdoCodegenService.isSdoInput(locContract));
            var locMetadata = AIsContractReflection.getDeclaredAnnotation(locContract, AIaDataObject.class);
            Assert.assertNotNull(locMetadata);
            Assert.assertEquals(locMetadata.annotationType(), AIaDataObject.class);
            var locSecond = AIsContractReflection.getDeclaredAnnotation(locContract, AIaDataObject.class);
            Assert.assertEquals(locMetadata, locSecond);
            Assert.assertEquals(locMetadata.hashCode(), locSecond.hashCode());
            Class<?> locProjection = Class.forName(Projection.class.getName(), false, locLoader);
            Assert.assertFalse(AIcSdoCodegenService.isSdoInput(locProjection));
            Assert.assertEquals(AIsContractReflection.getDeclaredAnnotation(locProjection,
                    AIaDataObjectJsonSchema.class).schemaId(), "test");
        }
    }
}
