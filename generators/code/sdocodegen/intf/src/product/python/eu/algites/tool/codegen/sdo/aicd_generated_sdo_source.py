"""One generated SmartDataObject source with its importable type identity."""

from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_fatal as _catalog_fatal

from eu.algites.tool.codegen.common.ais_common_codegen_diagnostic_ids import AIsCommonCodegenDiagnosticIds
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_validation as _catalog_validation

from dataclasses import dataclass


@dataclass(frozen=True)
class AIcdGeneratedSdoSource:
    """Describes a generated SDO source unit and its importable type identity."""
    type_name: str
    relative_path: str
    source: str
    namespace: str = ''
    module_name: str = ''
    fully_qualified_type_name: str = ''
    type_role: str = ''
    source_definition_id: str = ''
    source_definition_version: int | None = None

    @property
    def primary_type(self):
        """Return the source identity, rejecting absent fully qualified type information."""
        if not self.fully_qualified_type_name:
            raise _catalog_fatal(AIsCommonCodegenDiagnosticIds.Fatal.F00011__GENERATED_TYPE_IDENTITY_IS_MISSING, ('SDO',))
        return self
