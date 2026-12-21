from __future__ import annotations
from typing import Any

from enum import Enum
from eu.algites.lib.common.techbase.aic_abstract_enum_meta import AIcAbstractEnumMeta
from eu.algites.lib.common.enums.aii_enum_item import AIiEnumItem


class CONST:
    """Exact schema wire codes."""
    ENUM_ITEM_CODE___XMLDEFS = 'XMLDEFS'
    ENUM_ITEM_CODE___YAMLDEFS = 'YAMLDEFS'
    ENUM_ITEM_CODE___JSONDEFS = 'JSONDEFS'


class AIngSourceInputKind_1(AIiEnumItem, str, Enum, metaclass=AIcAbstractEnumMeta):
    """Schema language provenance

    Canonical identity: eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceInputKind; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/model/canonical-model_1.jsondef.schema.json#/$defs/SourceInputKind; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.yamldef.schema.json#/$defs/SourceInputKind; version: 1.
    Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}SourceInputKind; version: 1."""

    XMLDEFS = CONST.ENUM_ITEM_CODE___XMLDEFS
    YAMLDEFS = CONST.ENUM_ITEM_CODE___YAMLDEFS
    JSONDEFS = CONST.ENUM_ITEM_CODE___JSONDEFS

    def code(self) -> str:
        """Return the exact typed wire code."""
        return self.value


AIngSourceInputKind_1.CONST = CONST
