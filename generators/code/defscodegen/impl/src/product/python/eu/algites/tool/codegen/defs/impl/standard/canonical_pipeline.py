"""Native source-to-validated-canonical-model service for new Defs Codegen.

Input sources retain their technology and resource identity. The pipeline collects
all declarations before cross-source merging and reference resolution, validates
the linked generated schema contract, and only then normalizes structural groups.
The deprecated generator has no runtime dependency on or from this module.
"""
from __future__ import annotations

from eu.algites.tool.codegen.defs.impl.standard.ais_defs_codegen_diagnostic_ids import AIsDefsCodegenDiagnosticIds
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text as _catalog_text, catalog_validation as _catalog_validation

from dataclasses import dataclass, field
from collections.abc import Iterable, Mapping
from typing import Any

from eu.algites.tool.codegen.common.naming_profiles import AIcdCodegenNamingProfile
from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    AIngSourceInputKind_1 as SourceKind,
    AIcgdType_1 as TypeNode,
)
from eu.algites.tool.codegen.defs.impl.standard.canonical_schema_frontend import (
    AIcDefsCodegenCanonicalSchemaFrontend,
)
from .canonical_dependency_registry import AIcDefsCodegenCanonicalDependencyRegistry
from .canonical_identity_index import SchemaIdentityKey, TypeIdentityKey
from eu.algites.tool.codegen.defs.impl.standard.canonical_model_merger import (
    merge_structured,
)
from eu.algites.tool.codegen.defs.impl.standard.canonical_model_linker import (
    AIcDefsCodegenCanonicalModelLinker,
)
from eu.algites.tool.codegen.defs.impl.standard.canonical_contract_payload import (
    AIcDefsCodegenCanonicalContractPayload,
)


@dataclass(frozen=True)
class AIcdDefsCodegenSourceDocument:
    """One input document with technology-specific parsed content and source URI.

    JSONDEFS/YAMLDEFS use a parsed object Mapping; XMLDEFS uses the XSD source
    text. The parser fails closed for unsupported node structures and references.
    """
    kind: SourceKind
    resource: str
    content: Mapping[str, Any] | str | bytes
    root_name: str = ""
    source_version: str = ""
    semantic_folder_path: str = ""
    schema_identity_key: SchemaIdentityKey | None = None

    def effective_schema_identity(self):
        if self.schema_identity_key is not None:
            return self.schema_identity_key
        from .canonical_schema_identity import extract_schema_identity
        return extract_schema_identity(self.kind, self.content, self.resource)

    def __post_init__(self) -> None:
        if not self.resource or not isinstance(self.kind, SourceKind):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00168__EACH_SOURCE_REQUIRES_A_TYPED_INPUT_KIND_AND_NONEMPTY))
        if self.kind is SourceKind.XMLDEFS and not isinstance(self.content, (str, bytes)):
            raise TypeError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00169__XMLDEFS_INPUT_REQUIRES_XSD_TEXT_OR_BYTES))
        if self.kind is not SourceKind.XMLDEFS and not isinstance(self.content, Mapping):
            raise TypeError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00170__JSONDEFS_YAMLDEFS_INPUT_REQUIRES_A_PARSED_SCHEMA_MAPPING))


@dataclass(frozen=True)
class AIcdDefsCodegenCanonicalPipelineResult:
    """Fully linked and normalized graph and its exact validated generated payload."""
    types: tuple[TypeNode, ...]
    payload: Mapping[str, Any]
    semantic_descriptions: Mapping[str, Any] = field(default_factory=dict)
    name_assignments: Mapping[str, Any] = field(default_factory=dict)
    dependencies: AIcDefsCodegenCanonicalDependencyRegistry | None = None
    identity_keys: Mapping[str, TypeIdentityKey] = field(default_factory=dict)

    def resolver(self, a_external_contracts=None):
        from .canonical_model_resolver import AIcDefsCodegenCanonicalModelResolver
        external_keys = {alias: contract['identity'] for alias, contract in (a_external_contracts or {}).items()
                         if contract.get('identity') is not None}
        return AIcDefsCodegenCanonicalModelResolver(self.types, self.dependencies,
                                                   {**external_keys, **self.identity_keys})


