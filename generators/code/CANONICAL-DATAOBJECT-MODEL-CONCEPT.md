# Shared Canonical DataObject Model

**Status:** Deferred architectural concept — not approved for implementation  
**Date:** 2026-12-14  
**Scope:** Algites / `pub.tool.General`, Defs Codegen, SDO Codegen, bootstrap

## 1. Executive summary

The existing Defs Codegen canonical model is a promising basis for a shared, technology-independent DataObject model. Rather than introduce a second contract metadata graph solely to isolate Python SDO generation, a future architecture could reuse and extend the existing model, accepting both schema definitions and read-only (R/O) contracts as inputs.

This proposal is deliberately deferred. Full separation of Python product and generator type environments alone does not currently justify the migration cost. The immediate stabilization work should retain the existing generators, use explicit dependency paths and fresh Python processes, investigate CPDiscovery isolation, and verify self-hosting. This is not a claim that those measures already provide complete isolation.

## 2. Current architecture and motivation

```mermaid
flowchart TD
    J[JSONDEFS] --> F[Defs frontends]
    Y[YAMLDEFS] --> F
    X[XMLDEFS / XSD] --> F
    F --> C[Existing canonical model]
    C --> E[Defs emitters]
    E --> R[Generated Java / Python R/O contracts]
    H[Handwritten R/O contracts] --> I[SDO introspection]
    R --> I
    I --> S[SDO generation]
    S --> O[Mutable contracts, implementations, proxies]
```

Defs Codegen already derives the structural and semantic information needed to emit R/O contracts. SDO Codegen subsequently inspects those contracts to recover much of the same information. Python introspection currently relies on live classes, imports and runtime metadata; separate versions of a package cannot generally be imported under the same module name in one interpreter without special machinery. Java can use separate class loaders, subject to class identity and JVM compatibility constraints.

The original isolation proposal was to introduce a separate ContractMetadataGraph. That would risk duplicating the existing canonical model. The alternative below treats process isolation as one potential application of a shared model, rather than its sole purpose.

## 3. Target architecture

```mermaid
flowchart TD
    J[JSONDEFS] --> SF[Schema frontends]
    Y[YAMLDEFS] --> SF
    X[XMLDEFS / XSD] --> SF
    P[Python R/O contracts] --> PF[Python contract frontend]
    V[Java R/O contracts] --> JF[Java contract frontend - future]
    SF --> C[Shared Canonical DataObject Model]
    PF --> C
    JF --> C
    C --> D[Defs emitters]
    C --> S[SDO emitters]
    D --> R[Java / Python R/O contracts]
    S --> O[Mutable contracts, implementations, proxies]
```

The common model represents DataObject semantics, not an unrestricted metamodel of every programming language. Preserve existing schema frontends and emitters wherever possible. A Java contract frontend and direct schema-to-SDO generation are optional future capabilities, not prerequisites for Python migration.

### 3.1 Model boundaries

```mermaid
flowchart TB
    subgraph C[Shared Canonical DataObject Model]
      M[Common semantic core: types, fields, collections, inheritance, constraints, identity, CHOICE]
      B[Optional schema provenance and source bindings]
      T[Optional technology-specific contract bindings and SDO metadata]
      M --- B
      M --- T
    end
    SF[Schema frontend] --> C
    CF[Contract frontend] --> C
    C --> DE[Defs emitter]
    C --> SE[SDO emitter]
```

Different frontends need not populate identical information. Define explicit completeness requirements for each consumer. Missing required semantic information must produce a diagnostic rather than silently default to a different behavior. Distinguish source provenance from effective wire-format bindings: the latter may be essential to SDO behavior and must not be discarded merely because they currently reside in SourceBindings.

## 4. Information preservation and reconstruction

Full reconstruction of the original schema-derived model from an R/O contract is not the objective. The objective is preservation of effective DataObject semantics required by SDO. The following inventory summarizes the preliminary discussion; it is not an exhaustive, independently verified source audit.

