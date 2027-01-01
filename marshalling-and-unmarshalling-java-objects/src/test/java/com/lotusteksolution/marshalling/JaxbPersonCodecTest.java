package com.lotusteksolution.marshalling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.UnmarshalException;
import java.io.StringReader;
import javax.xml.transform.stream.StreamSource;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;

class JaxbPersonCodecTest {

    private final JaxbPersonCodec codec = new JaxbPersonCodec();

    @Test
    void marshalsAndUnmarshalsPersonWithDateAndSkills() throws Exception {
        Person original = new Person(
                42L,
                "Maya Lin",
                31,
                LocalDate.of(2025, 6, 15),
                List.of("Java", "XML", "SQL"),
                "secret-token-999"
        );

        String xml = codec.marshal(original);

        String expectedXml = """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <person id="42">
                    <name>Maya Lin</name>
                    <age>31</age>
                    <joined-on>2025-06-15</joined-on>
                    <skills>
                        <skill>Java</skill>
                        <skill>XML</skill>
                        <skill>SQL</skill>
                    </skills>
                </person>""";
        assertEquals(expectedXml, xml.replace("\r\n", "\n").trim());
        assertFalse(xml.contains("secret-token-999"));

        Person restored = codec.unmarshal(xml);

        assertEquals(42L, restored.getId());
        assertEquals("Maya Lin", restored.getName());
        assertEquals(31, restored.getAge());
        assertEquals(LocalDate.of(2025, 6, 15), restored.getJoinedOn());
        assertEquals(List.of("Java", "XML", "SQL"), restored.getSkills());
        assertNull(restored.getInternalToken());
    }

    @Test
    void blocksXxeDoctypePayload() {
        String maliciousXml = """
                <?xml version="1.0" encoding="UTF-8"?>
                <!DOCTYPE person [
                  <!ENTITY leak SYSTEM "file:///etc/hosts">
                ]>
                <person id="1">
                  <name>&leak;</name>
                  <age>30</age>
                </person>
                """;

        assertThrows(UnmarshalException.class, () -> codec.unmarshal(maliciousXml));
    }

    @Test
    void failsToUnmarshalJavaRecordWithoutNoArgConstructor() throws Exception {
        JAXBContext recordContext = JAXBContext.newInstance(Employee.class);
        String xml = "<employee><id>1</id><name>Alice</name><salary>50000</salary></employee>";

        // JAXB 4 creates the context fine, then throws NoSuchMethodError at unmarshal time
        assertThrows(NoSuchMethodError.class, () ->
                recordContext.createUnmarshaller().unmarshal(new StreamSource(new StringReader(xml)), Employee.class));
    }

    @Test
    void handlesConcurrentCallsSafely() throws Exception {
        try (ExecutorService pool = Executors.newFixedThreadPool(8)) {
            List<Callable<Boolean>> tasks = new ArrayList<>();
            for (int i = 0; i < 40; i++) {
                int id = i;
                tasks.add(() -> {
                    Person input = new Person(
                            id,
                            "User-" + id,
                            20 + (id % 30),
                            LocalDate.of(2025, 1, 1).plusDays(id),
                            List.of("Java"),
                            "hidden"
                    );
                    String xml = codec.marshal(input);
                    Person output = codec.unmarshal(xml);
                    return output.getId() == id && ("User-" + id).equals(output.getName());
                });
            }

            for (Future<Boolean> future : pool.invokeAll(tasks)) {
                assertTrue(future.get());
            }
        }
    }
}
