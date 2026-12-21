from __future__ import annotations
from typing import Any

from enum import Enum
from eu.algites.lib.common.techbase.aic_abstract_enum_meta import AIcAbstractEnumMeta
from eu.algites.lib.common.enums.aii_enum_item import AIiEnumItem


class CONST:
    """Exact schema wire codes."""
    ENUM_ITEM_CODE___COMMON_MAP = 'COMMON_MAP'
    ENUM_ITEM_CODE___INTEGRATED_PROPERTY_MAP = 'INTEGRATED_PROPERTY_MAP'


class AIngMapKind_1(AIiEnumItem, str, Enum, metaclass=AIcAbstractEnumMeta):
    """Map participation and property-map policy

    Canonical identity: eu.algites.tool.codegen.defs.model.canonical-model#/$defs/MapKind; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/MapKind; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/MapKind; version: 1.
    Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}MapKind; version: 1."""

    COMMON_MAP = CONST.ENUM_ITEM_CODE___COMMON_MAP
    INTEGRATED_PROPERTY_MAP = CONST.ENUM_ITEM_CODE___INTEGRATED_PROPERTY_MAP

    def code(self) -> str:
        """Return the exact typed wire code."""
        return self.value


AIngMapKind_1.CONST = CONST
