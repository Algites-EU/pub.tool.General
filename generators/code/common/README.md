# Shared code-generation naming configuration

For 1.1-SNAPSHOT the generated DataObject naming settings are divided into
three domains, rather than one combined Defs/SDO profile:

* `codegen_common`: common source naming (`standard_getter`, etc.) used by
  both Defs and SDO and maintained independently of any specific generator.
* `codegen_defs`: settings specific to Defs read-only contract generation.
* `codegen_sdo`: settings specific to SDO writable interface and concrete
  implementation generation, including raw method names and synthetic
  JSON/YAML map-entry accessors.

Defs selects `--naming-conventions-file:codegen_common` and
`--naming-conventions-file:codegen_defs` with corresponding
`--common-codegen-naming-convention:<technology>` and
`--defs-codegen-naming-convention:<technology>` IDs. SDO selects the Common
and `codegen_sdo` catalogs with `--common-codegen-naming-convention` and
`--sdo-codegen-naming-convention` IDs. The generator-specific profile must
reference the selected Common profile by `CommonNamingConvention`.

All composed names use the existing `NameCompositions` catalog. Technical
`_` prefixes, when wanted, belong to the chosen composition and are not
injected by the code generators. `SourceStructureNameConventions` remains a
distinct concern for naming source structures and files.

### XML Schema parity for naming profiles

The `src/product/xmldefs` tree also publishes XSD definitions for
`generated-dataobject-structure-kind_1` and `data-object-naming-conventions_1`.
The latter imports `pub.lib.General`'s shared
`common-naming-conventions_1.xsd` as its common XSD base. Publication metadata
(`.xsd.meta.yml`) is supplied for both definitions. The JSONDEFS/YAMLDEFS definitions follow the XSD named-list model rather
than dynamic map keys: `NameConventions: {NameConvention: [{name: ..., ...}]}`;
`StructureNaming` and `SchemaMetadataNaming` contain `Rule` lists with a
required `StructuralRoleId` and a `Value`. The `name` / `StructuralRoleId` fields are indexed only
inside the Java/Python naming resolvers. All profile documents are validated
against their actual published schemas, and duplicate identifiers are rejected.

The standalone generator bootstrap publishes this shared module as
`pub.tool.General_generators.code.common` for Java and as
`eu-algites-pub-tool-general-generators-code-common` for Python. Both
codegen implementations depend on the shared artifact. Python catalogs are
shipped under the `eu.algites.lib.naming.convention` namespace and resolved
via `importlib.resources`, without depending on source-checkout paths.

All shipped naming catalogs now place segment alternatives under
`NameFragmentsSegmentValue.Content`. A variable is represented by the named
`NameRegexp` branch (`Content: {NameRegexp: {Name: ..., Regexp: ...}}`). Both
Java and Python resolvers unwrap the tagged branch into their internal
composition representation; this is a schema/serialization change, not a
change to naming policy. Repeated `NameConvention` and `Rule` values use
explicit named types and `$ref`/`xs:complexType` rather than anonymous
JSON/YAML `items` or XSD inline complex types.

## Choice contract (target specification)

A choice represents a closed set of declared alternatives, not an extensible
model inheritance hierarchy. A choice MUST NOT inherit another choice or add
alternatives to an inherited choice. Unsupported choice inheritance MUST be
reported as a schema diagnostic. Ordinary inheritance of objects containing
choices and of payload types remains supported. References to choices do not
constitute inheritance.

Each Java choice has three independent hierarchies: a sealed read-only
interface, a sealed mutable interface, and an abstract sealed implementation
class. Each permits only its own variants. Mutable variant interfaces extend
the corresponding read-only variant and the mutable choice root; concrete
final variants extend the implementation root and implement their mutable
variant. Read-only and mutable variant interfaces are non-sealed. The roots
MUST NOT extend or implement one another. This preserves independent artifact
compilation. Direct permitted subtypes MUST satisfy Java package/module rules.
Non-sealed variants do not prevent third-party implementations from implementing
multiple branches; generated concrete variants represent one branch each.

Root-level types are standalone versioned types; nested types follow their
canonical enclosing path and have no independent version suffix. Bootstrap
seeds MUST expose the same hierarchy and signatures as final generated output.
Python MUST preserve the equivalent contract and branch semantics without
claiming Java-style language-enforced sealing.

See the Defs and SDO Codegen READMEs for generator-specific responsibilities.

### Choice type hierarchy

The arrows point from a subtype to its supertype. The three choice roots
are independent; only corresponding variants connect the layers.
The example uses nested type names without their enclosing type qualifiers.

```mermaid
flowchart BT
    subgraph DO["Read-only / Defs Codegen"]
        direction BT
        DORoot["AIigContent<br/>sealed interface"]
        DOSegments1["AIigContentVariantSegments1<br/>non-sealed interface"]
        DOSegments1 -->|extends| DORoot
        DOChoice2["AIigContentVariantChoice2<br/>non-sealed interface"]
        DOChoice2 -->|extends| DORoot
    end
    subgraph SDO["Mutable / SDO Codegen"]
        direction BT
        SDORoot["AIigdContent<br/>sealed interface"]
        SDOSegments1["AIigdContentVariantSegments1<br/>non-sealed interface"]
        SDOSegments1 -->|extends| SDORoot
        SDOChoice2["AIigdContentVariantChoice2<br/>non-sealed interface"]
        SDOChoice2 -->|extends| SDORoot
    end
    subgraph Impl["Implementation / SDO Codegen"]
        direction BT
        ImplRoot["AIcgdContent<br/>abstract sealed class"]
        ImplSegments1["AIcgdContentVariantSegments1<br/>final class"]
        ImplSegments1 -->|extends| ImplRoot
        ImplChoice2["AIcgdContentVariantChoice2<br/>final class"]
        ImplChoice2 -->|extends| ImplRoot
    end
    SDOSegments1 -->|extends| DOSegments1
    ImplSegments1 -->|implements| SDOSegments1
    SDOChoice2 -->|extends| DOChoice2
    ImplChoice2 -->|implements| SDOChoice2
    classDef defs fill:#000000,stroke:#000000,color:#ffffff
    classDef sdo fill:#000000,stroke:#000000,color:#ffffff
    class DORoot,DOSegments1,DOChoice2 defs
    class SDORoot,SDOSegments1,SDOChoice2,ImplRoot,ImplSegments1,ImplChoice2 sdo
    linkStyle default stroke:#000000,stroke-width:1.5px
```

The sealing and finality labels describe Java. Python preserves the same
type relationships without native sealed-type enforcement.

Python interface hierarchy roots MUST use the existing Techbase
`AIcAbstractInterfaceMeta` with `abstract=True`, rather than a plain ABC
alone. Derived interfaces MUST preserve the existing Techbase interface
contract. No new metaclass is introduced.
