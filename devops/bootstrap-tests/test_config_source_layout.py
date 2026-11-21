"""Source roots use config, while Gradle/JAR resource terminology is unchanged."""
from pathlib import Path


TOOL = next(parent for parent in Path(__file__).resolve().parents
            if parent.name == 'pub.tool.General')
LIB = TOOL.parent / 'pub.lib.General'


def test_no_legacy_resources_directory_under_source_tree():
    for repository in (TOOL, LIB):
        if not repository.is_dir():
            continue
        leftovers = [item for item in repository.rglob('resources')
                     if item.is_dir() and item.parent.name in ('product', 'develop')
                     and item.parent.parent.name == 'src']
        assert not leftovers, f'Use src/product/config or src/develop/config: {leftovers}'


def test_java_service_registration_keeps_the_package_path():
    """The renamed source root must not alter the JAR's META-INF location."""
    service = ('META-INF/services/'
               'eu.algites.lib.factory.cpdiscovery.AIiCategoryProviderRegistry')
    assert (LIB / 'factory/cpdiscovery/impl/src/product/config' / service).is_file()


def test_bootstrap_scripts_do_not_stage_retired_resources_roots():
    names = ('generators/code/bootstrap-python-dist.py',
             'generators/code/bootstrap-profiles-selfhosted.sh')
    for name in names:
        assert 'src/product/resources' not in (TOOL / name).read_text()
