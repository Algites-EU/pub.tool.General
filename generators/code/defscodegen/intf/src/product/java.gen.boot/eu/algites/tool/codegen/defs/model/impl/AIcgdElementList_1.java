package eu.algites.tool.codegen.defs.model.impl;

/** Generated mutable implementation of AIigElementList_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "Ordered composition of structural children", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/ElementList", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/ElementList", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "ElementList")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigElementList_1.class})
public class AIcgdElementList_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdElementList_1, AIcgdElementList_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdElementList_1<eu.algites.tool.codegen.defs.model.AIigElementListChild_1> {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdElementList_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdElementList_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.AIigElementListChild_1> getChildrenList() { return (eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.AIigElementListChild_1>) get_OrCreateCollectionField("ChildrenList", false); }
    @Override public eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.AIigElementListChild_1> _getRaw_ChildrenList() { return (eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.AIigElementListChild_1>) get_RawField("ChildrenList"); }
    @Override public boolean _isPresent_ChildrenList() { return isPresent_Field("ChildrenList"); }
    @Override public void _unset_ChildrenList() { unset_Field("ChildrenList"); }
    @Override public eu.algites.tool.codegen.defs.model.AIngComposition_1 getComposition() { return (eu.algites.tool.codegen.defs.model.AIngComposition_1) get_EffectiveField("Composition"); }
    @Override public void setComposition(eu.algites.tool.codegen.defs.model.AIngComposition_1 aComposition) { set_RawField("Composition", aComposition); }
    @Override public eu.algites.tool.codegen.defs.model.AIngComposition_1 _getRaw_Composition() { return (eu.algites.tool.codegen.defs.model.AIngComposition_1) get_RawField("Composition"); }
    @Override public boolean _isPresent_Composition() { return isPresent_Field("Composition"); }
    @Override public void _unset_Composition() { unset_Field("Composition"); }
    @Override public java.lang.Long getMaxItemCount() { return (java.lang.Long) get_EffectiveField("MaxItemCount"); }
    @Override public void setMaxItemCount(java.lang.Long aMaxItemCount) { set_RawField("MaxItemCount", aMaxItemCount); }
    @Override public java.lang.Long _getRaw_MaxItemCount() { return (java.lang.Long) get_RawField("MaxItemCount"); }
    @Override public boolean _isPresent_MaxItemCount() { return isPresent_Field("MaxItemCount"); }
    @Override public void _unset_MaxItemCount() { unset_Field("MaxItemCount"); }
    @Override public java.lang.Long getMaxProperties() { return (java.lang.Long) get_EffectiveField("MaxProperties"); }
    @Override public void setMaxProperties(java.lang.Long aMaxProperties) { set_RawField("MaxProperties", aMaxProperties); }
    @Override public java.lang.Long _getRaw_MaxProperties() { return (java.lang.Long) get_RawField("MaxProperties"); }
    @Override public boolean _isPresent_MaxProperties() { return isPresent_Field("MaxProperties"); }
    @Override public void _unset_MaxProperties() { unset_Field("MaxProperties"); }
    @Override public java.lang.Long getMinItemCount() { return (java.lang.Long) get_EffectiveField("MinItemCount"); }
    @Override public void setMinItemCount(java.lang.Long aMinItemCount) { set_RawField("MinItemCount", aMinItemCount); }
    @Override public java.lang.Long _getRaw_MinItemCount() { return (java.lang.Long) get_RawField("MinItemCount"); }
    @Override public boolean _isPresent_MinItemCount() { return isPresent_Field("MinItemCount"); }
    @Override public void _unset_MinItemCount() { unset_Field("MinItemCount"); }
    @Override public java.lang.Long getMinProperties() { return (java.lang.Long) get_EffectiveField("MinProperties"); }
    @Override public void setMinProperties(java.lang.Long aMinProperties) { set_RawField("MinProperties", aMinProperties); }
    @Override public java.lang.Long _getRaw_MinProperties() { return (java.lang.Long) get_RawField("MinProperties"); }
    @Override public boolean _isPresent_MinProperties() { return isPresent_Field("MinProperties"); }
    @Override public void _unset_MinProperties() { unset_Field("MinProperties"); }
    /** Live, non-writable projection of AIigElementList_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdElementList_1> implements eu.algites.tool.codegen.defs.model.AIigElementList_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdElementList_1 aOwner) { super(aOwner); }
        /** Read ChildrenList without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.lib.common.list.AIiBoundedList<? extends eu.algites.tool.codegen.defs.model.AIigElementListChild_1> getChildrenList() { return (eu.algites.lib.common.list.AIiBoundedList<? extends eu.algites.tool.codegen.defs.model.AIigElementListChild_1>) getReadOnlyCollectionField("ChildrenList", false); }
        /** Read Composition without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIngComposition_1 getComposition() { return (eu.algites.tool.codegen.defs.model.AIngComposition_1) getReadOnlyEffectiveField("Composition"); }
        /** Read MaxItemCount without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.Long getMaxItemCount() { return (java.lang.Long) getReadOnlyEffectiveField("MaxItemCount"); }
        /** Read MaxProperties without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.Long getMaxProperties() { return (java.lang.Long) getReadOnlyEffectiveField("MaxProperties"); }
        /** Read MinItemCount without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.Long getMinItemCount() { return (java.lang.Long) getReadOnlyEffectiveField("MinItemCount"); }
        /** Read MinProperties without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.Long getMinProperties() { return (java.lang.Long) getReadOnlyEffectiveField("MinProperties"); }
    }
}
