package com.payroll.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity @Getter @Setter
public class Employee {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String empCode;
    private String name;
    private String department;
    private String designation;
    // salary structure (monthly)
    private double basicSalary;
    private double hra;
    private double allowances;
    private double pfPercent;   // % of basic
    private double taxPercent;  // % of taxable earnings
    private boolean active = true;
}
