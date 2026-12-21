package eu.algites.tool.codegen.defs.impl.cli;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalSourceEmitter;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalSourceEmitter.Output;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.regex.Pattern;

/**
 * Coalesces identical common enums originating from multiple wire schema dialects.
 * Unlike DataObject interfaces, a named enum is shared by all representations;
 * schema identity and source location are provenance, not enum wire-value ABI.
 * Only provenance and documentation may differ: changes to values, methods,
 * constants other than the source-location fields, or versions remain errors.
 *
 * @author linhart1
 */
public final class AIcDefsCodegenEnumCoalescer {
    private static final Pattern JAVA_ALTERNATE = Pattern.compile("(?m)^ \\* <p>Equivalent schema identity: TypeKey\\[.*?</p>\\n");
    private static final Pattern PYTHON_ALTERNATE = Pattern.compile("(?m)\\n    Equivalent schema identity: TypeKey\\[.*?(?=\\n|\"\"\")");
    /** Java source-specific fields that are not part of the shared enum's ABI. */
    private static final Pattern JAVA_SOURCE_FIELDS = Pattern.compile(
            "(?m)^\\s*public static final String CANONICAL_SOURCE_(?:ID|RESOURCE)\\s*=\\s*\"(?:\\\\.|[^\"\\\\])*\";\\s*$");
    /** Generated Javadoc blocks may differ by representation. */
    private static final Pattern JAVA_COMMENTS = Pattern.compile("/\\*.*?\\*/", Pattern.DOTALL);
    /** Generated Python enum's class/method docstrings may differ by dialect. */
    private static final Pattern PYTHON_DOCSTRINGS = Pattern.compile(
            "(?ms)^[ \\t]+\"\"\".*?\"\"\"");
    private AIcDefsCodegenEnumCoalescer() { }

    /** Merge enum API and structured provenance before publication. */
    public static Output merge(String aPath, Output aExisting, Output aProposed) {
        String locExisting = aExisting.sourceText();
        String locProposed = aProposed.sourceText();
        boolean locPython = aPath.endsWith(".py");
        boolean locJava = aPath.endsWith(".java");
        if (!(locJava && locExisting.contains("public enum ") && locProposed.contains("public enum ")
                || locPython && locExisting.contains("class ") && locProposed.contains("class ")
                && locExisting.contains("Enum") && locProposed.contains("Enum"))) {
            if (locExisting.equals(locProposed)) return aExisting;
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00062__CONFLICTING_DEFS_OUTPUTS_AT_NON_ENUM_DECLARATION_COLLISION, aPath));
        }
        if (aExisting.identities().isEmpty() || aProposed.identities().isEmpty()
                || !program(locExisting, locPython).equals(program(locProposed, locPython))) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00063__CONFLICTING_DEFS_ENUM_DECLARATIONS_AT_VERSUS_ENUM_VALUES_VERSION, aPath, aExisting.identities().toString(), aProposed.identities().toString()));
        }
        var locIdentities = new java.util.LinkedHashSet<TypeKey>(aExisting.identities());
        locIdentities.addAll(aProposed.identities());
        var locSorted = new ArrayList<>(locIdentities);
        locSorted.sort(Comparator.comparing((TypeKey aKey) -> aKey.schemaIdentity().schemaPathPrefix(), Comparator.nullsFirst(Comparator.naturalOrder()))
                .thenComparing(aKey -> aKey.schemaIdentity().schemaPathComponents(), AIcDefsCodegenEnumCoalescer::compareComponents)
                .thenComparing(aKey -> aKey.schemaIdentity().schemaName())
                .thenComparing(aKey -> aKey.schemaIdentity().schemaVersion(), Comparator.nullsFirst(Comparator.naturalOrder()))
                .thenComparing(TypeKey::typePathComponents, AIcDefsCodegenEnumCoalescer::compareComponents)
                .thenComparing(TypeKey::typeName));
        String locVersion = locSorted.get(0).schemaIdentity().schemaVersion();
        if (locVersion == null || !locVersion.matches("[0-9]+") || locSorted.stream().anyMatch(aKey -> !locVersion.equals(aKey.schemaIdentity().schemaVersion()))) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00064__CONFLICTING_DEFS_ENUM_SCHEMA_VERSIONS_AT, aPath, locSorted.toString()));
        }
        Output locPrimary = locSorted.get(0).equals(aExisting.typeIdentity()) ? aExisting : aProposed;
        String locSource = (locPython ? PYTHON_ALTERNATE : JAVA_ALTERNATE).matcher(locPrimary.sourceText()).replaceAll("");
        locSource = locSource.replaceAll("(?m)^@eu\\.algites\\.lib\\.data\\.dataobject\\.AIaDataObject\\(schemaPathPrefix = .*\\)\\R", "")
                .replaceAll("(?m)^    __equivalent_data_objects__ = .*\\R", "");
        if (locSorted.size() > 1) {
            StringBuilder locExtra = new StringBuilder();
            for (TypeKey locKey : locSorted.subList(1, locSorted.size())) {
                if (locJava) locExtra.append(" * <p>Equivalent schema identity: ").append(locKey.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")).append("</p>\n");
                else locExtra.append("\n    Equivalent schema identity: ").append(locKey.toString().replace("\"", "\\\""));
            }
            int locInsertion = locJava ? locSource.indexOf(" * @author ") : locSource.indexOf("\"\"\"", locSource.indexOf("Canonical identity:"));
            if (locJava && locInsertion < 0) locInsertion = locSource.indexOf(" */");
            if (locInsertion >= 0) locSource = locSource.substring(0, locInsertion) + locExtra + locSource.substring(locInsertion);
        }
        return new Output(locPrimary.language(), locPrimary.relativePath(), locSource, locPrimary.typeIdentity(), locPrimary.declaration(), locSorted);
    }

    private static int compareComponents(java.util.List<String> aLeft, java.util.List<String> aRight) {
        for (int locIndex = 0; locIndex < Math.min(aLeft.size(), aRight.size()); locIndex++) {
            int locComparison = aLeft.get(locIndex).compareTo(aRight.get(locIndex));
            if (locComparison != 0) return locComparison;
        }
        return Integer.compare(aLeft.size(), aRight.size());
    }

    /** Ignore documentation and wire-provenance locations, not executable fields. */
    private static String program(String source, boolean python) {
        String clean = python ? PYTHON_DOCSTRINGS.matcher(source).replaceAll("")
                : JAVA_COMMENTS.matcher(JAVA_SOURCE_FIELDS.matcher(source).replaceAll("")).replaceAll("");
        clean = clean.replaceAll("(?m)^@eu\\.algites\\.lib\\.data\\.dataobject\\.AIaDataObject\\(description = .*\\)\\s*$", "")
                .replaceAll("(?m)^    __data_object__ = AIcdDataObject\\(description=.*\\)\\s*$", "")
                .replaceAll("(?m)^@eu\\.algites\\.lib\\.data\\.dataobject\\.AIaDataObject\\(schemaPathPrefix = .*\\)\\s*$", "")
                .replaceAll("(?m)^    __equivalent_data_objects__ = .*\\s*$", "");
        StringBuilder normalized = new StringBuilder();
        for (String line : clean.split("\\R")) {
            String value = line.strip();
            if (!value.isEmpty()) normalized.append(value).append('\n');
        }
        return normalized.toString();
    }
}
