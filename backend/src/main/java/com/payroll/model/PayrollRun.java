package com.payroll.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity @Getter @Setter
public class PayrollRun {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String month;
    @Enumerated(EnumType.STRING)
    private RunStatus status = RunStatus.DRAFT;
    private String createdBy;
    private String approvedBy;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime approvedAt;
}
