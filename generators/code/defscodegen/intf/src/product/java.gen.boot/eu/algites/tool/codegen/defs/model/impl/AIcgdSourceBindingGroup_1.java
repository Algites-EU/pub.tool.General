package eu.algites.tool.codegen.defs.model.impl;

/** Generated mutable implementation of AIigSourceBindingGroup_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "One source technology and all ordered bindings from that technology.", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBindingGroup", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/SourceBindingGroup", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "SourceBindingGroup")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigSourceBindingGroup_1.class})
public class AIcgdSourceBindingGroup_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdSourceBindingGroup_1, AIcgdSourceBindingGroup_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBindingGroup_1<eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBinding_1<?>> {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdSourceBindingGroup_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdSourceBindingGroup_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBinding_1<?>> getBindingList() { return (eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBinding_1<?>>) get_OrCreateCollectionField("BindingList", false); }
    @Override public eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBinding_1<?>> _getRaw_BindingList() { return (eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBinding_1<?>>) get_RawField("BindingList"); }
    @Override public boolean _isPresent_BindingList() { return isPresent_Field("BindingList"); }
    @Override public void _unset_BindingList() { unset_Field("BindingList"); }
    @Override public eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1 getInputKind() { return (eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1) get_EffectiveField("InputKind"); }
    @Override public void setInputKind(eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1 aInputKind) { set_RawField("InputKind", aInputKind); }
    @Override public eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1 _getRaw_InputKind() { return (eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1) get_RawField("InputKind"); }
    @Override public boolean _isPresent_InputKind() { return isPresent_Field("InputKind"); }
    @Override public void _unset_InputKind() { unset_Field("InputKind"); }
    /** Live, non-writable projection of AIigSourceBindingGroup_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdSourceBindingGroup_1> implements eu.algites.tool.codegen.defs.model.AIigSourceBindingGroup_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdSourceBindingGroup_1 aOwner) { super(aOwner); }
        /** Read BindingList without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.lib.common.list.AIiBoundedList<? extends eu.algites.tool.codegen.defs.model.AIigSourceBinding_1> getBindingList() { return (eu.algites.lib.common.list.AIiBoundedList<? extends eu.algites.tool.codegen.defs.model.AIigSourceBinding_1>) getReadOnlyCollectionField("BindingList", false); }
        /** Read InputKind without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1 getInputKind() { return (eu.algites.tool.codegen.defs.model.AIngSourceInputKind_1) getReadOnlyEffectiveField("InputKind"); }
    }
}
