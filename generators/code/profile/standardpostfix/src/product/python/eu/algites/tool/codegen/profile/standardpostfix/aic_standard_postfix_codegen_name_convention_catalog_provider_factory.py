from pathlib import Path
from eu.algites.lib.factory.cpdiscovery.category_provider_factory import category_provider_factory
from eu.algites.lib.naming.convention.impl.standard.aic_name_convention_catalog_provider_factory import AIcNameConventionCatalogProviderFactory
from eu.algites.tool.codegen.common.naming.aiig_codegen_common_naming_conventions_1 import AIigCodegenCommonNamingConventions_1
from eu.algites.tool.codegen.common.naming.impl.aicgd_codegen_common_naming_conventions_1 import AIcgdCodegenCommonNamingConventions_1
from eu.algites.tool.codegen.common.naming.impl.aicgd_common_codegen_name_convention_1 import AIcgdCommonCodegenNameConvention_1
from eu.algites.tool.codegen.common.naming.impl.aicgd_common_codegen_structure_naming_rule_1 import AIcgdCommonCodegenStructureNamingRule_1
from eu.algites.tool.codegen.common.naming.impl.aicgd_common_codegen_schema_metadata_naming_rule_1 import AIcgdCommonCodegenSchemaMetadataNamingRule_1
from eu.algites.tool.codegen.defs.naming.aiig_defscodegen_naming_conventions_1 import AIigDefscodegenNamingConventions_1
from eu.algites.tool.codegen.defs.naming.impl.aicgd_defscodegen_naming_conventions_1 import AIcgdDefscodegenNamingConventions_1
from eu.algites.tool.codegen.defs.naming.impl.aicgd_defs_codegen_name_convention_1 import AIcgdDefsCodegenNameConvention_1
from eu.algites.tool.codegen.defs.naming.impl.aicgd_defs_codegen_structure_naming_rule_1 import AIcgdDefsCodegenStructureNamingRule_1
from eu.algites.tool.codegen.sdo.naming.aiig_sdocodegen_naming_conventions_1 import AIigSdocodegenNamingConventions_1
from eu.algites.tool.codegen.sdo.naming.impl.aicgd_sdocodegen_naming_conventions_1 import AIcgdSdocodegenNamingConventions_1
from eu.algites.tool.codegen.sdo.naming.impl.aicgd_sdo_codegen_name_convention_1 import AIcgdSdoCodegenNameConvention_1
from eu.algites.tool.codegen.sdo.naming.impl.aicgd_sdo_codegen_structure_naming_rule_1 import AIcgdSdoCodegenStructureNamingRule_1
from eu.algites.tool.codegen.common.naming.impl.aicgd_codegen_common_naming_conventions_property_common_codegen_name_conventions_1 import AIcgdCodegenCommonNamingConventionsPropertyCommonCodegenNameConventions_1
from eu.algites.tool.codegen.common.naming.impl.aicgd_codegen_common_naming_conventions_property_name_conventions_1 import AIcgdCodegenCommonNamingConventionsPropertyNameConventions_1
from eu.algites.tool.codegen.common.naming.impl.aicgd_common_codegen_name_convention_property_structure_naming_1 import AIcgdCommonCodegenNameConventionPropertyStructureNaming_1
from eu.algites.tool.codegen.common.naming.impl.aicgd_common_codegen_name_convention_property_schema_metadata_naming_1 import AIcgdCommonCodegenNameConventionPropertySchemaMetadataNaming_1
from eu.algites.tool.codegen.defs.naming.impl.aicgd_defscodegen_naming_conventions_property_defs_codegen_name_conventions_1 import AIcgdDefscodegenNamingConventionsPropertyDefsCodegenNameConventions_1
from eu.algites.tool.codegen.defs.naming.impl.aicgd_defscodegen_naming_conventions_property_name_conventions_1 import AIcgdDefscodegenNamingConventionsPropertyNameConventions_1
from eu.algites.tool.codegen.defs.naming.impl.aicgd_defs_codegen_name_convention_property_structure_naming_1 import AIcgdDefsCodegenNameConventionPropertyStructureNaming_1
from eu.algites.tool.codegen.sdo.naming.impl.aicgd_sdocodegen_naming_conventions_property_sdo_codegen_name_conventions_1 import AIcgdSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1
from eu.algites.tool.codegen.sdo.naming.impl.aicgd_sdocodegen_naming_conventions_property_name_conventions_1 import AIcgdSdocodegenNamingConventionsPropertyNameConventions_1
from eu.algites.tool.codegen.sdo.naming.impl.aicgd_sdo_codegen_name_convention_property_structure_naming_1 import AIcgdSdoCodegenNameConventionPropertyStructureNaming_1


