from __future__ import annotations
from eu.algites.lib.common.techbase.aic_abstract_interface_meta import AIcAbstractInterfaceMeta
from typing import Any

from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject


class AIigStructure_1(AIiDataObject, metaclass=AIcAbstractInterfaceMeta, abstract=True):
    """One of seven canonical shapes"""
    __data_object_choice_variant_imports__ = ('eu.algites.tool.codegen.defs.model.aiig_structure_variant_type1_1:AIigStructureVariantType1_1', 'eu.algites.tool.codegen.defs.model.aiig_structure_variant_element_list2_1:AIigStructureVariantElementList2_1', 'eu.algites.tool.codegen.defs.model.aiig_structure_variant_element3_1:AIigStructureVariantElement3_1', 'eu.algites.tool.codegen.defs.model.aiig_structure_variant_list4_1:AIigStructureVariantList4_1', 'eu.algites.tool.codegen.defs.model.aiig_structure_variant_map5_1:AIigStructureVariantMap5_1', 'eu.algites.tool.codegen.defs.model.aiig_structure_variant_resolution_terminal_type_node6_1:AIigStructureVariantResolutionTerminalTypeNode6_1', 'eu.algites.tool.codegen.defs.model.aiig_structure_variant_enum7_1:AIigStructureVariantEnum7_1')
    __xml_choice_variant_imports__ = __data_object_choice_variant_imports__
