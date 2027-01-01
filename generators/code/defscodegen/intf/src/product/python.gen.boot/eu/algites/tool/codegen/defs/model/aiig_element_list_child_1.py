from __future__ import annotations
from eu.algites.lib.common.techbase.aic_abstract_interface_meta import AIcAbstractInterfaceMeta
from typing import Any

from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject


class AIigElementListChild_1(AIiDataObject, metaclass=AIcAbstractInterfaceMeta, abstract=True):
    """One direct child of ELEMENTLIST"""
    __data_object_choice_variant_imports__ = ('eu.algites.tool.codegen.defs.model.aiig_element_list_child_variant_element1_1:AIigElementListChildVariantElement1_1', 'eu.algites.tool.codegen.defs.model.aiig_element_list_child_variant_element_list2_1:AIigElementListChildVariantElementList2_1', 'eu.algites.tool.codegen.defs.model.aiig_element_list_child_variant_list3_1:AIigElementListChildVariantList3_1', 'eu.algites.tool.codegen.defs.model.aiig_element_list_child_variant_map4_1:AIigElementListChildVariantMap4_1')
    __xml_choice_variant_imports__ = __data_object_choice_variant_imports__