@category_provider_factory(provider_id="standardpostfix", categories=('java:commoncodegen', 'java:defscodegen', 'java:sdocodegen', 'python:commoncodegen', 'python:defscodegen', 'python:sdocodegen'))
class AIcStandardPostfixCodegenNameConventionCatalogProviderFactory(AIcNameConventionCatalogProviderFactory):
    """Provide independent Common, Defs and SDO naming catalogs per target language."""

    def _create_binding_registry(self):
        registry = super()._create_binding_registry()
        registry.registerAll((
            AIcgdCodegenCommonNamingConventions_1,
            AIcgdCodegenCommonNamingConventionsPropertyCommonCodegenNameConventions_1,
            AIcgdCodegenCommonNamingConventionsPropertyNameConventions_1,
            AIcgdCommonCodegenNameConvention_1,
            AIcgdCommonCodegenNameConventionPropertyStructureNaming_1,
            AIcgdCommonCodegenStructureNamingRule_1,
            AIcgdCommonCodegenNameConventionPropertySchemaMetadataNaming_1,
            AIcgdCommonCodegenSchemaMetadataNamingRule_1,
            AIcgdDefscodegenNamingConventions_1,
            AIcgdDefscodegenNamingConventionsPropertyDefsCodegenNameConventions_1,
            AIcgdDefscodegenNamingConventionsPropertyNameConventions_1,
            AIcgdDefsCodegenNameConvention_1,
            AIcgdDefsCodegenNameConventionPropertyStructureNaming_1,
            AIcgdDefsCodegenStructureNamingRule_1,
            AIcgdSdocodegenNamingConventions_1,
            AIcgdSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1,
            AIcgdSdocodegenNamingConventionsPropertyNameConventions_1,
            AIcgdSdoCodegenNameConvention_1,
            AIcgdSdoCodegenNameConventionPropertyStructureNaming_1,
            AIcgdSdoCodegenStructureNamingRule_1,
        ))
        return registry

    def _get_read_contract(self, category):
        return {
            "java:commoncodegen": AIigCodegenCommonNamingConventions_1,
            "java:defscodegen": AIigDefscodegenNamingConventions_1,
            "java:sdocodegen": AIigSdocodegenNamingConventions_1,
            "python:commoncodegen": AIigCodegenCommonNamingConventions_1,
            "python:defscodegen": AIigDefscodegenNamingConventions_1,
            "python:sdocodegen": AIigSdocodegenNamingConventions_1,
        }[category]

    def _get_catalog_source(self, category):
        resource = {
            "java:commoncodegen": "standardpostfix-java-common-codegen-conventions.yml",
            "java:defscodegen": "standardpostfix-java-defs-codegen-conventions.yml",
            "java:sdocodegen": "standardpostfix-java-sdo-codegen-conventions.yml",
            "python:commoncodegen": "standardpostfix-python-common-codegen-conventions.yml",
            "python:defscodegen": "standardpostfix-python-defs-codegen-conventions.yml",
            "python:sdocodegen": "standardpostfix-python-sdo-codegen-conventions.yml",
        }[category]
        from importlib import resources
        for package, subpath in (("algites.pub.tool.general.generators.code.profile.standardpostfix",
                                  ("eu", "algites", "lib", "naming", "convention", "sourcecode")),
                                 ("eu.algites.lib.naming.convention", ("sourcecode",))):
            try:
                path = resources.files(package).joinpath(*subpath, resource)
            except (ModuleNotFoundError, TypeError):
                continue
            if path.is_file():
                return Path(str(path)).resolve().as_uri()
        raise FileNotFoundError(resource)