| Information | Expected reconstruction | Proposed treatment |
|---|---|---|
| SourceBinding.source_resource, source_pointer | Not generally possible | Optional provenance; do not add annotations solely to preserve it |
| representation_kind, reference_identities | Partial | Preserve effective format semantics and resolved references where needed |
| Type.origin, path_segments, resolution_state | Not reliably recoverable | Optional provenance; derive fresh resolution state |
| Original schema syntax, grouping and alias chains | Often lost | Normalize equivalent structures; preserve effective restrictions |
| SEQUENCE versus ALL | May collapse in emitted contracts | Verify XML ordering and runtime implications before normalization |
| TYPE, ELEMENTLIST, ELEMENT, LIST, MAP, SCALAR, ENUM | Often transformed into nominal types/getters/collections | Recover effective structure; do not assume original syntax |
| REFERENCED versus EMBEDDED | Partly represented by format bindings | Preserve effective embedding separately per format |
| Enum wire values and scalar base | Usually represented by enum contract | Preserve semantic identity and values where needed |
| Enum display_name, description; source documentation | May be absent from runtime reflection | Optional unless required by a consumer |
| Field names, presence, nullability, order | Generally represented by getters and metadata | Verify exact round-trip, including absent versus explicit null |
| Collection kind, uniqueness, keys, bounds | Generally represented by collection interfaces and annotations | Verify key semantics, ordering and constraints |
| Scalar and object constraints | Existing metadata infrastructure | Verify all supported contexts and effective inherited restrictions |
| Schema identity, version, format bindings | Existing annotations/decorators | Preserve logical ID + version and format-specific projection |
| Defaults and factory configuration | Effective metadata may be available | Preserve values and factory references without executing factories |
| CHOICE and variant terminal kinds | Represented structurally or by runtime interfaces | Verify exact branches, nullability and variant semantics |

### 4.1 Focused audit items

Before migration, examine `canonical-model_1.jsondef.schema.json`, both Defs emitters, both SDO implementations and runtime metadata APIs. In particular verify `Element.is_empty_allowed`, `KeyDefinition.selector`, `KeyDefinition.required`, `MapKind`, ElementList cardinality, schema version, terminal format, default lexical versus effective values, variant terminal kinds and merged format bindings. These names are working references from the earlier discussion and must be checked against the implementation baseline at migration time.

Distinguish unsupported inputs rejected by an emitter from information silently lost during successful generation. Validation-only schema constructs must not be represented as runtime-enforced constraints unless they actually are enforced.

### 4.2 Information originating in handwritten contracts

The reverse direction may require additions to the model: explicit setter inheritance policy, actual getter and class names, package/module identity, declaring owner, effective inherited getter hierarchy, covariant returns, generic substitutions, auxiliary contracts, custom SDO metadata, default factory configuration and external technology-specific type references. Audit which are truly needed; derive information where possible rather than store redundant fields.

Technology bindings should retain actual names for handwritten contracts, while schema-derived names remain governed by the selected naming profile. Do not hardcode Algites prefixes as universal rules.

## 5. Design alternatives

| Alternative | Description | Assessment |
|---|---|---|
| 1. Additional R/O annotations | Preserve missing semantics in emitted contracts | Use selectively only for demonstrated semantic gaps; avoid provenance annotations |
| 2. Reduced reconstruction | Recover only SDO-relevant semantics | Preferred for information irrelevant to SDO; define explicit completeness rules |
| 3. Model as contract locator | Use canonical identities/naming projections to locate generated classes, then inspect them as today | Useful transitional approach; retains redundant work and does not by itself isolate Python |
| 4. Shared model with optional bindings | One semantic core plus source and contract bindings | Preferred long-term direction if justified by additional use cases |
| 5. Separate minimal IPC DTO | Transfer only the introspection facts needed by the existing Python generator | Possible narrower fallback if shared-model migration proves too costly; avoid unnecessary duplication |
| 6. Explicit shared Python environment | Fresh process, precise dependency closure, conflict detection and discovery scoping | Preferred immediate stabilization direction; not full isolation of conflicting API versions |

Alternative 3 must also discover explicitly supplied handwritten contracts; a schema-derived class list alone cannot cover them. It can be implemented without committing to direct model-to-SDO generation. Never infer class names by hardcoded prefixes or indiscriminately scan unrelated checkouts.

## 6. Optional isolated Python contract frontend

```mermaid
sequenceDiagram
    participant G as Generator process
    participant I as Product contract inspector
    G->>I: Start process with CLI arguments
    Note over I: Load explicit product dependencies and contracts
    Note over I: Extract and normalize complete metadata graph
    I-->>G: Versioned JSON document on stdout
    Note over I: Diagnostics on stderr; exit
    Note over G: Deserialize and validate using Algites runtime
    Note over G: Generate SDO from model
```

