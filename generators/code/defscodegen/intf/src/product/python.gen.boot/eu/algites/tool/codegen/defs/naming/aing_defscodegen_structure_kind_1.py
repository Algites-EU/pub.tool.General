from __future__ import annotations
from typing import Any

from enum import Enum
from eu.algites.lib.common.techbase.aic_abstract_enum_meta import AIcAbstractEnumMeta
from eu.algites.lib.common.enums.aii_enum_item import AIiEnumItem


class CONST:
    """Exact schema wire codes."""
    ENUM_ITEM_CODE___SYNTHETIC_PROPERTY_TYPE = 'synthetic_property_type'
    ENUM_ITEM_CODE___SYNTHETIC_INLINE_ENUM_TYPE = 'synthetic_inline_enum_type'
    ENUM_ITEM_CODE___SYNTHETIC_COLLECTION_ITEM_TYPE = 'synthetic_collection_item_type'
    ENUM_ITEM_CODE___SYNTHETIC_MAP_VALUE_TYPE = 'synthetic_map_value_type'
    ENUM_ITEM_CODE___SYNTHETIC_POSITIONAL_ITEM_TYPE = 'synthetic_positional_item_type'
    ENUM_ITEM_CODE___SYNTHETIC_CHOICE_VARIANT_TYPE = 'synthetic_choice_variant_type'
    ENUM_ITEM_CODE___SYNTHETIC_GROUP_TYPE = 'synthetic_group_type'
    ENUM_ITEM_CODE___STRING_ENUM_ITEM = 'string_enum_item'
    ENUM_ITEM_CODE___NON_STRING_ENUM_ITEM = 'non_string_enum_item'


class AIngDefscodegenStructureKind_1(AIiEnumItem, str, Enum, metaclass=AIcAbstractEnumMeta):
    """Strictly typed naming role vocabulary for the defs domain. Roles in other domains are forbidden.

    Canonical identity: eu.algites.tool.codegen.defs.naming.defscodegen-structure-kind; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/defs/naming/defscodegen-structure-kind_1.jsondef.schema.json; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/defs/naming/defscodegen-structure-kind_1.yamldef.schema.json; version: 1.
    Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/naming/defscodegen-structure-kind_1.xsd}DefscodegenStructureKind; version: 1."""

    SYNTHETIC_PROPERTY_TYPE = CONST.ENUM_ITEM_CODE___SYNTHETIC_PROPERTY_TYPE
    SYNTHETIC_INLINE_ENUM_TYPE = CONST.ENUM_ITEM_CODE___SYNTHETIC_INLINE_ENUM_TYPE
    SYNTHETIC_COLLECTION_ITEM_TYPE = CONST.ENUM_ITEM_CODE___SYNTHETIC_COLLECTION_ITEM_TYPE
    SYNTHETIC_MAP_VALUE_TYPE = CONST.ENUM_ITEM_CODE___SYNTHETIC_MAP_VALUE_TYPE
    SYNTHETIC_POSITIONAL_ITEM_TYPE = CONST.ENUM_ITEM_CODE___SYNTHETIC_POSITIONAL_ITEM_TYPE
    SYNTHETIC_CHOICE_VARIANT_TYPE = CONST.ENUM_ITEM_CODE___SYNTHETIC_CHOICE_VARIANT_TYPE
    SYNTHETIC_GROUP_TYPE = CONST.ENUM_ITEM_CODE___SYNTHETIC_GROUP_TYPE
    STRING_ENUM_ITEM = CONST.ENUM_ITEM_CODE___STRING_ENUM_ITEM
    NON_STRING_ENUM_ITEM = CONST.ENUM_ITEM_CODE___NON_STRING_ENUM_ITEM

    def code(self) -> str:
        """Return the exact typed wire code."""
        return self.value


AIngDefscodegenStructureKind_1.CONST = CONST
