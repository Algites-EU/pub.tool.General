from __future__ import annotations
from typing import Any

from enum import Enum
from eu.algites.lib.common.techbase.aic_abstract_enum_meta import AIcAbstractEnumMeta
from eu.algites.lib.common.enums.aii_enum_item import AIiEnumItem


class CONST:
    """Exact schema wire codes."""
    # Selects the yamldefs option in the corresponding enumeration.
    ENUM_ITEM_CODE___YAMLDEFS = 'yamldefs'
    # Selects the jsondefs option in the corresponding enumeration.
    ENUM_ITEM_CODE___JSONDEFS = 'jsondefs'
    # Selects the xmldefs option in the corresponding enumeration.
    ENUM_ITEM_CODE___XMLDEFS = 'xmldefs'


class AIngSourceKindType_1(AIiEnumItem, str, Enum, metaclass=AIcAbstractEnumMeta):
    """Selects the source-definition family handled by the frontend.

    Canonical identity: eu.algites.tool.codegen.defs.input-profile#/$defs/SourceKindType; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/input-profile_1.jsondef.schema.json#/$defs/SourceKindType; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/input-profile_1.yamldef.schema.json#/$defs/SourceKindType; version: 1.
    Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/input-profile_1.xsd}SourceKindType; version: 1."""

    # Selects the yamldefs option in the corresponding enumeration.
    YAMLDEFS = CONST.ENUM_ITEM_CODE___YAMLDEFS
    # Selects the jsondefs option in the corresponding enumeration.
    JSONDEFS = CONST.ENUM_ITEM_CODE___JSONDEFS
    # Selects the xmldefs option in the corresponding enumeration.
    XMLDEFS = CONST.ENUM_ITEM_CODE___XMLDEFS

    def code(self) -> str:
        """Return the exact typed wire code."""
        return self.value


AIngSourceKindType_1.CONST = CONST
