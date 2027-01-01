package eu.algites.tool.codegen.defs.impl.standard.model;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.defs.model.*;
import eu.algites.tool.codegen.defs.model.impl.*;
import eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeReference_1;
import java.math.*;
import java.util.*;

/**
 * SDO-backed convenience view for the schema-generated canonical model.
 * Source-processing view over generated SDO structural nodes.
 * Source aliases and output naming hints are compiler-local, not canonical fields.
 * @author linhart1
 */
public final class AIcDefsCanonicalType extends AIcgdType_1 implements AIiDefsCanonicalStructure {
    private record SourceProcessing(String alias, String outputName, String version,
                                    List<String> outputPath, List<String> parentAliases, String targetAlias) {}
    private final transient SourceProcessing sourceProcessing;
    private transient TypeKey canonicalIdentity;
    private transient boolean explicitSyntheticName;

    /** Whether the input supplied the synthetic name instead of the default composition. */
    public boolean hasExplicitSyntheticName() { return explicitSyntheticName; }

    /** Retain the source naming decision until the canonical identity is assigned. */
    public void setExplicitSyntheticName(boolean aExplicitSyntheticName) {
        explicitSyntheticName = aExplicitSyntheticName;
    }
    private transient TypeKey canonicalTargetIdentity;
    private transient List<TypeKey> canonicalParentIdentities = List.of();

    public TypeKey canonicalTargetIdentity() { return canonicalTargetIdentity; }

    /** Null entries denote references whose external contract still supplies only a source reference. */
    public List<TypeKey> canonicalParentIdentities() { return canonicalParentIdentities; }

    public void bindCanonicalReferences(TypeKey aTarget, List<TypeKey> aParents) {
        canonicalTargetIdentity = aTarget;
        canonicalParentIdentities = Collections.unmodifiableList(new ArrayList<>(aParents));
    }


    public TypeKey canonicalIdentity() {
        return canonicalIdentity;
    }

    /** Preserve frontend identity while allowing registry prefix enrichment. */
    public void bindCanonicalIdentity(
            TypeKey aIdentity) {
        if (canonicalIdentity != null && !canonicalIdentity.equals(aIdentity))
            throw new IllegalArgumentException("Conflicting canonical identities: " + canonicalIdentity + " vs " + aIdentity);
        canonicalIdentity = Objects.requireNonNull(aIdentity);
    }

    /** Materialize the structured fields of the canonical Type contract. */
    public void materializeTypeContract(Map<String,Object> aFields) {
        if (aFields.get("identity") instanceof Map<?,?> locIdentity)
            setIdentity(generatedIdentity(locIdentity));
        else {
            var locContent = (Map<?,?>) aFields.get("content");
            var locVariant = new AIcgdTypeContentVariantReference2_1();
            locVariant.setReference(generatedReference((Map<?,?>) locContent.get("reference")));
            setContent(locVariant);
        }
        var locParents = new ArrayList<AIigTypeReference_1>();
        for (var locParent : (List<?>) aFields.get("inherited_from_types"))
            locParents.add((AIigTypeReference_1) generatedReference((Map<?,?>) locParent));
        var locCollection = getInheritedFromTypesList();
        locCollection.clear();
        locCollection.addAll(locParents);
    }

    private static AIcgdTypeIdentity_1 generatedIdentity(Map<?,?> aIdentity) {
        var locResult = new AIcgdTypeIdentity_1();
        var locSchema = new AIcgdSchemaIdentity_1();
        var locFields = (Map<?,?>) aIdentity.get("schema_identity");
        locSchema.setSchemaName((String) locFields.get("schema_name"));
        if (locFields.containsKey("schema_path_prefix"))
            locSchema.setSchemaPathPrefix((String) locFields.get("schema_path_prefix"));
        if (locFields.containsKey("schema_version"))
            locSchema.setSchemaVersion((String) locFields.get("schema_version"));
        locSchema.getSchemaPathComponentsList().addAll(
                ((List<?>) locFields.get("schema_path_components")).stream().map(String.class::cast).toList());
        locResult.setSchemaIdentity(locSchema);
        locResult.setTypeName((String) aIdentity.get("type_name"));
        locResult.getTypePathComponentsList().addAll(
                ((List<?>) aIdentity.get("type_path_components")).stream().map(String.class::cast).toList());
        return locResult;
    }

