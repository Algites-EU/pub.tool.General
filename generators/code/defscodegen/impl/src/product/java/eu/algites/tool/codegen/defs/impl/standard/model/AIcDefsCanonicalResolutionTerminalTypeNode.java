package eu.algites.tool.codegen.defs.impl.standard.model;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.defs.model.*;
import eu.algites.tool.codegen.defs.model.impl.*;
import java.math.*;
import java.util.*;

/**
 * SDO-backed convenience view for the schema-generated canonical model.
 * Stores no independent canonical fields; every value is held in the generated SDO.
 * @author linhart1
 */
public final class AIcDefsCanonicalResolutionTerminalTypeNode extends AIcgdResolutionTerminalTypeNode_1 implements AIiDefsCanonicalStructure {
    /** Construct an unconstrained canonical scalar.
     * @param resolutionTerminalTypeNodeKind canonical scalar kind
     * @param format optional source format
     */
    public AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1 resolutionTerminalTypeNodeKind, String format) {
        this(resolutionTerminalTypeNodeKind, format, -1, -1, "", "", "", false, false, "");
    }
    /** Construct a scalar with schema-defined string and numeric facets.
     * @param resolutionTerminalTypeNodeKind scalar kind
     * @param format source format
     * @param minLength minimum string length, -1 for absent
     * @param maxLength maximum string length, -1 for absent
     * @param pattern source regular expression
     * @param minimum inclusive or exclusive decimal lower bound
     * @param maximum inclusive or exclusive decimal upper bound
     * @param exclusiveMinimum whether minimum is exclusive
     * @param exclusiveMaximum whether maximum is exclusive
     * @param multipleOf exact positive decimal divisor, or empty
     * @throws IllegalArgumentException for inconsistent bounds
     */
    public AIcDefsCanonicalResolutionTerminalTypeNode(AIngResolutionTerminalTypeNodeKind_1 resolutionTerminalTypeNodeKind, String format,
            int minLength, int maxLength, String pattern, String minimum, String maximum,
            boolean exclusiveMinimum, boolean exclusiveMaximum, String multipleOf) {
        Objects.requireNonNull(resolutionTerminalTypeNodeKind, "resolutionTerminalTypeNodeKind");
        if (minLength < -1 || maxLength < -1 || maxLength >= 0 && minLength > maxLength)
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00693__INVALID_SCALAR_LENGTH_BOUNDS));
        if (minimum != null && !minimum.isEmpty() && maximum != null && !maximum.isEmpty()
                && new BigDecimal(minimum).compareTo(new BigDecimal(maximum)) > 0)
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00694__INVALID_NUMERIC_BOUNDS));
        if (multipleOf != null && !multipleOf.isEmpty()
                && new BigDecimal(multipleOf).signum() <= 0)
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00695__MULTIPLEOF_MUST_BE_POSITIVE));
        setResolutionTerminalTypeNodeKind(resolutionTerminalTypeNodeKind);setFormat(format == null ? "" : format);
        setMinLength((long) minLength);setMaxLength((long) maxLength);setPattern(pattern == null ? "" : pattern);
        setMinimum(minimum == null ? "" : minimum);setMaximum(maximum == null ? "" : maximum);
        setExclusiveMinimum(exclusiveMinimum);setExclusiveMaximum(exclusiveMaximum);
        setMultipleOf(multipleOf == null ? "" : multipleOf);
    }
    /** @return schema kind */ public AIngResolutionTerminalTypeNodeKind_1 resolutionTerminalTypeNodeKind(){return getResolutionTerminalTypeNodeKind();}
    /** @return original format */ public String format(){return getFormat();}
    /** @return minimum code-point length, -1 when absent */ public int minLength(){return getMinLength()==null?-1:getMinLength().intValue();}
    /** @return maximum code-point length, -1 when absent */ public int maxLength(){return getMaxLength()==null?-1:getMaxLength().intValue();}
    /** @return string pattern */ public String pattern(){return getPattern()==null?"":getPattern();}
    /** @return lexical lower numeric bound */ public String minimum(){return getMinimum()==null?"":getMinimum();}
    /** @return lexical upper numeric bound */ public String maximum(){return getMaximum()==null?"":getMaximum();}
    /** @return whether lower bound is exclusive */ public boolean exclusiveMinimum(){return Boolean.TRUE.equals(getExclusiveMinimum());}
    /** @return whether upper bound is exclusive */ public boolean exclusiveMaximum(){return Boolean.TRUE.equals(getExclusiveMaximum());}
    /** @return positive divisor, or empty */ public String multipleOf(){return getMultipleOf()==null?"":getMultipleOf();}
    /** @return canonical variant */ @Override public AIngStructureKind_1 kind(){return AIngStructureKind_1.SCALAR;}
}
