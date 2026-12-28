package eu.algites.tool.codegen.defs.model;

/**
 * Canonical terminal type resolution node
 *
 * <p>Canonical identity: {https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd}ResolutionTerminalTypeNode; version: 1.</p>
 */
@eu.algites.lib.data.dataobject.jsondefs.AIaDataObjectJsonSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/ResolutionTerminalTypeNode", schemaVersion = 1)
@eu.algites.lib.data.dataobject.yamldefs.AIaDataObjectYamlSchema(schemaId = "eu.algites.tool.codegen.defs.model.canonical-model#/$defs/ResolutionTerminalTypeNode", schemaVersion = 1)
@eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectXmlSchema(definitionKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlObjectDefinitionKind.TYPE, namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "ResolutionTerminalTypeNode")
@eu.algites.lib.data.dataobject.AIaDataObject(description = "Canonical terminal type resolution node")
public interface AIigResolutionTerminalTypeNode_1 extends eu.algites.lib.data.dataobject.AIiDataObject {
    /** Canonical key IDs and field names for this DataObject. */
    interface CONST {
        /** Source identifier resolution_terminal_type_node_kind. */
        String DATA_FIELD_NAME___RESOLUTION_TERMINAL_TYPE_NODE_KIND = "resolution_terminal_type_node_kind";
        String SEMANTIC_FIELD_NAME___RESOLUTION_TERMINAL_TYPE_NODE_KIND = "ResolutionTerminalTypeNodeKind";
        /** Source identifier format. */
        String DATA_FIELD_NAME___FORMAT = "format";
        String SEMANTIC_FIELD_NAME___FORMAT = "Format";
        /** Source identifier min_length. */
        String DATA_FIELD_NAME___MIN_LENGTH = "min_length";
        String SEMANTIC_FIELD_NAME___MIN_LENGTH = "MinLength";
        /** Source identifier max_length. */
        String DATA_FIELD_NAME___MAX_LENGTH = "max_length";
        String SEMANTIC_FIELD_NAME___MAX_LENGTH = "MaxLength";
        /** Source identifier pattern. */
        String DATA_FIELD_NAME___PATTERN = "pattern";
        String SEMANTIC_FIELD_NAME___PATTERN = "Pattern";
        /** Source identifier minimum. */
        String DATA_FIELD_NAME___MINIMUM = "minimum";
        String SEMANTIC_FIELD_NAME___MINIMUM = "Minimum";
        /** Source identifier maximum. */
        String DATA_FIELD_NAME___MAXIMUM = "maximum";
        String SEMANTIC_FIELD_NAME___MAXIMUM = "Maximum";
        /** Source identifier exclusive_minimum. */
        String DATA_FIELD_NAME___EXCLUSIVE_MINIMUM = "exclusive_minimum";
        String SEMANTIC_FIELD_NAME___EXCLUSIVE_MINIMUM = "ExclusiveMinimum";
        /** Source identifier exclusive_maximum. */
        String DATA_FIELD_NAME___EXCLUSIVE_MAXIMUM = "exclusive_maximum";
        String SEMANTIC_FIELD_NAME___EXCLUSIVE_MAXIMUM = "ExclusiveMaximum";
        /** Source identifier multiple_of. */
        String DATA_FIELD_NAME___MULTIPLE_OF = "multiple_of";
        String SEMANTIC_FIELD_NAME___MULTIPLE_OF = "MultipleOf";
    }

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "resolution_terminal_type_node_kind", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "resolution_terminal_type_node_kind", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.REQUIRED, allowsNull = false, order = 0, minItemCount = 1, maxItemCount = 1, isEmptyAllowed = false)
    /** Value of schema field resolution_terminal_type_node_kind. Field is required; cardinality 1..1.
     * @return field value in its canonical representation
     */
    AIngResolutionTerminalTypeNodeKind_1 getResolutionTerminalTypeNodeKind();

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "format", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "format", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 1, minItemCount = 0, maxItemCount = 1, isEmptyAllowed = true)
    /** Value of schema field format. Field is optional; cardinality 0..1.
     * @return field value in its canonical representation
     */
    String getFormat();

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "min_length", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "min_length", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 2, minItemCount = 0, maxItemCount = 1, isEmptyAllowed = false)
    /** Value of schema field min_length. Field is optional; cardinality 0..1.
     * @return field value in its canonical representation
     */
    Long getMinLength();

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "max_length", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "max_length", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 3, minItemCount = 0, maxItemCount = 1, isEmptyAllowed = false)
    /** Value of schema field max_length. Field is optional; cardinality 0..1.
     * @return field value in its canonical representation
     */
    Long getMaxLength();

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "pattern", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "pattern", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 4, minItemCount = 0, maxItemCount = 1, isEmptyAllowed = true)
    /** Value of schema field pattern. Field is optional; cardinality 0..1.
     * @return field value in its canonical representation
     */
    String getPattern();

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "minimum", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "minimum", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 5, minItemCount = 0, maxItemCount = 1, isEmptyAllowed = true)
    /** Value of schema field minimum. Field is optional; cardinality 0..1.
     * @return field value in its canonical representation
     */
    String getMinimum();

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "maximum", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "maximum", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 6, minItemCount = 0, maxItemCount = 1, isEmptyAllowed = true)
    /** Value of schema field maximum. Field is optional; cardinality 0..1.
     * @return field value in its canonical representation
     */
    String getMaximum();

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "exclusive_minimum", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "exclusive_minimum", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 7, minItemCount = 0, maxItemCount = 1, isEmptyAllowed = false)
    /** Value of schema field exclusive_minimum. Field is optional; cardinality 0..1.
     * @return field value in its canonical representation
     */
    Boolean getExclusiveMinimum();

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "exclusive_maximum", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "exclusive_maximum", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 8, minItemCount = 0, maxItemCount = 1, isEmptyAllowed = false)
    /** Value of schema field exclusive_maximum. Field is optional; cardinality 0..1.
     * @return field value in its canonical representation
     */
    Boolean getExclusiveMaximum();

    @eu.algites.lib.data.dataobject.xmldefs.AIaDataObjectFieldXmlSchema(namespace = "https://defs.dev.algites.eu/api/xmldefs/eu/algites/tool/codegen/defs/model/canonical-model_1.xsd", namespaceLocalName = "multiple_of", valueKind = eu.algites.lib.data.dataobject.xmldefs.AInXmlNamedValueKind.ELEMENT)
    @eu.algites.lib.data.dataobject.AIaDataObjectField(dataFieldName = "multiple_of", presence = eu.algites.lib.data.dataobject.AInFieldPresenceKind.ALLOWED, allowsNull = false, order = 9, minItemCount = 0, maxItemCount = 1, isEmptyAllowed = true)
    /** Value of schema field multiple_of. Field is optional; cardinality 0..1.
     * @return field value in its canonical representation
     */
    String getMultipleOf();

}
