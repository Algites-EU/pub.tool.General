package eu.algites.tool.codegen.defs.model.impl;

/** Generated mutable implementation of AIigType_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "Declared or synthetic named type", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Type", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Type", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "Type")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigType_1.class})
public class AIcgdType_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdType_1, AIcgdType_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdType_1<eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeIdentity_1<?, ?>, eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBindings_1<?>> {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdType_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdType_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public eu.algites.tool.codegen.defs.model.AIigTypeContent_1 getContent() { return (eu.algites.tool.codegen.defs.model.AIigTypeContent_1) get_EffectiveField("Content"); }
    @Override public void setContent(eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeContent_1 aContent) { set_RawField("Content", aContent); }
    @Override public eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeContent_1 _getRaw_Content() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeContent_1) get_RawField("Content"); }
    @Override public boolean _isPresent_Content() { return isPresent_Field("Content"); }
    @Override public void _unset_Content() { unset_Field("Content"); }
    @Override public java.lang.String getDescription() { return (java.lang.String) get_EffectiveField("Description"); }
    @Override public void setDescription(java.lang.String aDescription) { set_RawField("Description", aDescription); }
    @Override public java.lang.String _getRaw_Description() { return (java.lang.String) get_RawField("Description"); }
    @Override public boolean _isPresent_Description() { return isPresent_Field("Description"); }
    @Override public void _unset_Description() { unset_Field("Description"); }
    @Override public void _setEmpty_Description() { set_EmptyField("Description"); }
    @Override public boolean _isEmpty_Description() { return isEmpty_Field("Description"); }
    @Override public eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeIdentity_1<?, ?> getIdentity() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeIdentity_1<?, ?>) get_EffectiveField("Identity"); }
    @Override public void setIdentity(eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeIdentity_1<?, ?> aIdentity) { set_RawField("Identity", aIdentity); }
    @Override public eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeIdentity_1<?, ?> _getRaw_Identity() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdTypeIdentity_1<?, ?>) get_RawField("Identity"); }
    @Override public boolean _isPresent_Identity() { return isPresent_Field("Identity"); }
    @Override public void _unset_Identity() { unset_Field("Identity"); }
    @Override public java.lang.Boolean getInheritNongeneratedBusinessParentInterface() { return (java.lang.Boolean) get_EffectiveField("InheritNongeneratedBusinessParentInterface"); }
    @Override public void setInheritNongeneratedBusinessParentInterface(java.lang.Boolean aInheritNongeneratedBusinessParentInterface) { set_RawField("InheritNongeneratedBusinessParentInterface", aInheritNongeneratedBusinessParentInterface); }
    @Override public java.lang.Boolean _getRaw_InheritNongeneratedBusinessParentInterface() { return (java.lang.Boolean) get_RawField("InheritNongeneratedBusinessParentInterface"); }
    @Override public boolean _isPresent_InheritNongeneratedBusinessParentInterface() { return isPresent_Field("InheritNongeneratedBusinessParentInterface"); }
    @Override public void _unset_InheritNongeneratedBusinessParentInterface() { unset_Field("InheritNongeneratedBusinessParentInterface"); }
    @Override public eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.AIigTypeReference_1> getInheritedFromTypesList() { return (eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.AIigTypeReference_1>) get_OrCreateCollectionField("InheritedFromTypesList", false); }
    @Override public eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.AIigTypeReference_1> _getRaw_InheritedFromTypesList() { return (eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.AIigTypeReference_1>) get_RawField("InheritedFromTypesList"); }
    @Override public boolean _isPresent_InheritedFromTypesList() { return isPresent_Field("InheritedFromTypesList"); }
    @Override public void _unset_InheritedFromTypesList() { unset_Field("InheritedFromTypesList"); }
    @Override public eu.algites.tool.codegen.defs.model.AIngDefinitionOrigin_1 getOrigin() { return (eu.algites.tool.codegen.defs.model.AIngDefinitionOrigin_1) get_EffectiveField("Origin"); }
    @Override public void setOrigin(eu.algites.tool.codegen.defs.model.AIngDefinitionOrigin_1 aOrigin) { set_RawField("Origin", aOrigin); }
    @Override public eu.algites.tool.codegen.defs.model.AIngDefinitionOrigin_1 _getRaw_Origin() { return (eu.algites.tool.codegen.defs.model.AIngDefinitionOrigin_1) get_RawField("Origin"); }
    @Override public boolean _isPresent_Origin() { return isPresent_Field("Origin"); }
    @Override public void _unset_Origin() { unset_Field("Origin"); }
    @Override public eu.algites.tool.codegen.defs.model.AIngResolutionState_1 getResolutionState() { return (eu.algites.tool.codegen.defs.model.AIngResolutionState_1) get_EffectiveField("ResolutionState"); }
    @Override public void setResolutionState(eu.algites.tool.codegen.defs.model.AIngResolutionState_1 aResolutionState) { set_RawField("ResolutionState", aResolutionState); }
    @Override public eu.algites.tool.codegen.defs.model.AIngResolutionState_1 _getRaw_ResolutionState() { return (eu.algites.tool.codegen.defs.model.AIngResolutionState_1) get_RawField("ResolutionState"); }
    @Override public boolean _isPresent_ResolutionState() { return isPresent_Field("ResolutionState"); }
    @Override public void _unset_ResolutionState() { unset_Field("ResolutionState"); }
    @Override public eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBindings_1<?> getSourceBindings() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBindings_1<?>) get_EffectiveField("SourceBindings"); }
    @Override public void setSourceBindings(eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBindings_1<?> aSourceBindings) { set_RawField("SourceBindings", aSourceBindings); }
    @Override public eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBindings_1<?> _getRaw_SourceBindings() { return (eu.algites.tool.codegen.defs.model.impl.intf.AIigdSourceBindings_1<?>) get_RawField("SourceBindings"); }
    @Override public boolean _isPresent_SourceBindings() { return isPresent_Field("SourceBindings"); }
    @Override public void _unset_SourceBindings() { unset_Field("SourceBindings"); }
    /** Live, non-writable projection of AIigType_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdType_1> implements eu.algites.tool.codegen.defs.model.AIigType_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdType_1 aOwner) { super(aOwner); }
        /** Read Content without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigTypeContent_1 getContent() { return (eu.algites.tool.codegen.defs.model.AIigTypeContent_1) getReadOnlyEffectiveField("Content"); }
        /** Read Description without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.String getDescription() { return (java.lang.String) getReadOnlyEffectiveField("Description"); }
        /** Read Identity without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigTypeIdentity_1 getIdentity() { return (eu.algites.tool.codegen.defs.model.AIigTypeIdentity_1) getReadOnlyEffectiveField("Identity"); }
        /** Read InheritNongeneratedBusinessParentInterface without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.lang.Boolean getInheritNongeneratedBusinessParentInterface() { return (java.lang.Boolean) getReadOnlyEffectiveField("InheritNongeneratedBusinessParentInterface"); }
        /** Read InheritedFromTypesList without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.lib.common.list.AIiBoundedList<? extends eu.algites.tool.codegen.defs.model.AIigTypeReference_1> getInheritedFromTypesList() { return (eu.algites.lib.common.list.AIiBoundedList<? extends eu.algites.tool.codegen.defs.model.AIigTypeReference_1>) getReadOnlyCollectionField("InheritedFromTypesList", false); }
        /** Read Origin without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIngDefinitionOrigin_1 getOrigin() { return (eu.algites.tool.codegen.defs.model.AIngDefinitionOrigin_1) getReadOnlyEffectiveField("Origin"); }
        /** Read ResolutionState without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIngResolutionState_1 getResolutionState() { return (eu.algites.tool.codegen.defs.model.AIngResolutionState_1) getReadOnlyEffectiveField("ResolutionState"); }
        /** Read SourceBindings without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIigSourceBindings_1 getSourceBindings() { return (eu.algites.tool.codegen.defs.model.AIigSourceBindings_1) getReadOnlyEffectiveField("SourceBindings"); }
    }
}
