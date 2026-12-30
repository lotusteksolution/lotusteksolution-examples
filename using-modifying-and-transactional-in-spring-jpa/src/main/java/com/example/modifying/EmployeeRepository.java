package com.example.modifying;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            UPDATE Employee e
            SET e.salary = :salary, e.updatedAt = :now, e.version = e.version + 1
            WHERE e.id = :id
            """)
    int updateSalary(@Param("id") Long id,
                     @Param("salary") BigDecimal salary,
                     @Param("now") Instant now);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            UPDATE Employee e
            SET e.salary = e.salary * :factor, e.updatedAt = :now, e.version = e.version + 1
            WHERE e.department.id = :departmentId
            """)
    int raiseSalaries(@Param("departmentId") Long departmentId,
                      @Param("factor") BigDecimal factor,
                      @Param("now") Instant now);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM Employee e WHERE e.id = :id")
    int deleteEmployeeById(@Param("id") Long id);

    @Query("SELECT COALESCE(SUM(e.salary), 0) FROM Employee e WHERE e.department.id = :departmentId")
    BigDecimal totalSalary(@Param("departmentId") Long departmentId);
}
