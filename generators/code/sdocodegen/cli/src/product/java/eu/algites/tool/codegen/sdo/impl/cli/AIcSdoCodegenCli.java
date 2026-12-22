package eu.algites.tool.codegen.sdo.impl.cli;

import eu.algites.tool.codegen.sdo.impl.standard.AIsSdoCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.common.AIxCodegenValidationException;

import eu.algites.tool.codegen.common.AIcCodegenDiagnostics;
import eu.algites.tool.codegen.common.AIcCodegenWorkspace;
import eu.algites.tool.codegen.common.AIcCodegenRunLog;
import eu.algites.lib.naming.convention.impl.standard.AIcNameConventionCatalog;
import eu.algites.tool.codegen.common.AIcCodegenArtifactResolver;
import eu.algites.tool.codegen.sdo.AIcdGeneratedSdoSource;
import eu.algites.tool.codegen.sdo.AIcdSdoGenerationResult;
import eu.algites.tool.codegen.sdo.impl.standard.AIcSdoCodegenService;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarFile;

/**
 * Generates SDO source contracts from source or compiled DataObjects using explicit semantic naming roles.
 *
 * <p>A separate input-artifact selector determines the classes to process, while
 * {@code --dointf-classpath} contains transitively required types only. Java modules
 * are scanned as ordinary classpath JARs, without requiring opens declarations.
 */
public final class AIcSdoCodegenCli {
    /** All SDO types use one schema-neutral naming role. */
    private static final String SDO_APPLICATION_ROLE = "common";

    private AIcSdoCodegenCli() { }

    /**
     * Parses an optional settings file followed by CLI overrides and generates selected outputs.
     *
     * @param aArguments repeatable kebab-case CLI settings; none loads packaged Algites defaults
     * @throws Exception when configuration, compilation, classpath access, or writing fails
     */
    public static void main(String[] aArguments) throws Exception {
        String locPrevious = System.getProperty("algites.sdocodegen.setterInheritancePolicy");
        try {
            String[] locExpanded = expandSettings(aArguments);
            try (var locLog = AIcCodegenRunLog.fromArguments("SDO Codegen", "java",
                    locExpanded, "technology-sdointf-output-dir:java")) {
                batch(locExpanded);
            }
        } catch (Exception locFailure) {
            AIcCodegenDiagnostics.exitOnExpectedError(locFailure, "SDO Codegen (Java)");
        } finally {
            if (locPrevious == null) System.clearProperty("algites.sdocodegen.setterInheritancePolicy");
            else System.setProperty("algites.sdocodegen.setterInheritancePolicy", locPrevious);
        }
    }

    private static String[] expandSettings(String[] aArgs) throws IOException {
        return AIcLayeredCodegenSettings.expand(aArgs, "sdocodegen", "java", "sdo");
    }

