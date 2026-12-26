"""Validate and serialize the schema-generated canonical Defs object graph.

The structural graph is read from the generated SDO runtime. During the seed
transition the Type boundary projects source aliases to explicit schema/type
identities and TypeReference choices; source naming hints are not serialized.
"""
from __future__ import annotations

from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_fatal as _catalog_fatal

from eu.algites.tool.codegen.defs.impl.standard.ais_defs_codegen_diagnostic_ids import AIsDefsCodegenDiagnosticIds
from eu.algites.tool.codegen.common.catalog_diagnostics import catalog_text as _catalog_text, catalog_validation as _catalog_validation

from collections.abc import Iterable, Mapping, Sequence
from dataclasses import is_dataclass
from decimal import Decimal
from enum import Enum
from typing import Any

from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object import AIcSmartDataObject

from eu.algites.tool.codegen.defs.impl.standard.canonical_generated_model import (
    AIcgdCanonicalModel_1, AIcgdType_1, AIcgdElementList_1,
    AIcgdElement_1, AIcgdCollectionNode_1, AIcgdMap_1,
    AIngResolutionState_1, AIcgdSourceBinding_1,
)


def _require_linked(node: Any) -> None:
    """Reject unresolved symbolic references anywhere in a generated model tree."""
    if isinstance(node, AIcgdType_1):
        if node.resolution_state is not AIngResolutionState_1.RESOLVED:
            raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00007__UNRESOLVED_CANONICAL_TYPE_AT_RESOLVE_REFERENCES_BEFORE_CONTRACT_EMISSION, (f'{node.identity!r}', f'{node.resolution_state.value}'))
        if node.target_identity:
            if node.structure is not None:
                raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00010__TYPE_CANNOT_OWN_BOTH_A_TARGET_AND_A_STRUCTURE, (f'{node.identity!r}',))
        elif node.structure is not None:
            _require_linked(node.structure)
        else:
            raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00011__RESOLVED_CANONICAL_TYPE_HAS_NO_STRUCTURE_OR_TARGET, (f'{node.identity!r}',))
    elif isinstance(node, AIcgdElementList_1):
        for child in node.children:
            _require_linked(child)
    elif isinstance(node, AIcgdElement_1):
        _require_linked(node.structure)
    elif isinstance(node, AIcgdCollectionNode_1):
        _require_linked(node.item)
    elif isinstance(node, AIcgdMap_1):
        _require_linked(node.key_type)
        _require_linked(node.value_type)


def _identity_fields(a_key):
    schema = a_key.schema_identity
    fields = {'schema_name': schema.schema_name, 'schema_path_components': list(schema.schema_path_components)}
    if schema.schema_path_prefix is not None:
        fields['schema_path_prefix'] = schema.schema_path_prefix
    if schema.schema_version is not None:
        fields['schema_version'] = schema.schema_version
    return {'schema_identity': fields, 'type_path_components': list(a_key.type_path_components),
            'type_name': a_key.type_name}


def _reference_fields(a_alias, a_owner, a_keys, a_external_aliases):
    key = a_keys.get(a_alias)
    if key is not None:
        return {'type_identity': _identity_fields(key)}
    # An external parent verified through the legacy interface registry may
    # not yet supply a structured identity. Preserve its source reference;
    # never manufacture a target schema identity from a class name or QName.
    for kind, bindings in a_owner.source_bindings.items() if a_alias in a_external_aliases else ():
        for binding in bindings:
            if binding.source_resource and binding.source_pointer:
                return {'source_reference': {'source_kind': kind.value,
                    'source_resource': binding.source_resource, 'source_pointer': binding.source_pointer,
                    'reference_identity': a_alias}}
    raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00702__UNRESOLVED_REFERENCE_SUPPLY_ITS_DECLARED_TYPE_OR_A_SUPPORTED,
                                  a_owner.identity, a_alias))


