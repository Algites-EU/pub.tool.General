#!/usr/bin/env python3
"""Generate deterministic Java/Python diagnostic identifiers from catalog definitions."""
from pathlib import Path
import argparse
import re
import yaml
import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[3] / "pub.lib.General/diagnostic/catalog/intf/src/product/python"))
from eu.algites.lib.diagnostic.ain_diagnostic_severity import AInDiagnosticSeverity

AREAS = {'common': ('Common', 'common'), 'defscodegen': ('Defs', 'defs'), 'sdocodegen': ('Sdo', 'sdo')}
AREA_CODES = {'common': 'CMN', 'defs': 'DEFS', 'sdo': 'SDO'}

def generate(root, check=False, lib_root=None):
    if lib_root is not None:
        generate_runtime(lib_root, check)
    for area, (label, category) in AREAS.items():
        artifact = root / area / ('impl' if area != 'common' else '')
        package = 'eu.algites.tool.codegen.' + category + ('.impl.standard' if area != 'common' else '')
        name = f'AIs{label}CodegenDiagnosticIds'
        java = ['// Generated from diagnostic catalogs; do not edit.', f'package {package};', '', 'import eu.algites.lib.diagnostic.AInDiagnosticSeverity;', '', f'public final class {name} {{', f'    private {name}() {{}}']
        python = ['"""Generated from diagnostic catalogs; do not edit."""', 'from eu.algites.lib.diagnostic.ain_diagnostic_severity import AInDiagnosticSeverity', '', f'class {name}:']
        seen = set()
        for severity in reversed(list(AInDiagnosticSeverity)):
            level = severity.default_catalog_file_name_postfix
            letter = severity.code[0]
            catalog = next(artifact.rglob(f'catalog-{level}.yml'))
            data = yaml.safe_load(catalog.read_text())
            prefix = f'ALG-CDG-{AREA_CODES[category]}-{severity.code}'
            if data['Id'] != prefix:
                raise ValueError(f'Unexpected category: {catalog}')
            group = severity.name.title()
            java.extend(['', f'    public static final class {group} {{', f'        private {group}() {{}}'])
            python.extend(['', f'    class {group}:'])
            if not data['Definitions']:
                python.append('        pass')
            for index, item in enumerate(data['Definitions'], 1):
                identifier = item['Id']
                match = re.fullmatch(re.escape(prefix) + r'-(\d{5,})', identifier)
                if not match or identifier in seen or identifier != f'{prefix}-{index:05d}':
                    raise ValueError(f'Invalid or repeated diagnostic ID: {identifier}')
                seen.add(identifier)
                symbol = item.get('SymbolicName')
                if symbol and not re.fullmatch(r'[A-Z][A-Z0-9_]*', symbol):
                    raise ValueError(f'Invalid symbolic name: {symbol}')
                constant = letter + match.group(1) + ('__' + symbol if symbol else '')
                if item['LifecycleStatus'] == 'DEPRECATED':
                    java.append('        @Deprecated')
                if item['LifecycleStatus'] == 'RETIRED':
                    java.append('        /** Retired; historical use only. */')
                    python.append('        # Retired; historical use only.')
                java.append(f'        public static final String {constant} = "{prefix.rsplit("-", 1)[0]}-" + AInDiagnosticSeverity.{severity.name}.getCode() + "-{identifier.rsplit("-", 1)[1]}";')
                python.append(f'        {constant} = "{prefix.rsplit("-", 1)[0]}-" + AInDiagnosticSeverity.{severity.name}.code + "-{identifier.rsplit("-", 1)[1]}"')
            java.append('    }')
        java.append('}')
        # Persistent generated sources participate in both normal and seed builds;
        # no dependency on the Defs generator is needed to recover an ABI.
        for language, filename, lines in [('java',name+'.java',java),('python',f'ais_{label.lower()}_codegen_diagnostic_ids.py',python)]:
            path = artifact / 'src/product' / language / package.replace('.','/') / filename
            content = '\n'.join(lines)+'\n'
            if check:
                if not path.is_file() or path.read_text()!=content:
                    raise ValueError(f'Stale generated diagnostic IDs: {path}')
            else:
                path.parent.mkdir(parents=True,exist_ok=True)
                path.write_text(content)
def generate_runtime(root, check=False):
    artifact = root / 'data/smartdataobject/impl/common'
    package = 'eu.algites.lib.data.smartdataobject.impl.diagnostic'
    name = 'AIsSdoDiagnosticIds'
    java = ['// Generated from diagnostic catalogs; do not edit.', f'package {package};', '', f'public final class {name} {{', f'    private {name}() {{}}']
    python = ['"""Generated from diagnostic catalogs; do not edit."""', '', f'class {name}:']
    for severity in reversed(list(AInDiagnosticSeverity)):
        level = severity.default_catalog_file_name_postfix
        letter = severity.code[0]
        catalog = artifact / 'src/product/config' / package.replace('.', '/') / f'catalog-{level}.yml'
        if not catalog.exists():
            continue
        data = yaml.safe_load(catalog.read_text())
        prefix = f'ALG-SDO-{severity.code}'
        if data['Id'] != prefix:
            raise ValueError(f'Unexpected category: {catalog}')
        group = severity.name.title()
        java.extend(['', f'    public static final class {group} {{', f'        private {group}() {{}}'])
        python.extend(['', f'    class {group}:'])
        if not data['Definitions']:
            python.append('        pass')
        for index, item in enumerate(data['Definitions'], 1):
            identifier = item['Id']
            symbol = item.get('SymbolicName')
            if identifier != f'{prefix}-{index:05d}' or (symbol and not re.fullmatch(r'[A-Z][A-Z0-9_]*', symbol)):
                raise ValueError(f'Invalid diagnostic definition: {identifier}')
            constant = f'{letter}{index:05d}' + ('__' + symbol if symbol else '')
            if item['LifecycleStatus'] == 'DEPRECATED':
                java.append('        @Deprecated')
            if item['LifecycleStatus'] == 'RETIRED':
                java.append('        /** Retired; historical use only. */')
                python.append('        # Retired; historical use only.')
            java.append(f'        public static final String {constant} = "{identifier}";')
            python.append(f'        {constant} = "{identifier}"')
        java.append('    }')
    java.append('}')
    for language, filename, lines in [('java', name+'.java', java), ('python', 'ais_sdo_diagnostic_ids.py', python)]:
        path = artifact / 'src/product' / language / package.replace('.', '/') / filename
        content = '\n'.join(lines)+'\n'
        if check:
            if not path.is_file() or path.read_text() != content:
                raise ValueError(f'Stale generated diagnostic IDs: {path}')
        else:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(content)

if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--check', action='store_true')
    parser.add_argument('--lib-root', type=Path, help='Also generate SDO runtime IDs in pub.lib.General')
    args = parser.parse_args()
    generate(Path(__file__).resolve().parent, args.check, args.lib_root)
