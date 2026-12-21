package eu.algites.tool.codegen.sdo.impl.standard;
import java.util.Map;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public final class AItcPackagedDiagnosticCatalogsTest {
    @Test public void packagedCatalogs() {
        var locFactory = new AIcSdoDiagnosticCatalogProviderFactory();
        assertNotNull(locFactory.getClass().getResource("/eu/algites/tool/codegen/sdo/diagnostic/catalog-error.yml"));
        assertNotNull(locFactory.getClass().getResource("/eu/algites/tool/codegen/sdo/diagnostic/catalog-warning.yml"));
        assertNotNull(locFactory.getClass().getResource("/eu/algites/tool/codegen/sdo/diagnostic/catalog-info.yml"));
        assertNotNull(locFactory.getClass().getResource("/eu/algites/tool/codegen/sdo/diagnostic/catalog-debug.yml"));
        assertNotNull(locFactory.getClass().getResource("/eu/algites/tool/codegen/sdo/diagnostic/catalog-trace.yml"));
        assertNotNull(locFactory.getClass().getResource("/eu/algites/tool/codegen/sdo/diagnostic/catalog-fatal.yml"));
        for (String locLevel : new String[] {"ERR", "WRN", "INF", "DBG", "TRC", "FTL"}) {
            String locCategory = "ALG-CDG-SDO-" + locLevel;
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
        var locFactory = new AIcSdoDiagnosticCatalogProviderFactory();
        {
            var locCatalog = locFactory.createInstance("ALG-CDG-SDO-ERR", null);
            String locId = "ALG-CDG-SDO-ERR-00001";
            assertNotNull(locCatalog.getDefinition(locId));
            var locOccurrence = locCatalog.create(locId, Map.of("p1", "sample"));
            assertEquals(locOccurrence.definitionId(), locId);
            assertEquals(locOccurrence.message(), "Naming catalog sample not found in importlib.resources or as a direct file in any sys.path directory");
        }
        {
            var locCatalog = locFactory.createInstance("ALG-CDG-SDO-FTL", null);
            String locId = "ALG-CDG-SDO-FTL-00001";
            assertNotNull(locCatalog.getDefinition(locId));
            var locOccurrence = locCatalog.create(locId, Map.of("p1", "sample"));
            assertEquals(locOccurrence.definitionId(), locId);
            assertEquals(locOccurrence.message(), "Missing packaged Codegen defaults: sample");
        }
    }
}
