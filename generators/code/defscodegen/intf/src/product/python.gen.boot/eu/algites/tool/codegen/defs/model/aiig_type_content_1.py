from __future__ import annotations
from typing import Any

from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.common.techbase.aic_abstract_interface_meta import AIcAbstractInterfaceMeta


class AIigTypeContent_1(AIiDataObject, metaclass=AIcAbstractInterfaceMeta, abstract=True):
    """Exactly one nested structure or symbolic target reference."""
    __data_object_choice_variant_imports__ = ('eu.algites.tool.codegen.defs.model.aiig_type_content_variant_structure1_1:AIigTypeContentVariantStructure1_1', 'eu.algites.tool.codegen.defs.model.aiig_type_content_variant_reference2_1:AIigTypeContentVariantReference2_1')
    __xml_choice_variant_imports__ = __data_object_choice_variant_imports__
