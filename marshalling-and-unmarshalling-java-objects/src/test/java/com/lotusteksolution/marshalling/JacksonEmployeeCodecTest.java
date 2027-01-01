package com.lotusteksolution.marshalling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.exc.UnrecognizedPropertyException;

class JacksonEmployeeCodecTest {

    private final JacksonEmployeeCodec codec = new JacksonEmployeeCodec();

    @Test
    void marshalsAndUnmarshalsRecordWithLocalDate() {
        Employee original = new Employee(
                101L,
                "Alice Chen",
                95000.0,
                LocalDate.of(2026, 3, 15),
                "do-not-expose"
        );

        String json = codec.marshal(original);

        String expectedJson = """
                {
                  "employee_id" : 101,
                  "name" : "Alice Chen",
                  "salary" : 95000.0,
                  "hiredOn" : "2026-03-15"
                }""";
        assertEquals(expectedJson, json.replace("\r\n", "\n").trim());
        assertFalse(json.contains("do-not-expose"));

        Employee restored = codec.unmarshal(json);

        assertEquals(101L, restored.id());
        assertEquals("Alice Chen", restored.name());
        assertEquals(95000.0, restored.salary());
        assertEquals(LocalDate.of(2026, 3, 15), restored.hiredOn());
        assertNull(restored.internalNote());
    }

    @Test
    void unmarshalsJsonArrayIntoTypedList() {
        String json = """
                [
                  {"employee_id": 1, "name": "Alice Chen", "salary": 95000.0, "hiredOn": "2026-03-15"},
                  {"employee_id": 2, "name": "David Patel", "salary": 102000.0, "hiredOn": "2026-05-01"}
                ]
                """;

        List<Employee> employees = codec.unmarshalList(json);

        assertEquals(2, employees.size());
        assertEquals("Alice Chen", employees.get(0).name());
        assertEquals(LocalDate.of(2026, 5, 1), employees.get(1).hiredOn());
    }

    @Test
    void ignoresUnknownFieldsByDefaultButStrictMapperRejectsThem() {
        String jsonWithExtraField = """
                {
                  "employee_id": 7,
                  "name": "Priya Nair",
                  "salary": 110000.0,
                  "hiredOn": "2026-07-01",
                  "department": "Platform"
                }
                """;

        Employee lenient = codec.unmarshal(jsonWithExtraField);
        assertEquals("Priya Nair", lenient.name());

        assertThrows(UnrecognizedPropertyException.class, () -> codec.unmarshalStrict(jsonWithExtraField));
    }
}
