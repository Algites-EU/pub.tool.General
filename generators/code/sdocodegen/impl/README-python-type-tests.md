# Python SDO type-checking regressions

The `mypy` and `pytest` tools are declared as Python `develop_implementation`
dependencies in `modustro-artifact.yml`. They are **not** production requirements
and must not appear in published wheel metadata.

The SDO Mypy regressions are ordinary `pytest` tests in
`generators/code/sdocodegen/impl/src/develop/python/test_sdo_mypy_typecheck.py`.
They are executed by the shared Modustro native Python test lifecycle, not by
an artifact-specific shell script.

Run from the `pub.tool.General` checkout:

- Linux/macOS: `./gradlew testModustroPython`
- Windows: `gradlew.bat testModustroPython`

The repository enables this native testing through
`MODUSTRO_ENABLE_NATIVE_PYTHON_TESTS=true` in `gradle.properties`.
The Gradle-managed Python test environment must install the artifact's declared
`develop_implementation` dependencies (`pytest` and `mypy`); neither is a
product runtime dependency. If a dependency is unavailable, the test fails.

The tests invoke Mypy with `sys.executable -m mypy`, using the same Python
interpreter as Gradle's pytest execution. Temporary generated modules are
supplied through `MYPYPATH` using Python's platform-specific `os.pathsep`.
The tests generate FIXED and GENERIC Python
`AIig*`/`AIigd*`/`AIcgd*` modules before invoking Mypy via the same Python
interpreter. It checks that correctly typed `append`, indexed replacement,
and nested-object setters are accepted, and that incorrect element types
are rejected at **every** call site. It also checks inherited mutable SDOs
and both `AIiBoundedList` and `AIiMultiMappedList`.

The Mypy tests check both **the actual emitted modules** and client code
importing them. They use `--follow-imports=silent` to retain type information
from imports and suppress unrelated diagnostics inside existing framework
runtime dependencies; explicitly selected generated modules are checked.
Any existing incompatibility in read-only/mutable return-type variance will
therefore be reported as a real failing test, not hidden by a skip or a stub.
This is targeted SDO coverage, not a project-wide strict Mypy clean bill.

The standalone `devops/bootstrap/bootstrap.sh --prepare-only` workflow does
not run these tests. The standard Gradle `check` lifecycle includes native
Python testing when the matching shared Modustro Builder is available.
Mypy absence is a failure, not a skip.
