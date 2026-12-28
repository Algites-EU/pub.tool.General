package eu.algites.tool.codegen.defs.model;

/**
 * Declared or synthetic named type
 *
 * <p>Canonical identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}Type; version: 1.</p>
 */
@eu.algites.lib.data.dataobject.jsondefs.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Type", schemaVersion = 1)
@eu.algites.lib.data.dataobject.yamldefs.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/Type", schemaVersion = 1)
@eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "Type")
@eu.algites.lib.data.dataobject.AIaDataObject(description = "Declared or synthetic named type")
public interface AIigType_1 extends eu.algites.lib.data.dataobject.AIiDataObject {
    /** Canonical key IDs and field names for this DataObject. */
    interface CONST {
        /** Source identifier identity. */
        String DATA_FIELD_NAME___IDENTITY = "identity";
        String SEMANTIC_FIELD_NAME___IDENTITY = "Identity";
        /** Source identifier name. */
        String DATA_FIELD_NAME___NAME = "name";
        String SEMANTIC_FIELD_NAME___NAME = "Name";
        /** Source identifier origin. */
        String DATA_FIELD_NAME___ORIGIN = "origin";
        String SEMANTIC_FIELD_NAME___ORIGIN = "Origin";
        /** Source identifier schema_version. */
        String DATA_FIELD_NAME___SCHEMA_VERSION = "schema_version";
        String SEMANTIC_FIELD_NAME___SCHEMA_VERSION = "SchemaVersion";
        /** Source identifier description. */
        String DATA_FIELD_NAME___DESCRIPTION = "description";
        String SEMANTIC_FIELD_NAME___DESCRIPTION = "Description";
        /** Source identifier path_segments. */
        String DATA_FIELD_NAME___PATH_SEGMENTS = "path_segments";
        String SEMANTIC_FIELD_NAME___PATH_SEGMENTS_LIST = "PathSegmentsList";
        /** Source identifier inherited_from_types. */
        String DATA_FIELD_NAME___INHERITED_FROM_TYPES = "inherited_from_types";
        String SEMANTIC_FIELD_NAME___INHERITED_FROM_TYPES_LIST = "InheritedFromTypesList";
        /** Source identifier content. */
        String DATA_FIELD_NAME___CONTENT = "content";
        String SEMANTIC_FIELD_NAME___CONTENT = "Content";
        /** Source identifier resolution_state. */
        String DATA_FIELD_NAME___RESOLUTION_STATE = "resolution_state";
        String SEMANTIC_FIELD_NAME___RESOLUTION_STATE = "ResolutionState";
        /** Source identifier source_bindings. */
        String DATA_FIELD_NAME___SOURCE_BINDINGS = "source_bindings";
        String SEMANTIC_FIELD_NAME___SOURCE_BINDINGS = "SourceBindings";
        /** Source identifier inherit_nongenerated_business_parent_interface. */
        String DATA_FIELD_NAME___INHERIT_NONGENERATED_BUSINESS_PARENT_INTERFACE = "inherit_nongenerated_business_parent_interface";
        String SEMANTIC_FIELD_NAME___INHERIT_NONGENERATED_BUSINESS_PARENT_INTERFACE = "InheritNongeneratedBusinessParentInterface";
    }

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "identity", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "identity", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 0, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = true)
    /** Value of schema field identity. Field is required; cardinality 1..1.
     * @return field value in its canonical representation
     */
    String getIdentity();

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "name", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "name", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 1, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = true)
    /** Value of schema field name. Field is required; cardinality 1..1.
     * @return field value in its canonical representation
     */
    String getName();

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "origin", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "origin", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 2, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = false)
    /** Value of schema field origin. Field is required; cardinality 1..1.
     * @return field value in its canonical representation
     */
    AIngDefinitionOrigin_1 getOrigin();

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "schema_version", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "schema_version", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 3, minItemCount = 0, maxItemCount = 1, isEmptyAllowed = true)
    /** Value of schema field schema_version. Field is optional; cardinality 0..1.
     * @return field value in its canonical representation
     */
    String getSchemaVersion();

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "description", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "description", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 4, minItemCount = 0, maxItemCount = 1, isEmptyAllowed = true)
    /** Value of schema field description. Field is optional; cardinality 0..1.
     * @return field value in its canonical representation
     */
    String getDescription();

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "path_segments", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "path_segments", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 5, minItemCount = 0, maxItemCount = -1)
    /** Value of schema field path_segments. Field is optional; cardinality 0..-1.
     * @return field value in its canonical representation
     */
    eu.algites.lib.common.list.AIiBoundedList<? extends String> getPathSegmentsList();

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "inherited_from_types", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "inherited_from_types", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 6, minItemCount = 0, maxItemCount = -1)
    /** Value of schema field inherited_from_types. Field is optional; cardinality 0..-1.
     * @return field value in its canonical representation
     */
    eu.algites.lib.common.list.AIiBoundedList<? extends String> getInheritedFromTypesList();

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "content", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "content", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 7, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = false)
    /** Value of schema field content. Field is required; cardinality 1..1.
     * @return field value in its canonical representation
     */
    AIigTypeContent_1 getContent();

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "resolution_state", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "resolution_state", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 8, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = false)
    /** Value of schema field resolution_state. Field is required; cardinality 1..1.
     * @return field value in its canonical representation
     */
    AIngResolutionState_1 getResolutionState();

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "source_bindings", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "source_bindings", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 9, minItemCount = 0, maxItemCount = 1, isEmptyAllowed = false)
    /** Value of schema field source_bindings. Field is optional; cardinality 0..1.
     * @return field value in its canonical representation
     */
    AIigSourceBindings_1 getSourceBindings();

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "inherit_nongenerated_business_parent_interface", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "inherit_nongenerated_business_parent_interface", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 10, minItemCount = 0, maxItemCount = 1, isEmptyAllowed = false)
    /** Value of schema field inherit_nongenerated_business_parent_interface. Field is optional; cardinality 0..1.
     * @return field value in its canonical representation
     */
    Boolean getInheritNongeneratedBusinessParentInterface();

}
