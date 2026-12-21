"""Graph assertions against the generated shared reference SDOs."""
import pytest
from eu.algites.lib.data.dataobject.aii_variant_value import ObjectValue
from eu.algites.lib.data.smartdataobject.impl.common.aic_variant_smart_data_object import AIcVariantSmartDataObject
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_binding_registry import AIcSmartDataObjectBindingRegistry
from eu.algites.lib.data.smartdataobject.impl.common.ais_variant_smart_data_objects import AIsVariantSmartDataObjects
from eu.algites.lib.data.smartdataobject.impl.common.ais_smart_data_object_data_tree import AIsSmartDataObjectDataTree


def verify_generated_graph(aSource, aData, aRegistry, aContract):
    const = aContract.CONST
    assert const.DATA_FIELD_NAME___SCORES == "Scores"
    assert const.SEMANTIC_FIELD_NAME___SCORES_LIST == "ScoresList"
    assert const.DATA_FIELD_NAME___TAGS == "Tags"
    assert const.SEMANTIC_FIELD_NAME___TAGS_SET == "TagsSet"
    locRoot = AIcVariantSmartDataObject(aDelegate=aSource)
    locIdentity = locRoot.getSchemaIdentity()
    assert locIdentity is not None
    locLate = AIcSmartDataObjectBindingRegistry.builder().build()
    locPinned = locLate.snapshot()
    locOpen = AIsVariantSmartDataObjects.fromData(locIdentity, aData, locPinned)
    assert not locOpen.isTyped()
    for locBinding in aRegistry.getBindings():
        locLate.register(locBinding.getImplementationClass())
    assert locPinned.resolveSchemaBinding(locIdentity) is None
    locMaterialized = AIsVariantSmartDataObjects.materialize(locOpen, locLate)
    assert locMaterialized.isTyped()
    assert type(locMaterialized.getTypedObject()) is type(aSource)
    assert locMaterialized.getEffectiveValue(const.SEMANTIC_FIELD_NAME___NAME) == aData[const.DATA_FIELD_NAME___NAME]
    assert not locOpen.isTyped()
    assert AIsVariantSmartDataObjects.fromData(locIdentity, aData, locLate).isTyped()

    locShared = AIcVariantSmartDataObject()
    locShared.setField('Label', 'original')
    locShared.setField('Back', locShared)
    locRoot.setField(const.SEMANTIC_FIELD_NAME___METADATA, locShared)
    locRoot.setField(const.SEMANTIC_FIELD_NAME___DEFAULT_VALUE, ObjectValue(locShared))
    locClone = aSource.deepClone()
    locClonedShared = locClone.getRawValue(const.SEMANTIC_FIELD_NAME___METADATA)
    assert locClonedShared is not locShared
    assert locClone.getRawValue(const.SEMANTIC_FIELD_NAME___DEFAULT_VALUE).value is locClonedShared
    assert locClonedShared.getRawValue('Back') is locClonedShared
    locProxy = locRoot.getReadOnlyProxy()
    locProjected = locShared.getReadOnlyProxy()
    assert locProxy.getRawValue(const.SEMANTIC_FIELD_NAME___METADATA) is locProjected
    assert locProxy.getRawValue(const.SEMANTIC_FIELD_NAME___DEFAULT_VALUE).value is locProjected
    assert locProjected.getRawValue('Back') is locProjected
    locShared.setField('Label', 'changed')
    assert locProjected.getEffectiveValue('Label') == 'changed'
    assert locClonedShared.getEffectiveValue('Label') == 'original'
    assert locClone.getRawValue(const.SEMANTIC_FIELD_NAME___COMPONENT) is not aSource.getRawValue(const.SEMANTIC_FIELD_NAME___COMPONENT)
    assert locClone.getRawValue(const.SEMANTIC_FIELD_NAME___SCORES_LIST) is not aSource.getRawValue(const.SEMANTIC_FIELD_NAME___SCORES_LIST)
    assert locClone.getRawValue(const.SEMANTIC_FIELD_NAME___TAGS_SET) is not aSource.getRawValue(const.SEMANTIC_FIELD_NAME___TAGS_SET)
    assert list(locClone.getRawValue(const.SEMANTIC_FIELD_NAME___SCORES_LIST)) == list(aSource.getRawValue(const.SEMANTIC_FIELD_NAME___SCORES_LIST))
    assert set(locClone.getRawValue(const.SEMANTIC_FIELD_NAME___TAGS_SET)) == set(aSource.getRawValue(const.SEMANTIC_FIELD_NAME___TAGS_SET))

    locAssigned = type(aSource)()
    locAssigned.assignReferencesFrom(aSource)
    assert locAssigned.getRawValue(const.SEMANTIC_FIELD_NAME___METADATA) is locShared
    locDeepAssigned = type(aSource)()
    locDeepAssigned.assignFromDeepCloneOf(aSource)
    locAssignedShared = locDeepAssigned.getRawValue(const.SEMANTIC_FIELD_NAME___METADATA)
    assert locAssignedShared is not locShared
    assert locAssignedShared.getRawValue('Back') is locAssignedShared
    assert locDeepAssigned.getRawValue(const.SEMANTIC_FIELD_NAME___DEFAULT_VALUE).value is locAssignedShared

    locClone.mergeFromDeepCloneOf(aSource)
    assert locClone.getRawValue(const.SEMANTIC_FIELD_NAME___METADATA) is locClonedShared
    assert locClone.getRawValue(const.SEMANTIC_FIELD_NAME___DEFAULT_VALUE).value is locClonedShared
    assert locClonedShared.getRawValue('Back') is locClonedShared
    assert locClonedShared.getEffectiveValue('Label') == 'changed'
    locShared.setField('Label', 'after merge')
    assert locClonedShared.getEffectiveValue('Label') == 'changed'
    with pytest.raises(ValueError, match='Cyclic'):
        AIsSmartDataObjectDataTree.toData(aSource, aRegistry)
