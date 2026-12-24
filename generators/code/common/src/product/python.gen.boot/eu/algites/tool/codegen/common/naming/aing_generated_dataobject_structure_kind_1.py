from __future__ import annotations
from typing import Any

from enum import Enum


class CONST:
    """Exact schema wire codes."""
    ENUM_ITEM_CODE___STANDARD_GETTER = 'standard_getter'
    ENUM_ITEM_CODE___LIST_GETTER = 'list_getter'
    ENUM_ITEM_CODE___SET_GETTER = 'set_getter'
    ENUM_ITEM_CODE___STANDARD_SETTER = 'standard_setter'
    ENUM_ITEM_CODE___RAW_GETTER = 'raw_getter'
    ENUM_ITEM_CODE___RAW_PRESENCE_CHECKER_METHOD = 'raw_presence_checker_method'
    ENUM_ITEM_CODE___RAW_UNSETTER = 'raw_unsetter'
    ENUM_ITEM_CODE___MULTI_MAPPED_LIST_KEY_SYNTHETIC_GETTER = 'multi_mapped_list_key_synthetic_getter'
    ENUM_ITEM_CODE___MULTI_MAPPED_LIST_VALUE_SYNTHETIC_GETTER = 'multi_mapped_list_value_synthetic_getter'
    ENUM_ITEM_CODE___RAW_EMPTY_SETTER = 'raw_empty_setter'
    ENUM_ITEM_CODE___RAW_EMPTY_CHECKER_METHOD = 'raw_empty_checker_method'


class AIngGeneratedDataobjectStructureKind_1(str, Enum):
    """Roles for field-specific methods shared between Defs and SDO generators. The synthetic key and value getters are configurable literal method names, not composition references; neither becomes a serialized field of a JSON/YAML value.

    Canonical identity: eu.algites.tool.codegen.common.naming.generated-dataobject-structure-kind; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/common/naming/generated-dataobject-structure-kind_1.jsondef.schema.json; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/common/naming/generated-dataobject-structure-kind_1.yamldef.schema.json; version: 1.
    Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/generated-dataobject-structure-kind_1.xsd}GeneratedDataobjectStructureKind; version: 1."""

    STANDARD_GETTER = CONST.ENUM_ITEM_CODE___STANDARD_GETTER
    LIST_GETTER = CONST.ENUM_ITEM_CODE___LIST_GETTER
    SET_GETTER = CONST.ENUM_ITEM_CODE___SET_GETTER
    STANDARD_SETTER = CONST.ENUM_ITEM_CODE___STANDARD_SETTER
    RAW_GETTER = CONST.ENUM_ITEM_CODE___RAW_GETTER
    RAW_PRESENCE_CHECKER_METHOD = CONST.ENUM_ITEM_CODE___RAW_PRESENCE_CHECKER_METHOD
    RAW_UNSETTER = CONST.ENUM_ITEM_CODE___RAW_UNSETTER
    MULTI_MAPPED_LIST_KEY_SYNTHETIC_GETTER = CONST.ENUM_ITEM_CODE___MULTI_MAPPED_LIST_KEY_SYNTHETIC_GETTER
    MULTI_MAPPED_LIST_VALUE_SYNTHETIC_GETTER = CONST.ENUM_ITEM_CODE___MULTI_MAPPED_LIST_VALUE_SYNTHETIC_GETTER
    RAW_EMPTY_SETTER = CONST.ENUM_ITEM_CODE___RAW_EMPTY_SETTER
    RAW_EMPTY_CHECKER_METHOD = CONST.ENUM_ITEM_CODE___RAW_EMPTY_CHECKER_METHOD

    def code(self) -> str:
        """Return the exact typed wire code."""
        return self.value


AIngGeneratedDataobjectStructureKind_1.CONST = CONST
