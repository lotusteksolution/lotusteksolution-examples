package com.example.xpath;

import java.util.Iterator;
import java.util.Map;
import javax.xml.XMLConstants;
import javax.xml.namespace.NamespaceContext;

/** Maps the prefixes used in our XPath expressions to namespace URIs. */
public record Namespaces(Map<String, String> uriByPrefix) implements NamespaceContext {

    @Override
    public String getNamespaceURI(String prefix) {
        return uriByPrefix.getOrDefault(prefix, XMLConstants.NULL_NS_URI);
    }

    @Override
    public String getPrefix(String uri) {
        Iterator<String> prefixes = getPrefixes(uri);
        return prefixes.hasNext() ? prefixes.next() : null;
    }

    @Override
    public Iterator<String> getPrefixes(String uri) {
        return uriByPrefix.entrySet().stream()
                .filter(entry -> entry.getValue().equals(uri))
                .map(Map.Entry::getKey)
                .iterator();
    }
}
