package eu.algites.tool.codegen.sdo.impl.standard;

import org.testng.annotations.Test;
import eu.algites.lib.data.dataobject.*;
import eu.algites.lib.data.dataobject.xmldefs.*;
import eu.algites.lib.naming.convention.*;
import eu.algites.tool.codegen.sdo.impl.standard.*;
import java.util.*;
import java.util.regex.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.net.URLClassLoader;
import javax.tools.ToolProvider;
import org.testng.Assert;

/**
 * Regression for inherited schema-neutral getters and XML-specific covariant
 * projections. The generator now preserves XML binding annotations on the
 * mutable contract, while the XML format provider resolves nested implementations
 * through the purpose-scoped binding registry instead of static nested-type tables.
 *
 * @author linhart1
 */
public final class AItcSdoXmlFieldProjectionTest {
  /** Neutral metadata referenced by the parent but not XML-mapped. */
  @AIaDataObject public interface AIigSourceBindings_1 extends AIiDataObject {}
  /** Neutral nested child contract. */
  @AIaDataObject public interface AIigChild_1 extends AIiDataObject {
    /** @return neutral child name */
    @AIaDataObjectField String getName();
  }
  /** A shared DataObject with XML wire metadata on its own neutral getters. */
  @AIaDataObject(schemaPathPrefix = "smoke", schemaName = "container", typeName = "Container")
  @AIaDataObjectXmlSchema(namespace="urn:smoke",namespaceLocalName="Container", schemaLocation="schemas/container.xsd")
  public interface AIigContainer_1 extends AIiDataObject {
    /** @return metadata bindings, which are deliberately not XML-mapped */
    @AIaDataObjectField AIigSourceBindings_1 getSourceBindings();
    /** @return nested child with XML field metadata */
    @AIaDataObjectField
    @AIaDataObjectFieldXmlSchema(namespaceLocalName="Child")
    AIigChild_1 getChild();
  }
  /** Independent neutral subclass adding XML metadata to an inherited getter. */
  @AIaDataObject
  @AIaDataObjectXmlSchema(namespace="urn:smoke",namespaceLocalName="Derived")
  public interface AIigDerived_1 extends AIigContainer_1 {
    /** {@inheritDoc} */
    @Override @AIaDataObjectFieldXmlSchema(namespaceLocalName="SourceBindings")
    AIigSourceBindings_1 getSourceBindings();
  }
  /** Deterministic naming adapter isolating XML wire semantics from catalogs. */
  static final class Names implements AIiNameConventionCatalog {
        @Override public String convertIdentifierByDeclaredStyle(String aValue, String aSource, String aTarget) {
            if (aSource.equals(aTarget)) return aValue;
            if (!"upper_camel_case_1".equals(aSource) || !"lower_kebab_case_1".equals(aTarget))
                throw new IllegalArgumentException("Unsupported test identifier conversion: " + aSource + " -> " + aTarget);
            return aValue.replaceAll("([A-Z]+)([A-Z][a-z])", "$1-$2")
                    .replaceAll("([a-z0-9])([A-Z])", "$1-$2").toLowerCase(java.util.Locale.ROOT);
        }

