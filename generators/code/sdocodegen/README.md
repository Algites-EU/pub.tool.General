# SDO Codegen

SDO Codegen independently generates writable SmartDataObject interfaces
(`AIigd*`) and implementations (`AIcgd*`) for Java and Python from annotated,
read-only DataObject contracts. It does not read XMLDEFS, JSONDEFS,
YAMLDEFS or the internal canonical model of Defs Codegen.

The [SDO Codegen Reference](SDO-CODEGEN-REFERENCE.md) documents the CLI,
Common/SDO naming catalogs and layered settings, dependency inputs,
typed Java/Python methods, inheritance, live collections, defaults, XML
binding, serialization, validation boundaries, and test requirements.

The production CLI is the current independent SDO CLI. Historical
`legacy-archive/` sources are not part of its active source sets.
The complete Java/Modustro integration build must still verify the
cross-artifact generation and runtime contract.

## Output regeneration

The standalone Java/Python CLIs use
`--cleanup-output-folder-before-generation=false` by default. Only current
outputs are overwritten; other files in shared generated directories remain.
The normal mode does not require an existing `build/` manifest. Standalone
CLI cleanup set to `true` removes only recorded obsolete SDO outputs.
Universal bootstrap cleanup set to `true` clears the **entire selected**
`java.gen`/`python.gen` trees before running both Defs and SDO Codegen.
See the reference guide for limitations and safe usage.

## Static type verification

Mypy checks must reject inappropriate collection element assignment and
must not treat collection return types as `Any`. The regression fixture
stages the actual installed collection contract sources on the mypy
module path, independent of whether the installation lists them as a
PEP 561 typed namespace distribution. This verifies generated source
contracts; distribution-level typing metadata is a separate concern.

## Choice generation and runtime (target specification)

The shared choice contract is defined in [Common](../common/README.md#choice-contract-target-specification).
SDO Codegen MUST derive mutable choice interfaces and concrete variants from
annotated DO contracts, without reading schemas or depending on Defs internals.
It uses the existing mutable-interface and implementation-class naming roles,
including their nested forms. Java mutable roots and abstract implementation
roots are separately sealed; mutable variants extend the corresponding DO
variant and mutable root, and final implementations extend the implementation
root and implement the mutable variant.

For a choice property `Content`, the DO getter `AIigContent getContent()` is
inherited unchanged by the mutable owner. The mutable owner declares
`AIigdContent _getRaw_Content()` and `void setContent(AIigdContent aContent)`.
It MUST NOT redeclare `getContent()` with the unrelated mutable root return
type. The implementation stores the mutable choice, returns it directly from
the raw getter and explicitly casts it to the read-only choice in the standard
getter. Existing raw/default/presence semantics remain applicable. No extra
mutable getter or conversion wrapper is introduced. Collection properties
retain their existing live collection APIs without setters.

Runtime introspection, variant selection, marshalling, unmarshalling, deep
cloning and object application MUST operate on the new interface and mutable
implementation contracts, preserving existing wire semantics and rejecting
ambiguous alternatives. They MUST NOT require DO variants to be records or
Python dataclasses. Python MUST implement equivalent read-only and mutable
views, variant construction and runtime behavior using native Python types.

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
    classDef defs fill:#6B7280,stroke:#6B7280,color:#ffffff
    classDef sdo fill:#166534,stroke:#166534,color:#ffffff
    class DORoot,DOSegments1,DOChoice2 defs
    class SDORoot,SDOSegments1,SDOChoice2,ImplRoot,ImplSegments1,ImplChoice2 sdo
    linkStyle default stroke:#000000,stroke-width:1.5px
```

The sealing and finality labels describe Java. Python preserves the same
type relationships without native sealed-type enforcement.

Python mutable choice interface roots MUST use Techbase
`AIcAbstractInterfaceMeta` with `abstract=True`, as specified in Common.
Concrete implementations MUST preserve the existing SDO implementation
and metaclass conventions.
