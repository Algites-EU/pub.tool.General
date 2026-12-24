from __future__ import annotations
from typing import Any

from enum import Enum


class CONST:
    """Exact schema wire codes."""
    ENUM_ITEM_CODE___SCHEMA_SOURCE_SCHEMA_URL = 'schema_source_schema_url'
    ENUM_ITEM_CODE___SCHEMA_SOURCE_SCHEMA_IDENTIFIER = 'schema_source_schema_identifier'
    ENUM_ITEM_CODE___SCHEMA_SOURCE_SCHEMA_VERSION = 'schema_source_schema_version'
    ENUM_ITEM_CODE___DATA_SOURCE_SCHEMA_URL = 'data_source_schema_url'
    ENUM_ITEM_CODE___DATA_SOURCE_SCHEMA_IDENTIFIER = 'data_source_schema_identifier'
    ENUM_ITEM_CODE___DATA_SOURCE_SCHEMA_VERSION = 'data_source_schema_version'


class AIngGeneratedDataobjectSchemaMetadataKind_1(str, Enum):
    """Six schema-header and instance-document metadata field-name roles for Defs and SDO code generation. Method names are modeled separately.

    Canonical identity: eu.algites.tool.codegen.common.naming.generated-dataobject-schema-metadata-kind; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/common/naming/generated-dataobject-schema-metadata-kind_1.jsondef.schema.json; version: 1.
    Equivalent schema identity: https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/common/naming/generated-dataobject-schema-metadata-kind_1.yamldef.schema.json; version: 1.
    Equivalent schema identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/generated-dataobject-schema-metadata-kind_1.xsd}GeneratedDataobjectSchemaMetadataKind; version: 1."""

    SCHEMA_SOURCE_SCHEMA_URL = CONST.ENUM_ITEM_CODE___SCHEMA_SOURCE_SCHEMA_URL
    SCHEMA_SOURCE_SCHEMA_IDENTIFIER = CONST.ENUM_ITEM_CODE___SCHEMA_SOURCE_SCHEMA_IDENTIFIER
    SCHEMA_SOURCE_SCHEMA_VERSION = CONST.ENUM_ITEM_CODE___SCHEMA_SOURCE_SCHEMA_VERSION
    DATA_SOURCE_SCHEMA_URL = CONST.ENUM_ITEM_CODE___DATA_SOURCE_SCHEMA_URL
    DATA_SOURCE_SCHEMA_IDENTIFIER = CONST.ENUM_ITEM_CODE___DATA_SOURCE_SCHEMA_IDENTIFIER
    DATA_SOURCE_SCHEMA_VERSION = CONST.ENUM_ITEM_CODE___DATA_SOURCE_SCHEMA_VERSION

    def code(self) -> str:
        """Return the exact typed wire code."""
        return self.value


AIngGeneratedDataobjectSchemaMetadataKind_1.CONST = CONST
