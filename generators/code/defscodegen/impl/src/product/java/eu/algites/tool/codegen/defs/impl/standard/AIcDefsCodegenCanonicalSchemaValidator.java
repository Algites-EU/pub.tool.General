package eu.algites.tool.codegen.defs.impl.standard;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Validates the schema-generated canonical payload against its own published
 * JSON Schema, with strict validation by default and an explicit tolerant mode. The
 * supported dialect is precisely the keywords used by canonical-model_1;
 * adding new validation keywords requires extending this validator and its
 * regression tests before the Java CLI may accept the new contract.
 *
 * <p>The same schema is validated by Python's JSON Schema implementation.
 * This implementation is deliberately closed, not an all-purpose JSON Schema
 * validator and not a replacement for source-schema validation.</p>
 *
 * @author linhart1
 */
public final class AIcDefsCodegenCanonicalSchemaValidator {
    /** Core JSON Schema validator keywords supported for canonical-model_1. */
    private static final java.util.Set<String> VALIDATION = java.util.Set.of(
            "$ref", "type", "enum", "properties", "required", "additionalProperties", "items",
            "minLength", "maxLength", "minProperties", "maxProperties", "minimum", "maximum",
            "oneOf", "allOf", "anyOf", "not", "minItems", "maxItems", "pattern");
    /** Metadata-only keywords which do not affect instance validity. */
    private static final java.util.Set<String> ANNOTATIONS = java.util.Set.of(
            "$schema", "$id", "$defs", "title", "description", "x-algites-schema-id",
            "x-algites-schema-version", "x-algites-schema-source-location", "x-algites-defscodegen-choice", "default", "examples", "$comment");
    /** The explicit canonical JSON Schema document. */
    private final Map<String, Object> schema;

    /**
     * Create a validator from the schema selected by the calling CLI.
     * @param schema parsed canonical-model JSON Schema mapping
     * @throws IllegalArgumentException if its validation vocabulary is unsupported
     * @throws NullPointerException when schema is missing
     */
    public AIcDefsCodegenCanonicalSchemaValidator(Map<String, Object> schema) {
        this(schema, false);
    }

    public AIcDefsCodegenCanonicalSchemaValidator(Map<String, Object> aSchema, boolean aIgnoreUnsupported) {
        this.schema = Map.copyOf(Objects.requireNonNull(aSchema, "schema"));
        validateSchema(this.schema, "#", aIgnoreUnsupported, this.schema.getOrDefault("$id", "canonical-model"));
    }

    /**
     * Validate one emitted canonical model, rejecting all schema mismatches.
     * @param payload JSON-compatible canonical object graph
     * @throws IllegalArgumentException for a schema violation with precise location
     */
    public void validate(Map<String, Object> payload) {
        String locFailure = failure(schema, payload, "#", 0);
        if (locFailure != null) {
            throw AIsCatalogDiagnostics.fatal(AIsDefsCodegenDiagnosticIds.Fatal.F00050__GENERATED_CANONICAL_MODEL_DOES_NOT_SATISFY_SCHEMA_AT_ROOT, new String[]{locFailure});
        }
    }