    private final String mode;
    /** @param mode generated name family */
    Names(String mode) { this.mode=mode; }
    public Set<String> names() {return Set.of("common","xmldefs");}
    public String selectedApplicationRole(String aApplicationRole) {return aApplicationRole.startsWith("xmldefs") ? "xmldefs" : aApplicationRole.startsWith("common") ? "common" : aApplicationRole;}
    public String generatedMethodProfile() {return "smoke";}
    public String generatedMethodReference(String aStructuralRole) {
      return switch (aStructuralRole) {
        case "read_only_proxy_class", "generic_field_type_parameter_name",
             "generic_list_item_type_parameter_name", "raw_getter", "raw_presence_checker_method",
             "raw_unsetter", "raw_empty_setter", "raw_empty_checker_method" -> aStructuralRole;
        default -> null;
      };
    }
    public String generatedMethodLiteral(String aStructuralRole) {return switch(aStructuralRole) {
      case "multi_mapped_list_key_synthetic_getter" -> "_getKey";
      case "multi_mapped_list_value_synthetic_getter" -> "_getValue";
      default -> "";};}
    public String identifierConvention(String aProfile,String aStructuralRole) {return "upper_camel_case_1";}
    public boolean matches(String aProfile,String aStructuralRole,String value) {return true;}
    public Map<String,AIiNameComponentValue> parse(String aProfile,String aStructuralRole,String source) {
      if (aStructuralRole.equals("standard_getter"))
        return AIiNameComponentValue.singleValues(Map.of("identifier",source.replaceFirst("^(get|is)",""),"version","1"));
      if (!aStructuralRole.equals("type_name")) throw new IllegalArgumentException("parse "+aStructuralRole);
      String locPrefix = switch (mode) {
        case "mutable" -> "AIigd";
        case "concrete" -> "AIcgd";
        default -> "AIig";
      };
      Matcher m=Pattern.compile(Pattern.quote(locPrefix)+"([A-Za-z0-9]+)_([0-9]+)").matcher(source);
      if (!m.matches()) throw new IllegalArgumentException("bad name: "+source+" / "+aProfile);
      return AIiNameComponentValue.singleValues(Map.of("identifier",m.group(1),"version",m.group(2)));
    }
    public String format(String aProfile,String aStructuralRole,Map<String,AIiNameComponentValue> vars,String from) {
      String id=AIiNameComponentValue.singleValueOrNull(vars, "identifier"),
          version=Objects.requireNonNullElse(AIiNameComponentValue.singleValueOrNull(vars, "version"), "1");
      String prefix="";
      return switch(aStructuralRole){
        case "type_name" -> (mode.equals("mutable")?"AIigd":"AIcgd")+prefix+id+"_"+version;
        case "file_name_stem" -> (mode.equals("mutable")?"AIigd":"AIcgd")+prefix+id+"_"+version;
        case "file_name_suffix" -> ".java";
        case "standard_getter" -> "get"+id;
        case "standard_setter" -> "set"+id;
        case "method_parameter_name" -> "a"+id;
        case "read_only_proxy_class" -> id + "ReadOnlyProxy";
        case "generic_field_type_parameter_name" -> "T" + id;
        case "generic_list_item_type_parameter_name" -> "T" + id + "Item";
        case "raw_getter" -> "_getRaw_"+id;
        case "raw_presence_checker_method" -> "_isPresent_"+id;
        case "raw_unsetter" -> "_unset_"+id;
        case "raw_empty_setter" -> "_setEmpty_"+id;
        case "raw_empty_checker_method" -> "_isEmpty_"+id;
        default -> throw new IllegalArgumentException("format "+aStructuralRole);
      };
    }
  }
  /** Check independently annotated XML wire metadata on neutral Java contracts. */
  @Test
  public void explicitXmlFieldsOnly() throws Exception {
    var locGenerator = new AIcSdoCodegenService();
    Path locTemp = Files.createTempDirectory("sdo-xml-projection-");
    try {
      Path locClasses = Files.createDirectory(locTemp.resolve("classes"));
      var locArgs = new ArrayList<String>(List.of("-proc:none", "-encoding", "UTF-8",
          "-classpath", System.getProperty("java.class.path"), "-d", locClasses.toString()));
      var locMutableNames = new HashMap<Class<?>, String>();
      for (Class<?> locRead : List.of(AIigSourceBindings_1.class, AIigChild_1.class,
          AIigContainer_1.class, AIigDerived_1.class)) {
        Assert.assertTrue(AIcSdoCodegenService.isSdoInput(locRead));
        var locResult = locGenerator.generate(locRead, "gd", new Names("input"),
            new Names("mutable"), new Names("concrete"), "intf", "impl");
        locMutableNames.put(locRead, locRead.getPackageName() + ".intf."
            + locResult.mutableInterface().typeName());
        for (var locSource : List.of(locResult.mutableInterface(), locResult.implementation())) {
          Path locFile = locTemp.resolve(locSource.relativePath());
          Files.createDirectories(locFile.getParent());
          Files.writeString(locFile, locSource.source());
          locArgs.add(locFile.toString());
        }
      }
      Assert.assertEquals(ToolProvider.getSystemJavaCompiler().run(null, null, null,
          locArgs.toArray(String[]::new)), 0, "Generated SDO hierarchy must compile");
      try (var locLoader = new URLClassLoader(new java.net.URL[]{locClasses.toUri().toURL()},
          getClass().getClassLoader())) {
        Class<?> locContainer = locLoader.loadClass(locMutableNames.get(AIigContainer_1.class));
        Class<?> locDerived = locLoader.loadClass(locMutableNames.get(AIigDerived_1.class));
        var locMetadata = locContainer.getDeclaredAnnotation(AIaDataObject.class);
        Assert.assertEquals(locMetadata.schemaPathPrefix(), "smoke");
        Assert.assertEquals(locMetadata.schemaName(), "");
        Assert.assertEquals(locMetadata.typeName(), "");
        Assert.assertEquals(locContainer.getDeclaredAnnotation(AIaDataObjectXmlSchema.class).schemaLocation(),
            "schemas/container.xsd");
        var locChild = locContainer.getMethod("getChild").getAnnotation(AIaDataObjectFieldXmlSchema.class);
        Assert.assertNotNull(locChild);
        Assert.assertEquals(locChild.namespaceLocalName(), "Child");
        Assert.assertNull(locContainer.getMethod("getSourceBindings")
            .getAnnotation(AIaDataObjectFieldXmlSchema.class));
        var locBindings = locDerived.getMethod("getSourceBindings")
            .getAnnotation(AIaDataObjectFieldXmlSchema.class);
        Assert.assertNotNull(locBindings);
        Assert.assertEquals(locBindings.namespaceLocalName(), "SourceBindings");
      }
    } finally {
      try (var locPaths = Files.walk(locTemp)) {
        for (Path locPath : locPaths.sorted(Comparator.reverseOrder()).toList())
          Files.deleteIfExists(locPath);
      }
    }
  }
}
