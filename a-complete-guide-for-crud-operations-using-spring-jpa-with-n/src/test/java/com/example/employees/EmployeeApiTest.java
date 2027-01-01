package com.example.employees;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@SpringBootTest
@AutoConfigureMockMvc
@Import(PostgresConfig.class)
class EmployeeApiTest {

    private static final String BOB = """
            {"email": "bob@example.com", "name": "Bob", "department": "IT", "salary": 50000}
            """;

    @Autowired
    MockMvcTester mvc;

    @Autowired
    EmployeeRepository employees;

    long annId;

    @BeforeEach
    void onlyAnn() {
        employees.deleteAllInBatch();
        annId = employees.insert("ann@example.com", "Ann", "IT", new BigDecimal("50000"));
    }

    @Test
    void createReturnsTheNewEmployeeAndItsAddress() {
        MvcTestResult result = mvc.post().uri("/employees")
                .contentType(MediaType.APPLICATION_JSON).content(BOB).exchange();

        assertThat(result).hasStatus(201).bodyJson().extractingPath("$.name").isEqualTo("Bob");
        String location = result.getResponse().getHeader("Location");
        assertThat(mvc.get().uri(location)).hasStatusOk()
                .bodyJson().extractingPath("$.email").isEqualTo("bob@example.com");
    }

    @Test
    void duplicateEmailGetsA409() {
        mvc.post().uri("/employees").contentType(MediaType.APPLICATION_JSON).content(BOB).exchange();

        assertThat(mvc.post().uri("/employees")
                .contentType(MediaType.APPLICATION_JSON).content(BOB)).hasStatus(409);
    }

    @Test
    void putTwiceKeepsOneRow() {
        for (int i = 0; i < 2; i++) {
            assertThat(mvc.put().uri("/employees")
                    .contentType(MediaType.APPLICATION_JSON).content(BOB)).hasStatusOk();
        }
        assertThat(employees.count()).isEqualTo(2); // Ann and one Bob
    }

    @Test
    void listCanBeSortedByAllowedFieldsOnly() {
        assertThat(mvc.get().uri("/employees?department=IT&sort=createdAt")).hasStatusOk()
                .bodyJson().extractingPath("$[0].name").isEqualTo("Ann");
        assertThat(mvc.get().uri("/employees?department=IT&sort=password")).hasStatus(400);
    }

    @Test
    void topEarnersHasItsOwnUrl() {
        assertThat(mvc.get().uri("/employees/top-earners?top=1")).hasStatusOk()
                .bodyJson().extractingPath("$.total").isEqualTo(1);
    }

    @Test
    void salaryUpdateGives200Then409AndA404ForNobody() {
        assertThat(patchSalary(annId)).hasStatusOk().bodyJson().extractingPath("$.version").isEqualTo(1);
        assertThat(patchSalary(annId)).hasStatus(409);
        assertThat(patchSalary(-1)).hasStatus(404);
    }

    @Test
    void deleteGives204Then404() {
        assertThat(mvc.delete().uri("/employees/{id}", annId)).hasStatus(204);
        assertThat(mvc.delete().uri("/employees/{id}", annId)).hasStatus(404);
    }

    private MvcTestResult patchSalary(long id) {
        return mvc.patch().uri("/employees/{id}/salary", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"version\": 0, \"salary\": 60000}").exchange();
    }
}
