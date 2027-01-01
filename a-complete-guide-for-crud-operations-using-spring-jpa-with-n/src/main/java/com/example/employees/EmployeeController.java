package com.example.employees;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Employee> create(@Valid @RequestBody EmployeeRequest request) {
        Employee created = service.create(request);
        return ResponseEntity.created(URI.create("/employees/" + created.getId())).body(created);
    }

    @GetMapping("/{id}")
    public Employee findById(@PathVariable long id) {
        return service.findById(id);
    }

    @GetMapping
    public List<Employee> findByDepartment(@RequestParam String department,
            @RequestParam(defaultValue = "name") String sort) {
        return service.findByDepartment(department, sort);
    }

    @GetMapping("/top-earners")
    public TopEarners topEarners(@RequestParam(defaultValue = "3") int top,
            @RequestParam(defaultValue = "0") int page) {
        var result = service.findTopEarners(top, PageRequest.of(page, 20));
        return new TopEarners(result.getContent(), result.getTotalElements());
    }

    @PutMapping
    public Employee createOrReplace(@Valid @RequestBody EmployeeRequest request) {
        return service.createOrReplace(request);
    }

    @PatchMapping("/{id}/salary")
    public Employee updateSalary(@PathVariable long id, @Valid @RequestBody SalaryRequest request) {
        return service.updateSalary(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }

    @ExceptionHandler
    ProblemDetail duplicateEmail(DataIntegrityViolationException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "This email is already in use.");
    }

    public record TopEarners(List<EmployeeRank> employees, long total) {
    }
}
