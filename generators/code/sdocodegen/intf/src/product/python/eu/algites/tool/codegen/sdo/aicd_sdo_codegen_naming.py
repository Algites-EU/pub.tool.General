"""Explicit naming configuration for SDO generation."""
from dataclasses import dataclass
from eu.algites.lib.naming.convention.aii_name_convention_catalog import AIiNameConventionCatalog


@dataclass(frozen=True, kw_only=True)
class AIcdSdoCodegenNaming:
    """Selected naming conventions and their respective catalogs."""
    input_name_convention_id: str
    mutable_name_convention_id: str
    concrete_name_convention_id: str
    name_catalog: AIiNameConventionCatalog
    common_catalog: AIiNameConventionCatalog
    common_name_convention_id: str
    sdo_catalog: AIiNameConventionCatalog
    sdo_name_convention_id: str
