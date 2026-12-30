package com.example.modifying;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
public class EmployeeService {

    private final EmployeeRepository employees;
    private final DepartmentRepository departments;

    public EmployeeService(EmployeeRepository employees, DepartmentRepository departments) {
        this.employees = employees;
        this.departments = departments;
    }

    @Transactional
    public Employee updateSalary(Long id, BigDecimal salary) {
        int rows = employees.updateSalary(id, salary, Instant.now());
        if (rows == 0) {
            throw new NotFoundException("No employee with id " + id);
        }
        return employees.findById(id).orElseThrow();
    }

    @Transactional
    public int raiseDepartment(Long departmentId, BigDecimal factor, BigDecimal newBudget) {
        Department department = departments.findById(departmentId)
                .orElseThrow(() -> new NotFoundException("No department with id " + departmentId));
        department.setSalaryBudget(newBudget);

        int rows = employees.raiseSalaries(departmentId, factor, Instant.now());

        if (employees.totalSalary(departmentId).compareTo(newBudget) > 0) {
            throw new BudgetExceededException("Raise does not fit into a budget of " + newBudget);
        }
        return rows;
    }

    @Transactional
    public void deleteEmployee(Long id) {
        if (employees.deleteEmployeeById(id) == 0) {
            throw new NotFoundException("No employee with id " + id);
        }
    }
}