class AIcDefsCodegenCanonicalPipeline:
    """Coordinates source frontends, merging, linking, validation, normalization."""

    def __init__(self, naming: AIcdCodegenNamingProfile, schema: Mapping[str, Any],
                 *, external_xsd_types: frozenset[str] = frozenset(),
                 external_xsd_documents: Mapping[str, bytes] | None = None,
                 external_scalar_schemas: Mapping[str, Mapping[str, Any]] | None = None,
                 dependency_documents=()):
        """Require an explicit resolved naming profile and a generated contract schema."""
        if not isinstance(schema, Mapping) or not schema:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00171__CANONICAL_CONTRACT_JSON_SCHEMA_IS_MANDATORY))
        self.frontend = AIcDefsCodegenCanonicalSchemaFrontend(
            naming, external_xsd_types=external_xsd_types,
            external_xsd_documents=external_xsd_documents,
            external_scalar_schemas=external_scalar_schemas)
        self.schema = schema
        self.naming = naming
        self.dependency_documents = tuple(dependency_documents)
        self.external_xsd_types = external_xsd_types
        self.external_xsd_documents = external_xsd_documents or {}
        self.external_scalar_schemas = external_scalar_schemas or {}

    def process(self, documents: Iterable[AIcdDefsCodegenSourceDocument],
                *, external_parents: Iterable[str] = (),
                identity_kind="SCHEMA_NAMESPACE_ID_OR_FOLDER_PATH",
                conflict_kind="SEMANTIC_NAME_SIMPLE_NUMBER_POSTFIX",
                disambiguation_kind="ON_CONFLICT", resolve_names=True
                ) -> AIcdDefsCodegenCanonicalPipelineResult:
        """Return validated canonical types with stable cross-technology provenance.

        Raises:
            ValueError: Empty inputs, incompatible declarations, missing references
                or invalid generated contract (the first failure is diagnostic).
        """
        source_types: list[TypeNode] = []
        document_uris: dict[str, str] = {}
        document_aliases: dict[str, str] = {}
        documents = tuple(documents)
        external_keys = {alias: value['identity'] for alias, value in external_parents.items()
                         if isinstance(value, Mapping) and value.get('identity') is not None} if isinstance(external_parents, Mapping) else {}
        external_parents = tuple(external_parents)
        for source in documents:
            if isinstance(source, AIcdDefsCodegenSourceDocument) and isinstance(source.content, Mapping):
                self.frontend.register_json_schema(source.content, source.resource)
        for source in documents:
            if not isinstance(source, AIcdDefsCodegenSourceDocument):
                raise TypeError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00173__EVERY_INPUT_MUST_BE_A_TYPED_SOURCE_DOCUMENT))
            try:
                if source.kind is SourceKind.XMLDEFS:
                    source_types.extend(self.frontend.load_xsd(source.content, source.resource, source_version=source.source_version))
                else:
                    declared_uri = source.content.get('$id')
                    if isinstance(declared_uri, str) and declared_uri:
                        document_uris[source.resource] = declared_uri
                    locTypes = self.frontend.load_json_or_yaml_types(
                        source.content, source.resource, source.kind,
                        root_name=source.root_name, source_version=source.source_version)
                    source_types.extend(locTypes)
                    locRef = source.content.get('$ref')
                    if isinstance(locRef, str) and locRef.startswith('#/$defs/') and not any(
                            b.source_pointer == '#' for t in locTypes
                            for bs in t.source_bindings.values() for b in bs):
                        document_aliases[source.resource] = locRef
            except (ValueError, TypeError, KeyError, NotImplementedError) as exc:
                # Preserve any JSON Pointer / XML position reported by the frontend.
                # A diagnostic without its input resource is not actionable when a
                # bootstrap batch contains many different schema documents.
                raise ValueError(f'{source.resource}: {exc}') from exc
        if not source_types:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00172__NO_CANONICAL_TYPE_DECLARATIONS_WERE_FOUND_IN_THE_SUPPLIED))
        from .canonical_semantic_identity import prepare_declarations, plan_canonical_names, _schema_identity, SemanticStructureIdentityPathResolutionKind
        scoped, _ = prepare_declarations(source_types, documents, identity_kind)
        schemas = {doc.resource: doc.effective_schema_identity() for doc in documents}
        merged, keys = merge_structured(scoped, {resource: key for resource, key in schemas.items() if key is not None},
                                a_document_aliases=document_aliases,
                                a_legacy_schema_names={doc.resource: _schema_identity(doc, SemanticStructureIdentityPathResolutionKind(identity_kind))
                                                       for doc in documents if schemas[doc.resource] is None})
        descriptions, assignments = {}, {}
        if resolve_names:
            merged, descriptions, assignments = plan_canonical_names(
                merged, documents, identity_kind, conflict_kind, disambiguation_kind, a_identity_keys={alias: key for alias, key in keys.items() if key.schema_identity in schemas.values()})
        keys = {**external_keys, **keys}
        dependencies = AIcDefsCodegenCanonicalDependencyRegistry(
            self.naming, self.dependency_documents, primary_documents=documents,
            external_xsd_types=self.external_xsd_types,
            external_xsd_documents=self.external_xsd_documents,
            external_scalar_schemas=self.external_scalar_schemas, identity_kind=identity_kind)
        linked = AIcDefsCodegenCanonicalModelLinker.link(
            merged, schema=self.schema, external_parents=external_parents,
            document_uris=document_uris, document_aliases=document_aliases, a_identity_keys=keys,
            a_external_identity_resolver=dependencies.identity_key)
        return AIcdDefsCodegenCanonicalPipelineResult(
            linked, AIcDefsCodegenCanonicalContractPayload.emit(linked, keys, external_parents), descriptions, assignments,
            dependencies, keys)
