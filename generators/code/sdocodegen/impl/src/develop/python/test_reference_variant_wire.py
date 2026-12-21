"""Exercise the shared reference data through all dynamic variant bindings."""
from importlib.resources import files

from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_binding_registry import AIcSmartDataObjectBindingRegistry
from eu.algites.lib.data.smartdataobject.impl.common.aic_standard_variant_smart_data_object_factory import AIcStandardVariantSmartDataObjectFactory
from eu.algites.lib.data.smartdataobject.impl.common.ais_smart_data_object_data_tree import AIsSmartDataObjectDataTree
from eu.algites.lib.data.smartdataobject.impl.format.json.aic_json_format_binding_provider import AIcJsonFormatBindingProvider
from eu.algites.lib.data.smartdataobject.impl.format.yaml.aic_yaml_format_binding_provider import AIcYamlFormatBindingProvider
from eu.algites.lib.data.smartdataobject.impl.format.xml.aic_xml_format_binding_provider import AIcXmlFormatBindingProvider
from eu.algites.lib.factory.cpdiscovery.ais_category_provider_discovery import AIsCategoryProviderDiscovery
from eu.algites.lib.factory.cpdiscovery.impl.standard.aic_category_provider_registry import AIcCategoryProviderRegistry


def test_reference_variant_cross_format_roundtrip():
    locResources = files('eu.algites.tool.codegen.testdata')
    locDiscovery = AIcCategoryProviderRegistry()
    locDiscovery.register_factories('tests', (AIcStandardVariantSmartDataObjectFactory(),))
    locPrevious = AIsCategoryProviderDiscovery._registry
    AIsCategoryProviderDiscovery.set_registry(locDiscovery)
    try:
        locRegistry = AIcSmartDataObjectBindingRegistry.builder().build()
        locProviders = ((AIcJsonFormatBindingProvider(), 'reference.json'),
                        (AIcYamlFormatBindingProvider(), 'reference.yml'),
                        (AIcXmlFormatBindingProvider(), 'reference-variant.xml'))
        locExpected = None
        for locReader, locName in locProviders:
            locObject = locReader.createUnmarshaller().unmarshalVariant(
                locResources.joinpath(locName).read_text(), None, locRegistry)
            locTree = AIsSmartDataObjectDataTree.toData(locObject, locRegistry)
            if locExpected is None:
                locExpected = locTree
            assert locTree == locExpected
            assert locObject.isRawFieldPresent('NullableText')
            assert not locObject.isRawFieldPresent('OptionalText')
            for locWriter, _ in locProviders:
                locText = locWriter.createMarshaller().marshal(locObject, locRegistry)
                locDecoded = locWriter.createUnmarshaller().unmarshalVariant(locText, None, locRegistry)
                assert AIsSmartDataObjectDataTree.toData(locDecoded, locRegistry) == locExpected
    finally:
        AIsCategoryProviderDiscovery.set_registry(locPrevious)
