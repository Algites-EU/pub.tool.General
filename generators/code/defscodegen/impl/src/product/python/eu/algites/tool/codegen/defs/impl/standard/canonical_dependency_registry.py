"""Lookup-only canonical source declarations of verified Defs dependencies.

The registry owns an independent frontend context. It indexes source resources
first and materializes canonical declarations on demand, so a dependency that
is never inspected does not introduce new generation requirements. Its nodes
retain symbolic reference/inheritance identities; linking them to the primary
graph is deliberately a separate operation.
"""
from collections.abc import Mapping
from urllib.parse import urljoin
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text
from .ais_defs_codegen_diagnostic_ids import AIsDefsCodegenDiagnosticIds as Diagnostics
from .canonical_generated_model import AIngSourceInputKind_1 as SourceKind
from .canonical_schema_frontend import AIcDefsCodegenCanonicalSchemaFrontend


class AIcDefsCodegenCanonicalDependencyRegistry:
    def __init__(self, naming, documents=(), *, primary_documents=(),
                 external_xsd_types=frozenset(), external_xsd_documents=None,
                 external_scalar_schemas=None, identity_kind="SCHEMA_NAMESPACE_ID_OR_FOLDER_PATH"):
        # Import locally because the source document is owned by the pipeline.
        from .canonical_pipeline import AIcdDefsCodegenSourceDocument
        self._naming = naming
        self._documents = {}
        self._declarations = {}
        self._aliases = None
        self._merged = None
        self._identity_index = None
        self._identity_kind = identity_kind
        self._external_xsd_types = external_xsd_types
        self._xsd_documents = dict(external_xsd_documents or {})
        self._scalars = dict(external_scalar_schemas or {})
        primary = {doc.resource for doc in primary_documents}
        primary_json_ids = {doc.content.get("$id") for doc in primary_documents
                            if isinstance(doc.content, Mapping) and doc.content.get("$id")}
        seen_json = {}
        primary_xml = {self._xml_bytes(doc.content) for doc in primary_documents
                       if doc.kind is SourceKind.XMLDEFS}
        seen_xml = set(primary_xml)

        def register(doc):
            if doc.resource in primary:
                return
            if doc.kind is SourceKind.XMLDEFS:
                content = self._xml_bytes(doc.content)
                self._xsd_documents.setdefault(doc.resource, doc.content)
                if content in seen_xml:
                    return
                seen_xml.add(content)
            else:
                uri = doc.content.get('$id')
                if uri in primary_json_ids:
                    return
                if uri:
                    prior = seen_json.get((doc.kind, uri))
                    if prior is not None and prior.content == doc.content:
                        return
                    seen_json[(doc.kind, uri)] = doc
            previous = self._documents.setdefault(doc.resource, doc)
            if previous != doc:
                # The same representation selected from sources may also be
                # present as a verified resolver result with no filename metadata.
                if previous.kind != doc.kind or previous.content != doc.content:
                    raise ValueError(catalog_text(Diagnostics.Error.E00745__CONFLICTING_DEPENDENCY_SOURCE, doc.resource))

        for doc in documents:
            register(doc)
        for resource, content in (external_xsd_documents or {}).items():
            register(AIcdDefsCodegenSourceDocument(SourceKind.XMLDEFS, resource, content))
        for resource, content in self._scalars.items():
            if '#' not in resource and resource not in self._documents:
                kind = SourceKind.YAMLDEFS if resource.endswith('.yamldef.schema.json') else SourceKind.JSONDEFS
                register(AIcdDefsCodegenSourceDocument(kind, resource, content))

    @staticmethod
    def _xml_bytes(content):
        return content.encode('utf-8') if isinstance(content, str) else content

    @property
    def resources(self):
        return tuple(self._documents)

    def declarations(self, resource):
        """Return the same canonical declaration objects on repeated access."""
        if resource not in self._declarations:
            doc = self._documents[resource]
            frontend = AIcDefsCodegenCanonicalSchemaFrontend(
                self._naming, external_xsd_types=self._external_xsd_types,
                external_xsd_documents=self._xsd_documents,
                external_scalar_schemas=self._scalars)
            for source in self._documents.values():
                if isinstance(source.content, Mapping):
                    frontend.register_json_schema(source.content, source.resource)
            try:
                if doc.kind is SourceKind.XMLDEFS:
                    nodes = frontend.load_xsd(doc.content, resource, source_version=doc.source_version)
                else:
                    nodes = frontend.load_json_or_yaml_types(
                        doc.content, resource, doc.kind, root_name=doc.root_name,
                        source_version=doc.source_version)
            except (ValueError, TypeError, KeyError, NotImplementedError) as exc:
                raise ValueError(f'{resource}: {exc}') from exc
            self._declarations[resource] = tuple(nodes)
        return self._declarations[resource]

    def _index(self):
        """Index exact source aliases without materializing unrelated declarations."""
        from .canonical_semantic_identity import concrete_identity
        aliases = {}

        def add(alias, resource, pointer):
            if alias:
                aliases.setdefault(alias, set()).add((resource, pointer))

        for resource, doc in self._documents.items():
            if doc.kind is SourceKind.XMLDEFS:
                root, _ = AIcDefsCodegenCanonicalSchemaFrontend._parse_xsd_scopes(doc.content)
                ns = root.get('targetNamespace', '')
                for child in root:
                    tag = child.tag.removeprefix('{http://www.w3.org/2001/XMLSchema}')
                    name = child.get('name')
                    if not name or tag not in ('complexType', 'simpleType', 'element', 'group'):
                        continue
                    qname = ('{' + ns + '}' if ns else '') + name
                    symbol = 'xml:' + ('element' if tag == 'element' else 'group' if tag == 'group' else 'type') + ':' + qname
                    add(symbol, resource, symbol)
                    if tag not in ('element', 'group'):
                        add(qname, resource, symbol)
                continue
            schema = doc.content
            base = str(schema.get('$id') or resource).rstrip('#')
            logical = str(schema.get('x-algites-schema-id') or base)
            definitions = {'#': schema}
            for container in ('$defs', 'definitions'):
                entries = schema.get(container, {})
                if isinstance(entries, Mapping):
                    for name, value in entries.items():
                        definitions['#/' + container + '/' + str(name).replace('~', '~0').replace('/', '~1')] = value
            for pointer, value in definitions.items():
                if not isinstance(value, Mapping):
                    continue
                for origin in {resource, base}:
                    add(origin + pointer, resource, pointer)
                    if pointer == '#':
                        add(origin, resource, pointer)
                    if value.get('$anchor'):
                        add(origin + '#' + value['$anchor'], resource, pointer)
                identity = str(value.get('x-algites-schema-id') or value.get('$id') or
                               (logical if pointer == '#' else logical + pointer))
                add(identity, resource, pointer)
                add(concrete_identity(identity, value.get('x-algites-schema-version',
                    schema.get('x-algites-schema-version', doc.source_version))), resource, pointer)
                if pointer != '#' and value.get('$id'):
                    add(urljoin(base, value['$id']), resource, pointer)
        self._aliases = aliases

    def _canonical_types(self):
        if self._merged is None:
            from .canonical_semantic_identity import prepare_declarations
            from .canonical_model_merger import merge_structured
            roots = tuple(node for resource in self.resources for node in self.declarations(resource))
            scoped, _ = prepare_declarations(roots, tuple(self._documents.values()), self._identity_kind)
            schemas = {doc.resource: key for doc in self._documents.values()
                       if (key := doc.effective_schema_identity()) is not None}
            self._merged, self._identity_keys = merge_structured(scoped, schemas)
        return self._merged

    def _structured_index(self):
        if self._identity_index is None:
            from .canonical_identity_index import CanonicalIdentityIndex
            schemas = {doc.resource: key for doc in self._documents.values()
                       if (key := doc.effective_schema_identity()) is not None}
            roots = self._canonical_types() if schemas else ()
            keys = self._identity_keys if schemas else {}
            self._identity_index = CanonicalIdentityIndex(roots, keys)
        return self._identity_index

    def identity_key(self, a_alias):
        """Return the existing canonical key of a registered source alias."""
        if self._aliases is None:
            self._index()
        if a_alias not in self._aliases:
            return None
        node = self.resolve(a_alias)
        if node is None or not any(binding.schema_id for bindings in node.source_bindings.values() for binding in bindings):
            return None
        return self._identity_keys.get(node.identity)

    def resolve_type(self, a_identity):
        return self._structured_index().resolve_type(a_identity)

    def resolve_types_ignoring_schema_path_prefix(self, a_identity):
        return self._structured_index().resolve_types_ignoring_schema_path_prefix(a_identity)

    def resolve(self, identity, *, kind=None):
        """Resolve source aliases to shared canonical declarations."""
        from .canonical_semantic_identity import logical_identity
        if self._aliases is None:
            self._index()
        origins = self._aliases.get(identity, ())
        matches = {}
        for node in self._canonical_types():
            for source_kind, bindings in node.source_bindings.items():
                if kind is not None and source_kind is not kind:
                    continue
                if any(identity in b.reference_identities or
                       (b.source_resource, b.source_pointer) in origins or
                       any(resource == b.source_resource and pointer in b.reference_identities
                           for resource, pointer in origins)
                       for b in bindings) or identity in (node.identity, logical_identity(node.identity)):
                    matches[node.identity] = node
        if len(matches) > 1:
            raise ValueError(catalog_text(Diagnostics.Error.E00731__AMBIGUOUS_TYPE_REFERENCE,
                'External dependency registry', identity, str(list(matches))))
        return next(iter(matches.values()), None)
