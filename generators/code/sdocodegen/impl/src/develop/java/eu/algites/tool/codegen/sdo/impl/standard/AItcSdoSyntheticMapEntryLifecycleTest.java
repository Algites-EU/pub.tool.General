package eu.algites.tool.codegen.sdo.impl.standard;

import eu.algites.lib.data.dataobject.AIaDataObject;
import eu.algites.lib.data.dataobject.AIiDataObject;
import eu.algites.lib.data.dataobject.AIiVariantValue;
import eu.algites.lib.data.dataobject.binding.xml.AIaDataObjectXmlSchema;
import eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObject;
import eu.algites.lib.data.smartdataobject.impl.common.AIcVariantSmartDataObject;
import eu.algites.tool.codegen.common.AIxCodegenValidationException;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.tools.ToolProvider;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Exercise generated SDO map-entry state, independently of wire serialization. */
public final class AItcSdoSyntheticMapEntryLifecycleTest {
    @AIaDataObject
    public interface AIigMapEntry_1 extends AIiDataObject {
        String _getKey();
        AIiVariantValue _getValue();
    }

    @AIaDataObject
    public interface AIigMapHolder_1 extends AIiDataObject {
        @eu.algites.lib.data.dataobject.AIaDataObjectField()
        @eu.algites.lib.data.dataobject.AIaDataObjectListKeyDefinition(name="ByKey", fields={"Key"})
        eu.algites.lib.common.list.AIiMultiMappedList<? extends AIigMapEntry_1> getEntriesList();
    }

    @AIaDataObject
    @AIaDataObjectXmlSchema(namespace="https://example.org/map", namespaceLocalName="Entry")
    public interface AIigXmlMapEntry_1 extends AIigMapEntry_1 { }

