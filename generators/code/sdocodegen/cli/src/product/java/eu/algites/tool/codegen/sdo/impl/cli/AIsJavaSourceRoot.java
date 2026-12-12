package eu.algites.tool.codegen.sdo.impl.cli;

import eu.algites.tool.codegen.sdo.impl.standard.AIsSdoCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import com.sun.source.util.JavacTask;
import eu.algites.tool.codegen.common.AIxCodegenValidationException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.ToolProvider;

/** Resolves the package root of an explicitly selected Java source file. */
final class AIsJavaSourceRoot {
    private AIsJavaSourceRoot() { }

    /**
     * Resolves the package root using the actual Java package declaration, not
     * the input filename, naming convention or incidental directory names.
     * A source in the unnamed package uses its containing directory.
     */
    static Path forFile(Path aSource) throws IOException {
        Path locSource = aSource.toAbsolutePath().normalize();
        var locCompiler = ToolProvider.getSystemJavaCompiler();
        if (locCompiler == null) throw AIsCatalogDiagnostics.fatal(AIsSdoCodegenDiagnosticIds.Fatal.F00004__JAVA_SDO_CODEGEN_REQUIRES_A_JDK, new String[]{});
        var locDiagnostics = new DiagnosticCollector<JavaFileObject>();
        try (var locManager = locCompiler.getStandardFileManager(
                locDiagnostics, Locale.ROOT, StandardCharsets.UTF_8)) {
            var locTask = (JavacTask) locCompiler.getTask(null, locManager, locDiagnostics,
                    List.of("-proc:none"), null,
                    locManager.getJavaFileObjectsFromPaths(List.of(locSource)));
            var locUnits = locTask.parse().iterator();
            if (!locUnits.hasNext()) throw invalidSource(locSource, "Cannot parse Java source");
            var locUnit = locUnits.next();
            var locError = locDiagnostics.getDiagnostics().stream()
                    .filter(aDiagnostic -> aDiagnostic.getKind() == Diagnostic.Kind.ERROR).findFirst();
            if (locError.isPresent()) throw invalidSource(locSource,
                    locError.get().getMessage(Locale.ROOT));
            Path locRoot = locSource.getParent();
            if (locUnit.getPackageName() == null) return locRoot;
            String[] locParts = locUnit.getPackageName().toString().split("\\.");
            for (int locIndex = locParts.length - 1; locIndex >= 0; locIndex--) {
                if (locRoot == null || locRoot.getFileName() == null
                        || !locRoot.getFileName().toString().equals(locParts[locIndex]))
                    throw invalidSource(locSource, "Source path does not match package " + locUnit.getPackageName());
                locRoot = locRoot.getParent();
            }
            return locRoot;
        }
    }

    private static AIxCodegenValidationException invalidSource(Path aSource, String aMessage) {
        return new AIxCodegenValidationException(aMessage + ": " + aSource,
                "Select a Java source file under its declared package path.", aSource.toString(), null);
    }
}
