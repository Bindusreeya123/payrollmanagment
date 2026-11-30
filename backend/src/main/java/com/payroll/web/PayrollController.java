package com.payroll.web;

import com.payroll.config.AuthUser;
import com.payroll.model.*;
import com.payroll.service.PayrollService;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PayrollController {
    private final PayrollService svc;
    public PayrollController(PayrollService svc) { this.svc = svc; }

    @GetMapping("/payroll/runs") public List<PayrollRun> runs() { return svc.list(); }

    @PostMapping("/payroll/runs")
    public PayrollRun calculate(@RequestBody Map<String, String> body, @RequestAttribute("user") AuthUser u) {
        return svc.calculate(body.get("month"), u.username());
    }

    @PostMapping("/payroll/runs/{id}/submit") public PayrollRun submit(@PathVariable Long id) { return svc.submit(id); }

    @PostMapping("/payroll/runs/{id}/approve")
    public PayrollRun approve(@PathVariable Long id, @RequestAttribute("user") AuthUser u) { return svc.approve(id, u.username()); }

    @PostMapping("/payroll/runs/{id}/reject") public PayrollRun reject(@PathVariable Long id) { return svc.reject(id); }

    @GetMapping("/payroll/runs/{id}/payslips") public List<Payslip> payslips(@PathVariable Long id) { return svc.payslips(id); }

    @GetMapping("/payslips/{id}") public Payslip payslip(@PathVariable Long id) { return svc.payslip(id); }

    public record PaymentRequest(PaymentStatus status, LocalDate paymentDate, Double amount, String reference) {}

    @PostMapping("/payments/{payslipId}")
    public Payslip pay(@PathVariable Long payslipId, @RequestBody PaymentRequest r) {
        return svc.recordPayment(payslipId, r.status(), r.paymentDate(), r.amount(), r.reference());
    }
}
