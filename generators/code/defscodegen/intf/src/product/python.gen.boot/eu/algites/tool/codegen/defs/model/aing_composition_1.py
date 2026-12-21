from __future__ import annotations
from typing import Any

from enum import Enum
from eu.algites.lib.common.techbase.aic_abstract_enum_meta import AIcAbstractEnumMeta
from eu.algites.lib.common.enums.aii_enum_item import AIiEnumItem


class CONST:
    """Exact schema wire codes."""
    ENUM_ITEM_CODE___SEQUENCE = 'SEQUENCE'
    ENUM_ITEM_CODE___ALL = 'ALL'
    ENUM_ITEM_CODE___CHOICE = 'CHOICE'


class AIngComposition_1(AIiEnumItem, str, Enum, metaclass=AIcAbstractEnumMeta):
    """Group compositor; ALL is ordered for canonical traversal

    Canonical identity: eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Composition; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/Composition; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/Composition; version: 1.
    Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}Composition; version: 1."""

    SEQUENCE = CONST.ENUM_ITEM_CODE___SEQUENCE
    ALL = CONST.ENUM_ITEM_CODE___ALL
    CHOICE = CONST.ENUM_ITEM_CODE___CHOICE

    def code(self) -> str:
        """Return the exact typed wire code."""
        return self.value


AIngComposition_1.CONST = CONST
