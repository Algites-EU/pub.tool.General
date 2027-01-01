from __future__ import annotations
from typing import Any

from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.common.techbase.aic_abstract_interface_meta import AIcAbstractInterfaceMeta


class AIigTypeReference_1(AIiDataObject, metaclass=AIcAbstractInterfaceMeta, abstract=True):
    """Exactly one source-format reference before resolution or a canonical type identity after resolution."""
    __data_object_choice_variant_imports__ = ('eu.algites.tool.codegen.defs.model.aiig_type_reference_variant_source_reference1_1:AIigTypeReferenceVariantSourceReference1_1', 'eu.algites.tool.codegen.defs.model.aiig_type_reference_variant_type_identity2_1:AIigTypeReferenceVariantTypeIdentity2_1')
    __xml_choice_variant_imports__ = __data_object_choice_variant_imports__
