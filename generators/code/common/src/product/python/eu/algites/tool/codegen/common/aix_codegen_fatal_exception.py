"""An unrecoverable Codegen failure, distinct from user validation errors."""


class AIxCodegenFatalException(RuntimeError):
    """Abort the current generation immediately and retain diagnostic provenance.

    The traceback and original cause (via Python exception chaining) are always
    relevant to diagnosing this failure. The exception is never a ValueError.
    """

    def __init__(self, message: str, hint: str | None = None, *,
                 definition_id: str | None = None, source: str | None = None,
                 location: str | None = None) -> None:
        self.message = message
        self.hint = hint
        self.definition_id = definition_id
        self.source = source
        self.location = location
        super().__init__(message)

    def __str__(self) -> str:
        """Include the catalog identity and hint even in an uncaught traceback."""
        return ('[' + self.definition_id + '] ' if self.definition_id else '') + self.message + (
            ' Hint: ' + self.hint if self.hint else '')