    private static void requireQualifiers(String[] aQualified, String aTechnology) {
        if (aQualified.length != 2 || !aQualified[1].equals(aTechnology))
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00106__EXPECTED_OPTION_QUALIFIED_BY_BUT_RECEIVED, new String[]{String.valueOf(aTechnology), String.valueOf(String.join(":", aQualified))});
    }

    private static void batch(String[] aArgs) throws Exception {
        Path locRepository = Path.of(".").toAbsolutePath().normalize();
        Map<String, String> locDirectories = new LinkedHashMap<>();
        Map<String, String> locInputApplicationRoles = new LinkedHashMap<>();
        Map<String, String> locMutableApplicationRoles = new LinkedHashMap<>();
        Map<String, String> locConcreteApplicationRoles = new LinkedHashMap<>();
        List<String> locCatalogSources = new ArrayList<>();
        List<String> locArtifacts = new ArrayList<>();
        List<String> locResolvedArtifacts = new ArrayList<>();
        List<String> locDependencyArtifacts = new ArrayList<>();
        List<String> locClasses = new ArrayList<>();
        List<String> locClassPathParts = new ArrayList<>();
        String locMutableSubpackage = "";
        String locConcreteSubpackage = "";
        String locGeneratedMethodsProfile = null;
        String locCommonCodegenProfile = null;
        String locSdoCodegenProfile = null;
        String locDefaultSdoImpl = "eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject";
        String locDefaultSdoRop = "eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy";
        Set<String> locCatalogKinds = new LinkedHashSet<>();
        boolean locCheck = false;
        boolean locClean = false;
        boolean locCleanup = false;
        boolean locOneAtATime = eu.algites.tool.codegen.common.AIcCodegenValidationBatch.defaultPolicy();
        for (String locOption : aArgs) {
            if (locOption.equals("--check")) { locCheck = true; continue; }
            if (locOption.equals("--clean-only")) { locClean = true; continue; }
            int locEquals = locOption.indexOf('=');
            if (locEquals < 3 || !locOption.startsWith("--"))
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00107__INVALID_SDO_CLI_OPTION, new String[]{String.valueOf(locOption)});
            String locName = locOption.substring(2, locEquals);
            String locValue = locOption.substring(locEquals + 1);
            String[] locQualified = locName.split(":");
            String locBase = locQualified[0];
            // Accept known selectors of the other technology in combined
            // invocations; unknown qualified options must remain errors.
            if (locQualified.length == 2 && locQualified[1].equals("python")
                    && Set.of("technology-sdointf-output-dir", "technology-sdoimpl-output-dir",
                            "generated-dataobject-method-naming-convention",
                            "common-codegen-naming-convention", "sdo-codegen-naming-convention",
                            "dointf-naming-convention", "sdointf-naming-convention",
                            "sdoimpl-naming-convention", "sdo-dependency-artifacts",
                            "sdo-dependency-paths", "sdo-input-artifacts", "sdo-input-paths",
                            "dointf-input-classes", "default-sdo-implementation-class",
                            "default-sdo-rop-implementation-class").contains(locBase)) continue;
            switch (locBase) {
                case "default-sdo-implementation-class" -> {
                    requireQualifiers(locQualified, "java");
                    locDefaultSdoImpl = locValue;
                }
                case "default-sdo-rop-implementation-class" -> {
                    requireQualifiers(locQualified, "java");
                    locDefaultSdoRop = locValue;
                }
                case "setter-inheritance-policy" -> {
                    var locPolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.valueOf(locValue);
                    if (locPolicy == eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.DEFAULT)
                        throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00108__EXPLICIT_DEFAULT_SETTER_POLICY_MUST_BE_CONCRETE, new String[]{});
                    System.setProperty("algites.sdocodegen.setterInheritancePolicy", locPolicy.name());
                }
                case "repository-root" -> locRepository = Path.of(locValue).toAbsolutePath().normalize();
                case "cleanup-output-folder-before-generation" -> {
                    if (locQualified.length != 1 || !(locValue.equals("true") || locValue.equals("false")))
                        throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00109__EXPECTED_CLEANUP_OUTPUT_FOLDER_BEFORE_GENERATION_TRUE_FALSE, new String[]{});
                    locCleanup = Boolean.parseBoolean(locValue);
                }
                case "naming-conventions-file" -> {
                    if (locQualified.length != 2 || locQualified[1].isBlank())
                        throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00110__CATALOG_OPTION_NEEDS_A_UNIQUE_QUALIFIER, new String[]{String.valueOf(locOption)});
                    locCatalogKinds.add(locQualified[1]);
                    locCatalogSources.add(locValue);
                }
                case "codegen-validate-one-input-at-a-time-only" -> {
                    if (locQualified.length != 1)
                        throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00111__VALIDATION_POLICY_IS_NOT_TECHNOLOGY_QUALIFIED, new String[]{String.valueOf(locOption)});
                    locOneAtATime = eu.algites.tool.codegen.common.AIcCodegenValidationBatch.parseBoolean(locValue);
                }
                case "generated-dataobject-method-naming-convention" -> {
                    requireQualifiers(locQualified, "java");
                    locGeneratedMethodsProfile = locValue;
                }
                case "common-codegen-naming-convention" -> {
                    requireQualifiers(locQualified, "java");
                    locCommonCodegenProfile = locValue;
                }
                case "sdo-codegen-naming-convention" -> {
                    requireQualifiers(locQualified, "java");
                    locSdoCodegenProfile = locValue;
                }
                case "sdo-dependency-artifacts" -> {
                    requireQualifiers(locQualified, "java");
                    for (String part : locValue.split(";")) if (!part.isBlank()) locDependencyArtifacts.add(part);
                }
                case "sdo-dependency-paths" -> {
                    requireQualifiers(locQualified, "java");
                    for (String part : locValue.split(";")) if (!part.isBlank()) locClassPathParts.add(part);
                }
                case "sdo-input-artifacts" -> {
                    requireQualifiers(locQualified, "java");
                    for (String part : locValue.split(";")) if (!part.isBlank()) locResolvedArtifacts.add(part);
                }
                case "sdo-input-paths" -> {
                    requireQualifiers(locQualified, "java");
                    for (String part : locValue.split(";")) if (!part.isBlank()) locArtifacts.add(part);
                }
                case "dointf-input-classes" -> {
                    requireQualifiers(locQualified, "java");
                    locClasses.addAll(Arrays.asList(locValue.split(";", -1)));
                }
                case "sdointf-subpackage" -> locMutableSubpackage = locValue;
                case "sdoclass-subpackage" -> locConcreteSubpackage = locValue;
                case "technology-sdointf-output-dir", "technology-sdoimpl-output-dir" -> {
                    requireQualifiers(locQualified, "java");
                    locDirectories.put(locBase, locValue);
                }
                case "dointf-naming-convention" -> {
                    requireQualifiers(locQualified, "java");
                    locInputApplicationRoles.put(SDO_APPLICATION_ROLE, locValue);
                }
                case "sdointf-naming-convention" -> {
                    requireQualifiers(locQualified, "java");
                    locMutableApplicationRoles.put(SDO_APPLICATION_ROLE, locValue);
                }
                case "sdoimpl-naming-convention" -> {
                    requireQualifiers(locQualified, "java");
                    locConcreteApplicationRoles.put(SDO_APPLICATION_ROLE, locValue);
                }
                default -> throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00112__UNKNOWN_SDO_CLI_ARGUMENT, new String[]{String.valueOf(locOption)});
            }
        }
        if (locCheck && locCleanup) throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00113__CHECK_CONFLICTS_WITH_CLEANUP_OUTPUT_FOLDER_BEFORE_GENERATION_TRUE, new String[]{});
        if (locCheck && locClean) throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00114__CHECK_CONFLICTS_WITH_CLEAN_ONLY, new String[]{});
        Path locMutableRoot = root(locRepository, locDirectories.get("technology-sdointf-output-dir"));
        Path locConcreteRoot = root(locRepository, locDirectories.get("technology-sdoimpl-output-dir"));
        if (locMutableRoot == null || locConcreteRoot == null)
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00115__CONFIGURE_BOTH_JAVA_SDO_OUTPUT_ROOTS, new String[]{});
        var locValidation = new eu.algites.tool.codegen.common.AIcCodegenValidationBatch(locOneAtATime);
        List<String> locSources = new ArrayList<>();
        for (String locItem : locCatalogSources) {
            String locResolved = AIcNamingCatalogSource.normalize(locItem);
            locSources.add(locResolved.startsWith("resource:")
                    ? locResolved : root(locRepository, locResolved).toString());
        }
        AIcNameConventionCatalog locNames = AIcNamingCatalogCollector.load(locSources);
        if (locCommonCodegenProfile != null || locSdoCodegenProfile != null) {
            if (locCommonCodegenProfile == null || locSdoCodegenProfile == null
                    || locGeneratedMethodsProfile != null
                    || !locCatalogKinds.contains("codegen_common")
                    || !locCatalogKinds.contains("codegen_sdo"))
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00116__SDO_NEEDS_BOTH_COMMON_AND_SDO_NAMING_PROFILES_AND, new String[]{});
            locNames = locNames.withCodegenNamingProfiles(locCommonCodegenProfile, locSdoCodegenProfile, "sdo");
        } else if (locGeneratedMethodsProfile != null) {
            locNames = locNames.withGeneratedMethodProfile(locGeneratedMethodsProfile);
        }
        if (!locInputApplicationRoles.containsKey(SDO_APPLICATION_ROLE) || !locMutableApplicationRoles.containsKey(SDO_APPLICATION_ROLE)
                || !locConcreteApplicationRoles.containsKey(SDO_APPLICATION_ROLE))
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00117__SELECT_DOINTF_NAMING_CONVENTION_JAVA_SDOINTF_NAMING_CONVENTION_JAVA, new String[]{});
        AIcNameConventionCatalog locInputNames = locNames.withApplicationRoles(locInputApplicationRoles);
        AIcNameConventionCatalog locMutableNames = locNames.withApplicationRoles(locMutableApplicationRoles);
        AIcNameConventionCatalog locConcreteNames = locNames.withApplicationRoles(locConcreteApplicationRoles);
        Path locArtifact = AIcCodegenWorkspace.artifactRoot(locRepository, locMutableRoot);
        if (!locArtifact.equals(AIcCodegenWorkspace.artifactRoot(locRepository, locConcreteRoot)))
            throw new IOException(AIsCatalogDiagnostics.text(AIsSdoCodegenDiagnosticIds.Error.E00118__SDO_OUTPUT_ROOTS_MUST_BELONG_TO_ONE_ARTIFACT));
        if (locClean) {
            try (var workspace = new AIcCodegenWorkspace(locRepository, locArtifact, "sdocodegen")) {
                workspace.publish(Map.of(), false, true);
            }
            AIcCodegenWorkspace.cleanupInactive(locRepository, locArtifact, "sdocodegen");
            return;
        }
        var locService = new AIcSdoCodegenService(locDefaultSdoImpl, locDefaultSdoRop);
        Map<String, AIcdSdoGenerationResult> locResults = new LinkedHashMap<>();
        List<Path> locDependencies = new ArrayList<>();
        for (String locPart : locClassPathParts) locDependencies.add(root(locRepository, locPart));
        if (!locDependencyArtifacts.isEmpty())
            locDependencies.addAll(AIcCodegenArtifactResolver.resolveJava(
                    String.join(";", locDependencyArtifacts)));
        // Validate the shared dependency set ONCE. Otherwise, source-input
        // batching repeats one missing classpath entry as an error for every
        // annotated DataObject in the same artifact.
        for (Path locDependency : locDependencies) {
            if (!Files.exists(locDependency))
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00174__MISSING_JAVA_SDO_DEPENDENCY_CLASSPATH_ENTRY, new String[]{String.valueOf(locDependency)} , locDependency.toString(), null);
        }
        List<Path> locSourceRoots = new ArrayList<>();
        List<Path> locBinaryPaths = new ArrayList<>();
        // A direct source-file selector restricts generation to that file;
        // a directory selector deliberately selects all eligible contracts.
        Map<Path, Set<Path>> locSelectedSourceFiles = new LinkedHashMap<>();
        Set<Path> locUnrestrictedSourceRoots = new LinkedHashSet<>();
        for (String input : locArtifacts) {
            Path selected = root(locRepository, input);
            if (!Files.exists(selected)) throw new IOException(AIsCatalogDiagnostics.text(AIsSdoCodegenDiagnosticIds.Error.E00119__SDO_INPUT_PATH_DOES_NOT_EXIST, String.valueOf(selected)));
            if (Files.isDirectory(selected)) {
                try (var walk = Files.walk(selected)) {
                    if (walk.anyMatch(path -> path.toString().endsWith(".java"))) {
                        if (!locSourceRoots.contains(selected)) locSourceRoots.add(selected);
                        locUnrestrictedSourceRoots.add(selected);
                    } else locBinaryPaths.add(selected);
                }
            } else if (selected.toString().endsWith(".java")) {
                Path locParent = AIsJavaSourceRoot.forFile(selected);
                if (!locSourceRoots.contains(locParent)) locSourceRoots.add(locParent);
                locSelectedSourceFiles.computeIfAbsent(locParent, ignored -> new LinkedHashSet<>())
                        .add(selected);
            } else locBinaryPaths.add(selected);
        }
        for (Path locSourceRoot : locSourceRoots) {
            List<Path> locContracts = new ArrayList<>();
            try (var locWalk = Files.walk(locSourceRoot)) {
                for (Path locSource : locWalk.filter(aPath -> aPath.toString().endsWith(".java")).sorted().toList()) {
                    if (!locUnrestrictedSourceRoots.contains(locSourceRoot)
                            && locSelectedSourceFiles.containsKey(locSourceRoot)
                            && !locSelectedSourceFiles.get(locSourceRoot).contains(locSource)) continue;
                    String locText = Files.readString(locSource, StandardCharsets.UTF_8);
                    // All source interfaces are type-checked after compilation.
                    // Only the reflected neutral @AIaDataObject declaration or
                    // an inherited neutral annotation may select an SDO input.
                    // A filename/naming convention is NOT a selection criterion.
                    if (locText.matches("(?s).*\\binterface\\s+\\w+.*"))
                        locContracts.add(locSource);
                }
            }
            if (!locContracts.isEmpty()) {
                // In aggregate mode each source is isolated so later input
                // failures are still reported. Never write output before finish().
                List<List<Path>> locGroups = new ArrayList<>();
                for (Path locContract : locContracts) locGroups.add(List.of(locContract));
                for (List<Path> locGroup : locGroups) {
                    try {
                        Map<Path, AIcdSdoGenerationResult> locGenerated = locService.generateFromSources(
                                locSourceRoot, locGroup, "d", locDependencies, locInputNames,
                                locMutableNames, locConcreteNames, locMutableSubpackage, locConcreteSubpackage,
                                locInputApplicationRoles.keySet().stream().filter(locMutableApplicationRoles::containsKey)
                                        .filter(locConcreteApplicationRoles::containsKey)
                                        .collect(java.util.stream.Collectors.toSet()));
                        locGenerated.forEach((aPath, aOutput) -> locResults.put(aPath.toString(), aOutput));
                    } catch (AIxCodegenValidationException error) {
                        locValidation.add(error, locGroup.iterator().next().toString());
                    }
                    locValidation.finishInput(locGroup.iterator().next().toString());
                }
            }
        }
        List<Path> locBinaryInputs = new ArrayList<>();
        if (!locResolvedArtifacts.isEmpty())
            locBinaryInputs.addAll(AIcCodegenArtifactResolver.resolveJava(
                    String.join(";", locResolvedArtifacts)));
        locBinaryInputs.addAll(locBinaryPaths);
        List<URL> locUrls = new ArrayList<>();
        for (Path locDependency : locDependencies) locUrls.add(locDependency.toUri().toURL());
        for (Path locInput : locBinaryInputs) locUrls.add(locInput.toUri().toURL());
        try (var locLoader = new URLClassLoader(locUrls.toArray(URL[]::new), ClassLoader.getPlatformClassLoader())) {
            Set<String> locCandidates = new LinkedHashSet<>(locClasses);
            for (Path locBinary : locBinaryInputs) locCandidates.addAll(scanClassNames(locBinary));
            for (String locClassName : locCandidates) {
                try {
                Class<?> locClass = Class.forName(locClassName, false, locLoader);
                // The service owns DataObject eligibility. In particular,
                // namespace marker interfaces extend AIiDataObject indirectly
                // but must not be sent to SDO generation as independent inputs.
                if (!AIcSdoCodegenService.isSdoInput(locClass)) continue;
                String locApplicationRole = SDO_APPLICATION_ROLE;
                if (!locInputApplicationRoles.containsKey(locApplicationRole) || !locMutableApplicationRoles.containsKey(locApplicationRole)
                        || !locConcreteApplicationRoles.containsKey(locApplicationRole)) continue;
                locResults.put(locClassName, locService.generate(locClass, "d", locInputNames,
                        locMutableNames, locConcreteNames, locMutableSubpackage, locConcreteSubpackage));
                } catch (AIxCodegenValidationException error) {
                    locValidation.add(error, locClassName);
                } catch (ClassNotFoundException | LinkageError error) {
                    locValidation.add(AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00120__UNABLE_TO_LOAD_JAVA_DATAOBJECT_INPUT, new String[]{String.valueOf(locClassName), String.valueOf(error)} , locClassName, null, error), locClassName);
                }
                locValidation.finishInput(locClassName);
            }
        }
        locValidation.finish();
        locValidation.reportNonErrors("SDO Codegen (Java)", System.err);
        Set<Path> locPaths = new LinkedHashSet<>();
        for (AIcdSdoGenerationResult locResult : locResults.values()) {
            Path locMutablePath = locMutableRoot.resolve(locResult.mutableInterface().relativePath()).normalize();
            Path locConcretePath = locConcreteRoot.resolve(locResult.implementation().relativePath()).normalize();
            if (!locPaths.add(locMutablePath) || !locPaths.add(locConcretePath))
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00121__SDO_NAMING_ROLES_GENERATE_DUPLICATE_OUTPUT_PATH, new String[]{String.valueOf(locMutablePath), String.valueOf(locConcretePath)});
        }
        Map<Path, String> locPending = new LinkedHashMap<>();
        for (AIcdSdoGenerationResult locResult : locResults.values()) {
            Path mutable = locMutableRoot.resolve(locResult.mutableInterface().relativePath()).normalize();
            Path concrete = locConcreteRoot.resolve(locResult.implementation().relativePath()).normalize();
            if (locPending.putIfAbsent(mutable, locResult.mutableInterface().source()) != null
                    || locPending.putIfAbsent(concrete, locResult.implementation().source()) != null)
                throw new IOException(AIsCatalogDiagnostics.text(AIsSdoCodegenDiagnosticIds.Error.E00122__DUPLICATE_SDO_OUTPUT_PATH, String.valueOf(mutable), String.valueOf(concrete)));
        }
        try (var workspace = new AIcCodegenWorkspace(locRepository, locArtifact, "sdocodegen")) {
            workspace.publish(locPending, locCheck, locCleanup);
        }
        locPending.keySet().forEach(System.out::println);
    }

    /**
     * Removes stale generated output files without reintroducing a blanket
     * restriction on separate roles sharing a physical source directory.
     *
     * @param aMutableRoot generated mutable interface output root
     * @param aConcreteRoot generated implementation output root
     * @param aCatalog merged catalog containing both output role families
     * @param aMutableApplicationRoles configured mutable output convention identifiers
     * @param aConcreteApplicationRoles configured implementation convention identifiers
     * @throws IOException if an existing generated output cannot be removed
     */
    private static void cleanOutputs(Path aMutableRoot, Path aConcreteRoot,
            AIcNameConventionCatalog aCatalog, Map<String, String> aMutableApplicationRoles,
            Map<String, String> aConcreteApplicationRoles) throws IOException {
        if (aMutableRoot.equals(aConcreteRoot)) {
            Set<String> locConventions = new LinkedHashSet<>(aMutableApplicationRoles.values());
            locConventions.addAll(aConcreteApplicationRoles.values());
            aCatalog.clean(aMutableRoot, locConventions);
        } else {
            aCatalog.clean(aMutableRoot, Set.copyOf(aMutableApplicationRoles.values()));
            aCatalog.clean(aConcreteRoot, Set.copyOf(aConcreteApplicationRoles.values()));
        }
    }

    private static Set<String> scanClassNames(Path aRoot) throws IOException {
        if (!Files.exists(aRoot)) throw new IOException(AIsCatalogDiagnostics.text(AIsSdoCodegenDiagnosticIds.Error.E00123__MISSING_BINARY_DATAOBJECT_INPUT, String.valueOf(aRoot)));
        Set<String> locNames = new LinkedHashSet<>();
        if (Files.isDirectory(aRoot)) {
            try (var locWalk = Files.walk(aRoot)) {
                for (Path locFile : locWalk.filter(a -> a.toString().endsWith(".class")).toList())
                    addClassName(locNames, aRoot.relativize(locFile).toString());
            }
        } else if (aRoot.toString().endsWith(".jar")) {
            try (var locJar = new JarFile(aRoot.toFile())) {
                var locEntries = locJar.entries();
                while (locEntries.hasMoreElements()) addClassName(locNames, locEntries.nextElement().getName());
            }
        } else throw new IOException(AIsCatalogDiagnostics.text(AIsSdoCodegenDiagnosticIds.Error.E00124__EXPECTED_JAR_OR_COMPILED_CLASS_DIRECTORY, String.valueOf(aRoot)));
        return locNames;
    }

    private static void addClassName(Set<String> aNames, String aRelativePath) {
        if (!aRelativePath.endsWith(".class") || aRelativePath.contains("$")
                || aRelativePath.equals("module-info.class") || aRelativePath.endsWith("/package-info.class")) return;
        String locBinary = aRelativePath.substring(0, aRelativePath.length() - 6)
                .replace('/', '.').replace('\\', '.');
        if (!locBinary.startsWith("META-INF.")) aNames.add(locBinary);
    }

    private static Path root(Path aRepository, String aValue) {
        return aValue == null ? null : aRepository.resolve(aValue).normalize().toAbsolutePath();
    }

    private static void write(Path aRoot, AIcdGeneratedSdoSource aSource, boolean aCheck) throws IOException {
        Path locFile = aRoot.resolve(aSource.relativePath()).normalize();
        if (!locFile.startsWith(aRoot)) throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00125__GENERATED_OUTPUT_ESCAPES_ROOT, new String[]{});
        if (aCheck) {
            if (!Files.isRegularFile(locFile) || !Files.readString(locFile).equals(aSource.source()))
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00126__OUTDATED_GENERATED_SDO_SOURCE, new String[]{String.valueOf(locFile)});
        } else {
            Files.createDirectories(locFile.getParent());
            if (!Files.isRegularFile(locFile) || !Files.readString(locFile).equals(aSource.source()))
                Files.writeString(locFile, aSource.source(), StandardCharsets.UTF_8);
        }
        System.out.println(locFile);
    }
}
