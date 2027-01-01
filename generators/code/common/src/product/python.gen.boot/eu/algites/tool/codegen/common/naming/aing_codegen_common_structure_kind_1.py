from __future__ import annotations
from typing import Any

from enum import Enum


class CONST:
    """Exact schema wire codes."""
    ENUM_ITEM_CODE___STANDARD_GETTER = 'standard_getter'
    ENUM_ITEM_CODE___LIST_GETTER = 'list_getter'
    ENUM_ITEM_CODE___SET_GETTER = 'set_getter'
    ENUM_ITEM_CODE___STANDARD_SETTER = 'standard_setter'
    ENUM_ITEM_CODE___MULTI_MAPPED_LIST_KEY_SYNTHETIC_GETTER = 'multi_mapped_list_key_synthetic_getter'
    ENUM_ITEM_CODE___MULTI_MAPPED_LIST_VALUE_SYNTHETIC_GETTER = 'multi_mapped_list_value_synthetic_getter'
    ENUM_ITEM_CODE___POSITIONAL_ITEM_SYNTHETIC_GETTER = 'positional_item_synthetic_getter'
    ENUM_ITEM_CODE___CONST_CONTAINER_INTERFACE = 'const_container_interface'
    ENUM_ITEM_CODE___DATA_FIELD_NAME_CONSTANT = 'data_field_name_constant'
    ENUM_ITEM_CODE___SEMANTIC_FIELD_NAME_CONSTANT = 'semantic_field_name_constant'
    ENUM_ITEM_CODE___KEY_ID_CONSTANT = 'key_id_constant'
    ENUM_ITEM_CODE___ENUM_ITEM_CODE_CONSTANT = 'enum_item_code_constant'


class AIngCodegenCommonStructureKind_1(str, Enum):
    """Strictly typed naming role vocabulary for the common domain. Roles in other domains are forbidden.

    Canonical identity: eu.algites.tool.codegen.common.naming.codegen-common-structure-kind; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/common/naming/codegen-common-structure-kind_1.jsondef.schema.json; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/common/naming/codegen-common-structure-kind_1.yamldef.schema.json; version: 1.
    Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-structure-kind_1.xsd}CodegenCommonStructureKind; version: 1."""

    STANDARD_GETTER = CONST.ENUM_ITEM_CODE___STANDARD_GETTER
    LIST_GETTER = CONST.ENUM_ITEM_CODE___LIST_GETTER
    SET_GETTER = CONST.ENUM_ITEM_CODE___SET_GETTER
    STANDARD_SETTER = CONST.ENUM_ITEM_CODE___STANDARD_SETTER
    MULTI_MAPPED_LIST_KEY_SYNTHETIC_GETTER = CONST.ENUM_ITEM_CODE___MULTI_MAPPED_LIST_KEY_SYNTHETIC_GETTER
    MULTI_MAPPED_LIST_VALUE_SYNTHETIC_GETTER = CONST.ENUM_ITEM_CODE___MULTI_MAPPED_LIST_VALUE_SYNTHETIC_GETTER
    POSITIONAL_ITEM_SYNTHETIC_GETTER = CONST.ENUM_ITEM_CODE___POSITIONAL_ITEM_SYNTHETIC_GETTER
    CONST_CONTAINER_INTERFACE = CONST.ENUM_ITEM_CODE___CONST_CONTAINER_INTERFACE
    DATA_FIELD_NAME_CONSTANT = CONST.ENUM_ITEM_CODE___DATA_FIELD_NAME_CONSTANT
    SEMANTIC_FIELD_NAME_CONSTANT = CONST.ENUM_ITEM_CODE___SEMANTIC_FIELD_NAME_CONSTANT
    KEY_ID_CONSTANT = CONST.ENUM_ITEM_CODE___KEY_ID_CONSTANT
    ENUM_ITEM_CODE_CONSTANT = CONST.ENUM_ITEM_CODE___ENUM_ITEM_CODE_CONSTANT

    def code(self) -> str:
        """Return the exact typed wire code."""
        return self.value


AIngCodegenCommonStructureKind_1.CONST = CONST
