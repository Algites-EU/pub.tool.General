"""Mypy regression of generated Python SDO *public* mutable APIs.

These tests generate real AIig/AIigd/AIcgd modules for both setter inheritance
policies, type-check the generated sources, and check client code against
those modules. --follow-imports=silent retains imported type information while
suppressing unrelated diagnostics in external framework/runtime dependencies.
Explicitly passed generated modules are checked in full. Invalid client
mutations MUST fail.

Mypy is an explicit develop_implementation dependency; absence is a test
failure, never a skip (and never a silent fallback to parsing annotations).
"""
from __future__ import annotations

import importlib
import os
import shutil
from pathlib import Path
import subprocess
import sys
import textwrap

import pytest

from explicit_sdo_fixture import configured_service


def _module(folder: Path, name: str, body: str) -> None:
    (folder / f'{name}.py').write_text(textwrap.dedent(body).lstrip(), encoding='utf-8')


def _run_mypy(tmp_path: Path, *sources: Path) -> subprocess.CompletedProcess[str]:
    env = os.environ.copy()
    # Local fixtures must be importable even when running against installed
    # product wheels rather than sibling source checkouts.
    # The source-generation test must analyze the actual collection API even
    # when the dependency is installed as a namespace wheel without PEP 561
    # metadata. Stage its real Python sources, not substitute type stubs.
    # Keep this outside the generated client package and out of product sources.
    typed_dependencies = tmp_path / 'typed_dependencies'
    for package_name in ('eu.algites.lib.common.list', 'eu.algites.lib.common.set'):
        package = importlib.import_module(package_name)
        target = typed_dependencies.joinpath(*package_name.split('.'))
        for source in package.__path__:
            shutil.copytree(source, target, dirs_exist_ok=True,
                            ignore=shutil.ignore_patterns('__pycache__', '*.pyc'))
    env['MYPYPATH'] = os.pathsep.join(filter(None, (
        str(tmp_path), str(typed_dependencies), env.get('MYPYPATH', ''))))
    env['PYTHONDONTWRITEBYTECODE'] = '1'
    return subprocess.run(
        [sys.executable, '-m', 'mypy', '--no-incremental', '--no-error-summary',
         '--namespace-packages', '--explicit-package-bases',
         '--follow-imports=silent', '--ignore-missing-imports',
         '--show-error-codes', *(str(source) for source in sources)],
        env=env, cwd=tmp_path, text=True, capture_output=True, check=False,
    )


@pytest.fixture(params=['INHERIT_AS_FIXED_PARAMETER', 'INHERIT_AS_GENERIC_PARAMETER'], ids=['fixed', 'generic'])
def generated_sdo(request, tmp_path: Path, monkeypatch):
    policy = request.param
    namespace = 'mypy_sdo_' + policy.lower() + '_' + tmp_path.name.replace('-', '_')
    package = tmp_path / namespace
    package.mkdir()
    (package / '__init__.py').touch()
    _module(package, 'aiig_item_1', '''
        from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
        from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
        class AIigItem_1(AIiDataObject):
            __data_object__ = AIcdDataObject()
    ''')
    _module(package, 'aiig_holder_1', f'''
        from __future__ import annotations
        from .aiig_item_1 import AIigItem_1
        from eu.algites.lib.common.list.aii_multi_mapped_list import AIiMultiMappedList
        from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
        from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
        from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
        from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy
        class AIigHolder_1(AIiDataObject):
            __data_object__ = AIcdDataObject(
                setter_inheritance_policy=AInFieldSetterInheritancePolicy.{policy})
            @AIaDataObjectField(dataFieldName='ItemsList')
            def getItemsList(self) -> AIiMultiMappedList[AIigItem_1]: raise NotImplementedError
            @AIaDataObjectField(dataFieldName='PlainItemsList')
            def getPlainItemsList(self) -> list[AIigItem_1]: raise NotImplementedError
            @AIaDataObjectField(dataFieldName='Item')
            def getItem(self) -> AIigItem_1: raise NotImplementedError
    ''')
    _module(package, 'aiig_child_1', '''
        from .aiig_holder_1 import AIigHolder_1
        from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
        class AIigChild_1(AIigHolder_1):
            __data_object__ = AIcdDataObject()
    ''')

    monkeypatch.syspath_prepend(str(tmp_path))
    classes = [getattr(importlib.import_module(f'{namespace}.{module}'), name)
               for module, name in [('aiig_item_1', 'AIigItem_1'),
                                    ('aiig_holder_1', 'AIigHolder_1'),
                                    ('aiig_child_1', 'AIigChild_1')]]
    fixture = configured_service()
    naming = fixture._naming(classes[0])
    generated = [fixture.service.generate(cls, naming=naming) for cls in classes]
    for result in generated:
        for output in (result.mutable_interface, result.implementation):
            path = tmp_path / output.relative_path
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(output.source, encoding='utf-8')
            compile(output.source, str(path), 'exec')

    mutable = generated[1].mutable_interface.source
    concrete = generated[1].implementation.source
    assert 'AIiMultiMappedList[' in mutable
    assert 'AIiMultiMappedList[AIigdItem_1]' in concrete
    assert 'AIiBoundedList[AIigdItem_1]' in concrete
    assert 'def setItem(' in mutable
    if policy == 'INHERIT_AS_GENERIC_PARAMETER':
        assert 'TItemsListItem = TypeVar(' in mutable
        assert 'AIiMultiMappedList[TItemsListItem]' in mutable
        assert 'TPlainItemsListItem = TypeVar(' in mutable
        assert 'AIiBoundedList[TPlainItemsListItem]' in mutable
        annotation = 'AIigdHolder_1[AIigdItem_1, AIigdItem_1, AIigdItem_1]'
    else:
        assert 'TypeVar(' not in mutable
        assert 'AIiMultiMappedList[AIigdItem_1]' in mutable
        assert 'AIiBoundedList[AIigdItem_1]' in mutable
        annotation = 'AIigdHolder_1'

    client_prefix = f'''
        from {namespace}.aiigd_holder_1 import AIigdHolder_1
        from {namespace}.aiigd_item_1 import AIigdItem_1
        from {namespace}.aicgd_holder_1 import AIcgdHolder_1
        from {namespace}.aicgd_item_1 import AIcgdItem_1
        from {namespace}.aicgd_child_1 import AIcgdChild_1
        holder = AIcgdHolder_1()
        child = AIcgdChild_1()
        item = AIcgdItem_1()
        def exercise(value: {annotation}, element: AIigdItem_1) -> None:
            value.getItemsList().append(element)
            value.getItemsList()[0] = element
            value.getPlainItemsList().append(element)
            value.getPlainItemsList()[0] = element
            value.setItem(element)
        exercise(holder, item)
        exercise(child, item)
        # These reveals guard against an accidentally missing import silently
        # turning the entire checked API into Any.
        reveal_type(holder.getItemsList())
        reveal_type(holder.getPlainItemsList())
    '''
    # Store actual emitted API and client sources. Mypy follows the generated
    # imports and checks the *types of calls*, not a manually recreated stub.
    return tmp_path, client_prefix


