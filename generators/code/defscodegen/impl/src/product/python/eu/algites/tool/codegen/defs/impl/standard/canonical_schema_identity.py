"""Extract schema identity using the configured naming catalog only."""
from functools import lru_cache
from xml.etree import ElementTree as ET

from eu.algites.lib.naming.convention.aii_name_component_value import AIiNameComponentValue
from eu.algites.lib.naming.convention.aicd_multiple_name_component_value import AIcdMultipleNameComponentValue
from eu.algites.lib.naming.convention.impl.standard.aic_name_convention_catalog import AIcNameConventionCatalog
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text
from .ais_defs_codegen_diagnostic_ids import AIsDefsCodegenDiagnosticIds as D
from .canonical_generated_model import AIngSourceInputKind_1 as Kind
from .canonical_identity_index import SchemaIdentityKey

STANDARD_PROFILE = 'standard-schema-identity_1'


def declared_schema_id(a_kind, a_content):
    """Return the exact document-level identifier, without normalization."""
    if a_kind is Kind.XMLDEFS:
        value = ET.fromstring(a_content).get('targetNamespace')
    else:
        value = a_content.get('$id')
    if value is None or value == '':
        return None
    if not isinstance(value, str) or not value.strip():
        raise ValueError(catalog_text(D.Error.E00746__INVALID_SCHEMA_IDENTITY,
            '<source>', str(value), '<none>', 'The declared schema identifier must be a nonempty string'))
    return value


@lru_cache(maxsize=1)
def _standard_catalog():
    return AIcNameConventionCatalog.load_resource('standard-schema-identity-conventions.yml')


def extract_schema_identity(a_kind, a_content, a_resource, a_catalog=None, a_profile=None):
    """Return None only when the resource declares no identifier.

    Version and prefix come exclusively from the selected identity convention;
    filename conventions and deprecated source version metadata are not used.
    """
    profile = a_profile or STANDARD_PROFILE
    raw = declared_schema_id(a_kind, a_content)
    if raw is None:
        return None
    try:
        catalog = a_catalog if a_catalog is not None else _standard_catalog()
        values = catalog.extract_variable_values(profile, 'schema_identity', raw)
        path = values.get('schemaPath')
        if path is not None and not isinstance(path, AIcdMultipleNameComponentValue):
            raise ValueError('schemaPath must be a multiple name component value')
        return SchemaIdentityKey(
            AIiNameComponentValue.single_value_or_none(values, 'schemaPathPrefix'),
            path.getValues() if path is not None else (),
            AIiNameComponentValue.require_single_value(values, 'schemaName'),
            AIiNameComponentValue.single_value_or_none(values, 'schemaVersion'))
    except (ValueError, KeyError, LookupError, TypeError, OSError) as exc:
        raise ValueError(catalog_text(D.Error.E00746__INVALID_SCHEMA_IDENTITY,
            a_resource, raw, profile, str(exc))) from exc
