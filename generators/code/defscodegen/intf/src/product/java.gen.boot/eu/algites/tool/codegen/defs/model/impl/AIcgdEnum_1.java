package eu.algites.tool.codegen.defs.model.impl;

/** Generated mutable implementation of AIigEnum_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "Canonical enumeration", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.binding.json.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Enum", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.yaml.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Enum", schemaVersion = 1, schemaUrl = "", dataSourceSchemaUrlField = "", dataSourceSchemaIdentifierField = "", dataSourceSchemaVersionField = "")
@eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.binding.xml.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "Enum")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigEnum_1.class})
public class AIcgdEnum_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcTypedSmartDataObject<AIcgdEnum_1, AIcgdEnum_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdEnum_1<eu.algites.tool.codegen.defs.model.impl.intf.AIigdEnumValue_1> {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdEnum_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdEnum_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public eu.algites.tool.codegen.defs.model.AIngResolutionTerminalTypeNodeKind_1 getBaseScalarType() { return (eu.algites.tool.codegen.defs.model.AIngResolutionTerminalTypeNodeKind_1) get_EffectiveField("BaseScalarType"); }
    @Override public void setBaseScalarType(eu.algites.tool.codegen.defs.model.AIngResolutionTerminalTypeNodeKind_1 aBaseScalarType) { set_RawField("BaseScalarType", aBaseScalarType); }
    @Override public eu.algites.tool.codegen.defs.model.AIngResolutionTerminalTypeNodeKind_1 _getRaw_BaseScalarType() { return (eu.algites.tool.codegen.defs.model.AIngResolutionTerminalTypeNodeKind_1) get_RawField("BaseScalarType"); }
    @Override public boolean _isPresent_BaseScalarType() { return isPresent_Field("BaseScalarType"); }
    @Override public void _unset_BaseScalarType() { unset_Field("BaseScalarType"); }
    @Override public eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.impl.intf.AIigdEnumValue_1> getValuesList() { return (eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.impl.intf.AIigdEnumValue_1>) get_OrCreateCollectionField("ValuesList", false); }
    @Override public eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.impl.intf.AIigdEnumValue_1> _getRaw_ValuesList() { return (eu.algites.lib.common.list.AIiBoundedList<eu.algites.tool.codegen.defs.model.impl.intf.AIigdEnumValue_1>) get_RawField("ValuesList"); }
    @Override public boolean _isPresent_ValuesList() { return isPresent_Field("ValuesList"); }
    @Override public void _unset_ValuesList() { unset_Field("ValuesList"); }
    /** Live, non-writable projection of AIigEnum_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdEnum_1> implements eu.algites.tool.codegen.defs.model.AIigEnum_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdEnum_1 aOwner) { super(aOwner); }
        /** Read BaseScalarType without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.tool.codegen.defs.model.AIngResolutionTerminalTypeNodeKind_1 getBaseScalarType() { return (eu.algites.tool.codegen.defs.model.AIngResolutionTerminalTypeNodeKind_1) getReadOnlyEffectiveField("BaseScalarType"); }
        /** Read ValuesList without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.lib.common.list.AIiBoundedList<? extends eu.algites.tool.codegen.defs.model.AIigEnumValue_1> getValuesList() { return (eu.algites.lib.common.list.AIiBoundedList<? extends eu.algites.tool.codegen.defs.model.AIigEnumValue_1>) getReadOnlyCollectionField("ValuesList", false); }
    }
}
