from __future__ import annotations
from typing import Any

from enum import Enum
from eu.algites.lib.common.techbase.aic_abstract_enum_meta import AIcAbstractEnumMeta
from eu.algites.lib.common.enums.aii_enum_item import AIiEnumItem


class CONST:
    """Exact schema wire codes."""
    ENUM_ITEM_CODE___ELEMENT = 'ELEMENT'
    ENUM_ITEM_CODE___ATTRIBUTE = 'ATTRIBUTE'


class AIngXmlWireNameValueKind_1(AIiEnumItem, str, Enum, metaclass=AIcAbstractEnumMeta):
    """XML node kind

    Canonical identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/XmlWireNameValueKind; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/XmlWireNameValueKind; version: 1."""

    ELEMENT = CONST.ENUM_ITEM_CODE___ELEMENT
    ATTRIBUTE = CONST.ENUM_ITEM_CODE___ATTRIBUTE

    def code(self) -> str:
        """Return the exact typed wire code."""
        return self.value


AIngXmlWireNameValueKind_1.CONST = CONST
