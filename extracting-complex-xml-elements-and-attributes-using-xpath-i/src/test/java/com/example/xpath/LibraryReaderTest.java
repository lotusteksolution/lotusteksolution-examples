package com.example.xpath;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.xml.sax.SAXParseException;

class LibraryReaderTest {

    private LibraryReader reader;

    @BeforeEach
    void setUp() throws Exception {
        reader = new LibraryReader(XmlLoader.loadResource("/library.xml"));
    }

    @Test
    void extractsElementsAndAttributes() throws Exception {
        assertEquals(List.of("Effective Java", "Clean Code", "The Pragmatic Programmer"),
                reader.titles());
        assertEquals(List.of("Effective Java", "The Pragmatic Programmer"),
                reader.titlesAfter2010());
        assertEquals(List.of("programming"), reader.genresByMartin());
        assertEquals(Optional.of("Addison-Wesley"), reader.publisherOf101());
    }

    @Test
    void mapsEveryBookToARecord() throws Exception {
        assertEquals(List.of(
                new Book("101", "Effective Java", 2018,
                        List.of("Joshua Bloch"), Optional.of("Addison-Wesley")),
                new Book("102", "Clean Code", 2008,
                        List.of("Robert Martin"), Optional.of("Prentice Hall")),
                new Book("103", "The Pragmatic Programmer", 2019,
                        List.of("Andrew Hunt", "David Thomas"), Optional.empty())),
                reader.books());
    }

    @Test
    void missingRequiredAttributeFailsLoudly() throws Exception {
        LibraryReader broken = new LibraryReader(
                XmlLoader.load(xml("<library><book><title>No id</title></book></library>")));

        IllegalStateException error = assertThrows(IllegalStateException.class, broken::books);
        assertEquals("XPath matched nothing: @id in <book>", error.getMessage());
    }

    @Test
    void variablesTreatQuotesAsData() throws Exception {
        assertEquals(List.of("The Pragmatic Programmer"), reader.titlesByAuthor("Thomas"));
        assertEquals(List.of(), reader.titlesByAuthor("O'Reilly"));
        assertEquals(List.of(), reader.titlesByAuthor("' or '1'='1"));
    }

    @Test
    void doctypeIsRejected() {
        String attack = """
                <!DOCTYPE library [<!ENTITY secret SYSTEM "file:///etc/passwd">]>
                <library><book id="1"><title>&secret;</title></book></library>
                """;
        assertThrows(SAXParseException.class, () -> XmlLoader.load(xml(attack)));
    }

    private static InputStream xml(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }
}
