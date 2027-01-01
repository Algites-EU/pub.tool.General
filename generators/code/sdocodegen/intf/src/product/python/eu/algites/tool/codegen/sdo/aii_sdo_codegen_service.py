"""Schema-independent SmartDataObject generator contract."""
from abc import abstractmethod
from eu.algites.lib.common.techbase.aic_abstract_interface_meta import AIcAbstractInterfaceMeta
from pathlib import Path
from typing import Mapping
from eu.algites.tool.codegen.sdo.aicd_sdo_codegen_naming import AIcdSdoCodegenNaming
from eu.algites.tool.codegen.sdo.aicd_sdo_generation_result import AIcdSdoGenerationResult

class AIiSdoCodegenService(metaclass=AIcAbstractInterfaceMeta, abstract=True):
    """Defines the schema-independent contract for generating mutable SDO types."""
    @abstractmethod
    def generate(self, read_contract: type, marker: str = 'd', naming: AIcdSdoCodegenNaming | None = None, mutable_subpackage: str = '', concrete_subpackage: str = '') -> AIcdSdoGenerationResult:
        """Generate mutable interfaces and implementations for an annotated read contract.

        The naming argument supplies the explicit input, mutable and implementation
        name convention IDs and the source, common and SDO naming catalogs and conventions.
        The catalog does not select any of the conventions on behalf of SDO.
        """
        raise NotImplementedError

    @abstractmethod
    def generate_from_sources(self, source_root: Path, contracts: Mapping[Path, str],
                              marker: str = 'd', naming: AIcdSdoCodegenNaming | None = None, mutable_subpackage: str = '', concrete_subpackage: str = '') -> dict[Path, AIcdSdoGenerationResult]:
        """Import new AIig source modules and reflect over their annotated classes."""
        raise NotImplementedError
