"""Regression coverage for keyed naming Rule items across the XSD vocabularies.

XMLDEFS encodes structural naming rules with the `StructuralRoleId` attribute
and schema metadata naming rules with `kind`. The value is represented by
an explicit `Value` child in the production schemas.
This does not pretend that external schema dependencies are already resolved.
"""
from pathlib import Path
from xml.etree import ElementTree as ET

import pytest

XS = '{http://www.w3.org/2001/XMLSchema}'
REPO = next(p for p in Path(__file__).resolve().parents if p.name == 'pub.tool.General')
LIB = REPO.parent / 'pub.lib.General'


def _schemas():
    specs = [
        REPO / 'generators/code/defscodegen/intf/src/product/xmldefs/eu/algites/tool/codegen/defs/naming/defscodegen-naming-conventions_1.xsd',
        REPO / 'generators/code/sdocodegen/intf/src/product/xmldefs/eu/algites/tool/codegen/sdo/naming/sdocodegen-naming-conventions_1.xsd',
        REPO / 'generators/code/common/src/product/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd',
        REPO / 'generators/code/common/src/product/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd',
    ]
    if LIB.is_dir():
        specs.extend([
            LIB / 'naming/convention/model/src/product/xmldefs/eu/algites/lib/naming/convention/sourcecode/source-structure-name-conventions_1.xsd',
            LIB / 'naming/convention/model/src/product/xmldefs/eu/algites/lib/naming/convention/sourcecode/dataobject/dataobject-naming-conventions_1.xsd',
            LIB / 'naming/convention/model/src/product/xmldefs/eu/algites/lib/naming/convention/sourcecode/smartdataobject/smartdataobject-naming-conventions_1.xsd',
        ])
    return specs


@pytest.mark.parametrize('path', _schemas(), ids=lambda path: path.name)
def test_keyed_rule_is_an_explicit_value_and_attribute(path):
    """Keep Rule value, required identity attribute and xs:key for each wire representation."""
    root = ET.parse(path).getroot()
    rules = [node for node in root.findall('.//' + XS + 'element')
             if node.get('name') == 'Rule']
    assert rules, path
    for rule in rules:
        identity_attribute = 'StructuralRoleId'
        complex_type = rule.find(XS + 'complexType')
        if complex_type is None:
            prefix, type_name = rule.get('type').split(':', 1)
            assert prefix == 'tns'
            complex_type = root.find(XS + f"complexType[@name='{type_name}']")
        assert complex_type is not None
        simple_content = complex_type.find(XS + 'simpleContent')
        assert simple_content is None
        names = [n.get('name') for n in complex_type.findall(XS + 'sequence/' + XS + 'element')]
        assert names == ['Value']
        assert complex_type.find(XS + 'sequence/' + XS + 'element').get('type') == 'xs:string'
        attributes = [n for n in complex_type.findall(XS + 'attribute') if n.get('name') == identity_attribute]
        assert len(attributes) == 1
        assert attributes[0].get('use') == 'required'
    keyed = [element for element in root.iter(XS + 'element')
             if any(key.find(XS + 'selector') is not None
                    and key.find(XS + 'selector').get('xpath') == 'Rule'
                    for key in element.findall(XS + 'key'))]
    assert keyed, path
    for element in keyed:
        identity_attribute = 'StructuralRoleId'
        for key in element.findall(XS + 'key'):
            if key.find(XS + 'selector') is not None and key.find(XS + 'selector').get('xpath') == 'Rule':
                assert [field.get('xpath') for field in key.findall(XS + 'field')] == ['@' + identity_attribute]


@pytest.mark.skip(reason="Defs Codegen does not yet support xs:simpleContent")
def test_simple_content_rule_fixture():
    """Preserve the original text-valued naming rule for future generator coverage."""
    path = (REPO / 'generators/code/testdata/src/product/config/eu/algites/tool/codegen/testdata'
            / 'simplecontent/simple-content-naming-conventions_1.xsd')
    root = ET.parse(path).getroot()
    rule = root.find('.//' + XS + "element[@name='Rule']")
    assert rule is not None
    extension = rule.find(XS + 'complexType/' + XS + 'simpleContent/' + XS + 'extension')
    assert extension is not None
    assert extension.get('base') == 'xs:string'
    attributes = extension.findall(XS + 'attribute')
    assert len(attributes) == 1 and attributes[0].get('name') == 'StructuralRoleId'
    assert attributes[0].get('use') == 'required'
    key = root.find('.//' + XS + "key[@name='UniqueStructureKinds']")
    assert key.find(XS + 'selector').get('xpath') == 'Rule'
    assert [field.get('xpath') for field in key.findall(XS + 'field')] == ['@StructuralRoleId']
