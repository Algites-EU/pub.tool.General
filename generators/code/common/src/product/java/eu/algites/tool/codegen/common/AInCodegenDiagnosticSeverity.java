package eu.algites.tool.codegen.common;

/**
 * Increasing levels of source-located Codegen diagnostics.
 * {@link #ERROR} invalidates input; {@link #FATAL} aborts the operation immediately.
 *
 * @author linhart1
 */
public enum AInCodegenDiagnosticSeverity {
    /** Developer-only details, shown when ALGITES_CODEGEN_DEBUG is enabled. */
    TRACE,
    DEBUG,
    /** Progress or explanatory information without a validation failure. */
    INFO,
    /** Recoverable issue that does not prevent generation. */
    WARNING,
    /** Input/configuration failure that prevents publishing generated output. */
    ERROR,
    /** Unrecoverable operation failure; never aggregated as a validation issue. */
    FATAL
}
