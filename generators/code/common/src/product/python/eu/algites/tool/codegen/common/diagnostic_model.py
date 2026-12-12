"""Structured Codegen diagnostics shared by independent Defs and SDO CLIs."""
from __future__ import annotations

from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_fatal as _catalog_fatal

from eu.algites.tool.codegen.common.ais_common_codegen_diagnostic_ids import AIsCommonCodegenDiagnosticIds
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text as _catalog_text, catalog_validation as _catalog_validation

from dataclasses import dataclass
from enum import Enum


class AInCodegenDiagnosticSeverity(str, Enum):
    """Ordered diagnostic severity; ERROR invalidates input; FATAL aborts the operation."""

    TRACE = 'TRACE'
    DEBUG = 'DEBUG'
    INFO = 'INFO'
    WARNING = 'WARNING'
    ERROR = 'ERROR'
    FATAL = 'FATAL'


@dataclass(frozen=True, slots=True)
class AIcdCodegenDiagnostic:
    """One source-located diagnostic, independent of display formatting.

    Args:
        severity: Ordered severity to use for grouping and presentation.
        message: Nonempty human-readable explanation.
        hint: Optional corrective advice; mandatory for validation errors.
        source: Exact source file/identifier, if known.
        location: Field, JSON Pointer, XPath or CLI option, if known.
    """

    severity: AInCodegenDiagnosticSeverity
    message: str
    hint: str | None = None
    source: str | None = None
    location: str | None = None
    definition_id: str | None = None

    def __post_init__(self) -> None:
        if not isinstance(self.severity, AInCodegenDiagnosticSeverity):
            raise _catalog_fatal(AIsCommonCodegenDiagnosticIds.Fatal.F00002__DIAGNOSTIC_SEVERITY_MUST_BE_AN_AINCODEGENDIAGNOSTICSEVERITY, ())
        if not self.message or not self.message.strip():
            raise _catalog_fatal(AIsCommonCodegenDiagnosticIds.Fatal.F00003__DIAGNOSTIC_MESSAGE_MUST_NOT_BE_BLANK, ())
        if self.severity is AInCodegenDiagnosticSeverity.ERROR and (
                self.hint is None or not self.hint.strip()):
            raise _catalog_fatal(AIsCommonCodegenDiagnosticIds.Fatal.F00004__ERROR_DIAGNOSTICS_REQUIRE_AN_ACTIONABLE_HINT, ())
