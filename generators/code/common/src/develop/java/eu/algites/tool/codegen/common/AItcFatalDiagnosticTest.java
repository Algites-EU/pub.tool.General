package eu.algites.tool.codegen.common;

import eu.algites.lib.diagnostic.AInDiagnosticSeverity;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

/** Verifies fatal diagnostic identity, cause retention and fail-fast semantics. */
public final class AItcFatalDiagnosticTest {
    /** Fatal failures must always carry a stack trace and cannot become validation errors. */
    @Test public void fatalReportsCauseAndTrace() {
        String locId = AIsCommonCodegenDiagnosticIds.Fatal.F00001__VALIDATION_HINT_MUST_NOT_BE_BLANK;
        assertEquals(locId, "ALG-CDG-CMN-FTL-00001");
        var locCause = new IllegalStateException("original cause");
        var locError = AIsCatalogDiagnostics.fatal(locId, new String[]{}, locCause);
        assertSame(locError.getCause(), locCause);
        assertEquals(locError.getDefinitionId(), locId);
        var locBytes = new ByteArrayOutputStream();
        assertTrue(AIcCodegenDiagnostics.report(locError, "Codegen", null, new PrintStream(locBytes)));
        String locOutput = locBytes.toString(StandardCharsets.UTF_8);
        assertTrue(locOutput.contains("FATAL"));
        assertTrue(locOutput.contains(locId));
        assertTrue(locOutput.contains("original cause"));
        assertTrue(locOutput.contains("at eu.algites."));
    }

    /** Fatal severity is thrown immediately rather than waiting for batch completion. */
    @Test public void fatalIsNotAggregated() {
        var locBatch = new AIcCodegenValidationBatch(false);
        expectThrows(AIxCodegenFatalException.class, () -> locBatch.addDiagnostic(
                AInDiagnosticSeverity.FATAL, "internal failure", "inspect implementation", null, null));
    }
}
