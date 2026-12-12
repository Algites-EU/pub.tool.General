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
public final class AIcDefsCanonicalType extends AIcgdType_1 implements AIiDefsCanonicalStructure {
    /** Create a declared/synthetic type with no target. @param identity ID @param name name @param origin origin @param pathSegments path @param inheritedFromTypes parents @param structure node @param resolutionState resolution @param sourceBindings sources */
    public AIcDefsCanonicalType(String identity,String name,AIngTypeOrigin_1 origin,List<String> pathSegments,List<String> inheritedFromTypes,AIiDefsCanonicalStructure structure,AIngResolutionState_1 resolutionState,Map<AIngSourceInputKind_1,List<AIcDefsCanonicalSourceBinding>> sourceBindings){
        this(identity,name,origin,pathSegments,inheritedFromTypes,structure,resolutionState,sourceBindings,"", "", "");
    }
    /** Create a type with target. @param identity ID @param name name @param origin origin @param pathSegments path @param inheritedFromTypes parents @param structure node @param resolutionState resolution @param sourceBindings sources @param targetIdentity linked identity */
    public AIcDefsCanonicalType(String identity,String name,AIngTypeOrigin_1 origin,List<String> pathSegments,List<String> inheritedFromTypes,AIiDefsCanonicalStructure structure,AIngResolutionState_1 resolutionState,Map<AIngSourceInputKind_1,List<AIcDefsCanonicalSourceBinding>> sourceBindings,String targetIdentity){
        this(identity,name,origin,pathSegments,inheritedFromTypes,structure,resolutionState,sourceBindings,targetIdentity,"", "");
    }
    /** Create the complete SDO type. @param identity ID @param name name @param origin origin @param pathSegments path @param inheritedFromTypes parents @param structure node @param resolutionState resolution @param sourceBindings sources @param targetIdentity target @param schemaVersion version @param description documentation */
    public AIcDefsCanonicalType(String identity,String name,AIngTypeOrigin_1 origin,List<String> pathSegments,List<String> inheritedFromTypes,AIiDefsCanonicalStructure structure,AIngResolutionState_1 resolutionState,Map<AIngSourceInputKind_1,List<AIcDefsCanonicalSourceBinding>> sourceBindings,String targetIdentity,String schemaVersion,String description){
        this(identity,name,origin,pathSegments,inheritedFromTypes,structure,resolutionState,sourceBindings,targetIdentity,schemaVersion,description,false);
    }
    /** Create a type with explicit business-parent inheritance. */
    public AIcDefsCanonicalType(String identity,String name,AIngTypeOrigin_1 origin,List<String> pathSegments,List<String> inheritedFromTypes,AIiDefsCanonicalStructure structure,AIngResolutionState_1 resolutionState,Map<AIngSourceInputKind_1,List<AIcDefsCanonicalSourceBinding>> sourceBindings,String targetIdentity,String schemaVersion,String description,boolean aInheritBusinessParent){
        if(Objects.requireNonNull(identity,"identity").isBlank())throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00697__TYPE_IDENTITY_MUST_NOT_BE_BLANK));
        Objects.requireNonNull(name,"name");Objects.requireNonNull(origin,"origin");Objects.requireNonNull(resolutionState,"resolutionState");
        targetIdentity=Objects.requireNonNull(targetIdentity,"targetIdentity");
        schemaVersion=Objects.requireNonNull(schemaVersion,"schemaVersion");description=Objects.requireNonNull(description,"description");
        var segments=List.copyOf(pathSegments==null?List.of():pathSegments);
        var parents=List.copyOf(inheritedFromTypes==null?List.of():inheritedFromTypes);
        if(resolutionState==AIngResolutionState_1.RESOLVED){
            if((structure==null)==targetIdentity.isEmpty()) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00698__RESOLVED_TYPE_REQUIRES_EXACTLY_ONE_STRUCTURE_OR_LINKED_TARGET));
        }else if(!targetIdentity.isEmpty())throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00699__PENDING_TYPE_CANNOT_ALREADY_HAVE_A_LINKED_TARGET));
        if(origin==AIngTypeOrigin_1.SYNTHETIC&&segments.isEmpty())throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00700__SYNTHETIC_TYPE_REQUIRES_SEMANTIC_NAMING_PATH_SEGMENTS));
        setIdentity(identity);setName(name);setOrigin(origin);AIcDefsCanonicalBridge.values(getPathSegmentsList()).addAll(segments);AIcDefsCanonicalBridge.values(getInheritedFromTypesList()).addAll(parents);
        if(structure!=null) setContent(new AIigTypeContentVariantStructure1_1(AIcDefsCanonicalBridge.select(structure)));
        else if(!targetIdentity.isEmpty()) setContent(new AIigTypeContentVariantTargetIdentity2_1(targetIdentity));
        setResolutionState(resolutionState);setSourceBindings(AIcDefsCanonicalBridge.bindings(sourceBindings));
        setSchemaVersion(schemaVersion);setDescription(description);
        if(aInheritBusinessParent) setInheritNongeneratedBusinessParentInterface(true);
    }
    /** @return canonical identity */ public String identity(){return getIdentity();}
    /** @return type name */ public String name(){return getName();}
    /** @return origin */ public AIngTypeOrigin_1 origin(){return getOrigin();}
    /** @return path */ public List<String> pathSegments(){return AIcDefsCanonicalBridge.values(getPathSegmentsList());}
    /** @return parents */ public List<String> inheritedFromTypes(){return AIcDefsCanonicalBridge.values(getInheritedFromTypesList());}
    /** @return nested schema structure */ public AIiDefsCanonicalStructure structure(){return _isPresent_Content() && getContent() instanceof AIigTypeContentVariantStructure1_1 c
            ? AIcDefsCanonicalBridge.unselect(c.getStructure()) : null;}
    /** @return resolution state */ public AIngResolutionState_1 resolutionState(){return getResolutionState();}
    /** @return source binding map */ public Map<AIngSourceInputKind_1,List<AIcDefsCanonicalSourceBinding>> sourceBindings(){return AIcDefsCanonicalBridge.bindings(getSourceBindings());}
    /** @return target identity */ public String targetIdentity(){return _isPresent_Content() && getContent() instanceof AIigTypeContentVariantTargetIdentity2_1 c
            ? c.getTargetIdentity() : "";}
    /** @return schema version */ public String schemaVersion(){return getSchemaVersion()==null?"":getSchemaVersion();}
    /** @return description */ public String description(){return getDescription()==null?"":getDescription();}
    /** @return whether the read-only interface has a handwritten business parent */
    public boolean inheritNongeneratedBusinessParentInterface(){return Boolean.TRUE.equals(getInheritNongeneratedBusinessParentInterface());}
    /** @return kind */ @Override public AIngStructureKind_1 kind(){return AIngStructureKind_1.TYPE;}
}
