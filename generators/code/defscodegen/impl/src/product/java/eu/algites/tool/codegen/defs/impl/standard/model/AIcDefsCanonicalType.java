package eu.algites.tool.codegen.defs.impl.standard.model;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.defs.model.*;
import eu.algites.tool.codegen.defs.model.impl.*;
import java.math.*;
import java.util.*;

/**
 * SDO-backed convenience view for the schema-generated canonical model.
 * Source-processing view over generated SDO structural nodes.
 * Source aliases and output naming hints are compiler-local, not canonical fields.
 * The old seed still receives its legacy fields during the self-hosting transition.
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

    private static final boolean LEGACY_ABI = legacyAbi();

    private Object legacyRead(String aGetter) {
        try { return AIcgdType_1.class.getMethod(aGetter).invoke(this); }
        catch (ReflectiveOperationException aError) { throw new IllegalStateException(aError); }
    }

    @SuppressWarnings("unchecked")
    private List<String> legacyList(String aGetter) {
        return List.copyOf((List<String>) legacyRead(aGetter));
    }

    private String legacyTarget() {
        if (!_isPresent_Content() || getContent() instanceof AIigTypeContentVariantStructure1_1) return "";
        try { return (String) getContent().getClass().getMethod("getTargetIdentity").invoke(getContent()); }
        catch (ReflectiveOperationException aError) { throw new IllegalStateException(aError); }
    }

    private static boolean legacyAbi() {
        try { return AIcgdType_1.class.getMethod("getIdentity").getReturnType() == String.class; }
        catch (NoSuchMethodException aError) { return false; }
    }

    @SuppressWarnings("unchecked")
    private void legacyCollection(String aGetter, List<String> aValues) {
        try {
            var locValues = (eu.algites.lib.common.list.AIiBoundedList<String>)
                    AIcgdType_1.class.getMethod(aGetter).invoke(this);
            locValues.addAll(aValues);
        } catch (ReflectiveOperationException aError) { throw new IllegalStateException(aError); }
    }

    private void legacyTarget(String aTarget) {
        try {
            var locClass = Class.forName("eu.algites.tool.codegen.defs.model.AIigTypeContentVariantTargetIdentity2_1");
            setContent((AIigTypeContent_1) locClass.getConstructor(String.class).newInstance(aTarget));
        } catch (ReflectiveOperationException aError) { throw new IllegalStateException(aError); }
    }

    /** Materialize the structured fields on a regenerated ABI; no-op on the previous seed. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void materializeTypeContract(Map<String,Object> aFields) {
        if (LEGACY_ABI) return;
        try {
            if (aFields.get("identity") instanceof Map<?,?> locIdentity)
                setGenerated(this, "setIdentity", generatedIdentity(locIdentity));
            else {
                var locContent = (Map<?,?>) aFields.get("content");
                setContent((AIigTypeContent_1) generatedVariant("AIigTypeContentVariantReference2_1",
                        generatedReference((Map<?,?>) locContent.get("reference"))));
            }
            var locParents = new ArrayList<>();
            for (var locParent : (List<?>) aFields.get("inherited_from_types"))
                locParents.add(generatedReference((Map<?,?>) locParent));
            var locCollection = (List) getClass().getMethod("getInheritedFromTypesList").invoke(this);
            locCollection.clear();
            locCollection.addAll(locParents);
        } catch (ReflectiveOperationException aError) { throw new IllegalStateException(aError); }
    }

    private static Object generatedObject(String aName) throws ReflectiveOperationException {
        return Class.forName("eu.algites.tool.codegen.defs.model.impl." + aName).getConstructor().newInstance();
    }

    private static void setGenerated(Object aObject, String aMethod, Object aValue) throws ReflectiveOperationException {
        for (var locMethod : aObject.getClass().getMethods()) {
            if (locMethod.getName().equals(aMethod) && locMethod.getParameterCount() == 1
                    && locMethod.getParameterTypes()[0].isInstance(aValue)) {
                locMethod.invoke(aObject, aValue);
                return;
            }
        }
        throw new NoSuchMethodException(aObject.getClass().getName() + "." + aMethod);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void fillGeneratedList(Object aObject, String aGetter, Object aList) throws ReflectiveOperationException {
        ((List) aObject.getClass().getMethod(aGetter).invoke(aObject)).addAll((List) aList);
    }

    private static Object generatedIdentity(Map<?,?> aIdentity) throws ReflectiveOperationException {
        var locResult = generatedObject("AIcgdTypeIdentity_1");
        var locSchema = generatedObject("AIcgdSchemaIdentity_1");
        var locFields = (Map<?,?>) aIdentity.get("schema_identity");
        setGenerated(locSchema, "setSchemaName", locFields.get("schema_name"));
        if (locFields.containsKey("schema_path_prefix")) setGenerated(locSchema, "setSchemaPathPrefix", locFields.get("schema_path_prefix"));
        if (locFields.containsKey("schema_version")) setGenerated(locSchema, "setSchemaVersion", locFields.get("schema_version"));
        fillGeneratedList(locSchema, "getSchemaPathComponentsList", locFields.get("schema_path_components"));
        setGenerated(locResult, "setSchemaIdentity", locSchema);
        setGenerated(locResult, "setTypeName", aIdentity.get("type_name"));
        fillGeneratedList(locResult, "getTypePathComponentsList", aIdentity.get("type_path_components"));
        return locResult;
    }

    private static Object generatedVariant(String aName, Object aValue) throws ReflectiveOperationException {
        var locClass = Class.forName("eu.algites.tool.codegen.defs.model." + aName);
        for (var locConstructor : locClass.getConstructors())
            if (locConstructor.getParameterCount() == 1 && locConstructor.getParameterTypes()[0].isInstance(aValue))
                return locConstructor.newInstance(aValue);
        throw new NoSuchMethodException(aName);
    }

    private static Object generatedReference(Map<?,?> aReference) throws ReflectiveOperationException {
        if (aReference.get("type_identity") instanceof Map<?,?> locIdentity)
            return generatedVariant("AIigTypeReferenceVariantTypeIdentity2_1", generatedIdentity(locIdentity));
        var locFields = (Map<?,?>) aReference.get("source_reference");
        var locSource = generatedObject("AIcgdSourceTypeReference_1");
        setGenerated(locSource, "setSourceKind", AIngSourceInputKind_1.valueOf((String)locFields.get("source_kind")));
        setGenerated(locSource, "setSourceResource", locFields.get("source_resource"));
        setGenerated(locSource, "setSourcePointer", locFields.get("source_pointer"));
        setGenerated(locSource, "setReferenceIdentity", locFields.get("reference_identity"));
        return generatedVariant("AIigTypeReferenceVariantSourceReference1_1", locSource);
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
        sourceProcessing = LEGACY_ABI ? null : new SourceProcessing(identity, name, schemaVersion, segments, parents, targetIdentity);
        setOrigin(origin);
        if (LEGACY_ABI) {
            set_RawField("Identity", identity); set_RawField("Name", name);
            set_RawField("SchemaVersion", schemaVersion);
            legacyCollection("getPathSegmentsList", segments);
            legacyCollection("getInheritedFromTypesList", parents);
        }
        if(structure!=null) setContent(new AIigTypeContentVariantStructure1_1(AIcDefsCanonicalBridge.select(structure)));
        else if(!targetIdentity.isEmpty() && LEGACY_ABI) legacyTarget(targetIdentity);
        setResolutionState(resolutionState);setSourceBindings(AIcDefsCanonicalBridge.bindings(sourceBindings));
        setDescription(description);
        if(aInheritBusinessParent) setInheritNongeneratedBusinessParentInterface(true);
    }
    /** @return compiler-local source alias */ public String identity(){return LEGACY_ABI ? (String) legacyRead("getIdentity") : sourceProcessing.alias();}
    /** @return output naming hint */ public String name(){return LEGACY_ABI ? (String) legacyRead("getName") : sourceProcessing.outputName();}
    /** @return origin */ public AIngDefinitionOrigin_1 origin(){return getOrigin();}
    /** @return path */ public List<String> pathSegments(){return LEGACY_ABI ? legacyList("getPathSegmentsList") : sourceProcessing.outputPath();}
    /** @return parents */ public List<String> inheritedFromTypes(){return LEGACY_ABI ? legacyList("getInheritedFromTypesList") : sourceProcessing.parentAliases();}
    /** @return nested schema structure */ public AIiDefsCanonicalStructure structure(){return _isPresent_Content() && getContent() instanceof AIigTypeContentVariantStructure1_1 c
            ? AIcDefsCanonicalBridge.unselect(c.getStructure()) : null;}
    /** @return resolution state */ public AIngResolutionState_1 resolutionState(){return getResolutionState();}
    /** @return source binding map */ public Map<AIngSourceInputKind_1,List<AIcDefsCanonicalSourceBinding>> sourceBindings(){return AIcDefsCanonicalBridge.bindings(getSourceBindings());}
    /** @return target identity */ public String targetIdentity(){return LEGACY_ABI ? legacyTarget() : sourceProcessing.targetAlias();}
    /** @return schema version */ public String schemaVersion(){return LEGACY_ABI ? Objects.toString(legacyRead("getSchemaVersion"), "") : sourceProcessing.version();}
    /** @return description */ public String description(){return getDescription()==null?"":getDescription();}
    /** @return whether the read-only interface has a handwritten business parent */
    public boolean inheritNongeneratedBusinessParentInterface(){return Boolean.TRUE.equals(getInheritNongeneratedBusinessParentInterface());}
    /** @return kind */ @Override public AIngStructureKind_1 kind(){return AIngStructureKind_1.TYPE;}
}
