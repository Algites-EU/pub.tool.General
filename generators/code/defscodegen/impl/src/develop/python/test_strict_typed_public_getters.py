"""Regression: canonical getters must never use Object/Any as a fallback.

The canonical graph can record unresolved schema information temporarily, but
neither public Defs emitter may turn that into an untyped DataObject getter.

@author linhart1
"""
from pathlib import Path
import re

import pytest

from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    AIcgdResolutionTerminalTypeNode_1 as ResolutionTerminalTypeNode,
    AIngResolutionTerminalTypeNodeKind_1 as ResolutionTerminalTypeNodeKind,
)
from eu.algites.tool.codegen.defs.impl.standard.canonical_source_emitter import (
    AIcDefsCodegenCanonicalSourceEmitter as Emitter,
)


def test_unknown_never_emits_an_untyped_public_getter():
    location = 'sample.jsondef.schema.json#/$defs/Thing/properties/value'
    with pytest.raises(ValueError, match=r'Object/Any is forbidden') as failure:
        Emitter.__new__(Emitter)._typed(ResolutionTerminalTypeNode(ResolutionTerminalTypeNodeKind.UNKNOWN), {}, location)
    assert location in str(failure.value)
    assert 'python' in str(failure.value)


def test_known_scalars_remain_precisely_typed():
    assert Emitter.__new__(Emitter)._typed(
        ResolutionTerminalTypeNode(ResolutionTerminalTypeNodeKind.STRING), {}, 'typed-property') == 'str'


@pytest.mark.parametrize('kind', ('missing', 'incompatible'))
def test_common_merger_does_not_silently_lose_business_getter(kind):
    """Real schema source kinds must never disappear through field intersection."""
    from eu.algites.tool.codegen.defs.impl.cli.canonical_defs_codegen_cli import AIcdDefsCodegenCommonContext, _merge_common_contract
    from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
        AIcgdType_1 as Type,
        AIcgdElementList_1 as Group,
        AIcgdElement_1 as Element,
        AIngComposition_1 as Composition,
        AIngSourceInputKind_1 as SourceKind,
    )

    class StubEmitter:
        def __init__(self, field_type):
            self.field_type = field_type
            self.business_parents = {}
            self.schema_urls = {}

        def _fields(self, _node, _types):
            return ([('IdentifierConventions', 'getIdentifierConventions',
                      'setIdentifierConventions', self.field_type, 0, 1, '')]
                    if self.field_type is not None else [])

    contexts = []
    for source, field_type in (
        (SourceKind.XMLDEFS, 'AIigIdentifierConventions_1'),
        (SourceKind.JSONDEFS, None if kind == 'missing'
         else 'AIiMultiMappedList[AIigIdentifierConvention_1]'),
    ):
        node = Type('schema.identity', 'CommonNamingConventions', source,
                    structure=Group(Composition.SEQUENCE, (
                        Element('IdentifierConventions', ResolutionTerminalTypeNode(ResolutionTerminalTypeNodeKind.STRING)),)))
        contexts.append(AIcdDefsCodegenCommonContext(node=node, nodes={'schema.identity': node},
                        emitter=StubEmitter(field_type), language='python', original=source.name))
    with pytest.raises(ValueError, match='IdentifierConventions') as failure:
        _merge_common_contract('naming/convention/aiig_common_naming_conventions_1.py', contexts)
    assert ('absent' if kind == 'missing' else 'incompatible types') in str(failure.value)
    assert 'naming/convention' in str(failure.value)
