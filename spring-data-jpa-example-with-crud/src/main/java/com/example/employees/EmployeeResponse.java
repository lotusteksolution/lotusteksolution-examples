package com.example.employees;

import java.math.BigDecimal;

public record EmployeeResponse(Long id, Long version, String name, String department, BigDecimal salary) {

    static EmployeeResponse from(Employee employee) {
        return new EmployeeResponse(employee.getId(), employee.getVersion(),
                employee.getName(), employee.getDepartment(), employee.getSalary());
    }
}
