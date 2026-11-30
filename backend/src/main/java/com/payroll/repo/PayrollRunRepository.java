package com.payroll.repo;

import com.payroll.model.PayrollRun;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PayrollRunRepository extends JpaRepository<PayrollRun, Long> {
    Optional<PayrollRun> findByMonth(String month);
    List<PayrollRun> findAllByOrderByMonthDesc();
}
