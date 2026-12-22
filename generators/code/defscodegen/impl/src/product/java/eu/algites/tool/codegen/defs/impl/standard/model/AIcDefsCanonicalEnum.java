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
public final class AIcDefsCanonicalEnum extends AIcgdEnum_1 implements AIiDefsCanonicalStructure {
    /** Create an enum as a generated SDO with canonical wire values. @param baseScalarType scalar @param values members */
    public AIcDefsCanonicalEnum(AIngResolutionTerminalTypeNodeKind_1 baseScalarType,List<AIcDefsCanonicalEnumValue> values) {
        setBaseScalarType(Objects.requireNonNull(baseScalarType,"baseScalarType"));
        var list=List.copyOf(Objects.requireNonNull(values,"values"));
        if(list.isEmpty()) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00143__ENUM_REQUIRES_AT_LEAST_ONE_VALUE));
        var seen=new HashSet<Object>();
        for(var v:list){ Object semantic;String wire=v.wireValue();
            try { semantic=switch(baseScalarType){
                case URI -> java.net.URI.create(wire);
                case INTEGER -> new BigInteger(wire);
                case NUMBER -> new BigDecimal(wire).stripTrailingZeros();
                case BOOLEAN -> switch(wire){case "true","1" -> Boolean.TRUE;case "false","0" -> Boolean.FALSE;default -> throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00687__INVALID_BOOLEAN_ENUM_VALUE, String.valueOf(wire)));};
                default -> wire;
            };}catch(NumberFormatException ex){throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00158__INVALID_NUMERIC_ENUM_WIRE_VALUE, String.valueOf(wire)),ex);}
            if(!seen.add(semantic)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00144__DUPLICATE_ENUM_WIRE_VALUE, String.valueOf(wire)));
        }
        AIcDefsCanonicalBridge.values(getValuesList()).addAll(list);
    }
    /** @return scalar base */ public AIngResolutionTerminalTypeNodeKind_1 baseScalarType(){return getBaseScalarType();}
    /** @return canonical enum entries */ public List<AIcDefsCanonicalEnumValue> values(){return AIcDefsCanonicalBridge.values(getValuesList());}
    /** @return canonical variant */ @Override public AIngStructureKind_1 kind(){return AIngStructureKind_1.ENUM;}
}
