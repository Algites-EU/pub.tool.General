package eu.algites.tool.codegen.defs.impl.standard;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.InputStream;
import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.SchemaFactory;
import org.w3c.dom.bootstrap.DOMImplementationRegistry;
import org.w3c.dom.ls.DOMImplementationLS;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Checks the shared resource artifact independently of checkout paths. */
public final class AItcReferenceTestdataTest {
    private static InputStream resource(String aName) {
        var locStream = AItcReferenceTestdataTest.class.getResourceAsStream(
                "/eu/algites/tool/codegen/testdata/" + aName);
        Assert.assertNotNull(locStream, aName);
        return locStream;
    }

    @Test
    public void equivalentJsonAndYamlDocuments() throws Exception {
        try (var locJson = resource("reference.json"); var locYaml = resource("reference.yml")) {
            Assert.assertEquals(new ObjectMapper().readTree(locJson),
                    new ObjectMapper(new YAMLFactory()).readTree(locYaml));
        }
    }

    private static InputStream variantWireSchema() {
        var locStream = AItcReferenceTestdataTest.class.getResourceAsStream(
                "/eu/algites/lib/data/smartdataobject/impl/format/xml/variant-value_1.xsd");
        Assert.assertNotNull(locStream);
        return locStream;
    }

    @Test
    public void schemaValidXmlDocument() throws Exception {
        var locFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        locFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        locFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        var locDom = (DOMImplementationLS) DOMImplementationRegistry.newInstance().getDOMImplementation("LS");
        locFactory.setResourceResolver((aType, aNamespace, aPublicId, aSystemId, aBaseUri) -> {
            if (!"https://defs.dev.algites.eu/api/xmldefs/eu/algites/lib/data/smartdataobject/impl/format/xml/variant-value_1.xsd".equals(aNamespace) || !"variant-value_1.xsd".equals(aSystemId))
                throw new IllegalArgumentException("Unexpected external schema: " + aSystemId);
            var locInput = locDom.createLSInput();
            locInput.setByteStream(variantWireSchema());
            locInput.setSystemId(aSystemId);
            return locInput;
        });
        try (var locXsd = resource("codegen-reference_1.xsd");
             var locXml = resource("reference.xml")) {
            locFactory.newSchema(new StreamSource(locXsd)).newValidator().validate(new StreamSource(locXml));
        }
        try (var locXsd = variantWireSchema(); var locXml = resource("reference-variant.xml")) {
            locFactory.newSchema(new StreamSource(locXsd)).newValidator().validate(new StreamSource(locXml));
        }
    }
}
