package com.example.employees;

import java.util.List;

import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository employees;

    public EmployeeService(EmployeeRepository employees) {
        this.employees = employees;
    }

    public List<EmployeeResponse> findByDepartment(String department) {
        return employees.findByDepartmentOrderByName(department).stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    public EmployeeResponse findById(Long id) {
        return EmployeeResponse.from(load(id));
    }

    @Transactional
    public EmployeeResponse create(CreateEmployeeRequest request) {
        Employee employee = new Employee(request.name(), request.department(), request.salary());
        return EmployeeResponse.from(employees.save(employee));
    }

    @Transactional
    public EmployeeResponse update(Long id, UpdateEmployeeRequest request) {
        Employee employee = load(id);
        if (!employee.getVersion().equals(request.version())) {
            throw new ObjectOptimisticLockingFailureException(Employee.class, id);
        }
        employee.update(request.name(), request.department(), request.salary());
        employees.flush(); // run the UPDATE now, so the response has the new version
        return EmployeeResponse.from(employee);
    }

    @Transactional
    public void delete(Long id) {
        employees.delete(load(id));
    }

    private Employee load(Long id) {
        return employees.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
    }
}
