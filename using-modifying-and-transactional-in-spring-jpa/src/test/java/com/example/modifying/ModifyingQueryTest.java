package com.example.modifying;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TransactionRequiredException;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
class ModifyingQueryTest {

    static final BigDecimal OLD = new BigDecimal("50000.00");
    static final BigDecimal NEW = new BigDecimal("75000.00");

    @Autowired EmployeeRepository employees;
    @Autowired DepartmentRepository departments;
    @Autowired BrokenEmployeeRepository broken;
    @Autowired EntityManager em;
    @Autowired EntityManagerFactory emf;

    Department department;
    Employee employee;

    @BeforeEach
    void setUp() {
        department = departments.save(new Department("Support", new BigDecimal("100000.00")));
        employee = employees.save(new Employee("Ana", department, OLD));
    }

    @Test
    void withoutModifyingTheUpdateIsRunAsASelect() {
        assertThatThrownBy(() -> broken.updateWithoutModifying(employee.getId(), NEW))
                .isInstanceOf(InvalidDataAccessApiUsageException.class)
                .hasMessageContaining("must be a 'select' query");
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void withoutATransactionTheUpdateIsRejected() {
        assertThatThrownBy(() -> broken.updateWithoutClear(employee.getId(), NEW))
                .isInstanceOf(InvalidDataAccessApiUsageException.class)
                .hasCauseInstanceOf(TransactionRequiredException.class)
                .hasMessageContaining("No active transaction for update or delete query");
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void withFlushAutomaticallyTheMissingTransactionHasAnotherMessage() {
        assertThatThrownBy(() -> employees.updateSalary(employee.getId(), NEW, Instant.now()))
                .isInstanceOf(InvalidDataAccessApiUsageException.class)
                .hasCauseInstanceOf(TransactionRequiredException.class)
                .hasMessageContaining("cannot reliably process 'flush' call");
    }

    @Test
    void withoutClearYouReadTheOldSalary() {
        int rows = broken.updateWithoutClear(employee.getId(), NEW);

        assertThat(rows).isEqualTo(1);
        assertThat(employees.findById(employee.getId()).orElseThrow().getSalary())
                .isEqualByComparingTo(OLD);

        em.clear();
        assertThat(employees.findById(employee.getId()).orElseThrow().getSalary())
                .isEqualByComparingTo(NEW);
    }

    @Test
    void clearWithoutFlushThrowsAwayPendingChanges() {
        department.setSalaryBudget(new BigDecimal("999.00"));

        broken.updateWithClearOnly(employee.getId(), NEW);

        assertThat(departments.findById(department.getId()).orElseThrow().getSalaryBudget())
                .isEqualByComparingTo("100000.00");
    }

    @Test
    void flushAndClearKeepsPendingChangesAndReadsFreshData() {
        department.setSalaryBudget(new BigDecimal("999.00"));

        employees.updateSalary(employee.getId(), NEW, Instant.now());

        assertThat(departments.findById(department.getId()).orElseThrow().getSalaryBudget())
                .isEqualByComparingTo("999.00");
        assertThat(employees.findById(employee.getId()).orElseThrow().getSalary())
                .isEqualByComparingTo(NEW);
    }

    @Test
    void bulkUpdateSkipsVersionAndPreUpdateUnlessYouSetThem() {
        broken.updateWithClearOnly(employee.getId(), NEW);
        Employee afterBroken = employees.findById(employee.getId()).orElseThrow();
        assertThat(afterBroken.getVersion()).isZero();
        assertThat(afterBroken.getUpdatedAt()).isNull();

        employees.updateSalary(employee.getId(), NEW, Instant.now());
        Employee afterFixed = employees.findById(employee.getId()).orElseThrow();
        assertThat(afterFixed.getVersion()).isEqualTo(1);
        assertThat(afterFixed.getUpdatedAt()).isNotNull();
    }

    @Test
    void oneBulkUpdateReplacesOneHundredAndOneStatements() {
        Department big = departments.save(new Department("Big", new BigDecimal("9999999.00")));
        for (int i = 0; i < 100; i++) {
            employees.save(new Employee("Employee " + i, big, OLD));
        }
        em.flush();
        em.clear();
        Statistics stats = emf.unwrap(SessionFactory.class).getStatistics();

        stats.clear();
        em.createQuery("SELECT e FROM Employee e WHERE e.department.id = :id", Employee.class)
                .setParameter("id", big.getId())
                .getResultList()
                .forEach(e -> e.setSalary(NEW));
        em.flush();
        assertThat(stats.getPrepareStatementCount()).isEqualTo(101);

        stats.clear();
        int rows = employees.raiseSalaries(big.getId(), new BigDecimal("1.10"), Instant.now());
        assertThat(rows).isEqualTo(100);
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
    }
}