def _generated_data_tree(value: Any, a_keys: Mapping | None = None, a_external_aliases=frozenset()) -> Any:
    """Project generated SDO fields into their schema-declared data names.

    This is a format-neutral view of *existing generated objects*, not another
    canonical model or a replacement for the independent SDO serializer. The
    field names come from runtime metadata and choice branch declarations.

    :param value: Generated SDO object, sealed-choice record, sequence or scalar.
    :return: Plain mapping, sequence, or schema-coded scalar.
    :raises TypeError: If a non-generated value cannot be represented safely.
    """
    if value is None or isinstance(value, (str, int, float, bool, Decimal)):
        return value
    if isinstance(value, Enum):
        code = getattr(value, 'code', None)
        if not callable(code):
            raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00008__CANONICAL_ENUM_HAS_NO_SCHEMA_CODE, (str(repr(type(value))),))
        return code()
    if isinstance(value, AIcgdType_1):
        keys = a_keys or {}
        fields = {'origin': value.origin.value, 'description': value.description,
                  'resolution_state': value.resolution_state.value,
                  'source_bindings': _generated_data_tree(value.getSourceBindings(), keys, a_external_aliases),
                  'inherited_from_types': [_reference_fields(parent, value, keys, a_external_aliases)
                                           for parent in value.inherited_from_types]}
        if value.inherit_nongenerated_business_parent_interface:
            fields['inherit_nongenerated_business_parent_interface'] = True
        value._canonical_target_identity = keys.get(value.target_identity)
        value._canonical_parent_identities = tuple(keys.get(parent) for parent in value.inherited_from_types)
        if value.target_identity:
            fields['content'] = {'reference': _reference_fields(value.target_identity, value, keys, a_external_aliases)}
        else:
            value._canonical_identity_key = keys[value.identity]
            fields['identity'] = _identity_fields(value._canonical_identity_key)
            from .canonical_generated_model import _selected
            fields['content'] = {'structure': _generated_data_tree(_selected(value.structure), keys, a_external_aliases)}
        from .canonical_generated_model import materialize_type_contract
        materialize_type_contract(value, fields)
        return fields
    if isinstance(value, AIcSmartDataObject):
        raw = value.getRawValues()
        encoded = {field.getDataFieldName(): _generated_data_tree(raw[field.getSemanticFieldName()], a_keys, a_external_aliases)
                   for field in value._metadata().getFields()
                   if field.getSemanticFieldName() in raw}
        if isinstance(value, AIcgdElementList_1):
            # The canonical ElementList schema requires ``children`` even when
            # an empty lazy collection is absent from the SDO raw-value map.
            # Java's canonical payload always emits the corresponding empty list.
            encoded.setdefault('children', [])
        if isinstance(value, AIcgdSourceBinding_1):
            if not encoded.get('reference_identities'):
                encoded.pop('reference_identities', None)
            if value.schema_id is not None:
                encoded['schema_id'] = value.schema_id
        return encoded
    if is_dataclass(value) and hasattr(value, '__xml_choice_component_names__'):
        result = {}
        for name in value.__xml_choice_component_names__:
            getter = getattr(value, 'get' + (''.join(part.title() for part in name.split('_')) if '_' in name else name[0].upper() + name[1:]), None)
            if not callable(getter):
                raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00012__GENERATED_CHOICE_HAS_NO_GETTER_FOR, (str(repr(name)),))
            result[name] = _generated_data_tree(getter(), a_keys, a_external_aliases)
        return result
    if isinstance(value, Mapping):
        if not all(isinstance(key, str) for key in value):
            raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00009__CANONICAL_DATA_OBJECT_KEYS_MUST_BE_STRINGS, ())
        return {key: _generated_data_tree(item, a_keys, a_external_aliases) for key, item in value.items()}
    if isinstance(value, Sequence) and not isinstance(value, (str, bytes)):
        return [_generated_data_tree(item, a_keys, a_external_aliases) for item in value]
    raise _catalog_fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00006__UNEXPECTED_CANONICAL_GENERATED_VALUE, (str(repr(type(value))),))


class AIcDefsCodegenCanonicalContractPayload:
    """Serialize only the generated canonical model contract with source provenance."""

    @staticmethod
    def emit(types: Iterable[AIcgdType_1], a_identity_keys: Mapping, a_external_aliases=()) -> dict[str, Any]:
        """Serialize linked definitions as one generated canonical document.

        Args:
            types: Top-level, linked schema-generated TYPE implementations.

        Returns:
            JSON-schema compatible mapping produced by the independent SDO runtime.

        Raises:
            TypeError: An input is not a generated TYPE implementation.
            ValueError: A duplicate identity or unresolved symbolic type is found.
        """
        roots = list(types)
        seen: set[str] = set()
        for declared in roots:
            if not isinstance(declared, AIcgdType_1):
                raise TypeError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00108__TOP_LEVEL_CANONICAL_DECLARATIONS_MUST_BE_TYPE))
            if declared.identity in seen:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00109__DUPLICATE_CANONICAL_TYPE_IDENTITY, f'{declared.identity}'))
            seen.add(declared.identity)
            _require_linked(declared)
        keys = dict(a_identity_keys)
        from .canonical_identity_index import declarations
        declared = declarations(roots)
        for alias in declared:
            if keys.get(alias) is None:
                raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00119__TYPE_IDENTITY_MUST_NOT_BE_EMPTY))
        declaration_keys_only = {alias: keys[alias] for alias in declared}
        if len(set(declaration_keys_only.values())) != len(declaration_keys_only):
            raise ValueError(_catalog_text(AIsDefsCodegenDiagnosticIds.Error.E00109__DUPLICATE_CANONICAL_TYPE_IDENTITY, str(keys)))
        document = AIcgdCanonicalModel_1()
        document.getTypesList().extend(roots)
        # The generated SDO runtime owns all field definitions. Use only its
        # current schema-neutral metadata, never deprecated to_mapping().
        return _generated_data_tree(document, keys, frozenset(a_external_aliases))
