#!/usr/bin/env python3
"""Run Codegen pytest tests against sibling source repositories and real providers.

Use the Algites naming profile, as the Codegen tests expect. The temporary
distribution metadata exposes product entry points just as installed wheels
do, without publishing or modifying any artifacts.
"""
import json
import os
from pathlib import Path
import subprocess
import sys
import tempfile
import tomllib


def source_environment(tool, metadata_root):
    repositories = (tool.parent / 'pub.lib.General', tool)
    paths = []
    for repository in repositories:
        if not repository.is_dir():
            raise FileNotFoundError(repository)
        for directory in sorted(repository.rglob('src/product')):
            if {'standardprefix', 'standardpostfix'} & set(directory.parts):
                continue
            # Match source-mode bootstrap: a complete seed precedes regenerated ABI.
            seed = directory / 'python.gen.boot'
            generated = 'python.gen.boot' if any(seed.rglob('*.py')) else 'python.gen'
            for name in ('python', 'python.extgen', generated, 'config'):
                path = directory / name
                if path.is_dir():
                    paths.append(str(path))
            declaration = directory / 'config.python/pyproject-entry-points.toml'
            if declaration.is_file():
                name = (repository.name + '-' + directory.parent.parent.relative_to(repository).as_posix()
                        ).replace('/', '-').replace('.', '-')
                dist = metadata_root / (name.replace('-', '_') + '-0.dist-info')
                dist.mkdir()
                (dist / 'METADATA').write_text(
                    f'Metadata-Version: 2.1\nName: {name}\nVersion: 0\n', encoding='utf-8')
                groups = tomllib.loads(declaration.read_text(encoding='utf-8'))['project']['entry-points']
                (dist / 'entry_points.txt').write_text(
                    ''.join(f'[{group}]\n' + ''.join(f'{key} = {value}\n' for key, value in entries.items())
                            + '\n' for group, entries in groups.items()), encoding='utf-8')
    code = tool / 'generators/code'
    paths.extend(str(path) for path in sorted(code.rglob('src/develop/python')))
    return dict(os.environ, PYTHONPATH=os.pathsep.join([str(metadata_root), *paths]),
                ALGITES_CODEGEN_PROVIDER_PATHS=json.dumps([str(metadata_root)]))


def main():
    tool = Path(__file__).resolve().parents[1]
    with tempfile.TemporaryDirectory(prefix='algites-codegen-test-metadata-') as directory:
        env = source_environment(tool, Path(directory))
        arguments = sys.argv[1:] or ['generators/code/common', 'generators/code/defscodegen',
                                     'generators/code/sdocodegen']
        return subprocess.run([sys.executable, '-m', 'pytest', '--import-mode=importlib', *arguments],
                              cwd=tool, env=env, check=False).returncode


if __name__ == '__main__':
    raise SystemExit(main())
