package eu.algites.tool.codegen.defs.model;

import eu.algites.lib.data.dataobject.AIaDataObject;
import eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema;
import eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema;
import eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema;
import eu.algites.lib.data.smartdataobject.AIiSmartDataObject;
import eu.algites.tool.codegen.defs.model.impl.AIcgdSourceBindingGroup_1;
import eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBindingGroup_1;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Verifies the currently generated product model, independent of bootstrap. */
public class AItcCanonicalSourceBindingGroupTest {
    @Test
    public void testGroupLifecycle() {
        var locValue = new AIcgdSourceBindingGroup_1();
        Assert.assertFalse(locValue._isPresent_InputKind());
        locValue.setInputKind(AIngSourceInputKind_1.JSONDEFS);
        Assert.assertTrue(locValue._isPresent_InputKind());
        Assert.assertEquals(locValue.getInputKind(), AIngSourceInputKind_1.JSONDEFS);
        locValue._unset_InputKind();
        Assert.assertFalse(locValue._isPresent_InputKind());
    }

    @Test
    public void testUnifiedReadAndMutableContracts() {
        Assert.assertTrue(AIigSourceBindingGroup_1.class.isAssignableFrom(AIigdSourceBindingGroup_1.class));
        Assert.assertTrue(AIiSmartDataObject.class.isAssignableFrom(AIigdSourceBindingGroup_1.class));
        Assert.assertTrue(AIigdSourceBindingGroup_1.class.isAssignableFrom(AIcgdSourceBindingGroup_1.class));
        Assert.assertNotNull(AIigSourceBindingGroup_1.class.getDeclaredAnnotation(AIaDataObject.class));
        Assert.assertNotNull(AIigSourceBindingGroup_1.class.getDeclaredAnnotation(AIaDataObjectJsonSchema.class));
        Assert.assertNotNull(AIigSourceBindingGroup_1.class.getDeclaredAnnotation(AIaDataObjectYamlSchema.class));
        Assert.assertNotNull(AIigSourceBindingGroup_1.class.getDeclaredAnnotation(AIaDataObjectXmlSchema.class));
    }
    @Test
    public void testCanonicalModelCollectionAndElementAnnotations() throws NoSuchMethodException {
        var locRead = AIigCanonicalModel_1.class;
        var locMutable = eu.algites.tool.codegen.defs.model.impl.intf.AIigdCanonicalModel_1.class;
        var locImplementation = eu.algites.tool.codegen.defs.model.impl.AIcgdCanonicalModel_1.class;
        for (var locType : new Class<?>[] {locRead, locMutable, locImplementation}) {
            Assert.assertEquals(locType.getMethod("getTypesList").getReturnType(),
                    eu.algites.lib.common.list.AIiBoundedList.class);
        }
        Assert.assertTrue(locImplementation.getGenericSuperclass() instanceof java.lang.reflect.ParameterizedType);
        Assert.assertNotNull(AIigElement_1.class.getDeclaredAnnotation(AIaDataObjectJsonSchema.class));
        Assert.assertNotNull(AIigElement_1.class.getDeclaredAnnotation(AIaDataObjectYamlSchema.class));
        Assert.assertNotNull(AIigElement_1.class.getDeclaredAnnotation(AIaDataObjectXmlSchema.class));
    }
}
