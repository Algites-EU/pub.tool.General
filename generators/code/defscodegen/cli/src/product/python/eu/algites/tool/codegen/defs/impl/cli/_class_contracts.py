"""Read-only, no-classloading index of compiled Java Defs interface metadata.

Class files are inspected as data. Only class and runtime annotation metadata are
needed; no dependency classes are loaded and no arbitrary class initializer runs.

@author linhart1
"""
from __future__ import annotations

from eu.algites.tool.codegen.defs.impl.standard.ais_defs_codegen_diagnostic_ids import AIsDefsCodegenDiagnosticIds
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text as _catalog_text, catalog_validation as _catalog_validation

from pathlib import Path
import struct
from typing import NamedTuple
from eu.algites.tool.codegen.defs.impl.standard.canonical_identity_index import TypeIdentityKey


class Contract(NamedTuple):
    """Existing compiled contract with a separate source alias and canonical key."""

    source_alias: str | None
    identity: TypeIdentityKey | None
    symbol: str
    parents: frozenset[str]


class _Reader:
    """Bounds-checked JVM class-file reader."""

    def __init__(self, data: bytes, source: Path):
        self.data, self.source, self.pos = data, source, 0

    def take(self, size: int) -> bytes:
        if size < 0 or self.pos + size > len(self.data):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00005__TRUNCATED_CLASS_FILE_AT_BYTE, f'{self.source}', f'{self.pos}'))
        result = self.data[self.pos:self.pos + size]
        self.pos += size
        return result

    def u1(self):
        return self.take(1)[0]

    def u2(self):
        return struct.unpack('>H', self.take(2))[0]

    def u4(self):
        return struct.unpack('>I', self.take(4))[0]


def read_class_contracts(path: Path) -> tuple[Contract, ...]:
    """Return compiled contracts with source aliases and optional canonical keys.

    Ignore compiled SDO contracts and unrelated classes. Reject malformed
    class files rather than silently accepting a possibly misleading identity.
    """
    if path.stat().st_size > 8_000_000:
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00001__OVERSIZED_CLASS_FILE_METADATA, f'{path}'))
    reader = _Reader(path.read_bytes(), path)
    if reader.u4() != 0xCAFEBABE:
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00002__INVALID_JAVA_CLASS_FILE_MAGIC, f'{path}'))
    reader.u2(); reader.u2()  # minor and major version
    count = reader.u2()
    cp: list[tuple[int, object] | None] = [None] * count
    index = 1
    while index < count:
        tag = reader.u1()
        if tag == 1:
            length = reader.u2()
            cp[index] = (tag, reader.take(length).decode('utf-8', errors='replace'))
        elif tag in (3, 4):
            cp[index] = (tag, reader.u4())
        elif tag in (5, 6):
            reader.take(8)
            index += 1
        elif tag in (7, 8, 16, 19, 20):
            cp[index] = (tag, reader.u2())
        elif tag in (9, 10, 11, 12, 17, 18):
            reader.take(4)
        elif tag == 15:
            reader.take(3)
        else:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00009__UNSUPPORTED_JVM_CONSTANT_POOL_TAG, f'{path}', f'{tag}'))
        index += 1

    def utf8(i):
        value = cp[i] if 0 < i < len(cp) else None
        if value is None or value[0] != 1:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00006__INVALID_JVM_UTF8_CONSTANT, f'{path}', f'{i}'))
        return value[1]

    def class_name(i):
        value = cp[i] if 0 < i < len(cp) else None
        if value is None or value[0] != 7:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00007__INVALID_JVM_CLASS_CONSTANT, f'{path}', f'{i}'))
        return utf8(value[1]).replace('/', '.')

    def element_value():
        tag = chr(reader.u1())
        if tag in 'BCDFIJSZs':
            i = reader.u2()
            if tag == 's':
                return utf8(i)
            return cp[i][1] if cp[i] else None
        if tag == 'e':
            reader.u2()
            return utf8(reader.u2())
        if tag == 'c':
            return utf8(reader.u2())
        if tag == '@':
            return annotation()[1]
        if tag == '[':
            return [element_value() for _ in range(reader.u2())]
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00003__INVALID_ANNOTATION_ELEMENT_TAG, f'{path}', f'{tag}'))

    def annotation():
        typ = utf8(reader.u2())
        return typ, {utf8(reader.u2()): element_value() for _ in range(reader.u2())}

    def skip_attributes():
        for _ in range(reader.u2()):
            reader.u2()
            reader.take(reader.u4())

    access = reader.u2()
    this_class = class_name(reader.u2())
    reader.u2()  # superclass
    parents = frozenset(class_name(reader.u2()) for _ in range(reader.u2()))
    for _ in range(reader.u2()):
        reader.take(6)
        skip_attributes()
    for _ in range(reader.u2()):
        reader.take(6)  # method flags, name and descriptor
        skip_attributes()
    attributes: dict[str, dict] = {}
    for _ in range(reader.u2()):
        name = utf8(reader.u2())
        length = reader.u4()
        end = reader.pos + length
        if name in ('RuntimeVisibleAnnotations', 'RuntimeInvisibleAnnotations'):
            for _ in range(reader.u2()):
                descriptor, values = annotation()
                attributes[descriptor.rsplit('/', 1)[-1].removesuffix(';').removeprefix('L')] = values
            if reader.pos != end:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00008__UNEXPECTED_ANNOTATION_ATTRIBUTE_LENGTH, f'{path}'))
        else:
            reader.take(length)
    if reader.pos != len(reader.data):
        raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00004__UNEXPECTED_TRAILING_CLASS_FILE_DATA, f'{path}'))
    if not access & (0x0200 | 0x4000) or parents.intersection({
            'eu.algites.lib.data.smartdataobject.AIiSmartDataObject',
            'eu.algites.lib.data.smartdataobject.AIiTypedSmartDataObject'}):
        return ()
    # One unified read-only interface can provide independent identities for
    # all three formats. Never select only XML because its annotation appears.
    if access & 0x4000:
        parents = frozenset()
    identities: set[str] = set()
    xml = attributes.get('AIaDataObjectXmlSchema')
    if xml and xml.get('definitionKind', 'TYPE') in ('TYPE', 'ELEMENT'):
        local = xml.get('namespaceLocalName', '')
        if local:
            namespace = str(xml.get('namespace', ''))
            qname = ('{' + namespace + '}' if namespace else '') + str(local)
            identities.add('xml:element:' + qname if xml.get('definitionKind') == 'ELEMENT'
                           else '{' + namespace + '}' + str(local))
    for name in ('AIaDataObjectJsonSchema', 'AIaDataObjectYamlSchema'):
        form = attributes.get(name)
        if form and str(form.get('schemaUrl', '')).startswith('https://'):
            identities.add(str(form['schemaUrl']))
    metadata = [attributes.get('AIaDataObject', {}), *attributes.get('AIaDataObjects', {}).get('value', ())]
    keys = [key for values in metadata if (key := TypeIdentityKey.from_metadata(values)) is not None]
    return tuple(Contract(alias, key, this_class, parents)
                 for key in keys for alias in (sorted(identities) if identities else [None]))
