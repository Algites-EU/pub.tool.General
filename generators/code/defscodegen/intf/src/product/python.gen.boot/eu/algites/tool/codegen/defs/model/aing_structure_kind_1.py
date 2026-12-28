from __future__ import annotations
from typing import Any

from enum import Enum
from eu.algites.lib.common.techbase.aic_abstract_enum_meta import AIcAbstractEnumMeta
from eu.algites.lib.common.enums.aii_enum_item import AIiEnumItem


class CONST:
    """Exact schema wire codes."""
    ENUM_ITEM_CODE___TYPE = 'TYPE'
    ENUM_ITEM_CODE___ELEMENTLIST = 'ELEMENTLIST'
    ENUM_ITEM_CODE___ELEMENT = 'ELEMENT'
    ENUM_ITEM_CODE___COLLECTION = 'COLLECTION'
    ENUM_ITEM_CODE___MAP = 'MAP'
    ENUM_ITEM_CODE___SCALAR = 'SCALAR'
    ENUM_ITEM_CODE___ENUM = 'ENUM'


class AIngStructureKind_1(AIiEnumItem, str, Enum, metaclass=AIcAbstractEnumMeta):
    """Seven canonical kinds

    Canonical identity: eu.algites.tool.codegen.defs.model.canonical-model#/$defs/StructureKind; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/StructureKind; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/StructureKind; version: 1.
    Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}StructureKind; version: 1."""

    TYPE = CONST.ENUM_ITEM_CODE___TYPE
    ELEMENTLIST = CONST.ENUM_ITEM_CODE___ELEMENTLIST
    ELEMENT = CONST.ENUM_ITEM_CODE___ELEMENT
    COLLECTION = CONST.ENUM_ITEM_CODE___COLLECTION
    MAP = CONST.ENUM_ITEM_CODE___MAP
    SCALAR = CONST.ENUM_ITEM_CODE___SCALAR
    ENUM = CONST.ENUM_ITEM_CODE___ENUM

    def code(self) -> str:
        """Return the exact typed wire code."""
        return self.value


AIngStructureKind_1.CONST = CONST
