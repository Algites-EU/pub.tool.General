"""The native Defs CLI must work independently of the SDO CLI and retired Defs packages."""
import subprocess
import sys


def test_defs_cli_does_not_import_sdo_or_legacy_cli():
    source = """
import importlib.abc
import sys
class BlockOtherCli(importlib.abc.MetaPathFinder):
    def find_spec(self, fullname, path=None, target=None):
        if fullname.startswith(('eu.algites.tool.codegen.sdo.', 'eu.algites.tool.codegen.defs.old.')):
            raise AssertionError('Forbidden dependency: ' + fullname)
sys.meta_path.insert(0, BlockOtherCli())
from eu.algites.tool.codegen.defs.impl.cli._standard_cli import _effective
try:
    _effective(['--defs-codegen-naming-convention:python=algites-python-defscodegen-standard_1',
                '--unexpected=true'])
except (ValueError, KeyError) as error:
    assert 'unexpected' in str(error), error
else:
    raise AssertionError('Unknown CLI option was accepted')
"""
    result = subprocess.run([sys.executable, '-c', source], text=True, capture_output=True)
    assert result.returncode == 0, result.stdout + result.stderr
