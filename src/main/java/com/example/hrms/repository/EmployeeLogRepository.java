package com.example.hrms.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.hrms.entity.EmployeeLog;

@Repository
public interface EmployeeLogRepository extends JpaRepository<EmployeeLog, Long> {
    List<EmployeeLog> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);
}