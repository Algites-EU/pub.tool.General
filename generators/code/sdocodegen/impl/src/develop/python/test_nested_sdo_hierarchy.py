"""Generate and import three matching lexical SDO hierarchies."""
from importlib import import_module

from eu.algites.lib.common.techbase.aic_abstract_interface_meta import AIcAbstractInterfaceMeta
from eu.algites.lib.data.smartdataobject.impl.common.aic_smart_data_object_binding_registry import (
    AIcSmartDataObjectBindingRegistry,
)
from eu.algites.tool.codegen.sdo.impl.standard.aic_sdo_codegen_service import AIcSdoCodegenService
from explicit_sdo_fixture import AItcConfiguredSdoGenerator


def test_nested_sdo_conventions_and_runtime(tmp_path, monkeypatch):
    monkeypatch.syspath_prepend(str(tmp_path))
    source = tmp_path / 'nested_sdo_test' / 'aiig_company_1.py'
    source.parent.mkdir()
    source.write_text('''from __future__ import annotations
from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField

@AIcdDataObject()
class AIigCompany_1(AIiDataObject, abstract=True):
    @AIcdDataObject()
    class AIigPropertyAddress(AIiDataObject, abstract=True):
        @AIcdDataObject()
        class AIigPropertyStreetLocation(AIiDataObject, abstract=True):
            @AIaDataObjectField()
            def getStreet(self) -> str: ...

        @AIaDataObjectField()
        def getLocation(self) -> AIigCompany_1.AIigPropertyAddress.AIigPropertyStreetLocation: ...

    @AIaDataObjectField()
    def getAddress(self) -> AIigCompany_1.AIigPropertyAddress: ...
''', encoding='utf-8')
    read = import_module('nested_sdo_test.aiig_company_1').AIigCompany_1
    service = AIcSdoCodegenService(nested_naming_conventions=(
        'algites-python-gen-intf-nested-type-name_1',
        'algites-python-gen-data-intf-nested-type-name_1',
        'algites-python-gen-data-class-nested-type-name_1',
    ))
    result = service.generate(read, naming=AItcConfiguredSdoGenerator._naming(read),
                              mutable_subpackage='impl.intf', concrete_subpackage='impl')
    for generated in (result.mutable_interface, result.implementation):
        path = tmp_path / generated.relative_path
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(generated.source, encoding='utf-8')

    mutable = import_module(result.mutable_interface.module_name).AIigdCompany_1
    concrete = import_module(result.implementation.module_name).AIcgdCompany_1
    mutable_street = mutable.AIigdPropertyAddress.AIigdPropertyStreetLocation
    concrete_street = concrete.AIcgdPropertyAddress.AIcgdPropertyStreetLocation
    read_street = read.AIigPropertyAddress.AIigPropertyStreetLocation
    assert type(mutable_street) is AIcAbstractInterfaceMeta
    assert issubclass(mutable_street, read_street)
    assert issubclass(concrete_street, mutable_street)
    assert isinstance(concrete_street(), read_street)
    registry = AIcSmartDataObjectBindingRegistry.builder()
    for implementation in (concrete, concrete.AIcgdPropertyAddress, concrete_street):
        registry.register(implementation)
    assert len(registry.build().getBindings()) == 3


