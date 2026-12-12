package eu.algites.tool.codegen.defs.impl.cli;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/** Structural source-root selection, shared by local and staged Defs inputs. */
final class AIsDefsSourcePaths {
    private static final Map<String, String> KINDS = Map.of(
            "xmldefs", ".xsd", "jsondefs", ".jsondef.schema.json",
            "yamldefs", ".yamldef.schema.json");
    private static final Set<String> BRANCHES = Set.of("product", "develop");

    private AIsDefsSourcePaths() { }

    /** Null kind denotes an explicitly selected published archive's resource root. */
    record Selection(Path root, Path path, String kind) { }
    record Schema(String kind, Path path, String packageName) { }

    private static String name(Path aPath) {
        return aPath == null || aPath.getFileName() == null ? "" : aPath.getFileName().toString();
    }

    /** Locate the outer structural source boundary, not a package segment. */
    static Path sourceRoot(Path aPath) {
        Path locRoot = null;
        for (Path locCandidate = aPath; locCandidate != null; locCandidate = locCandidate.getParent()) {
            Path locBranch = locCandidate.getParent();
            if (KINDS.containsKey(name(locCandidate)) && BRANCHES.contains(name(locBranch))
                    && name(locBranch.getParent()).equals("src")) locRoot = locCandidate;
        }
        return locRoot;
    }

    /** Enumerate only direct roots of an explicit artifact/source selection. */
    static List<Selection> localSelections(Path aPath) {
        Path locOwner = null;
        for (Path locCursor = aPath; locCursor != null; locCursor = locCursor.getParent()) {
            if (Files.isRegularFile(locCursor.resolve("modustro-artifact.yml"))) {
                locOwner = locCursor;
                break;
            }
        }
        Path locRoot = null;
        if (locOwner == null) {
            locRoot = sourceRoot(aPath);
        } else {
            // The declared artifact, not an arbitrary matching ancestor, owns the source roots.
            for (String locBranch : BRANCHES) for (String locKind : KINDS.keySet()) {
                Path locCandidate = locOwner.resolve("src").resolve(locBranch).resolve(locKind);
                if (aPath.startsWith(locCandidate)) locRoot = locCandidate;
            }
        }
        if (locRoot != null) return List.of(new Selection(locRoot, aPath, name(locRoot)));
        if (!Files.isDirectory(aPath))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00018__EXPECTED_A_SCHEMA_BELOW_SRC_PRODUCT_OR_SRC_DEVELOP, String.valueOf(aPath)));
        Path locArtifact;
        List<Path> locBranches;
        if (BRANCHES.contains(name(aPath)) && name(aPath.getParent()).equals("src")) {
            locArtifact = aPath.getParent().getParent();
            locBranches = List.of(aPath);
        } else if (name(aPath).equals("src")) {
            locArtifact = aPath.getParent();
            locBranches = List.of(aPath.resolve("product"), aPath.resolve("develop"));
        } else {
            locArtifact = aPath;
            locBranches = List.of(aPath.resolve("src/product"), aPath.resolve("src/develop"));
        }
        if (locOwner != null && !locArtifact.equals(locOwner))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00019__NOT_A_DIRECT_ARTIFACT_SOURCE_SELECTION, String.valueOf(aPath)));
        List<Selection> locSelections = new ArrayList<>();
        for (Path locBranch : locBranches) for (String locKind : KINDS.keySet().stream().sorted().toList()) {
            Path locCandidate = locBranch.resolve(locKind);
            if (Files.isDirectory(locCandidate))
                locSelections.add(new Selection(locCandidate, locCandidate, locKind));
        }
        if (locSelections.isEmpty()) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00020__NO_DIRECT_SRC_PRODUCT_OR_SRC_DEVELOP_DEFS_SOURCE, String.valueOf(aPath)));
        return locSelections;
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
                    if (!name(locFile).endsWith(locKind.getValue()) || (aSelection.kind() != null
                            && !aSelection.kind().equals(locKind.getKey()))) continue;
                    if (aSelection.kind() == null) {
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
