"""Two-phase exchange of real generated SDO documents between test runtimes."""
import json
import os
from decimal import Decimal
from pathlib import Path
from importlib.resources import files

import yaml
from jsonschema import Draft202012Validator
from lxml import etree


def typed_tree(aValue):
    if isinstance(aValue, bool):
        return ('boolean', aValue)
    if isinstance(aValue, int):
        return ('integer', aValue)
    if isinstance(aValue, (float, Decimal)):
        return ('decimal', Decimal(str(aValue)))
    if isinstance(aValue, dict):
        return ('object', {k: typed_tree(v) for k, v in aValue.items()})
    if isinstance(aValue, (list, tuple)):
        return ('list', tuple(typed_tree(v) for v in aValue))
    return (type(aValue).__name__, aValue)


def exchange(aResources, aProviders, aContract, aRegistry, aToData):
    locPath = os.environ.get('ALGITES_INTEROP_DIR')
    if locPath is None:
        return
    locPhase = os.environ.get('ALGITES_INTEROP_PHASE')
    assert locPhase in ('produce', 'consume', 'validate')
    locDirectory = Path(locPath)
    locDirectory.mkdir(parents=True, exist_ok=True)
    locNames = ('reference.json', 'reference.yml', 'reference.xml')
    locFixture = aResources.joinpath('reference-interop.json').read_text()
    locExpected = typed_tree(json.loads(locFixture))
    locValidators = [Draft202012Validator(json.loads(aResources.joinpath(
        'codegen-reference_1.' + suffix + '.schema.json').read_text()))
        for suffix in ('jsondef', 'yamldef')]
    locWire = files('eu.algites.lib.data.smartdataobject.impl.format.xml').joinpath('variant-value_1.xsd').read_bytes()

    class AIcResolver(etree.Resolver):
        def resolve(self, aUrl, aPublicId, aContext):
            if aUrl == 'variant-value_1.xsd':
                return self.resolve_string(locWire, aContext)
            raise ValueError(aUrl)

    locParser = etree.XMLParser(no_network=True, resolve_entities=False)
    locParser.resolvers.add(AIcResolver())
    locSchema = etree.XMLSchema(etree.fromstring(aResources.joinpath('codegen-reference_1.xsd').read_bytes(), locParser))

    def validate(aIndex, aText):
        if aIndex == 2:
            locSchema.assertValid(etree.fromstring(aText.encode(), locParser))
        else:
            locValidators[aIndex].validate(json.loads(aText) if aIndex == 0 else yaml.safe_load(aText))

    def decode(aIndex, aText):
        validate(aIndex, aText)
        locObject = aProviders[aIndex].createUnmarshaller().unmarshal(aText, aContract, aRegistry)
        assert typed_tree(aToData(locObject, aRegistry)) == locExpected
        return locObject

    locSeed = decode(0, locFixture)
    for locInput, locName in enumerate(locNames):
        if locPhase == 'produce':
            locText = aProviders[locInput].createMarshaller().marshal(locSeed, aRegistry)
            validate(locInput, locText)
            (locDirectory / ('python-' + locName)).write_text(locText, encoding='utf-8')
            continue
        for locProducer in ('java', 'python'):
            locObject = decode(locInput, (locDirectory / (locProducer + '-' + locName)).read_text(encoding='utf-8'))
            for locOutput, locOutputName in enumerate(locNames):
                if locPhase == 'validate':
                    for locConsumer in ('java', 'python'):
                        decode(locOutput, (locDirectory / f'{locProducer}-{locInput}-{locConsumer}-{locOutputName}').read_text(encoding='utf-8'))
                else:
                    locText = aProviders[locOutput].createMarshaller().marshal(locObject, aRegistry)
                    decode(locOutput, locText)
                    (locDirectory / f'{locProducer}-{locInput}-python-{locOutputName}').write_text(locText, encoding='utf-8')
