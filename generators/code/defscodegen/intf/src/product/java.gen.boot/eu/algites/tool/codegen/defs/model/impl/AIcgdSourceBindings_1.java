package eu.algites.tool.codegen.defs.model.impl;

/** Generated mutable implementation of AIigSourceBindings_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "Ordered source binding groups by technology. Corresponds to JSON/YAML SourceBindings sequence.", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBindings", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBindings", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "SourceBindings")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigSourceBindings_1.class})
public class AIcgdSourceBindings_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdSourceBindings_1, AIcgdSourceBindings_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBindings_1<eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBindingGroup_1<?>> {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdSourceBindings_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdSourceBindings_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBindingGroup_1<?>> getSourceBindingGroupList() { return (eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBindingGroup_1<?>>) get_OrCreateCollectionField("SourceBindingGroupList", false); }
    @Override public eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBindingGroup_1<?>> _getRaw_SourceBindingGroupList() { return (eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBindingGroup_1<?>>) get_RawField("SourceBindingGroupList"); }
    @Override public boolean _isPresent_SourceBindingGroupList() { return isPresent_Field("SourceBindingGroupList"); }
    @Override public void _unset_SourceBindingGroupList() { unset_Field("SourceBindingGroupList"); }
    /** Live, non-writable projection of AIigSourceBindings_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdSourceBindings_1> implements eu.algites.tool.codegen.defs.model.AIigSourceBindings_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdSourceBindings_1 aOwner) { super(aOwner); }
        /** Read SourceBindingGroupList without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.lib.common.list.AIiBoundedList<? extends eu.algites.tool.codegen.defs.model.AIigSourceBindingGroup_1> getSourceBindingGroupList() { return (eu.algites.lib.common.list.AIiBoundedList<? extends eu.algites.tool.codegen.defs.model.AIigSourceBindingGroup_1>) getReadOnlyCollectionField("SourceBindingGroupList", false); }
    }
}
