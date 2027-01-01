"""Resolve generated canonical model classes by *schema identity*, not names.

Generated DataObject metadata carries canonical ``schema_id`` and generated
Python enum documentation records the canonical definition identity.  Those
identities survive changes in the selected naming profile; generated Python
module/class names do not.  Resolve the former to the latter from the actual
output of the naming catalog, without assuming format-specific class prefixes.

Only generated source files are indexed.  No unrelated Python code is executed
while discovering symbols.  Imports happen after an unambiguous identity match.
"""
from __future__ import annotations

from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_fatal as _catalog_fatal

from eu.algites.tool.codegen.defs.impl.standard.ais_defs_codegen_diagnostic_ids import AIsDefsCodegenDiagnosticIds
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text as _catalog_text, catalog_validation as _catalog_validation

import ast
from functools import lru_cache
from importlib import import_module, util
from pathlib import Path
import re
from typing import NamedTuple


class GeneratedSymbol(NamedTuple):
    """One unambiguously resolved generated Python symbol."""

    module: str
    typename: str

    def load(self):
        """Import the exact symbol written by the selected naming convention."""
        locSymbol = import_module(self.module)
        for locComponent in self.typename.split('.'):
            locSymbol = getattr(locSymbol, locComponent)
        return locSymbol


_ENUM_ID = re.compile(r'(?:Generated from canonical definition\s+(\S+?)/\d+\.|(?:Canonical|Equivalent schema) identity:\s+(\S+?);\s+version:)')


def _literal_schema_id(declaration: ast.ClassDef) -> str | None:
    """Extract a source-format schema identity from an annotated generated type."""
    for decorator in declaration.decorator_list:
        if not isinstance(decorator, ast.Call):
            continue
        target = decorator.func
        name = target.id if isinstance(target, ast.Name) else getattr(target, 'attr', None)
        if name not in ('AIaDataObjectJsonSchema', 'AIaDataObjectYamlSchema'):
            continue
        for keyword in decorator.keywords:
            if keyword.arg == 'schema_id' and isinstance(keyword.value, ast.Constant):
                if isinstance(keyword.value.value, str):
                    return keyword.value.value
    return None


def _class_declarations(aStatements, aOwner=()):
    """Walk actual lexical class owners, including generated nested contracts."""
    for locDeclaration in aStatements:
        if isinstance(locDeclaration, ast.ClassDef):
            locPath = (*aOwner, locDeclaration.name)
            yield '.'.join(locPath), locDeclaration
            yield from _class_declarations(locDeclaration.body, locPath)