Use a one-shot batch process, not RPC, HTTP or a persistent server. Pass input locations, explicit dependency paths, optional contract selection and protocol version as CLI arguments following existing conventions. No stdin request is necessary. For unusually large argument sets an explicitly defined argument file could be considered later.

The inspector must not depend on generator-side DataObject or serialization libraries. It extracts product metadata into JSON-compatible dictionaries, lists and scalar values. A generic normalizer can handle known enums, class references, generic types, nested collections and metadata records. Extraction still understands the semantic wire contract; generic JSON serialization alone cannot infer that contract. Reject unsupported values explicitly, avoid arbitrary `str()` fallback and non-finite JSON numbers. Preserve exact numeric values where required by the schema.

Use standard Python JSON encoding on the producer side and the existing Algites typed deserializer and validation on the consumer side. Protect stdout from product import-time output (including native writes where relevant), route diagnostics separately, check exit status and reject incomplete or incompatible responses. Define protocol version compatibility, deterministic output, explicit type references and meaningful diagnostics. Do not transfer live classes, pickle objects or instantiate arbitrary product factories.

Represent recursive types through stable graph references rather than cyclic JSON objects. Distinguish logical schema identity from technology-specific symbol identity and validate reference resolution. Use existing indexable collections where appropriate on the typed consumer side.

### 6.1 Isolation requirements

- Separate interpreter processes, module caches, metadata registries and runtime dependency closures.
- Product process sees only selected input contracts, declared product dependencies, standard library and the minimal inspector code. Generator process sees only generator dependencies and the serialized graph.
- Explicitly control inherited environment, current directory, user and system site-packages, and import hooks. Python `-I` alone does not exclude system site-packages; evaluate `-S` or a controlled environment and test the actual import paths.
- Resolve dependencies from artifact declarations and session/build outputs, not broad source checkout scans. Handle wheels, generated contracts, ABI seeds and self-hosting explicitly.
- Do not activate product CPDiscovery providers in the generator. Audit whether introspection itself triggers product-side discovery and define appropriate behavior.
- Process separation is dependency isolation, not a security sandbox for untrusted Python code.

## 7. Optional direct generation and Java applications

```mermaid
flowchart LR
    S[Schema definitions] --> F[Defs frontend]
    F --> C[Canonical model]
    C --> R[Defs emitter: R/O contracts]
    C --> E[SDO emitter]
    H[Handwritten contracts] --> I[Contract frontend]
    I --> C
    E --> O[SDO outputs]
```

A future build could pass a serialized canonical model directly from Defs Codegen to SDO Codegen, avoiding repeated introspection and potentially temporary Java compilation. This requires consistent naming projections, external contract resolution, mixed handwritten/generated inputs, stale-model detection, dependency fingerprints and an explicit merge/conflict policy. A canonical-input CLI option is a possible extension, not an agreed interface.

A future Java inspector could run under the product JDK and return the same model to a generator running under a different JDK (for example product JDK 25 and generator JDK 21). Bytecode inspection or compiler APIs are alternative frontend techniques. This does not automatically solve incompatible language features or DataObject API semantics. Retain the current Java class-loader isolation approach until a separate benefit justifies migration and its regression tests pass.

## 8. Artifact ownership and self-hosting

Candidate layout (not a final artifact decision):

```text
pub.tool.General/generators/code/
  common/
  dataobjectmodel/
    model/
    frontend/       # only if dependency boundaries justify it
  defscodegen/
  sdocodegen/
  profile/
```

Prefer `dataobjectmodel` over `contractmetadata`: the shared concept is a canonical DataObject model, not just reflection metadata. Keep existing generated type names and packages where feasible to reduce migration risk. Generated Java/Python types must remain in the artifact owning their defining schemas, in the corresponding `.gen` and, where needed, `.gen.boot` source directories. Preserve configurable naming profiles.

Move the model mechanically before semantic changes. Update artifact declarations, imports, publication coordinates, bootstrap dependency graph, seed manifests and consumers. Avoid introducing a model dependency on its own generators. The inspector must not require generated model classes in the product process. The consumer's typed deserialization still requires a viable bootstrap seed/runtime; this must be verified, not assumed. Preserve transactional promotion of verified seeds and the common bootstrap architecture, with only necessary repository specializations.

