package com.example.modifying;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    public record SalaryRequest(@NotNull @Positive BigDecimal salary) {
    }

    public record EmployeeResponse(Long id, String name, BigDecimal salary, long version) {
    }

    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @PatchMapping("/{id}/salary")
    public EmployeeResponse updateSalary(@PathVariable Long id, @Valid @RequestBody SalaryRequest request) {
        Employee e = service.updateSalary(id, request.salary());
        return new EmployeeResponse(e.getId(), e.getName(), e.getSalary(), e.getVersion());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployee(@PathVariable Long id) {
        service.deleteEmployee(id);
    }
}
