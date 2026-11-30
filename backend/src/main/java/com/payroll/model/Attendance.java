package com.payroll.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity @Getter @Setter
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"employeeId", "month"}))
public class Attendance {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long employeeId;
    private String month;        // yyyy-MM
    private int workingDays;
    private int daysPresent;
    private int absences;        // unpaid absences
    private int approvedLeave;   // paid leave
    private double overtimeHours;
}
