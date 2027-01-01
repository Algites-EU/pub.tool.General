#!/usr/bin/env python3
"""Compare persistent bootstrap source ABI with freshly generated source roots.

Read-only developer audit. The caller must supply complete, freshly generated
Defs and SDO outputs; this tool does not generate, compile or promote sources.
Consumer matches are lexical candidates, not a language-level resolution.
"""
import argparse
import ast
import json
from pathlib import Path
import re
import sys


def source_symbols(aRoot, aLanguage):
    """Index the public generated top-level symbols and Python nested symbols."""
    locSymbols = {}
    locExtension = '.java' if aLanguage == 'java' else '.py'
    for locSource in sorted(aRoot.rglob('*' + locExtension)):
        locRelative = locSource.relative_to(aRoot)
        if '__pycache__' in locRelative.parts or locSource.name == '__init__.py':
            continue
        if aLanguage == 'java':
            # Algites generated Java source has one public outer type per file.
            locSymbols['.'.join(locRelative.with_suffix('').parts)] = locRelative.as_posix()
            continue
        locModule = '.'.join(locRelative.with_suffix('').parts)
        locTree = ast.parse(locSource.read_text(encoding='utf-8'), filename=str(locSource))

        def visit(aDeclarations, aOwner):
            for locDeclaration in aDeclarations:
                if isinstance(locDeclaration, ast.ClassDef):
                    locQualified = aOwner + ('' if aOwner.endswith(':') else '.') + locDeclaration.name
                    locSymbols[locQualified] = locRelative.as_posix()
                    visit(locDeclaration.body, locQualified)

        visit(locTree.body, locModule + ':')
    return locSymbols


def source_consumers(aRepositories, aLanguage, aNames):
    """Report exact identifier occurrences in handwritten source only."""
    locResult = {locName: [] for locName in aNames}
    if not aNames:
        return locResult
    locPattern = re.compile(r'\b(?:' + '|'.join(map(re.escape, sorted(aNames))) + r')\b')
    locSuffix = '.java' if aLanguage == 'java' else '.py'
    for locRepository in aRepositories:
        for locBranch in ('product', 'develop'):
            for locRoot in sorted(locRepository.glob('**/src/' + locBranch + '/' + aLanguage)):
                if any(locPart in {'.git', 'build', '.gradle'} for locPart in locRoot.parts):
                    continue
                for locFile in sorted(locRoot.rglob('*' + locSuffix)):
                    if '__pycache__' in locFile.parts:
                        continue
                    for locNumber, locLine in enumerate(locFile.read_text(encoding='utf-8').splitlines(), 1):
                        for locName in sorted(set(locPattern.findall(locLine))):
                            locResult[locName].append(
                                f'{locRepository.name}/{locFile.relative_to(locRepository).as_posix()}:{locNumber}')
    return locResult


def audit(aWorkspace):
    locRepositories = sorted(locPath for locPath in aWorkspace.glob('pub.*') if locPath.is_dir())
    if not locRepositories:
        raise ValueError(f'No Algites repositories found in {aWorkspace}')
    locRows = []
    for locRepository in locRepositories:
        for locLanguage in ('java', 'python'):
            for locSeed in sorted(locRepository.glob('**/src/product/' + locLanguage + '.gen.boot')):
                if any(locPart in {'.git', 'build', '.gradle'} for locPart in locSeed.parts):
                    continue
                locOld = source_symbols(locSeed, locLanguage)
                if not locOld:
                    continue
                locGenerated = locSeed.with_name(locLanguage + '.gen')
                locNew = source_symbols(locGenerated, locLanguage)
                locRow = {
                    'artifact': locRepository.name + '/' + locSeed.parent.parent.parent.relative_to(locRepository).as_posix(),
                    'language': locLanguage,
                    'status': 'comparison' if locNew else 'missing_generated_output',
                    'seed_symbols': len(locOld),
                    'generated_symbols': len(locNew),
                    'removed': sorted(locOld.keys() - locNew.keys()) if locNew else [],
                    'added': sorted(locNew.keys() - locOld.keys()) if locNew else [],
                    'consumer_candidates': {},
                }
                locRows.append(locRow)

    for locLanguage in ('java', 'python'):
        locSelected = [locRow for locRow in locRows if locRow['language'] == locLanguage]
        # Only removed outer declarations can have old flat imports or class
        # references. Nested Python class removals need separate semantic review.
        locRemoved = {}
        for locRow in locSelected:
            for locSymbol in locRow['removed']:
                if locLanguage == 'java':
                    locRemoved[locSymbol] = {locSymbol.rsplit('.', 1)[-1]}
                else:
                    locModule, locType = locSymbol.split(':', 1)
                    if '.' not in locType:
                        locRemoved[locSymbol] = {locType, locModule.rsplit('.', 1)[-1]}
        locReferences = source_consumers(
            locRepositories, locLanguage, set().union(*locRemoved.values()))
        for locRow in locSelected:
            for locSymbol in locRow['removed']:
                locMatches = sorted({locLocation for locName in locRemoved.get(locSymbol, ())
                                     for locLocation in locReferences[locName]})
                if locMatches:
                    locRow['consumer_candidates'][locSymbol] = locMatches
    return locRows


def main():
    locParser = argparse.ArgumentParser(description=__doc__)
    locParser.add_argument('--workspace', type=Path, default=Path(__file__).resolve().parents[2])
    locParser.add_argument('--check', action='store_true',
                           help='Fail for missing generated roots or stale consumer candidates.')
    locOptions = locParser.parse_args()
    locRows = audit(locOptions.workspace.resolve(strict=True))
    print(json.dumps(locRows, indent=2))
    if locOptions.check and (not locRows or any(
            locRow['status'] != 'comparison' or locRow['consumer_candidates'] for locRow in locRows)):
        return 1
    return 0


if __name__ == '__main__':
    sys.exit(main())
