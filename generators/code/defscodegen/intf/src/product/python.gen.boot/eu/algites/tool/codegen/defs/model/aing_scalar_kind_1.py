from __future__ import annotations
from typing import Any

from enum import Enum


class CONST:
    """Exact schema wire codes."""
    ENUM_ITEM_CODE___ANY = 'ANY'
    ENUM_ITEM_CODE___STRING = 'STRING'
    ENUM_ITEM_CODE___INTEGER = 'INTEGER'
    ENUM_ITEM_CODE___NUMBER = 'NUMBER'
    ENUM_ITEM_CODE___BOOLEAN = 'BOOLEAN'
    ENUM_ITEM_CODE___NULL = 'NULL'


class AIngScalarKind_1(str, Enum):
    """Canonical scalar type

    Canonical identity: eu.algites.tool.codegen.defs.model.canonical-model#/$defs/ScalarKind; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/ScalarKind; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/ScalarKind; version: 1.
    Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}ScalarKind; version: 1."""

    ANY = CONST.ENUM_ITEM_CODE___ANY
    STRING = CONST.ENUM_ITEM_CODE___STRING
    INTEGER = CONST.ENUM_ITEM_CODE___INTEGER
    NUMBER = CONST.ENUM_ITEM_CODE___NUMBER
    BOOLEAN = CONST.ENUM_ITEM_CODE___BOOLEAN
    NULL = CONST.ENUM_ITEM_CODE___NULL

    def code(self) -> str:
        """Return the exact typed wire code."""
        return self.value


AIngScalarKind_1.CONST = CONST
