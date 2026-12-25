"""Offline-first HTTPS reference resolver for canonical Defs Codegen.

The reference URI is retained separately from the declared schema identity.
Local copies and cache entries are storage optimizations. The
resolver does not synthesize or publish a DataObject for a referenced schema.
"""
from __future__ import annotations

from eu.algites.tool.codegen.defs.impl.standard.ais_defs_codegen_diagnostic_ids import AIsDefsCodegenDiagnosticIds
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text as _catalog_text, catalog_validation as _catalog_validation

from dataclasses import dataclass
import hashlib
import json
import os
import re
from pathlib import Path
import tempfile
import time
from typing import Callable
from urllib.parse import urldefrag, urlsplit
from urllib.request import Request, urlopen
import xml.etree.ElementTree as ET

_XS = '{http://www.w3.org/2001/XMLSchema}'
_SUFFIXES = ('.jsondef.schema.json', '.yamldef.schema.json', '.xsd')


@dataclass(frozen=True)
class ResolvedSchema:
    """Immutable public URI, bytes and physical origin for a resolved schema.

    Args:
        uri: Exact absolute URI without a fragment.
        content: Original schema bytes, unmodified by local/cache resolution.
        origin: Local source path, cache path or public URI used for retrieval.
    """
    uri: str
    content: bytes
    origin: str


