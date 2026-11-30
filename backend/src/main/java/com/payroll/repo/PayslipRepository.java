package com.payroll.repo;

import com.payroll.model.Payslip;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PayslipRepository extends JpaRepository<Payslip, Long> {
    List<Payslip> findByRunIdOrderByEmpCode(Long runId);
    void deleteByRunId(Long runId);
}
