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
