from __future__ import annotations
from typing import Any

from enum import Enum


class CONST:
    """Exact schema wire codes."""
    ENUM_ITEM_CODE___RAW_GETTER = 'raw_getter'
    ENUM_ITEM_CODE___RAW_PRESENCE_CHECKER_METHOD = 'raw_presence_checker_method'
    ENUM_ITEM_CODE___RAW_UNSETTER = 'raw_unsetter'
    ENUM_ITEM_CODE___RAW_EMPTY_SETTER = 'raw_empty_setter'
    ENUM_ITEM_CODE___RAW_EMPTY_CHECKER_METHOD = 'raw_empty_checker_method'
    ENUM_ITEM_CODE___READ_ONLY_PROXY_CLASS = 'read_only_proxy_class'
    ENUM_ITEM_CODE___GENERIC_FIELD_TYPE_PARAMETER_NAME = 'generic_field_type_parameter_name'
    ENUM_ITEM_CODE___GENERIC_LIST_ITEM_TYPE_PARAMETER_NAME = 'generic_list_item_type_parameter_name'


class AIngSdocodegenStructureKind_1(str, Enum):
    """Strictly typed naming role vocabulary for the sdo domain. Roles in other domains are forbidden.

    Canonical identity: eu.algites.tool.codegen.sdo.naming.sdocodegen-structure-kind; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-structure-kind_1.jsondef.schema.json; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-structure-kind_1.yamldef.schema.json; version: 1.
    Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-structure-kind_1.xsd}SdocodegenStructureKind; version: 1."""

    RAW_GETTER = CONST.ENUM_ITEM_CODE___RAW_GETTER
    RAW_PRESENCE_CHECKER_METHOD = CONST.ENUM_ITEM_CODE___RAW_PRESENCE_CHECKER_METHOD
    RAW_UNSETTER = CONST.ENUM_ITEM_CODE___RAW_UNSETTER
    RAW_EMPTY_SETTER = CONST.ENUM_ITEM_CODE___RAW_EMPTY_SETTER
    RAW_EMPTY_CHECKER_METHOD = CONST.ENUM_ITEM_CODE___RAW_EMPTY_CHECKER_METHOD
    READ_ONLY_PROXY_CLASS = CONST.ENUM_ITEM_CODE___READ_ONLY_PROXY_CLASS
    GENERIC_FIELD_TYPE_PARAMETER_NAME = CONST.ENUM_ITEM_CODE___GENERIC_FIELD_TYPE_PARAMETER_NAME
    GENERIC_LIST_ITEM_TYPE_PARAMETER_NAME = CONST.ENUM_ITEM_CODE___GENERIC_LIST_ITEM_TYPE_PARAMETER_NAME

    def code(self) -> str:
        """Return the exact typed wire code."""
        return self.value


AIngSdocodegenStructureKind_1.CONST = CONST
