package eu.algites.tool.codegen.common;
import java.util.Map;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public final class AItcPackagedDiagnosticCatalogsTest {
    @Test public void packagedCatalogs() {
        var locFactory = new AIcCommonDiagnosticCatalogProviderFactory();
        for (String locLevel : new String[] {"ERR", "WRN", "INF", "DBG", "TRC", "FTL"}) {
            var locCatalog = locFactory.createInstance("ALG-CDG-CMN-" + locLevel, null);
            expectThrows(IllegalArgumentException.class, () -> locCatalog.create("not-defined", Map.of()));
        }
    }
}
