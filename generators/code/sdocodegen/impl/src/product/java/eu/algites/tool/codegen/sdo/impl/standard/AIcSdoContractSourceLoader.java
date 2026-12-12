package eu.algites.tool.codegen.sdo.impl.standard;

import eu.algites.tool.codegen.sdo.impl.standard.AIsSdoCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.common.AIxCodegenValidationException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.tools.DiagnosticCollector;
import javax.tools.FileObject;
import javax.tools.ForwardingJavaFileManager;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

/** Compile a generated contract source tree in memory for reflection-based SDO generation. */
final class AIcSdoContractSourceLoader implements AutoCloseable {
    private final Path root;
    private final URLClassLoader dependencies;
    private final ClassLoader loader;

    private AIcSdoContractSourceLoader(Path aRoot, URLClassLoader aDependencies, ClassLoader aLoader) {
        root = aRoot;
        dependencies = aDependencies;
        loader = aLoader;
    }

    /** Compiles generated read interfaces and enums together; stale DTO classes are never inputs. */
    static AIcSdoContractSourceLoader compile(Path aSourceRoot, List<Path> aDependencyPaths) {
        Objects.requireNonNull(aSourceRoot, "source root");
        Objects.requireNonNull(aDependencyPaths, "dependency classpath");
        try {
            Path locRoot = aSourceRoot.toRealPath();
            if (!Files.isDirectory(locRoot)) throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00168__NOT_A_SOURCE_ROOT, new String[]{String.valueOf(locRoot)});
            List<Path> locSources;
            try (var locStream = Files.walk(locRoot)) {
                locSources = locStream.filter(Files::isRegularFile)
                        .filter(aFile -> !aFile.getFileName().toString().equals("module-info.java"))
                        .filter(aFile -> !aFile.getFileName().toString().equals("package-info.java"))
                        .filter(aFile -> aFile.getFileName().toString().endsWith(".java"))
                        .sorted().toList();
            }
            if (locSources.isEmpty()) throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00169__NO_JAVA_CONTRACT_SOURCES, new String[]{String.valueOf(locRoot)});
            var locCompiler = ToolProvider.getSystemJavaCompiler();
            if (locCompiler == null) throw AIsCatalogDiagnostics.fatal(AIsSdoCodegenDiagnosticIds.Fatal.F00005__JAVA_SOURCE_BASED_SDO_CODEGEN_REQUIRES_A_JDK_JAVAX, new String[]{});
            var locClasspath = new ArrayList<String>();
            String locRuntimePath = System.getProperty("java.class.path", "");
            if (!locRuntimePath.isBlank()) locClasspath.add(locRuntimePath);
            var locUrls = new ArrayList<URL>();
            for (Path locDependency : aDependencyPaths) {
                // Gradle may expose unmaterialized output directories on its
                // classpath. The bootstrap filters those, while explicit CLI
                // users get a precise diagnostic if they supply such a path.
                if (!Files.exists(locDependency))
                    throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00179__MISSING_JAVA_SDO_DEPENDENCY_CLASSPATH_ENTRY, new String[]{String.valueOf(locDependency)} , locDependency.toString(), null);
                Path locPath;
                try {
                    locPath = locDependency.toRealPath();
                } catch (IOException locError) {
                    throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00180__CANNOT_RESOLVE_JAVA_SDO_DEPENDENCY_CLASSPATH_ENTRY, new String[]{String.valueOf(locDependency), String.valueOf(locError.getMessage())} , locDependency.toString(), null, locError);
                }
                locClasspath.add(locPath.toString());
                locUrls.add(locPath.toUri().toURL());
            }
            var locDiagnostics = new DiagnosticCollector<JavaFileObject>();
            Map<String, byte[]> locBytecode = new LinkedHashMap<>();
            try (StandardJavaFileManager locStandard = locCompiler.getStandardFileManager(
                    locDiagnostics, java.util.Locale.ROOT, StandardCharsets.UTF_8);
                 var locManager = new AIcMemoryFileManager(locStandard, locBytecode)) {
                var locUnits = new ArrayList<JavaFileObject>();
                for (Path locSource : locSources) locUnits.add(new AIcSourceFile(locSource));
                var locOptions = new ArrayList<>(List.of("-proc:none", "-encoding", "UTF-8"));
                if (!locClasspath.isEmpty()) {
                    locOptions.add("-classpath");
                    locOptions.add(String.join(java.io.File.pathSeparator, locClasspath));
                }
                boolean locSuccess = Boolean.TRUE.equals(locCompiler.getTask(null, locManager,
                        locDiagnostics, locOptions, null, locUnits).call());
                if (!locSuccess) {
                    StringBuilder locMessage = new StringBuilder();
                    locDiagnostics.getDiagnostics().forEach(aDiagnostic -> locMessage.append(aDiagnostic).append('\n'));
                    throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00182__DO_REFLECTION_COMPILATION_FAILED, new String[]{locMessage.toString()});
                }
            }
            URLClassLoader locDependencies = new URLClassLoader(locUrls.toArray(URL[]::new),
                    AIcSdoContractSourceLoader.class.getClassLoader());
            ClassLoader locLoader = new ClassLoader(locDependencies) {
                @Override
                protected synchronized Class<?> loadClass(String aName, boolean aResolve) throws ClassNotFoundException {
                    Class<?> locFound = findLoadedClass(aName);
                    if (locFound == null) {
                        byte[] locData = locBytecode.get(aName);
                        locFound = locData == null ? super.loadClass(aName, false)
                                : defineClass(aName, locData, 0, locData.length);
                    }
                    if (aResolve) resolveClass(locFound);
                    return locFound;
                }
            };
            return new AIcSdoContractSourceLoader(locRoot, locDependencies, locLoader);
        } catch (IOException locError) {
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00181__CANNOT_READ_JAVA_SOURCE_TREE_OR_DEPENDENCIES, new String[]{String.valueOf(aSourceRoot), String.valueOf(locError.getMessage())} , aSourceRoot.toString(), null, locError);
        }
    }

    /** Reject files outside the configured source root, including symlink escapes. */
    Path validate(Path aSource) {
        try {
            Path locFile = (aSource.isAbsolute() ? aSource : root.resolve(aSource)).toRealPath();
            if (!locFile.startsWith(root) || !locFile.getFileName().toString().endsWith(".java")
                    || !Files.isRegularFile(locFile))
                throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00069__INVALID_DO_CONTRACT_SOURCE, new String[]{String.valueOf(aSource)});
            return locFile;
        } catch (IOException locError) {
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00170__CANNOT_READ_DO_CONTRACT_SOURCE, new String[]{String.valueOf(aSource)} , null, null, locError);
        }
    }

    /** Locate the compiled contract using its package-root-relative Java source path. */
    Class<?> load(Path aSource) {
        Path locFile = validate(aSource);
        String locName = root.relativize(locFile).toString().replace('\\', '.')
                .replace('/', '.').replaceFirst("\\.java$", "");
        try {
            return Class.forName(locName, false, loader);
        } catch (ClassNotFoundException locError) {
            throw AIsCatalogDiagnostics.validation(AIsSdoCodegenDiagnosticIds.Error.E00171__COMPILED_DO_SOURCE_HAS_NO_MATCHING_CONTRACT_CLASS, new String[]{String.valueOf(locFile)} , null, null, locError);
        }
    }

    @Override
    public void close() {
        try { dependencies.close(); }
        catch (IOException locError) { throw AIsCatalogDiagnostics.fatal(AIsSdoCodegenDiagnosticIds.Fatal.F00006__CANNOT_CLOSE_JAVA_CONTRACT_CLASSPATH, new String[]{}, locError); }
    }

    private static final class AIcSourceFile extends SimpleJavaFileObject {
        private final Path source;
        AIcSourceFile(Path aSource) { super(aSource.toUri(), Kind.SOURCE); source = aSource; }
        @Override
        public CharSequence getCharContent(boolean aIgnoreEncodingErrors) throws IOException {
            return Files.readString(source, StandardCharsets.UTF_8);
        }
    }

    private static final class AIcMemoryFileManager extends ForwardingJavaFileManager<StandardJavaFileManager> {
        private final Map<String, byte[]> output;
        AIcMemoryFileManager(StandardJavaFileManager aDelegate, Map<String, byte[]> aOutput) {
            super(aDelegate);
            output = aOutput;
        }
        @Override
        public JavaFileObject getJavaFileForOutput(Location aLocation, String aName,
                JavaFileObject.Kind aKind, FileObject aSibling) {
            return new SimpleJavaFileObject(URI.create("mem:///" + aName.replace('.', '/') + aKind.extension), aKind) {
                @Override
                public OutputStream openOutputStream() {
                    return new ByteArrayOutputStream() {
                        @Override
                        public void close() throws IOException {
                            super.close();
                            if (output.putIfAbsent(aName, toByteArray()) != null)
                                throw new IOException(AIsCatalogDiagnostics.text(AIsSdoCodegenDiagnosticIds.Error.E00172__DUPLICATE_COMPILED_CLASS, String.valueOf(aName)));
                        }
                    };
                }
            };
        }
    }
}
