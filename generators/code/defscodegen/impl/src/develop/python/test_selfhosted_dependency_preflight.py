"""Exercise the compatibility launcher through its public CLI."""
from pathlib import Path
import subprocess

REPOSITORY = Path(__file__).resolve().parents[7]
LAUNCHER = REPOSITORY / 'generators/code/bootstrap-selfhosted.sh'
UNIVERSAL = REPOSITORY / 'devops/bootstrap/bootstrap.sh'


def test_compatibility_launcher_help_matches_universal_cli():
    loc_results = [subprocess.run(['bash', str(loc_script), '--help'],
                                 capture_output=True, text=True, timeout=20)
                   for loc_script in (LAUNCHER, UNIVERSAL)]
    for loc_result in loc_results:
        assert loc_result.returncode == 0, loc_result.stderr
    assert loc_results[0].stdout == loc_results[1].stdout
