package eu.algites.tool.codegen.defs.model.impl;

/** Generated mutable implementation of AIigMap_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "Ordinary or integrated property map", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Map", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Map", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "Map")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigMap_1.class})
public class AIcgdMap_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdMap_1, AIcgdMap_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdMap_1<eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBindings_1<?>> {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdMap_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdMap_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public eu.algites.tool.codegen.defs.model.AIigStructure_1 getKeyType() { return (eu.algites.tool.codegen.defs.model.AIigStructure_1) get_EffectiveField("KeyType"); }
    @Override public void setKeyType(eu.algites.tool.codegen.defs.model.impl.intf.AIigdStructure_1 aKeyType) { set_RawField("KeyType", aKeyType); }
    @Override public eu.algites.tool.codegen.defs.model.impl.intf.AIigdStructure_1 _getRaw_KeyType() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdStructure_1) get_RawField("KeyType"); }
    @Override public boolean _isPresent_KeyType() { return isPresent_Field("KeyType"); }
    @Override public void _unset_KeyType() { unset_Field("KeyType"); }
    @Override public eu.algites.tool.codegen.defs.model.AIngMapKind_1 getMapKind() { return (eu.algites.tool.codegen.defs.model.AIngMapKind_1) get_EffectiveField("MapKind"); }
    @Override public void setMapKind(eu.algites.tool.codegen.defs.model.AIngMapKind_1 aMapKind) { set_RawField("MapKind", aMapKind); }
    @Override public eu.algites.tool.codegen.defs.model.AIngMapKind_1 _getRaw_MapKind() { return (eu.algites.tool.codegen.defs.model.AIngMapKind_1) get_RawField("MapKind"); }
    @Override public boolean _isPresent_MapKind() { return isPresent_Field("MapKind"); }
    @Override public void _unset_MapKind() { unset_Field("MapKind"); }
    @Override public java.lang.String getName() { return (java.lang.String) get_EffectiveField("Name"); }
    @Override public void setName(java.lang.String aName) { set_RawField("Name", aName); }
    @Override public java.lang.String _getRaw_Name() { return (java.lang.String) get_RawField("Name"); }
    @Override public boolean _isPresent_Name() { return isPresent_Field("Name"); }
    @Override public void _unset_Name() { unset_Field("Name"); }
    @Override public void _setEmpty_Name() { set_EmptyField("Name"); }
    @Override public boolean _isEmpty_Name() { return isEmpty_Field("Name"); }
    @Override public eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBindings_1<?> getSourceBindings() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBindings_1<?>) get_EffectiveField("SourceBindings"); }
    @Override public void setSourceBindings(eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBindings_1<?> aSourceBindings) { set_RawField("SourceBindings", aSourceBindings); }
    @Override public eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBindings_1<?> _getRaw_SourceBindings() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBindings_1<?>) get_RawField("SourceBindings"); }
    @Override public boolean _isPresent_SourceBindings() { return isPresent_Field("SourceBindings"); }
    @Override public void _unset_SourceBindings() { unset_Field("SourceBindings"); }
    @Override public eu.algites.tool.codegen.defs.model.AIigStructure_1 getValueType() { return (eu.algites.tool.codegen.defs.model.AIigStructure_1) get_EffectiveField("ValueType"); }
    @Override public void setValueType(eu.algites.tool.codegen.defs.model.impl.intf.AIigdStructure_1 aValueType) { set_RawField("ValueType", aValueType); }
    @Override public eu.algites.tool.codegen.defs.model.impl.intf.AIigdStructure_1 _getRaw_ValueType() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdStructure_1) get_RawField("ValueType"); }
    @Override public boolean _isPresent_ValueType() { return isPresent_Field("ValueType"); }
    @Override public void _unset_ValueType() { unset_Field("ValueType"); }
    /** Live, non-writable projection of AIigMap_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdMap_1> implements eu.algites.tool.codegen.defs.model.AIigMap_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdMap_1 aOwner) { super(aOwner); }
        /** Read KeyType without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigStructure_1 getKeyType() { return (eu.algites.tool.codegen.defs.model.AIigStructure_1) getReadOnlyEffectiveField("KeyType"); }
        /** Read MapKind without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIngMapKind_1 getMapKind() { return (eu.algites.tool.codegen.defs.model.AIngMapKind_1) getReadOnlyEffectiveField("MapKind"); }
        /** Read Name without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.String getName() { return (java.lang.String) getReadOnlyEffectiveField("Name"); }
        /** Read SourceBindings without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigSourceBindings_1 getSourceBindings() { return (eu.algites.tool.codegen.defs.model.AIigSourceBindings_1) getReadOnlyEffectiveField("SourceBindings"); }
        /** Read ValueType without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigStructure_1 getValueType() { return (eu.algites.tool.codegen.defs.model.AIigStructure_1) getReadOnlyEffectiveField("ValueType"); }
    }
}
