package com.example.employees;

import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class EmployeeService {

    // API name -> column name. Native SQL needs the column.
    private static final Map<String, String> SORT_COLUMNS = Map.of(
            "name", "name",
            "salary", "salary",
            "createdAt", "created_at");

    private final EmployeeRepository employees;

    public EmployeeService(EmployeeRepository employees) {
        this.employees = employees;
    }

    public Employee findById(long id) {
        return employees.findById(id).orElseThrow(() -> notFound(id));
    }

    public List<Employee> findByDepartment(String department, String sortBy) {
        String column = SORT_COLUMNS.get(sortBy);
        if (column == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Can't sort by " + sortBy);
        }
        return employees.findByDepartment(department, Sort.by(column, "id"));
    }

    public Page<EmployeeRank> findTopEarners(int top, Pageable pageable) {
        return employees.findTopEarners(top, pageable);
    }

    @Transactional
    public Employee create(EmployeeRequest request) {
        long id = employees.insert(
                request.email(), request.name(), request.department(), request.salary());
        return findById(id);
    }

    @Transactional
    public Employee createOrReplace(EmployeeRequest request) {
        long id = employees.upsert(
                request.email(), request.name(), request.department(), request.salary());
        return findById(id);
    }

    @Transactional
    public Employee updateSalary(long id, SalaryRequest request) {
        int updated = employees.updateSalary(id, request.version(), request.salary());
        Employee employee = findById(id); // 404 if the row isn't there
        if (updated == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Someone else changed this employee. Reload it and try again.");
        }
        return employee;
    }

    @Transactional
    public void delete(long id) {
        if (employees.deleteRow(id) == 0) {
            throw notFound(id);
        }
    }

    private static ResponseStatusException notFound(long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "No employee with id " + id);
    }
}
