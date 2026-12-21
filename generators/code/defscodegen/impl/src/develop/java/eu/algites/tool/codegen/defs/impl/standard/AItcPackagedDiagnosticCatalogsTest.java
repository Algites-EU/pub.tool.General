package eu.algites.tool.codegen.defs.impl.standard;
import java.util.Map;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public final class AItcPackagedDiagnosticCatalogsTest {
    @Test public void packagedCatalogs() {
        var locFactory = new AIcDefsDiagnosticCatalogProviderFactory();
        assertNotNull(locFactory.getClass().getResource("/eu/algites/tool/codegen/defs/diagnostic/catalog-error.yml"));
        assertNotNull(locFactory.getClass().getResource("/eu/algites/tool/codegen/defs/diagnostic/catalog-warning.yml"));
        assertNotNull(locFactory.getClass().getResource("/eu/algites/tool/codegen/defs/diagnostic/catalog-info.yml"));
        assertNotNull(locFactory.getClass().getResource("/eu/algites/tool/codegen/defs/diagnostic/catalog-debug.yml"));
        assertNotNull(locFactory.getClass().getResource("/eu/algites/tool/codegen/defs/diagnostic/catalog-trace.yml"));
        assertNotNull(locFactory.getClass().getResource("/eu/algites/tool/codegen/defs/diagnostic/catalog-fatal.yml"));
        for (String locLevel : new String[] {"ERR", "WRN", "INF", "DBG", "TRC", "FTL"}) {
            String locCategory = "ALG-CDG-DEFS-" + locLevel;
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
        var locFactory = new AIcDefsDiagnosticCatalogProviderFactory();
        {
            var locCatalog = locFactory.createInstance("ALG-CDG-DEFS-ERR", null);
            String locId = "ALG-CDG-DEFS-ERR-00001";
            assertNotNull(locCatalog.getDefinition(locId));
            var locOccurrence = locCatalog.create(locId, Map.of("p1", "sample"));
            assertEquals(locOccurrence.definitionId(), locId);
            assertEquals(locOccurrence.message(), "sample: oversized class-file metadata");
        }
        {
            var locCatalog = locFactory.createInstance("ALG-CDG-DEFS-WRN", null);
            String locId = "ALG-CDG-DEFS-WRN-00001";
            assertNotNull(locCatalog.getDefinition(locId));
            var locOccurrence = locCatalog.create(locId, Map.of("p1", "sample", "p2", "sample", "p3", "sample"));
            assertEquals(locOccurrence.definitionId(), locId);
            assertEquals(locOccurrence.message(), "Validation-only indexed map constraints are not enforced by generated DataObjects at samplesample: sample");
        }
        {
            var locCatalog = locFactory.createInstance("ALG-CDG-DEFS-FTL", null);
            String locId = "ALG-CDG-DEFS-FTL-00001";
            assertNotNull(locCatalog.getDefinition(locId));
            var locOccurrence = locCatalog.create(locId, Map.of("p1", "sample"));
            assertEquals(locOccurrence.definitionId(), locId);
            assertEquals(locOccurrence.message(), "Missing packaged Codegen defaults: sample");
        }
    }
}
