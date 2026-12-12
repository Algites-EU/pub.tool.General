package eu.algites.tool.codegen.common;

import org.testng.annotations.Test;
import static org.testng.Assert.*;

/** Regression coverage for catalog resolution and structured diagnostic IDs. */
public final class AItcCatalogDiagnosticRuntimeTest {
    @Test public void catalogDiagnosticIdAndHint() {
        String locId = AIsCommonCodegenDiagnosticIds.Error.E00098__EXPECTS_TRUE_OR_FALSE;
        var locOccurrence = AIsCatalogDiagnostics.resolve(locId, "example", "bad");
        assertTrue(locOccurrence.message().contains("example"));
        assertTrue(locOccurrence.message().contains("bad"));
        assertNotNull(locOccurrence.hint());
        var locError = AIsCatalogDiagnostics.validation(locId, new String[]{"example", "bad"});
        assertEquals(AIcdCodegenDiagnostic.fromError(locError).definitionId(), locId);
    }
}
