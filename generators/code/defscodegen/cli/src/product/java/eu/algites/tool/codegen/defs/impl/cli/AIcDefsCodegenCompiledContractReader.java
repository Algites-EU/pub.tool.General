package eu.algites.tool.codegen.defs.impl.cli;

import eu.algites.tool.codegen.defs.impl.standard.AIsDefsCodegenDiagnosticIds;
import eu.algites.tool.codegen.common.AIsCatalogDiagnostics;

import eu.algites.tool.codegen.defs.impl.standard.AIcDefsCodegenCanonicalIdentityIndex.TypeKey;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Inspects JVM class-file metadata of published read-only Defs interfaces.
 *
 * <p>This reader does not load dependency classes, initialize Java types, or
 * require their transitive classpath. It reads only directly declared interfaces,
 * method names and the runtime annotations carrying JSON/YAML schema URLs or
 * XML TYPE QNames. A writable SDO contract is never a candidate.</p>
 *
 * @author linhart1
 */
public final class AIcDefsCodegenCompiledContractReader {
    /** Java class-file magic number. */
    private static final int MAGIC = 0xCAFEBABE;
    /** The class access flag denoting an interface. */
    private static final int INTERFACE = 0x0200;
    /** Maximum class-file size accepted for metadata indexing. */
    private static final long MAX_BYTES = 8_000_000L;

    /** Stateless class-file utility; cannot be constructed. */
    private AIcDefsCodegenCompiledContractReader() { }

    /**
     * An indexed read-only interface and the associated public schema identity.
     *
     * @param sourceAlias full JSON/YAML public URL or XML QName
     * @param identity structured canonical identity
     * @param symbol fully qualified Java interface name
     * @param parents directly implemented/extended Java interface names
     */
    public record Contract(String sourceAlias, TypeKey identity, String symbol, Set<String> parents) { }

