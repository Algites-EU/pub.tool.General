"""Validate the shared packaged reference schemas and data."""
from eu.algites.tool.codegen.defs.impl.standard.canonical_identity_index import SchemaIdentityKey
import json
from importlib.resources import files

import yaml
from jsonschema import Draft202012Validator
from lxml import etree


def test_reference_schema_documents():
    locResources = files('eu.algites.tool.codegen.testdata')
    locJson = json.loads(locResources.joinpath('codegen-reference_1.jsondef.schema.json').read_text())
    locYaml = json.loads(locResources.joinpath('codegen-reference_1.yamldef.schema.json').read_text())
    locData = json.loads(locResources.joinpath('reference.json').read_text())
    assert locJson.pop("$id") != locYaml.pop("$id")
    assert locJson == locYaml
    assert locData == yaml.safe_load(locResources.joinpath('reference.yml').read_text())
    for locSchema in (locJson, locYaml):
        Draft202012Validator.check_schema(locSchema)
        Draft202012Validator(locSchema).validate(locData)
    locWireSchema = files('eu.algites.lib.data.smartdataobject.impl.format.xml').joinpath('variant-value_1.xsd').read_bytes()

    class AIcVariantWireSchemaResolver(etree.Resolver):
        def resolve(self, aUrl, aPublicId, aContext):
            if aUrl == 'variant-value_1.xsd':
                return self.resolve_string(locWireSchema, aContext)
            raise ValueError('Unexpected external schema: ' + aUrl)

    locParser = etree.XMLParser(no_network=True, resolve_entities=False)
    locParser.resolvers.add(AIcVariantWireSchemaResolver())
    locXsd = etree.XMLSchema(etree.fromstring(locResources.joinpath('codegen-reference_1.xsd').read_bytes(), locParser))
    locXsd.assertValid(etree.fromstring(locResources.joinpath('reference.xml').read_bytes()))
    etree.XMLSchema(etree.fromstring(locWireSchema)).assertValid(
        etree.fromstring(locResources.joinpath('reference-variant.xml').read_bytes()))


def test_reference_frontend_variant_contracts():
    """Use production frontends, not source-text assertions."""
    from test_schema_parity import frontend
    from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
        AIngSourceInputKind_1 as SourceKind,
        AIngResolutionTerminalTypeNodeKind_1 as TerminalKind,
    )
    locResources = files('eu.algites.tool.codegen.testdata')
    locRoots = []
    for locKind, locSuffix in ((SourceKind.JSONDEFS, 'jsondef'), (SourceKind.YAMLDEFS, 'yamldef')):
        locName = f'codegen-reference_1.{locSuffix}.schema.json'
        locRoots.append(frontend().load_json_or_yaml(
            json.loads(locResources.joinpath(locName).read_text()), locName, locKind,
            root_name='CodegenReference'))
    locRoots.extend(locRoot for locRoot in frontend().load_xsd(
        locResources.joinpath('codegen-reference_1.xsd').read_text(), 'codegen-reference_1.xsd',
        schema_identity=SchemaIdentityKey(None, (), "test", '1')) if locRoot.name == 'CodegenReference')
    assert len(locRoots) == 3  # three controlled input formats, not a product schema count
    for locRoot in locRoots:
        locMembers = {locMember.name: locMember for locMember in locRoot.structure.children}
        for locName, locKind in (('DefaultValue', TerminalKind.VARIANT_VALUE),
                                 ('ScalarValue', TerminalKind.VARIANT_SCALAR),
                                 ('Metadata', TerminalKind.VARIANT_OBJECT)):
            assert locMembers[locName].structure.resolution_terminal_type_node_kind is locKind