class SchemaReferenceResolver:
    """Resolve public HTTPS schema identifiers from source, cache, or HTTPS.

    The caller supplies explicit trusted local source directories. On a cache
    miss the resolver downloads only HTTPS and enforces response-size and time
    limits; requests never follow a redirect to a non-HTTPS protocol. Cached
    schema bytes are validated again before use. No XML DTD processing occurs.
    """

    def __init__(self, source_roots: tuple[Path, ...] = (), cache_dir: Path | None = None,
                 *, max_bytes: int = 4 * 1024 * 1024, timeout: float = 8,
                 attempts: int = 2, fetch: Callable[[str, float], bytes] | None = None,
                 locations_file: Path | None = None):
        """Configure source lookup and bounded HTTPS transport.

        Args:
            source_roots: Declared checkout roots for offline schema lookup.
            cache_dir: Cache directory; defaults to a dedicated Modustro path.
            max_bytes: Maximum schema size, inclusive, in bytes.
            timeout: Timeout of each network attempt, in seconds.
            attempts: Maximum number of bounded HTTPS attempts.
            fetch: Optional injected transport for deterministic unit tests.
            locations_file: Optional logical identifier-to-retrieval-location map.
                Unmapped references use ordinary resolution.
        Raises:
            ValueError: Invalid resource limits or cache directory.
        """
        if max_bytes < 1 or timeout <= 0 or attempts < 1:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00439__INVALID_SCHEMA_REFERENCE_RESOURCE_LIMITS))
        self.source_roots = tuple(Path(p).resolve(strict=True) for p in source_roots)
        self.cache_dir = Path(cache_dir or Path.home() / '.modustro/cache/defs-schemas').expanduser()
        self.max_bytes = max_bytes
        self.timeout = timeout
        self.attempts = attempts
        self._fetch = fetch or self._download
        self._indexed: dict[str, Path] | None = None
        self._locations = self._load_locations(locations_file) if locations_file is not None else None

    @staticmethod
    def read_locations(filename: Path) -> dict[str, str]:
        """Read identifier=value records; identifiers are opaque strings."""
        location = Path(filename).expanduser().resolve(strict=True)
        result = {}
        for number, raw in enumerate(location.read_text(encoding='utf-8').splitlines(), 1):
            line = raw.strip()
            if not line or line.startswith(('#', '!')):
                continue
            key, separator, value = line.partition('=')
            key, value = key.strip(), value.strip()
            if not separator or not key or not value:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00749__INVALID_SCHEMA_LOCATION_MAPPING, str(location), str(number)))
            if key in result:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00750__DUPLICATE_SCHEMA_LOCATION_IDENTIFIER, str(location), str(number), key))
            result[key] = value
        return result

    @classmethod
    def read_source_locations(cls, filename: Path) -> dict[str, str]:
        result = cls.read_locations(filename)
        for key, value in result.items():
            try:
                parsed = urlsplit(value)
                valid = (bool(parsed.scheme) and bool(value.split(':', 1)[1])
                         and not re.search(r'[\s<>"{}|\\^`]|%(?![0-9a-fA-F]{2})', value)
                         and '#' not in value
                         and (parsed.scheme not in ('http', 'https') or bool(parsed.hostname)))
            except ValueError:
                valid = False
            if not valid:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00751__INVALID_SCHEMA_SOURCE_LOCATION, key, value))
        return result

    @classmethod
    def _load_locations(cls, filename: Path) -> dict[str, str]:
        result = cls.read_locations(filename)
        for key, value in result.items():
            if value.startswith('https://'):
                try:
                    parsed = urlsplit(value)
                    valid = (bool(parsed.hostname) and parsed.username is None and parsed.password is None
                             and '#' not in value and not re.search(r'[\s<>"{}|\\^`]|%(?![0-9a-fA-F]{2})', value))
                except ValueError:
                    valid = False
                if not valid:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00752__INVALID_SCHEMA_RETRIEVAL_LOCATION, key, value))
            else:
                target = Path(value)
                if not target.is_absolute() or not target.is_file() or target.is_symlink():
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00753__UNSAFE_SCHEMA_RETRIEVAL_LOCATION, key, value))
                result[key] = str(target.resolve(strict=True))
        return result

    def has_mapping(self, identifier: str) -> bool:
        return identifier in (self._locations or {})

    def _mapped(self, uri: str, namespace: str | None, allow_network: bool):
        document = urldefrag(uri)[0]
        key = namespace if namespace else document
        target = (self._locations or {}).get(key)
        if target is None:
            return None
        if target.startswith('https://'):
            if not allow_network:
                return None
            content = self._fetch(target, self.timeout)
        else:
            content = Path(target).read_bytes()
        if not content or len(content) > self.max_bytes:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00669__INVALID_SCHEMA_SIZE, target))
        suffix = '.xsd' if content.lstrip().startswith(b'<') else '.jsondef.schema.json'
        identity = self._schema_identity(content, suffix)
        if identity != key:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00754__MAPPED_SCHEMA_IDENTIFIER_MISMATCH, key, identity, target))
        return ResolvedSchema(document or key, content, target)

    @staticmethod
    def _validate_uri(uri: str) -> str:
        """Accept only absolute HTTPS schema URIs without userinfo or query."""
        document, fragment = urldefrag(uri)
        parsed = urlsplit(document)
        if (parsed.scheme != 'https' or not parsed.hostname or parsed.username or parsed.password
                or parsed.query):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00441__SCHEMA_REFERENCE_REQUIRES_AN_ABSOLUTE_HTTPS_SCHEMA_URI, str(uri)))
        if fragment and not fragment.startswith('/'):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00442__UNSUPPORTED_NON_JSON_POINTER_SCHEMA_FRAGMENT, str(uri)))
        return document

    @staticmethod
    def _schema_identity(blob: bytes, suffix: str) -> str:
        """Read the published JSON $id or XSD targetNamespace, without fetching imports."""
        if suffix == '.xsd':
            if b'<!DOCTYPE' in blob.upper() or b'<!ENTITY' in blob.upper():
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00449__DTD_ENTITY_DECLARATIONS_FORBIDDEN_IN_XSD_REFERENCES))
            root = ET.fromstring(blob)
            if root.tag != _XS + 'schema':
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00450__REFERENCED_DOCUMENT_IS_NOT_AN_XSD_SCHEMA))
            return root.attrib.get('targetNamespace', '')
        doc = json.loads(blob.decode('utf-8'))
        if not isinstance(doc, dict) or not isinstance(doc.get('$id'), str):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00443__REFERENCED_JSON_YAMLDEFS_SCHEMA_REQUIRES_AN_EXPLICIT_ID))
        return doc['$id']

    @staticmethod
    def _suffix(uri: str) -> str:
        return next(s for s in _SUFFIXES if uri.endswith(s))

    def _verify(self, uri: str, data: bytes, namespace: str | None = None) -> bytes:
        if not data or len(data) > self.max_bytes:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00669__INVALID_SCHEMA_SIZE, str(uri)))
        is_xml = namespace is not None or data.lstrip().startswith(b'<')
        identity = self._schema_identity(data, '.xsd' if is_xml else '.jsondef.schema.json')
        if is_xml:
            if namespace is not None and identity != namespace:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00451__IMPORTED_XSD_TARGETNAMESPACE_MISMATCH_FOR, f'{uri}', f'{identity!r}', f'{namespace!r}'))
        return data

    def _local_index(self) -> dict[str, Path]:
        if self._indexed is not None:
            return self._indexed
        result: dict[str, Path] = {}
        for root in self.source_roots:
            for source in sorted(root.rglob('*')):
                if (not source.is_file() or source.is_symlink() or
                        any(p in {'build', '.git', 'node_modules', '__pycache__', '.venv'}
                            for p in source.relative_to(root).parts)):
                    continue
                # A dependency may be a source checkout with src/product,
                # or the unpacked content of a JAR/wheel with schema resources
                # at its package root. In both cases only verified published
                # schema IDs are indexed; develop fixtures are excluded.
                relative_parts = source.relative_to(root).parts
                if any(relative_parts[i:i + 2] == ('src', 'develop')
                       for i in range(len(relative_parts) - 1)):
                    continue
                if not any(source.name.endswith(s) for s in _SUFFIXES):
                    continue
                if source.stat().st_size > self.max_bytes:
                    continue
                try:
                    blob = source.read_bytes()
                    uri = self._schema_identity(blob, self._suffix(source.name))
                    if not uri:
                        continue
                except (ValueError, ET.ParseError, UnicodeError, OSError):
                    continue
                if uri in result and result[uri].read_bytes() != blob:
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00455__CONFLICTING_PUBLISHED_LOCAL_SCHEMA_DECLARATIONS_FOR_AND, str(uri), str(str(result[uri])), str(str(source))))
                result[uri] = source
        self._indexed = result
        return result

    def _download(self, uri: str, timeout: float) -> bytes:
        class HTTPSOnlyRedirect(__import__('urllib.request', fromlist=['HTTPRedirectHandler']).HTTPRedirectHandler):
            def redirect_request(self, request, fp, code, message, headers, newurl):
                if urlsplit(newurl).scheme != 'https':
                    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00456__SCHEMA_REDIRECT_TO_NON_HTTPS_URL_REFUSED))
                return super().redirect_request(request, fp, code, message, headers, newurl)
        from urllib.request import build_opener
        opener = build_opener(HTTPSOnlyRedirect)
        with opener.open(Request(uri, headers={'Accept': 'application/schema+json, application/xml, */*'}),
                         timeout=timeout) as response:
            return response.read(self.max_bytes + 1)

    def resolve_local(self, uri: str, *, namespace: str | None = None) -> ResolvedSchema | None:
        """Probe explicitly supplied source dependencies without cache or network fallback."""
        mapped = self._mapped(uri, namespace, False)
        if mapped is not None or self.has_mapping(namespace or urldefrag(uri)[0]):
            return mapped
        document = urldefrag(uri)[0]
        key = namespace or document
        source = self._local_index().get(key)
        if source is None:
            return None
        content = source.read_bytes()
        if not content or len(content) > self.max_bytes:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00669__INVALID_SCHEMA_SIZE, str(source)))
        identity = self._schema_identity(content, self._suffix(source.name))
        if identity != key:
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00754__MAPPED_SCHEMA_IDENTIFIER_MISMATCH, key, identity, str(source)))
        return ResolvedSchema(document, content, str(source))

    def resolve(self, uri: str, *, namespace: str | None = None) -> ResolvedSchema:
        """Return verified source bytes, resolving locally, cached, then remotely.

        Args:
            uri: Absolute HTTPS $id/schemaLocation, optional JSON Pointer suffix.
            namespace: For an XSD import, required targetNamespace if known.
        Returns:
            Schema bytes and exact provenance; fragment is not part of bytes.
        Raises:
            ValueError: Invalid URI, mismatched identity, or invalid schema.
            RuntimeError: HTTPS attempts exhausted or cache content invalid.
        """
        mapped = self._mapped(uri, namespace, True)
        if mapped is not None:
            return mapped
        local = self.resolve_local(uri, namespace=namespace)
        if local is not None:
            return local
        document = self._validate_uri(uri)
        self.cache_dir.mkdir(parents=True, exist_ok=True)
        cache = self.cache_dir / (hashlib.sha256(document.encode('utf-8')).hexdigest() + next((s for s in _SUFFIXES if document.endswith(s)), '.schema'))
        if cache.exists():
            if cache.is_symlink():
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00454__REFUSING_SYMLINKED_SCHEMA_CACHE_ENTRY, str(str(cache))))
            return ResolvedSchema(document, self._verify(document, cache.read_bytes(), namespace), str(cache))
        last: Exception | None = None
        for number in range(self.attempts):
            try:
                payload = self._verify(document, self._fetch(document, self.timeout), namespace)
                with tempfile.NamedTemporaryFile(dir=self.cache_dir, delete=False) as stream:
                    staged = Path(stream.name)
                    stream.write(payload)
                try:
                    os.replace(staged, cache)
                finally:
                    staged.unlink(missing_ok=True)
                return ResolvedSchema(document, payload, document)
            except (OSError, TimeoutError) as error:
                last = error
                if number + 1 < self.attempts:
                    time.sleep(0.2)
        raise RuntimeError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00438__CANNOT_RESOLVE_HTTPS_SCHEMA_AFTER_ATTEMPTS, f'{document}', f'{self.attempts}', f'{last}')) from last
