package com.example.logging;

import java.util.Collection;
import java.util.UUID;

import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.Version;
import tools.jackson.databind.AnnotationIntrospector;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.cfg.MapperConfig;
import tools.jackson.databind.introspect.Annotated;
import tools.jackson.databind.introspect.NopAnnotationIntrospector;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.ser.std.StdSerializer;

/** Turns a method argument or result into text that is safe to log. */
@Component
public class LogValues {

    static final String MASK = "***";
    private static final int MAX_LENGTH = 500;
    private static final String APP_PACKAGE = "com.example.";

    private final JsonMapper logMapper;

    public LogValues(JsonMapper appMapper) {
        // A copy, so masking never changes the JSON your API returns
        AnnotationIntrospector current = appMapper.serializationConfig().getAnnotationIntrospector();
        this.logMapper = appMapper.rebuild()
                .annotationIntrospector(AnnotationIntrospector.pair(new MaskedIntrospector(), current))
                .build();
    }

    public String describe(Object value) {
        if (value == null) {
            return "null";
        }
        String type = value.getClass().getSimpleName();
        if (value instanceof Collection<?> items) {
            return type + "(size=" + items.size() + ")";
        }
        if (!isSafeToSerialize(value)) {
            return type;
        }
        try {
            String json = logMapper.writeValueAsString(value);
            return json.length() <= MAX_LENGTH ? json : json.substring(0, MAX_LENGTH) + "...(cut)";
        } catch (JacksonException e) {
            return type + "(not serializable)";
        }
    }

    // Requests, streams and uploaded files are logged by type name only
    private boolean isSafeToSerialize(Object value) {
        return value instanceof CharSequence || value instanceof Number || value instanceof Boolean
                || value instanceof Enum<?> || value instanceof UUID
                || value.getClass().getName().startsWith(APP_PACKAGE);
    }

    private static class MaskedIntrospector extends NopAnnotationIntrospector {

        @Override
        public Object findSerializer(MapperConfig<?> config, Annotated property) {
            return property.hasAnnotation(Masked.class) ? new MaskSerializer() : null;
        }

        @Override
        public Version version() {
            return Version.unknownVersion();
        }
    }

    private static class MaskSerializer extends StdSerializer<Object> {

        MaskSerializer() {
            super(Object.class);
        }

        @Override
        public void serialize(Object value, JsonGenerator json, SerializationContext context) {
            json.writeString(MASK);
        }
    }
}
