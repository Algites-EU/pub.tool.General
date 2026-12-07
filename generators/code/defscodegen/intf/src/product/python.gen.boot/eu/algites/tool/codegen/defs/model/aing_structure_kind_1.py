from __future__ import annotations
from typing import Any

from enum import Enum


class CONST:
    """Exact schema wire codes."""
    ENUM_ITEM_CODE__TYPE = 'TYPE'
    ENUM_ITEM_CODE__ELEMENTLIST = 'ELEMENTLIST'
    ENUM_ITEM_CODE__ELEMENT = 'ELEMENT'
    ENUM_ITEM_CODE__LIST = 'LIST'
    ENUM_ITEM_CODE__MAP = 'MAP'
    ENUM_ITEM_CODE__SCALAR = 'SCALAR'
    ENUM_ITEM_CODE__ENUM = 'ENUM'


class AIngStructureKind_1(str, Enum):
    """Seven canonical kinds

    Canonical identity: eu.algites.tool.codegen.defs.model.canonical-model#/$defs/StructureKind; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/StructureKind; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/StructureKind; version: 1.
    Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}StructureKind; version: 1."""

    TYPE = CONST.ENUM_ITEM_CODE__TYPE
    ELEMENTLIST = CONST.ENUM_ITEM_CODE__ELEMENTLIST
    ELEMENT = CONST.ENUM_ITEM_CODE__ELEMENT
    LIST = CONST.ENUM_ITEM_CODE__LIST
    MAP = CONST.ENUM_ITEM_CODE__MAP
    SCALAR = CONST.ENUM_ITEM_CODE__SCALAR
    ENUM = CONST.ENUM_ITEM_CODE__ENUM

    def code(self) -> str:
        """Return the exact typed wire code."""
        return self.value


AIngStructureKind_1.CONST = CONST
