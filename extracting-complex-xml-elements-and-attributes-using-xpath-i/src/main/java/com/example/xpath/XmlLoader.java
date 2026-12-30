package com.example.xpath;

import java.io.IOException;
import java.io.InputStream;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

public final class XmlLoader {

    private XmlLoader() {
    }

    public static Document load(InputStream in)
            throws ParserConfigurationException, IOException, SAXException {
        // Namespace-aware from the start (Java 13+)
        DocumentBuilderFactory factory = DocumentBuilderFactory.newDefaultNSInstance();
        // Any <!DOCTYPE> is rejected, which shuts the door on XXE
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        return factory.newDocumentBuilder().parse(in);
    }

    public static Document loadResource(String name)
            throws ParserConfigurationException, IOException, SAXException {
        try (InputStream in = XmlLoader.class.getResourceAsStream(name)) {
            if (in == null) {
                throw new IOException("Not on the classpath: " + name);
            }
            return load(in);
        }
    }
}
