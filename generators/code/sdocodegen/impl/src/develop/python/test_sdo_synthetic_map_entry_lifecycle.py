"""Exercise generated SDO map-entry state independently of wire serialization."""
import importlib
import sys

import pytest

from eu.algites.lib.data.dataobject.aii_variant_value import ObjectValue
from eu.algites.lib.data.smartdataobject.impl.common.aic_variant_smart_data_object import AIcVariantSmartDataObject
from eu.algites.tool.codegen.common.aix_codegen_validation_exception import AIxCodegenValidationException
from explicit_sdo_fixture import configured_service


@pytest.fixture
def map_contracts(tmp_path, monkeypatch):
    locPackage = 'sdo_synthetic_map_entry_fixture'
    locRoot = tmp_path / locPackage
    locRoot.mkdir()
    (locRoot / '__init__.py').touch()
    (locRoot / 'aiig_map_entry_1.py').write_text("""
from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.aii_variant_value import AIiVariantValue
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList
from eu.algites.lib.data.dataobject.xmldefs.aia_data_object_xml_schema import AIaDataObjectXmlSchema

@AIcdDataObject()
class AIigMapEntry_1(AIiDataObject, abstract=True):
    def _getKey(self) -> str: ...
    def _getValue(self) -> AIiVariantValue: ...

@AIcdDataObject()
class AIigMapHolder_1(AIiDataObject, abstract=True):
    __key_definitions__ = {'EntriesList': (('ByKey', ('Key',), True),)}
    @AIaDataObjectField(dataFieldName='Entries')
    def getEntriesList(self) -> AIiMultiMappedList[AIigMapEntry_1]: ...

@AIcdDataObject()
@AIaDataObjectXmlSchema(namespace='https://example.org/map', namespace_local_name='Entry')
class AIigXmlMapEntry_1(AIigMapEntry_1, abstract=True):
    pass
""", encoding='utf-8')
    monkeypatch.syspath_prepend(str(tmp_path))
    try:
        yield importlib.import_module(locPackage + '.aiig_map_entry_1')
    finally:
        for locName in tuple(sys.modules):
            if locName == locPackage or locName.startswith(locPackage + '.'):
                sys.modules.pop(locName, None)


def test_generated_entry_retains_special_state(tmp_path, map_contracts):
    locContract = map_contracts.AIigMapEntry_1
    locService = configured_service()
    locResult = locService.generate(locContract)
    locHolderResult = locService.generate(map_contracts.AIigMapHolder_1)
    for locGenerated in (locResult.mutable_interface, locResult.implementation,
                         locHolderResult.mutable_interface, locHolderResult.implementation):
        locTarget = tmp_path / locGenerated.relative_path
        locTarget.parent.mkdir(parents=True, exist_ok=True)
        locTarget.write_text(locGenerated.source, encoding='utf-8')
    importlib.invalidate_caches()
    locMutable = getattr(importlib.import_module(locResult.mutable_interface.module_name),
                         locResult.mutable_interface.type_name)
    locConcrete = getattr(importlib.import_module(locResult.implementation.module_name),
                          locResult.implementation.type_name)
    assert issubclass(locMutable, locContract)
    locValue = AIcVariantSmartDataObject()
    locValue.setField('Name', 'original')
    locWrapped = ObjectValue(locValue)
    locEntry = locConcrete(parent_property_key='key', parent_property_value=locWrapped)
    assert isinstance(locEntry, locMutable)
    assert locEntry._getKey() == 'key'
    assert locEntry._getValue() is locWrapped
    assert locEntry.getRawValues() == {}
    locClone = locEntry.deepClone()
    assert locClone._getKey() == 'key'
    locClonedValue = locClone._getValue().value
    assert locClonedValue is not locValue
    assert locClonedValue.getEffectiveValue('Name') == 'original'
    locProxy = locEntry.getReadOnlyProxy()
    assert locProxy._getKey() == 'key'
    locProjected = locProxy._getValue().value
    assert locProjected is locValue.getReadOnlyProxy()
    locValue.setField('Name', 'changed')
    assert locProjected.getEffectiveValue('Name') == 'changed'
    assert locClonedValue.getEffectiveValue('Name') == 'original'
    locHolderType = getattr(importlib.import_module(locHolderResult.implementation.module_name),
                            locHolderResult.implementation.type_name)
    locHolder = locHolderType()
    locEntries = locHolder.getEntriesList()
    locEntries.append(locEntry)
    assert locEntries.get_one_key_map()['key'][0] is locEntry
    locAssigned = locHolderType()
    locAssigned.assignReferencesFrom(locHolder)
    assert locAssigned.getEntriesList()[0] is locEntry
    locMerged = locHolderType()
    locMerged.mergeFromDeepCloneOf(locHolder)
    locMergedEntry = locMerged.getEntriesList()[0]
    assert locMergedEntry is not locEntry
    assert locMergedEntry._getKey() == 'key'
    assert locMergedEntry._getValue().value.getEffectiveValue('Name') == 'changed'


def test_xml_map_entry_restriction_is_explicit(map_contracts):
    """Characterize the existing restriction without defining a new wire policy."""
    with pytest.raises(AIxCodegenValidationException) as locError:
        configured_service().generate(map_contracts.AIigXmlMapEntry_1)
    assert locError.value.definition_id == 'ALG-CDG-SDO-ERR-00092'
