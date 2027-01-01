package com.example.employees;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@SpringBootTest
@AutoConfigureMockMvc
class EmployeeApiTest {

    @Autowired MockMvcTester mvc;
    @Autowired EmployeeRepository employees;

    Long aliceId;

    @BeforeEach
    void startWithAlice() {
        employees.deleteAllInBatch();
        aliceId = employees.save(new Employee("Alice", "HR", new BigDecimal("50000"))).getId();
    }

    @Test
    void createsAnEmployee() {
        MvcTestResult result = mvc.post().uri("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "Bob", "department": "IT", "salary": 48000}
                        """)
                .exchange();

        assertThat(result).hasStatus(201).containsHeader("Location");
        assertThat(result).bodyJson().extractingPath("$.version").isEqualTo(0);
        assertThat(employees.count()).isEqualTo(2);
    }

    @Test
    void rejectsAnEmployeeWithoutASalary() {
        assertThat(mvc.post().uri("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "Bob", "department": "IT"}
                        """))
                .hasStatus(400);
    }

    @Test
    void readsOneEmployeeAndADepartment() {
        assertThat(mvc.get().uri("/employees/{id}", aliceId))
                .hasStatusOk().bodyJson().extractingPath("$.name").isEqualTo("Alice");
        assertThat(mvc.get().uri("/employees?department=HR"))
                .hasStatusOk().bodyJson().extractingPath("$.length()").isEqualTo(1);
    }

    @Test
    void secondEditorGetsA409InsteadOfErasingTheFirstEdit() {
        // Both editors opened Alice while she was at version 0
        assertThat(put(0, "HR", 60000)).hasStatusOk()
                .bodyJson().extractingPath("$.version").isEqualTo(1);
        assertThat(put(0, "Finance", 50000)).hasStatus(409);

        Employee alice = employees.findById(aliceId).orElseThrow();
        assertThat(alice.getSalary()).isEqualByComparingTo("60000");
        assertThat(alice.getDepartment()).isEqualTo("HR");
    }

    @Test
    void deletesOnceThenReturns404() {
        assertThat(mvc.delete().uri("/employees/{id}", aliceId)).hasStatus(204);
        assertThat(mvc.delete().uri("/employees/{id}", aliceId)).hasStatus(404);
        assertThat(mvc.get().uri("/employees/{id}", aliceId)).hasStatus(404);
    }

    private MvcTestResult put(long version, String department, int salary) {
        return mvc.put().uri("/employees/{id}", aliceId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"version": %d, "name": "Alice", "department": "%s", "salary": %d}
                        """.formatted(version, department, salary))
                .exchange();
    }
}