def test_reference_generated_typed_roundtrips(tmp_path, monkeypatch):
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
    locResources = files('eu.algites.tool.codegen.testdata')
    locManifest, locRoot = _manifest(tmp_path)
    locData = json.loads(locManifest.read_text())
    locData['package_name'] = 'example.referencephase10'
    locData['reference_roots'] = [str(LIB)]
    locArgs = []
    locXsd = None
    for locKind, locSuffix in (('jsondefs', 'jsondef.schema.json'), ('yamldefs', 'yamldef.schema.json'), ('xmldefs', 'xsd')):
        locName = 'codegen-reference_1.' + locSuffix
        locDest = locRoot / 'intf/src/product' / locKind / 'example/referencephase10' / locName
        locDest.parent.mkdir(parents=True, exist_ok=True)
        locDest.write_text(locResources.joinpath(locName).read_text())
        if locKind == 'xmldefs':
            locXsd = locDest
            locDest.with_name('variant-value_1.xsd').write_bytes(files(
                'eu.algites.lib.data.smartdataobject.impl.format.xml').joinpath('variant-value_1.xsd').read_bytes())
        locBatch = tmp_path / (locKind + '.json')
        locBatch.write_text(json.dumps(dict(locData, inputs=[{'kind': locKind, 'path': str(locDest.relative_to(locRoot))}])))
        locArgs.extend(['--manifest', str(locBatch)])
    assert _run_private_batches(locArgs) == 0
    locOutput = locRoot / 'intf/src/product/python.gen'
    assert len(list(locOutput.rglob('*.py'))) == 4
    assert len(list((locRoot / 'intf/src/product/java.gen').rglob('*.java'))) == 4
    for locFile in locOutput.rglob('*.py'):
        compile(locFile.read_text(), str(locFile), 'exec')
    monkeypatch.syspath_prepend(str(locOutput))
    locLibrary = LIB / 'naming/convention/profile/algites/src/product/config/eu/algites/lib/naming/convention/sourcecode'
    locTool = TOOL / 'generators/code/profile/algites/src/product/config/eu/algites/lib/naming/convention/sourcecode'
    locCatalog = AIcNameConventionCatalog.load_many([
        locLibrary / 'algites-python-name-conventions.yml',
        locTool / 'algites-python-common-codegen-conventions.yml',
        locTool / 'algites-python-sdo-codegen-conventions.yml',
    ]).with_codegen_naming_profiles('algites-python-codegen-common_1', 'algites-python-sdocodegen-standard_1', 'sdo')
    locNaming = ('algites-python-gen-intf-versioned-file-name_1',
                 'algites-python-gen-data-intf-versioned-file-name_1',
                 'algites-python-gen-data-class-versioned-file-name_1', locCatalog, 'algites-python-sdocodegen-standard_1')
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
        locContract = load_type(next(locOutput.rglob('aiig_codegen_reference_1.py')), 'AIig')
        from reference_interop import typed_tree, exchange
        locExpected = typed_tree(json.loads(locResources.joinpath("reference.json").read_text()))
        assert locXsd is not None
        locSchema = etree.XMLSchema(etree.parse(str(locXsd), etree.XMLParser(no_network=True)))
        for locProvider, locName in zip(locProviders, ('reference.json', 'reference.yml', 'reference.xml')):
            locObject = locProvider.createUnmarshaller().unmarshal(locResources.joinpath(locName).read_text(), locContract, locRegistry)
            assert locObject.getName() and locObject.getComponent().getId()
            locTree = AIsSmartDataObjectDataTree.toData(locObject, locRegistry)
            assert typed_tree(locTree) == locExpected
            locText = locProvider.createMarshaller().marshal(locObject, locRegistry)
            if locName == 'reference.xml':
                locXml = etree.fromstring(locText.encode('utf-8'))
                locSchema.assertValid(locXml)
                assert [etree.QName(child).localname for child in locXml[:4]] == [
                    'Name', 'Revision', 'Ratio', 'Active']
                locXml.insert(0, locXml[1])
                assert not locSchema.validate(locXml), 'Reversed sequence must be invalid'
            locOther = locProvider.createUnmarshaller().unmarshal(locText, locContract, locRegistry)
            assert typed_tree(AIsSmartDataObjectDataTree.toData(locOther, locRegistry)) == locExpected
        exchange(locResources, locProviders, locContract, locRegistry, AIsSmartDataObjectDataTree.toData)
        from generated_reference_graph_assertions import verify_generated_graph
        locGraphData = json.loads(locResources.joinpath('reference.json').read_text())
        locGraph = locProviders[0].createUnmarshaller().unmarshal(
            locResources.joinpath('reference.json').read_text(), locContract, locRegistry)
        verify_generated_graph(locGraph, locGraphData, locRegistry, locContract)
    finally:
        AIsCategoryProviderDiscovery.set_registry(locOld)
        for locModuleName in list(sys.modules):
            if locModuleName == 'example.referencephase10' or locModuleName.startswith('example.referencephase10.'):
                del sys.modules[locModuleName]


