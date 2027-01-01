"""Explicit catalog configuration shared by external-contract regression tests."""
from types import SimpleNamespace
from unittest.mock import patch

import pytest

from eu.algites.tool.codegen.defs.impl.cli import canonical_defs_codegen_cli as cli
from eu.algites.tool.codegen.defs.impl.standard.canonical_schema_identity import _standard_catalog
from naming_catalog_fixture import naming_catalog


@pytest.fixture
def native_contract_resolver(tmp_path):
    catalogs = {language: naming_catalog(language) for language in ('java', 'python')}
    schema_catalog = _standard_catalog()
    manifest = {
        'profiles': {language: {} for language in catalogs},
        'output_compositions': {language: {
            'common_interface': f'algites-{language}-gen-intf-versioned-type-name_1',
            'business_parent': f'algites-{language}-intf-type-name_1',
            'enum': f'algites-{language}-gen-enum-versioned-type-name_1',
            'nested_interface': f'algites-{language}-gen-intf-nested-type-name_1',
            'nested_enum': f'algites-{language}-gen-enum-nested-type-name_1',
        } for language in catalogs},
        'input_naming': {kind: {'identity_from_identifier_profile': 'standard-schema-identity_1',
                                'identity_from_source_location_profile': 'standard-schema-identity_1'}
                         for kind in ('jsondefs', 'yamldefs', 'xmldefs')},
    }
    # Isolate provider discovery, not parsing or identity resolution.
    with patch.object(cli, '_profile', side_effect=lambda path, language, setting: SimpleNamespace(
            catalog=catalogs[language])), patch.object(cli, 'resolve_naming_catalog', return_value=schema_catalog):
        return cli._native_contract_resolver(manifest, tmp_path / 'manifest.json')
