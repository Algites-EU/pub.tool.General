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
from eu.algites.tool.codegen.defs.impl.standard.canonical_model_merger import (
    AIcDefsCodegenCanonicalModelMerger,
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


class AIcDefsCodegenCanonicalPipeline:
    """Coordinates source frontends, merging, linking, validation, normalization."""

    def __init__(self, naming: AIcdCodegenNamingProfile, schema: Mapping[str, Any],
                 *, external_xsd_types: frozenset[str] = frozenset(),
                 external_xsd_documents: Mapping[str, bytes] | None = None,
                 external_scalar_schemas: Mapping[str, Mapping[str, Any]] | None = None):
        """Require an explicit resolved naming profile and a generated contract schema."""
        if not isinstance(schema, Mapping) or not schema:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00171__CANONICAL_CONTRACT_JSON_SCHEMA_IS_MANDATORY))
        self.frontend = AIcDefsCodegenCanonicalSchemaFrontend(
            naming, external_xsd_types=external_xsd_types,
            external_xsd_documents=external_xsd_documents,
            external_scalar_schemas=external_scalar_schemas)
        self.schema = schema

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
        from .canonical_semantic_identity import prepare_declarations, plan_canonical_names
        scoped, fingerprints = prepare_declarations(source_types, documents, identity_kind)
        merged = AIcDefsCodegenCanonicalModelMerger.merge(scoped)
        descriptions, assignments = {}, {}
        if resolve_names:
            merged, descriptions, assignments = plan_canonical_names(
                merged, documents, identity_kind, conflict_kind, disambiguation_kind)
        linked = AIcDefsCodegenCanonicalModelLinker.link(
            merged, schema=self.schema, external_parents=external_parents,
            document_uris=document_uris, document_aliases=document_aliases)
        return AIcdDefsCodegenCanonicalPipelineResult(
            linked, AIcDefsCodegenCanonicalContractPayload.emit(linked), descriptions, assignments)
