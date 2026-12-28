# Defs Codegen — Reference Manual (1.1-SNAPSHOT)

> **Scope.** This reference specifies the Java/Python Defs Codegen contract and
> known implementation boundaries. It does not equate a planned feature or
> coverage by a former backend with support in the current canonical backend.
> Source schemas, annotations, public CLIs and active code define the API.

## Contents

1. [Purpose and artifact boundaries](#purpose-artifact-boundaries-and-implementation-coverage)
2. [Canonical definition model](#canonical-definition-model)
3. [CLI and naming conventions](#cli-and-naming-conventions)
4. [Source formats and generated contracts](#source-formats-and-read-only-contracts)
5. [Collections, identity and XML choices](#collections-identity-constraints-choice-and-xml)
6. [Schema dialects and vocabularies](#schema-dialects-and-vocabulary)
7. [Java/Python parity and testing](#javapython-parity-and-tests)
8. [Bootstrap, publication and diagnostics](#constraints-and-publication)

## Purpose, artifact boundaries and implementation coverage

Defs Codegen transforms **XMLDEFS, JSONDEFS and YAMLDEFS** into annotated,
**read-only** Java/Python DataObject interfaces (`AIig*`) and enum values
(`AIng*`). It does not create writable implementations. The independent
**SDO Codegen** consumes those interfaces or equivalent annotated handwritten
contracts to produce writable `AIigd*` interfaces and `AIcgd*` classes.
SDO Codegen does not read source schemas or the Defs canonical model.

**Implementation boundaries (not interchangeable):**

| Component | Contract and purpose | Verification boundary |
| --- | --- | --- |
| Archived `defs.old` | Former Java/Python implementation and legacy XSD behavior | Not an active Defs backend or a supported runtime fallback |
| Canonical Python backend | Seven-kind model, parsing, merging, linking, normalization and emitters | Targeted XML/JSON/YAML-to-Defs/SDO tests; not a complete schema coverage claim |
| Canonical Java backend | Native frontend, merger/linker and read-only contract emitter | Requires an end-to-end build with current generated dependencies |
| Universal bootstrap | `devops/bootstrap` invokes the public native Defs and SDO CLIs | Full Modustro/Gradle validation is a separate integration requirement |

A possible alternative dependency layout is `model.schema → model.do → model.sdo`,
with product API dependencies from `intf` to `model.do` and `impl` to
`model.sdo`. This structure is **not** the currently published layout and
requires a corresponding standard builder source-generation phase.

## Canonical definition model

Schemas are the authoritative source of the canonical model. Its seven
structural kinds are `TYPE`, `ELEMENTLIST`, `ELEMENT`, `COLLECTION`, `MAP`,
`SCALAR` and `ENUM`. `REFERENCE` and `UNDEFINED` denote intermediate states,
not public field types. `sourceBindings` must preserve source format,
identity and pointer provenance for every representation. Unknown structural
semantics must not be silently collapsed to a supported variant kind.

**Public getter type safety.** Java and Python emitters must not substitute
`Object` or `Any` for an unresolved getter type, including elements of
`List`, `Map` or `AIiMultiMappedList`. Internal parser values may temporarily
use `ResolutionTerminalTypeNodeKind.UNKNOWN`, but public emission must diagnose the exact field and
require a concrete type. Merging inconsistent XML/JSON/YAML signatures must
report the conflicting getter identity and types; it must not silently drop
a getter. Dynamic internal parser or cache state is outside this restriction.

**Consistent naming-schema structure.** XSD
`VariableConventions/VariableConvention` and the corresponding
JSONDEFS/YAMLDEFS definitions are lists of objects with a required `name`.
The same structure applies to `VersionConvention`, `NameFragment`,
`NameComposition`, `NameConvention` and `Rule` (key `kind`). YAML catalogs
use explicit ordered lists; Java/Python readers build keyed indexes in
memory. An untyped getter or omitted shared getter is not a valid
substitute for structural agreement between dialects.

**Java collection covariance.** Both native Defs backends emit
`java.util.List<? extends T>` and `AIiMultiMappedList<? extends T>` for
read-only getters, regardless of source format, direct/shared projection,
or nesting. Nested lists apply covariance at every level. Only a named
collection interface's `extends` clause uses a direct type argument:
Java cannot declare a wildcard as a direct superinterface type argument.
This rule does not change setter parameter signatures. Untyped
`additionalProperties: true` must never create a public
`Map<String,Object>` getter.

**Open base schemas.** For JSONDEFS/YAMLDEFS base definitions used by
`allOf` specialization, omit the root `additionalProperties` member when
no typed dynamic map is intended. In JSON Schema, unknown properties remain
permitted by default, but this does not create a typed field. Explicit
`additionalProperties: true` or `{}` produces a source-located warning
explaining potential value loss and showing how to supply a typed value
schema; it does not create a getter with `Object`/`Any`. By contrast,
`additionalProperties: false` changes validation and may prevent extension.
Preserving unknown members requires an explicit typed declaration.


Generated canonical read-only declarations belong in
`intf/src/product/{java,python}.gen`; internal Python canonical SDO output
belongs in `impl/src/product/python.gen`. These are generator-owned source
trees. `AIig*` is read-only; `AIigd*` in `model.impl.intf` is a separate
writable interface inheriting the read-only contract; `AIcgd*` is the
concrete implementation. Defs does not perform a second writable generation
pass. `model.impl.intf` is selected by the existing
`--sdointf-subpackage` bootstrap setting, not encoded in canonical identity.
Changing it requires coordinated Java/Python resolver, generator and test
updates, never hand relocation of generated files. The Python SDO input
scanner excludes previously generated mutable SDO contracts even under
custom naming profiles; Java checks `AIiSmartDataObject` inheritance, including its typed subinterface.

In `eu.algites.tool.codegen.defs.impl.standard.model`, hand-maintained
canonical-model adapter types carry the `AIcDefsCanonical*` prefix and
implement `AIiDefsCanonicalStructure`. Python resolves the generated model
rather than importing an independent `canonical_model.py` replacement.
Any remaining transitional Java canonical adapters must maintain the same
canonical contract. Git rename tooling belongs to the migration procedure,
not to schema or emitted-API semantics.

**Example source-mode validation and fixture verification:**

```sh
MODUSTRO_BOOTSTRAP_DEPENDENCY_MODE=source bash devops/bootstrap/bootstrap.sh \
  --root generators/code/defscodegen/intf --prepare-only
python generators/code/defscodegen/impl/src/develop/python/regenerate_sdo_canonical_fixtures.py --production --check
```

`generate-canonical-contracts.py` uses the public Defs CLI.
`generators/code/bootstrap-selfhosted.sh` and the compatibility command
`generators/code/regenerate_sources.py generate` delegate to the universal
bootstrap; they must not execute the archived `defs.old` implementation.
Compiler-only `*.gen.boot` snapshots are refreshed in coordination with the
independent SDO generator.

Source schema declarations and generated read-only interfaces must remain
separate from the internal canonical SDO instance graph. Defs generation
never creates writable public classes or invokes SDO Codegen internally.

### Public DataObject API

The supported canonical definitions and frontend/backend/service contracts use the `eu.algites.tool.codegen.defs` package namespace. The archived `.old` package is not part of the public canonical API.

Canonical-definition descriptions and property documentation are first-class normalized data and are preserved for generation backends. Definition version is carried independently from logical-name tokens.


#### Enum-value documentation

The canonical enum model preserves each wire value together with its optional human-readable description. JSON/YAML definitions may provide per-value descriptions through `oneOf` branches containing `const` plus `description`; XSD definitions use `xs:enumeration/xs:annotation/xs:documentation`. Java enum constants and Python enum class documentation are generated from the normalized per-value descriptions.

See [generated source conventions](DEFS-CODEGEN-REFERENCE.md) for per-object contracts, concrete implementations, package ownership, and clean-checkout CI generation.

For source-to-contract and contract-to-SDO behavior see
[Code Generators Reference Guide](../CODEGEN-REFERENCE.md).

#### Canonical interfaces and schema-generated contracts

The active `eu.algites.tool.codegen.defs` package contains the seven-kind
immutable canonical structure interfaces/records in Java and equivalent Python
value types. Schema-generated `AIig*` contract interfaces and sealed-choice
variants are written solely under `src/product/java.gen` and
`src/product/python.gen` by the Defs generator, **never by manual edits**.
The authoritative source is
`src/product/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json`;
corresponding XMLDEFS and YAMLDEFS representations are kept alongside it.

For production source-checkout regeneration, use the public Defs CLI via
`bash devops/bootstrap/bootstrap.sh --root generators/code/defscodegen/intf
--prepare-only` from `pub.tool.General`, with the sibling `pub.lib.General`
available. Use only the supported native Defs CLI to regenerate read-only contracts.
The `generate-canonical-contracts.py` helper imports the unsupported
`defs.old` backend; it is not a supported way to refresh committed
contracts and must not be used for parity or reproducibility checks.
Use the native Defs CLI `--check` instead.

**Bootstrap ABI seeds (not generated public API):**
older, generated temporary `.gen.boot` ABI seeds can still contain separate JSON
technology-specific shadow contracts. They must not be published or selected over
current unified `src/product/{java,python}.gen` DataObject contracts. The
new Defs emitter coalesces compatible declarations into one `AIig…` contract
per logical TYPE and attaches independent JSONDEFS, YAMLDEFS and XMLDEFS
metadata. The corresponding Java/Python external-contract indexers resolve
all three identities to that one interface; the legacy `old` implementation
remains separate and unchanged.

The disposable generation ownership manifest lives at
`build/run/canonical-contracts/generated-canonical-contracts.json`, not in a
source artifact. Each invocation stages its inputs and intermediate files in an
isolated `build/run/canonical-contracts/stage-*` directory, removed on exit.
The manifest is not committed or shipped: on a clean checkout `--check`
compares regenerated contract bytes directly against the generated sources.
Stale-file removal uses previous ownership state only when available; it must
never delete unrelated generated contracts based on name matching.
The source-generation manifest must select a distinct
`technology_enum_output_naming_conventions` entry for each target language;
using the DataObject interface convention for an enum is incorrect. The
canonical Python model loader resolves generated enum/contract/SDO classes by
their **canonical schema identity**, as recorded in generated source metadata,
not by reconstructing package, module or class names from Algites prefixes.
The emitted names therefore remain governed by the selected naming catalog.
The preceding model bootstrap still requires generating read-only canonical
contracts and their independent SDO implementation **before** the native Defs
CLI is imported; merely clearing the `*.gen` roots and importing the CLI cannot
initialize its own model. The ordering of that clean-bootstrap stage remains
an integration issue, not a reason to maintain a second handwritten model.
`defs.old` interfaces are excluded from the public canonical compiler contract.

## CLI and naming conventions

CLI options are qualified by target technology and semantic role. Layered
settings merge on the **full qualified key**. Independent Common and Defs
naming profiles are the normal configuration; any old mixed
`--generated-dataobject-method-naming-convention` option is a compatibility
alias for existing callers. For an Algites Java configuration:

```text
--naming-conventions-file:codegen_common=classpath:algites-java-common-codegen-conventions.yml
--naming-conventions-file:codegen_defs=classpath:algites-java-defs-codegen-conventions.yml
--common-codegen-naming-convention:java=algites-java-codegen-common_1
--defs-codegen-naming-convention:java=algites-java-defscodegen-standard_1
```

Python uses the analogous `:python` selectors and `algites-python-*`
profiles. Defs must not load the `codegen_sdo` profile. The
`CommonNamingConvention` referenced by a Defs profile must agree with the
separately selected Common profile.

### Qualified batch CLI, layered settings and catalogs

**Scope:** the public qualified parameters shared by canonical Defs CLI and bootstrap. Archived implementations do not define this contract.

The Java and Python native CLIs accept the same **kebab-case** batch options.
Both native CLIs always resolve layered settings: a packaged language-specific
`defscodegen-LANGUAGE-default.settings`, then one selected classpath profile overlay
`defscodegen-LANGUAGE.settings` (never a mixture of installed profile families),
then `--settings-file=PATH`, then explicit CLI arguments. Complete qualified setting keys are overlaid as a
stable ordered map. An empty assignment removes the inherited entry.

#### Semantic structure identity and name conflicts

Semantic structure identity is derived from the logical schema identity plus the
containment path of the declaration inside that schema (including collection roles
and the synthetic type role). It is independent of the target language, checkout
directory, repository name and artifact ID. Published logical schema identities
and original source provenance are preserved. Unqualified local XSD declarations
with the same raw identifier in distinct logical schema scopes receive distinct
internal canonical identities; references in each scope retain their intended target. The alternative folder identity uses the path under the actual
`src/product/{xml,json,yaml}defs` or `src/develop/{xml,json,yaml}defs` root and the
catalog-recognized version-independent source filename identifier.

Set `--semantic-structure-identity-path-resolution-kind` to one of:

| Value | Meaning |
| --- | --- |
| `SCHEMA_NAMESPACE_ID_OR_FAILURE` | Require a logical schema ID/namespace. |
| `SCHEMA_NAMESPACE_ID_OR_FOLDER_PATH` (default) | Use the schema ID if declared; otherwise the source-relative path. |
| `FOLDER_PATH` | Always use the source-relative path, ignoring the logical schema ID for naming identity. |

The selected semantic identity is authoritative during cross-format name allocation.
A matching source-relative path cannot override distinct selected schema identities.
With `FOLDER_PATH`, or when the fallback policy selects a path for a missing ID,
that path is already part of the selected semantic identity. Existing compatibility
grouping for different wire hierarchies is limited to the same selected schema
identity (including its version). Distinct groups follow the configured name
conflict policy.

JSONDEFS and YAMLDEFS use `x-algites-schema-id`; XMLDEFS uses its declared
SchemaIdentifier or target namespace. A published JSON Schema retrieval URL is
not a substitute for a missing logical ID.

The source-to-output processing order is significant: fingerprints are computed
before declarations with duplicate identifiers are compared or merged. Different
structures with the same **global** declared identity are still an error. Distinct
source-local declarations are not accidentally merged simply because their names
match.

```mermaid
flowchart TD
    A[Load all schemas] --> B[Derive semantic identities]
    B --> C[Compute structural hashes]
    C --> D{Duplicate identity?}
    D -->|Compatible| E[Merge canonical declarations]
    D -->|Incompatible global identity| X[Report conflict]
    D -->|Distinct local identities| E
    E --> F[Group equivalent same-name structures]
    F --> G[Resolve semantic-name conflicts]
    G --> H[Link and validate canonical model]
    H --> I[Generate Java and Python sources]
```

Within an output package, equal same-name synthetic or source-local declarations
with equivalent canonical structures share a single output symbol. The canonical
graph retains their source identities and a representative assignment associates
them with the common emitted symbol. References use the resolved symbol;
explicitly globally named declarations and distinct exclusive-choice alternatives
retain their nominal identity. Distinct structures with the same semantic name
are disambiguated before final linking: postfixes are part of canonical type
names and subpackages are recorded in the canonical naming plan. A final
output-path check accounts for language-specific naming profiles and multiple
generation batches without replacing early duplicate detection. Structural fingerprints include canonical field
types, cardinalities and constraints and exclude documentation and physical
source provenance. SHA-256 hashes are based on stable serialized data.

Set `--semantic-name-conflict-resolution-kind` to one of:

| Value | Meaning |
| --- | --- |
| `SEMANTIC_NAME_SIMPLE_NUMBER_POSTFIX` (default) | Keep the first deterministic name and append numbers to other conflicts. |
| `SEMANTIC_NAME_IDENTITY_HASH_PART_POSTFIX` | Append a hash of the semantic identity before the version. |
| `SEMANTIC_NAME_STRUCTURAL_HASH_PART_POSTFIX` | Append a hash of the canonical structure before the version. |
| `IDENTITY_HASH_SUBPACKAGE` | Retain the type name and append a hash-derived package segment. |
| `STRUCTURAL_HASH_SUBPACKAGE` | Retain the type name and append a structural-hash-derived package segment. |
| `FAIL` | Reject distinct conflicting declarations. |

Hash-based variants use twelve hexadecimal digits initially and extend the
prefix if necessary. Package segments begin with `h`. Sealed CHOICE families
must remain in the same Java package; for those types the subpackage strategies
use a hash postfix instead. Java and Python apply the same semantic allocation
rules through their independent native implementations.

`--synthetic-type-name-disambiguation-kind=ON_CONFLICT` (default) retains
unambiguous names; `ALWAYS` also disambiguates non-conflicting synthetic
declarations. For a newly introduced collision, ON_CONFLICT may change an
existing unqualified name. ALWAYS with an identity hash avoids that initial name
change for distinct existing identities. Number allocation is deterministic for
a fixed input set, but adding/removing declarations can change assigned numbers.
Structural hashes change when the type structure changes. Equivalent synthetic
groups use a deterministic representative; changing group membership can change
the representative identity. No persisted registry is needed.

Example:

```text
--semantic-structure-identity-path-resolution-kind=SCHEMA_NAMESPACE_ID_OR_FOLDER_PATH
--semantic-name-conflict-resolution-kind=SEMANTIC_NAME_IDENTITY_HASH_PART_POSTFIX
--synthetic-type-name-disambiguation-kind=ALWAYS
```

#### Input and output mapping

The current Defs CLI uses `--defs-input-artifacts:TECH`,
`--defs-input-paths:TECH`, `--defs-dependency-artifacts:TECH` and
`--defs-dependency-paths:TECH`, where `TECH` is `java` or `python`.
The input selectors determine generated contracts; dependency selectors
only resolve references. Repeated selectors merge semicolon-separated
entries. Local generation inputs are confined to the selected artifact's
`src/product/{xmldefs,jsondefs,yamldefs}` and
`src/develop/{xmldefs,jsondefs,yamldefs}` roots. An explicit artifact or
source-branch selector enumerates only these direct roots; a narrower selector
may select a package directory or a single schema within one root. The package
is the path relative to that root, including any repeated names such as
`eu.algites.tool.build.yamldefs`. A schema filename suffix must match the root's
kind. Other repository trees (including build output and documentation) are not
searched for generation inputs. An explicitly selected published JAR or wheel
is different: its resource roots have already been flattened by packaging, so
schema packages are relative to the extracted archive root. Dependency
selectors remain reference-only and do not add generation inputs.

For an executable example, see
[Canonical compiler and public CLI](#canonical-compiler-and-public-cli).

`--input-schema-naming-convention:KIND=ID` selects the explicitly supplied
schema naming profile. The output-interface and enum naming profiles are
selected separately for each target technology and semantic role; the
unqualified legacy `--schema-input-dir` input parameter is not supported.

`--naming-conventions-file:ENTRY_ID=LOCATION` adds one identifiable entry to the
combined catalog. `ENTRY_ID` is a stable configuration-entry key; settings
layers can override or remove a catalog by this key. `LOCATION` is either a
filesystem path or `classpath:NAME` for a packaged naming catalog. The
`classpath:` prefix is used to distinguish classpath/package resources
from paths relative to the target repository. Each ID is
looked up in that catalog. File locations and naming IDs are independent.
Conflicting definitions of one ID are rejected; identical repeated definitions
can be merged. No generator requires a particular syntax for user-defined IDs;
Algites chooses `_1` in its supplied catalog as a library-versioning policy.

#### Separate Common and Defs codegen conventions

Defs Codegen selects **two independent naming profiles** in addition to its
source-schema and output-interface naming profiles. For example, the Algites
Java codegen profile uses:

```text
--naming-conventions-file:codegen_common=classpath:algites-java-common-codegen-conventions.yml
--naming-conventions-file:codegen_defs=classpath:algites-java-defs-codegen-conventions.yml
--common-codegen-naming-convention:java=algites-java-codegen-common_1
--defs-codegen-naming-convention:java=algites-java-defscodegen-standard_1
```

Use `:python` and the corresponding `algites-python-*` resources and IDs for
Python. The `CommonCodegenNameConventions` section provides shared getter,
setter, synthetic multi-mapped/positional accessors, CONST naming and schema
metadata mappings. `DefsCodegenNameConventions` provides **only** Defs-specific
synthetic type and enum-item naming roles. Its `CommonNamingConvention` property
must refer to the selected Common profile. The generator rejects a missing
partner, an incorrect profile family, or a missing `codegen_common` or
`codegen_defs` catalog entry. The Defs generator never loads SDO-specific roles.

For older callers, `--generated-dataobject-method-naming-convention:TECH=ID`
remains an explicit transitional alternative, but **must not** be combined with
the new profile pair. All stock `*.settings` profiles use the new pair.

**A missing output-role naming ID means that a contract family is not generated.**
The `xmldefs_namespace` role is different: it configures the names of auxiliary
XML namespace interfaces, which are emitted when XML contracts need them,
not as a separate contract family. When XML namespace support is requested, the active profile must explicitly
provide the corresponding naming role; no Algites naming convention is selected
implicitly. Namespace type names and file stems are rendered through that
selected profile;
no `_xe`/`_x` text replacement is performed. If two
configured roles would create the same relative output path, generation must
fail instead of overwriting a different contract. The input-schema ID and
required dependency roles still have to resolve. If a common getter and a
technology-specific getter are both enabled, the latter can extend the common
contract and its technology marker interface.

Outputs embed the exact selected naming ID in `@AIaDataObject.namingConvention()`
(Java) or `AIcdDataObject.naming_convention` (Python). The generated sources
remain owned by the generator; their directory trees must not be manually
patched. Generated-file ownership state protects unrelated files during
regeneration and `--clean-only`. `--check` compares without writing.

#### Canonical constant naming

The shared Common naming profile defines four composition roles, used by
both Java and Python canonical emitters:

| Role | Built-in Algites composition |
| --- | --- |
| `const_container_interface` | `CONST` (configurable by the naming profile) |
| `data_field_name_constant` | `DATA_FIELD_NAME___` + upper snake case schema field name or index path |
| `semantic_field_name_constant` | `SEMANTIC_FIELD_NAME___` + upper snake case SDO semantic field name |
| `key_id_constant` | `KEY_ID___` + upper snake case collection index identifier |
| `enum_item_code_constant` | `ENUM_ITEM_CODE___` + upper snake case generated enum item name |

The emitter does not hard-code the prefixes. A custom profile may change any
composition, including case and separators; definitions and references use
the same naming rule. Name collisions are rejected. The three supplied
profiles declare these compositions independently for Java and Python.

Enum code constants contain the exact lexical schema code as a string,
including numeric and boolean codes. The generated enum constructor or
Python enum member takes its value from that constant and converts it to the
declared code type (String/BigInteger/Boolean or str/int/bool). Consequently
Java annotations can reference the compile-time constant directly, e.g.
`Status.CONST.ENUM_ITEM_CODE___READY`; the corresponding Python
decorator uses the same accessible constant. In Python the container is
defined before and attached to the enum class after its construction so it
is not accidentally treated as another enum member.

The older generic `constant_name` / `constant-name_1` naming mechanism may
still occur in compatibility profiles; it does not determine the canonical
constant family names above.

#### Layered settings

The four precedence levels are: packaged `defscodegen-java-default.settings`
(or Python), one explicitly selected `defscodegen-java.settings` (or Python)
profile family from available classpath resources, `--settings-file`, and direct
CLI parameters. Multiple installed naming profile families are alternatives,
not cumulative layers. Without an unambiguous selection the CLI rejects the
configuration instead of mixing Algites with Standard Prefix/Postfix. Settings are merged
using the **entire key before `=`**, including qualifiers separated by `:`.
The higher layer wins; `--key=` removes an inherited entry. Repeatable options
such as `--naming-conventions-file:standard=...` have individually named keys.
Boolean options accept `--check=true` / `--check=false` (bare `--check` is
accepted as `true`). The old `--schema-input-dir=KIND:PATH` translation is removed. All
technology and role qualifiers remain part of the option name until consumed
by the native CLI parser.

The neutral generator defaults do not select naming catalogs. The external
codegen profile supplies the `classpath:...` resources and semantic roles. The
setting `--setter-inheritance-policy=INHERIT_AS_GENERIC_PARAMETER` may be
changed by any higher layer to `INHERIT_AS_FIXED_PARAMETER`; there are no
separate `.properties` defaults. It is emitted into the generated read-only
contract's field and type metadata. Explicit model metadata still wins.
Native Java/Python SDO generation also requires an explicitly selected naming
profile, including for handwritten contracts without annotations.

Positional legacy CLI invocations are not accepted. Programmatic calls use
the service API and require explicit naming information; only the configured setter-inheritance
policy has its documented generic-parameter default.

#### Portable classpath catalog locations

`--naming-conventions-file:ENTRY_ID=classpath:NAME.yml` selects a naming
catalog from **every** matching Java classloader resource or Python source.
Python searches package resources through `importlib.resources` and also scans
all direct `sys.path` directories. Catalogs are **combined**, not replaced:
each distinct file contributes its naming definitions. Identical shared
identifiers are deduplicated; conflicting definitions of the same naming ID
are rejected by the naming catalog loader rather than silently overridden.
A relative filesystem path without a prefix remains relative to the repository.

Python reads referenced sibling catalogs such as `StandardConventionsFile`
from the same source as the referring YAML file, including ZIP resources.
Java uses each resource's own JAR/directory for referenced sibling catalogs.
Classpath references accept only a simple YAML filename, not path traversal.
The previous `resource:NAME.yml` spelling remains a compatibility alias.


#### External schema resources

Use `--defs-input-artifacts:java=group:artifact:version;...` or
`--defs-input-artifacts:python=distribution>=version;...` to select packaged
XMLDEFS, YAMLDEFS, and JSONDEFS **generation inputs**. Use their
`--defs-dependency-artifacts:TECH` counterparts for resolution-only artifacts. See
[CODEGEN-ARTIFACT-INPUTS.md](../CODEGEN-ARTIFACT-INPUTS.md) for Modustro
selectors, PEP 508 constraints and source bootstrap requirements.

### Canonical compiler and public CLI

**Scope:** the canonical backend and its public qualified CLI. Complete coverage of archived implementation inputs is not implied.

The canonical compiler supplies the Python bootstrap entry point and supports a documented subset of Defs contracts. It uses the independent Java and Python canonical schema frontends, model merger, reference linker and generated-schema validation, followed by a native source emitter. It does **not** call the `defs.old` backend. Bootstrap invokes the same qualified CLI as a direct user invocation; it does not construct public configuration manifests. This does not imply full schema compatibility or successful production bootstrap.

#### What it currently emits

- Java interfaces and Python typed abstract interfaces for supported object declarations, preserving source member names through explicitly selected getter/setter naming rules.
- Named reference properties (including recursive references), schema inheritance, unconstrained arrays and supported maps.
- String, boolean and arbitrary-precision integer enums, preserving their typed values and lexical source codes in the canonical model. Java integer enums expose `BigInteger code()`; Python uses integer-valued `Enum` members. Decimal-number enums are rejected until source parsing can preserve exact numeric precision.
- Explicit scalar and supported structured `x-algites-defscodegen-choice` alternatives represented as Java `sealed interface` with same-package `record` variants and Python frozen dataclass variants marked `@final` (a static typing restriction, not a runtime-sealed hierarchy). Structured variants preserve member ordering and catalog-derived typed getters. Their private component names (`field1`, `field2`, etc.) are stable storage positions; required values are checked in variant constructors, while optional members can be `null` / `None`.
- Java and Python outputs separately named through their own selected Common + Defs naming profiles and the external Algites source-code naming catalogs.
- **Local XMLDEFS `xs:key` / `xs:unique` on a directly repeated child of a named or inline complex container**. The enclosing element retains its original referenced nominal TYPE; a key **never creates a new TYPE**. The repeated child getter returns `AIiMultiMappedList<? extends T>`. An index declared on a reference is stored on that reference getter using repeatable Java `@AIaDataObjectListKeyDefinition(selector = "ChildList", ...)` or Python `__scoped_key_definitions__`. The matching runtime index exists only on the particular parsed object instance reached through that reference, not on unrelated occurrences of the same TYPE. Direct-list declarations retain the original Java annotation without a selector and Python `__key_definitions__` metadata. Multiple/composite keys and typed nested scalar field paths (for example `identity/code` → `identity.code`), including terminal XML attributes (`@name`), are supported when every segment resolves without ambiguity. Keyed lists require structured named items. The independent SDO Codegen must preserve selectors and the `AIiMultiMappedList` return type in Java and Python; Python XMLDEFS interfaces emit `__xml_repeated_fields__` for all direct COLLECTION members.

**Unsupported structural inputs are rejected rather than approximated.** Unsupported validation-only JSON Schema conditions are reported with source-path warnings and deferred to marshalling validation; source schemas remain intact. In particular, ambiguous nested multi-particle choice alternatives, bounded arrays whose constraints cannot be preserved by these contracts, decimal-number enums, **XSD `xs:keyref`, global-element keys, namespace-qualified/descendant/predicate XPath selectors, keys selecting non-direct or multiple collections**, certain JSON Schema validations, and unrestricted SDO accessor/lifecycle generation are not yet implemented end to end. Generated output should not be treated as a drop-in replacement for the previous code generator.

#### Independent SDO Codegen

This Defs CLI generates only DataObject interfaces. It does not generate mutable
SDO sources and it never consumes SDO naming conventions. Writable interfaces
and concrete implementations are generated by the separate SDO Codegen from
DataObject interfaces, whether they were generated by Defs or written by hand.
The SDO CLI accepts interface sources/artifacts, not Defs input schemas or the
Defs canonical model. The canonical Defs CLI uses public qualified parameters; `.old` is only historical compatibility code.

#### Inputs, dependencies and execution

All four source selectors are **qualified by target technology**. No CLI caller,
including bootstrap, creates or supplies an external manifest. Artifact
selectors are interpreted by the Modustro artifact resolver; explicit paths
can denote source directories, schema files and supported packaged archives.
List entries are separated by semicolons (`;`); repeating a list selector adds
entries rather than replacing the earlier list. Java and Python have the same
source-selection semantics, independently of the native implementation language.

| Option | Scope | Meaning |
|---|---|---|
| `--defs-input-artifacts:TECH=LIST` | Java/Python | Packaged schema sources to generate |
| `--defs-input-paths:TECH=LIST` | Java/Python | Local schema sources to generate |
| `--defs-dependency-artifacts:TECH=LIST` | Java/Python | Packaged schemas and previously generated contract definitions to **resolve only** |
| `--defs-dependency-paths:TECH=LIST` | Java/Python | Local schema/contract directories and archives to **resolve only** |

`TECH` is `java` or `python`. An input selection determines what gets
emitted; the dependency collection never expands the set of generated schema
contracts. For each logical TYPE the new generator emits a single common
read-only interface, with independent XMLDEFS/JSONDEFS/YAMLDEFS metadata on
that interface and its getters. External references are linked against these
unified contracts, with independent metadata for each source format. Input and dependency selectors are independent
of the naming selectors; the latter remain available as **ordinary CLI flags**
and as per-generator `.settings` defaults.

Local input paths may be outside the checkout: before compiling, the CLI copies
such sources into its **own invocation UUID worktree**, preserving the
`xmldefs/`, `jsondefs/`, or `yamldefs/` technology directory and the
package-relative source structure. A directly selected schema file still
selects only that file for generation; neighboring files are materialized
only to preserve relative schema imports. Paths selected as dependencies are
used exclusively for resolution and are never promoted to generation inputs.
Source files must retain a technology/package path so naming and package
identity come from the public naming conventions rather than a guessed title.

Example (the selected Algites profile can supply the naming flags from the
ordinary `defscodegen-python.settings` resource):

```sh
python -m eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli \
  --repository-root=. \
  --defs-input-paths:python=naming/convention/model/src/product/jsondefs \
  --defs-dependency-paths:python=other/module/intf/src/product/python.gen \
  --technology-dointf-output-dir:python=naming/convention/model/src/product/python.gen \
  --common-codegen-naming-convention:python=algites-python-codegen-common_1 \
  --defs-codegen-naming-convention:python=algites-python-defscodegen-standard_1
```

Java uses `AIcDefsCodegenCanonicalCli` with exactly the same qualified
options. For manual invocations, every `--naming-conventions-file`,
`--input-schema-naming-convention`,
`--output-interface-technology-naming-convention`,
`--output-enum-technology-naming-convention`, Common/Defs profile and output
option remains valid directly on the command line. A `--settings-file=PATH`
merges those options before explicit overrides. The old `--manifest` switch
is **not a public CLI parameter**. The native compiler may create private
short-lived JSON batches under its run-specific `tmp/` workspace; their
structure is not a configuration contract and bootstrap must not create them.

#### Isolation, publication, cleanup and parallel builds

For each invocation, Defs allocates the unique path
`<repository>/build/<artifact-relative-path>/defscodegen/<UUID>/` containing
`tmp/`, `staging/`, and `.run.lock`. UUIDs are generated internally. Different
artifacts never share temporary paths; the SDO generator uses a separate
`sdocodegen/` subtree. The generator renders and validates the complete batch
before it publishes. Publication is serialized only for the owning artifact
and generator by an OS file lock at `defscodegen/.publish.lock` and uses a
staging directory plus tracked ownership hashes. By default,
`--cleanup-output-folder-before-generation=false`, a generation run **only
replaces the files it generates in that invocation**. It does not delete
obsolete files or other sources, and works even after unpacking a source
archive without the transient `build/` ownership index. The index is updated
with the newly emitted paths. A changed file at an expected generated path is
replaced deliberately; unrelated paths remain untouched.

With `--cleanup-output-folder-before-generation=true`, previously indexed,
now obsolete outputs **of this generator** are removed along with publication.
The cleanup is scoped by artifact and producer: it must not delete SDO sources
from a `*.gen` directory shared by Defs and SDO. In the universal bootstrap,
this option additionally enables a one-time full cleanup of the selected
`*.gen` source directories *before either generator starts*, never between
Defs and SDO. Without the flag, bootstrap does not empty generated trees.

Use the same unqualified boolean option for **Java and Python** Defs CLIs or
add it to the layered settings file:

```text
--cleanup-output-folder-before-generation=false
```

A normal second invocation replaces only its current output paths, even if
`build/` was not present in an unpacked checkout. Historical stale files are
**not detected by content or name prefix**: when the index is missing, no
obsolete paths can be safely identified by standalone cleanup. An explicit
full cleanup through bootstrap is needed if all legacy `.gen` files must
be removed. Example:

```sh
bash devops/bootstrap/bootstrap.sh --prepare-only \
  --cleanup-output-folder-before-generation=true
```

This removes **every file** from the selected `src/<branch>/java.gen` and
`python.gen` trees, including files not produced by Defs; run it only when
all selected generated sources can be rebuilt. `--root` limits the cleanup
scope. `--plan-only` does not delete anything; `--check` is read-only and is
incompatible with cleanup=true. The `--clean-only` command acts only on this
Codegen's indexed outputs and is not equivalent to full bootstrap cleanup.

Generated code belongs only in the configured `src/product/java.gen` and
`src/product/python.gen` trees. No generator edits these trees by hand.
`--check` compares each expected source against the current file bytes, even
without a build index, and never writes. `--check` and cleanup=true conflict. Publication
backs up previously generated files, renames staged outputs into place and
attempts rollback on ordinary failures, including owned-file deletion and the
index itself. **This is not a crash-proof atomic multi-file transaction:** an
abrupt termination or failed rollback can leave a partial update. The
workspaces protect independent concurrent builds, not simultaneous writers
to the same artifact and output outside the generator-managed transaction.

A successful invocation removes only its own UUID directory. On an ordinary
failure the default is also to remove that directory; diagnostic retention
must be explicitly enabled by the caller. Cleanup walks only UUID children
under the selected artifact/generator, skips those with active `.run.lock`
locks, and never deletes another artifact's workspace. `build/` cleaning must
be orchestrated when no active build is using that directory. Both Java and
Python respect the same artifact/generator lock locations.

**Java canonical model:** the Java frontend, merger, linker and emitters now
use schema-generated SDO model implementations from
`impl/src/product/java.gen.boot`, through internal `AIcDefsCanonical*` accessors
in `impl.standard.model`. These subclasses store **no additional canonical
fields**: accessors use the generated SDO getters/setters; union variants
are represented by generated sealed choice records and input source bindings
by the generated multi-mapped SDO. The 22 previous public, handwritten
`AIcdDefsCodegen*` DTO/enum/normalizer files and their independent structure
hierarchy were retired. The internal accessors validate constructor invariants
and provide structural equality while keeping the generated schema as the
single canonical structure definition. Java and Python retain independent
implementations of the algorithm and resolver, not duplicate model schemas.

**Java bridge versus generated SDO contract (P14):** Java SDO list getters
use the generated `*List` method names (for example `getChildrenList()`,
`getKeyDefinitionsList()`, `getSourceBindingGroupList()`) and covariant
`List<? extends T>` element types. Generated occurrence/length bounds are
`Long`, with checked conversion to the canonical integer API; the bridge
must not assume `BigInteger` setters. The `Type` object exposes exactly one
named `TypeContent` alternative (structure or `target_identity`) after
resolution, while temporary `REFERENCE`/`UNDEFINED` types may leave `Content`
absent until the linker finishes. `Structure` and `ElementListChild`
choices are **immutable same-package sealed Java record variants** with no
mutable SDO implementation of their own. The Java bridge constructs and
inspects those actual records, never synthetic mutable `Selected*` wrappers.
When a generated SDO list requires at least one item, the bridge initializes
that complete list atomically through the generated SDO mapping constructor;
creating an invalid empty list and later appending items fails SDO cardinality
validation. This applies especially to provenance `BindingList` and its
`SourceBindingGroupList`. These rules have a Java regression test covering
both `TypeContent` variants, pending references, typed keys, list bounds,
choices and source bindings.


### Structured type references and identity migration

The target reference vocabulary separates a source reference, meaningful only
within its schema language and source scope, from the identity of an actual
canonical declaration. The three canonical-model schemas define
`TypeReference` as an exclusive choice:

```yaml
source_reference:
  source_kind: JSONDEFS
  source_resource: schemas/order.json
  source_pointer: "#/$defs/Order/properties/customer"
  reference_identity: "customer-v2.json#/$defs/Customer"
```

Once resolved, a reference uses the canonical declaration identity instead:

```yaml
type_identity:
  schema_identity:
    schema_path_components: [eu, example, sales]
    schema_name: customer
    schema_version: "2"
  type_name: Customer
```

A nested type additionally has `type_path_components` relative to the owning
schema. A missing version denotes an unversioned schema, not version 1. A
missing schema path prefix is not an implicit exact match for arbitrary
prefixes; prefix-independent lookup must explicitly enumerate candidates
and reject ambiguity. Neither an output package nor a generated symbol is
a reference identity. The source reference records the lookup token and source
location; the canonical target does not contain a duplicated source reference.
Source-format provenance remains on the source bindings.

The reference vocabulary is currently additive; the runtime model still
uses its existing fields while the generated contracts and the pipeline are
migrated together. The following inventory records the migration boundary:

| Existing location | Current meaning | Target treatment |
| --- | --- | --- |
| `Type.identity` on declared/synthetic types | Nominal declaration key, sometimes source-qualified | One `TypeIdentity`; immutable structural key for indexes |
| `Type.identity` on pending `REFERENCE` nodes | Source lookup token, not a declaration | Source alternative of `TypeReference`; no invented declaration identity |
| `TypeContent.target_identity` | Resolved symbolic edge; recursion is represented without a cyclic value tree | Canonical alternative of `TypeReference` |
| `Type.inherited_from_types` | Ordered symbolic parent edges, initially possibly unresolved | Ordered `TypeReference` values |
| `SourceBinding.reference_identities` | Native declaration lookup aliases (JSON/YAML fragments, expanded XML names, etc.) | Retain source-scoped aliases, not canonical type references |
| `SourceBinding.source_resource`, `source_pointer`, `schema_id` | Source document, location and format-specific schema identifier | Retain original provenance; do not infer canonical identity from file names |
| `Type.name`, `path_segments`, `schema_version` | Mixed semantic and naming/emission data | Derive semantic name, path and version from structured identity; keep technology-specific naming decisions in emission context |

The migration affects both native frontends, the generated model bridge
(`AIcDefsCanonicalType` / `canonical_generated_model.py`), the structure
normalizer, contract payload encoder and compiler, semantic identity planner,
model merger/linker/resolver, external dependency registry, source emitter,
CLI and tests that construct canonical types or look them up by identity.
In particular, local reference alias resolution has to precede canonical
identity lookup; a raw reference token must not be retroactively interpreted
as a structured declaration identity. Schema-model changes and consumers of
the generated ABI must move together. Do not remove the legacy properties
until the corresponding constructors, payloads and references are migrated.

Within the existing semantic-path planner, synthetic roles at the same
containment location are numbered from 1, in canonical child traversal
order. Numbering is reset for each root, and keyed by containment path and
role rather than the generated type name or source file order. For example,
two synthetic choice variants at the same member path receive
`@synthetic_choice_variant_type:1` and
`@synthetic_choice_variant_type:2` as distinct internal path components.
These are internal identity-planning components, not generated class names.
The final transfer of these components to structured type identities is
part of the runtime migration described above.

#### Structured lookup index (runtime migration)

A source document can receive an explicit `schema_identity_key`
(Java: `schemaIdentityKey`) consisting of the already parsed prefix, ordered
schema path, schema name and optional exact version. This is an immutable
lookup-key snapshot; it is not an alternative serialized SDO metamodel.
The CLI resolves the schema identity independently of filename naming, using
the identifier convention first and the source-location convention as a
fallback when the identifier is absent. The version belongs to the resolved
schema identity.

The primary pipeline computes type keys before output collision handling.
The dependency registry computes them on materialization. A root type has
an empty relative type path. An inner synthetic type uses the containing
type names as its path and a role-derived name numbered in child traversal
order, for example `Root/ChoiceVariant1` and `Root/ChoiceVariant2`.
References are not registered as new declarations. The index rejects
duplicate structured keys assigned to distinct declarations, rather than
overwriting a declaration or choosing an arbitrary match. This does not yet
replace the source-alias-based merger.

`resolveType(TypeKey)` / `resolve_type(TypeIdentityKey)` performs logical
lookup across primary and dependency declarations. Prefix is excluded from
identity equality and hashing. When registering the same logical schema, a
known prefix replaces an absent prefix; two different known prefixes are
a conflict. An absent version remains distinct from every explicit version.
The original symbolic lookup remains available during the ABI migration.
This index does not yet replace the generated `Type.identity` field or
convert the generated `TypeContent` and inheritance fields to
`TypeReference`.


JSONDEFS/YAMLDEFS indexed maps now share the same homogeneous-map rule in
both native frontends: explicit `properties` are allowed when every property's
value schema is identical to `additionalProperties`. More specific per-key
constraints remain unsupported and are reported, not discarded. Key IDs and
field names continue to come from `x-algites-defscodegen-key`.


#### Remote reference resolution and inheritance

The current canonical Defs Codegen has **independent Python and Java HTTPS
schema resolvers** (`SchemaReferenceResolver` and
`AIcDefsCodegenSchemaReferenceResolver`). A public schema URI retains its
identity regardless of transport. Local declared source roots are consulted
first, followed by the SHA-256-named disk cache and then bounded HTTPS. JSON
references verify `$id`; XSD imports verify `targetNamespace` against the
import declaration. XML DTDs/entities are forbidden. This is a reference
lookup, not permission to emit a duplicate type.

The canonical Defs CLI resolves imports from the **explicit dependency**
selectors documented above. JSON/YAML schema identities (`$id`, source schema
ID/version and URI/JSON Pointer fragments), XML `targetNamespace` and QNames,
and Java/Python format-specific DataObject annotations are used to associate a
schema definition with its already generated contract. A dependency schema
alone is not evidence that a corresponding compiled/interface contract exists;
missing or ambiguous parents are errors, never silently synthesized types.
The resolver may consult the bounded HTTPS schema cache for missing remote
schema resources, but it must not treat remote discovery as new output input.

**Demand-driven contract indexing.** The external-contract index is scoped to
identities *actually referenced by the selected generation inputs*. For XMLDEFS,
this means a resolved `{targetNamespace}localTypeName` QName used with an
imported namespace (for example `xs:extension/@base`); declaring a local named
XSD type does not make it an external dependency. For JSONDEFS/YAMLDEFS,
explicit external schema inheritance references select the corresponding
published schema URL. Unreferenced generated contracts in dependency artefacts
must not cause naming or inheritance conflicts, even when two dependency
roots contain different historical definitions of the same symbol. No external
identities means the contract index is empty; the selected input schemas are
still validated and generated normally.

**Consistent Java source/binary identities.** The index reads `.class` interface
names and parent types as fully qualified binary names; when scanning `.java`
sources it must resolve `import` statements and the source package before
comparing the same interface. A matching source and compiled copy is not a
conflict merely because one declares a short imported parent name. For an
*actually referenced* identity, contradictory copies with the same fully
qualified symbol remain an error and include the identity, both source paths,
and both parent sets. Different, unrelated interfaces sharing one referenced
identity likewise remain ambiguous; the resolver must never silently choose a
random first match. Python source contracts follow the analogous import-aware
parent-name comparison. The paired index regressions in
`test_native_schema_reference_resolver.py` and
`AItcDefsCodegenExternalContractIndexTest.java` cover these cases.

#### Published JAR and wheel dependencies (offline)

Each `--defs-dependency-paths:java` entry may identify a compiled JAR, a
`.class` tree or a checkout; `--defs-dependency-paths:python` may identify a
wheel, a Python module tree or a checkout. An archive is expanded **only** into
the current invocation's UUID `tmp/` directory, never into a shared source
root. The dependency index looks for published XSDs and JSON/YAML schemas by
public identity, not by the presence of a `src/product` layout; it also reads
`@AIaDataObjectXmlSchema`, `@AIaDataObjectJsonSchema` and `@AIaDataObjectYamlSchema` directly
from compiled Java class-file annotations (without loading or initializing a
Java class), and the corresponding Python contract metadata from wheel
modules (without importing or executing them). An external schema reference
becomes an inherited type **only** if its corresponding read-only interface
is resolved unambiguously. Writable SDO contracts must be excluded.

For example, the selected input may be one `child_1.xsd` while the
corresponding parent XSD and Java `.class` live in `dependency.jar` and its
Python read-only interface lives in `dependency.whl`:

```text
--defs-input-paths:python=sample/intf/src/product/xmldefs/example/contracts/child_1.xsd
--defs-dependency-paths:java=/libraries/dependency.jar
--defs-dependency-paths:python=/libraries/dependency.whl
```

The Java-specific identity key is `{targetNamespace}localTypeName` for XSD
types; schema-level JSON/YAML references use the verified public schema URL.
The user does not provide a manual `external_contracts` mapping. Tests
`test_public_defs_archived_dependencies.py` and
`AItcDefsCodegenExternalContractIndexTest` cover the archive/source separation,
XML parent binding and compiled Java metadata. This targeted validation is
**not** a substitute for the full bootstrap and Gradle suite.

Bootstrap's `devops/bootstrap/generate_sources.py` now builds **standard**
`--defs-input-*` and `--defs-dependency-*` argument lists, preserving the
existing profile selectors and output paths. Defs and SDO are invoked by their
own CLIs independently, with no coupled Defs→SDO pipeline. Passing targeted
resolver tests does not prove the complete installed bootstrap; full Java
and Python integration remains an explicit verification gate.

#### Production readiness and compatibility checks

Before claiming a working production bootstrap, the canonical backend must implement and test the complete Defs/SDO contract surface (including full multi-mapped identity constraints, mixed choice structures, inheritance and source metadata), run the Gradle/TestNG module test suites and complete Java/Python bootstrap with generated public API compatibility checks. The supported indexed COLLECTION subset has been checked against the actual Java `AIiMultiMappedList` and annotation source contracts and the Python SDO key-metadata tuple format. **The supported XML subset now includes concrete Java/Python mutable SDO emission and verified XML round-trips**, but full schema support, every inherited and restricted SDO lifecycle case, and exact public API parity are still open. Complete source-mode bootstrap and generated ABI compatibility have not yet been established.

## Source formats and read-only contracts



### Contract generation, recursion, inheritance, XML elements and metadata bindings

#### Schema declaration order on generated getter annotations

The canonical XMLDEFS, JSONDEFS and YAMLDEFS frontends retain source
**declaration order** (`xs:sequence` for XSD and property insertion order for
JSON/YAML). Both native emitters (Java and Python) generate schema-neutral
`AIaDataObjectField.order` on every generated DataObject getter, numbered
`0, 1, 2, ...`, for **both Java and Python** output targets. `order` is
metadata on the getter, not on a corresponding Java field; getter names must
not be alphabetically sorted. No additional annotation or property is needed.

Regression fixtures intentionally use `zeta`, `alpha`, `mu` to detect unwanted
alphabetical reordering. Three source formats and both target languages are
covered; mismatched cross-format order for a shared canonical identity must
fail rather than be arbitrarily selected. Java tests use `@Test` (TestNG) and
run through Gradle's standard test lifecycle; no test-specific `main()` method
is permitted. Full build verification must exercise the generated contracts and TestNG tests through Gradle.


**Scope:** these rules describe the required typed output; a description of a schema construct does not alone assert support in every native frontend.

`defscodegen` is the **first stage** of the SmartDataObject generation pipeline.
It supports standalone canonical `yamldefs`, `jsondefs`, and `xmldefs` inputs and emits
annotated, read-only `AIig*` contracts plus shared `AIng*` enums in Java and Python.
It must not write implementations into a second artifact root.

- JVM: `AIcSchemaContractInterfaceGenerator` and `AIcSchemaContractBindingsGenerator`.
- Python: `AIcSchemaContractInterfaceGenerator` and `AIcSchemaContractBindingsGenerator` in
  `aic_schema_contract_interface_generator.py` and
  `aic_schema_contract_bindings_generator.py`.
- CLI: `AIcDefsCodegenCli` / `aic_defs_codegen_cli.py`.

The repository manifest has `artifact`, `languages`, and optional `bindings`:

```json
{
  "artifact": "aac/intf",
  "languages": ["java", "python"],
  "bindings": []
}
```

Each generated field carries a stable `fieldName` / `field_name`, `presence`
(REQUIRED / ALLOWED / FORBIDDEN), and `allowsNull` / `allows_null`.
Human-readable titles and descriptions belong to `AIaFieldLabel`, not the
structural field annotation. Java emits `AIaDataObject` and
`AIaDataObjectField`; Python emits `AIcdDataObject` and `AIcdDataObjectField`.
All read contracts use the common `AIiDataObject` inheritance contract;
no technology-specific DataObject marker is generated. The independent
`AIaDataObjectXmlSchema`, `AIaDataObjectJsonSchema` and
`AIaDataObjectYamlSchema` annotations identify schema representations;
SDO Codegen uses their metadata, not technology-specific superinterfaces.
Named XSD content
types additionally carry the declaration's expanded QName as
`AIaDataObjectXmlSchema(definitionKind=TYPE)` (Python: `__xml_schema__`),
which is independent from separately generated global XML element contracts.

**The second stage** is `../sdocodegen/`. It consumes the annotated contracts,
not the schemas. It writes mutable interfaces and concrete SmartDataObjects into
separate `java.gen`/`python.gen` roots. See its README.

Repository-scoped schema discovery covers `yamldefs`, `jsondefs` and `xmldefs`
(`*.xsd`) for both Java and Python. XML documents pass through the existing XSD
canonical frontend. A parity fixture verifies that equivalent JSON, YAML and XSD
object contracts merge into the same generated type, and imported XSD definitions
and enums are discovered together.

A property referring to a named array has the same collection getter naming
role (`list_getter`) and schema-neutral item count metadata as an inline array.
The property's own presence constraint remains independent of the referenced
array's `minItems`/`maxItems`. A named array is not a separate DataObject.
A format constraint (such as `uri`) does not change scalar storage kind. The
common interface retains this constraint only if all representations declare
the same format; the per-source schemas retain their original validation.

For JSON/YAML object schemas, a single explicit `allOf` `$ref` to an emitted
object contract creates a *real interface inheritance edge*; only the new fields
are declared on the child. Inherited fields are validated against their parent;
contradictory metadata or an unresolved parent fails generation. Parent references
may be file-relative or local JSON Pointers. Equivalent JSON/YAML representations
may merge while preserving the same parent relationship. A document wrapper
consisting solely of a reserved
schema-metadata conjunct and a reference to a local object definition is the
exception: it projects the actual object's fields and preserves that object's
genuine parents and nested type identities. The wrapper does not introduce an
artificial inheritance edge. The named local content and any embedded anchors
remain independently referenceable. An explicitly named closed embedded content view (the
`EmbeddedContent` anchor, `allOf` reference to the same content, and
`unevaluatedProperties: false`) likewise projects the content members. An
explicit business name such as `CapabilityDefinitionType` remains unchanged;
generic local helper names are scoped by their document owner and retain
their inheritance relationship. The original
wire schema is unchanged.
Arbitrary multiple-base
`allOf` is not supported. XSD direct attributes are projected into canonical
fields, including `use="prohibited"`. A limited **same-XSD** `complexContent`
`xs:extension` retains both inherited and appended fields by flattening their
metadata; attribute-only `xs:restriction` can prohibit optional attributes or
make them required. Repository-batch XSD generation emits all top-level named types independently,
including additional complex/simple types in the same XSD as the primary unit,
so named extension bases in the same file can be referenced by genuine Java/Python
interface inheritance edges. Only local child fields appear on the generated
derived interface. Cross-file `xs:import`/`xs:include` bases resolve locally
and retain their original XML QNames. A base not present in the emitted batch
causes an explicit error instead of silently flattening into the derived API. Standalone XSD `load()` still exposes
flattened property metadata, and unrestricted XML derivation is not yet
supported. Repeated sequence/all and named group particles containing **exactly one mandatory,
nonrepeating leaf element** are reduced to a single repeated XML field with the
same QName and exact minOccurs/maxOccurs bounds; both compositor names follow
identical canonical ordering rules. Multi-field correlated groups, groups with
already repeating members, wildcard particles, and unresolved references fail
explicitly rather than silently producing invalid sources. Recursive canonical comparison is complete for the
represented JSON/YAML structural nodes but **not yet for XSD nested named
complex types**. These are current frontend limitations, not `pub.lib.General`
constraints.

Legacy manifest-based repository generation records ownership under
`build/run/schema-contract-bindings/generated-files.json`. The **explicit
YAML-driven batch CLI** instead uses whole-filename naming conventions to
clean its generated interface/enum roles after successful preflight. Both
paths support `--check` and collision detection; neither may delete
SDO-generated files or unrelated generator outputs.

Named local JSON/YAML `$defs` objects and choices retain nominal references, including
recursive members such as `FinalizationAction.FinalizationActions[]` that refer back
to their own containing contract. Defs Codegen must not eagerly inline those
members: a named object target is represented by its kind and stable identity,
while a named choice retains its alternatives until a recursive back-edge is
reached. The back-edge remains a reference without a recursively embedded
`targetDataType`. Invalid cyclic aliases without a named target fail with an
explicit error rather than overflowing the Java/Python call stack. This rule
applies equally to the Java and Python canonical schema readers.

The first-stage renderers emit contracts directly from canonical definitions,
without rendering or parsing a concrete DTO source. There is no paired
Defs Codegen API: the former `AIcSchemaInterfaceGenerator` and
`AIcSchemaObjectBindingsGenerator` have been removed as part of the 1.1
migration. The same applies to their Python modules. Consumers must use the
canonical contract API and then explicitly invoke SDO Codegen for mutable and
concrete SmartDataObject types.

`bootstrap.sh` builds the first generator without loading the bootstrap Builder
plugin, and parity tests cover Java and Python native implementations.

In explicit CLI batch mode, outputs are recognized by their complete YAML naming
conventions; source collision validation (including canonical identity) runs
before any output cleanup. Same-format schema duplicates from distinct roots
may merge when both their canonical identities and their structures match.
See [Code Generators Reference Guide](../CODEGEN-REFERENCE.md).

#### Structured generated type identities

`AIcdGeneratedSource` exposes `generated_types` and `primary_type` for the
importable declarations it owns. Every generated type identity reports:
`type_name`, `namespace`, `module_name`, `fully_qualified_type_name`,
`type_role`, `technology_kind`, `source_definition_id` and
`source_definition_version`. For Python, a qualified name includes the
**module file** before the class; in Java it is `package.Class`.

Canonical schema contract generation populates this metadata directly in both
Java and Python. Consumers (AAC included) must not reconstruct qualified names
by splitting the rendered source or guessing from file names. The three-argument source constructor remains for other/non-type outputs; requesting
`primary_type` from a source with no type metadata is an explicit error.

The canonical data pipeline is `Defs Codegen (AIig)` followed by `SDO Codegen
(AIigd / AIcgd)`. Consumers must not select the legacy paired DTO generator
as a substitute for the standard two-stage pipeline.

#### Canonical representation conflict diagnostics

The repository/batch generators use strict multi-representation validation before
writing output. `AIcCanonicalDefinitionMerger.AIcMergeStrict(definitions,
sourceRoot)` (Python: `merge_strict`) checks both the canonical field model and
root/field/enum titles and descriptions. The ordinary `AIcMerge`/`merge` API
continues to support documentation aggregation when explicitly requested by
other consumers.

If any representations disagree, the exception includes **all** source files
(as absolute paths), the consistency status of **every pair**, all differences
by field/constraint or documentation member, both conflicting values, and a
best-effort `file:line` for each. In Gradle, the exception text is printed
without needing `--stacktrace`. Only the self-publication URL of the JSON/YAML
`$schema` property is treated as format-specific; this property is not
required in XML because `$` is not an XML element name. Other missing fields,
const values, type constraints and descriptions remain strict.

The current canonical projection covers the root model, its properties and
canonical enum values; format-specific XSD declarations that have no canonical
counterpart are outside this check. Line positions are best effort for nested
or reused schema fragments.

#### Recursive types, closed choices and XML nominal contracts

See [contract generation and XML](#contract-generation-recursion-inheritance-xml-elements-and-metadata-bindings) for recursive canonical generation and XML nominal contracts.

#### Recursive property contracts

Java and Python preserve nested arrays containing scalars, named references,
inline objects, and named closed choices. Inline JSON/YAML objects and nested
`oneOf`/`anyOf` are discovered as separate, versioned read-contract sources
in the same business package. The enclosing getter/property refers to that
actual generated type (for example `List<? extends List<? extends AIigInvoiceLinesItemsItems_1>>`
or `tuple[tuple[AIigInvoiceLinesItemsItems_1, ...], ...]`). Closed-choice
wrappers are generated as independent compilation units alongside the choice
interface. Direct `$defs` references and nested array references resolve to
the same nominal target type.

When XMLDEFS participates in a cross-format `oneOf`/`anyOf`, the shared
Java and Python choice contract remains schema-neutral. XML projections
carry XML schema or field annotations rather than a separate XML DataObject
superinterface. This holds regardless of which source schema is selected
for the common canonical type.

These rules apply to the **repository batch** emitting all discovered
compilation units. A single-unit `generate()` preview cannot be used to claim
that all cross-unit dependencies or XML substitution groups have been emitted.

#### XML member representation

XMLDefs properties preserve `AIcdXmlFieldRepresentation` through the canonical
property model. Generated Java member getters carry `@AIaDataObjectFieldXmlSchema`
and generated Python read interfaces carry `__xml_schema_fields__`, preserving
the XML namespace, local name and `ELEMENT`/`ATTRIBUTE` distinction independently
of `AIaDataObjectField.fieldName` and the generated language identifier. XSD
qualification uses the local declaration's `form` or the schema's corresponding
form default, never a blanket `targetNamespace` assumption.


#### Recursive choice and XML content-type compatibility

The XML frontend supports a direct mandatory `xs:choice` of local element
declarations as a closed recursive `ONE_OF` and emits distinct Java/Python
branch read-only contracts plus wrappers. Global elements whose named type is
a sealed choice expose a typed value getter and do not extend an unpermitted
sealed interface. XML QName and ELEMENT/ATTRIBUTE metadata remain separate
from canonical field names. JSON/YAML `allOf` duplicate field definitions
with incompatible shapes are rejected before merging. Inherited field matching
compares recursive types, not just legacy flat value kinds.

##### CHOICE occurrence bounds (canonical frontend)

A nominal CHOICE models **one selection**, independently of the number of
times its particle may occur. The canonical CHOICE type always has bounds
`1..1`. Its containing field carries the XML particle's occurrence bounds:

| XSD particle | Canonical field | Generated contract |
| --- | --- | --- |
| `0..0` | COLLECTION, minimum and maximum zero | `AIiBoundedList<Choice>`, permanently empty |
| `0..1` | optional EMBEDDED element | optional nominal CHOICE |
| `1..1` | required EMBEDDED element | required nominal CHOICE |
| `m..n`, n > 1 | COLLECTION, minimum m and maximum n | `AIiBoundedList<Choice>` |
| `m..unbounded` | COLLECTION, minimum m and maximum -1 | `AIiBoundedList<Choice>` |

For a repeated choice, items are ordered selections (not parallel collections
per alternative and not a set). Each item is an immutable record/dataclass
variant. The outer getter, interface, and module names use the selected naming
profiles. XML anonymous choice uses retain their existing logical particle
ordinal (`Choice1`, etc.). No synthetic XML wrapper is introduced. XML
serialization uses the selected variant's declared QName. An absent optional
selection is distinct from a selected alternative with a nullable payload.

For JSONDEFS and YAMLDEFS an embedded sibling choice can explicitly declare
`MinOccurs` with `Alternatives` (0 or 1). The old array shorthand denotes
0..1. For a repeated group, declare an array property with `minItems` and
`maxItems` (omit the latter for unbounded), and a structural choice marker
on its `items` object. A positive minimum requires that property to appear in
`required`. Standard instance-validation constraints remain independent of
the structural annotation. See the dialect vocabulary reference for examples.

The current XSD subset also models repeated element cardinality as array
`minItems`/`maxItems` and permits safe narrowing of flat `xs:sequence` **or**
`xs:all` in `complexContent restriction`. Both compositors project to the same
ordered canonical property model: generated getters include `AIaDataObjectFieldXmlSchema.order` to make Java XML
serialization independent of reflection method ordering (Python retains the
same ordinal in `__xml_schema_fields__`). Canonical XML writing
emits repeated elements as adjacent siblings sharing their declared QName,
never as an artificial `Item` wrapper; an empty array emits no element.
The XML reader in `pub.lib.General` binds by expanded QName
regardless of input order, constructs nested typed SDO objects with generated
class bindings, and enforces known `minOccurs`/`maxOccurs` occurrence bounds.
This intended behavior differs from **strict XSD validation**, which must still enforce the
original order of `xs:sequence`. No hidden canonical flag
for `all` versus `sequence` is introduced. Optional/repeated multi-field
compositors are still rejected when flattening would change group cardinality.
The frontend also resolves local named `xs:group` and `xs:attributeGroup` with
cycle detection, and supports references to global elements and groups through
local, namespace-checked `xs:import`/`xs:include` paths, including direct
choice alternatives. Remote imports, ambiguities, wildcards and general
content-model restrictions outside the provably safe subset are rejected rather
than silently flattened. The frontends also reject unmodelled content-model
members (`xs:assert`, `xs:openContent`), conditional element types
(`xs:alternative`), schema-level `xs:redefine`/`xs:override` and default open
content. A document whose root is not `xs:schema` is not accepted as a schema.
Named type inheritance works across emitted types
from the same XSD and local include/import files. The
canonical `AIcdDataType` hierarchy now replaces the old flat `DefinitionKind`/
`ValueKind` and their duplicate canonical fields in both Java and Python.
Normalization of source-language primitive hints is private to the frontends.
Full repository-level Gradle/JPMS verification remains a separate integration
requirement.

#### Unified cardinality metadata (XMLDEFS, JSONDEFS, YAMLDEFS)

The canonical `Element`, `ElementList` and `List` structures carry
`min_item_count` and `max_item_count`; their Java accessors use
`minItemCount()` and `maxItemCount()`. The schema-generated DataObject API
uses `getMinItemCount()` / `getMaxItemCount()`. The common field annotation
uses `minItemCount` / `maxItemCount`, and Python metadata uses
`min_item_count` / `max_item_count`. Unbounded is represented by `-1`.

Format-specific source tokens belong only to schema readers (and schema
serialization/test fixtures): XSD `minOccurs` / `maxOccurs` and JSON Schema
`minItems` / `maxItems` both map onto the same canonical count fields.
The distinct `min_properties` / `max_properties` restrictions still describe
object-member counts, not collection item counts.

For example, `{"type":"array","minItems":2,"maxItems":4}` and
`<xs:element name="item" minOccurs="2" maxOccurs="4"/>` both yield
`min_item_count=2`, `max_item_count=4` for the corresponding collection.
The raw wire tokens must never appear as public metadata fields.

#### XSD restriction safety

For the supported `xs:simpleType` restriction subset, both language frontends
retain string and numeric facets in the canonical scalar and emit the effective
constraints as field annotations. A locally named scalar `xs:simpleType` may
restrict another locally named scalar `xs:simpleType`; aliases may be chained.
The final field gets the intersection of inherited and local length/bound
constraints, including exclusive endpoints, rather than only the last facet.
For example, a base `minLength=2, maxLength=20` narrowed by `minLength=3`
and then `maxLength=8` emits `minLength=3, maxLength=8` in Java and Python.
Cyclic aliases and unsatisfiable intersections fail with a contextual error.
Different nonempty patterns at multiple inheritance levels still require
conjunctive-pattern metadata, so they are rejected rather than silently lost.
Unsupported XML Schema scalar facets are likewise rejected. Attribute-only
`xs:complexContent` restrictions retain inherited type information when
`use="prohibited"` omits a type and validate retained scalar facets.
For coverage see `test_xsd_facet_narrowing.py` and
`AItcXmlFacetNarrowingTest.java`. Full XSD restriction validation and
complex content particle derivation remain out of scope.

#### Repeated XML Schema choices (contract-generation stage)

A repeated `xs:choice` inside a named `xs:complexType` is represented as a
collection of closed alternatives, not as several unrelated optional fields.
Each such particle receives a deterministic ordinal named type:
`ProfileTypeChoice1`, `ProfileTypeChoice2`, and so on, counting the choices
within the enclosing complex type in declaration order. The enclosing
contract exposes `Choice1`, `Choice2`, etc. with their XSD `minOccurs` and
`maxOccurs` recorded on the array type. The branch contracts retain their
original XML element QNames. Java and Python Defs contract generation both
implement this mapping.

**Integration limitation:** This stage does not yet implement grouped-choice
XML marshalling and unmarshalling in SmartDataObject. Those runtimes currently
assume one XML QName per field, which cannot describe a choice's distinct
branches. The synthetic `ChoiceN` field therefore deliberately has no false
XML QName mapping. Generating its contract does **not** imply that an XML
round-trip is supported. Completing that requires explicit grouped-particle
metadata and matching Java/Python XML materializers before publishing a module
whose wire format uses repeated choices.

The independent `xs:all` compositor remains a set of optional or required
properties, not a sealed alternative. In XSD 1.0 it cannot assert that at
least one of several individually optional elements appears; that check
belongs to the appropriate application validation layer.

#### Canonical seven-kind pipeline

The `eu.algites.tool.codegen.defs.impl.standard` package is deliberately
separate from the historical generator under `.old`. Both Java and Python have
independent source frontends, a canonical merger, a symbolic reference linker,
a schema-contract projection, and a final normalizer. Their sequence is:

1. Collect all XMLDEFS, YAMLDEFS, and JSONDEFS declarations, retaining each
   exact input resource and pointer in `Map<SourceInputKind, List<SourceBinding>>`.
2. Merge structurally equivalent declarations and report incompatible members.
3. Resolve references as symbolic `targetIdentity` edges; detect missing and
   ambiguous targets and cyclic inheritance without expanding recursive types.
4. Validate the **unnormalized** canonical document against the generated
   `canonical-model_1.jsondef.schema.json` contract (Python uses JSON Schema;
   Java accepts a mandatory schema-validator callback).
5. Normalize only after successful validation and linking.

#### Source reference identities

A source binding has an optional, getter-only `reference_identities` list
(`getReferenceIdentitiesList()` on generated Java and Python contracts).
It records the lookup aliases of the declaration represented by that binding,
not new canonical types or semantic identities.

| Source family | Reference identity examples |
| --- | --- |
| JSONDEFS / YAMLDEFS | Document URI or resource path, qualified JSON Pointer, and qualified `$anchor` |
| XMLDEFS | `xml:type:{namespace}LocalName`, `xml:element:{namespace}LocalName`, `xml:group:{namespace}LocalName` |

For JSONDEFS and YAMLDEFS, supported anchors on the document root or a named
definition are qualified by their owning document URI (or resource path).
Two documents may declare the same anchor text; references to them remain
distinct. A pointer and an anchor on the same declaration resolve to the same
canonical target. A duplicate qualified alias identifying two different
declarations is rejected. In the native source-generation CLI, anchors
referenced across selected package batches are registered before linking and
bound to the final allocated Java/Python symbol before emission. A selected
target does not require a previously generated or published interface.

XMLDEFS uses kind-qualified QNames so that a named type, global element, and
named group can be distinguished for lookup. An `xs:element/@ref` targeting a
global DataObject element resolves through its `xml:element:` qualified identity,
not through the named-type symbol space. Imported elements require a verified
schema and an existing generated read-only contract when not declared in the
current compilation. Both source and compiled external contract indexes recognize
ELEMENT metadata independently of TYPE metadata. The occurrence preserves the
referenced element's XML namespace, local name and occurrence bounds without
copying the referenced declaration. References to scalar-only global elements,
substitution groups are not implemented. Single-occurrence XSD nillability is supported.
Arbitrary nested JSON Schema resource scopes and anchor discovery on anonymous
subschemas are not introduced.

Source reference identities are provenance: they do not change canonical
`identity`, the semantic naming policy, the structural or identity hash,
or the `REFERENCED` / `EMBEDDED` element classification. Existing rules for
merging equivalent representations are unchanged. A use-site binding need
not contain declaration aliases.

The seven structural kinds are `TYPE`, `ELEMENTLIST`, `ELEMENT`, `COLLECTION`,
`MAP`, `SCALAR`, and `ENUM`. `REFERENCE` and `UNDEFINED` are temporary
resolution states, not structural kinds. Integrated property maps are direct
`ELEMENTLIST` children, not synthetic `ELEMENT` envelopes. Synthetic types
keep their origin and configured semantic naming paths. XSD QNames are resolved
by their namespace bindings; same-named XSD built-ins and declared types must
not be confused.

This frontend intentionally fails closed when it cannot represent an input
without losing meaning (for example JSON Schema incompatible non-null type unions, mixed-scalar
enums, boolean `items`, `patternProperties`, external XSD imports, XML key
constraints, or XML-to-MAP conversion). Some ordinary schema constraints are
not yet enforced by the canonical structure model; do not use it as a general
JSON Schema or XSD validator. Inputs with unsupported semantics must not be
silently coerced to `ANY`.

### Explicit null, absence and empty content

Canonical `Element.is_null_allowed` is separate from `min_item_count` (presence)
and `is_empty_allowed` (explicit SDO EMPTY_VALUE). Java and Python emit it
as `allowsNull` / `allows_null` in the field metadata. Required nullable fields
can be explicitly null, while optional non-nullable fields may be absent but
cannot be explicitly set to null.

JSONDEFS and YAMLDEFS project `null` admission from type declarations,
enum/const membership, references and supported Boolean schema compositions.
Only a provable prohibition becomes false; an unavailable reference or
indeterminate constraint permits null. This does not implement full
conditional schema validation. The non-null storage type must still be
representable. XSD single elements follow `nillable` (default false), including
the declaration of a referenced element when available. XSD attributes cannot
be nil. Nillable repeated XML items need separate per-item metadata and are
not supported by this change. A shared field merged across source formats
permits null if any source representation permits it.

The canonical pipeline comprises format frontends, merger, linker,
canonical validation, normalization and output emitters. Schema constructs
with unsupported semantics must produce explicit diagnostics rather than an
apparently successful but incomplete contract. A full installed-dependency
build is required to validate Java/Python equivalence and ABI consumption.

### Field defaults, fixed values, explicit empty and XML wildcards

Canonical `Element` carries `default_kind`, `default_value` and
`is_empty_allowed`. `default_kind` models source declaration semantics,
while the separate DataObject getter annotation
`AIaDataObjectFieldDefault` and its factory express runtime evaluation.
XML attributes with `default` apply when a field is absent; XML element
defaults apply to the explicit empty state; `fixed` is a typed assignment
constraint and is not inserted into an absent field. `null` remains distinct
from an unset field and from the internal EMPTY sentinel.

```xml
<xs:attribute name="code" type="xs:string" default="A"/>
<xs:element name="label" type="xs:string" default="Anonymous"/>
<xs:element name="state" type="xs:string" fixed="READY"/>
```

The corresponding runtime policies are
`IF_FIELD_VALUE_NOT_PRESENT` for an attribute such as `code`,
`IF_FIELD_VALUE_EMPTY` for an element such as `label`, and
`CONSTRAINT_DEFAULT` for `fixed`. Java/Python emit these policies into the
same getter-based metadata model; both raw state and effective evaluation
must honor the distinction.

JSONDEFS and YAMLDEFS `default` annotations use `DECLARATION_ONLY`.
For unindexed arrays of scalar or enum items, the canonical lexical
`default_value` stores a JSON array of lexical strings, including `[]`.
Emission expands this into individual `defaultArguments` (Java) or
`default_arguments` (Python) of `AIiFieldDefaultCollectionValueFactory`.
Enum arguments use the generated code constants whenever the enum is part of
the emitted graph. The runtime uses the actual generic item type and resolves
the typed bounded list during metadata initialization; the shared metadata
value is read-only. Nested/object defaults require a separate typed
deserialization contract and are not silently converted to scalar strings.

`xs:any` and `xs:anyAttribute` are not converted into arbitrary typed
getters. Optional wildcard declarations cause source-located warnings with
a recommendation for an explicit typed XML declaration. A required
`xs:any` that cannot be represented without losing information is an
error. An unsupported wildcard cannot be reported as a fully supported
schema projection.

Verification should use fresh generated read-only contracts in both
languages, followed by SDO generation and type-safe round trips. Compiler
ABI snapshot checks alone do not prove that the final published schema
contracts or runtime classes are consistent.

### Format schema annotations and shared DataObject metadata

Format schema identities are independent. The current interfaces use
`AIaDataObjectJsonSchema`, `AIaDataObjectYamlSchema`,
`AIaDataObjectXmlSchema` and `AIaDataObjectFieldXmlSchema` with supported
compatibility aliases where required. Java/Python generated declarations
must put schema-neutral properties in `AIaDataObject` and
`AIaDataObjectField`; source-format annotations carry identity/QName
metadata and may not replace the common field contract.

Only the common `AIig*` contract owns `AIaDataObject` and
`AIaDataObjectField` structural constraints. XML QNames and element/attribute
roles reside in XML-specific getter metadata, while independent JSON/YAML
schema IDs and URLs reside in their format declarations. Do not copy one
format's identity into a different format's annotation.

```java
@AIaDataObject(description = "Example")
@AIaDataObjectXmlSchema(definitionKind = AInXmlObjectDefinitionKind.TYPE,
    namespace = "urn:example", namespaceLocalName = "Example")
interface AIigExample_1 extends AIiDataObject {
    @AIaDataObjectField(dataFieldName = "Code")
    @AIaDataObjectFieldXmlSchema(namespaceLocalName = "code",
        valueKind = AInXmlNamedValueKind.ATTRIBUTE)
    String getCode();
}
```

When XML, JSON and YAML definitions have incompatible field sets or
signatures, the canonical merger must diagnose the exact conflict and
source representations rather than publish a partial shared getter set.
Untyped generic substitutions and implicit last-writer-wins projection
are not acceptable compatibility strategies.

Java/Python parity includes the three source representations of
`CommonNamingConventions`, the independent schema annotations and
identity/version handling, generated getter names and structural
compatibility of their emitted read-only contracts.



#### Parity regression coverage

Tests should include mixed schema roots, inherited getters, anonymous
and named enums, XML/XPath key selectors, JSON/YAML additional properties,
choice alternatives, versioned naming catalogs and actual generated
Java/Python type signatures. Historical file/method counts are not
normative test requirements; build execution must discover and run the
current test tree.

### Schema annotation package locations

**Public annotation location by language:**

| Anotace | Java package | Python modul |
|---|---|---|
| `AIaDataObjectJsonSchema` | `eu.algites.lib.data.dataobject.jsonschema` | `eu.algites.lib.data.dataobject.jsondefs.aia_data_object_json_schema` |
| `AIaDataObjectXmlSchema` | `eu.algites.lib.data.dataobject.xmlschema` | `eu.algites.lib.data.dataobject.xmldefs.aia_data_object_xml_schema` |
| `AIaDataObjectFieldXmlSchema` | `eu.algites.lib.data.dataobject.xmlschema` | `eu.algites.lib.data.dataobject.xmldefs.aia_data_object_field_xml_schema` |

Current schema annotations live in the dedicated Java `dataobject`
format packages and corresponding Python `jsondefs`, `yamldefs`, and
`xmldefs` modules. Deprecated aliases may retain the former public
signatures for compatibility. Common `AIaDataObject` and
`AIaDataObjectField` remain schema-neutral and belong on shared `AIig*`
contracts. Defs/SDO emitters must agree on imports in both languages.


#### External contract discovery using format schema annotations

An external Defs contract is identified by each independent
format-specific schema annotation on the same DataObject interface.
No single generic `AIaDataObject.schemaId` is used to infer an XML QName
or to merge unrelated JSON/YAML schema identities. The index resolves
exact format identities to published read-only contracts.

External JSONDEFS and YAMLDEFS entries use their independent schema
URLs and versions; XML uses the QName `{namespace}localName` together
with TYPE/ELEMENT kind. Colliding local names or mismatched types are
errors, not accidental matches across formats.

Bootstrap passes two independent UTF-8 property files:
- `--schema-source-locations-property-file`: logical schema identifier
  (`$id` or `targetNamespace`) to official publication URL.
- `--schema-retrieval-locations-property-file`: the same logical identifier
  to an absolute local file or HTTPS retrieval address.

Keys are opaque strings, not necessarily HTTPS URLs. Only retrieval values
are interpreted as paths or network addresses. Explicit schema metadata
takes precedence over the publication map. Neither a logical identifier nor
a retrieval address implicitly supplies publication metadata. An unmapped
reference follows normal source/cache/HTTPS resolution. An XSD import uses
its namespace as the mapping key, even if its schemaLocation names a mirror.
Duplicate keys and mapped documents declaring a different identifier are errors.


XML field bindings continue to use `AIaDataObjectFieldXmlSchema` in
the dedicated Java XML schema package (with compatibility aliases as
provided). Unannotated XML fields may use the runtime's default element
mapping, but source-schema identity must not be guessed from a generic
field name.

Regression tests verify external contracts indexed from the migrated
format annotations, including resolution without a generic shared
schema ID and qualified XML TYPE/ELEMENT lookup. Both Java and Python
read-only declarations must resolve the same external dependencies.

### Untyped JSON/YAML additional properties and XML wildcards

Explicit `additionalProperties: true`, `{}`, or otherwise unrestricted
JSON/YAML additional values are **ignored for typed getter generation**, with a
warning containing source file, JSON pointer, possible roundtrip loss, and a
typed example (`"additionalProperties":{"type":"string"}` or a `$ref`).
A missing `additionalProperties` also produces no untyped getter but does not
warn by default; JSON Schema still permits unknown properties. With a concrete
additional-properties value schema, a typed collection remains supported.
No public `Object`/`Any` getters or `Map<String,Object>` getters are allowed.

`x-algites-defscodegen-key` supports typed JSON/YAML object maps (virtual
property-name key) and typed homogeneous arrays (`items` object with a required
scalar/enum `field-name` or a named object reference). Both become indexed
canonical LISTs; array keys refer to actual item fields and object-map keys
are synthesized. Neither representation becomes an untyped map.

For XML, optional `xs:any` and `xs:anyAttribute` wildcards are likewise ignored
with warnings citing the source and the XML declaration plus hints to declare
explicit named, typed `xs:element` or `xs:attribute`. Their data may be lost in
a DataObject roundtrip. Required `xs:any` remains a hard error with a hint,
since silently dropping a required field would violate the schema.

### External contracts in source and staged Python distributions

For imported schema identities, Defs resolves read-only external contracts from
explicit source checkouts and explicitly selected published dependency roots.
For an entire source checkout, the contract indexer inspects current
`src/product/java.gen` and `src/product/python.gen` sources, not old Gradle or
setuptools staging trees. In particular, files in
`build/run/bootstrap/<run-id>/.../build/lib`, `build/classes`, `*.gen.boot`,
Python caches and other disposable build directories **never** become
implicit contract candidates. This also holds if a particular schema has no
current read-only contract: a previous bootstrap run is not a fallback.

An independently supplied, unpacked wheel/JAR or compiled dependency root
remains supported, even without a source checkout. When live source and an
explicit compiled ABI representation are both supplied, the current source is
authoritative for that schema identity. Two unrelated **current source**
contracts with the same format-specific identity remain an error; the
resolver must not suppress genuine ambiguity or prefer a contract by its
name. This rule belongs to Defs Codegen and applies outside bootstrap.

## Collections, identity constraints, choice and XML



### Canonical data roles and supported key projections

#### Canonical roles

The addressing role of a field is independent of its data type and schema source:

| Role | Source examples | Representation |
| --- | --- | --- |
| `NAMED_VALUE` | JSON Schema `properties`, named XSD elements/attributes | Statically named field with a typed value. |
| `KEYED_VALUES` | JSON Schema `additionalProperties`; direct XSD collection with qualifying `xs:key` | Typed member collection; index definitions identify key fields, ordered composite key parts, and uniqueness. |
| `POSITION_TYPED_VALUE` | JSON Schema `prefixItems`; legacy positional `items` arrays | A list whose prefix positions have individually declared types. XSD has no direct name-independent equivalent. |
| `SEQUENTIAL_VALUES` | JSON Schema homogeneous `items`; repeated XSD element | Ordered sequence whose item type does not depend on index. |

Do not restrict schema expressiveness to the common subset. Merge only genuinely overlapping common definitions and reject incompatible types before source generation. Preserve format-specific contract extensions without widening to `Object`.

#### Multi-mapped list API

Java collection getter declarations must expose `eu.algites.lib.common.list.AIiMultiMappedList<? extends V>`, **not** `AIcMultiMappedList<V>`. Direct `extends AIiMultiMappedList<V>` on a named collection interface remains invariant as required by Java's supertype syntax. The library implements `AIiMultiMappedList<V> extends java.util.List<V>`, and its key definitions provide `Map<K,List<V>>` live views over the one underlying ordered list. The map's grouped lists are immutable snapshots. Removing a key removes the entire group across all views. Inserting/replacing through maps is forbidden. The collection tracks sublists weakly and synchronizes removals; direct mutation of key-bearing fields while stored is a caller contract violation.

Python declares a matching abstract `AIiMultiMappedList[V]` interface built on `collections.abc.MutableSequence[V]`; `AIcMultiMappedList` implements it. Python grouping map values are immutable `tuple[V,...]` snapshots. Do not expose concrete `AIcMultiMappedList` from generated interfaces.

For overlapping common and format-specific read-only contract getters,
use the covariant return `AIiMultiMappedList<? extends CommonValue>` in the
shared contract and `AIiMultiMappedList<? extends SpecializedValue>` in its
specialization, provided `SpecializedValue extends CommonValue`. Java
invariant type arguments still prohibit overriding a plain
`AIiMultiMappedList<CommonValue>` with `AIiMultiMappedList<SpecializedValue>`;
that is why the wildcard is mandatory for *all generated getters*.
The declared supertype of a named collection interface is not itself a getter
and cannot use a wildcard. Writable SDO members retain their independent
setter and generic type policy.

#### JSON/YAML dynamic keys

`additionalProperties` with a schema defines typed values and one *virtual* key definition whose key is the containing property name. JSON/YAML item interfaces have the configurable synthetic getter `multi_mapped_list_key_synthetic_getter: _getKey`, selected from the Java/Python generated-method naming profile. This method is **not serialized inside the value**; it represents the parent object's property name and must be initialized by the runtime factory. XML value interfaces do not acquire this getter because their keys come from declared XML fields.

Unlike `additionalProperties`, `patternProperties` may have distinct overlapping patterns. The current frontend fails explicitly instead of discarding their constraints. This requires a later rule/merge design.

#### XML keys

Example:

```xml
<xs:element name="Employees">
  <xs:complexType>
    <xs:sequence>
      <xs:element name="Employee" minOccurs="0" maxOccurs="unbounded">
        <xs:complexType>
          <xs:sequence><xs:element name="Label" type="xs:string"/></xs:sequence>
          <xs:attribute name="region" type="xs:string" use="required"/>
          <xs:attribute name="code" type="xs:string" use="required"/>
        </xs:complexType>
      </xs:element>
    </xs:sequence>
  </xs:complexType>
  <xs:key name="ByRegionAndCode">
    <xs:selector xpath="Employee"/>
    <xs:field xpath="@region"/>
    <xs:field xpath="@code"/>
  </xs:key>
</xs:element>
```

The ordered compound key `(region,code)` is one unique key definition. Multiple `xs:key` declarations produce multiple unique indexes; **none may be silently ignored**. The key attributes remain regular declared fields of the XML value object. `xs:selector` and `xs:field` are XPath expressions whose prefixes have namespace semantics: a `tns:` prefix must refer to the actual target namespace, and unprefixed steps do **not** select qualified XML elements.

The Python and native Java XML frontends recognize **one direct repeated child** with one or more `xs:key` declarations. Both validate QName prefixes and allow typed nested `xs:field` paths through nonrepeating child elements, e.g. `tns:Identity/tns:Code`; the path is retained for a future null-safe extractor. **Parsing the path does not create or execute that extractor.** Descendant selectors spanning several nested lists, `xs:unique`, and exotic XPath are not yet indexed. `xs:keyref` is deliberately ignored during structural projection; it creates no index or relation and does not block generation. Referenced values must be checked by a full XSD validator. `xs:unique` remains explicitly unsupported in the keyed-collection projection. Full XSD validation remains necessary.

#### `xs:choice` and ordered wrappers

A nested XSD `xs:choice` models structural alternatives, corresponding to explicit JSON/YAML `x-algites-defscodegen-choice: true` (not JSON Schema `oneOf`). Named XML choice types are now emitted independently and share common nominal branch interfaces with matching JSON/YAML `$defs`; exact format-specific XPath and XML element QNames must be preserved. The `NameFragments.Segments` wrapper with one repeated typed `Segment` is recognized as an array, not as an unrelated object. The naming schema family is covered by generated-output regression fixtures.

#### Explicit remaining limitations — important

1. **Java/Python XML frontend parity is partial**: Java projects direct and composite `xs:key`, including type-checked nested field paths and namespace checks (targeted Java tests passed). It still lacks full Python parity for nested choice and some wrapper shapes.
2. **No runtime JSON/YAML/XML serializer or SmartDataObject factory integration has been completed.** The virtual `_getKey()` is an interface contract, not yet proof that deserialization populates it, or that XML/JSON/YAML round trips work.
3. **Java `POSITION_TYPED_VALUE` emission remains unimplemented**: canonical `prefixItems` types are now preserved and Python tuple typing is emitted in supported cases, but Java generation rejects unsupported positional combinations rather than widening them to `Object`.
4. **`patternProperties` validation and descendant-scope XSD `xs:key` selectors** are not supported; unsupported cases are explicitly rejected rather than silently degraded.
5. **Complete Gradle bootstrap, Java TestNG suite and schema-to-runtime round trips are not verified.** Do not publish rebuilt artifacts based solely on the targeted tests below.

#### Regression coverage

- Generated contracts for the naming schema family, including `VariableConventions`, are covered by the batch Defs Codegen regression suite.
- Fifteen targeted tests in `test_multi_mapped_field_contracts.py` covering JSON typed maps, positional slots, XML compound keys, XML QName checks, `patternProperties` diagnostics, and generated interface types.
- Forty-one targeted Python regressions passed in the working environment (collection library and XML frontend regression files).
- Java canonical model source types compiled with JDK 21 `javac --release 17`.
- Java TestNG regressions were authored but not executed in the full Gradle classpath.

Do not manually edit or publish files beneath `java.gen` or `python.gen`. These are generated verification outputs, not patch inputs.

#### Extended mapping and validation specification

The examples below distinguish source identity constraints, typed keys,
XML `xs:key` selectors, nullable field paths, and synthetic map entries.
An example does not establish support for arbitrary aggregate XPath selectors
or full XML Schema validation.

#### Native Java XML key projection

The Java `AIcXmlDefsFrontend` now projects each direct `xs:key` into
`AIcdDataType.keyDefinitions()` and preserves its full ordered field path.
The implementation was compiled with `javac --release 17` (using only a
temporary Jackson API stub because the Gradle wrapper distribution is not
installed in the isolated environment). Two Java regression methods were
executed with a temporary TestNG-compatible assertion stub; **this is not a
full TestNG run**. The real naming XSD was also loaded and all four keyed
collections were recognized.

The source fixture uses a qualified nested path:

```xml
<xs:key name="ByCode">
  <xs:selector xpath="tns:Employee"/>
  <xs:field xpath="tns:Identity/tns:Code"/>
</xs:key>
```

Its canonical key path is `Identity.Code`; the current reader does not yet
produce executable Java/Python key extractors. A missing `Identity` node
therefore still requires a generated null guard, and a missing key is a schema
validation error for `xs:key`. `xs:keyref` is intentionally ignored by structural code generation; a
full validating XSD parser remains responsible for referential integrity.
`xs:unique` is still explicitly unsupported by the keyed-collection reader.

### Key/value semantics, `patternProperties` and XML XPath

**Specification and implementation boundary:** examples identify intended
behavior and explicitly unsupported cases. In particular, complex aggregate
XPath selectors must never be treated as supported live indexes merely
because their schema declarations can be parsed.

**Scope:** identity and collection key contracts; examples distinguish active behavior from unsupported selector forms.

This document defines the **intended contract**, including behaviors not yet
fully implemented. A partial parser must never imply that serialization,
validation, Java/Python generator parity, or SDO support has been verified.
The four independent field roles remain `NAMED_VALUE`, `KEYED_VALUES`,
`POSITION_TYPED_VALUE`, and `SEQUENTIAL_VALUES`.

#### 1. JSON/YAML dynamically named members

A JSON object's member name is a **key**, not part of its member value:

```json
{
  "all_lower_1": {"Regexp": "[a-z]+"},
  "upper_camel_1": {"Regexp": "[A-Z][a-zA-Z]*"}
}
```

Schema:

```json
{
  "type": "object",
  "propertyNames": {"minLength": 1},
  "additionalProperties": {
    "type": "object",
    "properties": {"Regexp": {"type": "string", "minLength": 1}},
    "required": ["Regexp"],
    "additionalProperties": false
  }
}
```

Each keyed value implements a generated **interface**, with the configured
`multi_mapped_list_key_synthetic_getter` (default `_getKey()`). The getter
returns `all_lower_1` or `upper_camel_1` without adding a `Key` field to the
serialized value. The map is an `AIiMultiMappedList<V>` and can be addressed
using its typed `AIiKeyDefinition<V,K>`; a JSON object member name is unique.

For scalar or array-valued members, there is also a generated virtual
`multi_mapped_list_value_synthetic_getter` (default `_getValue()`):

```json
{"S_name": "Anna", "I_age": 35}
```

An explicitly declared variant contract can produce a string-value interface
with `_getValue(): String` and an integer-value interface with
`_getValue(): BigInteger`, plus `_getKey(): String` on both. The synthetic
value getter is *not* serialized as an inner object property. The same applies
to Python interfaces (`str` / `int`), subject to actual generated support for
closed variants.

**Neither getter is used for an XML key**: its fields are already explicitly
declared as real attributes/elements.

#### 1.1 `properties` and `additionalProperties` together

These are orthogonal, and the dynamic values can themselves be arrays:

```json
{
  "type": "object",
  "properties": {"Description": {"type": "string"}},
  "additionalProperties": {
    "type": "array",
    "items": {
      "type": "object",
      "properties": {"something": {"type": "string"}},
      "required": ["something"],
      "additionalProperties": false
    }
  }
}
```

Valid YAML data:

```yaml
Description: Example mappings
aaa:
  - something: else
bbb:
  - something: first
  - something: second
```

There are two map entries (`aaa` and `bbb`), **not** three; the value of `bbb`
is *one array* of two objects. A virtual `_getValue()` exposes that array.
`Description` remains a normal named field. Do not flatten an array-valued
entry into multiple separately keyed entries.

#### 2. `patternProperties` is a constraint, not a structural field declaration

JSON Schema requires **all** matched patterns to hold; the first match does
not win. A `properties` rule and a `patternProperties` rule can both apply.
In the *same schema object*, `additionalProperties` applies only to names not
matched by either of the other two keywords. Ignoring that qualification would
silently change JSON Schema semantics.

A schema that is **valid JSON Schema but is not by itself a valid source of a
single typed `KEYED_VALUES` contract**:

```json
{
  "type": "object",
  "patternProperties": {
    "^S_": {"type": "string"},
    "^I_": {"type": "integer"}
  },
  "additionalProperties": false
}
```

It can validate values such as `{"S_name":"Anna","I_age":35}`, but the
patterns alone define heterogeneous value types. Do **not** invent generated
fields or allow a silent `Object`/`Any` fallback.

#### 2.1 Equivalent structural rewrite

Declare the value variants in `additionalProperties` and put the *additional*
name-specific restrictions in a separate `allOf` subschema. This is semantically
slightly **broader** than the preceding schema if unprefixed keys are allowed;
to preserve the original rejection of those keys, include the final
`propertyNames` restriction as shown:

```json
{
  "type": "object",
  "propertyNames": {"pattern": "^(S_|I_)"},
  "additionalProperties": {
    "oneOf": [{"type": "string"}, {"type": "integer"}]
  },
  "allOf": [{
    "patternProperties": {
      "^S_": {"type": "string"},
      "^I_": {"type": "integer"}
    }
  }]
}
```

The outer `additionalProperties` does not by itself supply a closed typed variant: `oneOf` is validation-only. To generate a structural sum type, declare an explicit `x-algites-defscodegen-choice`;
`patternProperties` is only a constraint. The expression `^(S_|I_)` enforces
that no other names occur. **Important:** this is a target-supported modeling
pattern, not a claim that the current Defs frontend has implemented general
`allOf` constraint projection, overlapping-pattern validation or typed scalar
variant wrappers. These steps must be tested before enabling this schema in a
published codegen build.

An overlapping pattern example:

```json
{
  "type": "object",
  "properties": {"S_name": {"type": "string", "minLength": 5}},
  "patternProperties": {
    "^S_": {"type": "string", "maxLength": 20},
    "_name$": {"pattern": "^[A-Z]"}
  },
  "additionalProperties": {"type": "boolean"}
}
```

`S_name` must satisfy **all three** applicable constraints. There must be no
implicit precedence or disjointness assumption.

#### 3. XML keyed collections

```xml
<VariableConventions>
  <VariableConvention name="all_lower_1"><Regexp>[a-z]+</Regexp></VariableConvention>
  <VariableConvention name="upper_camel_1"><Regexp>[A-Z][a-zA-Z]*</Regexp></VariableConvention>
</VariableConventions>
```

XSD (simplified, with unqualified local elements):

```xml
<xs:element name="VariableConventions">
  <xs:complexType>
    <xs:sequence>
      <xs:element name="VariableConvention" minOccurs="0" maxOccurs="unbounded">
        <xs:complexType>
          <xs:sequence><xs:element name="Regexp" type="xs:string"/></xs:sequence>
          <xs:attribute name="name" type="xs:string" use="required"/>
        </xs:complexType>
      </xs:element>
    </xs:sequence>
  </xs:complexType>
  <xs:key name="IdentifierByName">
    <xs:selector xpath="VariableConvention"/>
    <xs:field xpath="@name"/>
  </xs:key>
</xs:element>
```

A single `xs:key` supplies one unique map view; multiple `xs:key` declarations
supply *multiple independent map views*, all enforced, not merely a warning
for secondary keys. Unlike JSON dynamic property names, the XML `@name`
attribute remains a normal field of the value interface.

#### 3.1 Composite keys

```xml
<xs:key name="ByLanguageAndRegion">
  <xs:selector xpath="Translation"/>
  <xs:field xpath="@language"/>
  <xs:field xpath="@region"/>
</xs:key>
```

This is **one** key consisting of an ordered pair. A generated Java record or
frozen Python dataclass can supply stable equality and hash semantics. The
keyed list has one map *per xs:key*, not per `xs:field`.

#### 3.2 Nullable nested paths: null-safe lookup is mandatory

```xml
<xs:key name="EmployeeByCode">
  <xs:selector xpath="Employee"/>
  <xs:field xpath="Properties/Identity/CommonPart/Code"/>
</xs:key>
```

The extraction contract must guard **every** intermediate level:

```java
EmployeeProperties properties = employee == null ? null : employee.getProperties();
Identity identity = properties == null ? null : properties.getIdentity();
CommonPart commonPart = identity == null ? null : identity.getCommonPart();
String key = commonPart == null ? null : commonPart.getCode();
```

This is illustrative Java with hypothetical application type names. Returning
`null` from extraction avoids a null-pointer failure but **does not make an
`xs:key` valid**: XSD requires key fields to be present and not nil. The map
must reject a missing key (via a diagnostic), preferably before any list
mutation. `xs:unique` differs: absent values may be permitted. An XPath that
selects multiple values for a single key field is invalid.

#### 3.3 Selectors across several descendant lists

```xml
<Company>
  <Department><Employee id="101"/></Department>
  <Department><Employee id="102"/></Department>
</Company>
```

```xml
<xs:key name="CompanyEmployeeId">
  <xs:selector xpath=".//Employee"/>
  <xs:field xpath="@id"/>
</xs:key>
```

The key belongs to the **scope of Company**, not to just one department. The
target design creates one aggregated map view for that `xs:key`; deletion
through the view must remove values from their actual source collection.
Insertion through the aggregate requires an unambiguous destination and may
otherwise be unsupported. Changes in child collections must be visible in the
aggregate. The current frontend does **not** implement this entire mechanism;
reject rather than project such an XPath as a direct list silently.

#### 3.4 `xs:keyref`: validation-only and intentionally ignored

An `xs:keyref` checks **referential integrity**, not a data storage shape.
Defs Codegen deliberately **ignores** it while projecting structural contracts.
It does not create a field, an index definition, a map, a relationship, or
runtime referential validation; its presence never blocks structural generation.
Supported `xs:key` declarations in the same element are still projected.
This does **not** imply that an XML document is valid. A separate full XSD
validator must enforce the original `xs:keyref` constraints when requested.

For example, these XSD constraints define a key and a reference:

```xml
<xs:key name="EmployeeById">
  <xs:selector xpath="Employees/Employee"/>
  <xs:field xpath="@id"/>
</xs:key>
<xs:keyref name="AssignmentEmployee" refer="EmployeeById">
  <xs:selector xpath="Assignments/Assignment"/>
  <xs:field xpath="@employeeId"/>
</xs:keyref>
```

The generated data objects can represent the following XML, even though
`employeeId="999"` is an invalid reference in the original XSD:

```xml
<Company>
  <Employees><Employee id="101"/></Employees>
  <Assignments><Assignment employeeId="999"/></Assignments>
</Company>
```

An external validating XML parser must detect the missing referenced employee.
There is no implicit foreign-key association, cascade deletion, or insertion
restriction. If relationship modeling is ever desired, it requires an explicit
separate design, not silent inference from `xs:keyref`. `xs:unique` is a
**separate** case and presently remains an error in the keyed collection
projection; it is not being changed by this decision.

#### 3.5 Multiple selector element kinds are not automatically projected

```xml
<xs:key name="PersonById">
  <xs:selector xpath="Employee|Contractor"/>
  <xs:field xpath="@id"/>
</xs:key>
```

This is legal XSD, but it selects different element kinds and is **outside the
automatic multi-mapped-list projection**. It must not degenerate to
`AIiMultiMappedList<Object>`.

If the intended data model has a shared person contract, a supported modeling
alternative is to represent both kinds with the *same XML element name* and
`xsi:type` selecting derived XML types:

```xml
<People xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
        xmlns:tns="urn:people">
  <Person id="101" xsi:type="tns:EmployeeType"><Salary>500</Salary></Person>
  <Person id="102" xsi:type="tns:ContractorType"><ContractNumber>C-9</ContractNumber></Person>
</People>
```

The corresponding `Person` element has an abstract base `PersonType`, and
`EmployeeType` / `ContractorType` extend it. An XSD key can then use
`<xs:selector xpath="tns:Person"/>`. This rewrite is **not wire-identical** to
distinct `Employee` and `Contractor` element names, and XSD polymorphic
serialization/runtime support must be verified separately.

#### 4. Collection API and mutation contract

```java
AIiMultiMappedList<Employee> employees = ...;
Map<String, List<Employee>> byCity = employees.mapByKeyType(BY_CITY);
List<Employee> pragueSnapshot = byCity.get("Prague");
byCity.remove("Prague");
```

- `AIiMultiMappedList<V>` extends `List<V>`; its primary list preserves
  insertion/index order. It is **not** an ordered map.
- `mapByKeyType()` returns the **cached live map** for the exact registered
  `AIiKeyDefinition<V,K>` instance.
- Each `Map` value is a **non-backed immutable snapshot** (`List<V>` for Java,
  `tuple[V,...]` for Python). It is not a modifiable insertion route.
- Map `remove(key)` deletes the **whole matching group** from the primary list,
  every other map and all living tracked sublists.
- Map `put`, `putAll`, `compute`, replacement and insertion are unsupported.
- Tracked `subList` does not acquire newly added parent elements, but loses
  elements deleted by any route. Released sublists are weakly referenced.
- Modification of a key-bearing field while its value is stored is a **caller
  contract violation**, analogously to mutable hash-map keys. It is not
  tracked automatically.
- Null keys or duplicate values for a **unique** key definition are rejected
  before the affected list mutation becomes visible.

#### 5. Feature verification gates

| Area | Intended behavior | Current verified level |
|---|---|---|
| Four canonical field roles | Typed, independent of source format | Partial implementation |
| Direct XML `xs:key`, multiple keys | Keyed collection with all index definitions | Python reader regressions |
| Nested XML `xs:field` path | Typed components, nullable intermediate access | Python field-path recognition tests; Java extractor/runtime pending |
| Descendant `xs:selector` (`.//Employee`) | Live aggregated index scoped by ancestor | Design only; must reject unsupported case |
| Union selector (`Employee\|Contractor`) | No automatic projection | Explicitly unsupported by design |
| JSON `additionalProperties` | Typed dynamic values and synthetic key | Canonical reader and interface generation |
| Configurable `_getValue()` | Typed synthetic scalar/array getter | Python-driven Java/Python interface generation tests |
| `patternProperties` | All matching validation constraints, never structural field definitions | Not yet end-to-end; unsupported instances fail explicitly |
| Java/Python source frontend parity | Identical canonical semantics | Incomplete |
| DO/SDO runtime round-trip | Preserve keys, values, choice and XML order | Not yet verified end-to-end |

All generated Java interfaces, records, constants, methods, parameters,
return types and exceptions must have substantive Javadoc; annotate public
Java types with `@author linhart1`. Java and Python parameter/local names
must start with lowercase letters (or underscores where conventions explicitly
require them) and follow each language's selected naming conventions.
Do not manually modify `java.gen` or `python.gen`.

#### Native Java parser parity and unresolved aggregate-key design

The native Java reader now recognizes the same direct keyed shape as Python:

```xml
<xs:element name="Employees">
  <xs:complexType><xs:sequence>
    <xs:element name="Employee" maxOccurs="unbounded">
      <xs:complexType><xs:sequence>
        <xs:element name="Identity" minOccurs="0">
          <xs:complexType><xs:sequence>
            <xs:element name="Code" type="xs:string"/>
          </xs:sequence></xs:complexType>
        </xs:element>
      </xs:sequence></xs:complexType>
    </xs:element>
  </xs:sequence></xs:complexType>
  <xs:key name="ByCode">
    <xs:selector xpath="Employee"/>
    <xs:field xpath="Identity/Code"/>
  </xs:key>
</xs:element>
```

The unprefixed XPath steps above assume **unqualified local elements**. In
a schema declaring `elementFormDefault="qualified"`, use `tns:Employee`
and `tns:Identity/tns:Code` instead. Java and Python frontends reject
namespace mismatches rather than silently mapping by local name.

The distinct descendant-selector case is still outstanding:

```xml
<xs:element name="Company">
  <!-- Company/Department/Employee has its own repeated occurrence. -->
  <xs:key name="AllEmployeeIds">
    <xs:selector xpath=".//Employee"/>
    <xs:field xpath="@id"/>
  </xs:key>
</xs:element>
```

This constraint is scoped to `Company`, not to an individual department.
Preserving it as a live indexed **aggregate** requires tracking modifications
in every nested employee collection and mapping removals to the correct
original parent. A parser that merely records the name cannot claim to have
implemented the corresponding live `AIiMultiMappedList`. Such selectors are currently rejected and not silently flattened.

### Explicit choices and contract compatibility

`x-algites-defscodegen-choice: true` describes a **type-significant,
explicit exclusive choice**. Ordinary JSON Schema `oneOf` is a validation
combinator and does not automatically create a generated union. Every
alternative is an independent named payload property in `properties`; an
inline payload and the selected wrapper must not collide in identity.
Readers and emitters must agree on branch identity regardless of ordering,
and preserve named enum/choice boundaries and shared XML/JSON/YAML types.

Current YAML naming-profile data use tagged alternatives
`NameFragmentsSegmentValue` and `NameFragmentsSegmentReference`. Java and
Python catalog readers also accept the older untagged form where retained
for compatibility. The XML representation uses named alternative elements.
An untagged credential shape such as `{Source: direct_value, Value: abc}`
is not equivalent to a tagged shape
`{DirectValue: {Source: direct_value, Value: abc}}`; real data migration
requires separate assessment and must never log secrets.

Generating named choice branches alone does not establish complete
compatibility with all security configuration schemas. Inherited XML keys,
`xs:choice` and JSON/YAML `additionalProperties` can create incompatible
`AIiMultiMappedList` type arguments. Unifying arbitrary XML content into a
MAP projection is deliberately deferred. Never bypass a type conflict with
`Object`/`Any` or by hand-editing generated sources.

### Element-scoped XSD keys on a shared TYPE

`xs:key` and `xs:unique` **do not change a data type's identity**.
In the following schema, both XML elements refer to `common:Entries`,
but `ByName` is defined only for an occurrence beneath `Keyed`:

```xml
<xs:element name="Keyed" type="common:Entries">
  <xs:key name="ByName">
    <xs:selector xpath="Entry"/>
    <xs:field xpath="@name"/>
  </xs:key>
</xs:element>
<xs:element name="Unkeyed" type="common:Entries"/>
```

- The canonical model retains one shared `TYPE`, two element references,
  and the scoped key declaration on `ELEMENT.key_definitions`.
- The Java read-only `getKeyed()` contract carries
  `@AIaDataObjectListKeyDefinition(name = CONST.KEY_ID___BY_NAME,
  selector = "Entry", fields = {CONST.DATA_FIELD_NAME___NAME})`;
  Python stores the same scope under `__scoped_key_definitions__['Keyed']`.
- The shared `Entries.getEntryList()` returns
  `AIiMultiMappedList<? extends Entry>`. For `Unkeyed`, the effective key
  collection is empty and duplicate entry names are allowed. `Keyed`
  activates `ByName` on its own list and rejects duplicate names.
- The rule applies to local and `xs:import` types. SDO does not reinterpret
  XSD; Java forwards `selector`, Python consumes read-only metadata.
- Only one directly repeated child list per scoped key is supported.
  Multi-list XPath selectors and `xs:keyref` are not live-index contracts.
  A locally declared key must not cause a synthetic copy of the TYPE.

The explicit choice model defines `NameFragmentsSegmentValueContent` as
a named `CHOICE` type and `NameFragmentsSegmentValue.Content` as a required
property in all three formats. `NameRegexp` is also a named type. The outer
XML `Content` element is part of the agreed schema, not an emitter invention.
Repeated named entries such as `NameConvention`, `Rule`, and
`VariableConvention` use named XSD types and explicit `$defs` references
in JSON/YAML. XML `xs:key` remains scoped to the element occurrence;
JSON/YAML key metadata is declared on `array/items` and must produce
matching canonical index semantics.

Full Gradle/source-dependency bootstrap verification is separate from a direct successful native Defs CLI invocation.

### Shared key definitions and collection getter names

Defs Codegen publishes read-only DataObject contracts. The Common naming
role `list_getter` specifies repeated `COLLECTION` getters for both languages;
the Algites convention is `get` + `UpperCamelCase(field name)` + `List`.
For example `<xs:element name="rule" maxOccurs="unbounded"/>` produces
`getRuleList()`. This composition is configured in Common, not hardcoded
in Defs or SDO. SDO inherits that method identity and provides its live
writable collection getter without generating `setRuleList(...)`.
The external `fieldName="rule"` remains independent of method naming.

Emit `AIiMultiMappedList<? extends T>` only when a supported index
is available. For XMLDEFS, an `xs:key`/`xs:unique` selector must select
immediate items from exactly one repeated list, and each `xs:field` must be
type-resolvable on the selected item. Unsupported selectors must produce a
source-located **WARNING** and an ordinary list without that index; neither
this fallback nor schema parsing implies full XSD identity validation.

Java `@AIaDataObjectListKeyDefinition` and Python
`__key_definitions__` carry schema-neutral key metadata. Defs emits stable
`CONST` identifiers for index definitions **and referenced field names**.
For JSON/YAML keyed object maps, any list projection must preserve the
synthetic `_getKey()` / `_getValue()` model without changing the serialized
map shape. SDO consumes these metadata and does not parse source schemas.

The independent SDO generator supplies live lazy collections and omits
public setters for `COLLECTION`/`MAP`, as specified in the
[SDO Codegen reference](../sdocodegen/SDO-CODEGEN-REFERENCE.md).
Existing `AIiMultiMappedList` contracts require key values to remain
immutable after insertion; mutation tracking for previously inserted key
fields is not part of this API.

## Schema dialects and vocabulary

### Explicit JSON/YAML document-root name (`x-algites-defscodegen-root-type-name`)

Defs Codegen normally obtains the root type name from the versioned source
filename through the selected naming profile; `title` and `description` are
not naming sources. The optional top-level annotation
`x-algites-defscodegen-root-type-name` is available when the generated
root contract intentionally needs a different name. Its value must match
`^[A-Za-z_][A-Za-z0-9_]*$` and applies **only** to the document root, not to
standalone `$defs` or `definitions` types or to serialized property names.

```json
{
  "$schema": "https://defs.dev.algites.eu/api/jsonmetadefs/eu/algites/tool/codegen/defs/jsonmetadef/2020-12/dialect_1.jsonmetadef.schema.json",
  "$id": "https://example.org/credential-config_1.jsondef.schema.json",
  "x-algites-defscodegen-root-type-name": "CredentialDocument",
  "type": "object",
  "properties": {"Profile": {"type": "array", "items": {"type": "object"}}}
}
```

Prefer the ordinary naming profile or an explicit named definition in `$defs`
when possible. For example, `credential-document_1.jsondef.schema.json`
can declare `$defs.CredentialDocument` and use a root
`"$ref": "#/$defs/CredentialDocument"`, requiring no override. The canonical
frontend must treat this direct root alias as one named type rather than
emitting a duplicate root declaration. The keyword is defined by every
version-specific Defs Codegen vocabulary; it does not belong to Algites
Common Defs Identity Vocabulary.

### JSON Schema dialects and their coverage

This independent, data-only artifact publishes one semantic Algites Defs Codegen
vocabulary specification (`vocabulary_1.md`) and **draft-specific** metadata for
all supported historical JSON Schema syntax families:

| Schema dialect directory | Base specification | `$vocabulary` available? | Algites keyword syntax |
| --- | --- | --- | --- |
| `draft-03` | JSON Schema Draft-03 | No | Draft-03 compatible extension |
| `draft-04` | JSON Schema Draft-04 (also Draft-05, which has no new meta-schema) | No | Draft-04 compatible extension |
| `draft-06` | JSON Schema Draft-06 | No | Draft-06 compatible extension |
| `draft-07` | JSON Schema Draft-07 | No | Draft-07 compatible extension |
| `2019-09` | JSON Schema Draft 2019-09 | Yes | 2019-09 vocabulary meta-schema |
| `2020-12` | JSON Schema Draft 2020-12 | Yes | 2020-12 vocabulary meta-schema |

All directories contain `vocabulary_1.jsonmetadef.schema.json` and
`dialect_1.jsonmetadef.schema.json`, each with a publication `.meta.yml` sidecar.
Every dialect is versioned independently, while the **meaning** of the two
custom keywords is specified once in `vocabulary_1.md`.

#### Draft-03 through Draft-07 dialect contracts

Draft-03 through Draft-07 have **no `$vocabulary` mechanism**. Their combined
Algites dialects are therefore draft-correct extended meta-schemas, not
implementations of modern JSON Schema vocabularies. They preserve the official
meta-schema's recursive structure, with an updated `id`/`$id` and references
to the sibling vocabulary keyword-shape meta-schema. This is necessary to
validate annotations inside nested `properties`, `items`, etc.; a plain `allOf`
combining an external official meta-schema and a keyword schema would validate
only root-level annotations. The base meta-schema is therefore embedded under an immutable `$id`/`id` (with no changed standard keyword
rules), while the Algites keyword syntax remains in its separately maintained
file. Draft-03 uses its historical boolean property-level `required` syntax.

Draft-05 was a clarification of Draft-04 and did not introduce a separate
meta-schema. Draft-00 through Draft-02 are historical pre-Draft-03 proposals
not implemented by this artifact. Adding a dialect resource for a draft **does
not** mean the current Defs Codegen source readers support that entire draft.
In particular, recursive URI identifiers, tuple array representations and
Draft-03's `type`/`extends` features need separate, tested reader adapters.

#### Modern dialects

The 2019-09 and 2020-12 dialects declare standard vocabularies and the optional
Algites Defs Codegen vocabulary (`false` in `$vocabulary`). Their dialect
meta-schemas combine standard keyword metaschemas with the corresponding
Algites vocabulary syntax metaschema via `allOf`. The standard JSON Schema
`$schema` keyword is reused, not redefined.

#### Publication and integration

The artifact is independent of the Java/Python generators and contains only
schema resources and documentation. It is not intended as a business-object
input to Defs/SDO generation. The current bootstrap and Builder configuration
still need explicit support for the `jsonmetadefs` source kind before the
resources can be published to the schema site; no public deployment is implied.

### Published Algites Defs vocabulary

The published `vocabulary_1.md` has a versioned public schema identity.
It is a schema resource, not a disposable implementation note; changes to
public meanings or vocabulary names require schema-version discipline.

Vocabulary identifier: `https://defs.dev.algites.eu/api/jsonmetadefs/eu/algites/tool/codegen/defs/jsonmetadef/vocabulary_1.md`

This version defines a static source-contract **generation vocabulary**, not a JSON instance-validation vocabulary. Implementations that do not support it may still validate input instances against the standard JSON Schema constraints. The vocabulary is optional in the advertised dialects (`false` in `$vocabulary`); an Algites Defs Codegen implementation requires support for it when generating the corresponding constructs.

#### `x-algites-defscodegen-extends`

The keyword applies only to a named object schema (not a scalar, array, anonymous validation branch or map entry). Its value is a non-empty ordered array of distinct URI references to **named object contracts**. The order is significant for deterministic API emission, not for JSON Schema instance evaluation. Each reference is resolved using the current schema's base URI and normal JSON Schema resource identification, including local fragment identifiers. The generated read-only contract directly inherits all referenced contracts; mutable contracts retain the corresponding compatible hierarchy. Concrete SDO implementations MUST inherit directly from the format-specific SmartDataObject base, not other generated concrete implementations.

A missing or non-object parent, inheritance cycle, or incompatible inherited methods is an error. The presence or absence of `allOf` or other validation rules does not determine generated inheritance. When no direct validation reference to an explicitly declared parent is found, a tool MAY emit a warning recommending validation of that parent's schema; this is not a semantic equivalence check.

#### `x-algites-defscodegen-choice`

In addition to the whole-object `true` form, the object-valued form maps logical
embedded group names to ordered arrays of distinct sibling property names.
Each group projects to an optional `EMBEDDED` field of a nominal `CHOICE` type.
For example, `{"TechnologyKindsSelection": ["TechnologyKinds", "TechnologyKindIds"]}`
keeps both wire property names at the containing object's level. The group name
is used only in the object model; standard validation rules remain independent.
An explicitly named embedded group uses that name as its nominal type name,
just as a named XSD group does. Anonymous groups and individual anonymous
choice variants continue to use the configured synthetic naming conventions.
Conflicting explicit names retain scope-specific identities and are resolved by
the semantic name conflict policy.
See the vocabulary specification for cross-property restrictions and examples.


The value `true` marks a JSON object schema
as an **exclusive named-choice data type**. The alternatives are the direct
entries of the same schema's **`properties`**. Each property name is the stable
alternative identity; its value schema defines the alternative's payload type.

For JSON Schema Draft-04 and newer, the source MUST explicitly declare
`type: object`, `minProperties: 1`, `maxProperties: 1`, and
`additionalProperties: false`, and MUST provide at least two `properties`.
It MUST NOT use `required` or `patternProperties` on the choice itself.
These standard keywords provide independent, portable validation of exactly
one named alternative even when a third-party JSON Schema validator does not
recognize Algites metadata. **The structural type is derived solely from the
marker and `properties`; these constraints do not synthesize data structures.**

For example (JSON Schema 2020-12):

```json
{
  "$defs": {
    "ConfigurationValueType": {
      "type": "object",
      "x-algites-defscodegen-choice": true,
      "properties": {
        "StringValue": {"type": "string"},
        "IntegerValue": {"type": "integer"},
        "BooleanValue": {"type": "boolean"}
      },
      "minProperties": 1,
      "maxProperties": 1,
      "additionalProperties": false
    }
  }
}
```

The accepted instance is `{"StringValue": "hello"}` or
`{"IntegerValue": 42}`, but not two alternatives simultaneously, and not
an unrecognized property. A repeated JSON object member is not a second map
entry and SHOULD be rejected before JSON Schema validation.

The marker may declare a structural choice at the source schema root and in
`$defs` / `definitions`, `properties`, `patternProperties`, `additionalProperties`,
`items`, `prefixItems` (2020-12), and positional legacy `items` or
`additionalItems` where permitted by the corresponding draft. It MUST NOT
**declare a new choice** in validation-only positions: `allOf`, `anyOf`,
`oneOf`, `not`, `if`, `then`, `else`, `contains`, `dependentSchemas`, or their
validation-only counterparts. Referencing an already-declared named type from a
validation constraint is allowed; defining the type there is not.

The historical Draft-03 metaschema lacks standard `minProperties` and
`maxProperties`: its annotation syntax can be recognized, but **standard
third-party Draft-03 validators cannot enforce the same exclusive-choice
contract**. Draft-03 uses draft-specific object-keyword syntax, so support for
this structural extension does not imply cross-validator conformance.

**Generated CHOICE implementation and SDO boundary:** The read-only Java
choice contract is a `sealed interface`, and its alternatives are immutable
`record` classes generated directly into the same Java package/module as that
interface (as required by Java sealing rules). Python emits immutable
`@final` / `@dataclass(frozen=True)` alternatives. A CHOICE is **not** a
mutable SmartDataObject: SDO Codegen must not generate a mutable interface or
concrete SDO implementation for the choice or its variants. Its payload can
be a separately generated mutable DataObject; callers replace the whole
choice value to select another alternative. The bootstrap must import these
Defs-generated variants from the active generated namespace; they are not
ordinary generated SDO implementation classes. In particular, the canonical
`Structure`, `ElementListChild`, and `TypeContent` alternatives use this
representation. This contract is independent of whether the source schema
uses XSD `xs:choice` or `x-algites-defscodegen-choice` in JSONDEFS/YAMLDEFS.

The legacy `alternatives` URI-string list is not a separate supported syntax; embedded groups refer to actual sibling property names. `oneOf` remains an independent validation applicator and does not
define generated choice interfaces. A repeated or composite choice is modeled
explicitly as an array of choice elements, not as `maxProperties: 2`.

**Serialized choice representation:** Choices whose alternatives are
whole objects now require a named wrapper property in serialized JSON/YAML.
For example, the source object `{"Source":"direct_value", "Value":"abc"}`
uses the tagged representation `{"DirectValue":{"Source":"direct_value","Value":"abc"}}`.
Applications consuming the older untagged instance representation must adapt; XML/JSON common
contract compatibility requires an independent projection review. Neither the
vocabulary update nor the marker itself implements that projection.

#### Compatibility and publication

One semantic vocabulary URI is shared across dialect-specific vocabulary keyword meta-schemas for JSON Schema 2019-09 and 2020-12. For Draft-03, Draft-04, Draft-06, and Draft-07, the same semantics are expressed as proprietary annotations in extended, version-specific meta-schemas. These historical dialects lack `$vocabulary`; the corresponding `vocabulary_1.jsonmetadef.schema.json` resources validate keyword syntax, while `dialect_1.jsonmetadef.schema.json` preserves the published standard metaschema’s recursive validation rules and references the keyword definitions. Draft-05 shares the Draft-04 metaschema (no distinct dialect resource). The keyword meta-schemas describe JSON syntax only; the semantic requirements above must be implemented and tested by consuming tools. Older drafts without `$vocabulary` may use these `x-` keywords as proprietary annotations with separately documented support, but they MUST NOT be described as implementing the 2019-09/2020-12 `$vocabulary` mechanism.

The versioned public identifiers are immutable after stable publication. In the 1.1-SNAPSHOT development sources the version-1 resource may change; before a stable release, publish a version-2 identifier rather than silently modifying a previously published immutable version. Schema-sidecar `GlobalPublicationPathId` values are deployment metadata only, not a substitute for `$id`. This artifact is data-only and must never be treated as a JSONDEFS/YAMLDEFS business-object definition by the Defs/SDO generator.

### Dialect integration and publication

Both Defs frontends use explicit-only structural handling for the two Algites metadata keywords. Dialect resources include historical JSON Schema versions and offline validation tests, but the presence of these resources **does not prove** a complete Gradle bootstrap, a deployed public vocabulary, or full legacy-draft reader support.

##### Deployment prerequisites and external integrations

1. Add generic `jsonmetadefs` SourceKind support to Modustro Builder **1.1 in `pub.pltf.Modustro`** (including its Gradle plugin and local bootstrap regression tests), rather than editing the existing Builder 1.0 scripts as a permanent substitute.
2. Complete integration and regression testing of explicit `x-algites-defscodegen-extends` and `x-algites-defscodegen-choice` semantics in both Java and Python Defs frontends and canonical merger. Never infer fields, generated inheritance or choice types from the standard validation combinators. Preserve validation independently. Adding legacy metaschemas is not equivalent to implementing legacy input dialect readers.
3. Build and migrate `pub.tool.General` and `pub.lib.General` before proceeding to other repos; fix the corresponding XSD types without falling back to `xs:anyType` for required structured data.
4. Verify resource-only artifact packaging and staged public URLs for all six meta-schema dialect families and Markdown vocabulary. Publish only after Builder 1.1's local generation, staging and integration tests pass.
5. Switch individual `settings.gradle.kts` to the tested Builder 1.1; switch GitHub Actions workflows **last**, once Builder 1.1 is used everywhere required.

The current universal bootstrap does not deploy to Scaleway and does not yet recognize `jsonmetadefs` as a canonical definition kind. The stable `$id` values in the current sources are **proposed** public identifiers, not claims of deployment.

## Java/Python parity and tests



### Native implementation equivalence and verification gates

These verification conditions apply to the current canonical backends; results for an archived generator do not establish equivalence of the new implementations.

The Java and Python Defs Codegen implementations must implement **the same
canonical pipeline**. Their differences should be implementation-language
syntax and unavoidable runtime concerns, never alternative rules for schema
identity, source-name parsing, or emitted Java/Python declarations.

#### Runtime architecture

1. Read the explicitly selected source naming catalog and profile.
2. Match the complete input filename using `file_name_stem` and
   `file_name_suffix` to determine the local root name. Never guess from
   underscores, a Javadoc comment, a generated type name or schema `title`.
3. Derive each local `type_name` using the catalog rules; keep XML QName or
   JSON URI/pointer identity separate from that name. Propagate the source
   version into every named or synthetic canonical declaration, including
   inline enums, object members, list entries and choice alternatives.
   The version comes from the resolved schema identity, not from the filename
   or a separate version attribute.
   Different input files in one invocation may have different versions.
4. Build the format-neutral canonical model and resolve references.
5. Emit and compare complete Java/Python contract sets. The current
   structural/lexical output requirements apply independently to each native
   generator.

For example `common-naming-conventions_1.jsondef.schema.json` and
`common-naming-conventions_1.yamldef.schema.json` map to the same local
`CommonNamingConventions` type and one `AIigCommonNamingConventions_1` in
Java/Python, while retaining independent JSON and YAML metadata. The
schema's `title` may differ without affecting naming. Explicit `$defs` and
named XSD types use their own local declarations rather than the source
filename. The schema identity version governs every declaration from its source,
including `Origin.SYNTHETIC` types. A synthetic enum from a version 1
source must merge with its corresponding XML enum at version 1, not silently
default to another version.

Source versions are never recovered from Javadoc or final type names.
The value must travel through the source naming profile, canonical model and
emitter. The obsolete `x-algites-schema-version` extension does not override
identity resolution. Enum merging cannot suppress missing
or incompatible versions.

Conflicting version declarations or distinct versions of the same
canonical symbol are errors with source diagnostics, not a reason to assume
an implicit version `1`.

#### One shared read-only interface with independent format metadata

For one logical `TYPE`, Defs Codegen emits **one** `AIigXxx` read-only
interface according to the selected Common naming convention in both
languages. Separate XML/JSON/YAML technology-specific descendants are not
required. Named enums remain separate value types.

```java
@AIaDataObject(description = "Example")
@AIaDataObjectJsonSchema(schemaId = "urn:example:json",
    schemaVersion = 3, schemaUrl = "https://defs.dev.algites.eu/api/jsondefs/example_3.jsondef.schema.json")
@AIaDataObjectYamlSchema(schemaId = "urn:example:yaml",
    schemaVersion = 7, schemaUrl = "https://defs.dev.algites.eu/api/yamldefs/example_7.yamldef.schema.json")
@AIaDataObjectXmlSchema(definitionKind = AInXmlObjectDefinitionKind.TYPE,
    namespace = "urn:example:xml", namespaceLocalName = "Example")
public interface AIigExample_1 extends AIiDataObject { /* common getters */ }
```

Schema IDs, versions and URLs are **never compared across formats**.
Each source format retains its independent schema identity. Where
compatibility annotations coexist with current declarations, no changed
identity in one format should overwrite another format's metadata.

Common getters retain compatible structural types; their XML QName
metadata may be attached to those same getters. Incompatible source-format
field definitions require a documented diagnostic rather than whichever
input happened to be processed last. Compiler-only `*.gen.boot` ABI seeds and
archived backends do not define the public contract.

#### Shared enums from XMLDEFS, JSONDEFS and YAMLDEFS

When independently declared enums are intended to denote one externally
referenced type, their **local type names** must agree: XSD
`xs:simpleType/@name` versus the JSON/YAML name derived from the explicit
source naming profile. For example `defscodegen-structure-kind_1` maps to
`DefscodegenStructureKind`, not `DefsCodegenStructureKind`. Identical enum
values alone cannot make incompatible getter types interchangeable.

A named enum is **one shared value type** such as `AIngElementKind_1`.
Its provenance may include XMLDEFS, JSONDEFS and YAMLDEFS source
representations; different documentation text, schema IDs, schema URLs and
XML QNames do not necessarily mean different enum types.

When two sources map to the same enum output path, both native CLIs
compare the **actual generated enum contract**, not byte-identical
Javadocs/docstrings. Differences may be limited to comments and the
`CANONICAL_SOURCE_ID`/`CANONICAL_SOURCE_RESOURCE` provenance of the chosen
representation. Enum values, serialized codes, methods, constants and
versions must match. Conflicts report the output path and source identities
rather than overwriting one definition.

Primary representation selection is deterministic and independent of
input order. Other equivalent sources are recorded as `Equivalent enum
schema` when a physical schema path is known, or `Equivalent schema
identity` when only a canonical identifier and version are available.
Do not invent missing resource paths. Java/Python canonical emitters preserve
`Canonical identity` and version in enum documentation. Emit an identical
enum once; do not create duplicate declarations or synthetic provenance.

External XML parents are matched through the independent
`@AIaDataObjectXmlSchema` / `__xml_schema__` identity (`definitionKind=TYPE`,
`namespace`, `namespaceLocalName`), not through generic `AIaDataObject`
`schemaId`. JSON/YAML use their own schema annotations. This maintains
independence between Defs and SDO Codegen.

4. Build the canonical, format-neutral definition and resolve references.
5. Generate the requested Java **and** Python sources via each native generator;
   check the complete file set and exact lexical content apart from whitespace.

`AIcDeclaredTypeIdentity.java` and `aic_declared_type_identity.py` implement
stage 3 with the same validation and round-trip checks. The JVM schema reader
and repository binding generator both use the Java helper for named `$defs`;
the XML frontend uses it for global XSD types.

#### Mandatory parity tests

`AItcGeneratorImplementationParityTest.java` is a TestNG class under
`src/develop/java`. It invokes the corresponding Python native generator
with the JVM test classpath and compares emitted Java/Python contracts.
It must not depend on removed legacy `defs.old` imports.

- Each native generator independently runs the *same* declarative repository
  manifest with both `java` and `python` outputs enabled.
- Generated manifest results and every generated path must match. It is not
  sufficient for a single target language, one file, or an empty result to pass.
- Java and Python contents are token-compared, preserving syntax, declarations,
  string literals, comments, indentation structure, and statement boundaries.
  Whitespace-only differences are tolerated.
- `--check` mode is exercised for both generators; an intentionally deleted
  generated file must make both checkers fail.
- A second layer independently generates 30 first-stage fixtures: three schema
  formats, two target languages, five source schemata. These include real
  examples of nested types, scalars, enum values, collections, restrictions and
  cross-schema references.
- The parity-specific XSD fixtures `parity-supported` and
  `parity-supported-builtins` use typed replacements for `xs:anyType` and
  `xs:anySimpleType`, which the current frontend intentionally rejects.
  The unconstrained `parity-builtins` and `parity-root` three-format
  fixtures are retained in `impl/src/develop/examples/` for negative and
  semantic tests. They are deliberately outside the immediate build-source
  input directories `impl/src/develop/{jsondefs,yamldefs,xmldefs}`; those
  directories are scanned recursively by the bootstrap. Moving the fixtures
  below `examples` leaves their original semantics intact while excluding
  them from bootstrap generation. The supported positive root scenario is
  `parity-supported`, not the original unconstrained `parity-root`.
  Earlier develop-only parity fixtures contained the artificial
  `x-test-xsd-type` marker. It has been removed from the fixtures because
  it does not belong to the Algites schema vocabulary. The historical
  `x-modustro-datatype` hint remains on certain test-only scalar fields
  because the `.old` frontend currently consumes it; it is not an
  agreed public vocabulary keyword. Neither hint is required for the
  unconstrained `anyType` or `anySimpleType` negative fixtures.
- `AItcDeclaredTypeIdentityTest.java` and the existing Python named-type tests
  also verify canonical source-name mapping and rejection of malformed names.

On a properly configured Modustro/Gradle build, `check` is expected to run the
normal Java and Python verification tasks. JVM parity tests require the resolved
`MODUSTRO_ARTIFACT_DIRECTORY`, `MODUSTRO_PYTHON_TEST_EXECUTABLE`, and
`MODUSTRO_PYTHON_TEST_PATH` values supplied by the Gradle test configuration.
Missing inputs fail the test rather than silently disabling parity.

#### Automated parity checks

- `test_java_python_contract_equivalence.py` compares emitted Java/Python
  getters, type signatures, DataObject annotations and independent format
  identities for representative schemas.
- `test_schema_parity.py` uses the canonical frontend, not `defs.old`, and
  verifies XML/JSON/YAML merge and source order.
- Canonical emitter and identity tests cover provenance, errors, and
  deterministic naming.
- Java parity cases are TestNG tests invoked by the Gradle `test` lifecycle;
  Python uses pytest. Passing targeted tests does not replace a complete
  installed-dependency bootstrap.

#### Still requiring a full installed-dependency run

Parity of the complete repository generator cannot be certified until the
Gradle TestNG integration executes with all JVM dependencies. In particular,
compare keyed common interfaces, specialized XML projections, synthetic
namespace contracts, and generated import resolution. Keep deviations visible
in the comparison; do not make the normalizers semantically permissive.

### Scalar type and three-format equivalence

Test-only cross-format fixtures reside in `impl/src/develop/examples/`
under the `xmldefs`, `jsondefs`, and `yamldefs` subdirectories.
They are excluded from root-level bootstrap code generation; tests load
them explicitly and retain their relative references.

The develop fixtures have distinct roles: the `parity-supported` root and
`parity-supported-builtins` exercise currently supported generation; the
unconstrained `parity-root` and `parity-builtins` are retained separately
under `impl/src/develop/examples/` to exercise rejected XML constructs.
The supported root refers to `parity-child`, which refers to `parity-leaf`.
It also exercises object collections, enums, optional and nullable fields,
scalar collections and basic facets. The first two schema source kinds use
JSON Schema serialization for YAMLDEFS and JSONDEFS; XMLDEFS uses XSD.
The supported root still exposes known parity differences for nullable
values and anonymous XML object types; do not report full three-format
structural equivalence until those tests pass.
The original-semantics `parity-builtins` fixtures in `impl/src/develop/examples/parity-builtins/`
cover all XSD 1.0 built-in datatype families, including the three built-in
list types and `anySimpleType`/`anyType` (46 fields). These test the intentionally
unsupported unconstrained forms. The positive cross-language and cross-format
bootstrap-compatible fixture is `parity-supported-builtins` (46 fields), with
typed stand-ins for the two unsupported cases.

Both Java and Python generator implementations test all three frontends and both
output languages. Comparisons normalize only source identity, resource and source
kind, retaining documentation and every represented constraint. Separate tests
compile generated Java and execute generated Python, checking nested references,
large integers, decimal precision, numeric boundaries, string lengths/patterns,
inline enums, binary content, calendars and missing-versus-null values. The Java
suite also checks fixture XSD validity with the platform SchemaFactory.

#### Exact representations

| Schema family | Java output | Python output |
| --- | --- | --- |
| integer and integer subtypes | BigInteger with subtype bounds | int with subtype bounds |
| decimal / JSON number | BigDecimal | Decimal |
| float / double | Float / Double | float; float conversion rounds to binary32 |
| date/time and partial calendars | XMLGregorianCalendar | lexical calendar value with exact year/fraction/timezone |
| duration | javax.xml.datatype.Duration | lexical calendar duration |
| hexBinary / base64Binary | byte[] | bytes |
| scalar strings and QName families | String with retained datatype metadata | str with retained datatype metadata |
| lists | List of the item type | tuple of the item type |

`x-modustro-datatype` carries XSD datatype identity when JSON Schema has no exact
native equivalent (float/double, partial calendars, QName, integer subtypes).
Standard `format` and `contentEncoding` annotations also select the relevant
scalar representation. Standard minimum/maximum/exclusive bounds, string length,
pattern and scalar enum facets are retained and enforced by generated classes.

For exact JSON numbers in applications, use `json.loads(text, parse_float=Decimal)`;
precision already lost by a floating-point JSON parser cannot be reconstructed.
`to_mapping()` deliberately retains Decimal values; use a Decimal-aware JSON
serializer. Java callers now pass BigInteger/BigDecimal where generated records
previously used Long/Double. Existing handwritten Intf property constructors
remain available; new constraint components extend the canonical model API.
Scalar roots generate a typed `value` component instead of an empty record.

#### Scope

This is type-preserving generation with basic scalar validation, not a complete
XSD/JSON Schema document validator. The canonical model does not retain inline
object field contracts, arbitrary unions, XSD choices, identity constraints,
attributes, namespace bindings for QName values, totalDigits/fractionDigits or
all XML string normalization and lexical restrictions. Use a schema validator
when full document validation is required. Patterns in the parity fixtures use
the common Java/Python/XSD subset; arbitrary regex dialects are not equivalent.
JSON Schema `format` has annotation semantics by default; the generated calendar
representation follows the explicit XSD datatype family, not every format
assertion rule. Source APIs do not parse XML instance documents.

No new runtime dependency on pub.lib.General is introduced. The Python scalar
support is embedded into generated modules; Java uses the JDK's math and XML
APIs. The runtime resource and its Python source copy must remain byte-identical.

### Verification gates for neutral contracts and language parity

`devops/bootstrap-tests/test_contract_architecture_audit.py` enforces
common DataObject contracts, format annotations, read-only/writable role
separation, and absence of obsolete technology-specific projections.
The audit complements codegen and runtime integration tests.

The automated audit checks:

- Common `@AIaDataObjectField` declarations belong to neutral `AIig*` contracts.
- One read-only interface represents one canonical logical type across formats.
- JSON/YAML schema IDs and XML QNames remain independent.
- SDO-generated writable interfaces and concrete implementations inherit the
  correct read-only roles and do not reimplement source schema parsing.
- Generated public getters remain typed, and no obsolete format-specific
  DataObject superinterface appears.

**Execution:** run the architecture tests from the `pub.tool.General` root with the sibling `pub.lib.General` checkout available.

```sh
PYTHONDONTWRITEBYTECODE=1 python3 -m pytest -q \
    devops/bootstrap-tests/test_contract_architecture_audit.py
```

A failing verification test is a real finding, not an invitation to
skip or relax it. Resolve a regression in the generator, schema contract,
artifact dependencies or test fixtures as appropriate. Do not edit
`*.gen` source trees manually to turn the test green.

The three-format integration suite under
`generators/code/defscodegen/impl/src/develop` validates one shared
read-only Java/Python contract from XMLDEFS, JSONDEFS and YAMLDEFS and
its consumption by the independent SDO generator. Execution in a fully
installed dependency environment remains a separate gate.

For a fully isolated source bootstrap of both repositories, use
`devops/bootstrap-tests/verify_full_source_bootstrap.py` and inspect the
published source and test outputs. A single-stage fixture or classpath-only
smoke test cannot establish complete source bootstrap compatibility.

```sh
PYTHONDONTWRITEBYTECODE=1 python3 \
    devops/bootstrap-tests/verify_full_bootstrap.py \
    --output build/run/bootstrap/full-verification \
    --timeout-seconds 900 --dependency-mode source
```

The source-bootstrap verifier prepares isolated copies of both
repositories, runs the selected generation and build phases, compares
resulting artifacts, and validates that generated files are reproducible.
Missing external build dependencies must be reported explicitly rather
than hidden by broad test exclusions.

## Constraints and publication

**Canonical-backend limits:** arbitrary `patternProperties`, unrestricted
`anyOf`/unsupported unions, untyped dynamic JSON/YAML properties, complex
XML `xs:choice` particles, unsupported XPath selectors, and certain indexed
MAP combinations must fail or produce the defined source-located warning.
The generator must not substitute generic `Object`/`Any` for unresolved
typed public output. Complete schema-validation coverage is not implied.

A complete source-dependency build must verify transitional canonical
Java model implementation compatibility, generated model ABI, independent
Java/Python execution, and real consumer compilation. Internal adapter
replacements are not license to edit generated `*.gen`/`*.gen.boot` by hand.

Regression tests cover the canonical frontend, merger/linker, generated
contract types, XML scoped keys and choice handling, JSON/YAML extensions,
output lifecycle and deterministic diagnostics. Run Java tests with TestNG
through Gradle and Python tests with pytest; then perform end-to-end
bootstrap/source-dependency validation.

Maintain this reference whenever source schema syntax, emitted public API,
CLI configuration, supported features or diagnostics change. Keep temporary
implementation logs outside the normative reference.

### Universal bootstrap invocation

`devops/bootstrap/generate_sources.py` assembles qualified CLI arguments
and invokes the public canonical Defs and independent SDO entry points.
Both languages use the same option contracts; source generation happens
through the configured bootstrap phases, not by importing an archived
implementation. Output ownership remains generator-specific.

The following validation switch applies to both Codegen CLIs and both target languages:

```sh
bash devops/bootstrap/bootstrap.sh --prepare-only \
  --codegen-validate-one-input-at-a-time-only=false
```

The default is **`false`**. Within one invocation the CLI walks all
selected source inputs and accumulates independent validation failures;
when `true`, it stops at the first source error. Structural failures that
prevent trustworthy further parsing may still terminate immediately.
Error collection does not permit partial publication of invalid outputs.


Batch diagnostics use **`[x/n] (a/b)`**: `x/n` is the position in the
full batch, `a/b` is the position among messages for the same source.
Diagnostics identify source paths, schema pointers and severity whenever
available. Independently invoked artifacts form separate batches; a
bootstrap spanning multiple artifacts is not one atomic validation run.

**Format projection constraint.** The canonical CLI must not silently
choose a format-specific declaration when incompatible XML/JSON/YAML
signatures map to one getter. An explicit semantic error must identify the
field and the source representations. Shared read-only contracts require
consistent structural types and independently preserved format metadata.

The universal bootstrap selects the canonical Defs CLI and propagates
source roots, dependency artifacts, naming catalogs and output options.
Compiler ABI seeding is a bootstrap concern, not an alternative public
source-code generation API. No generator must import `defs.old`.

Schema errors from the canonical frontend include the source filename
and available path/pointer context. The CLI must fail without claiming to
have produced a usable partial contract. Diagnostics should distinguish
unsupported syntax, incompatible merged types and missing dependencies.

### Severity-aware diagnostic collection

Defs and SDO Codegen use a shared Java/Python diagnostic taxonomy:
`DEBUG`, `INFO`, `WARNING`, `ERROR`. Diagnostics preserve their source
file, pointer/position and original message, are grouped deterministically
by severity, and include batch/source counters `[x/n] (a/b)`. The
`--stop-on-first-error` behavior must not discard independent warnings
collected before the error. Structured diagnostics are part of CLI behavior,
not free-form bootstrap log scraping.


### Named map indexes across XMLDEFS, JSONDEFS and YAMLDEFS (1.1-SNAPSHOT)

`x-algites-defscodegen-key` is a schema metadata keyword for either a typed
object map (`additionalProperties` with a value schema) or a typed homogeneous
array (`items` with object fields, including a required scalar/enum key). The
value must have exactly two nonempty string members:

```json
"x-algites-defscodegen-key": {
  "id": "UniqueStructureRoles",
  "field-name": "kind"
}
```

The `id` is copied from the corresponding `xs:key/@name`; `field-name` is
copied from the single `xs:field/@xpath`, without its attribute-marker `@`.
For a JSON/YAML map, the logical field replaces the naming-profile fallback
`multi_mapped_list_key_synthetic_getter`; without the keyword the configured
synthetic getter remains the default. `propertyNames` must continue to reference
the named enum schema: this establishes the key's **type** independently of
its source-format representation as a JSON object-property name. XML identity
constraints and JSON/YAML map metadata both use the generic Java annotations
`AIaDataObjectListKeyDefinition` / `AIaDataObjectListKeyDefinitions` in `eu.algites.lib.data.dataobject`.
Their Java constant references are `CONST.KEY_ID___<NAME>` and
`CONST.DATA_FIELD_NAME___<FIELD>` (with normalization through the naming catalog).
The canonical emitter preserves schema paths in the index annotations. For
each ordinary field the nested constant container exposes both its data name
(the schema name) and its semantic name (the SDO metadata field name derived
from the actual generated getter). For example, a schema field `Scores`
with `getScoresList()` has `DATA_FIELD_NAME___SCORES = "Scores"` and
`SEMANTIC_FIELD_NAME___SCORES_LIST = "ScoresList"`. Use the latter for
`getRawValue`, `getEffectiveValue` and other semantic SDO operations, and
the former for serialized data and schema-index declarations. Both names
are generated even when their values coincide. The obsolete undifferentiated
role and constants are not emitted.

**New canonical backend (supported subset).** Both the native Java and Python
frontends lower an explicitly keyed, **homogeneous** JSONDEFS/YAMLDEFS object
map or item-object array into the existing canonical `COLLECTION` node. For arrays
`field-name` names an actual field of `items`, not a synthetic property key; a
matching `required` declaration is needed for an inline item schema. For
object maps the key remains synthesized from the JSON object property name. The list contains a synthetic
object with a typed key field (name from `field-name`, type from
`propertyNames`, including a referenced *string* enum) and a synthetic value
field (from `additionalProperties`). Both language emitters provide an
`AIiMultiMappedList<? extends Item>` accessor and `AIaDataObjectListKeyDefinition` / Python
`__key_definitions__` metadata. The item declares `DATA_FIELD_NAME___<FIELD>` and
`DATA_FIELD_NAME___VALUE`; the list owner declares `KEY_ID___<ID>`,
`DATA_FIELD_NAME___<FIELD>` for the index path, and constants for **all** its other
direct members, whether keyed or not. `CONST` is the naming-convention role;
the concrete nested container name is resolved from the active naming profile.
A JSON/YAML map without the explicit keyword retains its previous MAP/object
contract; the profile's fallback key getter is not used to invent a new key.

For example:

```json
{
  "type": "object",
  "properties": {
    "structureNaming": {
      "type": "object",
      "x-algites-defscodegen-key": {
        "id": "UniqueStructureRoles",
        "field-name": "kind"
      },
      "propertyNames": {"$ref": "#/$defs/StructureKind"},
      "additionalProperties": {"type": "string"}
    }
  },
  "$defs": {
    "StructureKind": {
      "type": "string", "enum": ["standard_getter", "raw_getter"]
    }
  }
}
```

Here the synthetic getter for the key resolves to the typed `getKind()`
under the configured standard getter rule, *not* the `_getKey()` fallback.
The value getter follows the separate
`multi_mapped_list_value_synthetic_getter` convention. An enum defined in
`propertyNames` must be available as a resolved named type to preserve its
identity; converting it to `String` is forbidden.

**Remaining limitations:** Indexed maps with incompatible `properties`, `patternProperties`,
`minProperties` / `maxProperties`, nested property-specific validation or
other unrepresented map constraints are rejected rather than silently
flattened. In particular, some currently published naming convention schemas
mix `properties` with `additionalProperties`: those need an additional,
semantics-preserving projection before they can be emitted by the new backend.
XML `xs:simpleContent` and attributes are still subject to the previously
documented limitations; an identical full XML/JSON public contract has not
been demonstrated. Neither Defs nor SDO should be combined into a single pipeline to implement
 the remaining behavior.

**Object-level `oneOf` with independent fields is not an emitted field CHOICE.**
For example, `{"type":"object","properties":{"a":{"type":"string"},
"b":{"type":"string"}},"oneOf":[{"required":["a"]},
{"required":["b"]}]}` requires exactly one of `a` and `b` while still
retaining both property declarations. The Java and Python canonical frontends preserve the declared object
fields and issue a precise warning that the `oneOf` exclusivity constraint is
not yet enforced by generated DataObjects. That constraint remains present in
the original schema for validation during marshalling. Neither a sealed
variant nor a replacement for the surrounding `properties` may be inferred. The canonical `Type` schema uses the two `required`
branches of `oneOf` directly; its former `not` clauses were logically
redundant, because `oneOf` already enforces exclusive-or.


### XML naming `Rule` shape

Naming-map entries in the maintained XSD schemas now use an explicit child
`Value` together with the required XML attribute `kind`, instead of
`xs:simpleContent`. This is a **wire-format change** for XML naming documents;
existing text-only `<Rule kind="…">composition</Rule>` instances require
conversion to `<Rule kind="…"><Value>composition</Value></Rule>` before
validation. JSONDEFS/YAMLDEFS map instances remain unchanged. The existing
`xs:key` (`selector=Rule`, `field=@kind`) retains the same identity semantics.

This adjustment removes the unsupported `xs:simpleContent` construct from
these naming XSDs, but does **not** resolve external XSD imports or
`x-algites-defscodegen-extends` references to contracts in other artifacts.
Those still need offline, explicit cross-artifact schema dependency resolution
without generating duplicate parent contracts.

### Temporary self-hosting bootstrap model (`*.gen.boot`)

The native Defs compiler depends on its schema-generated canonical model.
The first self-hosted compiler load uses versioned generated sources under
`defscodegen/intf/src/product/{java,python}.gen.boot`. All generated read-only
contracts, enum and CHOICE types, mutable contracts and SDO implementations
belong to `defscodegen/intf`, which owns the schemas. The `impl` artifact
contains the implementation of the compiler service, not a second model owner.

The common bootstrap validates seed integrity, generates fresh sources into
`intf/*.gen`, and refreshes existing snapshots after successful final builds,
including isolated builds. Source bytes and paths are preserved, obsolete
files removed, and failed exchanges rolled back. Semantic checks belong to
artifact-local tests.

**Compiler seed is not normative output.** A partial ABI seed can be
useful for the first self-hosting compilation but may contain out-of-date
read-only or writable declarations. Rebuild final Defs and SDO sources from
the authoritative schemas before publication; never treat a compiler seed
as proof of the public generated API.


Canonical compiler-ABI snapshots are maintained by the standard independent
Defs and SDO CLIs. The selected Defs artifact is generated from all matching
XMLDEFS, JSONDEFS, and YAMLDEFS inputs in one combined run, with the final
`eu.algites.tool.codegen.defs.model` package and its associated generated
`defs.impl` and `defs.naming` packages. The generated `*.gen` source is the
authoritative output; no `bootstrap.model` package or post-processing rename
is permitted.

After both generators succeed and their outputs pass validation, the selected
artifact's persistent Java/Python read-only and writable `*.gen.boot` snapshots
are **completely replaced** from the corresponding `*.gen` files. The copy
preserves relative paths and source bytes exactly, without modifying packages,
annotations, method signatures, field metadata, or other content. Failed
validation leaves previous snapshots intact. The normal bootstrap still
compiles the current source and verifies the resulting artifacts.

The generator must produce the correct bounded and indexed collection types,
modern XML/JSON/YAML schema annotations, and getter-only list APIs. Generated
source errors must be corrected in the generators and never patched in
`*.gen.boot` after generation.

The naming convention for generated enums is read from the existing
`--output-enum-technology-naming-convention:java|python=…` lines in the selected
Defs `.settings` files. The corresponding file-stem composition is resolved
from the selected source-code naming catalog (no hardcoded `AIng`/`AIig` prefix).

#### Language parity verification

The naming roles `list_getter`, `raw_empty_setter`, and
`raw_empty_checker_method`, plus the shared independent DataObject
annotations and resolved field metadata, are available in both languages.
Java/Python parity must be tested on emitted method signatures, field
presence/default policies, live collection behavior, serialized names and
errors, not merely a list of implemented class names.


#### Anonymous enumerations (XMLDEFS, JSONDEFS and YAMLDEFS)

The new Defs Codegen emits a distinct canonical ENUM and Java/Python enum
when `xs:element` or `xs:attribute` has an inline restricted `xs:simpleType`
containing `xs:enumeration`, or when a JSONDEFS/YAMLDEFS object `properties`
member declares an inline `enum` or scalar `const`. The
`synthetic_inline_enum_type` role names these nominal enums uniformly from the
containing type and member name (e.g. `NameFragmentsSegmentValueKind` or
`PersonStatus`). It is configurable in every Defs naming profile; the getter
uses the nominal enum instead of the underlying scalar. The same role is used
for an inline JSON/YAML `propertyNames` enum on an indexed object-keyed list.
Anonymous object properties still use `synthetic_property_type`. Explicit
named XSD simpleType and JSON/YAML `$defs` enumeration references preserve
their declared type identity and never synthesize a duplicate enum type.

#### XML `CHOICE` discriminator metadata for nested groups

The new Defs Codegen emits immutable, closed `CHOICE` variants rather than
representing an exclusive XML alternative as a bag of nullable properties.
A variant beginning with a transparent nested `SEQUENCE` is selected by the
first **actual serialized XML QName** of that sequence, never by its synthetic
DataObject type name or by a nonexistent wrapper element.

For the Python target, each XML variant may expose
`__xml_choice_first_qnames__ = ('{namespace}FirstElement', ...)`. Java records
expose the equivalent immutable `xmlFirstQNames()` set. These declarations are
derived from the linked canonical XML structure, including references to named
and synthetic types; they are not manually maintained `.gen` metadata. The
runtime checks the candidate's prefix *before* requesting any concrete SDO
implementation for a nested branch. An unrelated alternative therefore does
not require its implementation to be registered. A selected nested alternative
still requires its concrete SDO binding and fails with a diagnostic if missing.

Python additionally emits lazy `__xml_scalar_type_imports__` entries for
schema-generated nominal enums. The XML deserializer resolves the actual enum
type and maps the lexical wire value through the member's contractual
`AIiEnumItem.code()` (falling back to standard `Enum.value` only for ordinary
enums), matching the XML serializer. These runtime hints do **not** replace
XSD validation and do not create additional serializable elements or types.

#### Direct artifact dependencies of generated contracts

Read-only Defs contracts and canonical SDO contracts **do not create
artifact dependencies automatically**. The owning artifact must declare
every directly imported public API dependency in its descriptor. A
transitive dependency of another artifact is not a substitute for a
directly required `product_api` dependency.

Examples of required direct dependencies:

- `defscodegen.intf` consumes `common.util`,
  `naming.convention.intf`, and `data.dataobject.intf` APIs.
- `sdocodegen.intf` consumes common DataObject and naming interfaces.
- Generated classes importing `AIiMultiMappedList` require the corresponding
  `common.util` dependency. The precise dependency declarations belong to
  the artifacts publishing those generated contracts.

`devops/bootstrap/prepare.py` maps `product_api` dependencies to Gradle
`api` (and the corresponding Python build/import dependency staging).
Public signature dependencies must be available directly during source
compilation. Missing artifacts are reported as missing dependencies, not
silently supplied by unrelated transitive classpath state.

`devops/bootstrap/test_artifact_dependency_descriptors.py` checks key
direct artifact dependencies and generated source import compatibility.
The tests must run against the artifact descriptors, not a manually
assembled classpath designed to hide missing declarations.

Python generated imports have the same direct dependency rule as Java.
A count of referenced types is not a count of dependency artifacts; imports
must resolve to their actual owning published artifact and be declared
directly. Generated `python.gen` and handwritten Python code are subject
to the same packaging rules.

### Generation lifecycle diagnostics

The native Defs Codegen CLIs (Java and Python) print a flushed `Defs Codegen
START` line on entering generation and a matching `Defs Codegen END` line on
completion, including validation failure. One pair is emitted per selected
output technology for each artifact. The common fields are `artifact`
(repository-relative directory), `technology` (`java` or `python`), `at`
(ISO-8601 local date/time with UTC offset), and `epochMillis` (Unix epoch
milliseconds). `END` additionally includes `durationMs` and `durationSec`
computed from a monotonic clock, not by subtracting wall-clock timestamps.
The events belong to the generator, not the bootstrap driver, and also appear
in standalone CLI runs. CLI configuration failures before an output artifact
can be determined are reported as ordinary configuration errors.

### External nominal enum references

Generated enums advertise their canonical identity and equivalent published schema identities. In source mode, the CLI can resolve JSONDEFS, YAMLDEFS and XMLDEFS references to an enum generated by another artifact, including its bootstrap source snapshot. A live generated contract takes precedence over its seed.

### Enumeration item documentation

For JSONDEFS/YAMLDEFS, an explicit enum may document individual wire values using matching `oneOf` branches containing `const` and `description`. XMLDEFS uses `xs:enumeration/xs:annotation/xs:documentation`. The canonical EnumValue retains the description separately from the wire value and display name. The Java emitter generates Javadoc on both the enum member and its compile-time CONST code; the Python emitter generates comments on both. Documentation does not participate in structural identity.

### Explicit XML collection wrappers

An XML complex type can be a wire-only collection wrapper rather than a
semantic DataObject. Opt in using the dialect annotation
`x-algites-defscodegen-collection-wrapper`:

```xml
<xs:complexType name="BuildOutputTypeIds">
  <xs:annotation>
    <xs:appinfo>
      <dcg:x-algites-defscodegen-collection-wrapper>true</dcg:x-algites-defscodegen-collection-wrapper>
    </xs:appinfo>
  </xs:annotation>
  <xs:sequence>
    <xs:element name="Item" type="xs:string" minOccurs="0" maxOccurs="unbounded"/>
  </xs:sequence>
</xs:complexType>
```

Bind `dcg` to
`https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/tool/codegen/defs/xmlmetadef/annotations/collection-annotations_1.xmlmetadef.xsd`.
The annotation belongs to the complex type (named or inline). It must contain
one unit sequence with exactly one element declaration; attributes, mixed
content, additional particles and unsupported item defaults or nullability
are rejected. A false annotation leaves the ordinary object projection intact.
An unannotated single-element object is never implicitly flattened.

An optional field of this type remains optional, independently of its list's
item bounds. The generated getter returns the bounded list directly, including
when it is a CHOICE alternative. No wrapper DataObject is emitted. The XML
field metadata retains both the outer QName and the inner item QName using
`collectionItemElementName` and `collectionItemElementNamespace` (Python:
`collection_item_element_name` and `collection_item_element_namespace`).
An empty item namespace means unqualified, not the outer namespace.
The XML document still contains the wrapper, for example
`<BuildOutputTypeIds><Item>jar</Item></BuildOutputTypeIds>`, and an empty
wrapper can be distinct from an absent field.

Named collection wrappers are structural aliases, not public nominal type
contracts. During multi-package generation the Python CLI excludes them from
the selected nominal-contract registry. The native Java CLI excludes them from
external nominal bindings, including stale generated contracts. An imported wrapper is projected from
its declaring XSD, preserving its item type, occurrence limits and item
namespace (including the declaring schema's form defaults). The consuming
element retains its own name, namespace and occurrence limits. This does
not require a previously generated wrapper interface; ordinary named object
types continue to resolve through their actual generated contracts.

### Structured constant identifiers

For upper-snake source identifiers, a single underscore separates words, two underscores preserve a colon between qualified enum-code segments, and three underscores separate a configured structural constant prefix from the identifier. For example, `java:gradle:plugin_development` generates `JAVA__GRADLE__PLUGIN_DEVELOPMENT` and `CONST.ENUM_ITEM_CODE___JAVA__GRADLE__PLUGIN_DEVELOPMENT`; the code remains `java:gradle:plugin_development`. Common naming profiles are shared by Defs and SDO code generation.

### Format-independent synthetic type naming

JSONDEFS, YAMLDEFS and XMLDEFS use the same semantic naming decision in
both native frontends. For ordinary properties and homogeneous collections:

```mermaid
flowchart TD
    A[Type occurrence] --> B{Explicit named type or reference?}
    B -->|Yes| C[Preserve declared identity]
    B -->|No| D{Anonymous object or enum?}
    D -->|No| E[Keep scalar or other structural representation]
    D -->|Yes| F{Homogeneous collection item?}
    F -->|Yes| G[synthetic_collection_item_type]
    F -->|No| H{Enum?}
    H -->|Yes| I[synthetic_inline_enum_type]
    H -->|No| J[synthetic_property_type]
```

List and Set items use the same role, including anonymous enumerations.
Positional items, choice variants and special map representations retain their
specialized rules. Inline property-name enums retain the enum role.

The item name is derived from the semantic collection member, not the literal
JSON `items` keyword or a hardcoded `item` name:

```mermaid
flowchart TD
    A[Homogeneous collection item] --> B{Named type reference?}
    B -->|Yes| C[Use declared type name]
    B -->|No| D{Anonymous object or enum?}
    D -->|No| E[Use canonical scalar or structural type]
    D -->|Yes| F[Resolve semantic collection member name]
    F --> G[Pass owner and member to naming profile]
    G --> H[Compose synthetic_collection_item_type name]
```

For JSON/YAML the member comes from the decoded JSON Pointer segment of the
collection (or the owner for a root array); for XML it comes from the repeated
element name. The selected profile determines the final composition. No
suffix deduplication is performed. Custom naming profiles must migrate the
former `synthetic_list_item_type` role and any associated composition IDs to
`synthetic_collection_item_type`.

### Invocation-wide schema registry

Before compiling individual technology/package batches, Defs Codegen loads the
selected input documents into an invocation-scoped registry. The registry keeps
the source resource, parsed document, filename version, published document URI,
logical schema identity and declaration aliases separate. A document root does
not need an explicit `$anchor` to be referenced from another package. Named
definitions can be addressed by JSON Pointer or a schema-scoped anchor; XML
named types are indexed by their expanded QName. Simple scalar source aliases
are expanded structurally and marked XML collection wrappers are not nominal
DataObject contracts.

```mermaid
flowchart TD
    A[Discover selected schema documents] --> B[Register documents and declaration aliases]
    B --> C[Compile canonical package batches]
    B --> D[Resolve cross-package source references]
    D --> C
    C --> E[Allocate final shared names]
    E --> F[Bind external source references to allocated symbols]
    F --> G[Verify and render Java and Python contracts]
    G --> H[Publish verified outputs]
```

A cross-package source reference can be forward or recursive: it is linked to
a temporary dependency identity before naming, then to the actual allocated
public symbol before emission. Distinct versioned identities are retained; an
unversioned logical alias is registered only for a unique selected version.
Duplicate document URIs are rejected. Only explicitly selected inputs are
generated. Lookup-only dependencies continue to use the verified source-schema
and existing-contract resolver; selecting a dependency root does not authorize
generation in that root. Validation-only references do not require nominal
generated interfaces.

## Convention-derived handwritten business parent interfaces

A nominal DataObject type can opt into a handwritten business interface with
the Boolean generation keyword
`x-algites-defscodegen-inherit-nongenerated-business-parent-interface`.
The default is `false`; absence and an explicit `false` have identical behavior.
This is source-generation metadata and does not change validation of instances.

For example, in JSONDEFS or YAMLDEFS:

```json
{
  "type": "object",
  "x-algites-defscodegen-inherit-nongenerated-business-parent-interface": true,
  "properties": {
    "Text": {"type": "string"}
  }
}
```

In XMLDEFS use the equivalent qualified annotation on a complex type:

```xml
<xs:complexType name="LocalizedTextVariant"
    xmlns:xs="http://www.w3.org/2001/XMLSchema"
    xmlns:dcg="https://defs.dev.algites.eu/api/xmlmetadefs/eu/algites/tool/codegen/defs/xmlmetadef/annotations/type-annotations_1.xmlmetadef.xsd">
  <xs:annotation>
    <xs:appinfo>
      <dcg:x-algites-defscodegen-inherit-nongenerated-business-parent-interface>true</dcg:x-algites-defscodegen-inherit-nongenerated-business-parent-interface>
    </xs:appinfo>
  </xs:annotation>
  <xs:sequence>
    <xs:element name="Text" type="xs:string"/>
  </xs:sequence>
</xs:complexType>
```

Supply the source-structure naming convention for each requested technology,
analogously to the generated `dointf-naming-convention`:

```properties
--nongenerated-business-parent-intf-naming-convention:java=algites-java-intf-file-name_1
--nongenerated-business-parent-intf-naming-convention:python=algites-python-intf-file-name_1
```

The standard Algites, standard-prefix and standard-postfix Defs settings select
their corresponding handwritten interface conventions. The CLI resolves the
parent type name and Python module filename from the selected naming catalog,
using the same effective semantic name (including any name-disambiguation
suffix) and schema version as the generated contract. The selected convention
decides whether the version appears in the parent name. No fixed prefix is
assumed. The parent is added to the first, unified, read-only DataObject
interface; schema-defined parent contracts and DataObject ancestry are retained.
The generated mutable interface and implementation inherit the business
contract transitively. No separate SDO naming option is required.

For example, the Algites profile for `LocalizedTextVariant` version 1 produces:

```java
public interface AIigLocalizedTextVariant_1
        extends AIiDataObject, AIiLocalizedTextVariant {
    String getText();
}
```

```python
from .aii_localized_text_variant import AIiLocalizedTextVariant

class AIigLocalizedTextVariant_1(AIiLocalizedTextVariant, AIiDataObject):
    # generated methods
    ...
```

**Boundary conditions:**

- With the marker absent or false, no handwritten parent is added and the
  naming option is optional. With the marker true, every requested output
  technology must have a valid selected convention; missing or invalid
  conventions and self-inheritance are generation errors. The flag is
  type-local, not inherited by other schema declarations. It applies to
  nominal DataObject interfaces, not enum, scalar or collection aliases or
  exclusive-choice alternatives. Representations merged into the same
  generated interface must agree on the flag and resolved parent.
- The handwritten interface is expected in the same logical Java package and
  Python package as the generated read-only interface, including any allocated
  semantic subpackage. It should be defined in the **same artifact** under
  its ordinary product Java/Python source root. Keep generated types in
  that artifact's `java.gen` / `python.gen` and, where required, its
  `java.gen.boot` / `python.gen.boot` roots. This ownership avoids
  split Java packages across JPMS modules and circular module dependencies.
- Defs Codegen derives the symbol without loading or searching for the
  handwritten interface. It does not generate that interface or verify its
  existence, accessibility, signatures or methods. Java compilation, Python
  import/MRO resolution and the normal build/test lifecycle enforce those
  obligations. The parent should be a business-only interface, not a second
  annotated SDO contract. Any abstract business getters must be implemented
  by the generated contract/SDO, or supplied by the handwritten interface as
  default/concrete behavior. Do not duplicate schema field metadata on it.

The canonical TYPE stores the flag as the optional Boolean
`inherit_nongenerated_business_parent_interface` (effective default false).
Linking, normalizing and common-contract coalescing preserve the declaration
rather than inventing schema references for the handwritten interface.

### Open variant declarations

The canonical resolution-terminal-type-node-kind enumeration distinguishes deliberate
`VARIANT_OBJECT` and `VARIANT_SCALAR` from `UNKNOWN`. An unrestricted
object with no declared fields maps to the shared `AIiVariantDataObject`.
A type union covering string, number and boolean (with optional integer and
null) or XSD anySimpleType maps to `AIiVariantScalar`. Do not guess a type
for a completely unconstrained schema or an unsupported construct; UNKNOWN
reports the normal catalog diagnostic and prevents generation. The explicit
open XSD object shape is a unit sequence containing only an unrestricted
optional repeated wildcard; the variant XML profile also permits its
namespaced kind attribute. Existing typed and constrained maps are distinct.

The optional keyword `x-algites-defscodegen-variant-schema-binding` names
two canonical sibling fields using `schemaIdField` and
`schemaVersionField`. The canonical variant format qualifier
`sibling:<id field>:<version field>` carries those names to the emitter;
it is not an external JSON Schema format. The generated field annotation
supplies the names to the common SDO factory. No AAC-specific convention is
embedded in the runtime. Schema validation and complete cross-format
equivalence remain independent acceptance checks.

### Terminal type resolution

`ResolutionTerminalTypeNode` represents a terminal result of schema type analysis. Its `ResolutionTerminalTypeNodeKind` distinguishes concrete scalar kinds, explicitly variant object/scalar contracts, and `UNKNOWN` (an unresolved type). Terminal means that the generator does not expand the internal structure. This rename does not change type resolution or introduce a new variant kind.

### Recursive variant values

`VARIANT_VALUE` maps to the shared `AIiVariantValue` contract in Java and Python.
JSONDEFS and YAMLDEFS explicitly declare
`type: [string, integer, number, boolean, "null", object, array]` (integer is
redundant when number is present). A heterogeneous scalar type array maps to
`VARIANT_SCALAR`; integer/number unions normalize to `NUMBER`. The usual
nullable single-type projection is unchanged. An incomplete scalar/structured
union is not silently widened to `VARIANT_VALUE`. Neither absent types nor
validation alternatives alone imply a variant contract.

For explicitly declared variant types, descriptions, schema identities and
validation-only assertions do not determine the storage shape. Scalar,
collection and object facets that cannot be represented on variant getters
produce a catalog warning and remain in the input schema. `oneOf`, `anyOf`,
`not` and validation-only `allOf` remain validation assertions. The existing
nullable composition, scalar intersection, reference inheritance, explicit
CHOICE and enum/const rules remain separate. Structural siblings such as
named properties, typed items or explicit indexing are not discarded to
force a heterogeneous type array into a variant.

#### Open objects

An explicit object type (including nullable object) without named or required
properties, a business parent, or a reference-based inheritance declaration is
`VARIANT_OBJECT` when `additionalProperties` is absent, true, an empty schema,
or a schema containing only descriptive metadata. Validation-only object
bounds and conditional assertions do not change this classification. Closed
objects, objects with named properties, and typed additional-property maps
retain their existing nominal or collection structures. The optional sibling
schema identity binding remains unchanged.

In XMLDEFS, actual XML Schema namespace types `xs:anyType` and
`xs:anySimpleType` map to `VARIANT_VALUE` and `VARIANT_SCALAR` respectively.
An open complex type is a non-mixed, unit sequence containing exactly one
`xs:any` with unrestricted namespace, minOccurs=0, maxOccurs=unbounded and
processContents=lax or skip. No variant-specific attribute wildcard is needed:
XML variant values use the standard `xsi:type` and `xsi:nil` attributes.
Named and imported types matching this shape
project to the same variant getter as an inline declaration. Restricted
wildcards, ordinary attributes, named particles, explicit collection wrappers
and complex-content derivations are not automatically treated as open objects;
they retain the existing structural/wildcard rules. This is a storage shape,
not an implementation of arbitrary XML mixed content or attribute wildcards.

#### XML Schema unions and aliases

An `xs:union` is a declaration of a simple type, not a CHOICE. Both
`memberTypes` QNames and inline `xs:simpleType` members are resolved, including
named simple-type restrictions in available imported schemas. Homogeneous
members use their common scalar storage type, integer/number members use
`NUMBER`, and heterogeneous scalar members use `VARIANT_SCALAR`.
An enum member contributes its scalar base; its enum membership is not
promoted to a new enum for the union. Member-specific restrictions and XML
lexical selection order are not expressible as a conjunctive DataObject field
constraint; diagnostic ALG-CDG-DEFS-WRN-00014 marks this validation boundary.
Restrictions of heterogeneous scalar unions retain the variant-scalar storage
shape. Empty unions, cyclic aliases, unresolved QNames, complex members and
unsupported simple-type forms (such as XSD list members) fail rather than
becoming UNKNOWN or Object/Any. Named scalar aliases are inlined on consuming
element and attribute getters; no nominal scalar DataObject is generated.

QName resolution uses the in-scope namespace at the declaration, including
imported schemas and inline prefix overrides. Names such as `anyType` in a
business namespace are not XML Schema built-ins. The existing compatibility
rule for an unprefixed local declaration without a default namespace is
retained. Imported simple types require their schema source; binary nominal
contracts alone do not describe scalar alias internals.


### Format-specific wrapper placement

Wrapper placement is emitted through `AIaDataObjectFieldXmlSchema`,
`AIaDataObjectFieldJsonSchema` and `AIaDataObjectFieldYamlSchema`, never
through the common `AIaDataObjectField` annotation. The latter continues to
carry the canonical `dataFieldName`, even when a source dialect has no wire
wrapper. The Java and Python emitters derive placement from the corresponding
source binding group (`embedded_group`). In the canonical model, the existing
technology-to-source binding groups hold the format-specific placement without
requiring a new schema version. `ElementKind.EMBEDDED` remains a structural
classification for existing models, and is a fallback for older canonical
inputs without explicit group provenance.

XML group references and nested compositors record the embedding representation
in the XML source group; JSON/YAML sibling CHOICE declarations record it in
their own source groups. A repeated XML compositor without an element QName
is an unwrapped collection; a JSON or YAML array retains its named property.
The SDO emitter inherits or copies the format metadata independently of common
getter names. It must not erase an explicitly supplied `dataFieldName`.

The TYPE target permits a future mixed-content frontend to emit transparent
CHOICE alternatives. This migration does not itself synthesize mixed-content
CHOICEs from arbitrary XSD `mixed="true"` declarations.


### Global XML elements with named types

A global element declared with a named complex type retains its own element identity
and QName, including when its local name matches the type name or its namespace differs.
Its canonical TYPE declaration records the referenced type in `inherited_from_types`.
The copied structure is retained for cross-format comparison and element-level key
specialization. Ordinary XML-only getters are inherited from the declared type;
key-specialized collection getters remain on the element interface. XML binding
metadata distinguishes the element QName from the declared named type QName.
The latter is not an additional registration alias for the element implementation.