    /**
     * Check schema vocabulary before interpreting the schema.
     * @param document schema definition
     * @param path location of the definition
     */
    private static void validateSchema(Object document, String path, boolean aIgnoreUnsupported, Object aSchemaIdentifier) {
        if (document instanceof Boolean) return;
        if (!(document instanceof Map<?, ?> mapping)) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00588__EXPECTED_JSON_SCHEMA_DEFINITION_AT, String.valueOf(path)));
        }
        for (var entry : mapping.entrySet()) {
            String keyword = String.valueOf(entry.getKey());
            if (!VALIDATION.contains(keyword) && !ANNOTATIONS.contains(keyword)) {
                String locMessage = AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00589__UNSUPPORTED_CANONICAL_JSON_SCHEMA_KEYWORD_AT, path, keyword);
                if (!aIgnoreUnsupported) throw new UnsupportedOperationException(locMessage);
                if (eu.algites.lib.diagnostic.AInDiagnosticSeverity.WARNING.isLogEnabled())
                    System.getLogger(AIcDefsCodegenCanonicalSchemaValidator.class.getName()).log(System.Logger.Level.WARNING,
                        AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Warning.W00015__UNSUPPORTED_SCHEMA_KEYWORD_IGNORED, keyword, path, String.valueOf(aSchemaIdentifier)));
                continue;
            }
            if (List.of("properties", "$defs").contains(keyword)) {
                if (!(entry.getValue() instanceof Map<?, ?> props)) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00590__EXPECTED_SCHEMA_PROPERTIES_AT, String.valueOf(path)));
                }
                for (var child : props.entrySet()) {
                    validateSchema(child.getValue(), path + "/" + keyword + "/" + child.getKey(), aIgnoreUnsupported, aSchemaIdentifier);
                }
            } else if (List.of("additionalProperties", "items", "not").contains(keyword)) {
                validateSchema(entry.getValue(), path + "/" + keyword, aIgnoreUnsupported, aSchemaIdentifier);
            } else if (List.of("oneOf", "anyOf", "allOf").contains(keyword)) {
                if (!(entry.getValue() instanceof List<?> children)) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00591__EXPECTED_SCHEMA_ARRAY_AT, String.valueOf(path), String.valueOf(keyword)));
                }
                for (int i = 0; i < children.size(); i++) {
                    validateSchema(children.get(i), path + "/" + keyword + "/" + i, aIgnoreUnsupported, aSchemaIdentifier);
                }
            }
        }
    }

    /**
     * Interpret validation constraints against one instance node.
     * @param aRule schema definition or boolean schema
     * @param aInstance instance value
     * @param aPath location of the instance
     * @param aDepth reference nesting guard
     * @return failure description, or null when all constraints are satisfied
     */
    private String failure(Object aRule, Object aInstance, String aPath, int aDepth) {
        if (aDepth > 256) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00592__CANONICAL_SCHEMA_RECURSION_TOO_DEEP, aPath));
        if (aRule instanceof Boolean locAllowed) return locAllowed ? null : aPath + ": false schema (property or value not allowed)";
        if (!(aRule instanceof Map<?, ?> locOriginal)) throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00593__INVALID_SCHEMA_NODE, aPath));
        Map<String, Object> locNode = cast(locOriginal);
        if (locNode.containsKey("$ref")) {
            String locReference = String.valueOf(locNode.get("$ref"));
            if (!locReference.startsWith("#/$defs/")) {
                throw new UnsupportedOperationException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00594__UNSUPPORTED_CANONICAL_SCHEMA_REFERENCE, locReference));
            }
            Object locRef = schema.get("$defs");
            for (String locPart : locReference.substring("#/$defs/".length()).split("/")) {
                if (!(locRef instanceof Map<?, ?> locMapping)) {
                    throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00595__MISSING_CANONICAL_DEFINITION, locReference));
                }
                locRef = locMapping.get(locPart.replace("~1", "/").replace("~0", "~"));
            }
            if (locRef == null) return aPath + ": missing $ref " + locReference;
            String locFailure = failure(locRef, aInstance, aPath, aDepth + 1);
            if (locFailure != null) return locFailure;
        }
        if (locNode.containsKey("type") && !matchesType(aInstance, locNode.get("type")))
            return aPath + ": expected type " + locNode.get("type") + ", got " + (aInstance == null ? "null" : aInstance.getClass().getSimpleName());
        if (locNode.containsKey("enum") && (!(locNode.get("enum") instanceof List<?> locEnums)
                || locEnums.stream().noneMatch(aValue -> Objects.equals(aValue, aInstance))))
            return aPath + ": enum value " + aInstance + " not in " + locNode.get("enum");
        if (aInstance instanceof String locText) {
            int locLength = locText.codePointCount(0, locText.length());
            if (minimum(locNode, "minLength", locLength)) return boundFailure(aPath, locNode, "minLength", locLength);
            if (maximum(locNode, "maxLength", locLength)) return boundFailure(aPath, locNode, "maxLength", locLength);
            if (locNode.containsKey("pattern") && !java.util.regex.Pattern.compile(
                    String.valueOf(locNode.get("pattern"))).matcher(locText).find())
                return aPath + ": value does not match pattern " + locNode.get("pattern");
        }
        if (aInstance instanceof Number locNumber) {
            if (locNode.containsKey("minimum") && decimal(locNumber).compareTo(decimal((Number) locNode.get("minimum"))) < 0)
                return boundFailure(aPath, locNode, "minimum", locNumber);
            if (locNode.containsKey("maximum") && decimal(locNumber).compareTo(decimal((Number) locNode.get("maximum"))) > 0)
                return boundFailure(aPath, locNode, "maximum", locNumber);
        }
        if (aInstance instanceof Map<?, ?> locObject) {
            if (minimum(locNode, "minProperties", locObject.size())) return boundFailure(aPath, locNode, "minProperties", locObject.size());
            if (maximum(locNode, "maxProperties", locObject.size())) return boundFailure(aPath, locNode, "maxProperties", locObject.size());
            if (locNode.get("required") instanceof List<?> locRequired) {
                for (Object locField : locRequired) if (!locObject.containsKey(locField))
                    return aPath + ": missing required property " + locField;
            }
            Map<String, Object> locKnown = locNode.get("properties") instanceof Map<?, ?> locMap ? cast(locMap) : Map.of();
            for (var locEntry : locObject.entrySet()) {
                String locName = String.valueOf(locEntry.getKey());
                String locPath = aPath + "/" + locName.replace("~", "~0").replace("/", "~1");
                String locFailure = null;
                if (locKnown.containsKey(locName)) {
                    locFailure = failure(locKnown.get(locName), locEntry.getValue(), locPath, aDepth + 1);
                } else if (locNode.containsKey("additionalProperties")) {
                    locFailure = failure(locNode.get("additionalProperties"), locEntry.getValue(), locPath, aDepth + 1);
                }
                if (locFailure != null) return locFailure;
            }
        }
        if (aInstance instanceof List<?> locList) {
            if (minimum(locNode, "minItems", locList.size())) return boundFailure(aPath, locNode, "minItems", locList.size());
            if (maximum(locNode, "maxItems", locList.size())) return boundFailure(aPath, locNode, "maxItems", locList.size());
            if (locNode.containsKey("items")) {
                for (int locIndex = 0; locIndex < locList.size(); locIndex++) {
                    String locFailure = failure(locNode.get("items"), locList.get(locIndex), aPath + "/" + locIndex, aDepth + 1);
                    if (locFailure != null) return locFailure;
                }
            }
        }
        if (locNode.containsKey("not") && failure(locNode.get("not"), aInstance, aPath, aDepth + 1) == null)
            return aPath + ": not schema matched";
        if (locNode.get("allOf") instanceof List<?> locAll) {
            for (Object locAlternative : locAll) {
                String locFailure = failure(locAlternative, aInstance, aPath, aDepth + 1);
                if (locFailure != null) return locFailure;
            }
        }
        for (String locKeyword : List.of("anyOf", "oneOf")) {
            if (locNode.get(locKeyword) instanceof List<?> locAlternatives) {
                int locMatches = 0;
                List<String> locFailures = new java.util.ArrayList<>();
                for (Object locAlternative : locAlternatives) {
                    String locFailure = failure(locAlternative, aInstance, aPath, aDepth + 1);
                    if (locFailure == null) locMatches++;
                    else locFailures.add(locFailure);
                }
                if (locMatches == 0) return aPath + ": " + locKeyword + " matched no alternatives: " + locFailures;
                if (locKeyword.equals("oneOf") && locMatches != 1)
                    return aPath + ": oneOf matched " + locMatches + " alternatives, expected one";
            }
        }
        return null;
    }

    private static String boundFailure(String aPath, Map<String, Object> aRule, String aKeyword, Number aActual) {
        return aPath + ": " + aKeyword + " violated (actual " + aActual + ", bound " + aRule.get(aKeyword) + ")";
    }

    /**
     * Check JSON Schema primitive type.
     * @param instance actual value
     * @param expected schema type token
     * @return true when the instance matches
     */
    private static boolean matchesType(Object instance, Object expected) {
        if (expected instanceof List<?> types) {
            return types.stream().anyMatch(type -> matchesType(instance, type));
        }
        return switch (String.valueOf(expected)) {
            case "object" -> instance instanceof Map<?, ?>;
            case "array" -> instance instanceof List<?>;
            case "string" -> instance instanceof String;
            case "integer" -> instance instanceof Number number &&
                    decimal(number).stripTrailingZeros().scale() <= 0;
            case "number" -> instance instanceof Number;
            case "boolean" -> instance instanceof Boolean;
            case "null" -> instance == null;
            default -> throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00596__UNKNOWN_CANONICAL_SCHEMA_TYPE, String.valueOf(expected)));
        };
    }

    /**
     * Convert a JSON numeric node without binary floating-point assumptions.
     * @param number numeric value
     * @return precise lexical BigDecimal
     */
    private static BigDecimal decimal(Number number) {
        return new BigDecimal(number.toString());
    }

    /**
     * Check that a value is not below a minimum bound.
     * @param rule schema node
     * @param key keyword
     * @param value numeric value to check
     * @return whether the minimum is violated
     */
    private static boolean minimum(Map<String, Object> rule, String key, int value) {
        return rule.get(key) instanceof Number min && value < min.intValue();
    }

    /**
     * Check that a value does not exceed its upper bound.
     * @param rule schema node
     * @param key keyword
     * @param value numeric value to check
     * @return whether the maximum is violated
     */
    private static boolean maximum(Map<String, Object> rule, String key, int value) {
        return rule.get(key) instanceof Number max && value > max.intValue();
    }

    /**
     * Require string keys in a parsed map.
     * @param original generic parsed object
     * @return typed view over unchanged map
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> cast(Map<?, ?> original) {
        if (original.keySet().stream().anyMatch(key -> !(key instanceof String))) {
            throw new IllegalArgumentException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00597__CANONICAL_OBJECT_HAS_A_NON_STRING_FIELD));
        }
        return (Map<String, Object>) original;
    }
}
