from __future__ import annotations
from typing import Any

from enum import Enum
from eu.algites.lib.common.techbase.aic_abstract_enum_meta import AIcAbstractEnumMeta
from eu.algites.lib.common.enums.aii_enum_item import AIiEnumItem


class CONST:
    """Exact schema wire codes."""
    ENUM_ITEM_CODE___RESOLVED = 'RESOLVED'
    ENUM_ITEM_CODE___REFERENCE = 'REFERENCE'
    ENUM_ITEM_CODE___UNDEFINED = 'UNDEFINED'


class AIngResolutionState_1(AIiEnumItem, str, Enum, metaclass=AIcAbstractEnumMeta):
    """Temporary resolution state on TYPE; only RESOLVED survives finalization

    Canonical identity: eu.algites.tool.codegen.defs.model.canonical-model#/$defs/ResolutionState; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/ResolutionState; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/ResolutionState; version: 1.
    Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}ResolutionState; version: 1."""

    RESOLVED = CONST.ENUM_ITEM_CODE___RESOLVED
    REFERENCE = CONST.ENUM_ITEM_CODE___REFERENCE
    UNDEFINED = CONST.ENUM_ITEM_CODE___UNDEFINED

    def code(self) -> str:
        """Return the exact typed wire code."""
        return self.value


AIngResolutionState_1.CONST = CONST
