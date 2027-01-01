"""Generated indexed map wire roundtrips (10c.5–6)."""
import json
from importlib.resources import files
import pytest
import yaml

@pytest.mark.parametrize('aCase,aKind', [
    (case, kind) for case in ['scalar', 'integer', 'number', 'boolean', 'enumkey', 'namedenum', 'inlineenum', 'namedobject', 'inlineobject', 'variant', 'variantscalar', 'list', 'set', 'nested'] for kind in ('jsondefs', 'yamldefs')
] + [('xml', 'xmldefs')])
def test_generated_indexed_map_roundtrip(tmp_path, monkeypatch, request, aCase, aKind):
    """Compile the shared schema batches, generate SDOs and compare semantic data."""
    import importlib
    from test_canonical_native_cli import _manifest, _run_private_batches, LIB, TOOL
    from eu.algites.lib.naming.convention.impl.standard.aic_name_convention_catalog import AIcNameConventionCatalog
    from eu.algites.tool.codegen.sdo.impl.standard.aic_sdo_codegen_service import AIcSdoCodegenService
    from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_binding_registry import AIcSmartDataObjectBindingRegistry
    from eu.algites.lib.data.smartdataobject.impl.common.aic_standard_variant_smart_data_object_factory import AIcStandardVariantSmartDataObjectFactory
    from eu.algites.lib.data.smartdataobject.impl.common.ais_smart_data_object_data_tree import AIsSmartDataObjectDataTree
    from eu.algites.lib.factory.cpdiscovery.ais_category_provider_discovery import AIsCategoryProviderDiscovery
    from eu.algites.lib.factory.cpdiscovery.impl.standard.aic_category_provider_registry import AIcCategoryProviderRegistry
    locResources = files('eu.algites.tool.codegen.testdata').joinpath('indexedmaps', aCase)
    locManifest, locRoot = _manifest(tmp_path)
    locData = json.loads(locManifest.read_text())
    locData['package_name'] = 'example.indexedmapphase10'
    locData['reference_roots'] = [str(root) for root in LIB.glob('**/src/product/*defs')
                                  if root.is_dir()]
    locArgs = []
    for locKind, locSuffix in [(aKind, 'xsd' if aKind == 'xmldefs' else aKind[:-1] + '.schema.json')]:
        locName = 'indexed-map_1.' + locSuffix
        locDest = locRoot / 'intf/src/product' / locKind / 'example/indexedmapphase10' / locName
        locDest.parent.mkdir(parents=True, exist_ok=True)
        locDest.write_text(locResources.joinpath(locName).read_text())
        locBatch = tmp_path / (locKind + '.json')
        locBatch.write_text(json.dumps(dict(locData, inputs=[{'kind': locKind, 'path': str(locDest.relative_to(locRoot))}])))
        locArgs.extend(['--manifest', str(locBatch)])
    assert _run_private_batches(locArgs) == 0
    locOutput = locRoot / 'intf/src/product/python.gen'
    for locFile in locOutput.rglob('*.py'):
        compile(locFile.read_text(), str(locFile), 'exec')
    monkeypatch.syspath_prepend(str(locOutput))
    locLibrary = LIB / 'naming/convention/profile/algites/src/product/config/eu/algites/lib/naming/convention/sourcecode'
    locTool = TOOL / 'generators/code/profile/algites/src/product/config/eu/algites/lib/naming/convention/sourcecode'
    locCatalog = AIcNameConventionCatalog.load(locLibrary / 'algites-python-name-conventions.yml')
    locCommon = AIcNameConventionCatalog.load(locTool / 'algites-python-common-codegen-conventions.yml')
    locSdo = AIcNameConventionCatalog.load(locTool / 'algites-python-sdo-codegen-conventions.yml')
    locNaming = ('algites-python-gen-intf-versioned-file-name_1',
                 'algites-python-gen-data-intf-versioned-file-name_1',
                 'algites-python-gen-data-class-versioned-file-name_1', locCatalog, locCommon, 'algites-python-codegen-common_1', locSdo, 'algites-python-sdocodegen-standard_1')
    def load_type(aFile, aPrefix):
        locModule = importlib.import_module('.'.join(aFile.relative_to(locOutput).with_suffix('').parts))
        return next(v for k, v in vars(locModule).items() if k.startswith(aPrefix)
                    and isinstance(v, type) and v.__module__ == locModule.__name__)
    for locFile in sorted(locOutput.rglob('aiig_*.py')):
        locResult = AIcSdoCodegenService().generate(load_type(locFile, 'AIig'), 'd', locNaming, '', '')
        for locGenerated in (locResult.mutable_interface, locResult.implementation):
            locDest = locOutput / locGenerated.relative_path
            locDest.parent.mkdir(parents=True, exist_ok=True)
            locDest.write_text(locGenerated.source)
    importlib.invalidate_caches()
    locFactories = [AIcStandardVariantSmartDataObjectFactory()]
    locProviders = []
    for locFormat in ('json', 'yaml', 'xml'):
        locPackage = 'eu.algites.lib.data.smartdataobject.impl.format.' + locFormat
        locName = 'AIc' + locFormat.title() + 'FormatBindingProvider'
        locProviders.append(getattr(importlib.import_module(locPackage + '.aic_' + locFormat + '_format_binding_provider'), locName)())
        locFactories.append(getattr(importlib.import_module(locPackage + '.aic_' + locFormat + '_format_binding_provider_factory'), locName + 'Factory')())
    locDiscovery = AIcCategoryProviderRegistry()
    locDiscovery.register_factories('tests', locFactories)
    # Restore discovery even when a test fails.
    import sys
    locOld = AIsCategoryProviderDiscovery._registry
    try:
        AIsCategoryProviderDiscovery.set_registry(locDiscovery)
        locBuilder = AIcSmartDataObjectBindingRegistry.builder()
        for locFile in sorted(locOutput.rglob('aicgd_*.py')):
            locBuilder.register(load_type(locFile, 'AIcgd'))
        locRegistry = locBuilder.build()
        locContract = load_type(next(locOutput.rglob('aiig_indexed_map_1.py')), 'AIig')
        locJson = locResources.joinpath('data.json').read_text()
        locExpected = json.loads(locJson)
        if aKind == 'xmldefs':
            locProvider = locProviders[2]
            locObject = locProvider.createUnmarshaller().unmarshal(locResources.joinpath('data.xml').read_text(), locContract, locRegistry)
            assert AIsSmartDataObjectDataTree.toData(locObject, locRegistry) == locExpected
            locText = locProvider.createMarshaller().marshal(locObject, locRegistry)
            locOther = locProvider.createUnmarshaller().unmarshal(locText, locContract, locRegistry)
            assert AIsSmartDataObjectDataTree.toData(locOther, locRegistry) == locExpected
        else:
            for locProvider in locProviders[:2]:
                for locInput in (locResources.joinpath('data.yml').read_text() if locProvider is locProviders[1] else locJson, '{"Entries":{}}'):
                    locExpectedInput = yaml.safe_load(locInput)
                    locObject = locProvider.createUnmarshaller().unmarshal(locInput, locContract, locRegistry)
                    assert isinstance(locObject, locContract)
                    locEntries = locObject.getEntriesList()
                    assert len(locEntries) == len(locExpectedInput['Entries'])
                    for locEntry in locEntries:
                        assert locEntries.get_one_key_map()[locEntry._getKey()][0] is locEntry
                        if aCase == 'nested':
                            inner = locEntry._getValue()
                            for entry in inner:
                                assert inner.get_one_key_map()[entry._getKey()][0] is entry
                        elif aCase in ('list', 'set'):
                            assert locEntry._getValue().getMaxSize() == (3 if aCase == 'list' else 2)
                    locText = locProvider.createMarshaller().marshal(locObject, locRegistry)
                    assert json.dumps(yaml.safe_load(locText), sort_keys=True) == json.dumps(locExpectedInput, sort_keys=True)
                    locOther = locProvider.createUnmarshaller().unmarshal(locText, locContract, locRegistry)
                    assert json.dumps(yaml.safe_load(locProvider.createMarshaller().marshal(locOther, locRegistry)), sort_keys=True) == json.dumps(locExpectedInput, sort_keys=True)
                if aCase in ('list', 'set'):
                    invalid = [1, 2, 3, 4] if aCase == 'list' else ['one', 'one']
                    with pytest.raises(ValueError):
                        locProvider.createUnmarshaller().unmarshal(
                            json.dumps({'Entries': {'invalid': invalid}}), locContract, locRegistry)
    finally:
        AIsCategoryProviderDiscovery.set_registry(locOld)
        for locModuleName in list(sys.modules):
            if locModuleName == 'example.indexedmapphase10' or locModuleName.startswith('example.indexedmapphase10.'):
                del sys.modules[locModuleName]

