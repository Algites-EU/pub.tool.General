"""Validate the new reference vocabulary independently of generated ABI seeds."""
import json
from pathlib import Path

from jsonschema import Draft202012Validator
from lxml import etree


DEFS = next(p for p in Path(__file__).resolve().parents if p.name == "defscodegen")
SCHEMAS = DEFS / "intf/src/product"
XS = "http://www.w3.org/2001/XMLSchema"

SOURCE = {"source_reference": {
    "source_kind": "JSONDEFS", "source_resource": "model.json",
    "source_pointer": "#/$defs/Node/properties/next",
    "reference_identity": "#/$defs/Node",
}}
TARGET = {"type_identity": {
    "schema_identity": {"schema_path_components": ["example"], "schema_name": "model",
                        "schema_version": "2"},
    "type_path_components": ["Node"], "type_name": "Metadata",
}}
UNVERSIONED = {"type_identity": {
    "schema_identity": {"schema_name": "model"}, "type_name": "Node",
}}
PREFIXED = {"type_identity": {
    "schema_identity": {"schema_path_prefix": "private", "schema_name": "model",
                        "schema_version": "1"}, "type_name": "Node",
}}
CASES = (
    (SOURCE, True), (TARGET, True), (UNVERSIONED, True), (PREFIXED, True),
    ({}, False), ({**SOURCE, **TARGET}, False),
    ({"source_reference": {"source_kind": "JSONDEFS", "reference_identity": "#Node"}}, False),
    ({"type_identity": {"schema_identity": {"schema_name": "model", "schema_version": ""},
                        "type_name": "Node"}}, False),
    ({"type_identity": {"schema_identity": {"schema_name": "model"},
                        "type_path_components": [""], "type_name": "Node"}}, False),
    ({"type_identity": {"schema_identity": {"schema_name": "model"}}}, False),
)


def test_reference_dialects_are_equivalent():
    definitions = []
    for family in ("jsondefs", "yamldefs"):
        path = next((SCHEMAS / family).rglob("canonical-model_1.*.schema.json"))
        schema = json.loads(path.read_text())
        Draft202012Validator.check_schema(schema)
        definitions.append({k: schema["$defs"][k] for k in (
            "TypeReference", "SourceTypeReference", "TypeIdentity", "SchemaIdentity")})
        validator = Draft202012Validator({
            "$defs": schema["$defs"], "$ref": "#/$defs/TypeReference",
        })
        for value, expected in CASES:
            assert validator.is_valid(value) == expected, (family, value)
    assert definitions[0] == definitions[1]


def test_xsd_reference_dialect_matches_json():
    path = next((SCHEMAS / "xmldefs").rglob("canonical-model_1.xsd"))
    root = etree.parse(str(path)).getroot()
    ns = root.attrib["targetNamespace"]
    # Add only a test entry point to exercise the named complex type.
    etree.SubElement(root, f"{{{XS}}}element", name="TestTypeReference", type="tns:TypeReference")
    validator = etree.XMLSchema(root)

    def append(a_parent, a_key, a_value):
        if isinstance(a_value, list):
            for item in a_value:
                append(a_parent, a_key, item)
            return
        element = etree.SubElement(a_parent, f"{{{ns}}}{a_key}")
        if isinstance(a_value, dict):
            for key, value in a_value.items():
                append(element, key, value)
        else:
            element.text = a_value

    for value, expected in CASES:
        item = etree.Element(f"{{{ns}}}TestTypeReference")
        for key, content in value.items():
            append(item, key, content)
        assert validator.validate(item) == expected, (value, validator.error_log)
