"""Shared, actionable validation failures for Python Defs and SDO Codegen."""
from __future__ import annotations

from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_fatal as _catalog_fatal

from eu.algites.tool.codegen.common.ais_common_codegen_diagnostic_ids import AIsCommonCodegenDiagnosticIds
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text as _catalog_text, catalog_validation as _catalog_validation


class AIxCodegenValidationException(ValueError):
    """Expected invalid configuration or input with a separate corrective hint.

    ``str(exception)`` is exactly the original validation message, so existing
    callers catching ``ValueError`` remain compatible. The hint is explicitly
    supplied by the failing validator, not inferred from the message. A source
    and location may additionally identify the declaration that failed.

    Args:
        message: Original validation message, unaltered.
        hint: Specific action the user can take to correct the issue.
        source: Optional file or artifact identifier.
        location: Optional JSON Pointer, XPath, field, or CLI option.
    """

    def __init__(self, message: str, hint: str, *, source: str | None = None,
                 location: str | None = None) -> None:
        if not hint or not hint.strip():
            raise _catalog_fatal(AIsCommonCodegenDiagnosticIds.Fatal.F00001__VALIDATION_HINT_MUST_NOT_BE_BLANK, ())
        super().__init__(message)
        self.message = message
        self.hint = hint
        self.source = source
        self.location = location
        self.definition_id: str | None = None
