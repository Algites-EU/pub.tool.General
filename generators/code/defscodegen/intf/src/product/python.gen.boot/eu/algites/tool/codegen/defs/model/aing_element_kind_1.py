from __future__ import annotations
from typing import Any

from enum import Enum


class CONST:
    """Exact schema wire codes."""
    ENUM_ITEM_CODE___REFERENCED = 'REFERENCED'
    ENUM_ITEM_CODE___EMBEDDED = 'EMBEDDED'


class AIngElementKind_1(str, Enum):
    """Serialized field with a wire name (REFERENCED) or inline, unnamed structural group (EMBEDDED); independent of TypeOrigin.

    Canonical identity: eu.algites.tool.codegen.defs.model.canonical-model#/$defs/ElementKind; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/ElementKind; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/ElementKind; version: 1.
    Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}ElementKind; version: 1."""

    REFERENCED = CONST.ENUM_ITEM_CODE___REFERENCED
    EMBEDDED = CONST.ENUM_ITEM_CODE___EMBEDDED

    def code(self) -> str:
        """Return the exact typed wire code."""
        return self.value


AIngElementKind_1.CONST = CONST
