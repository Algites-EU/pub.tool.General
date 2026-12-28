"""Fail-closed Java/Python contract emitter for the validated canonical Defs graph.

This emitter is independent of ``defs.old``. Output identities and file stems are
provided by the caller's selected naming catalog, rather than inferred from the
source spelling. The caller owns writing to *.gen and the generated-file manifest.

Only explicitly handled canonical structures can be emitted. An unsupported
shape raises an error *before* any source files are returned, preventing partial
or misleading contracts. This is the first native production-emission slice,
not a replacement for all supported shapes in the historical Defs Codegen.
"""
from __future__ import annotations

from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_fatal as _catalog_fatal

from eu.algites.tool.codegen.defs.impl.standard.ais_defs_codegen_diagnostic_ids import AIsDefsCodegenDiagnosticIds
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text as _catalog_text, catalog_validation as _catalog_validation

from .canonical_identity_index import TypeIdentityKey

from dataclasses import dataclass
import keyword
import json
import re
from collections.abc import Mapping, Sequence

from eu.algites.tool.codegen.common.naming_profiles import AIcdCodegenNamingProfile
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    replace,
    AIcgdElement_1 as Element,
    AIcgdElementList_1 as ElementList,
    AIcgdCollectionNode_1 as CollectionNode,
    AIcgdMap_1 as MapNode,
    AIcgdResolutionTerminalTypeNode_1 as ResolutionTerminalTypeNode,
    AIcgdEnum_1 as EnumNode,
    AIcgdType_1 as TypeNode,
    AIngComposition_1 as Composition,
    AIngResolutionState_1 as Resolution,
    AIngResolutionTerminalTypeNodeKind_1 as ResolutionTerminalTypeNodeKind,
    AIngMapKind_1 as MapKind,
    AIngElementKind_1 as ElementKind,
    AIngSourceInputKind_1 as SourceKind,
)

_JAVA_IDENTIFIER = re.compile(r'[A-Za-z_$][A-Za-z0-9_$]*\Z')
_PY_IDENTIFIER = re.compile(r'[A-Za-z_][A-Za-z0-9_]*\Z')
_JAVA_RESERVED = frozenset('abstract assert boolean break byte case catch char class const continue default do double else enum extends final finally float for goto if implements import instanceof int interface long native new package private protected public return short static strictfp super switch synchronized this throw throws transient try void volatile while true false null record sealed permits var yield'.split())
_PY_RESERVED = frozenset(keyword.kwlist)
_JAVA_SCALAR = {ResolutionTerminalTypeNodeKind.URI: 'java.net.URI', ResolutionTerminalTypeNodeKind.STRING: 'String', ResolutionTerminalTypeNodeKind.INTEGER: 'Long',
                ResolutionTerminalTypeNodeKind.NUMBER: 'Double', ResolutionTerminalTypeNodeKind.BOOLEAN: 'Boolean',
                ResolutionTerminalTypeNodeKind.VARIANT_OBJECT: 'eu.algites.lib.data.dataobject.AIiVariantDataObject',
                ResolutionTerminalTypeNodeKind.VARIANT_SCALAR: 'eu.algites.lib.common.scalar.AIiVariantScalar',
                ResolutionTerminalTypeNodeKind.VARIANT_VALUE: 'eu.algites.lib.data.dataobject.AIiVariantValue'}
_PY_SCALAR = {ResolutionTerminalTypeNodeKind.URI: 'AIcUri', ResolutionTerminalTypeNodeKind.STRING: 'str', ResolutionTerminalTypeNodeKind.INTEGER: 'int',
              ResolutionTerminalTypeNodeKind.NUMBER: 'float', ResolutionTerminalTypeNodeKind.BOOLEAN: 'bool',
              ResolutionTerminalTypeNodeKind.VARIANT_OBJECT: 'AIiVariantDataObject', ResolutionTerminalTypeNodeKind.VARIANT_SCALAR: 'AIiVariantScalar', ResolutionTerminalTypeNodeKind.VARIANT_VALUE: 'AIiVariantValue'}


def _identifier(value: str, target: str) -> str:
    """Check a catalog-derived identifier rather than silently rewriting it."""
    regex, reserved = (_JAVA_IDENTIFIER, _JAVA_RESERVED) if target == 'java' else (_PY_IDENTIFIER, _PY_RESERVED)
    if not isinstance(value, str) or not regex.fullmatch(value) or value in reserved:
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00360__INVALID_NAMING_CATALOG_IDENTIFIER, f'{target}', f'{value!r}'))
    return value


def _java_doc(value: str) -> str:
    """Escape schema documentation for safe Javadoc text nodes."""
    escaped = (value.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')
               .replace('*/', '* /').replace('\n', ' ').replace('\r', ' '))
    return ''.join(f'[U+{ord(char):04X}]' if ord(char) < 32 and char != '\t'
                   else char for char in escaped)


def _py_doc(value: str) -> str:
    """Escape source documentation embedded inside Python docstrings."""
    return ' '.join(value.replace('\\', '\\\\').replace('"""', '\\"\\"\\"').split())


def _enum_literal(wire: str, kind: ResolutionTerminalTypeNodeKind, target: str) -> str:
    """Return a lossless, strictly validated scalar enum constant literal.

    Arbitrary-precision integers use BigInteger/int rather than Java Long.
    Floating enum values remain unsupported until exact decimal parsing is
    available throughout both source frontends.
    """
    if kind is ResolutionTerminalTypeNodeKind.URI:
        from eu.algites.lib.common.techbase.scalar.aic_uri import AIcUri
        AIcUri(wire)
        return f"java.net.URI.create({_java_string(wire)})" if target == "java" else f"AIcUri({wire!r})"
    if kind is ResolutionTerminalTypeNodeKind.STRING:
        return _java_string(wire) if target == 'java' else repr(wire)
    if kind is ResolutionTerminalTypeNodeKind.INTEGER:
        if not re.fullmatch(r'0|-?[1-9][0-9]*', wire):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00367__INVALID_INTEGER_ENUM_LEXICAL_VALUE, f'{wire!r}'))
        return (f'new java.math.BigInteger({_java_string(wire)})' if target == 'java'
                else wire)
    if kind is ResolutionTerminalTypeNodeKind.BOOLEAN:
        if wire not in ('true', 'false'):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00368__INVALID_BOOLEAN_ENUM_LEXICAL_VALUE, f'{wire!r}'))
        return wire if target == 'java' else wire.title()
    raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00359__EXACT_NUMERIC_ENUM_REPRESENTATION_UNSUPPORTED, f'{kind.value}'))


def _java_string(value: str) -> str:
    """Emit a Java quoted string without permitting control-character injection."""
    escaped = []
    for char in value:
        code = ord(char)
        if char == '\\': escaped.append('\\\\')
        elif char == '"': escaped.append('\\"')
        elif char == '\n': escaped.append('\\n')
        elif char == '\r': escaped.append('\\r')
        elif char == '\t': escaped.append('\\t')
        elif code < 32: escaped.append(f'\\{code:03o}')
        else: escaped.append(char)
    return '"' + ''.join(escaped) + '"'


_XML_NAME = re.compile(r'[A-Za-z_][A-Za-z0-9_-]*\Z')


def _indexed_paths(collection: CollectionNode, types: Mapping[str, TypeNode], resolver=None) -> tuple[tuple[str, tuple[str, ...], bool], ...]:
    """Resolve the safe direct-selector / child-axis subset of xs:key and xs:unique.

    The runtime consumes *semantic* dot-separated field paths, not XPath. Do
    not guess namespace bindings, descendant selectors, wildcards or predicates.
    Those require a namespace-aware resolver before emitting a runtime index.
    """
    if not collection.key_definitions:
        return ()
    if (collection.min_item_count, collection.max_item_count) != (0, -1):
        raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00361__INDEXED_LIST_CARDINALITY_IS_NOT_YET_ENFORCEABLE, str(collection.name)))
    if not isinstance(collection.item, TypeNode):
        raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00362__INDEXED_LIST_ELEMENTS_MUST_BE_NAMED_TYPES, str(collection.name)))
    from .canonical_model_resolver import AIcDefsCodegenCanonicalModelResolver
    resolver = resolver or AIcDefsCodegenCanonicalModelResolver(types.values())
    def validate(path, *, attribute_field=False):
        current = collection.item
        for index, segment in enumerate(path.split('.')):
            group = resolver.resolve_structure(current)
            if not isinstance(group, ElementList) or group.composition == Composition.CHOICE:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00383__INDEXED_LIST_FIELD_PATH_TRAVERSES_A_NON_OBJECT, str(path)))
            matches = [node for node in resolver.effective_fields(current)
                       if node.name == segment]
            if len(matches) != 1:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00384__UNRESOLVED_OR_AMBIGUOUS_INDEXED_LIST_FIELD_PATH, str(path)))
            current = matches[0].structure
            if index == len(path.split('.')) - 1:
                wire = matches[0].xml_wire
                if attribute_field:
                    if wire is None or wire.value_kind != 'ATTRIBUTE':
                        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00431__XPATH_ATTRIBUTE_PATH_DOES_NOT_SELECT_AN_XML_ATTRIBUTE, str(path)))
                elif wire is not None and wire.value_kind == 'ATTRIBUTE':
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00432__XPATH_ELEMENT_PATH_MUST_USE_FOR_AN_XML_ATTRIBUTE, str(path)))
                leaf = resolver.resolve_structure(current)
                if not isinstance(leaf, (ResolutionTerminalTypeNode, EnumNode)) or (
                    isinstance(leaf, ResolutionTerminalTypeNode) and leaf.resolution_terminal_type_node_kind in (ResolutionTerminalTypeNodeKind.UNKNOWN, ResolutionTerminalTypeNodeKind.NULL)):
                    raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00411__INDEXED_LIST_KEY_MUST_RESOLVE_TO_A_TYPED_SCALAR, str(path)))
                virtual_map_key = any(
                    binding.representation_kind == 'synthetic_map_key'
                    for bindings in matches[0].source_bindings.values()
                    for binding in bindings)
                if virtual_map_key and (
                    isinstance(leaf, ResolutionTerminalTypeNode) and leaf.resolution_terminal_type_node_kind is not ResolutionTerminalTypeNodeKind.STRING or
                    isinstance(leaf, EnumNode) and leaf.base_scalar_type is not ResolutionTerminalTypeNodeKind.STRING
                ):
                    raise NotImplementedError(
                        _catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00412__JSON_YAML_PROPERTYNAMES_KEYS_MUST_RESOLVE_TO_STRING_OR, str(path)))

    indexed = []
    for key in collection.key_definitions:
        if key.selector.removeprefix('./') != collection.name:
            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00369__INDEXED_LIST_SELECTOR_MUST_TARGET_EXACTLY_ITS_OWN_DIRECT, str(key.selector)))
        if not key.fields:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00370__INDEXED_LIST_KEY_REQUIRES_AT_LEAST_ONE_FIELD, str(key.identifier)))
        normalized = []
        for path in key.fields:
            raw = path.removeprefix('./')
            fragments = raw.split('/')
            if not fragments or any(not fragment for fragment in fragments):
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00385__UNSUPPORTED_INDEXED_LIST_XPATH, str(path)))
            names = []
            attribute_field = False
            for index, fragment in enumerate(fragments):
                if fragment.startswith('@'):
                    if index != len(fragments) - 1:
                        raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00433__XML_ATTRIBUTE_XPATH_MUST_BE_TERMINAL, str(path)))
                    attribute_field = True
                    fragment = fragment[1:]
                if not _XML_NAME.fullmatch(fragment):
                    raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00413__NAMESPACE_PREDICATE_AXIS_IN_INDEXED_LIST_XPATH_REQUIRES_A, str(path)))
                names.append(fragment)
            normalized_path = '.'.join(names)
            validate(normalized_path, attribute_field=attribute_field)
            normalized.append(normalized_path)
        if len(set(normalized)) != len(normalized):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00371__DUPLICATE_NORMALIZED_KEY_FIELD_IN, str(key.identifier)))
        indexed.append((key.identifier, tuple(normalized), key.required))
    return tuple(indexed)


def _scoped_index_paths(element: Element, types: Mapping[str, TypeNode], resolver=None
                        ) -> tuple[tuple[str, str, tuple[str, ...], bool], ...]:
    """Validate an occurrence-scoped index against its referenced nominal TYPE.

    Key metadata stays on the referencing ELEMENT, never on a clone or a
    mutation of the shared TYPE. The selected COLLECTION is inspected without
    changing the canonical model; field XPath is normalized using the same
    strict rules as an ordinary indexed COLLECTION.
    """
    if not element.key_definitions:
        return ()
    if not isinstance(element.structure, TypeNode):
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00363__SCOPED_XSD_INDEXES_REQUIRE_AN_OBJECT_TYPE, str(element.name)))
    identity = element.structure.target_identity or element.structure.identity
    if identity not in types:
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00364__UNRESOLVED_INDEXED_XSD_CONTAINER_TYPE_AT, str(identity), str(element.name)))
    group = types[identity].structure
    if not isinstance(group, ElementList):
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00365__SCOPED_XSD_INDEX_OWNER_IS_NOT_AN_OBJECT_TYPE, str(identity)))
    entries = []
    for key in element.key_definitions:
        selector = key.selector.removeprefix('./')
        candidates = [c.structure if isinstance(c, Element) else c for c in group.children
                      if (isinstance(c, CollectionNode) or
                          isinstance(c, Element) and isinstance(c.structure, CollectionNode))
                      and c.name == selector]
        if len(candidates) != 1:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00372__UNRESOLVED_SCOPED_XSD_KEY_SELECTOR_IN, str(key.selector), str(identity)))
        candidate = replace(candidates[0], name=selector, key_definitions=(key,))
        for name, fields, required in _indexed_paths(candidate, types, resolver):
            entries.append((selector, name, fields, required))
    return tuple(entries)



