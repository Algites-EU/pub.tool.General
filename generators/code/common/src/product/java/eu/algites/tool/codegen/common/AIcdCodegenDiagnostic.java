package eu.algites.tool.codegen.common;

import eu.algites.lib.diagnostic.AInDiagnosticSeverity;

import eu.algites.tool.codegen.common.AIsCommonCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import java.util.Objects;

/**
 * Immutable diagnostic with severity and optional source provenance.
 * The message is kept separate from the remediation hint and location.
 *
 * @param severity ordered diagnostic severity; must not be null
 * @param message nonblank explanation of the observed condition
 * @param hint suggested correction; required for errors, optional otherwise
 * @param source source path or artifact identifier, or null if unknown
 * @param location XPath/JSON Pointer/declaration, or null if unknown
 * @author linhart1
 */
public record AIcdCodegenDiagnostic(AInDiagnosticSeverity severity, String message,
        String hint, String source, String location, String definitionId) {
    public AIcdCodegenDiagnostic(AInDiagnosticSeverity severity, String message, String hint, String source, String location) {
        this(severity, message, hint, source, location, null);
    }
    /**
     * Validates a structured diagnostic without altering its original message.
     *
     * @throws NullPointerException if severity or message is null
     * @throws IllegalArgumentException if message is blank, or an error has no hint
     */
    public AIcdCodegenDiagnostic {
        Objects.requireNonNull(severity, "severity");
        Objects.requireNonNull(message, "message");
        if (message.isBlank()) throw AIsCatalogDiagnostics.fatal(AIsCommonCodegenDiagnosticIds.Fatal.F00003__DIAGNOSTIC_MESSAGE_MUST_NOT_BE_BLANK, new String[]{});
        if (severity == AInDiagnosticSeverity.ERROR && (hint == null || hint.isBlank()))
            throw AIsCatalogDiagnostics.fatal(AIsCommonCodegenDiagnosticIds.Fatal.F00004__ERROR_DIAGNOSTICS_REQUIRE_AN_ACTIONABLE_HINT, new String[]{});
    }

    /**
     * Convert an existing validation exception without changing its semantics.
     *
     * @param error nonnull validation exception with source and hint
     * @return severity ERROR diagnostic retaining the original text
     * @throws NullPointerException if error is null
     */
    public static AIcdCodegenDiagnostic fromError(AIxCodegenValidationException error) {
        Objects.requireNonNull(error, "error");
        return new AIcdCodegenDiagnostic(AInDiagnosticSeverity.ERROR,
                error.getMessage(), error.getHint(), error.getSource(), error.getLocation(), error.getDefinitionId());
    }
}
