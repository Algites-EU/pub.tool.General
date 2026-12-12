package eu.algites.tool.codegen.sdo.impl.standard;
import java.util.Map;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public final class AItcPackagedDiagnosticCatalogsTest {
    @Test public void packagedCatalogs() {
        var locFactory = new AIcSdoDiagnosticCatalogProviderFactory();
        for (String locLevel : new String[] {"ERR", "WRN", "INF", "DBG", "TRC", "FTL"}) {
            var locCatalog = locFactory.createInstance("ALG-CDG-SDO-" + locLevel, null);
            expectThrows(IllegalArgumentException.class, () -> locCatalog.create("not-defined", Map.of()));
        }
    }
}
