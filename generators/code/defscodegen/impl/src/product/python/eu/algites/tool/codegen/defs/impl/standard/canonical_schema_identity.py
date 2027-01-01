"""Extract schema identity using the configured naming catalog only."""
from functools import lru_cache
import re
from urllib.parse import urlsplit
from xml.etree import ElementTree as ET

from eu.algites.lib.naming.convention.aii_name_component_value import AIiNameComponentValue
from eu.algites.lib.naming.convention.aicd_multiple_name_component_value import AIcdMultipleNameComponentValue
from eu.algites.lib.factory.cpdiscovery.ais_category_provider_discovery import AIsCategoryProviderDiscovery
from eu.algites.lib.factory.cpdiscovery.aix_category_provider_unavailable_exception import AIxCategoryProviderUnavailableException
from eu.algites.lib.factory.cpdiscovery.impl.standard.aic_category_provider_registry import AIcCategoryProviderRegistry
from eu.algites.lib.naming.convention.aii_name_convention_catalog_provider_factory import AIiNameConventionCatalogProviderFactory
from eu.algites.lib.naming.convention.aicd_name_convention_provider_resolution_context import AIcdNameConventionProviderResolutionContext
from eu.algites.tool.codegen.common.naming_catalog_resolver import _resource_urls
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text
from .ais_defs_codegen_diagnostic_ids import AIsDefsCodegenDiagnosticIds as D
from .canonical_generated_model import AIngSourceInputKind_1 as Kind
from .canonical_identity_index import SchemaIdentityKey

STANDARD_PROFILE = 'standard-schema-identity_1'
_XML_SCHEMA = '{http://www.w3.org/2001/XMLSchema}'
_XML_SOURCE_LOCATION = '{https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/lib/common/defs/vocabulary_1.xmlmetadef.xsd}x-algites-schema-source-location'


def declared_xml_schema_source_location(a_content):
    """Read the optional official document location from root XSD appinfo only."""
    root = ET.fromstring(a_content)
    if root.tag != _XML_SCHEMA + 'schema':
        return None
    markers = root.findall(_XML_SCHEMA + 'annotation/' + _XML_SCHEMA + 'appinfo/' + _XML_SOURCE_LOCATION)
    if not markers:
        return None
    if len(markers) != 1 or len(markers[0]):
        raise ValueError('Expected one simple x-algites-schema-source-location')
    return _validate_source_location((markers[0].text or '').strip())


def _validate_source_location(value):
    if (not isinstance(value, str) or not re.match(r'^[A-Za-z][A-Za-z0-9+.-]*:.+', value)
            or re.search(r'[\s<>"{}|\\^`]|%(?![0-9a-fA-F]{2})', value)
            or '#' in value or not urlsplit(value).scheme):
        raise ValueError('Expected an absolute schema source location without a fragment')
    return value


def declared_schema_source_location(a_kind, a_content):
    """Read the declared official location independently of its identifier."""
    if a_kind is Kind.XMLDEFS:
        return declared_xml_schema_source_location(a_content)
    if 'x-algites-schema-source-location' not in a_content:
        return None
    value = a_content['x-algites-schema-source-location']
    return _validate_source_location(value)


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
    try:
        AIsCategoryProviderDiscovery.get_available_factory_metadata(AIiNameConventionCatalogProviderFactory)
    except AIxCategoryProviderUnavailableException:
        registry = AIcCategoryProviderRegistry()
        registry.register_entry_point_factories()
        AIsCategoryProviderDiscovery.set_registry(registry)
    factory = AIsCategoryProviderDiscovery.find_factory(
        AIiNameConventionCatalogProviderFactory, 'source-structure', ['standard'])
    if factory is None:
        raise AIxCategoryProviderUnavailableException('No standard source-structure naming provider')
    urls = _resource_urls('standard-schema-identity-conventions.yml')
    if len(urls) != 1:
        raise ValueError(f'Ambiguous standard schema identity catalog: {urls}')
    return factory.create_instance('source-structure', AIcdNameConventionProviderResolutionContext(urls[0]))


def extract_schema_identity(a_kind, a_content, a_resource, a_catalog=None, a_profile=None, *,
                            a_source_location=None, a_location_profile=None):
    """Resolve the identifier first, or the source location when configured.

    A malformed identifier is not a reason to fall back to the location.
    """
    profile = a_profile
    raw = (declared_schema_id(a_kind, a_content)
           if a_profile is not None else None)
    if raw is None and a_location_profile is not None:
        declared = declared_schema_source_location(a_kind, a_content)
        raw = declared if declared is not None else a_source_location
        profile = a_location_profile
        if not raw:
            raise ValueError(catalog_text(D.Error.E00746__INVALID_SCHEMA_IDENTITY,
                a_resource, str(raw), profile, "Missing schema source location"))
    return extract_declared_schema_identity(raw, a_resource, a_catalog, profile)


def extract_declared_schema_identity(raw, a_resource, a_catalog, profile):
    """Resolve an already extracted document identifier or source location."""
    if raw is None or profile is None:
        return None
    try:
        catalog = a_catalog if a_catalog is not None and profile != STANDARD_PROFILE else _standard_catalog()
        values = catalog.extract_variable_values_from_name(profile, 'schema_identity', raw)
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
