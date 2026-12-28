from __future__ import annotations
from typing import Any

from enum import Enum
from eu.algites.lib.common.techbase.aic_abstract_enum_meta import AIcAbstractEnumMeta
from eu.algites.lib.common.enums.aii_enum_item import AIiEnumItem


class CONST:
    """Exact schema wire codes."""
    ENUM_ITEM_CODE___NATIVE_DECLARATION = 'NATIVE_DECLARATION'
    ENUM_ITEM_CODE___CUSTOM_DECLARATION = 'CUSTOM_DECLARATION'
    ENUM_ITEM_CODE___SYNTHETIC = 'SYNTHETIC'


class AIngDefinitionOrigin_1(AIiEnumItem, str, Enum, metaclass=AIcAbstractEnumMeta):
    """Origin of a definition or name: native declaration, custom declaration, or synthetic creation

    Canonical identity: eu.algites.tool.codegen.defs.model.canonical-model#/$defs/DefinitionOrigin; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/DefinitionOrigin; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/DefinitionOrigin; version: 1.
    Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}DefinitionOrigin; version: 1."""

    NATIVE_DECLARATION = CONST.ENUM_ITEM_CODE___NATIVE_DECLARATION
    CUSTOM_DECLARATION = CONST.ENUM_ITEM_CODE___CUSTOM_DECLARATION
    SYNTHETIC = CONST.ENUM_ITEM_CODE___SYNTHETIC

    def code(self) -> str:
        """Return the exact typed wire code."""
        return self.value


AIngDefinitionOrigin_1.CONST = CONST
