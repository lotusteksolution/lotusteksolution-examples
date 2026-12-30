package com.example.xpath;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import javax.xml.xpath.XPathNodes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

/** Each test pins down an XPath query that gives a wrong answer without throwing. */
class SilentFailuresTest {

    private final XPath xpath = XPathFactory.newDefaultInstance().newXPath();
    private Document doc;
    private Document nsDoc;

    @BeforeEach
    void setUp() throws Exception {
        doc = XmlLoader.loadResource("/library.xml");
        nsDoc = XmlLoader.loadResource("/library-ns.xml");
    }

    @Test
    void missingAndEmptyLookTheSameAsStrings() throws Exception {
        String missing = "/library/book[@id = '103']/published/@publisher";
        String empty = "/library/book[@id = '103']/@genre";

        assertEquals("", xpath.evaluate(missing, doc));
        assertEquals("", xpath.evaluate(empty, doc));

        assertNull(xpath.evaluateExpression(missing, doc, Node.class));
        assertNotNull(xpath.evaluateExpression(empty, doc, Node.class));
    }

    @Test
    void missingNumberBecomesZeroAsInteger() throws Exception {
        String missing = "/library/book[@id = '999']/published/@year";

        assertEquals(0, xpath.evaluateExpression(missing, doc, Integer.class));
        assertEquals(Double.NaN, xpath.evaluateExpression(missing, doc, Double.class));
    }

    @Test
    void leadingSlashesIgnoreTheContextNode() throws Exception {
        List<String> wrong = new ArrayList<>();
        List<String> right = new ArrayList<>();
        for (Node book : xpath.evaluateExpression("/library/book", doc, XPathNodes.class)) {
            wrong.add(xpath.evaluate("//author/lastName", book));
            right.add(xpath.evaluate("author/lastName", book));
        }

        assertEquals(List.of("Bloch", "Bloch", "Bloch"), wrong);
        assertEquals(List.of("Bloch", "Martin", "Hunt"), right);
    }

    @Test
    void positionCountsPerParent() throws Exception {
        assertEquals(3, xpath.evaluateExpression("//author[1]", doc, XPathNodes.class).size());
        assertEquals(1, xpath.evaluateExpression("(//author)[1]", doc, XPathNodes.class).size());
    }

    @Test
    void defaultNamespaceNeedsAPrefixInTheExpression() throws Exception {
        assertEquals("", xpath.evaluate("//book/title", nsDoc));

        xpath.setNamespaceContext(new Namespaces(Map.of(
                "lib", "https://example.com/library",
                "meta", "https://example.com/meta")));

        assertEquals("Effective Java", xpath.evaluate("//lib:book/lib:title", nsDoc));
        // Unprefixed attributes are in no namespace, so @id stays bare
        assertEquals("Clean Code", xpath.evaluate("//lib:book[@id = '102']/lib:title", nsDoc));
        assertEquals("", xpath.evaluate("//lib:book/@lib:id", nsDoc));
        // The file says m:language; only the URI has to match, not the prefix
        assertEquals("de", xpath.evaluate("//lib:book[@id = '102']/@meta:language", nsDoc));
    }

    @Test
    void sameQueryFlipsWithTheParserSetting() throws Exception {
        Document unaware;
        try (InputStream in = getClass().getResourceAsStream("/library-ns.xml")) {
            unaware = DocumentBuilderFactory.newDefaultInstance().newDocumentBuilder().parse(in);
        }

        assertEquals("Effective Java", xpath.evaluate("//book/title", unaware));
        assertEquals("", xpath.evaluate("//book/title", nsDoc));
    }

    @Test
    void concatenatedInputBreaksOrLeaks() throws Exception {
        String before = "/library/book[author/lastName = '";
        String after = "']/title";

        assertThrows(XPathExpressionException.class,
                () -> xpath.evaluate(before + "O'Reilly" + after, doc));
        assertEquals(3, xpath.evaluateExpression(
                before + "' or '1'='1" + after, doc, XPathNodes.class).size());
    }
}