    /**
     * Index every independently declared schema identity of a compiled
     * unified DataObject, not just the first JSON/XML/YAML annotation.
     * @param aPath compiled read-only interface
     * @param aNaming configured native naming resolver
     * @return identities on the Java symbol and its implicit nested CHOICE base, if present
     * @throws IOException on malformed or unreadable class metadata
     */
    public static java.util.List<Contract> readAll(Path aPath, AIcDefsCodegenExternalContractIndex.NativeNaming aNaming) throws IOException {
        java.util.Objects.requireNonNull(aNaming);
        Path path = aPath;
        if (Files.size(path) > MAX_BYTES) {
            throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00712__CLASS_FILE_METADATA_EXCEEDS_SIZE_LIMIT, String.valueOf(path)));
        }
        try {
            return parseAll(path, Files.readAllBytes(path), aNaming);
        } catch (RuntimeException exception) {
            var locFatal = eu.algites.tool.codegen.common.AIcCodegenDiagnostics.findFatal(exception);
            if (locFatal != null) throw locFatal;
            throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00713__INVALID_COMPILED_DEFS_CONTRACT_AT_CLASS_FILE_BYTE_OFFSET, String.valueOf(path), String.valueOf(exception.getMessage())), exception);
        }
    }

    /**
     * Parse JVM structural data and directly attached class annotations.
     *
     * @param path source of any diagnostics
     * @param bytes complete class-file payload
     * @return decoded read-only contract, or null when inapplicable
     * @throws IOException on an incomplete or invalid class file
     */
    private static java.util.List<Contract> parseAll(Path path, byte[] bytes, AIcDefsCodegenExternalContractIndex.NativeNaming aNaming) throws IOException {
        var in = new DataInputStream(new ByteArrayInputStream(bytes));
        if (in.readInt() != MAGIC) throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00714__INVALID_CLASS_FILE_MAGIC, String.valueOf(path)));
        in.readUnsignedShort(); // minor version
        in.readUnsignedShort(); // major version
        int count = in.readUnsignedShort();
        Object[] pool = new Object[count];
        for (int entry = 1; entry < count; entry++) {
            int tag = in.readUnsignedByte();
            switch (tag) {
                case 1 -> pool[entry] = in.readUTF();
                case 3, 4 -> pool[entry] = in.readInt();
                case 5, 6 -> { in.readLong(); entry++; }
                case 7, 8, 16, 19, 20 -> pool[entry] = in.readUnsignedShort();
                case 9, 10, 11, 12, 17, 18 -> in.skipNBytes(4);
                case 15 -> in.skipNBytes(3);
                default -> throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00715__INVALID_JVM_CONSTANT_POOL_TAG, String.valueOf(path), String.valueOf(tag)));
            }
        }
        int access = in.readUnsignedShort();
        String symbol = className(in.readUnsignedShort(), pool);
        in.readUnsignedShort();
        Set<String> parents = new LinkedHashSet<>();
        int interfaces = in.readUnsignedShort();
        for (int index = 0; index < interfaces; index++) {
            parents.add(className(in.readUnsignedShort(), pool));
        }
        for (int i = in.readUnsignedShort(); i > 0; i--) {
            in.skipNBytes(6); // field flags, name and descriptor
            skipAttributes(in);
        }
        int locMethodCount = in.readUnsignedShort();
        for (int i = locMethodCount; i > 0; i--) {
            in.skipNBytes(6); // method flags, name and descriptor
            skipAttributes(in);
        }
        Map<String, Map<String, Object>> annotations = new LinkedHashMap<>();
        Map<String, String> locEnclosing = new LinkedHashMap<>();
        Map<String, String> locInnerNames = new LinkedHashMap<>();
        boolean locSealed = false;
        boolean locLocal = false;
        for (int i = in.readUnsignedShort(); i > 0; i--) {
            String attribute = utf8(in.readUnsignedShort(), pool);
            int size = in.readInt();
            if (size < 0) throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00716__NEGATIVE_ATTRIBUTE_LENGTH, String.valueOf(path)));
            if (attribute.equals("RuntimeVisibleAnnotations")
                    || attribute.equals("RuntimeInvisibleAnnotations")) {
                byte[] content = new byte[size];
                in.readFully(content);
                var annotationStream = new DataInputStream(new ByteArrayInputStream(content));
                for (int j = annotationStream.readUnsignedShort(); j > 0; j--) {
                    var decoded = readAnnotation(annotationStream, pool);
                    String descriptor = decoded.getKey();
                    String name = descriptor.substring(descriptor.lastIndexOf('/') + 1)
                            .replace(";", "");
                    // Class descriptors begin with 'L'; for default-package
                    // annotations it remains after the last slash lookup.
                    if (!descriptor.contains("/") && name.startsWith("L")) name = name.substring(1);
                    annotations.put(name, decoded.getValue());
                }
                if (annotationStream.available() != 0) {
                    throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00717__ANNOTATION_SIZE_MISMATCH, String.valueOf(path)));
                }
            } else if (attribute.equals("InnerClasses")) {
                var locInner = new DataInputStream(new ByteArrayInputStream(in.readNBytes(size)));
                for (int locCount = locInner.readUnsignedShort(); locCount > 0; locCount--) {
                    int locClass = locInner.readUnsignedShort();
                    int locOuter = locInner.readUnsignedShort();
                    int locName = locInner.readUnsignedShort();
                    locInner.readUnsignedShort();
                    if (locClass != 0 && locOuter != 0 && locName != 0) {
                        String locBinary = className(locClass, pool);
                        locEnclosing.put(locBinary, className(locOuter, pool));
                        locInnerNames.put(locBinary, utf8(locName, pool));
                    }
                }
                if (locInner.available() != 0) throw new IOException("Invalid InnerClasses attribute: " + path);
            } else {
                if (attribute.equals("PermittedSubclasses")) locSealed = true;
                if (attribute.equals("EnclosingMethod")) locLocal = true;
                in.skipNBytes(size);
            }
        }
        if (in.available() != 0) throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00718__TRAILING_JVM_CLASS_FILE_DATA, String.valueOf(path)));
        if (locLocal || !java.util.Collections.disjoint(parents, AIcDefsCodegenExternalContractIndex.JAVA_SDO_BASES))
            return java.util.List.of();
        boolean locEnum = (access & 0x4000) != 0;
        boolean locInterface = (access & INTERFACE) != 0;
        int locSeparator = symbol.lastIndexOf('.');
        if (locSeparator < 0) return java.util.List.of();
        String locSourceSymbol = sourceName(symbol, locEnclosing, locInnerNames);
        String locPackage = symbol.substring(0, locSeparator);
        var locParents = new LinkedHashSet<String>();
        for (String locParent : parents) locParents.add(sourceName(locParent, locEnclosing, locInnerNames));
        var locContracts = new java.util.ArrayList<Contract>();
        if (!locEnum && (!locInterface || !locSealed
                && annotations.keySet().stream().noneMatch(aName -> aName.startsWith("AIaDataObject"))
                && !parents.contains("eu.algites.lib.data.dataobject.AIiDataObject"))) {
            return java.util.List.of();
        }
        var locOwnContracts = aNaming.resolve("java", locPackage, locSourceSymbol.substring(locPackage.length() + 1),
                locEnum, locEnum ? Set.of() : Set.copyOf(locParents), locSourceSymbol, annotations);
        if (locOwnContracts.isEmpty()) return java.util.List.of();
        locContracts.addAll(locOwnContracts);
        return java.util.List.copyOf(locContracts);
    }

    /** Decode actual member classes, not dollar characters in legal identifiers. */
    private static String sourceName(String aBinary, Map<String, String> aEnclosing,
            Map<String, String> aInnerNames) {
        var locNames = new java.util.ArrayDeque<String>();
        var locSeen = new java.util.HashSet<String>();
        String locCurrent = aBinary;
        while (aEnclosing.containsKey(locCurrent)) {
            if (!locSeen.add(locCurrent)) throw new IllegalArgumentException("Cyclic InnerClasses metadata: " + aBinary);
            locNames.addFirst(aInnerNames.get(locCurrent));
            locCurrent = aEnclosing.get(locCurrent);
        }
        return locNames.isEmpty() ? locCurrent : locCurrent + "." + String.join(".", locNames);
    }

    /**
     * Retrieve an UTF8 constant with validated type.
     * @param index constant-pool index
     * @param pool previously parsed constant pool
     * @return decoded text
     * @throws IOException when the constant is invalid
     */
    private static String utf8(int index, Object[] pool) throws IOException {
        if (index <= 0 || index >= pool.length || !(pool[index] instanceof String value)) {
            throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00478__INVALID_UTF8_POOL_REFERENCE, String.valueOf(index)));
        }
        return value;
    }

    /**
     * Resolve a class constant to dotted binary class name.
     * @param index pool index for a CONSTANT_Class
     * @param pool constant pool
     * @return dotted class name
     * @throws IOException on invalid constant
     */
    private static String className(int index, Object[] pool) throws IOException {
        if (index <= 0 || index >= pool.length || !(pool[index] instanceof Integer offset)) {
            throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00479__INVALID_CLASS_POOL_REFERENCE, String.valueOf(index)));
        }
        return utf8(offset, pool).replace('/', '.');
    }

    /**
     * Skip all attributes on one field or method.
     * @param in class-file reader positioned at attributes_count
     * @throws IOException on malformed attributes
     */
    private static void skipAttributes(DataInputStream in) throws IOException {
        for (int i = in.readUnsignedShort(); i > 0; i--) {
            in.readUnsignedShort();
            int size = in.readInt();
            if (size < 0) throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00480__NEGATIVE_CLASS_FILE_ATTRIBUTE_SIZE));
            in.skipNBytes(size);
        }
    }

    /**
     * Read one JVM annotation including its named element values.
     * @param in annotation byte stream
     * @param pool parsed constant pool
     * @return descriptor and direct element values
     * @throws IOException for invalid annotation content
     */
    private static Map.Entry<String, Map<String, Object>> readAnnotation(
            DataInputStream in, Object[] pool) throws IOException {
        String descriptor = utf8(in.readUnsignedShort(), pool);
        Map<String, Object> values = new LinkedHashMap<>();
        for (int i = in.readUnsignedShort(); i > 0; i--) {
            String key = utf8(in.readUnsignedShort(), pool);
            values.put(key, readElement(in, pool));
        }
        return Map.entry(descriptor, values);
    }

    /**
     * Decode or skip a JVM annotation element without loading its type.
     * @param in annotation byte stream
     * @param pool parsed constant pool
     * @return scalar, enum member, nested map or array of elements
     * @throws IOException on an invalid tag
     */
    private static Object readElement(DataInputStream in, Object[] pool) throws IOException {
        int tag = in.readUnsignedByte();
        return switch (tag) {
            case 's' -> utf8(in.readUnsignedShort(), pool);
            case 'B', 'C', 'D', 'F', 'I', 'J', 'S', 'Z' -> {
                int slot = in.readUnsignedShort();
                yield slot > 0 && slot < pool.length ? pool[slot] : null;
            }
            case 'e' -> {
                in.readUnsignedShort(); // enum type descriptor
                yield utf8(in.readUnsignedShort(), pool);
            }
            case 'c' -> utf8(in.readUnsignedShort(), pool);
            case '@' -> readAnnotation(in, pool).getValue();
            case '[' -> {
                var values = new java.util.ArrayList<>();
                for (int j = in.readUnsignedShort(); j > 0; j--) {
                    values.add(readElement(in, pool));
                }
                yield values;
            }
            default -> throw new IOException(AIsCatalogDiagnostics.text(AIsDefsCodegenDiagnosticIds.Error.E00481__INVALID_ANNOTATION_ELEMENT_TAG, String.valueOf(tag)));
        };
    }
}
