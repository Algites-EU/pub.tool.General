package eu.algites.tool.codegen.defs.impl.cli;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import eu.algites.tool.codegen.common.AIcCodegenArtifactResolver;
import eu.algites.tool.codegen.common.AIcCodegenWorkspace;
import eu.algites.tool.codegen.common.AIcCodegenRunLog;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.zip.ZipFile;

/**
 * Converts the standard qualified Defs options into private canonical batches.
 * No caller or bootstrap script is required to construct JSON manifests.
 * Input selectors trigger generation; dependency selectors only resolve imports.
 *
 * @author linhart1
 */
public final class AIcDefsCodegenStandardCli {
    /** JSON writer for private, per-invocation canonical batch files. */
    private static final ObjectMapper JSON = new ObjectMapper();
    /** YAML reader for public naming convention compositions. */
    private static final ObjectMapper YAML = new ObjectMapper(new YAMLFactory());
    /** Independently accumulating selectors. */
    private static final Set<String> LISTS = Set.of(
            "defs-input-paths", "defs-input-artifacts", "defs-dependency-paths",
            "defs-dependency-artifacts");

    /** Utility class; not instantiable. */
    private AIcDefsCodegenStandardCli() { }

    /**
     * Run native Defs generation using only public qualified CLI options.
     * @param aArguments layered settings and explicit CLI arguments
     * @return zero on success
     * @throws Exception on invalid inputs, catalogs, compilation, or publication
     */
    public static int run(List<String> aArguments) throws Exception {
        Map<String, String> options = options(aArguments);
        Path repository = Path.of(options.getOrDefault("repository-root", ".")).toRealPath();
        String locOutput = options.get("dointf-output-dir");
        if (locOutput == null || locOutput.isBlank()) throw new IllegalArgumentException(
                AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00485__MISSING_DEFS_OUTPUT_TECHNOLOGY));
        Map<String, String> outputs = Map.of("java", locOutput);
        Set<Path> artifacts = new LinkedHashSet<>();
        for (String root : outputs.values()) artifacts.add(AIcCodegenWorkspace.artifactRoot(
                repository, repository.resolve(root)));
        if (artifacts.size() != 1) throw new IllegalArgumentException(
                AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00486__ONE_DEFS_CLI_INVOCATION_MUST_TARGET_EXACTLY_ONE_ARTIFACT));
        Path artifact = artifacts.iterator().next();
        var timing = new ArrayList<AIcCodegenRunLog>();
        try {
            for (String language : outputs.keySet())
                timing.add(new AIcCodegenRunLog("Defs Codegen", language, repository, artifact));
        boolean cleanup = parseBoolean(options.getOrDefault(
                "cleanup-output-folder-before-generation", "false"));
        if ("true".equals(options.get("check")) && cleanup)
            throw new IllegalArgumentException(
                    AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00029__CHECK_CONFLICTS_WITH_CLEANUP_OUTPUT_FOLDER_BEFORE_GENERATION_TRUE));
        if ("true".equals(options.get("check")) && "true".equals(options.get("clean-only")))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00030__CHECK_CONFLICTS_WITH_CLEAN_ONLY));
        if ("true".equals(options.get("clean-only"))) {
            try (var cleaner = new AIcCodegenWorkspace(repository, artifact, "defscodegen")) {
                cleaner.publish(Map.of(), false, true);
            }
            AIcCodegenWorkspace.cleanupInactive(repository, artifact, "defscodegen");
            return 0;
        }
        try (var workspace = new AIcCodegenWorkspace(repository, artifact, "defscodegen")) {
            Path batch = workspace.workDir().resolve("tmp/standard");
            Files.createDirectories(batch);
            try {
                Map<String, String> locCatalogSources = new LinkedHashMap<>();
                options.forEach((locKey, locValue) -> {
                    if (locKey.startsWith("naming-conventions-file:")) {
                        String locSource = locValue.startsWith("classpath:") || locValue.startsWith("resource:")
                                || locValue.startsWith("file:") || locValue.startsWith("http:") || locValue.startsWith("https:")
                                ? locValue : Path.of(locValue).toAbsolutePath().normalize().toString();
                        locCatalogSources.put(locKey.substring("naming-conventions-file:".length()), locSource);
                    }
                });
                Map<String, Map<String, Object>> profiles = new LinkedHashMap<>();
                Map<String, Map<String, String>> compositions = new LinkedHashMap<>();
                for (String language : outputs.keySet()) {
                    String common = require(options, "common-codegen-naming-convention");
                    String defs = require(options, "defs-codegen-naming-convention");
                    String commonInterface = require(options, "dointf-naming-convention");
                    String enumProfile = require(options, "output-enum-technology-naming-convention");
                    Map<String, Object> locProfile = new LinkedHashMap<>();
                    locProfile.put("common_id", common);
                    locProfile.put("defs_id", defs);
                    if (locCatalogSources.containsKey("sourcecode"))
                        locProfile.put("sourcecode_catalog", locCatalogSources.get("sourcecode"));
                    String locCommon = locCatalogSources.get("codegen_common");
                    String locDefs = locCatalogSources.get("codegen_defs");
                    if (locCommon != null) locProfile.put("common_file", locCommon);
                    if (locDefs != null) locProfile.put("defs_file", locDefs);
                    profiles.put(language, locProfile);
                    var locComposition = new LinkedHashMap<String,String>(Map.of(
                            "common_interface", commonInterface,
                            "common_interface_file", commonInterface,
                            "enum", enumProfile,
                            "enum_file", enumProfile));
                    for (var locSelection : Map.of("nested-dointf-naming-convention", "nested_interface",
                            "nested-output-enum-technology-naming-convention", "nested_enum").entrySet()) {
                        String locConvention = options.get(locSelection.getKey());
                        if (locConvention != null) locComposition.put(locSelection.getValue(), locConvention);
                    }
                    String locParent = options.get("nongenerated-business-parent-intf-naming-convention");
                    if (locParent != null) {
                        locComposition.put("business_parent", locParent);
                        locComposition.put("business_parent_file", locParent);
                    }
                    compositions.put(language, locComposition);
                }
                List<Source> sources = new ArrayList<>();
                Set<Path> selected = new LinkedHashSet<>();
                List<Path> dependencies = new ArrayList<>();
                for (String locKind : List.of("jsondefs", "yamldefs", "xmldefs")) {
                    List<Path> locPaths = new ArrayList<>();
                    for (String locRaw : split(options.get("defs-input-paths:" + locKind)))
                        locPaths.add(repository.resolve(locRaw).toAbsolutePath().normalize());
                    String locCoordinates = options.get("defs-input-artifacts:" + locKind);
                    if (locCoordinates != null)
                        locPaths.addAll(AIcCodegenArtifactResolver.resolveJava(locCoordinates));
                    int locIndex = 0;
                    for (Path locPath : locPaths) {
                        if (!Files.exists(locPath)) throw new IOException(AIsCatalogDiagnostics.text(
                                AIsDefsCodegenDiagnosticIds.Error.E00487__SELECTED_DEFS_MISSING, "input", String.valueOf(locPath)));
                        AIsDefsSourcePaths.rejectSymlinkAncestors(locPath);
                        boolean locArchived = Files.isRegularFile(locPath) && (locPath.toString().endsWith(".jar")
                                || locPath.toString().endsWith(".zip"));
                        AIsDefsSourcePaths.Selection locSelection;
                        if (locArchived) {
                            Path locArchiveRoot = batch.resolve("input").resolve(locKind).resolve(Integer.toString(locIndex++));
                            unpack(locPath, locArchiveRoot);
                            locSelection = new AIsDefsSourcePaths.Selection(locArchiveRoot, locArchiveRoot, locKind, true);
                        } else {
                            locSelection = AIsDefsSourcePaths.localSelection(locPath, locKind);
                            if (!locPath.startsWith(repository))
                                locSelection = stageExternalInput(locSelection, batch, locKind, locIndex++);
                        }
                        for (var locSource : AIsDefsSourcePaths.schemas(locSelection)) {
                            if (selected.add(locSource.path())) sources.add(new Source(
                                    locSource.kind(), locSource.path(), locSource.packageName()));
                        }
                    }
                }
                List<Path> locDependencyPaths = new ArrayList<>();
                for (String locRaw : split(options.get("defs-dependency-paths")))
                    locDependencyPaths.add(repository.resolve(locRaw).toAbsolutePath().normalize());
                String locDependencyCoordinates = options.get("defs-dependency-artifacts");
                if (locDependencyCoordinates != null)
                    locDependencyPaths.addAll(AIcCodegenArtifactResolver.resolveJava(locDependencyCoordinates));
                int locDependencyIndex = 0;
                for (Path locPath : locDependencyPaths) {
                    if (!Files.exists(locPath)) throw new IOException(AIsCatalogDiagnostics.text(
                            AIsDefsCodegenDiagnosticIds.Error.E00487__SELECTED_DEFS_MISSING, "dependency", String.valueOf(locPath)));
                    if (Files.isRegularFile(locPath) && (locPath.toString().endsWith(".jar") || locPath.toString().endsWith(".zip"))) {
                        Path locArchiveRoot = batch.resolve("dependency").resolve("java")
                                .resolve(Integer.toString(locDependencyIndex++));
                        unpack(locPath, locArchiveRoot);
                        locPath = locArchiveRoot;
                    }
                    if (!dependencies.contains(locPath)) dependencies.add(locPath);
                }
                if (sources.isEmpty()) throw new IllegalArgumentException(
                        AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00488__NO_DEFS_SCHEMAS_IN_EXPLICIT_DEFS_INPUT_SELECTIONS));
                Path schema = canonicalSchema(batch);
                var grouped = new LinkedHashMap<String, List<Source>>();
                for (Source source : sources)
                    grouped.computeIfAbsent(source.kind() + "/" + source.packageName(),
                            ignored -> new ArrayList<>()).add(source);
                List<String> arguments = new ArrayList<>();
                int count = 0;
                for (List<Source> group : grouped.values()) {
                    Source first = group.get(0);
                    String kind = first.kind();
                    var input = new LinkedHashMap<String, Map<String, String>>();
                    for (String family : List.of("jsondefs", "yamldefs", "xmldefs")) {
                        String filenameProfile = options.get("input-schema-naming-convention:" + family);
                        if (filenameProfile == null && !family.equals(kind)) continue;
                        var locSetting = new LinkedHashMap<String, String>();
                        if (locCatalogSources.containsKey(family)) locSetting.put("catalog", locCatalogSources.get(family));
                        locSetting.put("profile", require(options, "input-schema-naming-convention:" + family));
                        String identityProfile = options.get("input-schema-identity-from-identifier-naming-convention:" + family);
                        if (identityProfile != null) locSetting.put("identity_from_identifier_profile", identityProfile);
                        String locLocationProfile = options.get("input-schema-identity-from-source-location-naming-convention:" + family);
                        if (locLocationProfile != null) locSetting.put("identity_from_source_location_profile", locLocationProfile);
                        input.put(family, locSetting);
                    }
                    Map<String, Object> configs = new LinkedHashMap<>();
                    for(String key:List.of("semantic-structure-identity-path-resolution-kind",
                            "semantic-name-conflict-resolution-kind","synthetic-type-name-disambiguation-kind"))
                        if(options.containsKey(key)) configs.put(key,options.get(key));
                    configs.put("ignore_unsupported_schema_keywords", parseBoolean(options.getOrDefault("ignore-unsupported-schema-keywords", "false")));
                    configs.put("repository_root", repository.toString());
                    List<Map<String, String>> files = new ArrayList<>();
                    for (Source source : group) files.add(Map.of("kind", source.kind(),
                            "path", repository.relativize(source.path()).toString().replace('\\', '/')));
                    configs.put("inputs", files);
                    configs.put("input_naming", input);
                    configs.put("canonical_schema", schema.toString());
                    configs.put("profiles", profiles);
                    Map<String, Map<String, String>> roleCompositions = new LinkedHashMap<>();
                    for (String language : outputs.keySet()) {
                        String name = require(options, "dointf-naming-convention");
                        var settings = new LinkedHashMap<>(compositions.get(language));
                        settings.put("interface", name);
                        settings.put("interface_file", name);
                        roleCompositions.put(language, settings);
                    }
                    configs.put("output_compositions", roleCompositions);
                    configs.put("package_name", first.packageName());
                    configs.put("reference_roots", dependencies.stream().map(Path::toString).toList());
                    if (options.containsKey("schema-source-locations-property-file")) {
                        configs.put("schema_source_locations_property_file", repository.resolve(
                                options.get("schema-source-locations-property-file")).normalize().toString());
                    }
                    if (options.containsKey("schema-retrieval-locations-property-file")) {
                        configs.put("schema_retrieval_locations_property_file", repository.resolve(
                                options.get("schema-retrieval-locations-property-file")).normalize().toString());
                    }
                    configs.put("output_dirs", outputs);
                    Path manifest = batch.resolve("canonical-" + count++ + ".json");
                    JSON.writerWithDefaultPrettyPrinter().writeValue(manifest.toFile(), configs);
                    arguments.add("--manifest");
                    arguments.add(manifest.toString());
                }
                if ("true".equals(options.get("check"))) arguments.add("--check");
                if (cleanup) arguments.add("--cleanup-output-folder-before-generation");
                return AIcDefsCodegenCanonicalCli.runInternalBatches(arguments);
            } finally {
                deleteTree(batch);
            }
        }
        } finally {
            for (int index = timing.size() - 1; index >= 0; index--) timing.get(index).close();
        }
    }

    /** One selected source schema with its physical path and logical package. */
    private record Source(String kind, Path path, String packageName) { }

    /**
     * Parse layered settings, preserving repeated list-valued selectors.
     * @param arguments CLI tokens
     * @return complete qualified options
     * @throws IOException on invalid settings
     */
    private static Map<String, String> options(List<String> arguments) throws IOException {
        var values = new LinkedHashMap<String, String>();
        Path settingsFile = null;
        for (String value : arguments) if (value.startsWith("--settings-file=")) {
            if (settingsFile != null) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00489__ONLY_ONE_SETTINGS_FILE_ALLOWED));
            settingsFile = Path.of(value.substring("--settings-file=".length()));
        }
        if (settingsFile != null) for (String line : Files.readAllLines(settingsFile))
            put(values, line.strip(), true);
        for (String arg : arguments) if (!arg.startsWith("--settings-file="))
            put(values, arg, false);
        return values;
    }

    /**
     * Add one option while merging list values and overriding scalar settings.
     * @param values effective options
     * @param token one option or settings line
     * @param fromFile if true, allow blank/comments
     */
    private static boolean parseBoolean(String value) {
        if (!value.equals("true") && !value.equals("false"))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00490__EXPECTED_BOOLEAN_TRUE_FALSE_FOR_CLEANUP_OUTPUT_FOLDER_BEFORE, String.valueOf(value)));
        return Boolean.parseBoolean(value);
    }

    private static void put(Map<String, String> values, String token, boolean fromFile) {
        if (fromFile && (token.isBlank() || token.startsWith("#"))) return;
        if (token.equals("--check") || token.equals("--clean-only") || token.equals("--ignore-unsupported-schema-keywords")) token += "=true";
        if (!token.startsWith("--") || !token.contains("="))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00491__INVALID_DEFS_SETTING, String.valueOf(token)));
        String[] parts = token.substring(2).split("=", 2);
        String key = parts[0];
        String name = key.split(":", 2)[0];
        if (Set.of("common-codegen-naming-convention", "defs-codegen-naming-convention", "dointf-naming-convention", "nested-dointf-naming-convention", "nested-output-enum-technology-naming-convention", "nongenerated-business-parent-intf-naming-convention", "output-enum-technology-naming-convention").contains(name) && !key.equals(name))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00491__INVALID_DEFS_SETTING, token));
        if (name.equals("technology-dointf-output-dir") || name.equals("schema-input-dir")
                || (name.equals("dointf-output-dir") && !key.equals(name)))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                    AIsDefsCodegenDiagnosticIds.Error.E00491__INVALID_DEFS_SETTING, token));
        if (name.equals("naming-conventions-file") && key.matches("naming-conventions-file:(java|python|codegen_(common|defs)_(java|python))"))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00491__INVALID_DEFS_SETTING, token));
        if (LISTS.contains(name)) {
            boolean locValid = name.startsWith("defs-input-")
                    ? key.matches("defs-input-(paths|artifacts):(xmldefs|yamldefs|jsondefs)")
                    : key.equals(name);
            if (!locValid)
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(
                        AIsDefsCodegenDiagnosticIds.Error.E00491__INVALID_DEFS_SETTING, token));
            values.merge(key, parts[1], (previous, next) -> previous + ";" + next);
        } else values.put(key, parts[1]);
    }

    /**
     * Resolve a configured catalog by its entry identity.
     * @param catalogs materialized catalog entries
     * @param names preferred identities, in order
     * @return catalog physical path
     */
    private static Path catalog(Map<String, Path> catalogs, String... names) {
        for (String name : names) if (catalogs.containsKey(name)) return catalogs.get(name);
        throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00493__MISSING_NAMING_CATALOG, String.valueOf(java.util.Arrays.toString(names))));
    }

    /**
     * Materialize installed classpath/catalog resources in the private work area.
     * @param options naming catalog qualified settings
     * @param batch work area
     * @return stable entry-id/path mapping
     * @throws IOException on unavailable or conflicting resources
     */
    private static Map<String, Path> catalogs(Map<String, String> options, Path batch) throws IOException {
        Map<String, Path> result = new LinkedHashMap<>();
        Path catalogDir = batch.resolve("catalogs");
        Files.createDirectories(catalogDir);
        for (var entry : options.entrySet()) {
            if (!entry.getKey().startsWith("naming-conventions-file:")) continue;
            String name = entry.getKey().substring("naming-conventions-file:".length());
            String location = entry.getValue();
            Path file;
            if (location.startsWith("classpath:") || location.startsWith("resource:")) {
                String resource = location.substring(location.indexOf(':') + 1);
                file = catalogDir.resolve(name).resolve(resource);
                Files.createDirectories(file.getParent());
                copyResource(resource, file);
                // Referenced common standards are published separately.
                String text = Files.readString(file);
                var matcher = java.util.regex.Pattern.compile(
                        "(?m)^\\s*StandardConventionsFile:\\s*['\\\"]?([A-Za-z0-9_.-]+\\.yml)")
                        .matcher(text);
                if (matcher.find()) copyResource(matcher.group(1), file.getParent().resolve(matcher.group(1)));
            } else file = Path.of(location).toAbsolutePath().normalize();
            if (!Files.isRegularFile(file)) throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00494__MISSING_NAMING_CATALOG, String.valueOf(file)));
            result.put(name, file);
        }
        return result;
    }

    /**
     * Copy a classpath resource by published file name, never by a vendor profile.
     * @param name catalog resource file name
     * @param destination private extracted file
     * @throws IOException when missing
     */
    private static void copyResource(String name, Path destination) throws IOException {
        for (String prefix : List.of("", "eu/algites/lib/naming/convention/",
                "eu/algites/lib/naming/convention/sourcecode/",
                "eu/algites/tool/codegen/")) {
            try (InputStream stream = AIcDefsCodegenStandardCli.class.getClassLoader()
                    .getResourceAsStream(prefix + name)) {
                if (stream != null) {
                    Files.copy(stream, destination, StandardCopyOption.REPLACE_EXISTING);
                    return;
                }
            }
        }
        throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00495__MISSING_CODEGEN_NAMING_RESOURCE_ON_CLASSPATH, String.valueOf(name)));
    }

    /**
     * Resolve the file naming composition from its declared public catalog.
     * @param catalog selected sourcecode naming catalog
     * @param identity selected naming convention ID
     * @return name of the file stem composition
     * @throws IOException on invalid catalog
     */
    private static String filenameRule(Path catalog, String identity) throws IOException {
        @SuppressWarnings("unchecked")
        Map<String, Object> yaml = YAML.readValue(Files.readAllBytes(catalog), Map.class);
        if (!(yaml.get("SourceStructureNameConventions") instanceof Map<?, ?> naming))
            throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00719__MISSING_SOURCESTRUCTURENAMECONVENTIONS, String.valueOf(catalog)));
        if (!(naming.get("NameConventions") instanceof Map<?, ?> container)
                || !(container.get("NameConvention") instanceof List<?> entries))
            throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00720__EXPECTED_NAMECONVENTIONS_NAMECONVENTION_LIST, String.valueOf(catalog)));
        Map<?, ?> selected = null;
        java.util.Set<String> seenProfiles = new java.util.HashSet<>();
        for (Object raw : entries) {
            if (!(raw instanceof Map<?, ?> entry)
                    || !(entry.get("name") instanceof String name) || name.isBlank())
                throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00721__INVALID_NAMECONVENTIONS_NAMECONVENTION_ENTRY, String.valueOf(catalog)));
            if (!seenProfiles.add(name))
                throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00722__DUPLICATE_NAMECONVENTION_NAME, String.valueOf(catalog), String.valueOf(name)));
            if (name.equals(identity)) selected = entry;
        }
        if (selected == null) throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00723__NO_NAMING_CONVENTION, String.valueOf(catalog), String.valueOf(identity)));
        if (!(selected.get("StructureNaming") instanceof Map<?, ?> namingRules)
                || !(namingRules.get("Rule") instanceof List<?> rules))
            throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00724__MISSING_STRUCTURENAMING_RULE_FOR, String.valueOf(catalog), String.valueOf(identity)));
        String stem = null;
        java.util.Set<String> seenKinds = new java.util.HashSet<>();
        for (Object raw : rules) {
            if (!(raw instanceof Map<?, ?> rule)
                    || !(rule.get("StructuralRoleId") instanceof String kind) || kind.isBlank())
                throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00725__INVALID_STRUCTURENAMING_RULE_FOR, String.valueOf(catalog), String.valueOf(identity)));
            if (!seenKinds.add(kind))
                throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00726__DUPLICATE_STRUCTURENAMING_KIND, String.valueOf(catalog), String.valueOf(kind)));
            if (kind.equals("file_name_stem")) {
                if (!(rule.get("Value") instanceof String text) || text.isBlank())
                    throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00727__INVALID_FILE_NAME_STEM_FOR, String.valueOf(catalog), String.valueOf(identity)));
                stem = text;
            }
        }
        if (stem == null) throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00728__MISSING_FILE_NAME_STEM_FOR, String.valueOf(catalog), String.valueOf(identity)));
        return stem;
    }

    /**
     * Materialize one explicitly selected archive, preserving no links.
     * @param archive JAR/wheel/ZIP path
     * @param destination work directory
     * @throws IOException on malformed archive or escaping paths
     */
    private static void unpack(Path archive, Path destination) throws IOException {
        Files.createDirectories(destination);
        try (var zip = new ZipFile(archive.toFile())) {
            var entries = zip.entries();
            while (entries.hasMoreElements()) {
                var entry = entries.nextElement();
                Path path = destination.resolve(entry.getName()).normalize();
                if (!path.startsWith(destination)) throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00496__UNSAFE_ARCHIVE_ENTRY, String.valueOf(entry.getName())));
                if (entry.isDirectory()) continue;
                Files.createDirectories(path.getParent());
                try (var input = zip.getInputStream(entry)) { Files.copy(input, path); }
            }
        }
    }

    /** Stage the known source root without changing its package or selected subtree. */
    private static AIsDefsSourcePaths.Selection stageExternalInput(
            AIsDefsSourcePaths.Selection aSelection, Path aBatch,
            String aKind, int aIndex) throws IOException {
        Path locRoot = aSelection.root();
        Path locDestination = aBatch.resolve("external-input").resolve(aKind)
                .resolve(Integer.toString(aIndex));
        try (var locWalk = Files.walk(locRoot)) {
            for (Path locCurrent : locWalk.sorted().toList()) {
                if (Files.isSymbolicLink(locCurrent))
                    throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00497__EXTERNAL_DEFS_SCHEMA_INPUT_CONTAINS_SYMLINK, String.valueOf(locCurrent)));
                Path locCopied = locDestination.resolve(locRoot.relativize(locCurrent));
                if (Files.isDirectory(locCurrent)) Files.createDirectories(locCopied);
                else if (Files.isRegularFile(locCurrent)) {
                    Files.createDirectories(locCopied.getParent());
                    Files.copy(locCurrent, locCopied, StandardCopyOption.COPY_ATTRIBUTES);
                } else throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00498__UNSUPPORTED_EXTERNAL_DEFS_RESOURCE, String.valueOf(locCurrent)));
            }
        }
        return new AIsDefsSourcePaths.Selection(locDestination,
                locDestination.resolve(locRoot.relativize(aSelection.path())), aSelection.kind(), false);
    }

    /**
     * Materialize the published canonical model schema from the generator classpath.
     * @param aBatch invocation-private batch directory
     * @return schema file for the internal compiler
     * @throws IOException if the codegen model resource cannot be read
     */
    static Path canonicalSchema(Path aBatch) throws IOException {
        String locResource = "eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json";
        try (InputStream locStream = AIcDefsCodegenStandardCli.class.getClassLoader()
                .getResourceAsStream(locResource)) {
            if (locStream == null)
                throw AIsCatalogDiagnostics.fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00047__MISSING_INSTALLED_CANONICAL_MODEL_JSONDEF_SCHEMA_JSON, new String[]{});
            Path locSchema = aBatch.resolve("canonical-model_1.jsondef.schema.json");
            Files.copy(locStream, locSchema, StandardCopyOption.REPLACE_EXISTING);
            return locSchema;
        }
    }

    /**
     * Split semicolon-separated values with empty entries rejected.
     * @param value configured list or null
     * @return ordered nonempty entries
     */
    private static List<String> split(String value) {
        if (value == null || value.isBlank()) return List.of();
        var parts = new ArrayList<String>();
        for (String part : value.split(";")) if (!part.isBlank()) parts.add(part.strip());
        return parts;
    }

    /**
     * Demand an explicit naming setting; never infer a class prefix or version.
     * @param options selected settings
     * @param key fully qualified setting name
     * @return configured value
     */
    private static String require(Map<String, String> options, String key) {
        String value = options.get(key);
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00500__MISSING_DEFS_CODEGEN_OPTION, String.valueOf(key)));
        return value;
    }

    /**
     * Delete private batch files without traversing symlinks.
     * @param tree temporary directory
     * @throws IOException when filesystem cleanup fails
     */
    private static void deleteTree(Path tree) throws IOException {
        if (!Files.exists(tree)) return;
        try (var walk = Files.walk(tree)) {
            for (Path path : walk.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
        }
    }
}
