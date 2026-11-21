"""Keep the format-specific SDO naming enum declarations ABI-compatible."""
import json
from pathlib import Path
from xml.etree import ElementTree as ET


PRODUCT = (next(parent for parent in Path(__file__).resolve().parents
                if parent.name == 'pub.tool.General')
           / 'generators/code/sdocodegen/intf/src/product')
NAMING = Path('eu/algites/tool/codegen/sdo/naming')
STEM = 'sdocodegen-structure-kind_1'


def test_structure_kind_has_identical_ordered_values_in_all_three_schema_formats():
    """A single generated enum must have exactly one wire-value contract."""
    json_values = json.loads((PRODUCT / 'jsondefs' / NAMING /
                              f'{STEM}.jsondef.schema.json').read_text())['enum']
    yaml_values = json.loads((PRODUCT / 'yamldefs' / NAMING /
                              f'{STEM}.yamldef.schema.json').read_text())['enum']
    xml = ET.parse(PRODUCT / 'xmldefs' / NAMING / f'{STEM}.xsd').getroot()
    ns = {'xs': 'http://www.w3.org/2001/XMLSchema'}
    xml_values = [item.attrib['value'] for item in xml.findall(
        "xs:simpleType[@name='SdocodegenStructureKind']/xs:restriction/xs:enumeration", ns)]

    assert json_values == yaml_values == xml_values
    assert 'read_only_proxy_class' in xml_values
    assert len(xml_values) == len(set(xml_values))
