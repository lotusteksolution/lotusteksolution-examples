package com.example.modifying;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

/** The mistakes from the article. Lives in src/test so it never ships. */
public interface BrokenEmployeeRepository extends Repository<Employee, Long> {

    @Query("UPDATE Employee e SET e.salary = :salary WHERE e.id = :id")
    void updateWithoutModifying(@Param("id") Long id, @Param("salary") BigDecimal salary);

    @Modifying
    @Query("UPDATE Employee e SET e.salary = :salary WHERE e.id = :id")
    int updateWithoutClear(@Param("id") Long id, @Param("salary") BigDecimal salary);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Employee e SET e.salary = :salary WHERE e.id = :id")
    int updateWithClearOnly(@Param("id") Long id, @Param("salary") BigDecimal salary);
}
