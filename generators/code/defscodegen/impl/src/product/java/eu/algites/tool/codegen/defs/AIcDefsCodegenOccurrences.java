package eu.algites.tool.codegen.defs;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

/** Validates the common Java/Python occurrence-bound representation. */
public final class AIcDefsCodegenOccurrences {
    /** Static utility, not instantiable. */
    private AIcDefsCodegenOccurrences() { }

    /**
     * Rejects impossible occurrence ranges before any output is generated.
     *
     * @param minimum inclusive nonnegative minimum
     * @param maximum inclusive maximum, or -1 to denote unbounded
     * @throws IllegalArgumentException for negative minimum or invalid maximum
     */
    public static void check(int minimum, int maximum) {
        if (minimum < 0 || maximum < -1 || maximum != -1 && maximum < minimum) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00115__INVALID_OCCURRENCE_BOUNDS, String.valueOf(minimum), String.valueOf(maximum)));
        }
    }
}
