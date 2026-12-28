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
public final class AIcDefsCanonicalCollectionNode extends AIcgdCollectionNode_1 implements AIiDefsCanonicalStructure {
    /** Unkeyed collection. @param name field @param item element @param minItemCount min @param maxItemCount max */
    public AIcDefsCanonicalCollectionNode(String name,AIiDefsCanonicalStructure item,int minItemCount,int maxItemCount){this(name,item,minItemCount,maxItemCount,List.of(),null,false);}
    /** Unkeyed, unbounded collection. @param name field @param item element */
    public AIcDefsCanonicalCollectionNode(String name,AIiDefsCanonicalStructure item){this(name,item,0,-1,List.of(),null,false);}
    /** Keyed collection. @param name field @param item element @param minItemCount min @param maxItemCount max @param keyDefinitions keys */
    public AIcDefsCanonicalCollectionNode(String name,AIiDefsCanonicalStructure item,int minItemCount,int maxItemCount,List<AIcDefsCanonicalKeyDefinition> keyDefinitions){this(name,item,minItemCount,maxItemCount,keyDefinitions,null,false);}
    /** Full generated collection. @param name field @param item item @param minItemCount min @param maxItemCount max @param keyDefinitions keys @param xmlWire wire */
    public AIcDefsCanonicalCollectionNode(String name,AIiDefsCanonicalStructure item,int minItemCount,int maxItemCount,List<AIcDefsCanonicalKeyDefinition> keyDefinitions,AIcDefsCanonicalXmlWireName xmlWire){
        this(name,item,minItemCount,maxItemCount,keyDefinitions,xmlWire,false);
    }
    /** Full collection, including uniqueness restriction.
     * @param name logical name
     * @param item canonical item type
     * @param minItemCount minimum item count
     * @param maxItemCount maximum item count
     * @param keyDefinitions source key definitions
     * @param xmlWire optional XML identity
     * @param uniqueItems enforce distinct items
     */
    public AIcDefsCanonicalCollectionNode(String name,AIiDefsCanonicalStructure item,int minItemCount,int maxItemCount,List<AIcDefsCanonicalKeyDefinition> keyDefinitions,AIcDefsCanonicalXmlWireName xmlWire,boolean uniqueItems){
        name=name==null?"":name;Objects.requireNonNull(item,"item");AIcDefsCanonicalBridge.checkItemCountBounds(minItemCount,maxItemCount);
        var keys=List.copyOf(Objects.requireNonNull(keyDefinitions,"keyDefinitions"));
        if(xmlWire!=null && xmlWire.valueKind()!=AIngXmlWireNameValueKind_1.ELEMENT) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00690__REPEATED_LIST_CANNOT_REPRESENT_AN_XML_ATTRIBUTE));
        if(!keys.isEmpty()&&name.isBlank()) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00691__KEYED_LIST_REQUIRES_A_SOURCE_FIELD_NAME));
        if(keys.stream().map(AIcDefsCanonicalKeyDefinition::identifier).distinct().count()!=keys.size())throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00692__DUPLICATE_KEYED_LIST_CONSTRAINT_NAME));
        setName(name);setItem(AIcDefsCanonicalBridge.select(item));
        setMinItemCount(AIcDefsCanonicalBridge.number(minItemCount));setMaxItemCount(AIcDefsCanonicalBridge.number(maxItemCount));
        AIcDefsCanonicalBridge.values(getKeyDefinitionsList()).addAll(keys);if(xmlWire!=null)setXmlWire(xmlWire);setUniqueItems(uniqueItems);
    }
    /** @return collection name */ public String name(){return getName();}
    /** @return item type */ public AIiDefsCanonicalStructure item(){return AIcDefsCanonicalBridge.unselect(getItem());}
    /** @return min */ public int minItemCount(){return AIcDefsCanonicalBridge.number(getMinItemCount());}
    /** @return max */ public int maxItemCount(){return AIcDefsCanonicalBridge.number(getMaxItemCount());}
    /** @return keys */ public List<AIcDefsCanonicalKeyDefinition> keyDefinitions(){return AIcDefsCanonicalBridge.values(getKeyDefinitionsList());}
    /** @return true if values must be unique */ public boolean uniqueItems(){return Boolean.TRUE.equals(getUniqueItems());}
    /** @return wire name */ public AIcDefsCanonicalXmlWireName xmlWire(){return (AIcDefsCanonicalXmlWireName)getXmlWire();}
    /** @return kind */ @Override public AIngStructureKind_1 kind(){return AIngStructureKind_1.COLLECTION;}
}
