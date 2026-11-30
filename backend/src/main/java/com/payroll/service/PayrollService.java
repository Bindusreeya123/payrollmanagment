package com.payroll.service;

import com.payroll.model.*;
import com.payroll.repo.*;
import com.payroll.web.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class PayrollService {
    private static final Pattern MONTH = Pattern.compile("\\d{4}-(0[1-9]|1[0-2])");
    private static final double OT_MULTIPLIER = 1.5;
    private static final double HOURS_PER_DAY = 8;

    private final EmployeeRepository employees;
    private final AttendanceRepository attendance;
    private final PayrollRunRepository runs;
    private final PayslipRepository payslips;

    public PayrollService(EmployeeRepository e, AttendanceRepository a, PayrollRunRepository r, PayslipRepository p) {
        this.employees = e; this.attendance = a; this.runs = r; this.payslips = p;
    }

    /** Step 3: calculate earnings and deductions for every active employee. Re-running a DRAFT recalculates it. */
    @Transactional
    public PayrollRun calculate(String month, String user) {
        if (month == null || !MONTH.matcher(month).matches())
            throw new ApiException(HttpStatus.BAD_REQUEST, "Month must look like 2026-10.");

        PayrollRun run = runs.findByMonth(month).orElseGet(PayrollRun::new);
        if (run.getId() != null && run.getStatus() != RunStatus.DRAFT)
            throw new ApiException(HttpStatus.CONFLICT, "This month's payroll is already " + run.getStatus() + " and can't be recalculated.");

        List<Employee> staff = employees.findByActiveTrueOrderByEmpCode();
        if (staff.isEmpty()) throw new ApiException(HttpStatus.BAD_REQUEST, "Add employees before running payroll.");

        Map<Long, Attendance> att = new HashMap<>();
        attendance.findByMonth(month).forEach(a -> att.put(a.getEmployeeId(), a));
        List<String> missing = staff.stream().filter(e -> !att.containsKey(e.getId())).map(Employee::getEmpCode).toList();
        if (!missing.isEmpty())
            throw new ApiException(HttpStatus.BAD_REQUEST, "Attendance is missing for: " + String.join(", ", missing));

        run.setMonth(month);
        run.setCreatedBy(user);
        run.setStatus(RunStatus.DRAFT);
        run = runs.save(run);
        payslips.deleteByRunId(run.getId());
        payslips.flush();

        for (Employee e : staff) payslips.save(buildPayslip(run, e, att.get(e.getId())));
        return run;
    }

    Payslip buildPayslip(PayrollRun run, Employee e, Attendance a) {
        int wd = Math.max(a.getWorkingDays(), 1);
        double base = e.getBasicSalary() + e.getHra() + e.getAllowances();
        double perDay = base / wd;
        double lop = perDay * a.getAbsences();                       // approved leave is paid, absences aren't
        double otRate = e.getBasicSalary() / wd / HOURS_PER_DAY * OT_MULTIPLIER;
        double ot = otRate * a.getOvertimeHours();
        double gross = base + ot;
        double pf = e.getBasicSalary() * e.getPfPercent() / 100;
        double tax = (gross - lop) * e.getTaxPercent() / 100;
        double deductions = lop + pf + tax;

        Payslip p = new Payslip();
        p.setRunId(run.getId()); p.setEmployeeId(e.getId()); p.setMonth(run.getMonth());
        p.setEmpCode(e.getEmpCode()); p.setEmployeeName(e.getName());
        p.setDepartment(e.getDepartment()); p.setDesignation(e.getDesignation());
        p.setWorkingDays(a.getWorkingDays()); p.setAbsences(a.getAbsences());
        p.setApprovedLeave(a.getApprovedLeave()); p.setOvertimeHours(a.getOvertimeHours());
        p.setBasic(r2(e.getBasicSalary())); p.setHra(r2(e.getHra())); p.setAllowances(r2(e.getAllowances()));
        p.setOvertimePay(r2(ot)); p.setGrossEarnings(r2(gross));
        p.setLossOfPay(r2(lop)); p.setPf(r2(pf)); p.setTax(r2(tax));
        p.setTotalDeductions(r2(deductions)); p.setNetPay(r2(gross - deductions));
        return p;
    }

    /** Step 4a: HR sends a calculated draft for approval. */
    public PayrollRun submit(Long id) {
        PayrollRun run = get(id);
        if (run.getStatus() != RunStatus.DRAFT) throw new ApiException(HttpStatus.CONFLICT, "Only a draft can be submitted.");
        run.setStatus(RunStatus.PENDING_APPROVAL);
        return runs.save(run);
    }

    /** Step 4b: manager approves. Payslips become final and payment tracking opens. */
    public PayrollRun approve(Long id, String manager) {
        PayrollRun run = get(id);
        if (run.getStatus() != RunStatus.PENDING_APPROVAL) throw new ApiException(HttpStatus.CONFLICT, "This run isn't waiting for approval.");
        run.setStatus(RunStatus.APPROVED);
        run.setApprovedBy(manager);
        run.setApprovedAt(LocalDateTime.now());
        return runs.save(run);
    }

    /** Manager sends it back to HR for corrections. */
    public PayrollRun reject(Long id) {
        PayrollRun run = get(id);
        if (run.getStatus() != RunStatus.PENDING_APPROVAL) throw new ApiException(HttpStatus.CONFLICT, "This run isn't waiting for approval.");
        run.setStatus(RunStatus.DRAFT);
        return runs.save(run);
    }

    /** Step 5: payslips are only released once the run is approved. */
    public List<Payslip> payslips(Long runId) { return payslips.findByRunIdOrderByEmpCode(runId); }

    public Payslip payslip(Long id) {
        return payslips.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Payslip not found."));
    }

    /** Step 6: record payment date, amount and status. */
    public Payslip recordPayment(Long payslipId, PaymentStatus status, LocalDate date, Double amount, String ref) {
        Payslip p = payslip(payslipId);
        if (get(p.getRunId()).getStatus() != RunStatus.APPROVED)
            throw new ApiException(HttpStatus.CONFLICT, "Payments can only be recorded after the run is approved.");
        if (status == null || status == PaymentStatus.PENDING)
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose PAID or FAILED.");
        if (status == PaymentStatus.PAID) {
            if (date == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Payment date is required.");
            if (amount == null || amount <= 0) throw new ApiException(HttpStatus.BAD_REQUEST, "Enter the amount paid.");
        }
        p.setPaymentStatus(status);
        p.setPaymentDate(date);
        p.setPaidAmount(amount == null ? null : r2(amount));
        p.setPaymentRef(ref);
        return payslips.save(p);
    }

    public List<PayrollRun> list() { return runs.findAllByOrderByMonthDesc(); }

    public PayrollRun get(Long id) {
        return runs.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Payroll run not found."));
    }

    private static double r2(double v) { return Math.round(v * 100.0) / 100.0; }
}
