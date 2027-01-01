from eu.algites.lib.data.dataobject.aii_data_object import AIiDataObject
from eu.algites.lib.data.dataobject.aicd_data_object import AIcdDataObject
from eu.algites.lib.data.dataobject.aia_data_object_field import AIaDataObjectField
from eu.algites.lib.data.dataobject.ain_field_setter_inheritance_policy import AInFieldSetterInheritancePolicy as Policy


@AIcdDataObject()
class AIigPolicyItem_1(AIiDataObject, abstract=True):
    __slots__ = ()

    @AIaDataObjectField()
    def getName(self) -> str: ...


@AIcdDataObject(setter_inheritance_policy=Policy.INHERIT_AS_FIXED_PARAMETER)
class AIigPolicyFixed_1(AIiDataObject, abstract=True):
    __slots__ = ()

    @AIaDataObjectField()
    def getItem(self) -> AIigPolicyItem_1: ...


@AIcdDataObject()
class AIigPolicyIntermediate_1(AIigPolicyFixed_1, abstract=True):
    __slots__ = ()

    @AIaDataObjectField()
    def getItem(self) -> AIigPolicyItem_1: ...


@AIcdDataObject(setter_inheritance_policy=Policy.INHERIT_AS_GENERIC_PARAMETER)
class AIigPolicyGeneric_1(AIiDataObject, abstract=True):
    __slots__ = ()

    @AIaDataObjectField(setter_inheritance_policy=Policy.INHERIT_AS_GENERIC_PARAMETER)
    def getItem(self) -> AIigPolicyItem_1: ...

    @AIaDataObjectField()
    def getOther(self) -> AIigPolicyItem_1: ...


@AIcdDataObject()
class AIigPolicyJoined_1(AIigPolicyIntermediate_1, AIigPolicyGeneric_1, abstract=True):
    __slots__ = ()


@AIcdDataObject()
class AIigPolicyJoinedReverse_1(AIigPolicyGeneric_1, AIigPolicyIntermediate_1, abstract=True):
    __slots__ = ()


@AIcdDataObject()
class AIigPolicyGrandchild_1(AIigPolicyJoined_1, abstract=True):
    __slots__ = ()

    @AIaDataObjectField()
    def getItem(self) -> AIigPolicyItem_1: ...