def test_global_element_named_type_and_key(tmp_path, monkeypatch):
    from test_canonical_source_emitter import _pipeline, _profile
    from eu.algites.tool.codegen.defs.impl.standard.canonical_pipeline import AIcdDefsCodegenSourceDocument as Doc
    from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import AIngSourceInputKind_1 as Kind
    from eu.algites.tool.codegen.defs.impl.standard.canonical_source_emitter import AIcDefsCodegenCanonicalSourceEmitter as E, AIcdDefsCodegenEmissionName as Names
    import importlib
    import sys
    xsd='''<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" xmlns:t="https://example.org/types" targetNamespace="https://example.org/types" elementFormDefault="qualified">
      <xs:complexType name="EntryType"><xs:sequence><xs:element name="Name" type="xs:string"/></xs:sequence></xs:complexType>
      <xs:complexType name="DocumentType"><xs:sequence><xs:element name="Entry" type="t:EntryType" minOccurs="0" maxOccurs="unbounded"/><xs:element name="Title" type="xs:string"/></xs:sequence></xs:complexType>
      <xs:element name="Document" type="t:DocumentType"><xs:key name="ByName"><xs:selector xpath="t:Entry"/><xs:field xpath="t:Name"/></xs:key></xs:element>
      <xs:element name="Other" type="t:DocumentType"/>
    </xs:schema>'''
    locRoots = _pipeline().process((Doc(Kind.XMLDEFS, 'model.xsd', xsd),)).types
    locNames = {n.identity: Names('AIig'+n.name+'_1', 'AIig'+n.name+'_1', 'aiig_'+n.name.lower()+'_1') for n in E.declarations(locRoots)}
    for locOutput in E(_profile(), locNames, 'example.namedelement10').render(locRoots):
        if locOutput.language == 'python':
            locFile = tmp_path / locOutput.relative_path
            locFile.parent.mkdir(parents=True, exist_ok=True)
            locFile.write_text(locOutput.content)
    monkeypatch.syspath_prepend(str(tmp_path))
    try:
        locBase = importlib.import_module('example.namedelement10.aiig_documenttype_1').AIigDocumentType_1
        locChild = importlib.import_module('example.namedelement10.aiig_document_1').AIigDocument_1
        locOther = importlib.import_module('example.namedelement10.aiig_other_1').AIigOther_1
        assert issubclass(locChild, locBase) and issubclass(locOther, locBase)
        assert locChild.getTitle is locBase.getTitle
        assert locOther.getEntryList is locBase.getEntryList
        assert locChild.getEntryList is not locBase.getEntryList
        from eu.algites.lib.data.smartdataobject.impl.format.xml.aic_xml_format_binding_provider import AIcXmlFormatBindingProvider
        class AIcTestMetadata:
            def getImplementationClass(self):
                return locChild
        locXml = AIcXmlFormatBindingProvider().resolveMetadata(AIcTestMetadata())
        assert locXml.root_name == 'Document'
        assert locXml.type_name is None
        assert locXml.declared_type_name == '{https://example.org/types}DocumentType'
    finally:
        for locModuleName in list(sys.modules):
            if locModuleName == 'example.namedelement10' or locModuleName.startswith('example.namedelement10.'):
                del sys.modules[locModuleName]


def test_global_element_imported_named_type():
    from test_canonical_source_emitter import _profile
    from eu.algites.tool.codegen.defs.impl.standard.canonical_schema_frontend import AIcDefsCodegenCanonicalSchemaFrontend
    from eu.algites.tool.codegen.defs.impl.standard.canonical_model_linker import AIcDefsCodegenCanonicalModelLinker
    locTypes = b"""<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
        targetNamespace="https://example.org/types" elementFormDefault="qualified">
        <xs:complexType name="DocumentType"><xs:sequence>
        <xs:element name="Title" type="xs:string"/>
        </xs:sequence></xs:complexType></xs:schema>"""
    locElements = """<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
        xmlns:t="https://example.org/types" targetNamespace="https://example.org/elements"
        elementFormDefault="qualified">
        <xs:import namespace="https://example.org/types" schemaLocation="types.xsd"/>
        <xs:element name="Document" type="t:DocumentType"/></xs:schema>"""
    locFrontend = AIcDefsCodegenCanonicalSchemaFrontend(_profile(), external_xsd_documents={'types.xsd': locTypes})
    locRoots = locFrontend.load_xsd(locElements, 'elements.xsd', schema_identity=SchemaIdentityKey(None, (), "test", '1'))
    locLinked = AIcDefsCodegenCanonicalModelLinker.link(locRoots, external_parents=['{https://example.org/types}DocumentType'])
    assert len(locLinked) == 1
    assert locLinked[0].identity == '{https://example.org/elements}Document'
    assert locLinked[0].inherited_from_types == ('{https://example.org/types}DocumentType',)
