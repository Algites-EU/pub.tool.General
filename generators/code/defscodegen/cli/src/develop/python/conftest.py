"""Explicit catalog configuration shared by external-contract regression tests."""
from types import SimpleNamespace
from unittest.mock import patch

import pytest

from eu.algites.lib.naming.convention.impl.standard.aic_name_convention_catalog import AIcNameConventionCatalog
from eu.algites.tool.codegen.defs.impl.cli import canonical_defs_codegen_cli as cli


@pytest.fixture
def native_contract_resolver(tmp_path):
    catalogs = {language: AIcNameConventionCatalog.load_resource(
        f'algites-{language}-name-conventions.yml') for language in ('java', 'python')}
    schema_catalog = AIcNameConventionCatalog.load_resource('standard-schema-identity-conventions.yml')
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
