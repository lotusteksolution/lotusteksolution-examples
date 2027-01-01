package com.example.employees;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // No @Modifying: RETURNING makes this INSERT produce a row, like a SELECT
    @Transactional
    @NativeQuery("""
            INSERT INTO employees (email, name, department, salary)
            VALUES (:email, :name, :department, :salary)
            RETURNING id
            """)
    long insert(@Param("email") String email, @Param("name") String name,
            @Param("department") String department, @Param("salary") BigDecimal salary);

    @NativeQuery("SELECT * FROM employees WHERE department = :department")
    List<Employee> findByDepartment(@Param("department") String department, Sort sort);

    @Transactional
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @NativeQuery("""
            UPDATE employees SET salary = :salary, version = version + 1
            WHERE id = :id AND version = :version
            """)
    int updateSalary(@Param("id") long id, @Param("version") long version,
            @Param("salary") BigDecimal salary);

    @Transactional
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @NativeQuery("DELETE FROM employees WHERE id = :id")
    int deleteRow(@Param("id") long id);

    @Transactional
    @NativeQuery("""
            INSERT INTO employees (email, name, department, salary)
            VALUES (:email, :name, :department, :salary)
            ON CONFLICT (email) DO UPDATE
            SET name = excluded.name, department = excluded.department,
                salary = excluded.salary, version = employees.version + 1
            RETURNING id
            """)
    long upsert(@Param("email") String email, @Param("name") String name,
            @Param("department") String department, @Param("salary") BigDecimal salary);

    @NativeQuery(
            value = """
                    WITH ranked AS (
                        SELECT name, department, salary,
                               rank() OVER (PARTITION BY department ORDER BY salary DESC) AS position
                        FROM employees)
                    SELECT name, department, salary, position FROM ranked
                    WHERE position <= :top
                    ORDER BY department, position, name
                    """,
            countQuery = """
                    WITH ranked AS (
                        SELECT rank() OVER (PARTITION BY department ORDER BY salary DESC) AS position
                        FROM employees)
                    SELECT count(*) FROM ranked WHERE position <= :top
                    """)
    Page<EmployeeRank> findTopEarners(@Param("top") int top, Pageable pageable);
}