def _embedded_formats(member, owner):
    """Resolve wire placement from grouped source bindings, not semantic field names."""
    if isinstance(member, CollectionNode):
        # Repeated XML compositor has no enclosing element. JSON arrays retain
        # their named property even when their items are the same nominal CHOICE.
        if member.xml_wire is None and isinstance(member.item, TypeNode):
            if any(b.representation_kind == 'embedded_group'
                   for b in member.item.source_bindings.get(SourceKind.XMLDEFS, ())):
                return ('xml',)
        return ()
    if not isinstance(member, Element):
        return ()
    kinds = {kind for kind, bindings in member.source_bindings.items()
             if any(b.representation_kind == 'embedded_group' for b in bindings)}
    if not kinds and member.element_kind is ElementKind.EMBEDDED:
        kinds = set(member.source_bindings or owner.source_bindings)
    return tuple(fmt for kind, fmt in ((SourceKind.JSONDEFS, 'json'),
                 (SourceKind.YAMLDEFS, 'yaml'), (SourceKind.XMLDEFS, 'xml')) if kind in kinds)


def _embedding_annotations(member, owner, language):
    rows = []
    for fmt in _embedded_formats(member, owner):
        title = fmt.title()
        if language == 'java':
            rows.append(f'    @eu.algites.lib.data.dataobject.{fmt}defs.AIaDataObjectField{title}Schema(embedded = true)\n')
        else:
            rows.append(f'    @AIaDataObjectField{title}Schema(embedded=True)\n')
    return rows


@dataclass(frozen=True)
class AIcdDefsCodegenEmissionName:
    """Catalog-resolved output names for one canonical declaration.

    ``java_type`` and ``python_type`` must be valid unique identifiers.
    ``python_module`` is an explicit module stem, excluding the ``.py`` suffix.
    """
    java_type: str
    python_type: str
    python_module: str
    subpackage: str = ""
    representative: str = ""


@dataclass(frozen=True)
class AIcdDefsCodegenEmittedFile:
    """One complete generated source with repository-relative destination."""
    language: str
    relative_path: str
    content: str
    type_identity: TypeIdentityKey | None
    declaration: TypeNode
    identities: tuple[TypeIdentityKey, ...] = ()

    def __post_init__(self):
        if not self.identities and self.type_identity is not None:
            object.__setattr__(self, "identities", (self.type_identity,))


