package eu.algites.tool.codegen.defs.model.impl;

/** Generated mutable implementation of AIigCollectionNode_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "Homogeneous collection", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/CollectionNode", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/CollectionNode", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "CollectionNode")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigCollectionNode_1.class})
public class AIcgdCollectionNode_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdCollectionNode_1, AIcgdCollectionNode_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdCollectionNode_1<eu.algites.tool.codegen.defs.model.impl.intf.AIigdKeyDefinition_1<?>, eu.algites.tool.codegen.defs.model.impl.intf.AIigdXmlWireName_1> {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdCollectionNode_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdCollectionNode_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public eu.algites.tool.codegen.defs.model.AIigStructure_1 getItem() { return (eu.algites.tool.codegen.defs.model.AIigStructure_1) get_EffectiveField("Item"); }
    @Override public void setItem(eu.algites.tool.codegen.defs.model.impl.intf.AIigdStructure_1 aItem) { set_RawField("Item", aItem); }
    @Override public eu.algites.tool.codegen.defs.model.impl.intf.AIigdStructure_1 _getRaw_Item() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdStructure_1) get_RawField("Item"); }
    @Override public boolean _isPresent_Item() { return isPresent_Field("Item"); }
    @Override public void _unset_Item() { unset_Field("Item"); }
    @Override public eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.impl.intf.AIigdKeyDefinition_1<?>> getKeyDefinitionsList() { return (eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.impl.intf.AIigdKeyDefinition_1<?>>) get_OrCreateCollectionField("KeyDefinitionsList", false); }
    @Override public eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.impl.intf.AIigdKeyDefinition_1<?>> _getRaw_KeyDefinitionsList() { return (eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.impl.intf.AIigdKeyDefinition_1<?>>) get_RawField("KeyDefinitionsList"); }
    @Override public boolean _isPresent_KeyDefinitionsList() { return isPresent_Field("KeyDefinitionsList"); }
    @Override public void _unset_KeyDefinitionsList() { unset_Field("KeyDefinitionsList"); }
    @Override public java.lang.Long getMaxItemCount() { return (java.lang.Long) get_EffectiveField("MaxItemCount"); }
    @Override public void setMaxItemCount(java.lang.Long aMaxItemCount) { set_RawField("MaxItemCount", aMaxItemCount); }
    @Override public java.lang.Long _getRaw_MaxItemCount() { return (java.lang.Long) get_RawField("MaxItemCount"); }
    @Override public boolean _isPresent_MaxItemCount() { return isPresent_Field("MaxItemCount"); }
    @Override public void _unset_MaxItemCount() { unset_Field("MaxItemCount"); }
    @Override public java.lang.Long getMinItemCount() { return (java.lang.Long) get_EffectiveField("MinItemCount"); }
    @Override public void setMinItemCount(java.lang.Long aMinItemCount) { set_RawField("MinItemCount", aMinItemCount); }
    @Override public java.lang.Long _getRaw_MinItemCount() { return (java.lang.Long) get_RawField("MinItemCount"); }
    @Override public boolean _isPresent_MinItemCount() { return isPresent_Field("MinItemCount"); }
    @Override public void _unset_MinItemCount() { unset_Field("MinItemCount"); }
    @Override public java.lang.String getName() { return (java.lang.String) get_EffectiveField("Name"); }
    @Override public void setName(java.lang.String aName) { set_RawField("Name", aName); }
    @Override public java.lang.String _getRaw_Name() { return (java.lang.String) get_RawField("Name"); }
    @Override public boolean _isPresent_Name() { return isPresent_Field("Name"); }
    @Override public void _unset_Name() { unset_Field("Name"); }
    @Override public void _setEmpty_Name() { set_EmptyField("Name"); }
    @Override public boolean _isEmpty_Name() { return isEmpty_Field("Name"); }
    @Override public java.lang.Boolean getUniqueItems() { return (java.lang.Boolean) get_EffectiveField("UniqueItems"); }
    @Override public void setUniqueItems(java.lang.Boolean aUniqueItems) { set_RawField("UniqueItems", aUniqueItems); }
    @Override public java.lang.Boolean _getRaw_UniqueItems() { return (java.lang.Boolean) get_RawField("UniqueItems"); }
    @Override public boolean _isPresent_UniqueItems() { return isPresent_Field("UniqueItems"); }
    @Override public void _unset_UniqueItems() { unset_Field("UniqueItems"); }
    @Override public eu.algites.tool.codegen.defs.model.impl.intf.AIigdXmlWireName_1 getXmlWire() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdXmlWireName_1) get_EffectiveField("XmlWire"); }
    @Override public void setXmlWire(eu.algites.tool.codegen.defs.model.impl.intf.AIigdXmlWireName_1 aXmlWire) { set_RawField("XmlWire", aXmlWire); }
    @Override public eu.algites.tool.codegen.defs.model.impl.intf.AIigdXmlWireName_1 _getRaw_XmlWire() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdXmlWireName_1) get_RawField("XmlWire"); }
    @Override public boolean _isPresent_XmlWire() { return isPresent_Field("XmlWire"); }
    @Override public void _unset_XmlWire() { unset_Field("XmlWire"); }
    /** Live, non-writable projection of AIigCollectionNode_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdCollectionNode_1> implements eu.algites.tool.codegen.defs.model.AIigCollectionNode_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdCollectionNode_1 aOwner) { super(aOwner); }
        /** Read Item without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigStructure_1 getItem() { return (eu.algites.tool.codegen.defs.model.AIigStructure_1) getReadOnlyEffectiveField("Item"); }
        /** Read KeyDefinitionsList without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.lib.common.list.AIiBoundedList<? extends eu.algites.tool.codegen.defs.model.AIigKeyDefinition_1> getKeyDefinitionsList() { return (eu.algites.lib.common.list.AIiBoundedList<? extends eu.algites.tool.codegen.defs.model.AIigKeyDefinition_1>) getReadOnlyCollectionField("KeyDefinitionsList", false); }
        /** Read MaxItemCount without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.Long getMaxItemCount() { return (java.lang.Long) getReadOnlyEffectiveField("MaxItemCount"); }
        /** Read MinItemCount without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.Long getMinItemCount() { return (java.lang.Long) getReadOnlyEffectiveField("MinItemCount"); }
        /** Read Name without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.String getName() { return (java.lang.String) getReadOnlyEffectiveField("Name"); }
        /** Read UniqueItems without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.Boolean getUniqueItems() { return (java.lang.Boolean) getReadOnlyEffectiveField("UniqueItems"); }
        /** Read XmlWire without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigXmlWireName_1 getXmlWire() { return (eu.algites.tool.codegen.defs.model.AIigXmlWireName_1) getReadOnlyEffectiveField("XmlWire"); }
    }
}
