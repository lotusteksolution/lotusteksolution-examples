package com.example.employees;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

/** The mistakes from the post. Only the tests use this. */
interface BrokenRepository extends Repository<Employee, Long> {

    @Transactional
    @Modifying
    @NativeQuery("""
            INSERT INTO employees (email, name, department, salary)
            VALUES (:email, :name, :department, :salary)
            """)
    int createEmployee(@Param("email") String email, @Param("name") String name,
            @Param("department") String department, @Param("salary") BigDecimal salary);

    @Transactional
    @Modifying
    @NativeQuery("""
            INSERT INTO employees (email, name, department, salary)
            VALUES (:email, 'Eve', 'IT', 50000) RETURNING id
            """)
    int insertWithModifyingAndReturning(@Param("email") String email);

    @Transactional
    @NativeQuery("DELETE FROM employees WHERE id = :id")
    int deleteWithoutModifying(@Param("id") long id);

    // department and name are in the wrong order for EmployeeRank
    @NativeQuery("SELECT department, name, salary, 1 AS position FROM employees")
    List<EmployeeRank> findSwapped();

    @Transactional
    @Modifying
    @NativeQuery("UPDATE employees SET salary = :salary WHERE id = :id")
    int updateSalaryIgnoringVersion(@Param("id") long id, @Param("salary") BigDecimal salary);

    @NativeQuery("""
            WITH ranked AS (
                SELECT name, department, salary,
                       rank() OVER (PARTITION BY department ORDER BY salary DESC) AS position
                FROM employees)
            SELECT name, department, salary, position FROM ranked
            """)
    Page<EmployeeRank> findRankedWithoutCountQuery(Pageable pageable);
}