class AIcDefsCodegenCanonicalSourceEmitter:
    """Generates independent Java/Python Defs *interfaces* from linked model types.

    The generator does not create runtime SDO classes. It translates only a
    restricted, validated local-key subset to Java annotations and Python key
    metadata; more general identity constraints are rejected. Actual member
    methods are derived from the selected
    Common naming profile. Every output type name comes from the external
    catalog; collisions are errors. This function is pure: no files are written.
    """

    def __init__(self, naming: AIcdCodegenNamingProfile,
                 output_names: Mapping[str, AIcdDefsCodegenEmissionName], package_name: str,
                 output_naming_convention: str = '',
                 external_parents: Mapping[str, Mapping[str, str]] | None = None,
                 schema_urls: Mapping[tuple[SourceKind, str], str] | None = None,
                 common_output_names: Mapping[str, AIcdDefsCodegenEmissionName] | None = None,
                 common_projection: bool = False,
                 source_representations: Mapping[SourceKind, TypeNode] | None = None,
                 qualified_references: bool = False,
                 business_parents: Mapping[str, tuple[str, str]] | None = None,
                 target_language: str = '', resolver=None):
        """Bind an explicitly resolved naming profile, type map, and Java package."""
        if not isinstance(naming, AIcdCodegenNamingProfile):
            raise TypeError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00373__AN_EXPLICIT_COMMON_DEFS_NAMING_PROFILE_IS_REQUIRED))
        if not package_name or not all(_JAVA_IDENTIFIER.fullmatch(segment)
                                       and segment not in _JAVA_RESERVED
                                       for segment in package_name.split('.')):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00374__AN_EXPLICIT_VALID_JAVA_PACKAGE_NAME_IS_REQUIRED))
        self.resolver = resolver
        self.naming = naming
        self.business_parents = dict(business_parents or {})
        self.target_language = target_language
        self.output_names = dict(output_names)
        self.package_name = package_name
        self.output_naming_convention = output_naming_convention
        self.external_parents = dict(external_parents or {})
        self.schema_urls = dict(schema_urls or {})
        self.common_output_names = dict(common_output_names or {})
        self.common_projection = common_projection
        self.source_representations = dict(source_representations or {})
        self.qualified_references = qualified_references or any(s.subpackage for s in self.output_names.values())
        self._scoped_index_targets: frozenset[tuple[str, str]] = frozenset()

    def _package(self, symbol):
        return self.package_name + ('.' + symbol.subpackage if symbol.subpackage else '')

    def _java_ref(self, identity):
        symbol = self.output_names[identity]
        # A move may require references from or to the base package. Use fully
        # qualified names throughout that emission, avoiding Java import ambiguity.
        return (self._package(symbol) + '.' + symbol.java_type
                if self.qualified_references else symbol.java_type)

    def _python_ref(self, symbol):
        return (symbol.python_type + '_' + symbol.subpackage
                if symbol.subpackage else symbol.python_type)

    def _python_module(self, symbol):
        return self._package(symbol) + '.' + symbol.python_module

    def _python_import(self, symbol):
        if self.qualified_references:
            alias = self._python_ref(symbol)
            return (f'from {self._python_module(symbol)} import {symbol.python_type}'
                    + (f' as {alias}' if alias != symbol.python_type else '') + '\n')
        return f'from .{symbol.python_module} import {symbol.python_type}\n'

    def _alias_identities(self, node):
        return sorted(key for key, symbol in self.output_names.items()
                      if symbol.representative == node.identity)

    def with_source_representations(self, sources: Mapping[SourceKind, TypeNode],
                                    schema_urls: Mapping[tuple[SourceKind, str], str]):
        """Return an isolated emitter with the dialects contributing one contract."""
        result = AIcDefsCodegenCanonicalSourceEmitter(
            self.naming, self.output_names, self.package_name,
            output_naming_convention=self.output_naming_convention,
            external_parents=self.external_parents,
            schema_urls=schema_urls,
            common_output_names=self.common_output_names,
            common_projection=self.common_projection,
            source_representations=sources, qualified_references=self.qualified_references,
            business_parents=self.business_parents, target_language=self.target_language, resolver=self.resolver)
        # Shared type rendering must retain indexes discovered on referencing
        # elements during render().  Rebinding the format metadata must not
        # erase the selected list signatures (AIiMultiMappedList in Java/Python).
        result._scoped_index_targets = self._scoped_index_targets
        return result

    def _format_schema_id(self, node, kind):
        key = self.resolver.identity_key(node.identity) if self.resolver else None
        if key is None:
            return node.identity
        schema = key.schema_identity
        identifier = '.'.join((*schema.schema_path_components, schema.schema_name))
        pointers = {binding.source_pointer for binding in node.source_bindings.get(kind, ())}
        if '#' in pointers:
            return identifier
        if len(pointers) > 1:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00604__CONFLICTING_CANONICAL_IDENTITY,
                                           f'{node.identity}: {pointers}'))
        pointer = next(iter(pointers), '#')
        return identifier + ('' if pointer == '#' else pointer)

    @staticmethod
    def _resolve_external_contract(a_contracts, a_alias, a_identity):
        """Resolve the structured canonical identity, including through a source alias."""
        direct = a_contracts.get(a_alias)
        key = a_identity if a_identity is not None else direct.get('identity') if direct else None
        if key is None:
            return None
        from .canonical_identity_index import normalize_type_keys
        matching_keys = [key]
        matches = []
        for contract in a_contracts.values():
            if contract.get('identity') == key:
                matching_keys.append(contract['identity'])
                if contract not in matches:
                    matches.append(contract)
        normalized = normalize_type_keys(matching_keys)
        if len(matches) > 1:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00604__CONFLICTING_CANONICAL_IDENTITY,
                                           f'{key}: {matches}'))
        if matches:
            return {**matches[0], "identity": normalized[0]}
        return None

    def _external_contract(self, a_alias):
        return self._resolve_external_contract(self.external_parents, a_alias,
            self.resolver.identity_key(a_alias) if self.resolver else None)

    def _identity_metadata(self, node, language):
        key = self.resolver.identity_key(node.identity) if self.resolver else None
        if key is None or not any(b.schema_id for values in node.source_bindings.values() for b in values):
            return ''
        return self.identity_metadata(key, language)

    @staticmethod
    def identity_metadata(key, language):
        prefix = key.schema_identity.schema_path_prefix
        if not prefix or not prefix.strip():
            return ''
        if language == 'java':
            return ', schemaPathPrefix = ' + _java_string(prefix)
        return ', schema_path_prefix=' + repr(prefix)

    def _representation(self, node: TypeNode, kind: SourceKind) -> TypeNode:
        """Select the original source TYPE for its independent schema identity."""
        return self.source_representations.get(kind, node)

    def _xml_object_declaration(self, node: TypeNode) -> tuple[str, str, str, str] | None:
        """Read ELEMENT/TYPE identity from XSD provenance, not field metadata.

        XML Schema has distinct global element/type symbol spaces. The
        canonical TypeNode source binding retains the declaration kind; its
        source pointer retains the physical element name when a type with the
        same QName also exists. This needs no new handwritten DTO field.
        """
        bindings = node.source_bindings.get(SourceKind.XMLDEFS, ())
        if not bindings:
            return None
        kinds = {binding.representation_kind for binding in bindings}
        if 'xs:element' in kinds:
            kind = 'ELEMENT'
            elements = {binding.source_pointer.rsplit('/', 1)[-1]
                        for binding in bindings if binding.representation_kind == 'xs:element'}
            if len(elements) != 1:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00386__AMBIGUOUS_GLOBAL_XML_ELEMENT_IDENTITY, str(node.identity)))
            local = next(iter(elements))
        else:
            kind = 'TYPE'
            local = node.identity.rsplit('}', 1)[-1]
        namespace = next((b.schema_id for b in bindings if b.schema_id), '')
        if not namespace and node.identity.startswith('{'):
            namespace = node.identity[1:].split('}', 1)[0]
        if kind == 'TYPE':
            local = bindings[0].source_pointer.rsplit('/', 1)[-1] if namespace else local
        resources = {url for binding in bindings
                     if (url := self.schema_urls.get((SourceKind.XMLDEFS, binding.source_resource), ''))}
        if len(resources) > 1:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00375__CONFLICTING_PUBLISHED_SCHEMA_URLS_FOR, str(node.identity)))
        return kind, namespace, local, next(iter(resources), '')

    def _published_schema_url(self, node: TypeNode, kind: SourceKind) -> str:
        """Find a declaration's own published document URL, not its logical ID.

        Named top-level $defs declarations advertise their exact fragment;
        synthetic nested types must not masquerade as published contracts.
        """
        urls = {url + ('' if binding.source_pointer == '#' else binding.source_pointer)
                for binding in node.source_bindings.get(kind, ())
                if (binding.source_pointer == '#' or
                    re.fullmatch(r'#/(?:\$defs|definitions)/[^/]+', binding.source_pointer))
                if (url := self.schema_urls.get((kind, binding.source_resource), ''))}
        urls.discard('')
        if len(urls) > 1:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00375__CONFLICTING_PUBLISHED_SCHEMA_URLS_FOR, str(node.identity)))
        return next(iter(urls), '')

    def render(self, types: Sequence[TypeNode]) -> tuple[AIcdDefsCodegenEmittedFile, ...]:
        """Render all declarations or raise before returning any partial outputs.

        ``types`` must be the normalized result of a validated canonical
        pipeline. No unresolved symbols, unknown parents, unsupported group
        cardinalities, inline enum, or unhandled union constructs are accepted.
        """
        ordered = self._collect(types)
        selected = set()
        for definition in ordered.values():
            if isinstance(definition.structure, ElementList):
                for child in definition.structure.children:
                    if isinstance(child, Element) and child.key_definitions:
                        identity = (child.structure.target_identity or child.structure.identity)
                        for selector, _, _, _ in _scoped_index_paths(child, ordered, self.resolver):
                            selected.add((identity, selector))
        self._scoped_index_targets = frozenset(selected)
        self._validate_names(ordered)
        if self.common_output_names:
            if set(self.common_output_names) != set(ordered):
                raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00043__COMMON_NAMES_MUST_COVER_EVERY_CANONICAL_DECLARATION, ())
            if any(((not self.output_names[key].java_type.startswith('AIxUnused') and
                     self.common_output_names[key].java_type == self.output_names[key].java_type) or
                    (not self.output_names[key].python_module.startswith('aix_unused_') and
                     self.common_output_names[key].python_module == self.output_names[key].python_module))
                   for key, node in ordered.items() if not isinstance(node.structure, EnumNode)):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00387__COMMON_AND_SOURCE_SPECIFIC_INTERFACES_MUST_USE_DIFFERENT_CATALOG))
            shared_emitter = AIcDefsCodegenCanonicalSourceEmitter(
                self.naming, self.common_output_names, self.package_name,
                external_parents=self.external_parents,
                common_projection=True, business_parents=self.business_parents,
                target_language=self.target_language, resolver=self.resolver)
            shared = shared_emitter.render(types)
        else:
            shared = ()
        choice_parents = self._choice_parents(ordered)
        outputs = []
        for node in ordered.values():
            if isinstance(node.structure, ResolutionTerminalTypeNode) and node.structure.resolution_terminal_type_node_kind is ResolutionTerminalTypeNodeKind.UNKNOWN:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00395__UNKNOWN_TYPE_CANNOT_BE_EMITTED_AS_A_PUBLIC, str(node.identity), self.target_language or 'Java/Python'))
            if node.inherit_nongenerated_business_parent_interface:
                if not isinstance(node.structure, ElementList) or node.identity in choice_parents or node.structure.composition == Composition.CHOICE:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00300__BUSINESS_PARENT_REQUIRES_A_NOMINAL_DATAOBJECT_INTERFACE, str(node.identity)))
                if node.identity not in self.business_parents:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00414__MISSING_BUSINESS_PARENT_NAMING_CONVENTION_FOR, str(node.identity)))
            if self.common_projection and isinstance(node.structure, EnumNode):
                continue  # Enums are shared value types, not nominal DataObjects.
            # A named JSON/YAML array or object-keyed collection is a TYPE
            # alias for a list-valued field, not a standalone DataObject.
            # Keep the alias in the linker registry to resolve $ref, but do
            # not emit a misleading interface extending a collection.
            if (isinstance(node.structure, CollectionNode) or
                    isinstance(node.structure, ResolutionTerminalTypeNode) and node.structure.resolution_terminal_type_node_kind in _JAVA_SCALAR
                    and node.identity not in choice_parents):
                if node.inherited_from_types:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00415__VALUE_ALIAS_CANNOT_HAVE_DATAOBJECT_PARENTS, str(node.identity)))
                continue
            names = self.output_names[node.identity]
            if names.representative:
                continue
            if self.target_language in ('', 'java'):
                outputs.append(AIcdDefsCodegenEmittedFile('java',
                    self._package(names).replace('.', '/') + '/' + names.java_type + '.java',
                    self._java_source(node, ordered, choice_parents),
                    self.resolver.identity_key(node.identity) if self.resolver else None, node))
            if self.target_language in ('', 'python'):
                outputs.append(AIcdDefsCodegenEmittedFile('python',
                    self._package(names).replace('.', '/') + '/' + names.python_module + '.py',
                    self._python_source(node, ordered, choice_parents),
                    self.resolver.identity_key(node.identity) if self.resolver else None, node))
        return tuple(shared) + tuple(outputs)

    @staticmethod
    def declarations(roots: Sequence[TypeNode]) -> tuple[TypeNode, ...]:
        """Expose ordered declared/synthetic output identities to naming catalogs.

        The naming phase must cover every reachable synthetic TYPE exactly once;
        it must not guess names by inspecting the emitter's generated source text.
        """
        return tuple(AIcDefsCodegenCanonicalSourceEmitter._collect(roots).values())

    @staticmethod
    def _collect(roots: Sequence[TypeNode]) -> dict[str, TypeNode]:
        """Collect explicit and embedded synthetic declarations with cycle guards."""
        found: dict[str, TypeNode] = {}

        def visit(node):
            if isinstance(node, TypeNode):
                if node.resolution_state != Resolution.RESOLVED:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00416__UNRESOLVED_CANONICAL_TYPE, f'{node.identity}'))
                if node.target_identity:
                    return
                prior = found.get(node.identity)
                if prior is not None:
                    if prior != node:
                        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00434__CONFLICTING_NESTED_TYPE_IDENTITY, f'{node.identity}'))
                    return
                found[node.identity] = node
                visit(node.structure)
            elif isinstance(node, ElementList):
                for child in node.children: visit(child)
            elif isinstance(node, Element):
                visit(node.structure)
            elif isinstance(node, CollectionNode):
                visit(node.item)
            elif isinstance(node, MapNode):
                visit(node.key_type)
                visit(node.value_type)
            elif not isinstance(node, (ResolutionTerminalTypeNode, EnumNode)):
                raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00045__UNSUPPORTED_CANONICAL_NODE, (f'{type(node)!r}',))

        for root in roots:
            if not isinstance(root, TypeNode):
                raise TypeError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00388__TOP_LEVEL_DECLARATION_MUST_BE_A_TYPE))
            visit(root)
        if not found:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00376__NO_CANONICAL_SOURCE_TYPES_TO_EMIT))
        return found

    @staticmethod
    def _choice_parents(types: Mapping[str, TypeNode]) -> dict[str, str]:
        """Plan sealed variants before emission; reject non-exclusive/unknown branches.

        Each CHOICE branch must be an independently named synthetic TYPE with an
        unambiguous owner. ResolutionTerminalTypeNode alternatives and bounded single-occurrence
        object alternatives are represented by named, final record variants.
        Any unsupported nested structures fail before rendering.
        """
        parents = {}
        for node in types.values():
            structure = node.structure
            if not isinstance(structure, ElementList) or structure.composition != Composition.CHOICE:
                continue
            if (structure.min_item_count, structure.max_item_count) != (1, 1):
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00389__CHOICE_GROUP_CARDINALITY_UNSUPPORTED, f'{node.identity}'))
            if node.inherited_from_types:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00390__CHOICE_INHERITANCE_UNSUPPORTED, f'{node.identity}'))
            if not structure.children:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00391__EMPTY_CHOICE, f'{node.identity}'))
            for child in structure.children:
                if (not isinstance(child, Element) or not isinstance(child.structure, TypeNode)
                        or child.structure.target_identity or child.min_item_count != 0 or child.max_item_count != 1):
                    raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00417__CHOICE_REQUIRES_NAMED_EXCLUSIVE_VARIANT_AT, f'{node.identity}'))
                variant = child.structure
                if (not isinstance(variant.structure, (ResolutionTerminalTypeNode, ElementList)) or
                        (isinstance(variant.structure, ElementList) and
                         variant.structure.composition not in (Composition.SEQUENCE, Composition.ALL))):
                    raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00418__UNSUPPORTED_CHOICE_VARIANT_AT, f'{variant.identity}'))
                if variant.inherited_from_types or variant.identity not in types:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00419__INVALID_CHOICE_VARIANT, f'{variant.identity}'))
                if variant.identity in parents:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00420__CHOICE_VARIANT_HAS_MULTIPLE_OWNERS, f'{variant.identity}'))
                parents[variant.identity] = node.identity
        return parents

    def _validate_names(self, types: Mapping[str, TypeNode]) -> None:
        """Require exact external naming coverage and reject file collisions."""
        if set(self.output_names) != set(types):
            raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00042__OUTPUT_NAMING_IDENTITIES_DIFFER_FROM_CANONICAL_DECLARATIONS_MISSING_EXTRA, (f'{sorted(set(types) - set(self.output_names))}', f'{sorted(set(self.output_names) - set(types))}'))
        paths = set()
        choices = self._choice_parents(types)
        for node in types.values():
            names = self.output_names[node.identity]
            if not isinstance(names, AIcdDefsCodegenEmissionName):
                raise TypeError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00392__INVALID_RESOLVED_NAMING_FOR, f'{node.identity}'))
            for target, name in (('java', names.java_type), ('python', names.python_type),
                                 ('python', names.python_module)):
                _identifier(name, target)
            # Collection aliases have names for model lookup but produce no files.
            if names.subpackage:
                _identifier(names.subpackage, 'java')
            if names.representative:
                primary = self.output_names.get(names.representative)
                if (primary is None or primary.representative
                        or (primary.java_type, primary.python_type, primary.python_module, primary.subpackage)
                        != (names.java_type, names.python_type, names.python_module, names.subpackage)):
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00421__INVALID_EQUIVALENT_DECLARATION_ALIAS, str(node.identity)))
            elif (not isinstance(node.structure, CollectionNode) and
                  (not isinstance(node.structure, ResolutionTerminalTypeNode) or node.identity in choices)):
                for key in (('java', self._package(names).casefold(), names.java_type.casefold()),
                            ('python', self._package(names).casefold(), names.python_module.casefold())):
                    if key in paths: raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00040__UNRESOLVABLE_SEMANTIC_SUBPACKAGE_COLLISION, (str(node.identity),))
                    paths.add(key)
            for parent in node.inherited_from_types:
                if parent not in types and self._external_contract(parent) is None:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00422__UNRESOLVED_PARENT_OF, f'{parent!r}', f'{node.identity!r}'))

    def _default_enum_type(self, value, types):
        visited = set()
        enum_type = None
        while isinstance(value, TypeNode):
            identity = value.target_identity or value.identity
            if identity in visited or identity not in types:
                break
            visited.add(identity)
            enum_type = types[identity]
            value = enum_type.structure
        return enum_type if isinstance(value, EnumNode) and enum_type is not None and enum_type.identity in self.output_names else None

    def _default_argument(self, value, types, wire: str, type_name: str, target: str) -> str:
        enum_type = self._default_enum_type(value, types)
        if enum_type is not None:
            enumeration = enum_type.structure
            if not any(item.wire_value == wire for item in enumeration.values):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00393__INVALID_ENUM_DEFAULT_AT, f'{wire!r}', f'{enum_type.identity}'))
            role = 'string_enum_item' if enumeration.base_scalar_type in (ResolutionTerminalTypeNodeKind.STRING, ResolutionTerminalTypeNodeKind.URI) else 'non_string_enum_item'
            symbol = _identifier(self.naming.method_name(role, wire), target)
            container = _identifier(self.naming.method_name('const_container_interface', enum_type.name), target)
            constant = _identifier(self.naming.method_name('enum_item_code_constant', symbol), target)
            return f'{type_name}.{container}.{constant}'
        return _java_string(wire) if target == 'java' else repr(wire)

    def _default_collection(self, value, types):
        visited = set()
        while isinstance(value, TypeNode):
            identity = value.target_identity or value.identity
            if identity in visited or identity not in types:
                return None
            visited.add(identity)
            value = types[identity].structure
        return value if isinstance(value, CollectionNode) else None

    def _xml_collection_arguments(self, member, types, target):
        # The field's outer QName and the item's QName are independent.
        collection = self._default_collection(member.structure, types) if isinstance(member, Element) else None
        wire = collection.xml_wire if collection is not None else None
        if wire is None:
            return ''
        if target == 'java':
            return (f', collectionItemElementName = {_java_string(wire.local_name)}'
                    f', collectionItemElementNamespace = {_java_string(wire.namespace_uri)}')
        return (f', collection_item_element_name={wire.local_name!r}'
                f', collection_item_element_namespace={wire.namespace_uri!r}')

    def _default_factory_arguments(self, value, types, wire, type_name, target):
        collection = self._default_collection(value, types)
        if collection is None:
            return 'Scalar', self._default_argument(value, types, wire, type_name, target)
        items = json.loads(wire)
        if collection.key_definitions or not isinstance(items, list) or not all(isinstance(item, str) for item in items):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00377__EXPECTED_LEXICAL_DEFAULTS_FOR_AN_UNINDEXED_LIST))
        item_type = self._typed(collection.item, target, types, 'collection default')
        arguments = ', '.join(self._default_argument(collection.item, types, item, item_type, target) for item in items)
        return 'Collection', arguments

    def _constraint_decorators(self, value, types: Mapping[str, TypeNode], target: str):
        """Resolve canonical facets without guessing method names or losing references."""
        visited = set()
        while isinstance(value, TypeNode):
            identity = value.target_identity or value.identity
            if identity in visited:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00394__RECURSIVE_CONSTRAINED_VALUE, str(identity)))
            visited.add(identity)
            if value.target_identity:
                if self._external_contract(identity) is not None:
                    return ()  # Constraints belong to the existing nominal contract.
                if identity not in types:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00423__UNRESOLVED_CONSTRAINED_VALUE, str(identity)))
                value = types[identity].structure
            else:
                value = value.structure
        result = []
        if isinstance(value, ResolutionTerminalTypeNode):
            if value.resolution_terminal_type_node_kind in (ResolutionTerminalTypeNodeKind.STRING, ResolutionTerminalTypeNodeKind.URI):
                arguments = []
                if value.min_length >= 0: arguments.append(('minLength', 'min_length', value.min_length))
                if value.max_length >= 0: arguments.append(('maxLength', 'max_length', value.max_length))
                if value.pattern: arguments.append(('pattern', 'pattern', value.pattern))
                if value.format: arguments.append(('format', 'format', value.format))
                if arguments:
                    result.append(('String', arguments))
            if value.resolution_terminal_type_node_kind in (ResolutionTerminalTypeNodeKind.INTEGER, ResolutionTerminalTypeNodeKind.NUMBER):
                arguments = []
                for name, py_name in (('minimum', 'minimum'), ('maximum', 'maximum'),
                                      ('multipleOf', 'multiple_of')):
                    raw = getattr(value, py_name)
                    if raw: arguments.append((name, py_name, raw))
                for name, py_name in (('exclusiveMinimum', 'exclusive_minimum'),
                                      ('exclusiveMaximum', 'exclusive_maximum')):
                    if getattr(value, py_name): arguments.append((name, py_name, True))
                if value.format: arguments.append(('format', 'format', value.format))
                if arguments:
                    result.append(('Numeric', arguments))
        elif isinstance(value, CollectionNode):
            arguments = []
            if value.min_item_count > 0: arguments.append(('minItems', 'min_items', value.min_item_count))
            if value.max_item_count >= 0: arguments.append(('maxItems', 'max_items', value.max_item_count))
            if value.unique_items: arguments.append(('uniqueItems', 'unique_items', True))
            if arguments: result.append(('List', arguments))
        elif isinstance(value, ElementList):
            arguments = []
            if value.min_properties >= 0: arguments.append(('minProperties', 'min_properties', value.min_properties))
            if value.max_properties >= 0: arguments.append(('maxProperties', 'max_properties', value.max_properties))
            if arguments: result.append(('Object', arguments))
        output = []
        for category, arguments in result:
            stem = f'AIaDataObjectField{category}Constraints'
            if target == 'java':
                output.append('    @eu.algites.lib.data.dataobject.' + stem + '('
                    + ', '.join(f'{name} = ' + (_java_string(v) if isinstance(v, str)
                        else str(v).lower() if isinstance(v, bool) else str(v))
                        for name, _, v in arguments) + ')\n')
            else:
                output.append('    @' + stem + '('
                    + ', '.join(f'{name}=' + repr(v) for _, name, v in arguments) + ')\n')
        return tuple(output)

    @staticmethod
    def _choice_constraint_imports() -> str:
        """Import the same field constraint decorators used by normal contracts.

        Choice alternatives are immutable records rather than AIiDataObjects, but
        their getters must retain the original schema facet annotations too.

        Returns:
            Python imports for all supported scalar and collection restrictions.
        """
        return ''.join(
            'from eu.algites.lib.data.dataobject.aia_data_object_field_'
            + category.lower() + '_constraints import AIaDataObjectField'
            + category + 'Constraints\n'
            for category in ('String', 'Numeric', 'List', 'Object'))

    def _typed(self, node, target: str, types: Mapping[str, TypeNode],
               containing: str) -> str:
        """Resolve a concrete field type; never emit untyped Object/Any getters."""
        if isinstance(node, TypeNode):
            reference = node.target_identity or node.identity
            if reference not in types:
                external = self._external_contract(reference)
                if external is not None:
                    return external['java' if target == 'java' else 'python_type']
                raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00044__UNKNOWN_REFERENCED_TYPE_INSIDE, (f'{reference!r}', f'{containing}'))
            declaration = types[reference]
            if isinstance(declaration.structure, (CollectionNode, ResolutionTerminalTypeNode)):
                # Resolve a named array/map to its actual collection value;
                # do not reference an artificial collection DataObject.
                return self._typed(declaration.structure, target, types, containing)
            symbol = self.output_names[reference]
            if target == 'java':
                return self._java_ref(reference)
            if containing.startswith(reference + '/'):
                return symbol.python_type
            return self._python_ref(symbol)
        if isinstance(node, ResolutionTerminalTypeNode):
            if node.resolution_terminal_type_node_kind is ResolutionTerminalTypeNodeKind.UNKNOWN:
                raise ValueError(
                    _catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00395__UNKNOWN_TYPE_CANNOT_BE_EMITTED_AS_A_PUBLIC, f'{containing}', f'{target}'))
            mapping = _JAVA_SCALAR if target == 'java' else _PY_SCALAR
            if node.resolution_terminal_type_node_kind not in mapping:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00396__NO_LOSSLESS_SCALAR_FOR_INSIDE, f'{target}', f'{node.resolution_terminal_type_node_kind.value}', f'{containing}'))
            if node.format and node.resolution_terminal_type_node_kind not in (ResolutionTerminalTypeNodeKind.STRING, ResolutionTerminalTypeNodeKind.URI, ResolutionTerminalTypeNodeKind.INTEGER, ResolutionTerminalTypeNodeKind.NUMBER, ResolutionTerminalTypeNodeKind.VARIANT_OBJECT):
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00397__UNSUPPORTED_SCALAR_FORMAT_INSIDE, f'{target}', f'{node.format!r}', f'{containing}'))
            return mapping[node.resolution_terminal_type_node_kind]
        if isinstance(node, CollectionNode):
            _indexed_paths(node, types, self.resolver)
            item = self._typed(node.item, target, types, containing + '/items')
            if node.unique_items:
                kind = 'AIiMultiMappedSet' if node.key_definitions else 'AIiBoundedSet'
                return f'eu.algites.lib.common.set.{kind}<? extends {item}>' if target == 'java' else f'{kind}[{item}]'
            if node.key_definitions:
                return (f'eu.algites.lib.common.list.AIiMultiMappedList<{'? extends ' if target == 'java' else ''}{item}>'
                        if target == 'java' else f'AIiMultiMappedList[{item}]')
            return f'eu.algites.lib.common.list.AIiBoundedList<? extends {item}>' if target == 'java' else f'AIiBoundedList[{item}]'
        if isinstance(node, MapNode):
            if node.map_kind not in (MapKind.COMMON_MAP, MapKind.INTEGRATED_PROPERTY_MAP):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00398__UNSUPPORTED_MAP_KIND_IN, f'{containing}'))
            key = self._typed(node.key_type, target, types, containing + '/key')
            value = self._typed(node.value_type, target, types, containing + '/value')
            if target == 'java' and self.common_projection:
                return f'java.util.Map<? extends {key}, ? extends {value}>'
            return f'java.util.Map<{key}, {value}>' if target == 'java' else f'dict[{key}, {value}]'
        raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00366__UNSUPPORTED_INLINE_INSIDE_LIFT_THE_STRUCTURE_TO_A_NAMED, f'{node.kind.value}', f'{containing}'))

    @staticmethod
    def _variant_nullable(node, name):
        return any(isinstance(child, Element) and child.name == name and child.is_null_allowed
                   for child in node.structure.children)

    @staticmethod
    def _inherits_xml_member(node: TypeNode, name: str) -> bool:
        # Keep the canonical projection for schema comparison, but do not
        # redeclare ordinary inherited getters on an XML-only element.
        if (len(node.inherited_from_types) != 1
                or set(node.source_bindings) != {SourceKind.XMLDEFS}
                or not any(b.representation_kind == 'xs:element'
                           for b in node.source_bindings[SourceKind.XMLDEFS])):
            return False
        return not any(isinstance(c, (Element, CollectionNode)) and c.name == name
                       and (c.key_definitions or isinstance(c, Element)
                            and isinstance(c.structure, CollectionNode) and c.structure.key_definitions)
                       for c in node.structure.children)

    def _fields(self, node: TypeNode, types: Mapping[str, TypeNode], target: str):
        """Lower a SEQUENCE/ALL into read-only typed getter contracts, preserving CHOICE."""
        structure = node.structure
        if not isinstance(structure, ElementList):
            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00378__ONLY_OBJECT_TYPE_OR_TOP_LEVEL_ENUM_IS_CURRENTLY, f'{node.identity}'))
        if structure.composition not in (Composition.SEQUENCE, Composition.ALL):
            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00379__CHOICE_EMISSION_REQUIRES_THE_SEALED_VARIANT_BACKEND, f'{node.identity}'))
        if (structure.min_item_count, structure.max_item_count) != (1, 1):
            raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00380__GROUP_CARDINALITY_REQUIRES_GROUP_AWARE_EMISSION, f'{node.identity}'))
        results = []
        used = set()
        for child in structure.children:
            if isinstance(child, Element):
                if child.max_item_count != 1:
                    raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00424__REPEATED_FIELD_REQUIRES_OCCURRENCE_PRESERVING_EMITTER, f'{node.identity}', f'{child.name}'))
                name, value, minimum, maximum, description = (child.name, child.structure,
                    child.min_item_count, child.max_item_count, child.description)
            elif isinstance(child, CollectionNode):
                # Direct collection members can still occur in existing canonical input.
                # Frontends emit collection-valued Elements.
                if not child.name:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00435__UNNAMED_DIRECT_LIST_INSIDE, f'{node.identity}'))
                name, value, minimum, maximum, description = (
                    child.name, child, child.min_item_count, child.max_item_count, '')
            elif isinstance(child, MapNode) and child.map_kind is MapKind.INTEGRATED_PROPERTY_MAP:
                name, value, minimum, maximum, description = child.name, child, 0, -1, ''
            else:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00436__UNSUPPORTED_IN_OBJECT, f'{child.kind.value}', f'{node.identity}'))
            binding_kinds = ({binding.representation_kind
                              for bindings in child.source_bindings.values() for binding in bindings}
                             if isinstance(child, Element) else set())
            # The schema may refer to a named array instead of declaring it
            # inline; both denote the same collection-valued field.
            collection = self._default_collection(value, types)
            getter_role = ('multi_mapped_list_key_synthetic_getter' if 'synthetic_map_key' in binding_kinds
                           else 'multi_mapped_list_value_synthetic_getter' if 'synthetic_map_value' in binding_kinds
                           else ('set_getter' if collection.unique_items else 'list_getter') if collection is not None
                           else 'standard_getter')
            getter = _identifier(self.naming.method_name(getter_role, name), target)
            setter = _identifier(self.naming.method_name('standard_setter', name), target)
            if getter == setter or getter in used or setter in used:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00399__CONFLICTING_MEMBER_NAMES_IN, f'{node.identity}', f'{getter}', f'{setter}'))
            used.update((getter, setter))
            value_type = self._typed(value, target, types, node.identity + '/' + name)
            if collection is not None and (node.identity, name) in self._scoped_index_targets:
                item_type = self._typed(collection.item, target, types, node.identity + '/' + name + '/items')
                value_type = (f'eu.algites.lib.common.list.AIiMultiMappedList<{'? extends ' if target == 'java' else ''}{item_type}>'
                              if target == 'java' else f'AIiMultiMappedList[{item_type}]')
                if collection.unique_items:
                    value_type = value_type.replace('common.list.AIiMultiMappedList', 'common.set.AIiMultiMappedSet').replace('AIiMultiMappedList[', 'AIiMultiMappedSet[')
            results.append((name, getter, setter, value_type, minimum, maximum, description))
        return results

    def _key_constants(self, node: TypeNode, types: Mapping[str, TypeNode],
                       target: str) -> tuple[str, dict[tuple[str, str], str]]:
        """Assign CONST identifiers for every object member and collection index.

        Preserve source spelling in values and use consistent normalized symbols
        in Java/Python. Collisions of different source spellings fail closed.
        """
        if not isinstance(node.structure, ElementList):
            return '', {}
        result: dict[tuple[str, str], str] = {}
        symbols: dict[str, str] = {}

        def register(source: str, identifier: str, symbol: str) -> None:
            existing = symbols.setdefault(symbol, identifier)
            if existing != identifier:
                raise ValueError(
                    _catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00400__CONFLICTING_KEY_OR_FIELD_CONSTANT_IN_MAPS_TO_BOTH, f'{node.identity}', f'{symbol}', f'{existing!r}', f'{identifier!r}'))
            result[source, identifier] = symbol

        # Schema names and SDO semantic names are separate contracts.
        for data_name, getter, *_ in self._fields(node, types, target):
            symbol = _identifier(self.naming.method_name('data_field_name_constant', data_name), target)
            register('__data_field__', data_name, symbol)
            # Match the SDO metadata registry's getter-to-field mapping.
            if getter.startswith('get'):
                semantic_name = getter[3:]
            elif getter.startswith('_get'):
                semantic_name = getter[4:]
            else:
                continue
            symbol = _identifier(self.naming.method_name('semantic_field_name_constant', semantic_name), target)
            register('__semantic_field__', semantic_name, symbol)

        for child in node.structure.children:
            collection = child.structure if isinstance(child, Element) else child
            if isinstance(collection, CollectionNode):
                key_rows = ((child.name, key_name, fields) for key_name, fields, _
                            in _indexed_paths(collection, types, self.resolver))
            elif isinstance(child, Element) and child.key_definitions:
                key_rows = ((child.name, name, fields) for _, name, fields, _
                            in _scoped_index_paths(child, types, self.resolver))
            else:
                continue
            for owner_name, key_name, field_names in key_rows:
                symbol = _identifier(self.naming.method_name('key_id_constant', key_name), target)
                if (owner_name, key_name) in result:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00425__DUPLICATE_KEY_IDENTIFIER_IN, f'{node.identity}', f'{key_name}'))
                register(owner_name, key_name, symbol)
                for field_name in field_names:
                    field_symbol = _identifier(self.naming.method_name('data_field_name_constant', field_name), target)
                    register('__data_field__', field_name, field_symbol)
        if not result:
            return '', result
        container = _identifier(self.naming.method_name('const_container_interface', node.name), target)
        methods = {member[1] for member in self._fields(node, types, target)}
        methods.update(member[2] for member in self._fields(node, types, target))
        if container in methods:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00381__CONST_NAMING_COLLIDES_WITH_A_GENERATED_METHOD, f'{container}'))
        return container, result

    def _data_object_technology(self, node: TypeNode) -> str:
        """Use the source-specific marker only when all bindings agree.

        A merged cross-technology declaration must not falsely claim that the
        same instance has one particular wire encoding. The generic marker is
        still a valid SDO input and preserves source independence.
        """
        if self.common_projection:
            return ''
        source_kinds = set(node.source_bindings)
        names = {SourceKind.XMLDEFS: 'xml', SourceKind.JSONDEFS: 'json',
                 SourceKind.YAMLDEFS: 'yaml'}
        return names[next(iter(source_kinds))] if len(source_kinds) == 1 else ''

    def _schema_version_number(self, node: TypeNode) -> int:
        """Return the positive integral schema version for the format annotation."""
        key = self.resolver.identity_key(node.identity) if self.resolver else None
        token = key.schema_identity.schema_version if key is not None else node.schema_version
        return int(token) if token and str(token).isdigit() and int(token) > 0 else -1

    def _enum_reference_identities(self, node):
        """Published schema references of a nominal enum, not its synthetic name."""
        identities = set(self._alias_identities(node))
        for kind in (SourceKind.JSONDEFS, SourceKind.YAMLDEFS):
            for binding in node.source_bindings.get(kind, ()):
                url = self.schema_urls.get((kind, binding.source_resource), '')
                if url:
                    pointer = binding.source_pointer
                    identities.add(url if pointer == '#' else url + pointer)
        return sorted(identities)

    def _java_source(self, node: TypeNode, types: Mapping[str, TypeNode],
                     choice_parents: Mapping[str, str]) -> str:
        """Render one Java interface or exact-code enum with complete public documentation."""
        name = self.output_names[node.identity].java_type
        header = f'package {self._package(self.output_names[node.identity])};\n\n'
        doc = _java_doc(node.description or f'Contract for {node.name}.')
        header += ('/**\n' + f' * {doc}\n' + ' *\n'
                   + f' * <p>Canonical identity: {_java_doc(node.identity)}; '
                   + f'version: {_java_doc(node.schema_version)}.</p>\n' + ' */\n')
        if isinstance(node.structure, ElementList) and node.structure.composition == Composition.CHOICE:
            variants = [self._java_ref(child.structure.identity)
                        for child in node.structure.children]
            # The old format-specific wrapper was sealed while its shared
            # base was empty. With one nominal contract the shared type must
            # itself retain the exclusive (sealed) variant hierarchy.
            if self.common_projection and not self.source_representations:
                return header + f'public interface {name} {{\n}}\n'
            parent = (f' extends {self.common_output_names[node.identity].java_type}'
                      if self.common_output_names and not self.common_projection else
                      ' extends eu.algites.lib.data.dataobject.AIiDataObject')
            return (header + f'public sealed interface {name}{parent} '
                    f'permits {", ".join(variants)} {{\n}}\n')
        if node.identity in choice_parents:
            parent_type = self._java_ref(choice_parents[node.identity])
            if node.inherited_from_types:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00402__CHOICE_VARIANT_INHERITANCE_UNSUPPORTED, f'{node.identity}'))
            if isinstance(node.structure, ResolutionTerminalTypeNode):
                scalar_type = self._typed(node.structure, 'java', types, node.identity + '/value')
                getter = _identifier(self.naming.method_name('standard_getter', 'value'), 'java')
                constraints = ''.join(self._constraint_decorators(node.structure, types, 'java'))
                return (header + f'public record {name}({scalar_type} value) implements {parent_type} {{\n'
                        + constraints
                        + f'    /** @return exact typed value of this exclusive alternative */\n'
                        + f'    public {scalar_type} {getter}() {{ return value; }}\n}}\n')
            # Preserve every object member as an immutable, typed record component.
            # Internal fieldN storage names are deliberately independent of source
            # names, which may contain characters forbidden in Java identifiers.
            fields = self._fields(node, types, 'java')
            components = [f'field{i}' for i in range(1, len(fields) + 1)]
            if any(field[1] in components for field in fields):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00403__CHOICE_GETTER_CONFLICTS_WITH_RECORD_COMPONENT, f'{node.identity}'))
            signature = ', '.join(f'{field[3]} {component}'
                                  for field, component in zip(fields, components))
            header = header.replace(' */\n', ''.join(
                f' * @param {component} {_java_doc(field[6] or f"Schema field {field[0]}")}\n'
                for field, component in zip(fields, components)) + ' */\n')
            lines = [header, f'public record {name}({signature}) implements {parent_type} {{\n']
            if SourceKind.XMLDEFS in node.source_bindings:
                first_qnames = self._xml_first_qnames(node, types)
                if first_qnames:
                    serialized_names = ', '.join(_java_string(qname) for qname in first_qnames)
                    lines.append('    /**\n'
                                 '     * Return the possible first XML QNames of this variant.\n'
                                 '     * @return immutable set of expanded names without synthetic wrappers\n'
                                 '     */\n'
                                 '    public static java.util.Set<String> xmlFirstQNames() {\n'
                                 f'        return java.util.Set.of({serialized_names});\n'
                                 '    }\n\n')
            required = [(field, component) for field, component in zip(fields, components)
                        if field[4] > 0 and not self._variant_nullable(node, field[0])]
            if required:
                lines.append(f'    /** Validate required fields on construction. */\n'
                             f'    public {name} {{\n')
                for field, component in required:
                    lines.append(f'        java.util.Objects.requireNonNull({component}, '
                                 f'{_java_string(field[0])});\n')
                lines.append('    }\n\n')
            for position, (field, component) in enumerate(zip(fields, components)):
                original, getter, _, typ, minimum, _, description = field
                member = next((child for child in node.structure.children
                               if getattr(child, 'name', None) == original), None)
                constraint_value = member.structure if isinstance(member, Element) else member
                wire = member.xml_wire if isinstance(member, (Element, CollectionNode)) else None
                if wire is not None:
                    lines.append('    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema('
                                 f'namespace = {_java_string(wire.namespace_uri)}, '
                                 f'namespaceLocalName = {_java_string(wire.local_name)}, '
                                 f'valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.{wire.value_kind}'
                                 + self._xml_collection_arguments(member, types, 'java') + ')\n')
                # A sealed record is not an SDO, but its canonical getter
                # still needs a stable semantic position and a transparent
                # embedding flag for generic XML choice materialization.
                collection = self._default_collection(constraint_value, types)
                bounds = (f', minItemCount = {collection.min_item_count}, maxItemCount = {collection.max_item_count}' if collection is not None else '')
                lines.extend(_embedding_annotations(member, node, 'java'))
                lines.append('    @eu.algites.lib.data.dataobject.AIaDataObjectField('
                             + 'dataFieldName = ' + _java_string(original)
                             + f', order = {position}, presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.{"REQUIRED" if minimum else "ALLOWED"}, allowsNull = {str(self._variant_nullable(node, original)).lower()}{bounds})\n')
                lines.extend(self._constraint_decorators(constraint_value, types, 'java'))
                lines.append(f'    /** @return {_java_doc(description or f"Value of {original}")}'
                             f' ({"required" if minimum else "optional"}) */\n'
                             f'    public {typ} {getter}() {{ return {component}; }}\n')
            return ''.join(lines) + '}\n'
        if isinstance(node.structure, EnumNode):
            kind = node.structure.base_scalar_type
            if kind is ResolutionTerminalTypeNodeKind.NUMBER:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00404__EXACT_DECIMAL_ENUM_PARSING_IS_UNSUPPORTED, f'{node.identity}'))
            if node.inherited_from_types:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00405__ENUM_INHERITANCE_IS_UNSUPPORTED, f'{node.identity}'))
            code_type = {ResolutionTerminalTypeNodeKind.URI: 'java.net.URI', ResolutionTerminalTypeNodeKind.STRING: 'String', ResolutionTerminalTypeNodeKind.INTEGER: 'java.math.BigInteger',
                         ResolutionTerminalTypeNodeKind.BOOLEAN: 'Boolean'}.get(kind)
            if code_type is None:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00406__NO_WIRE_VALUE_TYPE_FOR_ENUM, f'{node.identity}'))
            members = []
            constants = []
            container = _identifier(self.naming.method_name('const_container_interface', node.name), 'java')
            if container == name:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00407__ENUM_CONST_CONTAINER_COLLIDES_WITH_ENUM_TYPE, f'{name}'))
            seen = set()
            used_identifiers = set()
            constant_identifiers = set()
            for index, value in enumerate(node.structure.values):
                wire = value.wire_value
                _enum_literal(wire, kind, 'java')  # validate lexical form
                if wire in seen:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00426__DUPLICATE_ENUM_WIRE_CODE_IN, f'{node.identity}', f'{wire!r}'))
                seen.add(wire)
                role = 'string_enum_item' if kind in (ResolutionTerminalTypeNodeKind.STRING, ResolutionTerminalTypeNodeKind.URI) else 'non_string_enum_item'
                member = _identifier(self.naming.method_name(role, wire), 'java')
                if member in used_identifiers:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00427__ENUM_NAME_COLLISION_AT, f'{member!r}', f'{node.identity}'))
                used_identifiers.add(member)
                if member == container:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00428__ENUM_CONST_CONTAINER_COLLISION_AT, f'{node.identity}', f'{container}'))
                constant = _identifier(self.naming.method_name('enum_item_code_constant', member), 'java')
                if constant in constant_identifiers:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00429__ENUM_CODE_CONSTANT_COLLISION, f'{constant}'))
                constant_identifiers.add(constant)
                doc = _java_doc(value.description or '')
                if doc: constants.append(f'        /** {doc} */\n')
                constants.append(f'        String {constant} = {_java_string(wire)};\n')
                reference = container + '.' + constant
                expression = {ResolutionTerminalTypeNodeKind.STRING: reference,
                              ResolutionTerminalTypeNodeKind.URI: f'java.net.URI.create({reference})',
                              ResolutionTerminalTypeNodeKind.INTEGER: f'new java.math.BigInteger({reference})',
                              ResolutionTerminalTypeNodeKind.BOOLEAN: f'Boolean.valueOf({reference})'}[kind]
                members.append(f'    /** {doc + " " if doc else ""}Exact wire value {_java_doc(wire)}. */\n'
                               f'    {member}({expression})')
            header = header.removesuffix(' */\n') + ''.join(
                f' * <p>Equivalent schema identity: {_java_doc(alias)}; version: {self._schema_version_number(node)}.</p>\n'
                for alias in self._enum_reference_identities(node) if alias.startswith('https://')) + ' */\n'
            return (header + f'public enum {name} implements eu.algites.lib.common.enums.AIiEnumItem<{code_type}> {{\n' + ',\n'.join(members) + ';\n\n'
                    f'    /** Compile-time constants for exact schema wire codes. */\n'
                    f'    public interface {container} {{\n' + ''.join(constants) + '    }\n\n'
                    f'    private final {code_type} wireCode;\n\n'
                    f'    /** @param aWireCode original typed schema code */\n'
                    f'    {name}({code_type} aWireCode) {{ wireCode = aWireCode; }}\n\n'
                    '    /** @return the exact typed schema wire value */\n'
                    f'    public {code_type} code() {{ return wireCode; }}\n}}\n')
        if isinstance(node.structure, CollectionNode):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00382__COLLECTION_ALIASES_ARE_NOT_DATAOBJECTS_RESOLVE_THEIR_LIST_VALUE))
        fields = self._fields(node, types, 'java')
        parent_types = [self._java_ref(x) if x in self.output_names
                        else self._external_contract(x)['java']
                        for x in node.inherited_from_types]
        if self.common_projection:
            parent_types = parent_types or ['eu.algites.lib.data.dataobject.AIiDataObject']
        elif self.common_output_names:
            parent_types.insert(0, self.common_output_names[node.identity].java_type)
        if not parent_types:
            parent_types.append('eu.algites.lib.data.dataobject.AIiDataObject')
        if node.inherit_nongenerated_business_parent_interface and not self.common_output_names:
            parent = _identifier(self.business_parents[node.identity][0], 'java')
            if parent == name or parent in parent_types or any(
                    self._package(symbol) == self._package(self.output_names[node.identity])
                    and symbol.java_type == parent for symbol in self.output_names.values()):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00408__BUSINESS_PARENT_COLLIDES_WITH_GENERATED_INTERFACE_OR_PARENT, str(node.identity)))
            parent_types.append(parent)
        parents = ' extends ' + ', '.join(parent_types)
        for source, format_name in ((SourceKind.JSONDEFS, 'json'), (SourceKind.YAMLDEFS, 'yaml')):
            if source in node.source_bindings and (not self.common_projection or self.source_representations):
                source_node = self._representation(node, source)
                header += (f'@eu.algites.lib.data.dataobject.{format_name}defs.AIaDataObject{format_name.title()}Schema('
                           f'schemaId = {_java_string(self._format_schema_id(source_node, source))}, '
                           f'schemaVersion = {self._schema_version_number(source_node)}'
                           + (f', schemaUrl = {_java_string(url)}' if (url := self._published_schema_url(source_node, source)) else '')
                           + ')\n')
        if SourceKind.XMLDEFS in node.source_bindings and (not self.common_projection or self.source_representations):
            xml_declaration = self._xml_object_declaration(self._representation(node, SourceKind.XMLDEFS))
            if xml_declaration:
                xml_kind, xml_namespace, xml_local, xml_location = xml_declaration
                header += ('@eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectXmlSchema(' +
                           'definitionKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlObjectDefinitionKind.' + xml_kind + ', ' +
                           f'namespace = {_java_string(xml_namespace)}, ' +
                           f'namespaceLocalName = {_java_string(xml_local)}, '
                           f'schemaLocation = {_java_string(xml_location)})\n')
        if self.common_projection or not self.common_output_names:
            header += ('@eu.algites.lib.data.dataobject.AIaDataObject('
                       f'description = {_java_string(node.description or node.name)}' + self._identity_metadata(node, 'java') + ')\n')
        rows = [header, f'public interface {name}{parents} {{\n']
        const_container, key_constants = self._key_constants(node, types, 'java')
        if key_constants:
            rows.append(f'    /** Canonical key IDs and field names for this DataObject. */\n'
                        f'    interface {const_container} {{\n')
            emitted_constants: set[str] = set()
            for (_, original_name), const_name in key_constants.items():
                if const_name in emitted_constants:
                    continue
                emitted_constants.add(const_name)
                rows.append(f'        /** Source identifier {_java_doc(original_name)}. */\n'
                            f'        String {const_name} = {_java_string(original_name)};\n')
            rows.append('    }\n\n')
        for position, (original, getter, setter, typ, minimum, maximum, description) in enumerate(fields):
            if self._inherits_xml_member(node, original):
                continue
            xml_member = next((child for child in node.structure.children
                               if isinstance(child, (Element, CollectionNode)) and child.name == original), None)
            # Indexed-map entry key/value accessors are synthetic views, not
            # persisted fields. SDO Codegen recognizes their configured names
            # and implements them without a writable DataObject field.
            binding_kinds = ({binding.representation_kind
                              for bindings in xml_member.source_bindings.values() for binding in bindings}
                             if isinstance(xml_member, Element) else set())
            if {'synthetic_map_key', 'synthetic_map_value'} & binding_kinds:
                collection = xml_member.structure if isinstance(xml_member, Element) else None
                if isinstance(collection, CollectionNode):
                    rows.extend(self._constraint_decorators(collection, types, 'java'))
                    for key_name, paths, required_key in _indexed_paths(collection, types, self.resolver):
                        literals = ', '.join(const_container + '.' + key_constants[('__data_field__', path)] for path in paths)
                        rows.append('    @eu.algites.lib.data.dataobject.AIaDataObjectListKeyDefinition('
                                    f'name = {const_container}.{key_constants[(original, key_name)]}, '
                                    f'fields = {{{literals}}}, required = {str(required_key).lower()})\n')
                rows.append('    /** @return virtual indexed-map entry ' +
                            ('key' if 'synthetic_map_key' in binding_kinds else 'value') +
                            ', supplied by the SDO collection implementation. */\n'
                            + f'    {typ} {getter}();\n\n')
                continue
            wire = xml_member.xml_wire if xml_member is not None and (
                not self.common_projection or self.source_representations) else None
            if wire is not None:
                rows.append('    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema('
                            f'namespace = {_java_string(wire.namespace_uri)}, '
                            f'namespaceLocalName = {_java_string(wire.local_name)}, '
                            f'valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.{wire.value_kind}'
                            + self._xml_collection_arguments(xml_member, types, 'java') + ')\n')
            member = xml_member.structure if isinstance(xml_member, Element) else xml_member
            if not isinstance(member, CollectionNode):
                member = None
            for key_name, paths, required_key in _indexed_paths(member, types, self.resolver) if member else ():
                path_literals = ', '.join(const_container + '.' + key_constants[('__data_field__', path)] for path in paths)
                rows.append('    @eu.algites.lib.data.dataobject.AIaDataObjectListKeyDefinition('
                            f'name = {const_container}.{key_constants[(original, key_name)]}, '
                            f'fields = {{{path_literals}}}, '
                            f'required = {str(required_key).lower()})\n')
            scoped = _scoped_index_paths(xml_member, types, self.resolver) if isinstance(xml_member, Element) else ()
            for selector, key_name, paths, required_key in scoped:
                path_literals = ', '.join(const_container + '.' + key_constants[('__data_field__', path)]
                                          for path in paths)
                rows.append('    @eu.algites.lib.data.dataobject.AIaDataObjectListKeyDefinition('
                            f'name = {const_container}.{key_constants[(original, key_name)]}, '
                            f'selector = {_java_string(selector)}, fields = {{{path_literals}}}, '
                            f'required = {str(required_key).lower()})\n')
            is_embedded = (isinstance(xml_member, Element)
                           and xml_member.element_kind is ElementKind.EMBEDDED)
            field_value = xml_member.structure if isinstance(xml_member, Element) else xml_member
            # A list-valued property has two independent bounds: whether the
            # property itself is present, and how many items it contains. Keep
            # presence based on the ELEMENT, but publish collection limits in
            # the common schema-neutral field-count metadata for all formats.
            collection = self._default_collection(field_value, types)
            count_min, count_max = ((collection.min_item_count, collection.max_item_count)
                                    if collection is not None else (minimum, maximum))
            annotation_fields = [f'dataFieldName = {_java_string(original)}'] + [
                f'presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.{"REQUIRED" if minimum else "ALLOWED"}',
                'allowsNull = ' + str(isinstance(xml_member, Element) and xml_member.is_null_allowed).lower(), f'order = {position}',
                f'minItemCount = {count_min}', f'maxItemCount = {count_max}',
            ]
            if isinstance(field_value, ResolutionTerminalTypeNode) and field_value.resolution_terminal_type_node_kind is ResolutionTerminalTypeNodeKind.VARIANT_OBJECT and field_value.format.startswith('sibling:'):
                _, schema_id, schema_version = field_value.format.split(':')
                annotation_fields += ['variantSchemaIdField = ' + _java_string(schema_id), 'variantSchemaVersionField = ' + _java_string(schema_version)]
            if isinstance(xml_member, Element):
                annotation_fields.append('isEmptyAllowed = ' + str(xml_member.is_empty_allowed).lower())

            rows.extend(_embedding_annotations(xml_member, node, 'java'))
            if self.common_projection or not self.common_output_names:
                rows.extend(self._constraint_decorators(field_value, types, 'java'))
                rows.append('    @eu.algites.lib.data.dataobject.AIaDataObjectField('
                            + ', '.join(annotation_fields) + ')\n')
                if isinstance(xml_member, Element) and xml_member.default_kind:
                    factory, arguments = self._default_factory_arguments(field_value, types, xml_member.default_value, typ, 'java')
                    rows.append('    @eu.algites.lib.data.dataobject.AIaDataObjectFieldDefault('
                        'kind = eu.algites.lib.data.dataobject.AInDataObjectFieldDefaultKind.'
                        + xml_member.default_kind
                        + ', defaultValueFactory = @eu.algites.lib.factory.cpdiscovery.AIaCategoryProviderFactoryDefinition('
                        f'factoryInterface = eu.algites.lib.data.dataobject.AIiFieldDefault{factory}ValueFactory.class), '
                        'defaultArguments = {' + arguments + '})\n')
            documented = _java_doc(description or f'Value of schema field {original}.')
            required = 'required' if minimum else 'optional'
            rows.extend((
                f'    /** {documented} Field is {required}; cardinality {minimum}..{maximum}.\n'
                f'     * @return field value in its canonical representation\n     */\n'
                f'    {typ} {getter}();\n\n'))
        rows.append('}\n')
        return ''.join(rows)

    def _xml_enum_imports(self, node: TypeNode, types: Mapping[str, TypeNode]) -> dict[str, str]:
        """Describe generated XML enum member types with explicit lazy imports.

        Naming profiles, not Python runtime guesses, determine the exact module
        and class name. Only XML-bound, nominal enum members are included.

        Args:
            node: Canonical object or closed choice variant.
            types: Complete linked canonical type map.

        Returns:
            Semantic XML field names mapped to qualified enum class symbols.
        """
        if not isinstance(node.structure, ElementList) or SourceKind.XMLDEFS not in node.source_bindings:
            return {}
        result = {}
        for child in node.structure.children:
            if (not isinstance(child, Element) or child.xml_wire is None
                    or not isinstance(child.structure, TypeNode)):
                continue
            target_id = child.structure.target_identity or child.structure.identity
            nominal = types.get(target_id)
            if nominal is None or not isinstance(nominal.structure, EnumNode):
                continue
            symbol = self.output_names[target_id]
            result[child.name] = (self._python_module(symbol) + ':' + symbol.python_type)
        return result

    @staticmethod
    def _xml_first_qnames(node: TypeNode, types: Mapping[str, TypeNode]) -> tuple[str, ...]:
        """Find leading XML element QNames of an exclusive variant.

        Resolve transparent embedded structures through their nominal TYPE
        references. This is a structural hint for XML parsing, not an extra
        field or an XML wrapper. Every lexical QName comes from an XML wire
        declaration, never from a synthetic Java/Python getter name.

        Args:
            node: Canonical variant whose first XML member is to be found.
            types: Linked canonical type definitions.

        Returns:
            Ordered distinct expanded XML QNames that may begin the variant.

        Raises:
            ValueError: A recursive reference prevents determining the prefix.
        """
        def first(value, visiting: frozenset[str]) -> tuple[str, ...]:
            if isinstance(value, Element):
                wire = value.xml_wire
                if wire is not None:
                    if wire.value_kind != 'ELEMENT' or not wire.local_name:
                        return ()
                    return ('{' + wire.namespace_uri + '}' + wire.local_name
                            if wire.namespace_uri else wire.local_name,)
                return first(value.structure, visiting)
            if isinstance(value, TypeNode):
                identity = value.target_identity or value.identity
                if identity in visiting:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00430__RECURSIVE_XML_CHOICE_PREFIX, str(identity)))
                definition = types.get(identity, value)
                return first(definition.structure, visiting | {identity})
            if isinstance(value, ElementList):
                result = []
                for child in value.children:
                    result.extend(first(child, visiting))
                    if (value.composition == Composition.SEQUENCE and
                            getattr(child, 'min_item_count', 1) != 0):
                        break
                return tuple(dict.fromkeys(result))
            if isinstance(value, CollectionNode):
                # Repeated XML particles retain their own element QName. The
                # item's nominal type may have a different inner wire shape.
                wire = value.xml_wire
                if wire is not None and wire.value_kind == 'ELEMENT' and wire.local_name:
                    return ('{' + wire.namespace_uri + '}' + wire.local_name
                            if wire.namespace_uri else wire.local_name,)
                return first(value.item, visiting)
            return ()
        return first(node, frozenset())

    def _python_type_imports(self, node, fields, types):
        """Explicit lazy nominal type imports for the format-neutral runtime."""
        result = {}
        for identity, symbol in self.output_names.items():
            if identity != node.identity and not isinstance(types[identity].structure, CollectionNode) and any(
                    re.search(r'\b' + re.escape(self._python_ref(symbol)) + r'\b', field[3]) for field in fields):
                result[self._python_ref(symbol)] = self._python_module(symbol) + ':' + symbol.python_type
        for specification in self.external_parents.values():
            symbol = specification['python_type']
            if any(re.search(r'\b' + re.escape(symbol) + r'\b', field[3]) for field in fields):
                result[symbol] = specification['python_module'] + ':' + symbol
        return result

    def _python_source(self, node: TypeNode, types: Mapping[str, TypeNode],
                       choice_parents: Mapping[str, str]) -> str:
        source = self._python_source_body(node, types, choice_parents)
        imports = ''
        if 'AIiVariantDataObject' in source:
            imports += 'from eu.algites.lib.data.dataobject.aii_variant_data_object import AIiVariantDataObject\n'
        if 'AIiVariantValue' in source:
            imports += 'from eu.algites.lib.data.dataobject.aii_variant_value import AIiVariantValue\n'
        if 'AIcUri' in source:
            imports += 'from eu.algites.lib.common.techbase.scalar.aic_uri import AIcUri\n'
        if 'AIiVariantScalar' in source:
            imports += 'from eu.algites.lib.common.scalar.aii_variant_scalar import AIiVariantScalar\n'
        return source.replace('from __future__ import annotations\n', 'from __future__ import annotations\n' + imports, 1)

    def _python_source_body(self, node, types, choice_parents):
        """Render one Python ABC or enum with equivalent typed method contracts."""
        name = self.output_names[node.identity].python_type
        header = 'from __future__ import annotations\nfrom typing import Any\n\n'
        if isinstance(node.structure, ElementList) and node.structure.composition == Composition.CHOICE:
            # A CHOICE is not a mutable SDO, but the XML runtime needs an
            # explicit variant registry. Python modules are imported lazily;
            # __subclasses__() alone would silently omit unloaded alternatives.
            variants = tuple(self._python_module(self.output_names[child.structure.identity]) + ':'
                             + self.output_names[child.structure.identity].python_type
                             for child in node.structure.children)
            common = self.common_output_names.get(node.identity)
            import_common = (self._python_import(common)
                             if common else '')
            base = self._python_ref(common) if common else 'ABC'
            return (header + 'from abc import ABC\nfrom eu.algites.lib.common.techbase.aic_abstract_interface_meta import AIcAbstractInterfaceMeta\n' + import_common + '\n\n'
                    f'class {name}({base}, metaclass=AIcAbstractInterfaceMeta, abstract=True):\n'
                    f'    """{_py_doc(node.description or "Exclusive canonical choice")}"""\n'
                    f'    __data_object_choice_variant_imports__ = {variants!r}\n'
                    '    __xml_choice_variant_imports__ = __data_object_choice_variant_imports__\n')
        if node.identity in choice_parents:
            if node.inherited_from_types:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00402__CHOICE_VARIANT_INHERITANCE_UNSUPPORTED, f'{node.identity}'))
            base = self.output_names[choice_parents[node.identity]]
            if isinstance(node.structure, ResolutionTerminalTypeNode):
                scalar_type = self._typed(node.structure, 'python', types, node.identity + '/value')
                getter = _identifier(self.naming.method_name('standard_getter', 'value'), 'python')
                constraints = ''.join(self._constraint_decorators(node.structure, types, 'python'))
                constraint_imports = self._choice_constraint_imports()
                return (header + 'from dataclasses import dataclass\nfrom typing import final\n'
                        + constraint_imports
                        + self._python_import(base) + '\n\n'
                        + '@final\n@dataclass(frozen=True)\n'
                        + f'class {name}({self._python_ref(base)}, abstract=False):\n'
                        + f'    """{_py_doc(node.description or "Exclusive canonical variant")}"""\n'
                        + f'    value: {scalar_type}\n\n'
                        + constraints
                        + f'    def {getter}(self) -> {scalar_type}:\n'
                        + '        """Return the exact typed alternative value."""\n'
                        + '        return self.value\n')
            fields = self._fields(node, types, 'python')
            components = [f'field{i}' for i in range(1, len(fields) + 1)]
            if any(field[1] in components for field in fields):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00409__CHOICE_GETTER_CONFLICTS_WITH_DATACLASS_COMPONENT, f'{node.identity}'))
            lines = [header, 'from dataclasses import dataclass\nfrom typing import final\n'
                     'from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField\nfrom eu.algites.lib.data.dataobject.jsondefs.aia_data_object_field_json_schema import AIaDataObjectFieldJsonSchema\nfrom eu.algites.lib.data.dataobject.yamldefs.aia_data_object_field_yaml_schema import AIaDataObjectFieldYamlSchema\nfrom eu.algites.lib.data.dataobject.xmldefs.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema\n'
                     'from eu.algites.lib.data.dataobject.ain_field_presence_kind import AInFieldPresenceKind\n'
                     'from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList\n'
                     'from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList\n'
                     'from eu.algites.lib.common.set.aii_bounded_set import AIiBoundedSet\n'
                     'from eu.algites.lib.common.set.aii_multi_mapped_set import AIiMultiMappedSet\n',
                     self._choice_constraint_imports(),
                     self._python_import(base) + '\n\n',
                     '@final\n@dataclass(frozen=True)\n',
                     f'class {name}({self._python_ref(base)}, abstract=False):\n',
                     f'    """{_py_doc(node.description or "Exclusive canonical object variant")}"""\n',
                     f'    __xml_choice_component_names__ = '
                     f'{tuple(field[0] for field in fields)!r}\n',
                     f'    __data_object_type_imports__ = {self._python_type_imports(node, fields, types)!r}\n']
            # Read-only enum types are imported under TYPE_CHECKING by the
            # generated contract. Give the XML runtime an exact lazy symbol
            # rather than degrading the wire value to an untyped string.
            enum_types = self._xml_enum_imports(node, types)
            if enum_types:
                lines.append(f'    __xml_scalar_type_imports__ = {enum_types!r}\n')
            # A nested EMBEDDED branch has no XML QName of its own. Its
            # first serialized child must still select the correct CHOICE
            # alternative before requiring that branch's concrete SDO class.
            if SourceKind.XMLDEFS in node.source_bindings:
                first_qnames = self._xml_first_qnames(node, types)
                if first_qnames:
                    lines.append(f'    __xml_choice_first_qnames__ = {first_qnames!r}\n')
            if not fields:
                # Empty variants still carry their own distinct, nominal type.
                lines.append('    pass\n')
            xml_members = [(index, child) for index, child in enumerate(node.structure.children)
                           if isinstance(child, (Element, CollectionNode)) and child.xml_wire is not None
                       and (not self.common_projection or self.source_representations)]
            if xml_members:
                lines.insert(1, 'from eu.algites.lib.data.dataobject.xmldefs.aia_data_object_field_xml_schema '
                             'import AIaDataObjectFieldXmlSchema\n'
                             'from eu.algites.lib.data.dataobject.xmldefs.ain_xml_named_value_kind '
                             'import AInXmlNamedValueKind\n')
            for field, component in zip(fields, components):
                typ = field[3] if field[4] and not self._variant_nullable(node, field[0]) else field[3] + ' | None'
                lines.append(f'    {component}: {typ}\n')
            if any(field[4] and not self._variant_nullable(node, field[0]) for field in fields):
                lines.extend(('\n    def __post_init__(self) -> None:\n',
                              '        """Validate required fields of this exact alternative."""\n'))
                for field, component in zip(fields, components):
                    if field[4] and not self._variant_nullable(node, field[0]):
                        lines.append(f'        if self.{component} is None:\n'
                                     f'            raise ValueError({field[0]!r} + " is required")\n')
            for field, component in zip(fields, components):
                original, getter, _, typ, minimum, _, description = field
                annotation = typ if minimum and not self._variant_nullable(node, original) else typ + ' | None'
                member = next((child for child in node.structure.children
                               if getattr(child, 'name', None) == original), None)
                constraint_value = member.structure if isinstance(member, Element) else member
                lines.append('\n')
                embedded = isinstance(member, Element) and member.element_kind is ElementKind.EMBEDDED
                collection = self._default_collection(constraint_value, types)
                bounds = (f', min_item_count={collection.min_item_count}, max_item_count={collection.max_item_count}' if collection is not None else '')
                lines.extend(_embedding_annotations(member, node, 'python'))
                if any(child is member for _, child in xml_members):
                    wire = member.xml_wire
                    lines.append(f'    @AIaDataObjectFieldXmlSchema(namespace={wire.namespace_uri!r}, '
                                 f'namespace_local_name={wire.local_name!r}, value_kind=AInXmlNamedValueKind.{wire.value_kind}'
                                 + self._xml_collection_arguments(member, types, 'python') + ')\n')
                lines.append('    @AIaDataObjectField(' + f'dataFieldName={original!r}'
                             + f', order={components.index(component)}, presence=AInFieldPresenceKind.{"REQUIRED" if minimum else "ALLOWED"}, allows_null={self._variant_nullable(node, original)!r}{bounds})\n')
                lines.extend(self._constraint_decorators(constraint_value, types, 'python'))
                lines.append(f'    def {getter}(self) -> {annotation}:\n'
                             f'        """Return {_py_doc(description or f"field {original}")}."""\n'
                             f'        return self.{component}\n')
            return ''.join(lines)
        if isinstance(node.structure, EnumNode):
            kind = node.structure.base_scalar_type
            if kind is ResolutionTerminalTypeNodeKind.NUMBER:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00404__EXACT_DECIMAL_ENUM_PARSING_IS_UNSUPPORTED, f'{node.identity}'))
            if node.inherited_from_types:
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00405__ENUM_INHERITANCE_IS_UNSUPPORTED, f'{node.identity}'))
            if kind not in (ResolutionTerminalTypeNodeKind.STRING, ResolutionTerminalTypeNodeKind.URI, ResolutionTerminalTypeNodeKind.INTEGER, ResolutionTerminalTypeNodeKind.BOOLEAN):
                raise NotImplementedError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00406__NO_WIRE_VALUE_TYPE_FOR_ENUM, f'{node.identity}'))
            container = _identifier(self.naming.method_name('const_container_interface', node.name), 'python')
            if container == name:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00407__ENUM_CONST_CONTAINER_COLLIDES_WITH_ENUM_TYPE, f'{name}'))
            header += ('from enum import Enum\n'
                       'from eu.algites.lib.common.techbase.aic_abstract_enum_meta import AIcAbstractEnumMeta\n'
                       'from eu.algites.lib.common.enums.aii_enum_item import AIiEnumItem\n\n\n')
            constants = [f'class {container}:\n',
                         '    """Exact schema wire codes."""\n']
            bases = 'str, Enum' if kind is ResolutionTerminalTypeNodeKind.STRING else 'int, Enum' if kind is ResolutionTerminalTypeNodeKind.INTEGER else 'Enum'
            code_type = {ResolutionTerminalTypeNodeKind.URI: 'AIcUri', ResolutionTerminalTypeNodeKind.STRING: 'str', ResolutionTerminalTypeNodeKind.INTEGER: 'int', ResolutionTerminalTypeNodeKind.BOOLEAN: 'bool'}[kind]
            body = [f'class {name}(AIiEnumItem, {bases}, metaclass=AIcAbstractEnumMeta):\n',
                    f'    """{_py_doc(node.description or "Schema enum")}\n\n'
                    f'    Canonical identity: {_py_doc(node.identity)}; '
                    f'version: {self._schema_version_number(node)}.'
                    + ''.join(f'\n    Equivalent schema identity: {_py_doc(alias)}; '
                              f'version: {self._schema_version_number(node)}.'
                              for alias in self._enum_reference_identities(node))
                    + '"""\n\n']
            seen = set()
            used_identifiers = set()
            constant_identifiers = set()
            for index, val in enumerate(node.structure.values):
                _enum_literal(val.wire_value, kind, 'python')
                if val.wire_value in seen:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00426__DUPLICATE_ENUM_WIRE_CODE_IN, f'{node.identity}', f'{val.wire_value!r}'))
                seen.add(val.wire_value)
                role = 'string_enum_item' if kind in (ResolutionTerminalTypeNodeKind.STRING, ResolutionTerminalTypeNodeKind.URI) else 'non_string_enum_item'
                member = _identifier(self.naming.method_name(role, val.wire_value), 'python')
                if member in used_identifiers:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00427__ENUM_NAME_COLLISION_AT, f'{member!r}', f'{node.identity}'))
                used_identifiers.add(member)
                if member == container:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00428__ENUM_CONST_CONTAINER_COLLISION_AT, f'{node.identity}', f'{container}'))
                constant = _identifier(self.naming.method_name('enum_item_code_constant', member), 'python')
                if constant in constant_identifiers:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00429__ENUM_CODE_CONSTANT_COLLISION, f'{constant}'))
                constant_identifiers.add(constant)
                if val.description:
                    constants.extend(f'    # {line}\n' for line in val.description.splitlines())
                    body.extend(f'    # {line}\n' for line in val.description.splitlines())
                constants.append(f'    {constant} = {val.wire_value!r}\n')
                reference = container + '.' + constant
                expression = {ResolutionTerminalTypeNodeKind.STRING: reference,
                              ResolutionTerminalTypeNodeKind.URI: f'AIcUri({reference})',
                              ResolutionTerminalTypeNodeKind.INTEGER: f'int({reference})',
                              ResolutionTerminalTypeNodeKind.BOOLEAN: f"({reference} == 'true')"}[kind]
                body.append(f'    {member} = {expression}\n')
            body.extend((f'\n    def code(self) -> {code_type}:\n',
                         '        """Return the exact typed wire code."""\n',
                         '        return self.value\n'))
            return (header + ''.join(constants) + '\n\n' + ''.join(body)
                    + f'\n\n{name}.{container} = {container}\n')
        if isinstance(node.structure, CollectionNode):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00382__COLLECTION_ALIASES_ARE_NOT_DATAOBJECTS_RESOLVE_THEIR_LIST_VALUE))
        fields = self._fields(node, types, 'python')
        # XML wire names remain independent of the semantic getter name.
        # Repeated List getters are e.g. getBindingList() for wire name Binding.
        semantic_by_member = {original: getter.removeprefix('get')
                              for original, getter, *_ in fields}
        parent_imports = []
        for parent in node.inherited_from_types:
            if parent not in self.output_names:
                specification = self._external_contract(parent)
                parent_imports.append(f"from {specification['python_module']} import {specification['python_type']}\n")
            else:
                symbols = self.output_names[parent]
                parent_imports.append(self._python_import(symbols))
        parent_names = [self._python_ref(self.output_names[x]) if x in self.output_names
                        else self._external_contract(x)['python_type']
                        for x in node.inherited_from_types]
        if self.common_projection:
            parent_names = parent_names or ['AIiDataObject']
        elif self.common_output_names:
            parent_names.insert(0, self.common_output_names[node.identity].python_type)
            parent_imports.append(
                f'from .{self.common_output_names[node.identity].python_module} import ' +
                self.common_output_names[node.identity].python_type + '\n')
        if not parent_names:
            parent_names.append('AIiDataObject')
        if node.inherit_nongenerated_business_parent_interface and not self.common_output_names:
            parent, module = self.business_parents[node.identity]
            parent = _identifier(parent, 'python')
            module = _identifier(module, 'python')
            if parent == name or module == self.output_names[node.identity].python_module or parent in parent_names or any(
                    self._package(symbol) == self._package(self.output_names[node.identity])
                    and (symbol.python_type == parent or symbol.python_module == module)
                    for symbol in self.output_names.values()):
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00408__BUSINESS_PARENT_COLLIDES_WITH_GENERATED_INTERFACE_OR_PARENT, str(node.identity)))
            # Put the handwritten interface first so it may itself extend AIiDataObject.
            parent_names.insert(0, parent)
            parent_imports.append(f'from .{module} import {parent}\n')
        parent_list = ', '.join(parent_names)
        header += ('from abc import ABC, abstractmethod\nfrom typing import TYPE_CHECKING\n'
                   'from eu.algites.lib.common.techbase.aic_abstract_interface_meta import AIcAbstractInterfaceMeta\n'
                   'from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject\n'
                   'from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField\nfrom eu.algites.lib.data.dataobject.jsondefs.aia_data_object_field_json_schema import AIaDataObjectFieldJsonSchema\nfrom eu.algites.lib.data.dataobject.yamldefs.aia_data_object_field_yaml_schema import AIaDataObjectFieldYamlSchema\nfrom eu.algites.lib.data.dataobject.xmldefs.aia_data_object_field_xml_schema import AIaDataObjectFieldXmlSchema\n'
                   'from eu.algites.lib.data.dataobject.ain_field_presence_kind import AInFieldPresenceKind\n')
        locDefaultFactories = set()
        if 'AIiDataObject' in parent_names:
            header += 'from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject\n'
        for kind, fmt in ((SourceKind.JSONDEFS, 'json'), (SourceKind.YAMLDEFS, 'yaml')):
            if kind in node.source_bindings and (not self.common_projection or self.source_representations):
                header += (f'from eu.algites.lib.data.dataobject.{fmt}defs.'
                           f'aia_data_object_{fmt}_schema import AIaDataObject{fmt.title()}Schema\n')
        indexed_fields = [(child.name, _indexed_paths(collection, types, self.resolver))
                          for child in node.structure.children
                          for collection in (child.structure if isinstance(child, Element) else child,)
                          if isinstance(collection, CollectionNode) and collection.key_definitions]
        if (indexed_fields or any(identity == node.identity for identity, _ in self._scoped_index_targets)
                or any('AIiMultiMappedList[' in value_type for _, _, _, value_type, _, _, _ in fields)):
            header += 'from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList\n'
        if any('AIiBoundedList[' in value_type for _, _, _, value_type, _, _, _ in fields):
            header += 'from eu.algites.lib.common.list.aii_bounded_list import AIiBoundedList\n'
        if any('AIiBoundedSet[' in value_type for _, _, _, value_type, _, _, _ in fields):
            header += 'from eu.algites.lib.common.set.aii_bounded_set import AIiBoundedSet\n'
        if any('AIiMultiMappedSet[' in value_type for _, _, _, value_type, _, _, _ in fields):
            header += 'from eu.algites.lib.common.set.aii_multi_mapped_set import AIiMultiMappedSet\n'
        xml_members = [(position, child) for position, child in enumerate(node.structure.children)
                       if isinstance(child, (Element, CollectionNode)) and child.xml_wire is not None
                       and (not self.common_projection or self.source_representations)]
        if xml_members:
            header += ('from eu.algites.lib.data.dataobject.xmldefs.aia_data_object_field_xml_schema '
                       'import AIaDataObjectFieldXmlSchema\n'
                       'from eu.algites.lib.data.dataobject.xmldefs.ain_xml_named_value_kind '
                       'import AInXmlNamedValueKind\n')
        header += ''.join(parent_imports)
        typed_references = []
        all_imported = set(node.inherited_from_types)
        # Enum declarations are leaf modules. Defaults need their actual type
        # and constants during decorator execution, not just TYPE_CHECKING.
        for member in node.structure.children:
            if isinstance(member, Element) and member.default_kind:
                collection = self._default_collection(member.structure, types)
                enum_type = self._default_enum_type(collection.item if collection is not None else member.structure, types)
                if enum_type is not None and enum_type.identity not in all_imported:
                    header += self._python_import(self.output_names[enum_type.identity])
                    all_imported.add(enum_type.identity)
        for _, _, _, value_type, _, _, _ in fields:
            for identity, symbols in self.output_names.items():
                if (identity not in all_imported and identity != node.identity
                        and not isinstance(types[identity].structure, CollectionNode)
                        and re.search(r'\b' + re.escape(self._python_ref(symbols)) + r'\b', value_type)):
                    statement = '    ' + self._python_import(symbols)
                    if statement not in typed_references:
                        typed_references.append(statement)
                    all_imported.add(identity)
        for identity, specification in self.external_parents.items():
            symbol = specification['python_type']
            if identity not in all_imported and any(re.search(r'\b' + re.escape(symbol) + r'\b', field[3]) for field in fields):
                statement = f"    from {specification['python_module']} import {symbol}\n"
                if statement not in typed_references:
                    typed_references.append(statement)
                all_imported.add(identity)
        if typed_references:
            header += '\nif TYPE_CHECKING:\n' + ''.join(typed_references)
        header += '\n\n'
        rows = [header, f'class {name}({parent_list}, metaclass=AIcAbstractInterfaceMeta, abstract=True):\n',
                f'    """{_py_doc(node.description or f"Contract for {node.name}.")}"""\n\n',
                (f'    __data_object__ = AIcdDataObject(description={node.description or node.name!r}' + self._identity_metadata(node, 'python') + ')\n'
                 if self.common_projection or not self.common_output_names else '')
                + ''.join(
                    f'    __{fmt}_schema__ = AIaDataObject{fmt.title()}Schema('
                    f'schema_id={self._format_schema_id(self._representation(node, kind), kind)!r}, schema_version={self._schema_version_number(self._representation(node, kind))}'
                    + (f', schema_url={url!r}' if (url := self._published_schema_url(self._representation(node, kind), kind)) else '')
                    + ')\n'
                    for kind, fmt in ((SourceKind.JSONDEFS, 'json'), (SourceKind.YAMLDEFS, 'yaml'))
                    if kind in node.source_bindings
                    and (not self.common_projection or self.source_representations)) + '\n']
        runtime_imports = self._python_type_imports(node, fields, types)
        if runtime_imports:
            rows.append(f'    __data_object_type_imports__ = {runtime_imports!r}\n\n')
        if SourceKind.XMLDEFS in node.source_bindings and (not self.common_projection or self.source_representations):
            xml_declaration = self._xml_object_declaration(self._representation(node, SourceKind.XMLDEFS))
            if xml_declaration:
                xml_kind, xml_namespace, xml_local, xml_location = xml_declaration
                rows.insert(1, 'from eu.algites.lib.data.dataobject.xmldefs.aia_data_object_xml_schema '
                            'import AIaDataObjectXmlSchema\n'
                            'from eu.algites.lib.data.dataobject.xmldefs.ain_xml_object_definition_kind '
                            'import AInXmlObjectDefinitionKind\n')
                rows.append('    __xml_schema__ = AIaDataObjectXmlSchema('
                            'definition_kind=AInXmlObjectDefinitionKind.' + xml_kind + ', '
                            f'namespace={xml_namespace!r}, '
                            f'namespace_local_name={xml_local!r}, schema_location={xml_location!r})\n\n')
        enum_imports = self._xml_enum_imports(node, types) if (
            not self.common_projection or self.source_representations) else {}
        if enum_imports:
            rows.append(f'    __xml_scalar_type_imports__ = {enum_imports!r}\n\n')
        if SourceKind.XMLDEFS in node.source_bindings and (
                not self.common_projection or self.source_representations):
            # Logical embedded getters have no XML name. Supply their nominal
            # read-only target identity without assuming any SDO naming profile
            # or importing a generated implementation at module import time.
            embedded_read_types = {}
            for child in node.structure.children:
                if (isinstance(child, Element) and child.element_kind is ElementKind.EMBEDDED
                        and isinstance(child.structure, TypeNode)):
                    target_identity = child.structure.target_identity or child.structure.identity
                    symbols = self.output_names.get(target_identity)
                    if symbols is not None:
                        embedded_read_types[child.name] = (self._python_module(symbols) + ':' + symbols.python_type)
            if embedded_read_types:
                rows.append(f'    __xml_embedded_read_types__ = {embedded_read_types!r}\n\n')
        # Python's XML SDO parser cannot infer repeated fields from the
        # AIiMultiMappedList generic alone. Preserve unwrapped XML repetitions
        # in the generated read contract so the runtime can materialize each
        # collection (including empty and indexed collections) correctly.
        # JSONDEFS/YAMLDEFS contracts must not gain XML-specific metadata.
        if SourceKind.XMLDEFS in node.source_bindings and (
                not self.common_projection or self.source_representations):
            xml_repeated = tuple(semantic_by_member.get(child.name, child.name)
                                 for child in node.structure.children
                                 if isinstance(child, CollectionNode) or
                                 isinstance(child, Element) and isinstance(child.structure, CollectionNode)
                                 and child.structure.xml_wire is None
                                 and SourceKind.XMLDEFS in child.source_bindings)
            if xml_repeated:
                rows.append(f'    __xml_repeated_fields__ = {xml_repeated!r}\n\n')
        const_container, key_constants = self._key_constants(node, types, 'python')
        if key_constants:
            rows.append(f'    class {const_container}:\n'
                        '        """Stable key IDs and field names for this DataObject."""\n')
            emitted_constants = set()
            for (member_name, key_name), const_name in key_constants.items():
                if const_name in emitted_constants:
                    continue
                emitted_constants.add(const_name)
                rows.append(f'        {const_name} = {key_name!r}\n')
            rows.append('\n')
        if indexed_fields:
            rows.append('    __key_definitions__ = {\n')
            for member_name, key_rows in indexed_fields:
                # Keep Python index metadata in sync with Java annotations:
                # reference the generated CONST symbols rather than embedding
                # a second independent copy of the key-field names.
                def field_tuple(paths):
                    fields = ', '.join(const_container + '.' + key_constants[('__data_field__', path)]
                                       for path in paths)
                    return '(' + fields + (',' if len(paths) == 1 else '') + ')'
                literal_rows = ', '.join(
                    '(' + const_container + '.' + key_constants[(member_name, key_name)]
                    + ', ' + field_tuple(paths) + ', ' + repr(required_key) + ')'
                    for key_name, paths, required_key in key_rows)
                rows.append(f'        {member_name!r}: ({literal_rows},),\n')
            rows.append('    }\n\n')
        for category in ('String', 'Numeric', 'List', 'Object'):
            module = 'aia_data_object_field_' + category.lower() + '_constraints'
            symbol = 'AIaDataObjectField' + category + 'Constraints'
            # Imports are harmless for schemas without facets and keep decorators
            # independent from user-chosen method names.
            rows.insert(1, f'from eu.algites.lib.data.dataobject.{module} import {symbol}\n')
        scoped_fields = [(child.name, _scoped_index_paths(child, types, self.resolver))
                         for child in node.structure.children
                         if isinstance(child, Element) and child.key_definitions]
        if scoped_fields:
            rows.append('    __scoped_key_definitions__ = {\n')
            for member_name, entries in scoped_fields:
                rows.append(f'        {member_name!r}: (\n')
                for selector, key_id, paths, required in entries:
                    path_literals = repr(tuple(paths))
                    rows.append(f'            ({selector!r}, {key_id!r}, {path_literals}, {required!r}),\n')
                rows.append('        ),\n')
            rows.append('    }\n\n')
        if not fields:
            rows.append('    pass\n')
        for original, getter, setter, typ, minimum, maximum, description in fields:
            if self._inherits_xml_member(node, original):
                continue
            metadata = next((child for child in node.structure.children
                             if isinstance(child, Element) and child.name == original), None)
            binding_kinds = ({binding.representation_kind
                              for bindings in metadata.source_bindings.values() for binding in bindings}
                             if metadata is not None else set())
            if {'synthetic_map_key', 'synthetic_map_value'} & binding_kinds:
                virtual_role = 'key' if 'synthetic_map_key' in binding_kinds else 'value'
                if isinstance(metadata.structure, CollectionNode):
                    rows.extend(self._constraint_decorators(metadata.structure, types, 'python'))
                rows.extend(('    @abstractmethod\n', f'    def {getter}(self) -> {typ}:\n',
                             f'        """Return the virtual indexed-map entry {virtual_role}."""\n',
                             '        raise NotImplementedError\n\n'))
                continue
            required = 'required' if minimum else 'optional'
            doc = _py_doc(description or f'Canonical field {original}.')
            runtime_type = (typ if typ in ('str', 'int', 'float', 'bool') else
                            'AIiMultiMappedSet' if typ.startswith('AIiMultiMappedSet[') else
                            'AIiBoundedSet' if typ.startswith('AIiBoundedSet[') else
                            'AIiMultiMappedList' if typ.startswith('AIiMultiMappedList[') else
                            'AIiBoundedList' if typ.startswith('AIiBoundedList[') else
                            'list' if typ.startswith('list[') else
                            'dict' if typ.startswith('dict[') else None)
            metadata = next((child for child in node.structure.children
                             if isinstance(child, Element) and child.name == original), None)
            default_expression = ''
            field_order = next((i for i, child in enumerate(node.structure.children)
                                if getattr(child, 'name', None) == original), -1)
            field_member = next((child for child in node.structure.children
                                 if isinstance(child, (Element, CollectionNode)) and child.name == original), None)
            field_value = field_member.structure if isinstance(field_member, Element) else field_member
            collection = self._default_collection(field_value, types)
            count_min, count_max = ((collection.min_item_count, collection.max_item_count)
                                    if collection is not None else (minimum, maximum))
            if metadata is not None and metadata.default_kind and (self._default_enum_type(field_value, types) is not None or self._default_collection(field_value, types) is not None):
                runtime_type = typ
            if self.common_projection or not self.common_output_names:
                rows.extend(self._constraint_decorators(field_value, types, 'python'))
            embedded = bool(metadata and metadata.element_kind is ElementKind.EMBEDDED)
            if isinstance(field_value, ResolutionTerminalTypeNode) and field_value.resolution_terminal_type_node_kind is ResolutionTerminalTypeNodeKind.VARIANT_OBJECT and field_value.format.startswith('sibling:'):
                _, schema_id, schema_version = field_value.format.split(':')
                default_expression += f', variant_schema_id_field={schema_id!r}, variant_schema_version_field={schema_version!r}'
            rows.extend(_embedding_annotations(field_member, node, 'python'))
            if any(child is field_member for _, child in xml_members):
                wire = field_member.xml_wire
                rows.append(f'    @AIaDataObjectFieldXmlSchema(namespace={wire.namespace_uri!r}, '
                             f'namespace_local_name={wire.local_name!r}, value_kind=AInXmlNamedValueKind.{wire.value_kind}'
                             + self._xml_collection_arguments(field_member, types, 'python') + ')\n')
            if self.common_projection or not self.common_output_names:
                rows.append(f'    @AIaDataObjectField('
                         + f'dataFieldName={original!r}, '
                         + f'presence=AInFieldPresenceKind.{"REQUIRED" if minimum else "ALLOWED"}, '
                         + f'allows_null={bool(metadata and metadata.is_null_allowed)!r}'
                         + (f', expected_type={runtime_type}' if runtime_type else '')
                         + f', order={field_order}, min_item_count={count_min}, max_item_count={count_max}'
                         + f', is_empty_allowed={bool(metadata and metadata.is_empty_allowed)!r}'
                         + default_expression + ')\n')
                if metadata is not None and metadata.default_kind:
                    factory, arguments = self._default_factory_arguments(field_value, types, metadata.default_value, typ, 'python')
                    locDefaultFactories.add(factory)
                    rows.append('    @AIaDataObjectFieldDefault(kind=AInDataObjectFieldDefaultKind.'
                                + metadata.default_kind
                                + ', default_value_factory=AIaCategoryProviderFactoryDefinition('
                                + f'AIiFieldDefault{factory}ValueFactory), default_arguments=('
                                + arguments + (',' if arguments else '') + '))\n')
            rows.extend(('    @abstractmethod\n', f'    def {getter}(self) -> {typ}:\n',
                         f'        """Return {doc} ({required}, cardinality {minimum}..{maximum})."""\n',
                         '        raise NotImplementedError\n\n'))
        if locDefaultFactories:
            locImports = (
                'from eu.algites.lib.data.dataobject.aia_data_object_field_default import AIaDataObjectFieldDefault\n'
                'from eu.algites.lib.data.dataobject.ain_data_object_field_default_kind import AInDataObjectFieldDefaultKind\n'
                'from eu.algites.lib.factory.cpdiscovery.aia_category_provider_factory_definition import AIaCategoryProviderFactoryDefinition\n'
            )
            for locFactory in sorted(locDefaultFactories):
                locImports += (
                    f'from eu.algites.lib.data.dataobject.aii_field_default_{locFactory.lower()}_value_factory '
                    f'import AIiFieldDefault{locFactory}ValueFactory\n'
                )
            # Keep runtime imports outside any TYPE_CHECKING block.
            locImportPosition = rows[0].index('from abc import ABC, abstractmethod')
            rows[0] = rows[0][:locImportPosition] + locImports + rows[0][locImportPosition:]
        source = ''.join(rows)
        pattern = r'^    __(?:data_object|json_schema|yaml_schema|xml_schema)__ = (AI\w+\(.*\))$'
        declarations = re.findall(pattern, source, re.M)
        source = re.sub(pattern + r'\n', '', source, flags=re.M)
        return source.replace(f'class {name}(', ''.join('@' + declaration + '\n' for declaration in declarations) + f'class {name}(', 1)
