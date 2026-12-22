from __future__ import annotations
from typing import Any

from enum import Enum
from eu.algites.lib.common.techbase.aic_abstract_enum_meta import AIcAbstractEnumMeta
from eu.algites.lib.common.enums.aii_enum_item import AIiEnumItem


class CONST:
    """Exact schema wire codes."""
    ENUM_ITEM_CODE___UNKNOWN = 'UNKNOWN'
    ENUM_ITEM_CODE___VARIANT_OBJECT = 'VARIANT_OBJECT'
    ENUM_ITEM_CODE___VARIANT_SCALAR = 'VARIANT_SCALAR'
    ENUM_ITEM_CODE___VARIANT_VALUE = 'VARIANT_VALUE'
    ENUM_ITEM_CODE___STRING = 'STRING'
    ENUM_ITEM_CODE___URI = 'URI'
    ENUM_ITEM_CODE___INTEGER = 'INTEGER'
    ENUM_ITEM_CODE___NUMBER = 'NUMBER'
    ENUM_ITEM_CODE___BOOLEAN = 'BOOLEAN'
    ENUM_ITEM_CODE___NULL = 'NULL'


class AIngResolutionTerminalTypeNodeKind_1(AIiEnumItem, str, Enum, metaclass=AIcAbstractEnumMeta):
    """Canonical terminal type resolution kind

    Canonical identity: eu.algites.tool.codegen.defs.model.canonical-model#/$defs/ResolutionTerminalTypeNodeKind; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/ResolutionTerminalTypeNodeKind; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/ResolutionTerminalTypeNodeKind; version: 1.
    Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}ResolutionTerminalTypeNodeKind; version: 1."""

    UNKNOWN = CONST.ENUM_ITEM_CODE___UNKNOWN
    VARIANT_OBJECT = CONST.ENUM_ITEM_CODE___VARIANT_OBJECT
    VARIANT_SCALAR = CONST.ENUM_ITEM_CODE___VARIANT_SCALAR
    VARIANT_VALUE = CONST.ENUM_ITEM_CODE___VARIANT_VALUE
    STRING = CONST.ENUM_ITEM_CODE___STRING
    URI = CONST.ENUM_ITEM_CODE___URI
    INTEGER = CONST.ENUM_ITEM_CODE___INTEGER
    NUMBER = CONST.ENUM_ITEM_CODE___NUMBER
    BOOLEAN = CONST.ENUM_ITEM_CODE___BOOLEAN
    NULL = CONST.ENUM_ITEM_CODE___NULL

    def code(self) -> str:
        """Return the exact typed wire code."""
        return self.value


AIngResolutionTerminalTypeNodeKind_1.CONST = CONST
