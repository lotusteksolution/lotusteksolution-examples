package com.example.employees;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByDepartmentOrderByName(String department);

    @Transactional
    long deleteByDepartment(String department);
}
