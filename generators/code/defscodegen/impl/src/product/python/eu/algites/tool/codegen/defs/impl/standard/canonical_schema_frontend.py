"""Independent YAMLDEFS/JSONDEFS/XMLDEFS canonical frontend for the next Defs generator.

Input syntax becomes seven canonical node kinds; temporary references use a
resolution state, never another kind. The legacy ``.old`` implementation is
not imported. No XML->MAP mapping or patternProperties support. Local and global
xs:key/xs:unique are supported for direct typed child lists; xs:keyref
remains unsupported.
"""
from __future__ import annotations

from eu.algites.lib.naming.convention.aicd_single_name_component_value import AIcdSingleNameComponentValue

from eu.algites.tool.codegen.defs.impl.standard.ais_defs_codegen_diagnostic_ids import AIsDefsCodegenDiagnosticIds
from eu.algites.lib.diagnostic.ain_diagnostic_severity import AInDiagnosticSeverity
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text as _catalog_text, catalog_validation as _catalog_validation

from collections.abc import Mapping
from .canonical_identity_index import SchemaIdentityKey
from copy import copy
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import replace
from io import BytesIO
from pathlib import PurePosixPath
from typing import Any
from xml.etree import ElementTree as ET
import warnings
import json
import re
from urllib.parse import urljoin

from eu.algites.tool.codegen.common.naming_profiles import AIcdCodegenNamingProfile
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    AIcgdElement_1 as Element, AIcgdElementList_1 as ElementList,
    AIcgdCollectionNode_1 as CollectionNode, AIcgdMap_1 as MapNode,
    AIcgdResolutionTerminalTypeNode_1 as ResolutionTerminalTypeNode, AIcgdEnum_1 as EnumNode,
    AIcgdEnumValue_1 as EnumValue, AIcgdType_1 as TypeNode,
    AIcgdSourceBinding_1 as Binding,
    AIcgdKeyDefinition_1 as KeyDefinition,
    AIcgdXmlWireName_1 as XmlWire,
    AIngComposition_1 as Composition, AIngMapKind_1 as MapKind,
    AIngResolutionState_1 as Resolution, AIngResolutionTerminalTypeNodeKind_1 as ResolutionTerminalTypeNodeKind,
    AIngSourceInputKind_1 as SourceKind, AIngDefinitionOrigin_1 as Origin,
    AIngElementKind_1 as ElementKind, freeze_bindings)

XS_URI = 'http://www.w3.org/2001/XMLSchema'
XS = '{' + XS_URI + '}'
# Facets of a named key's map value do not change its data storage shape.
# They remain in the input schema and can be validated during marshalling.
INDEXED_VALUE_VALIDATION_FACETS = frozenset({
    'minLength', 'maxLength', 'pattern', 'format', 'minimum', 'maximum',
    'exclusiveMinimum', 'exclusiveMaximum', 'multipleOf', 'minItems',
    'maxItems', 'uniqueItems', 'minProperties', 'maxProperties',
    'enum', 'const', 'required', 'title', 'description', 'examples', 'default',
})

SCALAR_TYPES = {'string': ResolutionTerminalTypeNodeKind.STRING, 'integer': ResolutionTerminalTypeNodeKind.INTEGER,
                'number': ResolutionTerminalTypeNodeKind.NUMBER, 'boolean': ResolutionTerminalTypeNodeKind.BOOLEAN,
                'null': ResolutionTerminalTypeNodeKind.NULL}


def _pointer(name: str) -> str:
    """Escape one JSON Pointer segment, preserving the exact property location."""
    return name.replace('~', '~0').replace('/', '~1')


def is_plain_scalar_schema(schema: Mapping[str, Any]) -> bool:
    """Only a direct, non-enum scalar definition can be expanded as a source alias."""
    return (isinstance(schema.get('type'), str) and schema['type'] in
            ('string', 'integer', 'number', 'boolean') and set(schema) <= {
                '$schema', '$id', '$comment', '$anchor', 'title', 'description',
                'x-algites-schema-id', 'x-algites-schema-version', 'x-algites-schema-source-location', 'type',
                'minLength', 'maxLength', 'pattern', 'format', 'minimum', 'maximum',
                'exclusiveMinimum', 'exclusiveMaximum', 'multipleOf', 'examples', 'default',
                'deprecated', 'readOnly', 'writeOnly'})


def is_xml_collection_wrapper(aElement, aLocation=''):
    """A marked complex type is a structural list alias, not a nominal DO."""
    locMarker = '{https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/tool/codegen/defs/xmlmetadef/annotations/collection-annotations_1.xmlmetadef.xsd}x-algites-defscodegen-collection-wrapper'
    locMarkers = aElement.findall(XS + 'annotation/' + XS + 'appinfo/' + locMarker)
    if not locMarkers:
        return False
    if (len(locMarkers) != 1 or locMarkers[0].attrib or len(locMarkers[0])
            or (locMarkers[0].text or '').strip() not in ('true', '1', 'false', '0')):
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00174__INVALID_COLLECTION_WRAPPER_ANNOTATION_AT, str(aLocation)))
    return locMarkers[0].text.strip() in ('true', '1')


_SYNTHETIC_FIELD_NAME = 'x-algites-synthetic-data-field-name'
_SYNTHETIC_TYPE_NAME = 'x-algites-synthetic-data-type-name'
_COMMON_DEFS_VOCABULARY = '{https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/lib/common/defs/vocabulary_1.xmlmetadef.xsd}'


def _json_synthetic_name(schema, keyword, fallback, pointer):
    if keyword not in schema:
        return fallback
    value = schema[keyword]
    if not isinstance(value, str) or not value.strip():
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00291__INVALID_AT, keyword, pointer))
    return value


def _xml_synthetic_name(element, keyword, fallback, pointer):
    if element is None:
        return fallback
    markers = element.findall(XS + 'annotation/' + XS + 'appinfo/' + _COMMON_DEFS_VOCABULARY + keyword)
    if not markers:
        return fallback
    if len(markers) != 1 or markers[0].attrib or len(markers[0]) or not (markers[0].text or '').strip():
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00291__INVALID_AT, keyword, pointer))
    return markers[0].text


_BUSINESS_PARENT_KEY = 'x-algites-defscodegen-inherit-nongenerated-business-parent-interface'
_BUSINESS_PARENT_XML = '{https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/tool/codegen/defs/xmlmetadef/annotations/type-annotations_1.xmlmetadef.xsd}' + _BUSINESS_PARENT_KEY


def _json_business_parent(schema):
    value = schema.get(_BUSINESS_PARENT_KEY, False)
    if type(value) is not bool:
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00175__MUST_BE_BOOLEAN, str(_BUSINESS_PARENT_KEY)))
    return value


def _variant_binding_format(binding, context):
    if binding is None:
        return ''
    if (not isinstance(binding, Mapping) or set(binding) != {'schemaIdField', 'schemaVersionField'}
            or any(not isinstance(name, str) or not re.fullmatch(r'[A-Za-z_][A-Za-z0-9_]*', name) for name in binding.values())
            or binding['schemaIdField'] == binding['schemaVersionField']):
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00197__EXPECTED_INLINE_SCHEMA_MAPPING_AT, context + '/variant-schema-binding'))
    return 'sibling:' + binding['schemaIdField'] + ':' + binding['schemaVersionField']


def _xml_business_parent(element):
    markers = element.findall(XS + 'annotation/' + XS + 'appinfo/' + _BUSINESS_PARENT_XML)
    if not markers:
        return False
    if len(markers) != 1 or markers[0].attrib or len(markers[0]) or (markers[0].text or '').strip() not in ('true', 'false', '1', '0'):
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00176__INVALID_ANNOTATION, str(_BUSINESS_PARENT_KEY)))
    return markers[0].text.strip() in ('true', '1')


