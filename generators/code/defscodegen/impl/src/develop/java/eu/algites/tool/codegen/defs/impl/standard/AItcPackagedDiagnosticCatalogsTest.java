package eu.algites.tool.codegen.defs.impl.standard;
import java.util.Map;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public final class AItcPackagedDiagnosticCatalogsTest {
    @Test public void packagedCatalogs() {
        var locFactory = new AIcDefsDiagnosticCatalogProviderFactory();
        for (String locLevel : new String[] {"error", "warning", "info", "debug", "trace"}) {
            var locCatalog = locFactory.createInstance("algites-codegen-defs-" + locLevel, null);
            expectThrows(IllegalArgumentException.class, () -> locCatalog.create("not-defined", Map.of()));
        }
    }
}
