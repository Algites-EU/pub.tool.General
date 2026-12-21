package eu.algites.tool.codegen.common;
import java.util.Map;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public final class AItcPackagedDiagnosticCatalogsTest {
    @Test public void packagedCatalogs() {
        var locFactory = new AIcCommonDiagnosticCatalogProviderFactory();
        assertNotNull(locFactory.getClass().getResource("/eu/algites/tool/codegen/common/diagnostic/catalog-error.yml"));
        assertNotNull(locFactory.getClass().getResource("/eu/algites/tool/codegen/common/diagnostic/catalog-warning.yml"));
        assertNotNull(locFactory.getClass().getResource("/eu/algites/tool/codegen/common/diagnostic/catalog-info.yml"));
        assertNotNull(locFactory.getClass().getResource("/eu/algites/tool/codegen/common/diagnostic/catalog-debug.yml"));
        assertNotNull(locFactory.getClass().getResource("/eu/algites/tool/codegen/common/diagnostic/catalog-trace.yml"));
        assertNotNull(locFactory.getClass().getResource("/eu/algites/tool/codegen/common/diagnostic/catalog-fatal.yml"));
        for (String locLevel : new String[] {"ERR", "WRN", "INF", "DBG", "TRC", "FTL"}) {
            String locCategory = "ALG-CDG-CMN-" + locLevel;
            var locCatalog = locFactory.createInstance(locCategory, null);
            var locParameters = Map.of("example", "value");
            assertNull(locCatalog.getDefinition("not-defined"));
            var locFallback = locCatalog.create("not-defined", locParameters);
            assertEquals(locFallback.catalogId(), locCategory);
            assertEquals(locFallback.definitionId(), "not-defined");
            assertEquals(locFallback.parameters(), locParameters);
            assertEquals(locFallback.message(), "*** catalog " + locCategory + " does not contain the diagnostic item definition for code not-defined ***");
            assertNull(locFallback.hint());
            assertNull(locFallback.documentationUrl());
        }
    }
    @Test public void knownDefinitionsAreLoadedAndRendered() {
        var locFactory = new AIcCommonDiagnosticCatalogProviderFactory();
        {
            var locCatalog = locFactory.createInstance("ALG-CDG-CMN-ERR", null);
            String locId = "ALG-CDG-CMN-ERR-00001";
            assertNotNull(locCatalog.getDefinition(locId));
            var locOccurrence = locCatalog.create(locId, Map.of("p1", "sample"));
            assertEquals(locOccurrence.definitionId(), locId);
            assertEquals(locOccurrence.message(), "Unsupported technology: sample");
        }
        {
            var locCatalog = locFactory.createInstance("ALG-CDG-CMN-INF", null);
            String locId = "ALG-CDG-CMN-INF-00001";
            assertNotNull(locCatalog.getDefinition(locId));
            var locOccurrence = locCatalog.create(locId, Map.of("p1", "sample", "p2", "sample", "p3", "sample", "p4", "sample", "p5", "sample", "p6", "sample", "p7", "sample"));
            assertEquals(locOccurrence.definitionId(), locId);
            assertEquals(locOccurrence.message(), "sample sample artifact=sample technology=sample at=sample epochMillis=samplesample");
        }
        {
            var locCatalog = locFactory.createInstance("ALG-CDG-CMN-FTL", null);
            String locId = "ALG-CDG-CMN-FTL-00001";
            assertNotNull(locCatalog.getDefinition(locId));
            var locOccurrence = locCatalog.create(locId, Map.of());
            assertEquals(locOccurrence.definitionId(), locId);
            assertEquals(locOccurrence.message(), "Validation hint must not be blank");
        }
    }
}
