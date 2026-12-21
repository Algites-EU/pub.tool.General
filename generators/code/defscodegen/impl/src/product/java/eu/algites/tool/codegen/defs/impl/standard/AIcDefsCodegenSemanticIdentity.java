package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import eu.algites.tool.codegen.defs.impl.standard.model.*;
import eu.algites.tool.codegen.defs.model.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.function.Function;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.xml.sax.InputSource;
import java.io.StringReader;

/** Derived semantic identities, independent of source checkout and target technology. */
public final class AIcDefsCodegenSemanticIdentity {
    private AIcDefsCodegenSemanticIdentity() {}
    public enum IdentityKind { SCHEMA_NAMESPACE_ID_OR_FAILURE, SCHEMA_NAMESPACE_ID_OR_FOLDER_PATH, FOLDER_PATH }
    public enum ConflictKind {
        SEMANTIC_NAME_SIMPLE_NUMBER_POSTFIX, SEMANTIC_NAME_IDENTITY_HASH_PART_POSTFIX,
        SEMANTIC_NAME_STRUCTURAL_HASH_PART_POSTFIX, IDENTITY_HASH_SUBPACKAGE,
        STRUCTURAL_HASH_SUBPACKAGE, FAIL
    }
    public enum DisambiguationKind { ON_CONFLICT, ALWAYS }
    public record Description(List<String> semanticPath, List<String> folderPath,
            String identityHash, String structuralHash, String structuralKey, boolean synthetic,
            boolean choiceMember, AIcDefsCodegenCanonicalIdentityIndex.TypeKey canonicalKey) {
        public Description(List<String> aSemanticPath, List<String> aFolderPath, String aIdentityHash,
                String aStructuralHash, String aStructuralKey, boolean aSynthetic, boolean aChoiceMember) {
            this(aSemanticPath,aFolderPath,aIdentityHash,aStructuralHash,aStructuralKey,aSynthetic,aChoiceMember,null);
        }
    }
    public record Candidate(int batch, String dialect, String identity, String name,
            List<String> outputKey, Description structure, boolean emits,
            Function<String,List<String>> postfixKey) {}
    public record Assignment(String postfix, String subpackage, String representative) {
        public static final Assignment UNCHANGED = new Assignment("", "", "");
    }
    public record CandidateKey(int batch, String identity) {}
    private static final ObjectMapper JSON = new ObjectMapper()
            .enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS);
    static String json(Object aValue) {
        try { return JSON.writeValueAsString(aValue); }
        catch (Exception aError) {
            var locFatal = eu.algites.tool.codegen.common.AIcCodegenDiagnostics.findFatal(aError);
            if (locFatal != null) throw locFatal; throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00675__INVALID_SEMANTIC_STRUCTURE), aError); }
    }
    static String hash(String aValue) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(aValue.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception aError) {
            var locFatal = eu.algites.tool.codegen.common.AIcCodegenDiagnostics.findFatal(aError);
            if (locFatal != null) throw locFatal; throw new IllegalStateException(aError); }
    }
    private static List<String> append(List<String> aPath, String... aParts) {
        var locPath = new ArrayList<>(aPath);
        Collections.addAll(locPath, aParts);
        return List.copyOf(locPath);
    }
    private static String folder(AIcdDefsCodegenSourceDocument aDocument) {
        if (!aDocument.semanticFolderPath().isBlank()) return aDocument.semanticFolderPath();
        String[] locParts = aDocument.resource().replace('\\','/').split("/");
        String locKind = aDocument.kind().name().toLowerCase(Locale.ROOT);
        int locStart = 0;
        for (int i=0; i+2<locParts.length; i++) {
            if (locParts[i].equals("src") && Set.of("product","develop").contains(locParts[i+1])
                    && locParts[i+2].equals(locKind)) { locStart=i+3; break; }
        }
        if(locStart==0)for(int i=0;i<locParts.length;i++) {
            if(locParts[i].equals(locKind)){locStart=i+1;break;}
        }
        if (locStart == 0 && aDocument.resource().startsWith("/"))
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00357__CANNOT_DERIVE_SOURCE_RELATIVE_SCHEMA_PATH, String.valueOf(aDocument.resource())));
        var locRelative = new ArrayList<>(Arrays.asList(locParts).subList(locStart, locParts.length));
        locRelative.set(locRelative.size()-1, locRelative.get(locRelative.size()-1).replaceFirst(
                "(?:_\\d+)?(?:\\.jsondef\\.schema\\.json|\\.yamldef\\.schema\\.json|\\.xsd|\\.json|\\.yaml)$", ""));
        return String.join("/", locRelative);
    }
    static String identity(AIcdDefsCodegenSourceDocument aDocument, IdentityKind aPolicy) {
        var key = aDocument.effectiveSchemaIdentity();
        if (key != null) return json(Arrays.asList(key.schemaPathPrefix(),key.schemaPathComponents(),key.schemaName(),key.schemaVersion()));
        String locFolder = folder(aDocument);
        if (aPolicy == IdentityKind.FOLDER_PATH) return locFolder;
        String locId = "";
        if (aDocument.content() instanceof Map<?,?> locMap) {
            if (locMap.get("x-algites-schema-id") instanceof String locValue) locId=locValue;
        } else {
            try {
                var locFactory=DocumentBuilderFactory.newInstance();
                locFactory.setNamespaceAware(true);
                locFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl",true);
                locFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD,"");
                locFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA,"");
                var locRoot=locFactory.newDocumentBuilder().parse(
                        new InputSource(new StringReader((String)aDocument.content()))).getDocumentElement();
                locId=locRoot.getAttribute("x-algites-schema-id");
                if (locId.isBlank()) {
                    var locIds=locRoot.getElementsByTagNameNS("*","SchemaIdentifier");
                    if (locIds.getLength()>0) locId=locIds.item(0).getTextContent();
                }
                if (locId.isBlank()) locId=locRoot.getAttribute("targetNamespace");
            } catch (Exception aError) {
            var locFatal = eu.algites.tool.codegen.common.AIcCodegenDiagnostics.findFatal(aError);
            if (locFatal != null) throw locFatal; throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00676__INVALID_XSD_IDENTITY),aError); }
        }
        if (!locId.isBlank()) return locId;
        if (aPolicy==IdentityKind.SCHEMA_NAMESPACE_ID_OR_FAILURE)
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00354__MISSING_SCHEMA_NAMESPACE_IDENTITY, String.valueOf(aDocument.resource())));
        return locFolder;
    }
    public static String logicalIdentity(String aIdentity) {
        int i = aIdentity.lastIndexOf("::schema-version=");
        return i < 0 ? aIdentity : aIdentity.substring(0, i);
    }
    public static String concreteIdentity(String aIdentity, String aVersion) {
        return aVersion.isEmpty() ? aIdentity : aIdentity + "::schema-version=" + aVersion;
    }
    private static String identityVersion(String aIdentity) {
        int i = aIdentity.lastIndexOf("::schema-version=");
        return i < 0 ? "" : aIdentity.substring(i + "::schema-version=".length());
    }
    private record Paths(List<String> semantic,List<String> folder) {}
    private record SyntheticLocation(List<String> semanticPath, String role) {}
    private static void walk(AIiDefsCanonicalStructure aNode, List<String> aSemantic, List<String> aFolder,
            boolean aChoice, Map<String,Paths> aPaths, Map<String,AIcDefsCanonicalType> aNodes, Set<String> aChoices,
            Map<SyntheticLocation,Integer> aSyntheticOccurrences) {
        if (aNode instanceof AIcDefsCanonicalType locType) {
            if (!locType.targetIdentity().isEmpty() || locType.resolutionState()==AIngResolutionState_1.REFERENCE || aPaths.containsKey(locType.identity())) return;
            if (locType.origin()==AIngTypeOrigin_1.SYNTHETIC) {
                String locId=logicalIdentity(locType.identity());
                int locIndex=locId.lastIndexOf("#synthetic:");
                String locRole=locIndex<0 ? locType.sourceBindings().values().stream().flatMap(List::stream)
                        .map(AIcDefsCanonicalSourceBinding::representationKind).findFirst().orElse("")
                        : locId.substring(locIndex+11);
                int locOrdinal = aSyntheticOccurrences.merge(new SyntheticLocation(aSemantic, locRole), 1, Integer::sum);
                String locComponent = "@" + locRole + ":" + locOrdinal;
                aSemantic=append(aSemantic,locComponent);
                aFolder=append(aFolder,locComponent);
            }
            aPaths.put(locType.identity(),new Paths(aSemantic,aFolder));
            aNodes.put(locType.identity(),locType);
            if (aChoice || locType.structure() instanceof AIcDefsCanonicalElementList locGroup
                    && locGroup.composition()==AIngComposition_1.CHOICE) aChoices.add(locType.identity());
            walk(locType.structure(),aSemantic,aFolder,false,aPaths,aNodes,aChoices,aSyntheticOccurrences);
        } else if (aNode instanceof AIcDefsCanonicalElementList locGroup) {
            int i=0;
            for (var locChild:locGroup.children()) {
                boolean locNamed=locChild instanceof AIcDefsCanonicalElement || locChild instanceof AIcDefsCanonicalCollectionNode
                        || locChild instanceof AIcDefsCanonicalMap;
                walk(locChild,locNamed?aSemantic:append(aSemantic,Integer.toString(i)),
                     locNamed?aFolder:append(aFolder,Integer.toString(i)),
                     locGroup.composition()==AIngComposition_1.CHOICE,aPaths,aNodes,aChoices,aSyntheticOccurrences);
                i++;
            }
        } else if (aNode instanceof AIcDefsCanonicalElement locElement) {
            walk(locElement.structure(),append(aSemantic,locElement.name()),append(aFolder,locElement.name()),
                    aChoice,aPaths,aNodes,aChoices,aSyntheticOccurrences);
        } else if (aNode instanceof AIcDefsCanonicalCollectionNode locList) {
            walk(locList.item(),append(aSemantic,locList.name(),"[]"),append(aFolder,locList.name(),"[]"),
                    aChoice,aPaths,aNodes,aChoices,aSyntheticOccurrences);
        } else if (aNode instanceof AIcDefsCanonicalMap locMap) {
            walk(locMap.keyType(),append(aSemantic,locMap.name(),"<key>"),append(aFolder,locMap.name(),"<key>"),
                    aChoice,aPaths,aNodes,aChoices,aSyntheticOccurrences);
            walk(locMap.valueType(),append(aSemantic,locMap.name(),"<value>"),append(aFolder,locMap.name(),"<value>"),
                    aChoice,aPaths,aNodes,aChoices,aSyntheticOccurrences);
        }
    }
    private static Object reference(String aId,Map<String,Paths> aPaths) {
        return aPaths.containsKey(aId)?aPaths.get(aId).semantic():aId;
    }
    @SuppressWarnings("unchecked")
    private static Object normalize(Object aValue,Map<String,Paths> aPaths) {
        if (aValue instanceof List<?> locList)
            return locList.stream().map(x->normalize(x,aPaths)).toList();
        if (!(aValue instanceof Map<?,?> locRaw)) return aValue;
        var locMap=(Map<String,Object>)locRaw;
        if (locMap.size()==1 && locMap.get("Type") instanceof Map<?,?> locType) {
            var locContent=(Map<String,Object>)locType.get("content");
            if (locContent.containsKey("target_identity"))
                return Map.of("Reference",reference((String)locContent.get("target_identity"),aPaths));
            var locInherited=(List<String>)locType.get("inherited_from_types");
            var locShape = new TreeMap<String,Object>();
            locShape.put("inherited_from_types", locInherited.stream().map(x->reference(x,aPaths)).toList());
            locShape.put("structure", normalize(locContent.get("structure"),aPaths));
            if (Boolean.TRUE.equals(locType.get("inherit_nongenerated_business_parent_interface")))
                locShape.put("inherit_nongenerated_business_parent_interface", true);
            return Map.of("Type",locShape);
        }
        var locResult=new TreeMap<String,Object>();
        for (var locEntry:locMap.entrySet()) {
            if (!Set.of("source_bindings","source_pointer","description").contains(locEntry.getKey()))
                locResult.put(locEntry.getKey(),normalize(locEntry.getValue(),aPaths));
        }
        return locResult;
    }
    public static Map<String,Description> describe(List<AIcDefsCanonicalType> aRoots,
            List<AIcdDefsCodegenSourceDocument> aDocuments,IdentityKind aPolicy) {
        var locBases=new HashMap<String,String>();
        var locFolders=new HashMap<String,String>();
        for (var locDocument:aDocuments) {
            locBases.put(locDocument.resource(),identity(locDocument,aPolicy));
            locFolders.put(locDocument.resource(),folder(locDocument));
        }
        return describe(aRoots,locBases,locFolders);
    }
    private static Map<String,Description> describe(List<AIcDefsCanonicalType> aRoots,
            Map<String,String> locBases, Map<String,String> locFolders) {
        var locPaths=new LinkedHashMap<String,Paths>();
        var locNodes=new LinkedHashMap<String,AIcDefsCanonicalType>();
        var locChoices=new HashSet<String>();
        for (var locRoot:aRoots) {
            var locDoc=locRoot.sourceBindings().values().stream().flatMap(List::stream)
                    .map(AIcDefsCanonicalSourceBinding::sourceResource).filter(locBases::containsKey).findFirst()
                    .orElseThrow(()->AIsCatalogDiagnostics.fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00056__MISSING_OWNING_SCHEMA, new String[]{String.valueOf(locRoot.identity())}));
            walk(locRoot,List.of(concreteIdentity(locBases.get(locDoc),locRoot.schemaVersion()),locRoot.name()),
                    List.of(concreteIdentity(locFolders.get(locDoc),locRoot.schemaVersion()),locRoot.name()),false,locPaths,locNodes,locChoices,new HashMap<>());
        }
        var locResult=new LinkedHashMap<String,Description>();
        for (var locNode:locNodes.values()) {
            var locPath=locPaths.get(locNode.identity());
            var locFingerprintNode = (AIcDefsCanonicalType)rewrite(locNode, node -> {
                Function<String,String> scope = id -> id.startsWith("#") && locBases.containsKey(source(node))
                        ? concreteIdentity(locBases.get(source(node)),node.schemaVersion()) + "::" + id : id;
                if (node.resolutionState() == AIngResolutionState_1.REFERENCE) {
                    String target = scope.apply(node.identity());
                    return copy(node, target, node.name(), List.of(), null,
                            AIngResolutionState_1.RESOLVED, target);
                }
                return copy(node,node.identity(),node.name(),node.inheritedFromTypes().stream()
                        .map(scope).toList(),node.structure(),node.resolutionState(),node.targetIdentity());
            });
            String locShape=json(normalize(Map.of("Type",AIcDefsCodegenCanonicalContractPayload.typeFields(locFingerprintNode)),locPaths));
            locResult.put(locNode.identity(),new Description(locPath.semantic(),locPath.folder(),
                    hash(json(locPath.semantic())),hash(locShape),locShape,
                    locNode.origin()==AIngTypeOrigin_1.SYNTHETIC,locChoices.contains(locNode.identity())));
        }
        return Map.copyOf(locResult);
    }
    private static String source(AIcDefsCanonicalType aNode) {
        return aNode.sourceBindings().values().stream().flatMap(List::stream)
                .map(AIcDefsCanonicalSourceBinding::sourceResource).findFirst().orElse("");
    }
    private static AIcDefsCanonicalType copy(AIcDefsCanonicalType aNode, String aIdentity,
            String aName, List<String> aParents, AIiDefsCanonicalStructure aStructure,
            AIngResolutionState_1 aState, String aTarget) {
        return new AIcDefsCanonicalType(aIdentity, aName, aNode.origin(), aNode.pathSegments(),
                aParents, aStructure, aState, aNode.sourceBindings(), aTarget,
                aNode.schemaVersion(), aNode.description(), aNode.inheritNongeneratedBusinessParentInterface());
    }
    static AIiDefsCanonicalStructure rewrite(AIiDefsCanonicalStructure aNode,
            Function<AIcDefsCanonicalType,AIcDefsCanonicalType> aTransform) {
        if (aNode instanceof AIcDefsCanonicalType t) {
            if (t.resolutionState()==AIngResolutionState_1.REFERENCE || !t.targetIdentity().isEmpty())
                return aTransform.apply(t);
            return aTransform.apply(copy(t,t.identity(),t.name(),t.inheritedFromTypes(),
                    rewrite(t.structure(),aTransform),t.resolutionState(),t.targetIdentity()));
        }
        if (aNode instanceof AIcDefsCanonicalElementList g)
            return new AIcDefsCanonicalElementList(g.composition(),g.children().stream()
                    .map(c->rewrite(c,aTransform)).toList(),g.minItemCount(),g.maxItemCount(),g.minProperties(),g.maxProperties());
        if (aNode instanceof AIcDefsCanonicalElement e)
            return new AIcDefsCanonicalElement(e.name(),rewrite(e.structure(),aTransform),e.keyDefinitions(),
                    e.sourceBindings(),e.minItemCount(),e.maxItemCount(),e.description(),e.xmlWire(),
                    e.defaultKind(),e.defaultValue(),e.isEmptyAllowed(),e.elementKind(),e.isNullAllowed());
        if (aNode instanceof AIcDefsCanonicalCollectionNode l)
            return new AIcDefsCanonicalCollectionNode(l.name(),rewrite(l.item(),aTransform),l.minItemCount(),l.maxItemCount(),
                    l.keyDefinitions(),l.xmlWire(),l.uniqueItems());
        if (aNode instanceof AIcDefsCanonicalMap m)
            return new AIcDefsCanonicalMap(m.name(),m.mapKind(),rewrite(m.keyType(),aTransform),
                    rewrite(m.valueType(),aTransform),m.sourceBindings());
        return aNode;
    }
    private record LocalKey(String resource,String identity) {}
    /** Scope local QNames and fingerprint every input declaration before the merger sees it. */
    public static List<AIcDefsCanonicalType> prepareDeclarations(List<AIcDefsCanonicalType> aRoots,
            List<AIcdDefsCodegenSourceDocument> aDocuments, IdentityKind aPolicy) {
        Map<String,AIcdDefsCodegenSourceDocument> locDocs = new HashMap<>();
        Map<String,String> locBases = new HashMap<>();
        for (var d:aDocuments) {locDocs.put(d.resource(),d);locBases.put(d.resource(),identity(d,aPolicy));}
        Map<String,List<AIcDefsCanonicalType>> locRaw = new LinkedHashMap<>();
        for (var t:aRoots) locRaw.computeIfAbsent(t.identity(),ignored->new ArrayList<>()).add(t);
        Map<LocalKey,String> locLocal = new HashMap<>();
        for (var entry:locRaw.entrySet()) {
            String raw=entry.getKey();
            if (entry.getValue().stream().map(t->locBases.get(source(t))).distinct().count()<2) continue;
            for (var t:entry.getValue()) {
                String resource=source(t);
                if (locDocs.get(resource).kind()==AIngSourceInputKind_1.XMLDEFS && !raw.startsWith("{"))
                    locLocal.put(new LocalKey(resource,raw),"local:"+hash(json(List.of(locBases.get(resource),raw)))+":"+raw);
            }
        }
        for (var t:aRoots) {
            String resource=source(t);
            String target=locLocal.get(new LocalKey(resource,t.identity()));
            if (target!=null) for (var bindings:t.sourceBindings().values()) for (var b:bindings)
                for (String alias:b.referenceIdentities()) locLocal.put(new LocalKey(resource,alias),target);
        }
        var locPrepared = new ArrayList<AIcDefsCanonicalType>();
        for (var root:aRoots) {
            String rootResource=source(root);
            locPrepared.add((AIcDefsCanonicalType)rewrite(root,t->{
                String resource=source(t).isEmpty()?rootResource:source(t);
                String target=locLocal.getOrDefault(new LocalKey(resource,t.identity()),t.identity());
                if (t.resolutionState()==AIngResolutionState_1.REFERENCE)
                    return copy(t,target,t.name(),List.of(),null,t.resolutionState(),"");
                return copy(t,concreteIdentity(target,t.schemaVersion()),t.name(),t.inheritedFromTypes().stream()
                        .map(parent->locLocal.getOrDefault(new LocalKey(resource,parent),parent)).toList(),
                        t.structure(),t.resolutionState(),t.targetIdentity());
            }));
        }
        Map<String,String> locFolders = new HashMap<>();
        for (var d:aDocuments) locFolders.put(d.resource(),folder(d));
        Map<List<String>,Description> locSeen = new HashMap<>();
        for (var t:locPrepared) {
            if (locDocs.get(source(t)).effectiveSchemaIdentity() != null) continue;
            var d=describe(List.of(t),locBases,locFolders).get(t.identity());
            var previous=locSeen.putIfAbsent(List.of(t.identity(),locDocs.get(source(t)).kind().name()),d);
            if (previous!=null && (!previous.structuralHash().equals(d.structuralHash()) ||
                    !previous.structuralKey().equals(d.structuralKey())))
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00355__CONFLICTING_CANONICAL_DEFINITIONS_AT_DIFFERENT_STRUCTURES_FOR_THE_SAME, String.valueOf(t.identity())));
        }
        return List.copyOf(locPrepared);
    }
    public record CanonicalPlan(List<AIcDefsCanonicalType> types,
            Map<String,Description> descriptions, Map<String,Assignment> assignments) {}
    /** Allocate semantic names on the canonical graph before reference linking. */
    public static CanonicalPlan planCanonicalNames(List<AIcDefsCanonicalType> aRoots,
            List<AIcdDefsCodegenSourceDocument> aDocuments, IdentityKind aPolicy,
            ConflictKind aStrategy, DisambiguationKind aMode) {
        return planCanonicalNames(aRoots,aDocuments,aPolicy,aStrategy,aMode,Map.of());
    }

    public static CanonicalPlan planCanonicalNames(List<AIcDefsCanonicalType> aRoots,
            List<AIcdDefsCodegenSourceDocument> aDocuments, IdentityKind aPolicy,
            ConflictKind aStrategy, DisambiguationKind aMode,
            Map<String,AIcDefsCodegenCanonicalIdentityIndex.TypeKey> aKeys) {
        var locDescriptions=new LinkedHashMap<>(describe(aRoots,aDocuments,aPolicy));
        aKeys.forEach((alias,key) -> {
            var old = locDescriptions.get(alias);
            if (old == null) return;
            var schema = key.schemaIdentity();
            var path = new ArrayList<String>();
            path.add(json(Arrays.asList(schema.schemaPathPrefix(),schema.schemaPathComponents(),
                    schema.schemaName(),schema.schemaVersion())));
            path.addAll(key.typePathComponents());
            path.add(key.typeName());
            var components = List.copyOf(path);
            locDescriptions.put(alias,new Description(components,old.folderPath(),hash(json(components)),
                    old.structuralHash(),old.structuralKey(),old.synthetic(),old.choiceMember(),key));
        });
        Map<String,AIcdDefsCodegenSourceDocument> locDocs=new HashMap<>();
        for(var d:aDocuments)locDocs.put(d.resource(),d);
        var locCandidates=new ArrayList<Candidate>();
        Set<String> locSeen=new HashSet<>();
        for (var root:aRoots) rewrite(root,t->{
            if (t.resolutionState()==AIngResolutionState_1.REFERENCE || !t.targetIdentity().isEmpty()
                    || !locSeen.add(t.identity())) return t;
            var d=locDescriptions.get(t.identity());
            boolean emits=!(t.structure() instanceof AIcDefsCanonicalCollectionNode)
                    && (!(t.structure() instanceof AIcDefsCanonicalResolutionTerminalTypeNode)||d.choiceMember());
            String name=t.name().toLowerCase(Locale.ROOT);
            locCandidates.add(new Candidate(0,locDocs.get(source(t)).kind().name(),t.identity(),t.name(),
                    List.of(name,t.schemaVersion()),d,emits,suffix->List.of(name+suffix.toLowerCase(Locale.ROOT),t.schemaVersion())));
            return t;
        });
        Map<String,Assignment> locAssignments=new LinkedHashMap<>();
        allocate(locCandidates,aStrategy,aMode).forEach((k,v)->locAssignments.put(k.identity(),v));
        var locTypes=aRoots.stream().map(root->(AIcDefsCanonicalType)rewrite(root,t->{
            var a=locAssignments.get(t.identity());
            if(a==null||a.postfix().isEmpty()||t.resolutionState()==AIngResolutionState_1.REFERENCE
                    ||!t.targetIdentity().isEmpty())return t;
            return copy(t,t.identity(),t.name()+a.postfix(),t.inheritedFromTypes(),t.structure(),
                    t.resolutionState(),t.targetIdentity());
        })).toList();
        return new CanonicalPlan(locTypes,locDescriptions,Map.copyOf(locAssignments));
    }
    private static String key(List<String> aValues) { return json(aValues); }
    private static String path(Candidate aCandidate) { return key(aCandidate.structure().semanticPath()); }
    public static Map<CandidateKey,Assignment> allocate(List<Candidate> aCandidates,
            ConflictKind aStrategy,DisambiguationKind aMode) {
        var locResult=new LinkedHashMap<CandidateKey,Assignment>();
        var locBuckets=new TreeMap<String,List<Candidate>>();
        for (var locCandidate:aCandidates) {
            locResult.put(new CandidateKey(locCandidate.batch(),locCandidate.identity()),Assignment.UNCHANGED);
            if(locCandidate.emits())locBuckets.computeIfAbsent(key(locCandidate.outputKey()),x->new ArrayList<>()).add(locCandidate);
        }
        var locOccupied=new HashSet<>(locBuckets.keySet());
        var locOccupiedSubpackages=new HashSet<String>();
        var locOrder=Comparator.comparing(Candidate::dialect).thenComparing(AIcDefsCodegenSemanticIdentity::path)
                .thenComparing(Candidate::identity);
        for (var locBucket:locBuckets.values()) {
            locBucket.sort(locOrder);
            var locGroups=new ArrayList<List<Candidate>>();
            for (var c:locBucket) {
                var locMatches=new ArrayList<List<Candidate>>();
                for (var g:locGroups) {
                    if(g.stream().anyMatch(p->{
                        var s=c.structure();var q=p.structure();
                        if (s.canonicalKey()!=null || q.canonicalKey()!=null) return Objects.equals(s.canonicalKey(),q.canonicalKey());
                        if (!identityVersion(c.identity()).equals(identityVersion(p.identity()))) return false;
                        return c.dialect().equals(p.dialect())
                                ? c.name().equals(p.name()) && (s.synthetic() && q.synthetic() || c.identity().startsWith("local:") && p.identity().startsWith("local:"))
                                    && !s.choiceMember() && !q.choiceMember()
                                    && s.structuralHash().equals(q.structuralHash()) && s.structuralKey().equals(q.structuralKey())
                                : s.semanticPath().equals(q.semanticPath());
                    }))locMatches.add(g);
                }
                if(locMatches.isEmpty())locGroups.add(new ArrayList<>(List.of(c)));
                else {
                    var g=locMatches.get(0);
                    for(var other:locMatches.subList(1,locMatches.size())) {g.addAll(other);locGroups.remove(other);}
                    g.add(c);
                }
            }
            var locKinds=new ArrayList<String>();
            for(var g:locGroups)locKinds.addAll(g.stream().map(Candidate::dialect).distinct().toList());
            if(locGroups.size()>1 && new HashSet<>(locKinds).size()==locKinds.size()
                    && locBucket.stream().allMatch(c->c.structure().canonicalKey()==null)
                    && locBucket.stream().map(c->c.structure().semanticPath().get(0)).distinct().count()==1) {
                locGroups.clear();locGroups.add(new ArrayList<>(locBucket));
            }
            for(var g:locGroups)for(var k:g.stream().map(Candidate::dialect).distinct().toList()){
                var same=g.stream().filter(c->c.dialect().equals(k)).toList();
                if(same.size()>1 && (!same.stream().allMatch(c->(c.structure().synthetic()||c.identity().startsWith("local:"))&&!c.structure().choiceMember())
                        ||same.stream().map(c->c.structure().structuralKey()).distinct().count()!=1))
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00358__INCOMPATIBLE_CANONICAL_IDENTITIES_IN_SEMANTIC_NAME_GROUP, String.valueOf(same)));
            }
            locGroups.sort(Comparator.<List<Candidate>,Boolean>comparing(g->g.stream().allMatch(c->c.structure().synthetic()))
                    .thenComparing(g->g.stream().map(AIcDefsCodegenSemanticIdentity::path).min(String::compareTo).orElse("")));
            if(locGroups.size()>1&&aStrategy==ConflictKind.FAIL)
                throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00677__OUTPUT_PATH_COLLISION, String.valueOf(locBucket.stream().map(Candidate::identity).toList())));
            for(int i=0;i<locGroups.size();i++){
                var g=locGroups.get(i);
                boolean named=g.stream().anyMatch(c->!c.structure().synthetic());
                var primary=g.stream().min(locOrder).orElseThrow();
                String suffix="",sub="";
                boolean add=aStrategy!=ConflictKind.FAIL && (i>0||!named && aMode==DisambiguationKind.ALWAYS
                        ||aStrategy.name().contains("HASH")&&locGroups.size()>1);
                if(add){
                    if(aStrategy==ConflictKind.SEMANTIC_NAME_SIMPLE_NUMBER_POSTFIX){
                        int number=i+1;
                        while(conflicts(g,Integer.toString(number),locOccupied))number++;
                        suffix=Integer.toString(number);
                    }else{
                        String digest=aStrategy.name().contains("STRUCTURAL_HASH")?primary.structure().structuralHash():primary.structure().identityHash();
                        if(aStrategy.name().endsWith("SUBPACKAGE")&&g.stream().noneMatch(c->c.structure().choiceMember())){
                            String locKey=key(primary.outputKey());
                            for(int len=12;len<=64;len+=4){
                                sub="h"+digest.substring(0,len);
                                if(!locOccupiedSubpackages.contains(locKey+":"+sub))break;
                            }
                            if(locOccupiedSubpackages.contains(locKey+":"+sub))sub+=primary.structure().identityHash().substring(0,12);
                            if(!locOccupiedSubpackages.add(locKey+":"+sub))throw AIsCatalogDiagnostics.fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00040__UNRESOLVABLE_SEMANTIC_SUBPACKAGE_COLLISION, new String[]{String.valueOf(primary.identity())});
                        }
                        else {
                            for(int len=12;len<=64;len+=4){
                                suffix="H"+digest.substring(0,len);
                                if(!conflicts(g,suffix,locOccupied))break;
                            }
                            if(conflicts(g,suffix,locOccupied))suffix+=primary.structure().identityHash().substring(0,12);
                            if(conflicts(g,suffix,locOccupied))throw AIsCatalogDiagnostics.fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00041__UNRESOLVABLE_SEMANTIC_HASH_COLLISION, new String[]{String.valueOf(primary.identity())});
                        }
                    }
                    if(!suffix.isEmpty())for(var c:g)locOccupied.add(key(c.postfixKey().apply(suffix)));
                }
                for(String dialect:g.stream().map(Candidate::dialect).distinct().toList()){
                    var members=g.stream().filter(c->c.dialect().equals(dialect))
                            .sorted(Comparator.comparing(AIcDefsCodegenSemanticIdentity::path).thenComparing(Candidate::identity)).toList();
                    var p=members.get(0);
                    for(var c:members)locResult.put(new CandidateKey(c.batch(),c.identity()),
                            new Assignment(suffix,sub,c.batch()==p.batch()&&!c.identity().equals(p.identity())?p.identity():""));
                }
            }
        }
        return Map.copyOf(locResult);
    }
    private static boolean conflicts(List<Candidate> aGroup,String aSuffix,Set<String> aOccupied){
        return aGroup.stream().anyMatch(c->aOccupied.contains(key(c.postfixKey().apply(aSuffix))));
    }
}