def test_nested_choice_sdo_hierarchy_and_roundtrip(tmp_path, monkeypatch):
    from eu.algites.lib.data.smartdataobject.impl.common.ais_smart_data_object_factory import AIsSmartDataObjectFactory
    from eu.algites.lib.data.smartdataobject.impl.common.ais_smart_data_object_data_tree import AIsSmartDataObjectDataTree
    from eu.algites.lib.data.smartdataobject.impl.common.ais_smart_data_object_choice import choice_contract

    monkeypatch.syspath_prepend(str(tmp_path))
    source = tmp_path / 'choice_sdo_test' / 'aiig_company_1.py'
    source.parent.mkdir()
    source.write_text('''from __future__ import annotations
from abc import abstractmethod
from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
from eu.algites.lib.data.dataobject.ain_field_presence_kind import AInFieldPresenceKind

@AIcdDataObject()
class AIigCompany_1(AIiDataObject, abstract=True):
    class AIigContact(AIiDataObject, abstract=True):
        __data_object_choice_variant_imports__ = (
            'choice_sdo_test.aiig_company_1:AIigCompany_1.AIigContactPerson',
            'choice_sdo_test.aiig_company_1:AIigCompany_1.AIigContactNumber')

    @AIcdDataObject()
    class AIigContactPerson(AIigContact, abstract=True):
        @AIaDataObjectField(order=0, presence=AInFieldPresenceKind.REQUIRED)
        @abstractmethod
        def getName(self) -> str: ...

    @AIcdDataObject()
    class AIigContactNumber(AIigContact, abstract=True):
        @AIaDataObjectField(order=0, presence=AInFieldPresenceKind.REQUIRED)
        @abstractmethod
        def getNumber(self) -> int: ...

    @AIaDataObjectField()
    @abstractmethod
    def getContact(self) -> AIigCompany_1.AIigContact: ...
''', encoding='utf-8')
    read = import_module('choice_sdo_test.aiig_company_1').AIigCompany_1
    service = AIcSdoCodegenService(nested_naming_conventions=(
        'algites-python-gen-intf-nested-type-name_1',
        'algites-python-gen-data-intf-nested-type-name_1',
        'algites-python-gen-data-class-nested-type-name_1',
    ))
    result = service.generate(read, naming=AItcConfiguredSdoGenerator._naming(read),
                              mutable_subpackage='impl.intf', concrete_subpackage='impl')
    for generated in (result.mutable_interface, result.implementation):
        path = tmp_path / generated.relative_path
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(generated.source, encoding='utf-8')
    mutable = import_module(result.mutable_interface.module_name).AIigdCompany_1
    concrete = import_module(result.implementation.module_name).AIcgdCompany_1
    assert not issubclass(mutable.AIigdContact, read.AIigContact)
    assert not issubclass(concrete.AIcgdContact, mutable.AIigdContact)
    assert 'getContact' not in mutable.__dict__
    person = concrete.AIcgdContactPerson
    number = concrete.AIcgdContactNumber
    assert issubclass(person, concrete.AIcgdContact)
    assert issubclass(person, mutable.AIigdContactPerson)
    assert issubclass(mutable.AIigdContactPerson, read.AIigContactPerson)
    assert issubclass(mutable.AIigdContactPerson, mutable.AIigdContact)
    registry = AIcSmartDataObjectBindingRegistry.builder()
    for implementation in (concrete, person, number):
        registry.register(implementation)
    registry = registry.build()
    company = concrete()
    contact = person()
    contact.setName('Ada')
    company.setContact(contact)
    assert company.getContact() is company._getRaw_Contact() is contact
    proxy = company.getReadOnlyProxy().getContact()
    assert choice_contract(proxy) is read.AIigContact
    assert proxy.getName() == 'Ada'
    data = AIsSmartDataObjectDataTree.toData(company, registry)
    assert data == {'Contact': {'Name': 'Ada'}}
    restored = AIsSmartDataObjectFactory.fromData(read, data, registry)
    assert type(restored.getContact()) is person
    clone = restored.deepClone()
    assert clone.getContact() is not restored.getContact()
    clone.getContact().setName('Bob')
    assert restored.getContact().getName() == 'Ada'
    alternate = AIsSmartDataObjectFactory.fromData(read, {'Contact': {'Number': 7}}, registry)
    assert type(alternate.getContact()) is number
    assert alternate.getContact().getNumber() == 7
    try:
        AIsSmartDataObjectFactory.fromData(read, {'Contact': {'Name': 'Ada', 'Number': 7}}, registry)
    except ValueError:
        pass
    else:
        raise AssertionError('Mixed CHOICE alternatives must be rejected')


def test_top_level_choice_sdo_hierarchy(tmp_path, monkeypatch):
    monkeypatch.syspath_prepend(str(tmp_path))
    package = tmp_path / 'standalone_choice_test'
    package.mkdir()
    (package / 'aiig_contact_1.py').write_text('''from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
class AIigContact_1(AIiDataObject, abstract=True):
    __data_object_choice_variant_imports__ = (
        'standalone_choice_test.aiig_contact_person_1:AIigContactPerson_1',)
''', encoding='utf-8')
    (package / 'aiig_contact_person_1.py').write_text('''from abc import abstractmethod
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
from .aiig_contact_1 import AIigContact_1
@AIcdDataObject()
class AIigContactPerson_1(AIigContact_1, abstract=True):
    @AIaDataObjectField()
    @abstractmethod
    def getName(self) -> str: ...
''', encoding='utf-8')
    service = AIcSdoCodegenService()
    for module, name in (('aiig_contact_1', 'AIigContact_1'),
                         ('aiig_contact_person_1', 'AIigContactPerson_1')):
        read = getattr(import_module('standalone_choice_test.' + module), name)
        result = service.generate(read, naming=AItcConfiguredSdoGenerator._naming(read),
                                  mutable_subpackage='impl.intf', concrete_subpackage='impl')
        for generated in (result.mutable_interface, result.implementation):
            path = tmp_path / generated.relative_path
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(generated.source, encoding='utf-8')
    read = import_module('standalone_choice_test.aiig_contact_1').AIigContact_1
    mutable = import_module('standalone_choice_test.impl.intf.aiigd_contact_1').AIigdContact_1
    concrete = import_module('standalone_choice_test.impl.aicgd_contact_1').AIcgdContact_1
    person = import_module('standalone_choice_test.impl.aicgd_contact_person_1').AIcgdContactPerson_1
    assert not issubclass(mutable, read)
    assert not issubclass(concrete, mutable)
    assert issubclass(person, concrete)
    assert issubclass(person, mutable)
    assert issubclass(person, read)
    value = person()
    value.setName('Ada')
    assert value.getName() == 'Ada'
