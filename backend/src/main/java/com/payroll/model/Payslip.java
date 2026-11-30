package com.payroll.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

/** Snapshot of one employee's pay for one run, plus its payment record. */
@Entity @Getter @Setter
public class Payslip {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long runId;
    private Long employeeId;
    private String month;
    private String empCode;
    private String employeeName;
    private String department;
    private String designation;

    private int workingDays;
    private int absences;
    private int approvedLeave;
    private double overtimeHours;

    // earnings
    private double basic;
    private double hra;
    private double allowances;
    private double overtimePay;
    private double grossEarnings;
    // deductions
    private double lossOfPay;
    private double pf;
    private double tax;
    private double totalDeductions;
    private double netPay;

    // payment tracking
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;
    private LocalDate paymentDate;
    private Double paidAmount;
    private String paymentRef;
}
