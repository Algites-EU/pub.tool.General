from importlib import resources
from pathlib import Path
from eu.algites.lib.naming.convention.impl.standard.aic_abstract_standard_name_convention_catalog import AIcAbstractStandardNameConventionCatalog


class AIcStandardPostfixCodegenNameConventionCatalog(AIcAbstractStandardNameConventionCatalog):
    """Standard StandardPostfix naming catalog for one source technology."""

    def __init__(self, category: str):
        super().__init__()
        self._category = category

    def get_catalog_source_urls(self) -> list[str]:
        language, generator = self._category.split(':')
        specialization = 'defs' if generator == 'defscodegen' else 'sdo'
        return [self._resource_url(filename, package) for filename, package in (
            (f'standard-postfix-{language}-name-conventions.yml', 'algites.pub.lib.general.naming.convention.profile.standardpostfix'),
            (f'standardpostfix-{language}-common-codegen-conventions.yml', 'algites.pub.tool.general.generators.code.profile.standardpostfix'),
            (f'standardpostfix-{language}-{specialization}-codegen-conventions.yml', 'algites.pub.tool.general.generators.code.profile.standardpostfix'),
        )]

    @staticmethod
    def _resource_url(filename: str, package: str) -> str:
        for name, subpath in ((package, ('eu', 'algites', 'lib', 'naming', 'convention', 'sourcecode')),
                              ('eu.algites.lib.naming.convention', ('sourcecode',))):
            try:
                resource = resources.files(name).joinpath(*subpath, filename)
            except (ModuleNotFoundError, TypeError):
                continue
            if resource.is_file():
                return Path(str(resource)).resolve().as_uri()
        raise FileNotFoundError(filename)
