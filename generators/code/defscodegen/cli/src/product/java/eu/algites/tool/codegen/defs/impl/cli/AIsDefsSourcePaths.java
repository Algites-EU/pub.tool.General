package eu.algites.tool.codegen.defs.impl.cli;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** Explicit schema-root selection, shared by local and staged Defs inputs. */
final class AIsDefsSourcePaths {
    private static final Map<String, String> KINDS = Map.of(
            "xmldefs", ".xsd", "jsondefs", ".jsondef.schema.json",
            "yamldefs", ".yamldef.schema.json");

    private AIsDefsSourcePaths() { }

    /** The caller supplies the schema kind independently of the resource layout. */
    record Selection(Path root, Path path, String kind, boolean archived) { }
    record Schema(String kind, Path path, String packageName) { }

    private static String name(Path aPath) {
        return aPath == null || aPath.getFileName() == null ? "" : aPath.getFileName().toString();
    }

    /** Select the explicitly provided directory as the schema package root. */
    static Selection localSelection(Path aRoot, String aKind) {
        if (!KINDS.containsKey(aKind) || !Files.isDirectory(aRoot))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                    AIsDefsCodegenDiagnosticIds.Error.E00491__INVALID_DEFS_SETTING,
                    "--defs-input-paths:" + aKind + "=" + aRoot));
        return new Selection(aRoot, aRoot, aKind, false);
    }

    static void rejectSymlinkAncestors(Path aPath) throws IOException {
        for (Path locCursor = aPath; locCursor != null; locCursor = locCursor.getParent())
            if (Files.isSymbolicLink(locCursor)) throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00054__SYMLINKED_DEFS_INPUT, String.valueOf(aPath)));
    }

    /** Derive package names relative to the already identified root. */
    static String packageName(Path aFile, Path aRoot) {
        Path locRelative = aRoot.relativize(aFile);
        if (locRelative.getNameCount() < 2)
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00729__MISSING_PACKAGE_UNDER, String.valueOf(aFile), String.valueOf(aRoot)));
        var locNames = new ArrayList<String>();
        for (int locIndex = 0; locIndex < locRelative.getNameCount() - 1; locIndex++) {
            String locName = locRelative.getName(locIndex).toString();
            if (!locName.matches("[A-Za-z_$][A-Za-z0-9_$]*"))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00730__INVALID_PACKAGE_COMPONENT, String.valueOf(aFile), String.valueOf(locName)));
            locNames.add(locName);
        }
        return String.join(".", locNames);
    }

    /** Enumerate matching schemas only within the selected root or archive. */
    static List<Schema> schemas(Selection aSelection) throws IOException {
        rejectSymlinkAncestors(aSelection.path());
        var locSchemas = new ArrayList<Schema>();
        try (var locWalk = Files.isDirectory(aSelection.path())
                ? Files.walk(aSelection.path()) : Stream.of(aSelection.path())) {
            for (Path locFile : locWalk.sorted().toList()) {
                if (Files.isSymbolicLink(locFile)) throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00501__SYMLINKED_DEFS_ENTRY, String.valueOf(locFile)));
                if (!Files.isRegularFile(locFile)) continue;
                for (var locKind : KINDS.entrySet()) {
                    if (!name(locFile).endsWith(locKind.getValue()) || !aSelection.kind().equals(locKind.getKey())) continue;
                    if (aSelection.archived()) {
                        boolean locMetadata = false;
                        for (Path locPart : aSelection.root().relativize(locFile)) {
                            String locName = locPart.toString();
                            if (locName.equals("META-INF") || locName.endsWith(".dist-info")
                                    || locName.endsWith(".data")) locMetadata = true;
                        }
                        if (locMetadata) continue;
                    }
                    locSchemas.add(new Schema(locKind.getKey(), locFile, packageName(locFile, aSelection.root())));
                }
            }
        }
        return locSchemas;
    }
}
