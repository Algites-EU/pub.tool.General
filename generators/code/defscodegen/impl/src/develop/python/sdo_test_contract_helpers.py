"""Concrete field accessors for generated read-only SDO test contracts."""


def raw_getter(contract_getter, field, *, collection=False):
    def getter(self):
        if collection:
            return self.get_OrCreateCollectionField(field, False)
        return self.get_RawField(field)

    getter.__name__ = contract_getter.__name__
    getter.__annotations__ = dict(contract_getter.__annotations__)
    return getter


def raw_setter(field, field_type):
    def setter(self, value):
        self.set_RawField(field, value)

    setter.__annotations__ = {'value': field_type, 'return': type(None)}
    return setter
