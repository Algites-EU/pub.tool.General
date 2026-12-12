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
public final class AIcDefsCanonicalKeyDefinition extends AIcgdKeyDefinition_1 {
    /** Create a deferred key definition. @param identifier ID @param selector selector @param sourcePointer source path */
    public AIcDefsCanonicalKeyDefinition(String identifier,String selector,String sourcePointer) {
        this(identifier,selector,sourcePointer,List.of(),true);
    }
    /** Build the generated key-definition SDO. @param identifier ID @param selector selector @param sourcePointer path @param fields field paths @param required key or unique */
    public AIcDefsCanonicalKeyDefinition(String identifier,String selector,String sourcePointer,List<String> fields,boolean required) {
        if(Objects.requireNonNull(identifier,"identifier").isBlank() || Objects.requireNonNull(selector,"selector").isBlank() || Objects.requireNonNull(sourcePointer,"sourcePointer").isBlank())
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00688__KEY_DEFINITION_IDENTIFIER_SELECTOR_SOURCEPOINTER_MUST_BE_NONEMPTY));
        var copy=List.copyOf(Objects.requireNonNull(fields,"fields"));
        if(copy.stream().anyMatch(String::isBlank)||copy.stream().distinct().count()!=copy.size()) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00689__DUPLICATE_OR_BLANK_KEY_FIELDS));
        setIdentifier(identifier);setSelector(selector);setSourcePointer(sourcePointer);AIcDefsCanonicalBridge.values(getFieldsList()).addAll(copy);setRequired(required);
    }
    /** @return schema key ID */ public String identifier(){return getIdentifier();}
    /** @return selector */ public String selector(){return getSelector();}
    /** @return source pointer */ public String sourcePointer(){return getSourcePointer();}
    /** @return fields */ public List<String> fields(){return AIcDefsCanonicalBridge.values(getFieldsList());}
    /** @return key required */ public boolean required(){return Boolean.TRUE.equals(getRequired());}
}
