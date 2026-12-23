package eu.algites.tool.codegen.common.naming.impl;

/** Generated mutable implementation of AIigDataObjectNamingConventions_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "DataObjectNamingConventions", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.jsondefs.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.common.naming.data-object-naming-conventions", schemaVersion = 1, schemaUrl = "https://defs.dev.algites.eu/api/jsondefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.jsondef.schema.json", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.yamldefs.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.common.naming.data-object-naming-conventions", schemaVersion = 1, schemaUrl = "https://defs.dev.algites.eu/api/yamldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.yamldef.schema.json", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/common/naming/data-object-naming-conventions_1.xsd", namespaceLocalName = "DataObjectNamingConventions")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.common.naming.AIigDataObjectNamingConventions_1.class})
public class AIcgdDataObjectNamingConventions_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdDataObjectNamingConventions_1, AIcgdDataObjectNamingConventions_1.ROP> implements eu.algites.tool.codegen.common.naming.impl.intf.AIigdDataObjectNamingConventions_1<eu.algites.lib.naming.convention.impl.intf.AIigdIdentifierConventions_1<?>, eu.algites.lib.naming.convention.impl.intf.AIigdNameCompositions_1<?>, eu.algites.lib.naming.convention.impl.intf.AIigdNameFragments_1<?>, eu.algites.lib.naming.convention.impl.intf.AIigdVersionConventions_1<?>, eu.algites.tool.codegen.common.naming.impl.intf.AIigdDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1<?>> {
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
    @Override public eu.algites.lib.naming.convention.impl.intf.AIigdIdentifierConventions_1<?> getIdentifierConventions() { return (eu.algites.lib.naming.convention.impl.intf.AIigdIdentifierConventions_1<?>) get_EffectiveField("IdentifierConventions"); }
    @Override public void setIdentifierConventions(eu.algites.lib.naming.convention.impl.intf.AIigdIdentifierConventions_1<?> aIdentifierConventions) { set_RawField("IdentifierConventions", aIdentifierConventions); }
    @Override public eu.algites.lib.naming.convention.impl.intf.AIigdIdentifierConventions_1<?> _getRaw_IdentifierConventions() { return (eu.algites.lib.naming.convention.impl.intf.AIigdIdentifierConventions_1<?>) get_RawField("IdentifierConventions"); }
    @Override public boolean _isPresent_IdentifierConventions() { return isPresent_Field("IdentifierConventions"); }
    @Override public void _unset_IdentifierConventions() { unset_Field("IdentifierConventions"); }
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
    @Override public java.lang.String getStandardConventionsFile() { return (java.lang.String) get_EffectiveField("StandardConventionsFile"); }
    @Override public void setStandardConventionsFile(java.lang.String aStandardConventionsFile) { set_RawField("StandardConventionsFile", aStandardConventionsFile); }
    @Override public java.lang.String _getRaw_StandardConventionsFile() { return (java.lang.String) get_RawField("StandardConventionsFile"); }
    @Override public boolean _isPresent_StandardConventionsFile() { return isPresent_Field("StandardConventionsFile"); }
    @Override public void _unset_StandardConventionsFile() { unset_Field("StandardConventionsFile"); }
    @Override public void _setEmpty_StandardConventionsFile() { set_EmptyField("StandardConventionsFile"); }
    @Override public boolean _isEmpty_StandardConventionsFile() { return isEmpty_Field("StandardConventionsFile"); }
    @Override public eu.algites.lib.naming.convention.impl.intf.AIigdVersionConventions_1<?> getVersionConventions() { return (eu.algites.lib.naming.convention.impl.intf.AIigdVersionConventions_1<?>) get_EffectiveField("VersionConventions"); }
    @Override public void setVersionConventions(eu.algites.lib.naming.convention.impl.intf.AIigdVersionConventions_1<?> aVersionConventions) { set_RawField("VersionConventions", aVersionConventions); }
    @Override public eu.algites.lib.naming.convention.impl.intf.AIigdVersionConventions_1<?> _getRaw_VersionConventions() { return (eu.algites.lib.naming.convention.impl.intf.AIigdVersionConventions_1<?>) get_RawField("VersionConventions"); }
    @Override public boolean _isPresent_VersionConventions() { return isPresent_Field("VersionConventions"); }
    @Override public void _unset_VersionConventions() { unset_Field("VersionConventions"); }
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
        /** Read IdentifierConventions without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.lib.naming.convention.AIigIdentifierConventions_1 getIdentifierConventions() { return (eu.algites.lib.naming.convention.AIigIdentifierConventions_1) getReadOnlyEffectiveField("IdentifierConventions"); }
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
        @Override @SuppressWarnings("unchecked") public java.lang.String getStandardConventionsFile() { return (java.lang.String) getReadOnlyEffectiveField("StandardConventionsFile"); }
        /** Read VersionConventions without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.lib.naming.convention.AIigVersionConventions_1 getVersionConventions() { return (eu.algites.lib.naming.convention.AIigVersionConventions_1) getReadOnlyEffectiveField("VersionConventions"); }
        /** Read GeneratedDataObjectMethodNameConventions without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.common.naming.AIigDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1 getGeneratedDataObjectMethodNameConventions() { return (eu.algites.tool.codegen.common.naming.AIigDataObjectNamingConventionsPropertyGeneratedDataObjectMethodNameConventions_1) getReadOnlyEffectiveField("GeneratedDataObjectMethodNameConventions"); }
    }
}
