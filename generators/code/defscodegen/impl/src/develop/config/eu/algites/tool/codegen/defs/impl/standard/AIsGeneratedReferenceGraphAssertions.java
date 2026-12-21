package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.lib.data.dataobject.AIiVariantValue;
import eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject;
import eu.algites.lib.data.smartdataobject.AIiSdoMergePolicy;
import eu.algites.lib.data.smartdataobject.impl.common.*;
import java.util.Map;
import static example.referencephase10.AIigCodegenReference_1.CONST.*;
import org.testng.Assert;

/** Graph assertions executed against the compiled shared reference contracts. */
public final class AIsGeneratedReferenceGraphAssertions {
    private AIsGeneratedReferenceGraphAssertions() { }

    public static void verify(AIcSmartDataObject<?, ?> aSource, Map<String, ?> aData,
                       AIcSmartDataObjectBindingRegistry aRegistry) throws Exception {
        Assert.assertEquals(DATA_FIELD_NAME___SCORES, "Scores");
        Assert.assertEquals(SEMANTIC_FIELD_NAME___SCORES_LIST, "ScoresList");
        Assert.assertEquals(DATA_FIELD_NAME___TAGS, "Tags");
        Assert.assertEquals(SEMANTIC_FIELD_NAME___TAGS_SET, "TagsSet");
        var locType = aSource.getClass();
        var locRoot = new AIcVariantSmartDataObject((AIiTypedSmartDataObject) aSource);
        var locIdentity = locRoot.getSchemaIdentity();
        Assert.assertNotNull(locIdentity);
        var locLate = AIcSmartDataObjectBindingRegistry.builder().build();
        var locPinned = locLate.snapshot();
        var locOpen = AIsVariantSmartDataObjects.fromData(locIdentity, aData, locPinned);
        Assert.assertFalse(locOpen.isTyped());
        for (var locBinding : aRegistry.getBindings()) locLate.register(locBinding.getImplementationClass());
        Assert.assertNull(locPinned.resolveSchemaBinding(locIdentity));
        var locMaterialized = AIsVariantSmartDataObjects.materialize(locOpen, locLate);
        Assert.assertTrue(locMaterialized.isTyped());
        Assert.assertEquals(locMaterialized.getTypedObject().getClass(), locType);
        Assert.assertEquals(locMaterialized.getEffectiveValue(SEMANTIC_FIELD_NAME___NAME), aData.get(DATA_FIELD_NAME___NAME));
        Assert.assertFalse(locOpen.isTyped());
        Assert.assertTrue(AIsVariantSmartDataObjects.fromData(locIdentity, aData, locLate).isTyped());

        var locShared = new AIcVariantSmartDataObject();
        locShared.setField("Label", "original");
        locShared.setField("Back", locShared);
        locRoot.setField(SEMANTIC_FIELD_NAME___METADATA, locShared);
        locRoot.setField(SEMANTIC_FIELD_NAME___DEFAULT_VALUE, new AIiVariantValue.ObjectValue(locShared));
        var locClone = aSource.deepClone();
        var locClonedShared = (AIcVariantSmartDataObject) locClone.getRawValue(SEMANTIC_FIELD_NAME___METADATA);
        Assert.assertNotSame(locClonedShared, locShared);
        Assert.assertSame(((AIiVariantValue.ObjectValue) locClone.getRawValue(SEMANTIC_FIELD_NAME___DEFAULT_VALUE)).value(), locClonedShared);
        Assert.assertSame(locClonedShared.getRawValue("Back"), locClonedShared);
        var locProxy = locRoot.getReadOnlyProxy();
        var locProjected = locShared.getReadOnlyProxy();
        Assert.assertSame(locProxy.getRawValue(SEMANTIC_FIELD_NAME___METADATA), locProjected);
        Assert.assertSame(((AIiVariantValue.ObjectValue) locProxy.getRawValue(SEMANTIC_FIELD_NAME___DEFAULT_VALUE)).value(), locProjected);
        Assert.assertSame(locProjected.getRawValue("Back"), locProjected);
        locShared.setField("Label", "changed");
        Assert.assertEquals(locProjected.getEffectiveValue("Label"), "changed");
        Assert.assertEquals(locClonedShared.getEffectiveValue("Label"), "original");
        Assert.assertNotSame(locClone.getRawValue(SEMANTIC_FIELD_NAME___COMPONENT), aSource.getRawValue(SEMANTIC_FIELD_NAME___COMPONENT));
        Assert.assertNotSame(locClone.getRawValue(SEMANTIC_FIELD_NAME___SCORES_LIST), aSource.getRawValue(SEMANTIC_FIELD_NAME___SCORES_LIST));
        Assert.assertNotSame(locClone.getRawValue(SEMANTIC_FIELD_NAME___TAGS_SET), aSource.getRawValue(SEMANTIC_FIELD_NAME___TAGS_SET));
        Assert.assertEquals(locClone.getRawValue(SEMANTIC_FIELD_NAME___SCORES_LIST), aSource.getRawValue(SEMANTIC_FIELD_NAME___SCORES_LIST));
        Assert.assertEquals(locClone.getRawValue(SEMANTIC_FIELD_NAME___TAGS_SET), aSource.getRawValue(SEMANTIC_FIELD_NAME___TAGS_SET));

        var locAssigned = (AIcSmartDataObject<?, ?>) locType.getConstructor().newInstance();
        locAssigned.assignReferencesFrom(aSource);
        Assert.assertSame(locAssigned.getRawValue(SEMANTIC_FIELD_NAME___METADATA), locShared);
        var locDeepAssigned = (AIcSmartDataObject<?, ?>) locType.getConstructor().newInstance();
        locDeepAssigned.assignFromDeepCloneOf(aSource);
        var locAssignedShared = (AIcVariantSmartDataObject) locDeepAssigned.getRawValue(SEMANTIC_FIELD_NAME___METADATA);
        Assert.assertNotSame(locAssignedShared, locShared);
        Assert.assertSame(locAssignedShared.getRawValue("Back"), locAssignedShared);
        Assert.assertSame(((AIiVariantValue.ObjectValue) locDeepAssigned.getRawValue(SEMANTIC_FIELD_NAME___DEFAULT_VALUE)).value(), locAssignedShared);

        locClone.mergeFromDeepCloneOf(aSource, AIiSdoMergePolicy.standard());
        Assert.assertSame(locClone.getRawValue(SEMANTIC_FIELD_NAME___METADATA), locClonedShared);
        Assert.assertSame(((AIiVariantValue.ObjectValue) locClone.getRawValue(SEMANTIC_FIELD_NAME___DEFAULT_VALUE)).value(), locClonedShared);
        Assert.assertSame(locClonedShared.getRawValue("Back"), locClonedShared);
        Assert.assertEquals(locClonedShared.getEffectiveValue("Label"), "changed");
        locShared.setField("Label", "after merge");
        Assert.assertEquals(locClonedShared.getEffectiveValue("Label"), "changed");
        Assert.expectThrows(IllegalArgumentException.class,
                () -> AIsSmartDataObjectDataTree.toData(aSource, aRegistry));
    }
}
