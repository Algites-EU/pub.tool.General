package eu.algites.tool.codegen.common.naming.impl;

/** Generated mutable implementation of AIigCommonCodegenNameConventionPropertyStructureNaming_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "CommonCodegenNameConventionPropertyStructureNaming", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "generators/code/common/src/product/jsondefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.jsondef.schema.json#/$defs/CommonCodegenNameConvention/properties/StructureNaming#synthetic:synthetic_property_type", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "generators/code/common/src/product/yamldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.yamldef.schema.json#/$defs/CommonCodegenNameConvention/properties/StructureNaming#synthetic:synthetic_property_type", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "", namespaceLocalName = "generators/code/common/src/product/xmldefs/eu/algites/tool/codegen/common/naming/codegen-common-naming-conventions_1.xsd/schema/CommonCodegenNameConvention/sequence/sequence/0#synthetic:synthetic_property_type")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.common.naming.AIigCommonCodegenNameConventionPropertyStructureNaming_1.class})
public class AIcgdCommonCodegenNameConventionPropertyStructureNaming_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdCommonCodegenNameConventionPropertyStructureNaming_1, AIcgdCommonCodegenNameConventionPropertyStructureNaming_1.ROP> implements eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenNameConventionPropertyStructureNaming_1<eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenStructureNamingRule_1> {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdCommonCodegenNameConventionPropertyStructureNaming_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdCommonCodegenNameConventionPropertyStructureNaming_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public eu.algites.lib.common.list.AIiMultiMappedList<eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenStructureNamingRule_1> getRuleList() { return (eu.algites.lib.common.list.AIiMultiMappedList<eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenStructureNamingRule_1>) get_OrCreateCollectionField("RuleList", true); }
    @Override public eu.algites.lib.common.list.AIiMultiMappedList<eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenStructureNamingRule_1> _getRaw_RuleList() { return (eu.algites.lib.common.list.AIiMultiMappedList<eu.algites.tool.codegen.common.naming.impl.intf.AIigdCommonCodegenStructureNamingRule_1>) get_RawField("RuleList"); }
    @Override public boolean _isPresent_RuleList() { return isPresent_Field("RuleList"); }
    @Override public void _unset_RuleList() { unset_Field("RuleList"); }
    /** Live, non-writable projection of AIigCommonCodegenNameConventionPropertyStructureNaming_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdCommonCodegenNameConventionPropertyStructureNaming_1> implements eu.algites.tool.codegen.common.naming.AIigCommonCodegenNameConventionPropertyStructureNaming_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdCommonCodegenNameConventionPropertyStructureNaming_1 aOwner) { super(aOwner); }
        /** Read RuleList without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.lib.common.list.AIiMultiMappedList<? extends eu.algites.tool.codegen.common.naming.AIigCommonCodegenStructureNamingRule_1> getRuleList() { return (eu.algites.lib.common.list.AIiMultiMappedList<? extends eu.algites.tool.codegen.common.naming.AIigCommonCodegenStructureNamingRule_1>) getReadOnlyCollectionField("RuleList", true); }
    }
}
