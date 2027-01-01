package com.example.employees;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
class CrudSqlTest {

    @Autowired EmployeeRepository employees;
    @Autowired TransactionTemplate transaction;
    @Autowired SqlRecorder sql;

    Long aliceId;

    @BeforeEach
    void startWithAlice() {
        employees.deleteAllInBatch();
        aliceId = employees.save(new Employee("Alice", "HR", new BigDecimal("50000"))).getId();
        sql.clear();
    }

    @Test
    void createRunsOneInsert() {
        employees.save(new Employee("Bob", "HR", new BigDecimal("48000")));

        assertThat(sql.verbs()).containsExactly("insert");
    }

    @Test
    void readRunsOneSelect() {
        employees.findByDepartmentOrderByName("HR");

        assertThat(sql.verbs()).containsExactly("select");
    }

    @Test
    void updateInsideATransactionNeedsNoSave() {
        transaction.executeWithoutResult(tx -> {
            Employee alice = employees.findById(aliceId).orElseThrow();
            alice.setSalary(new BigDecimal("60000"));
        });

        assertThat(sql.verbs()).containsExactly("select", "update");
        assertThat(salaryOfAlice()).isEqualByComparingTo("60000");
    }

    @Test
    void updateWritesEveryColumnNotJustTheSalary() {
        transaction.executeWithoutResult(tx ->
                employees.findById(aliceId).orElseThrow().setSalary(new BigDecimal("60000")));

        assertThat(sql.statements().get(1))
                .contains("name=?", "department=?", "salary=?", "version=?");
    }

    @Test
    void versionOnlyGoesUpAfterTheFlush() {
        transaction.executeWithoutResult(tx -> {
            Employee alice = employees.findById(aliceId).orElseThrow();
            alice.setSalary(new BigDecimal("60000"));
            assertThat(alice.getVersion()).isEqualTo(0);

            employees.flush();
            assertThat(alice.getVersion()).isEqualTo(1);
        });
    }

    @Test
    void updateWithoutATransactionSelectsTwice() {
        Employee alice = employees.findById(aliceId).orElseThrow();
        alice.setSalary(new BigDecimal("60000"));
        employees.save(alice);

        assertThat(sql.verbs()).containsExactly("select", "select", "update");
    }

    @Test
    void updateWithoutTransactionOrSaveIsSilentlyLost() {
        Employee alice = employees.findById(aliceId).orElseThrow();
        alice.setSalary(new BigDecimal("60000"));

        assertThat(sql.verbs()).containsExactly("select");
        assertThat(salaryOfAlice()).isEqualByComparingTo("50000");
    }

    @Test
    void deleteByIdSelectsFirst() {
        employees.deleteById(aliceId);

        assertThat(sql.verbs()).containsExactly("select", "delete");
    }

    @Test
    void deleteByIdIgnoresAMissingId() {
        assertThatCode(() -> employees.deleteById(-1L)).doesNotThrowAnyException();

        assertThat(sql.verbs()).containsExactly("select");
    }

    @Test
    void derivedDeleteRunsOneDeletePerRow() {
        employees.save(new Employee("Bob", "HR", new BigDecimal("48000")));
        employees.save(new Employee("Carol", "HR", new BigDecimal("52000")));
        sql.clear();

        employees.deleteByDepartment("HR");

        assertThat(sql.verbs()).containsExactly("select", "delete", "delete", "delete");
    }

    @Test
    void versionStopsTwoOverlappingTransactions() {
        assertThatThrownBy(() -> transaction.executeWithoutResult(first -> {
            Employee alice = employees.findById(aliceId).orElseThrow();
            changeSalaryInAnotherTransaction("60000");
            alice.setSalary(new BigDecimal("55000"));
        })).isInstanceOf(ObjectOptimisticLockingFailureException.class);

        assertThat(salaryOfAlice()).isEqualByComparingTo("60000");
    }

    private void changeSalaryInAnotherTransaction(String salary) {
        Thread other = new Thread(() -> transaction.executeWithoutResult(tx ->
                employees.findById(aliceId).orElseThrow().setSalary(new BigDecimal(salary))));
        other.start();
        try {
            other.join();
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

    private BigDecimal salaryOfAlice() {
        return employees.findById(aliceId).orElseThrow().getSalary();
    }
}
