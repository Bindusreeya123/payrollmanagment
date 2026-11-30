package com.payroll.repo;

import com.payroll.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByMonth(String month);
    Optional<Attendance> findByEmployeeIdAndMonth(Long employeeId, String month);
}
