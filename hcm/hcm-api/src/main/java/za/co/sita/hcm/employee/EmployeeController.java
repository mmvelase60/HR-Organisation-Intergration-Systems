package za.co.sita.hcm.employee;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
public class EmployeeController {
    private final EmployeeRepository repository;

    @GetMapping
    public List<Employee> all() {
        return repository.findAll();
    }

    @GetMapping("/{employeeNumber}")
    public Employee byNumber(@PathVariable String employeeNumber) {
        return repository.findByEmployeeNumber(employeeNumber).orElseThrow(() -> new NoSuchElementException("Employee not found: " + employeeNumber));
    }

    @GetMapping("/status/{status}")
    public List<Employee> byStatus(@PathVariable EmployeeStatus status) {
        return repository.findByStatusOrderByJoinDateAsc(status);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Employee create(@Valid @RequestBody EmployeeRequest r) {
        if (repository.existsByEmployeeNumber(r.employeeNumber()))
            throw new IllegalArgumentException("Employee number already exists");
        if (repository.existsByEmail(r.email())) throw new IllegalArgumentException("Email already exists");
        return repository.save(Employee.builder().employeeNumber(r.employeeNumber()).firstName(r.firstName()).lastName(r.lastName()).email(r.email()).phoneNumber(r.phoneNumber()).jobTitle(r.jobTitle()).department(r.department()).employmentType(r.employmentType()).joinDate(r.joinDate()).onboardingDueDate(r.onboardingDueDate()).managerEmployeeNumber(r.managerEmployeeNumber()).status(EmployeeStatus.JOINER).build());
    }

    @PatchMapping("/{employeeNumber}/status")
    public Employee updateStatus(@PathVariable String employeeNumber, @RequestParam EmployeeStatus status) {
        Employee e = byNumber(employeeNumber);
        e.setStatus(status);
        return repository.save(e);
    }
}

