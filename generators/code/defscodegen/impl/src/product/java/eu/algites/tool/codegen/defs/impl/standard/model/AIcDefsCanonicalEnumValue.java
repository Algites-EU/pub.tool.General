package eu.algites.tool.codegen.defs.impl.standard.model;

import eu.algites.tool.codegen.defs.model.*;
import eu.algites.tool.codegen.defs.model.impl.*;
import java.math.*;
import java.util.*;

/**
 * SDO-backed convenience view for the schema-generated canonical model.
 * Stores no independent canonical fields; every value is held in the generated SDO.
 * @author linhart1
 */
public final class AIcDefsCanonicalEnumValue extends AIcgdEnumValue_1 {
    /** Build a schema-generated enumerator. */
    public AIcDefsCanonicalEnumValue(String aWireValue, String aDisplayName) {
        this(aWireValue, aDisplayName, "");
    }
    public AIcDefsCanonicalEnumValue(String aWireValue, String aDisplayName, String aDescription) {
        setWireValue(Objects.requireNonNull(aWireValue, "wireValue"));
        setDisplayName(aDisplayName == null ? "" : aDisplayName);
        setDescription(aDescription == null ? "" : aDescription);
    }
    /** @return exact wire representation */ public String wireValue(){return getWireValue();}
    /** @return human label */ public String displayName(){return getDisplayName();}
    /** @return documentation */ public String description(){return getDescription();}
}
