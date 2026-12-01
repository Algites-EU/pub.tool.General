"""Source roots use config, while Gradle/JAR resource terminology is unchanged."""
from pathlib import Path


TOOL = next(parent for parent in Path(__file__).resolve().parents
            if parent.name == 'pub.tool.General')
LIB = TOOL.parent / 'pub.lib.General'




def test_bootstrap_scripts_do_not_stage_retired_resources_roots():
    names = ('generators/code/bootstrap-python-dist.py',
             'generators/code/bootstrap-profiles-selfhosted.sh')
    for name in names:
        assert 'src/product/resources' not in (TOOL / name).read_text()
