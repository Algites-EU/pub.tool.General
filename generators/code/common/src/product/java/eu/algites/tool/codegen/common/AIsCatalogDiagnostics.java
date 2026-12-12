package eu.algites.tool.codegen.common;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.concurrent.ConcurrentHashMap;
import eu.algites.lib.diagnostic.catalog.AIiDiagnosticCatalog;
import eu.algites.lib.diagnostic.catalog.AIcdDiagnosticInformation;
import eu.algites.lib.diagnostic.catalog.AIsDiagnosticCatalogLoader;

/** Catalog-backed diagnostic creation, independent of the calling generator. */
public final class AIsCatalogDiagnostics {
    private AIsCatalogDiagnostics() {}
    private static final Map<String, AIiDiagnosticCatalog> CATALOGS = new ConcurrentHashMap<>();
    private static AIiDiagnosticCatalog load(String aCategory) {
        String[] locParts = aCategory.split("-");
        String locArea = switch (locParts[2]) {
            case "CMN" -> "common";
            case "DEFS" -> "defs";
            case "SDO" -> "sdo";
            default -> throw new IllegalArgumentException(aCategory);
        };
        String locResource = "/eu/algites/tool/codegen/" + locArea +
            "/diagnostic/catalog-" + catalogLevel(aCategory) + ".yml";
        return AIsDiagnosticCatalogLoader.load(AIsCatalogDiagnostics.class.getResource(locResource), aCategory);
    }
    /**
     * Map a Codegen category severity code to its resource filename suffix.
     * @param aCategory canonical Codegen category
     * @return severity resource name
     */
    public static String catalogLevel(String aCategory) {
        return switch (aCategory.substring(aCategory.lastIndexOf('-') + 1)) {
            case "FTL" -> "fatal";
            case "ERR" -> "error";
            case "WRN" -> "warning";
            case "INF" -> "info";
            case "DBG" -> "debug";
            case "TRC" -> "trace";
            default -> throw new IllegalArgumentException(aCategory);
        };
    }
    public static AIcdDiagnosticInformation resolve(String aId, String... aParameters) {
        String locCategory = aId.substring(0, aId.lastIndexOf('-'));
        Map<String, String> locValues = new LinkedHashMap<>();
        for (int locIndex = 0; locIndex < aParameters.length; locIndex++)
            locValues.put("p" + (locIndex + 1), aParameters[locIndex]);
        return CATALOGS.computeIfAbsent(locCategory, AIsCatalogDiagnostics::load).create(aId, locValues);
    }
    public static String text(String aId, String... aParameters) {
        var locDiagnostic = resolve(aId, aParameters);
        return (aId.contains("-INF-") ? "" : "[" + aId + "] ") + locDiagnostic.message() + (locDiagnostic.hint() == null ? "" : " Hint: " + locDiagnostic.hint());
    }
    public static AIxCodegenValidationException validation(String aId, String[] aParameters) {
        return validation(aId, aParameters, null, null, null);
    }
    public static AIxCodegenValidationException validation(String aId, String[] aParameters, String aSource, String aLocation) {
        return validation(aId, aParameters, aSource, aLocation, null);
    }
    public static AIxCodegenValidationException validation(String aId, String[] aParameters, String aSource, String aLocation, Throwable aCause) {
        if (aId.contains("-FTL-")) throw fatal(aId, aParameters, aSource, aLocation, aCause);
        var locDiagnostic = resolve(aId, aParameters);
        return new AIxCodegenValidationException(locDiagnostic.message(), locDiagnostic.hint(), aSource, aLocation, aCause, aId);
    }
    /**
     * Create an immediate, non-aggregatable failure from a FATAL catalog definition.
     * @param aId catalog definition ID
     * @param aParameters positional template parameters
     * @return fatal exception retaining its diagnostic identity and hint
     */
    public static AIxCodegenFatalException fatal(String aId, String[] aParameters) {
        return fatal(aId, aParameters, null, null, null);
    }

    /**
     * Create a fatal diagnostic retaining the original cause.
     * @param aId catalog definition ID
     * @param aParameters positional template parameters
     * @param aCause underlying failure
     * @return fatal exception with its cause
     */
    public static AIxCodegenFatalException fatal(String aId, String[] aParameters, Throwable aCause) {
        return fatal(aId, aParameters, null, null, aCause);
    }

    /**
     * Create a fatal diagnostic with source and location.
     * @param aId catalog definition ID
     * @param aParameters positional template parameters
     * @param aSource source identifier or null
     * @param aLocation source location or null
     * @return fatal exception with provenance
     */
    public static AIxCodegenFatalException fatal(String aId, String[] aParameters, String aSource, String aLocation) {
        return fatal(aId, aParameters, aSource, aLocation, null);
    }

    /**
     * Resolve all fatal diagnostic metadata and preserve the original failure.
     * @param aId catalog definition ID
     * @param aParameters positional template parameters
     * @param aSource source identifier or null
     * @param aLocation source location or null
     * @param aCause underlying failure or null
     * @return fatal exception, which must not be added to a validation batch
     */
    public static AIxCodegenFatalException fatal(String aId, String[] aParameters, String aSource, String aLocation, Throwable aCause) {
        var locDiagnostic = resolve(aId, aParameters);
        return new AIxCodegenFatalException(locDiagnostic.message(), locDiagnostic.hint(), aSource, aLocation, aCause, aId);
    }
}
