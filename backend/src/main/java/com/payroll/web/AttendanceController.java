package com.payroll.web;

import com.payroll.model.Attendance;
import com.payroll.repo.AttendanceRepository;
import com.payroll.repo.EmployeeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {
    private final AttendanceRepository repo;
    private final EmployeeRepository employees;
    public AttendanceController(AttendanceRepository repo, EmployeeRepository employees) { this.repo = repo; this.employees = employees; }

    @GetMapping public List<Attendance> byMonth(@RequestParam String month) { return repo.findByMonth(month); }

    /** Create or update one employee's attendance for a month. */
    @PostMapping public Attendance save(@RequestBody Attendance in) {
        if (in.getEmployeeId() == null || !employees.existsById(in.getEmployeeId()))
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unknown employee.");
        if (in.getMonth() == null || !in.getMonth().matches("\\d{4}-(0[1-9]|1[0-2])"))
            throw new ApiException(HttpStatus.BAD_REQUEST, "Month must look like 2026-10.");
        if (in.getWorkingDays() < 1 || in.getWorkingDays() > 31)
            throw new ApiException(HttpStatus.BAD_REQUEST, "Working days must be between 1 and 31.");
        if (in.getDaysPresent() < 0 || in.getAbsences() < 0 || in.getApprovedLeave() < 0 || in.getOvertimeHours() < 0)
            throw new ApiException(HttpStatus.BAD_REQUEST, "Attendance values can't be negative.");
        if (in.getDaysPresent() + in.getAbsences() + in.getApprovedLeave() > in.getWorkingDays())
            throw new ApiException(HttpStatus.BAD_REQUEST, "Present + absent + leave days can't exceed working days.");
        Attendance a = repo.findByEmployeeIdAndMonth(in.getEmployeeId(), in.getMonth()).orElse(in);
        a.setWorkingDays(in.getWorkingDays()); a.setDaysPresent(in.getDaysPresent());
        a.setAbsences(in.getAbsences()); a.setApprovedLeave(in.getApprovedLeave());
        a.setOvertimeHours(in.getOvertimeHours());
        return repo.save(a);
    }
}