@lru_cache(maxsize=4)
def _index(package: str) -> tuple[dict[tuple[str, str], GeneratedSymbol],
                                  dict[str, GeneratedSymbol]]:
    """Index generated source in a Python package, excluding handwritten code.

    The second mapping resolves SDO implementations by their explicit read contract binding.  Neither mapping uses any naming prefix.
    """
    spec = util.find_spec(package)
    if spec is None or not spec.submodule_search_locations:
        raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00029__GENERATED_CANONICAL_MODEL_PACKAGE_IS_MISSING_THE_GENERATED_DEFS, (f'{package!r}',))
    symbols: dict[tuple[str, str], GeneratedSymbol] = {}
    selected: dict[str, GeneratedSymbol] = {}
    bootstrap_implementations: list[tuple[GeneratedSymbol, str]] = []
    for root_string in spec.submodule_search_locations:
        root = Path(root_string)
        for source in sorted(root.rglob('*.py')):
            if source.name == '__init__.py' or '__pycache__' in source.parts:
                continue
            module = package + '.' + '.'.join(source.relative_to(root).with_suffix('').parts)
            # Do not import modules to inspect them; AST contains all metadata.
            tree = ast.parse(source.read_text(encoding='utf-8'), filename=str(source))
            module_description = ast.get_docstring(tree) or ''
            # Compiler seeds can predate the fully annotated SDO implementation.
            # Their generated module header links them to the read-only contract.
            module_owner = re.search(r'Generated SmartDataObject implementation for (\w+)\.',
                                     module_description)
            for locQualifiedName, declaration in _class_declarations(tree.body):
                symbol = GeneratedSymbol(module, locQualifiedName)
                if (module_owner is not None and 'impl' in source.relative_to(root).parts
                        and '.' not in locQualifiedName and declaration.name.startswith('AIcgd')):
                    bootstrap_implementations.append((symbol, module_owner.group(1)))
                schema_id = _literal_schema_id(declaration)
                if schema_id:
                    parts = source.relative_to(root).parts
                    if 'impl' in parts and 'intf' in parts:
                        continue  # mutable SDO interface is not a read-only contract
                    role = 'implementation' if 'impl' in parts else 'contract'
                    key = (role, schema_id)
                    previous = symbols.get(key)
                    if previous is not None and previous != symbol:
                        raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00035__AMBIGUOUS_GENERATED_CANONICAL_AND, (f'{key}', f'{previous}', f'{symbol}'))
                    symbols[key] = symbol
                description = ast.get_docstring(declaration) or ''
                if any(isinstance(base, ast.Name) and base.id == 'Enum'
                       for base in declaration.bases):
                    for match in _ENUM_ID.finditer(description):
                        key = ('enum', match.group(1) or match.group(2))
                        previous = symbols.get(key)
                        if previous is not None and previous != symbol:
                            raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00036__AMBIGUOUS_GENERATED_ENUM_AND, (f'{key}', f'{previous}', f'{symbol}'))
                        symbols[key] = symbol
                for decorator in declaration.decorator_list:
                    if not (isinstance(decorator, ast.Call)
                            and isinstance(decorator.func, ast.Name)
                            and decorator.func.id == 'AIaSmartDataObjectImplementationBinding'):
                        continue
                    for keyword in decorator.keywords:
                        if keyword.arg != 'readContracts' or not isinstance(keyword.value, ast.Tuple):
                            continue
                        for contract in keyword.value.elts:
                            name = ast.unparse(contract)
                            previous = selected.get(name)
                            if previous is not None and previous != symbol:
                                raise ValueError(f'Ambiguous generated implementation for {name}')
                            selected[name] = symbol
    # The first-stage ABI seed is generated before the general-purpose SDO
    # metadata annotations are available. Link its implementations to their
    # annotated, unified read-only contracts by the generator's own provenance.
    by_name = {symbol.typename: schema_id for (role, schema_id), symbol
               in symbols.items() if role == 'contract'}
    for symbol, owner in bootstrap_implementations:
        schema_id = by_name.get(owner)
        if schema_id is None:
            continue
        key = ('implementation', schema_id)
        previous = symbols.get(key)
        if previous is not None and previous != symbol:
            raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00035__AMBIGUOUS_GENERATED_CANONICAL_AND, (f'{key}', f'{previous}', f'{symbol}'))
        symbols[key] = symbol
    return symbols, selected


def generated_type(package: str, *, role: str, schema_id: str, allow_missing: bool = False):
    """Return a generated enum, read-only contract, or SDO implementation."""
    symbols, _ = _index(package)
    symbol = symbols.get((role, schema_id))
    if symbol is None and allow_missing:
        return None
    if symbol is None:
        raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00032__NO_GENERATED_FOR_CANONICAL_SCHEMA_IN_REGENERATE_AND_VALIDATE, (f'{role}', f'{schema_id!r}', f'{package!r}'))
    return symbol.load()


def generated_selected_type(package: str, *, variant_contract: type):
    """Find the choice SDO through its declared implementation binding."""
    _, choices = _index(package)
    symbol = choices.get(variant_contract.__qualname__)
    if symbol is None:
        raise LookupError(f'Missing generated choice SDO for {variant_contract.__qualname__}')
    implementation = symbol.load()
    if not issubclass(implementation, variant_contract):
        raise TypeError(f'Incorrect generated choice binding for {variant_contract.__qualname__}')
    return implementation
