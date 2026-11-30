package com.payroll.web;

import com.payroll.model.Employee;
import com.payroll.repo.EmployeeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    private final EmployeeRepository repo;
    public EmployeeController(EmployeeRepository repo) { this.repo = repo; }

    @GetMapping public List<Employee> list() { return repo.findByActiveTrueOrderByEmpCode(); }

    @PostMapping public Employee create(@RequestBody Employee e) {
        validate(e);
        e.setId(null);
        e.setActive(true);
        return repo.save(e);
    }

    @PutMapping("/{id}") public Employee update(@PathVariable Long id, @RequestBody Employee e) {
        validate(e);
        repo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Employee not found."));
        e.setId(id);
        e.setActive(true);
        return repo.save(e);
    }

    /** Employees are deactivated, not deleted, so past payslips stay intact. */
    @DeleteMapping("/{id}") public void deactivate(@PathVariable Long id) {
        Employee e = repo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Employee not found."));
        e.setActive(false);
        repo.save(e);
    }

    private void validate(Employee e) {
        if (blank(e.getEmpCode()) || blank(e.getName()) || blank(e.getDepartment()) || blank(e.getDesignation()))
            throw new ApiException(HttpStatus.BAD_REQUEST, "Employee ID, name, department and designation are required.");
        if (e.getBasicSalary() <= 0) throw new ApiException(HttpStatus.BAD_REQUEST, "Basic salary must be greater than 0.");
        if (e.getHra() < 0 || e.getAllowances() < 0 || e.getPfPercent() < 0 || e.getTaxPercent() < 0 || e.getPfPercent() > 100 || e.getTaxPercent() > 100)
            throw new ApiException(HttpStatus.BAD_REQUEST, "Salary components can't be negative; percentages must be 0-100.");
    }
    private boolean blank(String s) { return s == null || s.isBlank(); }
}