class AIcDefsCodegenCanonicalSchemaFrontend:
    """Constructs canonical immutable nodes with configured synthetic type names."""

    def __init__(self, naming: AIcdCodegenNamingProfile,
                 external_xsd_types: frozenset[str] = frozenset(),
                 external_xsd_documents: Mapping[str, bytes] | None = None,
                 external_scalar_schemas: Mapping[str, Mapping[str, Any]] | None = None,
                 *, ignore_unsupported_schema_keywords: bool = False):
        if not isinstance(naming, AIcdCodegenNamingProfile):
            raise TypeError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00179__A_RESOLVED_COMMON_AND_DEFS_NAMING_PROFILE_IS_REQUIRED))
        self.ignore_unsupported_schema_keywords = ignore_unsupported_schema_keywords
        self.naming = naming
        locExternalTypes = set(external_xsd_types)
        self.external_xsd_documents = external_xsd_documents or {}
        self.external_scalar_schemas = external_scalar_schemas or {}
        self._json_base_uris = {}
        self._json_documents = {}
        self._json_nested_scopes = set()
        self._xsd_nullable = {}
        # Each nested/synthetic TYPE inherits the version of its own source document.
        # A frontend may process several differently versioned documents in one run.
        self._source_identities: dict[str, SchemaIdentityKey | None] = {}
        self._source_schema_ids: dict[str, str | None] = {}
        self._external_xsd_complex_types = {}
        self._external_xsd_simple_types = {}
        self._external_xsd_wrapper_roots = {}
        self._external_xsd_roots = {}
        self._xml_resolving_wrappers = set()
        for uri, xml in self.external_xsd_documents.items():
            root, scopes = self._parse_xsd_scopes(xml)
            namespace = root.get("targetNamespace", "")
            self._source_schema_ids[uri] = namespace or None
            for declaration in root:
                if declaration.tag in (XS + "complexType", XS + "simpleType") and declaration.get("name"):
                    locExternalTypes.add(("{" + namespace + "}" if namespace else "") + declaration.get("name"))
                if declaration.tag == XS + "element" and declaration.get("name"):
                    self._xsd_nullable["xml:element:" + (("{" + namespace + "}") if namespace else "") + declaration.get("name")] = self._nillable(declaration)
                if declaration.tag == XS + "simpleType" and declaration.get("name"):
                    identity = ("{" + namespace + "}" if namespace else "") + declaration.get("name")
                    self._external_xsd_simple_types[identity] = (declaration, root, scopes, namespace, uri)
                if declaration.tag == XS + "complexType" and declaration.get("name"):
                    identity = "{" + namespace + "}" + declaration.get("name") if namespace else declaration.get("name")
                    self._external_xsd_complex_types[identity] = (declaration, scopes, namespace, uri)
                    self._external_xsd_roots[identity] = root
                    if is_xml_collection_wrapper(declaration, uri + '#' + identity):
                        self._external_xsd_wrapper_roots[identity] = root

        self.external_xsd_types = frozenset(locExternalTypes)

    def register_json_schema(self, source, resource):
        self._source_schema_ids[resource] = source.get('$id') or None
        base = str(source.get('$id') or resource)
        self._json_base_uris[resource] = base
        self._json_documents[resource] = source
        self._json_documents[base] = source
        def mark_nested(node, nested=False):
            if isinstance(node, Mapping):
                nested = nested or (node is not source and '$id' in node)
                if nested:
                    self._json_nested_scopes.add(id(node))
                for child in node.values():
                    mark_nested(child, nested)
            elif isinstance(node, list):
                for child in node:
                    mark_nested(child, nested)
        mark_nested(source)

    @staticmethod
    def _nillable(element):
        value = element.get('nillable', 'false').strip()
        if value not in ('true', 'false', '1', '0'):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00180__INVALID_XSD_NILLABLE, str(value)))
        return value in ('true', '1')

    def _null_state(self, schema, resource, active=frozenset()):
        """Validate only the null instance; None is indeterminate, never a prohibition."""
        from urllib.parse import urldefrag, unquote
        if isinstance(schema, bool):
            return schema
        if not isinstance(schema, Mapping) or id(schema) in active:
            return None
        active = active | {id(schema)}
        def AND(states):
            return False if False in states else None if None in states else True
        def OR(states):
            return True if True in states else None if None in states else False
        def state(child):
            return self._null_state(child, resource, active)
        results = []
        if '$ref' in schema:
            base = self._json_base_uris.get(resource, resource).split('#', 1)[0]
            absolute = base + schema['$ref'] if schema['$ref'].startswith('#') else urljoin(base, schema['$ref'])
            doc, fragment = urldefrag(absolute)
            root = self._json_documents.get(doc)
            target = self.external_scalar_schemas.get(absolute)
            # Fragment-only refs also work with relative physical source names.
            if root is not None:
                fragment = unquote(fragment)
                if not fragment:
                    target = root
                elif fragment.startswith('/'):
                    try:
                        target = root
                        for part in fragment[1:].split('/'):
                            part = part.replace('~1', '/').replace('~0', '~')
                            target = target[int(part)] if isinstance(target, list) else target[part]
                    except (KeyError, TypeError, ValueError, IndexError):
                        target = None
                else:
                    def anchors(node):
                        if isinstance(node, Mapping):
                            if node is not root and '$id' in node:
                                return
                            if node.get('$anchor') == fragment:
                                yield node
                            for value in node.values():
                                yield from anchors(value)
                        elif isinstance(node, list):
                            for value in node:
                                yield from anchors(value)
                    matches = list(anchors(root))
                    target = matches[0] if len(matches) == 1 else None
            # Nested resource scopes are not structurally resolved by this frontend.
            # Never prove a constraint from an incorrectly resolved nested reference.
            results.append(None if id(schema) in self._json_nested_scopes else
                           self._null_state(target, doc, active))
            dialect = str(self._json_documents.get(resource, {}).get('$schema', ''))
            if any(d in dialect for d in ('draft-04', 'draft-06', 'draft-07')):
                return results[0]
        if 'type' in schema:
            t = schema['type']
            results.append('null' in t if isinstance(t, list) else t == 'null')
        if 'enum' in schema:
            results.append(any(value is None for value in schema['enum']))
        if 'const' in schema:
            results.append(schema['const'] is None)
        for key in ('allOf', 'anyOf', 'oneOf'):
            if key in schema:
                states = [state(child) for child in schema[key]]
                if key == 'oneOf':
                    yes, unknown = states.count(True), states.count(None)
                    results.append(False if yes > 1 or yes + unknown == 0 else
                                   None if unknown else yes == 1)
                else:
                    results.append((AND if key == 'allOf' else OR)(states))
        if 'not' in schema:
            value = state(schema['not'])
            results.append(None if value is None else not value)
        if 'if' in schema:
            condition = state(schema['if'])
            then, otherwise = state(schema.get('then', True)), state(schema.get('else', True))
            results.append(then if condition is True else otherwise if condition is False
                           else then if then == otherwise else None)
        if '$dynamicRef' in schema or '$recursiveRef' in schema:
            results.append(None)
        if set(schema) - frozenset(('type enum const allOf anyOf oneOf not if then else $ref $dynamicRef $recursiveRef $schema $id $anchor $dynamicAnchor $recursiveAnchor $defs definitions $comment title description default examples deprecated readOnly writeOnly multipleOf maximum exclusiveMaximum minimum exclusiveMinimum maxLength minLength pattern maxItems minItems uniqueItems maxContains minContains maxProperties minProperties required dependentRequired properties patternProperties additionalProperties propertyNames dependentSchemas dependencies items prefixItems additionalItems contains unevaluatedItems unevaluatedProperties format contentEncoding contentMediaType contentSchema x-algites-synthetic-data-field-name x-algites-synthetic-data-type-name').split()):
            results.append(None)
        return AND(results)

    def _binding(self, kind, resource, pointer, representation, reference_identities=()):
        return freeze_bindings({kind: [Binding(resource, pointer, representation, reference_identities,
            schema_id=self._source_schema_ids.get(resource))]})

    def _json_reference_identities(self, resource, pointer, declaration):
        # A fragment is scoped by its schema resource, never by the anchor text alone.
        locBases = dict.fromkeys((resource, self._json_base_uris[resource].rstrip('#')))
        locAnchor = declaration.get('$anchor')
        locAliases = []
        for locBase in locBases:
            locAliases.append(locBase + pointer)
            if pointer == '#':
                locAliases.append(locBase)
            if locAnchor is not None:
                if not isinstance(locAnchor, str) or not re.fullmatch(r'[A-Za-z_][-A-Za-z0-9._]*', locAnchor):
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00285__INVALID_ANCHOR_AT, f'{resource}', f'{pointer}', f'{locAnchor!r}'))
                locAliases.append(locBase + '#' + locAnchor)
        return tuple(dict.fromkeys(locAliases))

    @staticmethod
    def _anonymous_type_role(structure, collection_item):
        if collection_item:
            return 'synthetic_collection_item_type'
        return ('synthetic_inline_enum_type' if isinstance(structure, EnumNode)
                else 'synthetic_property_type')

    def _synthetic(self, owner, name, pointer, role, structure, kind, resource, index=None, explicit_name=None):
        """Synthesize a TYPE, preferring its explicit source-format name."""
        node = TypeNode(resource + pointer + '#synthetic:' + role,
            self.naming.synthetic_type_name(role, owner, name, index) if explicit_name is None else explicit_name,
            Origin.SYNTHETIC,
            (owner, role, name if explicit_name is None else explicit_name) + (() if index is None else (str(index),)),
            (), structure, Resolution.RESOLVED, self._binding(kind, resource, pointer, role),
            schema_version=self._schema_version(resource))
        node._explicit_synthetic_name = explicit_name is not None
        return node

    @staticmethod
    def _validate_choice_placements(schema: Mapping[str, Any]):
        """Keep Algites CHOICE strictly outside JSON Schema validation branches.

        Args:
            schema: The entire JSONDEFS/YAMLDEFS source tree.

        Raises:
            ValueError: A structural CHOICE was declared inside a validation-only
                subschema, where it must never generate storage or inheritance.
        """
        validation = {'oneOf', 'anyOf', 'allOf', 'not', 'if', 'then', 'else',
                      'contains', 'dependentSchemas', 'dependencies', 'propertyNames'}
        def visit(node, blocked=False, path='#', embedded_allowed=False):
            if isinstance(node, Mapping):
                if blocked and 'x-algites-defscodegen-choice' in node:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00286__STRUCTURAL_CHOICE_INSIDE_VALIDATION_ONLY_BRANCH_AT, str(path)))
                if 'x-algites-defscodegen-embedded-with-semantic-field-name' in node:
                    marker = node['x-algites-defscodegen-embedded-with-semantic-field-name']
                    if (not embedded_allowed or not isinstance(marker, str)
                            or not re.fullmatch(r'[A-Za-z_][A-Za-z0-9_]*', marker)
                            or not isinstance(node.get('$ref'), str) or not node['$ref']
                            or set(node) - {'$ref', 'x-algites-defscodegen-embedded-with-semantic-field-name', 'title', 'description', '$comment'}):
                        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00747__INVALID_EMBEDDED_REFERENCE, path))
                for name, value in node.items():
                    child_path = path + '/' + _pointer(str(name))
                    if name in ('allOf', 'oneOf') and isinstance(value, list):
                        allowed = (not blocked and '$ref' not in node
                                   and node.get('type') in (None, 'object')
                                   and (name == 'allOf' or isinstance(node.get('x-algites-defscodegen-choice'), Mapping)))
                        for index, branch in enumerate(value):
                            visit(branch, True, child_path + '/' + str(index), allowed)
                    else:
                        visit(value, blocked or name in validation, child_path)
            elif isinstance(node, list):
                for index, item in enumerate(node):
                    visit(item, blocked, path + '/' + str(index))
        visit(schema)

    def _document_metadata_allof_projection(self, source):
        """Project a metadata-only object conjunct without modifying the schema.

        Only a document wrapper around one local object definition is supported.
        Other intersections must continue through the normal fail-closed path.
        The original allOf and unevaluatedProperties remain in the wire schema.
        """
        allowed = {'$schema', '$id', '$defs', '$comment', '$anchor', 'title',
                   'description', 'x-algites-schema-id', 'x-algites-schema-version', 'x-algites-schema-source-location',
                   'x-algites-defscodegen-root-type-name', 'unevaluatedProperties',
                   'allOf'}
        parts = source.get('allOf')
        if set(source) - allowed or not isinstance(parts, list) or len(parts) != 2:
            return source
        reserved = {value for role, value in self.naming.schema_metadata.items()
                    if role in ('data_source_schema_url', 'data_source_schema_identifier',
                                'data_source_schema_version') and value}
        for metadata, reference in (parts, reversed(parts)):
            if (not isinstance(metadata, Mapping) or set(metadata) != {'type', 'properties'}
                    or metadata['type'] != 'object'
                    or not isinstance(metadata['properties'], Mapping)
                    or not metadata['properties'] or not set(metadata['properties']) <= reserved
                    or not isinstance(reference, Mapping) or set(reference) != {'$ref'}):
                continue
            ref = reference['$ref']
            if not isinstance(ref, str) or not ref.startswith('#/$defs/'):
                continue
            name = ref[len('#/$defs/'):]
            definitions = source.get('$defs', {})
            if '/' in name or not isinstance(definitions, Mapping):
                continue
            target = definitions.get(name.replace('~1', '/').replace('~0', '~'))
            if not isinstance(target, Mapping) or target.get('type') != 'object':
                continue
            return {**source, 'type': 'object', 'properties': metadata['properties'],
                    'allOf': [reference]}
        return source

    def _schema_version(self, resource: str) -> str:
        identity = self._source_identities.get(resource)
        return (identity.schema_version or "") if identity is not None else ""

    def load_document(self, document, schema_identity):
        from .canonical_identity_index import declaration_keys
        if document.kind is SourceKind.XMLDEFS:
            roots = self.load_xsd(document.content, document.resource, schema_identity=schema_identity)
        else:
            roots = self.load_json_or_yaml_types(document.content, document.resource, document.kind,
                root_name=document.root_name, schema_identity=schema_identity)
        for root in roots:
            declaration_keys((root,), {document.resource: schema_identity})
        return roots

    def load_json_or_yaml(self, source: Mapping[str, Any], resource: str, kind: SourceKind,
                          *, root_name: str = "", schema_identity: SchemaIdentityKey | None = None):
        """Return one declared TYPE; JSONDEFS and YAMLDEFS follow identical rules."""
        if kind not in (SourceKind.JSONDEFS, SourceKind.YAMLDEFS):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00181__SOURCE_FAMILY_MUST_BE_JSONDEFS_OR_YAMLDEFS))
        if not isinstance(source, Mapping):
            raise TypeError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00182__SCHEMA_MUST_BE_A_MAPPING))
        self._validate_choice_placements(source)
        self.register_json_schema(source, resource)
        self._source_identities[resource] = schema_identity
        # Direct frontend callers fall back to the source filename, never to `title`.
        # The production CLI supplies root_name from the configured naming profile.
        stem = re.sub(r'_\d+$', '', PurePosixPath(resource).name.split('.')[0])
        inferred = ''.join(token[0].upper() + token[1:] for token in re.split(r'[-_ ]+', stem) if token)
        name = root_name or inferred
        if not name:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00183__CANNOT_DERIVE_ROOT_NAME_FROM_SOURCE_FILENAME, str(resource)))
        # The physical JSON/YAML document has no XML element QName. For a
        # deliberately shared cross-format DO, its contract may explicitly
        # match an XML root ELEMENT whose wire name differs from the filename.
        # Without the opt-in, the selected naming profile remains authoritative.
        override = source.get('x-algites-defscodegen-root-type-name')
        if override is not None:
            if not isinstance(override, str) or not re.fullmatch(r'[A-Za-z_][A-Za-z0-9_]*', override):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00228__INVALID_X_ALGITES_DEFSCODEGEN_ROOT_TYPE_NAME_AT))
            name = override
        identity = str(source.get('$id') or resource)
        inherited = tuple(dict.fromkeys(
            [x['$ref'] for x in source.get('allOf', ())
             if isinstance(x, Mapping) and isinstance(x.get('$ref'), str)
             and 'x-algites-defscodegen-embedded-with-semantic-field-name' not in x] +
            list(source.get('x-algites-defscodegen-extends', ()))))
        projection = self._document_metadata_allof_projection(source)
        if projection is source:
            node = self._json_node(source, name, '#', kind, resource)
        else:
            # A document metadata wrapper is not business inheritance.
            # Reuse the actual local content's fields and nested type identities,
            # retaining genuine inheritance specified by the content itself.
            content_ref = projection['allOf'][0]['$ref']
            content_name = content_ref[len('#/$defs/'):].replace('~1', '/').replace('~0', '~')
            content = source['$defs'][content_name]
            owner = (content_name if content_name not in ('Content', 'DocumentContent', 'Embedded', 'EmbeddedContent')
                     or content.get('$id')
                     else self.naming.synthetic_type_name('synthetic_property_type', name, content_name))
            # Inspect the document wrapper too, so validation-only keywords
            # continue to produce their diagnostics.
            self._json_node(projection, name, '#', kind, resource)
            node = self._json_node(content, owner, content_ref, kind, resource)
            inherited = tuple(dict.fromkeys(
                [part['$ref'] for part in content.get('allOf', ())
                 if isinstance(part, Mapping) and isinstance(part.get('$ref'), str)
                     and 'x-algites-defscodegen-embedded-with-semantic-field-name' not in part] +
                list(content.get('x-algites-defscodegen-extends', ()))))
        return TypeNode(identity, name, Origin.NATIVE_DECLARATION, (name,),
            inherited, node, Resolution.RESOLVED, self._binding(kind, resource, '#', 'root', self._json_reference_identities(resource, '#', source)),
            schema_version=self._schema_version(resource),
            description=str(source.get('description') or ''),
            inherit_nongenerated_business_parent_interface=_json_business_parent(source) or (projection is not source and _json_business_parent(content)))

    def load_json_or_yaml_types(self, source: Mapping[str, Any], resource: str,
                                kind: SourceKind, *, root_name: str = "",
                                schema_identity: SchemaIdentityKey | None = None):
        """Load every named $defs declaration plus the optional document root.

        A library schema containing only $defs produces only its named definitions;
        a normal schema produces its root first, followed by ordered declarations.
        No declaration is overwritten by another definition with a similar name.
        """
        if not isinstance(source, Mapping):
            raise TypeError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00182__SCHEMA_MUST_BE_A_MAPPING))
        if kind not in (SourceKind.JSONDEFS, SourceKind.YAMLDEFS):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00181__SOURCE_FAMILY_MUST_BE_JSONDEFS_OR_YAMLDEFS))
        self._validate_choice_placements(source)
        self.register_json_schema(source, resource)
        self._source_identities[resource] = schema_identity
        roots = []
        locRootBusinessParent = _json_business_parent(source)
        root_ref = source.get('$ref')
        local_defs = source.get('$defs')
        direct_local_alias = (isinstance(root_ref, str)
                              and root_ref.startswith('#/$defs/')
                              and '/' not in root_ref[len('#/$defs/'):]
                              and isinstance(local_defs, Mapping)
                              and root_ref[len('#/$defs/'):] in local_defs
                              and not any(field in source for field in (
                                  'type', 'properties', 'additionalProperties', 'items',
                                  'prefixItems', 'oneOf', 'anyOf', 'enum', 'const',
                                  'required', 'minItems', 'maxItems', 'allOf', 'not',
                                  'if', 'then', 'else', 'patternProperties', 'contains',
                                  'propertyNames', 'minProperties', 'maxProperties',
                                  'unevaluatedProperties')))
        if not direct_local_alias and (
                any(field in source for field in (
                    'type', 'properties', 'additionalProperties', 'items', 'prefixItems',
                    '$ref', 'oneOf', 'anyOf', 'enum', 'required', 'minItems',
                    'maxItems', 'allOf', 'const'))
                or not ('$defs' in source or 'definitions' in source)):
            roots.append(self.load_json_or_yaml(source, resource, kind,
                root_name=root_name, schema_identity=schema_identity))
        # Local document-wrapper helper definitions are scoped to their owner.
        # Use the configured synthetic naming convention; keep all schema IDs
        # and JSON pointers unchanged.
        locProjection = self._document_metadata_allof_projection(source)
        locContentRef = (locProjection['allOf'][0]['$ref']
                         if locProjection is not source else None)
        for container in ('$defs', 'definitions'):
            definitions = source.get(container, {})
            if not isinstance(definitions, Mapping):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00229__EXPECTED_NAMED_DEFINITIONS_IN, str(container)))
            for name, definition in definitions.items():
                pointer = '#/' + container + '/' + _pointer(str(name))
                locName = str(name)
                if (locContentRef and container == '$defs' and isinstance(definition, Mapping)
                        and locName in ('Content', 'DocumentContent', 'Embedded', 'EmbeddedContent')
                        and not definition.get('$id')
                        and (pointer == locContentRef or (
                            set(definition) <= {'$anchor', '$comment', 'title', 'description',
                                                'allOf', 'unevaluatedProperties'}
                            and definition.get('allOf') == [{'$ref': locContentRef}]))):
                    locName = self.naming.synthetic_type_name('synthetic_property_type', roots[0].name, locName)
                structure = self._json_node(definition, locName, pointer, kind, resource)
                logical_source_id = str(source.get('$id') or resource)
                definition_id = (str(definition.get('$id'))
                                 if isinstance(definition, Mapping) and
                                 definition.get('$id')
                                 else logical_source_id + pointer)
                inherited = tuple(dict.fromkeys(
                    [part['$ref'] for part in definition.get('allOf', ())
                     if isinstance(part, Mapping) and isinstance(part.get('$ref'), str)
                     and 'x-algites-defscodegen-embedded-with-semantic-field-name' not in part] +
                    list(definition.get('x-algites-defscodegen-extends', ()))))
                # An explicitly named closed embedded view shares the actual
                # business fields, with only wire-level closure separated.
                # Generic legacy helpers retain their inherited contracts.
                if (locContentRef and container == '$defs'
                        and str(name) not in ('Content', 'DocumentContent', 'Embedded', 'EmbeddedContent')
                        and definition.get('unevaluatedProperties') is False
                        and definition.get('$anchor') == 'EmbeddedContent'
                        and set(definition) <= {'$anchor', '$comment', 'title', 'description', 'allOf', 'unevaluatedProperties'}
                        and definition.get('allOf') == [{'$ref': locContentRef}]):
                    content_name = locContentRef[len('#/$defs/'):].replace('~1', '/').replace('~0', '~')
                    content = source['$defs'][content_name]
                    content_owner = (content_name if content_name not in ('Content', 'DocumentContent', 'Embedded', 'EmbeddedContent')
                                     or content.get('$id')
                                     else self.naming.synthetic_type_name('synthetic_property_type', roots[0].name, content_name))
                    structure = self._json_node(content, content_owner, locContentRef, kind, resource)
                    inherited = tuple(dict.fromkeys(
                        [part['$ref'] for part in content.get('allOf', ())
                         if isinstance(part, Mapping) and isinstance(part.get('$ref'), str)
                         and 'x-algites-defscodegen-embedded-with-semantic-field-name' not in part] +
                        list(content.get('x-algites-defscodegen-extends', ()))))
                locAliases = self._json_reference_identities(resource, pointer, definition)
                if direct_local_alias and pointer == root_ref:
                    locAliases = tuple(dict.fromkeys(locAliases + self._json_reference_identities(resource, '#', source)))
                roots.append(TypeNode(definition_id, locName,
                    Origin.NATIVE_DECLARATION, (locName,), inherited, structure, Resolution.RESOLVED,
                    self._binding(kind, resource, pointer, container, locAliases),
                    schema_version=self._schema_version(resource),
                    description=str(definition.get('description') or ''),
                    inherit_nongenerated_business_parent_interface=_json_business_parent(definition) or (direct_local_alias and pointer == root_ref and locRootBusinessParent)))
        return tuple(roots)

    def _json_indexed_map(self, obj, owner, path, kind, resource):
        """Project a homogeneous explicitly keyed JSON/YAML map to an indexed COLLECTION.

        Preserve the JSON object-key wire semantics in the provenance of the
        synthetic fields; only the homogeneous subset is lossless here.
        Per-property overrides need a richer constraint model and are rejected.
        """
        key = obj['x-algites-defscodegen-key']
        if (not isinstance(key, Mapping) or set(key) != {'id', 'field-name'} or
                any(not isinstance(key[name], str) or not key[name].strip()
                    for name in ('id', 'field-name'))):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00184__INVALID_X_ALGITES_DEFSCODEGEN_KEY_AT, str(path)))
        if obj.get('type', 'object') != 'object' or not isinstance(obj.get('additionalProperties'), Mapping):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00185__AN_INDEXED_JSON_YAML_MAP_REQUIRES_OBJECT_ADDITIONALPROPERTIES_AT, str(path)))
        # JSON Schema `properties` describes *values under specific keys*, not
        # the map keys themselves. It is equivalent to `additionalProperties`
        # for those keys only when its full schemas are identical. In that
        # lossless case, do not synthesize separate item types per property.
        # Unequal constraints (including descriptions/annotations) must be
        # preserved by a richer constraint model before we accept them.
        explicit = obj.get('properties', {})
        if not isinstance(explicit, Mapping):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00186__INDEXED_MAP_PROPERTIES_MUST_BE_AN_OBJECT_AT, str(path)))
        def storage_shape(node):
            if not isinstance(node, Mapping):
                return node
            result = {key: storage_shape(value) for key, value in node.items()
                      if key not in INDEXED_VALUE_VALIDATION_FACETS}
            # A nullable value still has the same scalar storage shape: null
            # is an allowed runtime field state, not a different accessor type.
            declared = result.get('type')
            if (isinstance(declared, list) and len(declared) == 2
                    and 'null' in declared and isinstance(declared[0 if declared[1] == 'null' else 1], str)):
                result['type'] = next(item for item in declared if item != 'null')
            return result
        base_shape = storage_shape(obj['additionalProperties'])
        for name, definition in explicit.items():
            if storage_shape(definition) != base_shape:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00230__INDEXED_MAP_VALUE_HAS_A_DIFFERENT_STRUCTURAL_TYPE_AT, str(path), str(_pointer(str(name)))))
            if definition != obj['additionalProperties']:
                if AInDiagnosticSeverity.WARNING.is_log_enabled():
                    warnings.warn(_catalog_text(AIsDefsCodegenDiagnosticIds.Warning.W00005__VALIDATION_ONLY_INDEXED_MAP_KEY_CONSTRAINTS_ARE_NOT_ENFORCED, str(resource), str(path), str(_pointer(str(name)))),
                                  UserWarning, stacklevel=2)
        forbidden = set(obj) - {'type', 'additionalProperties', 'propertyNames',
                                'properties', 'x-algites-defscodegen-key',
                                'description', 'title'}
        validation_only = set(INDEXED_VALUE_VALIDATION_FACETS)
        if 'allOf' in forbidden and isinstance(obj['allOf'], list) and all(
                isinstance(part, Mapping) and set(part) <= {'if', 'then', 'else'}
                for part in obj['allOf']):
            validation_only.add('allOf')
        structural = forbidden - validation_only
        if structural:
            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00187__INDEXED_MAP_STRUCTURAL_CONSTRAINTS_UNSUPPORTED_AT, str(path), str(', '.join(sorted(structural)))))
        if forbidden:
            if AInDiagnosticSeverity.WARNING.is_log_enabled():
                warnings.warn(_catalog_text(AIsDefsCodegenDiagnosticIds.Warning.W00001__VALIDATION_ONLY_INDEXED_MAP_CONSTRAINTS_ARE_NOT_ENFORCED_BY, str(resource), str(path), str(', '.join(sorted(forbidden)))), UserWarning, stacklevel=2)
        key_schema = obj.get('propertyNames', {'type': 'string'})
        if not isinstance(key_schema, Mapping):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00188__INDEXED_MAP_PROPERTYNAMES_MUST_BE_A_SCHEMA_AT, str(path)))
        key_path = path + '/propertyNames'
        # JSON object keys are strings. An external propertyNames $ref only
        # restricts which string keys validate; it is not a field type and
        # must not introduce a cross-package data-object dependency. Local
        # references still resolve to typed enums as before.
        external_key_ref = key_schema.get('$ref')
        if isinstance(external_key_ref, str) and external_key_ref.startswith('https://'):
            if AInDiagnosticSeverity.WARNING.is_log_enabled():
                warnings.warn(_catalog_text(AIsDefsCodegenDiagnosticIds.Warning.W00002__VALIDATION_ONLY_EXTERNAL_PROPERTYNAMES_IS_NOT_ENFORCED_BY_GENERATED, str(resource), str(key_path), str(external_key_ref)), UserWarning, stacklevel=2)
            key_type = ResolutionTerminalTypeNode(ResolutionTerminalTypeNodeKind.STRING)
        else:
            key_type = self._json_node(key_schema, owner, key_path, kind, resource)
        if isinstance(key_type, EnumNode):
            # A propertyNames enum is an inline nominal enum, not a generic
            # synthetic object property. Keep XML/JSON/YAML naming symmetric.
            key_type = self._synthetic(owner, key['field-name'], key_path,
                'synthetic_inline_enum_type', key_type, kind, resource,
                explicit_name=_json_synthetic_name(key_schema, _SYNTHETIC_TYPE_NAME, None, key_path))
        if not isinstance(key_type, (ResolutionTerminalTypeNode, TypeNode)):
            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00189__INDEXED_MAP_PROPERTYNAMES_MUST_RESOLVE_TO_A_SCALAR_OR, str(path)))
        member = path.rsplit('/', 1)[-1].replace('~1', '/').replace('~0', '~')
        val_path = path + '/additionalProperties'
        value_name = _json_synthetic_name(obj['additionalProperties'], _SYNTHETIC_FIELD_NAME, 'value', val_path)
        value_type = self._json_node(obj['additionalProperties'], owner, val_path, kind, resource)
        if isinstance(value_type, EnumNode):
            value_type = self._synthetic(owner, member + 'Value', val_path,
                'synthetic_inline_enum_type', value_type, kind, resource,
                explicit_name=_json_synthetic_name(obj['additionalProperties'], _SYNTHETIC_TYPE_NAME, None, val_path))
        if isinstance(value_type, ElementList):
            value_type = self._synthetic(owner, member, val_path,
                'synthetic_map_value_type', value_type, kind, resource,
                explicit_name=_json_synthetic_name(obj['additionalProperties'], _SYNTHETIC_TYPE_NAME, None, val_path))
            value_type = replace(value_type, inherit_nongenerated_business_parent_interface=_json_business_parent(obj['additionalProperties']))
        if isinstance(value_type, CollectionNode):
            value_type = replace(value_type, name=value_name, key_definitions=tuple(
                replace(key, selector=value_name) for key in value_type.key_definitions))
        if not isinstance(value_type, (ResolutionTerminalTypeNode, TypeNode, CollectionNode)):
            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00190__INDEXED_MAP_VALUES_REQUIRE_A_SCALAR_OR_NAMED_TYPE, str(path)))
        fields = ElementList(Composition.SEQUENCE, (
            Element(key['field-name'], key_type, min_item_count=1,
                    source_bindings=self._binding(kind, resource, key_path, 'synthetic_map_key')),
            Element(value_name, value_type, min_item_count=1,
                    source_bindings=self._binding(kind, resource, val_path, 'synthetic_map_value'))))
        # Different keyed properties of one owner need distinct item types.
        # Feed the logical member identifier into the selected naming role
        # rather than reusing the literal 'item' for every indexed collection.
        item = self._synthetic(owner, member, path, 'synthetic_collection_item_type', fields, kind, resource,
            explicit_name=_json_synthetic_name(obj, _SYNTHETIC_TYPE_NAME, None, path))
        # Parent properties replace the provisional selector with the actual
        # public field name, so indexed paths resolve without source ambiguity.
        return CollectionNode(member, item, 0, -1,
            key_definitions=(KeyDefinition(key['id'], member, path + '/x-algites-defscodegen-key',
                                           (key['field-name'],), True),))

    def _json_keyed_array(self, obj, owner, path, kind, resource):
        """Attach a named key to a typed array, not an indexed JSON object map.

        Array keys select a real field on each item; object-map keys use the
        property name as a synthetic field and follow _json_indexed_map.
        """
        key = obj['x-algites-defscodegen-key']
        location = resource + path + '/x-algites-defscodegen-key'
        if (not isinstance(key, Mapping) or set(key) != {'id', 'field-name'} or
                any(not isinstance(key[name], str) or not key[name].strip()
                    for name in ('id', 'field-name'))):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00184__INVALID_X_ALGITES_DEFSCODEGEN_KEY_AT, str(location)))
        if 'prefixItems' in obj or not isinstance(obj.get('items'), Mapping):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00191__KEYED_ARRAY_NEEDS_A_HOMOGENEOUS_ITEMS_SCHEMA_AT, str(location)))
        item = obj['items']
        if '$ref' not in item:
            if item.get('type') != 'object' or not isinstance(item.get('properties'), Mapping):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00231__KEYED_ARRAY_ITEM_MUST_BE_AN_OBJECT_OR_TYPED, str(location)))
            field = key['field-name']
            if field not in item['properties']:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00232__KEYED_ARRAY_ITEM_IS_MISSING_FIELD_AT, str(field), str(location)))
            if field not in item.get('required', []):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00233__KEYED_ARRAY_REQUIRES_FIELD_IN_ITEMS_REQUIRED_AT, str(field), str(location)))
            field_schema = item['properties'][field]
            if not isinstance(field_schema, Mapping) or (
                    '$ref' not in field_schema and not any(name in field_schema
                        for name in ('enum', 'const', 'allOf')) and
                    field_schema.get('type') not in ('string', 'number', 'integer', 'boolean')):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00234__KEYED_ARRAY_FIELD_MUST_BE_A_TYPED_SCALAR_ENUM, str(location)))
        plain = {name: value for name, value in obj.items()
                 if name != 'x-algites-defscodegen-key'}
        node = self._json_node(plain, owner, path, kind, resource)
        if not isinstance(node, CollectionNode):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00192__KEYED_JSON_YAML_ARRAY_DID_NOT_RESOLVE_TO_A, str(location)))
        member = path.rsplit('/', 1)[-1].replace('~1', '/').replace('~0', '~')
        return replace(node, name=member, key_definitions=(KeyDefinition(
            key['id'], member, path + '/x-algites-defscodegen-key',
            (key['field-name'],), True),))

    @classmethod
    def _json_inline_scalar_allof(cls, obj, path):
        """Intersect only losslessly representable inline scalar allOf branches.

        Each branch contributes an independent type assertion or scalar facet.
        Object/array composition and references remain unsupported until the
        canonical model represents those intersections explicitly.

        Args:
            obj: Complete JSON/YAML schema containing inline ``allOf``.
            path: Source pointer used in diagnostics.

        Returns:
            Canonical scalar carrying every effective supported restriction.

        Raises:
            ValueError: Contradictory scalar types or facet bounds.
            NotImplementedError: Non-scalar intersections that cannot be emitted.
        """
        parts = obj['allOf']
        if not isinstance(parts, list) or not parts:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00193__ALLOF_REQUIRES_A_NONEMPTY_ARRAY_AT, str(path)))
        outer = {key: val for key, val in obj.items() if key != 'allOf'}
        sources = [outer, *parts]
        permitted = {'type', 'minLength', 'maxLength', 'pattern', 'format',
                     'minimum', 'maximum', 'exclusiveMinimum', 'exclusiveMaximum',
                     'multipleOf', 'title', 'description'}
        types = []
        for part in sources:
            if not isinstance(part, Mapping) or set(part) - permitted:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00235__INLINE_NON_SCALAR_ALLOF_REQUIRES_CANONICAL_INTERSECTION_AT, str(path)))
            current_type = part.get('type')
            if isinstance(current_type, list) and len(current_type) == 2 and 'null' in current_type:
                current_type = next(item for item in current_type if item != 'null')
            if current_type is not None:
                if current_type not in ('string', 'number', 'integer', 'boolean', 'null'):
                    raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00235__INLINE_NON_SCALAR_ALLOF_REQUIRES_CANONICAL_INTERSECTION_AT, str(path)))
                types.append(current_type)
        if not types:
            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00194__UNTYPED_INLINE_ALLOF_CANNOT_BE_REPRESENTED_AS_A_SCALAR, str(path)))
        final_type = ('integer' if set(types) <= {'integer', 'number'} and 'integer' in types
                      else 'number' if set(types) == {'number'} else types[0])
        if any(t != final_type and not (final_type == 'integer' and t == 'number') for t in types):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00195__UNSATISFIABLE_SCALAR_ALLOF_TYPES_AT, str(path)))
        if 'format' in outer or any('format' in part for part in parts):
            if final_type not in ('string', 'number', 'integer'):
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00200__FORMAT_ON_AN_UNTYPED_OR_NON_SCALAR_SCHEMA_AT, str(path)))
        kind = ResolutionTerminalTypeNodeKind.URI if final_type == "string" and any(part.get("format") in ("uri", "uri-reference") for part in sources) else SCALAR_TYPES[final_type]
        merged = None
        for part in sources:
            fmt = part.get('format', '')
            if not isinstance(fmt, str):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00236__FORMAT_MUST_BE_A_STRING_AT, str(path)))
            current = ResolutionTerminalTypeNode(kind, fmt, **cls._scalar_facets(part, kind, path))
            if merged is None:
                merged = current
            else:
                if merged.format and current.format and merged.format != current.format:
                    raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00287__MULTIPLE_DIFFERENT_ALLOF_FORMATS_NEED_CONJUNCTIVE_VALIDATION_AT, str(path)))
                merged = cls._intersect_scalar_facets(merged, current, path)
        return merged

    def _json_embedded_reference(self, branch, owner, pointer, kind, resource):
        """An allOf reference is a required, wire-transparent member, not inheritance."""
        name = branch['x-algites-defscodegen-embedded-with-semantic-field-name']
        ref = branch['$ref']
        if ref.startswith('#/'):
            target = self._json_documents.get(resource, {})
            for part in ref[2:].split('/'):
                target = target.get(part.replace('~1', '/').replace('~0', '~')) if isinstance(target, Mapping) else None
            if not isinstance(target, Mapping) or not (target.get('type') == 'object' or 'properties' in target or 'allOf' in target):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00747__INVALID_EMBEDDED_REFERENCE, pointer))
        node = self._json_node(branch, owner, pointer, kind, resource)
        if not isinstance(node, TypeNode) or node.resolution_state is not Resolution.REFERENCE:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00747__INVALID_EMBEDDED_REFERENCE, pointer))
        return Element(name, node, min_item_count=1, max_item_count=1,
                       element_kind=ElementKind.EMBEDDED,
                       source_bindings=self._binding(kind, resource, pointer, 'embedded_group'))

    def _json_embedded_variant(self, branch, owner, pointer, kind, resource, index):
        """Project a referenced local object directly into its exclusive variant."""
        ref = branch['$ref']
        # A local named object supplies the variant payload without a second field.
        match = re.fullmatch(r'#/(\$defs|definitions)/([^/]+)', ref)
        root = self._json_documents.get(resource, {})
        name = branch['x-algites-defscodegen-embedded-with-semantic-field-name']
        target = (root.get(match[1], {}).get(match[2].replace('~1', '/').replace('~0', '~'))
                  if match else None)
        if (not isinstance(target, Mapping) or target.get('type') != 'object'
                or '$ref' in target or '$id' in target or 'allOf' in target
                or 'x-algites-defscodegen-extends' in target
                or 'x-algites-defscodegen-choice' in target):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00748__EMBEDDED_CHOICE_REQUIRES_LOCAL_SEQUENCE, pointer))
        payload = self._json_node(target, owner, pointer, kind, resource)
        if not isinstance(payload, ElementList) or payload.composition is not Composition.SEQUENCE:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00748__EMBEDDED_CHOICE_REQUIRES_LOCAL_SEQUENCE, pointer))
        payload = replace(payload, children=tuple(
            replace(field, source_bindings=self._binding(kind, resource, ref + '/properties/' + _pointer(field.name), 'properties'))
            if isinstance(field, Element) else field for field in payload.children))
        variant = self._synthetic(owner, name, pointer, 'synthetic_choice_variant_type',
                                  payload, kind, resource, index)
        return Element(name, variant, min_item_count=0, max_item_count=1,
                       element_kind=ElementKind.EMBEDDED,
                       source_bindings=self._binding(kind, resource, pointer, 'embedded_group'))

    def _json_embedded_choices(self, groups, members, properties, required, declared_type,
                               owner, path, kind, resource, branches):
        """Project explicit sibling alternatives into optional EMBEDDED CHOICE fields."""
        error = 'Invalid x-algites-defscodegen-choice at ' + path + ': '
        if declared_type != 'object' or not groups:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00196__EMBEDDED_GROUPS_REQUIRE_AN_EXPLICIT_OBJECT_AND_NONEMPTY_MAPPING, str(error)))
        fields = {field.name: field for field in members if isinstance(field, Element)}
        references = {}
        for index, branch in enumerate(branches):
            if isinstance(branch, Mapping) and 'x-algites-defscodegen-embedded-with-semantic-field-name' in branch:
                name = branch['x-algites-defscodegen-embedded-with-semantic-field-name']
                if name in references or name in properties or name in fields:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00747__INVALID_EMBEDDED_REFERENCE, path))
                references[name] = (index, branch)
        claimed = {}
        embedded = {}
        for group, alternatives in groups.items():
            minimum = 0
            if isinstance(alternatives, Mapping):
                if set(alternatives) != {'Alternatives', 'MinOccurs'} or type(alternatives['MinOccurs']) is not int or alternatives['MinOccurs'] not in (0, 1):
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00288__EMBEDDED_GROUP_REQUIRES_ALTERNATIVES_AND_MINOCCURS_OR, str(error), str(group)))
                minimum = alternatives['MinOccurs']
                alternatives = alternatives['Alternatives']
            if (not isinstance(group, str) or not re.fullmatch(r'[A-Za-z_][A-Za-z0-9_]*', group)
                    or group in properties or group in fields or group in references):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00237__INVALID_OR_CONFLICTING_EMBEDDED_GROUP_NAME, str(error), str(str(group))))
            if (not isinstance(alternatives, list) or len(alternatives) < 2
                    or any(not isinstance(name, str) for name in alternatives)
                    or len(set(alternatives)) != len(alternatives)):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00238__GROUP_REQUIRES_AT_LEAST_TWO_DISTINCT_PROPERTY_NAMES, str(error), str(group)))
            group_path = path + '/x-algites-defscodegen-choice/' + _pointer(group)
            group_owner = group  # Explicit schema name, not an anonymous synthetic group.
            variants = []
            for i, name in enumerate(alternatives):
                if name in references and name not in claimed:
                    branch_index, branch = references[name]
                    pointer = f'{path}/oneOf/{branch_index}'
                    variants.append(self._json_embedded_variant(branch, group_owner, pointer, kind, resource, i))
                    claimed[name] = group
                    continue
                if name not in fields or name not in properties or name in required or name in claimed:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00289__UNKNOWN_REQUIRED_UNSUPPORTED_OR_OVERLAPPING_ALTERNATIVE, str(error), str(name)))
                field = fields[name]
                if field.default_kind:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00290__DEFAULT_ON_AN_ALTERNATIVE_IS_AMBIGUOUS, str(error), str(name)))
                claimed[name] = group
                pointer = path + '/properties/' + _pointer(name)
                branch = ElementList(Composition.SEQUENCE, (replace(field, min_item_count=1),))
                variant = self._synthetic(group_owner, name, pointer, 'synthetic_choice_variant_type',
                    branch, kind, resource, i,
                    None if isinstance(field.structure, TypeNode) and field.structure.origin is Origin.SYNTHETIC
                    else _json_synthetic_name(properties[name], _SYNTHETIC_TYPE_NAME, None, pointer))
                variants.append(replace(field, structure=variant, min_item_count=0))
            choice = TypeNode(resource + group_path + '#embedded_group', group, Origin.NATIVE_DECLARATION,
                (owner, 'embedded_group', group), (),
                ElementList(Composition.CHOICE, tuple(variants)), Resolution.RESOLVED,
                self._binding(kind, resource, group_path, 'embedded_group'),
                schema_version=self._schema_version(resource))
            embedded[group] = Element(group, choice, min_item_count=minimum, max_item_count=1,
                element_kind=ElementKind.EMBEDDED,
                source_bindings=self._binding(kind, resource, group_path, 'embedded_group'))
        # Insert a group at its first property position, retaining all other fields.
        result = []
        emitted = set()
        for field in members:
            group = claimed.get(field.name) if isinstance(field, Element) else None
            if group is None:
                result.append(field)
            elif group not in emitted:
                result.append(embedded[group])
                emitted.add(group)
        if set(references) - set(claimed):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00747__INVALID_EMBEDDED_REFERENCE, path))
        result.extend(field for name, field in embedded.items() if name not in emitted)
        return result

    @staticmethod
    def _is_enum_documentation_oneof(aSchema, aBranches):
        """Recognize a disjoint, exhaustive set of annotated enum literals."""
        locItems = aSchema.get('enum')
        if not isinstance(locItems, list) or not locItems or len(locItems) != len(aBranches):
            return False
        # Restrict to scalar kinds with unambiguous JSON equality.
        if not all(type(locItem) in (str, int, bool) for locItem in locItems):
            return False
        locKeys = {(type(locItem), locItem) for locItem in locItems}
        if len(locKeys) != len(locItems):
            return False
        locBranchKeys = set()
        for locBranch in aBranches:
            if (not isinstance(locBranch, Mapping) or 'const' not in locBranch
                    or set(locBranch) - {'const', 'title', 'description', '$comment'}
                    or type(locBranch['const']) not in (str, int, bool)):
                return False
            locBranchKeys.add((type(locBranch['const']), locBranch['const']))
        return locBranchKeys == locKeys

    _VARIANT_METADATA = frozenset({
        _SYNTHETIC_FIELD_NAME, _SYNTHETIC_TYPE_NAME,
        'type', 'title', 'description', '$comment', 'examples', 'default',
        '$schema', '$id', '$anchor', '$defs', 'definitions', 'deprecated', 'x-algites-schema-id',
        'x-algites-schema-version', 'x-algites-schema-source-location', 'oneOf', 'anyOf', 'allOf', 'not',
        'if', 'then', 'else', 'contains', 'unevaluatedItems', 'unevaluatedProperties',
        'dependentSchemas', 'propertyNames', 'dependencies', 'contentEncoding',
        'contentMediaType', 'contentSchema', 'dependentRequired', 'minContains',
        'maxContains', 'readOnly', 'writeOnly'})
    _VARIANT_FACETS = frozenset({
        'minLength', 'maxLength', 'pattern', 'format', 'minimum', 'maximum',
        'exclusiveMinimum', 'exclusiveMaximum', 'multipleOf', 'minItems',
        'maxItems', 'uniqueItems', 'minProperties', 'maxProperties'})

    @classmethod
    def _json_variant_union(cls, aSchema):
        locTypes = aSchema.get('type')
        if not isinstance(locTypes, list) or not all(isinstance(t, str) for t in locTypes):
            return None
        if not set(aSchema) <= cls._VARIANT_METADATA | cls._VARIANT_FACETS:
            return None
        locKinds = set(locTypes)
        if {'string', 'number', 'boolean', 'null', 'object', 'array'} <= locKinds <= {
                'string', 'number', 'integer', 'boolean', 'null', 'object', 'array'}:
            return ResolutionTerminalTypeNodeKind.VARIANT_VALUE
        if len(locKinds - {'null'}) >= 2 and locKinds <= {'string', 'number', 'integer', 'boolean', 'null'}:
            if locKinds - {'null'} != {'integer', 'number'}:
                return ResolutionTerminalTypeNodeKind.VARIANT_SCALAR
        return None

    @classmethod
    def _json_open_object(cls, aSchema):
        locType = aSchema.get('type')
        locAdditional = aSchema.get('additionalProperties', True)
        return ((locType == 'object' or locType in (['object'], ['object', 'null'], ['null', 'object']))
                and aSchema.get('properties', {}) == {} and aSchema.get('required', []) == []
                and not _json_business_parent(aSchema)
                and set(aSchema) <= cls._VARIANT_METADATA | cls._VARIANT_FACETS | {
                    'properties', 'required', 'additionalProperties', 'x-algites-defscodegen-variant-schema-binding'}
                and (locAdditional is True or isinstance(locAdditional, Mapping)
                     and set(locAdditional) <= {'title', 'description', 'examples', 'default', '$comment', _SYNTHETIC_FIELD_NAME, _SYNTHETIC_TYPE_NAME}))

    def _warn_variant_facets(self, aSchema, aResource, aPath):
        for locKeyword in sorted(self._VARIANT_FACETS & aSchema.keys()):
            if AInDiagnosticSeverity.WARNING.is_log_enabled():
                warnings.warn(_catalog_text(AIsDefsCodegenDiagnosticIds.Warning.W00003__VALIDATION_ONLY_JSON_SCHEMA_KEYWORD_IS_NOT_ENFORCED_BY,
                    locKeyword, aResource, aPath), UserWarning, stacklevel=2)

    def _json_node(self, obj, owner, path, kind, resource):
        if not isinstance(obj, Mapping):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00197__EXPECTED_INLINE_SCHEMA_MAPPING_AT, str(path)))
        _json_synthetic_name(obj, _SYNTHETIC_FIELD_NAME, None, path)
        _json_synthetic_name(obj, _SYNTHETIC_TYPE_NAME, None, path)
        if _json_business_parent(obj):
            locType = obj.get('type')
            if (locType is not None and locType != 'object'
                    and not (isinstance(locType, list) and set(locType) == {'object', 'null'})
                    or obj.get('x-algites-defscodegen-choice') is True
                    or 'enum' in obj or 'const' in obj):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00239__BUSINESS_PARENT_REQUIRES_A_NOMINAL_DATAOBJECT_INTERFACE_AT, str(resource), str(path)))
        # JSON Schema oneOf/anyOf are validation, never structural CHOICE.
        # Keep the schema unchanged; emit a location-specific diagnostic while
        # retaining every independently declared property and type reference.
        for assertion in ('oneOf', 'anyOf'):
            if assertion in obj:
                variants = obj[assertion]
                if not isinstance(variants, list) or not variants or not all(
                        isinstance(v, (Mapping, bool)) for v in variants):
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00291__INVALID_AT, str(assertion), str(path)))
                if assertion == 'oneOf' and self._is_enum_documentation_oneof(obj, variants):
                    continue
                if AInDiagnosticSeverity.WARNING.is_log_enabled():
                    warnings.warn(_catalog_text(AIsDefsCodegenDiagnosticIds.Warning.W00006__VALIDATION_ONLY_JSON_SCHEMA_IS_NOT_ENFORCED_BY_GENERATED, str(assertion), str(resource), str(path)),
                                  UserWarning, stacklevel=2)
        # A simple nullable union has exactly one non-null storage shape.
        # Keep the original schema for field nullability; project only that shape.
        for keyword in ('oneOf', 'anyOf'):
            if keyword in obj and set(obj) <= {keyword, 'title', 'description', 'default', '$comment', _SYNTHETIC_FIELD_NAME, _SYNTHETIC_TYPE_NAME}:
                variants = obj[keyword]
                def null_only(branch):
                    return isinstance(branch, Mapping) and (
                        branch == {'type': 'null'} or branch == {'const': None})
                nonnull = [branch for branch in variants if not null_only(branch)]
                if len(nonnull) == 1 and len(nonnull) != len(variants) and isinstance(nonnull[0], Mapping):
                    return self._json_node(nonnull[0], owner, path, kind, resource)
        if 'x-algites-defscodegen-key' in obj:
            if obj.get('type') == 'array':
                return self._json_keyed_array(obj, owner, path, kind, resource)
            return self._json_indexed_map(obj, owner, path, kind, resource)
        validation_only = {'not', 'if', 'then', 'else', 'contains',
            'unevaluatedItems', 'unevaluatedProperties', 'dependentSchemas',
            'propertyNames', 'dependencies', 'contentEncoding', 'contentMediaType',
            'contentSchema', 'dependentRequired', 'minContains', 'maxContains',
            'readOnly', 'writeOnly'} & obj.keys()
        for keyword in sorted(validation_only):
            if AInDiagnosticSeverity.WARNING.is_log_enabled():
                warnings.warn(_catalog_text(AIsDefsCodegenDiagnosticIds.Warning.W00003__VALIDATION_ONLY_JSON_SCHEMA_KEYWORD_IS_NOT_ENFORCED_BY, str(keyword), str(resource), str(path)), UserWarning, stacklevel=2)
        unsupported = {'patternProperties', '$dynamicRef', '$recursiveRef',
                       'additionalItems'} & obj.keys()
        if unsupported:
            message = _catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00198__UNSUPPORTED_STRUCTURAL_SCHEMA_KEYWORDS_AT, str(path), str(', '.join(sorted(unsupported))))
            if not self.ignore_unsupported_schema_keywords:
                raise NotImplementedError(message)
            if AInDiagnosticSeverity.WARNING.is_log_enabled():
                warnings.warn(_catalog_text(AIsDefsCodegenDiagnosticIds.Warning.W00015__UNSUPPORTED_SCHEMA_KEYWORD_IGNORED, ', '.join(sorted(unsupported)), str(path), str(resource)), UserWarning, stacklevel=2)
        allof = obj.get('allOf', ())
        conditional_allof = ('allOf' in obj and isinstance(allof, list) and bool(allof)
                             and all(isinstance(part, Mapping) and bool(part)
                                     and set(part) <= {'if', 'then', 'else', 'contains',
                                         'minContains', 'maxContains', 'not', 'anyOf', 'oneOf'}
                                     for part in allof))
        locVariant = self._json_variant_union(obj)
        if (locVariant is not None or self._json_open_object(obj)) and isinstance(allof, list) and allof and all(
                isinstance(part, (Mapping, bool)) and not (isinstance(part, Mapping) and '$ref' in part)
                for part in allof):
            conditional_allof = True
        if conditional_allof:
            if not {'type', 'properties', 'items', 'prefixItems', 'additionalProperties',
                    '$ref', 'enum', 'const'} & obj.keys():
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00240__MISSING_STRUCTURAL_SCHEMA_DECLARATION_AT_HINT_DECLARE_TYPE_AND, str(resource), str(path)))
            if AInDiagnosticSeverity.WARNING.is_log_enabled():
                warnings.warn(_catalog_text(AIsDefsCodegenDiagnosticIds.Warning.W00004__VALIDATION_ONLY_ALLOF_ASSERTIONS_ARE_NOT_ENFORCED_BY_GENERATED, str(resource), str(path)),
                              UserWarning, stacklevel=2)
        elif 'allOf' in obj and any(not isinstance(part, Mapping) or '$ref' not in part
                                    for part in allof):
            return self._json_inline_scalar_allof(obj, path)
        # A referenced value is resolved after parsing. Until the canonical
        # intersection model can combine sibling constraints with that target,
        # never silently ignore such constraints (JSON Schema 2019-09+ permits them).
        if isinstance(obj.get('$ref'), str):
            constrained = {'minLength', 'maxLength', 'pattern', 'format',
                           'minimum', 'maximum', 'exclusiveMinimum', 'exclusiveMaximum',
                           'multipleOf', 'minItems', 'maxItems', 'uniqueItems',
                           'minProperties', 'maxProperties', 'const', 'enum',
                           'properties', 'items', 'additionalProperties', 'required'} & obj.keys()
            if constrained:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00241__REF_SIBLING_CONSTRAINTS_NEED_CANONICAL_INTERSECTION_AT, str(path), str(', '.join(sorted(constrained)))))
            ref = obj['$ref']
            target = self.external_scalar_schemas.get(urljoin(self._json_base_uris.get(resource, resource), ref))
            if target is not None:
                if not is_plain_scalar_schema(target):
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00292__INVALID_EXTERNAL_SCALAR_ALIAS_AT, str(path), str(ref)))
                return self._json_node(target, owner, path, kind, resource)
            return TypeNode(ref, ref.rsplit('/', 1)[-1], Origin.NATIVE_DECLARATION,
                (owner, ref), (), None, Resolution.REFERENCE,
                self._binding(kind, resource, path, '$ref'))
        t = obj.get('type')
        if isinstance(t, list):
            # Field nullability is projected independently of the storage type.
            # Numeric unions normalize to number; heterogeneous scalar unions
            # use the shared scalar contract (restricted validation is separate).
            if all(isinstance(part, str) for part in t) and set(t) - {'null'} == {'integer', 'number'}:
                t = ['number', 'null'] if 'null' in t else ['number']
            if len(t) == 2 and 'null' in t and all(isinstance(part, str) for part in t):
                t = next(part for part in t if part != 'null')
            elif locVariant is not None and ('allOf' not in obj or conditional_allof):
                self._warn_variant_facets(obj, resource, path)
                return ResolutionTerminalTypeNode(locVariant)
            elif len(t) != 1 or not isinstance(t[0], str):
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00293__JSON_SCHEMA_INCOMPATIBLE_TYPE_UNIONS_ARE_NOT_STRUCTURALLY_REPRESENTABLE, str(path)))
            else:
                t = t[0]
        if t is not None and (not isinstance(t, str) or t not in
                              ('object', 'array', 'string', 'integer', 'number', 'boolean', 'null')):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00199__UNKNOWN_JSON_SCHEMA_TYPE_AT, str(path), str(repr(t))))
        if self._json_open_object(obj) and ('allOf' not in obj or conditional_allof):
            self._warn_variant_facets(obj, resource, path)
            return ResolutionTerminalTypeNode(ResolutionTerminalTypeNodeKind.VARIANT_OBJECT, _variant_binding_format(obj.get("x-algites-defscodegen-variant-schema-binding"), resource + path))
        # Reject constraints that would otherwise vanish on an incompatible
        # object/array branch. JSON Schema facets are conditional on type, not
        # type assertions themselves: silently converting them changes meaning.
        families = (
            ({'minLength', 'maxLength', 'pattern'}, 'string',
             t == 'string'),
            ({'minimum', 'maximum', 'exclusiveMinimum', 'exclusiveMaximum',
              'multipleOf'}, 'number', t in ('integer', 'number')),
            ({'minItems', 'maxItems', 'uniqueItems'}, 'array',
             t == 'array' or (t is None and ('items' in obj or 'prefixItems' in obj))),
            ({'minProperties', 'maxProperties'}, 'object',
             t == 'object' or (t is None and ('properties' in obj or 'additionalProperties' in obj))),
        )
        for keys, family, applicable in families:
            incompatible = keys.intersection(obj)
            if incompatible and not applicable:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00242__CONDITIONAL_CONSTRAINTS_REQUIRE_AN_EXPLICIT_COMPATIBLE_TYPE_AT, str(family), str(path), str(', '.join(sorted(incompatible)))))
        if 'format' in obj and t not in ('string', 'number', 'integer'):
            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00200__FORMAT_ON_AN_UNTYPED_OR_NON_SCALAR_SCHEMA_AT, str(path)))
        # JSON Schema `const` is exactly a one-element enum for scalar values.
        # Reuse the existing canonical ENUM kind so the fixed value survives
        # through linking, merging and Java/Python emission. Do not discard
        # any conjunctive restriction that the canonical model cannot retain.
        if 'const' in obj:
            # ResolutionTerminalTypeNode restrictions on a singleton enum are logically redundant
            # *provided the sole member satisfies them*. Validate before
            # projecting to the canonical ENUM; never silently lose a facet.
            conjuncts = {'minItems', 'maxItems', 'uniqueItems',
                         'minProperties', 'maxProperties', 'format'} & obj.keys()
            if obj.get('format') in ('uri', 'uri-reference'):
                conjuncts.discard('format')
            if conjuncts:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00243__SCALAR_CONST_WITH_ADDITIONAL_CONSTRAINTS_NEEDS_CANONICAL_INTERSECTION_AT, str(path), str(', '.join(sorted(conjuncts)))))
            value = obj['const']
            if isinstance(value, (Mapping, list)):
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00244__STRUCTURED_JSON_SCHEMA_CONST_NEEDS_A_STRUCTURED_VALUE_CONSTRAINT, str(path)))
            if '$ref' in obj or 'allOf' in obj:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00245__COMBINED_CONST_REFERENCE_COMPOSITION_CONSTRAINTS_NEED_CANONICAL_INTERSECTION_AT, str(path)))
            actual = self._infer_scalar(value)
            base = SCALAR_TYPES[t] if t in SCALAR_TYPES else actual
            if base is not actual and not (base is ResolutionTerminalTypeNodeKind.NUMBER and
                                           actual is ResolutionTerminalTypeNodeKind.INTEGER):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00246__JSON_SCHEMA_CONST_CONFLICTS_WITH_DECLARED_TYPE_AT, str(path)))
            if 'enum' in obj:
                members = obj['enum']
                if not isinstance(members, list) or not any(
                    (isinstance(member, (int, float)) and not isinstance(member, bool) and
                     isinstance(value, (int, float)) and not isinstance(value, bool) and
                     member == value) or
                    (type(member) is type(value) and member == value)
                    for member in members):
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00294__JSON_SCHEMA_CONST_IS_NOT_ALLOWED_BY_ENUM_AT, str(path)))
            # A numeric `type:number` and an integer literal still constrain
            # precisely one integer. Preserve that exact type for emission.
            if base is ResolutionTerminalTypeNodeKind.NUMBER and actual is ResolutionTerminalTypeNodeKind.INTEGER:
                base = ResolutionTerminalTypeNodeKind.INTEGER
            if base is ResolutionTerminalTypeNodeKind.STRING and obj.get("format") in ("uri", "uri-reference"):
                base = ResolutionTerminalTypeNodeKind.URI
            self._assert_literal_facets(obj, base, value, path)
            if base is ResolutionTerminalTypeNodeKind.NULL:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00247__NULL_CONST_NEEDS_A_NULLABLE_LITERAL_REPRESENTATION_AT, str(path)))
            if base is ResolutionTerminalTypeNodeKind.NUMBER:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00248__NON_INTEGER_NUMERIC_CONST_NEEDS_EXACT_DECIMAL_ENUM_EMISSION, str(path)))
            wire = (str(value).lower() if isinstance(value, bool) else str(value))
            return EnumNode(base, (EnumValue(wire),))
        if isinstance(obj.get('items'), bool):
            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00201__BOOLEAN_ITEMS_CONSTRAINTS_ARE_NOT_YET_CANONICALIZED_AT, str(path)))
        if 'enum' in obj:
            if 'format' in obj and obj.get('format') not in ('uri', 'uri-reference'):
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00249__ENUM_FORMAT_ASSERTIONS_REQUIRE_FORMAT_AWARE_VALIDATION_AT, str(path)))
            items = obj['enum']
            if not isinstance(items, list) or not items:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00250__EMPTY_OR_INVALID_ENUM_AT, str(path)))
            if t in ('object', 'array'):
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00251__STRUCTURED_ENUM_VALUES_CANNOT_BE_CANONICALIZED_AT, str(path)))
            items = [item for item in items if item is not None]
            if not items:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00252__NULL_ONLY_ENUM_HAS_NO_NON_NULL_STORAGE_TYPE, str(path)))
            base = SCALAR_TYPES[t] if t in SCALAR_TYPES else self._infer_scalar(items[0])
            for item in items:
                actual = self._infer_scalar(item)
                if actual is not base and not (base is ResolutionTerminalTypeNodeKind.NUMBER and actual is ResolutionTerminalTypeNodeKind.INTEGER):
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00295__MIXED_OR_INCOMPATIBLE_ENUM_RESOLUTION_TERMINAL_TYPE_NODE_KINDS_AT_VERSUS, f'{path}', f'{base.value}', f'{actual.value}'))
                self._assert_literal_facets(obj, ResolutionTerminalTypeNodeKind.URI if base is ResolutionTerminalTypeNodeKind.STRING and obj.get("format") in ("uri", "uri-reference") else base, item, path)
            if base is ResolutionTerminalTypeNodeKind.STRING and obj.get("format") in ("uri", "uri-reference"):
                base = ResolutionTerminalTypeNodeKind.URI
            annotations = [branch for branch in obj.get('oneOf', []) if isinstance(branch, dict) and 'const' in branch]
            def enum_value(aItem):
                annotation = next((branch for branch in annotations if type(branch['const']) is type(aItem) and branch['const'] == aItem), {})
                return EnumValue(str(aItem).lower() if isinstance(aItem, bool) else str(aItem),
                                 '', annotation.get('description', ''))
            return EnumNode(base, tuple(enum_value(item) for item in items))
        if (t == 'object' or 'properties' in obj or 'additionalProperties' in obj
                or (t is None and any(isinstance(part, Mapping) and 'x-algites-defscodegen-embedded-with-semantic-field-name' in part
                                     for part in obj.get('allOf', ())))):
            if 'patternProperties' in obj:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00253__PATTERNPROPERTIES_IS_INTENTIONALLY_DEFERRED))
            members = []
            properties = obj.get('properties', {})
            if not isinstance(properties, Mapping):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00254__EXPECTED_OBJECT_PROPERTIES_MAPPING_AT, str(path)))
            required = obj.get('required', [])
            if (not isinstance(required, list) or any(not isinstance(name, str) for name in required)
                    or len(set(required)) != len(required)):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00255__EXPECTED_UNIQUE_STRING_REQUIRED_PROPERTY_NAMES_AT, str(path)))
            if set(required) - set(properties):
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00256__REQUIRED_PROPERTIES_WITHOUT_DEFINITIONS_CANNOT_BE_REPRESENTED_AT, str(path)))
            # These are instance-document metadata, not DataObject fields.
            # The names come exclusively from the selected naming convention.
            reserved = {value for role, value in self.naming.schema_metadata.items()
                        if role in ('data_source_schema_url',
                                    'data_source_schema_identifier',
                                    'data_source_schema_version') and value}
            for name, child in properties.items():
                if name in reserved:
                    continue
                pointer = path + '/properties/' + _pointer(str(name))
                node = self._json_node(child, owner, pointer, kind, resource)
                if isinstance(node, CollectionNode) and node.key_definitions:
                    # An explicitly keyed JSON object is a logical COLLECTION member
                    # with its own synthetic key/value item; no Map<String,V>
                    # accessor is permitted for this representation.
                    node = replace(node, name=str(name),
                        key_definitions=tuple(replace(key, selector=str(name))
                                              for key in node.key_definitions))
                if isinstance(node, (ElementList, EnumNode)) and obj.get('x-algites-defscodegen-choice') is not True:
                    # Only inline enums use the enum-specific naming role;
                    # anonymous objects still use synthetic_property_type.
                    role = self._anonymous_type_role(node, False)
                    node = self._synthetic(owner, str(name), pointer,
                        role, node, kind, resource,
                        explicit_name=_json_synthetic_name(child, _SYNTHETIC_TYPE_NAME, None, pointer))
                    node = replace(node, inherit_nongenerated_business_parent_interface=_json_business_parent(child))
                default_kind, lexical = '', ''
                if isinstance(child, Mapping) and 'default' in child:
                    literal = child['default']
                    if isinstance(literal, bool):
                        lexical = str(literal).lower()
                    elif literal is None:
                        lexical = 'null'
                    elif isinstance(literal, (str, int, float)):
                        lexical = str(literal)
                    elif (isinstance(literal, list) and isinstance(node, (CollectionNode, TypeNode))
                          and (child.get('type') == 'array' or '$ref' in child)
                          and all(type(item) in (str, int, float, bool) for item in literal)):
                        # DefaultValue is lexical in the canonical contract. For a COLLECTION
                        # store an unambiguous JSON array of individual lexical values.
                        lexical = json.dumps([str(item).lower() if isinstance(item, bool) else str(item)
                                              for item in literal], ensure_ascii=False, separators=(',', ':'))
                    else:
                        raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00350__STRUCTURED_JSON_YAML_DEFAULTS_REQUIRE_TYPED_CANONICAL_METADATA_AT, str(pointer)))
                    default_kind = 'DECLARATION_ONLY'
                members.append(Element(str(name), node,
                    source_bindings=self._binding(kind, resource, pointer, 'properties'),
                    min_item_count=int(name in required), max_item_count=1,
                    description=str(child.get('description') or '') if isinstance(child, Mapping) else '',
                    default_kind=default_kind, default_value=lexical,
                    is_null_allowed=self._null_state(child, resource) is not False))
            additional = obj.get('additionalProperties')
            # JSON Schema accepts arbitrary JSON values for true or {}.
            # No public Object/Any (including Map<String,Object>) is allowed.
            unrestricted = (additional is True or
                isinstance(additional, Mapping) and not
                (set(additional) - {'title', 'description', 'examples', 'default', '$comment', _SYNTHETIC_FIELD_NAME, _SYNTHETIC_TYPE_NAME}))
            if unrestricted:
                if AInDiagnosticSeverity.WARNING.is_log_enabled():
                    warnings.warn(
                        _catalog_text(AIsDefsCodegenDiagnosticIds.Warning.W00007__WARNING_DEFS_UNTYPED_ADDITIONAL_PROPERTIES_AT_ADDITIONALPROPERTIES_UNCONSTRAINED_ADDITIONALPROPERTIES, str(resource), str(path)), UserWarning, stacklevel=2)
            if isinstance(additional, Mapping) and not unrestricted:
                pointer = path + '/additionalProperties'
                value = self._json_node(additional, owner, pointer, kind, resource)
                if isinstance(value, ResolutionTerminalTypeNode) and value.resolution_terminal_type_node_kind is ResolutionTerminalTypeNodeKind.UNKNOWN:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00395__UNKNOWN_TYPE_CANNOT_BE_EMITTED_AS_A_PUBLIC, f'{resource}{pointer}', 'Java/Python'))
                if value is not None:
                    if isinstance(value, (ElementList, EnumNode)):
                        value = self._synthetic(owner, 'additionalProperties', pointer,
                            'synthetic_map_value_type', value, kind, resource,
                            explicit_name=_json_synthetic_name(additional, _SYNTHETIC_TYPE_NAME, None, pointer))
                        value = replace(value, inherit_nongenerated_business_parent_interface=_json_business_parent(additional))
                    key = ResolutionTerminalTypeNode(ResolutionTerminalTypeNodeKind.STRING)
                    # Integrated property maps remain typed direct ELEMENTLIST children.
                    members.append(MapNode(_json_synthetic_name(additional, _SYNTHETIC_FIELD_NAME, 'additionalProperties', pointer),
                        MapKind.INTEGRATED_PROPERTY_MAP, key, value,
                        self._binding(kind, resource, pointer, 'additionalProperties')))
            low = self._bound(obj, 'minProperties', path) if 'minProperties' in obj else -1
            high = self._bound(obj, 'maxProperties', path) if 'maxProperties' in obj else -1
            if high >= 0 and low > high:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00257__MINPROPERTIES_EXCEEDS_MAXPROPERTIES_AT, str(path)))
            names = {member.name for member in members}
            for i, branch in enumerate(obj.get('allOf', ())):
                if isinstance(branch, Mapping) and 'x-algites-defscodegen-embedded-with-semantic-field-name' in branch:
                    field = self._json_embedded_reference(branch, owner, f'{path}/allOf/{i}', kind, resource)
                    if field.name in names:
                        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00747__INVALID_EMBEDDED_REFERENCE, path))
                    names.add(field.name)
                    members.append(field)
            explicit_choice = obj.get('x-algites-defscodegen-choice', None)
            if isinstance(explicit_choice, Mapping):
                members = self._json_embedded_choices(explicit_choice, members, properties, required,
                                                      t, owner, path, kind, resource, obj.get('oneOf', ()))
            elif 'x-algites-defscodegen-choice' in obj:
                if (explicit_choice is not True or t != 'object'
                        or len(properties) < 2 or required
                        or low != 1 or high != 1
                        or obj.get('additionalProperties') is not False):
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00314__INVALID_X_ALGITES_DEFSCODEGEN_CHOICE_AT_REQUIRES_AN_OBJECT, str(path)))
                # The explicit marker is the *only* JSON/YAML source of CHOICE.
                # Wrap named variant types in generated records so every branch
                # has its own stable declaration and can carry a typed value.
                selected = []
                for i, item in enumerate(members):
                    pointer = path + '/properties/' + _pointer(item.name)
                    # A *declared*, named $defs choice matches XSD's named
                    # complexType/choice: even scalar branches have an explicit
                    # selected-field wrapper. Keep the established inline choice
                    # behavior (records for scalar/inline object alternatives).
                    # Neither wrapper introduces a JSON/YAML wire level.
                    named_choice = (path.startswith('#/$defs/') and path.count('/') == 2 or path.endswith('/items'))
                    structure = item.structure
                    if (named_choice or item.is_null_allowed or
                            isinstance(structure, TypeNode) and
                            structure.resolution_state is Resolution.REFERENCE):
                        structure = ElementList(Composition.SEQUENCE,
                            (replace(item, min_item_count=1),))
                    variant = self._synthetic(owner, item.name, pointer,
                        'synthetic_choice_variant_type', structure, kind, resource, i,
                        _json_synthetic_name(properties[item.name], _SYNTHETIC_TYPE_NAME, None, pointer))
                    selected.append(replace(item, structure=variant))
                members = selected
            return ElementList(Composition.CHOICE if explicit_choice is True else Composition.SEQUENCE,
                               tuple(members), min_properties=low, max_properties=high)
        if 'x-algites-defscodegen-choice' in obj:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00202__INVALID_X_ALGITES_DEFSCODEGEN_CHOICE_AT_CHOICE_MUST_BE, str(path)))
        if t == 'array' or 'items' in obj or 'prefixItems' in obj:
            unique = obj.get('uniqueItems', False)
            if type(unique) is not bool:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00258__UNIQUEITEMS_MUST_BE_BOOLEAN_AT, str(path)))
            minimum = obj.get('minItems', 0)
            maximum = obj.get('maxItems', -1)
            if 'maxItems' in obj and maximum == -1:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00259__MAXITEMS_REQUIRES_A_NONNEGATIVE_INTEGER_AT, str(path)))
            if (type(minimum) is not int or type(maximum) is not int
                    or minimum < 0 or maximum < -1 or (maximum != -1 and maximum < minimum)):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00260__INVALID_MINITEMS_MAXITEMS_BOUNDS_AT, str(path)))
            if 'prefixItems' in obj and ('minItems' in obj or 'maxItems' in obj or unique):
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00261__TUPLE_MINITEMS_MAXITEMS_CONSTRAINTS_REQUIRE_A_TUPLE_LENGTH_MODEL, str(path)))
            items = []
            for i, child in enumerate(obj.get('prefixItems', ())):
                pointer = f'{path}/prefixItems/{i}'
                node = self._json_node(child, owner, pointer, kind, resource)
                synthetic = self._synthetic(owner, 'item', pointer,
                    'synthetic_positional_item_type', node, kind, resource, i,
                    _json_synthetic_name(child, _SYNTHETIC_TYPE_NAME, None, pointer))
                synthetic = replace(synthetic, inherit_nongenerated_business_parent_interface=_json_business_parent(child))
                getter = self.naming.method_name('positional_item_synthetic_getter',
                    position=AIcdSingleNameComponentValue(str(self.naming.positional_number(i))))
                items.append(Element(_json_synthetic_name(child, _SYNTHETIC_FIELD_NAME, getter, pointer), synthetic,
                    source_bindings=self._binding(kind, resource, pointer, 'prefixItems')))
            if isinstance(obj.get('items'), Mapping):
                pointer = path + '/items'
                member = path.rsplit('/', 1)[-1].replace('~1', '/').replace('~0', '~') if path != '#' else owner
                explicit_choice = obj['items'].get('x-algites-defscodegen-choice') is True
                explicit_type = _json_synthetic_name(obj['items'], _SYNTHETIC_TYPE_NAME, None, pointer)
                item_type_name = member if explicit_type is None else explicit_type
                items_name = _json_synthetic_name(obj['items'], _SYNTHETIC_FIELD_NAME, 'items', pointer)
                node = self._json_node(obj['items'], item_type_name if explicit_choice else owner, pointer, kind, resource)
                if explicit_choice:
                    if unique:
                        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00315__REPEATED_CHOICE_IS_AN_ORDERED_LIST_AT, str(path)))
                    node = TypeNode(resource + pointer + '#embedded_group', item_type_name, Origin.NATIVE_DECLARATION,
                        (owner, 'embedded_group', item_type_name), (),
                        replace(node, min_properties=-1, max_properties=-1), Resolution.RESOLVED,
                        self._binding(kind, resource, pointer, 'embedded_group'),
                        schema_version=self._schema_version(resource))
                elif isinstance(node, (ElementList, EnumNode)):
                    node = self._synthetic(owner, member, pointer,
                        self._anonymous_type_role(node, True), node, kind, resource, explicit_name=explicit_type)
                    node = replace(node, inherit_nongenerated_business_parent_interface=_json_business_parent(obj['items']))
                rest = CollectionNode(items_name, node, minimum, maximum, unique_items=unique)
                if not items:
                    return rest
                items.append(Element(items_name, rest, min_item_count=int(minimum > 0), max_item_count=1,
                                     source_bindings=self._binding(kind, resource, pointer, 'items')))
            if not items:
                # In Draft 2020-12 an unconstrained array still allows items.
                return CollectionNode('items', ResolutionTerminalTypeNode(ResolutionTerminalTypeNodeKind.UNKNOWN), minimum, maximum, unique_items=unique)
            if 'items' not in obj:
                # Prefix items do not close the tuple; additional items are allowed.
                items.append(Element('items', CollectionNode('items', ResolutionTerminalTypeNode(ResolutionTerminalTypeNodeKind.UNKNOWN)),
                                     min_item_count=0, max_item_count=1))
            return ElementList(Composition.SEQUENCE, tuple(items))
        if 'required' in obj:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00203__REQUIRED_IS_VALID_ONLY_FOR_OBJECT_SCHEMAS_AT, str(path)))
        if {'minItems', 'maxItems', 'uniqueItems'}.intersection(obj):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00204__ARRAY_CONSTRAINTS_REQUIRE_AN_ARRAY_SCHEMA_AT, str(path)))
        if {'minProperties', 'maxProperties'}.intersection(obj):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00205__OBJECT_CONSTRAINTS_REQUIRE_AN_OBJECT_SCHEMA_AT, str(path)))
        # An object inheritance-only definition must still be an object
        # contract (e.g. a named EmbeddedContent anchor). Resolve only known
        # local object declarations; do not guess the kind of external scalars.
        if t is None and obj.get('allOf'):
            root = self._json_documents.get(resource, {})
            def object_reference(ref, active=frozenset()):
                if not isinstance(ref, str) or not ref.startswith('#/$defs/') or ref in active:
                    return False
                name = ref[len('#/$defs/'):].replace('~1','/').replace('~0','~')
                target = root.get('$defs', {}).get(name, {})
                if not isinstance(target, Mapping):
                    return False
                return target.get('type') == 'object' or 'properties' in target or any(
                    object_reference(part.get('$ref'), active | {ref})
                    for part in target.get('allOf', ()) if isinstance(part, Mapping))
            if all(isinstance(part, Mapping) and '$ref' in part for part in obj['allOf']) and any(
                    object_reference(part['$ref']) for part in obj['allOf']):
                return ElementList(Composition.SEQUENCE, ())
        resolution_terminal_type_node_kind = ResolutionTerminalTypeNodeKind.URI if t == "string" and obj.get("format") in ("uri", "uri-reference") else SCALAR_TYPES.get(t, ResolutionTerminalTypeNodeKind.UNKNOWN)
        return ResolutionTerminalTypeNode(resolution_terminal_type_node_kind, str(obj.get('format') or ''),
                      **self._scalar_facets(obj, resolution_terminal_type_node_kind, path))

    @staticmethod
    def _bound(obj, key, path):
        """Read a JSON Schema nonnegative integer facet without converting booleans."""
        value = obj.get(key, -1)
        if type(value) is not int or value < 0:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00206__REQUIRES_A_NONNEGATIVE_INTEGER_AT, f'{key}', f'{path}'))
        return value

    @classmethod
    def _scalar_facets(cls, obj, resolution_terminal_type_node_kind, path, *, xml_lexical=False):
        """Preserve supported string and number restrictions in canonical ResolutionTerminalTypeNode."""
        from decimal import Decimal, InvalidOperation
        string_keys = {'minLength', 'maxLength', 'pattern'}
        numeric_keys = {'minimum', 'maximum', 'exclusiveMinimum',
                        'exclusiveMaximum', 'multipleOf'}
        if string_keys.intersection(obj) and resolution_terminal_type_node_kind not in (ResolutionTerminalTypeNodeKind.STRING, ResolutionTerminalTypeNodeKind.URI):
            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00207__STRING_CONSTRAINTS_REQUIRE_A_STRING_SCHEMA_AT, str(path)))
        if numeric_keys.intersection(obj) and resolution_terminal_type_node_kind not in (ResolutionTerminalTypeNodeKind.INTEGER, ResolutionTerminalTypeNodeKind.NUMBER):
            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00208__NUMERIC_CONSTRAINTS_REQUIRE_A_NUMERIC_SCHEMA_AT, str(path)))
        lower = cls._bound(obj, 'minLength', path) if 'minLength' in obj else -1
        upper = cls._bound(obj, 'maxLength', path) if 'maxLength' in obj else -1
        if upper >= 0 and lower > upper:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00209__MINLENGTH_EXCEEDS_MAXLENGTH_AT, str(path)))
        pattern = obj.get('pattern', '')
        if not isinstance(pattern, str):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00210__PATTERN_MUST_BE_A_STRING_AT, str(path)))
        try:
            import re
            if pattern: re.compile(pattern)
        except re.error as e:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00262__INVALID_PATTERN_AT, str(path))) from e
        result = dict(min_length=lower, max_length=upper, pattern=pattern,
                      minimum='', maximum='', exclusive_minimum=False,
                      exclusive_maximum=False, multiple_of='')
        for key, target in (('minimum', 'minimum'), ('maximum', 'maximum'),
                            ('multipleOf', 'multiple_of')):
            if key in obj:
                raw = obj[key]
                if isinstance(raw, bool) or not isinstance(raw, (int, float)) and not (xml_lexical and isinstance(raw, str)):
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00296__MUST_BE_NUMERIC_AT, str(key), str(path)))
                try:
                    number = Decimal(str(raw))
                except InvalidOperation as e:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00291__INVALID_AT, str(key), str(path))) from e
                if not number.is_finite() or (key == 'multipleOf' and number <= 0):
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00291__INVALID_AT, str(key), str(path)))
                result[target] = str(raw)
        for key, base, flag in (('exclusiveMinimum', 'minimum', 'exclusive_minimum'),
                                ('exclusiveMaximum', 'maximum', 'exclusive_maximum')):
            if key in obj:
                raw = obj[key]
                if isinstance(raw, bool):
                    # Draft-04 boolean exclusivity modifies `minimum` / `maximum`.
                    if raw and not result[base]:
                        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00316__NEEDS_AT, str(key), str(base), str(path)))
                    result[flag] = raw
                elif isinstance(raw, (int, float)) or xml_lexical and isinstance(raw, str):
                    try:
                        exclusive = Decimal(str(raw))
                    except InvalidOperation as error:
                        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00291__INVALID_AT, str(key), str(path))) from error
                    if not exclusive.is_finite():
                        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00291__INVALID_AT, str(key), str(path)))
                    inclusive = Decimal(result[base]) if result[base] else None
                    tighter = (inclusive is None or exclusive >= inclusive) if base == 'minimum' else (inclusive is None or exclusive <= inclusive)
                    if tighter:
                        result[base] = str(raw)
                        result[flag] = True
                else:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00317__MUST_BE_NUMERIC_OR_BOOLEAN_AT, str(key), str(path)))
        if result['minimum'] and result['maximum']:
            minimum = Decimal(result['minimum'])
            maximum = Decimal(result['maximum'])
            if minimum > maximum or (minimum == maximum and
                    (result['exclusive_minimum'] or result['exclusive_maximum'])):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00263__UNSATISFIABLE_NUMERIC_BOUNDS_AT, str(path)))
        return result

    @staticmethod
    def _intersect_scalar_facets(parent, child, path):
        """Conjoin facet restrictions of a named XSD simpleType chain.

        A derived restriction cannot weaken its base. The canonical field
        annotation stores the effective intersection, not only the last hop.
        Independent regular expressions need a model with multiple patterns;
        reject those instead of accidentally dropping either constraint.

        Raises:
            ValueError: The combined limits are contradictory.
            NotImplementedError: Different nonempty patterns require a compound constraint.
        """
        from decimal import Decimal
        if parent.resolution_terminal_type_node_kind != child.resolution_terminal_type_node_kind:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00211__XSD_SIMPLETYPE_RESOLUTION_TERMINAL_TYPE_NODE_KIND_MISMATCH_AT, str(path)))
        if parent.pattern and child.pattern and parent.pattern != child.pattern:
            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00212__MULTIPLE_INHERITED_XSD_PATTERNS_REQUIRE_CONJUNCTIVE_PATTERN_ANNOTATIONS_AT, str(path)))
        low = max(parent.min_length, child.min_length)
        highs = [v for v in (parent.max_length, child.max_length) if v >= 0]
        high = min(highs) if highs else -1
        if high >= 0 and low > high:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00213__UNSATISFIABLE_INHERITED_XSD_LENGTH_BOUNDS_AT, str(path)))
        def tighter_lower():
            if not parent.minimum:
                return child.minimum, child.exclusive_minimum
            if not child.minimum:
                return parent.minimum, parent.exclusive_minimum
            a, b = Decimal(parent.minimum), Decimal(child.minimum)
            if a > b:
                return parent.minimum, parent.exclusive_minimum
            if a < b:
                return child.minimum, child.exclusive_minimum
            return parent.minimum, parent.exclusive_minimum or child.exclusive_minimum
        def tighter_upper():
            if not parent.maximum:
                return child.maximum, child.exclusive_maximum
            if not child.maximum:
                return parent.maximum, parent.exclusive_maximum
            a, b = Decimal(parent.maximum), Decimal(child.maximum)
            if a < b:
                return parent.maximum, parent.exclusive_maximum
            if a > b:
                return child.maximum, child.exclusive_maximum
            return parent.maximum, parent.exclusive_maximum or child.exclusive_maximum
        minimum, lower_exclusive = tighter_lower()
        maximum, upper_exclusive = tighter_upper()
        if minimum and maximum:
            lower_value, upper_value = Decimal(minimum), Decimal(maximum)
            if lower_value > upper_value or lower_value == upper_value and (lower_exclusive or upper_exclusive):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00264__UNSATISFIABLE_INHERITED_XSD_NUMERIC_BOUNDS_AT, str(path)))
        multiple = parent.multiple_of or child.multiple_of
        if parent.multiple_of and child.multiple_of:
            # A conjunction of divisibility constraints is itself a multipleOf
            # restriction. Normalize exact finite decimals before taking the LCM.
            from math import gcd
            a, b = Decimal(parent.multiple_of), Decimal(child.multiple_of)
            # Decimal arithmetic and normalize() use the current context
            # precision (normally 28 digits). Derive an exact integer for each
            # terminating decimal, and render the result from integer digits.
            # This matches Java BigDecimal/BigInteger even above 28 digits.
            scale_digits = max(0, -a.as_tuple().exponent, -b.as_tuple().exponent)
            def scaled_integer(value):
                parts = value.as_tuple()
                coefficient = int(''.join(map(str, parts.digits)))
                return coefficient * 10 ** (parts.exponent + scale_digits)
            ai, bi = scaled_integer(a), scaled_integer(b)
            digits = str(abs(ai // gcd(ai, bi) * bi))
            if scale_digits:
                digits = digits.zfill(scale_digits + 1)
                digits = (digits[:-scale_digits] + '.' + digits[-scale_digits:]).rstrip('0').rstrip('.')
            multiple = digits
        return ResolutionTerminalTypeNode(child.resolution_terminal_type_node_kind, parent.format or child.format,
                      min_length=low, max_length=high,
                      pattern=child.pattern or parent.pattern,
                      minimum=minimum, maximum=maximum,
                      exclusive_minimum=lower_exclusive,
                      exclusive_maximum=upper_exclusive,
                      multiple_of=multiple)

    @classmethod
    def _assert_literal_facets(cls, facets, resolution_terminal_type_node_kind, literal, path, *, xml_lexical=False):
        """Allow enum/const intersections only when every literal satisfies them.

        A finite enum already implies a scalar restriction satisfied by all
        members. This is the only lossless way to project the intersection
        without extending the generated canonical ENUM contract.

        Raises:
            ValueError: An enum member violates a declared restriction.
            NotImplementedError: A facet has incompatible scalar semantics.
        """
        from decimal import Decimal, InvalidOperation
        bounds = cls._scalar_facets(facets, resolution_terminal_type_node_kind, path,
                                     xml_lexical=xml_lexical)
        if resolution_terminal_type_node_kind in (ResolutionTerminalTypeNodeKind.STRING, ResolutionTerminalTypeNodeKind.URI):
            text = str(literal)
            if resolution_terminal_type_node_kind is ResolutionTerminalTypeNodeKind.URI:
                from eu.algites.lib.common.techbase.scalar.aic_uri import AIcUri
                locUri = AIcUri(text)
                if facets.get("format") == "uri" and not locUri.isAbsolute():
                    raise ValueError(f"Expected absolute URI at {path}")
            if (bounds['min_length'] >= 0 and len(text) < bounds['min_length'] or
                    bounds['max_length'] >= 0 and len(text) > bounds['max_length']):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00265__ENUM_CONST_LITERAL_VIOLATES_LENGTH_CONSTRAINT_AT, str(path)))
            if bounds['pattern']:
                import re
                matcher = re.fullmatch if xml_lexical else re.search
                if matcher(bounds['pattern'], text) is None:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00297__ENUM_CONST_LITERAL_VIOLATES_PATTERN_AT, str(path)))
        elif resolution_terminal_type_node_kind in (ResolutionTerminalTypeNodeKind.INTEGER, ResolutionTerminalTypeNodeKind.NUMBER):
            try:
                number = Decimal(str(literal))
            except InvalidOperation as error:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00318__INVALID_NUMERIC_ENUM_CONST_LITERAL_AT, str(path))) from error
            if not number.is_finite():
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00298__NONFINITE_NUMERIC_ENUM_CONST_LITERAL_AT, str(path)))
            if bounds['minimum']:
                minimum = Decimal(bounds['minimum'])
                if number < minimum or (number == minimum and bounds['exclusive_minimum']):
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00319__ENUM_CONST_LITERAL_VIOLATES_MINIMUM_AT, str(path)))
            if bounds['maximum']:
                maximum = Decimal(bounds['maximum'])
                if number > maximum or (number == maximum and bounds['exclusive_maximum']):
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00320__ENUM_CONST_LITERAL_VIOLATES_MAXIMUM_AT, str(path)))
            if bounds['multiple_of'] and number % Decimal(bounds['multiple_of']) != 0:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00299__ENUM_CONST_LITERAL_VIOLATES_MULTIPLEOF_AT, str(path)))

    @staticmethod
    def _infer_scalar(value):
        if isinstance(value, bool):
            return ResolutionTerminalTypeNodeKind.BOOLEAN
        if isinstance(value, int):
            return ResolutionTerminalTypeNodeKind.INTEGER
        if isinstance(value, (float,)):
            return ResolutionTerminalTypeNodeKind.NUMBER
        if value is None:
            return ResolutionTerminalTypeNodeKind.NULL
        return ResolutionTerminalTypeNodeKind.STRING

    @staticmethod
    def _parse_xsd_scopes(text: str | bytes):
        """Read one XSD preserving the namespace context of each declaration."""
        xml = text.encode('utf-8') if isinstance(text, str) else text
        parser = ET.iterparse(BytesIO(xml), events=('start-ns', 'start', 'end'))
        scopes = {}
        stack = []
        pending = {}
        for event, value in parser:
            if event == 'start-ns':
                prefix, uri = value
                pending[prefix or ''] = uri
            elif event == 'start':
                scope = dict(stack[-1]) if stack else {}
                scope.update(pending)
                pending.clear()
                stack.append(scope)
                scopes[id(value)] = scope
            else:
                stack.pop()
        return parser.root, scopes

    def load_xsd(self, text: str | bytes, resource: str, *, schema_identity: SchemaIdentityKey | None = None):
        """Read named XSD types while retaining sequence/all/choice and list semantics.

        XML→MAP and keyref interpretation are intentionally not performed.
        Local xs:key/xs:unique rules bind to the containing element occurrence
        and select a direct repeated member of its referenced or inline TYPE.
        Global and local element keys use the same indexed-list projection;
        unsupported XPath expressions fail closed.
        """
        # Use the same scoped namespace parser for local and imported XSDs.
        schema, scopes = self._parse_xsd_scopes(text)
        if schema.tag != XS + 'schema':
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00214__EXPECTED_AN_XS_SCHEMA))
        # Global ELEMENT declarations and reusable named TYPE declarations
        # belong to distinct XML Schema symbol spaces. Both are loaded.
        if any(node.tag in (XS + 'keyref', XS + 'identityConstraint') for node in schema.iter()):
            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00215__XSD_KEYREF_IDENTITYCONSTRAINT_NEEDS_A_DEDICATED_RESOLVER))
        for child in schema:
            if child.tag in (XS + 'include', XS + 'redefine', XS + 'override'):
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00266__XSD_INCLUDE_REDEFINE_OVERRIDE_REQUIRES_EXPLICIT_COMPOSITION_SUPPORT))
            if child.tag == XS + 'import' and not (child.get('schemaLocation') or child.get('namespace')):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00267__XSD_IMPORT_REQUIRES_A_SCHEMALOCATION_FOR_DETERMINISTIC_RESOLUTION))
        if schema.get('elementFormDefault', 'unqualified') not in ('qualified', 'unqualified') or schema.get('attributeFormDefault', 'unqualified') not in ('qualified', 'unqualified'):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00216__INVALID_XSD_ELEMENT_ATTRIBUTE_FORM_DEFAULT))
        self._source_identities[resource] = schema_identity
        self._xml_element_form = schema.get('elementFormDefault', 'unqualified')
        self._xml_attribute_form = schema.get('attributeFormDefault', 'unqualified')
        named = [child for child in schema if child.tag in (XS + 'complexType', XS + 'simpleType')
                 and child.get('name')]
        declared = {child.get('name') for child in named}
        namespace = schema.get('targetNamespace', '')
        self._source_schema_ids[resource] = namespace or None
        # Named scalar restrictions do not describe DataObject interfaces.
        # Inline their resolved scalar metadata at each consuming field, where
        # the field-specific string/numeric annotations can be generated.
        # Named enumeration types remain nominal and are emitted as ENUMs.
        self._xml_simple_types = {
            ('{' + namespace + '}' + child.get('name') if namespace else child.get('name')): child
            for child in named if child.tag == XS + 'simpleType'
        }
        self._xml_resolving_simple_types = set()
        # Local xs:key/xs:unique belong to the element occurrence, not the
        # reusable named complexType. Imported declarations are inspected only
        # for selector validation and are never copied into the output model.
        # Global xs:group declarations are a separate XSD symbol space. A
        # named group may provide a reusable semantic TYPE or name an outer
        # repeated-group list; neither introduces an XML wrapper element.
        self._xml_groups = {
            ('{' + namespace + '}' + child.get('name') if namespace else child.get('name')): child
            for child in schema if child.tag == XS + 'group' and child.get('name')
        }
        self._xml_resolving_groups = set()
        self._xml_complex_types = {
            ('{' + namespace + '}' + child.get('name') if namespace else child.get('name')): child
            for child in named if child.tag == XS + 'complexType'
        }
        group_types = [child for child in schema if child.tag == XS + 'group'
                       and child.get('name') and self._xml_list_group(child) is None]
        # A named group is a semantic TYPE only when it describes one item.
        # A list wrapper such as CoordinatesGroupList names a field instead.
        overlap = set(declared) & {group.get('name') for group in group_types}
        if overlap:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00217__XSD_NAMED_GROUP_TYPE_IDENTITY_CONFLICT, str(', '.join(sorted(overlap)))))
        declared.update(group.get('name') for group in group_types)
        named.extend(group_types)
        self._xml_element_ids = {
            'xml:element:' + (('{' + namespace + '}') if namespace else '') + child.get('name')
            for child in schema if child.tag == XS + 'element' and child.get('name')
        }
        for child in schema:
            if child.tag == XS + 'element' and child.get('name'):
                self._xsd_nullable['xml:element:' + (('{' + namespace + '}') if namespace else '') + child.get('name')] = self._nillable(child)
        result = []
        for child in named:
            name = child.get('name')
            self._xml_wildcard_comments = []
            node = self._xml_node(child, name, '/schema/' + name, resource,
                                  declared, namespace, scopes)
            if child.tag == XS + 'simpleType' and isinstance(node, ResolutionTerminalTypeNode):
                if _xml_business_parent(child):
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00300__BUSINESS_PARENT_REQUIRES_A_NOMINAL_DATAOBJECT_INTERFACE, str(name)))
                # A simple scalar alias cannot be emitted as a DO interface;
                # its restrictions are preserved on all consuming fields.
                continue
            identity = ('{' + namespace + '}' + name) if namespace else name
            inherited_list = []
            for group in child.findall(XS + 'complexContent'):
                for derivation in group:
                    if derivation.tag not in (XS + 'extension', XS + 'restriction') or not derivation.get('base'):
                        continue
                    source, target = self._xml_type_reference(
                        derivation, derivation.get('base'), declared, namespace, scopes)
                    if source == 'declared':
                        inherited_list.append(target)
                    elif target not in ('anyType', 'anySimpleType'):
                        raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00338__XSD_BUILT_IN_EXTENSION_BASE_IS_UNSUPPORTED, str(target)))
            inherited = tuple(inherited_list)
            result.append(TypeNode(identity, name, Origin.NATIVE_DECLARATION, (name,), inherited,
                node, Resolution.RESOLVED,
                self._binding(SourceKind.XMLDEFS, resource, '/schema/' + name, child.tag[len(XS):],
                              ('xml:' + ('group' if child.tag == XS + 'group' else 'type') + ':' + identity,)),
                schema_version=self._schema_version(resource),
                description='\n'.join(filter(None, (
                    self._xsd_description(child), *self._xml_wildcard_comments))),
                inherit_nongenerated_business_parent_interface=_xml_business_parent(child)))
        # A global XML ELEMENT is a first-class DataObject declaration, not
        # merely a QName assigned to the named TYPE it happens to reference.
        # Reuse the same _xml_node() and xs:key logic as for local elements.
        # ResolutionTerminalTypeNode-only global elements have no object contract to expose.
        global_elements = [child for child in schema if child.tag == XS + 'element']
        global_names = set()
        for global_element in global_elements:
            name = global_element.get('name')
            if not name:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00268__GLOBAL_XS_ELEMENT_REQUIRES_A_NAME_AT, str(resource)))
            if name in global_names:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00269__DUPLICATE_GLOBAL_XS_ELEMENT_AT, str(name), str(resource)))
            global_names.add(name)
            pointer = '/schema/element/' + name
            self._xml_wildcard_comments = []
            occurrence = self._xml_node(global_element, name, pointer,
                                         resource, declared, namespace, scopes)
            if not isinstance(occurrence, Element):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00270__GLOBAL_XS_ELEMENT_IS_NOT_AN_OBJECT_OCCURRENCE_AT, str(resource), str(pointer)))
            structure = occurrence.structure
            locReferencedType = None
            locBusinessParent = _xml_business_parent(global_element)
            if isinstance(structure, TypeNode) and not structure.target_identity and structure.resolution_state is not Resolution.REFERENCE:
                locBusinessParent |= structure.inherit_nongenerated_business_parent_interface
            if isinstance(structure, TypeNode):
                if structure.resolution_state is Resolution.REFERENCE or structure.target_identity:
                    reference_identity = structure.target_identity or structure.identity
                    locReferencedType = reference_identity
                    declaration = self._xml_complex_types.get(reference_identity)
                    if declaration is not None:
                        structure = self._xml_node(declaration, name, pointer + '/@type',
                                                   resource, declared, namespace, scopes)
                    else:
                        # Imported named types may already be linked through an
                        # external interface. Resolve those separately; never
                        # invent an empty structure for an unknown schema.
                        imported = self._external_xsd_complex_types.get(reference_identity)
                        if imported is not None:
                            decl, remote_scopes, remote_ns, remote_resource = imported
                            remote_names = {identity.rsplit('}', 1)[-1]
                                            for identity in self._external_xsd_complex_types
                                            if identity.startswith('{' + remote_ns + '}')}
                            structure = self._xml_node(decl, name, pointer + '/@type',
                                                      remote_resource, remote_names,
                                                      remote_ns, remote_scopes)
                else:
                    structure = structure.structure
            if isinstance(structure, (ResolutionTerminalTypeNode, EnumNode)):
                if locBusinessParent:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00300__BUSINESS_PARENT_REQUIRES_A_NOMINAL_DATAOBJECT_INTERFACE, str(name)))
                # Simple XML element declarations are not DataObjects.
                # Their scalar type can still be used by typed complex content.
                if occurrence.key_definitions:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00301__SCALAR_GLOBAL_ELEMENT_CANNOT_OWN_XS_KEY_AT, str(pointer)))
                continue
            if not isinstance(structure, ElementList):
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00271__GLOBAL_XML_ELEMENT_REQUIRES_A_RESOLVABLE_COMPLEX_TYPE, str(resource), str(pointer)))
            if occurrence.key_definitions:
                keyed = {}
                for definition in occurrence.key_definitions:
                    if definition.selector in keyed:
                        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00321__MULTIPLE_GLOBAL_KEYS_FOR_THE_SAME_SELECTED_LIST_REQUIRE, str(definition.selector)))
                    keyed[definition.selector] = definition
                children = []
                for child in structure.children:
                    if (isinstance(child, Element) and isinstance(child.structure, CollectionNode)
                            and child.name in keyed):
                        if child.structure.key_definitions:
                            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00339__CONFLICTING_KEY_DEFINITIONS_FOR, str(child.name)))
                        child = replace(child, structure=replace(child.structure, name=child.name,
                                        key_definitions=(keyed.pop(child.name),)))
                    children.append(child)
                if keyed:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00302__UNBOUND_GLOBAL_XML_KEY_SELECTORS_AT, str(pointer), str(', '.join(sorted(keyed)))))
                structure = replace(structure, children=tuple(children))
            # XSD permits a global element and a named type with the same QName.
            # Keep both declarations, but disambiguate their generated Java/Python
            # interface names while retaining the actual element wire QName.
            collides = name in declared
            type_name = name + 'Element' if collides else name
            identity = ('{' + namespace + '}' + name if namespace else name)
            if collides:
                identity += '#element'
            result.append(TypeNode(identity, type_name, Origin.NATIVE_DECLARATION, (type_name,),
                # A global CHOICE element is a wire projection, not CHOICE inheritance.
                (locReferencedType,) if locReferencedType and structure.composition is not Composition.CHOICE else (),
                structure, Resolution.RESOLVED,
                self._binding(SourceKind.XMLDEFS, resource, pointer, 'xs:element',
                              ('xml:element:' + (identity[:-8] if collides else identity),)),
                schema_version=self._schema_version(resource),
                description='\n'.join(filter(None, (
                    self._xsd_description(global_element), *self._xml_wildcard_comments))),
                inherit_nongenerated_business_parent_interface=locBusinessParent))
        return tuple(result)

    @staticmethod
    def _xml_list_group(declaration):
        """Recognize a named xs:group wrapping one repeated named group.

        The outer group is a list *name*, not an extra object or wire
        element. All other named xs:group declarations are ordinary reusable
        semantic structures. The inner group must be a reusable item type.
        """
        children = [child for child in declaration if child.tag != XS + 'annotation']
        if len(children) != 1 or children[0].tag != XS + 'sequence':
            return None
        particles = [child for child in children[0] if child.tag != XS + 'annotation']
        if len(particles) != 1 or particles[0].tag != XS + 'group' or not particles[0].get('ref'):
            return None
        repeated = particles[0]
        maximum = repeated.get('maxOccurs', '1')
        if maximum == '1':
            return None
        return repeated

    def _xml_group_identity(self, element, raw_name, namespace, scopes, resource, pointer):
        """Resolve a group QName in the group symbol space, never as a TYPE."""
        prefix, separator, name = raw_name.partition(':')
        uri = scopes[id(element)].get(prefix if separator else '', '')
        if separator and not uri:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00218__UNDEFINED_GROUP_PREFIX, f'{resource}', f'{pointer}', f'{prefix!r}'))
        identity = ('{' + uri + '}' + (name if separator else prefix)
                    if uri else name if separator else prefix)
        if identity not in self._xml_groups:
            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00219__UNSUPPORTED_OR_UNRESOLVED_XS_GROUP_REF, f'{resource}', f'{pointer}', f'{raw_name!r}'))
        return identity

    def _xml_collection_member(self, name, item, minimum, maximum, resource, pointer,
                               representation, *, wire=None, description='', unique=False):
        # The XML QName identifies repeated particles, not an enclosing wrapper.
        # A compositor has no QName of its own.
        return Element(name, CollectionNode('items', item, minimum, maximum, unique_items=unique),
                       source_bindings=self._binding(SourceKind.XMLDEFS, resource, pointer, representation),
                       min_item_count=int(minimum > 0), max_item_count=1,
                       description=description, xml_wire=wire, is_null_allowed=False,
                       element_kind=ElementKind.EMBEDDED if representation == 'embedded_group'
                       else ElementKind.REFERENCED)

    def _xml_choice_use(self, group, owner, name, pointer, resource, index, source):
        """Keep occurrence bounds on the use, with independent synthetic names."""
        field_name = _xml_synthetic_name(source, _SYNTHETIC_FIELD_NAME, name, pointer)
        type_name = _xml_synthetic_name(source, _SYNTHETIC_TYPE_NAME, name, pointer)
        minimum, maximum = group.min_item_count, group.max_item_count
        sources = [] if source is None else [child for child in source if child.tag in
            (XS + 'element', XS + 'sequence', XS + 'all', XS + 'choice', XS + 'any', XS + 'group')]
        variants = tuple(replace(field, structure=self._synthetic(
            type_name, field.name, pointer + '/variant/' + str(i),
            'synthetic_choice_variant_type', field.structure.structure,
            SourceKind.XMLDEFS, resource, i,
            _xml_synthetic_name(sources[i], _SYNTHETIC_TYPE_NAME, None, pointer)
            if len(sources) == len(group.children) and sources[i].tag == XS + 'sequence' else None))
            for i, field in enumerate(group.children))
        choice = TypeNode(resource + pointer + '#embedded_group', type_name, Origin.NATIVE_DECLARATION,
            (owner, 'embedded_group', type_name), (),
            replace(group, children=variants, min_item_count=1, max_item_count=1),
            Resolution.RESOLVED,
            self._binding(SourceKind.XMLDEFS, resource, pointer, 'embedded_group'),
            schema_version=self._schema_version(resource))
        if maximum != 1:
            return self._xml_collection_member(field_name, choice, minimum, maximum, resource, pointer, 'embedded_group')
        return Element(field_name, choice, element_kind=ElementKind.EMBEDDED,
                       min_item_count=minimum, max_item_count=1,
                       source_bindings=self._binding(SourceKind.XMLDEFS, resource, pointer, 'embedded_group'))

    def _xml_group_ref(self, element, owner, pointer, resource, declared, namespace, scopes):
        """Project a reference to either a named list or embedded group item."""
        raw_name = element.get('ref', '')
        identity = self._xml_group_identity(element, raw_name, namespace, scopes, resource, pointer)
        definition = self._xml_groups[identity]
        label = definition.get('name')
        minimum = self._xml_occurs(element.get('minOccurs', '1'), pointer, False)
        maximum = self._xml_occurs(element.get('maxOccurs', '1'), pointer, True)
        inner = self._xml_list_group(definition)
        if inner is not None:
            if maximum != 1:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00272__REPEATED_OUTER_NAMED_LIST_GROUP_NEEDS_AN_EXPLICIT_ENCLOSING, f'{resource}', f'{pointer}'))
            item_id = self._xml_group_identity(inner, inner.get('ref'), namespace,
                                                scopes, resource, pointer)
            if item_id == identity or self._xml_list_group(self._xml_groups[item_id]):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00273__CYCLIC_OR_NESTED_NAMED_LIST_GROUP, f'{resource}', f'{pointer}', f'{label}'))
            item_name = self._xml_groups[item_id].get('name')
            item = TypeNode(item_id, item_name, Origin.NATIVE_DECLARATION, (owner, label), (), None,
                            Resolution.REFERENCE,
                            self._binding(SourceKind.XMLDEFS, resource, pointer, 'xs:group/@ref'))
            inner_minimum = self._xml_occurs(inner.get('minOccurs', '1'), pointer, False)
            inner_maximum = self._xml_occurs(inner.get('maxOccurs', '1'), pointer, True)
            return self._xml_collection_member(label, item, 0 if minimum == 0 else inner_minimum,
                                               inner_maximum, resource, pointer, 'embedded_group',
                                               description=self._xsd_description(element))
        item = TypeNode(identity, label, Origin.NATIVE_DECLARATION, (owner, label), (), None,
                        Resolution.REFERENCE,
                        self._binding(SourceKind.XMLDEFS, resource, pointer, 'xs:group/@ref'))
        if maximum != 1:
            return self._xml_collection_member(label, item, minimum, maximum, resource, pointer, 'embedded_group', description=self._xsd_description(element))
        return Element(label, item,
                       source_bindings=self._binding(SourceKind.XMLDEFS, resource, pointer, 'embedded_group'),
                       min_item_count=minimum, max_item_count=maximum,
                       element_kind=ElementKind.EMBEDDED)

    def _xml_type_reference(self, element, qname, declared, target_namespace, scopes):
        """Resolve an XSD QName using the actual prefix binding at its location."""
        if not qname:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00220__EMPTY_XSD_TYPE_QNAME))
        prefix, separator, local_name = qname.partition(':')
        if separator:
            uri = scopes[id(element)].get(prefix)
            if uri is None:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00274__UNDECLARED_XSD_QNAME_PREFIX_IN, f'{prefix!r}', f'{qname!r}'))
        else:
            local_name = prefix
            uri = scopes[id(element)].get('', '')
        if uri == XS_URI:
            return 'builtin', local_name
        if local_name in declared and uri in ('', target_namespace):
            return ('declared', ('{' + target_namespace + '}' + local_name)
                    if target_namespace else local_name)
        external = ('{' + uri + '}' if uri else '') + local_name
        if external in self.external_xsd_types:
            return 'declared', external
        raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00177__UNRESOLVED_OR_EXTERNAL_XSD_QNAME_NAMESPACE, f'{qname!r}', f'{uri!r}'))

    def _xml_imported_collection(self, aIdentity, aOwner, aPointer, aResource):
        """Expand a foreign list alias using its declaring XSD's namespace scope.

        Keep the consuming field identity and outer QName independent of the
        imported item particle, whose form defaults and bounds are authoritative.
        """
        locRoot = self._external_xsd_wrapper_roots.get(aIdentity)
        if locRoot is None or aIdentity in self._xml_complex_types:
            return None
        if aIdentity in self._xml_resolving_wrappers:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00221__RECURSIVE_XSD_COLLECTION_WRAPPER, str(aIdentity)))
        locDeclaration, locScopes, locNamespace, _ = self._external_xsd_complex_types[aIdentity]
        locFrontend = copy(self)
        locFrontend._xml_element_form = locRoot.get('elementFormDefault', 'unqualified')
        locFrontend._xml_attribute_form = locRoot.get('attributeFormDefault', 'unqualified')
        if any(v not in ('qualified', 'unqualified') for v in (
                locFrontend._xml_element_form, locFrontend._xml_attribute_form)):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00222__INVALID_XSD_ELEMENT_ATTRIBUTE_FORM_DEFAULT, str(aIdentity)))
        locPrefix = '{' + locNamespace + '}' if locNamespace else ''
        locNamed = [c for c in locRoot if c.get('name') and
                    c.tag in (XS + 'simpleType', XS + 'complexType')]
        locDeclared = {c.get('name') for c in locNamed}
        locFrontend._xml_simple_types = {
            locPrefix + c.get('name'): c for c in locNamed if c.tag == XS + 'simpleType'}
        # Imported named complex types must still link to their real contract;
        # do not expose them as local declarations in the consumer's model.
        locFrontend._xml_complex_types = {}
        locFrontend._xml_groups = {
            locPrefix + c.get('name'): c for c in locRoot
            if c.tag == XS + 'group' and c.get('name')}
        locFrontend._xml_element_ids = {
            'xml:element:' + locPrefix + c.get('name') for c in locRoot
            if c.tag == XS + 'element' and c.get('name')}
        locFrontend._xml_resolving_simple_types = set()
        locFrontend._xml_resolving_groups = set()
        locFrontend._xml_wildcard_comments = []
        locFrontend._xml_resolving_wrappers = self._xml_resolving_wrappers | {aIdentity}
        return locFrontend._xml_node(locDeclaration, aOwner, aPointer + '/@type',
                                     aResource, locDeclared, locNamespace, locScopes)

    @staticmethod
    def _xml_default(element, value, *, attribute: bool = False):
        """Project XSD default/fixed into schema-generated canonical field metadata.

        XML element defaults apply to explicit empty content, while XML attribute
        defaults apply to omission. XSD fixed imposes a value restriction on
        mutable assignments rather than materializing a default in raw storage.
        """
        if 'default' in element.attrib and 'fixed' in element.attrib:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00223__XSD_DEFAULT_AND_FIXED_ARE_MUTUALLY_EXCLUSIVE))
        allowed = isinstance(value, ResolutionTerminalTypeNode) and value.resolution_terminal_type_node_kind is ResolutionTerminalTypeNodeKind.STRING
        if 'fixed' in element.attrib:
            kind = 'CONSTRAINT_DEFAULT'
            lexical = element.attrib['fixed']
        elif 'default' in element.attrib:
            kind = ('IF_FIELD_VALUE_NOT_PRESENT' if attribute
                    else 'IF_FIELD_VALUE_EMPTY')
            lexical = element.attrib['default']
        else:
            kind, lexical = '', ''
        if kind and not isinstance(value, (ResolutionTerminalTypeNode, TypeNode, EnumNode)):
            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00224__XML_DEFAULT_FIXED_ON_STRUCTURED_VALUES_NEEDS_TYPED_CONTENT))
        return {'default_kind': kind, 'default_value': lexical,
                'is_empty_allowed': allowed}

    @staticmethod
    def _is_xml_variant_object(aElement, aLocation):
        if (aElement.tag != XS + 'complexType' or _xml_business_parent(aElement)
                or is_xml_collection_wrapper(aElement, aLocation)
                or aElement.get('mixed', 'false') not in ('false', '0')):
            return False
        locParticles = [part for part in aElement if part.tag != XS + 'annotation']
        if len(locParticles) != 1 or locParticles[0].tag != XS + 'sequence':
            return False
        locSequence = locParticles[0]
        locItems = [part for part in locSequence if part.tag != XS + 'annotation']
        return (len(locItems) == 1 and locItems[0].tag == XS + 'any'
                and locItems[0].get('namespace', '##any') == '##any'
                and locItems[0].get('minOccurs', '1') == '0'
                and locItems[0].get('maxOccurs') == 'unbounded'
                and locItems[0].get('processContents', 'strict') in ('lax', 'skip')
                and all(locSequence.get(bound, '1') == '1' for bound in ('minOccurs', 'maxOccurs'))
                and not any(k in locItems[0].attrib for k in ('notNamespace', 'notQName')))

    def _xml_resolve_simple(self, aIdentity, aOwner, aPointer, aResource,
                            aDeclared, aNamespace, aScopes):
        locDefinition = self._xml_simple_types.get(aIdentity)
        locFrontend = self
        if locDefinition is None:
            locImported = self._external_xsd_simple_types.get(aIdentity)
            if locImported is None:
                return None
            locDefinition, locRoot, aScopes, aNamespace, aResource = locImported
            locFrontend = copy(self)
            locPrefix = '{' + aNamespace + '}' if aNamespace else ''
            locNamed = [c for c in locRoot if c.get('name') and
                        c.tag in (XS + 'simpleType', XS + 'complexType')]
            aDeclared = {c.get('name') for c in locNamed}
            locFrontend._xml_simple_types = {
                locPrefix + c.get('name'): c for c in locNamed if c.tag == XS + 'simpleType'}
        if aIdentity in self._xml_resolving_simple_types:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00323__CYCLIC_XSD_SIMPLETYPE_RESTRICTION_AT, aPointer, aIdentity))
        self._xml_resolving_simple_types.add(aIdentity)
        try:
            return locFrontend._xml_node(locDefinition, aOwner, aPointer, aResource,
                                         aDeclared, aNamespace, aScopes)
        finally:
            self._xml_resolving_simple_types.remove(aIdentity)

    def _xml_union(self, aUnion, aOwner, aPointer, aResource, aDeclared, aNamespace, aScopes):
        locKinds = set()
        locMembers = []
        for locQName in aUnion.get('memberTypes', '').split():
            locSource, locIdentity = self._xml_type_reference(
                aUnion, locQName, aDeclared, aNamespace, aScopes)
            locMembers.append(ResolutionTerminalTypeNode(self._xsd_scalar(locIdentity))
                if locSource == 'builtin' else self._xml_resolve_simple(
                    locIdentity, aOwner, aPointer + '/union', aResource, aDeclared, aNamespace, aScopes))
        for locChild in aUnion:
            if locChild.tag == XS + 'annotation':
                continue
            if locChild.tag != XS + 'simpleType':
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00304__UNSUPPORTED_XSD_SCALAR_BASE, aPointer + '/union'))
            locMembers.append(self._xml_node(locChild, aOwner, aPointer + '/union',
                                             aResource, aDeclared, aNamespace, aScopes))
        for locMember in locMembers:
            locKind = (locMember.base_scalar_type if isinstance(locMember, EnumNode)
                       else locMember.resolution_terminal_type_node_kind
                       if isinstance(locMember, ResolutionTerminalTypeNode) else None)
            if locKind not in {ResolutionTerminalTypeNodeKind.STRING, ResolutionTerminalTypeNodeKind.URI, ResolutionTerminalTypeNodeKind.INTEGER,
                               ResolutionTerminalTypeNodeKind.NUMBER, ResolutionTerminalTypeNodeKind.BOOLEAN,
                               ResolutionTerminalTypeNodeKind.VARIANT_SCALAR}:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00304__UNSUPPORTED_XSD_SCALAR_BASE, aPointer + '/union'))
            locKinds.add(locKind)
        if not locKinds:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00304__UNSUPPORTED_XSD_SCALAR_BASE, aPointer + '/union'))
        if AInDiagnosticSeverity.WARNING.is_log_enabled():
            warnings.warn(_catalog_text(AIsDefsCodegenDiagnosticIds.Warning.W00014__VALIDATION_ONLY_XSD_UNION,
                aResource, aPointer), UserWarning, stacklevel=2)
        # Do not intersect member restrictions: a union accepts any member.
        # Its precise lexical value space remains a schema validation concern.
        if len(locKinds) == 1:
            return ResolutionTerminalTypeNode(next(iter(locKinds)))
        if locKinds <= {ResolutionTerminalTypeNodeKind.INTEGER, ResolutionTerminalTypeNodeKind.NUMBER}:
            return ResolutionTerminalTypeNode(ResolutionTerminalTypeNodeKind.NUMBER)
        return ResolutionTerminalTypeNode(ResolutionTerminalTypeNodeKind.VARIANT_SCALAR)

    def _xml_key_fields(self, current, owner, pointer, resource, declared, namespace, scopes, active):
        if isinstance(current, TypeNode):
            identity = current.target_identity or current.identity
            if identity in active:
                raise ValueError(f'Cyclic XSD key field type inheritance: {identity}')
            active = active | {identity}
            declaration = self._xml_complex_types.get(identity)
            frontend = self
            if declaration is None and identity in self._external_xsd_complex_types:
                declaration, scopes, namespace, resource = self._external_xsd_complex_types[identity]
                root = self._external_xsd_roots[identity]
                declared = {c.get('name') for c in root if c.get('name')}
                frontend = copy(self)
                frontend._xml_element_form = root.get('elementFormDefault', 'unqualified')
                frontend._xml_attribute_form = root.get('attributeFormDefault', 'unqualified')
            if declaration is not None:
                node = frontend._xml_node(declaration, owner, pointer, resource, declared, namespace, scopes)
                fields = frontend._xml_key_fields(node, owner, pointer, resource, declared, namespace, scopes, active)
                for extension in declaration.findall(XS + 'complexContent/' + XS + 'extension'):
                    source, base = frontend._xml_type_reference(extension, extension.get('base'), declared, namespace, scopes)
                    if source == 'declared':
                        fields += frontend._xml_key_fields(replace(current, identity=base, target_identity=""), owner, pointer, resource, declared, namespace, scopes, active)
                return fields
            if current.structure is not None and not current.target_identity:
                return self._xml_key_fields(current.structure, owner, pointer, resource, declared, namespace, scopes, active)
            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00353__UNRESOLVED_XSD_KEY_FIELD_TYPE, str(identity)))
        if isinstance(current, ElementList):
            return [child for child in current.children if isinstance(child, Element)]
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00348__XSD_KEY_FIELD_TRAVERSES_NON_OBJECT, str(pointer)))

    def _xml_node(self, element, owner, pointer, resource, declared, namespace, scopes,
                  optional_context: bool = False):
        """Project an XML declaration; reject mandatory and document optional wildcards."""
        _xml_synthetic_name(element, _SYNTHETIC_FIELD_NAME, None, pointer)
        _xml_synthetic_name(element, _SYNTHETIC_TYPE_NAME, None, pointer)
        kind = SourceKind.XMLDEFS
        tag = element.tag[len(XS):]
        if tag in ('any', 'anyAttribute'):
            # xs:anyAttribute has no minOccurs; an attribute wildcard only
            # permits otherwise undeclared attributes and never requires one.
            optional = (tag == 'anyAttribute' or optional_context or
                        element.get('minOccurs', '1') == '0')
            original = ET.tostring(element, encoding='unicode').strip()
            if not optional:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00275__REQUIRED_XML_WILDCARD_XS_CANNOT_BE_REPRESENTED_AS_DATAOBJECT, str(tag), str(resource), str(pointer)))
            hint = ('<xs:attribute name="Extra" type="xs:string"/>' if tag == 'anyAttribute'
                    else '<xs:element name="Extra" type="xs:string" minOccurs="0"/>')
            comment = _catalog_text(AIsDefsCodegenDiagnosticIds.Warning.W00013__OPTIONAL_XML_WILDCARD_IGNORED, tag, resource, pointer, original, hint)
            if AInDiagnosticSeverity.WARNING.is_log_enabled():
                warnings.warn(comment, UserWarning, stacklevel=2)
            self._xml_wildcard_comments.append(comment)
            return None
        if tag == 'group':
            if element.get('ref'):
                return self._xml_group_ref(element, owner, pointer, resource,
                                           declared, namespace, scopes)
            if not element.get('name'):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00276__XS_GROUP_REQUIRES_NAME_OR_REF, f'{resource}', f'{pointer}'))
            particles = [child for child in element if child.tag != XS + 'annotation']
            if len(particles) != 1 or particles[0].tag not in (
                    XS + 'sequence', XS + 'choice', XS + 'all'):
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00277__NAMED_XS_GROUP_REQUIRES_ONE_COMPOSITOR, f'{resource}', f'{pointer}'))
            return self._xml_node(particles[0], owner, pointer + '/group', resource,
                                  declared, namespace, scopes, optional_context)
        if tag == 'simpleType':
            locUnion = element.find(XS + 'union')
            if locUnion is not None:
                return self._xml_union(locUnion, owner, pointer, resource, declared, namespace, scopes)
            restriction = element.find(XS + 'restriction')
            if restriction is not None:
                supported = {'enumeration', 'annotation', 'simpleType', 'minLength', 'maxLength',
                             'length', 'pattern', 'minInclusive', 'maxInclusive',
                             'minExclusive', 'maxExclusive'}
                unsupported = [child.tag[len(XS):] for child in restriction
                               if child.tag.startswith(XS) and child.tag[len(XS):] not in supported]
                if unsupported:
                    message = _catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00303__UNSUPPORTED_XML_RESTRICTION_FACETS, str(', '.join(unsupported)))
                    if not self.ignore_unsupported_schema_keywords:
                        raise NotImplementedError(message)
                    if AInDiagnosticSeverity.WARNING.is_log_enabled():
                        warnings.warn(_catalog_text(AIsDefsCodegenDiagnosticIds.Warning.W00015__UNSUPPORTED_SCHEMA_KEYWORD_IGNORED, ', '.join(unsupported), str(pointer), str(resource)), UserWarning, stacklevel=2)
                values = restriction.findall(XS + 'enumeration')
                locInline = restriction.find(XS + 'simpleType')
                inherited_scalar = None
                if locInline is not None:
                    if restriction.get('base') or len(restriction.findall(XS + 'simpleType')) != 1:
                        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00304__UNSUPPORTED_XSD_SCALAR_BASE, pointer + '/base'))
                    value = pointer + '/base'
                    inherited = self._xml_node(locInline, owner, value, resource, declared, namespace, scopes)
                else:
                    source, value = self._xml_type_reference(
                        restriction, restriction.get('base'), declared, namespace, scopes)
                    inherited = (self._xml_resolve_simple(value, owner, pointer + '/base',
                                  resource, declared, namespace, scopes) if source == 'declared'
                                  else ResolutionTerminalTypeNode(self._xsd_scalar(value),
                                      "uri-reference" if value == "anyURI" else ""))
                if inherited is None:
                    raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00322__XSD_SIMPLETYPE_RESTRICTION_BASE_IS_NOT_A_LOCAL_SCALAR, str(value)))
                if not isinstance(inherited, ResolutionTerminalTypeNode):
                    raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00324__RESTRICTION_OF_AN_XSD_ENUM_BASE_NEEDS_EXPLICIT_ENUM, str(pointer)))
                inherited_scalar = inherited
                scalar = inherited.resolution_terminal_type_node_kind
                if scalar in (ResolutionTerminalTypeNodeKind.UNKNOWN, ResolutionTerminalTypeNodeKind.VARIANT_VALUE):
                    raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00304__UNSUPPORTED_XSD_SCALAR_BASE, str(value)))
                if scalar is ResolutionTerminalTypeNodeKind.VARIANT_SCALAR:
                    # Union restrictions apply to lexical membership, not to
                    # every scalar arm's field representation.
                    if any(c.tag not in (XS + 'annotation', XS + 'simpleType') for c in restriction):
                        if AInDiagnosticSeverity.WARNING.is_log_enabled():
                            warnings.warn(_catalog_text(AIsDefsCodegenDiagnosticIds.Warning.W00014__VALIDATION_ONLY_XSD_UNION,
                                resource, pointer), UserWarning, stacklevel=2)
                    return inherited
                facets = {}
                for child in restriction:
                    if not child.tag.startswith(XS) or child.tag in (XS+'annotation', XS+'enumeration', XS+'simpleType'):
                        continue
                    facet = child.tag[len(XS):]
                    literal = child.get('value')
                    if literal is None:
                        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00325__MISSING_XSD_FACET_VALUE_FOR, str(facet)))
                    if facet == 'length':
                        facets['minLength'] = facets['maxLength'] = int(literal)
                    elif facet in ('minLength', 'maxLength', 'pattern'):
                        if facet in facets:
                            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00343__REPEATED_XSD_FACET_AT, str(facet), str(pointer)))
                        facets[facet] = (int(literal) if facet != 'pattern' else literal)
                    elif facet in ('minInclusive', 'minExclusive'):
                        if 'minimum' in facets or 'exclusiveMinimum' in facets:
                            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00351__CONFLICTING_XSD_MINIMUM_FACETS_AT, str(pointer)))
                        facets['minimum'] = literal
                        if facet == 'minExclusive': facets['exclusiveMinimum'] = True
                    elif facet in ('maxInclusive', 'maxExclusive'):
                        if 'maximum' in facets or 'exclusiveMaximum' in facets:
                            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00352__CONFLICTING_XSD_MAXIMUM_FACETS_AT, str(pointer)))
                        facets['maximum'] = literal
                        if facet == 'maxExclusive': facets['exclusiveMaximum'] = True
                if values:
                    for item in values:
                        self._assert_literal_facets(facets, scalar, item.get('value', ''),
                                                    pointer, xml_lexical=True)
                    return EnumNode(scalar, tuple(EnumValue(item.get('value', ''), '', self._xsd_description(item)) for item in values))
                # Numeric XML facets are lexical decimals, unlike JSON numeric tokens.
                # Convert only after validating the complete lexical representation.
                from decimal import Decimal, InvalidOperation
                for bound in ('minimum', 'maximum'):
                    if bound in facets:
                        try:
                            numeric = Decimal(facets[bound])
                        except InvalidOperation as e:
                            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00344__INVALID_XML_AT, str(bound), str(pointer))) from e
                        if not numeric.is_finite():
                            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00340__NONFINITE_XML_AT, str(bound), str(pointer)))
                        facets[bound] = str(numeric)
                local_scalar = ResolutionTerminalTypeNode(scalar, **self._scalar_facets(
                    facets, scalar, pointer, xml_lexical=True))
                return (self._intersect_scalar_facets(inherited_scalar, local_scalar, pointer)
                        if inherited_scalar is not None else local_scalar)
            if any(child.tag != XS + 'annotation' for child in element):
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00278__UNSUPPORTED_XML_SIMPLETYPE_WITHOUT_XS_RESTRICTION_AT, str(pointer)))
            return ResolutionTerminalTypeNode(ResolutionTerminalTypeNodeKind.UNKNOWN)
        if tag in ('sequence', 'all', 'choice'):
            composition = {'sequence': Composition.SEQUENCE, 'all': Composition.ALL,
                           'choice': Composition.CHOICE}[tag]
            children = []
            child_sources = []
            for i, child in enumerate(element):
                if child.tag in (XS + 'element', XS + 'sequence', XS + 'all', XS + 'choice', XS + 'any', XS + 'group'):
                    child_node = self._xml_node(child, owner,
                        pointer + '/' + tag + '/' + str(i), resource, declared, namespace,
                        scopes, optional_context or element.get('minOccurs', '1') == '0')
                    if child_node is not None:
                        # A nested compositor is an embedded member; it does
                        # not introduce a new XML element or replace its TYPE.
                        if isinstance(child_node, ElementList) and composition is not Composition.CHOICE:
                            group_label = child.tag[len(XS):].title()
                            group_path = pointer + '/' + tag + '/' + str(i)
                            if child_node.composition is Composition.CHOICE:
                                children.append(self._xml_choice_use(child_node, owner,
                                    group_label + str(i + 1), group_path, resource, i, child))
                                child_sources.append(child)
                                continue
                            named_group = self._synthetic(owner, group_label, group_path,
                                'synthetic_group_type', child_node, kind, resource, i,
                                _xml_synthetic_name(child, _SYNTHETIC_TYPE_NAME, None, group_path))
                            child_node = Element(_xml_synthetic_name(child, _SYNTHETIC_FIELD_NAME,
                                group_label + str(i + 1), group_path), named_group,
                                element_kind=ElementKind.EMBEDDED,
                                min_item_count=0 if child_node.min_item_count == 0 else 1,
                                source_bindings=self._binding(kind, resource, group_path, 'embedded_group'))
                        children.append(child_node)
                        child_sources.append(child)
                elif child.tag != XS + 'annotation':
                    raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00326__UNSUPPORTED_XML_GROUP_CHILD_AT, str(str(child.tag)), str(pointer)))
            minimum = self._xml_occurs(element.get('minOccurs', '1'), pointer, False)
            maximum = self._xml_occurs(element.get('maxOccurs', '1'), pointer, True)
            if maximum != -1 and minimum > maximum:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00279__MINOCCURS_EXCEEDS_MAXOCCURS_AT, str(pointer)))
            if composition is Composition.CHOICE:
                # xs:choice is structural. Its direct elements must be nominal
                # alternatives, like explicit JSON/YAML choice, not raw
                # fields erroneously rejected by the sealed-variant emitter.
                selected = []
                for i, field in enumerate(children):
                    if isinstance(field, ElementList) and field.composition is Composition.SEQUENCE:
                        if (not field.children or (field.min_item_count, field.max_item_count) != (1, 1)
                                or not all(isinstance(part, (Element, CollectionNode)) for part in field.children)):
                            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00341__NESTED_XML_CHOICE_SEQUENCE_REQUIRES_FIELDS_AT, str(resource), str(pointer)))
                        group_name = ''.join(part.name for part in field.children)
                        variant_path = pointer + '/' + tag + '/' + str(i)
                        source = child_sources[i]
                        variant = self._synthetic(owner, group_name, variant_path,
                            'synthetic_choice_variant_type', field, kind, resource, i,
                            _xml_synthetic_name(source, _SYNTHETIC_TYPE_NAME, None, variant_path))
                        selected.append(Element(_xml_synthetic_name(source, _SYNTHETIC_FIELD_NAME,
                            group_name, variant_path), variant, min_item_count=0,
                            max_item_count=1, element_kind=ElementKind.EMBEDDED,
                            source_bindings=self._binding(kind, resource, variant_path, 'embedded_group')))
                        continue
                    if not isinstance(field, Element) or field.max_item_count != 1:
                        raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00327__XML_CHOICE_REQUIRES_SINGLE_VALUED_ELEMENT_ALTERNATIVES_AT, str(pointer)))
                    variant_path = pointer + '/' + tag + '/' + str(i)
                    if (field.element_kind is ElementKind.EMBEDDED and isinstance(field.structure, TypeNode)
                            and field.structure.resolution_state is Resolution.REFERENCE
                            and field.structure.identity in self._xml_groups):
                        definition = self._xml_groups[field.structure.identity]
                        particle = next((part for part in definition if part.tag != XS + 'annotation'), None)
                        if particle is not None and particle.tag == XS + 'sequence' and field.min_item_count == 1:
                            payload = self._xml_node(particle, owner, variant_path, resource, declared, namespace, scopes)
                            if (payload.min_item_count, payload.max_item_count) == (1, 1):
                                variant = self._synthetic(owner, field.name, variant_path,
                                    'synthetic_choice_variant_type', payload, kind, resource, i)
                                selected.append(replace(field, structure=variant, min_item_count=0))
                                continue
                    variant = self._synthetic(owner, field.name, variant_path,
                        'synthetic_choice_variant_type',
                        ElementList(Composition.SEQUENCE, (field,)), kind, resource, i)
                    selected.append(replace(field, structure=variant,
                                            min_item_count=0, max_item_count=1))
                children = selected
            return ElementList(composition, tuple(children), minimum, maximum)
        if tag in ('complexType', 'complexContent', 'extension', 'restriction'):
            if tag == 'complexType':
                if self._is_xml_variant_object(element, resource + pointer):
                    return ResolutionTerminalTypeNode(ResolutionTerminalTypeNodeKind.VARIANT_OBJECT)
                if is_xml_collection_wrapper(element, resource + pointer):
                    particles = [part for part in element if part.tag != XS + 'annotation']
                    if (len(particles) != 1 or particles[0].tag != XS + 'sequence'
                            or element.get('mixed', 'false') not in ('false', '0')
                            or any(particles[0].get(bound, '1') != '1' for bound in ('minOccurs', 'maxOccurs'))):
                        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00328__COLLECTION_WRAPPER_REQUIRES_EXACTLY_ONE_UNIT_SEQUENCE_AT, str(pointer)))
                    items = [part for part in particles[0] if part.tag != XS + 'annotation']
                    if len(items) != 1 or items[0].tag != XS + 'element':
                        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00329__COLLECTION_WRAPPER_REQUIRES_EXACTLY_ONE_ITEM_ELEMENT_AT, str(pointer)))
                    item = self._xml_node(items[0], owner, pointer + '/collection-item', resource,
                                          declared, namespace, scopes)
                    if isinstance(item, Element) and isinstance(item.structure, CollectionNode) and item.structure.xml_wire is None:
                        return replace(item.structure, name='items', xml_wire=item.xml_wire,
                                       unique_items=item.structure.unique_items or self._xml_unique_items(element))
                    if item.is_null_allowed or item.default_kind or item.key_definitions:
                        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00330__UNSUPPORTED_COLLECTION_ITEM_METADATA_AT, str(pointer)))
                    return CollectionNode('items', item.structure, item.min_item_count,
                                    item.max_item_count, xml_wire=item.xml_wire, unique_items=self._xml_unique_items(element))
            groups = []
            for child in element:
                if child.tag in (XS + 'sequence', XS + 'all', XS + 'choice',
                                 XS + 'complexContent', XS + 'extension', XS + 'restriction', XS + 'group'):
                    group = self._xml_node(child, owner, pointer + '/' + child.tag[len(XS):],
                                           resource, declared, namespace, scopes, optional_context)
                    if group is not None:
                        groups.append(group)
                elif child.tag == XS + 'attribute':
                    groups.append(self._xml_node(child, owner, pointer + '/attribute/' + child.get('name', '?'),
                                                 resource, declared, namespace, scopes, optional_context))
                elif child.tag == XS + 'anyAttribute':
                    self._xml_node(child, owner, pointer + '/anyAttribute',
                                   resource, declared, namespace, scopes, optional_context)
                elif child.tag != XS + 'annotation' and child.tag.startswith(XS):
                    raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00345__UNSUPPORTED_XML_COMPLEXTYPE_CHILD, str(child.tag[len(XS):])))
            if len(groups) == 1 and isinstance(groups[0], ElementList):
                group = groups[0]
                if (group.composition is Composition.CHOICE
                        and (group.min_item_count, group.max_item_count) != (1, 1)):
                    return ElementList(Composition.SEQUENCE, (self._xml_choice_use(
                        group, owner, 'Choice1', pointer + '/choice', resource, 0, element.find(XS + 'choice')),))
                return group
            # xs:attribute siblings of xs:sequence/all are direct properties of
            # the same complexType, not a second nested DataObject group.
            # Preserve the original group when it has special occurrence/choice
            # semantics, rather than incorrectly flattening such a structure.
            particles = [group for group in groups if isinstance(group, ElementList)]
            if particles:
                # A choice together with attributes is legal XSD 1.0: the
                # attribute belongs to the containing complexType while one
                # of its child element branches is selected. Preserve the
                # choice as a transparent embedded semantic field, so we do
                # not flatten it into nonexclusive optional properties.
                if len(particles) == 1 and particles[0].composition is Composition.CHOICE:
                    embedded = self._xml_choice_use(particles[0], owner, 'Choice1',
                                                    pointer + '/choice', resource, 0, element.find(XS + 'choice'))
                    return ElementList(Composition.SEQUENCE, (embedded,) + tuple(
                        group for group in groups if not isinstance(group, ElementList)))
                if (len(particles) != 1 or particles[0].composition not in
                        (Composition.SEQUENCE, Composition.ALL) or
                        (particles[0].min_item_count, particles[0].max_item_count) != (1, 1)):
                    raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00305__XML_GROUP_PLUS_ATTRIBUTES_REQUIRES_AN_UNBOUNDED_SEQUENCE_ALL, str(pointer)))
                flattened = tuple(child for group in groups for child in
                                  (group.children if isinstance(group, ElementList) else (group,)))
                return ElementList(particles[0].composition, flattened)
            return ElementList(Composition.SEQUENCE, tuple(groups))
        if tag == 'attribute':
            if element.get('ref'):
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00280__REFERENCED_XML_ATTRIBUTE_REQUIRES_RESOLVER_AT, str(pointer)))
            name = element.get('name')
            if not name:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00281__LOCAL_XSD_ATTRIBUTE_REQUIRES_A_NAME_AT, str(pointer)))
            usage = element.get('use', 'optional')
            if usage not in ('required', 'optional'):
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00282__UNSUPPORTED_XSD_ATTRIBUTE_USE_AT, str(usage), str(pointer)))
            wire = self._xml_wire(element, name, namespace, 'ATTRIBUTE')
            if element.get('type'):
                source, type_name = self._xml_type_reference(element, element.get('type'), declared, namespace, scopes)
                if source == 'declared':
                    resolved = self._xml_resolve_simple(type_name, owner, pointer, resource,
                                                        declared, namespace, scopes)
                    value = resolved if isinstance(resolved, ResolutionTerminalTypeNode) else TypeNode(
                        type_name, element.get('type').rsplit(':', 1)[-1], Origin.NATIVE_DECLARATION,
                        (owner, name), (), None, Resolution.REFERENCE,
                        self._binding(kind, resource, pointer, 'xs:attribute/@type'))
                else:
                    scalar = self._xsd_scalar(type_name)
                    if scalar is ResolutionTerminalTypeNodeKind.UNKNOWN:
                        raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00331__UNSUPPORTED_XSD_ATTRIBUTE_SCALAR_AT, str(type_name), str(pointer)))
                    value = ResolutionTerminalTypeNode(scalar, "uri-reference" if scalar is ResolutionTerminalTypeNodeKind.URI else "")
            elif element.find(XS + 'simpleType') is not None:
                value = self._xml_node(element.find(XS + 'simpleType'), owner, pointer,
                                       resource, declared, namespace, scopes)
            else:
                value = ResolutionTerminalTypeNode(ResolutionTerminalTypeNodeKind.STRING)
            if isinstance(value, EnumNode) and not element.get('type'):
                value = self._synthetic(owner, name, pointer,
                    'synthetic_inline_enum_type', value, kind, resource,
                    explicit_name=_xml_synthetic_name(element.find(XS + 'simpleType'), _SYNTHETIC_TYPE_NAME, None, pointer))
            return Element(name, value, source_bindings=self._binding(kind, resource, pointer, 'xs:attribute'),
                           min_item_count=1 if usage == 'required' else 0, max_item_count=1,
                           description=self._xsd_description(element), xml_wire=wire,
                           **self._xml_default(element, value, attribute=True))
        if tag == 'element':
            nullable = self._nillable(element)
            if 'substitutionGroup' in element.attrib:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00283__XSD_SUBSTITUTIONGROUP_REQUIRES_AN_ELEMENT_RESOLVER_AT, str(pointer)))
            key_nodes = [child for child in element if child.tag in (XS + 'key', XS + 'unique')]
            if any(child.tag in (XS + 'keyref', XS + 'identityConstraint') for child in element):
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00284__XSD_KEYREF_IDENTITYCONSTRAINT_UNSUPPORTED_AT, str(pointer)))
            if element.get('ref'):
                if key_nodes or any(attribute in element.attrib for attribute in
                        ('name', 'type', 'form', 'default', 'fixed', 'nillable')) or any(
                        child.tag != XS + 'annotation' for child in element):
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00306__INVALID_XS_ELEMENT_REF_OCCURRENCE_AT, f'{resource}', f'{pointer}'))
                qname = element.get('ref')
                prefix, sep, local = qname.partition(':')
                if sep:
                    uri = scopes[id(element)].get(prefix)
                    if uri is None:
                        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00332__UNDECLARED_XSD_ELEMENT_PREFIX_AT, f'{prefix!r}', f'{resource}', f'{pointer}'))
                else:
                    local, uri = prefix, scopes[id(element)].get('', '')
                identity = 'xml:element:' + (('{' + uri + '}') if uri else '') + local
                if identity not in self._xml_element_ids and identity not in self.external_xsd_types:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00307__UNRESOLVED_XSD_ELEMENT_REFERENCE_AT, f'{qname!r}', f'{identity}', f'{resource}', f'{pointer}'))
                minimum = self._xml_occurs(element.get('minOccurs', '1'), pointer, False)
                maximum = self._xml_occurs(element.get('maxOccurs', '1'), pointer, True)
                binding = self._binding(kind, resource, pointer, 'xs:element/@ref')
                value = TypeNode(identity, local, Origin.NATIVE_DECLARATION, (owner, local), (), None,
                                 Resolution.REFERENCE, binding)
                wire = XmlWire(uri, local, 'ELEMENT')
                nullable = self._xsd_nullable.get(identity, True)
                if maximum == -1 or maximum > 1:
                    if nullable and identity in self._xsd_nullable:
                        raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00310__NILLABLE_REPEATED_XSD_ITEMS_REQUIRE_PER_ITEM_NULLABILITY_AT, str(pointer)))
                    return self._xml_collection_member(local, value, minimum, maximum, resource, pointer, 'xs:element/@ref', wire=wire, description=self._xsd_description(element), unique=self._xml_unique_items(element))
                return Element(local, value, source_bindings=binding, min_item_count=minimum,
                               max_item_count=maximum, description=self._xsd_description(element),
                               xml_wire=wire, is_null_allowed=nullable)
            name = element.get('name') or element.get('ref') or 'unnamed'
            raw_type = element.get('type', '')
            nested = None
            if raw_type:
                source, type_name = self._xml_type_reference(
                    element, raw_type, declared, namespace, scopes)
                if source == 'declared':
                    resolved = self._xml_resolve_simple(type_name, owner, pointer, resource,
                                                        declared, namespace, scopes)
                    if resolved is None:
                        locComplex = self._xml_complex_types.get(type_name)
                        if locComplex is None and type_name in self._external_xsd_complex_types:
                            locComplex = self._external_xsd_complex_types[type_name][0]
                        if locComplex is not None and self._is_xml_variant_object(locComplex, resource + pointer):
                            resolved = ResolutionTerminalTypeNode(ResolutionTerminalTypeNodeKind.VARIANT_OBJECT)
                    if resolved is None:
                        resolved = self._xml_imported_collection(type_name, owner, pointer, resource)
                    value = resolved if isinstance(resolved, (ResolutionTerminalTypeNode, CollectionNode)) else TypeNode(
                        type_name, raw_type.rsplit(':', 1)[-1], Origin.NATIVE_DECLARATION,
                        (owner, name), (), None, Resolution.REFERENCE,
                        self._binding(kind, resource, pointer, 'xs:element/@type'))
                else:
                    builtin = self._xsd_scalar(type_name)
                    if builtin is ResolutionTerminalTypeNodeKind.UNKNOWN and type_name not in ('anyType', 'anySimpleType'):
                        raise NotImplementedError(
                            _catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00333__UNSUPPORTED_XSD_BUILT_IN_TYPE_AT, f'{type_name!r}', f'{resource}', f'{pointer}'))
                    value = ResolutionTerminalTypeNode(builtin, "uri-reference" if builtin is ResolutionTerminalTypeNodeKind.URI else "")
            else:
                nested = element.find(XS + 'complexType')
                if nested is None:
                    nested = element.find(XS + 'simpleType')
                value = (self._xml_node(nested, owner, pointer, resource, declared, namespace, scopes)
                         if nested is not None else ResolutionTerminalTypeNode(ResolutionTerminalTypeNodeKind.UNKNOWN))
            markers = element.findall(XS + 'annotation/' + XS + 'appinfo/' + _BUSINESS_PARENT_XML.rsplit('}', 1)[0] + '}' + "x-algites-defscodegen-variant-schema-binding")
            if markers:
                if len(markers) != 1 or not isinstance(value, ResolutionTerminalTypeNode) or value.resolution_terminal_type_node_kind is not ResolutionTerminalTypeNodeKind.VARIANT_OBJECT:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00197__EXPECTED_INLINE_SCHEMA_MAPPING_AT, resource + pointer + '/variant-schema-binding'))
                value = replace(value, format=_variant_binding_format(dict(markers[0].attrib), resource + pointer))
            scoped_keys = []
            if key_nodes:
                # xs:key and xs:unique constrain an *occurrence* of this element,
                # never the nominal complex type referred to by its @type.
                # Read the declaration solely to validate the selector. Do not
                # replace `value` or emit a synthetic clone of the shared TYPE.
                validation_group = value if isinstance(value, (ElementList, CollectionNode)) else None
                if isinstance(value, TypeNode):
                    declaration = self._xml_complex_types.get(value.identity)
                    if declaration is not None:
                        validation_group = self._xml_node(
                            declaration, owner, pointer + '/@type', resource,
                            declared, namespace, scopes)
                    else:
                        imported = self._external_xsd_complex_types.get(value.identity)
                        if imported is not None:
                            declaration, imported_scopes, imported_ns, imported_resource = imported
                            imported_declared = {
                                identity.rsplit('}', 1)[-1]
                                for identity in self._external_xsd_complex_types
                                if identity.startswith('{' + imported_ns + '}')}
                            validation_group = self._xml_node(
                                declaration, owner, pointer + '/@type', imported_resource,
                                imported_declared, imported_ns, imported_scopes)
                if not isinstance(validation_group, (ElementList, CollectionNode)):
                    raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00308__LOCAL_XSD_KEYS_REQUIRE_A_RESOLVED_OBJECT_TYPE_AT, str(resource), str(pointer), str(raw_type)))
                for key_index, constraint in enumerate(key_nodes):
                    identifier = constraint.get('name', '')
                    selector_nodes = constraint.findall(XS + 'selector')
                    fields = constraint.findall(XS + 'field')
                    if len(selector_nodes) != 1 or not fields or not identifier:
                        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00334__XSD_KEY_UNIQUE_REQUIRES_A_NAME_SELECTOR_AND_FIELDS, str(resource), str(pointer)))
                    selector = selector_nodes[0].get('xpath', '')
                    if not selector or any(not field.get('xpath') for field in fields):
                        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00335__MISSING_XSD_KEY_XPATH_AT, str(resource), str(pointer)))
                    selected = selector.removeprefix('./')
                    # XPath prefixes are expanded using the namespace scope
                    # of the selector declaration, not by silently stripping
                    # lexical prefixes. Reject axes/predicates and mismatches.
                    if '/' in selected or '[' in selected or '*' in selected or '(' in selected:
                        raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00336__UNSUPPORTED_XSD_KEY_XPATH_SELECTOR_AT, str(selector), str(resource), str(pointer)))
                    if ':' in selected:
                        prefix, local = selected.split(':', 1)
                        uri = scopes.get(id(selector_nodes[0]), scopes.get(id(constraint), {})).get(prefix)
                        if not uri or not local:
                            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00342__UNBOUND_XSD_KEY_SELECTOR_PREFIX_AT, str(selector), str(resource), str(pointer)))
                    else:
                        local, uri = selected, ''
                    candidates = (validation_group,) if isinstance(validation_group, CollectionNode) else validation_group.children
                    matches = [child for child in candidates
                               if (isinstance(child, CollectionNode) or
                                   isinstance(child, Element) and isinstance(child.structure, CollectionNode)
                                   and child.structure.xml_wire is None)
                               and (child.xml_wire.local_name if child.xml_wire else child.name) == local
                               and (child.xml_wire.namespace_uri if child.xml_wire else '') == uri]
                    if len(matches) != 1:
                        raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00337__XSD_KEY_SELECTOR_MUST_TARGET_EXACTLY_ONE_DIRECTLY_REPEATED, str(selector), str(resource), str(pointer)))
                    selected_member = matches[0]
                    selected_collection = selected_member.structure if isinstance(selected_member, Element) else selected_member
                    if (constraint.tag == XS + 'unique' and len(fields) == 1
                            and fields[0].get('xpath') == '.'):
                        if not isinstance(selected_collection.item, (ResolutionTerminalTypeNode, EnumNode)):
                            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00346__UNSUPPORTED_XSD_KEY_FIELD_XPATH, '.'))
                        if isinstance(value, CollectionNode):
                            value = replace(value, unique_items=True)
                            validation_group = value
                        elif isinstance(value, ElementList):
                            value = replace(value, children=tuple(
                                replace(child, structure=replace(selected_collection, unique_items=True)) if child is selected_member else child
                                for child in value.children))
                            validation_group = value
                        elif not selected_collection.unique_items:
                            # A nominal shared type cannot be changed by one occurrence.
                            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00346__UNSUPPORTED_XSD_KEY_FIELD_XPATH, '.'))
                        continue
                    resolved_fields = []
                    for field in fields:
                        xpath = field.get('xpath')
                        current = selected_collection.item
                        canonical_path = []
                        for index, step in enumerate(xpath.removeprefix('./').split('/')):
                            attribute = step.startswith('@')
                            qname = step[1:] if attribute else step
                            if not re.fullmatch(r'(?:[A-Za-z_][\w.-]*:)?[A-Za-z_][\w.-]*', qname):
                                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00346__UNSUPPORTED_XSD_KEY_FIELD_XPATH, str(xpath)))
                            prefix, sep, local_name = qname.rpartition(':')
                            uri = scopes.get(id(field), {}).get(prefix) if sep else ''
                            if uri is None:
                                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00347__UNBOUND_XSD_KEY_FIELD_PREFIX, str(xpath)))
                            available = self._xml_key_fields(current, owner, pointer + '/@keytype', resource, declared, namespace, scopes, set())
                            candidates = [child for child in available if child.xml_wire is not None
                                          and child.xml_wire.local_name == local_name
                                          and child.xml_wire.namespace_uri == uri
                                          and child.xml_wire.value_kind == ('ATTRIBUTE' if attribute else 'ELEMENT')]
                            if len(candidates) != 1:
                                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00349__UNRESOLVED_OR_AMBIGUOUS_XSD_KEY_FIELD_XPATH, str(xpath), str(identifier), str(resource), str(pointer), str(step), str(uri), str(len(candidates))))
                            child = candidates[0]
                            canonical_path.append(('@' if attribute else '') + child.name)
                            current = child.structure
                        resolved_fields.append('/'.join(canonical_path))
                    scoped_keys.append(KeyDefinition(
                        identifier, selected_collection.name if isinstance(value, CollectionNode) else selected_member.name,
                        pointer + '/' + constraint.tag[len(XS):] + '/' + str(key_index),
                        tuple(resolved_fields),
                        constraint.tag == XS + 'key'))
                if len(scoped_keys) != len({key.identifier for key in scoped_keys}):
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00309__REPEATED_XSD_KEY_IDENTITY_WITHIN, str(resource), str(pointer)))
                if isinstance(value, CollectionNode) and scoped_keys:
                    value = replace(value, key_definitions=value.key_definitions + tuple(scoped_keys))
                    scoped_keys = []
            if nested is not None and isinstance(value, (ElementList, EnumNode)):
                repeated = self._xml_occurs(element.get('maxOccurs', '1'), pointer, True) not in (0, 1)
                value = self._synthetic(owner, name, pointer,
                    self._anonymous_type_role(value, repeated), value, kind, resource,
                    explicit_name=_xml_synthetic_name(nested, _SYNTHETIC_TYPE_NAME, None, pointer))
                value = replace(value, inherit_nongenerated_business_parent_interface=_xml_business_parent(nested) or _xml_business_parent(element))
            minimum = self._xml_occurs(element.get('minOccurs', '1'), pointer, False)
            maximum = self._xml_occurs(element.get('maxOccurs', '1'), pointer, True)
            wire = self._xml_wire(element, name, namespace, 'ELEMENT')
            if maximum == -1 or maximum > 1:
                if nullable:
                    raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00310__NILLABLE_REPEATED_XSD_ITEMS_REQUIRE_PER_ITEM_NULLABILITY_AT, str(pointer)))
                if scoped_keys:
                    raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00311__CONTEXTUAL_XSD_KEYS_ON_A_REPEATED_OWNER_ELEMENT_REQUIRE, str(resource), str(pointer)))
                if 'default' in element.attrib or 'fixed' in element.attrib:
                    raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00312__XML_REPEATED_ELEMENT_DEFAULTS_FIXED_REQUIRE_PER_ITEM_METADATA, str(pointer)))
                return self._xml_collection_member(name, value, minimum, maximum, resource, pointer, 'xs:element', wire=wire, description=self._xsd_description(element), unique=self._xml_unique_items(element))
            return Element(name, value, key_definitions=tuple(scoped_keys),
                           source_bindings=self._binding(kind, resource, pointer, 'xs:element'),
                           min_item_count=minimum, max_item_count=maximum, description=self._xsd_description(element),
                           xml_wire=wire, is_null_allowed=nullable, **self._xml_default(element, value))
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00178__UNSUPPORTED_XML_SCHEMA_NODE, str(tag)))

    def _xml_unique_items(self, element):
        tag = '{https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/tool/codegen/defs/xmlmetadef/annotations/collection-annotations_1.xmlmetadef.xsd}x-algites-defscodegen-collection-unique-items'
        values = element.findall(XS + 'annotation/' + XS + 'appinfo/' + tag)
        if not values:
            return False
        if len(values) != 1 or (values[0].text or '').strip() not in ('true', 'false', '1', '0'):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00225__INVALID_COLLECTION_UNIQUE_ITEMS_ANNOTATION))
        return values[0].text.strip() in ('true', '1')

    def _xml_wire(self, element, name, target_namespace, kind):
        """Resolve local element/attribute wire QName from schema form defaults."""
        default = self._xml_element_form if kind == 'ELEMENT' else self._xml_attribute_form
        form = element.get('form', default)
        if form not in ('qualified', 'unqualified'):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00226__INVALID_XML_FORM_FOR, str(name), str(form)))
        return XmlWire(target_namespace if form == 'qualified' else '', name, kind)

    @staticmethod
    def _xsd_description(element):
        """Return the original xs:documentation content, not annotation markup."""
        node = element.find(XS + 'annotation/' + XS + 'documentation')
        return ''.join(node.itertext()).strip() if node is not None else ''

    @staticmethod
    def _xml_occurs(value, pointer, upper):
        """Parse XSD occurrence bound, preserving its unbounded sentinel."""
        if value == 'unbounded' and upper:
            return -1
        if not value.isdigit():
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00227__INVALID_XSD_OCCURRENCE_VALUE_AT, f'{pointer}', f'{value!r}'))
        return int(value)

    @staticmethod
    def _xsd_scalar(name):
        # Only a local name already resolved to the XML Schema namespace.
        t = name or ''
        if t == 'anyURI':
            return ResolutionTerminalTypeNodeKind.URI
        if t in ('string', 'normalizedString', 'token', 'date', 'dateTime'):
            return ResolutionTerminalTypeNodeKind.STRING
        if t in ('int', 'integer', 'long', 'short', 'positiveInteger', 'nonNegativeInteger'):
            return ResolutionTerminalTypeNodeKind.INTEGER
        if t in ('decimal', 'float', 'double'):
            return ResolutionTerminalTypeNodeKind.NUMBER
        if t == 'boolean':
            return ResolutionTerminalTypeNodeKind.BOOLEAN
        if t == 'anyType':
            return ResolutionTerminalTypeNodeKind.VARIANT_VALUE
        if t == 'anySimpleType':
            return ResolutionTerminalTypeNodeKind.VARIANT_SCALAR
        return ResolutionTerminalTypeNodeKind.UNKNOWN
