from __future__ import annotations
from eu.algites.lib.common.techbase.aic_abstract_interface_meta import AIcAbstractInterfaceMeta
from typing import Any

from abc import ABC


class AIigTypeContent_1(ABC, metaclass=AIcAbstractInterfaceMeta, abstract=True):
    """Exactly one nested structure or symbolic target reference."""
    __data_object_choice_variant_imports__ = ('eu.algites.tool.codegen.defs.model.aiig_type_content_variant_structure1_1:AIigTypeContentVariantStructure1_1', 'eu.algites.tool.codegen.defs.model.aiig_type_content_variant_target_identity2_1:AIigTypeContentVariantTargetIdentity2_1')
    __xml_choice_variant_imports__ = __data_object_choice_variant_imports__
