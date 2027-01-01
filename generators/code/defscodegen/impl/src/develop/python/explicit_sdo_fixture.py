"""Generated Python SmartDataObject types are independent of schema formats."""
from eu.algites.lib.common.techbase.annotation.ais_annotation_registry import AIsAnnotationRegistry
from eu.algites.lib.data.dataobject.binding.xml.aia_data_object_xml_schema import AIaDataObjectXmlSchema
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from pathlib import Path

from eu.algites.tool.codegen.sdo.aicd_sdo_codegen_naming import AIcdSdoCodegenNaming
from eu.algites.tool.codegen.sdo.impl.standard.aic_sdo_codegen_service import AIcSdoCodegenService


class AItcConfiguredSdoGenerator:
    """Test-only adapter that supplies an explicit legacy naming profile.

    Production generators deliberately reject missing profiles; old fixture
    contracts use the Algites names, so their tests must select that profile.
    """
    def __init__(self):
        self.service = AIcSdoCodegenService()

    @staticmethod
    def _naming(read_contract, configured=None):
        from eu.algites.lib.naming.convention.impl.standard.aic_name_convention_catalog import (
            AIcNameConventionCatalog)
        if configured is None:
            common = Path(__file__).resolve().parents[8]
            library = common/'pub.lib.General/naming/convention/profile/algites/src/product/config/eu/algites/lib/naming/convention/sourcecode'
            tool = common/'pub.tool.General/generators/code/profile/algites/src/product/config/eu/algites/lib/naming/convention/sourcecode'
            catalog = AIcNameConventionCatalog.load(library/'algites-python-name-conventions.yml')
            common_catalog = AIcNameConventionCatalog.load(tool/'algites-python-common-codegen-conventions.yml')
            sdo_catalog = AIcNameConventionCatalog.load(tool/'algites-python-sdo-codegen-conventions.yml')
        else:
            catalog = configured.name_catalog
            common_catalog = configured.common_catalog
            sdo_catalog = configured.sdo_catalog
        versioned = bool(__import__('re').search(r'_[1-9][0-9]*$', read_contract.__name__))
        suffix = '-versioned-file-name_1' if versioned else '-file-name_1'
        input_kind = 'intf'
        source_name = read_contract.__name__
        if source_name.startswith('AIi') and not source_name.startswith('AIig'):
            input_kind = 'intf'  # Non-generated handwritten contracts use a distinct prefix.
            input_profile = 'algites-python-intf' + suffix
        else:
            input_profile = 'algites-python-gen-intf' + suffix
        source_annotation = AIsAnnotationRegistry.getDeclaredAnnotation(read_contract, AIcdDataObject)
        specific = getattr(source_annotation, 'naming_convention', '')
        if specific:
            input_profile = specific
        mutable_profile = 'algites-python-gen-data-intf' + suffix
        concrete_profile = 'algites-python-gen-data-class' + suffix
        return AIcdSdoCodegenNaming(
            input_name_convention_id=input_profile, mutable_name_convention_id=mutable_profile,
            concrete_name_convention_id=concrete_profile, name_catalog=catalog,
            common_catalog=common_catalog,
            common_name_convention_id=configured.common_name_convention_id if configured is not None else 'algites-python-codegen-common_1',
            sdo_catalog=sdo_catalog,
            sdo_name_convention_id=configured.sdo_name_convention_id if configured is not None else 'algites-python-sdocodegen-standard_1')

    def generate(self, read_contract, marker='d', naming=None,
                 mutable_subpackage='', concrete_subpackage=''):
        return self.service.generate(read_contract, marker,
            self._naming(read_contract, naming), mutable_subpackage, concrete_subpackage)

    def generate_from_sources(self, source_root, contract_sources, marker='d',
                              dependency_classpath=(), naming=None, mutable_subpackage='',
                              concrete_subpackage=''):
        if naming is None:
            # The source API accepts one profile for a set of contracts, and
            # handwritten test source trees use the unversioned naming family.
            from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
            class AIigTest(AIiDataObject, abstract=True):
                pass
            naming = self._naming(AIigTest)
        return self.service.generate_from_sources(source_root, contract_sources,
            marker, naming, mutable_subpackage, concrete_subpackage)


def configured_service():
    """Select fixture-specific naming without altering production defaults."""
    return AItcConfiguredSdoGenerator()