## 9. Verification strategy

```mermaid
flowchart TD
    S[Schema fixture] --> A[Canonical model A]
    A --> R[Defs emitter: R/O contract]
    R --> L[Compile or import contract]
    L --> B[Contract frontend: canonical model B]
    A --> P[SDO semantic projection A]
    B --> Q[SDO semantic projection B]
    P --> EQ[Assert semantic equivalence]
    Q --> EQ
    B --> G[SDO generation]
    G --> T[Compile/import and functional runtime tests]
    EQ --> T
```

Define a semantic projection P_SDO such that P_SDO(A) equals P_SDO(B) for supported schema-derived contracts. It must not hide missing behavior by dropping required metadata. Compare normalized semantics rather than complete source provenance or generated text. Supplement equivalence with independent expected behavior tests.

Use TestNG for Java and pytest for Python. Test all supported schema dialects and relevant frontend/emitter combinations, handwritten contracts, inheritance and overrides, generics, enum wire values, collection uniqueness/indexing/bounds, defaults, format bindings, nullability, CHOICE and variant types. Test recursive references, invalid graphs, protocol versions, malformed JSON, diagnostics and product import output. Include conflicting dependency versions, missing undeclared dependencies, product providers that must not be discovered by the generator, and actual generator providers that must remain available. Verify the real Gradle/bootstrap pipeline, not merely a helper. Avoid tests based on fixed counts of repository schemas or generated-source substring searches.

Run a clean General self-hosting bootstrap, verify seed completeness and rollback, then run the wider repository session with normal TestNG/pytest lifecycle. Compare generated API and runtime behavior with the baseline. Do not promote seeds after a failed verification.

## 10. Incremental implementation plan

| Stage | Work | Exit criterion |
|---|---|---|
| A | Audit existing canonical schema and both generators | Field-by-field coverage and actual SDO requirements documented |
| B | Define semantic projection and completeness rules | Explicit loss/normalization policy; representative equivalence fixtures |
| C | Extract existing model into shared artifact | Existing Defs behavior and bootstrap preserved |
| D | Add only demonstrated missing semantics/bindings | Handwritten and generated contract cases represented |
| E | Implement Python contract frontend and generic normalization | Product metadata extracted without generator runtime |
| F | Add versioned JSON transport and typed consumer | Protocol and isolation tests pass |
| G | Adapt Python SDO generation incrementally | Existing and new paths functionally equivalent before old path removal |
| H | Resolve precise dependency closures and bootstrap integration | No implicit unrelated checkout dependencies; conflict cases tested |
| I | Full regression and self-hosting verification | Clean build, functional tests, verified seed promotion |
| J (optional) | Direct canonical input and/or Java contract frontend | Separate demonstrated benefit and compatibility tests |

Each stage should be independently reviewable and reversible. Do not rewrite functioning Java generation or schema frontends merely to achieve symmetry. Consolidate implemented documentation into the appropriate English artifact README files; retain this concept while deferred.

## 11. Decision to defer and conditions for revisiting

Immediate stabilization should focus on explicit Python generator/product dependency paths, fresh processes, CPDiscovery scoping, conflict diagnostics and self-hosting verification. These measures may suffice for current supported configurations; they cannot guarantee simultaneous incompatible API versions within one interpreter. Full isolation remains an optional future goal.

Revisit this proposal when there is a concrete additional benefit: direct schema-to-SDO generation, measurable build-time savings, shared semantic analysis for another generator, cross-technology contract inspection, incompatible product/runtime versions, or a requirement for independently reproducible metadata snapshots. Evaluate the benefit against migration and ongoing maintenance costs before approval.

## 12. Open decisions and evidence limits

- Exact shared artifact boundaries, package names, protocol schema and CLI names remain undecided.
- The complete loss inventory and sufficiency of the current canonical model have not been proven by round-trip tests.
- CPDiscovery scoping and precise Python dependency resolution still require implementation-level verification.
- Self-hosting compatibility, direct generation performance and Java cross-JDK support are hypotheses to validate.
- This document consolidates the architecture discussion; it does not report a new source audit, implementation, build or test run.

