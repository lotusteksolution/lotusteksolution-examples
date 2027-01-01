package com.example.employees;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.dao.InvalidDataAccessResourceUsageException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
@Import(PostgresConfig.class)
class NativeQueryTest {

    private static final BigDecimal SALARY = new BigDecimal("50000");

    @Autowired
    EmployeeRepository employees;

    @Autowired
    BrokenRepository broken;

    @Autowired
    TransactionTemplate transaction;

    @BeforeEach
    void emptyTable() {
        employees.deleteAllInBatch();
    }

    @Test
    void modifyingInsertReturnsTheRowCountNotTheId() {
        int first = broken.createEmployee("ann@example.com", "Ann", "IT", SALARY);
        int second = broken.createEmployee("bob@example.com", "Bob", "IT", SALARY);

        assertThat(first).isEqualTo(1);
        assertThat(second).isEqualTo(1); // not 2!
    }

    @Test
    void insertReturningGivesTheRealId() {
        long ann = employees.insert("ann@example.com", "Ann", "IT", SALARY);
        long bob = employees.insert("bob@example.com", "Bob", "IT", SALARY);

        assertThat(bob).isNotEqualTo(ann);
        assertThat(employees.findById(ann).orElseThrow().getName()).isEqualTo("Ann");
        assertThat(employees.findById(bob).orElseThrow().getName()).isEqualTo("Bob");
    }

    @Test
    void returningDoesNotWorkWithModifying() {
        assertThatThrownBy(() -> broken.insertWithModifyingAndReturning("eve@example.com"))
                .hasMessageContaining("A result was returned when none was expected.");
        assertThat(employees.count()).isZero();
    }

    @Test
    void deleteWithoutModifyingFailsAndKeepsTheRow() {
        long ann = employees.insert("ann@example.com", "Ann", "IT", SALARY);

        assertThatThrownBy(() -> broken.deleteWithoutModifying(ann))
                .hasMessageContaining("No results were returned by the query.");
        assertThat(employees.existsById(ann)).isTrue();
    }

    @Test
    void insertFailsInsideAReadOnlyTransaction() {
        var readOnly = new TransactionTemplate(transaction.getTransactionManager());
        readOnly.setReadOnly(true);

        assertThatThrownBy(() -> readOnly.execute(
                tx -> employees.insert("ann@example.com", "Ann", "IT", SALARY)))
                .hasMessageContaining("cannot execute INSERT in a read-only transaction");
    }

    @Test
    void nativeSortUsesTheColumnNameNotTheField() {
        employees.insert("ann@example.com", "Ann", "IT", SALARY);

        assertThat(employees.findByDepartment("IT", Sort.by("created_at"))).hasSize(1);
        assertThatThrownBy(() -> employees.findByDepartment("IT", Sort.by("createdAt")))
                .isInstanceOf(InvalidDataAccessResourceUsageException.class)
                .hasMessageContaining("column \"createdat\" does not exist");
    }

    @Test
    void sortRejectsSqlExpressions() {
        assertThatThrownBy(() -> employees.findByDepartment("IT", Sort.by("pg_sleep(10)")))
                .isInstanceOf(InvalidDataAccessApiUsageException.class);
    }

    @Test
    void parametersAreNotRunAsSql() {
        employees.insert("ann@example.com", "Ann", "IT", SALARY);

        assertThat(employees.findByDepartment("x' OR '1'='1", Sort.by("name"))).isEmpty();
    }

    @Test
    void updateThatChecksTheVersionStopsTheSecondEditor() {
        long ann = employees.insert("ann@example.com", "Ann", "IT", SALARY);

        assertThat(employees.updateSalary(ann, 0, new BigDecimal("60000"))).isEqualTo(1);
        assertThat(employees.updateSalary(ann, 0, new BigDecimal("55000"))).isZero();

        Employee saved = employees.findById(ann).orElseThrow();
        assertThat(saved.getSalary()).isEqualByComparingTo("60000");
        assertThat(saved.getVersion()).isEqualTo(1);
    }

    @Test
    void nativeUpdateDoesNotTouchTheVersionByItself() {
        long ann = employees.insert("ann@example.com", "Ann", "IT", SALARY);

        broken.updateSalaryIgnoringVersion(ann, new BigDecimal("60000"));

        assertThat(employees.findById(ann).orElseThrow().getVersion()).isZero();
    }

    @Test
    void updateIsVisibleInTheSameTransaction() {
        long ann = employees.insert("ann@example.com", "Ann", "IT", SALARY);

        transaction.executeWithoutResult(tx -> {
            employees.findById(ann);
            employees.updateSalary(ann, 0, new BigDecimal("60000"));
            assertThat(employees.findById(ann).orElseThrow().getSalary()).isEqualByComparingTo("60000");
        });
    }

    @Test
    void upsertInsertsFirstThenReplacesTheSameRow() {
        long first = employees.upsert("ann@example.com", "Ann", "IT", SALARY);
        long second = employees.upsert("ann@example.com", "Ann", "Finance", SALARY);

        assertThat(second).isEqualTo(first);
        assertThat(employees.count()).isEqualTo(1);
        assertThat(employees.findById(first).orElseThrow().getDepartment()).isEqualTo("Finance");
    }

    @Test
    void topEarnersAreRankedPerDepartmentAndCounted() {
        employees.insert("ann@example.com", "Ann", "IT", new BigDecimal("90000"));
        employees.insert("bob@example.com", "Bob", "IT", new BigDecimal("80000"));
        employees.insert("cat@example.com", "Cat", "IT", new BigDecimal("70000"));
        employees.insert("dan@example.com", "Dan", "HR", new BigDecimal("60000"));

        var page = employees.findTopEarners(2, PageRequest.of(0, 2));

        assertThat(page.getContent()).extracting(EmployeeRank::name).containsExactly("Dan", "Ann");
        assertThat(page.getTotalElements()).isEqualTo(3);
    }

    @Test
    void derivedCountQueryBreaksOnWith() {
        employees.insert("ann@example.com", "Ann", "IT", SALARY);
        employees.insert("bob@example.com", "Bob", "IT", SALARY);

        assertThatThrownBy(() -> broken.findRankedWithoutCountQuery(PageRequest.of(0, 1)))
                .isInstanceOf(InvalidDataAccessResourceUsageException.class)
                .hasMessageContaining("select count(");
    }

    @Test
    void recordsAreFilledByColumnOrderNotByName() {
        employees.insert("ann@example.com", "Ann", "IT", SALARY);

        EmployeeRank rank = broken.findSwapped().get(0);

        assertThat(rank.name()).isEqualTo("IT");
        assertThat(rank.department()).isEqualTo("Ann");
    }
}
