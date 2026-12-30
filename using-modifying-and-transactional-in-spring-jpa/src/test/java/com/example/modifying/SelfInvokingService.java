package com.example.modifying;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

/** Broken on purpose: update() calls doUpdate() without going through the Spring proxy. */
@Service
public class SelfInvokingService {

    private final EmployeeRepository employees;

    public SelfInvokingService(EmployeeRepository employees) {
        this.employees = employees;
    }

    public void update(Long id, BigDecimal salary) {
        doUpdate(id, salary);
    }

    @Transactional
    public void doUpdate(Long id, BigDecimal salary) {
        employees.updateSalary(id, salary, Instant.now());
    }
}
