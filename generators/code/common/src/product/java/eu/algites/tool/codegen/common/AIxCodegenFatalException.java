package eu.algites.tool.codegen.common;

/**
 * A non-recoverable generator or runtime failure. Unlike a validation exception,
 * this exception must propagate immediately and retain its original cause and
 * diagnostic metadata. It is deliberately not an IllegalArgumentException.
 */
public final class AIxCodegenFatalException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final String hint;
    private final String source;
    private final String location;
    private final String definitionId;

    /**
     * Create a fatal failure with optional provenance and a causal exception.
     * @param aMessage original diagnostic message
     * @param aHint corrective advice for the maintainer, or null
     * @param aSource source identifier or null
     * @param aLocation source location or null
     * @param aCause underlying failure or null
     * @param aDefinitionId catalog ID or null for uncataloged external events
     */
    public AIxCodegenFatalException(String aMessage, String aHint, String aSource,
            String aLocation, Throwable aCause, String aDefinitionId) {
        super(aMessage, aCause);
        hint = aHint;
        source = aSource;
        location = aLocation;
        definitionId = aDefinitionId;
    }

    /** @return actionable remediation advice, or null if absent */
    public String getHint() { return hint; }
    /** @return source identity, or null if unknown */
    public String getSource() { return source; }
    /** @return source location, or null if unknown */
    public String getLocation() { return location; }
    /** @return catalog definition identity, or null if uncataloged */
    public String getDefinitionId() { return definitionId; }

    /** @return traceback text including the catalog ID and any remediation hint */
    @Override public String toString() {
        return getClass().getName() + ": " + (definitionId == null ? "" : "[" + definitionId + "] ")
                + getMessage() + (hint == null ? "" : " Hint: " + hint);
    }
}
