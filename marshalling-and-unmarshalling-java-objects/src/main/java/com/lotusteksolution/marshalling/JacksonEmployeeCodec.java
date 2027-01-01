package com.lotusteksolution.marshalling;

import java.util.List;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

public class JacksonEmployeeCodec {

    // Jackson 3 JsonMapper is immutable and thread-safe: build once and share it.
    private static final JsonMapper MAPPER = JsonMapper.builder()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .build();

    // Jackson 3 ignores unknown JSON fields by default. Opt in to fail fast when schemas are strict.
    private static final JsonMapper STRICT_MAPPER = MAPPER.rebuild()
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    public String marshal(Employee employee) {
        return MAPPER.writeValueAsString(employee);
    }

    public Employee unmarshal(String json) {
        return MAPPER.readValue(json, Employee.class);
    }

    public Employee unmarshalStrict(String json) {
        return STRICT_MAPPER.readValue(json, Employee.class);
    }

    public List<Employee> unmarshalList(String json) {
        return MAPPER.readValue(json, new TypeReference<>() {});
    }
}
