package com.example.modifying;

import jakarta.persistence.TransactionRequiredException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// No @Transactional here: every service call commits or rolls back for real.
@SpringBootTest
@AutoConfigureMockMvc
class EmployeeServiceTest {

    @Autowired EmployeeService service;
    @Autowired SelfInvokingService selfInvoking;
    @Autowired EmployeeRepository employees;
    @Autowired DepartmentRepository departments;
    @Autowired MockMvc mvc;

    Department department;
    Employee employee;

    @BeforeEach
    void setUp() {
        department = departments.save(new Department("Sales", new BigDecimal("60000.00")));
        employee = employees.save(new Employee("Tomas", department, new BigDecimal("50000.00")));
    }

    @Test
    void raiseThatFitsIsCommittedTogetherWithTheBudget() {
        int rows = service.raiseDepartment(department.getId(), new BigDecimal("1.10"), new BigDecimal("70000.00"));

        assertThat(rows).isEqualTo(1);
        assertThat(salary()).isEqualByComparingTo("55000.00");
        assertThat(budget()).isEqualByComparingTo("70000.00");
    }

    @Test
    void raiseThatBreaksTheBudgetRollsEverythingBack() {
        assertThatThrownBy(() -> service.raiseDepartment(
                department.getId(), new BigDecimal("2.00"), new BigDecimal("70000.00")))
                .isInstanceOf(BudgetExceededException.class);

        assertThat(salary()).isEqualByComparingTo("50000.00");
        assertThat(budget()).isEqualByComparingTo("60000.00");
    }

    @Test
    void selfInvocationSkipsTheTransaction() {
        assertThatThrownBy(() -> selfInvoking.update(employee.getId(), new BigDecimal("1.00")))
                .hasCauseInstanceOf(TransactionRequiredException.class);
    }

    @Test
    void bumpingTheVersionProtectsAgainstLostUpdates() {
        Employee openInAnotherTab = employees.findById(employee.getId()).orElseThrow();
        service.updateSalary(employee.getId(), new BigDecimal("75000.00"));

        openInAnotherTab.setSalary(new BigDecimal("51000.00"));

        assertThatThrownBy(() -> employees.save(openInAnotherTab))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);
        assertThat(salary()).isEqualByComparingTo("75000.00");
    }

    @Test
    void patchReturnsTheNewSalary() throws Exception {
        mvc.perform(patch("/employees/{id}/salary", employee.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"salary\": 75000}"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"id\":" + employee.getId()
                        + ",\"name\":\"Tomas\",\"salary\":75000.00,\"version\":1}"));
    }

    @Test
    void unknownIdIs404AndNegativeSalaryIs400() throws Exception {
        mvc.perform(delete("/employees/{id}", 999_999)).andExpect(status().isNotFound());
        mvc.perform(patch("/employees/{id}/salary", employee.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"salary\": -1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteRemovesTheRow() throws Exception {
        mvc.perform(delete("/employees/{id}", employee.getId())).andExpect(status().isNoContent());
        assertThat(employees.existsById(employee.getId())).isFalse();
    }

    private BigDecimal salary() {
        return employees.findById(employee.getId()).orElseThrow().getSalary();
    }

    private BigDecimal budget() {
        return departments.findById(department.getId()).orElseThrow().getSalaryBudget();
    }
}
