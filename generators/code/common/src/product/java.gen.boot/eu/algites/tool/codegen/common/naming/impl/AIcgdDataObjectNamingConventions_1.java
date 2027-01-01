package eu.algites.tool.codegen.common.naming.impl;

/** Generated mutable implementation of AIigDataObjectNamingConventions_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "DataObjectNamingConventions", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.common.naming.data-object-naming-conventions", schemaVersion = 1, schemaUrl = "https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.jsondef.schema.json", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.common.naming.data-object-naming-conventions", schemaVersion = 1, schemaUrl = "https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.yamldef.schema.json", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd", namespaceLocalName = "DataObjectNamingConventions")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.common.naming.AIigDataObjectNamingConventions_1.class})
public class AIcgdDataObjectNamingConventions_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdDataObjectNamingConventions_1, AIcgdDataObjectNamingConventions_1.ROP> implements eu.algites.tool.codegen.common.naming.impl.intf.AIigdDataObjectNamingConventions_1<eu.algites.lib.naming.convention.impl.intf.AIigdVariableConventions_1<?>, eu.algites.lib.naming.convention.impl.intf.AIigdNameCompositions_1<?>, eu.algites.lib.naming.convention.impl.intf.AIigdNameFragments_1<?>, eu.algites.tool.codegen.common.naming.impl.intf.AIigdDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1<?>> {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdDataObjectNamingConventions_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdDataObjectNamingConventions_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public eu.algites.lib.naming.convention.impl.intf.AIigdVariableConventions_1<?> getVariableConventions() { return (eu.algites.lib.naming.convention.impl.intf.AIigdVariableConventions_1<?>) get_EffectiveField("VariableConventions"); }
    @Override public void setVariableConventions(eu.algites.lib.naming.convention.impl.intf.AIigdVariableConventions_1<?> aVariableConventions) { set_RawField("VariableConventions", aVariableConventions); }
    @Override public eu.algites.lib.naming.convention.impl.intf.AIigdVariableConventions_1<?> _getRaw_VariableConventions() { return (eu.algites.lib.naming.convention.impl.intf.AIigdVariableConventions_1<?>) get_RawField("VariableConventions"); }
    @Override public boolean _isPresent_VariableConventions() { return isPresent_Field("VariableConventions"); }
    @Override public void _unset_VariableConventions() { unset_Field("VariableConventions"); }
    @Override public eu.algites.lib.naming.convention.impl.intf.AIigdNameCompositions_1<?> getNameCompositions() { return (eu.algites.lib.naming.convention.impl.intf.AIigdNameCompositions_1<?>) get_EffectiveField("NameCompositions"); }
    @Override public void setNameCompositions(eu.algites.lib.naming.convention.impl.intf.AIigdNameCompositions_1<?> aNameCompositions) { set_RawField("NameCompositions", aNameCompositions); }
    @Override public eu.algites.lib.naming.convention.impl.intf.AIigdNameCompositions_1<?> _getRaw_NameCompositions() { return (eu.algites.lib.naming.convention.impl.intf.AIigdNameCompositions_1<?>) get_RawField("NameCompositions"); }
    @Override public boolean _isPresent_NameCompositions() { return isPresent_Field("NameCompositions"); }
    @Override public void _unset_NameCompositions() { unset_Field("NameCompositions"); }
    @Override public eu.algites.lib.naming.convention.impl.intf.AIigdNameFragments_1<?> getNameFragments() { return (eu.algites.lib.naming.convention.impl.intf.AIigdNameFragments_1<?>) get_EffectiveField("NameFragments"); }
    @Override public void setNameFragments(eu.algites.lib.naming.convention.impl.intf.AIigdNameFragments_1<?> aNameFragments) { set_RawField("NameFragments", aNameFragments); }
    @Override public eu.algites.lib.naming.convention.impl.intf.AIigdNameFragments_1<?> _getRaw_NameFragments() { return (eu.algites.lib.naming.convention.impl.intf.AIigdNameFragments_1<?>) get_RawField("NameFragments"); }
    @Override public boolean _isPresent_NameFragments() { return isPresent_Field("NameFragments"); }
    @Override public void _unset_NameFragments() { unset_Field("NameFragments"); }
    @Override public java.net.URI getStandardConventionsFile() { return (java.net.URI) get_EffectiveField("StandardConventionsFile"); }
    @Override public void setStandardConventionsFile(java.net.URI aStandardConventionsFile) { set_RawField("StandardConventionsFile", aStandardConventionsFile); }
    @Override public java.net.URI _getRaw_StandardConventionsFile() { return (java.net.URI) get_RawField("StandardConventionsFile"); }
    @Override public boolean _isPresent_StandardConventionsFile() { return isPresent_Field("StandardConventionsFile"); }
    @Override public void _unset_StandardConventionsFile() { unset_Field("StandardConventionsFile"); }
    @Override public void _setEmpty_StandardConventionsFile() { set_EmptyField("StandardConventionsFile"); }
    @Override public boolean _isEmpty_StandardConventionsFile() { return isEmpty_Field("StandardConventionsFile"); }
    @Override public eu.algites.tool.codegen.common.naming.impl.intf.AIigdDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1<?> getGeneratedDataObjectMethodNameConventions() { return (eu.algites.tool.codegen.common.naming.impl.intf.AIigdDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1<?>) get_EffectiveField("GeneratedDataObjectMethodNameConventions"); }
    @Override public void setGeneratedDataObjectMethodNameConventions(eu.algites.tool.codegen.common.naming.impl.intf.AIigdDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1<?> aGeneratedDataObjectMethodNameConventions) { set_RawField("GeneratedDataObjectMethodNameConventions", aGeneratedDataObjectMethodNameConventions); }
    @Override public eu.algites.tool.codegen.common.naming.impl.intf.AIigdDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1<?> _getRaw_GeneratedDataObjectMethodNameConventions() { return (eu.algites.tool.codegen.common.naming.impl.intf.AIigdDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1<?>) get_RawField("GeneratedDataObjectMethodNameConventions"); }
    @Override public boolean _isPresent_GeneratedDataObjectMethodNameConventions() { return isPresent_Field("GeneratedDataObjectMethodNameConventions"); }
    @Override public void _unset_GeneratedDataObjectMethodNameConventions() { unset_Field("GeneratedDataObjectMethodNameConventions"); }
    /** Live, non-writable projection of AIigDataObjectNamingConventions_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdDataObjectNamingConventions_1> implements eu.algites.tool.codegen.common.naming.AIigDataObjectNamingConventions_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdDataObjectNamingConventions_1 aOwner) { super(aOwner); }
        /** Read VariableConventions without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.lib.naming.convention.AIigVariableConventions_1 getVariableConventions() { return (eu.algites.lib.naming.convention.AIigVariableConventions_1) getReadOnlyEffectiveField("VariableConventions"); }
        /** Read NameCompositions without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.lib.naming.convention.AIigNameCompositions_1 getNameCompositions() { return (eu.algites.lib.naming.convention.AIigNameCompositions_1) getReadOnlyEffectiveField("NameCompositions"); }
        /** Read NameFragments without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.lib.naming.convention.AIigNameFragments_1 getNameFragments() { return (eu.algites.lib.naming.convention.AIigNameFragments_1) getReadOnlyEffectiveField("NameFragments"); }
        /** Read StandardConventionsFile without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public java.net.URI getStandardConventionsFile() { return (java.net.URI) getReadOnlyEffectiveField("StandardConventionsFile"); }
        /** Read GeneratedDataObjectMethodNameConventions without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.common.naming.AIigDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1 getGeneratedDataObjectMethodNameConventions() { return (eu.algites.tool.codegen.common.naming.AIigDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1) getReadOnlyEffectiveField("GeneratedDataObjectMethodNameConventions"); }
    }
}
