from __future__ import annotations
from typing import Any

from enum import Enum
from eu.algites.lib.common.techbase.aic_abstract_enum_meta import AIcAbstractEnumMeta
from eu.algites.lib.common.enums.aii_enum_item import AIiEnumItem


class CONST:
    """Exact schema wire codes."""
    # Selects the java option in the corresponding enumeration.
    ENUM_ITEM_CODE___JAVA = 'java'
    # Selects the python option in the corresponding enumeration.
    ENUM_ITEM_CODE___PYTHON = 'python'


class AIngLanguageType_1(AIiEnumItem, str, Enum, metaclass=AIcAbstractEnumMeta):
    """One supported output programming language.

    Canonical identity: eu.algites.tool.codegen.defs.schema-field-bindings#/$defs/LanguageType; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/schema-field-bindings_1.jsondef.schema.json#/$defs/LanguageType; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/schema-field-bindings_1.yamldef.schema.json#/$defs/LanguageType; version: 1.
    Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/schema-field-bindings_1.xsd}LanguageType; version: 1."""

    # Selects the java option in the corresponding enumeration.
    JAVA = CONST.ENUM_ITEM_CODE___JAVA
    # Selects the python option in the corresponding enumeration.
    PYTHON = CONST.ENUM_ITEM_CODE___PYTHON

    def code(self) -> str:
        """Return the exact typed wire code."""
        return self.value


AIngLanguageType_1.CONST = CONST