def test_mypy_checks_generated_modules_themselves(generated_sdo):
    """Detect invalid AIig -> AIigd overrides, not only invalid API calls."""
    tmp_path, _ = generated_sdo
    generated_package = next(tmp_path.glob('mypy_sdo_*'))
    source_files = sorted(generated_package.glob('*.py'))
    assert len(source_files) >= 9, source_files  # three read + six generated
    result = _run_mypy(tmp_path, *source_files)
    assert 'No module named mypy' not in result.stderr, (
        'Mypy is required: install Python develop_implementation dependencies.')
    assert result.returncode == 0, result.stdout + result.stderr


def test_mypy_accepts_generated_mutable_sdo_usage(generated_sdo):
    tmp_path, prefix = generated_sdo
    source = tmp_path / 'client_good.py'
    _module(tmp_path, source.stem, prefix)
    result = _run_mypy(tmp_path, source)
    assert 'No module named mypy' not in result.stderr, (
        'Mypy is required: install Python develop_implementation dependencies '
        '(pytest and mypy) before running SDO Python regressions.')
    assert result.returncode == 0, result.stdout + result.stderr
    assert 'AIiMultiMappedList[' in result.stdout and 'AIiBoundedList[' in result.stdout, (
        'Mypy must resolve the actual generated collection return types, not Any.\n'
        + result.stdout + result.stderr)


def test_mypy_rejects_wrong_element_types(generated_sdo):
    tmp_path, prefix = generated_sdo
    source = tmp_path / 'client_bad.py'
    _module(tmp_path, source.stem, prefix + '''
        # Each mutation below must be rejected by the checker.
        holder.getItemsList().append('wrong')
        holder.getItemsList()[0] = 'wrong'
        holder.getPlainItemsList().append('wrong')
        holder.getPlainItemsList()[0] = 'wrong'
        holder.setItem('wrong')
    ''')
    result = _run_mypy(tmp_path, source)
    assert 'No module named mypy' not in result.stderr, (
        'Mypy is required: install declared Python develop_implementation dependencies.')
    diagnostics = result.stdout + result.stderr
    assert result.returncode != 0, 'Mypy accepted a string as an SDO item!\n' + diagnostics
    # Check every incorrect operation independently: a checker that only
    # rejects the setter but treats the collection as Any must not pass.
    lines = source.read_text(encoding='utf-8').splitlines()
    wrong_lines = [index for index, line in enumerate(lines, 1)
                   if "'wrong'" in line]
    assert len(wrong_lines) == 5
    for line in wrong_lines:
        assert f'client_bad.py:{line}:' in diagnostics, diagnostics
