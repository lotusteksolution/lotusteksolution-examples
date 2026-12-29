package com.example.demo;

import java.io.IOException;

import org.springframework.core.serializer.DefaultDeserializer;
import org.springframework.core.serializer.DefaultSerializer;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NoteController {

    private final DefaultSerializer serializer = new DefaultSerializer();

    // No class loader given: a library class decides which Note to load
    private final DefaultDeserializer broken = new DefaultDeserializer();

    // Our own class loader: always the same Note this controller uses
    private final DefaultDeserializer fixed =
            new DefaultDeserializer(NoteController.class.getClassLoader());

    @GetMapping("/note/broken")
    public String broken() throws IOException {
        return roundTrip(broken).text();
    }

    @GetMapping("/note/fixed")
    public String fixed() throws IOException {
        return roundTrip(fixed).text();
    }

    private Note roundTrip(DefaultDeserializer deserializer) throws IOException {
        byte[] bytes = serializer.serializeToByteArray(new Note("saved note"));
        return (Note) deserializer.deserializeFromByteArray(bytes);
    }
}
