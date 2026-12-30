package com.example.xpath;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import javax.xml.xpath.XPathNodes;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

/** Not thread-safe, because XPath and DOM are not: create one reader per document and thread. */
public final class LibraryReader {

    private final Document doc;
    private final XPath xpath = XPathFactory.newDefaultInstance().newXPath();

    public LibraryReader(Document doc) {
        this.doc = doc;
    }

    // 1. Text of many elements
    public List<String> titles() throws XPathExpressionException {
        return values(xpath, "/library/book/title", doc);
    }

    // 2. Filter on a child's attribute, compared as a number
    public List<String> titlesAfter2010() throws XPathExpressionException {
        return values(xpath, "/library/book[published/@year > 2010]/title", doc);
    }

    // 3. Filter on a nested element, return an attribute
    public List<String> genresByMartin() throws XPathExpressionException {
        return values(xpath, "/library/book[author/lastName = 'Martin']/@genre", doc);
    }

    // 4. One attribute that may not be there
    public Optional<String> publisherOf101() throws XPathExpressionException {
        return optional("/library/book[@id = '101']/published/@publisher", doc);
    }

    // 5. User input goes in as a variable, never by concatenation
    public List<String> titlesByAuthor(String lastName) throws XPathExpressionException {
        XPath query = XPathFactory.newDefaultInstance().newXPath();
        query.setXPathVariableResolver(
                name -> "lastName".equals(name.getLocalPart()) ? lastName : null);
        return values(query, "/library/book[author/lastName = $lastName]/title", doc);
    }

    // 6. Whole records: every inner path is relative to the current <book>
    public List<Book> books() throws XPathExpressionException {
        List<Book> books = new ArrayList<>();
        for (Node book : xpath.evaluateExpression("/library/book", doc, XPathNodes.class)) {
            List<String> authors = new ArrayList<>();
            for (Node author : xpath.evaluateExpression("author", book, XPathNodes.class)) {
                authors.add(xpath.evaluate("concat(firstName, ' ', lastName)", author));
            }
            books.add(new Book(
                    required("@id", book),
                    required("title", book),
                    Integer.parseInt(required("published/@year", book)),
                    List.copyOf(authors),
                    optional("published/@publisher", book)));
        }
        return books;
    }

    private static List<String> values(XPath xpath, String expression, Node context)
            throws XPathExpressionException {
        List<String> values = new ArrayList<>();
        for (Node node : xpath.evaluateExpression(expression, context, XPathNodes.class)) {
            values.add(node.getTextContent());
        }
        return values;
    }

    /** Empty when nothing matched; Optional.of("") when the match exists but is blank. */
    private Optional<String> optional(String expression, Node context)
            throws XPathExpressionException {
        Node node = xpath.evaluateExpression(expression, context, Node.class);
        return Optional.ofNullable(node).map(Node::getTextContent);
    }

    private String required(String expression, Node context) throws XPathExpressionException {
        return optional(expression, context).orElseThrow(() -> new IllegalStateException(
                "XPath matched nothing: " + expression + " in <" + context.getNodeName() + ">"));
    }
}
