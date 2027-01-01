package eu.algites.tool.codegen.profile.standardpostfix;

import eu.algites.lib.factory.cpdiscovery.AIaCategoryProviderFactory;
import eu.algites.lib.naming.convention.AIigCommonNamingConventions_1;
import eu.algites.lib.naming.convention.impl.standard.AIcNameConventionCatalogProviderFactory;
import eu.algites.lib.data.smartdataobject.impl.common.AIcSmartDataObjectBindingRegistry;
import eu.algites.lib.data.smartdataobject.impl.common.AIiSmartDataObjectBindingRegistry;
import eu.algites.tool.codegen.common.naming.AIigCodegenCommonNamingConventions_1;
import eu.algites.tool.codegen.common.naming.impl.*;
import eu.algites.tool.codegen.defs.naming.AIigDefscodegenNamingConventions_1;
import eu.algites.tool.codegen.defs.naming.impl.*;
import eu.algites.tool.codegen.sdo.naming.AIigSdocodegenNamingConventions_1;
import eu.algites.tool.codegen.sdo.naming.impl.*;
import java.net.URL;
import java.util.List;
import java.util.Objects;

/** Provides independent Common, Defs and SDO naming catalogs for each target language. */
@AIaCategoryProviderFactory(providerId = "standardpostfix", categories = {"java:commoncodegen", "java:defscodegen", "java:sdocodegen", "python:commoncodegen", "python:defscodegen", "python:sdocodegen"})
public final class AIcStandardPostfixCodegenNameConventionCatalogProviderFactory extends AIcNameConventionCatalogProviderFactory {
    @Override
    protected AIiSmartDataObjectBindingRegistry createBindingRegistry() {
        var locRegistry = (AIcSmartDataObjectBindingRegistry) super.createBindingRegistry();
        locRegistry.registerAll(List.of(
                AIcgdCodegenCommonNamingConventions_1.class,
                AIcgdCodegenCommonNamingConventionsPropertyCommonCodegenNameConventions_1.class,
                AIcgdCodegenCommonNamingConventionsPropertyNameConventions_1.class,
                AIcgdCommonCodegenNameConvention_1.class,
                AIcgdCommonCodegenNameConventionPropertyStructureNaming_1.class,
                AIcgdCommonCodegenStructureNamingRule_1.class,
                AIcgdCommonCodegenNameConventionPropertySchemaMetadataNaming_1.class,
                AIcgdCommonCodegenSchemaMetadataNamingRule_1.class,
                AIcgdDefscodegenNamingConventions_1.class,
                AIcgdDefscodegenNamingConventionsPropertyDefsCodegenNameConventions_1.class,
                AIcgdDefscodegenNamingConventionsPropertyNameConventions_1.class,
                AIcgdDefsCodegenNameConvention_1.class,
                AIcgdDefsCodegenNameConventionPropertyStructureNaming_1.class,
                AIcgdDefsCodegenStructureNamingRule_1.class,
                AIcgdSdocodegenNamingConventions_1.class,
                AIcgdSdocodegenNamingConventionsPropertySdoCodegenNameConventions_1.class,
                AIcgdSdocodegenNamingConventionsPropertyNameConventions_1.class,
                AIcgdSdoCodegenNameConvention_1.class,
                AIcgdSdoCodegenNameConventionPropertyStructureNaming_1.class,
                AIcgdSdoCodegenStructureNamingRule_1.class));
        return locRegistry;
    }

    @Override
    protected Class<? extends AIigCommonNamingConventions_1> getReadContract(String aCategory) {
        return switch (aCategory) {
            case "java:commoncodegen", "python:commoncodegen" -> AIigCodegenCommonNamingConventions_1.class;
            case "java:defscodegen", "python:defscodegen" -> AIigDefscodegenNamingConventions_1.class;
            case "java:sdocodegen", "python:sdocodegen" -> AIigSdocodegenNamingConventions_1.class;
            default -> throw new IllegalArgumentException(aCategory);
        };
    }

    @Override
    protected URL getCatalogSource(String aCategory) {
        String locResource = switch (aCategory) {
            case "java:commoncodegen" -> "standardpostfix-java-common-codegen-conventions.yml";
            case "java:defscodegen" -> "standardpostfix-java-defs-codegen-conventions.yml";
            case "java:sdocodegen" -> "standardpostfix-java-sdo-codegen-conventions.yml";
            case "python:commoncodegen" -> "standardpostfix-python-common-codegen-conventions.yml";
            case "python:defscodegen" -> "standardpostfix-python-defs-codegen-conventions.yml";
            case "python:sdocodegen" -> "standardpostfix-python-sdo-codegen-conventions.yml";
            default -> throw new IllegalArgumentException(aCategory);
        };
        return Objects.requireNonNull(getClass().getResource("/eu/algites/lib/naming/convention/sourcecode/" + locResource), locResource);
    }
}
