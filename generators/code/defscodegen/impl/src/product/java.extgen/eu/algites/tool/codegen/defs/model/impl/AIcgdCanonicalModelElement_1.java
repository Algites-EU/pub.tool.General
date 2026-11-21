package eu.algites.tool.codegen.defs.model.impl;

/** Generated mutable implementation of AIigCanonicalModelElement_1. */
@eu.algites.lib.data.dataobject.AIaDataObject(title = "", description = "CanonicalModelElement", setterInheritancePolicy = eu.algites.lib.data.dataobject.AInFieldSetterInheritancePolicy.INHERIT_AS_GENERIC_PARAMETER)
@eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlObjectDefinitionKind.ELEMENT, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "CanonicalModel")
@eu.algites.lib.data.smartdataobject.impl.common.AIaSmartDataObjectImplementationBinding(readContracts = {eu.algites.tool.codegen.defs.model.AIigCanonicalModelElement_1.class})
public class AIcgdCanonicalModelElement_1 extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObject<AIcgdCanonicalModelElement_1.ROP> implements eu.algites.tool.codegen.defs.model.impl.intf.AIigdCanonicalModelElement_1<eu.algites.tool.codegen.defs.model.impl.intf.AIigdType_1<?, ?, ?>> {
    /** One stable read-only proxy belonging to this mutable SDO. */
    private final ROP readOnlyProxy = new ROP(this);
    /** Return this instance's live read-only projection, preserving identity across cycles.
     * @return the same non-null proxy on every invocation
     */
    @Override public final ROP getReadOnlyProxy() { return readOnlyProxy; }
    /** Create an object whose raw fields are initially absent. */
    public AIcgdCanonicalModelElement_1() { super(); }
    /** Reconstruct an identity-preserving typed SmartDataObject graph. */
    public AIcgdCanonicalModelElement_1(java.util.Map<String, eu.algites.lib.data.smartdataobject.AIidVirtualFieldValue> aMapping) { super(aMapping); }
    @Override public eu.algites.lib.common.list.AIiBoundedList<? extends eu.algites.tool.codegen.defs.model.impl.intf.AIigdType_1<?, ?, ?>> getTypesList() { return (eu.algites.lib.common.list.AIiBoundedList<? extends eu.algites.tool.codegen.defs.model.impl.intf.AIigdType_1<?, ?, ?>>) get_OrCreateCollectionField("TypesList", false); }
    @Override public eu.algites.lib.common.list.AIiBoundedList<? extends eu.algites.tool.codegen.defs.model.impl.intf.AIigdType_1<?, ?, ?>> _getRaw_TypesList() { return (eu.algites.lib.common.list.AIiBoundedList<? extends eu.algites.tool.codegen.defs.model.impl.intf.AIigdType_1<?, ?, ?>>) get_RawField("TypesList"); }
    @Override public boolean _isPresent_TypesList() { return isPresent_Field("TypesList"); }
    @Override public void _unset_TypesList() { unset_Field("TypesList"); }
    /** Live, non-writable projection of AIigCanonicalModelElement_1. Nested SDO values are returned as their own stable read-only proxies. */
    public static final class ROP extends eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectProxy<AIcgdCanonicalModelElement_1> implements eu.algites.tool.codegen.defs.model.AIigCanonicalModelElement_1 {
        /** Hold only the owning SDO reference; never inspect incomplete constructor state.
         * @param aOwner non-null mutable SDO owning this proxy
         */
        private ROP(AIcgdCanonicalModelElement_1 aOwner) { super(aOwner); }
        /** Read TypesList without exposing mutable SDOs or materializing unset fields.
         * @return read-only view of the schema field
         */
        @Override @SuppressWarnings("unchecked") public eu.algites.lib.common.list.AIiBoundedList<? extends eu.algites.tool.codegen.defs.model.AIigType_1> getTypesList() { return (eu.algites.lib.common.list.AIiBoundedList<? extends eu.algites.tool.codegen.defs.model.AIigType_1>) getReadOnlyCollectionField("TypesList", false); }
    }
}