    private static AIigdTypeReference_1 generatedReference(Map<?,?> aReference) {
        if (aReference.get("type_identity") instanceof Map<?,?> locIdentity) {
            var locVariant = new AIcgdTypeReferenceVariantTypeIdentity2_1();
            locVariant.setTypeIdentity(generatedIdentity(locIdentity));
            return locVariant;
        }
        var locFields = (Map<?,?>) aReference.get("source_reference");
        var locSource = new AIcgdSourceTypeReference_1();
        locSource.setSourceKind(AIngSourceInputKind_1.valueOf((String) locFields.get("source_kind")));
        locSource.setSourceResource((String) locFields.get("source_resource"));
        locSource.setSourcePointer((String) locFields.get("source_pointer"));
        locSource.setReferenceIdentity((String) locFields.get("reference_identity"));
        var locVariant = new AIcgdTypeReferenceVariantSourceReference1_1();
        locVariant.setSourceReference(locSource);
        return locVariant;
    }

    /** Create a declared/synthetic type with no target. @param identity ID @param name name @param origin origin @param pathSegments path @param inheritedFromTypes parents @param structure node @param resolutionState resolution @param sourceBindings sources */
    public AIcDefsCanonicalType(String identity,String name,AIngDefinitionOrigin_1 origin,List<String> pathSegments,List<String> inheritedFromTypes,AIiDefsCanonicalStructure structure,AIngResolutionState_1 resolutionState,Map<AIngSourceInputKind_1,List<AIcDefsCanonicalSourceBinding>> sourceBindings){
        this(identity,name,origin,pathSegments,inheritedFromTypes,structure,resolutionState,sourceBindings,"", "", "");
    }
    /** Create a type with target. @param identity ID @param name name @param origin origin @param pathSegments path @param inheritedFromTypes parents @param structure node @param resolutionState resolution @param sourceBindings sources @param targetIdentity linked identity */
    public AIcDefsCanonicalType(String identity,String name,AIngDefinitionOrigin_1 origin,List<String> pathSegments,List<String> inheritedFromTypes,AIiDefsCanonicalStructure structure,AIngResolutionState_1 resolutionState,Map<AIngSourceInputKind_1,List<AIcDefsCanonicalSourceBinding>> sourceBindings,String targetIdentity){
        this(identity,name,origin,pathSegments,inheritedFromTypes,structure,resolutionState,sourceBindings,targetIdentity,"", "");
    }
    /** Create the complete SDO type. @param identity ID @param name name @param origin origin @param pathSegments path @param inheritedFromTypes parents @param structure node @param resolutionState resolution @param sourceBindings sources @param targetIdentity target @param schemaVersion version @param description documentation */
    public AIcDefsCanonicalType(String identity,String name,AIngDefinitionOrigin_1 origin,List<String> pathSegments,List<String> inheritedFromTypes,AIiDefsCanonicalStructure structure,AIngResolutionState_1 resolutionState,Map<AIngSourceInputKind_1,List<AIcDefsCanonicalSourceBinding>> sourceBindings,String targetIdentity,String schemaVersion,String description){
        this(identity,name,origin,pathSegments,inheritedFromTypes,structure,resolutionState,sourceBindings,targetIdentity,schemaVersion,description,false);
    }
    /** Create a type with explicit business-parent inheritance. */
    public AIcDefsCanonicalType(String identity,String name,AIngDefinitionOrigin_1 origin,List<String> pathSegments,List<String> inheritedFromTypes,AIiDefsCanonicalStructure structure,AIngResolutionState_1 resolutionState,Map<AIngSourceInputKind_1,List<AIcDefsCanonicalSourceBinding>> sourceBindings,String targetIdentity,String schemaVersion,String description,boolean aInheritBusinessParent){
        if(Objects.requireNonNull(identity,"identity").isBlank())throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00697__TYPE_IDENTITY_MUST_NOT_BE_BLANK));
        Objects.requireNonNull(name,"name");Objects.requireNonNull(origin,"origin");Objects.requireNonNull(resolutionState,"resolutionState");
        targetIdentity=Objects.requireNonNull(targetIdentity,"targetIdentity");
        schemaVersion=Objects.requireNonNull(schemaVersion,"schemaVersion");description=Objects.requireNonNull(description,"description");
        var segments=List.copyOf(pathSegments==null?List.of():pathSegments);
        var parents=List.copyOf(inheritedFromTypes==null?List.of():inheritedFromTypes);
        if(resolutionState==AIngResolutionState_1.RESOLVED){
            if((structure==null)==targetIdentity.isEmpty()) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00698__RESOLVED_TYPE_REQUIRES_EXACTLY_ONE_STRUCTURE_OR_LINKED_TARGET));
        }else if(!targetIdentity.isEmpty())throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00699__PENDING_TYPE_CANNOT_ALREADY_HAVE_A_LINKED_TARGET));
        if(origin==AIngDefinitionOrigin_1.SYNTHETIC&&segments.isEmpty())throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00700__SYNTHETIC_TYPE_REQUIRES_SEMANTIC_NAMING_PATH_SEGMENTS));
        sourceProcessing = new SourceProcessing(identity, name, schemaVersion, segments, parents, targetIdentity);
        setOrigin(origin);
        if (structure != null) {
            var locVariant = new AIcgdTypeContentVariantStructure1_1();
            locVariant.setStructure(AIcDefsCanonicalBridge.select(structure));
            setContent(locVariant);
        }
        setResolutionState(resolutionState);setSourceBindings(AIcDefsCanonicalBridge.bindings(sourceBindings));
        setDescription(description);
        if(aInheritBusinessParent) setInheritNongeneratedBusinessParentInterface(true);
    }
    /** @return compiler-local source alias */ public String identity(){return sourceProcessing.alias();}
    /** @return output naming hint */ public String name(){return sourceProcessing.outputName();}
    /** @return origin */ public AIngDefinitionOrigin_1 origin(){return getOrigin();}
    /** @return path */ public List<String> pathSegments(){return sourceProcessing.outputPath();}
    /** @return parents */ public List<String> inheritedFromTypes(){return sourceProcessing.parentAliases();}
    /** @return nested schema structure */ public AIiDefsCanonicalStructure structure(){return _isPresent_Content() && getContent() instanceof AIigTypeContentVariantStructure1_1 c
            ? AIcDefsCanonicalBridge.unselect(c.getStructure()) : null;}
    /** @return resolution state */ public AIngResolutionState_1 resolutionState(){return getResolutionState();}
    /** @return source binding map */ public Map<AIngSourceInputKind_1,List<AIcDefsCanonicalSourceBinding>> sourceBindings(){return AIcDefsCanonicalBridge.bindings(getSourceBindings());}
    /** @return target identity */ public String targetIdentity(){return sourceProcessing.targetAlias();}
    /** @return schema version */ public String schemaVersion(){return sourceProcessing.version();}
    /** @return description */ public String description(){return getDescription()==null?"":getDescription();}
    /** @return whether the read-only interface has a handwritten business parent */
    public boolean inheritNongeneratedBusinessParentInterface(){return Boolean.TRUE.equals(getInheritNongeneratedBusinessParentInterface());}
    /** @return kind */ @Override public AIngStructureKind_1 kind(){return AIngStructureKind_1.TYPE;}
}
