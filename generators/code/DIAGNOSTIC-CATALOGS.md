# Codegen diagnostic catalogs

The common, Defs and SDO code generators share the General diagnostic catalog runtime.
The eighteen catalogs are partitioned by generator and severity (Fatal, Error, Warning,
Info, Debug and Trace). Catalog categories are `ALG-CDG-{CMN|DEFS|SDO}-{FTL|ERR|WRN|INF|DBG|TRC}`.
Definition IDs append a five-digit sequence, e.g. `ALG-CDG-DEFS-ERR-00001`. IDs are stable and retain their numeric suffix; the optional
`SymbolicName` is an uppercase descriptive suffix for generated identifiers.

Run `python generators/code/generate_diagnostic_ids.py` from the repository root
after adding definitions, and run it with `--check` to detect stale constants.
The script generates Java and Python namespace classes with nested severity classes,
for example `AIsCommonCodegenDiagnosticIds.Error.E00054__EXPECTS_TRUE_OR_FALSE_RECEIVED`.
Do not renumber an existing ID or reuse a retired ID. Generated constants are
checked in as persistent sources so initial bootstrap does not require the generator.
Defs and SDO identifiers, resources and providers live in the respective implementation
artifacts. API-level generated type identity validation uses Common Codegen, which is
already an API dependency. API-level invariant violations are classified as FATAL.

Validation exceptions preserve their existing message, separate Hint, provenance
and cause; catalog-backed exceptions additionally expose a definition ID.
Ordinary errors and warnings use catalog text with the ID and optional hint.
The timing event retains its machine-readable output format unchanged.
Debug and trace namespaces exist even when their catalogs have no definitions.
Catalog loading failures and provider dispatch failures remain independent of
catalog resolution to avoid recursive diagnostics.

Parameters are positional at call sites and mapped to named catalog parameters
(`p1`, `p2`, ...). Message and Hint may reference the same parameter.
External compiler output and exception causes are preserved as data rather than
reclassified using message matching. Generated application runtime errors are
not generator diagnostics and are not redirected to a generator catalog.


## Fatal failures

A FATAL definition describes an internal invariant violation or an unrecoverable
runtime or infrastructure failure, not a user-correctable schema error. Use
`AIsCatalogDiagnostics.fatal(...)` or `catalog_fatal(...)` to create an
`AIxCodegenFatalException`. The exception is distinct from validation failures,
propagates immediately in both validation modes, preserves causal exceptions,
and always renders a stack trace. Standalone CLIs report fatal exit status 1;
expected validation errors retain their existing behavior. Known bootstrap
fallbacks use optional lookups rather than catching a fatal diagnostic.

The pre-release migration removed the previous ERROR entries that became FATAL,
removed the obsolete duplicated SDO identity definition, and renumbered the
remaining definitions without gaps. Once published, IDs must remain stable.