    @Test
    public void generatedEntryRetainsSpecialState() throws Exception {
        var locResult = new AIcSdoCodegenService("common", "common", "common", "smoke", new AItcSdoXmlFieldProjectionTest.Names("input"), "smoke", new AItcSdoXmlFieldProjectionTest.Names("concrete")).generate(AIigMapEntry_1.class, "gd",
                new AItcSdoXmlFieldProjectionTest.Names("input"),
                new AItcSdoXmlFieldProjectionTest.Names("mutable"),
                new AItcSdoXmlFieldProjectionTest.Names("concrete"), "intf", "impl");
        var locHolderResult = new AIcSdoCodegenService("common", "common", "common", "smoke", new AItcSdoXmlFieldProjectionTest.Names("input"), "smoke", new AItcSdoXmlFieldProjectionTest.Names("concrete")).generate(AIigMapHolder_1.class, "gd",
                new AItcSdoXmlFieldProjectionTest.Names("input"),
                new AItcSdoXmlFieldProjectionTest.Names("mutable"),
                new AItcSdoXmlFieldProjectionTest.Names("concrete"), "intf", "impl");
        Path locRoot = Files.createTempDirectory("sdo-map-entry-");
        try {
            Path locClasses = Files.createDirectory(locRoot.resolve("classes"));
            var locArgs = new ArrayList<>(List.of("-proc:none", "-classpath",
                    System.getProperty("java.class.path"), "-d", locClasses.toString()));
            for (var locGenerated : List.of(locResult.mutableInterface(), locResult.implementation(),
                    locHolderResult.mutableInterface(), locHolderResult.implementation())) {
                Path locFile = locRoot.resolve(locGenerated.relativePath());
                Files.createDirectories(locFile.getParent());
                Files.writeString(locFile, locGenerated.source());
                locArgs.add(locFile.toString());
            }
            Assert.assertEquals(ToolProvider.getSystemJavaCompiler().run(null, null, null,
                    locArgs.toArray(String[]::new)), 0);
            try (var locLoader = new URLClassLoader(new java.net.URL[]{locClasses.toUri().toURL()},
                    getClass().getClassLoader())) {
                String locPackage = getClass().getPackageName();
                Class<?> locMutable = locLoader.loadClass(locPackage + ".intf." + locResult.mutableInterface().typeName());
                Class<?> locConcrete = locLoader.loadClass(locPackage + ".impl." + locResult.implementation().typeName());
                Assert.assertTrue(AIigMapEntry_1.class.isAssignableFrom(locMutable));
                var locValue = new AIcVariantSmartDataObject();
                locValue.setField("Name", "original");
                var locWrapped = new AIiVariantValue.ObjectValue(locValue);
                var locEntry = (AIcSmartDataObject<?, ?>) locConcrete.getConstructor(String.class, AIiVariantValue.class)
                        .newInstance("key", locWrapped);
                Assert.assertTrue(locMutable.isInstance(locEntry));
                var locRead = (AIigMapEntry_1) locEntry;
                Assert.assertEquals(locRead._getKey(), "key");
                Assert.assertSame(locRead._getValue(), locWrapped);
                Assert.assertTrue(locEntry.getRawValues().isEmpty());
                var locClone = (AIigMapEntry_1) locEntry.deepClone();
                Assert.assertEquals(locClone._getKey(), "key");
                var locClonedValue = ((AIiVariantValue.ObjectValue) locClone._getValue()).value();
                Assert.assertNotSame(locClonedValue, locValue);
                Assert.assertEquals(locClonedValue.getEffectiveValue("Name"), "original");
                var locProxy = (AIigMapEntry_1) locEntry.getReadOnlyProxy();
                Assert.assertEquals(locProxy._getKey(), "key");
                var locProjected = ((AIiVariantValue.ObjectValue) locProxy._getValue()).value();
                Assert.assertSame(locProjected, locValue.getReadOnlyProxy());
                locValue.setField("Name", "changed");
                Assert.assertEquals(locProjected.getEffectiveValue("Name"), "changed");
                Assert.assertEquals(locClonedValue.getEffectiveValue("Name"), "original");
                Class<?> locHolderType = locLoader.loadClass(locPackage + ".impl." + locHolderResult.implementation().typeName());
                var locHolder = (AIcSmartDataObject<?, ?>) locHolderType.getConstructor().newInstance();
                @SuppressWarnings("unchecked")
                var locEntries = (eu.algites.lib.common.list.AIiMultiMappedList<AIigMapEntry_1>)
                        ((AIigMapHolder_1) locHolder).getEntriesList();
                locEntries.add(locRead);
                Assert.assertSame(locEntries.getOneKeyMap().get("key").get(0), locRead);
                var locAssigned = (AIcSmartDataObject<?, ?>) locHolderType.getConstructor().newInstance();
                locAssigned.assignReferencesFrom(locHolder);
                Assert.assertSame(((AIigMapHolder_1) locAssigned).getEntriesList().get(0), locRead);
                var locMerged = (AIcSmartDataObject<?, ?>) locHolderType.getConstructor().newInstance();
                locMerged.mergeFromDeepCloneOf(locHolder, eu.algites.lib.data.smartdataobject.AIiSdoMergePolicy.standard());
                var locMergedEntry = ((AIigMapHolder_1) locMerged).getEntriesList().get(0);
                Assert.assertNotSame(locMergedEntry, locRead);
                Assert.assertEquals(locMergedEntry._getKey(), "key");
                Assert.assertEquals(((AIiVariantValue.ObjectValue) locMergedEntry._getValue()).value().getEffectiveValue("Name"), "changed");
            }
        } finally {
            try (var locPaths = Files.walk(locRoot)) {
                for (Path locPath : locPaths.sorted(Comparator.reverseOrder()).toList()) Files.delete(locPath);
            }
        }
    }

    /** Characterize the existing explicit XML restriction, not a new wire policy. */
    @Test
    public void xmlMapEntryRestrictionIsExplicit() {
        var locError = Assert.expectThrows(AIxCodegenValidationException.class,
                () -> new AIcSdoCodegenService("common", "common", "common", "smoke", new AItcSdoXmlFieldProjectionTest.Names("input"), "smoke", new AItcSdoXmlFieldProjectionTest.Names("concrete")).generate(AIigXmlMapEntry_1.class, "gd",
                        new AItcSdoXmlFieldProjectionTest.Names("input"),
                        new AItcSdoXmlFieldProjectionTest.Names("mutable"),
                        new AItcSdoXmlFieldProjectionTest.Names("concrete"), "intf", "impl"));
        Assert.assertEquals(locError.getDefinitionId(),
                AIsSdoCodegenDiagnosticIds.Error.E00139__VIRTUAL_JSON_YAML_MAP_ENTRY_KEYS_CANNOT_BE_XML);
    }
}
