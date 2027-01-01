package com.lotusteksolution.marshalling;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import java.io.StringReader;
import java.io.StringWriter;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

public class JaxbPersonCodec {

    // JAXBContext is expensive to create and thread-safe: create it once and reuse it.
    private static final JAXBContext CONTEXT = createContext();

    private static JAXBContext createContext() {
        try {
            return JAXBContext.newInstance(Person.class);
        } catch (JAXBException e) {
            throw new IllegalStateException("Failed to initialize JAXBContext for Person", e);
        }
    }

    public String marshal(Person person) throws JAXBException {
        // Marshaller is NOT thread-safe: create a fresh instance per call.
        Marshaller marshaller = CONTEXT.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);

        StringWriter writer = new StringWriter();
        marshaller.marshal(person, writer);
        return writer.toString();
    }

    public Person unmarshal(String xml) throws JAXBException, XMLStreamException {
        XMLInputFactory factory = XMLInputFactory.newDefaultFactory();
        // Block DTDs and external entities to prevent XXE attacks.
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, Boolean.FALSE);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, Boolean.FALSE);
        factory.setXMLResolver((publicId, systemId, baseUri, namespace) -> {
            throw new XMLStreamException("External XML entities are not allowed");
        });

        XMLStreamReader reader = factory.createXMLStreamReader(new StringReader(xml));
        try {
            // Unmarshaller is NOT thread-safe: create a fresh instance per call.
            Unmarshaller unmarshaller = CONTEXT.createUnmarshaller();
            return unmarshaller.unmarshal(reader, Person.class).getValue();
        } finally {
            reader.close();
        }
    }
}
